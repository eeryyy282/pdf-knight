package com.airi.pdfknight.ui.home

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.airi.pdfknight.data.pdf.PdfCompressionEngine
import com.airi.pdfknight.data.pdf.PdfFileStore
import com.airi.pdfknight.data.pdf.PdfInspector
import com.airi.pdfknight.data.pdf.ShareCompletionBus
import com.airi.pdfknight.domain.compression.TargetSizePolicy
import com.airi.pdfknight.domain.model.CompressionRequest
import com.airi.pdfknight.domain.model.CompressionResult
import com.airi.pdfknight.domain.model.CompressionStage
import com.airi.pdfknight.domain.model.EncryptedPdfException
import com.airi.pdfknight.domain.model.InvalidPdfException
import com.airi.pdfknight.domain.model.InvalidTargetSizeException
import com.airi.pdfknight.domain.model.PdfDocumentInfo
import com.airi.pdfknight.domain.model.TargetSizeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

/**
 * Typed error states rendered using localized resources in the UI layer.
 */
enum class CompressionUiError {
    ENCRYPTED_PDF,
    INVALID_PDF,
    SAVE_FAILED,
    SHARE_FAILED,
    GENERIC,
}

/**
 * Typed validation states for custom target size input.
 */
enum class CustomSizeError {
    EMPTY,
    INVALID_NUMBER,
    TOO_SMALL,
    TOO_LARGE,
}

/**
 * Export lifecycle for a compressed PDF shown in [CompressionUiState.ResultReady].
 */
enum class ResultExportState {
    UNSAVED,
    SHARED_ONLY,
    SAVED,
}

/**
 * One-shot UI events emitted for transient feedback such as Snackbars.
 */
sealed interface CompressionUiEvent {
    data object SaveSucceeded : CompressionUiEvent
    data class ErrorOccurred(val error: CompressionUiError) : CompressionUiEvent
}

/**
 * Immutable UI state machine for the Phase 1 compression flow.
 */
sealed interface CompressionUiState {
    data class Idle(
        val error: CompressionUiError? = null,
    ) : CompressionUiState

    data class Validating(
        val displayName: String? = null,
    ) : CompressionUiState

    data class FileSelected(
        val sourceFile: File,
        val documentInfo: PdfDocumentInfo,
        val selectedPresetKb: Int? = 500,
        val isCustomTarget: Boolean = false,
        val customInput: String = "",
        val customUnit: TargetSizeUnit = TargetSizeUnit.KB,
        val grayscaleEnabled: Boolean = false,
        val advancedExpanded: Boolean = false,
        val resolvedTargetBytes: Long? = 500_000L,
        val customSizeError: CustomSizeError? = null,
        val error: CompressionUiError? = null,
    ) : CompressionUiState {
        val isAlreadyWithinTarget: Boolean
            get() = resolvedTargetBytes != null && documentInfo.sizeBytes <= resolvedTargetBytes

        val canStartCompression: Boolean
            get() = resolvedTargetBytes != null && customSizeError == null && !isAlreadyWithinTarget
    }

    data class Compressing(
        val sourceFile: File,
        val documentInfo: PdfDocumentInfo,
        val targetBytes: Long,
        val grayscaleEnabled: Boolean,
        val stage: CompressionStage,
    ) : CompressionUiState

    data class ResultReady(
        val sourceFile: File,
        val documentInfo: PdfDocumentInfo,
        val targetBytes: Long,
        val grayscaleEnabled: Boolean,
        val result: CompressionResult,
        val isPreviewOpen: Boolean = false,
        val isSaving: Boolean = false,
        val exportState: ResultExportState = ResultExportState.UNSAVED,
    ) : CompressionUiState {
        val hasSavedResult: Boolean
            get() = exportState == ResultExportState.SAVED
    }
}

/**
 * Coordinates PDF import, validation, target selection, compression, export, and cache cleanup.
 */
class CompressionViewModel(
    private val fileStore: PdfFileStore,
    private val inspector: PdfInspector,
    private val compressionEngine: PdfCompressionEngine,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    shareEvents: Flow<String> = ShareCompletionBus.events,
    private val logWarning: (String) -> Unit = { message -> Log.w(TAG, message) },
) : ViewModel() {

    private val _uiState = MutableStateFlow<CompressionUiState>(CompressionUiState.Idle())
    val uiState: StateFlow<CompressionUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CompressionUiEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<CompressionUiEvent> = _events.asSharedFlow()

    private var importJob: Job? = null
    private var compressionJob: Job? = null
    private var saveJob: Job? = null

    private var activeSourceFile: File? = null
    private var activeOutputFile: File? = null
    private var lastFileSelectedState: CompressionUiState.FileSelected? = null

    init {
        viewModelScope.launch {
            shareEvents.collect { sharedOutputName ->
                onResultShared(sharedOutputName)
            }
        }
    }

    fun onPdfPicked(uri: Uri) {
        cancelAllJobs()
        cleanupWorkingFiles()
        lastFileSelectedState = null

        _uiState.value = CompressionUiState.Validating()
        importJob = viewModelScope.launch(ioDispatcher) {
            var importedFile: File? = null
            try {
                val imported = fileStore.importFromUri(uri)
                importedFile = imported.file
                _uiState.value = CompressionUiState.Validating(displayName = imported.displayName)

                val info = inspector.inspect(imported.file, imported.displayName)
                val defaultPresetKb = selectDefaultPresetKb(info.sizeBytes)
                val defaultTargetBytes = TargetSizePolicy.toConservativeTargetBytes(
                    amount = defaultPresetKb.toDouble(),
                    unit = TargetSizeUnit.KB,
                )

                activeSourceFile = imported.file
                val selectedState = CompressionUiState.FileSelected(
                    sourceFile = imported.file,
                    documentInfo = info,
                    selectedPresetKb = defaultPresetKb,
                    isCustomTarget = false,
                    resolvedTargetBytes = defaultTargetBytes,
                )
                lastFileSelectedState = selectedState
                _uiState.value = selectedState
            } catch (e: CancellationException) {
                fileStore.deleteFile(importedFile)
                throw e
            } catch (_: EncryptedPdfException) {
                fileStore.deleteFile(importedFile)
                _uiState.value = CompressionUiState.Idle(error = CompressionUiError.ENCRYPTED_PDF)
            } catch (_: InvalidPdfException) {
                fileStore.deleteFile(importedFile)
                _uiState.value = CompressionUiState.Idle(error = CompressionUiError.INVALID_PDF)
            } catch (e: Throwable) {
                fileStore.deleteFile(importedFile)
                logWarning("Failed to import or inspect PDF (${e.javaClass.simpleName}).")
                _uiState.value = CompressionUiState.Idle(error = CompressionUiError.GENERIC)
            }
        }
    }

    fun onCancelValidating() {
        if (_uiState.value !is CompressionUiState.Validating) return
        importJob?.cancel()
        importJob = null
        cleanupWorkingFiles()
        lastFileSelectedState = null
        _uiState.value = CompressionUiState.Idle()
    }

    fun onPresetSelected(kb: Int) {
        val current = _uiState.value as? CompressionUiState.FileSelected ?: return
        val targetBytes = TargetSizePolicy.toConservativeTargetBytes(
            amount = kb.toDouble(),
            unit = TargetSizeUnit.KB,
        )
        val updated = current.copy(
            selectedPresetKb = kb,
            isCustomTarget = false,
            resolvedTargetBytes = targetBytes,
            customSizeError = null,
            error = null,
        )
        lastFileSelectedState = updated
        _uiState.value = updated
    }

    fun onCustomModeSelected() {
        val current = _uiState.value as? CompressionUiState.FileSelected ?: return
        val validation = validateCustomTarget(current.customInput, current.customUnit)
        val updated = current.copy(
            selectedPresetKb = null,
            isCustomTarget = true,
            resolvedTargetBytes = validation.targetBytes,
            customSizeError = validation.error,
            error = null,
        )
        lastFileSelectedState = updated
        _uiState.value = updated
    }

    fun onCustomInputChanged(raw: String) {
        val current = _uiState.value as? CompressionUiState.FileSelected ?: return
        val validation = validateCustomTarget(raw, current.customUnit)
        val updated = current.copy(
            selectedPresetKb = null,
            isCustomTarget = true,
            customInput = raw,
            resolvedTargetBytes = validation.targetBytes,
            customSizeError = validation.error,
            error = null,
        )
        lastFileSelectedState = updated
        _uiState.value = updated
    }

    fun onCustomUnitChanged(unit: TargetSizeUnit) {
        val current = _uiState.value as? CompressionUiState.FileSelected ?: return
        val validation = validateCustomTarget(current.customInput, unit)
        val updated = current.copy(
            selectedPresetKb = null,
            isCustomTarget = true,
            customUnit = unit,
            resolvedTargetBytes = validation.targetBytes,
            customSizeError = validation.error,
            error = null,
        )
        lastFileSelectedState = updated
        _uiState.value = updated
    }

    fun onApplyCustomTarget(rawInput: String, unit: TargetSizeUnit) {
        val current = _uiState.value as? CompressionUiState.FileSelected ?: return
        val validation = validateCustomTarget(rawInput, unit)
        if (validation.error != null || validation.targetBytes == null) return
        val updated = current.copy(
            selectedPresetKb = null,
            isCustomTarget = true,
            customInput = rawInput,
            customUnit = unit,
            resolvedTargetBytes = validation.targetBytes,
            customSizeError = null,
            error = null,
        )
        lastFileSelectedState = updated
        _uiState.value = updated
    }

    fun onToggleAdvancedOptions() {
        val current = _uiState.value as? CompressionUiState.FileSelected ?: return
        val updated = current.copy(advancedExpanded = !current.advancedExpanded)
        lastFileSelectedState = updated
        _uiState.value = updated
    }

    fun onGrayscaleChanged(enabled: Boolean) {
        val current = _uiState.value as? CompressionUiState.FileSelected ?: return
        val updated = current.copy(grayscaleEnabled = enabled)
        lastFileSelectedState = updated
        _uiState.value = updated
    }

    fun onStartCompression() {
        val current = _uiState.value as? CompressionUiState.FileSelected ?: return
        val targetBytes = current.resolvedTargetBytes
        if (!current.canStartCompression || targetBytes == null) return

        lastFileSelectedState = current.copy(error = null)
        fileStore.deleteFile(activeOutputFile)
        activeOutputFile = null

        _uiState.value = CompressionUiState.Compressing(
            sourceFile = current.sourceFile,
            documentInfo = current.documentInfo,
            targetBytes = targetBytes,
            grayscaleEnabled = current.grayscaleEnabled,
            stage = CompressionStage.VALIDATING,
        )

        compressionJob?.cancel()
        compressionJob = viewModelScope.launch(ioDispatcher) {
            try {
                val result = compressionEngine.compress(
                    request = CompressionRequest(
                        sourceFile = current.sourceFile,
                        targetBytes = targetBytes,
                        grayscale = current.grayscaleEnabled,
                    ),
                    onProgress = { progress ->
                        _uiState.update { state ->
                            if (state is CompressionUiState.Compressing) {
                                state.copy(stage = progress.stage)
                            } else {
                                state
                            }
                        }
                    },
                )

                activeOutputFile = result.outputFile
                _uiState.value = CompressionUiState.ResultReady(
                    sourceFile = current.sourceFile,
                    documentInfo = current.documentInfo,
                    targetBytes = targetBytes,
                    grayscaleEnabled = current.grayscaleEnabled,
                    result = result,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: EncryptedPdfException) {
                _uiState.value = current.copy(error = CompressionUiError.ENCRYPTED_PDF)
            } catch (_: InvalidPdfException) {
                _uiState.value = current.copy(error = CompressionUiError.INVALID_PDF)
            } catch (e: Throwable) {
                logWarning("Compression failed (${e.javaClass.simpleName}).")
                _uiState.value = current.copy(error = CompressionUiError.GENERIC)
            }
        }
    }

    fun onCancelCompression() {
        if (_uiState.value !is CompressionUiState.Compressing) return
        compressionJob?.cancel()
        compressionJob = null
        fileStore.deleteFile(activeOutputFile)
        activeOutputFile = null

        val restored = lastFileSelectedState
        _uiState.value = restored ?: CompressionUiState.Idle()
    }

    fun onOpenPreview() {
        _uiState.update { state ->
            if (state is CompressionUiState.ResultReady) {
                state.copy(isPreviewOpen = true)
            } else {
                state
            }
        }
    }

    fun onClosePreview() {
        _uiState.update { state ->
            if (state is CompressionUiState.ResultReady) {
                state.copy(isPreviewOpen = false)
            } else {
                state
            }
        }
    }

    fun onSaveDestinationPicked(destinationUri: Uri) {
        val current = _uiState.value as? CompressionUiState.ResultReady ?: return
        if (current.isSaving) return

        _uiState.value = current.copy(isSaving = true)
        saveJob?.cancel()
        saveJob = viewModelScope.launch(ioDispatcher) {
            try {
                fileStore.exportToUri(current.result.outputFile, destinationUri)
                _uiState.update { state ->
                    if (state is CompressionUiState.ResultReady) {
                        state.copy(isSaving = false, exportState = ResultExportState.SAVED)
                    } else {
                        state
                    }
                }
                _events.tryEmit(CompressionUiEvent.SaveSucceeded)
            } catch (e: CancellationException) {
                _uiState.update { state ->
                    if (state is CompressionUiState.ResultReady) {
                        state.copy(isSaving = false)
                    } else {
                        state
                    }
                }
                throw e
            } catch (e: Throwable) {
                logWarning("Exporting compressed PDF failed (${e.javaClass.simpleName}).")
                _uiState.update { state ->
                    if (state is CompressionUiState.ResultReady) {
                        state.copy(isSaving = false)
                    } else {
                        state
                    }
                }
                _events.tryEmit(CompressionUiEvent.ErrorOccurred(CompressionUiError.SAVE_FAILED))
            }
        }
    }

    fun onAdjustSettings() {
        val current = _uiState.value as? CompressionUiState.ResultReady ?: return
        saveJob?.cancel()
        saveJob = null
        fileStore.deleteFile(activeOutputFile)
        activeOutputFile = null

        val restored = lastFileSelectedState?.copy(
            sourceFile = current.sourceFile,
            documentInfo = current.documentInfo,
            grayscaleEnabled = current.grayscaleEnabled,
            error = null,
        ) ?: CompressionUiState.FileSelected(
            sourceFile = current.sourceFile,
            documentInfo = current.documentInfo,
            grayscaleEnabled = current.grayscaleEnabled,
        )
        lastFileSelectedState = restored
        _uiState.value = restored
    }

    fun onResultShared(sharedOutputName: String? = null) {
        _uiState.update { state ->
            if (state is CompressionUiState.ResultReady &&
                state.exportState == ResultExportState.UNSAVED &&
                (sharedOutputName.isNullOrBlank() || state.result.outputFile.name == sharedOutputName)
            ) {
                state.copy(exportState = ResultExportState.SHARED_ONLY)
            } else {
                state
            }
        }
    }

    fun onShareFailed() {
        _events.tryEmit(CompressionUiEvent.ErrorOccurred(CompressionUiError.SHARE_FAILED))
    }

    fun onCompressAnother() {
        cancelAllJobs()
        cleanupWorkingFiles()
        lastFileSelectedState = null
        _uiState.value = CompressionUiState.Idle()
    }

    fun onDismissError() {
        _uiState.update { state ->
            when (state) {
                is CompressionUiState.Idle -> state.copy(error = null)
                is CompressionUiState.FileSelected -> state.copy(error = null)
                else -> state
            }
        }
    }

    fun buildSuggestedOutputFileName(displayName: String): String =
        fileStore.buildSuggestedOutputFileName(displayName)

    override fun onCleared() {
        cancelAllJobs()
        cleanupWorkingFiles()
    }

    private fun cancelAllJobs() {
        importJob?.cancel()
        importJob = null
        compressionJob?.cancel()
        compressionJob = null
        saveJob?.cancel()
        saveJob = null
    }

    private fun cleanupWorkingFiles() {
        fileStore.deleteFile(activeOutputFile)
        activeOutputFile = null
        fileStore.deleteFile(activeSourceFile)
        activeSourceFile = null
    }

    private fun selectDefaultPresetKb(sizeBytes: Long): Int =
        if (sizeBytes <= DEFAULT_PRESET_BYTES) FALLBACK_SMALL_PRESET_KB else DEFAULT_PRESET_KB

    private fun validateCustomTarget(
        rawInput: String,
        unit: TargetSizeUnit,
    ): CustomTargetValidation = validateCustomSizeInput(rawInput, unit)

    internal data class CustomTargetValidation(
        val targetBytes: Long?,
        val error: CustomSizeError?,
    )

    companion object {
        private const val TAG = "CompressionViewModel"
        private const val DEFAULT_PRESET_KB = 500
        private const val FALLBACK_SMALL_PRESET_KB = 200
        private const val DEFAULT_PRESET_BYTES = 500_000L
        private const val MAX_CUSTOM_TARGET_BYTES = 1_000_000_000L

        internal fun validateCustomSizeInput(
            rawInput: String,
            unit: TargetSizeUnit,
        ): CustomTargetValidation {
            val trimmed = rawInput.trim()
            if (trimmed.isEmpty()) {
                return CustomTargetValidation(targetBytes = null, error = CustomSizeError.EMPTY)
            }

            val normalized = trimmed.replace(',', '.')
            val amount = normalized.toDoubleOrNull()
            if (amount == null || !amount.isFinite() || amount <= 0.0) {
                return CustomTargetValidation(
                    targetBytes = null,
                    error = CustomSizeError.INVALID_NUMBER,
                )
            }

            val multiplier = when (unit) {
                TargetSizeUnit.KB -> 1_000.0
                TargetSizeUnit.MB -> 1_000_000.0
            }
            val estimatedBytes = amount * multiplier
            if (!estimatedBytes.isFinite() || estimatedBytes > MAX_CUSTOM_TARGET_BYTES.toDouble()) {
                return CustomTargetValidation(targetBytes = null, error = CustomSizeError.TOO_LARGE)
            }

            return try {
                val targetBytes = TargetSizePolicy.toConservativeTargetBytes(amount, unit)
                if (targetBytes > MAX_CUSTOM_TARGET_BYTES) {
                    CustomTargetValidation(targetBytes = null, error = CustomSizeError.TOO_LARGE)
                } else {
                    CustomTargetValidation(targetBytes = targetBytes, error = null)
                }
            } catch (_: InvalidTargetSizeException) {
                CustomTargetValidation(targetBytes = null, error = CustomSizeError.TOO_SMALL)
            }
        }

        fun factory(
            fileStore: PdfFileStore,
            inspector: PdfInspector,
            compressionEngine: PdfCompressionEngine,
            ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
            shareEvents: Flow<String> = ShareCompletionBus.events,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(CompressionViewModel::class.java)) {
                    return CompressionViewModel(
                        fileStore = fileStore,
                        inspector = inspector,
                        compressionEngine = compressionEngine,
                        ioDispatcher = ioDispatcher,
                        shareEvents = shareEvents,
                    ) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}

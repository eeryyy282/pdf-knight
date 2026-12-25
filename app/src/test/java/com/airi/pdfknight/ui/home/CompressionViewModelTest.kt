package com.airi.pdfknight.ui.home

import android.content.Intent
import android.net.StubTestUri
import android.net.Uri
import com.airi.pdfknight.data.pdf.AndroidPdfFileStore
import com.airi.pdfknight.data.pdf.ImportedPdfFile
import com.airi.pdfknight.data.pdf.PdfCompressionEngine
import com.airi.pdfknight.data.pdf.PdfFileStore
import com.airi.pdfknight.data.pdf.PdfInspector
import com.airi.pdfknight.data.pdf.ShareCompletionBus
import com.airi.pdfknight.domain.model.CompressionProgress
import com.airi.pdfknight.domain.model.CompressionRequest
import com.airi.pdfknight.domain.model.CompressionResult
import com.airi.pdfknight.domain.model.CompressionStage
import com.airi.pdfknight.domain.model.CompressionStatus
import com.airi.pdfknight.domain.model.EncryptedPdfException
import com.airi.pdfknight.domain.model.InvalidPdfException
import com.airi.pdfknight.domain.model.PdfDocumentInfo
import com.airi.pdfknight.domain.model.TargetSizeUnit
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CompressionViewModelTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun onPdfPicked_validLargePdf_transitionsThroughValidatingToFileSelectedWith500KbDefault() =
        runTest(testDispatcher) {
            val sourceFile = tempFolder.newFile("source_large.pdf")
            val fileStore = FakePdfFileStore(imported = ImportedPdfFile(sourceFile, "CV_Yulti.pdf"))
            val inspector = FakePdfInspector(
                info = PdfDocumentInfo(
                    displayName = "CV_Yulti.pdf",
                    sizeBytes = 1_800_000L,
                    pageCount = 4,
                ),
            )
            val viewModel = createViewModel(fileStore, inspector, FakeCompressionEngine())
            val observedStates = mutableListOf<CompressionUiState>()
            val collectorJob = launch {
                viewModel.uiState.collect { observedStates.add(it) }
            }

            viewModel.onPdfPicked(createTestUri())
            advanceUntilIdle()
            collectorJob.cancel()

            assertTrue(observedStates.any { it is CompressionUiState.Validating })
            val finalState = viewModel.uiState.value as CompressionUiState.FileSelected
            assertEquals("CV_Yulti.pdf", finalState.documentInfo.displayName)
            assertEquals(500, finalState.selectedPresetKb)
            assertEquals(500_000L, finalState.resolvedTargetBytes)
            assertTrue(finalState.canStartCompression)
        }

    @Test
    fun onPdfPicked_smallPdfUnder500Kb_defaultsTo200KbPreset() = runTest(testDispatcher) {
        val sourceFile = tempFolder.newFile("source_small.pdf")
        val fileStore = FakePdfFileStore(imported = ImportedPdfFile(sourceFile, "Surat.pdf"))
        val inspector = FakePdfInspector(
            info = PdfDocumentInfo(
                displayName = "Surat.pdf",
                sizeBytes = 350_000L,
                pageCount = 2,
            ),
        )
        val viewModel = createViewModel(fileStore, inspector, FakeCompressionEngine())

        viewModel.onPdfPicked(createTestUri())
        advanceUntilIdle()

        val state = viewModel.uiState.value as CompressionUiState.FileSelected
        assertEquals(200, state.selectedPresetKb)
        assertEquals(200_000L, state.resolvedTargetBytes)
        assertFalse(state.isAlreadyWithinTarget)
    }

    @Test
    fun onPdfPicked_encryptedOrInvalidPdf_returnsIdleWithTypedErrorAndDeletesTempFile() =
        runTest(testDispatcher) {
            val encryptedTemp = tempFolder.newFile("locked.pdf")
            val encryptedStore = FakePdfFileStore(ImportedPdfFile(encryptedTemp, "Locked.pdf"))
            val encryptedVm = createViewModel(
                encryptedStore,
                FakePdfInspector(failure = EncryptedPdfException()),
                FakeCompressionEngine(),
            )

            encryptedVm.onPdfPicked(createTestUri())
            advanceUntilIdle()

            assertEquals(
                CompressionUiState.Idle(error = CompressionUiError.ENCRYPTED_PDF),
                encryptedVm.uiState.value,
            )
            assertTrue(encryptedStore.deletedFiles.contains(encryptedTemp))

            val corruptTemp = tempFolder.newFile("corrupt.pdf")
            val corruptStore = FakePdfFileStore(ImportedPdfFile(corruptTemp, "Corrupt.pdf"))
            val corruptVm = createViewModel(
                corruptStore,
                FakePdfInspector(failure = InvalidPdfException()),
                FakeCompressionEngine(),
            )

            corruptVm.onPdfPicked(createTestUri())
            advanceUntilIdle()

            assertEquals(
                CompressionUiState.Idle(error = CompressionUiError.INVALID_PDF),
                corruptVm.uiState.value,
            )
            assertTrue(corruptStore.deletedFiles.contains(corruptTemp))
        }

    @Test
    fun presetAndCustomTargetValidation_handlesIndonesianDecimalsInvalidInputsAndAlreadyWithinTarget() =
        runTest(testDispatcher) {
            val sourceFile = tempFolder.newFile("doc.pdf")
            val fileStore = FakePdfFileStore(ImportedPdfFile(sourceFile, "Dokumen.pdf"))
            val inspector = FakePdfInspector(
                info = PdfDocumentInfo(
                    displayName = "Dokumen.pdf",
                    sizeBytes = 400_000L,
                    pageCount = 3,
                ),
            )
            val viewModel = createViewModel(fileStore, inspector, FakeCompressionEngine())

            viewModel.onPdfPicked(createTestUri())
            advanceUntilIdle()

            viewModel.onPresetSelected(500)
            var state = viewModel.uiState.value as CompressionUiState.FileSelected
            assertTrue(state.isAlreadyWithinTarget)
            assertFalse(state.canStartCompression)

            viewModel.onCustomModeSelected()
            state = viewModel.uiState.value as CompressionUiState.FileSelected
            assertEquals(CustomSizeError.EMPTY, state.customSizeError)
            assertFalse(state.canStartCompression)

            viewModel.onCustomInputChanged("abc")
            state = viewModel.uiState.value as CompressionUiState.FileSelected
            assertEquals(CustomSizeError.INVALID_NUMBER, state.customSizeError)

            viewModel.onCustomInputChanged("5")
            state = viewModel.uiState.value as CompressionUiState.FileSelected
            assertEquals(CustomSizeError.TOO_SMALL, state.customSizeError)

            viewModel.onCustomInputChanged("9999999")
            viewModel.onCustomUnitChanged(TargetSizeUnit.MB)
            state = viewModel.uiState.value as CompressionUiState.FileSelected
            assertEquals(CustomSizeError.TOO_LARGE, state.customSizeError)

            viewModel.onCustomInputChanged("0,35")
            state = viewModel.uiState.value as CompressionUiState.FileSelected
            assertNull(state.customSizeError)
            assertEquals(350_000L, state.resolvedTargetBytes)
            assertTrue(state.canStartCompression)

            viewModel.onCustomUnitChanged(TargetSizeUnit.KB)
            viewModel.onCustomInputChanged("250")
            state = viewModel.uiState.value as CompressionUiState.FileSelected
            assertNull(state.customSizeError)
            assertEquals(250_000L, state.resolvedTargetBytes)
            assertTrue(state.canStartCompression)
        }

    @Test
    fun onStartCompression_reportsAllCompletionStatuses() = runTest(testDispatcher) {
        val statuses = listOf(
            CompressionStatus.TEXT_PRESERVED to 450_000L,
            CompressionStatus.RASTERIZED_EXACT to 480_000L,
            CompressionStatus.BEST_EFFORT_OVER_TARGET to 620_000L,
        )

        for (case in statuses) {
            val status = case.first
            val compressedBytes = case.second
            val sourceFile = tempFolder.newFile("input_${status.name}.pdf")
            val outputFile = tempFolder.newFile("output_${status.name}.pdf")
            val fileStore = FakePdfFileStore(ImportedPdfFile(sourceFile, "Doc.pdf"))
            val inspector = FakePdfInspector(
                PdfDocumentInfo(displayName = "Doc.pdf", sizeBytes = 1_500_000L, pageCount = 5),
            )
            val engine = FakeCompressionEngine(
                result = CompressionResult(
                    outputFile = outputFile,
                    originalBytes = 1_500_000L,
                    compressedBytes = compressedBytes,
                    pageCount = 5,
                    status = status,
                ),
            )
            val viewModel = createViewModel(fileStore, inspector, engine)

            viewModel.onPdfPicked(createTestUri())
            advanceUntilIdle()
            viewModel.onStartCompression()
            advanceUntilIdle()

            val resultState = viewModel.uiState.value as CompressionUiState.ResultReady
            assertEquals(status, resultState.result.status)
            assertEquals(compressedBytes, resultState.result.compressedBytes)
            assertEquals(outputFile, resultState.result.outputFile)
        }
    }

    @Test
    fun onCancelCompression_cancelsEngineAndRestoresFileSelectedWithSettings() =
        runTest(testDispatcher) {
            val sourceFile = tempFolder.newFile("cancel_src.pdf")
            val fileStore = FakePdfFileStore(ImportedPdfFile(sourceFile, "Scan.pdf"))
            val inspector = FakePdfInspector(
                PdfDocumentInfo(displayName = "Scan.pdf", sizeBytes = 2_000_000L, pageCount = 8),
            )
            val engineStarted = CompletableDeferred<Unit>()
            val engineGate = CompletableDeferred<Unit>()
            var engineCancelled = false
            val engine = FakeCompressionEngine(
                onCompress = { _, onProgress ->
                    onProgress(
                        CompressionProgress(
                            stage = CompressionStage.STAGE_1_SMART_OPTIMIZATION,
                            completedUnits = 1,
                            totalUnits = 8,
                        ),
                    )
                    engineStarted.complete(Unit)
                    try {
                        engineGate.await()
                    } finally {
                        engineCancelled = true
                    }
                    error("Should not complete after cancellation")
                },
            )
            val viewModel = createViewModel(fileStore, inspector, engine)

            viewModel.onPdfPicked(createTestUri())
            advanceUntilIdle()
            viewModel.onToggleAdvancedOptions()
            viewModel.onGrayscaleChanged(true)
            viewModel.onPresetSelected(200)
            viewModel.onStartCompression()

            testDispatcher.scheduler.runCurrent()
            engineStarted.await()

            val compressing = viewModel.uiState.value as CompressionUiState.Compressing
            assertEquals(CompressionStage.STAGE_1_SMART_OPTIMIZATION, compressing.stage)

            viewModel.onCancelCompression()
            advanceUntilIdle()

            assertTrue(engineCancelled)
            val restored = viewModel.uiState.value as CompressionUiState.FileSelected
            assertEquals(200, restored.selectedPresetKb)
            assertTrue(restored.grayscaleEnabled)
            assertTrue(restored.advancedExpanded)
        }

    @Test
    fun saveAdjustAndCompressAnother_exportsFileEmitsEventsAndCleansUpTempFiles() =
        runTest(testDispatcher) {
            val sourceFile = tempFolder.newFile("save_src.pdf")
            val outputFile = tempFolder.newFile("save_out.pdf")
            val fileStore = FakePdfFileStore(ImportedPdfFile(sourceFile, "Lamaran.pdf"))
            val inspector = FakePdfInspector(
                PdfDocumentInfo(displayName = "Lamaran.pdf", sizeBytes = 1_200_000L, pageCount = 3),
            )
            val engine = FakeCompressionEngine(
                result = CompressionResult(
                    outputFile = outputFile,
                    originalBytes = 1_200_000L,
                    compressedBytes = 420_000L,
                    pageCount = 3,
                    status = CompressionStatus.TEXT_PRESERVED,
                ),
            )
            val viewModel = createViewModel(fileStore, inspector, engine)
            val events = mutableListOf<CompressionUiEvent>()
            val eventJob = launch { viewModel.events.collect { events.add(it) } }

            viewModel.onPdfPicked(createTestUri())
            advanceUntilIdle()
            viewModel.onStartCompression()
            advanceUntilIdle()

            val destinationUri = createTestUri()
            viewModel.onSaveDestinationPicked(destinationUri)
            advanceUntilIdle()

            assertEquals(1, fileStore.exportedFiles.size)
            assertEquals(outputFile, fileStore.exportedFiles.first().first)
            assertTrue(events.contains(CompressionUiEvent.SaveSucceeded))

            fileStore.exportFailure = IOException("Disk full")
            viewModel.onSaveDestinationPicked(destinationUri)
            advanceUntilIdle()
            assertTrue(
                events.contains(CompressionUiEvent.ErrorOccurred(CompressionUiError.SAVE_FAILED)),
            )

            viewModel.onAdjustSettings()
            assertTrue(viewModel.uiState.value is CompressionUiState.FileSelected)
            assertTrue(fileStore.deletedFiles.contains(outputFile))

            viewModel.onCompressAnother()
            assertEquals(CompressionUiState.Idle(), viewModel.uiState.value)
            assertTrue(fileStore.deletedFiles.contains(sourceFile))

            eventJob.cancel()
        }

    @Test
    fun hasSavedResult_tracksSaveSuccessFailureAndResetsOnNewCompression() =
        runTest(testDispatcher) {
            val sourceFile = tempFolder.newFile("saved_flag_src.pdf")
            val outputFile = tempFolder.newFile("saved_flag_out.pdf")
            val fileStore = FakePdfFileStore(ImportedPdfFile(sourceFile, "Proposal.pdf"))
            val inspector = FakePdfInspector(
                PdfDocumentInfo(displayName = "Proposal.pdf", sizeBytes = 1_500_000L, pageCount = 4),
            )
            val engine = FakeCompressionEngine(
                result = CompressionResult(
                    outputFile = outputFile,
                    originalBytes = 1_500_000L,
                    compressedBytes = 430_000L,
                    pageCount = 4,
                    status = CompressionStatus.TEXT_PRESERVED,
                ),
            )
            val viewModel = createViewModel(fileStore, inspector, engine)

            viewModel.onPdfPicked(createTestUri())
            advanceUntilIdle()
            viewModel.onStartCompression()
            advanceUntilIdle()

            var resultState = viewModel.uiState.value as CompressionUiState.ResultReady
            assertFalse(resultState.hasSavedResult)
            assertEquals(ResultExportState.UNSAVED, resultState.exportState)

            fileStore.exportFailure = IOException("Permission denied")
            viewModel.onSaveDestinationPicked(createTestUri())
            advanceUntilIdle()
            resultState = viewModel.uiState.value as CompressionUiState.ResultReady
            assertFalse(resultState.hasSavedResult)
            assertEquals(ResultExportState.UNSAVED, resultState.exportState)

            fileStore.exportFailure = null
            viewModel.onSaveDestinationPicked(createTestUri())
            advanceUntilIdle()
            resultState = viewModel.uiState.value as CompressionUiState.ResultReady
            assertTrue(resultState.hasSavedResult)
            assertEquals(ResultExportState.SAVED, resultState.exportState)

            viewModel.onAdjustSettings()
            viewModel.onStartCompression()
            advanceUntilIdle()
            resultState = viewModel.uiState.value as CompressionUiState.ResultReady
            assertFalse(resultState.hasSavedResult)
            assertEquals(ResultExportState.UNSAVED, resultState.exportState)
        }

    @Test
    fun onResultShared_transitionsUnsavedToSharedOnly_andAllowsUpgradeToSaved() =
        runTest(testDispatcher) {
            val sourceFile = tempFolder.newFile("shared_src.pdf")
            val outputFile = tempFolder.newFile("shared_out.pdf")
            val fileStore = FakePdfFileStore(ImportedPdfFile(sourceFile, "CV.pdf"))
            val inspector = FakePdfInspector(
                PdfDocumentInfo(displayName = "CV.pdf", sizeBytes = 1_500_000L, pageCount = 2),
            )
            val engine = FakeCompressionEngine(
                result = CompressionResult(
                    outputFile = outputFile,
                    originalBytes = 1_500_000L,
                    compressedBytes = 420_000L,
                    pageCount = 2,
                    status = CompressionStatus.TEXT_PRESERVED,
                ),
            )
            val viewModel = createViewModel(fileStore, inspector, engine)

            viewModel.onPdfPicked(createTestUri())
            advanceUntilIdle()
            viewModel.onStartCompression()
            advanceUntilIdle()

            var resultState = viewModel.uiState.value as CompressionUiState.ResultReady
            assertEquals(ResultExportState.UNSAVED, resultState.exportState)

            viewModel.onResultShared()
            resultState = viewModel.uiState.value as CompressionUiState.ResultReady
            assertEquals(ResultExportState.SHARED_ONLY, resultState.exportState)
            assertFalse(resultState.hasSavedResult)

            viewModel.onSaveDestinationPicked(createTestUri())
            advanceUntilIdle()
            resultState = viewModel.uiState.value as CompressionUiState.ResultReady
            assertEquals(ResultExportState.SAVED, resultState.exportState)
            assertTrue(resultState.hasSavedResult)
        }

    @Test
    fun onResultShared_preservesSavedStateAndNoOpsOutsideResultReady() =
        runTest(testDispatcher) {
            val sourceFile = tempFolder.newFile("saved_share_src.pdf")
            val outputFile = tempFolder.newFile("saved_share_out.pdf")
            val fileStore = FakePdfFileStore(ImportedPdfFile(sourceFile, "Ijazah.pdf"))
            val inspector = FakePdfInspector(
                PdfDocumentInfo(displayName = "Ijazah.pdf", sizeBytes = 1_800_000L, pageCount = 1),
            )
            val engine = FakeCompressionEngine(
                result = CompressionResult(
                    outputFile = outputFile,
                    originalBytes = 1_800_000L,
                    compressedBytes = 380_000L,
                    pageCount = 1,
                    status = CompressionStatus.TEXT_PRESERVED,
                ),
            )
            val viewModel = createViewModel(fileStore, inspector, engine)

            viewModel.onResultShared()
            assertEquals(CompressionUiState.Idle(), viewModel.uiState.value)

            viewModel.onPdfPicked(createTestUri())
            advanceUntilIdle()
            viewModel.onResultShared()
            assertTrue(viewModel.uiState.value is CompressionUiState.FileSelected)

            viewModel.onStartCompression()
            advanceUntilIdle()
            viewModel.onSaveDestinationPicked(createTestUri())
            advanceUntilIdle()
            assertEquals(
                ResultExportState.SAVED,
                (viewModel.uiState.value as CompressionUiState.ResultReady).exportState,
            )

            viewModel.onResultShared()
            val finalState = viewModel.uiState.value as CompressionUiState.ResultReady
            assertEquals(ResultExportState.SAVED, finalState.exportState)
            assertTrue(finalState.hasSavedResult)
        }

    @Test
    fun onCancelValidating_cancelsActiveImportCleansTempFileAndReturnsIdle() =
        runTest(testDispatcher) {
            val sourceFile = tempFolder.newFile("validating_src.pdf")
            val fileStore = FakePdfFileStore(ImportedPdfFile(sourceFile, "Pending.pdf"))
            val inspectStarted = CompletableDeferred<Unit>()
            val inspectGate = CompletableDeferred<Unit>()
            var inspectCancelled = false
            val inspector = FakePdfInspector(
                onInspect = { _, _ ->
                    inspectStarted.complete(Unit)
                    try {
                        inspectGate.await()
                    } finally {
                        inspectCancelled = true
                    }
                    error("Should not complete after cancellation")
                },
            )
            val viewModel = createViewModel(fileStore, inspector, FakeCompressionEngine())

            viewModel.onPdfPicked(createTestUri())
            testDispatcher.scheduler.runCurrent()
            inspectStarted.await()

            val validating = viewModel.uiState.value as CompressionUiState.Validating
            assertEquals("Pending.pdf", validating.displayName)

            viewModel.onCancelValidating()
            advanceUntilIdle()

            assertTrue(inspectCancelled)
            assertTrue(fileStore.deletedFiles.contains(sourceFile))
            assertEquals(CompressionUiState.Idle(), viewModel.uiState.value)
        }

    @Test
    fun onApplyCustomTarget_validKbAndMbUpdatesStateAndIgnoresInvalidInputs() =
        runTest(testDispatcher) {
            val sourceFile = tempFolder.newFile("apply_custom.pdf")
            val fileStore = FakePdfFileStore(ImportedPdfFile(sourceFile, "Proposal.pdf"))
            val inspector = FakePdfInspector(
                info = PdfDocumentInfo(
                    displayName = "Proposal.pdf",
                    sizeBytes = 2_400_000L,
                    pageCount = 6,
                ),
            )
            val viewModel = createViewModel(fileStore, inspector, FakeCompressionEngine())

            viewModel.onPdfPicked(createTestUri())
            advanceUntilIdle()

            viewModel.onApplyCustomTarget("350", TargetSizeUnit.KB)
            var state = viewModel.uiState.value as CompressionUiState.FileSelected
            assertNull(state.selectedPresetKb)
            assertTrue(state.isCustomTarget)
            assertEquals("350", state.customInput)
            assertEquals(TargetSizeUnit.KB, state.customUnit)
            assertEquals(350_000L, state.resolvedTargetBytes)
            assertNull(state.customSizeError)
            assertTrue(state.canStartCompression)

            viewModel.onApplyCustomTarget("1,5", TargetSizeUnit.MB)
            state = viewModel.uiState.value as CompressionUiState.FileSelected
            assertNull(state.selectedPresetKb)
            assertTrue(state.isCustomTarget)
            assertEquals("1,5", state.customInput)
            assertEquals(TargetSizeUnit.MB, state.customUnit)
            assertEquals(1_500_000L, state.resolvedTargetBytes)
            assertNull(state.customSizeError)

            viewModel.onApplyCustomTarget("abc", TargetSizeUnit.KB)
            state = viewModel.uiState.value as CompressionUiState.FileSelected
            assertEquals("1,5", state.customInput)
            assertEquals(TargetSizeUnit.MB, state.customUnit)
            assertEquals(1_500_000L, state.resolvedTargetBytes)

            viewModel.onApplyCustomTarget("5", TargetSizeUnit.KB)
            state = viewModel.uiState.value as CompressionUiState.FileSelected
            assertEquals("1,5", state.customInput)
            assertEquals(1_500_000L, state.resolvedTargetBytes)
        }

    @Test
    fun shareEventsChannel_buffersEmissionBeforeCollectorAttachesAndMarksMatchingResultShared() =
        runTest(testDispatcher) {
            val sourceFile = tempFolder.newFile("buffered_share_src.pdf")
            val outputFile = tempFolder.newFile("buffered_share_out.pdf")
            val fileStore = FakePdfFileStore(ImportedPdfFile(sourceFile, "Laporan.pdf"))
            val inspector = FakePdfInspector(
                PdfDocumentInfo(displayName = "Laporan.pdf", sizeBytes = 1_600_000L, pageCount = 3),
            )
            val engine = FakeCompressionEngine(
                result = CompressionResult(
                    outputFile = outputFile,
                    originalBytes = 1_600_000L,
                    compressedBytes = 410_000L,
                    pageCount = 3,
                    status = CompressionStatus.TEXT_PRESERVED,
                ),
            )
            val shareChannel = Channel<String>(capacity = Channel.CONFLATED)
            val attachCollector = CompletableDeferred<Unit>()
            val shareEvents = flow {
                attachCollector.await()
                emitAll(shareChannel.receiveAsFlow())
            }
            try {
                val viewModel = createViewModel(
                    fileStore = fileStore,
                    inspector = inspector,
                    engine = engine,
                    shareEvents = shareEvents,
                )

                viewModel.onPdfPicked(createTestUri())
                advanceUntilIdle()
                viewModel.onStartCompression()
                advanceUntilIdle()

                var resultState = viewModel.uiState.value as CompressionUiState.ResultReady
                assertEquals(ResultExportState.UNSAVED, resultState.exportState)

                assertTrue(shareChannel.trySend(outputFile.name).isSuccess)
                attachCollector.complete(Unit)
                advanceUntilIdle()

                resultState = viewModel.uiState.value as CompressionUiState.ResultReady
                assertEquals(ResultExportState.SHARED_ONLY, resultState.exportState)
                assertFalse(resultState.hasSavedResult)
            } finally {
                shareChannel.close()
            }
        }

    @Test
    fun shareEvents_ignoresStaleOutputNameFromPreviousCompression() =
        runTest(testDispatcher) {
            val sourceFile = tempFolder.newFile("stale_share_src.pdf")
            val outputFile = tempFolder.newFile("new_output.pdf")
            val fileStore = FakePdfFileStore(ImportedPdfFile(sourceFile, "Baru.pdf"))
            val inspector = FakePdfInspector(
                PdfDocumentInfo(displayName = "Baru.pdf", sizeBytes = 1_600_000L, pageCount = 2),
            )
            val engine = FakeCompressionEngine(
                result = CompressionResult(
                    outputFile = outputFile,
                    originalBytes = 1_600_000L,
                    compressedBytes = 390_000L,
                    pageCount = 2,
                    status = CompressionStatus.TEXT_PRESERVED,
                ),
            )
            val shareChannel = Channel<String>(capacity = Channel.CONFLATED)
            try {
                val viewModel = createViewModel(
                    fileStore = fileStore,
                    inspector = inspector,
                    engine = engine,
                    shareEvents = shareChannel.receiveAsFlow(),
                )

                viewModel.onPdfPicked(createTestUri())
                advanceUntilIdle()
                viewModel.onStartCompression()
                advanceUntilIdle()

                assertTrue(shareChannel.trySend("old_output.pdf").isSuccess)
                advanceUntilIdle()

                val resultState = viewModel.uiState.value as CompressionUiState.ResultReady
                assertEquals(ResultExportState.UNSAVED, resultState.exportState)
                assertFalse(resultState.hasSavedResult)
            } finally {
                shareChannel.close()
            }
        }

    @Test
    fun shareCompletionBus_retainsLatestEventWhenNoCollectorIsAttached() =
        runTest(testDispatcher) {
            ShareCompletionBus.notifyShareTargetChosen("buffered.pdf")
            val received = ShareCompletionBus.events.first()
            assertEquals("buffered.pdf", received)
        }

    private fun createViewModel(
        fileStore: PdfFileStore,
        inspector: PdfInspector,
        engine: PdfCompressionEngine,
        shareEvents: Flow<String> = emptyFlow(),
    ): CompressionViewModel = CompressionViewModel(
        fileStore = fileStore,
        inspector = inspector,
        compressionEngine = engine,
        ioDispatcher = testDispatcher,
        shareEvents = shareEvents,
        logWarning = {},
    )

    private class FakePdfFileStore(
        private val imported: ImportedPdfFile,
    ) : PdfFileStore {
        val deletedFiles = mutableListOf<File>()
        val exportedFiles = mutableListOf<Pair<File, Uri>>()
        var exportFailure: Throwable? = null

        override suspend fun importFromUri(uri: Uri): ImportedPdfFile = imported

        override suspend fun exportToUri(sourceFile: File, destinationUri: Uri) {
            exportFailure?.let { throw it }
            exportedFiles.add(sourceFile to destinationUri)
        }

        override fun createShareIntent(file: File, chooserTitle: String): Intent = Intent()

        override fun buildSuggestedOutputFileName(originalDisplayName: String): String =
            AndroidPdfFileStore.suggestCompressedPdfFileName(originalDisplayName)

        override fun deleteFile(file: File?) {
            if (file != null) {
                deletedFiles.add(file)
            }
        }
    }

    private class FakePdfInspector(
        private val info: PdfDocumentInfo = PdfDocumentInfo("doc.pdf", 1_000_000L, 1),
        private val failure: Throwable? = null,
        private val onInspect: (suspend (File, String) -> PdfDocumentInfo)? = null,
    ) : PdfInspector {
        override suspend fun inspect(file: File, displayName: String): PdfDocumentInfo {
            onInspect?.let { return it(file, displayName) }
            failure?.let { throw it }
            return info
        }
    }

    private class FakeCompressionEngine(
        private val result: CompressionResult? = null,
        private val onCompress: (suspend (CompressionRequest, (CompressionProgress) -> Unit) -> CompressionResult)? = null,
    ) : PdfCompressionEngine {
        override suspend fun compress(
            request: CompressionRequest,
            onProgress: (CompressionProgress) -> Unit,
        ): CompressionResult {
            onCompress?.let { return it(request, onProgress) }
            onProgress(
                CompressionProgress(
                    stage = CompressionStage.STAGE_1_SMART_OPTIMIZATION,
                    completedUnits = 1,
                    totalUnits = 1,
                ),
            )
            return result ?: CompressionResult(
                outputFile = request.sourceFile,
                originalBytes = request.sourceFile.length(),
                compressedBytes = request.targetBytes,
                pageCount = 1,
                status = CompressionStatus.TEXT_PRESERVED,
            )
        }
    }

    private fun createTestUri(): Uri {
        val unsafeClass = Class.forName("sun.misc.Unsafe")
        val field = unsafeClass.getDeclaredField("theUnsafe").apply { isAccessible = true }
        val unsafe = field.get(null)
        return unsafeClass
            .getMethod("allocateInstance", Class::class.java)
            .invoke(unsafe, StubTestUri::class.java) as Uri
    }
}

package com.airi.pdfknight

import android.animation.ValueAnimator
import android.content.ActivityNotFoundException
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.airi.pdfknight.data.pdf.AndroidPdfFileStore
import com.airi.pdfknight.data.pdf.HybridPdfCompressionEngine
import com.airi.pdfknight.data.pdf.PdfBoxPdfInspector
import com.airi.pdfknight.data.pdf.PdfCacheManager
import com.airi.pdfknight.data.pdf.PdfFileStore
import com.airi.pdfknight.data.pdf.ShareCompletionBus
import com.airi.pdfknight.ui.home.CompressionUiEvent
import com.airi.pdfknight.ui.home.CompressionUiState
import com.airi.pdfknight.ui.home.CompressionViewModel
import com.airi.pdfknight.ui.home.HomeScreen
import com.airi.pdfknight.ui.home.toMessageRes
import com.airi.pdfknight.ui.splash.PdfKnightSplashOverlay
import com.airi.pdfknight.ui.theme.PdfKnightTheme
import com.airi.pdfknight.ui.theme.WarmCream
import java.io.File

class MainActivity : ComponentActivity() {

    private val fileStore: PdfFileStore by lazy {
        val cacheManager = PdfCacheManager(applicationContext)
        AndroidPdfFileStore(context = applicationContext, cacheManager = cacheManager)
    }

    private val viewModel: CompressionViewModel by viewModels {
        val cacheManager = PdfCacheManager(applicationContext)
        val inspector = PdfBoxPdfInspector()
        val engine = HybridPdfCompressionEngine(
            cacheManager = cacheManager,
            inspector = inspector,
        )
        CompressionViewModel.factory(
            fileStore = fileStore,
            inspector = inspector,
            compressionEngine = engine,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = Color.Transparent.toArgb(),
                darkScrim = Color.Transparent.toArgb(),
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = Color.Transparent.toArgb(),
                darkScrim = Color.Transparent.toArgb(),
            ),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        setContent {
            var showComposeSplash by rememberSaveable {
                mutableStateOf(
                    (savedInstanceState == null) && ValueAnimator.areAnimatorsEnabled(),
                )
            }
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            val openPdfLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument(),
            ) { uri ->
                if (uri != null) {
                    viewModel.onPdfPicked(uri)
                }
            }

            val savePdfLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument(PDF_MIME_TYPE),
            ) { destinationUri ->
                if (destinationUri != null) {
                    viewModel.onSaveDestinationPicked(destinationUri)
                }
            }

            LaunchedEffect(viewModel, snackbarHostState) {
                viewModel.events.collect { event ->
                    val message = when (event) {
                        CompressionUiEvent.SaveSucceeded ->
                            getString(R.string.snackbar_save_success)
                        is CompressionUiEvent.ErrorOccurred ->
                            getString(event.error.toMessageRes())
                    }
                    snackbarHostState.showSnackbar(message)
                }
            }

            LaunchedEffect(viewModel) {
                ShareCompletionBus.events.collect {
                    viewModel.onResultShared()
                }
            }

            PdfKnightTheme(lightSystemBars = !showComposeSplash) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(WarmCream),
                ) {
                    HomeScreen(
                        uiState = uiState,
                        snackbarHostState = snackbarHostState,
                        onPickPdfClick = {
                            openPdfLauncher.launch(arrayOf(PDF_MIME_TYPE))
                        },
                        onPresetSelected = viewModel::onPresetSelected,
                        onApplyCustomTarget = viewModel::onApplyCustomTarget,
                        onGrayscaleChanged = viewModel::onGrayscaleChanged,
                        onStartCompressionClick = viewModel::onStartCompression,
                        onCancelValidatingClick = viewModel::onCancelValidating,
                        onCancelCompressionClick = viewModel::onCancelCompression,
                        onOpenPreviewClick = viewModel::onOpenPreview,
                        onClosePreviewClick = viewModel::onClosePreview,
                        onSavePdfClick = {
                            val currentState = viewModel.uiState.value as? CompressionUiState.ResultReady
                                ?: return@HomeScreen
                            val suggestedName = viewModel.buildSuggestedOutputFileName(
                                currentState.documentInfo.displayName,
                            )
                            savePdfLauncher.launch(suggestedName)
                        },
                        onSharePdfClick = {
                            val currentState = viewModel.uiState.value as? CompressionUiState.ResultReady
                                ?: return@HomeScreen
                            shareCompressedPdf(currentState.result.outputFile)
                        },
                        onAdjustSettingsClick = viewModel::onAdjustSettings,
                        onCompressAnotherClick = viewModel::onCompressAnother,
                        onDismissError = viewModel::onDismissError,
                        onExitAppClick = { finish() },
                        isEntranceReady = !showComposeSplash,
                    )

                    if (showComposeSplash) {
                        PdfKnightSplashOverlay(
                            onFinished = { showComposeSplash = false },
                        )
                    }
                }
            }
        }
    }

    private fun shareCompressedPdf(outputFile: File) {
        try {
            val chooserIntent = fileStore.createShareIntent(
                file = outputFile,
                chooserTitle = getString(R.string.share_chooser_title),
            )
            startActivity(chooserIntent)
        } catch (_: ActivityNotFoundException) {
            viewModel.onShareFailed()
        } catch (_: Throwable) {
            viewModel.onShareFailed()
        }
    }

    private companion object {
        private const val PDF_MIME_TYPE = "application/pdf"
    }
}

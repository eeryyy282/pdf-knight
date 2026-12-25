package com.airi.pdfknight.ui.home

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airi.pdfknight.R
import com.airi.pdfknight.domain.model.CompressionResult
import com.airi.pdfknight.domain.model.CompressionStage
import com.airi.pdfknight.domain.model.CompressionStatus
import com.airi.pdfknight.domain.model.PdfDocumentInfo
import com.airi.pdfknight.domain.model.TargetSizeUnit
import com.airi.pdfknight.ui.components.RoyalShieldCrownEmblem
import com.airi.pdfknight.ui.preview.PdfPreviewDialog
import com.airi.pdfknight.ui.theme.BlushContainer
import com.airi.pdfknight.ui.theme.BlushTint
import com.airi.pdfknight.ui.theme.DeepCharcoal
import com.airi.pdfknight.ui.theme.OnBlushContainer
import com.airi.pdfknight.ui.theme.OnRoyalRose
import com.airi.pdfknight.ui.theme.PdfKnightButtonShape
import com.airi.pdfknight.ui.theme.PdfKnightCardShape
import com.airi.pdfknight.ui.theme.PdfKnightChipShape
import com.airi.pdfknight.ui.theme.PdfKnightMotion
import com.airi.pdfknight.ui.theme.PdfKnightPickerShape
import com.airi.pdfknight.ui.theme.PdfKnightTheme
import com.airi.pdfknight.ui.theme.RoyalGold
import com.airi.pdfknight.ui.theme.RoyalRose
import com.airi.pdfknight.ui.theme.SoftIvory
import com.airi.pdfknight.ui.theme.WarmCream
import com.airi.pdfknight.ui.theme.WarmSand
import com.airi.pdfknight.ui.theme.WarmSlate
import com.airi.pdfknight.ui.theme.rememberReducedMotionEnabled
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun HomeScreen(
    uiState: CompressionUiState,
    snackbarHostState: SnackbarHostState,
    onPickPdfClick: () -> Unit,
    onPresetSelected: (Int) -> Unit,
    onApplyCustomTarget: (String, TargetSizeUnit) -> Unit,
    onGrayscaleChanged: (Boolean) -> Unit,
    onStartCompressionClick: () -> Unit,
    onCancelValidatingClick: () -> Unit,
    onCancelCompressionClick: () -> Unit,
    onOpenPreviewClick: () -> Unit,
    onClosePreviewClick: () -> Unit,
    onSavePdfClick: () -> Unit,
    onSharePdfClick: () -> Unit,
    onAdjustSettingsClick: () -> Unit,
    onCompressAnotherClick: () -> Unit,
    onDismissError: () -> Unit,
    onExitAppClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEntranceReady: Boolean = true,
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val coroutineScope = rememberCoroutineScope()
    val pressBackAgainMessage = stringResource(R.string.snackbar_press_back_again_exit)
    var pendingConfirmation by remember { mutableStateOf<PendingConfirmation?>(null) }
    var lastIdleBackPressMs by remember { mutableLongStateOf(-IDLE_BACK_EXIT_WINDOW_MS) }

    LaunchedEffect(uiState::class) {
        pendingConfirmation = null
        lastIdleBackPressMs = -IDLE_BACK_EXIT_WINDOW_MS
    }

    BackHandler(
        enabled = isEntranceReady &&
            pendingConfirmation == null &&
            !(uiState is CompressionUiState.ResultReady && uiState.isPreviewOpen),
    ) {
        when (uiState) {
            is CompressionUiState.Validating -> onCancelValidatingClick()
            is CompressionUiState.FileSelected -> {
                pendingConfirmation = PendingConfirmation.LEAVE_FILE_SELECTED
            }
            is CompressionUiState.Compressing -> {
                pendingConfirmation = PendingConfirmation.CANCEL_COMPRESSION
            }
            is CompressionUiState.ResultReady -> {
                if (uiState.exportState == ResultExportState.SAVED) {
                    onAdjustSettingsClick()
                } else {
                    pendingConfirmation = PendingConfirmation.ADJUST_TARGET_FROM_RESULT
                }
            }
            is CompressionUiState.Idle -> {
                val now = SystemClock.uptimeMillis()
                if (now - lastIdleBackPressMs <= IDLE_BACK_EXIT_WINDOW_MS) {
                    onExitAppClick()
                } else {
                    lastIdleBackPressMs = now
                    coroutineScope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(pressBackAgainMessage)
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { HomeTopBar() },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WarmCream)
                    .navigationBarsPadding(),
                contentAlignment = Alignment.Center,
            ) {
                KnightWatermarkFooter()
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = PdfKnightButtonShape,
                    containerColor = DeepCharcoal,
                    contentColor = SoftIvory,
                )
            }
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState,
            contentKey = { state -> state::class },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            transitionSpec = {
                if (reducedMotion) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    fadeIn(
                        animationSpec = tween(
                            durationMillis = 220,
                            easing = FastOutSlowInEasing,
                        ),
                    ) togetherWith fadeOut(
                        animationSpec = tween(
                            durationMillis = 160,
                            easing = FastOutSlowInEasing,
                        ),
                    )
                }
            },
            label = "home_ui_state_transition",
        ) { state ->
            when (state) {
                is CompressionUiState.Idle -> IdleHomeContent(
                    error = state.error,
                    isEntranceReady = isEntranceReady,
                    reducedMotion = reducedMotion,
                    onPickPdfClick = onPickPdfClick,
                    onDismissError = onDismissError,
                )
                is CompressionUiState.Validating -> ValidatingContent(
                    displayName = state.displayName,
                    reducedMotion = reducedMotion,
                )
                is CompressionUiState.FileSelected -> FileSelectedContent(
                    state = state,
                    onChangeFileClick = onPickPdfClick,
                    onPresetSelected = onPresetSelected,
                    onApplyCustomTarget = onApplyCustomTarget,
                    onGrayscaleChanged = onGrayscaleChanged,
                    onStartCompressionClick = onStartCompressionClick,
                    onDismissError = onDismissError,
                )
                is CompressionUiState.Compressing -> CompressingContent(
                    state = state,
                    onCancelClick = {
                        pendingConfirmation = PendingConfirmation.CANCEL_COMPRESSION
                    },
                )
                is CompressionUiState.ResultReady -> ResultReadyContent(
                    state = state,
                    onSavePdfClick = onSavePdfClick,
                    onOpenPreviewClick = onOpenPreviewClick,
                    onSharePdfClick = onSharePdfClick,
                    onAdjustSettingsClick = {
                        if (state.exportState == ResultExportState.SAVED) {
                            onAdjustSettingsClick()
                        } else {
                            pendingConfirmation = PendingConfirmation.ADJUST_TARGET_FROM_RESULT
                        }
                    },
                    onCompressAnotherClick = {
                        if (state.exportState == ResultExportState.SAVED) {
                            onCompressAnotherClick()
                        } else {
                            pendingConfirmation = PendingConfirmation.COMPRESS_ANOTHER_FROM_RESULT
                        }
                    },
                )
            }
        }

        if (uiState is CompressionUiState.ResultReady && uiState.isPreviewOpen) {
            PdfPreviewDialog(
                pdfFile = uiState.result.outputFile,
                pageCount = uiState.result.pageCount,
                onDismiss = onClosePreviewClick,
            )
        }

        val activeConfirmation = pendingConfirmation
        if (activeConfirmation != null) {
            val exportState = (uiState as? CompressionUiState.ResultReady)?.exportState
                ?: ResultExportState.UNSAVED
            KnightConfirmationSheet(
                pending = activeConfirmation,
                exportState = exportState,
                onDismiss = { pendingConfirmation = null },
                onPrimaryAction = {
                    val needsSaveFirst = exportState != ResultExportState.SAVED &&
                        (activeConfirmation == PendingConfirmation.ADJUST_TARGET_FROM_RESULT ||
                            activeConfirmation == PendingConfirmation.COMPRESS_ANOTHER_FROM_RESULT)
                    pendingConfirmation = null
                    if (needsSaveFirst) {
                        onSavePdfClick()
                    }
                },
                onSecondaryConfirm = {
                    pendingConfirmation = null
                    when (activeConfirmation) {
                        PendingConfirmation.LEAVE_FILE_SELECTED,
                        PendingConfirmation.COMPRESS_ANOTHER_FROM_RESULT -> onCompressAnotherClick()
                        PendingConfirmation.CANCEL_COMPRESSION -> onCancelCompressionClick()
                        PendingConfirmation.ADJUST_TARGET_FROM_RESULT -> onAdjustSettingsClick()
                    }
                },
            )
        }
    }
}

private const val IDLE_BACK_EXIT_WINDOW_MS = 2000L

@Composable
private fun IdleHomeContent(
    error: CompressionUiError?,
    isEntranceReady: Boolean,
    reducedMotion: Boolean,
    onPickPdfClick: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val skipEntrance = reducedMotion || LocalInspectionMode.current

    val pickerProgress = remember { Animatable(if (skipEntrance) 1f else 0f) }
    val infoProgress = remember { Animatable(if (skipEntrance) 1f else 0f) }

    LaunchedEffect(isEntranceReady, skipEntrance) {
        if (skipEntrance) {
            pickerProgress.snapTo(1f)
            infoProgress.snapTo(1f)
        } else if (isEntranceReady) {
            val mediumSpec = tween<Float>(
                durationMillis = PdfKnightMotion.MEDIUM_DURATION_MS,
                easing = FastOutSlowInEasing,
            )
            launch { pickerProgress.animateTo(targetValue = 1f, animationSpec = mediumSpec) }
            launch {
                delay(PdfKnightMotion.STAGGER_DELAY_MS.milliseconds)
                infoProgress.animateTo(targetValue = 1f, animationSpec = mediumSpec)
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            if (error != null) {
                ErrorBannerCard(
                    error = error,
                    onDismiss = onDismissError,
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            DocumentPickerSurface(
                onClick = onPickPdfClick,
                entranceProgress = pickerProgress.value,
                reducedMotion = reducedMotion,
            )

            Spacer(modifier = Modifier.height(16.dp))

            HomeFeatureCardRow(
                modifier = Modifier.graphicsLayer {
                    val progress = infoProgress.value
                    alpha = progress
                    translationY = (1f - progress) * 12.dp.toPx()
                },
            )
        }
    }
}

@Composable
private fun ValidatingContent(
    displayName: String?,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val idleMotionActive = !reducedMotion && !LocalInspectionMode.current
    val floatDp: State<Float> = if (idleMotionActive) {
        val infiniteTransition = rememberInfiniteTransition(label = "validating_gemooww_float")
        infiniteTransition.animateFloat(
            initialValue = -2.5f,
            targetValue = 2.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = PdfKnightMotion.IDLE_FLOAT_DURATION_MS,
                    easing = EaseInOutSine,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "validating_float_dp",
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = PdfKnightPickerShape,
                color = SoftIvory,
                shadowElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .background(color = BlushTint, shape = CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.gemooww_setup),
                            contentDescription = stringResource(R.string.cd_gemooww_mascot),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(88.dp)
                                .graphicsLayer {
                                    if (idleMotionActive) {
                                        translationY = floatDp.value.dp.toPx()
                                    }
                                },
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(6.dp)
                            .clip(CircleShape),
                        color = RoyalRose,
                        trackColor = BlushContainer,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.status_validating_pdf),
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepCharcoal,
                        textAlign = TextAlign.Center,
                    )
                    if (!displayName.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(modifier: Modifier = Modifier) {
    TopAppBar(
        modifier = modifier.fillMaxWidth(),
        expandedHeight = 76.dp,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = WarmCream,
            titleContentColor = DeepCharcoal,
        ),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 12.dp),
            ) {
                Surface(
                    modifier = Modifier.size(42.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = BlushContainer,
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        RoyalShieldCrownEmblem(
                            modifier = Modifier.size(30.dp),
                            shieldFillColor = SoftIvory,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 21.sp,
                            lineHeight = 25.sp,
                        ),
                        color = DeepCharcoal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.home_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
    )
}

@Composable
private fun DocumentPickerSurface(
    onClick: () -> Unit,
    entranceProgress: Float,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val idleMotionActive = !reducedMotion && !LocalInspectionMode.current
    val idleFloatDp: State<Float>
    val idleRingProgress: State<Float>
    if (idleMotionActive) {
        val infiniteTransition = rememberInfiniteTransition(label = "picker_idle_motion")
        idleFloatDp = infiniteTransition.animateFloat(
            initialValue = -2.5f,
            targetValue = 2.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = PdfKnightMotion.IDLE_FLOAT_DURATION_MS,
                    easing = EaseInOutSine,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "picker_idle_float",
        )
        idleRingProgress = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = PdfKnightMotion.IDLE_RING_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "picker_idle_ring",
        )
    } else {
        idleFloatDp = remember { mutableFloatStateOf(0f) }
        idleRingProgress = remember { mutableFloatStateOf(0f) }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (!reducedMotion && isPressed) PdfKnightMotion.PRESS_SCALE_CARD else 1f,
        animationSpec = tween(
            durationMillis = PdfKnightMotion.SHORT_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "picker_press_scale",
    )
    val shadowElevation by animateDpAsState(
        targetValue = if (!reducedMotion && isPressed) 1.dp else 3.dp,
        animationSpec = tween(
            durationMillis = PdfKnightMotion.SHORT_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "picker_shadow_elevation",
    )
    val surfaceColor by animateColorAsState(
        targetValue = if (isPressed) BlushTint else SoftIvory,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else PdfKnightMotion.SHORT_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "picker_surface_color",
    )

    val presetResIds = remember {
        listOf(
            R.string.home_preset_200kb,
            R.string.home_preset_500kb,
            R.string.home_preset_1mb,
            R.string.home_preset_2mb,
        )
    }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = entranceProgress
                translationY = (1f - entranceProgress) * 12.dp.toPx()
                scaleX = pressScale
                scaleY = pressScale
            },
        shape = PdfKnightPickerShape,
        color = surfaceColor,
        shadowElevation = shadowElevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.size(108.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (idleMotionActive) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val progress = idleRingProgress.value
                        val minRadiusPx = 44.dp.toPx()
                        val maxRadiusPx = 54.dp.toPx() - 0.5.dp.toPx()
                        val radiusPx = minRadiusPx + ((maxRadiusPx - minRadiusPx) * progress)
                        val alpha = 0.20f * (1f - progress)
                        if (alpha > 0f) {
                            drawCircle(
                                color = RoyalRose.copy(alpha = alpha),
                                radius = radiusPx,
                                style = Stroke(width = 1.dp.toPx()),
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .background(color = BlushTint, shape = CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.gemooww_idle),
                        contentDescription = stringResource(R.string.cd_gemooww_mascot),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(82.dp)
                            .graphicsLayer {
                                if (idleMotionActive) {
                                    translationY = idleFloatDp.value.dp.toPx()
                                }
                            },
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.home_card_title),
                style = MaterialTheme.typography.titleLarge,
                color = DeepCharcoal,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.home_card_description),
                style = MaterialTheme.typography.bodyMedium,
                color = WarmSlate,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(20.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                presetResIds.forEach { presetResId ->
                    Surface(
                        shape = PdfKnightChipShape,
                        color = BlushTint,
                    ) {
                        Text(
                            text = stringResource(presetResId),
                            style = MaterialTheme.typography.labelSmall,
                            color = OnBlushContainer,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .fillMaxWidth()
                    .heightIn(min = 54.dp),
                shape = PdfKnightButtonShape,
                color = RoyalRose,
                contentColor = OnRoyalRose,
                shadowElevation = shadowElevation,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    DocumentPlusGlyph(
                        tint = OnRoyalRose,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.btn_pick_pdf),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeFeatureCardRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TonalFeatureCard(
            title = stringResource(R.string.home_feature_target_title),
            description = stringResource(R.string.home_feature_target_short),
            glyph = {
                TargetPrecisionGlyph(
                    tint = RoyalGold,
                    modifier = Modifier.size(22.dp),
                )
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
        TonalFeatureCard(
            title = stringResource(R.string.home_feature_offline_title),
            description = stringResource(R.string.home_feature_offline_short),
            glyph = {
                OfflineShieldGlyph(
                    tint = RoyalGold,
                    modifier = Modifier.size(22.dp),
                )
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
    }
}

@Composable
private fun TonalFeatureCard(
    title: String,
    description: String,
    glyph: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = PdfKnightCardShape,
        color = WarmSand,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            glyph()
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = DeepCharcoal,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = WarmSlate,
            )
        }
    }
}

@Composable
private fun DocumentPlusGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val stroke = Stroke(
            width = 1.75.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        val documentPath = Path().apply {
            moveTo(5.5f * sx, 4.8f * sy)
            quadraticTo(5.5f * sx, 3.2f * sy, 7.1f * sx, 3.2f * sy)
            lineTo(14.2f * sx, 3.2f * sy)
            lineTo(18.5f * sx, 7.5f * sy)
            lineTo(18.5f * sx, 19.2f * sy)
            quadraticTo(18.5f * sx, 20.8f * sy, 16.9f * sx, 20.8f * sy)
            lineTo(7.1f * sx, 20.8f * sy)
            quadraticTo(5.5f * sx, 20.8f * sy, 5.5f * sx, 19.2f * sy)
            close()
        }

        val foldCreasePath = Path().apply {
            moveTo(14.2f * sx, 3.2f * sy)
            lineTo(14.2f * sx, 6.3f * sy)
            quadraticTo(14.2f * sx, 7.5f * sy, 15.4f * sx, 7.5f * sy)
            lineTo(18.5f * sx, 7.5f * sy)
        }

        drawPath(path = documentPath, color = tint, style = stroke)
        drawPath(path = foldCreasePath, color = tint, style = stroke)

        drawLine(
            color = tint,
            start = Offset(9.2f * sx, 14.2f * sy),
            end = Offset(14.8f * sx, 14.2f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(12.0f * sx, 11.4f * sy),
            end = Offset(12.0f * sx, 17.0f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun TargetPrecisionGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val stroke = Stroke(
            width = 1.75.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        drawCircle(
            color = tint,
            radius = 7.2f * sx,
            center = Offset(12f * sx, 12f * sy),
            style = stroke,
        )
        drawCircle(
            color = tint,
            radius = 2.0f * sx,
            center = Offset(12f * sx, 12f * sy),
        )
        drawLine(
            color = tint,
            start = Offset(12f * sx, 2.2f * sy),
            end = Offset(12f * sx, 5.2f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(12f * sx, 18.8f * sy),
            end = Offset(12f * sx, 21.8f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(2.2f * sx, 12f * sy),
            end = Offset(5.2f * sx, 12f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(18.8f * sx, 12f * sy),
            end = Offset(21.8f * sx, 12f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun OfflineShieldGlyph(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val stroke = Stroke(
            width = 1.75.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        val shieldPath = Path().apply {
            moveTo(12f * sx, 3.0f * sy)
            lineTo(19f * sx, 6.0f * sy)
            lineTo(19f * sx, 11.6f * sy)
            cubicTo(
                19f * sx, 16.4f * sy,
                16f * sx, 19.4f * sy,
                12f * sx, 21.2f * sy,
            )
            cubicTo(
                8f * sx, 19.4f * sy,
                5f * sx, 16.4f * sy,
                5f * sx, 11.6f * sy,
            )
            lineTo(5f * sx, 6.0f * sy)
            close()
        }

        val checkPath = Path().apply {
            moveTo(9.2f * sx, 12.2f * sy)
            lineTo(11.2f * sx, 14.2f * sy)
            lineTo(15.2f * sx, 10.0f * sy)
        }

        drawPath(path = shieldPath, color = tint, style = stroke)
        drawPath(path = checkPath, color = tint, style = stroke)
    }
}

@Composable
private fun HomeScreenPreviewShell(uiState: CompressionUiState) {
    PdfKnightTheme {
        HomeScreen(
            uiState = uiState,
            snackbarHostState = remember { SnackbarHostState() },
            onPickPdfClick = {},
            onPresetSelected = {},
            onApplyCustomTarget = { _, _ -> },
            onGrayscaleChanged = {},
            onStartCompressionClick = {},
            onCancelValidatingClick = {},
            onCancelCompressionClick = {},
            onOpenPreviewClick = {},
            onClosePreviewClick = {},
            onSavePdfClick = {},
            onSharePdfClick = {},
            onAdjustSettingsClick = {},
            onCompressAnotherClick = {},
            onDismissError = {},
            onExitAppClick = {},
        )
    }
}

@Preview(name = "Home Idle", showBackground = true)
@Composable
private fun HomeIdlePreview() {
    HomeScreenPreviewShell(uiState = CompressionUiState.Idle())
}

@Preview(name = "Home File Selected", showBackground = true)
@Composable
private fun HomeFileSelectedPreview() {
    HomeScreenPreviewShell(
        uiState = CompressionUiState.FileSelected(
            sourceFile = File("Lamaran Kerja Yulti.pdf"),
            documentInfo = PdfDocumentInfo(
                displayName = "Lamaran Kerja Yulti.pdf",
                sizeBytes = 2_450_000L,
                pageCount = 6,
            ),
            selectedPresetKb = 500,
            resolvedTargetBytes = 500_000L,
        ),
    )
}

@Preview(name = "Home Compressing", showBackground = true)
@Composable
private fun HomeCompressingPreview() {
    HomeScreenPreviewShell(
        uiState = CompressionUiState.Compressing(
            sourceFile = File("Lamaran Kerja Yulti.pdf"),
            documentInfo = PdfDocumentInfo(
                displayName = "Lamaran Kerja Yulti.pdf",
                sizeBytes = 2_450_000L,
                pageCount = 6,
            ),
            targetBytes = 500_000L,
            grayscaleEnabled = false,
            stage = CompressionStage.STAGE_1_SMART_OPTIMIZATION,
        ),
    )
}

@Preview(name = "Home Result Ready", showBackground = true)
@Composable
private fun HomeResultReadyPreview() {
    HomeScreenPreviewShell(
        uiState = CompressionUiState.ResultReady(
            sourceFile = File("Lamaran Kerja Yulti.pdf"),
            documentInfo = PdfDocumentInfo(
                displayName = "Lamaran Kerja Yulti.pdf",
                sizeBytes = 2_450_000L,
                pageCount = 6,
            ),
            targetBytes = 500_000L,
            grayscaleEnabled = false,
            result = CompressionResult(
                outputFile = File("Lamaran Kerja Yulti_compressed.pdf"),
                originalBytes = 2_450_000L,
                compressedBytes = 468_000L,
                pageCount = 6,
                status = CompressionStatus.TEXT_PRESERVED,
            ),
        ),
    )
}

@Preview(name = "Home Result Best Effort", showBackground = true)
@Composable
private fun HomeResultBestEffortPreview() {
    HomeScreenPreviewShell(
        uiState = CompressionUiState.ResultReady(
            sourceFile = File("Lamaran Kerja Yulti.pdf"),
            documentInfo = PdfDocumentInfo(
                displayName = "Lamaran Kerja Yulti.pdf",
                sizeBytes = 2_450_000L,
                pageCount = 6,
            ),
            targetBytes = 200_000L,
            grayscaleEnabled = false,
            exportState = ResultExportState.UNSAVED,
            result = CompressionResult(
                outputFile = File("Lamaran Kerja Yulti_compressed.pdf"),
                originalBytes = 2_450_000L,
                compressedBytes = 312_000L,
                pageCount = 6,
                status = CompressionStatus.BEST_EFFORT_OVER_TARGET,
            ),
        ),
    )
}

@Preview(name = "Home Result Shared", showBackground = true)
@Composable
private fun HomeResultSharedPreview() {
    HomeScreenPreviewShell(
        uiState = CompressionUiState.ResultReady(
            sourceFile = File("Lamaran Kerja Yulti.pdf"),
            documentInfo = PdfDocumentInfo(
                displayName = "Lamaran Kerja Yulti.pdf",
                sizeBytes = 2_450_000L,
                pageCount = 6,
            ),
            targetBytes = 500_000L,
            grayscaleEnabled = false,
            exportState = ResultExportState.SHARED_ONLY,
            result = CompressionResult(
                outputFile = File("Lamaran Kerja Yulti_compressed.pdf"),
                originalBytes = 2_450_000L,
                compressedBytes = 468_000L,
                pageCount = 6,
                status = CompressionStatus.TEXT_PRESERVED,
            ),
        ),
    )
}

@Preview(name = "Home Result Saved", showBackground = true)
@Composable
private fun HomeResultSavedPreview() {
    HomeScreenPreviewShell(
        uiState = CompressionUiState.ResultReady(
            sourceFile = File("Lamaran Kerja Yulti.pdf"),
            documentInfo = PdfDocumentInfo(
                displayName = "Lamaran Kerja Yulti.pdf",
                sizeBytes = 2_450_000L,
                pageCount = 6,
            ),
            targetBytes = 500_000L,
            grayscaleEnabled = false,
            exportState = ResultExportState.SAVED,
            result = CompressionResult(
                outputFile = File("Lamaran Kerja Yulti_compressed.pdf"),
                originalBytes = 2_450_000L,
                compressedBytes = 468_000L,
                pageCount = 6,
                status = CompressionStatus.TEXT_PRESERVED,
            ),
        ),
    )
}

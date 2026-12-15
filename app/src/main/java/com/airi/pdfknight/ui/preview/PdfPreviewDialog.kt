package com.airi.pdfknight.ui.preview

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.core.graphics.createBitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.airi.pdfknight.R
import com.airi.pdfknight.ui.home.CloseCrossGlyph
import com.airi.pdfknight.ui.theme.CrimsonError
import com.airi.pdfknight.ui.theme.DeepCharcoal
import com.airi.pdfknight.ui.theme.PdfKnightButtonShape
import com.airi.pdfknight.ui.theme.PdfKnightCardShape
import com.airi.pdfknight.ui.theme.RoyalRose
import com.airi.pdfknight.ui.theme.SoftIvory
import com.airi.pdfknight.ui.theme.WarmCream
import com.airi.pdfknight.ui.theme.WarmSand
import com.airi.pdfknight.ui.theme.WarmSlate
import com.airi.pdfknight.ui.theme.withTabularNumerals
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

private const val MIN_PREVIEW_ZOOM = 1f
private const val DOUBLE_TAP_PREVIEW_ZOOM = 2.5f
private const val MAX_PREVIEW_ZOOM = 4f
private const val MAX_RENDER_DIMENSION_PX = 2048

@Composable
internal fun PdfPreviewDialog(
    pdfFile: File,
    pageCount: Int,
    onDismiss: () -> Unit,
) {
    val safeInitialPages = pageCount.coerceAtLeast(1)
    var totalPages by remember(pdfFile) { mutableIntStateOf(safeInitialPages) }
    var currentPage by rememberSaveable(pdfFile.absolutePath) { mutableIntStateOf(0) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isRendering by remember { mutableStateOf(true) }
    var renderFailed by remember { mutableStateOf(false) }

    var scale by remember { mutableFloatStateOf(MIN_PREVIEW_ZOOM) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(currentPage) {
        scale = MIN_PREVIEW_ZOOM
        offset = Offset.Zero
    }

    DisposableEffect(renderedBitmap) {
        val bitmapToRelease = renderedBitmap
        onDispose {
            bitmapToRelease?.recycle()
        }
    }

    LaunchedEffect(pdfFile) {
        withContext(Dispatchers.IO) {
            var pfd: ParcelFileDescriptor? = null
            var renderer: PdfRenderer? = null
            try {
                pfd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
                renderer = PdfRenderer(pfd)
                val openedPageCount = renderer.pageCount.coerceAtLeast(1)
                withContext(Dispatchers.Main) {
                    totalPages = openedPageCount
                    if (currentPage >= openedPageCount) {
                        currentPage = openedPageCount - 1
                    }
                }

                snapshotFlow {
                    PreviewRenderRequest(
                        pageIndex = currentPage,
                        widthPx = viewportSize.width,
                        heightPx = viewportSize.height,
                    )
                }
                    .distinctUntilChanged()
                    .collectLatest { request ->
                        if (request.widthPx <= 0 || request.heightPx <= 0) return@collectLatest
                        withContext(Dispatchers.Main) {
                            isRendering = true
                            renderFailed = false
                        }
                        val clampedIndex = request.pageIndex.coerceIn(0, openedPageCount - 1)
                        val bitmap = renderPageBitmap(
                            renderer = renderer,
                            pageIndex = clampedIndex,
                            viewportWidthPx = request.widthPx,
                            viewportHeightPx = request.heightPx,
                        )
                        withContext(Dispatchers.Main) {
                            renderedBitmap = bitmap
                            isRendering = false
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                withContext(Dispatchers.Main) {
                    renderFailed = true
                    isRendering = false
                }
            } finally {
                try {
                    renderer?.close()
                } catch (_: Exception) {
                    // Best-effort resource cleanup.
                }
                try {
                    pfd?.close()
                } catch (_: Exception) {
                    // Best-effort resource cleanup.
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = WarmCream,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding(),
            ) {
                PreviewTopBar(
                    currentPage = currentPage,
                    totalPages = totalPages,
                    onDismiss = onDismiss,
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(PdfKnightCardShape)
                        .background(WarmSand)
                        .onSizeChanged { viewportSize = it }
                        .pointerInput(currentPage, viewportSize) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (scale > MIN_PREVIEW_ZOOM + 0.05f) {
                                        scale = MIN_PREVIEW_ZOOM
                                        offset = Offset.Zero
                                    } else {
                                        scale = DOUBLE_TAP_PREVIEW_ZOOM
                                    }
                                },
                            )
                        }
                        .pointerInput(currentPage, viewportSize) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val nextScale = (scale * zoom).coerceIn(
                                    MIN_PREVIEW_ZOOM,
                                    MAX_PREVIEW_ZOOM,
                                )
                                scale = nextScale
                                if (nextScale <= MIN_PREVIEW_ZOOM) {
                                    offset = Offset.Zero
                                } else {
                                    val maxX = (viewportSize.width * (nextScale - 1f)) / 2f
                                    val maxY = (viewportSize.height * (nextScale - 1f)) / 2f
                                    val nextOffset = offset + pan
                                    offset = Offset(
                                        x = nextOffset.x.coerceIn(-maxX, maxX),
                                        y = nextOffset.y.coerceIn(-maxY, maxY),
                                    )
                                }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    val bitmap = renderedBitmap
                    when {
                        renderFailed -> {
                            Text(
                                text = stringResource(R.string.error_generic),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CrimsonError,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(24.dp),
                            )
                        }
                        bitmap != null -> {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = stringResource(
                                    R.string.preview_page_counter,
                                    currentPage + 1,
                                    totalPages,
                                ),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp)
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                        translationX = offset.x
                                        translationY = offset.y
                                    },
                            )
                        }
                    }

                    if (isRendering) {
                        Surface(
                            shape = CircleShape,
                            color = SoftIvory.copy(alpha = 0.92f),
                            shadowElevation = 2.dp,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .size(28.dp),
                                color = RoyalRose,
                                strokeWidth = 2.5.dp,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.preview_zoom_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmSlate,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )

                PreviewBottomPager(
                    currentPage = currentPage,
                    totalPages = totalPages,
                    onPreviousClick = {
                        if (currentPage > 0) currentPage -= 1
                    },
                    onNextClick = {
                        if (currentPage < totalPages - 1) currentPage += 1
                    },
                )
            }
        }
    }
}

@Composable
private fun PreviewTopBar(
    currentPage: Int,
    totalPages: Int,
    onDismiss: () -> Unit,
) {
    val closeDescription = stringResource(R.string.cd_close_preview)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.preview_title),
                style = MaterialTheme.typography.titleLarge,
                color = DeepCharcoal,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(
                    R.string.preview_page_counter,
                    currentPage + 1,
                    totalPages,
                ),
                style = MaterialTheme.typography.bodySmall.withTabularNumerals(),
                color = WarmSlate,
            )
        }

        Surface(
            onClick = onDismiss,
            shape = CircleShape,
            color = WarmSand,
            modifier = Modifier
                .size(48.dp)
                .semantics {
                    role = Role.Button
                    contentDescription = closeDescription
                },
        ) {
            Box(contentAlignment = Alignment.Center) {
                CloseCrossGlyph(
                    tint = DeepCharcoal,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun PreviewBottomPager(
    currentPage: Int,
    totalPages: Int,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
) {
    val prevDescription = stringResource(R.string.cd_previous_page)
    val nextDescription = stringResource(R.string.cd_next_page)
    val hasPrev = currentPage > 0
    val hasNext = currentPage < totalPages - 1

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            onClick = onPreviousClick,
            enabled = hasPrev,
            shape = PdfKnightButtonShape,
            color = WarmSand,
            modifier = Modifier
                .size(48.dp)
                .semantics {
                    role = Role.Button
                    contentDescription = prevDescription
                },
        ) {
            Box(contentAlignment = Alignment.Center) {
                ChevronHorizontalGlyph(
                    tint = if (hasPrev) DeepCharcoal else WarmSlate.copy(alpha = 0.45f),
                    pointLeft = true,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Text(
            text = stringResource(
                R.string.preview_page_counter,
                currentPage + 1,
                totalPages,
            ),
            style = MaterialTheme.typography.labelLarge.withTabularNumerals(),
            color = DeepCharcoal,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )

        Surface(
            onClick = onNextClick,
            enabled = hasNext,
            shape = PdfKnightButtonShape,
            color = WarmSand,
            modifier = Modifier
                .size(48.dp)
                .semantics {
                    role = Role.Button
                    contentDescription = nextDescription
                },
        ) {
            Box(contentAlignment = Alignment.Center) {
                ChevronHorizontalGlyph(
                    tint = if (hasNext) DeepCharcoal else WarmSlate.copy(alpha = 0.45f),
                    pointLeft = false,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun ChevronHorizontalGlyph(
    tint: Color,
    pointLeft: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val strokeWidth = 2.dp.toPx()
        val tipX = if (pointLeft) 9f * sx else 15f * sx
        val tailX = if (pointLeft) 15f * sx else 9f * sx
        drawLine(
            color = tint,
            start = Offset(tailX, 6f * sy),
            end = Offset(tipX, 12f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(tipX, 12f * sy),
            end = Offset(tailX, 18f * sy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}

private fun renderPageBitmap(
    renderer: PdfRenderer,
    pageIndex: Int,
    viewportWidthPx: Int,
    viewportHeightPx: Int,
): Bitmap {
    renderer.openPage(pageIndex).use { page ->
        val pageWidth = page.width.toFloat().coerceAtLeast(1f)
        val pageHeight = page.height.toFloat().coerceAtLeast(1f)

        val targetScale = minOf(
            (viewportWidthPx * 1.5f) / pageWidth,
            (viewportHeightPx * 1.5f) / pageHeight,
        ).coerceAtLeast(1f)

        val rawWidth = (pageWidth * targetScale).roundToInt().coerceAtLeast(1)
        val rawHeight = (pageHeight * targetScale).roundToInt().coerceAtLeast(1)
        val maxDim = maxOf(rawWidth, rawHeight)
        val clamp = if (maxDim > MAX_RENDER_DIMENSION_PX) {
            MAX_RENDER_DIMENSION_PX.toFloat() / maxDim.toFloat()
        } else {
            1f
        }

        val bitmapWidth = (rawWidth * clamp).roundToInt().coerceAtLeast(1)
        val bitmapHeight = (rawHeight * clamp).roundToInt().coerceAtLeast(1)

        val bitmap = createBitmap(bitmapWidth, bitmapHeight)
        bitmap.eraseColor(AndroidColor.WHITE)
        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        return bitmap
    }
}

private data class PreviewRenderRequest(
    val pageIndex: Int,
    val widthPx: Int,
    val heightPx: Int,
)


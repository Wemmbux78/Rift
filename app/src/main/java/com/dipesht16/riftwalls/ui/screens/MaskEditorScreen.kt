package com.dipesht16.riftwalls.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BlurMaskFilter
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dipesht16.riftwalls.R
import com.dipesht16.riftwalls.data.model.AppSettings
import com.dipesht16.riftwalls.data.service.FileManager
import com.dipesht16.riftwalls.ui.components.AuroraMeshBackground
import com.dipesht16.riftwalls.ui.components.LiquidGlassAlertDialog
import com.dipesht16.riftwalls.ui.components.LiquidGlassIconButton
import com.dipesht16.riftwalls.ui.components.LiquidGlassLoadingCard
import com.dipesht16.riftwalls.ui.components.LiquidGlassPillBar
import com.dipesht16.riftwalls.ui.components.LiquidGlassSliderTrack
import com.dipesht16.riftwalls.ui.components.LocalAppBackdrop
import com.dipesht16.riftwalls.ui.components.LocalLiquidGlassEnabled
import com.dipesht16.riftwalls.ui.components.LocalLiquidGlassOpticalLens
import com.dipesht16.riftwalls.ui.components.liquidGlass
import com.dipesht16.riftwalls.ui.theme.AppColors
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import java.io.File
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface MaskEdit {
    data class Stroke(
        val points: List<Offset>,
        val brushSizePx: Float,
        val isErase: Boolean,
        val featherPx: Float = 0f
    ) : MaskEdit

    data class RegionMask(
        val mask: Bitmap,
        val imageBitmap: ImageBitmap,
        val isSubtract: Boolean
    ) : MaskEdit
}

@Composable
fun MaskEditorScreen(
    originalImagePath: String,
    initialMaskPath: String?,
    onApply: (String) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val appSettings = remember { AppSettings.load(context) }
    val useOpticalLens = appSettings.liquidGlassLens
    val backdrop = rememberLayerBackdrop()

    var originalBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var maskBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isImagesLoaded by remember { mutableStateOf(false) }
    var isGenerating by remember { mutableStateOf(false) }
    var isProcessingCircle by remember { mutableStateOf(false) }

    val edits = remember { mutableStateListOf<MaskEdit>() }
    val redoEdits = remember { mutableStateListOf<MaskEdit>() }
    val activePoints = remember { mutableStateListOf<Offset>() }
    val activeCirclePoints = remember { mutableStateListOf<Offset>() }

    var isCircleMode by remember { mutableStateOf(false) }
    var isCircleSmart by remember { mutableStateOf(true) }
    var isCircleSubtract by remember { mutableStateOf(false) }
    var isEraseMode by remember { mutableStateOf(false) }
    var showRubylith by remember { mutableStateOf(false) }
    var brushSizeDp by remember { mutableFloatStateOf(20f) }
    var featherDp by remember { mutableFloatStateOf(2f) }
    var touchPosition by remember { mutableStateOf<Offset?>(null) }

    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    var canvasWidthPx by remember { mutableFloatStateOf(1f) }
    var canvasHeightPx by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(originalImagePath, initialMaskPath) {
        withContext(Dispatchers.IO) {
            val orig = BitmapFactory.decodeFile(originalImagePath)
            val mask = if (!initialMaskPath.isNullOrEmpty() && File(initialMaskPath).exists()) {
                BitmapFactory.decodeFile(initialMaskPath)
            } else null
            withContext(Dispatchers.Main) {
                originalBitmap = orig
                maskBitmap = mask
                isImagesLoaded = orig != null
            }
        }
    }

    fun handleBack() {
        if (edits.isNotEmpty()) {
            showDiscardDialog = true
        } else {
            onCancel()
        }
    }

    BackHandler { handleBack() }

    Scaffold(
        containerColor = AppColors.PrimaryBg
    ) { _ ->
        if (!isImagesLoaded) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppColors.AccentGold)
            }
            return@Scaffold
        }

        val orig = originalBitmap!!
        val origImageBitmap = remember(orig) { orig.asImageBitmap() }
        val maskImageBitmap = remember(maskBitmap) { maskBitmap?.asImageBitmap() }

        CompositionLocalProvider(
            LocalAppBackdrop provides backdrop,
            LocalLiquidGlassEnabled provides !appSettings.reduceDynamicBlur,
            LocalLiquidGlassOpticalLens provides useOpticalLens
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AuroraMeshBackground(modifier = Modifier.layerBackdrop(backdrop))
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(top = 64.dp)
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))

                        // Interactive Canvas Container
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val maxW = with(density) { maxWidth.toPx() }
                                val maxH = with(density) { maxHeight.toPx() }
                                val imgAspect = orig.width.toFloat() / orig.height.toFloat()

                                var cW = maxW
                                var cH = maxW / imgAspect
                                if (cH > maxH) {
                                    cH = maxH
                                    cW = maxH * imgAspect
                                }
                                canvasWidthPx = cW
                                canvasHeightPx = cH

                                val cWDp = with(density) { cW.toDp() }
                                val cHDp = with(density) { cH.toDp() }
                                val baseBrushPx = with(density) { brushSizeDp.dp.toPx() }
                                val effectiveBrushPx = (baseBrushPx / zoomScale).coerceAtLeast(2f)
                                val effectiveFeatherPx = with(density) { featherDp.dp.toPx() } / zoomScale
                                val touchSlopPx = with(density) { 4.dp.toPx() }

                                val currentIsCircleMode by rememberUpdatedState(isCircleMode)
                                val currentIsCircleSmart by rememberUpdatedState(isCircleSmart)
                                val currentIsCircleSubtract by rememberUpdatedState(isCircleSubtract)
                                val currentIsErase by rememberUpdatedState(isEraseMode)
                                val currentBrushPx by rememberUpdatedState(effectiveBrushPx)
                                val currentFeatherPx by rememberUpdatedState(effectiveFeatherPx)
                                val currentCW by rememberUpdatedState(cW)
                                val currentCH by rememberUpdatedState(cH)

                                fun commitCircleSelection(points: List<Offset>) {
                                    if (points.size < 3 || isProcessingCircle) return
                                    val minX = points.minOf { it.x }
                                    val maxX = points.maxOf { it.x }
                                    val minY = points.minOf { it.y }
                                    val maxY = points.maxOf { it.y }
                                    if (maxX - minX < touchSlopPx * 3f || maxY - minY < touchSlopPx * 3f) return

                                    isProcessingCircle = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val smart = currentIsCircleSmart
                                    val subtract = currentIsCircleSubtract
                                    scope.launch {
                                        val mask = generateCircleMask(
                                            original = orig,
                                            circlePoints = points,
                                            viewWidth = currentCW,
                                            viewHeight = currentCH,
                                            smartRefine = smart
                                        )
                                        isProcessingCircle = false
                                        if (mask != null) {
                                            redoEdits.clear()
                                            edits.add(
                                                MaskEdit.RegionMask(
                                                    mask = mask,
                                                    imageBitmap = mask.asImageBitmap(),
                                                    isSubtract = subtract
                                                )
                                            )
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(cWDp, cHDp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(1.dp, AppColors.BorderDark, RoundedCornerShape(8.dp))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                scaleX = zoomScale
                                                scaleY = zoomScale
                                                translationX = panOffset.x
                                                translationY = panOffset.y
                                            }
                                            .pointerInput(Unit) {
                                                awaitEachGesture {
                                                    val firstDown = awaitFirstDown(requireUnconsumed = false)
                                                    val startPos = firstDown.position
                                                    var isMultiTouch = false
                                                    var strokeStarted = false
                                                    var lastPos = startPos

                                                    while (true) {
                                                        val event = awaitPointerEvent()
                                                        val pressedChanges = event.changes.filter { it.pressed }

                                                        if (pressedChanges.isEmpty()) {
                                                            if (!isMultiTouch) {
                                                                if (currentIsCircleMode) {
                                                                    if (activeCirclePoints.size >= 3) {
                                                                        commitCircleSelection(activeCirclePoints.toList())
                                                                    }
                                                                } else if (strokeStarted && activePoints.isNotEmpty()) {
                                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                    edits.add(
                                                                        MaskEdit.Stroke(
                                                                            points = activePoints.toList(),
                                                                            brushSizePx = currentBrushPx,
                                                                            isErase = currentIsErase,
                                                                            featherPx = currentFeatherPx
                                                                        )
                                                                    )
                                                                }
                                                            }
                                                            activePoints.clear()
                                                            activeCirclePoints.clear()
                                                            touchPosition = null
                                                            break
                                                        }

                                                        if (pressedChanges.size >= 2) {
                                                            if (!isMultiTouch) {
                                                                isMultiTouch = true
                                                                strokeStarted = false
                                                                activePoints.clear()
                                                                activeCirclePoints.clear()
                                                                touchPosition = null
                                                            }
                                                            val zoomChange = event.calculateZoom()
                                                            val panChange = event.calculatePan()
                                                            val newScale = (zoomScale * zoomChange).coerceIn(1f, 6f)
                                                            zoomScale = newScale
                                                            if (newScale <= 1.001f) {
                                                                panOffset = Offset.Zero
                                                            } else {
                                                                val maxPanX = (currentCW * (newScale - 1f)) / 2f
                                                                val maxPanY = (currentCH * (newScale - 1f)) / 2f
                                                                panOffset = Offset(
                                                                    (panOffset.x + panChange.x * newScale).coerceIn(-maxPanX, maxPanX),
                                                                    (panOffset.y + panChange.y * newScale).coerceIn(-maxPanY, maxPanY)
                                                                )
                                                            }
                                                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                                                        } else if (!isMultiTouch) {
                                                            val pointer = pressedChanges.first()
                                                            val pos = pointer.position
                                                            lastPos = pos
                                                            if (currentIsCircleMode) {
                                                                if (!strokeStarted) {
                                                                    if ((pos - startPos).getDistance() >= touchSlopPx) {
                                                                        strokeStarted = true
                                                                        activeCirclePoints.clear()
                                                                        activeCirclePoints.add(startPos)
                                                                        activeCirclePoints.add(pos)
                                                                    }
                                                                } else if (pointer.positionChanged()) {
                                                                    activeCirclePoints.add(pos)
                                                                }
                                                            } else {
                                                                touchPosition = pos
                                                                if (!strokeStarted) {
                                                                    if ((pos - startPos).getDistance() >= touchSlopPx) {
                                                                        strokeStarted = true
                                                                        redoEdits.clear()
                                                                        activePoints.clear()
                                                                        activePoints.add(startPos)
                                                                        activePoints.add(pos)
                                                                    }
                                                                } else if (pointer.positionChanged()) {
                                                                    activePoints.add(pos)
                                                                }
                                                            }
                                                            pointer.consume()
                                                        }
                                                    }
                                                }
                                            }
                                    ) {
                                        Image(
                                            bitmap = origImageBitmap,
                                            contentDescription = "Original image",
                                            contentScale = ContentScale.FillBounds,
                                            modifier = Modifier.fillMaxSize()
                                        )

                                        // Dim unselected background so the depth-selected subject elevates clearly
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Color.Black.copy(alpha = if (showRubylith) 0.65f else 0.50f)
                                                )
                                        )

                                        Canvas(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                        ) {
                                            drawCompositedMaskOverlay(
                                                origImageBitmap = origImageBitmap,
                                                maskImageBitmap = maskImageBitmap,
                                                edits = edits,
                                                activePoints = activePoints,
                                                effectiveBrushPx = effectiveBrushPx,
                                                isEraseMode = isEraseMode,
                                                effectiveFeatherPx = effectiveFeatherPx,
                                                showRubylith = showRubylith,
                                                targetW = size.width.roundToInt(),
                                                targetH = size.height.roundToInt()
                                            )
                                        }

                                        // Brush cursor ring on canvas
                                        touchPosition?.let { pos ->
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                drawCircle(
                                                    color = Color.White,
                                                    radius = effectiveBrushPx / 2f,
                                                    center = pos,
                                                    style = Stroke(width = 1.5.dp.toPx() / zoomScale)
                                                )
                                                drawCircle(
                                                    color = Color.Black,
                                                    radius = effectiveBrushPx / 2f,
                                                    center = pos,
                                                    style = Stroke(width = 0.6.dp.toPx() / zoomScale)
                                                )
                                            }
                                        }

                                        // Live Circle-to-Add/Remove loop preview
                                        if (activeCirclePoints.size >= 2) {
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                val loopPath = buildSmoothComposePath(activeCirclePoints)
                                                drawPath(
                                                    path = loopPath,
                                                    color = if (isCircleSubtract) Color(0x33FF5252) else AppColors.AccentGold.copy(alpha = 0.16f)
                                                )
                                                drawPath(
                                                    path = loopPath,
                                                    color = if (isCircleSubtract) Color(0xFFFF5252) else AppColors.AccentGold,
                                                    style = Stroke(
                                                        width = 2.5.dp.toPx() / zoomScale,
                                                        cap = StrokeCap.Round,
                                                        join = StrokeJoin.Round
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    // Floating Magnifier Loupe (solves thumb occlusion while brushing)
                                    touchPosition?.let { pos ->
                                        val loupeSizeDp = 108.dp
                                        val loupeSizePx = with(density) { loupeSizeDp.toPx() }
                                        val loupeRadius = loupeSizePx / 2f
                                        val screenPos = Offset(
                                            x = cW / 2f + (pos.x - cW / 2f) * zoomScale + panOffset.x,
                                            y = cH / 2f + (pos.y - cH / 2f) * zoomScale + panOffset.y
                                        )
                                        val verticalOffset = with(density) { 88.dp.toPx() }
                                        val preferAbove = screenPos.y - verticalOffset - loupeRadius > 8f
                                        val loupeCenterY = if (preferAbove) {
                                            screenPos.y - verticalOffset
                                        } else {
                                            (screenPos.y + verticalOffset).coerceAtMost(cH - loupeRadius - 8f)
                                        }
                                        val loupeLeft = (screenPos.x - loupeRadius).coerceIn(8f, (cW - loupeSizePx - 8f).coerceAtLeast(8f))
                                        val loupeTop = (loupeCenterY - loupeRadius).coerceIn(8f, (cH - loupeSizePx - 8f).coerceAtLeast(8f))
                                        val loupeZoom = (zoomScale * 2.5f).coerceIn(2.5f, 10f)

                                        Box(
                                            modifier = Modifier
                                                .offset { IntOffset(loupeLeft.roundToInt(), loupeTop.roundToInt()) }
                                                .size(loupeSizeDp)
                                                .shadow(10.dp, CircleShape)
                                                .clip(CircleShape)
                                                .background(Color.Black)
                                                .border(2.dp, AppColors.AccentGold, CircleShape)
                                        ) {
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                val r = size.width / 2f
                                                withTransform({
                                                    translate(left = r - pos.x * loupeZoom, top = r - pos.y * loupeZoom)
                                                    scale(scaleX = loupeZoom, scaleY = loupeZoom, pivot = Offset.Zero)
                                                }) {
                                                    drawImage(
                                                        image = origImageBitmap,
                                                        srcOffset = IntOffset.Zero,
                                                        srcSize = IntSize(origImageBitmap.width, origImageBitmap.height),
                                                        dstOffset = IntOffset.Zero,
                                                        dstSize = IntSize(cW.roundToInt(), cH.roundToInt())
                                                    )
                                                    drawRect(
                                                        color = Color.Black.copy(alpha = if (showRubylith) 0.65f else 0.50f),
                                                        size = androidx.compose.ui.geometry.Size(cW, cH)
                                                    )
                                                    drawIntoCanvas { canvas ->
                                                        val saveCount = canvas.nativeCanvas.saveLayer(0f, 0f, cW, cH, null)
                                                        drawCompositedMaskOverlay(
                                                            origImageBitmap = origImageBitmap,
                                                            maskImageBitmap = maskImageBitmap,
                                                            edits = edits,
                                                            activePoints = activePoints,
                                                            effectiveBrushPx = effectiveBrushPx,
                                                            isEraseMode = isEraseMode,
                                                            effectiveFeatherPx = effectiveFeatherPx,
                                                            showRubylith = showRubylith,
                                                            targetW = cW.roundToInt(),
                                                            targetH = cH.roundToInt()
                                                        )
                                                        canvas.nativeCanvas.restoreToCount(saveCount)
                                                    }
                                                }
                                                // Centered brush ring inside loupe
                                                val loupeBrushRadius = (effectiveBrushPx * loupeZoom) / 2f
                                                drawCircle(
                                                    color = if (isEraseMode) Color(0xFFFF5252) else AppColors.AccentGold,
                                                    radius = loupeBrushRadius,
                                                    center = Offset(r, r),
                                                    style = Stroke(width = 1.5.dp.toPx())
                                                )
                                                drawCircle(
                                                    color = Color.White,
                                                    radius = 1.5.dp.toPx(),
                                                    center = Offset(r, r)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Reset Zoom Liquid Glass pill
                            if (zoomScale > 1.001f) {
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 12.dp, end = 28.dp)
                                        .liquidGlass(
                                            backdrop = backdrop,
                                            shape = RoundedCornerShape(20.dp),
                                            useOpticalLens = useOpticalLens
                                        )
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            zoomScale = 1f
                                            panOffset = Offset.Zero
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.ZoomOutMap,
                                        contentDescription = null,
                                        tint = AppColors.TextPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(
                                            R.string.mask_reset_zoom,
                                            String.format(java.util.Locale.US, "%.1fx", zoomScale)
                                        ),
                                        color = AppColors.TextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Bottom Liquid Glass Controls Panel
                        val panelShape = RoundedCornerShape(24.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .liquidGlass(
                                    backdrop = backdrop,
                                    shape = panelShape,
                                    useOpticalLens = useOpticalLens
                                )
                                .clip(panelShape)
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            if (isCircleMode) {
                                Text(
                                    text = stringResource(R.string.mask_circle_hint),
                                    color = AppColors.TextSecondary,
                                    fontSize = 11.5.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MaskModeButton(
                                        icon = Icons.Rounded.AutoFixHigh,
                                        label = stringResource(if (isCircleSmart) R.string.mask_circle_smart else R.string.mask_circle_solid),
                                        isActive = isCircleSmart,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        isCircleSmart = !isCircleSmart
                                    }
                                    MaskModeButton(
                                        icon = Icons.Rounded.Gesture,
                                        label = stringResource(R.string.mask_circle_add),
                                        isActive = !isCircleSubtract,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        isCircleSubtract = false
                                    }
                                    MaskModeButton(
                                        icon = Icons.Rounded.CleaningServices,
                                        label = stringResource(R.string.mask_circle_remove),
                                        isActive = isCircleSubtract,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        isCircleSubtract = true
                                    }
                                }
                            } else {
                                // Brush Size Slider
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Circle, contentDescription = "Brush Size", tint = AppColors.TextSecondary, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    LiquidGlassSliderTrack(
                                        value = brushSizeDp,
                                        min = 2f,
                                        max = 60f,
                                        isEnabled = true,
                                        onValueChange = { brushSizeDp = it },
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "${brushSizeDp.roundToInt()} px",
                                        color = AppColors.TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.width(44.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Edge Feather Slider
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.BlurOn, contentDescription = "Feather", tint = AppColors.TextSecondary, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    LiquidGlassSliderTrack(
                                        value = featherDp,
                                        min = 0f,
                                        max = 10f,
                                        isEnabled = true,
                                        onValueChange = { featherDp = it },
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "${featherDp.roundToInt()} ft",
                                        color = AppColors.TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.width(44.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MaskModeButton(
                                    icon = Icons.Rounded.Gesture,
                                    label = "Circle",
                                    isActive = isCircleMode,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isCircleMode = true
                                }
                                MaskModeButton(
                                    icon = Icons.Rounded.Brush,
                                    label = "Brush",
                                    isActive = !isCircleMode && !isEraseMode,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isCircleMode = false
                                    isEraseMode = false
                                }
                                MaskModeButton(
                                    icon = Icons.Rounded.CleaningServices,
                                    label = "Eraser",
                                    isActive = !isCircleMode && isEraseMode,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isCircleMode = false
                                    isEraseMode = true
                                }
                                MaskModeButton(
                                    icon = Icons.Rounded.Layers,
                                    label = "Mask",
                                    isActive = showRubylith,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showRubylith = !showRubylith
                                }
                            }
                        }
                    }
                }

                // Consistent Liquid Glass Header
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LiquidGlassIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        backdrop = backdrop,
                        useOpticalLens = useOpticalLens,
                        onClick = { handleBack() }
                    )

                    Text(
                        text = "Refine Mask",
                        color = AppColors.TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    LiquidGlassPillBar(
                        backdrop = backdrop,
                        useOpticalLens = useOpticalLens
                    ) {
                        IconButton(
                            enabled = edits.isNotEmpty(),
                            onClick = {
                                if (edits.isNotEmpty()) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    redoEdits.add(edits.removeAt(edits.lastIndex))
                                }
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = "Undo",
                                tint = if (edits.isNotEmpty()) AppColors.TextPrimary else AppColors.TextMuted.copy(alpha = 0.45f),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            enabled = redoEdits.isNotEmpty(),
                            onClick = {
                                if (redoEdits.isNotEmpty()) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    edits.add(redoEdits.removeAt(redoEdits.lastIndex))
                                }
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Redo,
                                contentDescription = "Redo",
                                tint = if (redoEdits.isNotEmpty()) AppColors.TextPrimary else AppColors.TextMuted.copy(alpha = 0.45f),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                if (edits.isNotEmpty() || redoEdits.isNotEmpty()) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    edits.clear()
                                    redoEdits.clear()
                                }
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = "Reset Strokes",
                                tint = AppColors.TextPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            enabled = isImagesLoaded && !isGenerating && !isProcessingCircle,
                            onClick = {
                                val currentOrig = originalBitmap ?: return@IconButton
                                isGenerating = true
                                scope.launch {
                                    val resultBitmap = generateCutoutBitmap(
                                        original = currentOrig,
                                        initialMask = maskBitmap,
                                        edits = edits.toList(),
                                        viewWidth = canvasWidthPx,
                                        viewHeight = canvasHeightPx
                                    )
                                    val savedPath = FileManager.saveForegroundBitmap(context, resultBitmap, "refined")
                                    resultBitmap.recycle()
                                    isGenerating = false
                                    onApply(savedPath)
                                }
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = "Apply Refinements",
                                tint = AppColors.AccentGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (isGenerating || isProcessingCircle) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        LiquidGlassLoadingCard(
                            message = if (isProcessingCircle) "Refining circled area..." else "Generating refined cutout...",
                            backdrop = backdrop,
                            useOpticalLens = useOpticalLens
                        )
                    }
                }
            }
        }
    }

    if (showDiscardDialog) {
        LiquidGlassAlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Discard Changes?", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "You have unsaved refinement strokes. Discard them?",
                    color = AppColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onCancel()
                    }
                ) {
                    Text("Discard", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            }
        )
    }
}

private fun buildSmoothComposePath(points: List<Offset>): Path = Path().apply {
    if (points.isEmpty()) return@apply
    moveTo(points.first().x, points.first().y)
    if (points.size == 1) {
        lineTo(points.first().x + 0.1f, points.first().y)
    } else {
        for (i in 1 until points.size - 1) {
            val midX = (points[i].x + points[i + 1].x) / 2f
            val midY = (points[i].y + points[i + 1].y) / 2f
            quadraticTo(points[i].x, points[i].y, midX, midY)
        }
        lineTo(points.last().x, points.last().y)
    }
}

private fun buildSmoothAndroidPath(
    points: List<Offset>,
    scaleX: Float,
    scaleY: Float
): AndroidPath = AndroidPath().apply {
    if (points.isEmpty()) return@apply
    moveTo(points.first().x * scaleX, points.first().y * scaleY)
    if (points.size == 1) {
        lineTo(points.first().x * scaleX + 0.1f, points.first().y * scaleY)
    } else {
        for (i in 1 until points.size - 1) {
            val x1 = points[i].x * scaleX
            val y1 = points[i].y * scaleY
            val midX = (x1 + points[i + 1].x * scaleX) / 2f
            val midY = (y1 + points[i + 1].y * scaleY) / 2f
            quadTo(x1, y1, midX, midY)
        }
        lineTo(points.last().x * scaleX, points.last().y * scaleY)
    }
}

private fun DrawScope.drawStrokePath(
    points: List<Offset>,
    brushSizePx: Float,
    isErase: Boolean,
    featherPx: Float
) {
    if (points.isEmpty()) return
    if (featherPx > 0.5f) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            strokeWidth = brushSizePx
            maskFilter = BlurMaskFilter(featherPx, BlurMaskFilter.Blur.NORMAL)
            if (isErase) {
                xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
            } else {
                color = android.graphics.Color.WHITE
            }
        }
        val path = buildSmoothAndroidPath(points, 1f, 1f)
        drawIntoCanvas { canvas ->
            canvas.nativeCanvas.drawPath(path, paint)
        }
    } else {
        drawPath(
            path = buildSmoothComposePath(points),
            color = if (isErase) Color.Transparent else Color.White,
            style = Stroke(
                width = brushSizePx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            ),
            blendMode = if (isErase) BlendMode.Clear else BlendMode.SrcOver
        )
    }
}

private fun DrawScope.drawCompositedMaskOverlay(
    origImageBitmap: ImageBitmap,
    maskImageBitmap: ImageBitmap?,
    edits: List<MaskEdit>,
    activePoints: List<Offset>,
    effectiveBrushPx: Float,
    isEraseMode: Boolean,
    effectiveFeatherPx: Float,
    showRubylith: Boolean,
    targetW: Int,
    targetH: Int
) {
    maskImageBitmap?.let { mask ->
        drawImage(
            image = mask,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(mask.width, mask.height),
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(targetW, targetH)
        )
    }

    edits.forEach { edit ->
        when (edit) {
            is MaskEdit.Stroke -> drawStrokePath(
                points = edit.points,
                brushSizePx = edit.brushSizePx,
                isErase = edit.isErase,
                featherPx = edit.featherPx
            )
            is MaskEdit.RegionMask -> drawImage(
                image = edit.imageBitmap,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(edit.imageBitmap.width, edit.imageBitmap.height),
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(targetW, targetH),
                blendMode = if (edit.isSubtract) BlendMode.DstOut else BlendMode.SrcOver
            )
        }
    }

    if (activePoints.isNotEmpty()) {
        drawStrokePath(
            points = activePoints,
            brushSizePx = effectiveBrushPx,
            isErase = isEraseMode,
            featherPx = effectiveFeatherPx
        )
    }

    drawImage(
        image = origImageBitmap,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(origImageBitmap.width, origImageBitmap.height),
        dstOffset = IntOffset.Zero,
        dstSize = IntSize(targetW, targetH),
        blendMode = BlendMode.SrcIn
    )

    drawRect(
        color = if (showRubylith) Color(0x8CFF2D55) else Color(0x4DFF2D55),
        size = androidx.compose.ui.geometry.Size(targetW.toFloat(), targetH.toFloat()),
        blendMode = BlendMode.SrcAtop
    )
}

@Composable
private fun MaskModeButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .liquidGlass(shape = RoundedCornerShape(18.dp), isSelected = isActive)
            .clickable { onClick() }
            .padding(vertical = 11.dp, horizontal = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isActive) AppColors.AccentGold else AppColors.TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = if (isActive) AppColors.AccentGold else AppColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

private suspend fun generateCutoutBitmap(
    original: Bitmap,
    initialMask: Bitmap?,
    edits: List<MaskEdit>,
    viewWidth: Float,
    viewHeight: Float
): Bitmap = withContext(Dispatchers.Default) {
    val maxDim = 1440
    val srcW = original.width
    val srcH = original.height
    val downscale = if (srcW > maxDim || srcH > maxDim) {
        maxDim.toFloat() / maxOf(srcW, srcH).toFloat()
    } else {
        1f
    }
    val w = (srcW * downscale).toInt().coerceAtLeast(1)
    val h = (srcH * downscale).toInt().coerceAtLeast(1)
    val scaleX = w.toFloat() / viewWidth.coerceAtLeast(1f)
    val scaleY = h.toFloat() / viewHeight.coerceAtLeast(1f)

    val resultBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(resultBitmap)

    val layerCount = canvas.saveLayer(0f, 0f, w.toFloat(), h.toFloat(), null)

    if (initialMask != null) {
        canvas.drawBitmap(
            initialMask,
            Rect(0, 0, initialMask.width, initialMask.height),
            Rect(0, 0, w, h),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        )
    }

    for (edit in edits) {
        when (edit) {
            is MaskEdit.Stroke -> {
                if (edit.points.isEmpty()) continue
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeCap = Paint.Cap.ROUND
                    strokeJoin = Paint.Join.ROUND
                    strokeWidth = edit.brushSizePx * scaleX
                    if (edit.featherPx > 0.5f) {
                        maskFilter = BlurMaskFilter(edit.featherPx * scaleX, BlurMaskFilter.Blur.NORMAL)
                    }
                    if (edit.isErase) {
                        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
                    } else {
                        color = android.graphics.Color.WHITE
                    }
                }
                val path = buildSmoothAndroidPath(edit.points, scaleX, scaleY)
                canvas.drawPath(path, paint)
            }
            is MaskEdit.RegionMask -> {
                val tapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    if (edit.isSubtract) {
                        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
                    }
                }
                canvas.drawBitmap(
                    edit.mask,
                    Rect(0, 0, edit.mask.width, edit.mask.height),
                    Rect(0, 0, w, h),
                    tapPaint
                )
            }
        }
    }

    val compositePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
    }
    canvas.drawBitmap(
        original,
        Rect(0, 0, srcW, srcH),
        Rect(0, 0, w, h),
        compositePaint
    )

    canvas.restoreToCount(layerCount)
    resultBitmap
}

/**
 * Generates an ARGB_8888 mask strictly confined inside the user's drawn loop.
 * When [smartRefine] is true, samples multiple interior points and performs
 * connected edge-inward background removal so multi-tone subjects (like mountains
 * with snow, rock, and shadows) remain intact while surrounding sky is cleanly trimmed.
 */
private suspend fun generateCircleMask(
    original: Bitmap,
    circlePoints: List<Offset>,
    viewWidth: Float,
    viewHeight: Float,
    smartRefine: Boolean
): Bitmap? = withContext(Dispatchers.Default) {
    if (circlePoints.size < 3 || viewWidth <= 1f || viewHeight <= 1f) return@withContext null

    val maxDim = 960
    val srcW = original.width
    val srcH = original.height
    val downscale = if (srcW > maxDim || srcH > maxDim) {
        maxDim.toFloat() / maxOf(srcW, srcH).toFloat()
    } else {
        1f
    }
    val w = (srcW * downscale).toInt().coerceAtLeast(1)
    val h = (srcH * downscale).toInt().coerceAtLeast(1)
    val scaleX = w.toFloat() / viewWidth
    val scaleY = h.toFloat() / viewHeight

    val loopPath = buildSmoothAndroidPath(circlePoints, scaleX, scaleY).apply { close() }

    val regionMask = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val regionCanvas = android.graphics.Canvas(regionMask)
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = android.graphics.Color.WHITE
        if (!smartRefine) {
            maskFilter = BlurMaskFilter(3f, BlurMaskFilter.Blur.NORMAL)
        }
    }
    regionCanvas.drawPath(loopPath, fillPaint)

    if (!smartRefine) {
        return@withContext regionMask
    }

    val workingPhoto = if (w != srcW || h != srcH) {
        Bitmap.createScaledBitmap(original, w, h, true)
    } else {
        original
    }

    try {
        val total = w * h
        val photoPixels = IntArray(total)
        val maskPixels = IntArray(total)
        workingPhoto.getPixels(photoPixels, 0, w, 0, 0, w, h)
        regionMask.getPixels(maskPixels, 0, w, 0, 0, w, h)

        val inside = BooleanArray(total)
        var insideCount = 0
        var minX = w
        var maxX = 0
        var minY = h
        var maxY = 0

        for (y in 0 until h) {
            val row = y * w
            for (x in 0 until w) {
                val idx = row + x
                if ((maskPixels[idx] ushr 24) > 128) {
                    inside[idx] = true
                    insideCount++
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }

        if (insideCount == 0) {
            regionMask.recycle()
            return@withContext null
        }

        // 1. Sample a 5x5 grid in the inner 60% of the loop to capture multi-tone subjects
        val boxW = (maxX - minX).coerceAtLeast(1)
        val boxH = (maxY - minY).coerceAtLeast(1)
        val coreColors = ArrayList<IntArray>(25)
        for (gy in 0..4) {
            val sy = (minY + boxH * (0.20f + gy * 0.15f)).toInt().coerceIn(0, h - 1)
            for (gx in 0..4) {
                val sx = (minX + boxW * (0.20f + gx * 0.15f)).toInt().coerceIn(0, w - 1)
                val idx = sy * w + sx
                if (inside[idx]) {
                    val c = photoPixels[idx]
                    coreColors.add(intArrayOf((c shr 16) and 0xFF, (c shr 8) and 0xFF, c and 0xFF))
                }
            }
        }
        if (coreColors.isEmpty()) return@withContext regionMask

        // 2. Collect border pixels along the edge of the loop
        val borderIndices = IntArray(insideCount)
        var borderCount = 0
        for (y in minY..maxY) {
            val row = y * w
            for (x in minX..maxX) {
                val idx = row + x
                if (!inside[idx]) continue
                val isEdge = x == 0 || x == w - 1 || y == 0 || y == h - 1 ||
                    !inside[idx - 1] || !inside[idx + 1] || !inside[idx - w] || !inside[idx + w]
                if (isEdge) {
                    borderIndices[borderCount++] = idx
                }
            }
        }
        if (borderCount == 0) return@withContext regionMask

        // 3. Find dominant background color cluster on the border (using 4-bit quantized RGB bins)
        val binCounts = HashMap<Int, Int>()
        val binSumR = HashMap<Int, Long>()
        val binSumG = HashMap<Int, Long>()
        val binSumB = HashMap<Int, Long>()
        for (i in 0 until borderCount) {
            val c = photoPixels[borderIndices[i]]
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF
            val key = ((r ushr 4) shl 8) or ((g ushr 4) shl 4) or (b ushr 4)
            binCounts[key] = (binCounts[key] ?: 0) + 1
            binSumR[key] = (binSumR[key] ?: 0L) + r
            binSumG[key] = (binSumG[key] ?: 0L) + g
            binSumB[key] = (binSumB[key] ?: 0L) + b
        }

        // Pick the most frequent border cluster that has clear contrast from at least some core samples
        var bgR = 0f
        var bgG = 0f
        var bgB = 0f
        var bestScore = -1f
        for ((key, count) in binCounts) {
            val mr = (binSumR[key]!! / count).toFloat()
            val mg = (binSumG[key]!! / count).toFloat()
            val mb = (binSumB[key]!! / count).toFloat()
            var maxCoreDist = 0f
            for (core in coreColors) {
                val d = colorDist(mr, mg, mb, core[0].toFloat(), core[1].toFloat(), core[2].toFloat())
                if (d > maxCoreDist) maxCoreDist = d
            }
            val score = count * maxCoreDist
            if (maxCoreDist > 26f && score > bestScore) {
                bestScore = score
                bgR = mr
                bgG = mg
                bgB = mb
            }
        }

        // No contrasting background found -> return full feathered loop
        if (bestScore < 0f) return@withContext regionMask

        // 4. Connected BFS peeling background inward from loop edges
        val bgThreshold = 52f
        val localStepThreshold = 28f
        val isBg = BooleanArray(total)
        val queue = IntArray(insideCount)
        var qHead = 0
        var qTail = 0

        for (i in 0 until borderCount) {
            val idx = borderIndices[i]
            val c = photoPixels[idx]
            val r = ((c shr 16) and 0xFF).toFloat()
            val g = ((c shr 8) and 0xFF).toFloat()
            val b = (c and 0xFF).toFloat()
            if (colorDist(r, g, b, bgR, bgG, bgB) <= bgThreshold) {
                isBg[idx] = true
                queue[qTail++] = idx
            }
        }

        while (qHead < qTail) {
            val curr = queue[qHead++]
            val cx = curr % w
            val cy = curr / w
            val cc = photoPixels[curr]
            val cr = ((cc shr 16) and 0xFF).toFloat()
            val cg = ((cc shr 8) and 0xFF).toFloat()
            val cb = (cc and 0xFF).toFloat()

            // Check 4 neighbors
            for (dir in 0..3) {
                val nx = when (dir) { 0 -> cx - 1; 1 -> cx + 1; else -> cx }
                val ny = when (dir) { 2 -> cy - 1; 3 -> cy + 1; else -> cy }
                if (nx < minX || nx > maxX || ny < minY || ny > maxY) continue
                val nIdx = ny * w + nx
                if (!inside[nIdx] || isBg[nIdx]) continue

                val nc = photoPixels[nIdx]
                val nr = ((nc shr 16) and 0xFF).toFloat()
                val ng = ((nc shr 8) and 0xFF).toFloat()
                val nb = (nc and 0xFF).toFloat()

                if (colorDist(nr, ng, nb, bgR, bgG, bgB) <= bgThreshold &&
                    colorDist(nr, ng, nb, cr, cg, cb) <= localStepThreshold
                ) {
                    isBg[nIdx] = true
                    queue[qTail++] = nIdx
                }
            }
        }

        // 5. Write final foreground mask with 1px soft edge anti-aliasing
        val outPixels = IntArray(total)
        for (y in minY..maxY) {
            val row = y * w
            for (x in minX..maxX) {
                val idx = row + x
                if (inside[idx] && !isBg[idx]) {
                    var bgNeighbors = 0
                    if (x > 0 && (!inside[idx - 1] || isBg[idx - 1])) bgNeighbors++
                    if (x < w - 1 && (!inside[idx + 1] || isBg[idx + 1])) bgNeighbors++
                    if (y > 0 && (!inside[idx - w] || isBg[idx - w])) bgNeighbors++
                    if (y < h - 1 && (!inside[idx + w] || isBg[idx + w])) bgNeighbors++
                    val alpha = when (bgNeighbors) {
                        0 -> 255
                        1 -> 210
                        2 -> 150
                        else -> 90
                    }
                    outPixels[idx] = (alpha shl 24) or 0x00FFFFFF
                }
            }
        }
        regionMask.setPixels(outPixels, 0, w, 0, 0, w, h)
        regionMask
    } finally {
        if (workingPhoto !== original && !workingPhoto.isRecycled) {
            workingPhoto.recycle()
        }
    }
}

private fun colorDist(r1: Float, g1: Float, b1: Float, r2: Float, g2: Float, b2: Float): Float {
    val dr = r1 - r2
    val dg = g1 - g2
    val db = b1 - b2
    return kotlin.math.sqrt(dr * dr + dg * dg + db * db)
}

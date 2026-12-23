package com.dipesht16.riftwalls.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import com.dipesht16.riftwalls.service.BitmapLoader
import com.dipesht16.riftwalls.service.ClockDrawPass
import com.dipesht16.riftwalls.service.ClockGlassRenderer
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import androidx.compose.ui.res.stringResource
import com.dipesht16.riftwalls.R
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.data.model.WallpaperData
import com.dipesht16.riftwalls.ui.theme.AppColors
import com.dipesht16.riftwalls.ui.theme.FontHelper
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WallpaperPreview(
    data: WallpaperData,
    config: WallpaperConfig,
    modifier: Modifier = Modifier,
    showFrame: Boolean = true,
    showGrid: Boolean = false
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    val previewContent: @Composable () -> Unit = {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.SecondaryBg)
        ) {
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }

            val needsAnim = config.animatedGradientEnabled || config.glassShimmerEnabled
            val animPhase = if (needsAnim) {
                val infiniteTransition = rememberInfiniteTransition(label = "clockAnim")
                val durationMs = (5000f / config.animationSpeed.coerceIn(0.25f, 3f)).roundToInt().coerceAtLeast(1500)
                infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = durationMs, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "animPhase"
                ).value
            } else 0f

            val photoTransformModifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = config.photoScale.coerceIn(1f, 3f)
                    scaleY = config.photoScale.coerceIn(1f, 3f)
                    translationX = config.photoOffsetX * widthPx * 0.5f
                    translationY = config.photoOffsetY * heightPx * 0.5f
                }

            val coilTargetWidthPx = if (showFrame) {
                (widthPx * 2f).roundToInt().coerceAtLeast(100)
            } else {
                widthPx.roundToInt().coerceAtLeast(100)
            }

            // Layer 1: Background Image or Placeholder
            if (data.originalImagePath != null && File(data.originalImagePath).exists()) {
                val bgRequest = remember(data.originalImagePath, coilTargetWidthPx) {
                    ImageRequest.Builder(context)
                        .data(File(data.originalImagePath))
                        .size(coilTargetWidthPx)
                        .crossfade(false)
                        .build()
                }
                val bgPainter = rememberAsyncImagePainter(bgRequest)
                Image(
                    painter = bgPainter,
                    contentDescription = "Wallpaper background",
                    contentScale = ContentScale.Crop,
                    modifier = photoTransformModifier
                )
                if (bgPainter.state is AsyncImagePainter.State.Loading) {
                    WallpaperSkeletonBox(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(0.dp)
                    )
                }
            } else {
                val emptyIconSize = with(density) { (widthPx * 0.16f).coerceIn(28f, 160f).toDp() }
                val emptyTitleSp = with(density) { (widthPx * 0.052f).coerceIn(10f, 64f).toSp() }
                val emptySubtitleSp = with(density) { (widthPx * 0.036f).coerceIn(8f, 44f).toSp() }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wallpaper,
                        contentDescription = null,
                        tint = AppColors.AccentGold.copy(alpha = 0.6f),
                        modifier = Modifier.size(emptyIconSize)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.preview_tap_choose),
                        color = Color.White,
                        fontSize = emptyTitleSp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.preview_select_gallery),
                        color = AppColors.TextSecondary,
                        fontSize = emptySubtitleSp,
                        lineHeight = emptySubtitleSp * 1.25f,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val bgForClock by produceState<Bitmap?>(
                initialValue = null,
                key1 = data.originalImagePath,
                key2 = config.liquidGlassClockEnabled,
                key3 = widthPx to heightPx
            ) {
                value = if (data.originalImagePath != null &&
                    config.liquidGlassClockEnabled &&
                    widthPx > 1f &&
                    heightPx > 1f
                ) {
                    val sampleW = if (showFrame) widthPx.roundToInt() else (widthPx * 0.5f).roundToInt().coerceAtLeast(160)
                    val sampleH = if (showFrame) heightPx.roundToInt() else (heightPx * 0.5f).roundToInt().coerceAtLeast(320)
                    withContext(Dispatchers.IO) {
                        BitmapLoader.loadOptimizedBitmap(
                            data.originalImagePath,
                            sampleW,
                            sampleH
                        )
                    }
                } else {
                    null
                }
            }

            // Layer 2: Positioned & Transformed Clock (only when background is loaded)
            if (data.originalImagePath != null) {
                val typeface = remember(config.fontFamily) {
                    FontHelper.getTypeface(context, config.fontFamily)
                }
                val timeText = remember(config.clockFormat, config.is24HourFormat) {
                    formatPreviewClock(config.clockFormat, config.is24HourFormat)
                }
                val densityPx = density.density
                val clockPass = if (config.depthEnabled && config.depthMode != "Standard") {
                    ClockDrawPass.BACK_ONLY
                } else {
                    ClockDrawPass.ALL
                }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIntoCanvas { canvas ->
                        ClockGlassRenderer.drawClockLayer(
                            canvas = canvas.nativeCanvas,
                            canvasWidth = size.width.roundToInt(),
                            canvasHeight = size.height.roundToInt(),
                            density = densityPx,
                            timeText = timeText,
                            config = config,
                            typeface = typeface,
                            backgroundBitmap = bgForClock,
                            pass = clockPass,
                            animPhase = animPhase
                        )
                    }
                }
            }

            // Layer 2b: Custom Stickers (behind foreground subject)
            val stickerBitmapMap = remember(config.stickers.map { it.imagePath }.distinct()) {
                val map = mutableMapOf<String, Bitmap>()
                config.stickers.forEach { item ->
                    if (!map.containsKey(item.imagePath) && File(item.imagePath).exists()) {
                        BitmapFactory.decodeFile(item.imagePath)?.let { map[item.imagePath] = it }
                    }
                }
                map
            }
            if (config.stickers.any { it.layer == "behind_subject" }) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIntoCanvas { canvas ->
                        ClockGlassRenderer.drawStickersLayer(
                            canvas = canvas.nativeCanvas,
                            canvasWidth = size.width.roundToInt(),
                            canvasHeight = size.height.roundToInt(),
                            stickers = config.stickers,
                            targetLayer = "behind_subject",
                            resolveBitmap = { path -> stickerBitmapMap[path] }
                        )
                    }
                }
            }

            // Layer 3: Foreground transparent cutout subject
            if (config.depthEnabled &&
                data.originalImagePath != null &&
                data.foregroundImagePath != null &&
                File(data.foregroundImagePath).exists()
            ) {
                val fgRequest = remember(data.foregroundImagePath, coilTargetWidthPx) {
                    ImageRequest.Builder(context)
                        .data(File(data.foregroundImagePath))
                        .size(coilTargetWidthPx)
                        .crossfade(false)
                        .build()
                }
                Image(
                    painter = rememberAsyncImagePainter(fgRequest),
                    contentDescription = "Foreground subject",
                    contentScale = ContentScale.Crop,
                    modifier = photoTransformModifier
                )
            }

            // Layer 3b: Forward clock part (Hours Forward / Minutes Forward) drawn over subject
            if (data.originalImagePath != null && config.depthEnabled && config.depthMode != "Standard") {
                val typeface = remember(config.fontFamily) {
                    FontHelper.getTypeface(context, config.fontFamily)
                }
                val timeText = remember(config.clockFormat, config.is24HourFormat) {
                    formatPreviewClock(config.clockFormat, config.is24HourFormat)
                }
                val densityPx = density.density
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIntoCanvas { canvas ->
                        ClockGlassRenderer.drawClockLayer(
                            canvas = canvas.nativeCanvas,
                            canvasWidth = size.width.roundToInt(),
                            canvasHeight = size.height.roundToInt(),
                            density = densityPx,
                            timeText = timeText,
                            config = config,
                            typeface = typeface,
                            backgroundBitmap = bgForClock,
                            pass = ClockDrawPass.FRONT_ONLY,
                            animPhase = animPhase
                        )
                    }
                }
            }

            // Layer 3c: Custom Stickers (in front of subject & clock)
            if (config.stickers.any { it.layer == "in_front" }) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIntoCanvas { canvas ->
                        ClockGlassRenderer.drawStickersLayer(
                            canvas = canvas.nativeCanvas,
                            canvasWidth = size.width.roundToInt(),
                            canvasHeight = size.height.roundToInt(),
                            stickers = config.stickers,
                            targetLayer = "in_front",
                            resolveBitmap = { path -> stickerBitmapMap[path] }
                        )
                    }
                }
            }

            // Layer 4: Date widget (HUD element on top)
            if (config.showDate) {
                val dateText = remember(config.dateFormat, config.dateAllCaps, config.dateLocale) {
                    formatPreviewDate(config.dateFormat, config.dateAllCaps, config.dateLocale)
                }
                if (config.liquidGlassClockEnabled && config.dateLiquidGlassEnabled) {
                    val densityPx = density.density
                    val dateTypeface = remember(config.dateFont) {
                        FontHelper.getTypeface(context, config.dateFont)
                    }
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawIntoCanvas { canvas ->
                            ClockGlassRenderer.drawDateLayer(
                                canvas = canvas.nativeCanvas,
                                canvasWidth = size.width.roundToInt(),
                                canvasHeight = size.height.roundToInt(),
                                density = densityPx,
                                dateText = dateText,
                                config = config,
                                backgroundBitmap = bgForClock,
                                alignTop = true,
                                dateTypeface = dateTypeface,
                                shimmerPhase = animPhase
                            )
                        }
                    }
                } else {
                    val dateOffsetX = ((config.dateHorizontalPos - 0.5f) * widthPx).roundToInt()
                    val dateY = (config.dateVerticalPos * heightPx).roundToInt()
                    val dateFontSp = with(density) { (config.dateFontSize * widthPx).toSp() }
                    val dateFontFamily = remember(config.dateFont) {
                        FontHelper.getComposeFontFamily(context, config.dateFont)
                    }

                    val dateAngle = when (config.dateOrientation) {
                        "vertical_down" -> 90f
                        "vertical_up" -> -90f
                        else -> 0f
                    }
                    Text(
                        text = dateText,
                        color = Color(config.dateColor),
                        fontSize = dateFontSp,
                        fontFamily = dateFontFamily,
                        fontWeight = if (config.dateBold) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            shadow = if (config.dateShadowEnabled) {
                                Shadow(
                                    color = Color.Black.copy(alpha = 0.54f),
                                    offset = Offset(0f, with(density) { 2.dp.toPx() }),
                                    blurRadius = with(density) { 4.dp.toPx() }
                                )
                            } else {
                                null
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(dateOffsetX, dateY) }
                            .graphicsLayer { rotationZ = dateAngle }
                    )
                }
            }

            // Layer 5: Custom Text / Second Widget Slot
            if (config.customTextEnabled && config.customText.isNotBlank()) {
                val batteryPct = remember(config.customTextEnabled, config.customText) {
                    if (config.customText.contains("{BATTERY}", ignoreCase = true)) {
                        ClockGlassRenderer.readBatteryPercent(context)
                    } else null
                }
                val customTypeface = remember(config.dateFont) {
                    FontHelper.getTypeface(context, config.dateFont)
                }
                val densityPx = density.density
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIntoCanvas { canvas ->
                        ClockGlassRenderer.drawCustomTextLayer(
                            canvas = canvas.nativeCanvas,
                            canvasWidth = size.width.roundToInt(),
                            canvasHeight = size.height.roundToInt(),
                            density = densityPx,
                            rawText = config.customText,
                            config = config,
                            typeface = customTypeface,
                            backgroundBitmap = bgForClock,
                            batteryPercent = batteryPct,
                            animPhase = animPhase
                        )
                    }
                }
            }

            // Optional 3x3 alignment grid overlay (from AppSettings.showGrid)
            if (showGrid && data.originalImagePath != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val gridColor = Color.White.copy(alpha = 0.25f)
                    val w = size.width
                    val h = size.height
                    drawLine(gridColor, Offset(w / 3f, 0f), Offset(w / 3f, h), strokeWidth = 1f)
                    drawLine(gridColor, Offset(2f * w / 3f, 0f), Offset(2f * w / 3f, h), strokeWidth = 1f)
                    drawLine(gridColor, Offset(0f, h / 3f), Offset(w, h / 3f), strokeWidth = 1f)
                    drawLine(gridColor, Offset(0f, 2f * h / 3f), Offset(w, 2f * h / 3f), strokeWidth = 1f)
                }
            }
        }
    }

    if (showFrame) {
        val screenAspectRatio = remember(context) {
            getRealScreenAspectRatio(context)
        }
        Box(
            modifier = modifier
                .aspectRatio(screenAspectRatio)
                .shadow(10.dp, RoundedCornerShape(24.dp))
                .background(AppColors.SecondaryBg, RoundedCornerShape(24.dp))
                .border(2.dp, AppColors.InactiveColor, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(22.dp))
        ) {
            previewContent()
        }
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            previewContent()
        }
    }
}

fun formatPreviewClock(clockFormat: String, is24Hour: Boolean): String {
    val hourToken = if (is24Hour) "HH" else "hh"
    val pattern = when (clockFormat) {
        "HHMM" -> "${hourToken}mm"
        "HH:MM:SS" -> "$hourToken:mm:ss"
        "HH.MM" -> "$hourToken.mm"
        "HH/MM" -> "$hourToken/mm"
        "HH MM" -> "$hourToken mm"
        else -> "$hourToken:mm"
    }
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
}

fun formatPreviewDate(format: String, allCaps: Boolean, localeTag: String = ""): String {
    val locale = if (localeTag.isBlank()) Locale.ENGLISH else Locale.forLanguageTag(localeTag)
    val raw = try {
        SimpleDateFormat(format, locale).format(Date())
    } catch (_: Exception) {
        SimpleDateFormat("EEE, MMM dd", locale).format(Date())
    }
    return if (allCaps) raw.uppercase(locale) else raw
}

/**
 * Renders a 360x780 thumbnail bitmap offscreen for saving project cards.
 */
fun renderProjectThumbnail(
    context: Context,
    data: WallpaperData,
    config: WallpaperConfig,
    width: Int = 360,
    height: Int = 0
): Bitmap? {
    val resolvedHeight = if (height > 0) {
        height
    } else {
        (width.toFloat() / getRealScreenAspectRatio(context)).roundToInt().coerceAtLeast(1)
    }
    val bitmap = Bitmap.createBitmap(width, resolvedHeight, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.parseColor("#121212"))

    val bgPath = data.originalImagePath
    val bgForClock = if (bgPath != null && File(bgPath).exists()) {
        val bg = BitmapFactory.decodeFile(bgPath)
        if (bg != null) {
            drawCenterCrop(canvas, bg, width, resolvedHeight, config.photoScale, config.photoOffsetX, config.photoOffsetY)
            bg.recycle()
        }
        bitmap.copy(Bitmap.Config.ARGB_8888, false)
    } else null

    // Clock
    val density = context.resources.displayMetrics.density
    val thumbTime = formatPreviewClock(config.clockFormat, config.is24HourFormat)
    val thumbTypeface = FontHelper.getTypeface(context, config.fontFamily)
    ClockGlassRenderer.drawClockLayer(
        canvas = canvas,
        canvasWidth = width,
        canvasHeight = resolvedHeight,
        density = density,
        timeText = thumbTime,
        config = config,
        typeface = thumbTypeface,
        backgroundBitmap = bgForClock,
        pass = if (config.depthEnabled && config.depthMode != "Standard") ClockDrawPass.BACK_ONLY else ClockDrawPass.ALL
    )
    // Behind-subject stickers
    val thumbStickerCache = mutableMapOf<String, Bitmap>()
    fun resolveThumbSticker(path: String): Bitmap? {
        thumbStickerCache[path]?.let { return it }
        if (!File(path).exists()) return null
        return BitmapFactory.decodeFile(path)?.also { thumbStickerCache[path] = it }
    }
    ClockGlassRenderer.drawStickersLayer(canvas, width, resolvedHeight, config.stickers, "behind_subject", ::resolveThumbSticker)

    // Foreground
    val fgPath = data.foregroundImagePath
    if (config.depthEnabled && fgPath != null && File(fgPath).exists()) {
        val fg = BitmapFactory.decodeFile(fgPath)
        if (fg != null) {
            drawCenterCrop(canvas, fg, width, resolvedHeight, config.photoScale, config.photoOffsetX, config.photoOffsetY)
            fg.recycle()
        }
    }
    if (config.depthEnabled && config.depthMode != "Standard") {
        ClockGlassRenderer.drawClockLayer(
            canvas = canvas,
            canvasWidth = width,
            canvasHeight = resolvedHeight,
            density = density,
            timeText = thumbTime,
            config = config,
            typeface = thumbTypeface,
            backgroundBitmap = bgForClock,
            pass = ClockDrawPass.FRONT_ONLY
        )
    }

    // In-front stickers
    ClockGlassRenderer.drawStickersLayer(canvas, width, resolvedHeight, config.stickers, "in_front", ::resolveThumbSticker)
    thumbStickerCache.values.forEach { if (!it.isRecycled) it.recycle() }

    // Date
    if (config.showDate) {
        val dateText = formatPreviewDate(config.dateFormat, config.dateAllCaps, config.dateLocale)
        val thumbDateTypeface = FontHelper.getTypeface(context, config.dateFont)
        ClockGlassRenderer.drawDateLayer(
            canvas = canvas,
            canvasWidth = width,
            canvasHeight = resolvedHeight,
            density = density,
            dateText = dateText,
            config = config,
            backgroundBitmap = bgForClock,
            alignTop = true,
            dateTypeface = thumbDateTypeface
        )
    }
    bgForClock?.recycle()

    return bitmap
}

private fun drawCenterCrop(
    canvas: android.graphics.Canvas,
    src: Bitmap,
    dstW: Int,
    dstH: Int,
    scale: Float = 1f,
    offsetX: Float = 0f,
    offsetY: Float = 0f
) {
    val srcRatio = src.width.toFloat() / src.height.toFloat()
    val dstRatio = dstW.toFloat() / dstH.toFloat()
    val srcRect = if (srcRatio > dstRatio) {
        val newW = (src.height * dstRatio).roundToInt()
        val left = (src.width - newW) / 2
        Rect(left, 0, left + newW, src.height)
    } else {
        val newH = (src.width / dstRatio).roundToInt()
        val top = (src.height - newH) / 2
        Rect(0, top, src.width, top + newH)
    }
    canvas.save()
    val safeScale = scale.coerceIn(1f, 3f)
    canvas.translate(offsetX * dstW * 0.5f, offsetY * dstH * 0.5f)
    canvas.scale(safeScale, safeScale, dstW / 2f, dstH / 2f)
    canvas.drawBitmap(src, srcRect, Rect(0, 0, dstW, dstH), null)
    canvas.restore()
}

fun getRealScreenAspectRatio(context: Context): Float {
    return try {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? android.view.WindowManager
        if (wm != null) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                val bounds = wm.maximumWindowMetrics.bounds
                val w = minOf(bounds.width(), bounds.height()).toFloat()
                val h = maxOf(bounds.width(), bounds.height()).toFloat()
                if (w > 0f && h > 0f) return w / h
            } else {
                val dm = android.util.DisplayMetrics()
                @Suppress("DEPRECATION")
                wm.defaultDisplay.getRealMetrics(dm)
                val w = minOf(dm.widthPixels, dm.heightPixels).toFloat()
                val h = maxOf(dm.widthPixels, dm.heightPixels).toFloat()
                if (w > 0f && h > 0f) return w / h
            }
        }
        9f / 19.5f
    } catch (_: Exception) {
        9f / 19.5f
    }
}

// Interactive wallpaper color sampler and extracted swatch dialog
package com.dipesht16.riftwalls.ui.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dipesht16.riftwalls.service.BitmapLoader
import com.dipesht16.riftwalls.ui.theme.AppColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.sqrt

private class ColorBucket(
    var rSum: Long = 0L,
    var gSum: Long = 0L,
    var bSum: Long = 0L,
    var count: Int = 0
)

@Composable
fun PickFromImageButton(
    label: String = "Pick Color from Image",
    isEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isEnabled) 1f else 0.45f)
            .clip(RoundedCornerShape(14.dp))
            .liquidGlass(shape = RoundedCornerShape(14.dp), surfaceAlpha = 0.16f)
            .clickable(enabled = isEnabled) { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Canvas(modifier = Modifier.size(15.dp)) {
            val r = size.minDimension / 2f
            drawCircle(
                color = AppColors.AccentGold,
                radius = r * 0.85f,
                style = Stroke(width = 1.8.dp.toPx())
            )
            drawCircle(
                color = AppColors.AccentGold,
                radius = r * 0.30f
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = AppColors.AccentGold,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
fun ImageColorPickerDialog(
    imagePath: String?,
    initialColor: Int,
    onDismiss: () -> Unit,
    onColorPicked: (Int) -> Unit
) {
    var bitmap by remember(imagePath) { mutableStateOf<Bitmap?>(null) }
    var swatches by remember(imagePath) { mutableStateOf<List<Int>>(emptyList()) }
    var isLoading by remember(imagePath) { mutableStateOf(true) }
    var selectedColor by remember(imagePath, initialColor) {
        mutableIntStateOf(initialColor or 0xFF000000.toInt())
    }
    var touchNorm by remember(imagePath) { mutableStateOf<Offset?>(null) }
    var isTouching by remember { mutableStateOf(false) }

    LaunchedEffect(imagePath) {
        isLoading = true
        val result = withContext(Dispatchers.IO) {
            val loaded = imagePath?.let { BitmapLoader.loadOptimizedBitmap(it, 720, 1280) }
            val safeBmp = if (
                loaded != null &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                loaded.config == Bitmap.Config.HARDWARE
            ) {
                loaded.copy(Bitmap.Config.ARGB_8888, false)
            } else {
                loaded
            }
            val extracted = safeBmp?.let { extractWallpaperSwatches(it) } ?: emptyList()
            safeBmp to extracted
        }
        bitmap = result.first
        swatches = result.second
        isLoading = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xF5141418))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pick Color from Image",
                        color = AppColors.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tap or drag anywhere on the wallpaper",
                        color = AppColors.TextSecondary,
                        fontSize = 11.5.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = String.format("#%06X", 0xFFFFFF and selectedColor),
                        color = AppColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(selectedColor))
                            .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 220.dp, max = 360.dp),
                contentAlignment = Alignment.Center
            ) {
                val bmp = bitmap
                when {
                    isLoading -> {
                        CircularProgressIndicator(color = AppColors.AccentGold)
                    }
                    bmp == null || bmp.isRecycled -> {
                        Text(
                            text = "Could not load wallpaper image",
                            color = AppColors.TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                    else -> {
                        val imageBitmap = remember(bmp) { bmp.asImageBitmap() }
                        val ratio = (bmp.width.toFloat() / bmp.height.toFloat()).coerceIn(0.35f, 2.2f)
                        Box(
                            modifier = Modifier
                                .heightIn(max = 360.dp)
                                .aspectRatio(ratio, matchHeightConstraintsFirst = ratio < 1f)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                                .pointerInput(bmp) {
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        down.consume()
                                        isTouching = true
                                        sampleColorAt(bmp, down.position, size)?.let { (norm, argb) ->
                                            touchNorm = norm
                                            selectedColor = argb
                                        }
                                        while (true) {
                                            val event = awaitPointerEvent()
                                            val active = event.changes.firstOrNull { it.pressed }
                                            if (active != null) {
                                                active.consume()
                                                sampleColorAt(bmp, active.position, size)?.let { (norm, argb) ->
                                                    touchNorm = norm
                                                    selectedColor = argb
                                                }
                                            } else {
                                                break
                                            }
                                        }
                                        isTouching = false
                                    }
                                }
                        ) {
                            Image(
                                bitmap = imageBitmap,
                                contentDescription = "Wallpaper color sampler",
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                            touchNorm?.let { norm ->
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val cx = norm.x * size.width
                                    val cy = norm.y * size.height
                                    drawCircle(
                                        color = Color.Black.copy(alpha = 0.7f),
                                        radius = 12.dp.toPx(),
                                        center = Offset(cx, cy),
                                        style = Stroke(width = 3.5.dp.toPx())
                                    )
                                    drawCircle(
                                        color = Color.White,
                                        radius = 12.dp.toPx(),
                                        center = Offset(cx, cy),
                                        style = Stroke(width = 2.dp.toPx())
                                    )
                                    drawCircle(
                                        color = Color(selectedColor),
                                        radius = 5.dp.toPx(),
                                        center = Offset(cx, cy)
                                    )
                                    if (isTouching) {
                                        val loupeRadius = 24.dp.toPx()
                                        val offsetDist = 54.dp.toPx()
                                        val loupeY = if (cy - offsetDist - loupeRadius > 4f) {
                                            cy - offsetDist
                                        } else {
                                            (cy + offsetDist).coerceAtMost(size.height - loupeRadius - 4f)
                                        }
                                        val loupeX = cx.coerceIn(loupeRadius + 4f, size.width - loupeRadius - 4f)
                                        drawCircle(
                                            color = Color.Black.copy(alpha = 0.55f),
                                            radius = loupeRadius + 3.dp.toPx(),
                                            center = Offset(loupeX, loupeY)
                                        )
                                        drawCircle(
                                            color = Color(selectedColor),
                                            radius = loupeRadius,
                                            center = Offset(loupeX, loupeY)
                                        )
                                        drawCircle(
                                            color = Color.White,
                                            radius = loupeRadius,
                                            center = Offset(loupeX, loupeY),
                                            style = Stroke(width = 2.5.dp.toPx())
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (swatches.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Extracted from Wallpaper",
                    color = AppColors.TextSecondary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    swatches.forEach { swatchArgb ->
                        val isPicked = (selectedColor and 0xFFFFFF) == (swatchArgb and 0xFFFFFF)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(swatchArgb))
                                .border(
                                    width = if (isPicked) 2.5.dp else 1.dp,
                                    color = if (isPicked) AppColors.AccentGold else Color.White.copy(alpha = 0.35f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    selectedColor = swatchArgb
                                    touchNorm = null
                                }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Cancel",
                        color = AppColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                TextButton(onClick = { onColorPicked(selectedColor) }) {
                    Text(
                        text = "Use Color",
                        color = AppColors.AccentGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun sampleColorAt(bitmap: Bitmap, pos: Offset, containerSize: IntSize): Pair<Offset, Int>? {
    if (bitmap.isRecycled || bitmap.width <= 0 || bitmap.height <= 0) return null
    if (containerSize.width <= 0 || containerSize.height <= 0) return null
    val nx = (pos.x / containerSize.width.toFloat()).coerceIn(0f, 1f)
    val ny = (pos.y / containerSize.height.toFloat()).coerceIn(0f, 1f)
    val cx = (nx * (bitmap.width - 1)).toInt().coerceIn(0, bitmap.width - 1)
    val cy = (ny * (bitmap.height - 1)).toInt().coerceIn(0, bitmap.height - 1)
    // Average a 5x5 patch so grainy/textured wallpapers sample smoothly
    var rSum = 0
    var gSum = 0
    var bSum = 0
    var count = 0
    val radius = 2
    for (dy in -radius..radius) {
        val py = (cy + dy).coerceIn(0, bitmap.height - 1)
        for (dx in -radius..radius) {
            val px = (cx + dx).coerceIn(0, bitmap.width - 1)
            val pixel = bitmap.getPixel(px, py)
            rSum += AndroidColor.red(pixel)
            gSum += AndroidColor.green(pixel)
            bSum += AndroidColor.blue(pixel)
            count++
        }
    }
    val argb = AndroidColor.rgb(rSum / count, gSum / count, bSum / count)
    return Offset(nx, ny) to argb
}

private fun colorDist(c1: Int, c2: Int): Float {
    val dr = (AndroidColor.red(c1) - AndroidColor.red(c2)).toFloat()
    val dg = (AndroidColor.green(c1) - AndroidColor.green(c2)).toFloat()
    val db = (AndroidColor.blue(c1) - AndroidColor.blue(c2)).toFloat()
    return sqrt(dr * dr + dg * dg + db * db)
}

internal suspend fun extractSwatchesFromPath(imagePath: String, maxSwatches: Int = 6): List<Int> =
    withContext(Dispatchers.IO) {
        val loaded = BitmapLoader.loadOptimizedBitmap(imagePath, 240, 420) ?: return@withContext emptyList()
        val safeBmp = if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            loaded.config == Bitmap.Config.HARDWARE
        ) {
            loaded.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            loaded
        }
        val swatches = safeBmp?.let { extractWallpaperSwatches(it, maxSwatches) } ?: emptyList()
        if (safeBmp !== loaded) safeBmp?.recycle()
        swatches
    }

internal fun extractWallpaperSwatches(bitmap: Bitmap, maxSwatches: Int = 6): List<Int> {
    if (bitmap.isRecycled || bitmap.width <= 0 || bitmap.height <= 0) return emptyList()
    val buckets = HashMap<Int, ColorBucket>()
    val grid = 20
    for (gy in 0 until grid) {
        val py = ((gy + 0.5f) / grid * bitmap.height).toInt().coerceIn(0, bitmap.height - 1)
        for (gx in 0 until grid) {
            val px = ((gx + 0.5f) / grid * bitmap.width).toInt().coerceIn(0, bitmap.width - 1)
            val pixel = bitmap.getPixel(px, py)
            if (AndroidColor.alpha(pixel) < 128) continue
            val r = AndroidColor.red(pixel)
            val g = AndroidColor.green(pixel)
            val b = AndroidColor.blue(pixel)
            val key = ((r / 24) shl 10) or ((g / 24) shl 5) or (b / 24)
            val bucket = buckets.getOrPut(key) { ColorBucket() }
            bucket.rSum += r
            bucket.gSum += g
            bucket.bSum += b
            bucket.count++
        }
    }
    val hsv = FloatArray(3)
    val ranked = buckets.values.map { b ->
        val r = (b.rSum / b.count).toInt()
        val g = (b.gSum / b.count).toInt()
        val bl = (b.bSum / b.count).toInt()
        val argb = AndroidColor.rgb(r, g, bl)
        AndroidColor.colorToHSV(argb, hsv)
        val score = b.count * (1f + hsv[1] * 1.4f)
        argb to score
    }.sortedByDescending { it.second }.map { it.first }

    val picked = ArrayList<Int>(maxSwatches)
    for (minDist in listOf(56f, 28f)) {
        for (candidate in ranked) {
            if (picked.size >= maxSwatches) break
            if (picked.none { colorDist(it, candidate) < minDist }) {
                picked.add(candidate)
            }
        }
    }
    return picked
}

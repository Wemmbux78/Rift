package com.dipesht16.riftwalls.ui.components

import android.content.Context
import android.graphics.Color as AndroidColor
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.dipesht16.riftwalls.R
import com.dipesht16.riftwalls.ui.theme.AppColors
import java.io.File
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

val LocalStudioWallpaperPath = compositionLocalOf<String?> { null }

private object RecentColorsStore {
    private const val PREFS_NAME = "rift_recent_colors"
    private const val KEY_COLORS = "recent_colors_csv"
    private const val MAX_RECENT = 5

    fun getRecentColors(context: Context): List<Int> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_COLORS, null) ?: return emptyList()
        return raw.split(',')
            .mapNotNull { it.toIntOrNull() }
            .take(MAX_RECENT)
    }

    fun recordColors(context: Context, vararg colors: Int) {
        val current = getRecentColors(context).toMutableList()
        colors.forEach { argb ->
            val opaque = argb or 0xFF000000.toInt()
            current.removeAll { (it and 0xFFFFFF) == (opaque and 0xFFFFFF) }
            current.add(0, opaque)
        }
        val trimmed = current.take(MAX_RECENT)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_COLORS, trimmed.joinToString(","))
            .apply()
    }
}

private data class GradientPreset(
    val name: String,
    val start: Int,
    val end: Int,
    val angle: Float = 90f
)

private val GRADIENT_PRESETS = listOf(
    GradientPreset("Sunset", 0xFFFF7E5F.toInt(), 0xFFFEB47B.toInt(), 90f),
    GradientPreset("Cyber", 0xFF00F2FE.toInt(), 0xFFFF00C8.toInt(), 45f),
    GradientPreset("Gold", 0xFFFFE259.toInt(), 0xFFFFA751.toInt(), 90f),
    GradientPreset("Ice", 0xFFFFFFFF.toInt(), 0xFF74EBD5.toInt(), 90f),
    GradientPreset("Aurora", 0xFF43E97B.toInt(), 0xFF38F9D7.toInt(), 135f),
    GradientPreset("Violet", 0xFFA18CD1.toInt(), 0xFFFBC2EB.toInt(), 90f),
    GradientPreset("Ember", 0xFFFF512F.toInt(), 0xFFDD2476.toInt(), 90f),
    GradientPreset("Silver", 0xFFFFFFFF.toInt(), 0xFF6B7280.toInt(), 90f)
)

/**
 * Compact Studio row displaying the active solid color circle, an Edit button that opens
 * [ColorPickerBottomSheet], and a Reset button.
 */
@Composable
fun StudioColorPickerRow(
    title: String,
    selectedColor: Int,
    defaultColor: Int = -1,
    isEnabled: Boolean,
    onColorSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var showSheet by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isEnabled) 1f else 0.45f),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = if (isEnabled) AppColors.TextPrimary else AppColors.TextMuted,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                    .padding(2.5.dp)
                    .clip(CircleShape)
                    .background(Color(selectedColor))
                    .clickable(enabled = isEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showSheet = true
                    }
            )
            Row(
                modifier = Modifier
                    .height(32.dp)
                    .liquidGlass(shape = RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .clickable(enabled = isEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showSheet = true
                    }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit $title",
                    tint = AppColors.TextPrimary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(R.string.color_edit),
                    color = AppColors.TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            if (isEnabled) {
                LiquidGlassResetButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onColorSelected(defaultColor)
                    },
                    contentDescription = "Reset $title"
                )
            }
        }
    }

    if (showSheet) {
        ColorPickerBottomSheet(
            title = "Edit $title",
            initialColor = selectedColor,
            defaultColor = defaultColor,
            onDismiss = { showSheet = false },
            onApply = { picked ->
                onColorSelected(picked)
                showSheet = false
            }
        )
    }
}

/**
 * Standalone Gradient toggle + inline live controls (Start/End color stops, Swap,
 * curated presets, quick direction chips, and Angle slider) so users see the clock/date
 * update in real time as they adjust the angle or colors.
 */
@Composable
fun StudioGradientControls(
    label: String = "Gradient Color",
    subtitle: String = "Blend two colors smoothly",
    enabled: Boolean,
    isSectionEnabled: Boolean,
    startColor: Int,
    endColor: Int,
    angle: Float,
    defaultStartColor: Int = 0xFF00F2FE.toInt(),
    defaultEndColor: Int = 0xFFFF00C8.toInt(),
    onToggle: (Boolean) -> Unit,
    onStartColorChanged: (Int) -> Unit,
    onEndColorChanged: (Int) -> Unit,
    onSwapColors: () -> Unit,
    onAngleChanged: (Float) -> Unit,
    onPresetSelected: (start: Int, end: Int, angle: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var editingStop by remember { mutableStateOf<Int?>(null) } // 0 = start, 1 = end

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isSectionEnabled) 1f else 0.45f)
    ) {
        StudioToggleRow(
            label = label,
            subtitle = subtitle,
            checked = enabled,
            isEnabled = isSectionEnabled,
            onCheckedChange = { checked ->
                onToggle(checked)
            }
        )

        AnimatedVisibility(
            visible = enabled && isSectionEnabled,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Start / Swap / End stop row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0 to "Start" to startColor, 1 to "End" to endColor).forEach { (pair, stopArgb) ->
                        val (idx, stopLabel) = pair
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .liquidGlass(shape = RoundedCornerShape(50))
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    editingStop = idx
                                }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(stopArgb))
                                    .border(1.2.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                            )
                            Column {
                                Text(
                                    text = if (idx == 0) stringResource(R.string.gradient_start) else stringResource(R.string.gradient_end),
                                    color = AppColors.TextSecondary,
                                    fontSize = 10.sp,
                                    lineHeight = 10.sp
                                )
                                Text(
                                    text = formatHex(stopArgb),
                                    color = AppColors.TextPrimary,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 13.sp
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .liquidGlass(shape = CircleShape)
                            .clip(CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSwapColors()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "Swap gradient colors",
                            tint = AppColors.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Curated presets row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(GRADIENT_PRESETS) { preset ->
                        val isActive = startColor == preset.start && endColor == preset.end
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(preset.start), Color(preset.end))
                                    )
                                )
                                .border(
                                    width = if (isActive) 2.dp else 1.dp,
                                    color = if (isActive) AppColors.AccentGold else Color.White.copy(alpha = 0.35f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onPresetSelected(preset.start, preset.end, preset.angle)
                                }
                        )
                    }
                }

                // Angle slider + quick direction chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.gradient_angle),
                        color = AppColors.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0f to "→", 90f to "↓", 45f to "↘", 315f to "↗").forEach { (deg, arrow) ->
                            val selected = kotlin.math.abs(angle - deg) < 1f
                            Box(
                                modifier = Modifier
                                    .size(width = 32.dp, height = 26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (selected) AppColors.AccentGold else Color.White.copy(alpha = 0.1f)
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onAngleChanged(deg)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = arrow,
                                    color = if (selected) Color.Black else AppColors.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                DepthSliderRow(
                    label = "Gradient Angle",
                    valueText = "${angle.roundToInt()}°",
                    value = angle,
                    min = 0f,
                    max = 360f,
                    isEnabled = isSectionEnabled,
                    onValueChange = onAngleChanged,
                    onReset = { onAngleChanged(90f) }
                )
            }
        }
    }

    if (editingStop != null) {
        val isStart = editingStop == 0
        ColorPickerBottomSheet(
            title = if (isStart) "Start Color" else "End Color",
            initialColor = if (isStart) startColor else endColor,
            defaultColor = if (isStart) defaultStartColor else defaultEndColor,
            onDismiss = { editingStop = null },
            onApply = { picked ->
                if (isStart) onStartColorChanged(picked) else onEndColorChanged(picked)
                editingStop = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorPickerBottomSheet(
    title: String,
    initialColor: Int,
    defaultColor: Int = -1,
    imagePath: String? = LocalStudioWallpaperPath.current,
    allowGradient: Boolean = false,
    initialGradientEnabled: Boolean = false,
    initialSecondaryColor: Int = 0xFF74EBD5.toInt(),
    initialGradientAngle: Float = 90f,
    onDismiss: () -> Unit,
    onApply: (Int) -> Unit,
    onApplyGradient: ((startColor: Int, endColor: Int, angle: Float) -> Unit)? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val hasValidImage = remember(imagePath) { !imagePath.isNullOrBlank() && File(imagePath).exists() }
    var imageSwatches by remember(imagePath) { mutableStateOf<List<Int>>(emptyList()) }
    val recentColors = remember { RecentColorsStore.getRecentColors(context) }

    LaunchedEffect(imagePath, hasValidImage) {
        imageSwatches = if (hasValidImage && imagePath != null) {
            extractSwatchesFromPath(imagePath, maxSwatches = 6)
        } else {
            emptyList()
        }
    }

    var isGradientMode by remember(initialGradientEnabled, allowGradient) {
        mutableStateOf(allowGradient && initialGradientEnabled)
    }
    var activeStop by remember { mutableIntStateOf(0) } // 0 = start, 1 = end
    var startArgb by remember(initialColor) { mutableIntStateOf(initialColor) }
    var endArgb by remember(initialSecondaryColor) { mutableIntStateOf(initialSecondaryColor) }
    var gradientAngle by remember(initialGradientAngle) { mutableFloatStateOf(initialGradientAngle) }

    val initialHsv = remember(initialColor) {
        FloatArray(3).also { AndroidColor.colorToHSV(initialColor, it) }
    }
    var hue by remember(initialColor) { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember(initialColor) { mutableFloatStateOf(initialHsv[1]) }
    var value by remember(initialColor) { mutableFloatStateOf(initialHsv[2]) }
    var hexText by remember(initialColor) { mutableStateOf(formatHex(initialColor)) }

    val currentArgb = AndroidColor.HSVToColor(floatArrayOf(hue, saturation, value))
    val currentColor = Color(currentArgb)

    fun loadColorIntoPicker(argb: Int) {
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(argb, hsv)
        hue = hsv[0]
        saturation = hsv[1]
        value = hsv[2]
        hexText = formatHex(argb)
    }

    fun syncFromHsv(newH: Float = hue, newS: Float = saturation, newV: Float = value) {
        hue = newH.coerceIn(0f, 360f)
        saturation = newS.coerceIn(0f, 1f)
        value = newV.coerceIn(0f, 1f)
        val argb = AndroidColor.HSVToColor(floatArrayOf(hue, saturation, value))
        hexText = formatHex(argb)
        if (isGradientMode && activeStop == 1) {
            endArgb = argb
        } else {
            startArgb = argb
        }
    }

    fun switchStop(stop: Int) {
        if (activeStop == stop) return
        activeStop = stop
        loadColorIntoPicker(if (stop == 0) startArgb else endArgb)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppColors.SecondaryBg.copy(alpha = 0.96f),
        scrimColor = Color.Black.copy(alpha = 0.65f),
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        CompositionLocalProvider(LocalAppBackdrop provides null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .navigationBarsPadding()
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        color = AppColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .liquidGlass(shape = CircleShape)
                            .clip(CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDismiss()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = AppColors.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Solid | Gradient Segmented Toggle
                if (allowGradient && onApplyGradient != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(false to "Solid", true to "Gradient").forEach { (grad, label) ->
                            val selected = isGradientMode == grad
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .then(
                                        if (selected) {
                                            Modifier.background(AppColors.AccentGold)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable {
                                        if (isGradientMode != grad) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            isGradientMode = grad
                                            if (!grad) {
                                                activeStop = 0
                                                loadColorIntoPicker(startArgb)
                                            } else {
                                                loadColorIntoPicker(if (activeStop == 0) startArgb else endArgb)
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) Color.Black else AppColors.TextSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Gradient Controls (Live preview bar, Start/End stops, Swap, Presets, Angle)
                if (isGradientMode && allowGradient) {
                    Spacer(modifier = Modifier.height(14.dp))

                    // Live angled gradient preview bar
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                    ) {
                        val rad = Math.toRadians(gradientAngle.toDouble())
                        val dx = (cos(rad) * size.width * 0.5f).toFloat()
                        val dy = (sin(rad) * size.height * 0.5f).toFloat()
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(startArgb), Color(endArgb)),
                                start = Offset(cx - dx, cy - dy),
                                end = Offset(cx + dx, cy + dy)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Start / End Stop Pills + Swap Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(0 to "Start", 1 to "End").forEach { (idx, label) ->
                            val selected = activeStop == idx
                            val stopColor = if (idx == 0) startArgb else endArgb
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (selected) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f)
                                    )
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) AppColors.AccentGold else Color.White.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(50)
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        switchStop(idx)
                                    }
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(Color(stopColor))
                                        .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                                )
                                Text(
                                    text = "$label · ${formatHex(stopColor)}",
                                    color = if (selected) AppColors.TextPrimary else AppColors.TextSecondary,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .liquidGlass(shape = CircleShape)
                                .clip(CircleShape)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val tmp = startArgb
                                    startArgb = endArgb
                                    endArgb = tmp
                                    loadColorIntoPicker(if (activeStop == 0) startArgb else endArgb)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "Swap colors",
                                tint = AppColors.TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Curated presets row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(GRADIENT_PRESETS) { preset ->
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(Color(preset.start), Color(preset.end))
                                        )
                                    )
                                    .border(
                                        width = if (startArgb == preset.start && endArgb == preset.end) 2.dp else 1.dp,
                                        color = if (startArgb == preset.start && endArgb == preset.end) AppColors.AccentGold else Color.White.copy(alpha = 0.35f),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        startArgb = preset.start
                                        endArgb = preset.end
                                        gradientAngle = preset.angle
                                        loadColorIntoPicker(if (activeStop == 0) startArgb else endArgb)
                                    }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Angle slider + quick chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Angle",
                            color = AppColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(0f to "→", 90f to "↓", 45f to "↘", 315f to "↗").forEach { (deg, arrow) ->
                                val selected = kotlin.math.abs(gradientAngle - deg) < 1f
                                Box(
                                    modifier = Modifier
                                        .size(width = 30.dp, height = 24.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (selected) AppColors.AccentGold else Color.White.copy(alpha = 0.1f)
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            gradientAngle = deg
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = arrow,
                                        color = if (selected) Color.Black else AppColors.TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "${gradientAngle.roundToInt()}°",
                                color = AppColors.AccentGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.CenterVertically)
                                    .padding(start = 4.dp)
                            )
                        }
                    }
                    Slider(
                        value = gradientAngle,
                        onValueChange = { gradientAngle = it },
                        valueRange = 0f..360f,
                        colors = SliderDefaults.colors(
                            thumbColor = AppColors.AccentGold,
                            activeTrackColor = AppColors.AccentGold,
                            inactiveTrackColor = Color.White.copy(alpha = 0.18f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2D Hue × Saturation Spectrum + White-to-Dark Brightness Slider
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 2D Spectrum Rectangle
                    val spectrumShape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(spectrumShape)
                            .border(1.dp, Color.White.copy(alpha = 0.22f), spectrumShape)
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val newHue = (offset.x / w).coerceIn(0f, 1f) * 360f
                                    val newSat = 1f - (offset.y / h).coerceIn(0f, 1f)
                                    syncFromHsv(newH = newHue, newS = newSat)
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val newHue = (change.position.x / w).coerceIn(0f, 1f) * 360f
                                    val newSat = 1f - (change.position.y / h).coerceIn(0f, 1f)
                                    syncFromHsv(newH = newHue, newS = newSat)
                                }
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Horizontal rainbow hue
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Red,
                                        Color.Yellow,
                                        Color.Green,
                                        Color.Cyan,
                                        Color.Blue,
                                        Color.Magenta,
                                        Color.Red
                                    )
                                )
                            )
                            // Vertical saturation (full color at top -> white at bottom)
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.White)
                                )
                            )

                            // Selector dot inside spectrum
                            val dotX = (hue / 360f).coerceIn(0f, 1f) * size.width
                            val dotY = (1f - saturation).coerceIn(0f, 1f) * size.height
                            val center = Offset(dotX, dotY)
                            drawCircle(
                                color = currentColor,
                                radius = 10.dp.toPx(),
                                center = center
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 10.dp.toPx(),
                                center = center,
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.45f),
                                radius = 12.dp.toPx(),
                                center = center,
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                    }

                    // White-to-Dark Brightness Slider
                    val pureHueColor = Color(AndroidColor.HSVToColor(floatArrayOf(hue, saturation, 1f)))
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .fillMaxHeight()
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val newVal = 1f - (offset.y / h).coerceIn(0f, 1f)
                                    syncFromHsv(newV = newVal)
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val newVal = 1f - (change.position.y / h).coerceIn(0f, 1f)
                                    syncFromHsv(newV = newVal)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val trackW = 14.dp.toPx()
                            val trackLeft = (size.width - trackW) / 2f
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(pureHueColor, Color.Black)
                                ),
                                topLeft = Offset(trackLeft, 0f),
                                size = androidx.compose.ui.geometry.Size(trackW, size.height),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackW / 2f, trackW / 2f)
                            )
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.28f),
                                topLeft = Offset(trackLeft, 0f),
                                size = androidx.compose.ui.geometry.Size(trackW, size.height),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackW / 2f, trackW / 2f),
                                style = Stroke(width = 1.dp.toPx())
                            )

                            val thumbY = (1f - value).coerceIn(0f, 1f) * size.height
                            val thumbCenter = Offset(size.width / 2f, thumbY)
                            drawCircle(
                                color = currentColor,
                                radius = 11.dp.toPx(),
                                center = thumbCenter
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 11.dp.toPx(),
                                center = thumbCenter,
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.45f),
                                radius = 12.5.dp.toPx(),
                                center = thumbCenter,
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Live Preview Circle + Editable Hex Code Input
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .border(1.5.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .padding(3.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(currentColor)
                    )
                    OutlinedTextField(
                        value = hexText,
                        onValueChange = { raw ->
                            val cleaned = raw.uppercase().filter { it == '#' || it in '0'..'9' || it in 'A'..'F' }
                            val normalized = if (cleaned.startsWith("#")) cleaned.take(7) else "#${cleaned.take(6)}"
                            hexText = normalized
                            if (normalized.length == 7) {
                                try {
                                    val parsed = AndroidColor.parseColor(normalized)
                                    val hsv = FloatArray(3)
                                    AndroidColor.colorToHSV(parsed, hsv)
                                    hue = hsv[0]
                                    saturation = hsv[1]
                                    value = hsv[2]
                                    if (isGradientMode && activeStop == 1) {
                                        endArgb = parsed
                                    } else {
                                        startArgb = parsed
                                    }
                                } catch (_: Exception) {
                                }
                            }
                        },
                        singleLine = true,
                        label = { Text(stringResource(R.string.color_hex), color = AppColors.TextSecondary, fontSize = 12.sp) },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = AppColors.TextPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.AccentGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.24f),
                            cursorColor = AppColors.AccentGold
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Colors from Image (placed above Recent Colors)
                if (imageSwatches.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.color_from_image),
                        color = AppColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        imageSwatches.forEach { swatchArgb ->
                            val isPicked = (currentArgb and 0xFFFFFF) == (swatchArgb and 0xFFFFFF)
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(swatchArgb))
                                    .border(
                                        width = if (isPicked) 2.5.dp else 1.dp,
                                        color = if (isPicked) AppColors.AccentGold else Color.White.copy(alpha = 0.35f),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        loadColorIntoPicker(swatchArgb)
                                        if (isGradientMode && activeStop == 1) {
                                            endArgb = swatchArgb
                                        } else {
                                            startArgb = swatchArgb
                                        }
                                    }
                            )
                        }
                    }
                }

                // Recent Colors (up to 5)
                if (recentColors.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.color_recent),
                        color = AppColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        recentColors.forEach { recentArgb ->
                            val isPicked = (currentArgb and 0xFFFFFF) == (recentArgb and 0xFFFFFF)
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(recentArgb))
                                    .border(
                                        width = if (isPicked) 2.5.dp else 1.dp,
                                        color = if (isPicked) AppColors.AccentGold else Color.White.copy(alpha = 0.35f),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        loadColorIntoPicker(recentArgb)
                                        if (isGradientMode && activeStop == 1) {
                                            endArgb = recentArgb
                                        } else {
                                            startArgb = recentArgb
                                        }
                                    }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Bottom Reset & Apply Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .liquidGlass(shape = RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val hsv = FloatArray(3)
                                AndroidColor.colorToHSV(defaultColor, hsv)
                                syncFromHsv(hsv[0], hsv[1], hsv[2])
                            }
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.action_reset),
                            color = AppColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .liquidGlass(shape = RoundedCornerShape(50), isSelected = true)
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (isGradientMode && onApplyGradient != null) {
                                    RecentColorsStore.recordColors(context, endArgb, startArgb)
                                    onApplyGradient(startArgb, endArgb, gradientAngle)
                                } else {
                                    RecentColorsStore.recordColors(context, currentArgb)
                                    onApply(currentArgb)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.color_apply),
                            color = AppColors.AccentGold,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private fun formatHex(argb: Int): String = String.format("#%06X", 0xFFFFFF and argb)

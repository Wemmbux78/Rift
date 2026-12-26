package com.dipesht16.riftwalls.ui.components

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.window.Dialog
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.dipesht16.riftwalls.R
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.ui.theme.AppColors
import com.dipesht16.riftwalls.ui.theme.FontCategory
import com.dipesht16.riftwalls.ui.theme.FontHelper
import kotlin.math.roundToInt

@Composable
fun LiquidGlassAlertDialog(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null
) {
    val backdrop = LocalAppBackdrop.current
    val shape = RoundedCornerShape(26.dp)
    if (backdrop != null) {
        BackHandler(onBack = onDismissRequest)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .liquidGlass(backdrop = backdrop, shape = shape, useOpticalLens = true)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(22.dp)
            ) {
                title()
                Spacer(modifier = Modifier.height(12.dp))
                text()
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissButton != null) {
                        dismissButton()
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    confirmButton()
                }
            }
        }
    } else {
        Dialog(onDismissRequest = onDismissRequest) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 24.dp,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = 0.55f),
                        spotColor = Color.Black.copy(alpha = 0.55f)
                    )
                    .clip(shape)
                    .background(
                        if (AppColors.IsLight) {
                            Color.White.copy(alpha = 0.92f)
                        } else {
                            Color(0xFF0D0E14).copy(alpha = 0.88f)
                        }
                    )
                    .border(
                        width = 1.2.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (AppColors.IsLight) 0.95f else 0.72f),
                                Color.White.copy(alpha = if (AppColors.IsLight) 0.35f else 0.18f),
                                Color.White.copy(alpha = if (AppColors.IsLight) 0.25f else 0.14f),
                                Color.White.copy(alpha = if (AppColors.IsLight) 0.75f else 0.48f)
                            )
                        ),
                        shape = shape
                    )
                    .padding(22.dp)
            ) {
                title()
                Spacer(modifier = Modifier.height(12.dp))
                text()
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissButton != null) {
                        dismissButton()
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    confirmButton()
                }
            }
        }
    }
}

@Composable
fun DepthSliderRow(
    label: String,
    valueText: String,
    value: Float,
    min: Float,
    max: Float,
    isEnabled: Boolean,
    onValueChange: (Float) -> Unit,
    onReset: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val titleColor = if (isEnabled) AppColors.TextPrimary else AppColors.TextMuted
    val valColor = if (isEnabled) AppColors.AccentGold else AppColors.TextMuted

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = titleColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = valueText,
                    color = valColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                if (isEnabled && onReset != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    LiquidGlassResetButton(
                        contentDescription = "Reset $label",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onReset()
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LiquidGlassSliderTrack(
            value = value,
            min = min,
            max = max,
            isEnabled = isEnabled,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun LiquidGlassSliderTrack(
    value: Float,
    min: Float,
    max: Float,
    isEnabled: Boolean = true,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val clamped = value.coerceIn(min, max)
    val span = (max - min).takeIf { it > 0f } ?: 1f
    val fraction = ((clamped - min) / span).coerceIn(0f, 1f)

    var trackWidthPx by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var lastHapticStep by remember { mutableIntStateOf(-1) }
    val currentValue by rememberUpdatedState(clamped)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val detentSteps = 26

    fun performTickHaptic() {
        val flag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackConstants.SEGMENT_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        view.performHapticFeedback(flag, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
    }

    fun updateFromX(xPx: Float, forceSingleTick: Boolean = false) {
        if (trackWidthPx <= 0f) return
        val newFraction = (xPx / trackWidthPx).coerceIn(0f, 1f)
        val newVal = (min + newFraction * span).coerceIn(min, max)
        val newStep = (newFraction * detentSteps).roundToInt().coerceIn(0, detentSteps)
        if (forceSingleTick) {
            performTickHaptic()
            lastHapticStep = newStep
        } else if (newStep != lastHapticStep) {
            if (lastHapticStep != -1) {
                performTickHaptic()
            }
            lastHapticStep = newStep
        }
        currentOnValueChange(newVal)
    }

    Box(
        modifier = modifier
            .height(28.dp)
            .alpha(if (isEnabled) 1f else 0.45f)
            .liquidGlass(shape = RoundedCornerShape(50), surfaceAlpha = 0.12f, blurRadiusDp = 12f)
            .clip(RoundedCornerShape(50))
            .onSizeChanged { trackWidthPx = it.width.toFloat() }
                .pointerInput(isEnabled, min, max) {
                    if (!isEnabled) return@pointerInput
                    detectTapGestures { offset ->
                        updateFromX(offset.x, forceSingleTick = true)
                    }
                }
                .pointerInput(isEnabled, min, max) {
                    if (!isEnabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            lastHapticStep = (((currentValue - min) / span).coerceIn(0f, 1f) * detentSteps).roundToInt()
                            updateFromX(offset.x)
                        },
                        onDragEnd = {
                            isDragging = false
                            lastHapticStep = -1
                        },
                        onDragCancel = {
                            isDragging = false
                            lastHapticStep = -1
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            updateFromX(change.position.x)
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val corner = CornerRadius(h / 2f, h / 2f)

                // Outer subtle translucent refractive glass capsule track (no hard gray)
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.04f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    ),
                    cornerRadius = corner
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.26f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    ),
                    cornerRadius = corner,
                    style = Stroke(width = 1.dp.toPx())
                )

                // Fine precision dial grooves across the track
                val grooveInset = h * 0.55f
                val grooveSpan = (w - grooveInset * 2f).coerceAtLeast(1f)
                val grooveStroke = 0.85.dp.toPx()
                for (i in 0..detentSteps) {
                    val gx = grooveInset + (i.toFloat() / detentSteps) * grooveSpan
                    val isMajor = i % 4 == 0 || i == detentSteps
                    val topY = if (isMajor) h * 0.28f else h * 0.35f
                    val botY = if (isMajor) h * 0.72f else h * 0.65f
                    drawLine(
                        color = Color.White.copy(alpha = if (isMajor) 0.17f else 0.09f),
                        start = Offset(gx, topY),
                        end = Offset(gx, botY),
                        strokeWidth = grooveStroke,
                        cap = StrokeCap.Round
                    )
                }

                // Active Liquid Glass inner pill
                val minPillW = h
                val pillW = (minPillW + (w - minPillW) * fraction).coerceIn(minPillW, w)
                val pillCorner = CornerRadius(h / 2f, h / 2f)

                // Translucent refractive glass body
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDragging) 0.14f else 0.09f),
                            Color.White.copy(alpha = if (isDragging) 0.24f else 0.17f)
                        ),
                        startX = 0f,
                        endX = pillW
                    ),
                    topLeft = Offset(0f, 0f),
                    size = Size(pillW, h),
                    cornerRadius = pillCorner
                )

                // Subtle cool/gold refraction tint when enabled
                if (isEnabled) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                AppColors.AccentGold.copy(alpha = 0.04f),
                                AppColors.AccentGold.copy(alpha = if (isDragging) 0.18f else 0.11f)
                            ),
                            startX = 0f,
                            endX = pillW
                        ),
                        topLeft = Offset(0f, 0f),
                        size = Size(pillW, h),
                        cornerRadius = pillCorner
                    )
                }

                // Specular top-right catchlight near leading edge of the pill
                val catchCenter = Offset(
                    x = (pillW - h * 0.42f).coerceAtLeast(h * 0.42f),
                    y = h * 0.28f
                )
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDragging) 0.68f else 0.52f),
                            Color(0xFFB8E2FF).copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = catchCenter,
                        radius = h * 0.72f
                    ),
                    topLeft = Offset(0f, 0f),
                    size = Size(pillW, h),
                    cornerRadius = pillCorner
                )

                // Crisp liquid glass rim border around the active pill
                val inset = 0.75.dp.toPx()
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.35f),
                            Color.White.copy(alpha = if (isDragging) 0.88f else 0.70f),
                            Color.White.copy(alpha = 0.20f)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(pillW, h)
                    ),
                    topLeft = Offset(inset, inset),
                    size = Size((pillW - inset * 2f).coerceAtLeast(1f), (h - inset * 2f).coerceAtLeast(1f)),
                    cornerRadius = CornerRadius((h - inset * 2f) / 2f, (h - inset * 2f) / 2f),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
        }
}

@Composable
fun StudioToggleRow(
    label: String,
    subtitle: String,
    checked: Boolean,
    isEnabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = label,
                color = if (isEnabled) AppColors.TextPrimary else AppColors.TextMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = if (isEnabled) AppColors.TextSecondary else Color.DarkGray,
                fontSize = 11.sp
            )
        }
        LiquidGlassSwitch(
            checked = checked,
            onCheckedChange = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(it)
            },
            enabled = isEnabled
        )
    }
}

@Composable
fun LiquidGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val thumbProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "LiquidGlassSwitchThumb"
    )
    val trackColor by animateColorAsState(
        targetValue = when {
            checked -> AppColors.AccentGold
            AppColors.IsLight -> Color(0xFFD5DCE6)
            else -> Color(0xFF2E3138)
        },
        animationSpec = tween(durationMillis = 200),
        label = "LiquidGlassSwitchTrack"
    )
    val thumbColor by animateColorAsState(
        targetValue = when {
            checked -> Color(0xFF141414)
            AppColors.IsLight -> Color.White
            else -> Color(0xFFB8BDC7)
        },
        animationSpec = tween(durationMillis = 200),
        label = "LiquidGlassSwitchThumbColor"
    )
    val borderColor = if (checked) {
        AppColors.AccentGold
    } else if (AppColors.IsLight) {
        Color.Black.copy(alpha = 0.14f)
    } else {
        Color.White.copy(alpha = 0.16f)
    }
    Box(
        modifier = modifier
            .width(48.dp)
            .height(28.dp)
            .alpha(if (enabled) 1f else 0.42f)
            .clip(RoundedCornerShape(50))
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val corner = CornerRadius(h / 2f, h / 2f)

            drawRoundRect(
                color = trackColor,
                cornerRadius = corner
            )
            drawRoundRect(
                color = borderColor,
                cornerRadius = corner,
                style = Stroke(width = 1.dp.toPx())
            )

            val pad = 3.dp.toPx()
            val thumbDiameter = h - pad * 2f
            val travel = w - pad * 2f - thumbDiameter
            val thumbLeft = pad + travel * thumbProgress
            val thumbCenter = Offset(thumbLeft + thumbDiameter / 2f, h / 2f)
            val thumbRadius = thumbDiameter / 2f

            drawCircle(
                color = thumbColor,
                radius = thumbRadius,
                center = thumbCenter
            )
        }
    }
}

@Composable
fun LiquidGlassResetButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(24.dp)
            .liquidGlass(shape = CircleShape, surfaceAlpha = 0.14f, blurRadiusDp = 12f)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Restore,
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = 0.88f),
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
fun StudioSectionHeader(
    title: String,
    isEnabled: Boolean,
    onReset: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = if (isEnabled) AppColors.TextPrimary else AppColors.TextMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (isEnabled && onReset != null) {
            LiquidGlassResetButton(
                contentDescription = "Reset $title",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onReset()
                }
            )
        }
    }
}

@Composable
fun UnlockControlsHint() {
    Column {
        Spacer(modifier = Modifier.height(32.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.studio_unlock_hint),
                color = AppColors.AccentGold.copy(alpha = 0.6f),
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic
            )
        }
    }
}

@Composable
fun DateTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit,
    onReplayCustomText: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = config.showDate)
                .clickable(enabled = isEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onConfigChanged(config.copy(showDate = !config.showDate))
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.studio_show_date),
                    color = if (isEnabled) Color.White else Color.Gray,
                    fontSize = 16.sp
                )
                Text(
                    text = stringResource(R.string.studio_show_date_sub),
                    color = if (isEnabled) AppColors.TextMuted else Color.DarkGray,
                    fontSize = 13.sp
                )
            }
            LiquidGlassSwitch(
                checked = config.showDate,
                onCheckedChange = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onConfigChanged(config.copy(showDate = it))
                },
                enabled = isEnabled
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        val slidersEnabled = config.showDate && isEnabled
        Column(modifier = Modifier.alpha(if (slidersEnabled) 1f else 0.35f)) {
            DepthSliderRow(
                label = stringResource(R.string.studio_font_size),
                valueText = String.format("%.1f%%", config.dateFontSize * 100f),
                value = config.dateFontSize,
                min = 0.01f,
                max = 0.2f,
                isEnabled = slidersEnabled,
                onValueChange = { onConfigChanged(config.copy(dateFontSize = it)) }
            )
            Spacer(modifier = Modifier.height(20.dp))
            DepthSliderRow(
                label = stringResource(R.string.studio_horiz_pos),
                valueText = "${(config.dateHorizontalPos * 100f).roundToInt()}%",
                value = config.dateHorizontalPos,
                min = 0f,
                max = 2.0f,
                isEnabled = slidersEnabled,
                onValueChange = { onConfigChanged(config.copy(dateHorizontalPos = it)) }
            )
            Spacer(modifier = Modifier.height(20.dp))
            DepthSliderRow(
                label = stringResource(R.string.studio_vert_pos),
                valueText = "${(config.dateVerticalPos * 100f).roundToInt()}%",
                value = config.dateVerticalPos,
                min = 0f,
                max = 2.0f,
                isEnabled = slidersEnabled,
                onValueChange = { onConfigChanged(config.copy(dateVerticalPos = it)) }
            )
        }

        Spacer(modifier = Modifier.height(22.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = stringResource(R.string.studio_custom_text),
            color = if (isEnabled) Color.White else Color.Gray,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        StudioToggleRow(
            label = stringResource(R.string.studio_enable_custom_text),
            subtitle = stringResource(R.string.studio_custom_text_sub),
            checked = config.customTextEnabled,
            isEnabled = isEnabled,
            onCheckedChange = { onConfigChanged(config.copy(customTextEnabled = it)) }
        )
        if (config.customTextEnabled) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = config.customText,
                onValueChange = { onConfigChanged(config.copy(customText = it.take(48))) },
                singleLine = true,
                enabled = isEnabled,
                placeholder = { Text("e.g. Stay Focused • {BATTERY}", color = AppColors.TextMuted, fontSize = 13.sp) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AppColors.AccentGold,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
                    focusedTextColor = AppColors.TextPrimary,
                    unfocusedTextColor = AppColors.TextPrimary,
                    cursorColor = AppColors.AccentGold
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            StudioToggleRow(
                label = "All Caps",
                subtitle = "Display custom text in uppercase",
                checked = config.customTextAllCaps,
                isEnabled = isEnabled,
                onCheckedChange = { onConfigChanged(config.copy(customTextAllCaps = it)) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            StudioColorPickerRow(
                title = "Text Color",
                selectedColor = config.customTextColor,
                defaultColor = -1,
                isEnabled = isEnabled,
                onColorSelected = { onConfigChanged(config.copy(customTextColor = it)) }
            )
            Spacer(modifier = Modifier.height(18.dp))
            val fontPreviewSample = remember(config.customText, config.customTextAllCaps) {
                val cleaned = config.customText.trim()
                val raw = if (cleaned.isNotEmpty()) cleaned.take(7) else "Shift"
                if (config.customTextAllCaps) raw.uppercase() else raw
            }
            FontFamilyPickerSection(
                title = "Custom Text Font",
                selectedFontId = config.customTextFont,
                previewText = fontPreviewSample,
                previewFontSizeSp = 17f,
                isEnabled = isEnabled,
                onReset = { onConfigChanged(config.copy(customTextFont = "Roboto")) },
                onFontSelected = { onConfigChanged(config.copy(customTextFont = it)) }
            )
            Spacer(modifier = Modifier.height(18.dp))
            DepthSliderRow(
                label = "Text Size",
                valueText = String.format("%.1f%%", config.customTextSize * 100f),
                value = config.customTextSize,
                min = 0.018f,
                max = 0.18f,
                isEnabled = isEnabled,
                onValueChange = { onConfigChanged(config.copy(customTextSize = it)) },
                onReset = { onConfigChanged(config.copy(customTextSize = 0.036f)) }
            )
            Spacer(modifier = Modifier.height(14.dp))
            DepthSliderRow(
                label = "Text Position Y",
                valueText = "${(config.customTextVerticalPos * 100f).roundToInt()}%",
                value = config.customTextVerticalPos,
                min = 0f,
                max = 2.0f,
                isEnabled = isEnabled,
                onValueChange = { onConfigChanged(config.copy(customTextVerticalPos = it)) },
                onReset = { onConfigChanged(config.copy(customTextVerticalPos = 0.72f)) }
            )
            Spacer(modifier = Modifier.height(14.dp))
            DepthSliderRow(
                label = "Text Position X",
                valueText = "${(config.customTextHorizontalPos * 100f).roundToInt()}%",
                value = config.customTextHorizontalPos,
                min = 0f,
                max = 2.0f,
                isEnabled = isEnabled,
                onValueChange = { onConfigChanged(config.copy(customTextHorizontalPos = it)) },
                onReset = { onConfigChanged(config.copy(customTextHorizontalPos = 0.50f)) }
            )

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Text Wake-Up Animation",
                        color = if (isEnabled) AppColors.TextPrimary else AppColors.TextMuted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Animate custom text independently on lock screen wake",
                        color = AppColors.TextMuted,
                        fontSize = 11.5.sp
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .liquidGlass(shape = RoundedCornerShape(50), surfaceAlpha = 0.14f)
                        .clickable(enabled = isEnabled && config.customTextAnimStyle != "off") {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onReplayCustomText()
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Preview Text Animation",
                        tint = if (config.customTextAnimStyle != "off") AppColors.AccentGold else AppColors.TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Preview",
                        color = if (config.customTextAnimStyle != "off") AppColors.AccentGold else AppColors.TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            val customTextAnimations = remember {
                listOf(
                    "off" to "Off",
                    "fade" to "Fade In",
                    "rise" to "Rise Up",
                    "drop" to "Drop Settle",
                    "slide_left" to "Slide Left",
                    "slide_right" to "Slide Right",
                    "pop" to "Pop-In",
                    "elastic" to "Elastic Bounce",
                    "zoom_focus" to "Zoom Focus",
                    "expand_x" to "Expand Wide",
                    "curtain" to "Curtain Reveal",
                    "typewriter" to "Typewriter",
                    "tilt" to "3D Swing"
                )
            }
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(customTextAnimations, key = { it.first }) { (mode, label) ->
                    val selected = config.customTextAnimStyle == mode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = selected)
                            .clickable(enabled = isEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onConfigChanged(config.copy(customTextAnimStyle = mode))
                                if (mode != "off") onReplayCustomText()
                            }
                            .padding(horizontal = 15.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (selected) AppColors.AccentGold else AppColors.TextPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
            if (config.customTextAnimStyle != "off") {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Animation Duration",
                    color = AppColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                val durationOptions = remember {
                    listOf(
                        500 to "0.5s",
                        800 to "0.8s",
                        1000 to "1s",
                        1500 to "1.5s",
                        2000 to "2s",
                        3000 to "3s",
                        4000 to "4s",
                        5000 to "5s"
                    )
                }
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(durationOptions, key = { it.first }) { (ms, label) ->
                        val selected = config.customTextAnimDurationMs == ms
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = selected)
                                .clickable(enabled = isEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onConfigChanged(config.copy(customTextAnimDurationMs = ms))
                                    onReplayCustomText()
                                }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (selected) AppColors.AccentGold else AppColors.TextPrimary,
                                fontSize = 12.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Start Delay",
                    color = AppColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                val delayOptions = remember {
                    listOf(
                        0 to "0s",
                        150 to "0.15s",
                        300 to "0.3s",
                        500 to "0.5s",
                        800 to "0.8s",
                        1000 to "1.0s",
                        1500 to "1.5s"
                    )
                }
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(delayOptions, key = { it.first }) { (ms, label) ->
                        val selected = config.customTextAnimDelayMs == ms
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = selected)
                                .clickable(enabled = isEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onConfigChanged(config.copy(customTextAnimDelayMs = ms))
                                    onReplayCustomText()
                                }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (selected) AppColors.AccentGold else AppColors.TextPrimary,
                                fontSize = 12.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        if (!isEnabled) UnlockControlsHint()
    }
}

@Composable
fun DateSettingsTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val dateStyleEnabled = isEnabled && config.showDate
    val formats = remember {
        listOf(
            "EEE, MMM dd" to "Mon, Jan 15",
            "MMM dd, yyyy" to "Jan 15, 2024",
            "dd/MM/yyyy" to "15/01/2024",
            "MM-dd-yyyy" to "01-15-2024",
            "EEEE, MMMM dd" to "Monday, January 15"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        if (isEnabled && !config.showDate) {
            Text(
                text = stringResource(R.string.studio_enable_date_hint),
                color = AppColors.AccentGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 14.dp)
            )
        }

        StudioColorPickerRow(
            title = stringResource(R.string.studio_date_color),
            selectedColor = config.dateColor,
            defaultColor = -1,
            isEnabled = dateStyleEnabled && !config.dateGradientEnabled,
            onColorSelected = {
                onConfigChanged(config.copy(dateColor = it, dateGradientEnabled = false))
            }
        )

        Spacer(modifier = Modifier.height(14.dp))
        StudioGradientControls(
            label = stringResource(R.string.gradient_date_title),
            subtitle = stringResource(R.string.gradient_date_sub),
            enabled = config.dateGradientEnabled,
            isSectionEnabled = dateStyleEnabled,
            startColor = config.dateColor,
            endColor = config.dateSecondaryColor ?: 0xFFFF00C8.toInt(),
            angle = config.dateGradientAngle,
            onToggle = { checked ->
                onConfigChanged(
                    config.copy(
                        dateGradientEnabled = checked,
                        dateSecondaryColor = if (checked) (config.dateSecondaryColor ?: 0xFFFF00C8.toInt()) else config.dateSecondaryColor
                    )
                )
            },
            onStartColorChanged = { start ->
                onConfigChanged(config.copy(dateColor = start))
            },
            onEndColorChanged = { end ->
                onConfigChanged(config.copy(dateSecondaryColor = end))
            },
            onSwapColors = {
                val oldEnd = config.dateSecondaryColor ?: 0xFFFF00C8.toInt()
                onConfigChanged(config.copy(dateColor = oldEnd, dateSecondaryColor = config.dateColor))
            },
            onAngleChanged = { angle ->
                onConfigChanged(config.copy(dateGradientAngle = angle))
            },
            onPresetSelected = { start, end, angle ->
                onConfigChanged(
                    config.copy(
                        dateGradientEnabled = true,
                        dateColor = start,
                        dateSecondaryColor = end,
                        dateGradientAngle = angle
                    )
                )
            }
        )

        Spacer(modifier = Modifier.height(28.dp))
        StudioSectionHeader(
            title = stringResource(R.string.studio_date_format),
            isEnabled = dateStyleEnabled,
            onReset = { onConfigChanged(config.copy(dateFormat = "EEE, MMM dd")) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        val formatListState = rememberLazyListState()
        LaunchedEffect(Unit) {
            val idx = formats.indexOfFirst { it.first == config.dateFormat }
            if (idx >= 0) formatListState.scrollToItem(idx)
        }
        LazyRow(
            state = formatListState,
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (dateStyleEnabled) 1f else 0.45f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(formats, key = { it.first }) { (value, preview) ->
                val isSelected = config.dateFormat == value
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .liquidGlass(shape = RoundedCornerShape(50), isSelected = isSelected)
                        .clickable(enabled = dateStyleEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onConfigChanged(config.copy(dateFormat = value))
                        }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = preview,
                        color = if (isSelected) AppColors.AccentGold else Color.White.copy(alpha = 0.84f),
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        StudioSectionHeader(
            title = stringResource(R.string.studio_date_language),
            isEnabled = dateStyleEnabled,
            onReset = { onConfigChanged(config.copy(dateLocale = "")) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        val appDefaultDateLang = stringResource(R.string.studio_date_language_app)
        val dateLanguages = remember(appDefaultDateLang) {
            listOf(
                "" to appDefaultDateLang,
                "en" to "English",
                "pt-BR" to "Português (BR)",
                "es" to "Español",
                "hi" to "हिन्दी",
                "in" to "Indonesia",
                "ru" to "Русский"
            )
        }
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (dateStyleEnabled) 1f else 0.45f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(dateLanguages, key = { it.first }) { (tag, label) ->
                val isSelected = config.dateLocale == tag
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .liquidGlass(shape = RoundedCornerShape(50), isSelected = isSelected)
                        .clickable(enabled = dateStyleEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onConfigChanged(config.copy(dateLocale = tag))
                        }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) AppColors.AccentGold else Color.White.copy(alpha = 0.84f),
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        FontFamilyPickerSection(
            title = stringResource(R.string.studio_date_font),
            selectedFontId = config.dateFont,
            previewText = "Mon 15",
            previewFontSizeSp = 17f,
            isEnabled = dateStyleEnabled,
            onReset = { onConfigChanged(config.copy(dateFont = "Roboto")) },
            onFontSelected = { onConfigChanged(config.copy(dateFont = it)) }
        )

        Spacer(modifier = Modifier.height(28.dp))
        StudioSectionHeader(title = stringResource(R.string.studio_text_style), isEnabled = dateStyleEnabled)
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (dateStyleEnabled) 1f else 0.45f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.studio_date_orientation),
                color = AppColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val orientations = listOf(
                    "horizontal" to stringResource(R.string.studio_orient_horizontal),
                    "vertical_down" to stringResource(R.string.studio_orient_v_down),
                    "vertical_up" to stringResource(R.string.studio_orient_v_up)
                )
                orientations.forEach { (key, label) ->
                    val isSelected = config.dateOrientation == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .liquidGlass(shape = RoundedCornerShape(50), isSelected = isSelected)
                            .clickable(enabled = dateStyleEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onConfigChanged(config.copy(dateOrientation = key))
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) AppColors.AccentGold else AppColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = dateStyleEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onConfigChanged(config.copy(dateAllCaps = !config.dateAllCaps))
                    }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(stringResource(R.string.studio_date_caps), color = if (dateStyleEnabled) Color.White else Color.Gray, fontSize = 15.sp)
                    Text("MON, JAN 15", color = AppColors.TextMuted, fontSize = 12.sp)
                }
                LiquidGlassSwitch(
                    checked = config.dateAllCaps,
                    onCheckedChange = { onConfigChanged(config.copy(dateAllCaps = it)) },
                    enabled = dateStyleEnabled
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = dateStyleEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onConfigChanged(config.copy(dateBold = !config.dateBold))
                    }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(stringResource(R.string.studio_date_bold), color = if (dateStyleEnabled) Color.White else Color.Gray, fontSize = 15.sp)
                    Text(stringResource(R.string.studio_date_bold_sub), color = AppColors.TextMuted, fontSize = 12.sp)
                }
                LiquidGlassSwitch(
                    checked = config.dateBold,
                    onCheckedChange = { onConfigChanged(config.copy(dateBold = it)) },
                    enabled = dateStyleEnabled
                )
            }
            val removeGlass = !config.dateLiquidGlassEnabled
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = dateStyleEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onConfigChanged(config.copy(dateLiquidGlassEnabled = !config.dateLiquidGlassEnabled))
                    }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.studio_remove_glass),
                        color = if (dateStyleEnabled) Color.White else Color.Gray,
                        fontSize = 15.sp
                    )
                    Text(
                        stringResource(R.string.studio_remove_glass_sub),
                        color = AppColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
                LiquidGlassSwitch(
                    checked = removeGlass,
                    onCheckedChange = { shouldRemove ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onConfigChanged(config.copy(dateLiquidGlassEnabled = !shouldRemove))
                    },
                    enabled = dateStyleEnabled
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = dateStyleEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onConfigChanged(config.copy(dateShadowEnabled = !config.dateShadowEnabled))
                    }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.studio_date_shadow),
                        color = if (dateStyleEnabled) Color.White else Color.Gray,
                        fontSize = 15.sp
                    )
                    Text(
                        stringResource(R.string.studio_date_shadow_sub),
                        color = AppColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
                LiquidGlassSwitch(
                    checked = config.dateShadowEnabled,
                    onCheckedChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onConfigChanged(config.copy(dateShadowEnabled = it))
                    },
                    enabled = dateStyleEnabled
                )
            }
            val removeDateShimmer = !config.dateGlassShimmerEnabled
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = dateStyleEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onConfigChanged(config.copy(dateGlassShimmerEnabled = !config.dateGlassShimmerEnabled))
                    }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.studio_remove_date_shimmer),
                        color = if (dateStyleEnabled) Color.White else Color.Gray,
                        fontSize = 15.sp
                    )
                    Text(
                        stringResource(R.string.studio_remove_date_shimmer_sub),
                        color = AppColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
                LiquidGlassSwitch(
                    checked = removeDateShimmer,
                    onCheckedChange = { shouldRemove ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onConfigChanged(config.copy(dateGlassShimmerEnabled = !shouldRemove))
                    },
                    enabled = dateStyleEnabled
                )
            }
        }

        if (!isEnabled) UnlockControlsHint()
    }
}

@Composable
private fun fontCategoryLabel(category: FontCategory): String = when (category) {
    FontCategory.ALL -> stringResource(R.string.font_cat_all)
    FontCategory.FAVORITES -> category.label
    FontCategory.CUSTOM -> category.label
    FontCategory.TALL -> stringResource(R.string.font_cat_tall)
    FontCategory.FAMILIES -> stringResource(R.string.font_cat_families)
    FontCategory.MODERN -> stringResource(R.string.font_cat_modern)
    FontCategory.ANIME -> stringResource(R.string.font_cat_anime)
    FontCategory.CYBER_PIXEL -> stringResource(R.string.font_cat_cyber)
    FontCategory.GRUNGE -> stringResource(R.string.font_cat_grunge)
    FontCategory.PLAYFUL -> stringResource(R.string.font_cat_playful)
    FontCategory.DISPLAY -> stringResource(R.string.font_cat_display)
    FontCategory.SYSTEM -> stringResource(R.string.font_cat_system)
}

@Composable
fun FontFamilyPickerSection(
    title: String,
    selectedFontId: String,
    previewText: String,
    previewFontSizeSp: Float = 22f,
    isEnabled: Boolean,
    onReset: () -> Unit,
    onFontSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val customFontsVersion = FontHelper.customFontsVersion
    val catalog = remember(customFontsVersion) { FontHelper.getFontCatalog(context) }
    var favoriteIds by remember(customFontsVersion) { mutableStateOf(FontHelper.getFavoriteFontIds(context)) }
    var selectedCategory by remember { mutableStateOf(FontCategory.ALL) }
    var pendingDeleteFont by remember { mutableStateOf<Pair<String, String>?>(null) }

    val fontImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                FontHelper.importCustomFont(context, uri)
            }
            result.onSuccess { variant ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                selectedCategory = FontCategory.CUSTOM
                onFontSelected(variant.id)
                Toast.makeText(context, "Custom font imported", Toast.LENGTH_SHORT).show()
            }.onFailure { err ->
                Toast.makeText(
                    context,
                    err.message ?: "Could not import font",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val filteredFamilies = remember(catalog, selectedCategory, favoriteIds) {
        when (selectedCategory) {
            FontCategory.ALL -> catalog
            FontCategory.FAVORITES -> catalog.filter { group ->
                group.variants.any { it.id in favoriteIds }
            }
            else -> catalog.filter { it.category == selectedCategory }
        }
    }
    val selectedFamilyGroup = remember(catalog, selectedFontId) {
        catalog.firstOrNull { group -> group.variants.any { it.id == selectedFontId } }
    }

    val fontListState = rememberLazyListState()
    LaunchedEffect(selectedCategory, customFontsVersion, selectedFontId) {
        val idx = filteredFamilies.indexOfFirst { group ->
            group.variants.any { it.id == selectedFontId }
        }
        if (idx >= 0) {
            fontListState.scrollToItem(idx)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = if (isEnabled) AppColors.TextPrimary else AppColors.TextMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        if (isEnabled) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .liquidGlass(shape = RoundedCornerShape(50), surfaceAlpha = 0.16f)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            fontImportLauncher.launch(arrayOf("*/*"))
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Import Custom Font",
                        tint = AppColors.AccentGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Import",
                        color = AppColors.AccentGold,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                LiquidGlassResetButton(
                    contentDescription = "Reset $title",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onReset()
                    }
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(10.dp))
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(end = 8.dp)
    ) {
        items(FontCategory.entries) { category ->
            val isCatSelected = selectedCategory == category
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .then(
                        if (category == FontCategory.FAVORITES) Modifier.width(44.dp) else Modifier
                    )
                    .alpha(if (isEnabled) 1f else 0.5f)
                    .liquidGlass(
                        shape = RoundedCornerShape(50),
                        isSelected = isCatSelected
                    )
                    .clickable(enabled = isEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedCategory = category
                    }
                    .padding(horizontal = if (category == FontCategory.FAVORITES) 0.dp else 14.dp),
                contentAlignment = Alignment.Center
            ) {
                if (category == FontCategory.FAVORITES) {
                    Icon(
                        imageVector = if (isCatSelected || favoriteIds.isNotEmpty()) {
                            Icons.Rounded.Favorite
                        } else {
                            Icons.Rounded.FavoriteBorder
                        },
                        contentDescription = "Favorites",
                        tint = when {
                            isCatSelected -> Color(0xFFFF4D6D)
                            favoriteIds.isNotEmpty() -> Color(0xFFFF4D6D).copy(alpha = 0.88f)
                            else -> AppColors.TextSecondary
                        },
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text(
                        text = fontCategoryLabel(category),
                        color = if (isCatSelected) AppColors.AccentGold else AppColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (isCatSelected) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
    if (filteredFamilies.isEmpty() && selectedCategory == FontCategory.FAVORITES) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .liquidGlass(shape = RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Tap the heart on any font to save it here",
                color = AppColors.TextSecondary,
                fontSize = 12.sp
            )
        }
    } else if (filteredFamilies.isEmpty() && selectedCategory == FontCategory.CUSTOM) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .alpha(if (isEnabled) 1f else 0.5f)
                .clip(RoundedCornerShape(14.dp))
                .liquidGlass(shape = RoundedCornerShape(14.dp))
                .clickable(enabled = isEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    fontImportLauncher.launch(arrayOf("*/*"))
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Import Custom Font",
                tint = AppColors.AccentGold,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Tap to import a .ttf or .otf font",
                color = AppColors.AccentGold,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    } else {
        LazyRow(
            state = fontListState,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(
                filteredFamilies,
                key = { "${it.category.name}|${it.familyName}|${it.defaultVariant.id}" }
            ) { group ->
                val activeVariant = group.variants.firstOrNull { it.id == selectedFontId }
                    ?: group.variants.firstOrNull { it.id in favoriteIds }
                    ?: group.defaultVariant
                val isSelected = group.variants.any { it.id == selectedFontId }
                val isFav = group.variants.any { it.id in favoriteIds }
                val isCustom = FontHelper.isCustomFontId(activeVariant.id)
                val fontFamily = remember(activeVariant.id, customFontsVersion) {
                    FontHelper.getComposeFontFamily(context, activeVariant.id)
                }
                val displayPreviewText = remember(activeVariant.id, previewText, customFontsVersion) {
                    if (previewText.contains(':') && !FontHelper.hasGlyph(context, activeVariant.id, ':')) {
                        previewText.replace(":", " ").replace(Regex("\\s+"), " ").trim()
                    } else {
                        previewText
                    }
                }
                var fittedFontSize by remember(activeVariant.id, previewFontSizeSp) {
                    mutableFloatStateOf(previewFontSizeSp)
                }
                Box(
                    modifier = Modifier
                        .width(108.dp)
                        .height(70.dp)
                        .alpha(if (isEnabled) 1f else 0.5f)
                        .liquidGlass(
                            shape = RoundedCornerShape(14.dp),
                            isSelected = isSelected
                        )
                        .clickable(enabled = isEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onFontSelected(activeVariant.id)
                        }
                ) {
                    Text(
                        text = displayPreviewText,
                        color = if (isSelected) AppColors.AccentGold else AppColors.TextPrimary,
                        fontSize = fittedFontSize.sp,
                        maxLines = 1,
                        softWrap = false,
                        fontFamily = fontFamily,
                        onTextLayout = { layoutResult ->
                            if (layoutResult.didOverflowWidth && fittedFontSize > 11f) {
                                fittedFontSize = (fittedFontSize - 2f).coerceAtLeast(11f)
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(
                                start = 8.dp,
                                end = 8.dp,
                                bottom = if (isCustom) 10.dp else 0.dp
                            )
                    )
                    if (isCustom) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .clip(CircleShape)
                                .clickable(enabled = isEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    pendingDeleteFont = activeVariant.id to group.familyName
                                }
                                .padding(5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove custom font",
                                tint = AppColors.TextMuted,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = group.familyName,
                            color = AppColors.TextSecondary,
                            fontSize = 9.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(start = 6.dp, end = 6.dp, bottom = 4.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .clickable(enabled = isEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                favoriteIds = FontHelper.toggleFavoriteFamily(
                                    context = context,
                                    family = group,
                                    activeVariantId = activeVariant.id
                                )
                            }
                            .padding(5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isFav) "Remove from favorites" else "Add to favorites",
                            tint = if (isFav) Color(0xFFFF4D6D) else AppColors.TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }

    pendingDeleteFont?.let { (deleteId, deleteName) ->
        LiquidGlassAlertDialog(
            onDismissRequest = { pendingDeleteFont = null },
            title = {
                Text(
                    text = "Remove Custom Font",
                    color = AppColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Remove \"$deleteName\" from your imported fonts?",
                    color = AppColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val wasSelected = selectedFontId == deleteId
                        FontHelper.deleteCustomFont(context, deleteId)
                        favoriteIds = FontHelper.getFavoriteFontIds(context)
                        pendingDeleteFont = null
                        if (wasSelected) onReset()
                    }
                ) {
                    Text("Remove", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteFont = null }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            }
        )
    }

    if (selectedFamilyGroup != null && selectedFamilyGroup.variants.size > 1) {
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "${selectedFamilyGroup.familyName} Styles",
            color = AppColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        val styleListState = rememberLazyListState()
        LaunchedEffect(selectedFamilyGroup.familyName) {
            val idx = selectedFamilyGroup.variants.indexOfFirst { it.id == selectedFontId }
            if (idx >= 0) styleListState.scrollToItem(idx)
        }
        LazyRow(
            state = styleListState,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(selectedFamilyGroup.variants, key = { it.id }) { variant ->
                val isVarSelected = selectedFontId == variant.id
                Box(
                    modifier = Modifier
                        .height(32.dp)
                        .alpha(if (isEnabled) 1f else 0.5f)
                        .liquidGlass(
                            shape = RoundedCornerShape(50),
                            isSelected = isVarSelected
                        )
                        .clickable(enabled = isEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onFontSelected(variant.id)
                        }
                        .padding(horizontal = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = variant.label,
                        color = if (isVarSelected) AppColors.AccentGold else AppColors.TextPrimary.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        fontWeight = if (isVarSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

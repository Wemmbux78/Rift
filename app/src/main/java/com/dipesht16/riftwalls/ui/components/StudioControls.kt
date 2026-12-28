package com.dipesht16.riftwalls.ui.components

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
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
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
    onReset: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val titleColor = if (isEnabled) AppColors.TextPrimary else AppColors.TextMuted
    val valColor = if (isEnabled) AppColors.AccentGold else AppColors.TextMuted

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = titleColor,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false).padding(end = 6.dp)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = valueText,
                    color = valColor,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                if (isEnabled && onReset != null) {
                    Spacer(modifier = Modifier.width(6.dp))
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
        Spacer(modifier = Modifier.height(4.dp))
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
fun DepthSliderPairRow(
    leftLabel: String,
    leftValueText: String,
    leftValue: Float,
    leftMin: Float,
    leftMax: Float,
    leftEnabled: Boolean,
    onLeftChange: (Float) -> Unit,
    onLeftReset: (() -> Unit)? = null,
    rightLabel: String,
    rightValueText: String,
    rightValue: Float,
    rightMin: Float,
    rightMax: Float,
    rightEnabled: Boolean,
    onRightChange: (Float) -> Unit,
    onRightReset: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DepthSliderRow(
            label = leftLabel,
            valueText = leftValueText,
            value = leftValue,
            min = leftMin,
            max = leftMax,
            isEnabled = leftEnabled,
            onValueChange = onLeftChange,
            onReset = onLeftReset,
            modifier = Modifier.weight(1f)
        )
        DepthSliderRow(
            label = rightLabel,
            valueText = rightValueText,
            value = rightValue,
            min = rightMin,
            max = rightMax,
            isEnabled = rightEnabled,
            onValueChange = onRightChange,
            onReset = onRightReset,
            modifier = Modifier.weight(1f)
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
    modifier: Modifier = Modifier,
    label: String? = null,
    valueText: String? = null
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
            .height(24.dp)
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

                // Whole-bar frosted glass base with beveled rim
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.11f),
                            Color.White.copy(alpha = 0.05f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    ),
                    cornerRadius = corner
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.30f),
                            Color.White.copy(alpha = 0.10f)
                        )
                    ),
                    cornerRadius = corner,
                    style = Stroke(width = 1.dp.toPx())
                )

                // Full-width precision ledges/grooves across the frosted bar
                val grooveInset = h * 0.50f
                val grooveSpan = (w - grooveInset * 2f).coerceAtLeast(1f)
                val grooveStroke = 0.85.dp.toPx()
                for (i in 0..detentSteps) {
                    val gx = grooveInset + (i.toFloat() / detentSteps) * grooveSpan
                    val isMajor = i % 4 == 0 || i == detentSteps
                    val topY = if (isMajor) h * 0.24f else h * 0.33f
                    val botY = if (isMajor) h * 0.76f else h * 0.67f
                    drawLine(
                        color = Color.White.copy(alpha = if (isMajor) 0.20f else 0.10f),
                        start = Offset(gx, topY),
                        end = Offset(gx, botY),
                        strokeWidth = grooveStroke,
                        cap = StrokeCap.Round
                    )
                }

                // Clipped Sweep Fill (no awkward circle cap at 0%)
                val pillW = (w * fraction).coerceIn(0f, w)
                if (pillW > 2.dp.toPx()) {
                    val fillCorner = CornerRadius(h / 2f, h / 2f)
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDragging) 0.12f else 0.08f),
                                Color.White.copy(alpha = if (isDragging) 0.22f else 0.15f)
                            ),
                            startX = 0f,
                            endX = pillW
                        ),
                        topLeft = Offset(0f, 0f),
                        size = Size(pillW, h),
                        cornerRadius = fillCorner
                    )

                    if (isEnabled) {
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    AppColors.AccentGold.copy(alpha = 0.05f),
                                    AppColors.AccentGold.copy(alpha = if (isDragging) 0.22f else 0.14f)
                                ),
                                startX = 0f,
                                endX = pillW
                            ),
                            topLeft = Offset(0f, 0f),
                            size = Size(pillW, h),
                            cornerRadius = fillCorner
                        )
                    }

                    // Specular catchlight & crisp leading edge
                    val catchCenter = Offset(x = (pillW - h * 0.35f).coerceAtLeast(0f), y = h * 0.28f)
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDragging) 0.55f else 0.40f),
                                Color(0xFFB8E2FF).copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = catchCenter,
                            radius = h * 0.68f
                        ),
                        topLeft = Offset(0f, 0f),
                        size = Size(pillW, h),
                        cornerRadius = fillCorner
                    )

                    val inset = 0.75.dp.toPx()
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.22f),
                                Color.White.copy(alpha = if (isDragging) 0.82f else 0.62f)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(pillW, h)
                        ),
                        topLeft = Offset(inset, inset),
                        size = Size((pillW - inset * 2f).coerceAtLeast(1f), (h - inset * 2f).coerceAtLeast(1f)),
                        cornerRadius = CornerRadius((h - inset * 2f) / 2f, (h - inset * 2f) / 2f),
                        style = Stroke(width = 1.1.dp.toPx())
                    )
                }
            }
        if (label != null || valueText != null) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 11.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (label != null) {
                    Text(
                        text = label,
                        color = if (isEnabled) AppColors.TextPrimary else AppColors.TextMuted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false).padding(end = 6.dp)
                    )
                }
                if (valueText != null) {
                    Text(
                        text = valueText,
                        color = if (isEnabled) AppColors.AccentGold else AppColors.TextMuted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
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
    scrollable: Boolean = true
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = if (scrollable) {
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        } else {
            Modifier.fillMaxWidth()
        }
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
            Spacer(modifier = Modifier.height(14.dp))
            DepthSliderPairRow(
                leftLabel = "Pos X",
                leftValueText = "${(config.dateHorizontalPos * 100f).roundToInt()}%",
                leftValue = config.dateHorizontalPos,
                leftMin = 0f,
                leftMax = 2.0f,
                leftEnabled = slidersEnabled,
                onLeftChange = { onConfigChanged(config.copy(dateHorizontalPos = it)) },
                rightLabel = "Pos Y",
                rightValueText = "${(config.dateVerticalPos * 100f).roundToInt()}%",
                rightValue = config.dateVerticalPos,
                rightMin = 0f,
                rightMax = 2.0f,
                rightEnabled = slidersEnabled,
                onRightChange = { onConfigChanged(config.copy(dateVerticalPos = it)) }
            )
        }

        if (!isEnabled) UnlockControlsHint()
    }
}

@Composable
fun CustomTextTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit,
    onReplayCustomText: () -> Unit = {},
    scrollable: Boolean = true
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = if (scrollable) {
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        } else {
            Modifier.fillMaxWidth()
        }
    ) {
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
            StudioDropdownSelector(
                title = "Entrance Style",
                options = customTextAnimations,
                selectedKey = config.customTextAnimStyle,
                isEnabled = isEnabled,
                onSelect = { mode ->
                    onConfigChanged(config.copy(customTextAnimStyle = mode))
                    if (mode != "off") onReplayCustomText()
                }
            )
            if (config.customTextAnimStyle != "off") {
                Spacer(modifier = Modifier.height(10.dp))
                val durSec = config.customTextAnimDurationMs.coerceIn(500, 5000) / 1000f
                DepthSliderRow(
                    label = "Animation Duration",
                    valueText = String.format("%.1fs", durSec),
                    value = config.customTextAnimDurationMs.coerceIn(500, 5000).toFloat(),
                    min = 500f,
                    max = 5000f,
                    isEnabled = isEnabled,
                    onValueChange = { raw ->
                        val snapped = ((raw / 100f).roundToInt() * 100).coerceIn(500, 5000)
                        if (snapped != config.customTextAnimDurationMs) {
                            onConfigChanged(config.copy(customTextAnimDurationMs = snapped))
                        }
                    },
                    onReset = {
                        onConfigChanged(config.copy(customTextAnimDurationMs = 1000))
                        onReplayCustomText()
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                val delaySec = config.customTextAnimDelayMs.coerceIn(0, 1500) / 1000f
                DepthSliderRow(
                    label = "Start Delay",
                    valueText = String.format("%.2fs", delaySec),
                    value = config.customTextAnimDelayMs.coerceIn(0, 1500).toFloat(),
                    min = 0f,
                    max = 1500f,
                    isEnabled = isEnabled,
                    onValueChange = { raw ->
                        val snapped = ((raw / 50f).roundToInt() * 50).coerceIn(0, 1500)
                        if (snapped != config.customTextAnimDelayMs) {
                            onConfigChanged(config.copy(customTextAnimDelayMs = snapped))
                        }
                    },
                    onReset = {
                        onConfigChanged(config.copy(customTextAnimDelayMs = 0))
                        onReplayCustomText()
                    }
                )
            }
        }

        if (!isEnabled) UnlockControlsHint()
    }
}

@Composable
fun DateSettingsTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit,
    scrollable: Boolean = true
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
        modifier = if (scrollable) {
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        } else {
            Modifier.fillMaxWidth()
        }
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

        Spacer(modifier = Modifier.height(18.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        Spacer(modifier = Modifier.height(16.dp))
        StudioSectionHeader(
            title = stringResource(R.string.studio_date_format),
            isEnabled = dateStyleEnabled,
            onReset = { onConfigChanged(config.copy(dateFormat = "EEE, MMM dd")) }
        )
        Spacer(modifier = Modifier.height(10.dp))
        StudioDropdownSelector(
            title = stringResource(R.string.studio_date_format),
            options = formats,
            selectedKey = config.dateFormat,
            isEnabled = dateStyleEnabled,
            onSelect = { onConfigChanged(config.copy(dateFormat = it)) }
        )

        Spacer(modifier = Modifier.height(14.dp))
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
        StudioDropdownSelector(
            title = stringResource(R.string.studio_date_language),
            options = dateLanguages,
            selectedKey = config.dateLocale,
            isEnabled = dateStyleEnabled,
            onSelect = { onConfigChanged(config.copy(dateLocale = it)) }
        )

        Spacer(modifier = Modifier.height(18.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        Spacer(modifier = Modifier.height(16.dp))
        FontFamilyPickerSection(
            title = stringResource(R.string.studio_date_font),
            selectedFontId = config.dateFont,
            previewText = "Mon 15",
            previewFontSizeSp = 17f,
            isEnabled = dateStyleEnabled,
            onReset = { onConfigChanged(config.copy(dateFont = "Roboto")) },
            onFontSelected = { onConfigChanged(config.copy(dateFont = it)) }
        )

        Spacer(modifier = Modifier.height(18.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        Spacer(modifier = Modifier.height(16.dp))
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
            val orientations = listOf(
                "horizontal" to stringResource(R.string.studio_orient_horizontal),
                "vertical_down" to stringResource(R.string.studio_orient_v_down),
                "vertical_up" to stringResource(R.string.studio_orient_v_up)
            )
            StudioSegmentedCapsule(
                options = orientations,
                selectedKey = config.dateOrientation,
                isEnabled = dateStyleEnabled,
                onSelect = { onConfigChanged(config.copy(dateOrientation = it)) }
            )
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

@OptIn(ExperimentalMaterial3Api::class)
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

    var browserExpanded by rememberSaveable { mutableStateOf(false) }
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
    val activeVariant = selectedFamilyGroup?.variants?.firstOrNull { it.id == selectedFontId }
        ?: selectedFamilyGroup?.defaultVariant
    val activeFontFamily = remember(selectedFontId, customFontsVersion) {
        FontHelper.getComposeFontFamily(context, selectedFontId)
    }
    val activeDisplayText = remember(selectedFontId, previewText, customFontsVersion) {
        if (previewText.contains(':') && !FontHelper.hasGlyph(context, selectedFontId, ':')) {
            previewText.replace(":", " ").replace(Regex("\\s+"), " ").trim()
        } else {
            previewText
        }
    }
    val isActiveFav = selectedFamilyGroup?.variants?.any { it.id in favoriteIds } == true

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
            LiquidGlassResetButton(
                contentDescription = "Reset $title",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onReset()
                }
            )
        }
    }
    Spacer(modifier = Modifier.height(8.dp))

    // Compact Active Font Card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isEnabled) 1f else 0.5f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            var activeFittedSize by remember(selectedFontId, previewFontSizeSp) {
                mutableFloatStateOf(previewFontSizeSp.coerceAtMost(20f))
            }
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .height(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.38f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                    .clickable(enabled = isEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        browserExpanded = !browserExpanded
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = activeDisplayText,
                    color = AppColors.TextPrimary,
                    fontSize = activeFittedSize.sp,
                    fontFamily = activeFontFamily,
                    maxLines = 1,
                    softWrap = false,
                    onTextLayout = { res ->
                        if (res.didOverflowWidth && activeFittedSize > 10f) {
                            activeFittedSize = (activeFittedSize - 1.5f).coerceAtLeast(10f)
                        }
                    },
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = selectedFamilyGroup?.familyName ?: selectedFontId,
                    color = AppColors.TextPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                val catName = selectedFamilyGroup?.let { fontCategoryLabel(it.category) } ?: "System"
                val styleCount = selectedFamilyGroup?.variants?.size ?: 1
                val metaText = if (FontHelper.isCustomFontId(selectedFontId)) {
                    "Custom • Imported"
                } else {
                    "$catName • $styleCount ${if (styleCount == 1) "style" else "styles"}"
                }
                Text(
                    text = metaText,
                    color = AppColors.TextMuted,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
            if (selectedFamilyGroup != null) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(enabled = isEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            favoriteIds = FontHelper.toggleFavoriteFamily(
                                context = context,
                                family = selectedFamilyGroup,
                                activeVariantId = activeVariant?.id ?: selectedFontId
                            )
                        }
                        .padding(6.dp)
                ) {
                    Icon(
                        imageVector = if (isActiveFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite font",
                        tint = if (isActiveFav) Color(0xFFFF4D6D) else AppColors.TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .liquidGlass(shape = RoundedCornerShape(50), isSelected = true)
                    .clickable(enabled = isEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        browserExpanded = !browserExpanded
                    }
                    .padding(horizontal = 11.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (browserExpanded) "Done" else "Change",
                    color = AppColors.AccentGold,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Inline weight/style pills
        if (selectedFamilyGroup != null && selectedFamilyGroup.variants.size > 1) {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 0.6.dp)
            Spacer(modifier = Modifier.height(8.dp))
            if (selectedFamilyGroup.variants.size <= 4) {
                StudioSegmentedCapsule(
                    options = selectedFamilyGroup.variants.map { it.id to it.label },
                    selectedKey = selectedFontId,
                    isEnabled = isEnabled,
                    onSelect = onFontSelected
                )
            } else {
                val styleListState = rememberLazyListState()
                LaunchedEffect(selectedFamilyGroup.familyName) {
                    val idx = selectedFamilyGroup.variants.indexOfFirst { it.id == selectedFontId }
                    if (idx >= 0) styleListState.scrollToItem(idx)
                }
                LazyRow(
                    state = styleListState,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(selectedFamilyGroup.variants, key = { it.id }) { variant ->
                        val isVarSelected = selectedFontId == variant.id
                        Box(
                            modifier = Modifier
                                .height(28.dp)
                                .liquidGlass(shape = RoundedCornerShape(50), isSelected = isVarSelected)
                                .clickable(enabled = isEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onFontSelected(variant.id)
                                }
                                .padding(horizontal = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = variant.label,
                                color = if (isVarSelected) AppColors.AccentGold else AppColors.TextPrimary.copy(alpha = 0.85f),
                                fontSize = 11.5.sp,
                                fontWeight = if (isVarSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }

    // Bottom Sheet 2-Column Lazy Font Browser (zero lag + remembers position + inline styles)
    if (browserExpanded && isEnabled) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val gridState = rememberLazyGridState()
        val catListState = rememberLazyListState()

        LaunchedEffect(browserExpanded) {
            if (browserExpanded) {
                val selGroup = selectedFamilyGroup
                if (selGroup != null && filteredFamilies.none { it.familyName == selGroup.familyName }) {
                    selectedCategory = selGroup.category
                }
                val catIdx = FontCategory.entries.indexOf(selectedCategory)
                if (catIdx >= 0) catListState.scrollToItem(catIdx)
            }
        }
        LaunchedEffect(browserExpanded, selectedCategory, filteredFamilies.size) {
            if (browserExpanded) {
                val selIdx = filteredFamilies.indexOfFirst { group ->
                    group.variants.any { it.id == selectedFontId }
                }
                if (selIdx >= 0) {
                    gridState.scrollToItem(selIdx)
                }
            }
        }

        ModalBottomSheet(
            onDismissRequest = { browserExpanded = false },
            sheetState = sheetState,
            containerColor = Color(0xFF141416),
            contentColor = AppColors.TextPrimary,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        color = AppColors.TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(0.8.dp, AppColors.AccentGold.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    fontImportLauncher.launch(arrayOf("*/*"))
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Import Custom Font",
                                tint = AppColors.AccentGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = ".ttf",
                                color = AppColors.AccentGold,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(onClick = { browserExpanded = false }) {
                            Text("Done", color = AppColors.AccentGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                LazyRow(
                    state = catListState,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(FontCategory.entries) { cat ->
                        val isCatSel = selectedCategory == cat
                        val catCount = when (cat) {
                            FontCategory.ALL -> catalog.size
                            FontCategory.FAVORITES -> catalog.count { g -> g.variants.any { it.id in favoriteIds } }
                            else -> catalog.count { it.category == cat }
                        }
                        val catTitle = when (cat) {
                            FontCategory.FAVORITES -> "♥ Fav"
                            FontCategory.CUSTOM -> "Imported"
                            else -> fontCategoryLabel(cat)
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (isCatSel) AppColors.AccentGold.copy(alpha = 0.20f)
                                    else Color.White.copy(alpha = 0.06f)
                                )
                                .border(
                                    width = if (isCatSel) 1.dp else 0.7.dp,
                                    color = if (isCatSel) AppColors.AccentGold else Color.White.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(50)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedCategory = cat
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = catTitle,
                                color = if (isCatSel) AppColors.AccentGold else AppColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (isCatSel) FontWeight.Bold else FontWeight.Medium
                            )
                            Text(
                                text = "$catCount",
                                color = if (isCatSel) AppColors.AccentGold.copy(alpha = 0.8f) else AppColors.TextMuted,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Inline Styles bar inside the sheet for multi-style fonts (no need to close & go back!)
                if (selectedFamilyGroup != null && selectedFamilyGroup.variants.size > 1) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .border(0.7.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${selectedFamilyGroup.familyName} • ${selectedFamilyGroup.variants.size} styles",
                            color = AppColors.AccentGold,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val sheetStyleListState = rememberLazyListState()
                        LaunchedEffect(selectedFamilyGroup.familyName) {
                            val idx = selectedFamilyGroup.variants.indexOfFirst { it.id == selectedFontId }
                            if (idx >= 0) sheetStyleListState.scrollToItem(idx)
                        }
                        LazyRow(
                            state = sheetStyleListState,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(selectedFamilyGroup.variants, key = { it.id }) { variant ->
                                val isVarSel = variant.id == selectedFontId
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (isVarSel) AppColors.AccentGold.copy(alpha = 0.22f)
                                            else Color.White.copy(alpha = 0.06f)
                                        )
                                        .border(
                                            width = if (isVarSel) 1.dp else 0.7.dp,
                                            color = if (isVarSel) AppColors.AccentGold else Color.White.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(50)
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onFontSelected(variant.id)
                                        }
                                        .padding(horizontal = 11.dp, vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = variant.label,
                                        color = if (isVarSel) AppColors.AccentGold else AppColors.TextPrimary,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isVarSel) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }

                if (filteredFamilies.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when {
                                selectedCategory == FontCategory.FAVORITES -> "Tap the heart on any font to save it here"
                                selectedCategory == FontCategory.CUSTOM -> "Tap +.ttf above to import a custom font"
                                else -> "No fonts in this category"
                            },
                            color = AppColors.TextSecondary,
                            fontSize = 12.5.sp
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        gridItems(
                            filteredFamilies,
                            key = { "${it.category.name}|${it.familyName}|${it.defaultVariant.id}" }
                        ) { group ->
                            val itemVariant = group.variants.firstOrNull { it.id == selectedFontId }
                                ?: group.variants.firstOrNull { it.id in favoriteIds }
                                ?: group.defaultVariant
                            val isSelected = group.variants.any { it.id == selectedFontId }
                            val isFav = group.variants.any { it.id in favoriteIds }
                            val isCustom = FontHelper.isCustomFontId(itemVariant.id)
                            val itemFontFamily = remember(itemVariant.id, customFontsVersion) {
                                FontHelper.getComposeFontFamily(context, itemVariant.id)
                            }
                            val itemPreview = remember(itemVariant.id, previewText, customFontsVersion) {
                                if (previewText.contains(':') && !FontHelper.hasGlyph(context, itemVariant.id, ':')) {
                                    previewText.replace(":", " ").replace(Regex("\\s+"), " ").trim()
                                } else {
                                    previewText
                                }
                            }
                            var fittedSize by remember(itemVariant.id, previewFontSizeSp) {
                                mutableFloatStateOf(previewFontSizeSp)
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isSelected) AppColors.AccentGold.copy(alpha = 0.16f)
                                        else Color.White.copy(alpha = 0.06f)
                                    )
                                    .border(
                                        width = if (isSelected) 1.1.dp else 0.7.dp,
                                        color = if (isSelected) AppColors.AccentGold.copy(alpha = 0.75f)
                                        else Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onFontSelected(itemVariant.id)
                                        if (group.variants.size <= 1) {
                                            browserExpanded = false
                                        }
                                    }
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = fontCategoryLabel(group.category),
                                            color = AppColors.TextMuted,
                                            fontSize = 9.5.sp,
                                            maxLines = 1
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (isCustom) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove custom font",
                                                tint = AppColors.TextMuted,
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clickable {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        pendingDeleteFont = itemVariant.id to group.familyName
                                                    }
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        Icon(
                                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = "Favorite",
                                            tint = if (isFav) Color(0xFFFF4D6D) else AppColors.TextMuted,
                                            modifier = Modifier
                                                .size(15.dp)
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    favoriteIds = FontHelper.toggleFavoriteFamily(
                                                        context = context,
                                                        family = group,
                                                        activeVariantId = itemVariant.id
                                                    )
                                                }
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(38.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = itemPreview,
                                        color = if (isSelected) AppColors.AccentGold else AppColors.TextPrimary,
                                        fontSize = fittedSize.sp,
                                        fontFamily = itemFontFamily,
                                        maxLines = 1,
                                        softWrap = false,
                                        onTextLayout = { res ->
                                            if (res.didOverflowWidth && fittedSize > 11f) {
                                                fittedSize = (fittedSize - 2f).coerceAtLeast(11f)
                                            }
                                        }
                                    )
                                }
                                Text(
                                    text = "${group.variants.size} ${if (group.variants.size == 1) "style" else "styles"}",
                                    color = AppColors.TextMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }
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
}

/**
 * Collapsible section card with a 1-line helper subtitle and status badge
 * to keep Studio tabs clean while preserving all advanced controls.
 */
@Composable
fun StudioExpandableSection(
    title: String,
    subtitle: String,
    badgeText: String? = null,
    isActive: Boolean = false,
    initiallyExpanded: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }
    val chevronAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "expandChevron"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.045f))
            .border(0.8.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = AppColors.TextPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = AppColors.TextMuted,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp
                )
            }
            if (!badgeText.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (isActive) AppColors.AccentGold.copy(alpha = 0.18f)
                            else Color.White.copy(alpha = 0.08f)
                        )
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = if (isActive) AppColors.AccentGold else AppColors.TextSecondary,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = AppColors.TextSecondary,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(chevronAngle)
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(animationSpec = tween(220)),
            exit = shrinkVertically(animationSpec = tween(200))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
            ) {
                content()
            }
        }
    }
}

/**
 * Unified Segmented Glass Capsule (#2) for 3-5 short options with a sliding active highlight.
 */
@Composable
fun <T> StudioSegmentedCapsule(
    options: List<Pair<T, String>>,
    selectedKey: T,
    isEnabled: Boolean,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    if (options.isEmpty()) return
    val haptic = LocalHapticFeedback.current
    val selectedIndex = options.indexOfFirst { it.first == selectedKey }.coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .alpha(if (isEnabled) 1f else 0.45f)
            .liquidGlass(shape = RoundedCornerShape(50), surfaceAlpha = 0.14f, blurRadiusDp = 12f)
            .clip(RoundedCornerShape(50))
            .padding(3.dp)
    ) {
        val segWidth = maxWidth / options.size
        val indicatorOffset by animateDpAsState(
            targetValue = segWidth * selectedIndex,
            animationSpec = tween(durationMillis = 220),
            label = "segmentedCapsuleIndicator"
        )
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segWidth)
                .fillMaxSize()
                .liquidGlass(shape = RoundedCornerShape(50), isSelected = true)
        )
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEach { (key, label) ->
                val isSelected = key == selectedKey
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(50))
                        .clickable(enabled = isEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(key)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) AppColors.AccentGold else AppColors.TextSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * OriginOS-style compact Liquid Glass dropdown selector (#1) for 6+ options.
 */
@Composable
fun <T> StudioDropdownSelector(
    title: String,
    options: List<Pair<T, String>>,
    selectedKey: T,
    isEnabled: Boolean,
    onSelect: (T) -> Unit,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selectedKey }?.second
        ?: options.firstOrNull()?.second.orEmpty()
    val chevronAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(200),
        label = "dropdownChevron"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (isEnabled) 1f else 0.45f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(0.8.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                .clickable(enabled = isEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    expanded = !expanded
                }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = AppColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = AppColors.TextMuted,
                        fontSize = 11.sp
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .liquidGlass(shape = RoundedCornerShape(50), isSelected = true)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedLabel,
                    color = AppColors.AccentGold,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = AppColors.AccentGold,
                    modifier = Modifier
                        .size(16.dp)
                        .rotate(chevronAngle)
                )
            }
        }

        if (expanded && isEnabled) {
            val density = LocalDensity.current
            val yOffsetPx = with(density) { 6.dp.roundToPx() }
            Popup(
                alignment = Alignment.BottomEnd,
                offset = IntOffset(0, yOffsetPx),
                onDismissRequest = { expanded = false },
                properties = PopupProperties(focusable = true)
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(min = 185.dp, max = 240.dp)
                        .heightIn(max = 220.dp)
                        .shadow(16.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF1F2331).copy(alpha = 0.98f),
                                    Color(0xFF141722).copy(alpha = 0.99f),
                                    Color(0xFF0C0E15)
                                )
                            )
                        )
                        .border(0.9.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(6.dp)
                ) {
                    options.forEachIndexed { index, (key, label) ->
                        val isSelected = key == selectedKey
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    if (isSelected) AppColors.AccentGold.copy(alpha = 0.18f)
                                    else Color.Transparent
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    expanded = false
                                    onSelect(key)
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) AppColors.AccentGold else AppColors.TextPrimary,
                                fontSize = 12.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = AppColors.AccentGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        if (index < options.lastIndex) {
                            HorizontalDivider(
                                color = Color.White.copy(alpha = 0.08f),
                                thickness = 0.6.dp,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

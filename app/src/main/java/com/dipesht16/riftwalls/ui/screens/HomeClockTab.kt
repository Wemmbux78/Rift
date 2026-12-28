package com.dipesht16.riftwalls.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.data.model.WallpaperData
import com.dipesht16.riftwalls.service.BitmapLoader
import com.dipesht16.riftwalls.service.HomeMorphRenderer
import com.dipesht16.riftwalls.ui.components.DepthSliderPairRow
import com.dipesht16.riftwalls.ui.components.DepthSliderRow
import com.dipesht16.riftwalls.ui.components.FontFamilyPickerSection
import com.dipesht16.riftwalls.ui.components.LocalStudioWallpaperPath
import com.dipesht16.riftwalls.ui.components.StudioColorPickerRow
import com.dipesht16.riftwalls.ui.components.StudioDropdownSelector
import com.dipesht16.riftwalls.ui.components.StudioExpandableSection
import com.dipesht16.riftwalls.ui.components.StudioSegmentedCapsule
import com.dipesht16.riftwalls.ui.components.StudioToggleRow
import com.dipesht16.riftwalls.ui.components.UnlockControlsHint
import com.dipesht16.riftwalls.ui.components.liquidGlass
import com.dipesht16.riftwalls.ui.theme.AppColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

@Composable
fun HomeMorphPreview(data: WallpaperData, config: WallpaperConfig, progress: Float, refresh: Int) {
    val context = LocalContext.current
    val metrics = context.resources.displayMetrics
    val w = metrics.widthPixels
    val h = metrics.heightPixels
    val images by produceState<Triple<Bitmap?, Bitmap?, Bitmap?>>(
        Triple(null, null, null), data.originalImagePath, data.foregroundImagePath, refresh
    ) {
        value = withContext(Dispatchers.IO) {
            suspend fun load(path: String?): Bitmap? =
                path?.let { BitmapLoader.loadOptimizedBitmap(it, w / 2, h / 2) }
            Triple(
                load(data.originalImagePath),
                load(data.foregroundImagePath),
                load(WallpaperConfig.getHomeBackgroundPath(context))
            )
        }
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.aspectRatio(w.toFloat() / h).clip(RoundedCornerShape(24.dp))) {
            drawIntoCanvas { canvas ->
                HomeMorphRenderer.draw(
                    canvas.nativeCanvas, context, size.width.roundToInt(), size.height.roundToInt(),
                    config, progress, images.first,
                    if (config.depthEnabled) images.second else null,
                    images.third, null
                )
            }
        }
    }
}

@Composable
fun HomeClockTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit,
    onShow: (Float) -> Unit,
    onPlay: () -> Unit,
    onMessage: (String) -> Unit,
    lockImagePath: String? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var homeBgRefresh by remember { mutableIntStateOf(0) }

    val homeBgPath = remember(homeBgRefresh, config.homeBackgroundPath) {
        WallpaperConfig.getHomeBackgroundPath(context)?.takeIf { File(it).exists() }
    }
    val activeSwatchPath = homeBgPath ?: lockImagePath

    val clockMorphStyles = remember {
        listOf(
            "default" to "Default",
            "spring_snap" to "Spring Snap",
            "arc_glide" to "Arc Glide",
            "zoom_focus" to "Zoom Focus",
            "curtain" to "Vertical Curtain",
            "elastic_stretch" to "Elastic Stretch",
            "kinetic_tilt" to "Kinetic Tilt",
            "crossfade" to "Crossfade"
        )
    }
    val wallpaperMorphStyles = remember {
        listOf(
            "default" to "Default",
            "parallax_push" to "3D Parallax",
            "zoom_dive" to "Zoom Dive",
            "zoom_pull" to "Zoom Pull",
            "curtain_lift" to "Curtain Lift",
            "blur_dissolve" to "Blur Dissolve",
            "crossfade" to "Crossfade"
        )
    }

    CompositionLocalProvider(LocalStudioWallpaperPath provides activeSwatchPath) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            StudioToggleRow(
                label = "Home Screen Morph Clock",
                subtitle = "Apply to Home & Lock Screen to morph seamlessly on unlock",
                checked = config.homeMorphEnabled,
                isEnabled = isEnabled,
                onCheckedChange = { onConfigChanged(config.copy(homeMorphEnabled = it)) }
            )

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("Lock" to 0f, "Home" to 1f).forEach { (label, prog) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .liquidGlass(shape = RoundedCornerShape(50), surfaceAlpha = 0.14f)
                            .clickable(enabled = isEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onShow(prog)
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = AppColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .weight(1.4f)
                        .clip(RoundedCornerShape(50))
                        .liquidGlass(shape = RoundedCornerShape(50), isSelected = true)
                        .clickable(enabled = isEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPlay()
                        }
                        .padding(vertical = 8.dp, horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Preview Unlock Morph",
                        tint = AppColors.AccentGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Preview Morph",
                        color = AppColors.AccentGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            val morphSummary = "${clockMorphStyles.firstOrNull { it.first == config.homeClockMorphStyle }?.second ?: "Default"} • ${wallpaperMorphStyles.firstOrNull { it.first == config.homeWallpaperMorphStyle }?.second ?: "Default"}"
            StudioExpandableSection(
                title = "Unlock Morph Animations",
                subtitle = "Independent clock & wallpaper unlock morph styles",
                badgeText = morphSummary,
                isActive = config.homeMorphEnabled,
                initiallyExpanded = true
            ) {
                Spacer(Modifier.height(8.dp))
                StudioDropdownSelector(
                    title = "Clock Morph Animation",
                    options = clockMorphStyles,
                    selectedKey = config.homeClockMorphStyle,
                    isEnabled = isEnabled,
                    onSelect = { style ->
                        onConfigChanged(config.copy(homeClockMorphStyle = style))
                        onPlay()
                    }
                )
                Spacer(Modifier.height(10.dp))
                StudioDropdownSelector(
                    title = "Wallpaper Morph Animation",
                    options = wallpaperMorphStyles,
                    selectedKey = config.homeWallpaperMorphStyle,
                    isEnabled = isEnabled,
                    onSelect = { style ->
                        onConfigChanged(config.copy(homeWallpaperMorphStyle = style))
                        onPlay()
                    }
                )
                Spacer(Modifier.height(12.dp))
                val morphSec = config.morphDurationMs.coerceIn(400, 1500) / 1000f
                DepthSliderRow(
                    label = "Morph Duration",
                    valueText = String.format("%.1fs", morphSec),
                    value = config.morphDurationMs.coerceIn(400, 1500).toFloat(),
                    min = 400f,
                    max = 1500f,
                    isEnabled = isEnabled,
                    onValueChange = { raw ->
                        val snapped = ((raw / 100f).roundToInt() * 100).coerceIn(400, 1500)
                        if (snapped != config.morphDurationMs) {
                            onConfigChanged(config.copy(morphDurationMs = snapped))
                        }
                    },
                    onReset = {
                        onConfigChanged(config.copy(morphDurationMs = 700))
                        onPlay()
                    }
                )
            }

            Spacer(Modifier.height(14.dp))
            StudioExpandableSection(
                title = "Home Wallpaper",
                subtitle = if (homeBgPath != null) "Custom Home photo active" else "Optional separate background for Home Screen",
                badgeText = if (homeBgPath != null) "Custom" else "Same as Lock",
                isActive = homeBgPath != null,
                initiallyExpanded = false
            ) {
                Spacer(Modifier.height(4.dp))
                SeparateHomeWallpaperRow(onMessage = { msg ->
                    homeBgRefresh++
                    onMessage(msg)
                })
            }

            Spacer(Modifier.height(14.dp))
            fun percent(v: Float) = "${(v * 100).roundToInt()}%"
            StudioExpandableSection(
                title = "Position & Size",
                subtitle = "Placement, scale, stretch & opacity on Home Screen",
                badgeText = percent(config.homeClockSize),
                isActive = config.homeMorphEnabled,
                initiallyExpanded = false
            ) {
                Spacer(Modifier.height(8.dp))
                DepthSliderPairRow(
                    leftLabel = "Pos X",
                    leftValueText = percent(config.homeClockX),
                    leftValue = config.homeClockX,
                    leftMin = 0f,
                    leftMax = 1f,
                    leftEnabled = isEnabled,
                    onLeftChange = { onShow(1f); onConfigChanged(config.copy(homeClockX = it)) },
                    onLeftReset = { onShow(1f); onConfigChanged(config.copy(homeClockX = 0.5f)) },
                    rightLabel = "Pos Y",
                    rightValueText = percent(config.homeClockY),
                    rightValue = config.homeClockY,
                    rightMin = 0.05f,
                    rightMax = 0.95f,
                    rightEnabled = isEnabled,
                    onRightChange = { onShow(1f); onConfigChanged(config.copy(homeClockY = it)) },
                    onRightReset = { onShow(1f); onConfigChanged(config.copy(homeClockY = 0.48f)) }
                )
                Spacer(Modifier.height(12.dp))
                DepthSliderRow(
                    label = "Size",
                    valueText = percent(config.homeClockSize),
                    value = config.homeClockSize,
                    min = 0.05f,
                    max = 0.40f,
                    isEnabled = isEnabled,
                    onValueChange = { onShow(1f); onConfigChanged(config.copy(homeClockSize = it)) },
                    onReset = { onShow(1f); onConfigChanged(config.copy(homeClockSize = 0.13f)) }
                )
                Spacer(Modifier.height(12.dp))
                DepthSliderPairRow(
                    leftLabel = "Stretch",
                    leftValueText = String.format("%.2fx", config.homeClockStretch),
                    leftValue = config.homeClockStretch,
                    leftMin = 0.6f,
                    leftMax = 3f,
                    leftEnabled = isEnabled,
                    onLeftChange = { onShow(1f); onConfigChanged(config.copy(homeClockStretch = it)) },
                    onLeftReset = { onShow(1f); onConfigChanged(config.copy(homeClockStretch = 1f)) },
                    rightLabel = "Opacity",
                    rightValueText = percent(config.homeClockOpacity),
                    rightValue = config.homeClockOpacity,
                    rightMin = 0.1f,
                    rightMax = 1f,
                    rightEnabled = isEnabled,
                    onRightChange = { onShow(1f); onConfigChanged(config.copy(homeClockOpacity = it)) },
                    onRightReset = { onShow(1f); onConfigChanged(config.copy(homeClockOpacity = 1f)) }
                )
            }

            Spacer(Modifier.height(14.dp))
            StudioExpandableSection(
                title = "Style, Color & Font",
                subtitle = "Clock format, color palette, outline, shadow & typeface",
                badgeText = config.homeClockFormat,
                isActive = config.homeMorphEnabled,
                initiallyExpanded = false
            ) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Clock Format",
                    color = AppColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(6.dp))
                val homeFormats = remember {
                    listOf("HH:MM" to "12:30", "HH.MM" to "12.30", "HH MM" to "12 30", "HHMM" to "1230")
                }
                StudioSegmentedCapsule(
                    options = homeFormats,
                    selectedKey = config.homeClockFormat,
                    isEnabled = isEnabled,
                    onSelect = { onShow(1f); onConfigChanged(config.copy(homeClockFormat = it)) }
                )
                Spacer(Modifier.height(16.dp))
                StudioColorPickerRow(
                    title = "Clock Color",
                    selectedColor = config.homeClockColor,
                    defaultColor = -1,
                    isEnabled = isEnabled,
                    onColorSelected = {
                        onShow(1f)
                        onConfigChanged(config.copy(homeClockColor = it))
                    }
                )
                Spacer(Modifier.height(10.dp))
                StudioToggleRow("Outline", "Hollow digits", config.homeClockOutline, isEnabled) {
                    onShow(1f); onConfigChanged(config.copy(homeClockOutline = it))
                }
                StudioToggleRow("Shadow", "Soft shadow behind digits", config.homeClockShadow, isEnabled) {
                    onShow(1f); onConfigChanged(config.copy(homeClockShadow = it))
                }
                Spacer(Modifier.height(14.dp))
                FontFamilyPickerSection(
                    title = "Home Clock Font",
                    selectedFontId = config.homeFontFamily,
                    previewText = "12:45",
                    isEnabled = isEnabled,
                    onReset = { onShow(1f); onConfigChanged(config.copy(homeFontFamily = "Roboto")) },
                    onFontSelected = { onShow(1f); onConfigChanged(config.copy(homeFontFamily = it)) }
                )
            }

            if (!isEnabled) UnlockControlsHint()
        }
    }
}

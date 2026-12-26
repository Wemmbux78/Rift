package com.dipesht16.riftwalls.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.data.model.WallpaperData
import com.dipesht16.riftwalls.service.BitmapLoader
import com.dipesht16.riftwalls.service.HomeMorphRenderer
import com.dipesht16.riftwalls.ui.components.DepthSliderRow
import com.dipesht16.riftwalls.ui.components.FontFamilyPickerSection
import com.dipesht16.riftwalls.ui.components.ImageColorPickerDialog
import com.dipesht16.riftwalls.ui.components.PickFromImageButton
import com.dipesht16.riftwalls.ui.components.StudioColorPickerRow
import com.dipesht16.riftwalls.ui.components.StudioToggleRow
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
    var showImageColorPicker by remember { mutableStateOf(false) }
    var activePickerImagePath by remember { mutableStateOf<String?>(null) }
    var homeBgRefresh by remember { mutableIntStateOf(0) }

    val homeBgPath = remember(homeBgRefresh, config.homeBackgroundPath) {
        WallpaperConfig.getHomeBackgroundPath(context)?.takeIf { File(it).exists() }
    }
    val hasPickerImage = remember(homeBgPath, lockImagePath) {
        homeBgPath != null || (lockImagePath != null && File(lockImagePath).exists())
    }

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

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        SectionHeader("Unlock Morph")
        StudioToggleRow(
            label = "Home Screen Morph Clock",
            subtitle = "Apply to Home & Lock Screen to use",
            checked = config.homeMorphEnabled,
            isEnabled = isEnabled,
            onCheckedChange = { onConfigChanged(config.copy(homeMorphEnabled = it)) }
        )
        Spacer(Modifier.height(10.dp))
        ChipRow(listOf("Lock", "Home", "▶ Preview Unlock Morph"), null, isEnabled) {
            when (it) {
                "Lock" -> onShow(0f)
                "Home" -> onShow(1f)
                else -> onPlay()
            }
        }
        Label("Clock Morph Animation")
        KeyedChipRow(clockMorphStyles, config.homeClockMorphStyle, isEnabled) { style ->
            onConfigChanged(config.copy(homeClockMorphStyle = style))
            onPlay()
        }
        Label("Wallpaper Morph Animation")
        KeyedChipRow(wallpaperMorphStyles, config.homeWallpaperMorphStyle, isEnabled) { style ->
            onConfigChanged(config.copy(homeWallpaperMorphStyle = style))
            onPlay()
        }
        Label("Morph Duration")
        ChipRow(listOf("0.4s", "0.6s", "0.7s", "0.8s", "1.0s", "1.5s"), "${config.morphDurationMs / 1000f}s", isEnabled) {
            onConfigChanged(config.copy(morphDurationMs = (it.dropLast(1).toFloat() * 1000).roundToInt()))
            onPlay()
        }

        SectionDivider()
        SectionHeader("Home Wallpaper")
        SeparateHomeWallpaperRow(onMessage = { msg ->
            homeBgRefresh++
            onMessage(msg)
        })

        SectionDivider()
        SectionHeader("Position & Size")
        fun percent(v: Float) = "${(v * 100).roundToInt()}%"
        DepthSliderRow("Position X", percent(config.homeClockX), config.homeClockX, 0f, 1f, isEnabled,
            { onShow(1f); onConfigChanged(config.copy(homeClockX = it)) },
            { onConfigChanged(config.copy(homeClockX = 0.5f)) })
        Spacer(Modifier.height(10.dp))
        DepthSliderRow("Position Y", percent(config.homeClockY), config.homeClockY, 0.05f, 0.95f, isEnabled,
            { onShow(1f); onConfigChanged(config.copy(homeClockY = it)) },
            { onConfigChanged(config.copy(homeClockY = 0.48f)) })
        Spacer(Modifier.height(10.dp))
        DepthSliderRow("Size", percent(config.homeClockSize), config.homeClockSize, 0.05f, 0.40f, isEnabled,
            { onShow(1f); onConfigChanged(config.copy(homeClockSize = it)) },
            { onConfigChanged(config.copy(homeClockSize = 0.13f)) })
        Spacer(Modifier.height(10.dp))
        DepthSliderRow("Vertical Stretch", String.format("%.2fx", config.homeClockStretch), config.homeClockStretch, 0.6f, 3f, isEnabled,
            { onShow(1f); onConfigChanged(config.copy(homeClockStretch = it)) },
            { onConfigChanged(config.copy(homeClockStretch = 1f)) })
        Spacer(Modifier.height(10.dp))
        DepthSliderRow("Opacity", percent(config.homeClockOpacity), config.homeClockOpacity, 0.1f, 1f, isEnabled,
            { onShow(1f); onConfigChanged(config.copy(homeClockOpacity = it)) },
            { onConfigChanged(config.copy(homeClockOpacity = 1f)) })

        SectionDivider()
        SectionHeader("Style & Font")
        Label("Clock Format")
        ChipRow(listOf("HH:MM", "HH.MM", "HH MM", "HHMM"), config.homeClockFormat, isEnabled) {
            onShow(1f); onConfigChanged(config.copy(homeClockFormat = it))
        }

        Spacer(Modifier.height(14.dp))
        StudioColorPickerRow(
            title = "Color",
            selectedColor = config.homeClockColor,
            defaultColor = -1,
            isEnabled = isEnabled,
            onColorSelected = {
                onShow(1f)
                onConfigChanged(config.copy(homeClockColor = it))
            }
        )
        Spacer(Modifier.height(8.dp))
        PickFromImageButton(
            label = if (homeBgPath != null) "Pick Color from Home Wallpaper" else "Pick Color from Image",
            isEnabled = isEnabled && hasPickerImage,
            onClick = {
                val latestHome = WallpaperConfig.getHomeBackgroundPath(context)?.takeIf { File(it).exists() }
                activePickerImagePath = latestHome ?: lockImagePath
                if (activePickerImagePath != null) showImageColorPicker = true
            }
        )

        Spacer(Modifier.height(10.dp))
        StudioToggleRow("Outline", "Hollow digits", config.homeClockOutline, isEnabled) {
            onShow(1f); onConfigChanged(config.copy(homeClockOutline = it))
        }
        StudioToggleRow("Shadow", "Soft shadow behind digits", config.homeClockShadow, isEnabled) {
            onShow(1f); onConfigChanged(config.copy(homeClockShadow = it))
        }
        Spacer(Modifier.height(10.dp))
        FontFamilyPickerSection(
            title = "Home Clock Font",
            selectedFontId = config.homeFontFamily,
            previewText = "12:45",
            isEnabled = isEnabled,
            onReset = { onConfigChanged(config.copy(homeFontFamily = "Roboto")) },
            onFontSelected = { onShow(1f); onConfigChanged(config.copy(homeFontFamily = it)) }
        )
    }

    if (showImageColorPicker && activePickerImagePath != null) {
        ImageColorPickerDialog(
            imagePath = activePickerImagePath,
            initialColor = config.homeClockColor,
            onDismiss = { showImageColorPicker = false },
            onColorPicked = { picked ->
                showImageColorPicker = false
                onShow(1f)
                onConfigChanged(config.copy(homeClockColor = picked))
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = AppColors.TextPrimary,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun SectionDivider() {
    Spacer(Modifier.height(16.dp))
    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
    Spacer(Modifier.height(14.dp))
}

@Composable
private fun Label(text: String) {
    Spacer(Modifier.height(12.dp))
    Text(text, color = AppColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun ChipRow(options: List<String>, selected: String?, isEnabled: Boolean, onPick: (String) -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                Modifier.clip(RoundedCornerShape(14.dp))
                    .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = isSelected)
                    .clickable(enabled = isEnabled) { onPick(option) }
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text(
                    option,
                    color = if (isSelected) AppColors.AccentGold else AppColors.TextPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun KeyedChipRow(
    options: List<Pair<String, String>>,
    selectedKey: String,
    isEnabled: Boolean,
    onPick: (String) -> Unit
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (key, label) ->
            val isSelected = key == selectedKey
            Box(
                Modifier.clip(RoundedCornerShape(14.dp))
                    .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = isSelected)
                    .clickable(enabled = isEnabled) { onPick(key) }
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text(
                    label,
                    color = if (isSelected) AppColors.AccentGold else AppColors.TextPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

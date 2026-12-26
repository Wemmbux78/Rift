package com.dipesht16.riftwalls.ui.screens

import com.dipesht16.riftwalls.service.LauncherDrawerBridge
import com.dipesht16.riftwalls.service.LauncherDrawerAccessibilityService
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.Lifecycle
import androidx.compose.runtime.DisposableEffect
import androidx.activity.ComponentActivity
import android.provider.Settings
import android.net.Uri
import android.content.Intent
import android.content.ContextWrapper
import android.content.Context
import android.content.ComponentName
import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        StudioToggleRow(
            label = "Home Screen Morph Clock",
            subtitle = "Apply to Home & Lock Screen to use",
            checked = config.homeMorphEnabled,
            isEnabled = isEnabled,
            onCheckedChange = { onConfigChanged(config.copy(homeMorphEnabled = it)) }
        )
        Spacer(Modifier.height(10.dp))
        DrawerHideSection(config, isEnabled, onConfigChanged)
        Spacer(Modifier.height(10.dp))
        ChipRow(listOf("Lock", "Home", "▶ Preview Unlock Morph"), null, isEnabled) {
            when (it) {
                "Lock" -> onShow(0f)
                "Home" -> onShow(1f)
                else -> onPlay()
            }
        }
        Label("Morph Duration")
        ChipRow(listOf("0.4s", "0.6s", "0.7s", "0.8s", "1.0s", "1.5s"), "${config.morphDurationMs / 1000f}s", isEnabled) {
            onConfigChanged(config.copy(morphDurationMs = (it.dropLast(1).toFloat() * 1000).roundToInt()))
        }
        Label("Home Wallpaper")
        SeparateHomeWallpaperRow(onMessage = onMessage)

        fun percent(v: Float) = "${(v * 100).roundToInt()}%"
        DepthSliderRow("Position X", percent(config.homeClockX), config.homeClockX, 0f, 1f, isEnabled,
            { onShow(1f); onConfigChanged(config.copy(homeClockX = it)) },
            { onConfigChanged(config.copy(homeClockX = 0.5f)) })
        DepthSliderRow("Position Y", percent(config.homeClockY), config.homeClockY, 0.05f, 0.95f, isEnabled,
            { onShow(1f); onConfigChanged(config.copy(homeClockY = it)) },
            { onConfigChanged(config.copy(homeClockY = 0.48f)) })
        DepthSliderRow("Size", percent(config.homeClockSize), config.homeClockSize, 0.05f, 0.40f, isEnabled,
            { onShow(1f); onConfigChanged(config.copy(homeClockSize = it)) },
            { onConfigChanged(config.copy(homeClockSize = 0.13f)) })
        DepthSliderRow("Vertical Stretch", String.format("%.2fx", config.homeClockStretch), config.homeClockStretch, 0.6f, 3f, isEnabled,
            { onShow(1f); onConfigChanged(config.copy(homeClockStretch = it)) },
            { onConfigChanged(config.copy(homeClockStretch = 1f)) })
        DepthSliderRow("Opacity", percent(config.homeClockOpacity), config.homeClockOpacity, 0.1f, 1f, isEnabled,
            { onShow(1f); onConfigChanged(config.copy(homeClockOpacity = it)) },
            { onConfigChanged(config.copy(homeClockOpacity = 1f)) })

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
        val homeBgPath = WallpaperConfig.getHomeBackgroundPath(context)?.takeIf { File(it).exists() }
        val hasPickerImage = homeBgPath != null || (lockImagePath != null && File(lockImagePath).exists())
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
                Text(option, color = if (isSelected) AppColors.AccentGold else AppColors.TextPrimary, fontSize = 12.5.sp)
            }
        }
    }
}

@Composable
private fun DrawerHideSection(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit
) {
    val context = LocalContext.current
    var resumeTick by remember { mutableStateOf(0) }
    DisposableEffect(context) {
        var base: Context = context
        while (base !is ComponentActivity && base is ContextWrapper) base = base.baseContext
        val lifecycle = (base as? ComponentActivity)?.lifecycle
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) resumeTick++
        }
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer) }
    }

    StudioToggleRow(
        label = "Hide Clock in App Drawer",
        subtitle = "Uses an Accessibility Service for One UI Home",
        checked = config.homeHideInDrawer,
        isEnabled = isEnabled,
        onCheckedChange = {
            // Saved at once so the live wallpaper reacts without re-applying
            context.getSharedPreferences(WallpaperConfig.PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean("homeHideInDrawer", it).apply()
            if (!it) LauncherDrawerBridge.report(false, "Idle")
            onConfigChanged(config.copy(homeHideInDrawer = it))
        }
    )
    if (!config.homeHideInDrawer) return

    val serviceOn = remember(resumeTick) { isDrawerServiceEnabled(context) }
    Spacer(Modifier.height(8.dp))
    if (serviceOn) {
        val status = remember(resumeTick) {
            "Last state: ${LauncherDrawerBridge.lastStateLabel}\n" +
                "Last overlay: ${LauncherDrawerBridge.lastOverlayLabel}\n" +
                "Seen: ${LauncherDrawerBridge.lastSeenIds}"
        }
        Text("✓ Smart Sync Active", color = AppColors.AccentGold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(status, color = AppColors.TextSecondary, fontSize = 11.sp)
    } else {
        ChipRow(listOf("Enable Accessibility Service", "Open App Info"), null, isEnabled) {
            val intent = if (it == "Open App Info") {
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                )
            } else {
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            }
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "If grayed out, tap Open App Info -> 3-dot menu -> Allow restricted settings, then enable Shift in Accessibility.",
            color = AppColors.TextSecondary,
            fontSize = 11.sp
        )
    }
}

private fun isDrawerServiceEnabled(context: Context): Boolean {
    val mine = ComponentName(context, LauncherDrawerAccessibilityService::class.java)
    val enabled = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: return false
    return enabled.split(':').any { ComponentName.unflattenFromString(it) == mine }
}

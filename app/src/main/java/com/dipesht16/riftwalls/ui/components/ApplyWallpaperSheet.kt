package com.dipesht16.riftwalls.ui.components

import android.Manifest
import android.app.WallpaperManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.dipesht16.riftwalls.R
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.data.model.WallpaperData
import com.dipesht16.riftwalls.service.BitmapLoader
import com.dipesht16.riftwalls.service.ClockGlassRenderer
import com.dipesht16.riftwalls.service.DepthWallpaperService
import com.dipesht16.riftwalls.ui.theme.AppColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

enum class WallpaperApplyTarget(val configKey: String) {
    LIVE_HOME_ONLY("home"),
    LIVE_LOCK_ONLY("lock"),
    LIVE_BOTH("both")
}

private enum class OemTipType {
    XIAOMI,
    SAMSUNG
}

private fun detectOemTipType(): OemTipType? {
    val maker = "${Build.MANUFACTURER} ${Build.BRAND}".lowercase()
    return when {
        maker.contains("xiaomi") || maker.contains("redmi") || maker.contains("poco") -> OemTipType.XIAOMI
        maker.contains("samsung") -> OemTipType.SAMSUNG
        else -> null
    }
}

private const val OEM_TIP_PREFS = "rift_ui_prefs"
private const val KEY_OEM_TIP_DISMISSED = "oem_lock_tip_dismissed"

@Composable
fun ApplyWallpaperBottomSheet(
    onSelectTarget: (WallpaperApplyTarget) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val backdrop = LocalAppBackdrop.current
    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val oemType = remember { detectOemTipType() }
    val prefs = remember(context) { context.getSharedPreferences(OEM_TIP_PREFS, Context.MODE_PRIVATE) }
    var tipDismissed by remember { mutableStateOf(prefs.getBoolean(KEY_OEM_TIP_DISMISSED, false)) }

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.18f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (backdrop != null) {
                        Modifier.liquidGlass(
                            backdrop = backdrop,
                            shape = sheetShape,
                            useOpticalLens = true,
                            surfaceAlpha = 0.08f,
                            blurRadiusDp = 16f
                        )
                    } else {
                        Modifier
                            .clip(sheetShape)
                            .background(AppColors.DialogBg)
                    }
                )
                .clip(sheetShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Drag Handle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(AppColors.TextSecondary.copy(alpha = 0.50f))
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.apply_title),
                color = AppColors.TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.apply_subtitle),
                color = AppColors.TextSecondary,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (oemType != null && !tipDismissed) {
                OemLockScreenTipCard(
                    oemType = oemType,
                    onOpenBattery = {
                        openSafeSettings(
                            context,
                            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                        )
                    },
                    onOpenSecond = {
                        val primary = if (oemType == OemTipType.SAMSUNG) {
                            Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER)
                        } else {
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                        }
                        openSafeSettings(
                            context,
                            primary,
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                        )
                    },
                    onDismissTip = {
                        tipDismissed = true
                        prefs.edit().putBoolean(KEY_OEM_TIP_DISMISSED, true).apply()
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            ApplyTargetRow(
                icon = Icons.Rounded.Home,
                title = stringResource(R.string.apply_home_title),
                subtitle = stringResource(R.string.apply_home_sub),
                onClick = { onSelectTarget(WallpaperApplyTarget.LIVE_HOME_ONLY) }
            )
            HorizontalDivider(
                color = Color.White.copy(alpha = 0.12f),
                thickness = 0.5.dp
            )
            ApplyTargetRow(
                icon = Icons.Rounded.Lock,
                title = stringResource(R.string.apply_lock_title),
                subtitle = stringResource(R.string.apply_lock_sub),
                onClick = { onSelectTarget(WallpaperApplyTarget.LIVE_LOCK_ONLY) }
            )
            HorizontalDivider(
                color = Color.White.copy(alpha = 0.12f),
                thickness = 0.5.dp
            )
            ApplyTargetRow(
                icon = Icons.Rounded.Smartphone,
                title = stringResource(R.string.apply_both_title),
                subtitle = stringResource(R.string.apply_both_sub),
                accent = true,
                recommended = oemType != null,
                onClick = { onSelectTarget(WallpaperApplyTarget.LIVE_BOTH) }
            )
        }
    }
}

@Composable
private fun OemLockScreenTipCard(
    oemType: OemTipType,
    onOpenBattery: () -> Unit,
    onOpenSecond: () -> Unit,
    onDismissTip: () -> Unit
) {
    val isXiaomi = oemType == OemTipType.XIAOMI
    val title = if (isXiaomi) "Xiaomi / MIUI / HyperOS Tip" else "Samsung One UI Lock Screen Tip"
    val tips = if (isXiaomi) {
        listOf(
            "In the next system popup, tap “Set both” so the Lock Screen updates too.",
            "Turn off Wallpaper Carousel / Glance if the lock screen keeps reverting.",
            "Enable Autostart and set Battery Saver to No restrictions for Rift Walls."
        )
    } else {
        listOf(
            "In Samsung's picker, choose “Home and lock screen” to apply cleanly.",
            "Turn off Dynamic Lock Screen / Multi-pack if it overrides Rift Walls.",
            "Set Battery usage to Unrestricted so the clock updates smoothly."
        )
    }
    val secondLabel = if (isXiaomi) "App Settings" else "Wallpaper Settings"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.AccentGold.copy(alpha = 0.10f))
            .border(1.dp, AppColors.AccentGold.copy(alpha = 0.36f), RoundedCornerShape(16.dp))
            .padding(horizontal = 13.dp, vertical = 11.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = AppColors.AccentGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    color = AppColors.AccentGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = stringResource(R.string.action_dismiss),
                color = AppColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onDismissTip)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        tips.forEach { line ->
            Row(modifier = Modifier.padding(vertical = 2.dp)) {
                Text(
                    text = "•",
                    color = AppColors.AccentGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(end = 6.dp)
                )
                Text(
                    text = line,
                    color = AppColors.TextPrimary.copy(alpha = 0.88f),
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TipActionChip(label = "Battery Settings", onClick = onOpenBattery)
            TipActionChip(label = secondLabel, onClick = onOpenSecond)
        }
    }
}

@Composable
private fun TipActionChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(AppColors.AccentGold.copy(alpha = 0.16f))
            .border(1.dp, AppColors.AccentGold.copy(alpha = 0.35f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            color = AppColors.AccentGold,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun openSafeSettings(context: Context, primary: Intent, fallback: Intent) {
    try {
        primary.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(primary)
    } catch (_: Exception) {
        try {
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(fallback)
        } catch (_: Exception) {
        }
    }
}

@Composable
private fun ApplyTargetRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Boolean = false,
    recommended: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (accent) AppColors.AccentGold else AppColors.TextPrimary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    color = AppColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (recommended) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.badge_recommended),
                        color = Color(0xFF4ADE80),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF4ADE80).copy(alpha = 0.16f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = subtitle,
                color = AppColors.TextSecondary,
                fontSize = 12.sp
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = AppColors.TextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

object WallpaperApplier {
    suspend fun apply(
        context: Context,
        data: WallpaperData,
        config: WallpaperConfig,
        target: WallpaperApplyTarget
    ): Result<String?> = runCatching {
        val existingHomeBg = WallpaperConfig.getHomeBackgroundPath(context)
        val updatedConfig = config.copy(
            liveDisplayTarget = target.configKey,
            homeBackgroundPath = existingHomeBg
        )
        updatedConfig.saveToSharedPreferences(
            context = context,
            backgroundImagePath = data.originalImagePath,
            foregroundImagePath = data.foregroundImagePath
        )
        val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(
                WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                ComponentName(context, DepthWallpaperService::class.java)
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = tryStartActivity(context, intent) ||
            tryStartActivity(
                context,
                Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )

        if (launched) {
            null
        } else {
            applyStaticFallback(context, data, updatedConfig, target, existingHomeBg)
            context.getString(R.string.apply_static_fallback_success)
        }
    }

    private fun tryStartActivity(context: Context, intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    private suspend fun applyStaticFallback(
        context: Context,
        data: WallpaperData,
        config: WallpaperConfig,
        target: WallpaperApplyTarget,
        existingHomeBg: String?
    ) = withContext(Dispatchers.IO) {
        val metrics = context.resources.displayMetrics
        val width = metrics.widthPixels.coerceAtLeast(1080)
        val height = metrics.heightPixels.coerceAtLeast(1920)
        val sourcePath = if (target == WallpaperApplyTarget.LIVE_HOME_ONLY &&
            !existingHomeBg.isNullOrEmpty() &&
            File(existingHomeBg).exists()
        ) {
            existingHomeBg
        } else {
            data.originalImagePath
        }
        val bgBitmap = BitmapLoader.loadOptimizedBitmap(sourcePath, width, height)
            ?: throw IllegalStateException("No wallpaper image available to apply.")
        val fgBitmap = if (config.depthEnabled && !data.foregroundImagePath.isNullOrEmpty()) {
            BitmapLoader.loadOptimizedBitmap(data.foregroundImagePath, width, height)
        } else {
            null
        }
        val outBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(outBitmap)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            val destRect = Rect(0, 0, width, height)
            val scale = config.photoScale.coerceIn(1f, 3f)
            val ox = config.photoOffsetX
            val oy = config.photoOffsetY

            canvas.save()
            canvas.translate(ox * width * 0.5f, oy * height * 0.5f)
            canvas.scale(scale, scale, width / 2f, height / 2f)
            canvas.drawBitmap(bgBitmap, null, destRect, paint)
            canvas.restore()

            if (config.stickers.any { it.layer == "behind_subject" }) {
                ClockGlassRenderer.drawStickersLayer(
                    canvas, width, height, config.stickers, "behind_subject", ::decodeSticker
                )
            }
            if (fgBitmap != null) {
                canvas.save()
                canvas.translate(ox * width * 0.5f, oy * height * 0.5f)
                canvas.scale(scale, scale, width / 2f, height / 2f)
                canvas.drawBitmap(fgBitmap, null, destRect, paint)
                canvas.restore()
            }
            if (config.stickers.any { it.layer == "in_front" }) {
                ClockGlassRenderer.drawStickersLayer(
                    canvas, width, height, config.stickers, "in_front", ::decodeSticker
                )
            }

            val flags = when (target) {
                WallpaperApplyTarget.LIVE_HOME_ONLY -> WallpaperManager.FLAG_SYSTEM
                WallpaperApplyTarget.LIVE_LOCK_ONLY -> WallpaperManager.FLAG_LOCK
                WallpaperApplyTarget.LIVE_BOTH -> WallpaperManager.FLAG_LOCK or WallpaperManager.FLAG_SYSTEM
            }
            WallpaperManager.getInstance(context).setBitmap(outBitmap, null, true, flags)
        } finally {
            if (!bgBitmap.isRecycled) bgBitmap.recycle()
            if (fgBitmap != null && !fgBitmap.isRecycled) fgBitmap.recycle()
            if (!outBitmap.isRecycled) outBitmap.recycle()
        }
    }

    private fun decodeSticker(path: String): Bitmap? {
        val file = File(path)
        if (!file.exists()) return null
        return BitmapFactory.decodeFile(path)
    }
}

private object DualLockTipHelper {
    private const val PREFS_NAME = "rift_ui_prefs"
    private const val KEY_DISMISSED = "dual_lock_tip_dismissed"

    fun shouldShow(context: Context): Boolean {
        val dismissed = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_DISMISSED, false)
        if (dismissed) return false
        val hasSecureWrite = context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED
        return !hasSecureWrite
    }

    fun markDismissed(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DISMISSED, true)
            .apply()
    }
}

private object StarPromptHelper {
    private const val PREFS_NAME = "rift_star_prompt"
    private const val KEY_APPLY_COUNT = "apply_count"
    private const val KEY_SHOWN = "star_prompt_shown"

    fun recordApplyAndShouldShow(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_SHOWN, false)) return false
        val count = prefs.getInt(KEY_APPLY_COUNT, 0) + 1
        prefs.edit().putInt(KEY_APPLY_COUNT, count).apply()
        return count >= 2
    }

    fun markShown(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SHOWN, true)
            .apply()
    }
}

@Composable
fun DualLockClockTipEffect(
    awaitingTip: Boolean,
    onAwaitingConsumed: () -> Unit,
    onOpenClockHideGuide: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var showDialog by remember { mutableStateOf(false) }
    var showStarDialog by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, awaitingTip) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && awaitingTip) {
                onAwaitingConsumed()
                if (DualLockTipHelper.shouldShow(context)) {
                    showDialog = true
                } else if (StarPromptHelper.recordApplyAndShouldShow(context)) {
                    showStarDialog = true
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (showDialog) {
        LiquidGlassAlertDialog(
            onDismissRequest = {
                DualLockTipHelper.markDismissed(context)
                showDialog = false
            },
            title = {
                Text(
                    text = stringResource(R.string.dialog_dual_lock_title),
                    color = AppColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.dialog_dual_lock_msg),
                    color = AppColors.TextSecondary,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        DualLockTipHelper.markDismissed(context)
                        showDialog = false
                        onOpenClockHideGuide()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.dialog_dual_lock_open_guide),
                        color = AppColors.AccentGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        DualLockTipHelper.markDismissed(context)
                        showDialog = false
                    }
                ) {
                    Text(
                        text = stringResource(R.string.dialog_dual_lock_got_it),
                        color = AppColors.TextSecondary
                    )
                }
            }
        )
    }

    if (showStarDialog) {
        LiquidGlassAlertDialog(
            onDismissRequest = {
                StarPromptHelper.markShown(context)
                showStarDialog = false
            },
            title = {
                Text(
                    text = "Enjoying Rift Walls?",
                    color = AppColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "A quick star on GitHub helps others discover the app and supports future updates!",
                    color = AppColors.TextSecondary,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        StarPromptHelper.markShown(context)
                        showStarDialog = false
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/dipesht16/Rift")).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }
                    }
                ) {
                    Text(
                        text = "Star on GitHub",
                        color = AppColors.AccentGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        StarPromptHelper.markShown(context)
                        showStarDialog = false
                    }
                ) {
                    Text(
                        text = "Maybe Later",
                        color = AppColors.TextSecondary
                    )
                }
            }
        )
    }
}

package com.dipesht16.riftwalls.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import com.dipesht16.riftwalls.BuildConfig
import com.dipesht16.riftwalls.R
import com.dipesht16.riftwalls.data.model.AppSettings
import com.dipesht16.riftwalls.data.service.AppLanguageManager
import com.dipesht16.riftwalls.data.service.BatteryOptimizationHelper
import com.dipesht16.riftwalls.data.service.FileManager
import com.dipesht16.riftwalls.ui.components.AuroraMeshBackground
import com.dipesht16.riftwalls.ui.components.LiquidGlassAlertDialog
import com.dipesht16.riftwalls.ui.components.LiquidGlassIconButton
import com.dipesht16.riftwalls.ui.components.LiquidGlassSwitch
import com.dipesht16.riftwalls.ui.components.LocalAppBackdrop
import com.dipesht16.riftwalls.ui.components.LocalLiquidGlassEnabled
import com.dipesht16.riftwalls.ui.components.LocalLiquidGlassOpticalLens
import com.dipesht16.riftwalls.ui.components.liquidGlass
import com.dipesht16.riftwalls.ui.theme.AppColors
import com.dipesht16.riftwalls.ui.theme.AppThemeMode
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val SHIFT_ICON_ALIASES = linkedMapOf(
    "default" to "com.dipesht16.riftwalls.LauncherDefault",
    "white" to "com.dipesht16.riftwalls.LauncherWhite",
    "bw" to "com.dipesht16.riftwalls.LauncherBw"
)

private fun detectCurrentAppIcon(context: Context, fallback: String): String {
    return try {
        val pm = context.packageManager
        val pkg = context.packageName
        // Prefer any alias that is explicitly ENABLED
        for ((key, className) in SHIFT_ICON_ALIASES) {
            val state = pm.getComponentEnabledSetting(ComponentName(pkg, className))
            if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                return key
            }
        }
        val defaultState = pm.getComponentEnabledSetting(
            ComponentName(pkg, SHIFT_ICON_ALIASES.getValue("default"))
        )
        if (defaultState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT) "default" else fallback
    } catch (_: Exception) {
        fallback
    }
}

private fun applyLauncherIcon(context: Context, targetKey: String, previousKey: String): Boolean {
    val resolvedKey = if (targetKey in SHIFT_ICON_ALIASES) targetKey else "default"
    val targetClass = SHIFT_ICON_ALIASES.getValue(resolvedKey)
    return try {
        val pm = context.packageManager
        val pkg = context.packageName
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Atomic batch update on Android 13+: switches all 3 aliases in one binder call
            val updates = SHIFT_ICON_ALIASES.map { (key, className) ->
                val state = if (key == resolvedKey) {
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                } else {
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                }
                PackageManager.ComponentEnabledSetting(
                    ComponentName(pkg, className),
                    state,
                    PackageManager.DONT_KILL_APP
                )
            }
            pm.setComponentEnabledSettings(updates)
        } else {
            // Enable the newly chosen alias first, disable inactive aliases next, and disable previous active alias last
            pm.setComponentEnabledSetting(
                ComponentName(pkg, targetClass),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            val others = SHIFT_ICON_ALIASES.entries
                .filter { it.key != resolvedKey }
                .sortedBy { if (it.key == previousKey) 1 else 0 }
            for ((_, className) in others) {
                pm.setComponentEnabledSetting(
                    ComponentName(pkg, className),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
        }
        true
    } catch (_: Exception) {
        false
    }
}

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onThemeChanged: (String) -> Unit = {},
    onOpenClockHideGuide: () -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val backdrop = rememberLayerBackdrop()
    val scrollState = rememberScrollState()

    var settings by remember { mutableStateOf(AppSettings.load(context)) }
    var activeAppIcon by remember {
        mutableStateOf(detectCurrentAppIcon(context, settings.appIcon))
    }
    var cacheSizeBytes by remember { mutableLongStateOf(0L) }
    var isBatteryUnrestricted by remember {
        mutableStateOf(BatteryOptimizationHelper.isIgnoringBatteryOptimizations(context))
    }

    LaunchedEffect(Unit) {
        cacheSizeBytes = withContext(Dispatchers.IO) {
            FileManager.getCacheSizeBytes(context)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isBatteryUnrestricted = BatteryOptimizationHelper.isIgnoringBatteryOptimizations(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var showClearCacheDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showLicensesDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var languageAnchorYPx by remember { mutableIntStateOf(0) }
    val currentLanguageTag = remember(showLanguageDialog) { AppLanguageManager.getSavedLanguageTag(context) }

    fun updateSettings(updated: AppSettings) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        updated.save(context)
        settings = updated
    }

    fun openUrl(url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    CompositionLocalProvider(
        LocalAppBackdrop provides backdrop,
        LocalLiquidGlassEnabled provides !settings.reduceDynamicBlur,
        LocalLiquidGlassOpticalLens provides settings.liquidGlassLens
    ) {
        Scaffold(
            containerColor = AppColors.PrimaryBg,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding()
                ) { data ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                            .liquidGlass(backdrop = backdrop, shape = RoundedCornerShape(50), useOpticalLens = settings.liquidGlassLens)
                            .padding(horizontal = 18.dp, vertical = 11.dp)
                    ) {
                        Text(
                            text = data.visuals.message,
                            color = AppColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        ) { _ ->
            Box(modifier = Modifier.fillMaxSize()) {
                // Capture ONLY the static Aurora background so scrolling Settings stays locked at 120Hz with minimal GPU load
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(backdrop)
                ) {
                    AuroraMeshBackground()
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    CompositionLocalProvider(LocalAppBackdrop provides backdrop) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                    ) {
                        Spacer(modifier = Modifier.statusBarsPadding())
                        Spacer(modifier = Modifier.height(64.dp))
                        if (!isBatteryUnrestricted) {
                            BatteryWarningBanner(
                                onAllowClick = {
                                    BatteryOptimizationHelper.requestIgnoreBatteryOptimizations(context)
                                }
                            )
                        }

                        SectionTitle(stringResource(R.string.settings_section_appearance))
                        SettingsGroupCard {
                            ThemeSegmentedRow(
                                selectedThemeId = settings.appTheme,
                                onSelectTheme = { newThemeId ->
                                    updateSettings(settings.copy(appTheme = newThemeId))
                                    onThemeChanged(newThemeId)
                                }
                            )
                            SettingsDivider()
                            AppIconSelectorRow(
                                selectedIconId = activeAppIcon,
                                onSelectIcon = { newIconId ->
                                    if (newIconId != activeAppIcon) {
                                        val previousIconId = activeAppIcon
                                        val updated = settings.copy(appIcon = newIconId)
                                        updated.saveSync(context)
                                        settings = updated
                                        val ok = applyLauncherIcon(context, newIconId, previousIconId)
                                        if (ok) {
                                            activeAppIcon = newIconId
                                            scope.launch {
                                                snackbarHostState.showSnackbar("App icon updated — launcher may refresh briefly")
                                            }
                                        } else {
                                            val reverted = settings.copy(appIcon = previousIconId)
                                            reverted.saveSync(context)
                                            settings = reverted
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Could not change app icon")
                                            }
                                        }
                                    }
                                }
                            )
                            SettingsDivider()
                            val systemLangLabel = stringResource(R.string.lang_system)
                            Box(
                                modifier = Modifier.onGloballyPositioned { coords ->
                                    languageAnchorYPx = coords.positionInRoot().y.roundToInt()
                                }
                            ) {
                                SettingsActionRow(
                                    icon = Icons.Rounded.Language,
                                    title = stringResource(R.string.settings_app_language),
                                    subtitle = AppLanguageManager.getDisplayName(currentLanguageTag, systemLangLabel),
                                    showChevron = true,
                                    onClick = { showLanguageDialog = true }
                                )
                            }
                        }

                        SectionTitle(stringResource(R.string.settings_section_home_lock))
                        SettingsGroupCard {
                            SeparateHomeWallpaperRow(
                                onMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )
                            SettingsDivider()
                            SettingsActionRow(
                                icon = Icons.Rounded.Schedule,
                                title = stringResource(R.string.settings_hide_clock_title),
                                subtitle = stringResource(R.string.settings_hide_clock_sub),
                                showChevron = true,
                                onClick = onOpenClockHideGuide
                            )
                        }

                        SectionTitle(stringResource(R.string.settings_section_performance))
                        val isBatterySaver = settings.qualityPreset == "battery_saver"
                        SettingsGroupCard {
                            QualityPresetOptions(
                                selected = settings.qualityPreset,
                                onSelect = { updateSettings(settings.copy(qualityPreset = it)) }
                            )
                            SettingsDivider()
                            SettingsSwitchRow(
                                icon = Icons.Rounded.Schedule,
                                title = stringResource(R.string.settings_update_minute),
                                subtitle = if (isBatterySaver) {
                                    stringResource(R.string.settings_controlled_saver)
                                } else {
                                    stringResource(R.string.settings_update_minute_sub)
                                },
                                checked = settings.updateEveryMinute && !isBatterySaver,
                                enabled = !isBatterySaver,
                                onCheckedChange = {
                                    updateSettings(settings.copy(updateEveryMinute = it))
                                }
                            )
                            SettingsDivider()
                            SettingsSwitchRow(
                                icon = Icons.Rounded.BlurOn,
                                title = stringResource(R.string.settings_dynamic_blur),
                                subtitle = if (!settings.reduceDynamicBlur) {
                                    stringResource(R.string.settings_dynamic_blur_on)
                                } else {
                                    stringResource(R.string.settings_dynamic_blur_off)
                                },
                                checked = !settings.reduceDynamicBlur,
                                onCheckedChange = { enabled ->
                                    updateSettings(settings.copy(reduceDynamicBlur = !enabled))
                                }
                            )
                        }

                        SectionTitle(stringResource(R.string.settings_section_display))
                        val supportsLens = remember { AppSettings.supportsOpticalLens() }
                        SettingsGroupCard {
                            SettingsSwitchRow(
                                icon = Icons.Rounded.GridOn,
                                title = stringResource(R.string.settings_show_grid),
                                subtitle = stringResource(R.string.settings_show_grid_sub),
                                checked = settings.showGrid,
                                onCheckedChange = { updateSettings(settings.copy(showGrid = it)) }
                            )
                            SettingsDivider()
                            SettingsSwitchRow(
                                icon = Icons.Rounded.AutoAwesome,
                                title = stringResource(R.string.settings_lens_effect),
                                subtitle = if (supportsLens) {
                                    stringResource(R.string.settings_lens_on)
                                } else {
                                    stringResource(R.string.settings_lens_off)
                                },
                                checked = settings.liquidGlassLens && supportsLens,
                                enabled = supportsLens,
                                onCheckedChange = { updateSettings(settings.copy(liquidGlassLens = it)) }
                            )
                            SettingsDivider()
                            SettingsSwitchRow(
                                icon = Icons.Rounded.CollectionsBookmark,
                                title = stringResource(R.string.settings_coverflow_title),
                                subtitle = if (settings.collectionCoverflowEnabled) {
                                    stringResource(R.string.settings_coverflow_on)
                                } else {
                                    stringResource(R.string.settings_coverflow_off)
                                },
                                checked = settings.collectionCoverflowEnabled,
                                onCheckedChange = { updateSettings(settings.copy(collectionCoverflowEnabled = it)) }
                            )
                        }

                        SectionTitle(stringResource(R.string.settings_section_storage))
                        SettingsGroupCard {
                            SettingsActionRow(
                                icon = Icons.Rounded.DeleteSweep,
                                title = stringResource(R.string.settings_clear_cache),
                                subtitle = stringResource(R.string.settings_clear_cache_sub, formatBytes(cacheSizeBytes)),
                                onClick = { showClearCacheDialog = true }
                            )
                        }

                        SectionTitle(stringResource(R.string.settings_section_about))
                        SettingsGroupCard {
                            SettingsActionRow(
                                icon = Icons.Rounded.StarOutline,
                                title = stringResource(R.string.settings_star_github),
                                subtitle = stringResource(R.string.settings_star_github_sub),
                                showChevron = true,
                                onClick = { openUrl("https://github.com/Wemmbux78/Rift") }
                            )
                            SettingsDivider()
                            SettingsActionRow(
                                icon = Icons.Rounded.Forum,
                                title = stringResource(R.string.settings_community),
                                subtitle = stringResource(R.string.settings_community_sub),
                                showChevron = true,
                                onClick = { openUrl("https://github.com/Wemmbux78/Rift/discussions") }
                            )
                            SettingsDivider()
                            SettingsActionRow(
                                icon = Icons.Rounded.Feedback,
                                title = stringResource(R.string.settings_report_bug),
                                subtitle = stringResource(R.string.settings_report_bug_sub),
                                showChevron = true,
                                onClick = {
                                    val device = "${Build.MANUFACTURER} ${Build.MODEL}"
                                    val androidVer = "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})"
                                    val appVer = BuildConfig.VERSION_NAME
                                    val body = Uri.encode("Device: $device\nOS: $androidVer\nApp: Shift v$appVer\n\nDescribe the issue or suggestion:\n")
                                    openUrl("https://github.com/Wemmbux78/Rift/issues/new?body=$body")
                                }
                            )
                            SettingsDivider()
                            SettingsActionRow(
                                icon = Icons.Rounded.PrivacyTip,
                                title = stringResource(R.string.settings_privacy),
                                subtitle = stringResource(R.string.settings_privacy_sub),
                                showChevron = true,
                                onClick = { showPrivacyDialog = true }
                            )
                            SettingsDivider()
                            SettingsActionRow(
                                icon = Icons.Rounded.Description,
                                title = stringResource(R.string.settings_licenses),
                                subtitle = stringResource(R.string.settings_licenses_sub),
                                showChevron = true,
                                onClick = { showLicensesDialog = true }
                            )
                            SettingsDivider()
                            SettingsInfoRow(
                                icon = Icons.Rounded.Info,
                                label = stringResource(R.string.settings_version),
                                value = BuildConfig.VERSION_NAME
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        SettingsGroupCard {
                            SettingsActionRow(
                                icon = Icons.Rounded.RestartAlt,
                                title = stringResource(R.string.settings_reset_all),
                                subtitle = stringResource(R.string.settings_reset_all_sub),
                                isDestructive = true,
                                onClick = { showResetDialog = true }
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        val emailCopiedMsg = stringResource(R.string.settings_email_copied)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = Color(0xFFFF4D6D),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.settings_made_by),
                                    color = AppColors.TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "${stringResource(R.string.settings_email)}: thesahilb12@gmail.com",
                                    color = AppColors.AccentGold,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            try {
                                                val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                                    data = Uri.parse("mailto:thesahilb12@gmail.com")
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                }
                                                context.startActivity(mailIntent)
                                            } catch (_: Exception) {
                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                cm?.setPrimaryClip(ClipData.newPlainText("Email", "thesahilb12@gmail.com"))
                                                scope.launch { snackbarHostState.showSnackbar(emailCopiedMsg) }
                                            }
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                    }
                }

                // Floating Liquid Glass Back button & title hovering over scrolled content
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        backdrop = backdrop,
                        useOpticalLens = settings.liquidGlassLens,
                        onClick = onBack
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.settings_title),
                        color = AppColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

    BackHandler(enabled = showLanguageDialog) {
        showLanguageDialog = false
    }

    AnimatedVisibility(
        visible = showLanguageDialog,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(140))
    ) {
        val systemDefaultLabel = stringResource(R.string.lang_system)
        val options = remember(systemDefaultLabel) {
            listOf("" to systemDefaultLabel) +
                AppLanguageManager.supportedLanguages.map { it.tag to it.nativeName }
        }
        val density = LocalDensity.current
        val minTopPx = with(density) { 84.dp.roundToPx() }
        val menuTopOffsetPx = languageAnchorYPx.coerceAtLeast(minTopPx)

        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle dim scrim — tapping outside collapses the menu with reverse spring
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.26f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showLanguageDialog = false }
            )

            // OriginOS 7 floating optical Liquid Glass dropdown card
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 16.dp)
                    .offset { IntOffset(0, menuTopOffsetPx) }
                    .width(248.dp)
                    .heightIn(max = 420.dp)
                    .animateEnterExit(
                        enter = scaleIn(
                            initialScale = 0.25f,
                            transformOrigin = TransformOrigin(0.88f, 0.0f),
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f)
                        ),
                        exit = scaleOut(
                            targetScale = 0.25f,
                            transformOrigin = TransformOrigin(0.88f, 0.0f),
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = 480f)
                        )
                    )
                    .liquidGlass(
                        backdrop = backdrop,
                        shape = RoundedCornerShape(24.dp),
                        useOpticalLens = settings.liquidGlassLens,
                        surfaceAlpha = 0.34f
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 6.dp)
            ) {
                options.forEachIndexed { index, (tag, label) ->
                    val isSelected = if (tag.isBlank()) {
                        currentLanguageTag.isBlank()
                    } else {
                        currentLanguageTag.equals(tag, ignoreCase = true) ||
                            (tag == "pt-BR" && currentLanguageTag.startsWith("pt", ignoreCase = true)) ||
                            (tag == "in" && currentLanguageTag.startsWith("id", ignoreCase = true))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showLanguageDialog = false
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                AppLanguageManager.setAppLanguage(context as? Activity, context, tag)
                            }
                            .padding(horizontal = 18.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) AppColors.AccentGold else AppColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = AppColors.AccentGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    if (index < options.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            thickness = 0.5.dp,
                            color = Color.White.copy(alpha = 0.08f)
                        )
                    }
                }
            }
        }
    }

    if (showClearCacheDialog) {
        val currentFormatted = formatBytes(cacheSizeBytes)
        LiquidGlassAlertDialog(
            onDismissRequest = { showClearCacheDialog = false },
            title = { Text("Clear Cache", color = AppColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This will remove $currentFormatted of temporary cached files. Your saved wallpapers will not be affected.",
                    color = AppColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearCacheDialog = false
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        scope.launch {
                            cacheSizeBytes = withContext(Dispatchers.IO) {
                                FileManager.clearCache(context)
                                FileManager.getCacheSizeBytes(context)
                            }
                            snackbarHostState.showSnackbar("Cache cleared ($currentFormatted freed)")
                        }
                    }
                ) {
                    Text("Clear", color = AppColors.AccentGold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearCacheDialog = false }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            }
        )
    }

    if (showResetDialog) {
        LiquidGlassAlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Settings?", color = AppColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "All app preferences will return to their defaults. Your saved wallpapers won't be deleted.",
                    color = AppColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        val defaults = AppSettings()
                        if (activeAppIcon != "default") {
                            defaults.saveSync(context)
                            applyLauncherIcon(context, "default", activeAppIcon)
                            activeAppIcon = "default"
                        }
                        updateSettings(defaults)
                        onThemeChanged(defaults.appTheme)
                        scope.launch {
                            snackbarHostState.showSnackbar("Settings restored to defaults")
                        }
                    }
                ) {
                    Text("Reset", color = Color(0xFFFF5252))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            }
        )
    }

    if (showPrivacyDialog) {
        LiquidGlassAlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Policy", color = AppColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Shift processes your photos and depth cutouts 100% locally on your device using Google ML Kit. " +
                        "No personal photos, analytics, or telemetry are collected or uploaded. Network access is only used to fetch community catalog wallpapers and check GitHub releases for updates.",
                    color = AppColors.TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Close", color = AppColors.AccentGold)
                }
            }
        )
    }

    if (showLicensesDialog) {
        LiquidGlassAlertDialog(
            onDismissRequest = { showLicensesDialog = false },
            title = { Text("Open-source Licenses", color = AppColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "\u2022 Jetpack Compose & Material3 (Apache 2.0)\n" +
                        "\u2022 AndroidX Core, Lifecycle & Navigation (Apache 2.0)\n" +
                        "\u2022 Google ML Kit Subject Segmentation (Google APIs Terms)\n" +
                        "\u2022 Backdrop Liquid Glass by Kyant0 (Apache 2.0)\n" +
                        "\u2022 Coil & OkHttp (Apache 2.0)",
                    color = AppColors.TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showLicensesDialog = false }) {
                    Text("Close", color = AppColors.AccentGold)
                }
            }
        )
    }
    }
}

@Composable
private fun AppIconSelectorRow(
    selectedIconId: String,
    onSelectIcon: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val iconOptions = remember {
        listOf(
            Triple("default", "Default", R.drawable.ic_shift_color_fg),
            Triple("white", "White", R.drawable.ic_shift_white_fg),
            Triple("bw", "B&W", R.drawable.ic_shift_bw_fg)
        )
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = null,
                tint = AppColors.TextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = "App Icon",
                    color = AppColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Choose your Shift launcher icon style",
                    color = AppColors.TextMuted,
                    fontSize = 12.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            iconOptions.forEach { (iconId, label, fgRes) ->
                val isSelected = selectedIconId == iconId
                val cardShape = RoundedCornerShape(16.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(cardShape)
                        .background(
                            if (isSelected) AppColors.AccentGold.copy(alpha = 0.14f)
                            else if (AppColors.IsLight) Color.Black.copy(alpha = 0.05f)
                            else Color.White.copy(alpha = 0.06f)
                        )
                        .border(
                            width = if (isSelected) 1.5.dp else 0.8.dp,
                            color = if (isSelected) AppColors.AccentGold else Color.White.copy(alpha = 0.12f),
                            shape = cardShape
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectIcon(iconId)
                        }
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black)
                            .border(
                                width = 0.8.dp,
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = fgRes),
                            contentDescription = label,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = 1.48f
                                    scaleY = 1.48f
                                }
                        )
                    }
                    Spacer(modifier = Modifier.height(7.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) AppColors.AccentGold else AppColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = AppColors.AccentGold,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BatteryWarningBanner(onAllowClick: () -> Unit) {
    val warningColor = Color(0xFFFFB300)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(warningColor.copy(alpha = 0.14f))
            .border(1.dp, warningColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.WarningAmber,
            contentDescription = null,
            tint = warningColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.settings_battery_banner_title),
                color = AppColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.settings_battery_banner_sub),
                color = AppColors.TextSecondary,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(warningColor)
                .clickable(onClick = onAllowClick)
                .padding(horizontal = 14.dp, vertical = 7.dp)
        ) {
            Text(
                text = stringResource(R.string.action_allow),
                color = Color.Black,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title.uppercase(Locale.ROOT),
        color = AppColors.TextSecondary.copy(alpha = 0.72f),
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 20.dp, end = 16.dp, top = 18.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingsGroupCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .liquidGlass(
                backdrop = LocalAppBackdrop.current,
                shape = RoundedCornerShape(24.dp),
                useOpticalLens = LocalLiquidGlassOpticalLens.current,
                blurRadiusDp = 10f
            ),
        content = content
    )
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        color = AppColors.BorderDark.copy(alpha = 0.45f),
        thickness = 0.5.dp,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun ThemeSegmentedRow(
    selectedThemeId: String,
    onSelectTheme: (String) -> Unit
) {
    val lightLabel = stringResource(R.string.theme_light)
    val darkLabel = stringResource(R.string.theme_dark)
    val systemLabel = stringResource(R.string.theme_system)
    val segments = remember(lightLabel, darkLabel, systemLabel) {
        listOf(
            AppThemeMode.LIGHT_GLASS.id to lightLabel,
            AppThemeMode.MIDNIGHT.id to darkLabel,
            AppThemeMode.SYSTEM.id to systemLabel
        )
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = null,
                tint = AppColors.TextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = stringResource(R.string.settings_app_theme),
                color = AppColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        val haptic = LocalHapticFeedback.current
        val density = LocalDensity.current
        val selectedIndex = segments.indexOfFirst { (themeId, _) ->
            selectedThemeId == themeId ||
                (themeId == AppThemeMode.MIDNIGHT.id &&
                    selectedThemeId != AppThemeMode.LIGHT_GLASS.id &&
                    selectedThemeId != AppThemeMode.SYSTEM.id)
        }.coerceAtLeast(0)

        val tabBounds = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }
        var isDraggingPill by remember { mutableStateOf(false) }
        var dragPillCenterX by remember { mutableStateOf(0f) }

        val activeBounds = tabBounds[selectedIndex] ?: (0f to 0f)
        val pillTargetX = if (isDraggingPill) {
            (dragPillCenterX - activeBounds.second / 2f)
                .coerceIn(0f, (tabBounds.values.maxOfOrNull { it.first + it.second } ?: 0f) - activeBounds.second)
        } else {
            activeBounds.first
        }
        val animatedPillX by animateFloatAsState(
            targetValue = pillTargetX,
            animationSpec = spring(dampingRatio = 0.68f, stiffness = 360f),
            label = "themePillX"
        )
        val animatedPillWidth by animateFloatAsState(
            targetValue = activeBounds.second,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
            label = "themePillWidth"
        )
        val velocityStretch = kotlin.math.abs(pillTargetX - animatedPillX)
        val animatedStretch by animateFloatAsState(
            targetValue = (velocityStretch / 220f).coerceIn(0f, 0.22f),
            animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
            label = "themePillStretch"
        )
        val pillScale by animateFloatAsState(
            targetValue = if (isDraggingPill) 1.04f else 1f,
            animationSpec = spring(dampingRatio = 0.65f, stiffness = 400f),
            label = "themePillScale"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (AppColors.IsLight) Color.Black.copy(alpha = 0.06f)
                    else Color.White.copy(alpha = 0.06f)
                )
                .border(
                    width = 1.dp,
                    color = if (AppColors.IsLight) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(14.dp)
                )
                .pointerInput(segments.size) {
                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            isDraggingPill = true
                            dragPillCenterX = startOffset.x
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            dragPillCenterX = change.position.x
                            val nearest = tabBounds.entries.minByOrNull { (_, bounds) ->
                                val center = bounds.first + bounds.second / 2f
                                kotlin.math.abs(center - dragPillCenterX)
                            }?.key
                            if (nearest != null && nearest != selectedIndex) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTheme(segments[nearest].first)
                            }
                        },
                        onDragEnd = { isDraggingPill = false },
                        onDragCancel = { isDraggingPill = false }
                    )
                }
                .padding(4.dp)
        ) {
            if (animatedPillWidth > 0f) {
                val displayX = if (isDraggingPill) pillTargetX else animatedPillX
                Box(
                    modifier = Modifier
                        .offset { IntOffset(displayX.roundToInt(), 0) }
                        .width(with(density) { animatedPillWidth.toDp() })
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = pillScale * (1f + animatedStretch)
                            scaleY = pillScale * (1f - animatedStretch * 0.5f)
                        }
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (AppColors.IsLight) 0.72f else 0.22f),
                                    AppColors.CardBg.copy(alpha = if (AppColors.IsLight) 0.55f else 0.42f)
                                )
                            ),
                            RoundedCornerShape(10.dp)
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (AppColors.IsLight) 0.90f else 0.45f),
                                    Color.White.copy(alpha = 0.10f)
                                )
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                segments.forEachIndexed { idx, (themeId, label) ->
                    val selected = idx == selectedIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .onPlaced { coords ->
                                tabBounds[idx] = coords.positionInParent().x to coords.size.width.toFloat()
                            }
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTheme(themeId)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (selected) AppColors.TextPrimary else AppColors.TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsIconBadge(
    icon: ImageVector,
    tint: Color,
    isHighlighted: Boolean = false,
    isDestructive: Boolean = false
) {
    val bgColor = when {
        isDestructive -> Color(0xFFFF5252).copy(alpha = 0.14f)
        isHighlighted -> AppColors.AccentGold.copy(alpha = 0.16f)
        AppColors.IsLight -> Color.Black.copy(alpha = 0.05f)
        else -> Color.White.copy(alpha = 0.07f)
    }
    val borderColor = when {
        isDestructive -> Color(0xFFFF5252).copy(alpha = 0.35f)
        isHighlighted -> AppColors.AccentGold.copy(alpha = 0.42f)
        AppColors.IsLight -> Color.Black.copy(alpha = 0.08f)
        else -> Color.White.copy(alpha = 0.14f)
    }
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(0.8.dp, borderColor, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun QualityPresetOptions(selected: String, onSelect: (String) -> Unit) {
    val options = listOf(
        Triple("high", stringResource(R.string.preset_high), Triple(stringResource(R.string.preset_high_sub), Icons.Rounded.HighQuality, Unit)),
        Triple("balanced", stringResource(R.string.preset_balanced), Triple(stringResource(R.string.preset_balanced_sub), Icons.Rounded.Speed, Unit)),
        Triple("battery_saver", stringResource(R.string.preset_saver), Triple(stringResource(R.string.preset_saver_sub), Icons.Rounded.BatterySaver, Unit))
    )
    options.forEachIndexed { index, (key, title, meta) ->
        val (subtitle, icon, _) = meta
        val isSelected = selected == key
        val fillColor by animateColorAsState(
            targetValue = if (isSelected) AppColors.AccentGold else Color.Transparent,
            animationSpec = tween(200),
            label = "presetFill"
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelect(key) }
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsIconBadge(
                icon = icon,
                tint = if (isSelected) AppColors.AccentGold else AppColors.TextSecondary,
                isHighlighted = isSelected
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = if (isSelected) AppColors.TextPrimary else AppColors.TextSecondary,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 15.sp
                )
                Text(
                    text = subtitle,
                    color = AppColors.TextMuted,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(fillColor)
                    .border(
                        width = 1.8.dp,
                        color = if (isSelected) AppColors.AccentGold else AppColors.InactiveColor,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = if (AppColors.IsLight) Color.White else Color.Black,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
        if (index < options.lastIndex) {
            SettingsDivider()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 13.dp)
            .alpha(if (enabled) 1f else 0.55f),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(
            icon = icon,
            tint = AppColors.TextSecondary
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = AppColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                color = AppColors.TextMuted,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        LiquidGlassSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isDestructive: Boolean = false,
    showChevron: Boolean = false,
    onClick: () -> Unit
) {
    val titleColor = if (isDestructive) Color(0xFFFF5252) else AppColors.TextPrimary
    val iconColor = if (isDestructive) Color(0xFFFF5252) else AppColors.TextSecondary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(
            icon = icon,
            tint = iconColor,
            isDestructive = isDestructive
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = titleColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                color = AppColors.TextMuted,
                fontSize = 12.sp
            )
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = AppColors.TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SettingsInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(
            icon = icon,
            tint = AppColors.TextSecondary
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            color = AppColors.TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = AppColors.TextMuted,
            fontSize = 13.sp
        )
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format(Locale.US, "%.2f GB", gb)
}

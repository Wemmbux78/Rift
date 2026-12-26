package com.dipesht16.riftwalls.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.provider.MediaStore
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import androidx.compose.ui.res.stringResource
import com.dipesht16.riftwalls.BuildConfig
import com.dipesht16.riftwalls.R
import com.dipesht16.riftwalls.data.model.AppSettings
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.data.service.FileManager
import com.dipesht16.riftwalls.ui.components.AuroraMeshBackground
import com.dipesht16.riftwalls.ui.components.LiquidGlassIconButton
import com.dipesht16.riftwalls.ui.components.LocalAppBackdrop
import com.dipesht16.riftwalls.ui.components.LocalLiquidGlassEnabled
import com.dipesht16.riftwalls.ui.components.LocalLiquidGlassOpticalLens
import com.dipesht16.riftwalls.ui.components.liquidGlass
import com.dipesht16.riftwalls.ui.theme.AppColors
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.launch
import java.io.File

private data class ClockHideGuide(
    val id: String,
    val brandLabel: String,
    val summary: String,
    val steps: List<String>,
    val adbCommand: String? = null
)

@Composable
private fun rememberClockHideGuides(): List<ClockHideGuide> {
    val pkg = BuildConfig.APPLICATION_ID
    val adbCmd = "adb shell pm grant $pkg android.permission.WRITE_SECURE_SETTINGS"
    return listOf(
        ClockHideGuide(
            id = "oplus",
            brandLabel = "Realme / OnePlus / Oppo",
            summary = stringResource(R.string.guide_oplus_summary),
            steps = listOf(
                stringResource(R.string.guide_oplus_1),
                stringResource(R.string.guide_oplus_2),
                stringResource(R.string.guide_oplus_3)
            ),
            adbCommand = adbCmd
        ),
        ClockHideGuide(
            id = "samsung",
            brandLabel = "Samsung (One UI)",
            summary = stringResource(R.string.guide_samsung_summary),
            steps = listOf(
                stringResource(R.string.guide_samsung_1),
                stringResource(R.string.guide_samsung_2),
                stringResource(R.string.guide_samsung_3)
            )
        ),
        ClockHideGuide(
            id = "xiaomi",
            brandLabel = "Xiaomi / Redmi / POCO",
            summary = stringResource(R.string.guide_xiaomi_summary),
            steps = listOf(
                stringResource(R.string.guide_xiaomi_1),
                stringResource(R.string.guide_xiaomi_2),
                stringResource(R.string.guide_xiaomi_3)
            )
        ),
        ClockHideGuide(
            id = "vivo",
            brandLabel = "Vivo / iQOO (Funtouch OS)",
            summary = stringResource(R.string.guide_vivo_summary),
            steps = listOf(
                stringResource(R.string.guide_vivo_1),
                stringResource(R.string.guide_vivo_2),
                stringResource(R.string.guide_vivo_3)
            )
        ),
        ClockHideGuide(
            id = "other",
            brandLabel = "Pixel / Motorola / Nothing / Other",
            summary = stringResource(R.string.guide_other_summary),
            steps = listOf(
                stringResource(R.string.guide_other_1),
                stringResource(R.string.guide_other_2),
                stringResource(R.string.guide_other_3)
            )
        )
    )
}

private fun detectBrandGuideId(): String {
    val maker = "${Build.MANUFACTURER} ${Build.BRAND}".lowercase()
    return when {
        maker.contains("realme") || maker.contains("oneplus") || maker.contains("oppo") -> "oplus"
        maker.contains("samsung") -> "samsung"
        maker.contains("xiaomi") || maker.contains("redmi") || maker.contains("poco") -> "xiaomi"
        maker.contains("vivo") || maker.contains("iqoo") -> "vivo"
        else -> "other"
    }
}

@Composable
fun SeparateHomeWallpaperRow(
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var homePath by remember { mutableStateOf(WallpaperConfig.getHomeBackgroundPath(context)) }
    val hasHomeImage = !homePath.isNullOrBlank() && File(homePath!!).exists()

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = if (result.resultCode == Activity.RESULT_OK) result.data?.data else null
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val metrics = context.resources.displayMetrics
                val saved = FileManager.saveImageFromUri(
                    context = context,
                    uri = uri,
                    maxWidth = metrics.widthPixels * 2,
                    maxHeight = metrics.heightPixels * 2
                )
                val optimized = FileManager.createCenterCroppedCanvas(
                    context = context,
                    sourcePath = saved,
                    targetScreenW = metrics.widthPixels,
                    targetScreenH = metrics.heightPixels
                )
                if (optimized != saved) {
                    FileManager.deleteImage(saved)
                }
                WallpaperConfig.setHomeBackgroundPath(context, optimized)
                homePath = optimized
                onMessage("Separate Home Screen wallpaper saved")
            } catch (_: Exception) {
                onMessage("Could not save Home Screen wallpaper")
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    run {
                        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI).apply {
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        try {
                            picker.launch(galleryIntent)
                        } catch (_: Exception) {
                            val fallback = Intent(Intent.ACTION_GET_CONTENT).apply {
                                type = "image/*"
                                addCategory(Intent.CATEGORY_OPENABLE)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            picker.launch(Intent.createChooser(fallback, "Select Image"))
                        }
                    }
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
        if (hasHomeImage) {
            Image(
                painter = rememberAsyncImagePainter(File(homePath!!)),
                contentDescription = "Separate Home wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = null,
                    tint = AppColors.AccentGold,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.settings_home_wp_title),
                color = AppColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = if (hasHomeImage) {
                    stringResource(R.string.settings_home_wp_set)
                } else {
                    stringResource(R.string.settings_home_wp_empty)
                },
                color = AppColors.TextSecondary,
                fontSize = 11.5.sp,
                lineHeight = 15.sp
            )
        }

        if (hasHomeImage) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Red.copy(alpha = 0.14f))
                    .clickable {
                        WallpaperConfig.setHomeBackgroundPath(context, null)
                        homePath = null
                        onMessage("Removed separate Home wallpaper")
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Remove Home wallpaper",
                    tint = Color(0xFFF87171),
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(AppColors.AccentGold.copy(alpha = 0.16f))
                .border(1.dp, AppColors.AccentGold.copy(alpha = 0.35f), RoundedCornerShape(50))
                .clickable {
                    run {
                        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI).apply {
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        try {
                            picker.launch(galleryIntent)
                        } catch (_: Exception) {
                            val fallback = Intent(Intent.ACTION_GET_CONTENT).apply {
                                type = "image/*"
                                addCategory(Intent.CATEGORY_OPENABLE)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            picker.launch(Intent.createChooser(fallback, "Select Image"))
                        }
                    }
                }
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = if (hasHomeImage) stringResource(R.string.action_change) else stringResource(R.string.action_choose),
                color = AppColors.AccentGold,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }

    Text(
        text = stringResource(R.string.settings_home_wp_how),
        color = AppColors.TextSecondary,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
    )
    }
}

@Composable
fun HideStockClockGuideScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val backdrop = rememberLayerBackdrop()
    val bgBackdrop = rememberLayerBackdrop()
    val scrollState = rememberScrollState()
    val settings = remember { AppSettings.load(context) }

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
                            .liquidGlass(backdrop = backdrop, shape = RoundedCornerShape(50), useOpticalLens = true)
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
            val topHeaderInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 74.dp
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(backdrop)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .layerBackdrop(bgBackdrop)
                    ) {
                        AuroraMeshBackground()
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(
                                top = topHeaderInset,
                                start = 16.dp,
                                end = 16.dp,
                                bottom = 36.dp
                            )
                    ) {
                        HideStockClockGuideSection(
                            onMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                    }
                }

                // Floating Liquid Glass back button + title header matching SettingsScreen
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
                        text = stringResource(R.string.settings_hide_clock_title),
                        color = AppColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun HideStockClockGuideSection(
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val adbCopiedMsg = stringResource(R.string.msg_adb_copied)
    val guides = rememberClockHideGuides()
    val myBrandId = remember { detectBrandGuideId() }
    var hasWriteSecureSettings by remember {
        mutableStateOf(
            context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasWriteSecureSettings =
                    context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
                        PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    // Put the user's detected device brand first and expanded by default
    val sortedGuides = remember(guides, myBrandId) {
        guides.sortedByDescending { it.id == myBrandId }
    }
    var expandedId by remember { mutableStateOf<String?>(myBrandId) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.settings_hide_clock_sub),
            color = AppColors.TextSecondary,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))

        sortedGuides.forEachIndexed { idx, guide ->
            val isMine = guide.id == myBrandId
            val isExpanded = expandedId == guide.id
            if (idx > 0) {
                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.08f),
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        expandedId = if (isExpanded) null else guide.id
                    }
                    .padding(horizontal = 6.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = guide.brandLabel,
                                color = if (isMine) AppColors.AccentGold else AppColors.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (isMine) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.badge_your_device),
                                    color = Color.Black,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(AppColors.AccentGold)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = guide.summary,
                            color = AppColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = AppColors.TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        guide.steps.forEachIndexed { stepIdx, stepText ->
                            Row {
                                Text(
                                    text = "${stepIdx + 1}.",
                                    color = AppColors.AccentGold,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(20.dp)
                                )
                                Text(
                                    text = stepText,
                                    color = AppColors.TextPrimary.copy(alpha = 0.9f),
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                        if (guide.adbCommand != null) {
                            if (hasWriteSecureSettings) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF1B5E20).copy(alpha = 0.35f))
                                        .border(1.dp, Color(0xFF66BB6A).copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.adb_permission_granted),
                                        color = Color(0xFFA5D6A7),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                                    .clickable {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText("ADB Command", guide.adbCommand))
                                        onMessage(adbCopiedMsg)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = guide.adbCommand,
                                    color = AppColors.AccentGold,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy ADB command",
                                    tint = AppColors.TextPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

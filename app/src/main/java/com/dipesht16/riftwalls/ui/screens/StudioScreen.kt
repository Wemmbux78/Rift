package com.dipesht16.riftwalls.ui.screens

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.roundToInt
import com.dipesht16.riftwalls.data.model.AppSettings
import androidx.compose.ui.res.stringResource
import com.dipesht16.riftwalls.R
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.data.model.WallpaperData
import com.dipesht16.riftwalls.data.model.WallpaperProject
import com.dipesht16.riftwalls.data.repository.ProjectRepository
import com.dipesht16.riftwalls.data.service.BatteryOptimizationHelper
import com.dipesht16.riftwalls.data.service.FileManager
import com.dipesht16.riftwalls.data.service.SegmentationService
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Layers
import com.dipesht16.riftwalls.service.ChargingEffectRenderer
import com.dipesht16.riftwalls.service.DepthWallpaperService
import com.dipesht16.riftwalls.ui.components.ApplyWallpaperBottomSheet
import com.dipesht16.riftwalls.ui.components.DateSettingsTabContent
import com.dipesht16.riftwalls.ui.components.DualLockClockTipEffect
import com.dipesht16.riftwalls.ui.components.WallpaperApplier
import com.dipesht16.riftwalls.ui.components.WallpaperApplyTarget
import com.dipesht16.riftwalls.ui.components.DateTabContent
import com.dipesht16.riftwalls.ui.components.DepthSliderRow
import com.dipesht16.riftwalls.ui.components.FontFamilyPickerSection
import com.dipesht16.riftwalls.ui.components.ImageColorPickerDialog
import com.dipesht16.riftwalls.ui.components.PickFromImageButton
import com.dipesht16.riftwalls.ui.components.LiquidGlassAlertDialog
import com.dipesht16.riftwalls.ui.components.LiquidGlassIconButton
import com.dipesht16.riftwalls.ui.components.LiquidGlassPillBar
import com.dipesht16.riftwalls.ui.components.LocalAppBackdrop
import com.dipesht16.riftwalls.ui.components.LocalLiquidGlassEnabled
import com.dipesht16.riftwalls.ui.components.LocalLiquidGlassOpticalLens
import com.dipesht16.riftwalls.ui.components.StudioSectionHeader
import com.dipesht16.riftwalls.ui.components.StickersTabContent
import com.dipesht16.riftwalls.ui.components.StudioColorPickerRow
import com.dipesht16.riftwalls.ui.components.StudioGradientControls
import com.dipesht16.riftwalls.ui.components.StudioToggleRow
import com.dipesht16.riftwalls.ui.components.UnlockControlsHint
import com.dipesht16.riftwalls.ui.components.WallpaperPreview
import com.dipesht16.riftwalls.ui.components.liquidGlass
import com.dipesht16.riftwalls.ui.components.renderProjectThumbnail
import com.dipesht16.riftwalls.ui.theme.AppColors
import com.dipesht16.riftwalls.ui.theme.FontCategory
import com.dipesht16.riftwalls.ui.theme.FontHelper
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import java.util.UUID
import kotlin.math.roundToInt

@Composable
fun StudioScreen(
    existingProject: WallpaperProject?,
    wallpaperData: WallpaperData,
    wallpaperConfig: WallpaperConfig,
    onDataChanged: (WallpaperData) -> Unit,
    onConfigChanged: (WallpaperConfig) -> Unit,
    onOpenPreview: () -> Unit,
    onOpenCrop: () -> Unit,
    onOpenMaskEditor: () -> Unit,
    onBack: () -> Unit,
    onProjectSaved: () -> Unit,
    onOpenClockHideGuide: () -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val repo = remember { ProjectRepository(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val appSettings = remember { AppSettings.load(context) }

    var isLoading by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var isDownloadingModel by remember { mutableStateOf(false) }
    var loadingText by remember { mutableStateOf("Loading image...") }
    var showNoSubjectDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var awaitingDualLockTip by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showBatteryOptDialog by remember { mutableStateOf(false) }
    var showApplySheet by remember { mutableStateOf(false) }
    var showUpdateSavedDialog by remember { mutableStateOf(false) }
    var savedProjectId by rememberSaveable { mutableStateOf(existingProject?.id) }
    var savedProjectRecord by remember { mutableStateOf(existingProject) }
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        SegmentationService.ensureModelDownloaded(context) { downloading ->
            isDownloadingModel = downloading
        }
    }
    LaunchedEffect(savedProjectId) {
        val id = savedProjectId ?: return@LaunchedEffect
        repo.getAllProjects().find { it.id == id }?.let { latest ->
            savedProjectRecord = latest
        }
    }
    var initialData by remember { mutableStateOf(wallpaperData) }
    var initialConfig by remember { mutableStateOf(wallpaperConfig) }
    val hasUnsavedChanges = savedProjectRecord?.let { saved ->
        wallpaperData.originalImagePath != saved.originalImagePath ||
            wallpaperData.foregroundImagePath != saved.foregroundImagePath ||
            WallpaperProject.encodeConfig(wallpaperConfig) != saved.configJson
    } ?: (wallpaperData != initialData || wallpaperConfig != initialConfig)
    val backdrop = rememberLayerBackdrop()
    val tabScrollState = rememberScrollState()
    val tabBounds = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }
    val density = LocalDensity.current

    var isDraggingPill by remember { mutableStateOf(false) }
    var dragPillCenterX by remember { mutableFloatStateOf(0f) }
    var tabViewportWidthPx by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(selectedTabIndex, tabBounds[selectedTabIndex]) {
        val bounds = tabBounds[selectedTabIndex] ?: return@LaunchedEffect
        if (!isDraggingPill) {
            val targetScroll = (bounds.first - 140f).roundToInt().coerceAtLeast(0)
            tabScrollState.animateScrollTo(targetScroll)
        }
    }

    val tabBasics = stringResource(R.string.tab_basics)
    val tabTypography = stringResource(R.string.tab_typography)
    val tabEffects = stringResource(R.string.tab_effects)
    val tabTransform = stringResource(R.string.tab_transform)
    val tabDate = stringResource(R.string.tab_date)
    val homeProgress = remember { androidx.compose.animation.core.Animatable(1f) }
    var homeRefresh by remember { mutableIntStateOf(0) }
    val tabDateStyle = stringResource(R.string.tab_date_style)
    val tabStickers = stringResource(R.string.tab_stickers)
    val tabs = remember(tabBasics, tabTypography, tabEffects, tabTransform, tabDate, tabDateStyle, tabStickers) {
        listOf(tabBasics, tabTypography, tabEffects, tabTransform, tabDate, tabDateStyle, tabStickers, "Home Clock")
    }

    val currentWallpaperData by androidx.compose.runtime.rememberUpdatedState(wallpaperData)
    val currentWallpaperConfig by androidx.compose.runtime.rememberUpdatedState(wallpaperConfig)

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isLoading = true
            loadingText = "Loading image..."
            try {
                val curData = currentWallpaperData
                val curCfg = currentWallpaperConfig
                val metrics = context.resources.displayMetrics
                val savedPath = FileManager.saveImageFromUri(
                    context = context,
                    uri = uri,
                    maxWidth = metrics.widthPixels * 2,
                    maxHeight = metrics.heightPixels * 2
                )
                val canvasPath = FileManager.createCenterCroppedCanvas(
                    context = context,
                    sourcePath = savedPath,
                    targetScreenW = metrics.widthPixels,
                    targetScreenH = metrics.heightPixels
                )
                val skipAutoCutout = curCfg.customCutoutEnabled
                val maskPath = if (skipAutoCutout) {
                    // Keep any already-imported custom PNG if swapping background; otherwise no cutout
                    curData.foregroundImagePath?.takeIf { File(it).exists() }
                } else {
                    loadingText = "Detecting subject..."
                    SegmentationService.segmentSubject(context, canvasPath)
                }

                // Clean up previous images only if not belonging to an existing saved project
                if (existingProject == null) {
                    if (curData.sourceImagePath != curData.originalImagePath) {
                        FileManager.deleteImage(curData.sourceImagePath)
                    }
                    FileManager.deleteImage(curData.originalImagePath)
                    if (!skipAutoCutout) {
                        FileManager.deleteImage(curData.foregroundImagePath)
                    }
                }

                onDataChanged(
                    curData.copy(
                        originalImagePath = canvasPath,
                        sourceImagePath = savedPath,
                        foregroundImagePath = maskPath
                    )
                )
                isLoading = false
                when {
                    skipAutoCutout && maskPath != null -> {
                        snackbarHostState.showSnackbar("Original photo updated — custom PNG kept on top!")
                    }
                    skipAutoCutout -> {
                        snackbarHostState.showSnackbar("Original photo loaded — add a Subject PNG for depth cutout")
                    }
                    maskPath != null -> {
                        snackbarHostState.showSnackbar("Subject isolated and loaded successfully!")
                    }
                    else -> {
                        showNoSubjectDialog = true
                    }
                }
            } catch (e: Exception) {
                isLoading = false
                snackbarHostState.showSnackbar("Could not load image: ${e.message}")
            }
        }
    }

    val subjectPngLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isLoading = true
            loadingText = "Importing Subject PNG..."
            try {
                val curData = currentWallpaperData
                val curCfg = currentWallpaperConfig
                val metrics = context.resources.displayMetrics
                val pngPath = FileManager.saveCustomSubjectPngFromUri(
                    context = context,
                    uri = uri,
                    targetScreenW = metrics.widthPixels,
                    targetScreenH = metrics.heightPixels
                )
                if (existingProject == null && curData.foregroundImagePath != null && curData.foregroundImagePath != pngPath) {
                    FileManager.deleteImage(curData.foregroundImagePath)
                }
                onDataChanged(curData.copy(foregroundImagePath = pngPath))
                if (!curCfg.customCutoutEnabled || !curCfg.depthEnabled) {
                    onConfigChanged(curCfg.copy(customCutoutEnabled = true, depthEnabled = true))
                }
                isLoading = false
                snackbarHostState.showSnackbar("Subject PNG applied — clock placed behind cutout!")
            } catch (e: Exception) {
                isLoading = false
                snackbarHostState.showSnackbar("Could not import PNG: ${e.message}")
            }
        }
    }

    fun runAutoCutoutNow() {
        val bgPath = wallpaperData.originalImagePath ?: return
        if (!File(bgPath).exists() || isLoading) return
        scope.launch {
            isLoading = true
            loadingText = "Detecting subject..."
            try {
                val curData = currentWallpaperData
                val maskPath = SegmentationService.segmentSubject(context, bgPath)
                if (existingProject == null && curData.foregroundImagePath != null && curData.foregroundImagePath != maskPath) {
                    FileManager.deleteImage(curData.foregroundImagePath)
                }
                onDataChanged(curData.copy(foregroundImagePath = maskPath))
                isLoading = false
                if (maskPath != null) {
                    if (!currentWallpaperConfig.depthEnabled) {
                        onConfigChanged(currentWallpaperConfig.copy(depthEnabled = true))
                    }
                    snackbarHostState.showSnackbar("Auto cutout complete!")
                } else {
                    showNoSubjectDialog = true
                }
            } catch (e: Exception) {
                isLoading = false
                snackbarHostState.showSnackbar("Auto cutout failed: ${e.message}")
            }
        }
    }

    fun clearSubjectCutout() {
        val curData = currentWallpaperData
        if (curData.foregroundImagePath == null || isLoading) return
        scope.launch {
            if (existingProject == null) {
                FileManager.deleteImage(curData.foregroundImagePath)
            }
            onDataChanged(curData.copy(foregroundImagePath = null))
            snackbarHostState.showSnackbar("Subject PNG removed")
        }
    }

    val hasImage = wallpaperData.originalImagePath != null && File(wallpaperData.originalImagePath).exists()
    val hasSubjectCutout = wallpaperData.foregroundImagePath != null && File(wallpaperData.foregroundImagePath).exists()
    var wakeReplayToken by remember { mutableIntStateOf(0) }
    var chargeReplayToken by remember { mutableIntStateOf(0) }
    var previewChargeTier by remember { mutableStateOf(ChargingEffectRenderer.TIER_DEFAULT) }
    var editingHomeFraming by rememberSaveable { mutableStateOf(false) }
    var previewTonePreset by remember { mutableStateOf("auto") }

    fun handleBack() {
        if (hasUnsavedChanges && !isLoading && !isSaving) {
            showDiscardDialog = true
        } else {
            onBack()
        }
    }

    BackHandler { handleBack() }

    fun persistProject(isUpdate: Boolean) {
        if (!hasImage || isLoading || isSaving) return
        scope.launch {
            isSaving = true
            try {
                val thumbPath = withContext(Dispatchers.Default) {
                    val bmp = renderProjectThumbnail(context, wallpaperData, wallpaperConfig)
                    bmp?.let {
                        val path = FileManager.saveThumbnail(context, it)
                        it.recycle()
                        path
                    }
                }
                val now = System.currentTimeMillis()
                val cal = Calendar.getInstance()
                val defaultName = "Wallpaper ${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.MONTH) + 1}"
                val prev = savedProjectRecord
                val project = WallpaperProject(
                    id = savedProjectId ?: prev?.id ?: UUID.randomUUID().toString(),
                    name = prev?.name ?: defaultName,
                    createdAtMillis = prev?.createdAtMillis ?: now,
                    modifiedAtMillis = now,
                    thumbnailPath = thumbPath ?: prev?.thumbnailPath,
                    isActive = prev?.isActive ?: false,
                    originalImagePath = wallpaperData.originalImagePath,
                    foregroundImagePath = wallpaperData.foregroundImagePath,
                    configJson = WallpaperProject.encodeConfig(wallpaperConfig),
                    originalConfigJson = prev?.originalConfigJson ?: existingProject?.originalConfigJson
                )
                repo.saveProject(project)
                savedProjectId = project.id
                savedProjectRecord = project
                initialData = wallpaperData
                initialConfig = wallpaperConfig
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                isSaving = false
                onProjectSaved()
                snackbarHostState.showSnackbar(
                    if (isUpdate) "\u2713  Project updated" else "\u2713  Project saved"
                )
            } catch (e: Exception) {
                isSaving = false
                snackbarHostState.showSnackbar("Save failed: ${e.message}")
            }
        }
    }

    fun unsaveProject() {
        val idToDelete = savedProjectId ?: return
        if (isLoading || isSaving) return
        scope.launch {
            isSaving = true
            try {
                repo.deleteProject(idToDelete, deleteFiles = false)
                savedProjectId = null
                savedProjectRecord = null
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                isSaving = false
                onProjectSaved()
                snackbarHostState.showSnackbar("Project unsaved")
            } catch (e: Exception) {
                isSaving = false
                snackbarHostState.showSnackbar("Unsave failed: ${e.message}")
            }
        }
    }

    fun onBookmarkClick() {
        if (!hasImage || isLoading || isSaving) return
        when {
            savedProjectId == null -> persistProject(isUpdate = false)
            hasUnsavedChanges -> showUpdateSavedDialog = true
            else -> unsaveProject()
        }
    }

    fun launchWallpaperPicker() {
        showApplySheet = true
    }

    fun applyWallpaper() {
        if (!hasImage || isLoading) return
        if (!BatteryOptimizationHelper.isIgnoringBatteryOptimizations(context)) {
            showBatteryOptDialog = true
        } else {
            launchWallpaperPicker()
        }
    }

    CompositionLocalProvider(
        LocalAppBackdrop provides backdrop,
        LocalLiquidGlassEnabled provides !appSettings.reduceDynamicBlur,
        LocalLiquidGlassOpticalLens provides appSettings.liquidGlassLens
    ) {
    Scaffold(
        containerColor = AppColors.PrimaryBg,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            ) { data ->
                val pillShape = RoundedCornerShape(50)
                Box(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .liquidGlass(backdrop = backdrop, shape = pillShape, useOpticalLens = true)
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
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Wallpaper-reactive ambient backdrop behind Studio for immersive Liquid Glass refraction
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
                    .background(AppColors.PrimaryBg)
            ) {
                val origPath = wallpaperData.originalImagePath
                if (origPath != null && File(origPath).exists()) {
                    val ambientRequest = remember(origPath) {
                        ImageRequest.Builder(context)
                            .data(File(origPath))
                            .size(256)
                            .crossfade(true)
                            .build()
                    }
                    Image(
                        painter = rememberAsyncImagePainter(ambientRequest),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .blur(64.dp)
                            .alpha(0.30f)
                    )
                    // Subtle top-to-bottom vignette so preview & controls keep high contrast
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.55f),
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Black.copy(alpha = 0.50f)
                                    )
                                )
                            )
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF283593).copy(alpha = 0.20f),
                                        Color.Transparent
                                    ),
                                    center = Offset(200f, 1100f),
                                    radius = 650f
                                )
                            )
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF6A1B9A).copy(alpha = 0.16f),
                                        Color.Transparent
                                    ),
                                    center = Offset(850f, 1500f),
                                    radius = 700f
                                )
                            )
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Clean, calm Top Bar with Liquid Glass Back button, centered title, & Save/Apply pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    LiquidGlassIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        backdrop = backdrop,
                        useOpticalLens = appSettings.liquidGlassLens,
                        onClick = { handleBack() },
                        modifier = Modifier.align(Alignment.CenterStart)
                    )

                    Text(
                        text = if (existingProject != null) {
                            stringResource(R.string.studio_edit_project)
                        } else {
                            stringResource(R.string.studio_title)
                        },
                        color = AppColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    LiquidGlassPillBar(
                        backdrop = backdrop,
                        useOpticalLens = appSettings.liquidGlassLens,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        IconButton(
                            enabled = !isLoading && !isSaving && hasImage,
                            onClick = { onBookmarkClick() },
                            modifier = Modifier.size(36.dp)
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    color = AppColors.AccentGold,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                val isSaved = savedProjectId != null
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = if (isSaved) "Saved Project" else "Save Project",
                                    tint = when {
                                        !hasImage -> Color.White.copy(alpha = 0.35f)
                                        isSaved -> AppColors.AccentGold
                                        else -> Color.White
                                    },
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                        IconButton(
                            enabled = !isLoading && hasImage,
                            onClick = { applyWallpaper() },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = "Apply Wallpaper",
                                tint = if (hasImage) AppColors.AccentGold else Color.White.copy(alpha = 0.35f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Section 1: Phone Preview Area (tappable to pick photo when empty, or preview when loaded)
                Box(
                    modifier = Modifier
                        .height(360.dp)
                        .align(Alignment.CenterHorizontally)
                        .clickable(enabled = !isLoading) {
                            if (!hasImage) {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            } else {
                                onOpenPreview()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val latestConfig by androidx.compose.runtime.rememberUpdatedState(wallpaperConfig)
                    val latestOnConfigChanged by androidx.compose.runtime.rememberUpdatedState(onConfigChanged)
                    val latestEditHome by androidx.compose.runtime.rememberUpdatedState(
                        editingHomeFraming && wallpaperConfig.separateHomeFraming
                    )
                    if (selectedTabIndex == 7) {
                        HomeMorphPreview(wallpaperData, wallpaperConfig, homeProgress.value, homeRefresh)
                    } else {
                    WallpaperPreview(
                        data = wallpaperData,
                        config = wallpaperConfig,
                        showFrame = true,
                        showGrid = appSettings.showGrid,
                        wakeReplayToken = wakeReplayToken,
                        chargeReplayToken = chargeReplayToken,
                        previewChargeTier = previewChargeTier,
                        previewHomeFraming = editingHomeFraming && wallpaperConfig.separateHomeFraming,
                        previewTonePreset = previewTonePreset,
                        modifier = if (hasImage && !isLoading) {
                            Modifier.pointerInput(wallpaperData.originalImagePath) {
                                awaitEachGesture {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        if (event.changes.size >= 2) {
                                            val zoom = event.calculateZoom()
                                            val pan = event.calculatePan()
                                            val cur = latestConfig
                                            val editHome = latestEditHome
                                            val curScale = if (editHome) cur.homePhotoScale else cur.photoScale
                                            val curOx = if (editHome) cur.homePhotoOffsetX else cur.photoOffsetX
                                            val curOy = if (editHome) cur.homePhotoOffsetY else cur.photoOffsetY
                                            val newScale = (curScale * zoom).coerceIn(1f, 3f)
                                            val maxOffset = ((newScale - 1f) * 0.9f).coerceAtLeast(0f)
                                            val w = size.width.toFloat().coerceAtLeast(1f)
                                            val h = size.height.toFloat().coerceAtLeast(1f)
                                            val newOx = (curOx + (pan.x / (w * 0.5f)))
                                                .coerceIn(-maxOffset, maxOffset)
                                            val newOy = (curOy + (pan.y / (h * 0.5f)))
                                                .coerceIn(-maxOffset, maxOffset)
                                            val finalOx = if (newScale <= 1.01f) 0f else newOx
                                            val finalOy = if (newScale <= 1.01f) 0f else newOy
                                            latestOnConfigChanged(
                                                if (editHome) {
                                                    cur.copy(
                                                        homePhotoScale = newScale,
                                                        homePhotoOffsetX = finalOx,
                                                        homePhotoOffsetY = finalOy
                                                    )
                                                } else {
                                                    cur.copy(
                                                        photoScale = newScale,
                                                        photoOffsetX = finalOx,
                                                        photoOffsetY = finalOy
                                                    )
                                                }
                                            )
                                            event.changes.forEach { it.consume() }
                                        }
                                        if (event.changes.none { it.pressed }) break
                                    }
                                }
                            }
                        } else Modifier
                    )
                    }

                    if (hasImage && !isLoading) {
                        // Direct canvas actions on the preview frame (Change Photo, Crop, Refine Mask, Fullscreen)
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                                .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                                .border(0.8.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.PhotoLibrary,
                                    contentDescription = "Change Image",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = onOpenCrop,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Crop,
                                    contentDescription = "Crop Image",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = onOpenMaskEditor,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Brush,
                                    contentDescription = "Refine Depth Object",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = onOpenPreview,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Fullscreen,
                                    contentDescription = "Fullscreen Preview",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    if (isLoading) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = AppColors.AccentGold)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(loadingText, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else if (isDownloadingModel) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 12.dp)
                                .liquidGlass(
                                    backdrop = backdrop,
                                    shape = RoundedCornerShape(50),
                                    useOpticalLens = appSettings.liquidGlassLens
                                )
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                color = AppColors.AccentGold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Installing image models...",
                                color = AppColors.TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val innerShape = RoundedCornerShape(22.dp)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Top Nested Rounded Box: Crystal-Clear Draggable Glass Tab Bar
                    val activeBounds = tabBounds[selectedTabIndex] ?: (0f to 0f)
                    val pillTargetX = if (isDraggingPill) {
                        (dragPillCenterX - activeBounds.second / 2f)
                            .coerceIn(0f, (tabBounds.values.maxOfOrNull { it.first + it.second } ?: 0f) - activeBounds.second)
                    } else {
                        activeBounds.first
                    }
                    val animatedPillX by animateFloatAsState(
                        targetValue = pillTargetX,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "pillX"
                    )
                    val animatedPillWidth by animateFloatAsState(
                        targetValue = activeBounds.second,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "pillWidth"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .liquidGlass(
                                backdrop = backdrop,
                                shape = innerShape,
                                useOpticalLens = appSettings.liquidGlassLens,
                                surfaceAlpha = 0.22f
                            )
                            .clip(innerShape)
                            .onPlaced { tabViewportWidthPx = it.size.width.toFloat() }
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        0f to Color.Transparent,
                                        0.04f to Color.Black,
                                        0.96f to Color.Black,
                                        1f to Color.Transparent
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(tabScrollState)
                                .pointerInput(tabs.size) {
                                    val edgeThresholdPx = with(density) { 28.dp.toPx() }
                                    val edgeScrollStepPx = with(density) { 10.dp.toPx() }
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
                                                abs(center - dragPillCenterX)
                                            }?.key
                                            if (nearest != null && nearest != selectedTabIndex) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedTabIndex = nearest
                                            }
                                            // Only scroll the tab bar when the dragged pill reaches the visible edges
                                            if (tabViewportWidthPx > 0f) {
                                                val visibleStart = tabScrollState.value.toFloat()
                                                val visibleEnd = visibleStart + tabViewportWidthPx
                                                if (dragPillCenterX > visibleEnd - edgeThresholdPx && tabScrollState.value < tabScrollState.maxValue) {
                                                    scope.launch {
                                                        tabScrollState.scrollTo(
                                                            (tabScrollState.value + edgeScrollStepPx.roundToInt())
                                                                .coerceAtMost(tabScrollState.maxValue)
                                                        )
                                                    }
                                                } else if (dragPillCenterX < visibleStart + edgeThresholdPx && tabScrollState.value > 0) {
                                                    scope.launch {
                                                        tabScrollState.scrollTo(
                                                            (tabScrollState.value - edgeScrollStepPx.roundToInt())
                                                                .coerceAtLeast(0)
                                                        )
                                                    }
                                                }
                                            }
                                        },
                                        onDragEnd = { isDraggingPill = false },
                                        onDragCancel = { isDraggingPill = false }
                                    )
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            // Sliding Liquid Glass Active Pill
                            if (animatedPillWidth > 0f) {
                                val displayX = if (isDraggingPill) pillTargetX else animatedPillX
                                Box(
                                    modifier = Modifier
                                        .offset { IntOffset(displayX.roundToInt(), 0) }
                                        .width(with(density) { animatedPillWidth.toDp() })
                                        .height(34.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.White.copy(alpha = 0.20f),
                                                    Color.White.copy(alpha = 0.08f)
                                                )
                                            ),
                                            RoundedCornerShape(15.dp)
                                        )
                                        .border(
                                            width = 0.8.dp,
                                            brush = Brush.verticalGradient(
                                                listOf(
                                                    Color.White.copy(alpha = 0.45f),
                                                    Color.White.copy(alpha = 0.14f)
                                                )
                                            ),
                                            shape = RoundedCornerShape(15.dp)
                                        )
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                tabs.forEachIndexed { index, title ->
                                    val selected = selectedTabIndex == index
                                    Box(
                                        modifier = Modifier
                                            .height(34.dp)
                                            .onPlaced { coords ->
                                                tabBounds[index] =
                                                    coords.positionInParent().x to coords.size.width.toFloat()
                                            }
                                            .clip(RoundedCornerShape(15.dp))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedTabIndex = index
                                            }
                                            .padding(horizontal = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = title,
                                            color = if (selected) AppColors.TextPrimary else AppColors.TextSecondary,
                                            fontSize = 13.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Reset action beside the Tab Bar
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .liquidGlass(
                                backdrop = backdrop,
                                shape = CircleShape,
                                useOpticalLens = appSettings.liquidGlassLens,
                                surfaceAlpha = 0.22f
                            )
                            .clip(CircleShape)
                            .clickable(enabled = !isLoading) {
                                if (!hasImage) {
                                    scope.launch { snackbarHostState.showSnackbar("No image is currently selected.") }
                                } else {
                                    showResetDialog = true
                                }
                            }
                    ) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = "Reset Settings",
                            tint = if (hasImage) AppColors.TextPrimary else AppColors.TextMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    }

                    // Bottom Liquid Glass Settings Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .liquidGlass(
                                backdrop = backdrop,
                                shape = innerShape,
                                useOpticalLens = appSettings.liquidGlassLens,
                                surfaceAlpha = 0.22f
                            )
                            .clip(innerShape)
                    ) {
                        when (selectedTabIndex) {
                            0 -> BasicsTabContent(
                                config = wallpaperConfig,
                                isEnabled = hasImage,
                                isLoading = isLoading,
                                hasSubjectCutout = hasSubjectCutout,
                                editingHomeFraming = editingHomeFraming,
                                onEditingHomeFramingChange = { editingHomeFraming = it },
                                onPickOriginalPhoto = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onPickSubjectPng = {
                                    subjectPngLauncher.launch(arrayOf("image/png", "image/webp", "image/*"))
                                },
                                onClearSubjectPng = { clearSubjectCutout() },
                                onRunAutoCutout = { runAutoCutoutNow() },
                                onConfigChanged = onConfigChanged
                            )
                            1 -> TypographyTabContent(wallpaperConfig, hasImage, wallpaperData.originalImagePath, onConfigChanged)
                            2 -> EffectsTabContent(
                                config = wallpaperConfig,
                                isEnabled = hasImage,
                                onConfigChanged = onConfigChanged,
                                onReplayWake = { wakeReplayToken++ },
                                onReplayCharge = { tier ->
                                    previewChargeTier = tier
                                    chargeReplayToken++
                                },
                                previewTonePreset = previewTonePreset,
                                onPreviewTonePresetChanged = { previewTonePreset = it }
                            )
                            3 -> TransformTabContent(wallpaperConfig, hasImage, onConfigChanged)
                            4 -> DateTabContent(wallpaperConfig, hasImage, onConfigChanged)
                            5 -> DateSettingsTabContent(wallpaperConfig, hasImage, onConfigChanged)
                            7 -> HomeClockTabContent(
                                config = wallpaperConfig,
                                isEnabled = hasImage,
                                onConfigChanged = onConfigChanged,
                                onShow = { p -> scope.launch { homeProgress.snapTo(p) } },
                                onPlay = {
                                    scope.launch {
                                        homeProgress.snapTo(0f)
                                        homeProgress.animateTo(
                                            1f,
                                            androidx.compose.animation.core.tween(
                                                wallpaperConfig.morphDurationMs,
                                                easing = androidx.compose.animation.core.LinearEasing
                                            )
                                        )
                                    }
                                },
                                onMessage = { msg ->
                                    homeRefresh++
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                },
                                lockImagePath = wallpaperData.originalImagePath
                            )
                            6 -> StickersTabContent(
                                config = wallpaperConfig,
                                isEnabled = hasImage,
                                onConfigChanged = onConfigChanged,
                                onShowMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showUpdateSavedDialog) {
        LiquidGlassAlertDialog(
            onDismissRequest = { showUpdateSavedDialog = false },
            title = { Text(stringResource(R.string.dialog_update_saved_title), color = AppColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    stringResource(R.string.dialog_update_saved_msg),
                    color = AppColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showUpdateSavedDialog = false
                        persistProject(isUpdate = true)
                    }
                ) {
                    Text(stringResource(R.string.action_update), color = AppColors.AccentGold, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUpdateSavedDialog = false }) {
                    Text(stringResource(R.string.action_cancel), color = AppColors.TextSecondary)
                }
            }
        )
    }

    if (showDiscardDialog) {
        LiquidGlassAlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(stringResource(R.string.dialog_discard_title), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    stringResource(R.string.dialog_discard_msg),
                    color = AppColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    }
                ) {
                    Text(stringResource(R.string.action_discard), color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(stringResource(R.string.action_keep_editing), color = AppColors.TextSecondary)
                }
            }
        )
    }

    if (showNoSubjectDialog) {
        LiquidGlassAlertDialog(
            onDismissRequest = { showNoSubjectDialog = false },
            title = { Text(stringResource(R.string.dialog_no_subject_title), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    stringResource(R.string.dialog_no_subject_msg),
                    color = AppColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showNoSubjectDialog = false
                        onOpenMaskEditor()
                    }
                ) {
                    Text("Refine Mask", color = AppColors.AccentGold, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoSubjectDialog = false }) {
                    Text("Later", color = AppColors.TextSecondary)
                }
            }
        )
    }

    if (showResetDialog) {
        val catalogOriginal = savedProjectRecord?.originalConfig ?: existingProject?.originalConfig
        val resetDoneMsg = stringResource(R.string.msg_reset_done)
        val resetCatalogDoneMsg = stringResource(R.string.msg_reset_catalog_done)
        LiquidGlassAlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.dialog_reset_title), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (existingProject != null && catalogOriginal != null) {
                        stringResource(R.string.dialog_reset_catalog_msg)
                    } else {
                        stringResource(R.string.dialog_reset_msg)
                    },
                    color = AppColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        scope.launch {
                            isLoading = true
                            loadingText = "Resetting..."
                            if (existingProject != null) {
                                if (catalogOriginal != null) {
                                    onConfigChanged(catalogOriginal)
                                    isLoading = false
                                    snackbarHostState.showSnackbar(resetCatalogDoneMsg)
                                } else {
                                    onConfigChanged(WallpaperConfig())
                                    isLoading = false
                                    snackbarHostState.showSnackbar(resetDoneMsg)
                                }
                            } else {
                                FileManager.deleteImage(wallpaperData.originalImagePath)
                                FileManager.deleteImage(wallpaperData.foregroundImagePath)
                                onDataChanged(wallpaperData.clear())
                                onConfigChanged(WallpaperConfig())
                                isLoading = false
                                snackbarHostState.showSnackbar(resetDoneMsg)
                            }
                        }
                    }
                ) {
                    Text(stringResource(R.string.action_reset), color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            }
        )
    }

    if (showBatteryOptDialog) {
        LiquidGlassAlertDialog(
            onDismissRequest = { showBatteryOptDialog = false },
            title = {
                Text(
                    "Allow Unrestricted Battery",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "To prevent your device from pausing the live wallpaper clock in the background, allow Shift to run without battery restrictions.",
                    color = AppColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showBatteryOptDialog = false
                        BatteryOptimizationHelper.requestIgnoreBatteryOptimizations(context)
                        launchWallpaperPicker()
                    }
                ) {
                    Text("Allow", color = AppColors.AccentGold, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showBatteryOptDialog = false
                        launchWallpaperPicker()
                    }
                ) {
                    Text("Later", color = AppColors.TextSecondary)
                }
            }
        )
    }
    if (showApplySheet) {
        ApplyWallpaperBottomSheet(
            onSelectTarget = { target ->
                showApplySheet = false
                scope.launch {
                    isLoading = true
                    loadingText = "Applying wallpaper..."
                    val activeId = savedProjectId
                    if (activeId != null) {
                        val prev = repo.getAllProjects().find { it.id == activeId } ?: savedProjectRecord
                        if (prev != null) {
                            val encodedConfig = WallpaperProject.encodeConfig(wallpaperConfig)
                            val needsUpdate =
                                wallpaperData.originalImagePath != prev.originalImagePath ||
                                    wallpaperData.foregroundImagePath != prev.foregroundImagePath ||
                                    encodedConfig != prev.configJson ||
                                    prev.thumbnailPath.isNullOrBlank() ||
                                    !File(prev.thumbnailPath).exists()
                            if (needsUpdate) {
                                val thumbPath = withContext(Dispatchers.Default) {
                                    val bmp = renderProjectThumbnail(context, wallpaperData, wallpaperConfig)
                                    bmp?.let {
                                        val path = FileManager.saveThumbnail(context, it)
                                        it.recycle()
                                        path
                                    }
                                }
                                val updatedProject = prev.copy(
                                    modifiedAtMillis = System.currentTimeMillis(),
                                    thumbnailPath = thumbPath ?: prev.thumbnailPath,
                                    isActive = true,
                                    originalImagePath = wallpaperData.originalImagePath,
                                    foregroundImagePath = wallpaperData.foregroundImagePath,
                                    configJson = encodedConfig
                                )
                                repo.saveProject(updatedProject)
                                savedProjectRecord = updatedProject
                                initialData = wallpaperData
                                initialConfig = wallpaperConfig
                            }
                        }
                    }
                    val result = WallpaperApplier.apply(
                        context = context,
                        data = wallpaperData,
                        config = wallpaperConfig,
                        target = target
                    )
                    result.onSuccess { msg ->
                        if (activeId != null) {
                            repo.setActive(activeId)
                            savedProjectRecord = savedProjectRecord?.copy(isActive = true)
                            onProjectSaved()
                        }
                        isLoading = false
                        if (msg != null) {
                            snackbarHostState.showSnackbar(msg)
                        } else if (target != WallpaperApplyTarget.LIVE_HOME_ONLY) {
                            awaitingDualLockTip = true
                        }
                    }.onFailure { err ->
                        isLoading = false
                        snackbarHostState.showSnackbar("Failed to apply: ${err.message}")
                    }
                }
            },
            onDismiss = { showApplySheet = false }
        )
    }

    DualLockClockTipEffect(
        awaitingTip = awaitingDualLockTip,
        onAwaitingConsumed = { awaitingDualLockTip = false },
        onOpenClockHideGuide = onOpenClockHideGuide
    )
    }
}

@Composable
private fun BasicsTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    isLoading: Boolean,
    hasSubjectCutout: Boolean,
    editingHomeFraming: Boolean,
    onEditingHomeFramingChange: (Boolean) -> Unit,
    onPickOriginalPhoto: () -> Unit,
    onPickSubjectPng: () -> Unit,
    onClearSubjectPng: () -> Unit,
    onRunAutoCutout: () -> Unit,
    onConfigChanged: (WallpaperConfig) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Lock Screen Layers",
            color = AppColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        StudioToggleRow(
            label = "Custom Subject PNG",
            subtitle = if (config.customCutoutEnabled) {
                "Auto cutout OFF · Use your own transparent PNG"
            } else {
                "Auto cutout ON · App isolates subject automatically"
            },
            checked = config.customCutoutEnabled,
            isEnabled = !isLoading,
            onCheckedChange = { enabled ->
                onConfigChanged(config.copy(customCutoutEnabled = enabled))
            }
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (config.customCutoutEnabled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = isEnabled)
                        .clickable(enabled = !isLoading) { onPickOriginalPhoto() }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isEnabled) Icons.Rounded.Check else Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        tint = if (isEnabled) AppColors.AccentGold else AppColors.TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isEnabled) "Original Photo" else "Pick Original",
                        color = if (isEnabled) AppColors.AccentGold else AppColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = hasSubjectCutout)
                        .clickable(enabled = !isLoading) { onPickSubjectPng() }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (hasSubjectCutout) Icons.Rounded.Check else Icons.Rounded.Layers,
                        contentDescription = null,
                        tint = if (hasSubjectCutout) AppColors.AccentGold else AppColors.TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (hasSubjectCutout) "Subject PNG" else "Add Subject PNG",
                        color = if (hasSubjectCutout) AppColors.AccentGold else AppColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
            if (hasSubjectCutout || isEnabled) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (hasSubjectCutout) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .liquidGlass(shape = RoundedCornerShape(12.dp), surfaceAlpha = 0.12f)
                                .clickable(enabled = !isLoading) { onClearSubjectPng() }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = Color(0xFFFF6B6B),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Remove PNG",
                                color = Color(0xFFFF6B6B),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    if (isEnabled) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .liquidGlass(shape = RoundedCornerShape(12.dp), surfaceAlpha = 0.12f)
                                .clickable(enabled = !isLoading) { onRunAutoCutout() }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = AppColors.TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Auto Cutout",
                                color = AppColors.TextSecondary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Export your transparent PNG at the same canvas size as the original photo for pixel-exact alignment. The clock automatically sits behind the PNG.",
                color = AppColors.TextMuted,
                fontSize = 11.sp
            )
        } else if (isEnabled && !hasSubjectCutout) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .liquidGlass(shape = RoundedCornerShape(14.dp), surfaceAlpha = 0.16f)
                    .clickable(enabled = !isLoading) { onRunAutoCutout() }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = AppColors.AccentGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Run Auto Cutout on Current Photo",
                    color = AppColors.AccentGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.studio_transform_presets),
            color = if (isEnabled) Color.White else Color.Gray,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val presets = listOf(
                Triple(stringResource(R.string.studio_preset_normal), 0f to 1.0f, 0f to 0f),
                Triple(stringResource(R.string.studio_preset_slanted), 0f to 1.0f, -0.22f to 0f),
                Triple(stringResource(R.string.studio_preset_tilt), -8f to 1.05f, 0.14f to -0.08f),
                Triple(stringResource(R.string.studio_preset_tall), 0f to 1.35f, 0f to 0f)
            )
            presets.forEach { (label, rotStretch, skews) ->
                val isSelected = kotlin.math.abs(config.rotation - rotStretch.first) < 0.5f &&
                    kotlin.math.abs(config.stretch - rotStretch.second) < 0.02f &&
                    kotlin.math.abs(config.horizontalSkew - skews.first) < 0.02f &&
                    kotlin.math.abs(config.verticalSkew - skews.second) < 0.02f &&
                    kotlin.math.abs(config.bottomSkewH) < 0.02f &&
                    kotlin.math.abs(config.leftSkew) < 0.02f
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .liquidGlass(shape = RoundedCornerShape(50), isSelected = isSelected)
                        .clickable(enabled = isEnabled) {
                            onConfigChanged(
                                config.copy(
                                    rotation = rotStretch.first,
                                    stretch = rotStretch.second,
                                    horizontalSkew = skews.first,
                                    verticalSkew = skews.second,
                                    bottomSkewH = 0f,
                                    leftSkew = 0f
                                )
                            )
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
        Spacer(modifier = Modifier.height(18.dp))
        DepthSliderRow(
            label = stringResource(R.string.studio_font_size),
            valueText = "${(config.fontSize * 100f).roundToInt()}%",
            value = config.fontSize,
            min = 0.1f,
            max = 2.0f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(fontSize = it)) },
            onReset = { onConfigChanged(config.copy(fontSize = 0.24f)) }
        )
        Spacer(modifier = Modifier.height(20.dp))
        DepthSliderRow(
            label = stringResource(R.string.studio_horiz_pos),
            valueText = "${(config.horizontalPos * 100f).roundToInt()}%",
            value = config.horizontalPos,
            min = 0f,
            max = 2.0f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(horizontalPos = it)) },
            onReset = { onConfigChanged(config.copy(horizontalPos = 0.48f)) }
        )
        Spacer(modifier = Modifier.height(20.dp))
        DepthSliderRow(
            label = stringResource(R.string.studio_vert_pos),
            valueText = "${(config.verticalPos * 100f).roundToInt()}%",
            value = config.verticalPos,
            min = 0f,
            max = 2.0f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(verticalPos = it)) },
            onReset = { onConfigChanged(config.copy(verticalPos = 0.24f)) }
        )
        Spacer(modifier = Modifier.height(20.dp))
        StudioToggleRow(
            label = stringResource(R.string.studio_24h_format),
            subtitle = if (config.is24HourFormat) stringResource(R.string.studio_showing_24h) else stringResource(R.string.studio_showing_12h),
            checked = config.is24HourFormat,
            isEnabled = isEnabled,
            onCheckedChange = { onConfigChanged(config.copy(is24HourFormat = it)) }
        )

        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = stringResource(R.string.studio_photo_framing),
            color = if (isEnabled) Color.White else Color.Gray,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.studio_photo_framing_hint),
            color = AppColors.TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
        )
        StudioToggleRow(
            label = "Separate Home Framing",
            subtitle = "Use a different zoom & pan on Home Screen after unlock",
            checked = config.separateHomeFraming,
            isEnabled = isEnabled,
            onCheckedChange = { enabled ->
                if (enabled) {
                    val isHomeDefault = config.homePhotoScale == 1.0f &&
                        config.homePhotoOffsetX == 0f &&
                        config.homePhotoOffsetY == 0f
                    onConfigChanged(
                        config.copy(
                            separateHomeFraming = true,
                            homePhotoScale = if (isHomeDefault) config.photoScale else config.homePhotoScale,
                            homePhotoOffsetX = if (isHomeDefault) config.photoOffsetX else config.homePhotoOffsetX,
                            homePhotoOffsetY = if (isHomeDefault) config.photoOffsetY else config.homePhotoOffsetY
                        )
                    )
                    onEditingHomeFramingChange(true)
                } else {
                    onConfigChanged(config.copy(separateHomeFraming = false))
                    onEditingHomeFramingChange(false)
                }
            }
        )
        if (config.separateHomeFraming) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    false to "Lock Framing",
                    true to "Home Framing"
                ).forEach { (isHomeTab, tabLabel) ->
                    val selected = editingHomeFraming == isHomeTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = selected)
                            .clickable(enabled = isEnabled) { onEditingHomeFramingChange(isHomeTab) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tabLabel,
                            color = if (selected) AppColors.AccentGold else AppColors.TextPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        } else {
            Spacer(modifier = Modifier.height(6.dp))
        }

        val editHome = config.separateHomeFraming && editingHomeFraming
        val activeScale = if (editHome) config.homePhotoScale else config.photoScale
        val activeOffX = if (editHome) config.homePhotoOffsetX else config.photoOffsetX
        val activeOffY = if (editHome) config.homePhotoOffsetY else config.photoOffsetY

        DepthSliderRow(
            label = stringResource(R.string.studio_photo_zoom),
            valueText = String.format("%.2fx", activeScale),
            value = activeScale,
            min = 1.0f,
            max = 3.0f,
            isEnabled = isEnabled,
            onValueChange = { scale ->
                val maxOffset = ((scale - 1f) * 0.9f).coerceAtLeast(0f)
                val clampedX = if (scale <= 1.01f) 0f else activeOffX.coerceIn(-maxOffset, maxOffset)
                val clampedY = if (scale <= 1.01f) 0f else activeOffY.coerceIn(-maxOffset, maxOffset)
                onConfigChanged(
                    if (editHome) {
                        config.copy(homePhotoScale = scale, homePhotoOffsetX = clampedX, homePhotoOffsetY = clampedY)
                    } else {
                        config.copy(photoScale = scale, photoOffsetX = clampedX, photoOffsetY = clampedY)
                    }
                )
            },
            onReset = {
                onConfigChanged(
                    if (editHome) {
                        config.copy(homePhotoScale = 1.0f, homePhotoOffsetX = 0f, homePhotoOffsetY = 0f)
                    } else {
                        config.copy(photoScale = 1.0f, photoOffsetX = 0f, photoOffsetY = 0f)
                    }
                )
            }
        )
        Spacer(modifier = Modifier.height(14.dp))
        DepthSliderRow(
            label = stringResource(R.string.studio_photo_pan_x),
            valueText = "${(activeOffX * 100f).roundToInt()}%",
            value = activeOffX,
            min = -2.0f,
            max = 2.0f,
            isEnabled = isEnabled && activeScale > 1.01f,
            onValueChange = { v ->
                onConfigChanged(if (editHome) config.copy(homePhotoOffsetX = v) else config.copy(photoOffsetX = v))
            },
            onReset = {
                onConfigChanged(if (editHome) config.copy(homePhotoOffsetX = 0f) else config.copy(photoOffsetX = 0f))
            }
        )
        Spacer(modifier = Modifier.height(14.dp))
        DepthSliderRow(
            label = stringResource(R.string.studio_photo_pan_y),
            valueText = "${(activeOffY * 100f).roundToInt()}%",
            value = activeOffY,
            min = -2.0f,
            max = 2.0f,
            isEnabled = isEnabled && activeScale > 1.01f,
            onValueChange = { v ->
                onConfigChanged(if (editHome) config.copy(homePhotoOffsetY = v) else config.copy(photoOffsetY = v))
            },
            onReset = {
                onConfigChanged(if (editHome) config.copy(homePhotoOffsetY = 0f) else config.copy(photoOffsetY = 0f))
            }
        )

        if (!isEnabled) UnlockControlsHint()
    }
}

@Composable
private fun TypographyTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    lockImagePath: String?,
    onConfigChanged: (WallpaperConfig) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var colorPickerTarget by remember { mutableStateOf<String?>(null) }
    val hasLockImage = lockImagePath != null && File(lockImagePath).exists()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        FontFamilyPickerSection(
            title = stringResource(R.string.studio_font_family),
            selectedFontId = config.fontFamily,
            previewText = "12 : 30",
            previewFontSizeSp = 22f,
            isEnabled = isEnabled,
            onReset = { onConfigChanged(config.copy(fontFamily = "Roboto")) },
            onFontSelected = { onConfigChanged(config.copy(fontFamily = it)) }
        )

        Spacer(modifier = Modifier.height(28.dp))
        val colorMode = when {
            config.clockGradientEnabled -> 2
            config.separateHourMinuteColor && !config.liquidGlassClockEnabled -> 1
            else -> 0
        }
        Text(
            text = stringResource(R.string.studio_color_mode),
            color = if (isEnabled) Color.White else Color.Gray,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val modes = listOf(
                Triple(0, stringResource(R.string.studio_color_solid), true),
                Triple(1, stringResource(R.string.studio_color_two_tone), !config.liquidGlassClockEnabled),
                Triple(2, stringResource(R.string.studio_color_gradient), true)
            )
            modes.forEach { (modeId, label, modeAvailable) ->
                val isSelected = colorMode == modeId
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .liquidGlass(shape = RoundedCornerShape(50), isSelected = isSelected)
                        .clickable(enabled = isEnabled && modeAvailable) {
                            when (modeId) {
                                0 -> onConfigChanged(
                                    config.copy(
                                        clockGradientEnabled = false,
                                        separateHourMinuteColor = false
                                    )
                                )
                                1 -> onConfigChanged(
                                    config.copy(
                                        separateHourMinuteColor = true,
                                        clockGradientEnabled = false,
                                        hourColor = if (config.hourColor == -1) config.fontColor else config.hourColor
                                    )
                                )
                                2 -> onConfigChanged(
                                    config.copy(
                                        clockGradientEnabled = true,
                                        separateHourMinuteColor = false,
                                        secondaryColor = config.secondaryColor ?: 0xFFFF00C8.toInt()
                                    )
                                )
                            }
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = when {
                            !isEnabled || !modeAvailable -> Color.Gray
                            isSelected -> AppColors.AccentGold
                            else -> AppColors.TextSecondary
                        },
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
        if (config.liquidGlassClockEnabled && isEnabled) {
            Text(
                text = stringResource(R.string.studio_glass_disable_hint),
                color = AppColors.TextMuted,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        when (colorMode) {
            0 -> {
                StudioColorPickerRow(
                    title = stringResource(R.string.studio_font_color),
                    selectedColor = config.fontColor,
                    defaultColor = -1,
                    isEnabled = isEnabled,
                    onColorSelected = {
                        onConfigChanged(config.copy(fontColor = it, clockGradientEnabled = false))
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                PickFromImageButton(
                    label = "Pick Color from Image",
                    isEnabled = isEnabled && hasLockImage,
                    onClick = { colorPickerTarget = "font" }
                )
            }
            1 -> {
                StudioColorPickerRow(
                    title = stringResource(R.string.studio_hour_color),
                    selectedColor = config.hourColor,
                    defaultColor = -1,
                    isEnabled = isEnabled,
                    onColorSelected = { onConfigChanged(config.copy(hourColor = it)) }
                )
                Spacer(modifier = Modifier.height(6.dp))
                PickFromImageButton(
                    label = "Pick Hour Color from Image",
                    isEnabled = isEnabled && hasLockImage,
                    onClick = { colorPickerTarget = "hour" }
                )
                Spacer(modifier = Modifier.height(10.dp))
                StudioColorPickerRow(
                    title = stringResource(R.string.studio_minute_color),
                    selectedColor = config.minuteColor,
                    defaultColor = -1,
                    isEnabled = isEnabled,
                    onColorSelected = { onConfigChanged(config.copy(minuteColor = it)) }
                )
                Spacer(modifier = Modifier.height(6.dp))
                PickFromImageButton(
                    label = "Pick Minute Color from Image",
                    isEnabled = isEnabled && hasLockImage,
                    onClick = { colorPickerTarget = "minute" }
                )
            }
            else -> {
                StudioGradientControls(
                    label = stringResource(R.string.gradient_clock_title),
                    subtitle = stringResource(R.string.gradient_clock_sub),
                    enabled = config.clockGradientEnabled,
                    isSectionEnabled = isEnabled,
                    startColor = config.fontColor,
                    endColor = config.secondaryColor ?: 0xFFFF00C8.toInt(),
                    angle = config.clockGradientAngle,
                    onToggle = { checked ->
                        onConfigChanged(
                            config.copy(
                                clockGradientEnabled = checked,
                                separateHourMinuteColor = false,
                                secondaryColor = if (checked) (config.secondaryColor ?: 0xFFFF00C8.toInt()) else config.secondaryColor
                            )
                        )
                    },
                    onStartColorChanged = { start ->
                        onConfigChanged(config.copy(fontColor = start))
                    },
                    onEndColorChanged = { end ->
                        onConfigChanged(config.copy(secondaryColor = end))
                    },
                    onSwapColors = {
                        val oldEnd = config.secondaryColor ?: 0xFFFF00C8.toInt()
                        onConfigChanged(config.copy(fontColor = oldEnd, secondaryColor = config.fontColor))
                    },
                    onAngleChanged = { angle ->
                        onConfigChanged(config.copy(clockGradientAngle = angle))
                    },
                    onPresetSelected = { start, end, angle ->
                        onConfigChanged(
                            config.copy(
                                clockGradientEnabled = true,
                                separateHourMinuteColor = false,
                                fontColor = start,
                                secondaryColor = end,
                                clockGradientAngle = angle
                            )
                        )
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PickFromImageButton(
                        label = "Pick Start",
                        isEnabled = isEnabled && hasLockImage,
                        onClick = { colorPickerTarget = "grad_start" },
                        modifier = Modifier.weight(1f)
                    )
                    PickFromImageButton(
                        label = "Pick End",
                        isEnabled = isEnabled && hasLockImage,
                        onClick = { colorPickerTarget = "grad_end" },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        StudioSectionHeader(
            title = stringResource(R.string.studio_clock_style),
            isEnabled = isEnabled,
            onReset = { onConfigChanged(config.copy(clockFormat = "HH:MM")) }
        )
        Spacer(modifier = Modifier.height(10.dp))
        val clockStyles = remember {
            listOf(
                "HHMM" to "1230",
                "HH:MM" to "12:30",
                "HH.MM" to "12.30",
                "HH/MM" to "12/30",
                "HH MM" to "12 30"
            )
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(clockStyles) { (formatKey, previewLabel) ->
                val isSelected = config.clockFormat == formatKey
                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .alpha(if (isEnabled) 1f else 0.5f)
                        .liquidGlass(shape = RoundedCornerShape(50), isSelected = isSelected)
                        .clickable(enabled = isEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onConfigChanged(config.copy(clockFormat = formatKey))
                        }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = previewLabel,
                        color = if (isSelected) AppColors.AccentGold else AppColors.TextPrimary.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        StudioSectionHeader(
            title = stringResource(R.string.studio_depth_style),
            isEnabled = isEnabled,
            onReset = { onConfigChanged(config.copy(depthMode = "Standard")) }
        )
        Spacer(modifier = Modifier.height(10.dp))
        val defaultLbl = stringResource(R.string.studio_depth_default)
        val hrsFwdLbl = stringResource(R.string.studio_depth_hours_fwd)
        val minFwdLbl = stringResource(R.string.studio_depth_minutes_fwd)
        val depthStyles = remember(defaultLbl, hrsFwdLbl, minFwdLbl) {
            listOf(
                "Standard" to defaultLbl,
                "Hours Forward" to hrsFwdLbl,
                "Minutes Forward" to minFwdLbl
            )
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(depthStyles) { (modeKey, label) ->
                val isSelected = config.depthMode == modeKey
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .alpha(if (isEnabled) 1f else 0.5f)
                        .liquidGlass(shape = RoundedCornerShape(50), isSelected = isSelected)
                        .clickable(enabled = isEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onConfigChanged(config.copy(depthMode = modeKey))
                        }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) AppColors.AccentGold else AppColors.TextPrimary.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        DepthSliderRow(
            label = stringResource(R.string.studio_letter_spacing),
            valueText = String.format("%.0f", config.letterSpacing),
            value = config.letterSpacing,
            min = -10f,
            max = 25f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(letterSpacing = it)) },
            onReset = { onConfigChanged(config.copy(letterSpacing = 0f)) }
        )

        if (config.clockFormat == "HH/MM") {
            Spacer(modifier = Modifier.height(18.dp))
            DepthSliderRow(
                label = "Line Spacing",
                valueText = String.format("%.2fx", config.clockLineSpacing),
                value = config.clockLineSpacing,
                min = 0.6f,
                max = 1.5f,
                isEnabled = isEnabled,
                onValueChange = { onConfigChanged(config.copy(clockLineSpacing = it)) },
                onReset = { onConfigChanged(config.copy(clockLineSpacing = 0.90f)) }
            )
        }

        if (!isEnabled) UnlockControlsHint()
    }

    val activeTarget = colorPickerTarget
    if (activeTarget != null && hasLockImage) {
        val initial = when (activeTarget) {
            "hour" -> config.hourColor
            "minute" -> config.minuteColor
            "grad_end" -> config.secondaryColor ?: 0xFFFF00C8.toInt()
            else -> config.fontColor
        }
        ImageColorPickerDialog(
            imagePath = lockImagePath,
            initialColor = initial,
            onDismiss = { colorPickerTarget = null },
            onColorPicked = { picked ->
                colorPickerTarget = null
                when (activeTarget) {
                    "font" -> onConfigChanged(config.copy(fontColor = picked, clockGradientEnabled = false))
                    "hour" -> onConfigChanged(config.copy(hourColor = picked))
                    "minute" -> onConfigChanged(config.copy(minuteColor = picked))
                    "grad_start" -> onConfigChanged(config.copy(fontColor = picked, clockGradientEnabled = true))
                    "grad_end" -> onConfigChanged(config.copy(secondaryColor = picked, clockGradientEnabled = true))
                }
            }
        )
    }
}

@Composable
private fun EffectsTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit,
    onReplayWake: () -> Unit,
    onReplayCharge: (String) -> Unit,
    previewTonePreset: String,
    onPreviewTonePresetChanged: (String) -> Unit
) {
    var edgeAutoEnabledByGlass by rememberSaveable { mutableStateOf(false) }
    var atmosphericAutoEnabledByGlass by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        StudioToggleRow(
            label = stringResource(R.string.studio_depth_effect),
            subtitle = stringResource(R.string.studio_depth_effect_sub),
            checked = config.depthEnabled,
            isEnabled = isEnabled,
            onCheckedChange = { enabled ->
                onConfigChanged(config.copy(depthEnabled = enabled))
            }
        )
        Spacer(modifier = Modifier.height(14.dp))
        StudioToggleRow(
            label = stringResource(R.string.studio_liquid_glass),
            subtitle = stringResource(R.string.studio_liquid_glass_sub),
            checked = config.liquidGlassClockEnabled,
            isEnabled = isEnabled,
            onCheckedChange = { enabled ->
                if (enabled) {
                    val autoEdge = !config.edgeStrokeEnabled
                    val autoAtmos = !config.atmosphericDepthEnabled
                    edgeAutoEnabledByGlass = autoEdge
                    atmosphericAutoEnabledByGlass = autoAtmos
                    onConfigChanged(
                        config.copy(
                            liquidGlassClockEnabled = true,
                            edgeStrokeEnabled = true,
                            atmosphericDepthEnabled = true,
                            atmosphericAmount = 0.25f,
                            atmosphericLuma = 1.2f
                        )
                    )
                } else {
                    val nextEdge = if (edgeAutoEnabledByGlass) false else config.edgeStrokeEnabled
                    val nextAtmos = if (atmosphericAutoEnabledByGlass) false else config.atmosphericDepthEnabled
                    edgeAutoEnabledByGlass = false
                    atmosphericAutoEnabledByGlass = false
                    onConfigChanged(
                        config.copy(
                            liquidGlassClockEnabled = false,
                            edgeStrokeEnabled = nextEdge,
                            atmosphericDepthEnabled = nextAtmos
                        )
                    )
                }
            }
        )
        Spacer(modifier = Modifier.height(14.dp))
        DepthSliderRow(
            label = stringResource(R.string.studio_text_opacity),
            valueText = "${(config.textOpacity * 100f).roundToInt()}%",
            value = config.textOpacity,
            min = 0f,
            max = 1f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(textOpacity = it)) },
            onReset = { onConfigChanged(config.copy(textOpacity = 1f)) }
        )
        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        Spacer(modifier = Modifier.height(14.dp))
        StudioToggleRow(
            label = stringResource(R.string.studio_shadow),
            subtitle = stringResource(R.string.studio_shadow_sub),
            checked = config.shadowEnabled,
            isEnabled = isEnabled,
            onCheckedChange = { onConfigChanged(config.copy(shadowEnabled = it)) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        StudioToggleRow(
            label = stringResource(R.string.studio_hollow_text),
            subtitle = if (config.liquidGlassClockEnabled) {
                stringResource(R.string.studio_glass_disable_hint)
            } else {
                stringResource(R.string.studio_hollow_text_sub)
            },
            checked = config.hollowClockEnabled,
            isEnabled = isEnabled && !config.liquidGlassClockEnabled,
            onCheckedChange = { onConfigChanged(config.copy(hollowClockEnabled = it)) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        StudioToggleRow(
            label = stringResource(R.string.studio_stroke),
            subtitle = stringResource(R.string.studio_stroke_sub),
            checked = config.strokeEnabled,
            isEnabled = isEnabled,
            onCheckedChange = { onConfigChanged(config.copy(strokeEnabled = it)) }
        )
        if (config.strokeEnabled || config.hollowClockEnabled) {
            Spacer(modifier = Modifier.height(10.dp))
            StudioColorPickerRow(
                title = stringResource(R.string.studio_stroke_color),
                selectedColor = config.strokeColor,
                defaultColor = -16777216,
                isEnabled = isEnabled,
                onColorSelected = { onConfigChanged(config.copy(strokeColor = it)) }
            )
            Spacer(modifier = Modifier.height(12.dp))
            DepthSliderRow(
                label = stringResource(R.string.studio_stroke_thickness),
                valueText = "${config.strokeWidth.roundToInt()} dp",
                value = config.strokeWidth,
                min = 1f,
                max = 20f,
                isEnabled = isEnabled,
                onValueChange = { onConfigChanged(config.copy(strokeWidth = it)) },
                onReset = { onConfigChanged(config.copy(strokeWidth = 6.0f)) }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = stringResource(R.string.studio_edge_stroke),
            color = if (isEnabled) Color.White else Color.Gray,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        StudioToggleRow(
            label = stringResource(R.string.studio_enable_edge),
            subtitle = stringResource(R.string.studio_enable_edge_sub),
            checked = config.edgeStrokeEnabled,
            isEnabled = isEnabled,
            onCheckedChange = {
                edgeAutoEnabledByGlass = false
                onConfigChanged(config.copy(edgeStrokeEnabled = it))
            }
        )
        if (config.edgeStrokeEnabled) {
            Spacer(modifier = Modifier.height(12.dp))
            DepthSliderRow(
                label = "Edge Width",
                valueText = String.format("%.1fpx", config.edgeWidth),
                value = config.edgeWidth,
                min = 0.5f,
                max = 20f,
                isEnabled = isEnabled,
                onValueChange = { onConfigChanged(config.copy(edgeWidth = it)) },
                onReset = { onConfigChanged(config.copy(edgeWidth = 8.0f)) }
            )
            Spacer(modifier = Modifier.height(14.dp))
            DepthSliderRow(
                label = "Glow Intensity",
                valueText = String.format("%.1f", config.edgeGlowIntensity),
                value = config.edgeGlowIntensity,
                min = 0f,
                max = 3f,
                isEnabled = isEnabled,
                onValueChange = { onConfigChanged(config.copy(edgeGlowIntensity = it)) },
                onReset = { onConfigChanged(config.copy(edgeGlowIntensity = 0.5f)) }
            )
            Spacer(modifier = Modifier.height(14.dp))
            DepthSliderRow(
                label = "Luma",
                valueText = String.format("%.1fx", config.edgeLuma),
                value = config.edgeLuma,
                min = 0.5f,
                max = 4f,
                isEnabled = isEnabled,
                onValueChange = { onConfigChanged(config.copy(edgeLuma = it)) },
                onReset = { onConfigChanged(config.copy(edgeLuma = 2.5f)) }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = stringResource(R.string.studio_atmos_depth),
            color = if (isEnabled) Color.White else Color.Gray,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        StudioToggleRow(
            label = stringResource(R.string.studio_enable_atmos),
            subtitle = stringResource(R.string.studio_enable_atmos_sub),
            checked = config.atmosphericDepthEnabled,
            isEnabled = isEnabled,
            onCheckedChange = {
                atmosphericAutoEnabledByGlass = false
                onConfigChanged(config.copy(atmosphericDepthEnabled = it))
            }
        )
        if (config.atmosphericDepthEnabled) {
            Spacer(modifier = Modifier.height(12.dp))
            DepthSliderRow(
                label = "Opacity",
                valueText = "${(config.atmosphericOpacity * 100f).roundToInt()}%",
                value = config.atmosphericOpacity,
                min = 0f,
                max = 1f,
                isEnabled = isEnabled,
                onValueChange = { onConfigChanged(config.copy(atmosphericOpacity = it)) },
                onReset = { onConfigChanged(config.copy(atmosphericOpacity = 1.0f)) }
            )
            Spacer(modifier = Modifier.height(14.dp))
            DepthSliderRow(
                label = "Amount",
                valueText = "${(config.atmosphericAmount * 100f).roundToInt()}%",
                value = config.atmosphericAmount,
                min = 0f,
                max = 1f,
                isEnabled = isEnabled,
                onValueChange = { onConfigChanged(config.copy(atmosphericAmount = it)) },
                onReset = { onConfigChanged(config.copy(atmosphericAmount = 1.0f)) }
            )
            Spacer(modifier = Modifier.height(14.dp))
            DepthSliderRow(
                label = "Luma",
                valueText = String.format("%.1fx", config.atmosphericLuma),
                value = config.atmosphericLuma,
                min = 0.5f,
                max = 4f,
                isEnabled = isEnabled,
                onValueChange = { onConfigChanged(config.copy(atmosphericLuma = it)) },
                onReset = { onConfigChanged(config.copy(atmosphericLuma = 1.2f)) }
            )
        }

        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = stringResource(R.string.studio_live_motion),
            color = if (isEnabled) Color.White else Color.Gray,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        val isAnimated = config.animatedGradientEnabled || config.glassShimmerEnabled ||
            (config.parallaxEnabled && config.gyroParallaxEnabled)
        val isSeconds = config.clockFormat.contains("SS")
        val (badgeLabel, badgeColor) = when {
            isAnimated -> stringResource(R.string.battery_badge_low_mod) to AppColors.AccentGold
            isSeconds -> stringResource(R.string.battery_badge_low_sec) to AppColors.AccentGold
            else -> stringResource(R.string.battery_badge_ultra_low) to Color(0xFF4ADE80)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(badgeColor.copy(alpha = 0.12f))
                .border(0.8.dp, badgeColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = badgeLabel,
                color = badgeColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        StudioToggleRow(
            label = stringResource(R.string.studio_anim_gradient),
            subtitle = stringResource(R.string.studio_anim_gradient_sub),
            checked = config.animatedGradientEnabled,
            isEnabled = isEnabled,
            onCheckedChange = { onConfigChanged(config.copy(animatedGradientEnabled = it)) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        StudioToggleRow(
            label = stringResource(R.string.studio_glass_shimmer),
            subtitle = stringResource(R.string.studio_glass_shimmer_sub),
            checked = config.glassShimmerEnabled,
            isEnabled = isEnabled && config.liquidGlassClockEnabled,
            onCheckedChange = { onConfigChanged(config.copy(glassShimmerEnabled = it)) }
        )
        if (config.animatedGradientEnabled || config.glassShimmerEnabled) {
            Spacer(modifier = Modifier.height(12.dp))
            DepthSliderRow(
                label = stringResource(R.string.studio_anim_speed),
                valueText = String.format("%.1fx", config.animationSpeed),
                value = config.animationSpeed,
                min = 0.3f,
                max = 2.5f,
                isEnabled = isEnabled,
                onValueChange = { onConfigChanged(config.copy(animationSpeed = it)) },
                onReset = { onConfigChanged(config.copy(animationSpeed = 1.0f)) }
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        StudioToggleRow(
            label = stringResource(R.string.studio_unlock_transition),
            subtitle = stringResource(R.string.studio_unlock_transition_sub),
            checked = config.unlockTransitionEnabled,
            isEnabled = isEnabled,
            onCheckedChange = { onConfigChanged(config.copy(unlockTransitionEnabled = it)) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Screen Wake-Up Animation",
                    color = if (isEnabled) AppColors.TextPrimary else AppColors.TextMuted,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Animate clock and background on lock screen wake",
                    color = AppColors.TextMuted,
                    fontSize = 11.5.sp
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .liquidGlass(shape = RoundedCornerShape(50), surfaceAlpha = 0.14f)
                    .clickable(enabled = isEnabled) { onReplayWake() }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Preview Wake",
                    tint = AppColors.AccentGold,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Preview",
                    color = AppColors.AccentGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Clock Wake-Up",
            color = AppColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                listOf(
                    "off" to "Off",
                    "stretch" to "Stretch",
                    "stretch_down" to "Stretch Down",
                    "curtain" to "Curtain Reveal",
                    "pop" to "Pop-In",
                    "elastic" to "Elastic Bounce",
                    "rise" to "Rise",
                    "drop" to "Drop Settle",
                    "zoom_focus" to "Zoom Focus",
                    "expand_x" to "Expand Wide",
                    "swing" to "3D Flip-In",
                    "tilt" to "Tilt",
                    "breathe" to "Breathe"
                )
            ) { (mode, label) ->
                val selected = config.wakeClockStyle == mode
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = selected)
                        .clickable(enabled = isEnabled) {
                            onConfigChanged(config.copy(wakeClockStyle = mode))
                            if (mode != "off") onReplayWake()
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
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
        if (config.wakeClockStyle != "off") {
            WakeDurationRow(
                label = "Clock Wake-Up Duration",
                selectedMs = config.wakeClockDurationMs,
                isEnabled = isEnabled,
                onSelect = {
                    onConfigChanged(config.copy(wakeClockDurationMs = it))
                    onReplayWake()
                }
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Background Wake-Up",
            color = AppColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(6.dp))
        val layerMotionOptions = remember {
            listOf(
                "off" to "Off",
                "zoom_out" to "Zoom Out",
                "zoom_in" to "Zoom In",
                "drift" to "Drift Left",
                "drift_right" to "Drift Right",
                "rise" to "Rise Up",
                "drop" to "Slide Down",
                "tilt_cw" to "Tilt CW",
                "tilt_ccw" to "Tilt CCW",
                "fade_in" to "Fade Reveal"
            )
        }
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(layerMotionOptions) { (mode, label) ->
                val selected = config.wakeWallpaperMotion == mode
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = selected)
                        .clickable(enabled = isEnabled) {
                            onConfigChanged(config.copy(wakeWallpaperMotion = mode))
                            if (mode != "off") onReplayWake()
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
        if (config.wakeWallpaperMotion != "off") {
            WakeDurationRow(
                label = "Background Wake-Up Duration",
                selectedMs = config.wakeWallpaperDurationMs,
                isEnabled = isEnabled,
                onSelect = {
                    onConfigChanged(config.copy(wakeWallpaperDurationMs = it))
                    onReplayWake()
                }
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Subject (PNG) Wake-Up",
            color = AppColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(6.dp))
        val subjectMotionOptions = remember(layerMotionOptions) {
            listOf("sync" to "Same as BG") + layerMotionOptions
        }
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(subjectMotionOptions) { (mode, label) ->
                val selected = config.wakeSubjectMotion == mode
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = selected)
                        .clickable(enabled = isEnabled) {
                            onConfigChanged(config.copy(wakeSubjectMotion = mode))
                            if (mode != "off") onReplayWake()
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
        if (config.wakeSubjectMotion != "off" && config.wakeSubjectMotion != "sync") {
            WakeDurationRow(
                label = "Subject Wake-Up Duration",
                selectedMs = config.wakeSubjectDurationMs,
                isEnabled = isEnabled,
                onSelect = {
                    onConfigChanged(config.copy(wakeSubjectDurationMs = it))
                    onReplayWake()
                }
            )
        }
        ChargingSection(config, isEnabled, onConfigChanged, onReplayCharge)
        Spacer(modifier = Modifier.height(8.dp))
        StudioToggleRow(
            label = stringResource(R.string.studio_parallax),
            subtitle = stringResource(R.string.studio_parallax_sub),
            checked = config.parallaxEnabled,
            isEnabled = isEnabled,
            onCheckedChange = { onConfigChanged(config.copy(parallaxEnabled = it)) }
        )
        if (config.parallaxEnabled) {
            Spacer(modifier = Modifier.height(8.dp))
            StudioToggleRow(
                label = stringResource(R.string.studio_gyro_parallax),
                subtitle = stringResource(R.string.studio_gyro_parallax_sub),
                checked = config.gyroParallaxEnabled,
                isEnabled = isEnabled,
                onCheckedChange = { onConfigChanged(config.copy(gyroParallaxEnabled = it)) }
            )
            Spacer(modifier = Modifier.height(12.dp))
            DepthSliderRow(
                label = stringResource(R.string.studio_parallax_strength),
                valueText = "${(config.parallaxStrength * 100).toInt()}%",
                value = config.parallaxStrength,
                min = 0.2f,
                max = 1.0f,
                isEnabled = isEnabled,
                onValueChange = { onConfigChanged(config.copy(parallaxStrength = it)) },
                onReset = { onConfigChanged(config.copy(parallaxStrength = 0.5f)) }
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        StudioToggleRow(
            label = "Time-of-Day Tone Shift",
            subtitle = "Subtle daylight crispness, golden warmth & night dimming",
            checked = config.timeOfDayToneEnabled,
            isEnabled = isEnabled,
            onCheckedChange = { enabled ->
                onConfigChanged(config.copy(timeOfDayToneEnabled = enabled))
                if (!enabled) onPreviewTonePresetChanged("auto")
            }
        )
        if (config.timeOfDayToneEnabled) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "auto" to "Auto",
                    "day" to "Day",
                    "golden" to "Golden",
                    "night" to "Night"
                ).forEach { (preset, label) ->
                    val selected = previewTonePreset == preset
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = selected)
                            .clickable(enabled = isEnabled) { onPreviewTonePresetChanged(preset) }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (selected) AppColors.AccentGold else AppColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        if (!isEnabled) UnlockControlsHint()
    }
}

@Composable
private fun TransformTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.studio_transform_presets),
            color = if (isEnabled) Color.White else Color.Gray,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val presets = listOf(
                Triple(stringResource(R.string.studio_preset_normal), 0f to 1.0f, 0f to 0f),
                Triple(stringResource(R.string.studio_preset_slanted), 0f to 1.0f, -0.22f to 0f),
                Triple(stringResource(R.string.studio_preset_tilt), -8f to 1.05f, 0.14f to -0.08f),
                Triple(stringResource(R.string.studio_preset_tall), 0f to 1.35f, 0f to 0f)
            )
            presets.forEach { (label, rotStretch, skews) ->
                val isSelected = kotlin.math.abs(config.rotation - rotStretch.first) < 0.5f &&
                    kotlin.math.abs(config.stretch - rotStretch.second) < 0.02f &&
                    kotlin.math.abs(config.horizontalSkew - skews.first) < 0.02f &&
                    kotlin.math.abs(config.verticalSkew - skews.second) < 0.02f &&
                    kotlin.math.abs(config.bottomSkewH) < 0.02f &&
                    kotlin.math.abs(config.leftSkew) < 0.02f
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .liquidGlass(shape = RoundedCornerShape(50), isSelected = isSelected)
                        .clickable(enabled = isEnabled) {
                            onConfigChanged(
                                config.copy(
                                    rotation = rotStretch.first,
                                    stretch = rotStretch.second,
                                    horizontalSkew = skews.first,
                                    verticalSkew = skews.second,
                                    bottomSkewH = 0f,
                                    leftSkew = 0f
                                )
                            )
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
        Spacer(modifier = Modifier.height(18.dp))
        DepthSliderRow(
            label = stringResource(R.string.label_rotation),
            valueText = "${config.rotation.roundToInt()}\u00B0",
            value = config.rotation,
            min = -180f,
            max = 180f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(rotation = it)) },
            onReset = { onConfigChanged(config.copy(rotation = 0f)) }
        )
        Spacer(modifier = Modifier.height(20.dp))
        DepthSliderRow(
            label = stringResource(R.string.studio_transform_stretch),
            valueText = String.format("%.2f", config.stretch),
            value = config.stretch,
            min = 0.5f,
            max = 2.0f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(stretch = it)) },
            onReset = { onConfigChanged(config.copy(stretch = 1f)) }
        )
        Spacer(modifier = Modifier.height(20.dp))
        DepthSliderRow(
            label = stringResource(R.string.studio_transform_h_skew),
            valueText = String.format("%.2f", config.horizontalSkew),
            value = config.horizontalSkew,
            min = -1.0f,
            max = 1.0f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(horizontalSkew = it)) },
            onReset = { onConfigChanged(config.copy(horizontalSkew = 0f)) }
        )
        Spacer(modifier = Modifier.height(20.dp))
        DepthSliderRow(
            label = stringResource(R.string.studio_transform_v_skew),
            valueText = String.format("%.2f", config.verticalSkew),
            value = config.verticalSkew,
            min = -1.0f,
            max = 1.0f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(verticalSkew = it)) },
            onReset = { onConfigChanged(config.copy(verticalSkew = 0f)) }
        )
        Spacer(modifier = Modifier.height(20.dp))
        DepthSliderRow(
            label = stringResource(R.string.studio_transform_bottom_skew),
            valueText = String.format("%.2f", config.bottomSkewH),
            value = config.bottomSkewH,
            min = -1.0f,
            max = 1.0f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(bottomSkewH = it)) },
            onReset = { onConfigChanged(config.copy(bottomSkewH = 0f)) }
        )
        Spacer(modifier = Modifier.height(20.dp))
        DepthSliderRow(
            label = stringResource(R.string.studio_transform_left_skew),
            valueText = String.format("%.2f", config.leftSkew),
            value = config.leftSkew,
            min = -1.0f,
            max = 1.0f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(leftSkew = it)) },
            onReset = { onConfigChanged(config.copy(leftSkew = 0f)) }
        )
        if (!isEnabled) UnlockControlsHint()
    }
}

@Composable
private fun WakeDurationRow(
    label: String,
    selectedMs: Int,
    isEnabled: Boolean,
    onSelect: (Int) -> Unit
) {
    Spacer(modifier = Modifier.height(8.dp))
    Text(text = label, color = AppColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    Spacer(modifier = Modifier.height(6.dp))
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(
            listOf(500 to "0.5s", 1000 to "1s", 1500 to "1.5s", 2000 to "2s", 3000 to "3s", 4000 to "4s", 5000 to "5s")
        ) { (ms, text) ->
            val selected = selectedMs == ms
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = selected)
                    .clickable(enabled = isEnabled) { onSelect(ms) }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    color = if (selected) AppColors.AccentGold else AppColors.TextPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun ChargingSection(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit,
    onPreview: (String) -> Unit
) {
    val chargingStyles = remember {
        listOf(
            "off" to "Off",
            "water_wave" to "Water Wave",
            "shockwave" to "Shockwave Ring",
            "prism_ripple" to "Prism Ripple",
            "aurora" to "Aurora Surge",
            "shimmer" to "Light Shimmer",
            "edge_glow" to "Edge Pulse",
            "radial_bloom" to "Energy Bloom",
            "plasma_beams" to "Plasma Beams",
            "spark_surge" to "Spark Surge"
        )
    }
    var selectedSpeedTier by rememberSaveable { mutableStateOf(ChargingEffectRenderer.TIER_NORMAL) }

    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = "Charging Animation",
        color = AppColors.TextPrimary,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold
    )
    Spacer(modifier = Modifier.height(8.dp))
    StudioToggleRow(
        label = "Speed-Based Charging Fades",
        subtitle = "Distinct fade & animation for Normal, Fast & Super Fast",
        checked = config.chargingSpeedModeEnabled,
        isEnabled = isEnabled,
        onCheckedChange = { enabled ->
            onConfigChanged(config.copy(chargingSpeedModeEnabled = enabled))
        }
    )
    Spacer(modifier = Modifier.height(10.dp))

    if (!config.chargingSpeedModeEnabled) {
        ChargingChips(
            chargingStyles,
            config.chargingStyle,
            isEnabled
        ) { style ->
            onConfigChanged(config.copy(chargingStyle = style))
            if (style != "off") onPreview(ChargingEffectRenderer.TIER_DEFAULT)
        }
    } else {
        // 3-tier selector: Normal (<12W), Fast (12-21W), Super Fast (22W+)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple(ChargingEffectRenderer.TIER_NORMAL, "Normal", "Soft Fade"),
                Triple(ChargingEffectRenderer.TIER_FAST, "Fast", "Crisp Surge"),
                Triple(ChargingEffectRenderer.TIER_SUPER_FAST, "Super Fast", "Hyper Flash")
            ).forEach { (tierKey, title, hint) ->
                val selected = selectedSpeedTier == tierKey
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = selected)
                        .clickable(enabled = isEnabled) { selectedSpeedTier = tierKey }
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        color = if (selected) AppColors.AccentGold else AppColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                    Text(
                        text = hint,
                        color = if (selected) AppColors.AccentGold.copy(alpha = 0.85f) else AppColors.TextMuted,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        val activeTierStyle = when (selectedSpeedTier) {
            ChargingEffectRenderer.TIER_FAST -> config.chargingStyleFast
            ChargingEffectRenderer.TIER_SUPER_FAST -> config.chargingStyleSuperFast
            else -> config.chargingStyleNormal
        }
        ChargingChips(
            chargingStyles,
            activeTierStyle,
            isEnabled
        ) { style ->
            val updated = when (selectedSpeedTier) {
                ChargingEffectRenderer.TIER_FAST -> config.copy(chargingStyleFast = style)
                ChargingEffectRenderer.TIER_SUPER_FAST -> config.copy(chargingStyleSuperFast = style)
                else -> config.copy(chargingStyleNormal = style)
            }
            onConfigChanged(updated)
            if (style != "off") onPreview(selectedSpeedTier)
        }
    }

    val anyActive = ChargingEffectRenderer.isAnyChargingEnabled(config)
    if (anyActive) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Charging Effect Layer",
            color = AppColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "both" to "Both",
                "bg_only" to "BG Only",
                "subject_only" to "Subject PNG"
            ).forEach { (layerKey, label) ->
                val selected = config.chargingLayer == layerKey
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = selected)
                        .clickable(enabled = isEnabled) {
                            onConfigChanged(config.copy(chargingLayer = layerKey))
                            val previewTier = if (config.chargingSpeedModeEnabled) selectedSpeedTier else ChargingEffectRenderer.TIER_DEFAULT
                            onPreview(previewTier)
                        }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selected) AppColors.AccentGold else AppColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        ChargingChips(
            listOf(1000 to "1s", 1500 to "1.5s", 2000 to "2s", 3000 to "3s", 4000 to "4s", 5000 to "5s"),
            config.chargingDurationMs,
            isEnabled
        ) { ms ->
            onConfigChanged(config.copy(chargingDurationMs = ms))
            val previewTier = if (config.chargingSpeedModeEnabled) selectedSpeedTier else ChargingEffectRenderer.TIER_DEFAULT
            onPreview(previewTier)
        }
        Spacer(modifier = Modifier.height(8.dp))
        if (!config.chargingSpeedModeEnabled) {
            ChargingChips(
                listOf(ChargingEffectRenderer.TIER_DEFAULT to "▶ Preview Charging"),
                "",
                isEnabled
            ) { onPreview(it) }
        } else {
            ChargingChips(
                listOf(
                    ChargingEffectRenderer.TIER_NORMAL to "▶ Normal",
                    ChargingEffectRenderer.TIER_FAST to "▶ Fast",
                    ChargingEffectRenderer.TIER_SUPER_FAST to "▶ Super Fast"
                ),
                "",
                isEnabled
            ) { tier ->
                selectedSpeedTier = tier
                onPreview(tier)
            }
        }
    }
}

@Composable
private fun <T> ChargingChips(
    options: List<Pair<T, String>>,
    selected: T,
    isEnabled: Boolean,
    onPick: (T) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(options) { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = isSelected)
                    .clickable(enabled = isEnabled) { onPick(value) }
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text(
                    text = label,
                    color = if (isSelected) AppColors.AccentGold else AppColors.TextPrimary,
                    fontSize = 12.5.sp
                )
            }
        }
    }
}

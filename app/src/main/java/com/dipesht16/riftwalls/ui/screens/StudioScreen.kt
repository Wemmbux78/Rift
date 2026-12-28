package com.dipesht16.riftwalls.ui.screens

import android.app.Activity
import android.app.WallpaperManager
import android.provider.MediaStore
import android.content.ComponentName
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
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
import com.dipesht16.riftwalls.ui.components.CustomTextTabContent
import com.dipesht16.riftwalls.ui.components.DateTabContent
import com.dipesht16.riftwalls.ui.components.DepthSliderPairRow
import com.dipesht16.riftwalls.ui.components.DepthSliderRow
import com.dipesht16.riftwalls.ui.components.FontFamilyPickerSection
import com.dipesht16.riftwalls.ui.components.LiquidGlassAlertDialog
import com.dipesht16.riftwalls.ui.components.LiquidGlassIconButton
import com.dipesht16.riftwalls.ui.components.LiquidGlassPillBar
import com.dipesht16.riftwalls.ui.components.LocalAppBackdrop
import com.dipesht16.riftwalls.ui.components.LocalLiquidGlassEnabled
import com.dipesht16.riftwalls.ui.components.LocalLiquidGlassOpticalLens
import com.dipesht16.riftwalls.ui.components.LocalStudioWallpaperPath
import com.dipesht16.riftwalls.ui.components.StudioSectionHeader
import com.dipesht16.riftwalls.ui.components.StickersTabContent
import com.dipesht16.riftwalls.ui.components.StudioColorPickerRow
import com.dipesht16.riftwalls.ui.components.StudioDropdownSelector
import com.dipesht16.riftwalls.ui.components.StudioExpandableSection
import com.dipesht16.riftwalls.ui.components.StudioGradientControls
import com.dipesht16.riftwalls.ui.components.StudioSegmentedCapsule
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

    var tabViewportWidthPx by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(selectedTabIndex, tabBounds[selectedTabIndex], tabViewportWidthPx) {
        val bounds = tabBounds[selectedTabIndex] ?: return@LaunchedEffect
        val targetScroll = if (tabViewportWidthPx > 0f) {
            (bounds.first + bounds.second * 0.5f - tabViewportWidthPx * 0.5f)
                .roundToInt()
                .coerceIn(0, tabScrollState.maxValue)
        } else {
            (bounds.first - 140f).roundToInt().coerceAtLeast(0)
        }
        tabScrollState.animateScrollTo(targetScroll)
    }

    val tabStickers = stringResource(R.string.tab_stickers)
    val tabs = remember(tabStickers) {
        listOf("Layout", "Clock", "Depth & Motion", "Date", tabStickers, "Home Clock")
    }
    val homeProgress = remember { androidx.compose.animation.core.Animatable(1f) }
    var homeRefresh by remember { mutableIntStateOf(0) }

    val currentWallpaperData by androidx.compose.runtime.rememberUpdatedState(wallpaperData)
    val currentWallpaperConfig by androidx.compose.runtime.rememberUpdatedState(wallpaperConfig)

    fun launchGalleryImagePicker(launcher: androidx.activity.result.ActivityResultLauncher<Intent>) {
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            launcher.launch(galleryIntent)
        } catch (_: Exception) {
            val fallback = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "image/*"
                addCategory(Intent.CATEGORY_OPENABLE)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            launcher.launch(Intent.createChooser(fallback, "Select Image"))
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = if (result.resultCode == Activity.RESULT_OK) result.data?.data else null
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
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = if (result.resultCode == Activity.RESULT_OK) result.data?.data else null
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

    val hasImage = remember(wallpaperData.originalImagePath) {
        wallpaperData.originalImagePath != null && File(wallpaperData.originalImagePath).exists()
    }
    val hasSubjectCutout = remember(wallpaperData.foregroundImagePath) {
        wallpaperData.foregroundImagePath != null && File(wallpaperData.foregroundImagePath).exists()
    }
    var wakeReplayToken by remember { mutableIntStateOf(0) }
    var chargeReplayToken by remember { mutableIntStateOf(0) }
    var customTextReplayToken by remember { mutableIntStateOf(0) }
    var previewChargeTier by remember { mutableStateOf(ChargingEffectRenderer.TIER_DEFAULT) }
    var editingHomeFraming by rememberSaveable { mutableStateOf(false) }
    var previewTonePreset by remember { mutableStateOf("auto") }
    LaunchedEffect(selectedTabIndex) {
        if (selectedTabIndex == 5) {
            wakeReplayToken = 0
            chargeReplayToken = 0
            customTextReplayToken = 0
        }
    }

    fun handleBack() {
        if (savedProjectId != null && hasUnsavedChanges && !isLoading && !isSaving) {
            val prev = savedProjectRecord
            if (prev != null) {
                val updated = prev.copy(
                    modifiedAtMillis = System.currentTimeMillis(),
                    originalImagePath = wallpaperData.originalImagePath,
                    foregroundImagePath = wallpaperData.foregroundImagePath,
                    configJson = WallpaperProject.encodeConfig(wallpaperConfig)
                )
                scope.launch {
                    try {
                        repo.saveProject(updated)
                        onProjectSaved()
                    } catch (_: Exception) {
                    }
                    onBack()
                }
                return
            }
        }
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

    LaunchedEffect(savedProjectId, wallpaperData, wallpaperConfig, hasUnsavedChanges, isLoading, isSaving) {
        val prev = savedProjectRecord
        if (savedProjectId != null && prev != null && hasUnsavedChanges && hasImage && !isLoading && !isSaving) {
            kotlinx.coroutines.delay(1200L)
            try {
                val updated = prev.copy(
                    modifiedAtMillis = System.currentTimeMillis(),
                    originalImagePath = wallpaperData.originalImagePath,
                    foregroundImagePath = wallpaperData.foregroundImagePath,
                    configJson = WallpaperProject.encodeConfig(wallpaperConfig)
                )
                repo.saveProject(updated)
                savedProjectRecord = updated
                initialData = wallpaperData
                initialConfig = wallpaperConfig
                onProjectSaved()
            } catch (_: Exception) {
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
        LocalLiquidGlassOpticalLens provides appSettings.liquidGlassLens,
        LocalStudioWallpaperPath provides wallpaperData.originalImagePath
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
                        .liquidGlass(backdrop = backdrop, shape = pillShape, useOpticalLens = appSettings.liquidGlassLens)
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
                if (hasImage && origPath != null) {
                    val ambientRequest = remember(origPath) {
                        ImageRequest.Builder(context)
                            .data(File(origPath))
                            .size(128)
                            .crossfade(false)
                            .build()
                    }
                    Image(
                        painter = rememberAsyncImagePainter(ambientRequest),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .blur(28.dp)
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
                                launchGalleryImagePicker(photoPickerLauncher)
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
                    if (selectedTabIndex == 5) {
                        HomeMorphPreview(wallpaperData, wallpaperConfig, homeProgress.value, homeRefresh)
                    } else WallpaperPreview(
                        data = wallpaperData,
                        config = wallpaperConfig,
                        showFrame = true,
                        showGrid = appSettings.showGrid,
                        wakeReplayToken = wakeReplayToken,
                        chargeReplayToken = chargeReplayToken,
                        customTextReplayToken = customTextReplayToken,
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
                                    launchGalleryImagePicker(photoPickerLauncher)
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
                    // Top Nested Rounded Box: Silky Native Swipeable Liquid Glass Tab Bar
                    val activeBounds = tabBounds[selectedTabIndex] ?: (0f to 0f)
                    val animatedPillX by animateFloatAsState(
                        targetValue = activeBounds.first,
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
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            // Sliding Liquid Glass Active Pill
                            if (animatedPillWidth > 0f) {
                                Box(
                                    modifier = Modifier
                                        .offset { IntOffset(animatedPillX.roundToInt(), 0) }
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
                                surfaceAlpha = 0.22f,
                                blurRadiusDp = 12f
                            )
                            .clip(innerShape)
                    ) {
                        // Inner scrolling controls use lightweight glass sheen to stay locked at 120Hz
                        CompositionLocalProvider(LocalAppBackdrop provides null) {
                            when (selectedTabIndex) {
                                0 -> BasicsTabContent(
                                    config = wallpaperConfig,
                                    isEnabled = hasImage,
                                    isLoading = isLoading,
                                    hasSubjectCutout = hasSubjectCutout,
                                    editingHomeFraming = editingHomeFraming,
                                    onEditingHomeFramingChange = { editingHomeFraming = it },
                                    onPickOriginalPhoto = {
                                        launchGalleryImagePicker(photoPickerLauncher)
                                    },
                                    onPickSubjectPng = {
                                        launchGalleryImagePicker(subjectPngLauncher)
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
                                3 -> DateAndStyleTabContent(
                                    config = wallpaperConfig,
                                    isEnabled = hasImage,
                                    onConfigChanged = onConfigChanged,
                                    onReplayCustomText = { customTextReplayToken++ }
                                )
                                4 -> StickersTabContent(
                                    config = wallpaperConfig,
                                    isEnabled = hasImage,
                                    onConfigChanged = onConfigChanged,
                                    onShowMessage = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )
                                5 -> HomeClockTabContent(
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
                            }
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
        Spacer(modifier = Modifier.height(12.dp))
        DepthSliderPairRow(
            leftLabel = "Pos X",
            leftValueText = "${(config.horizontalPos * 100f).roundToInt()}%",
            leftValue = config.horizontalPos,
            leftMin = 0f,
            leftMax = 2.0f,
            leftEnabled = isEnabled,
            onLeftChange = { onConfigChanged(config.copy(horizontalPos = it)) },
            onLeftReset = { onConfigChanged(config.copy(horizontalPos = 0.48f)) },
            rightLabel = "Pos Y",
            rightValueText = "${(config.verticalPos * 100f).roundToInt()}%",
            rightValue = config.verticalPos,
            rightMin = 0f,
            rightMax = 2.0f,
            rightEnabled = isEnabled,
            onRightChange = { onConfigChanged(config.copy(verticalPos = it)) },
            onRightReset = { onConfigChanged(config.copy(verticalPos = 0.24f)) }
        )
        Spacer(modifier = Modifier.height(14.dp))
        StudioToggleRow(
            label = stringResource(R.string.studio_24h_format),
            subtitle = if (config.is24HourFormat) stringResource(R.string.studio_showing_24h) else stringResource(R.string.studio_showing_12h),
            checked = config.is24HourFormat,
            isEnabled = isEnabled,
            onCheckedChange = { onConfigChanged(config.copy(is24HourFormat = it)) }
        )

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        Spacer(modifier = Modifier.height(16.dp))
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
        Spacer(modifier = Modifier.height(10.dp))
        DepthSliderPairRow(
            leftLabel = "Pan X",
            leftValueText = "${(activeOffX * 100f).roundToInt()}%",
            leftValue = activeOffX,
            leftMin = -2.0f,
            leftMax = 2.0f,
            leftEnabled = isEnabled && activeScale > 1.01f,
            onLeftChange = { v ->
                onConfigChanged(if (editHome) config.copy(homePhotoOffsetX = v) else config.copy(photoOffsetX = v))
            },
            onLeftReset = {
                onConfigChanged(if (editHome) config.copy(homePhotoOffsetX = 0f) else config.copy(photoOffsetX = 0f))
            },
            rightLabel = "Pan Y",
            rightValueText = "${(activeOffY * 100f).roundToInt()}%",
            rightValue = activeOffY,
            rightMin = -2.0f,
            rightMax = 2.0f,
            rightEnabled = isEnabled && activeScale > 1.01f,
            onRightChange = { v ->
                onConfigChanged(if (editHome) config.copy(homePhotoOffsetY = v) else config.copy(photoOffsetY = v))
            },
            onRightReset = {
                onConfigChanged(if (editHome) config.copy(homePhotoOffsetY = 0f) else config.copy(photoOffsetY = 0f))
            }
        )

        Spacer(modifier = Modifier.height(18.dp))
        StudioExpandableSection(
            title = "Lock Screen Layers",
            subtitle = if (config.customCutoutEnabled) "Custom transparent Subject PNG active" else "Auto cutout ON · Tap to import your own PNG cutout",
            badgeText = if (config.customCutoutEnabled) "Custom PNG" else "Auto",
            isActive = config.customCutoutEnabled,
            initiallyExpanded = config.customCutoutEnabled
        ) {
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
        }

        Spacer(modifier = Modifier.height(14.dp))
        val hasPerspective = kotlin.math.abs(config.rotation) > 0.5f ||
            kotlin.math.abs(config.stretch - 1f) > 0.02f ||
            kotlin.math.abs(config.horizontalSkew) > 0.02f ||
            kotlin.math.abs(config.verticalSkew) > 0.02f ||
            kotlin.math.abs(config.bottomSkewH) > 0.02f ||
            kotlin.math.abs(config.leftSkew) > 0.02f
        StudioExpandableSection(
            title = "3D Perspective & Dual Framing",
            subtitle = "Tilt the clock in 3D space or customize separate Lock/Home framing",
            badgeText = if (hasPerspective || config.separateHomeFraming) "Active" else "Off",
            isActive = hasPerspective || config.separateHomeFraming,
            initiallyExpanded = false
        ) {
            Spacer(modifier = Modifier.height(6.dp))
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
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.studio_transform_presets),
                color = if (isEnabled) AppColors.TextPrimary else AppColors.TextMuted,
                fontSize = 13.sp,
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
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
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
            Spacer(modifier = Modifier.height(16.dp))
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
            Spacer(modifier = Modifier.height(10.dp))
            DepthSliderPairRow(
                leftLabel = "H Skew",
                leftValueText = String.format("%.2f", config.horizontalSkew),
                leftValue = config.horizontalSkew,
                leftMin = -1.0f,
                leftMax = 1.0f,
                leftEnabled = isEnabled,
                onLeftChange = { onConfigChanged(config.copy(horizontalSkew = it)) },
                onLeftReset = { onConfigChanged(config.copy(horizontalSkew = 0f)) },
                rightLabel = "V Skew",
                rightValueText = String.format("%.2f", config.verticalSkew),
                rightValue = config.verticalSkew,
                rightMin = -1.0f,
                rightMax = 1.0f,
                rightEnabled = isEnabled,
                onRightChange = { onConfigChanged(config.copy(verticalSkew = it)) },
                onRightReset = { onConfigChanged(config.copy(verticalSkew = 0f)) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            DepthSliderPairRow(
                leftLabel = "Bottom Skew",
                leftValueText = String.format("%.2f", config.bottomSkewH),
                leftValue = config.bottomSkewH,
                leftMin = -1.0f,
                leftMax = 1.0f,
                leftEnabled = isEnabled,
                onLeftChange = { onConfigChanged(config.copy(bottomSkewH = it)) },
                onLeftReset = { onConfigChanged(config.copy(bottomSkewH = 0f)) },
                rightLabel = "Left Skew",
                rightValueText = String.format("%.2f", config.leftSkew),
                rightValue = config.leftSkew,
                rightMin = -1.0f,
                rightMax = 1.0f,
                rightEnabled = isEnabled,
                onRightChange = { onConfigChanged(config.copy(leftSkew = it)) },
                onRightReset = { onConfigChanged(config.copy(leftSkew = 0f)) }
            )
        }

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
        val solidLbl = stringResource(R.string.studio_color_solid)
        val twoToneLbl = stringResource(R.string.studio_color_two_tone)
        val gradLbl = stringResource(R.string.studio_color_gradient)
        val colorModes = remember(config.liquidGlassClockEnabled, solidLbl, twoToneLbl, gradLbl) {
            if (config.liquidGlassClockEnabled) {
                listOf(0 to solidLbl, 2 to gradLbl)
            } else {
                listOf(0 to solidLbl, 1 to twoToneLbl, 2 to gradLbl)
            }
        }
        StudioSegmentedCapsule(
            options = colorModes,
            selectedKey = colorMode,
            isEnabled = isEnabled,
            onSelect = { modeId ->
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
        )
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
            }
            1 -> {
                StudioColorPickerRow(
                    title = stringResource(R.string.studio_hour_color),
                    selectedColor = config.hourColor,
                    defaultColor = -1,
                    isEnabled = isEnabled,
                    onColorSelected = { onConfigChanged(config.copy(hourColor = it)) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                StudioColorPickerRow(
                    title = stringResource(R.string.studio_minute_color),
                    selectedColor = config.minuteColor,
                    defaultColor = -1,
                    isEnabled = isEnabled,
                    onColorSelected = { onConfigChanged(config.copy(minuteColor = it)) }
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
        StudioSegmentedCapsule(
            options = clockStyles,
            selectedKey = config.clockFormat,
            isEnabled = isEnabled,
            onSelect = { onConfigChanged(config.copy(clockFormat = it)) }
        )

        Spacer(modifier = Modifier.height(22.dp))
        StudioExpandableSection(
            title = "Advanced Clock Styling",
            subtitle = "Depth split mode, letter spacing & multi-line spacing",
            badgeText = config.depthMode,
            isActive = config.depthMode != "Standard" || kotlin.math.abs(config.letterSpacing) > 0.5f,
            initiallyExpanded = false
        ) {
            Spacer(modifier = Modifier.height(6.dp))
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
            StudioSegmentedCapsule(
                options = depthStyles,
                selectedKey = config.depthMode,
                isEnabled = isEnabled,
                onSelect = { onConfigChanged(config.copy(depthMode = it)) }
            )

            Spacer(modifier = Modifier.height(18.dp))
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
                Spacer(modifier = Modifier.height(16.dp))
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
        }

        if (!isEnabled) UnlockControlsHint()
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
        if (config.liquidGlassClockEnabled) {
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(0.7.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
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
                    Spacer(modifier = Modifier.height(10.dp))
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
                    Spacer(modifier = Modifier.height(10.dp))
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
                    Spacer(modifier = Modifier.height(10.dp))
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

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(10.dp))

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
                    Spacer(modifier = Modifier.height(10.dp))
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
                    Spacer(modifier = Modifier.height(10.dp))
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
                    Spacer(modifier = Modifier.height(10.dp))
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
            }
        }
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
        val hasStyleEffects = config.hollowClockEnabled || config.strokeEnabled
        StudioExpandableSection(
            title = stringResource(R.string.studio_style_shadow),
            subtitle = "Shadow, hollow digits & outline stroke",
            badgeText = if (hasStyleEffects) "Active" else "Basic",
            isActive = hasStyleEffects,
            initiallyExpanded = false
        ) {
        Spacer(modifier = Modifier.height(6.dp))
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
        }

        Spacer(modifier = Modifier.height(14.dp))
        StudioExpandableSection(
            title = "Unlock & Live Motion",
            subtitle = "Spring unlock settle, shimmer, gradient, speed & motion intensity",
            badgeText = if (config.unlockTransitionEnabled || config.animatedGradientEnabled || config.glassShimmerEnabled) {
                String.format("%.1fx", config.animationSpeed)
            } else "Off",
            isActive = config.unlockTransitionEnabled || config.animatedGradientEnabled || config.glassShimmerEnabled,
            initiallyExpanded = false
        ) {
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
        Spacer(modifier = Modifier.height(10.dp))
        StudioToggleRow(
            label = stringResource(R.string.studio_unlock_transition),
            subtitle = stringResource(R.string.studio_unlock_transition_sub),
            checked = config.unlockTransitionEnabled,
            isEnabled = isEnabled,
            onCheckedChange = { onConfigChanged(config.copy(unlockTransitionEnabled = it)) }
        )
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
        Spacer(modifier = Modifier.height(10.dp))
        DepthSliderRow(
            label = "Motion Intensity",
            valueText = "${(config.motionIntensity * 100).toInt()}%",
            value = config.motionIntensity,
            min = 0.4f,
            max = 1.6f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(motionIntensity = it)) },
            onReset = { onConfigChanged(config.copy(motionIntensity = 1.0f)) }
        )
        }

        Spacer(modifier = Modifier.height(14.dp))
        val hasWake = config.wakeClockStyle != "off" || config.wakeWallpaperMotion != "off" ||
            (config.wakeSubjectMotion != "off" && config.wakeSubjectMotion != "sync")
        StudioExpandableSection(
            title = stringResource(R.string.studio_wake_section_title),
            subtitle = stringResource(R.string.studio_enable_wake_anim_sub),
            badgeText = if (hasWake) "${config.wakeClockStyle} • ${config.wakeWallpaperMotion}" else "Off",
            isActive = hasWake,
            initiallyExpanded = false
        ) {
        Spacer(modifier = Modifier.height(6.dp))
        StudioToggleRow(
            label = stringResource(R.string.studio_enable_wake_anim),
            subtitle = stringResource(R.string.studio_enable_wake_anim_sub),
            checked = hasWake,
            isEnabled = isEnabled,
            onCheckedChange = { enabled ->
                if (enabled) {
                    onConfigChanged(
                        config.copy(
                            wakeClockStyle = if (config.wakeClockStyle == "off") "stretch" else config.wakeClockStyle,
                            wakeWallpaperMotion = if (config.wakeWallpaperMotion == "off") "zoom_out" else config.wakeWallpaperMotion,
                            wakeSubjectMotion = if (config.wakeSubjectMotion == "off") "sync" else config.wakeSubjectMotion
                        )
                    )
                    onReplayWake()
                } else {
                    onConfigChanged(
                        config.copy(
                            wakeClockStyle = "off",
                            wakeWallpaperMotion = "off",
                            wakeSubjectMotion = "off"
                        )
                    )
                }
            }
        )
        if (hasWake) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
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
        val clockWakeOptions = remember {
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
        }
        StudioDropdownSelector(
            title = "Clock Wake-Up",
            options = clockWakeOptions,
            selectedKey = config.wakeClockStyle,
            isEnabled = isEnabled,
            onSelect = { mode ->
                onConfigChanged(config.copy(wakeClockStyle = mode))
                if (mode != "off") onReplayWake()
            }
        )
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
        Spacer(modifier = Modifier.height(10.dp))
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
        StudioDropdownSelector(
            title = "Background Wake-Up",
            options = layerMotionOptions,
            selectedKey = config.wakeWallpaperMotion,
            isEnabled = isEnabled,
            onSelect = { mode ->
                onConfigChanged(config.copy(wakeWallpaperMotion = mode))
                if (mode != "off") onReplayWake()
            }
        )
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
        Spacer(modifier = Modifier.height(10.dp))
        val subjectMotionOptions = remember(layerMotionOptions) {
            listOf("sync" to "Same as BG") + layerMotionOptions
        }
        StudioDropdownSelector(
            title = "Subject (PNG) Wake-Up",
            options = subjectMotionOptions,
            selectedKey = config.wakeSubjectMotion,
            isEnabled = isEnabled,
            onSelect = { mode ->
                onConfigChanged(config.copy(wakeSubjectMotion = mode))
                if (mode != "off") onReplayWake()
            }
        )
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
        }
        }
        Spacer(modifier = Modifier.height(14.dp))
        ChargingExpandableSection(
            config = config,
            isEnabled = isEnabled,
            onConfigChanged = onConfigChanged,
            onPreview = onReplayCharge
        )

        Spacer(modifier = Modifier.height(14.dp))
        StudioExpandableSection(
            title = "Parallax & Atmosphere",
            subtitle = "Gyro tilt depth & time-of-day tone shift",
            badgeText = if (config.parallaxEnabled || config.timeOfDayToneEnabled) "On" else "Off",
            isActive = config.parallaxEnabled || config.timeOfDayToneEnabled,
            initiallyExpanded = false
        ) {
        Spacer(modifier = Modifier.height(6.dp))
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
        }

        if (!isEnabled) UnlockControlsHint()
    }
}

@Composable
private fun DateAndStyleTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit,
    onReplayCustomText: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        StudioExpandableSection(
            title = "Date Display & Position",
            subtitle = "Show lock screen date, adjust size & placement",
            badgeText = if (config.showDate) "On" else "Off",
            isActive = config.showDate,
            initiallyExpanded = true
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            DateTabContent(
                config = config,
                isEnabled = isEnabled,
                onConfigChanged = onConfigChanged,
                scrollable = false
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        StudioExpandableSection(
            title = "Date Style & Format",
            subtitle = "Format, font, color, orientation, glass & shadow",
            badgeText = if (config.showDate) config.dateFormat else "Off",
            isActive = config.showDate,
            initiallyExpanded = false
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            DateSettingsTabContent(
                config = config,
                isEnabled = isEnabled,
                onConfigChanged = onConfigChanged,
                scrollable = false
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        StudioExpandableSection(
            title = "Custom Text Widget",
            subtitle = "Personal quote or {BATTERY} badge with entrance animation",
            badgeText = if (config.customTextEnabled) "On" else "Off",
            isActive = config.customTextEnabled,
            initiallyExpanded = false
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            CustomTextTabContent(
                config = config,
                isEnabled = isEnabled,
                onConfigChanged = onConfigChanged,
                onReplayCustomText = onReplayCustomText,
                scrollable = false
            )
        }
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
    Spacer(modifier = Modifier.height(10.dp))
    val sec = selectedMs.coerceIn(500, 5000) / 1000f
    DepthSliderRow(
        label = label,
        valueText = String.format("%.1fs", sec),
        value = selectedMs.coerceIn(500, 5000).toFloat(),
        min = 500f,
        max = 5000f,
        isEnabled = isEnabled,
        onValueChange = { raw ->
            val snapped = ((raw / 100f).roundToInt() * 100).coerceIn(500, 5000)
            if (snapped != selectedMs) onSelect(snapped)
        },
        onReset = { onSelect(1000) }
    )
}

@Composable
private fun ChargingExpandableSection(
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
    val anyActive = ChargingEffectRenderer.isAnyChargingEnabled(config)
    val badgeText = when {
        !anyActive -> "Off"
        config.chargingSpeedModeEnabled -> "3-Tier Speed"
        else -> chargingStyles.firstOrNull { it.first == config.chargingStyle }?.second ?: "On"
    }

    StudioExpandableSection(
        title = "Charging Animation",
        subtitle = "9 shader effects, layer targeting & 3-tier speed fades",
        badgeText = badgeText,
        isActive = anyActive,
        initiallyExpanded = false
    ) {
        Spacer(modifier = Modifier.height(6.dp))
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
            StudioDropdownSelector(
                title = "Charging Effect",
                options = chargingStyles,
                selectedKey = config.chargingStyle,
                isEnabled = isEnabled,
                onSelect = { style ->
                    onConfigChanged(config.copy(chargingStyle = style))
                    if (style != "off") onPreview(ChargingEffectRenderer.TIER_DEFAULT)
                }
            )
        } else {
            val tierOptions = remember {
                listOf(
                    ChargingEffectRenderer.TIER_NORMAL to "Normal",
                    ChargingEffectRenderer.TIER_FAST to "Fast",
                    ChargingEffectRenderer.TIER_SUPER_FAST to "Super Fast"
                )
            }
            StudioSegmentedCapsule(
                options = tierOptions,
                selectedKey = selectedSpeedTier,
                isEnabled = isEnabled,
                onSelect = { selectedSpeedTier = it }
            )
            Spacer(modifier = Modifier.height(10.dp))
            val activeTierStyle = when (selectedSpeedTier) {
                ChargingEffectRenderer.TIER_FAST -> config.chargingStyleFast
                ChargingEffectRenderer.TIER_SUPER_FAST -> config.chargingStyleSuperFast
                else -> config.chargingStyleNormal
            }
            val tierTitle = when (selectedSpeedTier) {
                ChargingEffectRenderer.TIER_FAST -> "Fast Charging Effect"
                ChargingEffectRenderer.TIER_SUPER_FAST -> "Super Fast (PPS) Effect"
                else -> "Normal Charging Effect"
            }
            StudioDropdownSelector(
                title = tierTitle,
                options = chargingStyles,
                selectedKey = activeTierStyle,
                isEnabled = isEnabled,
                onSelect = { style ->
                    val updated = when (selectedSpeedTier) {
                        ChargingEffectRenderer.TIER_FAST -> config.copy(chargingStyleFast = style)
                        ChargingEffectRenderer.TIER_SUPER_FAST -> config.copy(chargingStyleSuperFast = style)
                        else -> config.copy(chargingStyleNormal = style)
                    }
                    onConfigChanged(updated)
                    if (style != "off") onPreview(selectedSpeedTier)
                }
            )
        }

        if (anyActive) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Charging Effect Layer",
                color = AppColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            val layerOptions = remember {
                listOf(
                    "both" to "Both",
                    "bg_only" to "BG Only",
                    "subject_only" to "Subject PNG"
                )
            }
            StudioSegmentedCapsule(
                options = layerOptions,
                selectedKey = config.chargingLayer,
                isEnabled = isEnabled,
                onSelect = { layerKey ->
                    onConfigChanged(config.copy(chargingLayer = layerKey))
                    val previewTier = if (config.chargingSpeedModeEnabled) selectedSpeedTier else ChargingEffectRenderer.TIER_DEFAULT
                    onPreview(previewTier)
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
            val durSec = config.chargingDurationMs.coerceIn(1000, 5000) / 1000f
            DepthSliderRow(
                label = "Charging Duration",
                valueText = String.format("%.1fs", durSec),
                value = config.chargingDurationMs.coerceIn(1000, 5000).toFloat(),
                min = 1000f,
                max = 5000f,
                isEnabled = isEnabled,
                onValueChange = { raw ->
                    val snapped = ((raw / 500f).roundToInt() * 500).coerceIn(1000, 5000)
                    if (snapped != config.chargingDurationMs) {
                        onConfigChanged(config.copy(chargingDurationMs = snapped))
                    }
                },
                onReset = {
                    onConfigChanged(config.copy(chargingDurationMs = 2000))
                    val previewTier = if (config.chargingSpeedModeEnabled) selectedSpeedTier else ChargingEffectRenderer.TIER_DEFAULT
                    onPreview(previewTier)
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (!config.chargingSpeedModeEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .liquidGlass(shape = RoundedCornerShape(50), isSelected = true)
                            .clickable(enabled = isEnabled) { onPreview(ChargingEffectRenderer.TIER_DEFAULT) }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Preview Charging",
                            tint = AppColors.AccentGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Preview Charging",
                            color = AppColors.AccentGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        ChargingEffectRenderer.TIER_NORMAL to "▶ Normal",
                        ChargingEffectRenderer.TIER_FAST to "▶ Fast",
                        ChargingEffectRenderer.TIER_SUPER_FAST to "▶ Super Fast"
                    ).forEach { (tier, label) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .liquidGlass(shape = RoundedCornerShape(50), isSelected = selectedSpeedTier == tier)
                                .clickable(enabled = isEnabled) {
                                    selectedSpeedTier = tier
                                    onPreview(tier)
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = AppColors.AccentGold,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

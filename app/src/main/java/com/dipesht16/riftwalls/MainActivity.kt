
package com.dipesht16.riftwalls

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dipesht16.riftwalls.data.service.AppLanguageManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dipesht16.riftwalls.data.model.AppSettings
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.data.model.WallpaperData
import com.dipesht16.riftwalls.data.model.WallpaperProject
import com.dipesht16.riftwalls.data.repository.AppUpdateInfo
import com.dipesht16.riftwalls.data.repository.AppUpdater
import com.dipesht16.riftwalls.data.service.FileManager
import com.dipesht16.riftwalls.data.service.SegmentationService
import com.dipesht16.riftwalls.ui.components.AppUpdateDialog
import com.dipesht16.riftwalls.ui.screens.CropScreen
import com.dipesht16.riftwalls.ui.screens.DepthSplashOverlay
import com.dipesht16.riftwalls.ui.screens.HideStockClockGuideScreen
import com.dipesht16.riftwalls.ui.screens.HomeScreen
import com.dipesht16.riftwalls.ui.screens.MaskEditorScreen
import com.dipesht16.riftwalls.ui.screens.PreviewScreen
import com.dipesht16.riftwalls.ui.screens.SettingsScreen
import com.dipesht16.riftwalls.ui.screens.StudioScreen
import com.dipesht16.riftwalls.ui.theme.DepthXTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguageManager.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        }
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        enableMaxRefreshRate()
        setContent {
            val initialTheme = remember { AppSettings.load(this).appTheme }
            var currentTheme by remember { mutableStateOf(initialTheme) }
            DepthXTheme(themeId = currentTheme) {
                DepthXApp(
                    onThemeChanged = { currentTheme = it },
                    onSplashFinished = { enableMaxRefreshRate() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        enableMaxRefreshRate()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enableMaxRefreshRate()
        }
    }

    /**
     * Locks the Activity window to the highest native refresh rate (e.g. 120Hz on One UI)
     * matching the current display resolution, preventing adaptive drops to 60Hz after splash video playback.
     */
    private fun enableMaxRefreshRate() {
        try {
            val activeDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            } ?: return
            val currentMode = activeDisplay.mode
            val bestMode = activeDisplay.supportedModes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
                ?: activeDisplay.supportedModes.maxByOrNull { it.refreshRate }
                ?: return
            val params = window.attributes
            if (params.preferredDisplayModeId != bestMode.modeId ||
                params.preferredRefreshRate != bestMode.refreshRate
            ) {
                params.preferredDisplayModeId = bestMode.modeId
                params.preferredRefreshRate = bestMode.refreshRate
                window.attributes = params
            }
        } catch (_: Exception) {
        }
    }
}

private object Routes {
    const val HOME = "home"
    const val STUDIO = "studio"
    const val PREVIEW = "preview"
    const val CROP = "crop"
    const val MASK_EDITOR = "mask_editor"
    const val SETTINGS = "settings"
    const val CLOCK_HIDE_GUIDE = "clock_hide_guide"
}

@Composable
private fun DepthXApp(
    onThemeChanged: (String) -> Unit,
    onSplashFinished: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    val startDestination = Routes.HOME

    var homeRefreshSignal by remember { mutableIntStateOf(0) }

    // Shared active studio session state
    var editingProject by remember { mutableStateOf<WallpaperProject?>(null) }
    var studioData by remember { mutableStateOf(WallpaperData()) }
    var studioConfig by remember { mutableStateOf(WallpaperConfig()) }
    var showSplash by rememberSaveable { mutableStateOf(true) }

    var pendingUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var updateError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        pendingUpdate = AppUpdater.checkForUpdate(context)
    }

    Box(modifier = Modifier.fillMaxSize()) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(220, easing = FastOutSlowInEasing))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(220, easing = FastOutSlowInEasing))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(220, easing = FastOutSlowInEasing))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(220, easing = FastOutSlowInEasing))
        }
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                refreshSignal = homeRefreshSignal,
                onOpenStudio = { project ->
                    editingProject = project
                    if (project != null) {
                        studioConfig = project.config
                        studioData = WallpaperData(
                            originalImagePath = project.originalImagePath,
                            foregroundImagePath = project.foregroundImagePath
                        )
                    } else {
                        studioConfig = WallpaperConfig()
                        studioData = WallpaperData()
                    }
                    navController.navigate(Routes.STUDIO)
                },
                onOpenRemoteWallpaper = { bgPath, fgPath, presetConfig ->
                    editingProject = null
                    studioConfig = presetConfig
                    studioData = WallpaperData(
                        originalImagePath = bgPath,
                        sourceImagePath = bgPath,
                        foregroundImagePath = fgPath
                    )
                    navController.navigate(Routes.STUDIO)
                },
                onOpenSettings = {
                    navController.navigate(Routes.SETTINGS)
                },
                onOpenClockHideGuide = {
                    navController.navigate(Routes.CLOCK_HIDE_GUIDE)
                }
            )
        }

        composable(Routes.STUDIO) {
            StudioScreen(
                existingProject = editingProject,
                wallpaperData = studioData,
                wallpaperConfig = studioConfig,
                onDataChanged = { studioData = it },
                onConfigChanged = { studioConfig = it },
                onOpenPreview = { navController.navigate(Routes.PREVIEW) },
                onOpenCrop = { navController.navigate(Routes.CROP) },
                onOpenMaskEditor = { navController.navigate(Routes.MASK_EDITOR) },
                onBack = {
                    homeRefreshSignal++
                    navController.popBackStack()
                },
                onProjectSaved = {
                    homeRefreshSignal++
                },
                onOpenClockHideGuide = {
                    navController.navigate(Routes.CLOCK_HIDE_GUIDE)
                }
            )
        }

        composable(Routes.PREVIEW) {
            PreviewScreen(
                data = studioData,
                config = studioConfig,
                onClose = { navController.popBackStack() }
            )
        }

        composable(Routes.CROP) {
            val cropSourcePath = studioData.sourceImagePath ?: studioData.originalImagePath
            if (cropSourcePath != null) {
                CropScreen(
                    imagePath = cropSourcePath,
                    onApplyCrop = { croppedBitmap ->
                        val newOrigPath = FileManager.saveCroppedBitmap(context, croppedBitmap)
                        croppedBitmap.recycle()
                        val newMaskPath = SegmentationService.segmentSubject(context, newOrigPath)
                        if (editingProject == null) {
                            if (studioData.originalImagePath != cropSourcePath) {
                                FileManager.deleteImage(studioData.originalImagePath)
                            }
                            FileManager.deleteImage(studioData.foregroundImagePath)
                        }
                        studioData = studioData.copy(
                            originalImagePath = newOrigPath,
                            sourceImagePath = cropSourcePath,
                            foregroundImagePath = newMaskPath
                        )
                        navController.popBackStack()
                    },
                    onCancel = { navController.popBackStack() }
                )
            }
        }

        composable(Routes.MASK_EDITOR) {
            val origPath = studioData.originalImagePath
            if (origPath != null) {
                MaskEditorScreen(
                    originalImagePath = origPath,
                    initialMaskPath = studioData.foregroundImagePath,
                    onApply = { newMaskPath ->
                        val oldFg = studioData.foregroundImagePath
                        studioData = studioData.copy(foregroundImagePath = newMaskPath)
                        if (editingProject == null) {
                            scope.launch {
                                FileManager.deleteImage(oldFg)
                            }
                        }
                        navController.popBackStack()
                    },
                    onCancel = { navController.popBackStack() }
                )
            }
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onThemeChanged = onThemeChanged,
                onOpenClockHideGuide = { navController.navigate(Routes.CLOCK_HIDE_GUIDE) }
            )
        }

        composable(Routes.CLOCK_HIDE_GUIDE) {
            HideStockClockGuideScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }

    if (!showSplash) {
        pendingUpdate?.let { info ->
            AppUpdateDialog(
                info = info,
                errorMessage = updateError,
                onInstallClick = {
                    updateError = null
                    try {
                        AppUpdater.openUpdateInBrowser(context, info)
                        if (!info.forceUpdate) {
                            pendingUpdate = null
                        }
                    } catch (e: Exception) {
                        updateError = e.message ?: "Unable to open browser."
                    }
                },
                onDismiss = { pendingUpdate = null }
            )
        }
    }

    if (showSplash) {
        DepthSplashOverlay(onFinished = {
            showSplash = false
            onSplashFinished()
        })
    }
    }
}

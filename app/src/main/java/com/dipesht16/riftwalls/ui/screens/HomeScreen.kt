package com.dipesht16.riftwalls.ui.screens

import android.app.WallpaperManager
import android.os.Build
import android.content.ComponentName
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.dipesht16.riftwalls.BuildConfig
import androidx.compose.ui.res.stringResource
import com.dipesht16.riftwalls.R
import com.dipesht16.riftwalls.data.model.AppSettings
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.data.model.WallpaperData
import com.dipesht16.riftwalls.data.model.WallpaperProject
import com.dipesht16.riftwalls.data.repository.GitHubCatalogPublisher
import com.dipesht16.riftwalls.data.repository.ProjectRepository
import com.dipesht16.riftwalls.data.repository.RemoteCatalogRepository
import com.dipesht16.riftwalls.data.repository.RemoteCatalogResponse
import com.dipesht16.riftwalls.data.repository.RemoteWallpaperItem
import com.dipesht16.riftwalls.data.service.NetworkHelper
import com.dipesht16.riftwalls.service.DepthWallpaperService
import com.dipesht16.riftwalls.ui.components.ApplyWallpaperBottomSheet
import com.dipesht16.riftwalls.ui.components.AuroraMeshBackground
import com.dipesht16.riftwalls.ui.components.ChristmasHeaderTitle
import com.dipesht16.riftwalls.ui.components.DualLockClockTipEffect
import com.dipesht16.riftwalls.ui.components.WallpaperApplier
import com.dipesht16.riftwalls.ui.components.WallpaperApplyTarget
import com.dipesht16.riftwalls.ui.components.FrostedActionButton
import com.dipesht16.riftwalls.ui.components.LiquidGlassAlertDialog
import com.dipesht16.riftwalls.ui.components.LiquidGlassIconButton
import com.dipesht16.riftwalls.ui.components.LiquidGlassLoadingCard
import com.dipesht16.riftwalls.ui.components.LocalAppBackdrop
import com.dipesht16.riftwalls.ui.components.LocalLiquidGlassEnabled
import com.dipesht16.riftwalls.ui.components.LocalLiquidGlassOpticalLens
import com.dipesht16.riftwalls.ui.components.ProjectCard
import com.dipesht16.riftwalls.ui.components.WallpaperPreview
import com.dipesht16.riftwalls.ui.components.WallpaperSkeletonCard
import com.dipesht16.riftwalls.ui.components.formatPreviewClock
import com.dipesht16.riftwalls.ui.components.getRealScreenAspectRatio
import com.dipesht16.riftwalls.ui.components.isLiquidGlassSupported
import com.dipesht16.riftwalls.ui.components.liquidGlass
import com.dipesht16.riftwalls.ui.theme.AppColors
import com.dipesht16.riftwalls.ui.theme.FontHelper
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun HomeScreen(
    refreshSignal: Int,
    onOpenStudio: (WallpaperProject?) -> Unit,
    onOpenRemoteWallpaper: (String, String?, WallpaperConfig) -> Unit = { _, _, _ -> },
    onOpenSettings: () -> Unit,
    onOpenClockHideGuide: () -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val repo = remember { ProjectRepository(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    var appSettings by remember { mutableStateOf(AppSettings.load(context)) }
    val backdrop = rememberLayerBackdrop()
    var awaitingDualLockTip by remember { mutableStateOf(false) }

    val exploreGridState = rememberLazyGridState()
    val collectionGridState = rememberLazyGridState()
    val favoritesGridState = rememberLazyGridState()
    val savedGridState = rememberLazyGridState()

    var projects by remember { mutableStateOf<List<WallpaperProject>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var homeTab by rememberSaveable { mutableIntStateOf(0) } // 0=Explore, 1=Collection, 2=Favorites, 3=My Wallpapers
    var openedCollection by rememberSaveable { mutableStateOf<String?>(null) }

    val activeGridState: LazyGridState = when (homeTab) {
        0 -> exploreGridState
        1 -> collectionGridState
        2 -> favoritesGridState
        else -> savedGridState
    }
    val navScrollConnection = rememberFloatingNavScrollConnection()
    LaunchedEffect(homeTab) {
        navScrollConnection.expand()
    }

    var catalogResponse by remember { mutableStateOf<RemoteCatalogResponse?>(null) }
    var isLoadingCatalog by remember { mutableStateOf(true) }
    var catalogError by remember { mutableStateOf<String?>(null) }
    var favoriteRemoteIds by remember { mutableStateOf(RemoteCatalogRepository.getFavoriteIds(context)) }
    var downloadingPresetName by remember { mutableStateOf<String?>(null) }
    var previewSheetState by remember { mutableStateOf<Triple<RemoteWallpaperItem, WallpaperData, WallpaperConfig>?>(null) }
    var sortMode by remember { mutableStateOf("recent") } // "recent" | "name"
    var showSortMenu by remember { mutableStateOf(false) }
    var sortMenuAnchor by remember { mutableStateOf(Offset.Zero) }
    var deleteTarget by remember { mutableStateOf<WallpaperProject?>(null) }
    var applySheetPayload by remember { mutableStateOf<Triple<String, WallpaperData, WallpaperConfig>?>(null) }

    BackHandler(enabled = homeTab == 1 && !appSettings.collectionCoverflowEnabled && openedCollection != null && previewSheetState == null && applySheetPayload == null) {
        openedCollection = null
    }
    var projectMenuTarget by remember { mutableStateOf<Pair<WallpaperProject, Offset>?>(null) }
    var publishTarget by remember { mutableStateOf<WallpaperProject?>(null) }
    var deleteCatalogTarget by remember { mutableStateOf<RemoteWallpaperItem?>(null) }
    var publishingStatus by remember { mutableStateOf<String?>(null) }
    var useOpticalLens by remember { mutableStateOf(AppSettings.load(context).liquidGlassLens) }
    val lifecycleOwner = LocalLifecycleOwner.current

    suspend fun loadProjects() {
        val list = repo.getAllProjects()
        projects = if (sortMode == "name") {
            list.sortedBy { it.name.lowercase() }
        } else {
            list.sortedByDescending { it.createdAtMillis }
        }
        isLoading = false
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val latest = AppSettings.load(context)
                appSettings = latest
                useOpticalLens = latest.liquidGlassLens
                scope.launch { loadProjects() }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var offlineToastShown by remember { mutableStateOf(false) }
    val offlineCatalogMsg = stringResource(R.string.offline_catalog_error)
    val offlineCachedMsg = stringResource(R.string.offline_cached_snackbar)
    val stillOfflineMsg = stringResource(R.string.offline_still_offline)
    val offlineDownloadMsg = stringResource(R.string.offline_download_snackbar)
    val downloadFailedTemplate = stringResource(R.string.msg_download_failed, "%s")
    val applyFailedTemplate = stringResource(R.string.msg_apply_failed, "%s")

    suspend fun loadCatalog(forceRefresh: Boolean = false) {
        catalogError = null

        if (!forceRefresh && catalogResponse == null) {
            val cached = RemoteCatalogRepository.getCachedCatalog(context)
            if (cached != null) {
                catalogResponse = cached
                isLoadingCatalog = false
            } else {
                isLoadingCatalog = true
            }
        } else {
            isLoadingCatalog = true
        }

        if (!NetworkHelper.isOnline(context)) {
            isLoadingCatalog = false
            if (catalogResponse == null) {
                catalogError = offlineCatalogMsg
            } else if (forceRefresh) {
                snackbarHostState.showSnackbar(stillOfflineMsg)
            } else if (!offlineToastShown) {
                offlineToastShown = true
                snackbarHostState.showSnackbar(offlineCachedMsg)
            }
            return
        }

        try {
            catalogResponse = RemoteCatalogRepository.fetchCatalog(context, forceRefresh = forceRefresh)
        } catch (e: Exception) {
            if (catalogResponse == null) {
                catalogError = if (NetworkHelper.isNetworkError(e)) {
                    offlineCatalogMsg
                } else {
                    e.message ?: offlineCatalogMsg
                }
            } else if (forceRefresh) {
                snackbarHostState.showSnackbar(
                    if (NetworkHelper.isNetworkError(e)) offlineCachedMsg else (e.message ?: offlineCachedMsg)
                )
            }
        }
        isLoadingCatalog = false
    }

    LaunchedEffect(refreshSignal, sortMode) {
        loadProjects()
    }

    LaunchedEffect(Unit) {
        loadCatalog(forceRefresh = false)
    }

    fun openRemoteItem(item: RemoteWallpaperItem) {
        if (downloadingPresetName != null) return
        val baseUrl = catalogResponse?.baseUrl.orEmpty()
        downloadingPresetName = item.title
        scope.launch {
            try {
                val (bgPath, fgPath) = RemoteCatalogRepository.getOrCachePreviewAssets(
                    context = context,
                    baseUrl = baseUrl,
                    item = item
                )
                downloadingPresetName = null
                previewSheetState = Triple(
                    item,
                    WallpaperData(
                        originalImagePath = bgPath,
                        sourceImagePath = bgPath,
                        foregroundImagePath = fgPath
                    ),
                    item.config.toWallpaperConfig()
                )
            } catch (e: Exception) {
                downloadingPresetName = null
                val msg = if (!NetworkHelper.isOnline(context) || NetworkHelper.isNetworkError(e)) {
                    offlineDownloadMsg
                } else {
                    String.format(downloadFailedTemplate, e.message ?: "")
                }
                snackbarHostState.showSnackbar(msg)
            }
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
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = 148.dp)
                ) { data ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                            .liquidGlass(backdrop = backdrop, shape = RoundedCornerShape(50), useOpticalLens = useOpticalLens)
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
            val topHeaderInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 52.dp
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(navScrollConnection)
            ) {
                // Capture ONLY the static Aurora background in layerBackdrop so scrolling grids never re-record offscreen at 120Hz
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(backdrop)
                ) {
                    AuroraMeshBackground()
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    val allWallpapers = catalogResponse?.wallpapers.orEmpty()
                    val baseUrl = catalogResponse?.baseUrl.orEmpty()

                    CompositionLocalProvider(LocalAppBackdrop provides null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .displayCutoutPadding()
                    ) {
                        when (homeTab) {
                            0 -> {
                                // Explore Tab
                                RemoteGridContent(
                                    items = allWallpapers,
                                    gridState = exploreGridState,
                                    isLoading = isLoadingCatalog && allWallpapers.isEmpty(),
                                    error = if (allWallpapers.isEmpty()) catalogError else null,
                                    baseUrl = baseUrl,
                                    favoriteIds = favoriteRemoteIds,
                                    topPadding = topHeaderInset + 8.dp,
                                    onRetry = { scope.launch { loadCatalog(forceRefresh = true) } },
                                    onToggleFav = { id ->
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        favoriteRemoteIds = RemoteCatalogRepository.toggleFavorite(context, id)
                                    },
                                    onClickItem = ::openRemoteItem
                                )
                            }

                            1 -> {
                                // Collection Tab: 3D Coverflow Carousel (when enabled in Settings) or classic 2-column category grid
                                val isHighPerfCoverflow = appSettings.effectiveQualityPreset(context) != "battery_saver" &&
                                    !appSettings.reduceDynamicBlur
                                if (appSettings.collectionCoverflowEnabled) {
                                    val categories = remember(allWallpapers) {
                                        allWallpapers.map { it.category }.distinct()
                                    }
                                    val activeCategory = openedCollection?.takeIf { it in categories } ?: categories.firstOrNull()
                                    val carouselItems = remember(allWallpapers, activeCategory) {
                                        if (activeCategory == null) emptyList()
                                        else allWallpapers.filter { it.category == activeCategory }
                                    }
                                    when {
                                        isLoadingCatalog && allWallpapers.isEmpty() -> {
                                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                CircularProgressIndicator(color = AppColors.AccentGold)
                                            }
                                        }
                                        catalogError != null && allWallpapers.isEmpty() -> {
                                            RemoteGridContent(
                                                items = emptyList(),
                                                gridState = collectionGridState,
                                                isLoading = false,
                                                error = catalogError,
                                                baseUrl = baseUrl,
                                                favoriteIds = favoriteRemoteIds,
                                                topPadding = topHeaderInset + 8.dp,
                                                onRetry = { scope.launch { loadCatalog(forceRefresh = true) } },
                                                onToggleFav = {},
                                                onClickItem = {}
                                            )
                                        }
                                        carouselItems.isEmpty() -> {
                                            CenteredEmptyText(
                                                title = stringResource(R.string.home_empty_collections_title),
                                                subtitle = stringResource(R.string.home_empty_collections_sub)
                                            )
                                        }
                                        else -> {
                                            CollectionCoverflowCarousel(
                                                items = carouselItems,
                                                categories = categories,
                                                selectedCategory = activeCategory,
                                                baseUrl = baseUrl,
                                                favoriteIds = favoriteRemoteIds,
                                                isHighPerformance = isHighPerfCoverflow,
                                                topPadding = topHeaderInset + 6.dp,
                                                onSelectCategory = { cat ->
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    openedCollection = cat
                                                },
                                                onToggleFavorite = { id ->
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    favoriteRemoteIds = RemoteCatalogRepository.toggleFavorite(context, id)
                                                },
                                                onClickItem = ::openRemoteItem
                                            )
                                        }
                                    }
                                } else {
                                val grouped = remember(allWallpapers) {
                                    allWallpapers.groupBy { it.category }.entries.toList()
                                }
                                val activeCollection = openedCollection
                                if (activeCollection == null) {
                                    when {
                                        isLoadingCatalog && grouped.isEmpty() -> {
                                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                CircularProgressIndicator(color = AppColors.AccentGold)
                                            }
                                        }
                                        catalogError != null && grouped.isEmpty() -> {
                                            RemoteGridContent(
                                                items = emptyList(),
                                                gridState = collectionGridState,
                                                isLoading = false,
                                                error = catalogError,
                                                baseUrl = baseUrl,
                                                favoriteIds = favoriteRemoteIds,
                                                topPadding = topHeaderInset + 8.dp,
                                                onRetry = { scope.launch { loadCatalog(forceRefresh = true) } },
                                                onToggleFav = {},
                                                onClickItem = {}
                                            )
                                        }
                                        grouped.isEmpty() -> {
                                            CenteredEmptyText(
                                                title = stringResource(R.string.home_empty_collections_title),
                                                subtitle = stringResource(R.string.home_empty_collections_sub)
                                            )
                                        }
                                        else -> {
                                            LazyVerticalGrid(
                                                state = collectionGridState,
                                                columns = GridCells.Fixed(2),
                                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topHeaderInset + 8.dp, bottom = 110.dp),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                items(grouped, key = { it.key }) { (category, list) ->
                                                    CollectionGroupCard(
                                                        category = category,
                                                        items = list,
                                                        baseUrl = baseUrl,
                                                        onClick = {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            openedCollection = category
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    val collectionItems = remember(allWallpapers, activeCollection) {
                                        allWallpapers.filter { it.category == activeCollection }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 16.dp, end = 16.dp, top = topHeaderInset + 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .height(34.dp)
                                                .liquidGlass(shape = RoundedCornerShape(50))
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    openedCollection = null
                                                }
                                                .padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                                contentDescription = "All Collections",
                                                tint = AppColors.TextPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = activeCollection,
                                                color = AppColors.TextPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Text(
                                            text = stringResource(R.string.home_collection_count, collectionItems.size),
                                            color = AppColors.TextMuted,
                                            fontSize = 12.sp
                                        )
                                    }
                                    RemoteGridContent(
                                        items = collectionItems,
                                        gridState = collectionGridState,
                                        isLoading = false,
                                        error = null,
                                        baseUrl = baseUrl,
                                        favoriteIds = favoriteRemoteIds,
                                        onRetry = {},
                                        onToggleFav = { id ->
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            favoriteRemoteIds = RemoteCatalogRepository.toggleFavorite(context, id)
                                        },
                                        onClickItem = ::openRemoteItem
                                    )
                                }
                                }
                            }

                            2 -> {
                                // Favorites Tab
                                val favWallpapers = remember(allWallpapers, favoriteRemoteIds) {
                                    allWallpapers.filter { it.id in favoriteRemoteIds }
                                }
                                if (favWallpapers.isEmpty()) {
                                    CenteredEmptyText(
                                        title = stringResource(R.string.home_empty_favorites),
                                        subtitle = stringResource(R.string.home_empty_favorites_sub)
                                    )
                                } else {
                                    RemoteGridContent(
                                        items = favWallpapers,
                                        gridState = favoritesGridState,
                                        isLoading = false,
                                        error = null,
                                        baseUrl = baseUrl,
                                        favoriteIds = favoriteRemoteIds,
                                        topPadding = topHeaderInset + 8.dp,
                                        onRetry = {},
                                        onToggleFav = { id ->
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            favoriteRemoteIds = RemoteCatalogRepository.toggleFavorite(context, id)
                                        },
                                        onClickItem = ::openRemoteItem
                                    )
                                }
                            }

                            else -> {
                                // My Wallpapers Tab
                                when {
                                    isLoading -> {
                                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            CircularProgressIndicator(color = AppColors.AccentGold)
                                        }
                                    }
                                    projects.isEmpty() -> {
                                        EmptyProjectsState()
                                    }
                                    else -> {
                                        LazyVerticalGrid(
                                            state = savedGridState,
                                            columns = GridCells.Fixed(2),
                                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topHeaderInset, bottom = 172.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(top = 0.dp, bottom = 0.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = stringResource(R.string.home_my_wallpapers_count, projects.size),
                                                        color = AppColors.TextSecondary,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                    IconButton(
                                                        onClick = { showSortMenu = true },
                                                        modifier = Modifier.onGloballyPositioned { coords ->
                                                            val pos = coords.positionInRoot()
                                                            sortMenuAnchor = Offset(
                                                                x = pos.x + coords.size.width.toFloat(),
                                                                y = pos.y + coords.size.height.toFloat()
                                                            )
                                                        }
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                                                            contentDescription = "Sort",
                                                            tint = AppColors.TextSecondary,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            itemsIndexed(projects, key = { _, item -> item.id }) { index, project ->
                                                ProjectCard(
                                                    project = project,
                                                    index = index,
                                                    onTap = { onOpenStudio(project) },
                                                    onOpenMenu = { anchor ->
                                                        projectMenuTarget = project to anchor
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    }
                }

                // Consistent Liquid Glass Top Header
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .displayCutoutPadding()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val headerFont = remember { FontFamily(Font(R.font.party_confetti)) }
                    ChristmasHeaderTitle(
                        text = "Shift Walls",
                        fontFamily = headerFont,
                        fontSize = 26.sp,
                        letterSpacing = 0.6.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val createInteraction = remember { MutableInteractionSource() }
                        val createPressed by createInteraction.collectIsPressedAsState()
                        val createScale by animateFloatAsState(
                            targetValue = if (createPressed) 0.95f else 1f,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "createPillScale"
                        )
                        Row(
                            modifier = Modifier
                                .height(38.dp)
                                .graphicsLayer {
                                    scaleX = createScale
                                    scaleY = createScale
                                }
                                .liquidGlass(
                                    backdrop = backdrop,
                                    shape = RoundedCornerShape(50),
                                    useOpticalLens = useOpticalLens
                                )
                                .clickable(
                                    interactionSource = createInteraction,
                                    indication = null
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenStudio(null)
                                }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.action_create_wallpaper),
                                tint = AppColors.AccentGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.action_create_short),
                                color = AppColors.TextPrimary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        LiquidGlassIconButton(
                            icon = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            backdrop = backdrop,
                            useOpticalLens = useOpticalLens,
                            onClick = onOpenSettings
                        )
                    }
                }

                // Floating Create Wallpaper CTA above the Nav Bar on My Wallpapers screen
                AnimatedVisibility(
                    visible = homeTab == 3,
                    enter = fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.92f, animationSpec = tween(260, easing = FastOutSlowInEasing)),
                    exit = fadeOut(tween(180, easing = FastOutSlowInEasing)) +
                        scaleOut(targetScale = 0.92f, animationSpec = tween(180, easing = FastOutSlowInEasing)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 88.dp)
                ) {
                    FrostedActionButton(
                        text = stringResource(R.string.action_create_wallpaper),
                        icon = Icons.Rounded.Add,
                        backdrop = backdrop,
                        useOpticalLens = useOpticalLens,
                        shape = CircleShape,
                        onClick = { onOpenStudio(null) }
                    )
                }

                // Floating 4-Tab Liquid Glass Bottom Navigation Bar (BitChord SharedTransition morph)
                val navExploreLabel = stringResource(R.string.nav_explore)
                val navCollectionLabel = stringResource(R.string.nav_collection)
                val navFavoritesLabel = stringResource(R.string.nav_favorites)
                val navMyWallpapersLabel = stringResource(R.string.nav_my_wallpapers)
                val navItems = remember(navExploreLabel, navCollectionLabel, navFavoritesLabel, navMyWallpapersLabel) {
                    listOf(
                        Triple(0, Icons.Rounded.GridView, navExploreLabel),
                        Triple(1, Icons.Rounded.CollectionsBookmark, navCollectionLabel),
                        Triple(2, Icons.Rounded.Favorite, navFavoritesLabel),
                        Triple(3, Icons.Rounded.AutoAwesome, navMyWallpapersLabel)
                    )
                }

                SharedTransitionLayout(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                AnimatedContent(
                    targetState = navScrollConnection.isCollapsed,
                    transitionSpec = {
                        fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                            fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
                    },
                    label = "FloatingTabBarMorph"
                ) { collapsed ->
                    val navDensity = LocalDensity.current
                    val tabBounds = remember(collapsed) { mutableStateMapOf<Int, Pair<Float, Float>>() }
                    var isDraggingPill by remember(collapsed) { mutableStateOf(false) }
                    var dragPillCenterX by remember(collapsed) { mutableFloatStateOf(0f) }
                    var hasMeasuredBounds by remember(collapsed) { mutableStateOf(false) }
                    var previousTab by remember(collapsed) { mutableIntStateOf(homeTab) }

                    val activeBounds = tabBounds[homeTab] ?: (0f to 0f)
                    LaunchedEffect(activeBounds) {
                        if (!hasMeasuredBounds && activeBounds.second > 0f) {
                            hasMeasuredBounds = true
                        }
                    }

                    val pillTargetX = if (isDraggingPill && activeBounds.second > 0f) {
                        val minX = tabBounds.values.minOfOrNull { it.first } ?: 0f
                        val maxX = tabBounds.values.maxOfOrNull { it.first + it.second } ?: activeBounds.second
                        (dragPillCenterX - activeBounds.second / 2f).coerceIn(
                            minX,
                            (maxX - activeBounds.second).coerceAtLeast(minX)
                        )
                    } else {
                        activeBounds.first
                    }
                    val animatedPillX by animateFloatAsState(
                        targetValue = pillTargetX,
                        animationSpec = if (!hasMeasuredBounds) {
                            androidx.compose.animation.core.snap()
                        } else {
                            spring(
                                dampingRatio = 0.76f,
                                stiffness = 190f
                            )
                        },
                        label = "navPillX"
                    )
                    val animatedPillWidth by animateFloatAsState(
                        targetValue = activeBounds.second,
                        animationSpec = if (!hasMeasuredBounds) {
                            androidx.compose.animation.core.snap()
                        } else {
                            spring(
                                dampingRatio = 0.76f,
                                stiffness = 190f
                            )
                        },
                        label = "navPillWidth"
                    )
                    var pillJump by remember(collapsed) { mutableStateOf(false) }
                    LaunchedEffect(homeTab) {
                        if (homeTab != previousTab) {
                            previousTab = homeTab
                            if (!isDraggingPill) {
                                pillJump = true
                            }
                        }
                    }
                    val pillScale by animateFloatAsState(
                        targetValue = when {
                            isDraggingPill -> 1.05f
                            pillJump -> 1.08f
                            else -> 1f
                        },
                        animationSpec = spring(
                            dampingRatio = 0.70f,
                            stiffness = 180f
                        ),
                        finishedListener = { pillJump = false },
                        label = "navPillScale"
                    )
                    val pillHopY by animateFloatAsState(
                        targetValue = if (pillJump && !isDraggingPill) with(navDensity) { -2.dp.toPx() } else 0f,
                        animationSpec = spring(
                            dampingRatio = 0.70f,
                            stiffness = 180f
                        ),
                        label = "navPillHopY"
                    )
                    val rawStretch = if (hasMeasuredBounds) {
                        val velRatio = (abs(pillTargetX - animatedPillX) / with(navDensity) { 120.dp.toPx() }).coerceIn(0f, 0.16f)
                        (velRatio + if (isDraggingPill) 0.05f else 0f).coerceIn(0f, 0.16f)
                    } else {
                        0f
                    }
                    val animatedStretch by animateFloatAsState(
                        targetValue = rawStretch,
                        animationSpec = spring(
                            dampingRatio = 0.70f,
                            stiffness = 280f
                        ),
                        label = "navPillStretch"
                    )

                    if (!collapsed) {
                        val useGlassPill = LocalLiquidGlassEnabled.current && isLiquidGlassSupported()
                        Box(
                            modifier = Modifier
                                .sharedBounds(
                                    sharedContentState = rememberSharedContentState(key = "nav_bar_shell"),
                                    animatedVisibilityScope = this@AnimatedContent,
                                    resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds
                                )
                                .fillMaxWidth()
                                .height(64.dp)
                                .liquidGlass(
                                    backdrop = backdrop,
                                    shape = RoundedCornerShape(50),
                                    useOpticalLens = useOpticalLens,
                                    surfaceAlpha = 0.32f
                                )
                                .clip(RoundedCornerShape(50))
                                .pointerInput(navItems.size) {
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
                                            if (nearest != null && nearest != homeTab) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                if (nearest != 1) openedCollection = null
                                                homeTab = nearest
                                            }
                                        },
                                        onDragEnd = { isDraggingPill = false },
                                        onDragCancel = { isDraggingPill = false }
                                    )
                                }
                                .padding(5.dp)
                        ) {
                            if (animatedPillWidth > 0f) {
                                val displayX = if (isDraggingPill) pillTargetX else animatedPillX
                                Box(
                                    modifier = Modifier
                                        .offset { IntOffset(displayX.roundToInt(), 0) }
                                        .width(with(navDensity) { animatedPillWidth.toDp() })
                                        .fillMaxHeight()
                                        .graphicsLayer {
                                            scaleX = pillScale * (1f + animatedStretch)
                                            scaleY = pillScale * (1f - animatedStretch * 0.5f)
                                            translationY = pillHopY
                                        }
                                        .then(
                                            if (useGlassPill) {
                                                Modifier
                                                    .background(
                                                        Color.White.copy(alpha = if (AppColors.IsLight) 0.45f else 0.14f),
                                                        RoundedCornerShape(50)
                                                    )
                                                    .border(
                                                        width = 0.6.dp,
                                                        color = Color.White.copy(alpha = if (AppColors.IsLight) 0.65f else 0.12f),
                                                        shape = RoundedCornerShape(50)
                                                    )
                                            } else {
                                                Modifier
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                Color.White.copy(alpha = 0.24f),
                                                                Color.White.copy(alpha = 0.09f)
                                                            )
                                                        ),
                                                        RoundedCornerShape(50)
                                                    )
                                                    .border(
                                                        width = 1.dp,
                                                        brush = Brush.verticalGradient(
                                                            listOf(
                                                                Color.White.copy(alpha = 0.55f),
                                                                Color.White.copy(alpha = 0.15f)
                                                            )
                                                        ),
                                                        shape = RoundedCornerShape(50)
                                                    )
                                            }
                                        )
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                navItems.forEach { (idx, icon, label) ->
                                    val selected = homeTab == idx
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .onPlaced { coords ->
                                                tabBounds[idx] = coords.positionInParent().x to coords.size.width.toFloat()
                                            }
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                if (idx != 1) openedCollection = null
                                                homeTab = idx
                                            },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = label,
                                            tint = if (selected) AppColors.AccentGold else AppColors.TextPrimary.copy(alpha = 0.80f),
                                            modifier = Modifier
                                                .then(
                                                    if (selected) {
                                                        Modifier.sharedElement(
                                                            sharedContentState = rememberSharedContentState(key = "active_tab_icon"),
                                                            animatedVisibilityScope = this@AnimatedContent
                                                        )
                                                    } else Modifier
                                                )
                                                .size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = label,
                                            color = if (selected) AppColors.AccentGold else AppColors.TextPrimary.copy(alpha = 0.80f),
                                            fontSize = 10.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Collapsed bar: single active-tab pill + Scroll-To-Top action button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val activeItem = navItems[homeTab]
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .sharedBounds(
                                        sharedContentState = rememberSharedContentState(key = "nav_bar_shell"),
                                        animatedVisibilityScope = this@AnimatedContent,
                                        resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds
                                    )
                                    .size(54.dp)
                                    .liquidGlass(
                                        backdrop = backdrop,
                                        shape = CircleShape,
                                        useOpticalLens = useOpticalLens,
                                        surfaceAlpha = 0.16f
                                    )
                                    .clip(CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        navScrollConnection.expand()
                                    }
                            ) {
                                Icon(
                                    imageVector = activeItem.second,
                                    contentDescription = activeItem.third,
                                    tint = AppColors.TextPrimary,
                                    modifier = Modifier
                                        .sharedElement(
                                            sharedContentState = rememberSharedContentState(key = "active_tab_icon"),
                                            animatedVisibilityScope = this@AnimatedContent
                                        )
                                        .size(22.dp)
                                )
                            }

                            // Instant Scroll-To-Top Up Arrow
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(54.dp)
                                    .liquidGlass(
                                        backdrop = backdrop,
                                        shape = CircleShape,
                                        useOpticalLens = useOpticalLens,
                                        surfaceAlpha = 0.16f
                                    )
                                    .clip(CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        navScrollConnection.expand()
                                        scope.launch { activeGridState.scrollToItem(0) }
                                    }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowUp,
                                    contentDescription = "Scroll to top",
                                    tint = AppColors.TextPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
                }

                val activeLoadingMessage = publishingStatus ?: downloadingPresetName?.let { "Loading $it..." }
                if (activeLoadingMessage != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        LiquidGlassLoadingCard(
                            message = activeLoadingMessage,
                            backdrop = backdrop,
                            useOpticalLens = useOpticalLens
                        )
                    }
                }

                var lastMenuTarget by remember { mutableStateOf<Pair<WallpaperProject, Offset>?>(null) }
                if (projectMenuTarget != null) {
                    lastMenuTarget = projectMenuTarget
                }
                AnimatedVisibility(
                    visible = projectMenuTarget != null,
                    enter = fadeIn(tween(260, easing = FastOutSlowInEasing)),
                    exit = fadeOut(tween(200, easing = FastOutSlowInEasing))
                ) {
                    val activeTarget = lastMenuTarget
                    if (activeTarget != null) {
                        val (project, anchor) = activeTarget
                        BackHandler(enabled = projectMenuTarget != null) { projectMenuTarget = null }
                        val menuDensity = LocalDensity.current
                        val menuShape = RoundedCornerShape(20.dp)
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.28f))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { projectMenuTarget = null }
                        ) {
                            val menuWidthPx = with(menuDensity) { 210.dp.toPx() }
                            val menuHeightPx = with(menuDensity) { 210.dp.toPx() }
                            val marginPx = with(menuDensity) { 12.dp.toPx() }
                            val gapPx = with(menuDensity) { 6.dp.toPx() }
                            val maxW = constraints.maxWidth.toFloat()
                            val maxH = constraints.maxHeight.toFloat()
                            val posX = (anchor.x - menuWidthPx).coerceIn(
                                marginPx,
                                (maxW - menuWidthPx - marginPx).coerceAtLeast(marginPx)
                            )
                            val posY = (anchor.y + gapPx).coerceIn(
                                marginPx,
                                (maxH - menuHeightPx - marginPx).coerceAtLeast(marginPx)
                            )

                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(posX.roundToInt(), posY.roundToInt()) }
                                    .width(210.dp)
                                    .animateEnterExit(
                                        enter = fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                                            expandVertically(
                                                animationSpec = tween(340, easing = FastOutSlowInEasing),
                                                expandFrom = Alignment.Top
                                            ) +
                                            scaleIn(
                                                initialScale = 0.92f,
                                                transformOrigin = TransformOrigin(0.9f, 0f),
                                                animationSpec = tween(320, easing = FastOutSlowInEasing)
                                            ),
                                        exit = fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                                            shrinkVertically(
                                                animationSpec = tween(220, easing = FastOutSlowInEasing),
                                                shrinkTowards = Alignment.Top
                                            ) +
                                            scaleOut(
                                                targetScale = 0.94f,
                                                transformOrigin = TransformOrigin(0.9f, 0f),
                                                animationSpec = tween(200, easing = FastOutSlowInEasing)
                                            )
                                    )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(
                                            elevation = 18.dp,
                                            shape = menuShape,
                                            ambientColor = Color.Black.copy(alpha = 0.45f),
                                            spotColor = Color.Black.copy(alpha = 0.45f)
                                        )
                                        .liquidGlass(
                                            backdrop = backdrop,
                                            shape = menuShape,
                                            useOpticalLens = false,
                                            surfaceAlpha = 0.72f
                                        )
                                        .background(
                                            color = Color(0xFF0D0E14).copy(alpha = 0.46f),
                                            shape = menuShape
                                        )
                                        .border(
                                            width = 1.2.dp,
                                            brush = Brush.linearGradient(
                                                colors = listOf(
                                                    Color.White.copy(alpha = 0.78f),
                                                    Color.White.copy(alpha = 0.18f),
                                                    Color.White.copy(alpha = 0.14f),
                                                    Color.White.copy(alpha = 0.55f)
                                                )
                                            ),
                                            shape = menuShape
                                        )
                                        .clip(menuShape)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {}
                                        .padding(vertical = 6.dp)
                                ) {
                            ProjectDropdownItem(
                                label = "Edit",
                                icon = Icons.Rounded.Edit
                            ) {
                                projectMenuTarget = null
                                onOpenStudio(project)
                            }
                            ProjectDropdownItem(
                                label = "Set as Wallpaper",
                                icon = Icons.Rounded.Wallpaper
                            ) {
                                projectMenuTarget = null
                                scope.launch {
                                    repo.setActive(project.id)
                                    project.config.saveToSharedPreferences(
                                        context = context,
                                        backgroundImagePath = project.originalImagePath,
                                        foregroundImagePath = project.foregroundImagePath
                                    )
                                    loadProjects()
                                    snackbarHostState.showSnackbar("\"${project.name}\" marked as active wallpaper")
                                }
                            }
                            ProjectDropdownItem(
                                label = "Duplicate",
                                icon = Icons.Rounded.ContentCopy
                            ) {
                                projectMenuTarget = null
                                scope.launch {
                                    isLoading = true
                                    repo.duplicateProject(project)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    loadProjects()
                                    snackbarHostState.showSnackbar("Project duplicated")
                                }
                            }
                            if (BuildConfig.DEBUG && GitHubCatalogPublisher.isAllowed(context)) {
                                ProjectDropdownItem(
                                    label = "Publish to Catalog",
                                    icon = Icons.Rounded.CloudUpload
                                ) {
                                    projectMenuTarget = null
                                    publishTarget = project
                                }
                            }
                            HorizontalDivider(
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                            )
                            ProjectDropdownItem(
                                label = "Delete",
                                icon = Icons.Rounded.DeleteOutline,
                                isDestructive = true
                            ) {
                                projectMenuTarget = null
                                deleteTarget = project
                            }
                        }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = showSortMenu,
                    enter = fadeIn(tween(260, easing = FastOutSlowInEasing)),
                    exit = fadeOut(tween(200, easing = FastOutSlowInEasing))
                ) {
                    BackHandler(enabled = showSortMenu) { showSortMenu = false }
                    val sortDensity = LocalDensity.current
                    val sortMenuShape = RoundedCornerShape(20.dp)
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.24f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { showSortMenu = false }
                    ) {
                        val menuWidthPx = with(sortDensity) { 170.dp.toPx() }
                        val menuHeightPx = with(sortDensity) { 110.dp.toPx() }
                        val marginPx = with(sortDensity) { 12.dp.toPx() }
                        val gapPx = with(sortDensity) { 4.dp.toPx() }
                        val maxW = constraints.maxWidth.toFloat()
                        val maxH = constraints.maxHeight.toFloat()
                        val posX = (sortMenuAnchor.x - menuWidthPx).coerceIn(
                            marginPx,
                            (maxW - menuWidthPx - marginPx).coerceAtLeast(marginPx)
                        )
                        val posY = (sortMenuAnchor.y + gapPx).coerceIn(
                            marginPx,
                            (maxH - menuHeightPx - marginPx).coerceAtLeast(marginPx)
                        )

                        Box(
                            modifier = Modifier
                                .offset { IntOffset(posX.roundToInt(), posY.roundToInt()) }
                                .width(170.dp)
                                .animateEnterExit(
                                    enter = fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                                        expandVertically(
                                            animationSpec = tween(300, easing = FastOutSlowInEasing),
                                            expandFrom = Alignment.Top
                                        ) +
                                        scaleIn(
                                            initialScale = 0.92f,
                                            transformOrigin = TransformOrigin(0.9f, 0f),
                                            animationSpec = tween(280, easing = FastOutSlowInEasing)
                                        ),
                                    exit = fadeOut(tween(180, easing = FastOutSlowInEasing)) +
                                        shrinkVertically(
                                            animationSpec = tween(200, easing = FastOutSlowInEasing),
                                            shrinkTowards = Alignment.Top
                                        ) +
                                        scaleOut(
                                            targetScale = 0.94f,
                                            transformOrigin = TransformOrigin(0.9f, 0f),
                                            animationSpec = tween(180, easing = FastOutSlowInEasing)
                                        )
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(
                                        elevation = 18.dp,
                                        shape = sortMenuShape,
                                        ambientColor = Color.Black.copy(alpha = 0.45f),
                                        spotColor = Color.Black.copy(alpha = 0.45f)
                                    )
                                    .liquidGlass(
                                        backdrop = backdrop,
                                        shape = sortMenuShape,
                                        useOpticalLens = false,
                                        surfaceAlpha = 0.72f
                                    )
                                    .background(
                                        color = Color(0xFF0D0E14).copy(alpha = 0.46f),
                                        shape = sortMenuShape
                                    )
                                    .border(
                                        width = 1.2.dp,
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = 0.78f),
                                                Color.White.copy(alpha = 0.18f),
                                                Color.White.copy(alpha = 0.14f),
                                                Color.White.copy(alpha = 0.55f)
                                            )
                                        ),
                                        shape = sortMenuShape
                                    )
                                    .clip(sortMenuShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {}
                                    .padding(vertical = 6.dp)
                            ) {
                                ProjectDropdownItem(
                                    label = "Recent",
                                    icon = if (sortMode == "recent") Icons.Rounded.Check else Icons.AutoMirrored.Rounded.Sort
                                ) {
                                    sortMode = "recent"
                                    showSortMenu = false
                                }
                                HorizontalDivider(
                                    color = Color.White.copy(alpha = 0.14f),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
                                )
                                ProjectDropdownItem(
                                    label = "Name",
                                    icon = if (sortMode == "name") Icons.Rounded.Check else Icons.AutoMirrored.Rounded.Sort
                                ) {
                                    sortMode = "name"
                                    showSortMenu = false
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    previewSheetState?.let { (item, wpData, wpConfig) ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val isFavSheet = favoriteRemoteIds.contains(item.id)
        var sheetFavPop by remember(item.id) { mutableStateOf(false) }
        val sheetFavScale by animateFloatAsState(
            targetValue = if (sheetFavPop) 1.22f else 1f,
            animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f),
            finishedListener = { sheetFavPop = false },
            label = "sheetFavScale"
        )

        ModalBottomSheet(
            onDismissRequest = { previewSheetState = null },
            sheetState = sheetState,
            containerColor = Color(0xFF0E0E12),
            scrimColor = Color.Black.copy(alpha = 0.68f),
            dragHandle = null,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            CompositionLocalProvider(LocalAppBackdrop provides null) {
                Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title,
                        color = AppColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    )
                    if (BuildConfig.DEBUG && GitHubCatalogPublisher.isAllowed(context)) {
                        Box(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(42.dp)
                                .liquidGlass(shape = CircleShape)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    deleteCatalogTarget = item
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete from Catalog",
                                tint = Color(0xFFFF6B6B),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .liquidGlass(shape = CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                previewSheetState = null
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = AppColors.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                WallpaperPreview(
                    data = wpData,
                    config = wpConfig,
                    showFrame = true,
                    modifier = Modifier.height(350.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassHeartButton(
                        isFavorite = isFavSheet,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            favoriteRemoteIds = RemoteCatalogRepository.toggleFavorite(context, item.id)
                        },
                        size = 52.dp,
                        iconSize = 22.dp
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .liquidGlass(
                                shape = RoundedCornerShape(50),
                                isSelected = false
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.60f),
                                        Color.White.copy(alpha = 0.16f),
                                        Color.White.copy(alpha = 0.45f)
                                    )
                                ),
                                shape = RoundedCornerShape(50)
                            )
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                previewSheetState = null
                                applySheetPayload = Triple(item.title, wpData, wpConfig)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.action_apply_wallpaper),
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            }
        }
    }

    applySheetPayload?.let { (itemTitle, wpData, wpConfig) ->
        ApplyWallpaperBottomSheet(
            onSelectTarget = { target ->
                applySheetPayload = null
                scope.launch {
                    val result = WallpaperApplier.apply(
                        context = context,
                        data = wpData,
                        config = wpConfig,
                        target = target
                    )
                    result.onSuccess { msg ->
                        repo.saveImportedProject(
                            name = itemTitle,
                            originalPath = wpData.originalImagePath,
                            foregroundPath = wpData.foregroundImagePath,
                            config = wpConfig,
                            setAsActive = true
                        )
                        loadProjects()
                        if (msg != null) {
                            snackbarHostState.showSnackbar(msg)
                        } else if (target != WallpaperApplyTarget.LIVE_HOME_ONLY) {
                            awaitingDualLockTip = true
                        }
                    }.onFailure { err ->
                        snackbarHostState.showSnackbar(
                            String.format(applyFailedTemplate, err.message ?: "")
                        )
                    }
                }
            },
            onDismiss = { applySheetPayload = null }
        )
    }

    DualLockClockTipEffect(
        awaitingTip = awaitingDualLockTip,
        onAwaitingConsumed = { awaitingDualLockTip = false },
        onOpenClockHideGuide = onOpenClockHideGuide
    )

    deleteTarget?.let { target ->
        val deletedMsg = stringResource(R.string.msg_project_deleted)
        LiquidGlassAlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.dialog_delete_project_title), color = AppColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    stringResource(R.string.dialog_delete_project_msg, target.name),
                    color = AppColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteTarget = null
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        scope.launch {
                            repo.deleteProject(target.id)
                            loadProjects()
                            snackbarHostState.showSnackbar(deletedMsg)
                        }
                    }
                ) {
                    Text(stringResource(R.string.action_delete), color = Color(0xFFFF5252))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            }
        )
    }

    if (BuildConfig.DEBUG && GitHubCatalogPublisher.isAllowed(context)) {
        publishTarget?.let { target ->
            var titleInput by remember(target.id) { mutableStateOf(target.name) }
            var categoryInput by remember(target.id) { mutableStateOf("Featured") }
            var tokenInput by remember(target.id) {
                mutableStateOf(GitHubCatalogPublisher.getSavedToken(context))
            }
            var showTokenField by remember(target.id) { mutableStateOf(tokenInput.isBlank()) }
            val quickCategories = remember(catalogResponse) {
                val remoteCats = catalogResponse?.wallpapers
                    ?.map { it.category.trim() }
                    ?.filter { it.isNotEmpty() }
                    .orEmpty()
                (remoteCats + listOf("Featured", "Nature", "Minimal", "Abstract", "AMOLED"))
                    .distinctBy { it.lowercase() }
            }

            LiquidGlassAlertDialog(
                onDismissRequest = { publishTarget = null },
                title = {
                    Text(
                        "Publish to GitHub Catalog",
                        color = AppColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Debug-only: uploads assets & updates Depth-Catalog/wallpapers.json.",
                            color = AppColors.TextMuted,
                            fontSize = 12.sp
                        )
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            label = { Text("Title") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = AppColors.TextPrimary,
                                unfocusedTextColor = AppColors.TextPrimary,
                                focusedBorderColor = AppColors.AccentGold,
                                unfocusedBorderColor = AppColors.BorderDark
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = categoryInput,
                            onValueChange = { categoryInput = it },
                            label = { Text("Category") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = AppColors.TextPrimary,
                                unfocusedTextColor = AppColors.TextPrimary,
                                focusedBorderColor = AppColors.AccentGold,
                                unfocusedBorderColor = AppColors.BorderDark
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(quickCategories) { cat ->
                                val selected = categoryInput.equals(cat, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (selected) AppColors.AccentGold.copy(alpha = 0.24f)
                                            else Color.White.copy(alpha = 0.08f)
                                        )
                                        .clickable { categoryInput = cat }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        color = if (selected) AppColors.AccentGold else AppColors.TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                        if (!showTokenField && tokenInput.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "GitHub Token: Saved \u2713",
                                    color = AppColors.AccentGold,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Change",
                                    color = AppColors.TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { showTokenField = true }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        } else {
                            OutlinedTextField(
                                value = tokenInput,
                                onValueChange = { tokenInput = it },
                                label = { Text("GitHub Catalog Token (saved on device)") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = AppColors.TextPrimary,
                                    unfocusedTextColor = AppColors.TextPrimary,
                                    focusedBorderColor = AppColors.AccentGold,
                                    unfocusedBorderColor = AppColors.BorderDark
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = tokenInput.isNotBlank() && titleInput.isNotBlank(),
                        onClick = {
                            val token = tokenInput.trim()
                            val title = titleInput.trim()
                            val category = categoryInput.trim().ifBlank { "Featured" }
                            GitHubCatalogPublisher.saveToken(context, token)
                            publishTarget = null
                            scope.launch {
                                try {
                                    publishingStatus = "Preparing upload..."
                                    val newItem = GitHubCatalogPublisher.publishProject(
                                        context = context,
                                        token = token,
                                        project = target,
                                        title = title,
                                        category = category,
                                        onStatus = { status -> publishingStatus = status }
                                    )
                                    val current = catalogResponse
                                    if (current != null) {
                                        val updated = current.copy(
                                            wallpapers = listOf(newItem) + current.wallpapers.filterNot { it.id == newItem.id }
                                        )
                                        catalogResponse = updated
                                        RemoteCatalogRepository.saveCatalogCache(context, updated)
                                    } else {
                                        loadCatalog(forceRefresh = true)
                                    }
                                    publishingStatus = null
                                    snackbarHostState.showSnackbar("Published \"$title\" to Depth-Catalog!")
                                } catch (e: Exception) {
                                    publishingStatus = null
                                    snackbarHostState.showSnackbar("Publish failed: ${e.message}")
                                }
                            }
                        }
                    ) {
                        Text("Publish", color = AppColors.AccentGold, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { publishTarget = null }) {
                        Text("Cancel", color = AppColors.TextSecondary)
                    }
                }
            )
        }

        deleteCatalogTarget?.let { target ->
            var tokenInput by remember(target.id) {
                mutableStateOf(GitHubCatalogPublisher.getSavedToken(context))
            }
            LiquidGlassAlertDialog(
                onDismissRequest = { deleteCatalogTarget = null },
                title = {
                    Text(
                        "Delete from Catalog",
                        color = AppColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Debug-only: remove \"${target.title}\" and its files from Depth-Catalog?",
                            color = AppColors.TextSecondary,
                            fontSize = 13.sp
                        )
                        if (tokenInput.isBlank()) {
                            OutlinedTextField(
                                value = tokenInput,
                                onValueChange = { tokenInput = it },
                                label = { Text("GitHub PAT (repo scope)") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = AppColors.TextPrimary,
                                    unfocusedTextColor = AppColors.TextPrimary,
                                    focusedBorderColor = AppColors.AccentGold,
                                    unfocusedBorderColor = AppColors.BorderDark
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = tokenInput.isNotBlank(),
                        onClick = {
                            val token = tokenInput.trim()
                            GitHubCatalogPublisher.saveToken(context, token)
                            deleteCatalogTarget = null
                            previewSheetState = null
                            scope.launch {
                                try {
                                    publishingStatus = "Deleting from catalog..."
                                    GitHubCatalogPublisher.deleteCatalogWallpaper(
                                        context = context,
                                        token = token,
                                        item = target,
                                        onStatus = { status -> publishingStatus = status }
                                    )
                                    val current = catalogResponse
                                    if (current != null) {
                                        val updated = current.copy(
                                            wallpapers = current.wallpapers.filterNot { it.id == target.id }
                                        )
                                        catalogResponse = updated
                                        RemoteCatalogRepository.saveCatalogCache(context, updated)
                                    } else {
                                        loadCatalog(forceRefresh = true)
                                    }
                                    publishingStatus = null
                                    snackbarHostState.showSnackbar("Removed \"${target.title}\" from Depth-Catalog!")
                                } catch (e: Exception) {
                                    publishingStatus = null
                                    snackbarHostState.showSnackbar("Delete failed: ${e.message}")
                                }
                            }
                        }
                    ) {
                        Text("Delete", color = Color(0xFFFF6B6B), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { deleteCatalogTarget = null }) {
                        Text("Cancel", color = AppColors.TextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
private fun RemoteGridContent(
    items: List<RemoteWallpaperItem>,
    gridState: LazyGridState,
    isLoading: Boolean,
    error: String?,
    baseUrl: String,
    favoriteIds: Set<String>,
    topPadding: Dp = 8.dp,
    onRetry: () -> Unit,
    onToggleFav: (String) -> Unit,
    onClickItem: (RemoteWallpaperItem) -> Unit
) {
    when {
        isLoading -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topPadding, bottom = 100.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = false
            ) {
                items(6) {
                    WallpaperSkeletonCard(shape = RoundedCornerShape(18.dp))
                }
            }
        }
        error != null -> {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .liquidGlass(shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WifiOff,
                        contentDescription = null,
                        tint = AppColors.AccentGold,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = error,
                    color = AppColors.TextSecondary,
                    fontSize = 13.5.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .liquidGlass(shape = RoundedCornerShape(50), isSelected = true)
                        .clickable(onClick = onRetry)
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_retry),
                        color = AppColors.AccentGold,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        else -> {
            val pageSize = 10
            var visibleCount by remember(items) {
                mutableIntStateOf(pageSize.coerceAtMost(items.size))
            }
            val displayedItems = remember(items, visibleCount) {
                items.take(visibleCount)
            }
            val previewCache = remember { mutableStateMapOf<String, WallpaperData>() }
            LaunchedEffect(gridState, items.size) {
                snapshotFlow {
                    gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                }.collect { lastIdx ->
                    if (visibleCount < items.size && lastIdx >= (visibleCount - 4).coerceAtLeast(0)) {
                        visibleCount = (visibleCount + pageSize).coerceAtMost(items.size)
                    }
                }
            }
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topPadding, bottom = 110.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(displayedItems, key = { it.id }) { item ->
                    RemoteWallpaperCard(
                        item = item,
                        baseUrl = baseUrl,
                        cachedData = previewCache[item.id],
                        onAssetsLoaded = { data -> previewCache[item.id] = data },
                        isFavorite = item.id in favoriteIds,
                        onToggleFavorite = { onToggleFav(item.id) },
                        onClick = { onClickItem(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CollectionGroupCard(
    category: String,
    items: List<RemoteWallpaperItem>,
    baseUrl: String,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val coverUrl = remember(items, baseUrl) {
        items.firstOrNull()?.let { it.resolveUrl(baseUrl, it.thumb) }
    }
    val shape = RoundedCornerShape(18.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "collectionCardScale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .liquidGlass(shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(9f / 14f)
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
        ) {
            if (coverUrl != null) {
                AsyncImage(
                    model = ImageRequest.Builder(context).data(coverUrl).crossfade(true).build(),
                    contentDescription = category,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${items.size} items",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = category,
                color = AppColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Tap to explore collection",
                color = AppColors.TextMuted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun EmptyProjectsState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp)
            .padding(bottom = 120.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = CircleShape,
                    ambientColor = AppColors.AccentGold.copy(alpha = 0.2f),
                    spotColor = AppColors.AccentGold.copy(alpha = 0.2f)
                )
                .background(AppColors.SecondaryBg, CircleShape)
                .border(2.dp, AppColors.AccentGold.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Wallpaper,
                contentDescription = null,
                tint = AppColors.AccentGold,
                modifier = Modifier.size(40.dp)
            )
        }
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "No Wallpapers Yet",
            color = AppColors.TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tap Create Wallpaper below to build your first depth composition.",
            color = AppColors.TextSecondary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CenteredEmptyText(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 36.dp)
            .padding(bottom = 90.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = AppColors.TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            color = AppColors.TextSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LiquidGlassHeartButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 34.dp,
    iconSize: androidx.compose.ui.unit.Dp = 17.dp
) {
    var pop by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pop) 1.25f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 520f),
        finishedListener = { pop = false },
        label = "heartPopScale"
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1A1B20).copy(alpha = 0.58f),
                        Color(0xFF2C2E35).copy(alpha = 0.42f),
                        Color.White.copy(alpha = 0.16f)
                    )
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.88f),
                        Color.White.copy(alpha = 0.20f),
                        Color.White.copy(alpha = 0.15f),
                        Color.White.copy(alpha = 0.72f)
                    )
                ),
                shape = CircleShape
            )
            .clickable {
                pop = true
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun RemoteWallpaperCard(
    item: RemoteWallpaperItem,
    baseUrl: String,
    cachedData: WallpaperData?,
    onAssetsLoaded: (WallpaperData) -> Unit,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val screenRatio = remember(context) { getRealScreenAspectRatio(context) }
    val shape = RoundedCornerShape(18.dp)
    val wpConfig = remember(item.config) { item.config.toWallpaperConfig() }
    var previewData by remember(item.id, baseUrl) { mutableStateOf(cachedData) }

    LaunchedEffect(item.id, baseUrl) {
        if (previewData != null) return@LaunchedEffect
        val (bgPath, fgPath) = try {
            RemoteCatalogRepository.getOrCachePreviewAssets(context, baseUrl, item)
        } catch (_: Exception) {
            return@LaunchedEffect
        }
        val data = WallpaperData(
            originalImagePath = bgPath,
            sourceImagePath = bgPath,
            foregroundImagePath = fgPath
        )
        previewData = data
        onAssetsLoaded(data)
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "remoteCardScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(screenRatio)
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .liquidGlass(shape = shape)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        val loaded = previewData
        if (loaded != null) {
            WallpaperPreview(
                data = loaded,
                config = wpConfig,
                showFrame = false,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            WallpaperSkeletonCard(
                modifier = Modifier.fillMaxSize(),
                shape = shape
            )
        }

        LiquidGlassHeartButton(
            isFavorite = isFavorite,
            onClick = onToggleFavorite,
            size = 34.dp,
            iconSize = 17.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
        )
    }
}

@Composable
private fun ProjectDropdownItem(
    label: String,
    icon: ImageVector,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val color = if (isDestructive) Color(0xFFFF5C5C) else Color.White
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 11.dp)
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Stable
class FloatingNavScrollConnection(
    private val scrollThresholdPx: Float
) : NestedScrollConnection {

    var isCollapsed by mutableStateOf(false)
        private set

    private var accumulatedScroll = 0f

    fun expand() {
        isCollapsed = false
        accumulatedScroll = 0f
    }

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource
    ): Offset {
        val dy = consumed.y
        if (dy == 0f) return Offset.Zero

        if ((dy < 0f && accumulatedScroll > 0f) || (dy > 0f && accumulatedScroll < 0f)) {
            accumulatedScroll = 0f
        }

        accumulatedScroll += dy

        if (accumulatedScroll < -scrollThresholdPx && !isCollapsed) {
            isCollapsed = true
            accumulatedScroll = 0f
        } else if (accumulatedScroll > scrollThresholdPx && isCollapsed) {
            isCollapsed = false
            accumulatedScroll = 0f
        }

        return Offset.Zero
    }
}

@Composable
fun rememberFloatingNavScrollConnection(): FloatingNavScrollConnection {
    val thresholdPx = with(LocalDensity.current) { 28.dp.toPx() }
    return remember(thresholdPx) { FloatingNavScrollConnection(thresholdPx) }
}

@Composable
private fun CollectionCoverflowCarousel(
    items: List<RemoteWallpaperItem>,
    categories: List<String>,
    selectedCategory: String?,
    baseUrl: String,
    favoriteIds: Set<String>,
    isHighPerformance: Boolean,
    topPadding: Dp,
    onSelectCategory: (String?) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onClickItem: (RemoteWallpaperItem) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val screenRatio = remember(context) { getRealScreenAspectRatio(context) }
    val previewCache = remember { mutableStateMapOf<String, WallpaperData>() }
    val virtualCount = remember(items.size) {
        if (items.size <= 1) items.size else items.size * 10_000
    }
    val startPage = remember(items.size) {
        if (items.size <= 1) 0 else items.size * 5_000
    }
    val pagerState = rememberPagerState(initialPage = startPage, pageCount = { virtualCount })

    LaunchedEffect(selectedCategory, items.size) {
        if (pagerState.currentPage != startPage && virtualCount > 0) {
            pagerState.scrollToPage(startPage)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topPadding, bottom = 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Category filter pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
        ) {
            items(categories, key = { it }) { cat ->
                val selected = selectedCategory == cat
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .liquidGlass(shape = RoundedCornerShape(50), isSelected = selected)
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelectCategory(cat) }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cat,
                        color = if (selected) AppColors.AccentGold else AppColors.TextPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        // Center-focused Coverflow Pager
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 66.dp),
            pageSpacing = 12.dp,
            beyondViewportPageCount = if (isHighPerformance) 2 else 1,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { page ->
            val item = items[page % items.size]
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                .let { abs(it) }
                .coerceIn(0f, 1f)
            val cardScale = lerp(1f, 0.78f, pageOffset)
            val cardAlpha = lerp(1f, 0.62f, pageOffset)
            val blurRadius = lerp(0f, 6f, pageOffset).dp
            val isFocused = page == pagerState.currentPage
            val shape = RoundedCornerShape(26.dp)

            val wpConfig = remember(item.config, isHighPerformance) {
                val base = item.config.toWallpaperConfig()
                if (isHighPerformance && base.depthEnabled) {
                    base.copy(
                        parallaxEnabled = true,
                        gyroParallaxEnabled = true,
                        parallaxStrength = base.parallaxStrength.coerceAtLeast(0.55f)
                    )
                } else {
                    base
                }
            }

            var previewData by remember(item.id, baseUrl) { mutableStateOf(previewCache[item.id]) }
            LaunchedEffect(item.id, baseUrl) {
                if (previewData != null) return@LaunchedEffect
                val (bgPath, fgPath) = try {
                    RemoteCatalogRepository.getOrCachePreviewAssets(context, baseUrl, item)
                } catch (_: Exception) {
                    return@LaunchedEffect
                }
                val data = WallpaperData(
                    originalImagePath = bgPath,
                    sourceImagePath = bgPath,
                    foregroundImagePath = fgPath
                )
                previewData = data
                previewCache[item.id] = data
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(1f - pageOffset),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight(0.92f)
                        .aspectRatio(screenRatio)
                        .graphicsLayer {
                            scaleX = cardScale
                            scaleY = cardScale
                            alpha = cardAlpha
                        }
                        .then(
                            if (isHighPerformance && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0.2.dp) {
                                Modifier.blur(blurRadius)
                            } else {
                                Modifier
                            }
                        )
                        .liquidGlass(shape = shape)
                        .clip(shape)
                        .clickable {
                            if (isFocused) {
                                onClickItem(item)
                            } else {
                                scope.launch { pagerState.animateScrollToPage(page) }
                            }
                        }
                ) {
                    val loaded = previewData
                    if (loaded != null) {
                        WallpaperPreview(
                            data = loaded,
                            config = wpConfig,
                            showFrame = false,
                            allowCompactGyro = isHighPerformance && isFocused,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        WallpaperSkeletonCard(
                            modifier = Modifier.fillMaxSize(),
                            shape = shape
                        )
                    }

                    if (isFocused) {
                        LiquidGlassHeartButton(
                            isFavorite = item.id in favoriteIds,
                            onClick = { onToggleFavorite(item.id) },
                            size = 36.dp,
                            iconSize = 18.dp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        )
                    }
                }
            }
        }

        // Active wallpaper title, category & index counter
        val activeIndex = if (items.isEmpty()) 0 else pagerState.currentPage % items.size
        val activeItem = items.getOrNull(activeIndex)
        if (activeItem != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .liquidGlass(shape = RoundedCornerShape(50))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = activeItem.title,
                    color = AppColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text(
                    text = activeItem.category,
                    color = AppColors.AccentGold,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${activeIndex + 1}/${items.size}",
                    color = AppColors.TextMuted,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

package com.dipesht16.riftwalls.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import androidx.compose.ui.res.stringResource
import com.dipesht16.riftwalls.R
import com.dipesht16.riftwalls.data.model.StickerItem
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.data.service.StickerStorage
import com.dipesht16.riftwalls.ui.theme.AppColors
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID
import kotlin.math.roundToInt

private const val MAX_STICKERS_PER_WALLPAPER = 5

@Composable
fun StickersTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var savedStickers by remember { mutableStateOf(StickerStorage.listSavedStickers(context)) }
    var selectedStickerId by remember {
        mutableStateOf(config.stickers.firstOrNull()?.id)
    }
    var isProcessingCutout by remember { mutableStateOf(false) }

    fun addStickerPathToWallpaper(path: String) {
        if (config.stickers.size >= MAX_STICKERS_PER_WALLPAPER) {
            onShowMessage("Maximum $MAX_STICKERS_PER_WALLPAPER stickers per wallpaper")
            return
        }
        val newItem = StickerItem(
            id = UUID.randomUUID().toString(),
            imagePath = path,
            x = 0.50f,
            y = 0.45f,
            scale = 0.36f,
            rotation = 0f,
            opacity = 1f,
            layer = "behind_subject"
        )
        onConfigChanged(config.copy(stickers = config.stickers + newItem))
        selectedStickerId = newItem.id
    }

    val importPngLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val savedPath = StickerStorage.importStickerFromUri(context, uri)
            if (savedPath != null) {
                savedStickers = StickerStorage.listSavedStickers(context)
                addStickerPathToWallpaper(savedPath)
                onShowMessage("Sticker imported & saved to My Stickers")
            } else {
                onShowMessage("Could not import sticker image")
            }
        }
    }

    val cutoutPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isProcessingCutout = true
            val savedPath = StickerStorage.createCutoutStickerFromUri(context, uri)
            isProcessingCutout = false
            if (savedPath != null) {
                savedStickers = StickerStorage.listSavedStickers(context)
                addStickerPathToWallpaper(savedPath)
                onShowMessage("Cutout sticker created & saved to My Stickers")
            } else {
                onShowMessage("No subject detected for sticker cutout")
            }
        }
    }

    val selectedSticker = config.stickers.firstOrNull { it.id == selectedStickerId }
        ?: config.stickers.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .alpha(if (isEnabled) 1f else 0.45f)
    ) {
        // Action buttons: Import PNG & Create Cutout from Photo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .liquidGlass(shape = RoundedCornerShape(14.dp), isSelected = true)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = isEnabled && !isProcessingCutout) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        importPngLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddPhotoAlternate,
                    contentDescription = null,
                    tint = AppColors.AccentGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = stringResource(R.string.stickers_import_png),
                    color = AppColors.AccentGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .liquidGlass(shape = RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = isEnabled && !isProcessingCutout) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        cutoutPhotoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isProcessingCutout) {
                    CircularProgressIndicator(
                        color = AppColors.AccentGold,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.stickers_cutting),
                        color = AppColors.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = AppColors.TextPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.stickers_cutout_photo),
                        color = AppColors.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }

        // My Stickers (cached permanently on user's device)
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = stringResource(R.string.stickers_my_stickers, savedStickers.size),
            color = AppColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.stickers_saved_hint),
            color = AppColors.TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
        )
        if (savedStickers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                    .padding(vertical = 14.dp, horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.stickers_empty_hint),
                    color = AppColors.TextMuted,
                    fontSize = 11.sp
                )
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(savedStickers, key = { it.absolutePath }) { file ->
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
                            .clickable(enabled = isEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                addStickerPathToWallpaper(file.absolutePath)
                            }
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(file),
                            contentDescription = "Saved sticker",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(2.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.72f))
                                .clickable {
                                    StickerStorage.deleteSavedSticker(file.absolutePath)
                                    savedStickers = StickerStorage.listSavedStickers(context)
                                    val filtered = config.stickers.filterNot { it.imagePath == file.absolutePath }
                                    if (filtered.size != config.stickers.size) {
                                        onConfigChanged(config.copy(stickers = filtered))
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Delete sticker",
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }
            }
        }

        // Active stickers on current wallpaper
        if (config.stickers.isNotEmpty()) {
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.stickers_on_wallpaper, config.stickers.size, MAX_STICKERS_PER_WALLPAPER),
                color = AppColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(config.stickers, key = { it.id }) { item ->
                    val isSelected = selectedSticker?.id == item.id
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = if (isSelected) 0.16f else 0.06f))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) AppColors.AccentGold else Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable(enabled = isEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedStickerId = item.id
                            }
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(File(item.imagePath)),
                            contentDescription = "Active sticker",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(2.dp)
                                .size(17.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.78f))
                                .clickable {
                                    val updated = config.stickers.filterNot { it.id == item.id }
                                    onConfigChanged(config.copy(stickers = updated))
                                    if (selectedStickerId == item.id) {
                                        selectedStickerId = updated.firstOrNull()?.id
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove sticker",
                                tint = Color.White,
                                modifier = Modifier.size(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Selected sticker controls
        if (selectedSticker != null) {
            fun updateSelected(transform: (StickerItem) -> StickerItem) {
                val updated = config.stickers.map {
                    if (it.id == selectedSticker.id) transform(it) else it
                }
                onConfigChanged(config.copy(stickers = updated))
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.stickers_depth_layer),
                color = AppColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            val behindLabel = stringResource(R.string.stickers_behind_subject)
            val frontLabel = stringResource(R.string.stickers_in_front)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("behind_subject" to behindLabel, "in_front" to frontLabel).forEach { (layerKey, label) ->
                    val active = selectedSticker.layer == layerKey
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(50))
                            .then(if (active) Modifier.background(AppColors.AccentGold) else Modifier)
                            .clickable(enabled = isEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                updateSelected { it.copy(layer = layerKey) }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (active) Color.Black else AppColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            DepthSliderRow(
                label = stringResource(R.string.label_size),
                valueText = "${(selectedSticker.scale * 100f).roundToInt()}%",
                value = selectedSticker.scale,
                min = 0.10f,
                max = 2.00f,
                isEnabled = isEnabled,
                onValueChange = { v -> updateSelected { it.copy(scale = v) } },
                onReset = { updateSelected { it.copy(scale = 0.36f) } }
            )
            Spacer(modifier = Modifier.height(14.dp))
            DepthSliderRow(
                label = stringResource(R.string.label_pos_x),
                valueText = "${(selectedSticker.x * 100f).roundToInt()}%",
                value = selectedSticker.x,
                min = 0f,
                max = 2.0f,
                isEnabled = isEnabled,
                onValueChange = { v -> updateSelected { it.copy(x = v) } },
                onReset = { updateSelected { it.copy(x = 0.50f) } }
            )
            Spacer(modifier = Modifier.height(14.dp))
            DepthSliderRow(
                label = stringResource(R.string.label_pos_y),
                valueText = "${(selectedSticker.y * 100f).roundToInt()}%",
                value = selectedSticker.y,
                min = 0f,
                max = 2.0f,
                isEnabled = isEnabled,
                onValueChange = { v -> updateSelected { it.copy(y = v) } },
                onReset = { updateSelected { it.copy(y = 0.45f) } }
            )
            Spacer(modifier = Modifier.height(14.dp))
            DepthSliderRow(
                label = stringResource(R.string.label_rotation),
                valueText = "${selectedSticker.rotation.roundToInt()}°",
                value = selectedSticker.rotation,
                min = -180f,
                max = 180f,
                isEnabled = isEnabled,
                onValueChange = { v -> updateSelected { it.copy(rotation = v) } },
                onReset = { updateSelected { it.copy(rotation = 0f) } }
            )
            Spacer(modifier = Modifier.height(14.dp))
            DepthSliderRow(
                label = stringResource(R.string.label_opacity),
                valueText = "${(selectedSticker.opacity * 100f).roundToInt()}%",
                value = selectedSticker.opacity,
                min = 0.05f,
                max = 1f,
                isEnabled = isEnabled,
                onValueChange = { v -> updateSelected { it.copy(opacity = v) } },
                onReset = { updateSelected { it.copy(opacity = 1f) } }
            )
        }

        if (!isEnabled) UnlockControlsHint()
    }
}

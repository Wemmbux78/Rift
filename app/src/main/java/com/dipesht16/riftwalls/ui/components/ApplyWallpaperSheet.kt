package com.dipesht16.riftwalls.ui.components

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.data.model.WallpaperData
import com.dipesht16.riftwalls.service.DepthWallpaperService
import com.dipesht16.riftwalls.ui.theme.AppColors

enum class WallpaperApplyTarget(val configKey: String) {
    LIVE_HOME_ONLY("home"),
    LIVE_LOCK_ONLY("lock"),
    LIVE_BOTH("both")
}

@Composable
fun ApplyWallpaperBottomSheet(
    onSelectTarget: (WallpaperApplyTarget) -> Unit,
    onDismiss: () -> Unit
) {
    val backdrop = LocalAppBackdrop.current
    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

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
                text = "Apply Wallpaper",
                color = AppColors.TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Choose where to display the live depth clock",
                color = AppColors.TextSecondary,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            ApplyTargetRow(
                icon = Icons.Rounded.Home,
                title = "Home Screen",
                subtitle = "Live depth clock on Home Screen only",
                onClick = { onSelectTarget(WallpaperApplyTarget.LIVE_HOME_ONLY) }
            )
            HorizontalDivider(
                color = Color.White.copy(alpha = 0.12f),
                thickness = 0.5.dp
            )
            ApplyTargetRow(
                icon = Icons.Rounded.Lock,
                title = "Lock Screen",
                subtitle = "Live depth clock on Lock Screen only",
                onClick = { onSelectTarget(WallpaperApplyTarget.LIVE_LOCK_ONLY) }
            )
            HorizontalDivider(
                color = Color.White.copy(alpha = 0.12f),
                thickness = 0.5.dp
            )
            ApplyTargetRow(
                icon = Icons.Rounded.Smartphone,
                title = "Home & Lock Screen",
                subtitle = "Live depth clock on both screens",
                accent = true,
                onClick = { onSelectTarget(WallpaperApplyTarget.LIVE_BOTH) }
            )
        }
    }
}

@Composable
private fun ApplyTargetRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Boolean = false,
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
            Text(
                text = title,
                color = AppColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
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
    @Suppress("RedundantSuspendModifier")
    suspend fun apply(
        context: Context,
        data: WallpaperData,
        config: WallpaperConfig,
        target: WallpaperApplyTarget
    ): Result<String?> = runCatching {
        val updatedConfig = config.copy(liveDisplayTarget = target.configKey)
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
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            context.startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER))
        }
        null
    }
}

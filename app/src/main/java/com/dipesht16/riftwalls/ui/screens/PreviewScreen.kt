package com.dipesht16.riftwalls.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.dipesht16.riftwalls.data.model.AppSettings
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.data.model.WallpaperData
import com.dipesht16.riftwalls.ui.components.LiquidGlassIconButton
import com.dipesht16.riftwalls.ui.components.LocalAppBackdrop
import com.dipesht16.riftwalls.ui.components.LocalLiquidGlassEnabled
import com.dipesht16.riftwalls.ui.components.LocalLiquidGlassOpticalLens
import com.dipesht16.riftwalls.ui.components.WallpaperPreview
import com.dipesht16.riftwalls.ui.theme.AppColors

@Composable
fun PreviewScreen(
    data: WallpaperData,
    config: WallpaperConfig,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val appSettings = remember { AppSettings.load(context) }
    val useOpticalLens = appSettings.liquidGlassLens
    val backdrop = rememberLayerBackdrop()

    CompositionLocalProvider(
        LocalAppBackdrop provides backdrop,
        LocalLiquidGlassEnabled provides !appSettings.reduceDynamicBlur,
        LocalLiquidGlassOpticalLens provides useOpticalLens
    ) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.PrimaryBg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
    ) {
        WallpaperPreview(
            data = data,
            config = config,
            showFrame = false,
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
        )

        // Consistent Liquid Glass Close button top-right
        LiquidGlassIconButton(
            icon = Icons.Rounded.Close,
            contentDescription = "Close Preview",
            backdrop = backdrop,
            useOpticalLens = useOpticalLens,
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .safeDrawingPadding()
                .padding(16.dp)
        )

        // Simulated Home Indicator
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(bottom = 8.dp)
                .width(134.dp)
                .height(5.dp)
                .background(Color.White.copy(alpha = 0.3f), RoundedCornerShape(2.5.dp))
        )
    }
    }
}

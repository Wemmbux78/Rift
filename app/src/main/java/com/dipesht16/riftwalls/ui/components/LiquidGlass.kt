package com.dipesht16.riftwalls.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dipesht16.riftwalls.ui.theme.AppColors
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight

val LocalAppBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }
val LocalLiquidGlassEnabled = staticCompositionLocalOf { true }
val LocalLiquidGlassOpticalLens = staticCompositionLocalOf { true }

fun isLiquidGlassSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

@Composable
fun Modifier.liquidGlass(
    backdrop: Backdrop? = LocalAppBackdrop.current,
    shape: CornerBasedShape = RoundedCornerShape(16.dp),
    isSelected: Boolean = false,
    useOpticalLens: Boolean = LocalLiquidGlassOpticalLens.current,
    surfaceAlpha: Float = if (AppColors.IsLight) 0.45f else 0.24f,
    blurRadiusDp: Float = 12f
): Modifier {
    val enabled = LocalLiquidGlassEnabled.current && isLiquidGlassSupported() && backdrop != null

    val tintColor = if (isSelected) {
        AppColors.AccentGold.copy(alpha = 0.22f)
    } else {
        AppColors.SecondaryBg.copy(alpha = surfaceAlpha)
    }

    // Ultra-lightweight frosted glass look for scrolling chips/cards, reduced blur mode, or Android < 13
    if (!enabled || backdrop == null) {
        val topSheen = if (isSelected) {
            AppColors.AccentGold.copy(alpha = 0.28f)
        } else if (AppColors.IsLight) {
            Color.White.copy(alpha = (surfaceAlpha + 0.16f).coerceAtMost(0.75f))
        } else {
            Color.White.copy(alpha = (surfaceAlpha * 0.42f).coerceIn(0.08f, 0.18f))
        }
        val bottomFill = if (isSelected) {
            AppColors.AccentGold.copy(alpha = 0.14f)
        } else {
            AppColors.SecondaryBg.copy(alpha = (surfaceAlpha + 0.14f).coerceAtMost(0.62f))
        }
        val borderBrush = if (isSelected) {
            Brush.verticalGradient(
                listOf(
                    AppColors.AccentGold.copy(alpha = 0.90f),
                    AppColors.AccentGold.copy(alpha = 0.45f)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (AppColors.IsLight) 0.72f else 0.26f),
                    Color.White.copy(alpha = if (AppColors.IsLight) 0.28f else 0.08f)
                )
            )
        }
        return this
            .background(Brush.verticalGradient(listOf(topSheen, bottomFill)), shape)
            .border(0.9.dp, borderBrush, shape)
    }

    // Cap live GPU blur radius for consistent 120Hz frame pacing & lower GPU thermals
    val effectiveBlurDp = blurRadiusDp.coerceIn(4f, 14f)

    return this.drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            vibrancy()
            blur(effectiveBlurDp.dp.toPx())
            if (useOpticalLens) {
                lens(
                    refractionHeight = 6.dp.toPx(),
                    refractionAmount = 10.dp.toPx(),
                    depthEffect = true,
                    chromaticAberration = true
                )
            }
        },
        highlight = {
            Highlight.Default
        },
        onDrawSurface = {
            drawRect(tintColor)
        }
    )
}

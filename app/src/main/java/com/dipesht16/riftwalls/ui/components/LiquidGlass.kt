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

    // Zero-GPU-blur smoked-glass gradient fallback (used when Dynamic Blur is OFF, on inner scrolling chips, or Android < 13)
    if (!enabled || backdrop == null) {
        val isOverlayOrContainer = backdrop != null
        val fillBrush = when {
            isSelected && AppColors.IsLight -> Brush.verticalGradient(
                listOf(
                    Color(0xFFFFF6DE).copy(alpha = 0.96f),
                    Color(0xFFF6E2AE).copy(alpha = 0.98f)
                )
            )
            isSelected -> Brush.verticalGradient(
                listOf(
                    Color(0xFF3E3216).copy(alpha = if (isOverlayOrContainer) 0.97f else 0.94f),
                    Color(0xFF241D0C).copy(alpha = if (isOverlayOrContainer) 0.98f else 0.96f)
                )
            )
            AppColors.IsLight && isOverlayOrContainer -> Brush.verticalGradient(
                listOf(
                    Color(0xFFFCFDFF).copy(alpha = 0.97f),
                    Color(0xFFF1F4FA).copy(alpha = 0.98f),
                    Color(0xFFE6EBF4).copy(alpha = 0.99f)
                )
            )
            AppColors.IsLight -> Brush.verticalGradient(
                listOf(
                    Color(0xFFFFFFFF).copy(alpha = 0.94f),
                    Color(0xFFECEFF6).copy(alpha = 0.96f)
                )
            )
            isOverlayOrContainer -> Brush.verticalGradient(
                // Rich opaque obsidian-slate gradient so bottom sheets, dialogs, dropdowns & bars never bleed through
                listOf(
                    Color(0xFF1F2331).copy(alpha = 0.97f),
                    Color(0xFF141722).copy(alpha = 0.98f),
                    Color(0xFF0C0E15).copy(alpha = 0.99f)
                )
            )
            else -> Brush.verticalGradient(
                // Elevated dark-slate gradient for inner chips/buttons inside cards (zero blur cost, clear separation)
                listOf(
                    Color(0xFF262B3B).copy(alpha = 0.93f),
                    Color(0xFF1A1E2A).copy(alpha = 0.95f)
                )
            )
        }

        val borderBrush = if (isSelected) {
            Brush.verticalGradient(
                listOf(
                    AppColors.AccentGold.copy(alpha = 0.92f),
                    AppColors.AccentGold.copy(alpha = 0.45f)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (AppColors.IsLight) 0.85f else 0.24f),
                    Color.White.copy(alpha = if (AppColors.IsLight) 0.35f else 0.08f)
                )
            )
        }

        return this
            .background(fillBrush, shape)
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

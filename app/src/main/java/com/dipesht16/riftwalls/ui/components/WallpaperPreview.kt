package com.dipesht16.riftwalls.ui.components

import com.dipesht16.riftwalls.service.ChargingEffectRenderer
import androidx.compose.ui.graphics.asComposeRenderEffect
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.HardwareRenderer
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RenderNode
import android.graphics.Typeface
import android.hardware.HardwareBuffer
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.ImageReader
import android.os.Build
import com.dipesht16.riftwalls.service.BitmapLoader
import com.dipesht16.riftwalls.service.ClockDrawPass
import com.dipesht16.riftwalls.service.ClockGlassRenderer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import androidx.compose.ui.res.stringResource
import com.dipesht16.riftwalls.R
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.data.model.WallpaperData
import com.dipesht16.riftwalls.ui.theme.AppColors
import com.dipesht16.riftwalls.ui.theme.FontHelper
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt

@Composable
fun WallpaperPreview(
    data: WallpaperData,
    config: WallpaperConfig,
    modifier: Modifier = Modifier,
    showFrame: Boolean = true,
    showGrid: Boolean = false,
    wakeReplayToken: Int = 0,
    chargeReplayToken: Int = 0,
    customTextReplayToken: Int = 0,
    previewChargeTier: String = ChargingEffectRenderer.TIER_DEFAULT,
    previewHomeFraming: Boolean = false,
    previewTonePreset: String = "auto",
    allowCompactGyro: Boolean = false
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    val chargeFx = remember { ChargingEffectRenderer() }
    val chargeAnim = remember { Animatable(1f) }
    var handledChargeToken by remember { mutableIntStateOf(chargeReplayToken) }
    LaunchedEffect(chargeReplayToken) {
        if (chargeReplayToken > 0 && chargeReplayToken != handledChargeToken) {
            handledChargeToken = chargeReplayToken
            chargeAnim.snapTo(0f)
            chargeAnim.animateTo(
                1f,
                animationSpec = tween(config.chargingDurationMs.coerceIn(1000, 5000), easing = LinearEasing)
            )
        }
    }
    val chargeT = if (chargeReplayToken > 0) chargeAnim.value else 1f
    val activeChargeTier = if (config.chargingSpeedModeEnabled) previewChargeTier else ChargingEffectRenderer.TIER_DEFAULT
    val activeChargeStyle = ChargingEffectRenderer.resolveStyle(config, activeChargeTier)
    val chargeLayer = config.chargingLayer
    val hasOriginalFile = remember(data.originalImagePath) {
        data.originalImagePath != null && File(data.originalImagePath).exists()
    }
    val hasForegroundFile = remember(data.foregroundImagePath) {
        data.foregroundImagePath != null && File(data.foregroundImagePath).exists()
    }
    val hasSubjectLayer = config.depthEnabled && hasOriginalFile && hasForegroundFile
    val chargePlaying = chargeT < 0.999f && activeChargeStyle != "off"
    val wholeSceneRefraction = chargePlaying && (chargeLayer == "both" || !hasSubjectLayer)
    val bgOnlyRefraction = chargePlaying && chargeLayer == "bg_only" && hasSubjectLayer
    val fgOnlyRefraction = chargePlaying && chargeLayer == "subject_only" && hasSubjectLayer

    val previewContent: @Composable () -> Unit = {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (wholeSceneRefraction) {
                        chargeFx.set(activeChargeStyle, chargeT, activeChargeTier)
                        renderEffect = chargeFx.refraction(size.width, size.height)?.asComposeRenderEffect()
                    } else {
                        renderEffect = null
                    }
                }
                .background(AppColors.SecondaryBg)
        ) {
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }

            val needsAnim = config.animatedGradientEnabled || config.glassShimmerEnabled
            val baseAnimPhase = if (needsAnim) {
                val infiniteTransition = rememberInfiniteTransition(label = "clockAnim")
                val durationMs = (5000f / config.animationSpeed.coerceIn(0.25f, 3f)).roundToInt().coerceAtLeast(1500)
                infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = durationMs, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "animPhase"
                ).value
            } else 0f

            val parallaxActive = config.parallaxEnabled
            val gyroPreviewActive = parallaxActive && config.gyroParallaxEnabled && (showFrame || allowCompactGyro || widthPx >= 500f)
            val (tiltX, tiltY) = rememberGyroParallaxOffset(enabled = gyroPreviewActive)
            val glintSync = if (gyroPreviewActive && config.liquidGlassClockEnabled && config.glassShimmerEnabled) {
                tiltX * 0.18f
            } else 0f
            val animPhase = ((baseAnimPhase + glintSync) % 1f + 1f) % 1f
            val strength = if (parallaxActive) config.parallaxStrength.coerceIn(0.2f, 1.0f) else 0f
            val maxPreviewShiftPx = widthPx * 0.045f * strength
            val pShiftX = if (gyroPreviewActive) tiltX * maxPreviewShiftPx else 0f
            val pShiftY = if (gyroPreviewActive) tiltY * maxPreviewShiftPx else 0f
            val pScalePad = if (gyroPreviewActive) 0.08f * strength else 0f

            val bgWakeMode = config.wakeWallpaperMotion
            val rawSubjMode = config.wakeSubjectMotion
            val fgWakeMode = if (rawSubjMode == "sync") bgWakeMode else rawSubjMode

            val clockDurMs = if (config.wakeClockStyle == "off") 0 else config.wakeClockDurationMs.coerceIn(500, 5000)
            val bgWallDurMs = if (bgWakeMode == "off") 0 else config.wakeWallpaperDurationMs.coerceIn(500, 5000)
            val fgWallDurMs = when {
                fgWakeMode == "off" -> 0
                rawSubjMode == "sync" -> config.wakeWallpaperDurationMs.coerceIn(500, 5000)
                else -> config.wakeSubjectDurationMs.coerceIn(500, 5000)
            }
            val hasCustomTextWake = config.customTextEnabled && config.customText.isNotBlank() && config.customTextAnimStyle != "off"
            val customTextDelayMs = if (hasCustomTextWake) config.customTextAnimDelayMs.coerceIn(0, 2000) else 0
            val customTextDurMs = if (hasCustomTextWake) config.customTextAnimDurationMs.coerceIn(500, 5000) else 0
            val customTextTotalMs = if (hasCustomTextWake) customTextDelayMs + customTextDurMs else 0

            val totalMs = maxOf(clockDurMs, bgWallDurMs, fgWallDurMs, customTextTotalMs, 1)
            val wakeAnim = remember { Animatable(1f) }
            var handledWakeToken by remember { mutableIntStateOf(wakeReplayToken) }
            LaunchedEffect(wakeReplayToken) {
                if (wakeReplayToken > 0 && wakeReplayToken != handledWakeToken) {
                    handledWakeToken = wakeReplayToken
                    wakeAnim.snapTo(0f)
                    wakeAnim.animateTo(1f, animationSpec = tween(durationMillis = totalMs, easing = LinearEasing))
                }
            }

            val customTextSoloAnim = remember { Animatable(1f) }
            var handledCustomTextToken by remember { mutableIntStateOf(customTextReplayToken) }
            LaunchedEffect(customTextReplayToken) {
                if (customTextReplayToken > 0 && customTextReplayToken != handledCustomTextToken) {
                    handledCustomTextToken = customTextReplayToken
                    val soloTotal = maxOf(customTextTotalMs, 1)
                    customTextSoloAnim.snapTo(0f)
                    customTextSoloAnim.animateTo(1f, animationSpec = tween(durationMillis = soloTotal, easing = LinearEasing))
                }
            }

            val wakeProgress = wakeAnim.value.coerceIn(0f, 1f)
            val isWakePlaying = wakeReplayToken > 0 && wakeProgress < 0.999f
            val wakeT = if (clockDurMs > 0) (wakeProgress * totalMs / clockDurMs).coerceIn(0f, 1f) else 1f
            val bgWallT = if (bgWallDurMs > 0) (wakeProgress * totalMs / bgWallDurMs).coerceIn(0f, 1f) else 1f
            val fgWallT = if (fgWallDurMs > 0) (wakeProgress * totalMs / fgWallDurMs).coerceIn(0f, 1f) else 1f

            val isCustomTextSoloPlaying = customTextReplayToken > 0 && customTextSoloAnim.value < 0.999f
            val customTextAnimT = when {
                !hasCustomTextWake || customTextDurMs <= 0 -> 1f
                isCustomTextSoloPlaying -> {
                    val elapsed = customTextSoloAnim.value * customTextTotalMs
                    ((elapsed - customTextDelayMs) / customTextDurMs.toFloat()).coerceIn(0f, 1f)
                }
                isWakePlaying -> {
                    val elapsed = wakeProgress * totalMs
                    ((elapsed - customTextDelayMs) / customTextDurMs.toFloat()).coerceIn(0f, 1f)
                }
                else -> 1f
            }
            val invWake = 1f - wakeT
            val easedWake = 1f - invWake * invWake * invWake * invWake
            val invBg = 1f - bgWallT
            val easedBg = 1f - invBg * invBg * invBg * invBg
            val invFg = 1f - fgWallT
            val easedFg = 1f - invFg * invFg * invFg * invFg

            val bgAnimActive = isWakePlaying && bgWallT < 1f
            val fgAnimActive = isWakePlaying && fgWallT < 1f
            val bgRem = 1f - easedBg
            val fgRem = 1f - easedFg

            val wakeBgExtra = if (bgAnimActive) {
                when (bgWakeMode) {
                    "zoom_out" -> 0.055f * bgRem
                    "zoom_in" -> 0.042f * easedBg
                    "drift", "drift_right", "rise", "drop" -> 0.055f * bgRem
                    "tilt_cw", "tilt_ccw" -> 0.075f * bgRem
                    "fade_in" -> 0.032f * bgRem
                    else -> 0f
                }
            } else 0f
            val wakeFgExtra = if (fgAnimActive) {
                when (fgWakeMode) {
                    "zoom_out" -> 0.075f * fgRem
                    "zoom_in" -> 0.058f * easedFg
                    "drift", "drift_right", "rise", "drop" -> 0.055f * fgRem
                    "tilt_cw", "tilt_ccw" -> 0.06f * fgRem
                    "fade_in" -> 0.036f * fgRem
                    else -> 0f
                }
            } else 0f

            val wakeBgShiftX = when {
                bgAnimActive && bgWakeMode == "drift" -> -widthPx * 0.042f * bgRem
                bgAnimActive && bgWakeMode == "drift_right" -> widthPx * 0.042f * bgRem
                else -> 0f
            }
            val wakeBgShiftY = when {
                bgAnimActive && (bgWakeMode == "drift" || bgWakeMode == "drift_right") -> heightPx * 0.016f * bgRem
                bgAnimActive && bgWakeMode == "rise" -> heightPx * 0.028f * bgRem
                bgAnimActive && bgWakeMode == "drop" -> -heightPx * 0.028f * bgRem
                else -> 0f
            }
            val wakeBgRotateDeg = when {
                bgAnimActive && bgWakeMode == "tilt_cw" -> 2.4f * bgRem
                bgAnimActive && bgWakeMode == "tilt_ccw" -> -2.4f * bgRem
                else -> 0f
            }
            val wakeBgAlpha = if (bgAnimActive && bgWakeMode == "fade_in") {
                (0.15f + 0.85f * easedBg).coerceIn(0f, 1f)
            } else 1f

            val wakeFgShiftX = when {
                fgAnimActive && fgWakeMode == "drift" -> -widthPx * 0.062f * fgRem
                fgAnimActive && fgWakeMode == "drift_right" -> widthPx * 0.062f * fgRem
                else -> 0f
            }
            val wakeFgShiftY = when {
                fgAnimActive && (fgWakeMode == "drift" || fgWakeMode == "drift_right") -> heightPx * 0.026f * fgRem
                fgAnimActive && fgWakeMode == "rise" -> heightPx * 0.048f * fgRem
                fgAnimActive && fgWakeMode == "drop" -> -heightPx * 0.042f * fgRem
                else -> 0f
            }
            val wakeFgRotateDeg = when {
                fgAnimActive && fgWakeMode == "tilt_cw" -> 3.0f * fgRem
                fgAnimActive && fgWakeMode == "tilt_ccw" -> -3.0f * fgRem
                else -> 0f
            }
            val wakeFgAlpha = if (fgAnimActive && fgWakeMode == "fade_in") {
                (0.08f + 0.92f * easedFg).coerceIn(0f, 1f)
            } else 1f

            var clockWakeScaleX = 1f
            var clockWakeScaleY = 1f
            var clockWakeAlpha = 1f
            var clockWakeTranslateY = 0f
            var clockWakeRotateDeg = 0f
            val isStretchDown = isWakePlaying && config.wakeClockStyle == "stretch_down" && wakeT < 1f
            val isCurtainReveal = isWakePlaying && config.wakeClockStyle == "curtain" && wakeT < 1f
            if (isWakePlaying && wakeT < 1f) {
                when (config.wakeClockStyle) {
                    "curtain" -> {
                        clockWakeTranslateY = heightPx * 0.022f * (1f - easedWake)
                        clockWakeAlpha = (0.45f + 0.55f * easedWake).coerceIn(0f, 1f)
                    }
                    "stretch" -> {
                        val rem = 1f - easedWake
                        clockWakeScaleY = 1f + 0.14f * rem
                        clockWakeScaleX = 1f - 0.05f * rem
                        clockWakeAlpha = (0.65f + 0.35f * easedWake).coerceIn(0f, 1f)
                    }
                    "pop" -> {
                        val rawPop = 1f - 0.18f * exp(-6.5f * wakeT) * cos(7.5f * wakeT)
                        clockWakeScaleX = rawPop
                        clockWakeScaleY = rawPop
                        clockWakeAlpha = (0.35f + 0.65f * (wakeT * 2.2f).coerceIn(0f, 1f)).coerceIn(0f, 1f)
                    }
                    "elastic" -> {
                        val rawBounce = 1f - 0.30f * exp(-5.0f * wakeT) * cos(10.5f * wakeT)
                        clockWakeScaleX = rawBounce
                        clockWakeScaleY = rawBounce
                        clockWakeAlpha = (0.20f + 0.80f * (wakeT * 2.5f).coerceIn(0f, 1f)).coerceIn(0f, 1f)
                    }
                    "rise" -> {
                        val rem = 1f - easedWake
                        clockWakeTranslateY = heightPx * 0.038f * rem
                        val s = 0.95f + 0.05f * easedWake
                        clockWakeScaleX = s
                        clockWakeScaleY = s
                        clockWakeAlpha = (0.25f + 0.75f * easedWake).coerceIn(0f, 1f)
                    }
                    "drop" -> {
                        val springY = exp(-5.8f * wakeT) * cos(6.2f * wakeT)
                        clockWakeTranslateY = -heightPx * 0.044f * springY
                        val s = 0.96f + 0.04f * easedWake
                        clockWakeScaleX = s
                        clockWakeScaleY = s
                        clockWakeAlpha = (0.20f + 0.80f * (wakeT * 2.2f).coerceIn(0f, 1f)).coerceIn(0f, 1f)
                    }
                    "zoom_focus" -> {
                        val rem = 1f - easedWake
                        val s = 1f + 0.22f * rem
                        clockWakeScaleX = s
                        clockWakeScaleY = s
                        clockWakeAlpha = (0.18f + 0.82f * easedWake).coerceIn(0f, 1f)
                    }
                    "expand_x" -> {
                        val rem = 1f - easedWake
                        clockWakeScaleX = 0.52f + 0.48f * easedWake
                        clockWakeScaleY = 1f + 0.05f * rem
                        clockWakeAlpha = (0.25f + 0.75f * easedWake).coerceIn(0f, 1f)
                    }
                    "swing" -> {
                        val rem = 1f - easedWake
                        clockWakeScaleY = 0.16f + 0.84f * easedWake
                        clockWakeScaleX = 0.94f + 0.06f * easedWake
                        clockWakeRotateDeg = 5.5f * rem
                        clockWakeAlpha = (0.20f + 0.80f * easedWake).coerceIn(0f, 1f)
                    }
                    "tilt" -> {
                        val springDecay = exp(-6.0f * wakeT) * cos(7.0f * wakeT)
                        clockWakeRotateDeg = -3.8f * springDecay
                        val s = 1f - 0.08f * (1f - easedWake)
                        clockWakeScaleX = s
                        clockWakeScaleY = s
                        clockWakeAlpha = (0.4f + 0.6f * easedWake).coerceIn(0f, 1f)
                    }
                    "breathe" -> {
                        val rem = 1f - easedWake
                        val s = 1f + 0.12f * rem
                        clockWakeScaleX = s
                        clockWakeScaleY = s
                        clockWakeAlpha = (0.3f + 0.7f * easedWake).coerceIn(0f, 1f)
                    }
                }
            }

            val activePhotoScale = if (previewHomeFraming && config.separateHomeFraming) config.homePhotoScale else config.photoScale
            val activePhotoOffX = if (previewHomeFraming && config.separateHomeFraming) config.homePhotoOffsetX else config.photoOffsetX
            val activePhotoOffY = if (previewHomeFraming && config.separateHomeFraming) config.homePhotoOffsetY else config.photoOffsetY

            val bgTransformModifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = activePhotoScale.coerceIn(1f, 3f) * (1f + pScalePad + wakeBgExtra)
                    scaleX = s
                    scaleY = s
                    rotationZ = wakeBgRotateDeg
                    alpha = wakeBgAlpha
                    translationX = activePhotoOffX * widthPx * 0.5f + pShiftX * 0.4f + wakeBgShiftX
                    translationY = activePhotoOffY * heightPx * 0.5f + pShiftY * 0.4f + wakeBgShiftY
                    if (bgOnlyRefraction) {
                        chargeFx.set(activeChargeStyle, chargeT, activeChargeTier)
                        renderEffect = chargeFx.refraction(size.width, size.height)?.asComposeRenderEffect()
                    } else {
                        renderEffect = null
                    }
                }

            val fgTransformModifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = activePhotoScale.coerceIn(1f, 3f) * (1f + pScalePad + wakeFgExtra)
                    scaleX = s
                    scaleY = s
                    rotationZ = wakeFgRotateDeg
                    alpha = wakeFgAlpha
                    translationX = activePhotoOffX * widthPx * 0.5f + pShiftX * 1.0f + wakeFgShiftX
                    translationY = activePhotoOffY * heightPx * 0.5f + pShiftY * 1.0f + wakeFgShiftY
                    if (fgOnlyRefraction) {
                        chargeFx.set(activeChargeStyle, chargeT, activeChargeTier)
                        renderEffect = chargeFx.refraction(size.width, size.height)?.asComposeRenderEffect()
                    } else {
                        renderEffect = null
                    }
                }

            val toneColorFilter = remember(config.timeOfDayToneEnabled, previewTonePreset) {
                if (config.timeOfDayToneEnabled) {
                    androidx.compose.ui.graphics.ColorFilter.colorMatrix(
                        androidx.compose.ui.graphics.ColorMatrix(
                            ClockGlassRenderer.buildTimeOfDayColorMatrix(previewTonePreset)
                        )
                    )
                } else {
                    null
                }
            }

            val coilTargetWidthPx = if (showFrame) {
                (widthPx * 3f).roundToInt().coerceAtLeast(1080)
            } else if (widthPx >= 500f) {
                (widthPx * 1.5f).roundToInt().coerceAtLeast(1080)
            } else {
                widthPx.roundToInt().coerceAtLeast(100)
            }

            // Layer 1: Background Image or Placeholder
            if (hasOriginalFile && data.originalImagePath != null) {
                val bgRequest = remember(data.originalImagePath, coilTargetWidthPx) {
                    ImageRequest.Builder(context)
                        .data(File(data.originalImagePath))
                        .size(coilTargetWidthPx)
                        .crossfade(false)
                        .build()
                }
                val bgPainter = rememberAsyncImagePainter(bgRequest)
                Image(
                    painter = bgPainter,
                    contentDescription = "Wallpaper background",
                    contentScale = ContentScale.Crop,
                    colorFilter = toneColorFilter,
                    modifier = bgTransformModifier
                )
                if (bgPainter.state is AsyncImagePainter.State.Loading) {
                    WallpaperSkeletonBox(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(0.dp)
                    )
                }
                if (chargePlaying && chargeLayer == "bg_only") {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawIntoCanvas { canvas ->
                            chargeFx.set(activeChargeStyle, chargeT, activeChargeTier)
                            chargeFx.drawOverlay(canvas.nativeCanvas, maskedToAlpha = false)
                        }
                    }
                }
            } else {
                val emptyIconSize = with(density) { (widthPx * 0.16f).coerceIn(28f, 160f).toDp() }
                val emptyTitleSp = with(density) { (widthPx * 0.052f).coerceIn(10f, 64f).toSp() }
                val emptySubtitleSp = with(density) { (widthPx * 0.036f).coerceIn(8f, 44f).toSp() }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wallpaper,
                        contentDescription = null,
                        tint = AppColors.AccentGold.copy(alpha = 0.6f),
                        modifier = Modifier.size(emptyIconSize)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.preview_tap_choose),
                        color = Color.White,
                        fontSize = emptyTitleSp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.preview_select_gallery),
                        color = AppColors.TextSecondary,
                        fontSize = emptySubtitleSp,
                        lineHeight = emptySubtitleSp * 1.25f,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val bgForClock by produceState<Bitmap?>(
                initialValue = null,
                key1 = data.originalImagePath,
                key2 = config.liquidGlassClockEnabled,
                key3 = widthPx to heightPx
            ) {
                value = if (data.originalImagePath != null &&
                    config.liquidGlassClockEnabled &&
                    widthPx > 1f &&
                    heightPx > 1f
                ) {
                    val sampleW = if (showFrame) widthPx.roundToInt() else (widthPx * 0.5f).roundToInt().coerceAtLeast(160)
                    val sampleH = if (showFrame) heightPx.roundToInt() else (heightPx * 0.5f).roundToInt().coerceAtLeast(320)
                    withContext(Dispatchers.IO) {
                        BitmapLoader.loadOptimizedBitmap(
                            data.originalImagePath,
                            sampleW,
                            sampleH
                        )
                    }
                } else {
                    null
                }
            }

            // Layer 2: Positioned & Transformed Clock (only when background is loaded)
            if (data.originalImagePath != null) {
                val typeface = remember(config.fontFamily) {
                    FontHelper.getTypeface(context, config.fontFamily)
                }
                val timeText = remember(config.clockFormat, config.is24HourFormat) {
                    formatPreviewClock(config.clockFormat, config.is24HourFormat)
                }
                val densityPx = density.density
                val clockPass = if (config.depthEnabled && config.depthMode != "Standard") {
                    ClockDrawPass.BACK_ONLY
                } else {
                    ClockDrawPass.ALL
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = pShiftX * 0.7f
                            translationY = pShiftY * 0.7f + clockWakeTranslateY
                            rotationZ = clockWakeRotateDeg
                            scaleX = clockWakeScaleX
                            scaleY = if (isStretchDown) 0.38f + 0.62f * easedWake else clockWakeScaleY
                            alpha = clockWakeAlpha
                            transformOrigin = TransformOrigin(
                                config.horizontalPos.coerceIn(0f, 1f),
                                if (isStretchDown && size.height > 0f) {
                                    ClockGlassRenderer.clockTopY(
                                        size.width.roundToInt(), size.height.roundToInt(),
                                        config, typeface, timeText
                                    ) / size.height
                                } else config.verticalPos.coerceIn(0f, 1f)
                            )
                        }
                ) {
                    drawIntoCanvas { canvas ->
                        val nc = canvas.nativeCanvas
                        val saved = nc.save()
                        if (isCurtainReveal) {
                            val box = ClockGlassRenderer.clockBox(
                                size.width.roundToInt(), size.height.roundToInt(),
                                config, typeface, timeText
                            )
                            val pad = 18f * densityPx
                            val fullH = (box.height() + pad * 2f).coerceAtLeast(1f)
                            val clipTop = (box.bottom + pad) - fullH * easedWake
                            nc.clipRect(0f, clipTop, size.width, size.height)
                        }
                        val drawDigits: () -> Unit = {
                            ClockGlassRenderer.drawClockLayer(
                                canvas = nc,
                                canvasWidth = size.width.roundToInt(),
                                canvasHeight = size.height.roundToInt(),
                                density = densityPx,
                                timeText = timeText,
                                config = config,
                                typeface = typeface,
                                backgroundBitmap = bgForClock,
                                pass = clockPass,
                                animPhase = animPhase
                            )
                        }
                        drawDigits()
                        if (chargePlaying && chargeLayer != "subject_only") {
                            chargeFx.set(activeChargeStyle, chargeT, activeChargeTier)
                            chargeFx.digits(nc, size.height.roundToInt(), drawDigits)
                        }
                        nc.restoreToCount(saved)
                    }
                }
            }

            // Layer 2b: Custom Stickers (behind foreground subject)
            val stickerBitmapMap = remember(config.stickers.map { it.imagePath }.distinct()) {
                val map = mutableMapOf<String, Bitmap>()
                config.stickers.forEach { item ->
                    if (!map.containsKey(item.imagePath) && File(item.imagePath).exists()) {
                        BitmapFactory.decodeFile(item.imagePath)?.let { map[item.imagePath] = it }
                    }
                }
                map
            }
            if (config.stickers.any { it.layer == "behind_subject" }) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = pShiftX * 0.85f
                            translationY = pShiftY * 0.85f
                        }
                ) {
                    drawIntoCanvas { canvas ->
                        ClockGlassRenderer.drawStickersLayer(
                            canvas = canvas.nativeCanvas,
                            canvasWidth = size.width.roundToInt(),
                            canvasHeight = size.height.roundToInt(),
                            stickers = config.stickers,
                            targetLayer = "behind_subject",
                            resolveBitmap = { path -> stickerBitmapMap[path] }
                        )
                    }
                }
            }

            if (chargePlaying && chargeLayer == "both") {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIntoCanvas { canvas ->
                        chargeFx.set(activeChargeStyle, chargeT, activeChargeTier)
                        chargeFx.drawOverlay(canvas.nativeCanvas, maskedToAlpha = false, alphaScale = 0.85f)
                    }
                }
            }

            // Layer 3: Foreground transparent cutout subject (with optional alpha-masked charging overlay)
            if (hasSubjectLayer && data.foregroundImagePath != null) {
                val fgRequest = remember(data.foregroundImagePath, coilTargetWidthPx) {
                    ImageRequest.Builder(context)
                        .data(File(data.foregroundImagePath))
                        .size(coilTargetWidthPx)
                        .crossfade(false)
                        .build()
                }
                val maskFgCharge = chargePlaying && (chargeLayer == "subject_only" || chargeLayer == "both")
                if (maskFgCharge) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(fgRequest),
                            contentDescription = "Foreground subject",
                            contentScale = ContentScale.Crop,
                            colorFilter = toneColorFilter,
                            modifier = fgTransformModifier
                        )
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawIntoCanvas { canvas ->
                                chargeFx.set(activeChargeStyle, chargeT, activeChargeTier)
                                val intensity = if (chargeLayer == "subject_only") 1.0f else 0.45f
                                chargeFx.drawOverlay(canvas.nativeCanvas, maskedToAlpha = true, alphaScale = intensity)
                            }
                        }
                    }
                } else {
                    Image(
                        painter = rememberAsyncImagePainter(fgRequest),
                        contentDescription = "Foreground subject",
                        contentScale = ContentScale.Crop,
                        colorFilter = toneColorFilter,
                        modifier = fgTransformModifier
                    )
                }
            }

            // Layer 3b: Forward clock part (Hours Forward / Minutes Forward) drawn over subject
            if (data.originalImagePath != null && config.depthEnabled && config.depthMode != "Standard") {
                val typeface = remember(config.fontFamily) {
                    FontHelper.getTypeface(context, config.fontFamily)
                }
                val timeText = remember(config.clockFormat, config.is24HourFormat) {
                    formatPreviewClock(config.clockFormat, config.is24HourFormat)
                }
                val densityPx = density.density
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = pShiftX * 0.7f
                            translationY = pShiftY * 0.7f + clockWakeTranslateY
                            rotationZ = clockWakeRotateDeg
                            scaleX = clockWakeScaleX
                            scaleY = if (isStretchDown) 0.38f + 0.62f * easedWake else clockWakeScaleY
                            alpha = clockWakeAlpha
                            transformOrigin = TransformOrigin(
                                config.horizontalPos.coerceIn(0f, 1f),
                                if (isStretchDown && size.height > 0f) {
                                    ClockGlassRenderer.clockTopY(
                                        size.width.roundToInt(), size.height.roundToInt(),
                                        config, typeface, timeText
                                    ) / size.height
                                } else config.verticalPos.coerceIn(0f, 1f)
                            )
                        }
                ) {
                    drawIntoCanvas { canvas ->
                        val nc = canvas.nativeCanvas
                        val saved = nc.save()
                        if (isCurtainReveal) {
                            val box = ClockGlassRenderer.clockBox(
                                size.width.roundToInt(), size.height.roundToInt(),
                                config, typeface, timeText
                            )
                            val pad = 18f * densityPx
                            val fullH = (box.height() + pad * 2f).coerceAtLeast(1f)
                            val clipTop = (box.bottom + pad) - fullH * easedWake
                            nc.clipRect(0f, clipTop, size.width, size.height)
                        }
                        val drawDigits: () -> Unit = {
                            ClockGlassRenderer.drawClockLayer(
                                canvas = nc,
                                canvasWidth = size.width.roundToInt(),
                                canvasHeight = size.height.roundToInt(),
                                density = densityPx,
                                timeText = timeText,
                                config = config,
                                typeface = typeface,
                                backgroundBitmap = bgForClock,
                                pass = ClockDrawPass.FRONT_ONLY,
                                animPhase = animPhase
                            )
                        }
                        drawDigits()
                        if (chargePlaying && chargeLayer != "subject_only") {
                            chargeFx.set(activeChargeStyle, chargeT, activeChargeTier)
                            chargeFx.digits(nc, size.height.roundToInt(), drawDigits)
                        }
                        nc.restoreToCount(saved)
                    }
                }
            }

            // Layer 3c: Custom Stickers (in front of subject & clock)
            if (config.stickers.any { it.layer == "in_front" }) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = pShiftX * 1.2f
                            translationY = pShiftY * 1.2f
                        }
                ) {
                    drawIntoCanvas { canvas ->
                        ClockGlassRenderer.drawStickersLayer(
                            canvas = canvas.nativeCanvas,
                            canvasWidth = size.width.roundToInt(),
                            canvasHeight = size.height.roundToInt(),
                            stickers = config.stickers,
                            targetLayer = "in_front",
                            resolveBitmap = { path -> stickerBitmapMap[path] }
                        )
                    }
                }
            }

            // Layer 4: Date widget (HUD element on top)
            if (config.showDate) {
                val dateText = remember(config.dateFormat, config.dateAllCaps, config.dateLocale) {
                    formatPreviewDate(config.dateFormat, config.dateAllCaps, config.dateLocale)
                }
                if (config.liquidGlassClockEnabled && config.dateLiquidGlassEnabled) {
                    val densityPx = density.density
                    val dateTypeface = remember(config.dateFont) {
                        FontHelper.getTypeface(context, config.dateFont)
                    }
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                translationX = pShiftX * 0.7f
                                translationY = pShiftY * 0.7f
                            }
                    ) {
                        drawIntoCanvas { canvas ->
                            ClockGlassRenderer.drawDateLayer(
                                canvas = canvas.nativeCanvas,
                                canvasWidth = size.width.roundToInt(),
                                canvasHeight = size.height.roundToInt(),
                                density = densityPx,
                                dateText = dateText,
                                config = config,
                                backgroundBitmap = bgForClock,
                                alignTop = true,
                                dateTypeface = dateTypeface,
                                shimmerPhase = animPhase
                            )
                        }
                    }
                } else {
                    val dateOffsetX = ((config.dateHorizontalPos - 0.5f) * widthPx).roundToInt()
                    val dateY = (config.dateVerticalPos * heightPx).roundToInt()
                    val dateFontSp = with(density) { (config.dateFontSize * widthPx).toSp() }
                    val dateFontFamily = remember(config.dateFont) {
                        FontHelper.getComposeFontFamily(context, config.dateFont)
                    }

                    val dateAngle = when (config.dateOrientation) {
                        "vertical_down" -> 90f
                        "vertical_up" -> -90f
                        else -> 0f
                    }
                    Text(
                        text = dateText,
                        color = Color(config.dateColor),
                        fontSize = dateFontSp,
                        fontFamily = dateFontFamily,
                        fontWeight = if (config.dateBold) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            shadow = if (config.dateShadowEnabled) {
                                Shadow(
                                    color = Color.Black.copy(alpha = 0.54f),
                                    offset = Offset(0f, with(density) { 2.dp.toPx() }),
                                    blurRadius = with(density) { 4.dp.toPx() }
                                )
                            } else {
                                null
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(dateOffsetX, dateY) }
                            .graphicsLayer {
                                rotationZ = dateAngle
                                translationX = pShiftX * 0.7f
                                translationY = pShiftY * 0.7f
                            }
                    )
                }
            }

            // Layer 5: Custom Text / Second Widget Slot (own font + own 120Hz animation)
            if (config.customTextEnabled && config.customText.isNotBlank()) {
                val batteryPct = remember(config.customTextEnabled, config.customText) {
                    if (config.customText.contains("{BATTERY}", ignoreCase = true)) {
                        ClockGlassRenderer.readBatteryPercent(context)
                    } else null
                }
                val customTypeface = remember(config.customTextFont) {
                    FontHelper.getTypeface(context, config.customTextFont)
                }
                val densityPx = density.density
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = pShiftX * 0.7f
                            translationY = pShiftY * 0.7f
                        }
                ) {
                    drawIntoCanvas { canvas ->
                        ClockGlassRenderer.drawCustomTextLayer(
                            canvas = canvas.nativeCanvas,
                            canvasWidth = size.width.roundToInt(),
                            canvasHeight = size.height.roundToInt(),
                            density = densityPx,
                            rawText = config.customText,
                            config = config,
                            typeface = customTypeface,
                            backgroundBitmap = bgForClock,
                            batteryPercent = batteryPct,
                            animPhase = animPhase,
                            animProgress = customTextAnimT
                        )
                    }
                }
            }

            // Optional 3x3 alignment grid overlay (from AppSettings.showGrid)
            if (showGrid && data.originalImagePath != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val gridColor = Color.White.copy(alpha = 0.25f)
                    val w = size.width
                    val h = size.height
                    drawLine(gridColor, Offset(w / 3f, 0f), Offset(w / 3f, h), strokeWidth = 1f)
                    drawLine(gridColor, Offset(2f * w / 3f, 0f), Offset(2f * w / 3f, h), strokeWidth = 1f)
                    drawLine(gridColor, Offset(0f, h / 3f), Offset(w, h / 3f), strokeWidth = 1f)
                    drawLine(gridColor, Offset(0f, 2f * h / 3f), Offset(w, 2f * h / 3f), strokeWidth = 1f)
                }
            }
        }
    }

    if (showFrame) {
        val screenAspectRatio = remember(context) {
            getRealScreenAspectRatio(context)
        }
        Box(
            modifier = modifier
                .aspectRatio(screenAspectRatio)
                .shadow(10.dp, RoundedCornerShape(24.dp))
                .background(AppColors.SecondaryBg, RoundedCornerShape(24.dp))
                .border(2.dp, AppColors.InactiveColor, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(22.dp))
        ) {
            previewContent()
        }
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            previewContent()
        }
    }
}

fun formatPreviewClock(clockFormat: String, is24Hour: Boolean): String {
    val hourToken = if (is24Hour) "HH" else "hh"
    val pattern = when (clockFormat) {
        "HHMM" -> "${hourToken}mm"
        "HH:MM:SS" -> "$hourToken:mm:ss"
        "HH.MM" -> "$hourToken.mm"
        "HH/MM" -> "$hourToken/mm"
        "HH MM" -> "$hourToken mm"
        else -> "$hourToken:mm"
    }
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
}

fun formatPreviewDate(format: String, allCaps: Boolean, localeTag: String = ""): String {
    val locale = if (localeTag.isBlank()) Locale.ENGLISH else Locale.forLanguageTag(localeTag)
    val raw = try {
        SimpleDateFormat(format, locale).format(Date())
    } catch (_: Exception) {
        SimpleDateFormat("EEE, MMM dd", locale).format(Date())
    }
    return if (allCaps) raw.uppercase(locale) else raw
}

/**
 * Renders a 360x780 thumbnail bitmap offscreen for saving project cards.
 */
fun renderProjectThumbnail(
    context: Context,
    data: WallpaperData,
    config: WallpaperConfig,
    width: Int = 360,
    height: Int = 0
): Bitmap? {
    val resolvedHeight = if (height > 0) {
        height
    } else {
        (width.toFloat() / getRealScreenAspectRatio(context)).roundToInt().coerceAtLeast(1)
    }

    val bgPath = data.originalImagePath
    val bgForClock: Bitmap? = if (bgPath != null && File(bgPath).exists()) {
        val bg = BitmapFactory.decodeFile(bgPath)
        if (bg != null) {
            val cropped = Bitmap.createBitmap(width, resolvedHeight, Bitmap.Config.ARGB_8888)
            val c = android.graphics.Canvas(cropped)
            c.drawColor(android.graphics.Color.parseColor("#121212"))
            drawCenterCrop(c, bg, width, resolvedHeight, config.photoScale, config.photoOffsetX, config.photoOffsetY)
            bg.recycle()
            cropped
        } else null
    } else null

    val drawLayers: (android.graphics.Canvas) -> Unit = { canvas ->
        canvas.drawColor(android.graphics.Color.parseColor("#121212"))
        if (bgForClock != null) {
            canvas.drawBitmap(bgForClock, 0f, 0f, null)
        }

        val density = context.resources.displayMetrics.density
        val thumbTime = formatPreviewClock(config.clockFormat, config.is24HourFormat)
        val thumbTypeface = FontHelper.getTypeface(context, config.fontFamily)
        ClockGlassRenderer.drawClockLayer(
            canvas = canvas,
            canvasWidth = width,
            canvasHeight = resolvedHeight,
            density = density,
            timeText = thumbTime,
            config = config,
            typeface = thumbTypeface,
            backgroundBitmap = bgForClock,
            pass = if (config.depthEnabled && config.depthMode != "Standard") ClockDrawPass.BACK_ONLY else ClockDrawPass.ALL
        )
        val thumbStickerCache = mutableMapOf<String, Bitmap>()
        fun resolveThumbSticker(path: String): Bitmap? {
            thumbStickerCache[path]?.let { return it }
            if (!File(path).exists()) return null
            return BitmapFactory.decodeFile(path)?.also { thumbStickerCache[path] = it }
        }
        ClockGlassRenderer.drawStickersLayer(canvas, width, resolvedHeight, config.stickers, "behind_subject", ::resolveThumbSticker)

        val fgPath = data.foregroundImagePath
        if (config.depthEnabled && fgPath != null && File(fgPath).exists()) {
            val fg = BitmapFactory.decodeFile(fgPath)
            if (fg != null) {
                drawCenterCrop(canvas, fg, width, resolvedHeight, config.photoScale, config.photoOffsetX, config.photoOffsetY)
                fg.recycle()
            }
        }
        if (config.depthEnabled && config.depthMode != "Standard") {
            ClockGlassRenderer.drawClockLayer(
                canvas = canvas,
                canvasWidth = width,
                canvasHeight = resolvedHeight,
                density = density,
                timeText = thumbTime,
                config = config,
                typeface = thumbTypeface,
                backgroundBitmap = bgForClock,
                pass = ClockDrawPass.FRONT_ONLY
            )
        }

        ClockGlassRenderer.drawStickersLayer(canvas, width, resolvedHeight, config.stickers, "in_front", ::resolveThumbSticker)
        thumbStickerCache.values.forEach { if (!it.isRecycled) it.recycle() }

        if (config.showDate) {
            val dateText = formatPreviewDate(config.dateFormat, config.dateAllCaps, config.dateLocale)
            val thumbDateTypeface = FontHelper.getTypeface(context, config.dateFont)
            ClockGlassRenderer.drawDateLayer(
                canvas = canvas,
                canvasWidth = width,
                canvasHeight = resolvedHeight,
                density = density,
                dateText = dateText,
                config = config,
                backgroundBitmap = bgForClock,
                alignTop = true,
                dateTypeface = thumbDateTypeface
            )
        }

        if (config.customTextEnabled && config.customText.isNotBlank()) {
            val thumbCustomTypeface = FontHelper.getTypeface(context, config.customTextFont)
            val thumbBattery = if (config.customText.contains("{BATTERY}", ignoreCase = true)) {
                ClockGlassRenderer.readBatteryPercent(context)
            } else null
            ClockGlassRenderer.drawCustomTextLayer(
                canvas = canvas,
                canvasWidth = width,
                canvasHeight = resolvedHeight,
                density = density,
                rawText = config.customText,
                config = config,
                typeface = thumbCustomTypeface,
                backgroundBitmap = bgForClock,
                batteryPercent = thumbBattery
            )
        }
    }

    val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && config.liquidGlassClockEnabled) {
        renderHardwareBitmap(width, resolvedHeight, drawLayers)
    } else {
        null
    } ?: Bitmap.createBitmap(width, resolvedHeight, Bitmap.Config.ARGB_8888).also { bmp ->
        drawLayers(android.graphics.Canvas(bmp))
    }

    bgForClock?.recycle()
    return result
}

@androidx.annotation.RequiresApi(Build.VERSION_CODES.Q)
private fun renderHardwareBitmap(
    width: Int,
    height: Int,
    drawBlock: (android.graphics.Canvas) -> Unit
): Bitmap? {
    var imageReader: ImageReader? = null
    var renderer: HardwareRenderer? = null
    var node: RenderNode? = null
    return try {
        imageReader = ImageReader.newInstance(
            width,
            height,
            PixelFormat.RGBA_8888,
            1,
            HardwareBuffer.USAGE_GPU_SAMPLED_IMAGE or HardwareBuffer.USAGE_GPU_COLOR_OUTPUT
        )
        renderer = HardwareRenderer()
        node = RenderNode("ThumbnailRenderer").apply {
            setPosition(0, 0, width, height)
            val hwCanvas = beginRecording(width, height)
            drawBlock(hwCanvas)
            endRecording()
        }
        renderer.setSurface(imageReader.surface)
        renderer.setContentRoot(node)
        renderer.createRenderRequest().setWaitForPresent(true).syncAndDraw()

        val image = imageReader.acquireLatestImage() ?: return null
        try {
            val plane = image.planes[0]
            val buffer = plane.buffer
            val pixelStride = plane.pixelStride
            val rowStride = plane.rowStride
            val rowPadding = rowStride - pixelStride * width
            val bmp = Bitmap.createBitmap(width + rowPadding / pixelStride, height, Bitmap.Config.ARGB_8888)
            bmp.copyPixelsFromBuffer(buffer)
            if (rowPadding == 0) {
                bmp
            } else {
                Bitmap.createBitmap(bmp, 0, 0, width, height).also { bmp.recycle() }
            }
        } finally {
            image.close()
        }
    } catch (_: Throwable) {
        null
    } finally {
        node?.discardDisplayList()
        renderer?.destroy()
        imageReader?.close()
    }
}

private fun drawCenterCrop(
    canvas: android.graphics.Canvas,
    src: Bitmap,
    dstW: Int,
    dstH: Int,
    scale: Float = 1f,
    offsetX: Float = 0f,
    offsetY: Float = 0f
) {
    val srcRatio = src.width.toFloat() / src.height.toFloat()
    val dstRatio = dstW.toFloat() / dstH.toFloat()
    val srcRect = if (srcRatio > dstRatio) {
        val newW = (src.height * dstRatio).roundToInt()
        val left = (src.width - newW) / 2
        Rect(left, 0, left + newW, src.height)
    } else {
        val newH = (src.width / dstRatio).roundToInt()
        val top = (src.height - newH) / 2
        Rect(0, top, src.width, top + newH)
    }
    canvas.save()
    val safeScale = scale.coerceIn(1f, 3f)
    canvas.translate(offsetX * dstW * 0.5f, offsetY * dstH * 0.5f)
    canvas.scale(safeScale, safeScale, dstW / 2f, dstH / 2f)
    canvas.drawBitmap(src, srcRect, Rect(0, 0, dstW, dstH), null)
    canvas.restore()
}

fun getRealScreenAspectRatio(context: Context): Float {
    return try {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? android.view.WindowManager
        if (wm != null) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                val bounds = wm.maximumWindowMetrics.bounds
                val w = minOf(bounds.width(), bounds.height()).toFloat()
                val h = maxOf(bounds.width(), bounds.height()).toFloat()
                if (w > 0f && h > 0f) return w / h
            } else {
                val dm = android.util.DisplayMetrics()
                @Suppress("DEPRECATION")
                wm.defaultDisplay.getRealMetrics(dm)
                val w = minOf(dm.widthPixels, dm.heightPixels).toFloat()
                val h = maxOf(dm.widthPixels, dm.heightPixels).toFloat()
                if (w > 0f && h > 0f) return w / h
            }
        }
        9f / 19.5f
    } catch (_: Exception) {
        9f / 19.5f
    }
}

@Composable
private fun rememberGyroParallaxOffset(enabled: Boolean): Pair<Float, Float> {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }

    DisposableEffect(enabled, context, lifecycleOwner) {
        if (!enabled) {
            tiltX = 0f
            tiltY = 0f
            return@DisposableEffect onDispose {}
        }
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (sensorManager == null || sensor == null) {
            return@DisposableEffect onDispose {}
        }

        val rotationMatrix = FloatArray(9)
        val orientationAngles = FloatArray(3)
        var basePitch = 0f
        var baseRoll = 0f
        var hasBaseline = false
        var lastUpdateMs = 0L

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val now = System.currentTimeMillis()
                if (now - lastUpdateMs < 24L) return
                lastUpdateMs = now
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientationAngles)
                val pitch = orientationAngles[1]
                val roll = orientationAngles[2]
                if (!hasBaseline) {
                    basePitch = pitch
                    baseRoll = roll
                    hasBaseline = true
                    return
                }
                basePitch += (pitch - basePitch) * 0.02f
                baseRoll += (roll - baseRoll) * 0.02f
                val maxAngle = 0.35f
                val targetX = ((roll - baseRoll) / maxAngle).coerceIn(-1f, 1f)
                val targetY = ((pitch - basePitch) / maxAngle).coerceIn(-1f, 1f)
                tiltX += (targetX - tiltX) * 0.25f
                tiltY += (targetY - tiltY) * 0.25f
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        fun register() {
            hasBaseline = false
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        }

        register()
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> register()
                Lifecycle.Event.ON_PAUSE -> sensorManager.unregisterListener(listener)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            sensorManager.unregisterListener(listener)
        }
    }

    return tiltX to tiltY
}

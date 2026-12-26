package com.dipesht16.riftwalls.service

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import androidx.annotation.RequiresApi
import com.dipesht16.riftwalls.data.model.StickerItem
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

enum class ClockDrawPass {
    ALL,
    BACK_ONLY,
    FRONT_ONLY
}

/**
 * Shared Canvas renderer for the clock layer (both standard and AGSL 3D Liquid Glass clock modes)
 * used by WallpaperPreview, thumbnail generation, and DepthWallpaperService.
 */
object ClockGlassRenderer {

    // Thread-safe cache for the frosted background used by AGSL Liquid Glass animations.
    // Evicted bitmaps are dropped rather than recycled immediately so concurrent Canvas draws
    // (WallpaperPreview, thumbnails, and DepthWallpaperService) can never hit a recycled bitmap.
    @Volatile
    private var cachedFrostedKey: Int = 0
    @Volatile
    private var cachedFrostedBitmap: Bitmap? = null

    @Synchronized
    fun clearCache() {
        cachedFrostedBitmap = null
        cachedFrostedKey = 0
    }

    @Synchronized
    private fun getOrBuildFrostedBg(
        backgroundBitmap: Bitmap,
        canvasWidth: Int,
        canvasHeight: Int,
        scaleDown: Int
    ): Bitmap {
        val key = (((backgroundBitmap.hashCode() * 31) + canvasWidth) * 31 + canvasHeight) * 31 + scaleDown
        val existing = cachedFrostedBitmap
        if (existing != null && !existing.isRecycled && cachedFrostedKey == key) {
            return existing
        }
        val smallW = (canvasWidth / scaleDown).coerceAtLeast(32)
        val smallH = (canvasHeight / scaleDown).coerceAtLeast(32)
        val downsampled = Bitmap.createScaledBitmap(backgroundBitmap, smallW, smallH, true)
        val frosted = Bitmap.createScaledBitmap(downsampled, canvasWidth, canvasHeight, true)
        if (downsampled != frosted) downsampled.recycle()
        cachedFrostedBitmap = frosted
        cachedFrostedKey = key
        return frosted
    }

    private const val LIQUID_GLASS_CLOCK_AGSL = """
        uniform shader bgShader;
        uniform shader maskShader;
        uniform shader edgeMaskShader;
        uniform float2 resolution;
        uniform float refractionStrength;
        uniform float stepPx;
        uniform float atmosphericOpacity;
        uniform float atmosphericLuma;
        uniform float edgeLuma;
        uniform float edgeEnabled;
        uniform float overallAlpha;
        uniform half4 tintStart;
        uniform half4 tintEnd;
        uniform float tintStrength;
        uniform float2 gradStart;
        uniform float2 gradVec;
        uniform float gradLenSq;
        uniform float shimmerPhase;
        uniform float shimmerEnabled;

        half4 main(float2 fragCoord) {
            float alpha = maskShader.eval(fragCoord).a;
            float edgeAlpha = edgeMaskShader.eval(fragCoord).a;
            if (alpha <= 0.004 && edgeAlpha <= 0.004) {
                return half4(0.0);
            }

            // Compute surface normal from blurred glyph alpha field (gives smooth 3D bevels)
            float aL = edgeMaskShader.eval(fragCoord - float2(stepPx, 0.0)).a;
            float aR = edgeMaskShader.eval(fragCoord + float2(stepPx, 0.0)).a;
            float aU = edgeMaskShader.eval(fragCoord - float2(0.0, stepPx)).a;
            float aD = edgeMaskShader.eval(fragCoord + float2(0.0, stepPx)).a;

            float2 grad = float2(aL - aR, aU - aD);
            float gradLen = length(grad);
            float2 normal = gradLen > 0.001 ? grad / gradLen : float2(0.0, 0.0);

            // Edge factor: 1.0 near glyph boundary, 0.0 deep inside
            float edgeFactor = clamp(gradLen * 1.8, 0.0, 1.0);

            // Refract background UV along surface normal (no synthetic RGB chromatic split)
            float2 refractOffset = normal * refractionStrength * edgeFactor;
            float2 uv = clamp(fragCoord + refractOffset, float2(0.0), resolution - float2(1.0));
            half3 refracted = bgShader.eval(uv).rgb;

            // Optional linear gradient tint along glyph bounds
            float gradT = clamp(dot(fragCoord - gradStart, gradVec) / max(gradLenSq, 1.0), 0.0, 1.0);
            half3 tintColor = mix(tintStart.rgb, tintEnd.rgb, half(gradT));

            // Apply atmospheric luma & neutral subtle glass tint (plus gradient when enabled)
            half3 glassInterior = clamp(refracted * half(atmosphericLuma) + half3(0.04), half3(0.0), half3(1.0));
            glassInterior = mix(glassInterior, glassInterior * 0.45 + tintColor * 0.65, half(tintStrength));

            // Directional specular rim lighting (top-left primary catchlight + bottom-right bounce)
            float2 lightDir1 = normalize(float2(-0.65, -0.76));
            float2 lightDir2 = normalize(float2(0.65, 0.76));
            float spec1 = pow(clamp(dot(normal, lightDir1), 0.0, 1.0), 1.6);
            float spec2 = pow(clamp(dot(normal, lightDir2), 0.0, 1.0), 2.2) * 0.55;

            // Adaptive rim color tinted by local refracted background + edgeLuma (+ gradient when enabled)
            half3 rimBase = clamp(refracted * half(edgeLuma) + half3(0.45), half3(0.35), half3(1.0));
            rimBase = mix(rimBase, mix(rimBase, tintColor, half(0.75)), half(tintStrength));
            float rimMask = clamp(edgeFactor * (0.35 + spec1 * 1.15 + spec2), 0.0, 1.0) * edgeEnabled;

            half3 finalRgb = mix(glassInterior, rimBase, half(rimMask * 0.78));
            // Crisp outer top-left white catchlight
            finalRgb += half3(1.0) * half(spec1 * edgeFactor * 0.42 * edgeEnabled);
            // Subtle diagonal glass shimmer sweep when enabled
            if (shimmerEnabled > 0.5) {
                float diagPos = (fragCoord.x / max(resolution.x, 1.0)) * 0.72 + (fragCoord.y / max(resolution.y, 1.0)) * 0.28;
                float sweepCenter = shimmerPhase * 1.6 - 0.3;
                float dist = abs(diagPos - sweepCenter);
                float shimmerBand = exp(-dist * dist * 42.0);
                finalRgb += half3(1.0) * half(shimmerBand * (0.28 + edgeFactor * 0.25) * alpha);
            }
            finalRgb = clamp(finalRgb, half3(0.0), half3(1.0));

            float outAlpha = max(alpha * atmosphericOpacity, edgeAlpha * edgeEnabled * 0.85) * overallAlpha;
            return half4(finalRgb * outAlpha, outAlpha);
        }
    """

    /** Y of the visible top edge of the clock, used to pin "Stretch Down". */
    fun clockTopY(
        canvasWidth: Int,
        canvasHeight: Int,
        config: WallpaperConfig,
        typeface: Typeface,
        timeText: String
    ): Float = clockBox(canvasWidth, canvasHeight, config, typeface, timeText).top

    fun clockBox(
        canvasWidth: Int,
        canvasHeight: Int,
        config: WallpaperConfig,
        typeface: Typeface,
        timeText: String
    ): android.graphics.RectF {
        val x = (canvasWidth / 2f) + (config.horizontalPos - 0.48f) * canvasWidth * 2f
        val clockY = config.verticalPos * canvasHeight
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = config.fontSize * canvasWidth
            textAlign = Paint.Align.CENTER
            this.typeface = typeface
            letterSpacing = config.letterSpacing / 100f
        }
        val fm = paint.fontMetrics
        val y = clockY - fm.ascent
        val isStacked = config.clockFormat == "HH/MM" && timeText.contains('/')
        val extraStackH = if (isStacked) paint.textSize * config.clockLineSpacing else 0f
        val pivotY = clockY + (fm.descent - fm.ascent + extraStackH) / 2f
        val firstLine = if (isStacked) timeText.substringBefore('/') else timeText
        val bounds = android.graphics.Rect()
        paint.getTextBounds(firstLine, 0, firstLine.length, bounds)
        val halfW = paint.measureText(firstLine) / 2f
        val box = android.graphics.RectF(x - halfW, y + bounds.top, x + halfW, y + bounds.bottom + extraStackH)
        Matrix().apply {
            if (config.rotation != 0f) postRotate(config.rotation, x, pivotY)
            if (config.stretch != 1f) postScale(1f, config.stretch, x, pivotY)
            val kx = config.horizontalSkew + config.bottomSkewH * 0.5f
            val ky = config.verticalSkew + config.leftSkew * 0.5f
            if (kx != 0f || ky != 0f) postSkew(kx, ky, x, pivotY)
        }.mapRect(box)
        return box
    }

    fun drawClockLayer(
        canvas: Canvas,
        canvasWidth: Int,
        canvasHeight: Int,
        density: Float,
        timeText: String,
        config: WallpaperConfig,
        typeface: Typeface,
        backgroundBitmap: Bitmap?,
        pass: ClockDrawPass = ClockDrawPass.ALL,
        animPhase: Float = 0f
    ) {
        if (canvasWidth <= 0 || canvasHeight <= 0) return
        if (pass == ClockDrawPass.FRONT_ONLY && config.depthMode == "Standard") return

        val x = (canvasWidth / 2f) + (config.horizontalPos - 0.48f) * canvasWidth * 2f
        val clockY = config.verticalPos * canvasHeight

        val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = config.fontColor
            textSize = config.fontSize * canvasWidth
            textAlign = Paint.Align.CENTER
            this.typeface = typeface
            letterSpacing = config.letterSpacing / 100f
            alpha = (config.textOpacity * 255).roundToInt().coerceIn(0, 255)
        }

        val fm = basePaint.fontMetrics
        val y = clockY - fm.ascent
        val isStacked = config.clockFormat == "HH/MM" && timeText.contains('/')
        val extraStackH = if (isStacked) basePaint.textSize * config.clockLineSpacing else 0f
        val pivotY = clockY + (fm.descent - fm.ascent + extraStackH) / 2f

        val transformMatrix = Matrix().apply {
            if (config.rotation != 0f) {
                postRotate(config.rotation, x, pivotY)
            }
            if (config.stretch != 1f) {
                postScale(1f, config.stretch, x, pivotY)
            }
            val kx = config.horizontalSkew + config.bottomSkewH * 0.5f
            val ky = config.verticalSkew + config.leftSkew * 0.5f
            if (kx != 0f || ky != 0f) {
                postSkew(kx, ky, x, pivotY)
            }
        }

        val widthScale = (canvasWidth / 360f).coerceAtLeast(0.25f)
        val hasClockGradient = config.clockGradientEnabled && config.secondaryColor != null
        val clockGradEndColor = config.secondaryColor ?: config.fontColor
        val animatedAngleOffset = if (config.animatedGradientEnabled) {
            (sin(animPhase * Math.PI * 2.0) * 65.0).toFloat()
        } else 0f
        val effectiveClockAngle = config.clockGradientAngle + animatedAngleOffset
        val clockGradEndpoints = computeTextGradientEndpoints(
            text = timeText,
            paint = basePaint,
            centerX = x,
            centerY = pivotY,
            angleDeg = effectiveClockAngle,
            isStacked = isStacked,
            clockLineSpacing = config.clockLineSpacing
        )

        if (!config.liquidGlassClockEnabled) {
            canvas.save()
            canvas.concat(transformMatrix)
            if (config.shadowEnabled) {
                basePaint.setShadowLayer(8f * widthScale, 0f, 4f * widthScale, Color.BLACK)
            }
            if (hasClockGradient && !config.hollowClockEnabled) {
                basePaint.shader = LinearGradient(
                    clockGradEndpoints[0], clockGradEndpoints[1],
                    clockGradEndpoints[2], clockGradEndpoints[3],
                    config.fontColor,
                    clockGradEndColor,
                    Shader.TileMode.CLAMP
                )
            }
            if (config.hollowClockEnabled) {
                val hollowPaint = Paint(basePaint).apply {
                    shader = null
                    style = Paint.Style.STROKE
                    strokeJoin = Paint.Join.ROUND
                    strokeCap = Paint.Cap.ROUND
                    val hollowWidthDp = if (config.strokeEnabled) config.strokeWidth else 2.5f
                    strokeWidth = hollowWidthDp * widthScale
                    if (config.strokeEnabled && !config.separateHourMinuteColor) {
                        color = config.strokeColor
                    }
                }
                drawTimeTextOnCanvas(
                    canvas = canvas,
                    timeText = timeText,
                    x = x,
                    y = y,
                    paint = hollowPaint,
                    config = config,
                    pass = pass,
                    useSeparateColors = config.separateHourMinuteColor
                )
                canvas.restore()
                return
            }
            if (config.edgeStrokeEnabled || config.strokeEnabled) {
                val strokePaint = Paint(basePaint).apply {
                    shader = null
                    color = if (config.strokeEnabled) config.strokeColor else Color.BLACK
                    style = Paint.Style.STROKE
                    strokeJoin = Paint.Join.ROUND
                    val strokeDp = (if (config.strokeEnabled) config.strokeWidth else 0f) +
                        (if (config.edgeStrokeEnabled) config.edgeWidth.coerceAtMost(8f) else 0f)
                    strokeWidth = strokeDp * widthScale
                    clearShadowLayer()
                }
                drawTimeTextOnCanvas(canvas, timeText, x, y, strokePaint, config, pass)
            }
            drawTimeTextOnCanvas(
                canvas = canvas,
                timeText = timeText,
                x = x,
                y = y,
                paint = basePaint,
                config = config,
                pass = pass,
                useSeparateColors = config.separateHourMinuteColor && !hasClockGradient
            )
            canvas.restore()
            return
        }

        val overallAlpha = config.textOpacity.coerceIn(0f, 1f)
        if (overallAlpha <= 0.01f) return

        // Subtle shadow behind the sculpted glass digits
        if (config.shadowEnabled) {
            canvas.save()
            canvas.concat(transformMatrix)
            val shadowPaint = Paint(basePaint).apply {
                color = Color.argb((overallAlpha * 95f).roundToInt(), 0, 0, 0)
                setShadowLayer(14f * widthScale, 0f, 6f * widthScale, Color.argb(170, 0, 0, 0))
            }
            drawTimeTextOnCanvas(canvas, timeText, x, y, shadowPaint, config, pass)
            canvas.restore()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            canvas.isHardwareAccelerated &&
            backgroundBitmap != null
        ) {
            drawAgslLiquidGlassClock(
                canvas = canvas,
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                density = density,
                timeText = timeText,
                x = x,
                y = y,
                transformMatrix = transformMatrix,
                basePaint = basePaint,
                config = config,
                backgroundBitmap = backgroundBitmap,
                overallAlpha = overallAlpha,
                bevelScale = 1f,
                pass = pass,
                gradientEnabled = hasClockGradient,
                gradientStartColor = config.fontColor,
                gradientEndColor = clockGradEndColor,
                gradientEndpoints = clockGradEndpoints,
                shimmerPhase = animPhase
            )
        } else {
            drawFallbackLiquidGlassClock(
                canvas = canvas,
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                density = density,
                timeText = timeText,
                x = x,
                y = y,
                transformMatrix = transformMatrix,
                basePaint = basePaint,
                config = config,
                backgroundBitmap = backgroundBitmap,
                overallAlpha = (overallAlpha * 255).roundToInt(),
                pass = pass,
                gradientEnabled = hasClockGradient,
                gradientStartColor = config.fontColor,
                gradientEndColor = clockGradEndColor,
                gradientEndpoints = clockGradEndpoints
            )
        }
    }

    fun drawCustomTextLayer(
        canvas: Canvas,
        canvasWidth: Int,
        canvasHeight: Int,
        density: Float,
        rawText: String,
        config: WallpaperConfig,
        typeface: Typeface,
        backgroundBitmap: Bitmap?,
        batteryPercent: Int? = null,
        animPhase: Float = 0f,
        animProgress: Float = 1f
    ) {
        if (canvasWidth <= 0 || canvasHeight <= 0 || !config.customTextEnabled) return
        val resolved = rawText
            .let { if (batteryPercent != null) it.replace("{BATTERY}", "$batteryPercent%", ignoreCase = true) else it }
            .let { if (config.customTextAllCaps) it.uppercase() else it }
            .trim()
        if (resolved.isEmpty()) return

        val animStyle = config.customTextAnimStyle
        val t = animProgress.coerceIn(0f, 1f)
        val animActive = animStyle != "off" && t < 0.999f
        if (animActive && t <= 0.001f) return // Hidden cleanly during Start Delay

        val widthScale = (canvasWidth / 360f).coerceAtLeast(0.25f)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = config.customTextColor
            textSize = config.customTextSize * canvasWidth
            textAlign = Paint.Align.CENTER
            this.typeface = typeface
            letterSpacing = config.letterSpacing / 120f
            alpha = (config.textOpacity * 255).roundToInt().coerceIn(0, 255)
        }
        val x = config.customTextHorizontalPos * canvasWidth
        val y = config.customTextVerticalPos * canvasHeight - textPaint.fontMetrics.ascent
        val fm = textPaint.fontMetrics
        val centerY = y + (fm.ascent + fm.descent) / 2f

        var tx = 0f
        var ty = 0f
        var sx = 1f
        var sy = 1f
        var rotDeg = 0f
        var animAlpha = 1f
        var clipRectBox: android.graphics.RectF? = null

        if (animActive) {
            val inv = 1f - t
            val eased = 1f - inv * inv * inv * inv
            val rem = 1f - eased
            when (animStyle) {
                "fade" -> {
                    animAlpha = eased
                }
                "rise" -> {
                    ty = canvasHeight * 0.044f * rem
                    val s = 0.94f + 0.06f * eased
                    sx = s
                    sy = s
                    animAlpha = (0.12f + 0.88f * eased).coerceIn(0f, 1f)
                }
                "drop" -> {
                    val springY = exp(-5.8f * t) * cos(6.2f * t)
                    ty = -canvasHeight * 0.044f * springY
                    val s = 0.95f + 0.05f * eased
                    sx = s
                    sy = s
                    animAlpha = (0.15f + 0.85f * (t * 2.2f).coerceIn(0f, 1f)).coerceIn(0f, 1f)
                }
                "slide_left" -> {
                    tx = canvasWidth * 0.14f * rem
                    animAlpha = (0.10f + 0.90f * eased).coerceIn(0f, 1f)
                }
                "slide_right" -> {
                    tx = -canvasWidth * 0.14f * rem
                    animAlpha = (0.10f + 0.90f * eased).coerceIn(0f, 1f)
                }
                "pop" -> {
                    val rawPop = 1f - 0.24f * exp(-6.5f * t) * cos(7.5f * t)
                    sx = rawPop
                    sy = rawPop
                    animAlpha = (0.20f + 0.80f * (t * 2.4f).coerceIn(0f, 1f)).coerceIn(0f, 1f)
                }
                "elastic" -> {
                    val rawBounce = 1f - 0.36f * exp(-4.8f * t) * cos(10.5f * t)
                    sx = rawBounce
                    sy = rawBounce
                    animAlpha = (0.15f + 0.85f * (t * 2.6f).coerceIn(0f, 1f)).coerceIn(0f, 1f)
                }
                "zoom_focus" -> {
                    val s = 1f + 0.28f * rem
                    sx = s
                    sy = s
                    animAlpha = (0.12f + 0.88f * eased).coerceIn(0f, 1f)
                }
                "expand_x" -> {
                    sx = 0.36f + 0.64f * eased
                    sy = 1f + 0.06f * rem
                    animAlpha = (0.18f + 0.82f * eased).coerceIn(0f, 1f)
                }
                "curtain" -> {
                    val pad = 12f * widthScale
                    val top = y + fm.ascent - pad
                    val bottom = y + fm.descent + pad
                    val fullH = (bottom - top).coerceAtLeast(1f)
                    val clipTop = bottom - fullH * eased
                    clipRectBox = android.graphics.RectF(0f, clipTop, canvasWidth.toFloat(), bottom + pad)
                    ty = canvasHeight * 0.018f * rem
                    animAlpha = (0.40f + 0.60f * eased).coerceIn(0f, 1f)
                }
                "typewriter" -> {
                    val totalW = textPaint.measureText(resolved)
                    val charCount = (resolved.length * t).roundToInt().coerceIn(0, resolved.length)
                    if (charCount == 0) return
                    val revealedW = textPaint.measureText(resolved, 0, charCount)
                    val startX = x - totalW / 2f
                    val pad = 10f * widthScale
                    clipRectBox = android.graphics.RectF(
                        startX - pad,
                        y + fm.ascent - pad,
                        startX + revealedW + (2f * widthScale),
                        y + fm.descent + pad
                    )
                }
                "tilt" -> {
                    sy = 0.22f + 0.78f * eased
                    sx = 0.94f + 0.06f * eased
                    rotDeg = -7.5f * rem
                    animAlpha = (0.15f + 0.85f * eased).coerceIn(0f, 1f)
                }
            }
        }

        val hasGradient = config.clockGradientEnabled && config.secondaryColor != null
        val animOffset = if (config.animatedGradientEnabled) {
            (sin(animPhase * Math.PI * 2.0) * 65.0).toFloat()
        } else 0f
        val gradEndpoints = computeTextGradientEndpoints(
            text = resolved,
            paint = textPaint,
            centerX = x,
            centerY = centerY,
            angleDeg = config.clockGradientAngle + animOffset,
            isStacked = false,
            clockLineSpacing = 1f
        )

        val alphaLayerCount = if (animAlpha < 0.999f) {
            canvas.saveLayerAlpha(
                0f, 0f, canvasWidth.toFloat(), canvasHeight.toFloat(),
                (animAlpha * 255f).roundToInt().coerceIn(0, 255)
            )
        } else -1
        val savedTransform = canvas.save()
        clipRectBox?.let { canvas.clipRect(it) }
        if (tx != 0f || ty != 0f) canvas.translate(tx, ty)
        if (rotDeg != 0f) canvas.rotate(rotDeg, x, centerY)
        if (sx != 1f || sy != 1f) canvas.scale(sx, sy, x, centerY)

        if (!config.liquidGlassClockEnabled) {
            if (hasGradient) {
                textPaint.shader = LinearGradient(
                    gradEndpoints[0], gradEndpoints[1],
                    gradEndpoints[2], gradEndpoints[3],
                    config.customTextColor,
                    config.secondaryColor,
                    Shader.TileMode.CLAMP
                )
            }
            textPaint.setShadowLayer(4f * widthScale, 0f, 2f * widthScale, Color.argb(150, 0, 0, 0))
            canvas.drawText(resolved, x, y, textPaint)
            canvas.restoreToCount(savedTransform)
            if (alphaLayerCount >= 0) canvas.restoreToCount(alphaLayerCount)
            return
        }

        val shadowPaint = Paint(textPaint).apply {
            color = Color.argb(95, 0, 0, 0)
            setShadowLayer(6f * widthScale, 0f, 3f * widthScale, Color.argb(160, 0, 0, 0))
        }
        canvas.drawText(resolved, x, y, shadowPaint)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            canvas.isHardwareAccelerated &&
            backgroundBitmap != null
        ) {
            drawAgslLiquidGlassClock(
                canvas = canvas,
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                density = density,
                timeText = resolved,
                x = x,
                y = y,
                transformMatrix = Matrix(),
                basePaint = textPaint,
                config = config,
                backgroundBitmap = backgroundBitmap,
                overallAlpha = config.textOpacity.coerceIn(0f, 1f),
                bevelScale = 0.45f,
                gradientEnabled = hasGradient,
                gradientStartColor = config.customTextColor,
                gradientEndColor = config.secondaryColor ?: config.customTextColor,
                gradientEndpoints = gradEndpoints,
                shimmerPhase = animPhase
            )
        } else {
            drawFallbackLiquidGlassClock(
                canvas = canvas,
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                density = density,
                timeText = resolved,
                x = x,
                y = y,
                transformMatrix = Matrix(),
                basePaint = textPaint,
                config = config,
                backgroundBitmap = backgroundBitmap,
                overallAlpha = (config.textOpacity * 255).roundToInt().coerceIn(0, 255),
                gradientEnabled = hasGradient,
                gradientStartColor = config.customTextColor,
                gradientEndColor = config.secondaryColor ?: config.customTextColor,
                gradientEndpoints = gradEndpoints
            )
        }
        canvas.restoreToCount(savedTransform)
        if (alphaLayerCount >= 0) canvas.restoreToCount(alphaLayerCount)
    }

    fun readBatteryPercent(context: android.content.Context): Int {
        return try {
            val intent = context.registerReceiver(
                null,
                android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED)
            )
            val level = intent?.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, 100) ?: 100
            if (level >= 0 && scale > 0) ((level * 100f) / scale).roundToInt().coerceIn(0, 100) else 100
        } catch (_: Exception) {
            100
        }
    }

    /**
     * Shared sticker renderer used by WallpaperPreview, thumbnails, and DepthWallpaperService.
     * Draws all stickers matching [targetLayer] ("behind_subject" or "in_front").
     */
    fun drawStickersLayer(
        canvas: Canvas,
        canvasWidth: Int,
        canvasHeight: Int,
        stickers: List<StickerItem>,
        targetLayer: String,
        resolveBitmap: (String) -> Bitmap?
    ) {
        if (canvasWidth <= 0 || canvasHeight <= 0 || stickers.isEmpty()) return
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        for (item in stickers) {
            if (item.layer != targetLayer) continue
            val bmp = resolveBitmap(item.imagePath) ?: continue
            if (bmp.isRecycled || bmp.width <= 0 || bmp.height <= 0) continue

            val drawW = (item.scale.coerceIn(0.08f, 2.5f) * canvasWidth)
            val aspect = bmp.height.toFloat() / bmp.width.toFloat()
            val drawH = drawW * aspect
            val cx = item.x.coerceIn(0f, 1f) * canvasWidth
            val cy = item.y.coerceIn(0f, 1f) * canvasHeight

            paint.alpha = (item.opacity.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
            canvas.save()
            canvas.translate(cx, cy)
            if (item.rotation != 0f) {
                canvas.rotate(item.rotation)
            }
            val dst = android.graphics.RectF(-drawW / 2f, -drawH / 2f, drawW / 2f, drawH / 2f)
            canvas.drawBitmap(bmp, null, dst, paint)
            canvas.restore()
        }
    }

    fun drawDateLayer(
        canvas: Canvas,
        canvasWidth: Int,
        canvasHeight: Int,
        density: Float,
        dateText: String,
        config: WallpaperConfig,
        backgroundBitmap: Bitmap?,
        alignTop: Boolean = false,
        dateTypeface: Typeface = Typeface.DEFAULT,
        shimmerPhase: Float = 0f
    ) {
        if (canvasWidth <= 0 || canvasHeight <= 0 || dateText.isEmpty()) return

        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = config.dateColor
            textSize = config.dateFontSize * canvasWidth
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(
                dateTypeface,
                if (config.dateBold) Typeface.BOLD else Typeface.NORMAL
            )
        }

        val x = config.dateHorizontalPos * canvasWidth
        val rawY = config.dateVerticalPos * canvasHeight
        val y = if (alignTop) rawY - datePaint.fontMetrics.ascent else rawY
        val dateFm = datePaint.fontMetrics
        val dateCenterY = y + (dateFm.ascent + dateFm.descent) / 2f
        val dateAngle = when (config.dateOrientation) {
            "vertical_down" -> 90f
            "vertical_up" -> -90f
            else -> 0f
        }
        val dateMatrix = Matrix().apply {
            if (dateAngle != 0f) {
                postRotate(dateAngle, x, dateCenterY)
            }
        }

        val widthScale = (canvasWidth / 360f).coerceAtLeast(0.25f)
        val hasDateGradient = config.dateGradientEnabled && config.dateSecondaryColor != null
        val dateGradEndColor = config.dateSecondaryColor ?: config.dateColor
        val dateGradEndpoints = computeTextGradientEndpoints(
            text = dateText,
            paint = datePaint,
            centerX = x,
            centerY = dateCenterY,
            angleDeg = config.dateGradientAngle,
            isStacked = false,
            clockLineSpacing = 1f
        )

        if (!config.liquidGlassClockEnabled || !config.dateLiquidGlassEnabled) {
            if (hasDateGradient) {
                datePaint.shader = LinearGradient(
                    dateGradEndpoints[0], dateGradEndpoints[1],
                    dateGradEndpoints[2], dateGradEndpoints[3],
                    config.dateColor,
                    dateGradEndColor,
                    Shader.TileMode.CLAMP
                )
            }
            if (config.dateShadowEnabled) {
                datePaint.setShadowLayer(4f * widthScale, 0f, 2f * widthScale, Color.argb(138, 0, 0, 0))
            }
            canvas.save()
            canvas.concat(dateMatrix)
            canvas.drawText(dateText, x, y, datePaint)
            canvas.restore()
            return
        }

        if (config.dateShadowEnabled) {
            val shadowPaint = Paint(datePaint).apply {
                color = Color.argb(95, 0, 0, 0)
                setShadowLayer(6f * widthScale, 0f, 3f * widthScale, Color.argb(160, 0, 0, 0))
            }
            canvas.save()
            canvas.concat(dateMatrix)
            canvas.drawText(dateText, x, y, shadowPaint)
            canvas.restore()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            canvas.isHardwareAccelerated &&
            backgroundBitmap != null
        ) {
            drawAgslLiquidGlassClock(
                canvas = canvas,
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                density = density,
                timeText = dateText,
                x = x,
                y = y,
                transformMatrix = dateMatrix,
                basePaint = datePaint,
                config = config,
                backgroundBitmap = backgroundBitmap,
                overallAlpha = 1f,
                bevelScale = 0.45f,
                gradientEnabled = hasDateGradient,
                gradientStartColor = config.dateColor,
                gradientEndColor = dateGradEndColor,
                gradientEndpoints = dateGradEndpoints,
                shimmerPhase = shimmerPhase,
                shimmerEnabled = config.glassShimmerEnabled && config.dateGlassShimmerEnabled
            )
        } else {
            drawFallbackLiquidGlassClock(
                canvas = canvas,
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                density = density,
                timeText = dateText,
                x = x,
                y = y,
                transformMatrix = dateMatrix,
                basePaint = datePaint,
                config = config,
                backgroundBitmap = backgroundBitmap,
                overallAlpha = 255,
                gradientEnabled = hasDateGradient,
                gradientStartColor = config.dateColor,
                gradientEndColor = dateGradEndColor,
                gradientEndpoints = dateGradEndpoints
            )
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun drawAgslLiquidGlassClock(
        canvas: Canvas,
        canvasWidth: Int,
        canvasHeight: Int,
        density: Float,
        timeText: String,
        x: Float,
        y: Float,
        transformMatrix: Matrix,
        basePaint: Paint,
        config: WallpaperConfig,
        backgroundBitmap: Bitmap,
        overallAlpha: Float,
        bevelScale: Float = 1f,
        pass: ClockDrawPass = ClockDrawPass.ALL,
        gradientEnabled: Boolean = false,
        gradientStartColor: Int = Color.WHITE,
        gradientEndColor: Int = Color.WHITE,
        gradientEndpoints: FloatArray = floatArrayOf(0f, 0f, 1f, 0f),
        shimmerPhase: Float = 0f,
        shimmerEnabled: Boolean = config.glassShimmerEnabled
    ) {
        // 1. Render crisp glyph mask bitmap
        val maskBitmap = Bitmap.createBitmap(canvasWidth, canvasHeight, Bitmap.Config.ALPHA_8)
        val maskCanvas = Canvas(maskBitmap)
        maskCanvas.concat(transformMatrix)
        val maskPaint = Paint(basePaint).apply {
            color = Color.WHITE
            alpha = 255
        }
        drawTimeTextOnCanvas(maskCanvas, timeText, x, y, maskPaint, config, pass)

        // 2. Render slightly blurred edge field bitmap for smooth 3D bevel normals
        val edgeBitmap = Bitmap.createBitmap(canvasWidth, canvasHeight, Bitmap.Config.ALPHA_8)
        val edgeCanvas = Canvas(edgeBitmap)
        edgeCanvas.concat(transformMatrix)
        // Scale bevel/refraction strictly relative to canvasWidth (360 reference) so every preview matches 1:1
        val widthScale = (canvasWidth / 360f).coerceAtLeast(0.25f)
        val bevelBlurPx = ((config.edgeWidth / 4f).coerceIn(1.5f, 8f) * widthScale * bevelScale).coerceAtLeast(0.5f)
        val edgePaint = Paint(maskPaint).apply {
            maskFilter = BlurMaskFilter(bevelBlurPx, BlurMaskFilter.Blur.NORMAL)
        }
        drawTimeTextOnCanvas(edgeCanvas, timeText, x, y, edgePaint, config, pass)

        // 3. Prepare lightly-frosted background bitmap (cached across animation frames for low battery/CPU)
        val amount = if (config.atmosphericDepthEnabled) config.atmosphericAmount.coerceIn(0f, 1f) else 0.35f
        val scaleDown = (1f + amount * 5f).roundToInt().coerceAtLeast(1)
        val frostedBg = getOrBuildFrostedBg(backgroundBitmap, canvasWidth, canvasHeight, scaleDown)

        val shader = RuntimeShader(LIQUID_GLASS_CLOCK_AGSL).apply {
            setInputShader("bgShader", BitmapShader(frostedBg, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP))
            setInputShader("maskShader", BitmapShader(maskBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP))
            setInputShader("edgeMaskShader", BitmapShader(edgeBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP))
            setFloatUniform("resolution", canvasWidth.toFloat(), canvasHeight.toFloat())
            setFloatUniform("refractionStrength", (12f + config.edgeWidth * 0.9f) * widthScale * bevelScale)
            setFloatUniform("stepPx", (widthScale * bevelScale).coerceAtLeast(0.5f))
            setFloatUniform(
                "atmosphericOpacity",
                if (config.atmosphericDepthEnabled) config.atmosphericOpacity.coerceIn(0f, 1f) else 0.85f
            )
            setFloatUniform(
                "atmosphericLuma",
                if (config.atmosphericDepthEnabled) config.atmosphericLuma.coerceIn(0.5f, 4f) else 1.25f
            )
            setFloatUniform("edgeLuma", config.edgeLuma.coerceIn(0.5f, 4f))
            setFloatUniform("edgeEnabled", if (config.edgeStrokeEnabled) 1f else 0f)
            setFloatUniform("overallAlpha", overallAlpha)
            val mappedEndpoints = gradientEndpoints.copyOf()
            transformMatrix.mapPoints(mappedEndpoints)
            val gx = mappedEndpoints[2] - mappedEndpoints[0]
            val gy = mappedEndpoints[3] - mappedEndpoints[1]
            setFloatUniform(
                "tintStart",
                Color.red(gradientStartColor) / 255f,
                Color.green(gradientStartColor) / 255f,
                Color.blue(gradientStartColor) / 255f,
                1f
            )
            setFloatUniform(
                "tintEnd",
                Color.red(gradientEndColor) / 255f,
                Color.green(gradientEndColor) / 255f,
                Color.blue(gradientEndColor) / 255f,
                1f
            )
            setFloatUniform("tintStrength", if (gradientEnabled) 0.52f else 0f)
            setFloatUniform("gradStart", mappedEndpoints[0], mappedEndpoints[1])
            setFloatUniform("gradVec", gx, gy)
            setFloatUniform("gradLenSq", max(gx * gx + gy * gy, 1f))
            setFloatUniform("shimmerPhase", shimmerPhase.coerceIn(0f, 1f))
            setFloatUniform("shimmerEnabled", if (shimmerEnabled) 1f else 0f)
        }

        val shaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.shader = shader
        }
        canvas.drawRect(0f, 0f, canvasWidth.toFloat(), canvasHeight.toFloat(), shaderPaint)

        // Optional outer glow halo when edgeGlowIntensity > 0
        if (config.edgeStrokeEnabled && config.edgeGlowIntensity > 0.1f) {
            canvas.save()
            canvas.concat(transformMatrix)
            val glowPaint = Paint(basePaint).apply {
                style = Paint.Style.STROKE
                strokeWidth = (1.5f * widthScale)
                color = Color.argb((overallAlpha * (config.edgeGlowIntensity * 55f).coerceAtMost(140f)).roundToInt(), 255, 255, 255)
                maskFilter = BlurMaskFilter((config.edgeGlowIntensity * 5f * widthScale).coerceAtLeast(0.5f), BlurMaskFilter.Blur.OUTER)
            }
            drawTimeTextOnCanvas(canvas, timeText, x, y, glowPaint, config, pass)
            canvas.restore()
        }

        maskBitmap.recycle()
        edgeBitmap.recycle()
    }

    private fun drawFallbackLiquidGlassClock(
        canvas: Canvas,
        canvasWidth: Int,
        canvasHeight: Int,
        density: Float,
        timeText: String,
        x: Float,
        y: Float,
        transformMatrix: Matrix,
        basePaint: Paint,
        config: WallpaperConfig,
        backgroundBitmap: Bitmap?,
        overallAlpha: Int,
        pass: ClockDrawPass = ClockDrawPass.ALL,
        gradientEnabled: Boolean = false,
        gradientStartColor: Int = Color.WHITE,
        gradientEndColor: Int = Color.WHITE,
        gradientEndpoints: FloatArray = floatArrayOf(0f, 0f, 1f, 0f),
        shimmerPhase: Float = 0f,
        shimmerEnabled: Boolean = config.glassShimmerEnabled
    ) {
        val interiorLayer = canvas.saveLayer(0f, 0f, canvasWidth.toFloat(), canvasHeight.toFloat(), null)
        canvas.save()
        canvas.concat(transformMatrix)
        val maskPaint = Paint(basePaint).apply {
            color = Color.WHITE
            alpha = overallAlpha
        }
        drawTimeTextOnCanvas(canvas, timeText, x, y, maskPaint, config, pass)
        canvas.restore()

        val srcInPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        }

        if (backgroundBitmap != null) {
            val amount = if (config.atmosphericDepthEnabled) config.atmosphericAmount.coerceIn(0f, 1f) else 0.35f
            val atmosOpacity = if (config.atmosphericDepthEnabled) config.atmosphericOpacity.coerceIn(0f, 1f) else 0.8f
            val luma = if (config.atmosphericDepthEnabled) config.atmosphericLuma.coerceIn(0.5f, 4f) else 1.25f

            val blurFactor = (1f + amount * 5f).roundToInt().coerceAtLeast(1)
            val smallW = (canvasWidth / blurFactor).coerceAtLeast(32)
            val smallH = (canvasHeight / blurFactor).coerceAtLeast(32)
            val blurredBg = Bitmap.createScaledBitmap(backgroundBitmap, smallW, smallH, true)

            srcInPaint.colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setScale(luma, luma, luma, 1f) })
            srcInPaint.alpha = (atmosOpacity * overallAlpha).roundToInt().coerceIn(0, 255)
            canvas.drawBitmap(blurredBg, Rect(0, 0, blurredBg.width, blurredBg.height), Rect(0, 0, canvasWidth, canvasHeight), srcInPaint)
            blurredBg.recycle()
        } else {
            srcInPaint.color = Color.argb((overallAlpha * 0.3f).roundToInt(), 255, 255, 255)
            canvas.drawRect(0f, 0f, canvasWidth.toFloat(), canvasHeight.toFloat(), srcInPaint)
        }
        if (!gradientEnabled) {
            val veilPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
                color = Color.argb((overallAlpha * 0.16f).roundToInt(), 255, 255, 255)
            }
            canvas.drawRect(0f, 0f, canvasWidth.toFloat(), canvasHeight.toFloat(), veilPaint)
        } else {
            val mappedEndpoints = gradientEndpoints.copyOf()
            transformMatrix.mapPoints(mappedEndpoints)
            val tintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
                alpha = (overallAlpha * 0.52f).roundToInt().coerceIn(0, 255)
                shader = LinearGradient(
                    mappedEndpoints[0], mappedEndpoints[1],
                    mappedEndpoints[2], mappedEndpoints[3],
                    gradientStartColor,
                    gradientEndColor,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, canvasWidth.toFloat(), canvasHeight.toFloat(), tintPaint)
        }
        canvas.restoreToCount(interiorLayer)

        if (config.edgeStrokeEnabled) {
            canvas.save()
            canvas.concat(transformMatrix)
            val fallbackWidthScale = (canvasWidth / 360f).coerceAtLeast(0.25f)
            val rimPaint = Paint(basePaint).apply {
                style = Paint.Style.STROKE
                strokeWidth = (1.1f * fallbackWidthScale)
                strokeJoin = Paint.Join.ROUND
                if (gradientEnabled) {
                    alpha = (overallAlpha * 0.65f).roundToInt().coerceIn(0, 255)
                    shader = LinearGradient(
                        gradientEndpoints[0], gradientEndpoints[1],
                        gradientEndpoints[2], gradientEndpoints[3],
                        gradientStartColor,
                        gradientEndColor,
                        Shader.TileMode.CLAMP
                    )
                } else {
                    color = Color.argb((overallAlpha * 0.65f).roundToInt(), 255, 255, 255)
                }
            }
            drawTimeTextOnCanvas(canvas, timeText, x, y, rimPaint, config, pass)
            canvas.restore()
        }
    }

    /**
     * Computes LinearGradient start/end coordinates spanning the full text bounding box
     * (including stacked HH/MM layout so gradients flow smoothly across both rows).
     */
    private fun computeTextGradientEndpoints(
        text: String,
        paint: Paint,
        centerX: Float,
        centerY: Float,
        angleDeg: Float,
        isStacked: Boolean,
        clockLineSpacing: Float
    ): FloatArray {
        val fm = paint.fontMetrics
        val singleLineH = max(fm.descent - fm.ascent, paint.textSize * 0.7f)
        val totalW: Float
        val totalH: Float
        if (isStacked && text.contains('/')) {
            val parts = text.split('/', limit = 2)
            val w1 = paint.measureText(parts.getOrElse(0) { "" })
            val w2 = paint.measureText(parts.getOrElse(1) { "" })
            totalW = max(max(w1, w2), paint.textSize * 0.5f)
            totalH = singleLineH + paint.textSize * clockLineSpacing
        } else {
            totalW = max(paint.measureText(text), paint.textSize * 0.5f)
            totalH = singleLineH
        }
        val rad = Math.toRadians(angleDeg.toDouble())
        val dx = (cos(rad) * totalW * 0.5f).toFloat()
        val dy = (sin(rad) * totalH * 0.5f).toFloat()
        return floatArrayOf(centerX - dx, centerY - dy, centerX + dx, centerY + dy)
    }

    private fun drawTimeTextOnCanvas(
        canvas: Canvas,
        timeText: String,
        x: Float,
        y: Float,
        paint: Paint,
        config: WallpaperConfig,
        pass: ClockDrawPass,
        useSeparateColors: Boolean = false
    ) {
        if (timeText.isEmpty()) return
        val mode = config.depthMode
        val drawHour = when (pass) {
            ClockDrawPass.ALL -> true
            ClockDrawPass.BACK_ONLY -> mode != "Hours Forward"
            ClockDrawPass.FRONT_ONLY -> mode == "Hours Forward"
        }
        val drawMin = when (pass) {
            ClockDrawPass.ALL -> true
            ClockDrawPass.BACK_ONLY -> mode != "Minutes Forward"
            ClockDrawPass.FRONT_ONLY -> mode == "Minutes Forward"
        }
        val savedColor = paint.color
        val savedAlpha = paint.alpha

        // Stacked HH/MM layout: Hour on top, Minute below
        if (config.clockFormat == "HH/MM" && timeText.contains('/')) {
            val parts = timeText.split('/', limit = 2)
            val hourPart = parts.getOrElse(0) { "" }
            val minPart = parts.getOrElse(1) { "" }
            val lineStep = paint.textSize * config.clockLineSpacing
            if (drawHour && hourPart.isNotEmpty()) {
                if (useSeparateColors) {
                    paint.color = config.hourColor
                    paint.alpha = savedAlpha
                }
                canvas.drawText(hourPart, x, y, paint)
            }
            if (drawMin && minPart.isNotEmpty()) {
                if (useSeparateColors) {
                    paint.color = config.minuteColor
                    paint.alpha = savedAlpha
                }
                canvas.drawText(minPart, x, y + lineStep, paint)
            }
            paint.color = savedColor
            paint.alpha = savedAlpha
            return
        }

        // Full single-line fast path (only when not splitting colors)
        if (drawHour && drawMin && !useSeparateColors) {
            canvas.drawText(timeText, x, y, paint)
            return
        }

        // Split single-line into hour, separator, minute while preserving exact centered positions
        val sepIndex = timeText.indexOfFirst { !it.isDigit() }
        val (hourPart, sepPart, minPart) = if (sepIndex > 0) {
            Triple(
                timeText.substring(0, sepIndex),
                timeText.substring(sepIndex, sepIndex + 1),
                timeText.substring(sepIndex + 1)
            )
        } else if (timeText.length >= 4) {
            Triple(timeText.substring(0, 2), "", timeText.substring(2))
        } else {
            Triple(timeText, "", "")
        }

        val totalW = paint.measureText(timeText)
        val startX = x - totalW / 2f
        val hourW = paint.measureText(hourPart)
        val hourAndSepW = paint.measureText(hourPart + sepPart)

        val prevAlign = paint.textAlign
        paint.textAlign = Paint.Align.LEFT
        if (drawHour && hourPart.isNotEmpty()) {
            if (useSeparateColors) {
                paint.color = config.hourColor
                paint.alpha = savedAlpha
            }
            canvas.drawText(hourPart, startX, y, paint)
        }
        val drawSep = (pass == ClockDrawPass.ALL || pass == ClockDrawPass.BACK_ONLY)
        if (drawSep && sepPart.isNotEmpty()) {
            if (useSeparateColors) {
                paint.color = savedColor
                paint.alpha = savedAlpha
            }
            canvas.drawText(sepPart, startX + hourW, y, paint)
        }
        if (drawMin && minPart.isNotEmpty()) {
            if (useSeparateColors) {
                paint.color = config.minuteColor
                paint.alpha = savedAlpha
            }
            canvas.drawText(minPart, startX + hourAndSepW, y, paint)
        }
        paint.textAlign = prevAlign
        paint.color = savedColor
        paint.alpha = savedAlpha
    }

    /**
     * Computes a 4x5 color matrix for Time-of-Day Tone Shift ("auto", "day", "golden", "night").
     */
    fun buildTimeOfDayColorMatrix(
        preset: String = "auto",
        hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    ): FloatArray {
        val effective = when (preset) {
            "day", "golden", "night" -> preset
            else -> when (hourOfDay) {
                in 9..16 -> "day"
                in 6..8, in 17..19 -> "golden"
                else -> "night"
            }
        }
        return when (effective) {
            "day" -> floatArrayOf(
                1.02f, 0f, 0f, 0f, 2f,
                0f, 1.02f, 0f, 0f, 2f,
                0f, 0f, 1.04f, 0f, 3f,
                0f, 0f, 0f, 1f, 0f
            )
            "golden" -> floatArrayOf(
                1.07f, 0f, 0f, 0f, 4f,
                0f, 1.01f, 0f, 0f, 2f,
                0f, 0f, 0.90f, 0f, -2f,
                0f, 0f, 0f, 1f, 0f
            )
            else -> floatArrayOf(
                0.88f, 0f, 0f, 0f, -8f,
                0f, 0.88f, 0f, 0f, -8f,
                0f, 0f, 0.95f, 0f, -4f,
                0f, 0f, 0f, 1f, 0f
            )
        }
    }
}

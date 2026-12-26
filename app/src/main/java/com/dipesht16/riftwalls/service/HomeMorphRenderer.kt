package com.dipesht16.riftwalls.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.Shader
import android.os.Build
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.ui.theme.FontHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

/**
 * Draws one frame of the Lock (progress 0) to Home (progress 1) morph.
 * Supports independent Clock Morph and Wallpaper Morph animations, both keeping
 * the original smooth animation as "default".
 */
object HomeMorphRenderer {

    private val BG_FALLBACK = Color.parseColor("#121212")

    private class Scratch {
        val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
        }
        val destRect = Rect()
        val homeRectF = RectF()
        val textBounds = Rect()
        val date = Date()
        var blurNodeLock: RenderNode? = null
        var blurNodeHome: RenderNode? = null
        var lockFmt: SimpleDateFormat? = null
        var lockPattern: String? = null
        var lockLocale: Locale? = null
        var homeFmt: SimpleDateFormat? = null
        var homePattern: String? = null
        var homeLocale: Locale? = null
    }

    private val threadScratch = object : ThreadLocal<Scratch>() {
        override fun initialValue(): Scratch = Scratch()
    }

    fun draw(
        canvas: Canvas,
        context: Context,
        w: Int,
        h: Int,
        config: WallpaperConfig,
        progress: Float,
        lockBg: Bitmap?,
        lockFg: Bitmap?,
        homeBg: Bitmap?,
        tone: ColorFilter?,
        homeClockAlpha: Float = 1f,
        lockExtras: (Canvas) -> Unit = {}
    ) {
        if (w <= 0 || h <= 0) return
        val s = threadScratch.get()!!
        val p = progress.coerceIn(0f, 1f)
        val inv = 1f - p
        val e = 1f - inv * inv * inv
        val lockAlpha = 1f - e
        val bgZoomIn = config.wakeWallpaperMotion == "zoom_in"
        val fgZoomIn = config.wakeSubjectMotion == "zoom_in" || (config.wakeSubjectMotion == "sync" && bgZoomIn)
        val paint = s.bitmapPaint
        paint.colorFilter = tone
        s.destRect.set(0, 0, w, h)

        val wallStyle = config.homeWallpaperMorphStyle
        val clockStyle = config.homeClockMorphStyle

        fun drawPhotoOn(target: Canvas, bmp: Bitmap?, scale: Float, offX: Float, offY: Float, shiftY: Float = 0f) {
            if (bmp == null || bmp.isRecycled) return
            target.save()
            target.translate(offX * w * 0.5f, offY * h * 0.5f + shiftY)
            target.scale(scale, scale, w / 2f, h / 2f)
            target.drawBitmap(bmp, null, s.destRect, paint)
            target.restore()
        }

        fun faded(target: Canvas, alpha: Float, block: (Canvas) -> Unit) {
            if (alpha <= 0.004f) return
            if (alpha >= 0.996f) {
                block(target)
                return
            }
            val count = target.saveLayerAlpha(0f, 0f, w.toFloat(), h.toFloat(), (alpha * 255).toInt())
            block(target)
            target.restoreToCount(count)
        }

        fun drawBlurred(useHomeNode: Boolean, blurRadius: Float, alpha: Float, block: (Canvas) -> Unit) {
            if (alpha <= 0.004f) return
            if (Build.VERSION.SDK_INT >= 31 && blurRadius >= 0.6f && canvas.isHardwareAccelerated) {
                val node = if (useHomeNode) {
                    s.blurNodeHome ?: RenderNode("morphBlurHome").also { s.blurNodeHome = it }
                } else {
                    s.blurNodeLock ?: RenderNode("morphBlurLock").also { s.blurNodeLock = it }
                }
                node.setPosition(0, 0, w, h)
                val rec = node.beginRecording()
                block(rec)
                node.endRecording()
                node.alpha = alpha.coerceIn(0f, 1f)
                node.setRenderEffect(
                    RenderEffect.createBlurEffect(blurRadius, blurRadius, Shader.TileMode.CLAMP)
                )
                canvas.drawRenderNode(node)
                node.setRenderEffect(null)
                node.alpha = 1f
            } else {
                faded(canvas, alpha, block)
            }
        }

        // 1. Prepare Home clock paint & bounds (needed for both fast path and morph frames)
        val homeTime = formatTime(s, isHome = true, config.homeClockFormat, config.is24HourFormat)
        val text = s.textPaint
        text.typeface = FontHelper.getTypeface(context, config.homeFontFamily)
        text.textSize = config.homeClockSize * w
        text.color = config.homeClockColor
        text.alpha = (config.homeClockOpacity * 255).toInt().coerceIn(0, 255)
        if (config.homeClockOutline) {
            text.style = Paint.Style.STROKE
            text.strokeWidth = text.textSize * 0.025f
        } else {
            text.style = Paint.Style.FILL
            text.strokeWidth = 0f
        }
        if (config.homeClockShadow) {
            text.setShadowLayer(text.textSize * 0.06f, 0f, text.textSize * 0.03f, Color.BLACK)
        } else {
            text.clearShadowLayer()
        }
        val bounds = s.textBounds
        text.getTextBounds(homeTime, 0, homeTime.length, bounds)

        // 2. Draw Home Wallpaper Layer (with Wallpaper Morph motion)
        canvas.drawColor(BG_FALLBACK)
        val homeZoom = when (wallStyle) {
            "crossfade" -> 1f
            "zoom_pull" -> 0.93f + 0.07f * e
            "parallax_push" -> 1.06f - 0.06f * e
            "zoom_dive" -> 1.05f - 0.05f * e
            "curtain_lift" -> 1.02f - 0.02f * e
            "blur_dissolve" -> 1.03f - 0.03f * e
            else -> 1.04f - 0.04f * e // "default"
        }
        val homeShiftY = if (wallStyle == "curtain_lift") h * 0.04f * (1f - e) else 0f

        val drawHomeBgBlock: (Canvas) -> Unit = { target ->
            if (homeBg != null && !homeBg.isRecycled) {
                val scale = maxOf(w.toFloat() / homeBg.width, h.toFloat() / homeBg.height) * homeZoom
                val halfW = homeBg.width * scale / 2f
                val halfH = homeBg.height * scale / 2f
                s.homeRectF.set(
                    w / 2f - halfW,
                    h / 2f - halfH + homeShiftY,
                    w / 2f + halfW,
                    h / 2f + halfH + homeShiftY
                )
                target.drawBitmap(homeBg, null, s.homeRectF, paint)
            } else {
                val dual = config.separateHomeFraming
                drawPhotoOn(
                    target,
                    lockBg,
                    (if (dual) config.homePhotoScale else config.photoScale).coerceIn(1f, 3f) * homeZoom,
                    if (dual) config.homePhotoOffsetX else config.photoOffsetX,
                    if (dual) config.homePhotoOffsetY else config.photoOffsetY,
                    homeShiftY
                )
            }
        }

        // Fast path for the settled Home Screen (progress == 1f): zero extra layers or Lock work
        if (lockAlpha <= 0.004f) {
            drawHomeBgBlock(canvas)
            faded(canvas, homeClockAlpha) { target ->
                target.save()
                target.translate(config.homeClockX * w, config.homeClockY * h)
                if (config.homeClockStretch != 1f) {
                    target.scale(1f, config.homeClockStretch)
                }
                target.drawText(homeTime, 0f, -bounds.exactCenterY(), text)
                target.restore()
            }
            paint.colorFilter = null
            return
        }

        if (wallStyle == "blur_dissolve") {
            val homeBlur = (1f - e) * 22f
            drawBlurred(useHomeNode = true, blurRadius = homeBlur, alpha = 1f, block = drawHomeBgBlock)
        } else {
            drawHomeBgBlock(canvas)
        }

        // 3. Draw Departing Lock Wallpaper + Subject Cutout + Lock/Home Clocks
        val lockScale = config.photoScale.coerceIn(1f, 3f)
        val lockBgMotionScale = when (wallStyle) {
            "parallax_push" -> 1f + 0.07f * e
            "zoom_dive" -> 1f + 0.14f * e
            "zoom_pull" -> 1f - 0.08f * e
            else -> 1f
        }
        val lockFgMotionScale = when (wallStyle) {
            "parallax_push" -> 1f + 0.24f * e
            "zoom_dive" -> 1f + 0.18f * e
            "zoom_pull" -> 1f - 0.10f * e
            else -> 1f
        }
        val lockShiftY = if (wallStyle == "curtain_lift") -h * 0.14f * e else 0f
        val lockBgAlpha = if (wallStyle == "curtain_lift") (1f - p * 1.1f).coerceIn(0f, 1f) else lockAlpha
        val lockFgAlpha = when (wallStyle) {
            "parallax_push" -> (1f - p / 0.55f).coerceIn(0f, 1f)
            "curtain_lift" -> (1f - p / 0.72f).coerceIn(0f, 1f)
            "crossfade" -> lockAlpha
            else -> (1f - p / 0.6f).coerceIn(0f, 1f) // "default"
        }

        val drawLockBgBlock: (Canvas) -> Unit = { target ->
            drawPhotoOn(
                target,
                lockBg,
                lockScale * (if (bgZoomIn) 1.036f else 1f) * lockBgMotionScale,
                config.photoOffsetX,
                config.photoOffsetY,
                lockShiftY
            )
        }

        if (wallStyle == "blur_dissolve") {
            val lockBlur = e * 26f
            drawBlurred(useHomeNode = false, blurRadius = lockBlur, alpha = lockBgAlpha, block = drawLockBgBlock)
        } else {
            faded(canvas, lockBgAlpha, drawLockBgBlock)
        }

        // 4. Compute Clock Morph Geometry (independent of Wallpaper Morph)
        val lockTime = formatTime(s, isHome = false, config.clockFormat, config.is24HourFormat)
        val lockFace = FontHelper.getTypeface(context, config.fontFamily)
        val from = ClockGlassRenderer.clockBox(w, h, config, lockFace, lockTime)
        val homeW = text.measureText(homeTime).coerceAtLeast(1f)
        val homeH = (bounds.height() * config.homeClockStretch).coerceAtLeast(1f)
        val targetX = config.homeClockX * w
        val targetY = config.homeClockY * h

        val clockE = when (clockStyle) {
            "spring_snap" -> {
                val raw = 1f - exp(-6.5f * p) * cos(7.5f * p)
                val endVal = 1f - exp(-6.5f) * cos(7.5f)
                (raw / endVal).coerceIn(0f, 1.06f)
            }
            else -> e
        }
        val midPulse = sin(p * PI).toFloat()

        val cx: Float
        val cy: Float
        val curW: Float
        val curH: Float
        var lockClockAlpha = lockAlpha
        var homeClockFade = e
        var lockScaleExtraX = 1f
        var lockScaleExtraY = 1f
        var homeScaleExtraX = 1f
        var homeScaleExtraY = 1f
        var lockShiftExtraY = 0f
        var homeShiftExtraY = 0f
        var clockTiltDeg = 0f
        var lockFixedInPlace = false
        var homeFixedInPlace = false

        when (clockStyle) {
            "arc_glide" -> {
                val dx = targetX - from.centerX()
                val arcDir = if (dx >= 0f) -1f else 1f
                cx = from.centerX() + dx * e + arcDir * w * 0.08f * midPulse
                cy = from.centerY() + (targetY - from.centerY()) * e - h * 0.045f * midPulse
                curW = from.width() + (homeW - from.width()) * e
                curH = from.height() + (homeH - from.height()) * e
            }
            "zoom_focus" -> {
                cx = from.centerX()
                cy = from.centerY()
                curW = from.width()
                curH = from.height()
                lockFixedInPlace = true
                homeFixedInPlace = true
                lockClockAlpha = (1f - e * 1.35f).coerceIn(0f, 1f)
                homeClockFade = ((e - 0.18f) / 0.82f).coerceIn(0f, 1f)
                val lScale = 1f - 0.16f * e
                lockScaleExtraX = lScale
                lockScaleExtraY = lScale
                val hScale = 1.22f - 0.22f * e
                homeScaleExtraX = hScale
                homeScaleExtraY = hScale
            }
            "curtain" -> {
                cx = from.centerX()
                cy = from.centerY()
                curW = from.width()
                curH = from.height()
                lockFixedInPlace = true
                homeFixedInPlace = true
                lockClockAlpha = (1f - e * 1.3f).coerceIn(0f, 1f)
                homeClockFade = ((e - 0.15f) / 0.85f).coerceIn(0f, 1f)
                lockShiftExtraY = -h * 0.06f * e
                homeShiftExtraY = h * 0.06f * (1f - e)
            }
            "elastic_stretch" -> {
                cx = from.centerX() + (targetX - from.centerX()) * e
                cy = from.centerY() + (targetY - from.centerY()) * e
                curW = from.width() + (homeW - from.width()) * e
                curH = from.height() + (homeH - from.height()) * e
                val stretchY = 1f + 0.24f * midPulse
                val squeezeX = 1f - 0.10f * midPulse
                lockScaleExtraX = squeezeX
                lockScaleExtraY = stretchY
                homeScaleExtraX = squeezeX
                homeScaleExtraY = stretchY
            }
            "kinetic_tilt" -> {
                cx = from.centerX() + (targetX - from.centerX()) * e
                cy = from.centerY() + (targetY - from.centerY()) * e
                curW = from.width() + (homeW - from.width()) * e
                curH = from.height() + (homeH - from.height()) * e
                val dir = if (targetX >= from.centerX()) 1f else -1f
                clockTiltDeg = dir * -9.5f * midPulse
            }
            "crossfade" -> {
                cx = from.centerX()
                cy = from.centerY()
                curW = from.width()
                curH = from.height()
                lockFixedInPlace = true
                homeFixedInPlace = true
            }
            else -> {
                // "default" and "spring_snap"
                cx = from.centerX() + (targetX - from.centerX()) * clockE
                cy = from.centerY() + (targetY - from.centerY()) * clockE
                curW = (from.width() + (homeW - from.width()) * clockE).coerceAtLeast(1f)
                curH = (from.height() + (homeH - from.height()) * clockE).coerceAtLeast(1f)
            }
        }

        val density = context.resources.displayMetrics.density

        fun drawLockClock(pass: ClockDrawPass) = faded(canvas, lockClockAlpha) { target ->
            target.save()
            if (lockFixedInPlace) {
                target.translate(from.centerX(), from.centerY() + lockShiftExtraY)
                if (clockTiltDeg != 0f) target.rotate(clockTiltDeg)
                if (lockScaleExtraX != 1f || lockScaleExtraY != 1f) {
                    target.scale(lockScaleExtraX, lockScaleExtraY)
                }
                target.translate(-from.centerX(), -from.centerY())
            } else {
                target.translate(cx, cy + lockShiftExtraY)
                if (clockTiltDeg != 0f) target.rotate(clockTiltDeg)
                target.scale(
                    (curW / from.width().coerceAtLeast(1f)) * lockScaleExtraX,
                    (curH / from.height().coerceAtLeast(1f)) * lockScaleExtraY
                )
                target.translate(-from.centerX(), -from.centerY())
            }
            ClockGlassRenderer.drawClockLayer(
                canvas = target,
                canvasWidth = w,
                canvasHeight = h,
                density = density,
                timeText = lockTime,
                config = config,
                typeface = lockFace,
                backgroundBitmap = lockBg,
                pass = pass,
                animPhase = 0f
            )
            target.restore()
        }

        val split = config.depthEnabled && config.depthMode != "Standard"
        drawLockClock(if (split) ClockDrawPass.BACK_ONLY else ClockDrawPass.ALL)

        // Subject cutout departs according to Wallpaper Morph style
        faded(canvas, lockFgAlpha) { target ->
            drawPhotoOn(
                target,
                lockFg,
                lockScale * (if (fgZoomIn) 1.052f else 1f) * lockFgMotionScale,
                config.photoOffsetX,
                config.photoOffsetY,
                lockShiftY
            )
        }
        if (split) drawLockClock(ClockDrawPass.FRONT_ONLY)
        faded(canvas, lockBgAlpha) { target -> lockExtras(target) }

        // Arriving Home Clock
        faded(canvas, homeClockFade * homeClockAlpha) { target ->
            target.save()
            if (homeFixedInPlace) {
                target.translate(targetX, targetY + homeShiftExtraY)
                if (clockTiltDeg != 0f) target.rotate(clockTiltDeg)
                target.scale(homeScaleExtraX, homeScaleExtraY * config.homeClockStretch)
            } else {
                target.translate(cx, cy + homeShiftExtraY)
                if (clockTiltDeg != 0f) target.rotate(clockTiltDeg)
                target.scale(
                    (curW / homeW) * homeScaleExtraX,
                    (curH / homeH) * homeScaleExtraY
                )
                target.scale(1f, config.homeClockStretch)
            }
            target.drawText(homeTime, 0f, -bounds.exactCenterY(), text)
            target.restore()
        }
        paint.colorFilter = null
    }

    private fun formatTime(s: Scratch, isHome: Boolean, format: String, is24: Boolean): String {
        val hour = if (is24) "HH" else "hh"
        val pattern = when (format) {
            "HHMM" -> "${hour}mm"
            "HH:MM:SS" -> "$hour:mm:ss"
            "HH.MM" -> "$hour.mm"
            "HH/MM" -> "$hour/mm"
            "HH MM" -> "$hour mm"
            else -> "$hour:mm"
        }
        val locale = Locale.getDefault()
        val fmt = if (isHome) {
            if (s.homeFmt != null && s.homePattern == pattern && s.homeLocale == locale) {
                s.homeFmt!!
            } else {
                SimpleDateFormat(pattern, locale).also {
                    s.homeFmt = it
                    s.homePattern = pattern
                    s.homeLocale = locale
                }
            }
        } else {
            if (s.lockFmt != null && s.lockPattern == pattern && s.lockLocale == locale) {
                s.lockFmt!!
            } else {
                SimpleDateFormat(pattern, locale).also {
                    s.lockFmt = it
                    s.lockPattern = pattern
                    s.lockLocale = locale
                }
            }
        }
        s.date.time = System.currentTimeMillis()
        return fmt.format(s.date)
    }
}

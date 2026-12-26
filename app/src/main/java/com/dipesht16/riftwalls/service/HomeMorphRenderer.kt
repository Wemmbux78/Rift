package com.dipesht16.riftwalls.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.ui.theme.FontHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Draws one frame of the Lock (progress 0) to Home (progress 1) morph. Used by wallpaper and Studio. */
object HomeMorphRenderer {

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
        val p = progress.coerceIn(0f, 1f)
        val inv = 1f - p
        val e = 1f - inv * inv * inv
        val lockAlpha = 1f - e
        val zoomIn = config.wakeWallpaperMotion == "zoom_in"
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { colorFilter = tone }

        fun photo(bmp: Bitmap?, scale: Float, offX: Float, offY: Float) {
            if (bmp == null || bmp.isRecycled) return
            canvas.save()
            canvas.translate(offX * w * 0.5f, offY * h * 0.5f)
            canvas.scale(scale, scale, w / 2f, h / 2f)
            canvas.drawBitmap(bmp, null, Rect(0, 0, w, h), paint)
            canvas.restore()
        }

        fun faded(alpha: Float, block: () -> Unit) {
            if (alpha <= 0.004f) return
            val count = canvas.saveLayerAlpha(0f, 0f, w.toFloat(), h.toFloat(), (alpha.coerceAtMost(1f) * 255).toInt())
            block()
            canvas.restoreToCount(count)
        }

        // Home wallpaper, settling from 1.04x to 1.0x
        canvas.drawColor(Color.parseColor("#121212"))
        val zoom = 1.04f - 0.04f * e
        if (homeBg != null && !homeBg.isRecycled) {
            val s = maxOf(w.toFloat() / homeBg.width, h.toFloat() / homeBg.height) * zoom
            val halfW = homeBg.width * s / 2f
            val halfH = homeBg.height * s / 2f
            canvas.drawBitmap(homeBg, null, RectF(w / 2f - halfW, h / 2f - halfH, w / 2f + halfW, h / 2f + halfH), paint)
        } else {
            val dual = config.separateHomeFraming
            photo(
                lockBg,
                (if (dual) config.homePhotoScale else config.photoScale).coerceIn(1f, 3f) * zoom,
                if (dual) config.homePhotoOffsetX else config.photoOffsetX,
                if (dual) config.homePhotoOffsetY else config.photoOffsetY
            )
        }

        val lockScale = config.photoScale.coerceIn(1f, 3f)
        faded(lockAlpha) {
            photo(lockBg, lockScale * (if (zoomIn) 1.036f else 1f), config.photoOffsetX, config.photoOffsetY)
        }

        // Both clocks follow the same box from the Lock geometry to the Home geometry
        val lockTime = formatTime(config.clockFormat, config.is24HourFormat)
        val lockFace = FontHelper.getTypeface(context, config.fontFamily)
        val from = ClockGlassRenderer.clockBox(w, h, config, lockFace, lockTime)

        val homeTime = formatTime(config.homeClockFormat, config.is24HourFormat)
        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = FontHelper.getTypeface(context, config.homeFontFamily)
            textSize = config.homeClockSize * w
            textAlign = Paint.Align.CENTER
            color = config.homeClockColor
            alpha = (config.homeClockOpacity * 255).toInt().coerceIn(0, 255)
            if (config.homeClockOutline) {
                style = Paint.Style.STROKE
                strokeWidth = textSize * 0.025f
            }
            if (config.homeClockShadow) setShadowLayer(textSize * 0.06f, 0f, textSize * 0.03f, Color.BLACK)
        }
        val bounds = Rect()
        text.getTextBounds(homeTime, 0, homeTime.length, bounds)
        val homeW = text.measureText(homeTime).coerceAtLeast(1f)
        val homeH = (bounds.height() * config.homeClockStretch).coerceAtLeast(1f)

        fun mix(a: Float, b: Float) = a + (b - a) * e
        val cx = mix(from.centerX(), config.homeClockX * w)
        val cy = mix(from.centerY(), config.homeClockY * h)
        val curW = mix(from.width(), homeW)
        val curH = mix(from.height(), homeH)

        fun lockClock(pass: ClockDrawPass) = faded(lockAlpha) {
            canvas.save()
            canvas.translate(cx, cy)
            canvas.scale(curW / from.width().coerceAtLeast(1f), curH / from.height().coerceAtLeast(1f))
            canvas.translate(-from.centerX(), -from.centerY())
            ClockGlassRenderer.drawClockLayer(
                canvas = canvas,
                canvasWidth = w,
                canvasHeight = h,
                density = context.resources.displayMetrics.density,
                timeText = lockTime,
                config = config,
                typeface = lockFace,
                backgroundBitmap = lockBg,
                pass = pass,
                animPhase = 0f
            )
            canvas.restore()
        }

        val split = config.depthEnabled && config.depthMode != "Standard"
        lockClock(if (split) ClockDrawPass.BACK_ONLY else ClockDrawPass.ALL)
        // Subject cutout is gone by 60% of the morph
        faded(1f - p / 0.6f) {
            photo(lockFg, lockScale * (if (zoomIn) 1.052f else 1f), config.photoOffsetX, config.photoOffsetY)
        }
        if (split) lockClock(ClockDrawPass.FRONT_ONLY)
        faded(lockAlpha) { lockExtras(canvas) }

        faded(e * homeClockAlpha) {
            canvas.save()
            canvas.translate(cx, cy)
            canvas.scale(curW / homeW, curH / homeH)
            canvas.scale(1f, config.homeClockStretch)
            canvas.drawText(homeTime, 0f, -bounds.exactCenterY(), text)
            canvas.restore()
        }
    }

    private fun formatTime(format: String, is24: Boolean): String {
        val hour = if (is24) "HH" else "hh"
        val pattern = when (format) {
            "HHMM" -> "${hour}mm"
            "HH:MM:SS" -> "$hour:mm:ss"
            "HH.MM" -> "$hour.mm"
            "HH/MM" -> "$hour/mm"
            "HH MM" -> "$hour mm"
            else -> "$hour:mm"
        }
        return SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
    }
}

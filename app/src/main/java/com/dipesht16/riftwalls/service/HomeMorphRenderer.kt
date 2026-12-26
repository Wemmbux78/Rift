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

        fun photo(bmp: Bitmap?, scale: Float, offX: Float, offY: Float) {
            if (bmp == null || bmp.isRecycled) return
            canvas.save()
            canvas.translate(offX * w * 0.5f, offY * h * 0.5f)
            canvas.scale(scale, scale, w / 2f, h / 2f)
            canvas.drawBitmap(bmp, null, s.destRect, paint)
            canvas.restore()
        }

        fun faded(alpha: Float, block: () -> Unit) {
            if (alpha <= 0.004f) return
            if (alpha >= 0.996f) {
                block()
                return
            }
            val count = canvas.saveLayerAlpha(0f, 0f, w.toFloat(), h.toFloat(), (alpha * 255).toInt())
            block()
            canvas.restoreToCount(count)
        }

        // Home wallpaper, settling from 1.04x to 1.0x
        canvas.drawColor(BG_FALLBACK)
        val zoom = 1.04f - 0.04f * e
        if (homeBg != null && !homeBg.isRecycled) {
            val scale = maxOf(w.toFloat() / homeBg.width, h.toFloat() / homeBg.height) * zoom
            val halfW = homeBg.width * scale / 2f
            val halfH = homeBg.height * scale / 2f
            s.homeRectF.set(w / 2f - halfW, h / 2f - halfH, w / 2f + halfW, h / 2f + halfH)
            canvas.drawBitmap(homeBg, null, s.homeRectF, paint)
        } else {
            val dual = config.separateHomeFraming
            photo(
                lockBg,
                (if (dual) config.homePhotoScale else config.photoScale).coerceIn(1f, 3f) * zoom,
                if (dual) config.homePhotoOffsetX else config.photoOffsetX,
                if (dual) config.homePhotoOffsetY else config.photoOffsetY
            )
        }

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

        // Fast path for the settled Home Screen (progress == 1f): skip all Lock layer work & offscreen layers
        if (lockAlpha <= 0.004f) {
            faded(homeClockAlpha) {
                canvas.save()
                canvas.translate(config.homeClockX * w, config.homeClockY * h)
                if (config.homeClockStretch != 1f) {
                    canvas.scale(1f, config.homeClockStretch)
                }
                canvas.drawText(homeTime, 0f, -bounds.exactCenterY(), text)
                canvas.restore()
            }
            paint.colorFilter = null
            return
        }

        val lockScale = config.photoScale.coerceIn(1f, 3f)
        faded(lockAlpha) {
            photo(lockBg, lockScale * (if (bgZoomIn) 1.036f else 1f), config.photoOffsetX, config.photoOffsetY)
        }

        // Both clocks follow the same box from the Lock geometry to the Home geometry
        val lockTime = formatTime(s, isHome = false, config.clockFormat, config.is24HourFormat)
        val lockFace = FontHelper.getTypeface(context, config.fontFamily)
        val from = ClockGlassRenderer.clockBox(w, h, config, lockFace, lockTime)

        val homeW = text.measureText(homeTime).coerceAtLeast(1f)
        val homeH = (bounds.height() * config.homeClockStretch).coerceAtLeast(1f)

        val cx = from.centerX() + (config.homeClockX * w - from.centerX()) * e
        val cy = from.centerY() + (config.homeClockY * h - from.centerY()) * e
        val curW = from.width() + (homeW - from.width()) * e
        val curH = from.height() + (homeH - from.height()) * e
        val density = context.resources.displayMetrics.density

        fun lockClock(pass: ClockDrawPass) = faded(lockAlpha) {
            canvas.save()
            canvas.translate(cx, cy)
            canvas.scale(curW / from.width().coerceAtLeast(1f), curH / from.height().coerceAtLeast(1f))
            canvas.translate(-from.centerX(), -from.centerY())
            ClockGlassRenderer.drawClockLayer(
                canvas = canvas,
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
            canvas.restore()
        }

        val split = config.depthEnabled && config.depthMode != "Standard"
        lockClock(if (split) ClockDrawPass.BACK_ONLY else ClockDrawPass.ALL)
        // Subject cutout is gone by 60% of the morph
        faded(1f - p / 0.6f) {
            photo(lockFg, lockScale * (if (fgZoomIn) 1.052f else 1f), config.photoOffsetX, config.photoOffsetY)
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

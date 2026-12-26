package com.dipesht16.riftwalls.service

import android.content.Context
import android.graphics.Bitmap
import com.dipesht16.riftwalls.data.model.AppSettings
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.util.Log
import java.io.File
import kotlin.math.max

object BitmapLoader {
    private const val TAG = "BitmapLoader"

    /**
     * Resolves decode dimensions for the live wallpaper according to Settings -> Performance:
     * - high: supersampled up to 1.25x (max 1620px wide) for crisp zoom/parallax on 4K photos
     * - balanced: native 1080p cap (saves RAM & battery on 4K sources)
     * - battery_saver: lightweight 720p cap
     */
    fun resolveQualitySize(context: Context, surfaceWidth: Int, surfaceHeight: Int): Pair<Int, Int> {
        val safeW = surfaceWidth.coerceAtLeast(1)
        val safeH = surfaceHeight.coerceAtLeast(1)
        val maxW = when (AppSettings.load(context).qualityPreset) {
            "high" -> (safeW * 1.25f).toInt().coerceAtMost(1620)
            "battery_saver" -> minOf(safeW, 720)
            else -> minOf(safeW, 1080)
        }
        val scale = maxW.toFloat() / safeW.toFloat()
        val outH = (safeH * scale).toInt().coerceAtLeast(1)
        return maxW to outH
    }

    fun loadOptimizedBitmap(path: String?, targetWidth: Int, targetHeight: Int): Bitmap? {
        if (path.isNullOrEmpty()) return null
        val file = File(path)
        if (!file.exists()) {
            Log.e(TAG, "File does not exist: $path")
            return null
        }

        return try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(path, options)

            val srcWidth = options.outWidth
            val srcHeight = options.outHeight

            if (srcWidth <= 0 || srcHeight <= 0) {
                Log.e(TAG, "Invalid image dimensions for: $path")
                return null
            }

            options.inSampleSize = calculateInSampleSize(srcWidth, srcHeight, targetWidth, targetHeight)
            options.inJustDecodeBounds = false
            options.inPreferredConfig = Bitmap.Config.ARGB_8888

            val decodedBitmap = decodeWithOomFallback(path, options) ?: return null

            if (decodedBitmap.width != targetWidth || decodedBitmap.height != targetHeight) {
                try {
                    val outBitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(outBitmap)
                    val scale = max(
                        targetWidth.toFloat() / decodedBitmap.width.toFloat(),
                        targetHeight.toFloat() / decodedBitmap.height.toFloat()
                    )
                    val dx = (targetWidth - decodedBitmap.width * scale) / 2f
                    val dy = (targetHeight - decodedBitmap.height * scale) / 2f
                    val matrix = Matrix().apply {
                        setScale(scale, scale)
                        postTranslate(dx, dy)
                    }
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                    canvas.drawBitmap(decodedBitmap, matrix, paint)
                    decodedBitmap.recycle()
                    outBitmap
                } catch (oom: OutOfMemoryError) {
                    Log.w(TAG, "OutOfMemoryError scaling bitmap, using decoded bitmap: $path", oom)
                    decodedBitmap
                }
            } else {
                decodedBitmap
            }
        } catch (e: OutOfMemoryError) {
            Log.e(TAG, "OutOfMemoryError loading bitmap: $path", e)
            System.gc()
            null
        } catch (e: Exception) {
            Log.e(TAG, "Error loading bitmap: $path", e)
            null
        }
    }

    private fun decodeWithOomFallback(path: String, options: BitmapFactory.Options): Bitmap? {
        repeat(3) { attempt ->
            try {
                return BitmapFactory.decodeFile(path, options)
            } catch (oom: OutOfMemoryError) {
                Log.w(TAG, "OutOfMemoryError decoding bitmap (attempt ${attempt + 1}): $path", oom)
                System.gc()
                options.inSampleSize = options.inSampleSize.coerceAtLeast(1) * 2
            }
        }
        return null
    }

    private fun calculateInSampleSize(srcWidth: Int, srcHeight: Int, reqWidth: Int, reqHeight: Int): Int {
        var inSampleSize = 1
        if (srcWidth > reqWidth * 2 || srcHeight > reqHeight * 2) {
            val halfWidth = srcWidth / 2
            val halfHeight = srcHeight / 2
            while (halfWidth / inSampleSize >= reqWidth && halfHeight / inSampleSize >= reqHeight) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}

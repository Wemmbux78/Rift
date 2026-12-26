package com.dipesht16.riftwalls.data.service

import android.content.Context
import com.dipesht16.riftwalls.data.model.AppSettings
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.net.Uri
import android.webkit.MimeTypeMap
import android.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

object FileManager {

    fun getAppDirectory(context: Context): File {
        val wallpapersDir = File(context.filesDir, "wallpapers")
        if (!wallpapersDir.exists()) {
            wallpapersDir.mkdirs()
        }
        return wallpapersDir
    }

    /**
     * Copies and downscales (if larger than maxWidth/maxHeight) the picked image URI
     * to the app's private wallpapers directory, respecting EXIF orientation.
     */
    suspend fun saveImageFromUri(
        context: Context,
        uri: Uri,
        maxWidth: Int,
        maxHeight: Int
    ): String = withContext(Dispatchers.IO) {
        val wallpapersDir = getAppDirectory(context)
        val timestamp = System.currentTimeMillis()
        val mime = context.contentResolver.getType(uri)
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)?.let { ".$it" } ?: ".jpg"
        val destFile = File(wallpapersDir, "original_$timestamp$ext")

        // Decode bounds first
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }

        // Check EXIF orientation first; if normal and within safe 4K bounds, copy raw bytes losslessly.
        val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
            try {
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } catch (_: Exception) {
                ExifInterface.ORIENTATION_NORMAL
            }
        } ?: ExifInterface.ORIENTATION_NORMAL

        val srcW = boundsOpts.outWidth
        val srcH = boundsOpts.outHeight
        val isNormalOrientation = orientation == ExifInterface.ORIENTATION_NORMAL ||
            orientation == ExifInterface.ORIENTATION_UNDEFINED
        if (isNormalOrientation && srcW in 1..5000 && srcH in 1..9000) {
            val copied = context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
                true
            } ?: false
            if (copied && destFile.exists() && destFile.length() > 0L) {
                return@withContext destFile.absolutePath
            }
        }

        val reqW = if (maxWidth > 0) maxWidth else 2048
        val reqH = if (maxHeight > 0) maxHeight else 2048

        var inSampleSize = 1
        if (srcW > reqW || srcH > reqH) {
            val halfW = srcW / 2
            val halfH = srcH / 2
            while (halfW / inSampleSize >= reqW && halfH / inSampleSize >= reqH) {
                inSampleSize *= 2
            }
        }

        val decodeOpts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        var decodedWithImageDecoder = false
        val rawBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            decodedWithImageDecoder = true
            decodeUriWithImageDecoder(context, uri, reqW, reqH)
        } else {
            null
        } ?: throw IllegalStateException("Failed to decode selected image")

        val rotatedBitmap = if (decodedWithImageDecoder) {
            rawBitmap
        } else {
            applyExifOrientation(rawBitmap, orientation)
        }
        if (rotatedBitmap != rawBitmap) {
            rawBitmap.recycle()
        }

        FileOutputStream(destFile).use { out ->
            rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
        }
        rotatedBitmap.recycle()

        destFile.absolutePath
    }

    private fun decodeUriWithImageDecoder(
        context: Context,
        uri: Uri,
        maxW: Int,
        maxH: Int
    ): Bitmap? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return null
        return try {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.isMutableRequired = true
                val w = info.size.width
                val h = info.size.height
                if (w > maxW || h > maxH) {
                    val scale = minOf(maxW.toFloat() / w.coerceAtLeast(1), maxH.toFloat() / h.coerceAtLeast(1))
                    decoder.setTargetSize(
                        (w * scale).toInt().coerceAtLeast(1),
                        (h * scale).toInt().coerceAtLeast(1)
                    )
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    /**
     * Resolves target canvas width from Settings -> Performance quality preset:
     * - high: up to 2160px wide (4K)
     * - balanced (default): up to 1080px wide (auto-compresses 4K photos for smooth 120Hz & battery)
     * - battery_saver: up to 720px wide
     */
    fun getPresetMaxWidth(context: Context, screenW: Int): Int {
        val safeScreenW = screenW.coerceAtLeast(720)
        return when (AppSettings.load(context).qualityPreset) {
            "high" -> maxOf(safeScreenW, 2160)
            "battery_saver" -> 720
            else -> minOf(safeScreenW, 1080)
        }
    }

    suspend fun createCenterCroppedCanvas(
        context: Context,
        sourcePath: String,
        targetScreenW: Int,
        targetScreenH: Int
    ): String = withContext(Dispatchers.IO) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(sourcePath, bounds)
        val rawW = bounds.outWidth
        val rawH = bounds.outHeight
        if (rawW <= 0 || rawH <= 0) return@withContext sourcePath

        val screenW = targetScreenW.coerceAtLeast(1)
        val screenH = targetScreenH.coerceAtLeast(1)
        val maxPresetW = getPresetMaxWidth(context, screenW)
        val targetAspect = screenW.toFloat() / screenH.toFloat()
        val rawAspect = rawW.toFloat() / rawH.toFloat()

        // Only reuse sourcePath directly if BOTH aspect ratio matches AND width is already within quality preset
        if (kotlin.math.abs(rawAspect - targetAspect) < 0.01f && rawW <= maxPresetW) {
            return@withContext sourcePath
        }

        // Subsample huge 4K/8K originals safely before scaling to prevent OOM spikes
        var inSampleSize = 1
        while ((rawW / 2) / inSampleSize >= maxPresetW * 2) {
            inSampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val src = BitmapFactory.decodeFile(sourcePath, decodeOpts) ?: return@withContext sourcePath
        val srcAspect = src.width.toFloat() / src.height.toFloat()

        val srcRect = if (srcAspect > targetAspect) {
            val cropW = (src.height * targetAspect).toInt().coerceIn(1, src.width)
            val left = (src.width - cropW) / 2
            android.graphics.Rect(left, 0, left + cropW, src.height)
        } else {
            val cropH = (src.width / targetAspect).toInt().coerceIn(1, src.height)
            val top = (src.height - cropH) / 2
            android.graphics.Rect(0, top, src.width, top + cropH)
        }

        val outW = minOf(srcRect.width(), maxPresetW).coerceAtLeast(1)
        val outH = (outW * (screenH.toFloat() / screenW.toFloat())).toInt().coerceAtLeast(1)
        val outBitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(outBitmap)
        canvas.drawBitmap(
            src,
            srcRect,
            android.graphics.Rect(0, 0, outW, outH),
            android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG or android.graphics.Paint.FILTER_BITMAP_FLAG)
        )
        src.recycle()

        val saved = saveCroppedBitmap(context, outBitmap)
        outBitmap.recycle()
        saved
    }

    suspend fun saveCroppedBitmap(context: Context, bitmap: Bitmap): String =
        withContext(Dispatchers.IO) {
            val wallpapersDir = getAppDirectory(context)
            val timestamp = System.currentTimeMillis()
            val destFile = File(wallpapersDir, "original_${timestamp}_crop.jpg")
            FileOutputStream(destFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            destFile.absolutePath
        }

    /**
     * Imports a user-supplied transparent PNG/WebP subject cutout, preserving full alpha
     * and applying the exact same center-crop framing as [createCenterCroppedCanvas] so it
     * aligns pixel-for-pixel over the original background image.
     */
    suspend fun saveCustomSubjectPngFromUri(
        context: Context,
        uri: Uri,
        targetScreenW: Int,
        targetScreenH: Int
    ): String = withContext(Dispatchers.IO) {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
            try {
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } catch (_: Exception) {
                ExifInterface.ORIENTATION_NORMAL
            }
        } ?: ExifInterface.ORIENTATION_NORMAL

        val srcW = boundsOpts.outWidth
        val srcH = boundsOpts.outHeight
        val reqW = (targetScreenW * 2).coerceAtLeast(1440)
        val reqH = (targetScreenH * 2).coerceAtLeast(2560)
        var inSampleSize = 1
        if (srcW > reqW || srcH > reqH) {
            val halfW = srcW / 2
            val halfH = srcH / 2
            while (halfW / inSampleSize >= reqW && halfH / inSampleSize >= reqH) {
                inSampleSize *= 2
            }
        }

        val decodeOpts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        var decodedWithImageDecoder = false
        val rawBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            decodedWithImageDecoder = true
            decodeUriWithImageDecoder(context, uri, reqW, reqH)
        } else {
            null
        } ?: throw IllegalStateException("Failed to decode subject PNG")

        val oriented = if (decodedWithImageDecoder) {
            rawBitmap
        } else {
            applyExifOrientation(rawBitmap, orientation)
        }
        if (oriented != rawBitmap) rawBitmap.recycle()

        val screenW = targetScreenW.coerceAtLeast(1)
        val screenH = targetScreenH.coerceAtLeast(1)
        val maxPresetW = getPresetMaxWidth(context, screenW)
        val targetAspect = screenW.toFloat() / screenH.toFloat()
        val srcAspect = oriented.width.toFloat() / oriented.height.toFloat()

        val finalBitmap = if (kotlin.math.abs(srcAspect - targetAspect) < 0.01f && oriented.width <= maxPresetW) {
            oriented
        } else {
            val srcRect = if (srcAspect > targetAspect) {
                val cropW = (oriented.height * targetAspect).toInt().coerceIn(1, oriented.width)
                val left = (oriented.width - cropW) / 2
                android.graphics.Rect(left, 0, left + cropW, oriented.height)
            } else {
                val cropH = (oriented.width / targetAspect).toInt().coerceIn(1, oriented.height)
                val top = (oriented.height - cropH) / 2
                android.graphics.Rect(0, top, oriented.width, top + cropH)
            }
            val outW = minOf(srcRect.width(), maxPresetW).coerceAtLeast(1)
            val outH = (outW * (screenH.toFloat() / screenW.toFloat())).toInt().coerceAtLeast(1)
            val outBitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(outBitmap)
            canvas.drawBitmap(
                oriented,
                srcRect,
                android.graphics.Rect(0, 0, outW, outH),
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            )
            oriented.recycle()
            outBitmap
        }

        val savedPath = saveForegroundBitmap(context, finalBitmap, "custom")
        finalBitmap.recycle()
        savedPath
    }

    suspend fun saveForegroundBitmap(context: Context, bitmap: Bitmap, suffix: String = ""): String =
        withContext(Dispatchers.IO) {
            val wallpapersDir = getAppDirectory(context)
            val timestamp = System.currentTimeMillis()
            val name = if (suffix.isNotEmpty()) {
                "foreground_${timestamp}_$suffix.png"
            } else {
                "foreground_$timestamp.png"
            }
            val destFile = File(wallpapersDir, name)
            FileOutputStream(destFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            destFile.absolutePath
        }

    suspend fun saveForegroundBytes(context: Context, bytes: ByteArray, suffix: String = "refined"): String =
        withContext(Dispatchers.IO) {
            val wallpapersDir = getAppDirectory(context)
            val timestamp = System.currentTimeMillis()
            val destFile = File(wallpapersDir, "foreground_${timestamp}_$suffix.png")
            destFile.writeBytes(bytes)
            destFile.absolutePath
        }

    suspend fun saveThumbnail(context: Context, bitmap: Bitmap): String =
        withContext(Dispatchers.IO) {
            val wallpapersDir = getAppDirectory(context)
            val timestamp = System.currentTimeMillis()
            val destFile = File(wallpapersDir, "thumb_$timestamp.png")
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 90, stream)
            destFile.writeBytes(stream.toByteArray())
            destFile.absolutePath
        }

    suspend fun deleteImage(path: String?) = withContext(Dispatchers.IO) {
        if (path.isNullOrEmpty()) return@withContext
        try {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
        }
    }

    suspend fun getCacheSizeBytes(context: Context): Long = withContext(Dispatchers.IO) {
        fun dirSize(file: File): Long {
            if (!file.exists()) return 0L
            if (!file.isDirectory) return file.length()
            return file.listFiles()?.sumOf { dirSize(it) } ?: 0L
        }
        try {
            dirSize(context.cacheDir)
        } catch (_: Exception) {
            0L
        }
    }

    suspend fun clearCache(context: Context) = withContext(Dispatchers.IO) {
        try {
            context.cacheDir.deleteRecursively()
        } catch (_: Exception) {
        }
    }

    suspend fun createSampleWallpaper(context: Context): Pair<String, String> =
        withContext(Dispatchers.IO) {
            val w = 1080
            val h = 2400
            val wallpapersDir = getAppDirectory(context)
            val ts = System.currentTimeMillis()
            val bgFile = File(wallpapersDir, "sample_bg_$ts.jpg")
            val fgFile = File(wallpapersDir, "sample_fg_$ts.png")

            // 1. Foreground peak path (rises into clock area around 27%..35% height)
            val peakPath = Path().apply {
                moveTo(0f, h * 0.62f)
                lineTo(w * 0.16f, h * 0.44f)
                lineTo(w * 0.28f, h * 0.49f)
                lineTo(w * 0.50f, h * 0.27f)
                lineTo(w * 0.72f, h * 0.46f)
                lineTo(w * 0.86f, h * 0.39f)
                lineTo(w.toFloat(), h * 0.56f)
                lineTo(w.toFloat(), h.toFloat())
                lineTo(0f, h.toFloat())
                close()
            }

            // 2. Render full background (sky + glow + distant ridge + foreground peak)
            val bgBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val bgCanvas = Canvas(bgBitmap)

            val skyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, h * 0.65f,
                    intArrayOf(
                        Color.parseColor("#0B1026"),
                        Color.parseColor("#1D2B64"),
                        Color.parseColor("#7B4397"),
                        Color.parseColor("#DC6B5A")
                    ),
                    floatArrayOf(0f, 0.38f, 0.72f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            bgCanvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), skyPaint)

            val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w * 0.50f, h * 0.28f, w * 0.48f,
                    intArrayOf(
                        Color.parseColor("#FFF3B0"),
                        Color.parseColor("#66FF9E80"),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            bgCanvas.drawCircle(w * 0.50f, h * 0.28f, w * 0.48f, orbPaint)

            // Distant misty ridge
            val backRidge = Path().apply {
                moveTo(0f, h * 0.52f)
                lineTo(w * 0.24f, h * 0.38f)
                lineTo(w * 0.54f, h * 0.46f)
                lineTo(w * 0.80f, h * 0.34f)
                lineTo(w.toFloat(), h * 0.48f)
                lineTo(w.toFloat(), h.toFloat())
                lineTo(0f, h.toFloat())
                close()
            }
            val backRidgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#251D44")
            }
            bgCanvas.drawPath(backRidge, backRidgePaint)

            // Foreground peak paint
            val peakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, h * 0.27f, 0f, h.toFloat(),
                    intArrayOf(
                        Color.parseColor("#1E1A36"),
                        Color.parseColor("#0D0B18"),
                        Color.parseColor("#05050A")
                    ),
                    floatArrayOf(0f, 0.38f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            bgCanvas.drawPath(peakPath, peakPaint)

            FileOutputStream(bgFile).use { out ->
                bgBitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            bgBitmap.recycle()

            // 3. Render transparent foreground cutout PNG (only the foreground peak)
            val fgBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val fgCanvas = Canvas(fgBitmap)
            fgCanvas.drawPath(peakPath, peakPaint)

            FileOutputStream(fgFile).use { out ->
                fgBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            fgBitmap.recycle()

            bgFile.absolutePath to fgFile.absolutePath
        }
}

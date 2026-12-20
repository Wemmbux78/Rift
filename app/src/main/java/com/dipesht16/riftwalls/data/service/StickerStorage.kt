package com.dipesht16.riftwalls.data.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Manages the user's on-device custom sticker library stored permanently in
 * `context.filesDir/stickers/`. Supports importing transparent PNG/WebP images
 * and creating cutout stickers from any photo using [SegmentationService].
 */
object StickerStorage {

    private const val DIR_NAME = "stickers"
    private const val MAX_STICKER_DIM = 768

    private fun getStickersDir(context: Context): File {
        val dir = File(context.filesDir, DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun listSavedStickers(context: Context): List<File> {
        val dir = getStickersDir(context)
        return dir.listFiles { f ->
            f.isFile && (f.name.endsWith(".png", true) || f.name.endsWith(".webp", true))
        }?.sortedByDescending { it.lastModified() } ?: emptyList()
    }

    fun deleteSavedSticker(path: String): Boolean {
        return try {
            val file = File(path)
            file.exists() && file.delete()
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Imports a PNG/WebP/image from [uri], preserves alpha transparency, caps the longest edge
     * to [MAX_STICKER_DIM], and caches it permanently inside `filesDir/stickers/`.
     */
    suspend fun importStickerFromUri(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            var decoded: Bitmap? = null
            var scaled: Bitmap? = null
            try {
                val input = context.contentResolver.openInputStream(uri) ?: return@withContext null
                decoded = input.use { BitmapFactory.decodeStream(it) } ?: return@withContext null
                scaled = scaleDownIfNeeded(decoded, MAX_STICKER_DIM)
                val outFile = File(getStickersDir(context), "sticker_${System.currentTimeMillis()}.png")
                FileOutputStream(outFile).use { fos ->
                    scaled.compress(Bitmap.CompressFormat.PNG, 95, fos)
                }
                outFile.absolutePath
            } catch (_: Throwable) {
                null
            } finally {
                if (scaled != null && scaled !== decoded) scaled.recycle()
                decoded?.recycle()
            }
        }

    /**
     * Creates a transparent cutout sticker from any photo using ML Kit subject segmentation,
     * trims empty transparent borders, caps to [MAX_STICKER_DIM], and caches it on device.
     */
    suspend fun createCutoutStickerFromUri(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            var tempInput: File? = null
            var cutoutPath: String? = null
            var rawCutout: Bitmap? = null
            var trimmed: Bitmap? = null
            var scaled: Bitmap? = null
            try {
                // Save temporary source photo for ML Kit
                tempInput = File(context.cacheDir, "sticker_src_${System.currentTimeMillis()}.png")
                val input = context.contentResolver.openInputStream(uri) ?: return@withContext null
                val srcBitmap = input.use { BitmapFactory.decodeStream(it) } ?: return@withContext null
                val srcScaled = scaleDownIfNeeded(srcBitmap, 1280)
                FileOutputStream(tempInput).use { fos ->
                    srcScaled.compress(Bitmap.CompressFormat.PNG, 92, fos)
                }
                if (srcScaled !== srcBitmap) srcScaled.recycle()
                srcBitmap.recycle()

                cutoutPath = SegmentationService.segmentSubject(context, tempInput.absolutePath)
                    ?: return@withContext null
                rawCutout = BitmapFactory.decodeFile(cutoutPath) ?: return@withContext null
                trimmed = trimTransparentBounds(rawCutout)
                scaled = scaleDownIfNeeded(trimmed, MAX_STICKER_DIM)

                val outFile = File(getStickersDir(context), "cutout_${System.currentTimeMillis()}.png")
                FileOutputStream(outFile).use { fos ->
                    scaled.compress(Bitmap.CompressFormat.PNG, 95, fos)
                }
                outFile.absolutePath
            } catch (_: Throwable) {
                null
            } finally {
                if (scaled != null && scaled !== trimmed && scaled !== rawCutout) scaled.recycle()
                if (trimmed != null && trimmed !== rawCutout) trimmed.recycle()
                rawCutout?.recycle()
                tempInput?.delete()
                cutoutPath?.let { File(it).delete() }
            }
        }

    private fun scaleDownIfNeeded(src: Bitmap, maxDim: Int): Bitmap {
        val longest = max(src.width, src.height)
        if (longest <= maxDim) return src
        val ratio = maxDim.toFloat() / longest.toFloat()
        val w = (src.width * ratio).roundToInt().coerceAtLeast(1)
        val h = (src.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, w, h, true)
    }

    private fun trimTransparentBounds(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        var minX = w
        var minY = h
        var maxX = -1
        var maxY = -1
        for (y in 0 until h) {
            val rowOffset = y * w
            for (x in 0 until w) {
                val alpha = (pixels[rowOffset + x] ushr 24) and 0xFF
                if (alpha > 12) {
                    if (x < minX) minX = x
                    if (y < minY) minY = y
                    if (x > maxX) maxX = x
                    if (y > maxY) maxY = y
                }
            }
        }
        if (maxX < minX || maxY < minY) return src
        val pad = 4
        val left = max(0, minX - pad)
        val top = max(0, minY - pad)
        val right = min(w, maxX + pad + 1)
        val bottom = min(h, maxY + pad + 1)
        return Bitmap.createBitmap(src, left, top, right - left, bottom - top)
    }
}

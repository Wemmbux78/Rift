package com.dipesht16.riftwalls.data.repository

import android.content.Context
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.data.service.FileManager
import com.dipesht16.riftwalls.data.service.NetworkHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class RemoteCatalogResponse(
    val version: Int = 1,
    val baseUrl: String = "",
    val wallpapers: List<RemoteWallpaperItem> = emptyList()
)

@Serializable
data class RemoteWallpaperItem(
    val id: String,
    val title: String,
    val category: String = "Featured",
    val thumb: String,
    val bg: String,
    val fg: String? = null,
    val config: RemoteWallpaperConfig = RemoteWallpaperConfig()
) {
    fun resolveUrl(baseUrl: String, path: String): String {
        return if (path.startsWith("http://") || path.startsWith("https://")) {
            path
        } else {
            val cleanBase = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
            cleanBase + path.trimStart('/')
        }
    }
}

@Serializable
data class RemoteWallpaperConfig(
    val fontSize: Float = 0.24f,
    val horizontalPos: Float = 0.48f,
    val verticalPos: Float = 0.24f,
    val clockFormat: String = "HH:MM",
    val is24HourFormat: Boolean = false,
    val fontColor: Int = -1,
    val separateHourMinuteColor: Boolean = false,
    val hourColor: Int = -1,
    val minuteColor: Int = -1,
    val hollowClockEnabled: Boolean = false,
    val fontFamily: String = "Roboto",
    val letterSpacing: Float = 0.0f,
    val clockLineSpacing: Float = 0.90f,
    val secondaryColor: Int? = null,
    val clockGradientEnabled: Boolean = false,
    val clockGradientAngle: Float = 90f,
    val animatedGradientEnabled: Boolean = false,
    val glassShimmerEnabled: Boolean = false,
    val animationSpeed: Float = 1.0f,
    val photoScale: Float = 1.0f,
    val photoOffsetX: Float = 0.0f,
    val photoOffsetY: Float = 0.0f,
    val textOpacity: Float = 1.0f,
    val shadowEnabled: Boolean = true,
    val strokeEnabled: Boolean = false,
    val strokeColor: Int = -16777216,
    val strokeWidth: Float = 6.0f,
    val edgeStrokeEnabled: Boolean = false,
    val atmosphericDepthEnabled: Boolean = false,
    val liquidGlassClockEnabled: Boolean = false,
    val edgeWidth: Float = 8.0f,
    val edgeGlowIntensity: Float = 0.5f,
    val edgeLuma: Float = 2.5f,
    val atmosphericOpacity: Float = 1.0f,
    val atmosphericAmount: Float = 0.25f,
    val atmosphericLuma: Float = 1.2f,
    val depthEnabled: Boolean = true,
    val depthMode: String = "Standard",
    val rotation: Float = 0.0f,
    val stretch: Float = 1.0f,
    val horizontalSkew: Float = 0.0f,
    val verticalSkew: Float = 0.0f,
    val bottomSkewH: Float = 0.0f,
    val leftSkew: Float = 0.0f,
    val showDate: Boolean = false,
    val dateFontSize: Float = 0.034f,
    val dateHorizontalPos: Float = 0.50f,
    val dateVerticalPos: Float = 0.205f,
    val dateColor: Int = -1,
    val dateGradientEnabled: Boolean = false,
    val dateSecondaryColor: Int? = null,
    val dateGradientAngle: Float = 90f,
    val dateFormat: String = "EEE, MMM dd",
    val dateAllCaps: Boolean = true,
    val dateBold: Boolean = false,
    val dateLiquidGlassEnabled: Boolean = true,
    val dateShadowEnabled: Boolean = true,
    val dateGlassShimmerEnabled: Boolean = true,
    val dateFont: String = "Roboto",
    val dateLocale: String = "",
    val dateOrientation: String = "horizontal",
    val customTextEnabled: Boolean = false,
    val customText: String = "",
    val customTextHorizontalPos: Float = 0.50f,
    val customTextVerticalPos: Float = 0.72f,
    val customTextSize: Float = 0.036f,
    val customTextColor: Int = -1,
    val customTextAllCaps: Boolean = false
) {
    fun toWallpaperConfig(): WallpaperConfig = WallpaperConfig(
        fontSize = fontSize,
        horizontalPos = horizontalPos,
        verticalPos = verticalPos,
        clockFormat = clockFormat,
        is24HourFormat = is24HourFormat,
        fontColor = fontColor,
        separateHourMinuteColor = separateHourMinuteColor,
        hourColor = hourColor,
        minuteColor = minuteColor,
        hollowClockEnabled = hollowClockEnabled,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        clockLineSpacing = clockLineSpacing,
        secondaryColor = secondaryColor,
        clockGradientEnabled = clockGradientEnabled,
        clockGradientAngle = clockGradientAngle,
        animatedGradientEnabled = animatedGradientEnabled,
        glassShimmerEnabled = glassShimmerEnabled,
        animationSpeed = animationSpeed,
        photoScale = photoScale,
        photoOffsetX = photoOffsetX,
        photoOffsetY = photoOffsetY,
        textOpacity = textOpacity,
        shadowEnabled = shadowEnabled,
        strokeEnabled = strokeEnabled,
        strokeColor = strokeColor,
        strokeWidth = strokeWidth,
        edgeStrokeEnabled = edgeStrokeEnabled,
        atmosphericDepthEnabled = atmosphericDepthEnabled,
        liquidGlassClockEnabled = liquidGlassClockEnabled,
        edgeWidth = edgeWidth,
        edgeGlowIntensity = edgeGlowIntensity,
        edgeLuma = edgeLuma,
        atmosphericOpacity = atmosphericOpacity,
        atmosphericAmount = atmosphericAmount,
        atmosphericLuma = atmosphericLuma,
        depthEnabled = depthEnabled,
        depthMode = depthMode,
        rotation = rotation,
        stretch = stretch,
        horizontalSkew = horizontalSkew,
        verticalSkew = verticalSkew,
        bottomSkewH = bottomSkewH,
        leftSkew = leftSkew,
        showDate = showDate,
        dateFontSize = dateFontSize,
        dateHorizontalPos = dateHorizontalPos,
        dateVerticalPos = dateVerticalPos,
        dateColor = dateColor,
        dateGradientEnabled = dateGradientEnabled,
        dateSecondaryColor = dateSecondaryColor,
        dateGradientAngle = dateGradientAngle,
        dateFormat = dateFormat,
        dateAllCaps = dateAllCaps,
        dateBold = dateBold,
        dateLiquidGlassEnabled = dateLiquidGlassEnabled,
        dateShadowEnabled = dateShadowEnabled,
        dateGlassShimmerEnabled = dateGlassShimmerEnabled,
        dateFont = dateFont,
        dateLocale = dateLocale,
        dateOrientation = dateOrientation,
        customTextEnabled = customTextEnabled,
        customText = customText,
        customTextHorizontalPos = customTextHorizontalPos,
        customTextVerticalPos = customTextVerticalPos,
        customTextSize = customTextSize,
        customTextColor = customTextColor,
        customTextAllCaps = customTextAllCaps
    )
}

object RemoteCatalogRepository {
    const val CATALOG_CDN_URL =
        "https://cdn.jsdelivr.net/gh/dipesht16/Depth-Catalog@main/wallpapers.json"
    const val CATALOG_URL =
        "https://raw.githubusercontent.com/dipesht16/Depth-Catalog/main/wallpapers.json"
    private const val CACHE_FILE_NAME = "remote_catalog_cache.json"
    private const val PREFS_NAME = "depthx_remote_catalog_prefs"
    private const val KEY_FAVORITE_IDS = "favorite_remote_wallpapers"
    private const val KEY_CATALOG_ETAG = "catalog_etag"

    fun getFavoriteIds(context: Context): Set<String> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_FAVORITE_IDS, emptySet())?.toSet() ?: emptySet()
    }

    fun toggleFavorite(context: Context, wallpaperId: String): Set<String> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = (prefs.getStringSet(KEY_FAVORITE_IDS, emptySet()) ?: emptySet()).toMutableSet()
        if (!current.add(wallpaperId)) {
            current.remove(wallpaperId)
        }
        prefs.edit().putStringSet(KEY_FAVORITE_IDS, current).apply()
        return current.toSet()
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun getCachedCatalog(context: Context): RemoteCatalogResponse? = withContext(Dispatchers.IO) {
        val cacheFile = File(context.filesDir, CACHE_FILE_NAME)
        if (!cacheFile.exists() || cacheFile.length() == 0L) return@withContext null
        try {
            json.decodeFromString<RemoteCatalogResponse>(cacheFile.readText())
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveCatalogCache(context: Context, response: RemoteCatalogResponse) = withContext(Dispatchers.IO) {
        val cacheFile = File(context.filesDir, CACHE_FILE_NAME)
        runCatching {
            cacheFile.writeText(json.encodeToString(RemoteCatalogResponse.serializer(), response))
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_CATALOG_ETAG)
                .apply()
        }
    }

    suspend fun fetchCatalog(
        context: Context,
        forceRefresh: Boolean = false
    ): RemoteCatalogResponse = withContext(Dispatchers.IO) {
        val cacheFile = File(context.filesDir, CACHE_FILE_NAME)
        if (!NetworkHelper.isOnline(context)) {
            if (!forceRefresh && cacheFile.exists() && cacheFile.length() > 0L) {
                return@withContext json.decodeFromString<RemoteCatalogResponse>(cacheFile.readText())
            }
            throw IllegalStateException("No internet connection.")
        }

        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hasCache = cacheFile.exists() && cacheFile.length() > 0L
        val savedEtag = if (!forceRefresh && hasCache) prefs.getString(KEY_CATALOG_ETAG, null) else null

        val rawUrl = if (forceRefresh) {
            "$CATALOG_URL?t=${System.currentTimeMillis()}"
        } else {
            CATALOG_URL
        }

        val rawResult = try {
            downloadTextWithEtag(rawUrl, savedEtag)
        } catch (_: Exception) {
            null
        }

        if (rawResult?.notModified == true && hasCache) {
            return@withContext json.decodeFromString<RemoteCatalogResponse>(cacheFile.readText())
        }

        var downloadedJson = rawResult?.body
        if (!downloadedJson.isNullOrBlank()) {
            cacheFile.writeText(downloadedJson)
            rawResult.etag?.let { prefs.edit().putString(KEY_CATALOG_ETAG, it).apply() }
        } else {
            // Fallback to jsDelivr CDN if raw.githubusercontent.com is unreachable
            downloadedJson = try {
                downloadTextWithEtag(CATALOG_CDN_URL, null)?.body
            } catch (_: Exception) {
                null
            }
            if (!downloadedJson.isNullOrBlank()) {
                cacheFile.writeText(downloadedJson)
            }
        }

        val rawJson = downloadedJson ?: if (hasCache) {
            cacheFile.readText()
        } else {
            throw IllegalStateException("Unable to load wallpaper catalog. Check your internet connection.")
        }

        json.decodeFromString<RemoteCatalogResponse>(rawJson)
    }

    suspend fun downloadWallpaperAssets(
        context: Context,
        baseUrl: String,
        item: RemoteWallpaperItem
    ): Pair<String, String?> = withContext(Dispatchers.IO) {
        val dir = FileManager.getAppDirectory(context)
        val ts = System.currentTimeMillis()

        val bgUrl = item.resolveUrl(baseUrl, item.bg)
        val bgExt = bgUrl.substringAfterLast('.', "jpg").substringBefore('?').take(5).ifBlank { "jpg" }
        val bgFile = File(dir, "preset_${item.id}_bg_$ts.$bgExt")
        downloadBinary(bgUrl, bgFile)

        val fgPath = item.fg?.takeIf { it.isNotBlank() }?.let { fgRel ->
            val fgUrl = item.resolveUrl(baseUrl, fgRel)
            val fgExt = fgUrl.substringAfterLast('.', "png").substringBefore('?').take(5).ifBlank { "png" }
            val fgFile = File(dir, "preset_${item.id}_fg_$ts.$fgExt")
            downloadBinary(fgUrl, fgFile)
            fgFile.absolutePath
        }

        bgFile.absolutePath to fgPath
    }

    suspend fun getOrCachePreviewAssets(
        context: Context,
        baseUrl: String,
        item: RemoteWallpaperItem
    ): Pair<String, String?> = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "remote_previews").apply { mkdirs() }
        val safeId = item.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")

        val bgUrl = item.resolveUrl(baseUrl, item.bg)
        val bgExt = bgUrl.substringAfterLast('.', "jpg").substringBefore('?').take(5).ifBlank { "jpg" }
        val bgFile = File(dir, "${safeId}_bg.$bgExt")

        val fgRel = item.fg?.takeIf { it.isNotBlank() }
        val fgUrl = fgRel?.let { item.resolveUrl(baseUrl, it) }
        val fgFile = fgUrl?.let { url ->
            val fgExt = url.substringAfterLast('.', "png").substringBefore('?').take(5).ifBlank { "png" }
            File(dir, "${safeId}_fg.$fgExt")
        }

        coroutineScope {
            val bgDeferred = async {
                if (!bgFile.exists() || bgFile.length() == 0L) {
                    downloadBinary(bgUrl, bgFile)
                }
            }
            val fgDeferred = async {
                if (fgUrl != null && fgFile != null && (!fgFile.exists() || fgFile.length() == 0L)) {
                    downloadBinary(fgUrl, fgFile)
                }
            }
            bgDeferred.await()
            fgDeferred.await()
        }

        bgFile.absolutePath to fgFile?.absolutePath
    }

    private data class FetchTextResult(
        val body: String? = null,
        val etag: String? = null,
        val notModified: Boolean = false
    )

    private fun downloadTextWithEtag(urlStr: String, ifNoneMatch: String?): FetchTextResult? {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            requestMethod = "GET"
            useCaches = false
            if (!ifNoneMatch.isNullOrBlank()) {
                setRequestProperty("If-None-Match", ifNoneMatch)
            } else {
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("Pragma", "no-cache")
            }
        }
        return try {
            when (conn.responseCode) {
                HttpURLConnection.HTTP_NOT_MODIFIED -> FetchTextResult(notModified = true)
                in 200..299 -> {
                    val text = conn.inputStream.bufferedReader().use { it.readText() }
                    val etag = conn.getHeaderField("ETag")?.trim()
                    FetchTextResult(body = text, etag = etag)
                }
                else -> null
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun downloadBinary(urlStr: String, destFile: File) {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 20000
            requestMethod = "GET"
        }
        val tmpFile = File(destFile.parentFile, "${destFile.name}.tmp")
        try {
            if (conn.responseCode !in 200..299) {
                throw IllegalStateException("HTTP ${conn.responseCode} downloading asset")
            }
            conn.inputStream.use { input ->
                tmpFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            if (destFile.exists()) destFile.delete()
            if (!tmpFile.renameTo(destFile)) {
                tmpFile.copyTo(destFile, overwrite = true)
                tmpFile.delete()
            }
        } catch (e: Exception) {
            tmpFile.delete()
            throw e
        } finally {
            conn.disconnect()
        }
    }
}

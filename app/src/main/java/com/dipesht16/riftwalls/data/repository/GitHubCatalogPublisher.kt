package com.dipesht16.riftwalls.data.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.dipesht16.riftwalls.BuildConfig
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import com.dipesht16.riftwalls.data.model.WallpaperData
import com.dipesht16.riftwalls.data.model.WallpaperProject
import com.dipesht16.riftwalls.ui.components.renderProjectThumbnail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Creator-only publisher for uploading Studio projects directly to the Depth-Catalog GitHub repo.
 * Strictly gated to debug builds (`BuildConfig.DEBUG` + `FLAG_DEBUGGABLE`).
 */
object GitHubCatalogPublisher {
    private const val OWNER = "dipesht16"
    private const val REPO = "Depth-Catalog"
    private const val BRANCH = "main"
    private const val BASE_CDN_URL = "https://cdn.jsdelivr.net/gh/$OWNER/$REPO@$BRANCH/"
    private const val PREFS_NAME = "depthx_debug_publisher_prefs"
    private const val KEY_GITHUB_TOKEN = "github_pat"

    private val prettyJson = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun isAllowed(context: Context): Boolean {
        return BuildConfig.DEBUG &&
            (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    }

    fun getSavedToken(context: Context): String {
        if (!isAllowed(context)) return ""
        val stored = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_GITHUB_TOKEN, "") ?: ""
        return stored.ifBlank { BuildConfig.DEBUG_CATALOG_TOKEN }
    }

    fun saveToken(context: Context, token: String) {
        if (!isAllowed(context)) return
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_GITHUB_TOKEN, token.trim())
            .apply()
    }

    suspend fun publishProject(
        context: Context,
        token: String,
        project: WallpaperProject,
        title: String,
        category: String,
        onStatus: (String) -> Unit
    ): RemoteWallpaperItem = withContext(Dispatchers.IO) {
        if (!isAllowed(context)) {
            throw SecurityException("Publish is only available in debug builds.")
        }
        val cleanToken = token.trim()
        require(cleanToken.isNotEmpty()) { "GitHub token is required." }

        val bgPath = project.originalImagePath
            ?: throw IllegalStateException("Project has no background image.")
        val bgFile = File(bgPath)
        require(bgFile.exists()) { "Background image file not found." }

        val cleanTitle = title.trim().ifBlank { project.name }
        val cleanCategory = category.trim().ifBlank { "Featured" }
        val slug = cleanTitle.lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "wallpaper" }
        val id = "$slug-${System.currentTimeMillis() / 1000L}"

        // 1. Read original full-resolution background + optional foreground + thumbnail
        onStatus("Preparing assets...")
        val bgExt = bgFile.extension.lowercase().ifBlank { "jpg" }
        val bgBytes = bgFile.readBytes()
        val bgRelPath = "wallpapers/$id/bg.$bgExt"

        val fgFile = project.foregroundImagePath
            ?.let(::File)
            ?.takeIf { it.exists() }
        val fgRelPath = fgFile?.let {
            val ext = it.extension.lowercase().ifBlank { "png" }
            "wallpapers/$id/fg.$ext"
        }
        val fgBytes = fgFile?.readBytes()

        val thumbRelPath = "wallpapers/$id/thumb.jpg"
        val thumbBytes = buildThumbnailBytes(context, project, bgFile)

        // 2. Upload blobs + fetch catalog & branch head in parallel
        onStatus("Uploading assets in parallel...")
        val (bgBlobSha, fgBlobSha, thumbBlobSha, existing, headSha) = coroutineScope {
            val bgDeferred = async { createGitBlob(cleanToken, bgBytes) }
            val fgDeferred = async { fgBytes?.let { createGitBlob(cleanToken, it) } }
            val thumbDeferred = async { createGitBlob(cleanToken, thumbBytes) }
            val catalogDeferred = async { fetchRepoFile(cleanToken, "wallpapers.json") }
            val headDeferred = async { getBranchHeadSha(cleanToken) }
            Tuple5(
                bgDeferred.await(),
                fgDeferred.await(),
                thumbDeferred.await(),
                catalogDeferred.await(),
                headDeferred.await()
            )
        }

        // 3. Build updated wallpapers.json and commit all files atomically via Git Trees API
        onStatus("Committing to Depth-Catalog...")
        val currentCatalog = if (existing != null) {
            prettyJson.decodeFromString<RemoteCatalogResponse>(existing.second)
        } else {
            RemoteCatalogResponse(
                version = 1,
                baseUrl = BASE_CDN_URL,
                wallpapers = emptyList()
            )
        }

        val newItem = RemoteWallpaperItem(
            id = id,
            title = cleanTitle,
            category = cleanCategory,
            thumb = thumbRelPath,
            bg = bgRelPath,
            fg = fgRelPath,
            config = project.config.toRemoteConfig()
        )

        val updatedCatalog = currentCatalog.copy(
            baseUrl = currentCatalog.baseUrl.ifBlank { BASE_CDN_URL },
            wallpapers = listOf(newItem) + currentCatalog.wallpapers.filterNot { it.id == id }
        )
        val catalogBytes = prettyJson.encodeToString(RemoteCatalogResponse.serializer(), updatedCatalog)
            .toByteArray(Charsets.UTF_8)
        val catalogBlobSha = createGitBlob(cleanToken, catalogBytes)

        val treeEntries = buildList {
            add(bgRelPath to bgBlobSha)
            if (fgRelPath != null && fgBlobSha != null) {
                add(fgRelPath to fgBlobSha)
            }
            add(thumbRelPath to thumbBlobSha)
            add("wallpapers.json" to catalogBlobSha)
        }
        val baseTreeSha = getCommitTreeSha(cleanToken, headSha)
        val newTreeSha = createGitTree(cleanToken, baseTreeSha, treeEntries)
        val newCommitSha = createGitCommit(
            token = cleanToken,
            message = "Publish $cleanTitle to catalog",
            treeSha = newTreeSha,
            parentSha = headSha
        )
        updateBranchRef(cleanToken, newCommitSha)

        // Best-effort purge jsDelivr cache
        runCatching {
            val purgeUrl = URL("https://purge.jsdelivr.net/gh/$OWNER/$REPO@$BRANCH/wallpapers.json")
            (purgeUrl.openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                requestMethod = "GET"
            }.inputStream.close()
        }

        newItem
    }

    suspend fun deleteCatalogWallpaper(
        context: Context,
        token: String,
        item: RemoteWallpaperItem,
        onStatus: (String) -> Unit
    ) = withContext(Dispatchers.IO) {
        if (!isAllowed(context)) {
            throw SecurityException("Catalog delete is only available in debug builds.")
        }
        val cleanToken = token.trim()
        require(cleanToken.isNotEmpty()) { "GitHub token is required." }

        onStatus("Updating wallpapers.json...")
        val existing = fetchRepoFile(cleanToken, "wallpapers.json")
            ?: throw IllegalStateException("wallpapers.json not found in repo.")
        val currentCatalog = prettyJson.decodeFromString<RemoteCatalogResponse>(existing.second)
        val updatedCatalog = currentCatalog.copy(
            wallpapers = currentCatalog.wallpapers.filterNot { it.id == item.id }
        )

        putFileToGitHub(
            token = cleanToken,
            repoPath = "wallpapers.json",
            bytes = prettyJson.encodeToString(RemoteCatalogResponse.serializer(), updatedCatalog)
                .toByteArray(Charsets.UTF_8),
            commitMessage = "Remove ${item.title} from catalog",
            existingSha = existing.first
        )

        val assetPaths = listOfNotNull(item.bg, item.fg, item.thumb)
            .map { it.trimStart('/') }
            .filter { it.isNotBlank() && !it.startsWith("http://") && !it.startsWith("https://") }
            .distinct()
        for (repoPath in assetPaths) {
            onStatus("Removing $repoPath...")
            runCatching {
                val fileInfo = fetchRepoFile(cleanToken, repoPath)
                if (fileInfo != null) {
                    deleteFileFromGitHub(
                        token = cleanToken,
                        repoPath = repoPath,
                        sha = fileInfo.first,
                        commitMessage = "Delete $repoPath"
                    )
                }
            }
        }

        runCatching {
            val purgeUrl = URL("https://purge.jsdelivr.net/gh/$OWNER/$REPO@$BRANCH/wallpapers.json")
            (purgeUrl.openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                requestMethod = "GET"
            }.inputStream.close()
        }
    }

    private data class Tuple5<A, B, C, D, E>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D,
        val fifth: E
    )

    private fun gitHubRequest(
        token: String,
        path: String,
        method: String,
        payload: String? = null
    ): String {
        val url = URL("https://api.github.com/repos/$OWNER/$REPO/$path")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 20000
            readTimeout = 25000
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            if (payload != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        return try {
            if (payload != null) {
                conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            }
            if (conn.responseCode !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("GitHub $method $path failed (${conn.responseCode}): $err")
            }
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun createGitBlob(token: String, bytes: ByteArray): String {
        val payload = JSONObject().apply {
            put("content", Base64.encodeToString(bytes, Base64.NO_WRAP))
            put("encoding", "base64")
        }.toString()
        val resp = gitHubRequest(token, "git/blobs", "POST", payload)
        return JSONObject(resp).getString("sha")
    }

    private fun getBranchHeadSha(token: String): String {
        val resp = gitHubRequest(token, "git/ref/heads/$BRANCH", "GET")
        return JSONObject(resp).getJSONObject("object").getString("sha")
    }

    private fun getCommitTreeSha(token: String, commitSha: String): String {
        val resp = gitHubRequest(token, "git/commits/$commitSha", "GET")
        return JSONObject(resp).getJSONObject("tree").getString("sha")
    }

    private fun createGitTree(
        token: String,
        baseTreeSha: String,
        entries: List<Pair<String, String>>
    ): String {
        val treeArray = JSONArray().apply {
            entries.forEach { (path, blobSha) ->
                put(
                    JSONObject().apply {
                        put("path", path)
                        put("mode", "100644")
                        put("type", "blob")
                        put("sha", blobSha)
                    }
                )
            }
        }
        val payload = JSONObject().apply {
            put("base_tree", baseTreeSha)
            put("tree", treeArray)
        }.toString()
        val resp = gitHubRequest(token, "git/trees", "POST", payload)
        return JSONObject(resp).getString("sha")
    }

    private fun createGitCommit(
        token: String,
        message: String,
        treeSha: String,
        parentSha: String
    ): String {
        val payload = JSONObject().apply {
            put("message", message)
            put("tree", treeSha)
            put("parents", JSONArray().put(parentSha))
        }.toString()
        val resp = gitHubRequest(token, "git/commits", "POST", payload)
        return JSONObject(resp).getString("sha")
    }

    private fun updateBranchRef(token: String, commitSha: String) {
        val payload = JSONObject().apply {
            put("sha", commitSha)
        }.toString()
        gitHubRequest(token, "git/refs/heads/$BRANCH", "PATCH", payload)
    }

    private fun buildThumbnailBytes(context: Context, project: WallpaperProject, bgFile: File): ByteArray {
        val data = WallpaperData(
            originalImagePath = project.originalImagePath,
            sourceImagePath = project.originalImagePath,
            foregroundImagePath = project.foregroundImagePath
        )
        val rendered = renderProjectThumbnail(
            context = context,
            data = data,
            config = project.config,
            width = 540,
            height = 1170
        )
        if (rendered != null) {
            return ByteArrayOutputStream().use { out ->
                rendered.compress(Bitmap.CompressFormat.JPEG, 88, out)
                rendered.recycle()
                out.toByteArray()
            }
        }
        val thumbFile = project.thumbnailPath?.let(::File)?.takeIf { it.exists() } ?: bgFile
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(thumbFile.absolutePath, opts)
        var sample = 1
        while (opts.outWidth / sample > 720) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = BitmapFactory.decodeFile(thumbFile.absolutePath, decodeOpts)
            ?: return thumbFile.readBytes()
        return ByteArrayOutputStream().use { out ->
            bmp.compress(Bitmap.CompressFormat.JPEG, 88, out)
            bmp.recycle()
            out.toByteArray()
        }
    }

    private fun fetchRepoFile(token: String, repoPath: String): Pair<String, String>? {
        val url = URL("https://api.github.com/repos/$OWNER/$REPO/contents/$repoPath?ref=$BRANCH")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10000
            readTimeout = 10000
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        }
        return try {
            if (conn.responseCode == 404) return null
            if (conn.responseCode !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("GitHub GET failed (${conn.responseCode}): $err")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val obj = Json.parseToJsonElement(body).jsonObject
            val sha = obj["sha"]?.jsonPrimitive?.content ?: return null
            val contentB64 = obj["content"]?.jsonPrimitive?.content
                ?.replace("\n", "")
                ?.replace("\r", "")
                ?: return null
            val decoded = String(Base64.decode(contentB64, Base64.DEFAULT), Charsets.UTF_8)
            sha to decoded
        } finally {
            conn.disconnect()
        }
    }

    private fun putFileToGitHub(
        token: String,
        repoPath: String,
        bytes: ByteArray,
        commitMessage: String,
        existingSha: String? = null
    ) {
        val url = URL("https://api.github.com/repos/$OWNER/$REPO/contents/$repoPath")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "PUT"
            doOutput = true
            connectTimeout = 20000
            readTimeout = 20000
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }
        val payload = JSONObject().apply {
            put("message", commitMessage)
            put("content", Base64.encodeToString(bytes, Base64.NO_WRAP))
            put("branch", BRANCH)
            if (existingSha != null) {
                put("sha", existingSha)
            }
        }.toString()

        try {
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("GitHub upload failed for $repoPath (${conn.responseCode}): $err")
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun deleteFileFromGitHub(
        token: String,
        repoPath: String,
        sha: String,
        commitMessage: String
    ) {
        val url = URL("https://api.github.com/repos/$OWNER/$REPO/contents/$repoPath")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "DELETE"
            doOutput = true
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }
        val payload = JSONObject().apply {
            put("message", commitMessage)
            put("sha", sha)
            put("branch", BRANCH)
        }.toString()

        try {
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("GitHub delete failed for $repoPath (${conn.responseCode}): $err")
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun WallpaperConfig.toRemoteConfig(): RemoteWallpaperConfig = RemoteWallpaperConfig(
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

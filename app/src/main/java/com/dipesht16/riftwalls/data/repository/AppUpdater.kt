package com.dipesht16.riftwalls.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.dipesht16.riftwalls.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class AbiApkInfo(
    val url: String,
    val sha256: String? = null
)

@Serializable
data class AppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String = "",
    val sha256: String? = null,
    val apks: Map<String, AbiApkInfo> = emptyMap(),
    val changelog: String = "",
    val forceUpdate: Boolean = false
)

object AppUpdater {
    const val VERSION_JSON_URL =
        "https://raw.githubusercontent.com/dipesht16/Rift/main/version.json"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun checkForUpdate(context: Context): AppUpdateInfo? = withContext(Dispatchers.IO) {
        val currentVersionCode = getCurrentVersionCode(context)
        val url = URL("$VERSION_JSON_URL?t=${System.currentTimeMillis()}")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            useCaches = false
        }
        try {
            if (conn.responseCode !in 200..299) return@withContext null
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            val info = json.decodeFromString<AppUpdateInfo>(raw)
            if (info.versionCode > currentVersionCode) {
                val tag = if (info.versionName.startsWith("v", ignoreCase = true)) {
                    info.versionName
                } else {
                    "v${info.versionName}"
                }
                val hasInlineChangelog = info.changelog.isNotBlank() &&
                    !info.changelog.equals("Release $tag", ignoreCase = true) &&
                    !info.changelog.equals("Release ${info.versionName}", ignoreCase = true)
                if (hasInlineChangelog) {
                    info
                } else {
                    val releaseNotes = fetchGithubReleaseNotes(info.versionName)
                    if (!releaseNotes.isNullOrBlank()) {
                        info.copy(changelog = releaseNotes)
                    } else {
                        info
                    }
                }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }

    private fun fetchGithubReleaseNotes(versionName: String): String? {
        val tag = if (versionName.startsWith("v", ignoreCase = true)) versionName else "v$versionName"
        val url = URL("https://api.github.com/repos/dipesht16/Rift/releases/tags/$tag")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 5000
            readTimeout = 5000
            setRequestProperty("Accept", "application/vnd.github+json")
            useCaches = false
        }
        return try {
            if (conn.responseCode !in 200..299) return null
            val bodyJson = conn.inputStream.bufferedReader().use { it.readText() }
            val rawBody = org.json.JSONObject(bodyJson).optString("body", "").trim()
            if (rawBody.isBlank()) null else cleanMarkdownForUi(rawBody)
        } catch (_: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }

    private fun cleanMarkdownForUi(markdown: String): String {
        return markdown
            .lines()
            .map { line ->
                line.trim()
                    .removePrefix("> ")
                    .removePrefix(">")
                    .replace(Regex("^#{1,6}\\s*"), "")
                    .replace(Regex("^[-*]\\s+"), "\u2022 ")
                    .replace("**", "")
                    .replace("`", "")
                    .trim()
            }
            .filter { it.isNotBlank() }
            .joinToString("\n")
    }

    fun selectBestApk(info: AppUpdateInfo): Pair<String, String?> {
        for (abi in Build.SUPPORTED_ABIS) {
            val match = info.apks[abi]
            if (match != null && match.url.isNotBlank()) {
                return match.url to match.sha256
            }
        }
        return info.apkUrl to info.sha256
    }

    fun selectedAbiLabel(info: AppUpdateInfo): String {
        for (abi in Build.SUPPORTED_ABIS) {
            if (info.apks.containsKey(abi)) return abi
        }
        return "universal"
    }

    fun openUpdateInBrowser(context: Context, info: AppUpdateInfo) {
        val directUrl = selectBestApk(info).first
        val tag = if (info.versionName.startsWith("v", ignoreCase = true)) {
            info.versionName
        } else {
            "v${info.versionName}"
        }
        val targetUrl = if (directUrl.startsWith("https://")) {
            directUrl
        } else {
            "https://github.com/dipesht16/Rift/releases/tag/$tag"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    @Suppress("DEPRECATION")
    private fun getCurrentVersionCode(context: Context): Int {
        return try {
            val pkgInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode.toInt()
            } else {
                pkgInfo.versionCode
            }
        } catch (_: Exception) {
            BuildConfig.VERSION_CODE
        }
    }
}

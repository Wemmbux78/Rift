package com.dipesht16.riftwalls.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class WallpaperProject(
    val id: String,
    val name: String,
    val createdAtMillis: Long,
    val modifiedAtMillis: Long,
    val thumbnailPath: String? = null,
    val isActive: Boolean = false,
    val originalImagePath: String? = null,
    val foregroundImagePath: String? = null,
    val configJson: String = "{}",
    val originalConfigJson: String? = null
) {
    val config: WallpaperConfig
        get() = try {
            projectJson.decodeFromString<WallpaperConfig>(configJson)
        } catch (_: Exception) {
            WallpaperConfig()
        }

    val originalConfig: WallpaperConfig?
        get() = originalConfigJson?.let { raw ->
            try {
                projectJson.decodeFromString<WallpaperConfig>(raw)
            } catch (_: Exception) {
                null
            }
        }

    companion object {
        val projectJson = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

        fun encodeConfig(config: WallpaperConfig): String {
            return projectJson.encodeToString(config)
        }
    }
}

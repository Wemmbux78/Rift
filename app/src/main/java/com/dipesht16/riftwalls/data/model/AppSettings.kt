package com.dipesht16.riftwalls.data.model

import android.app.ActivityManager
import android.content.Context
import android.os.Build

/**
 * App-wide preferences stored in SharedPreferences.
 */
data class AppSettings(
    val qualityPreset: String = "balanced", // "high" | "balanced" | "battery_saver"
    val updateEveryMinute: Boolean = true,
    val use24Hour: Boolean = true,
    val showGrid: Boolean = false,
    val liquidGlassLens: Boolean = false,
    val reduceDynamicBlur: Boolean = false,
    val collectionCoverflowEnabled: Boolean = true,
    val appTheme: String = "system",
    val appIcon: String = "default"
) {
    private fun writeToPrefs(context: Context): android.content.SharedPreferences.Editor {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.edit()
            .putString(KEY_QUALITY_PRESET, qualityPreset)
            .putBoolean(KEY_UPDATE_EVERY_MINUTE, updateEveryMinute)
            .putBoolean(KEY_USE_24_HOUR, use24Hour)
            .putBoolean(KEY_SHOW_GRID, showGrid)
            .putBoolean(KEY_LIQUID_GLASS_LENS, liquidGlassLens)
            .putBoolean(KEY_REDUCE_DYNAMIC_BLUR, reduceDynamicBlur)
            .putBoolean(KEY_COLLECTION_COVERFLOW, collectionCoverflowEnabled)
            .putString(KEY_APP_THEME, appTheme)
            .putString(KEY_APP_ICON, appIcon)
    }

    fun save(context: Context) {
        writeToPrefs(context).apply()
    }

    fun saveSync(context: Context): Boolean {
        return writeToPrefs(context).commit()
    }

    fun effectiveQualityPreset(context: Context): String {
        return if (qualityPreset == "auto") {
            if (isLowEndDevice(context)) "battery_saver" else "high"
        } else {
            qualityPreset
        }
    }

    companion object {
        private const val PREFS_NAME = "app_settings"
        private const val KEY_QUALITY_PRESET = "quality_preset"
        private const val KEY_UPDATE_EVERY_MINUTE = "update_every_minute"
        private const val KEY_USE_24_HOUR = "use_24hour"
        private const val KEY_SHOW_GRID = "show_grid"
        private const val KEY_LIQUID_GLASS_LENS = "liquid_glass_lens"
        private const val KEY_REDUCE_DYNAMIC_BLUR = "reduce_dynamic_blur"
        private const val KEY_COLLECTION_COVERFLOW = "collection_coverflow_enabled"
        private const val KEY_APP_THEME = "app_theme"
        private const val KEY_APP_ICON = "app_icon"

        @Volatile
        private var cachedIsLowEnd: Boolean? = null

        fun isLowEndDevice(context: Context): Boolean {
            cachedIsLowEnd?.let { return it }
            val result = try {
                val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                if (am == null) {
                    false
                } else if (am.isLowRamDevice) {
                    true
                } else {
                    val info = ActivityManager.MemoryInfo()
                    am.getMemoryInfo(info)
                    info.totalMem in 1L..4_402_341_478L
                }
            } catch (_: Exception) {
                false
            }
            cachedIsLowEnd = result
            return result
        }

        fun supportsOpticalLens(): Boolean =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

        fun load(context: Context): AppSettings {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return AppSettings(
                qualityPreset = prefs.getString(KEY_QUALITY_PRESET, "balanced") ?: "balanced",
                updateEveryMinute = prefs.getBoolean(KEY_UPDATE_EVERY_MINUTE, true),
                use24Hour = prefs.getBoolean(KEY_USE_24_HOUR, true),
                showGrid = prefs.getBoolean(KEY_SHOW_GRID, false),
                liquidGlassLens = prefs.getBoolean(KEY_LIQUID_GLASS_LENS, false) && supportsOpticalLens(),
                reduceDynamicBlur = prefs.getBoolean(KEY_REDUCE_DYNAMIC_BLUR, false),
                collectionCoverflowEnabled = prefs.getBoolean(KEY_COLLECTION_COVERFLOW, true),
                appTheme = prefs.getString(KEY_APP_THEME, "system") ?: "system",
                appIcon = prefs.getString(KEY_APP_ICON, "default") ?: "default"
            )
        }
    }
}

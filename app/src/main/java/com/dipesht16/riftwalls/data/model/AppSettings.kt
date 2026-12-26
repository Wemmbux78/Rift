package com.dipesht16.riftwalls.data.model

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
    val appTheme: String = "system",
    val appIcon: String = "default" // "default" | "white" | "bw"
) {
    fun save(context: Context) {
        editPrefs(context).apply()
    }

    fun saveSync(context: Context) {
        editPrefs(context).commit()
    }

    private fun editPrefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_QUALITY_PRESET, qualityPreset)
            .putBoolean(KEY_UPDATE_EVERY_MINUTE, updateEveryMinute)
            .putBoolean(KEY_USE_24_HOUR, use24Hour)
            .putBoolean(KEY_SHOW_GRID, showGrid)
            .putBoolean(KEY_LIQUID_GLASS_LENS, liquidGlassLens)
            .putBoolean(KEY_REDUCE_DYNAMIC_BLUR, reduceDynamicBlur)
            .putString(KEY_APP_THEME, appTheme)
            .putString(KEY_APP_ICON, appIcon)

    companion object {
        private const val PREFS_NAME = "app_settings"
        private const val KEY_QUALITY_PRESET = "quality_preset"
        private const val KEY_UPDATE_EVERY_MINUTE = "update_every_minute"
        private const val KEY_USE_24_HOUR = "use_24hour"
        private const val KEY_SHOW_GRID = "show_grid"
        private const val KEY_LIQUID_GLASS_LENS = "liquid_glass_lens"
        private const val KEY_REDUCE_DYNAMIC_BLUR = "reduce_dynamic_blur"
        private const val KEY_APP_THEME = "app_theme"
        private const val KEY_APP_ICON = "app_icon"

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
                appTheme = prefs.getString(KEY_APP_THEME, "system") ?: "system",
                appIcon = prefs.getString(KEY_APP_ICON, "default") ?: "default"
            )
        }
    }
}

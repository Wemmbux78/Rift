package com.dipesht16.riftwalls.data.service

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

data class AppLanguageOption(
    val tag: String, // "" = system default
    val nativeName: String
)

/**
 * Manages in-app language selection across all Android versions (API 26+),
 * defaulting to the device's system language ("") and syncing with Android 13+
 * per-app LocaleManager when available.
 */
object AppLanguageManager {

    private const val PREFS_NAME = "rift_ui_prefs"
    private const val KEY_LANG_TAG = "app_language_tag"

    val supportedLanguages = listOf(
        AppLanguageOption("en", "English"),
        AppLanguageOption("pt-BR", "Português (Brasil)"),
        AppLanguageOption("es", "Español"),
        AppLanguageOption("hi", "हिन्दी"),
        AppLanguageOption("in", "Bahasa Indonesia"),
        AppLanguageOption("ru", "Русский")
    )

    fun getSavedLanguageTag(context: Context): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                val lm = context.getSystemService(LocaleManager::class.java)
                val locales = lm?.applicationLocales
                if (locales != null && !locales.isEmpty) {
                    return locales.toLanguageTags().substringBefore(',')
                }
            } catch (_: Exception) {
            }
        }
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANG_TAG, "") ?: ""
    }

    fun getDisplayName(tag: String, systemDefaultLabel: String): String {
        if (tag.isBlank()) return systemDefaultLabel
        return supportedLanguages.firstOrNull {
            it.tag.equals(tag, ignoreCase = true) ||
                (tag.startsWith("pt", ignoreCase = true) && it.tag == "pt-BR") ||
                (tag.startsWith("id", ignoreCase = true) && it.tag == "in")
        }?.nativeName ?: Locale.forLanguageTag(tag).getDisplayName(Locale.getDefault())
    }

    fun setAppLanguage(activity: Activity?, context: Context, tag: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANG_TAG, tag)
            .apply()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                val lm = context.getSystemService(LocaleManager::class.java)
                val list = if (tag.isBlank()) {
                    LocaleList.getEmptyLocaleList()
                } else {
                    LocaleList.forLanguageTags(tag)
                }
                lm?.applicationLocales = list
                return
            } catch (_: Exception) {
            }
        }

        activity?.recreate()
    }

    fun wrapContext(base: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return base
        }
        val tag = base.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANG_TAG, "") ?: ""
        if (tag.isBlank()) return base

        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }
}

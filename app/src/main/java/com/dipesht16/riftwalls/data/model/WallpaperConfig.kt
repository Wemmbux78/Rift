package com.dipesht16.riftwalls.data.model

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class StickerItem(
    val id: String,
    val imagePath: String,
    val x: Float = 0.50f,
    val y: Float = 0.50f,
    val scale: Float = 0.36f,
    val rotation: Float = 0.0f,
    val opacity: Float = 1.0f,
    val layer: String = "behind_subject" // "behind_subject" | "in_front"
)

/**
 * Configuration for the depth wallpaper clock, effects, transforms, and date widget.
 * Also persisted to SharedPreferences ("wallpaper_config") for the Live Wallpaper Service.
 */
@Serializable
data class WallpaperConfig(
    // Basics
    val fontSize: Float = 0.24f,
    val horizontalPos: Float = 0.48f,
    val verticalPos: Float = 0.24f,

    // Typography
    val clockFormat: String = "HH:MM",
    val is24HourFormat: Boolean = false,
    val fontColor: Int = -1, // 0xFFFFFFFF in signed ARGB Int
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

    // Photo Framing (Zoom & Pan for both background & foreground cutout)
    val photoScale: Float = 1.0f,
    val photoOffsetX: Float = 0.0f,
    val photoOffsetY: Float = 0.0f,

    // Effects
    val textOpacity: Float = 1.0f,
    val shadowEnabled: Boolean = true,
    val strokeEnabled: Boolean = false,
    val strokeColor: Int = -16777216, // 0xFF000000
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

    // Transform
    val rotation: Float = 0.0f,
    val stretch: Float = 1.0f,
    val horizontalSkew: Float = 0.0f,
    val verticalSkew: Float = 0.0f,
    val bottomSkewH: Float = 0.0f,
    val leftSkew: Float = 0.0f,

    // File paths (populated when saved to Live Wallpaper prefs)
    val backgroundPath: String? = null,
    val foregroundPath: String? = null,
    val homeBackgroundPath: String? = null,

    // Date Widget
    val showDate: Boolean = false,
    val dateFontSize: Float = 0.034f,
    val dateHorizontalPos: Float = 0.50f,
    val dateVerticalPos: Float = 0.205f,
    val dateColor: Int = -1, // 0xFFFFFFFF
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
    val dateLocale: String = "", // "" = follow app/system locale
    val dateOrientation: String = "horizontal", // "horizontal" | "vertical_down" | "vertical_up"
    val liveDisplayTarget: String = "both", // "home" | "lock" | "both"

    // Continuous Depth Transition & Parallax (Phase 1)
    val unlockTransitionEnabled: Boolean = true,
    val parallaxEnabled: Boolean = false,
    val gyroParallaxEnabled: Boolean = false,
    val parallaxStrength: Float = 0.5f,
    val motionIntensity: Float = 1.0f,

    // Screen Wake-Up Animations (Phase 2)
    val wakeClockStyle: String = "stretch", // "off" | "stretch" | "pop" | "rise" | "tilt" | "breathe"
    val wakeWallpaperMotion: String = "zoom_out", // "off" | "zoom_out" | "zoom_in" | "drift" | "rise"
    val homeMorphEnabled: Boolean = false,
    val homeClockMorphStyle: String = "default", // "default" | "spring_snap" | "arc_glide" | "zoom_focus" | "curtain" | "elastic_stretch" | "kinetic_tilt" | "crossfade"
    val homeWallpaperMorphStyle: String = "default", // "default" | "parallax_push" | "zoom_dive" | "zoom_pull" | "curtain_lift" | "blur_dissolve" | "crossfade"
    val morphDurationMs: Int = 700,
    val homeClockX: Float = 0.5f,
    val homeClockY: Float = 0.48f,
    val homeClockSize: Float = 0.13f,
    val homeClockStretch: Float = 1.0f,
    val homeFontFamily: String = "Roboto",
    val homeClockFormat: String = "HH:MM",
    val homeClockColor: Int = -1,
    val homeClockOpacity: Float = 1.0f,
    val homeClockOutline: Boolean = false,
    val homeClockShadow: Boolean = false,
    val customCutoutEnabled: Boolean = false,
    val wakeSubjectMotion: String = "sync", // "sync" | "off" | "zoom_out" | "zoom_in" | "drift" | "drift_right" | "rise" | "drop" | "tilt_cw" | "tilt_ccw" | "fade_in"
    val wakeSubjectDurationMs: Int = 1000,
    val chargingStyle: String = "off", // "off" | "water_wave" | "shockwave" | "prism_ripple" | "aurora" | "shimmer" | "edge_glow" | "radial_bloom" | "plasma_beams" | "spark_surge"
    val chargingLayer: String = "both", // "both" | "bg_only" | "subject_only"
    val chargingSpeedModeEnabled: Boolean = false,
    val chargingStyleNormal: String = "shimmer",
    val chargingStyleFast: String = "aurora",
    val chargingStyleSuperFast: String = "prism_ripple",
    val chargingDurationMs: Int = 2000,
    val wakeClockDurationMs: Int = 1000,
    val wakeWallpaperDurationMs: Int = 1000,

    // Separate Lock vs Home Framing Sync (Phase 2)
    val separateHomeFraming: Boolean = false,
    val homePhotoScale: Float = 1.0f,
    val homePhotoOffsetX: Float = 0.0f,
    val homePhotoOffsetY: Float = 0.0f,

    // Time-of-Day Tone Shift (Phase 2)
    val timeOfDayToneEnabled: Boolean = false,

    // Custom Text / Second Widget Slot
    val customTextEnabled: Boolean = false,
    val customText: String = "",
    val customTextHorizontalPos: Float = 0.50f,
    val customTextVerticalPos: Float = 0.72f,
    val customTextSize: Float = 0.036f,
    val customTextColor: Int = -1,
    val customTextAllCaps: Boolean = false,
    val customTextFont: String = "Roboto",
    val customTextAnimStyle: String = "off", // "off" | "fade" | "rise" | "drop" | "slide_left" | "slide_right" | "pop" | "elastic" | "zoom_focus" | "expand_x" | "curtain" | "typewriter" | "tilt"
    val customTextAnimDurationMs: Int = 1000,
    val customTextAnimDelayMs: Int = 0,

    // Custom Stickers (user-imported PNG/WebP or cutout stickers cached on device)
    val stickers: List<StickerItem> = emptyList()
) {
    fun saveToSharedPreferences(
        context: Context,
        backgroundImagePath: String? = backgroundPath,
        foregroundImagePath: String? = foregroundPath
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putFloat("fontSize", fontSize)
            putFloat("horizontalPos", horizontalPos)
            putFloat("verticalPos", verticalPos)

            putString("clockFormat", clockFormat)
            putBoolean("is24HourFormat", is24HourFormat)
            putString("fontFamily", fontFamily)
            putInt("fontColor", fontColor)
            putBoolean("separateHourMinuteColor", separateHourMinuteColor)
            putInt("hourColor", hourColor)
            putInt("minuteColor", minuteColor)
            putBoolean("hollowClockEnabled", hollowClockEnabled)
            putBoolean("clockGradientEnabled", clockGradientEnabled)
            if (secondaryColor != null) {
                putInt("secondaryColor", secondaryColor)
            } else {
                remove("secondaryColor")
            }
            putFloat("clockGradientAngle", clockGradientAngle)
            putBoolean("animatedGradientEnabled", animatedGradientEnabled)
            putBoolean("glassShimmerEnabled", glassShimmerEnabled)
            putFloat("animationSpeed", animationSpeed)
            putBoolean("unlockTransitionEnabled", unlockTransitionEnabled)
            putBoolean("parallaxEnabled", parallaxEnabled)
            putBoolean("gyroParallaxEnabled", gyroParallaxEnabled)
            putFloat("parallaxStrength", parallaxStrength)
            putFloat("motionIntensity", motionIntensity)
            putString("wakeClockStyle", wakeClockStyle)
            putString("wakeWallpaperMotion", wakeWallpaperMotion)
            putBoolean("homeMorphEnabled", homeMorphEnabled)
            putString("homeClockMorphStyle", homeClockMorphStyle)
            putString("homeWallpaperMorphStyle", homeWallpaperMorphStyle)
            putInt("morphDurationMs", morphDurationMs)
            putFloat("homeClockX", homeClockX)
            putFloat("homeClockY", homeClockY)
            putFloat("homeClockSize", homeClockSize)
            putFloat("homeClockStretch", homeClockStretch)
            putString("homeFontFamily", homeFontFamily)
            putString("homeClockFormat", homeClockFormat)
            putInt("homeClockColor", homeClockColor)
            putFloat("homeClockOpacity", homeClockOpacity)
            putBoolean("homeClockOutline", homeClockOutline)
            putBoolean("homeClockShadow", homeClockShadow)
            putBoolean("customCutoutEnabled", customCutoutEnabled)
            putString("wakeSubjectMotion", wakeSubjectMotion)
            putInt("wakeSubjectDurationMs", wakeSubjectDurationMs)
            putString("chargingStyle", chargingStyle)
            putString("chargingLayer", chargingLayer)
            putBoolean("chargingSpeedModeEnabled", chargingSpeedModeEnabled)
            putString("chargingStyleNormal", chargingStyleNormal)
            putString("chargingStyleFast", chargingStyleFast)
            putString("chargingStyleSuperFast", chargingStyleSuperFast)
            putInt("chargingDurationMs", chargingDurationMs)
            putInt("wakeClockDurationMs", wakeClockDurationMs)
            putInt("wakeWallpaperDurationMs", wakeWallpaperDurationMs)
            putFloat("photoScale", photoScale)
            putFloat("photoOffsetX", photoOffsetX)
            putFloat("photoOffsetY", photoOffsetY)
            putBoolean("separateHomeFraming", separateHomeFraming)
            putFloat("homePhotoScale", homePhotoScale)
            putFloat("homePhotoOffsetX", homePhotoOffsetX)
            putFloat("homePhotoOffsetY", homePhotoOffsetY)
            putBoolean("timeOfDayToneEnabled", timeOfDayToneEnabled)

            putFloat("letterSpacing", letterSpacing)
            putFloat("clockLineSpacing", clockLineSpacing)
            putFloat("textOpacity", textOpacity)

            putBoolean("shadowEnabled", shadowEnabled)
            putBoolean("strokeEnabled", strokeEnabled)
            putInt("strokeColor", strokeColor)
            putFloat("strokeWidth", strokeWidth)
            putBoolean("edgeStrokeEnabled", edgeStrokeEnabled)
            putBoolean("atmosphericDepthEnabled", atmosphericDepthEnabled)
            putBoolean("liquidGlassClockEnabled", liquidGlassClockEnabled)
            putFloat("edgeWidth", edgeWidth)
            putFloat("edgeGlowIntensity", edgeGlowIntensity)
            putFloat("edgeLuma", edgeLuma)
            putFloat("atmosphericOpacity", atmosphericOpacity)
            putFloat("atmosphericAmount", atmosphericAmount)
            putFloat("atmosphericLuma", atmosphericLuma)
            putBoolean("depthEnabled", depthEnabled)
            putString("depthMode", depthMode)

            putFloat("rotation", rotation)
            putFloat("stretch", stretch)
            putFloat("horizontalSkew", horizontalSkew)
            putFloat("verticalSkew", verticalSkew)
            putFloat("bottomSkewH", bottomSkewH)
            putFloat("leftSkew", leftSkew)

            putString("backgroundPath", backgroundImagePath)
            putString("foregroundPath", foregroundImagePath)
            if (!homeBackgroundPath.isNullOrBlank()) {
                putString("homeBackgroundPath", homeBackgroundPath)
            }
            // Do not remove homeBackgroundPath when null — Separate Home Wallpaper is managed globally via setHomeBackgroundPath()

            putBoolean("showDate", showDate)
            putFloat("dateFontSize", dateFontSize)
            putFloat("dateHorizontalPos", dateHorizontalPos)
            putFloat("dateVerticalPos", dateVerticalPos)
            putInt("dateColor", dateColor)
            putBoolean("dateGradientEnabled", dateGradientEnabled)
            if (dateSecondaryColor != null) {
                putInt("dateSecondaryColor", dateSecondaryColor)
            } else {
                remove("dateSecondaryColor")
            }
            putFloat("dateGradientAngle", dateGradientAngle)
            putString("dateFormat", dateFormat)
            putBoolean("dateAllCaps", dateAllCaps)
            putBoolean("dateBold", dateBold)
            putBoolean("dateLiquidGlassEnabled", dateLiquidGlassEnabled)
            putBoolean("dateShadowEnabled", dateShadowEnabled)
            putBoolean("dateGlassShimmerEnabled", dateGlassShimmerEnabled)
            putString("dateFont", dateFont)
            putString("dateLocale", dateLocale)
            putString("dateOrientation", dateOrientation)
            putString("liveDisplayTarget", liveDisplayTarget)
            putBoolean("customTextEnabled", customTextEnabled)
            putString("customText", customText)
            putFloat("customTextHorizontalPos", customTextHorizontalPos)
            putFloat("customTextVerticalPos", customTextVerticalPos)
            putFloat("customTextSize", customTextSize)
            putInt("customTextColor", customTextColor)
            putBoolean("customTextAllCaps", customTextAllCaps)
            putString("customTextFont", customTextFont)
            putString("customTextAnimStyle", customTextAnimStyle)
            putInt("customTextAnimDurationMs", customTextAnimDurationMs)
            putInt("customTextAnimDelayMs", customTextAnimDelayMs)
            putString("stickersJson", stickerJson.encodeToString(stickers))

            commit()
        }
    }

    companion object {
        const val PREFS_NAME = "wallpaper_config"

        fun getHomeBackgroundPath(context: Context): String? {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString("homeBackgroundPath", null)
                ?.takeIf { it.isNotBlank() }
        }

        fun setHomeBackgroundPath(context: Context, path: String?) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().apply {
                if (!path.isNullOrBlank()) {
                    putString("homeBackgroundPath", path)
                } else {
                    remove("homeBackgroundPath")
                }
                apply()
            }
        }

        fun fromSharedPreferences(context: Context): WallpaperConfig {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return WallpaperConfig(
                fontSize = prefs.getFloat("fontSize", 0.24f),
                horizontalPos = prefs.getFloat("horizontalPos", 0.48f),
                verticalPos = prefs.getFloat("verticalPos", 0.24f),
                clockFormat = prefs.getString("clockFormat", "HH:MM") ?: "HH:MM",
                is24HourFormat = prefs.getBoolean("is24HourFormat", false),
                fontFamily = prefs.getString("fontFamily", "Roboto") ?: "Roboto",
                fontColor = prefs.getInt("fontColor", -1),
                separateHourMinuteColor = prefs.getBoolean("separateHourMinuteColor", false),
                hourColor = prefs.getInt("hourColor", -1),
                minuteColor = prefs.getInt("minuteColor", -1),
                hollowClockEnabled = prefs.getBoolean("hollowClockEnabled", false),
                secondaryColor = if (prefs.contains("secondaryColor")) prefs.getInt("secondaryColor", -1) else null,
                clockGradientEnabled = prefs.getBoolean("clockGradientEnabled", false),
                clockGradientAngle = prefs.getFloat("clockGradientAngle", 90f),
                animatedGradientEnabled = prefs.getBoolean("animatedGradientEnabled", false),
                glassShimmerEnabled = prefs.getBoolean("glassShimmerEnabled", false),
                animationSpeed = prefs.getFloat("animationSpeed", 1.0f),
                photoScale = prefs.getFloat("photoScale", 1.0f),
                photoOffsetX = prefs.getFloat("photoOffsetX", 0.0f),
                photoOffsetY = prefs.getFloat("photoOffsetY", 0.0f),
                letterSpacing = prefs.getFloat("letterSpacing", 0.0f),
                clockLineSpacing = prefs.getFloat("clockLineSpacing", 0.90f),
                textOpacity = prefs.getFloat("textOpacity", 1.0f),
                shadowEnabled = prefs.getBoolean("shadowEnabled", true),
                strokeEnabled = prefs.getBoolean("strokeEnabled", false),
                strokeColor = prefs.getInt("strokeColor", -16777216),
                strokeWidth = prefs.getFloat("strokeWidth", 6.0f),
                edgeStrokeEnabled = prefs.getBoolean("edgeStrokeEnabled", false),
                atmosphericDepthEnabled = prefs.getBoolean("atmosphericDepthEnabled", false),
                liquidGlassClockEnabled = prefs.getBoolean("liquidGlassClockEnabled", false),
                edgeWidth = prefs.getFloat("edgeWidth", 8.0f),
                edgeGlowIntensity = prefs.getFloat("edgeGlowIntensity", 0.5f),
                edgeLuma = prefs.getFloat("edgeLuma", 2.5f),
                atmosphericOpacity = prefs.getFloat("atmosphericOpacity", 1.0f),
                atmosphericAmount = prefs.getFloat("atmosphericAmount", 0.25f),
                atmosphericLuma = prefs.getFloat("atmosphericLuma", 1.2f),
                depthEnabled = prefs.getBoolean("depthEnabled", true),
                depthMode = prefs.getString("depthMode", "Standard") ?: "Standard",
                rotation = prefs.getFloat("rotation", 0.0f),
                stretch = prefs.getFloat("stretch", 1.0f),
                horizontalSkew = prefs.getFloat("horizontalSkew", 0.0f),
                verticalSkew = prefs.getFloat("verticalSkew", 0.0f),
                bottomSkewH = prefs.getFloat("bottomSkewH", 0.0f),
                leftSkew = prefs.getFloat("leftSkew", 0.0f),
                backgroundPath = prefs.getString("backgroundPath", null),
                foregroundPath = prefs.getString("foregroundPath", null),
                homeBackgroundPath = prefs.getString("homeBackgroundPath", null),
                showDate = prefs.getBoolean("showDate", false),
                dateFontSize = prefs.getFloat("dateFontSize", 0.034f),
                dateHorizontalPos = prefs.getFloat("dateHorizontalPos", 0.50f),
                dateVerticalPos = prefs.getFloat("dateVerticalPos", 0.205f),
                dateColor = prefs.getInt("dateColor", -1),
                dateGradientEnabled = prefs.getBoolean("dateGradientEnabled", false),
                dateSecondaryColor = if (prefs.contains("dateSecondaryColor")) prefs.getInt("dateSecondaryColor", -1) else null,
                dateGradientAngle = prefs.getFloat("dateGradientAngle", 90f),
                dateFormat = prefs.getString("dateFormat", "EEE, MMM dd") ?: "EEE, MMM dd",
                dateAllCaps = prefs.getBoolean("dateAllCaps", true),
                dateBold = prefs.getBoolean("dateBold", false),
                dateLiquidGlassEnabled = prefs.getBoolean("dateLiquidGlassEnabled", true),
                dateShadowEnabled = prefs.getBoolean("dateShadowEnabled", true),
                dateGlassShimmerEnabled = prefs.getBoolean("dateGlassShimmerEnabled", true),
                dateFont = prefs.getString("dateFont", "Roboto") ?: "Roboto",
                dateLocale = prefs.getString("dateLocale", "") ?: "",
                dateOrientation = prefs.getString("dateOrientation", "horizontal") ?: "horizontal",
                liveDisplayTarget = prefs.getString("liveDisplayTarget", "both") ?: "both",
                unlockTransitionEnabled = prefs.getBoolean("unlockTransitionEnabled", true),
                parallaxEnabled = prefs.getBoolean("parallaxEnabled", false),
                gyroParallaxEnabled = prefs.getBoolean("gyroParallaxEnabled", false),
                parallaxStrength = prefs.getFloat("parallaxStrength", 0.5f),
                motionIntensity = prefs.getFloat("motionIntensity", 1.0f),
                wakeClockStyle = prefs.getString("wakeClockStyle", "stretch") ?: "stretch",
                wakeWallpaperMotion = prefs.getString("wakeWallpaperMotion", "zoom_out") ?: "zoom_out",
                homeMorphEnabled = prefs.getBoolean("homeMorphEnabled", false),
                homeClockMorphStyle = prefs.getString("homeClockMorphStyle", "default") ?: "default",
                homeWallpaperMorphStyle = prefs.getString("homeWallpaperMorphStyle", "default") ?: "default",
                morphDurationMs = prefs.getInt("morphDurationMs", 700),
                homeClockX = prefs.getFloat("homeClockX", 0.5f),
                homeClockY = prefs.getFloat("homeClockY", 0.48f),
                homeClockSize = prefs.getFloat("homeClockSize", 0.13f),
                homeClockStretch = prefs.getFloat("homeClockStretch", 1.0f),
                homeFontFamily = prefs.getString("homeFontFamily", "Roboto") ?: "Roboto",
                homeClockFormat = prefs.getString("homeClockFormat", "HH:MM") ?: "HH:MM",
                homeClockColor = prefs.getInt("homeClockColor", -1),
                homeClockOpacity = prefs.getFloat("homeClockOpacity", 1.0f),
                homeClockOutline = prefs.getBoolean("homeClockOutline", false),
                homeClockShadow = prefs.getBoolean("homeClockShadow", false),
                customCutoutEnabled = prefs.getBoolean("customCutoutEnabled", false),
                wakeSubjectMotion = prefs.getString("wakeSubjectMotion", "sync") ?: "sync",
                wakeSubjectDurationMs = prefs.getInt("wakeSubjectDurationMs", 1000),
                chargingStyle = prefs.getString("chargingStyle", "off") ?: "off",
                chargingLayer = prefs.getString("chargingLayer", "both") ?: "both",
                chargingSpeedModeEnabled = prefs.getBoolean("chargingSpeedModeEnabled", false),
                chargingStyleNormal = prefs.getString("chargingStyleNormal", "shimmer") ?: "shimmer",
                chargingStyleFast = prefs.getString("chargingStyleFast", "aurora") ?: "aurora",
                chargingStyleSuperFast = prefs.getString("chargingStyleSuperFast", "prism_ripple") ?: "prism_ripple",
                chargingDurationMs = prefs.getInt("chargingDurationMs", 2000),
                wakeClockDurationMs = prefs.getInt("wakeClockDurationMs", 1000),
                wakeWallpaperDurationMs = prefs.getInt("wakeWallpaperDurationMs", 1000),
                separateHomeFraming = prefs.getBoolean("separateHomeFraming", false),
                homePhotoScale = prefs.getFloat("homePhotoScale", 1.0f),
                homePhotoOffsetX = prefs.getFloat("homePhotoOffsetX", 0.0f),
                homePhotoOffsetY = prefs.getFloat("homePhotoOffsetY", 0.0f),
                timeOfDayToneEnabled = prefs.getBoolean("timeOfDayToneEnabled", false),
                customTextEnabled = prefs.getBoolean("customTextEnabled", false),
                customText = prefs.getString("customText", "") ?: "",
                customTextHorizontalPos = prefs.getFloat("customTextHorizontalPos", 0.50f),
                customTextVerticalPos = prefs.getFloat("customTextVerticalPos", 0.72f),
                customTextSize = prefs.getFloat("customTextSize", 0.036f),
                customTextColor = prefs.getInt("customTextColor", -1),
                customTextAllCaps = prefs.getBoolean("customTextAllCaps", false),
                customTextFont = prefs.getString("customTextFont", prefs.getString("dateFont", "Roboto") ?: "Roboto") ?: "Roboto",
                customTextAnimStyle = prefs.getString("customTextAnimStyle", "off") ?: "off",
                customTextAnimDurationMs = prefs.getInt("customTextAnimDurationMs", 1000),
                customTextAnimDelayMs = prefs.getInt("customTextAnimDelayMs", 0),
                stickers = try {
                    val raw = prefs.getString("stickersJson", null)
                    if (!raw.isNullOrBlank()) stickerJson.decodeFromString<List<StickerItem>>(raw) else emptyList()
                } catch (_: Exception) {
                    emptyList()
                }
            )
        }

        private val stickerJson = Json { ignoreUnknownKeys = true }
    }
}

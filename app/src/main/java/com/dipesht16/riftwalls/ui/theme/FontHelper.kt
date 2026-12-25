package com.dipesht16.riftwalls.ui.theme

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.util.LruCache
import java.util.concurrent.ConcurrentHashMap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.dipesht16.riftwalls.R

enum class FontCategory(val label: String) {
    ALL("All"),
    FAVORITES("Favorites"),
    TALL("Tall Font"),
    FAMILIES("Multi-Style"),
    MODERN("Modern & Minimal"),
    ANIME("Pop & Manga"),
    CYBER_PIXEL("Cyber & Pixel"),
    GRUNGE("Distressed"),
    PLAYFUL("Groovy"),
    DISPLAY("Display"),
    SYSTEM("Google & System")
}

data class FontVariant(
    val id: String,
    val label: String,
    val assetPath: String?
)

data class FontFamilyGroup(
    val familyName: String,
    val category: FontCategory,
    val variants: List<FontVariant>
) {
    val defaultVariant: FontVariant get() = variants.first()
}

object FontHelper {

    // Graceful fallback mapping if an older saved project references removed proprietary font IDs
    private val legacyOpenFallbackMap = mapOf(
        "New York Heavy" to "Playfair Display",
        "New York Semibold" to "Playfair Display",
        "SF Pro Rails" to "Plus Jakarta Sans",
        "SF Pro Rounded" to "Outfit",
        "SF Pro Soft" to "Plus Jakarta Sans",
        "SF Pro Stencil" to "Syne",
        "SF Pro Semibold" to "Inter",
        "SF Pro Display" to "Inter",
        "SF Pro Mono" to "JetBrains Mono"
    )

    private val googleFontNames = listOf(
        "Roboto",
        "Inter",
        "Plus Jakarta Sans",
        "DM Sans",
        "Outfit",
        "Poppins",
        "Manrope",
        "Space Grotesk",
        "Montserrat",
        "Playfair Display",
        "Instrument Serif",
        "DM Serif Display",
        "Cormorant Garamond",
        "JetBrains Mono",
        "Space Mono",
        "IBM Plex Mono",
        "Bebas Neue",
        "Oswald",
        "Anton",
        "Barlow Condensed",
        "Big Shoulders Display",
        "Lilita One",
        "Rubik",
        "Syne"
    )

    private val googleFontProvider by lazy {
        GoogleFont.Provider(
            providerAuthority = "com.google.android.gms.fonts",
            providerPackage = "com.google.android.gms",
            certificates = R.array.com_google_android_gms_fonts_certs
        )
    }

    private const val PREFS_NAME = "depthx_font_prefs"
    private const val KEY_FAVORITE_FONTS = "favorite_fonts"

    fun getFavoriteFontIds(context: Context): Set<String> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_FAVORITE_FONTS, emptySet())?.toSet() ?: emptySet()
    }

    fun toggleFavoriteFamily(
        context: Context,
        family: FontFamilyGroup,
        activeVariantId: String
    ): Set<String> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = (prefs.getStringSet(KEY_FAVORITE_FONTS, emptySet()) ?: emptySet()).toMutableSet()
        val familyVariantIds = family.variants.map { it.id }.toSet()
        val alreadyFavorited = current.any { it in familyVariantIds }
        if (alreadyFavorited) {
            current.removeAll(familyVariantIds)
        } else {
            current.add(activeVariantId)
        }
        prefs.edit().putStringSet(KEY_FAVORITE_FONTS, current).apply()
        return current.toSet()
    }

    private val typefaceCache = LruCache<String, Typeface>(48)
    private val composeFontCache = LruCache<String, FontFamily>(48)

    @Volatile
    private var cachedCatalog: List<FontFamilyGroup>? = null

    fun getFontCatalog(context: Context): List<FontFamilyGroup> {
        cachedCatalog?.let { return it }
        synchronized(this) {
            cachedCatalog?.let { return it }
            val built = buildCatalog(context.applicationContext)
            cachedCatalog = built
            return built
        }
    }

    fun findFamilyForFontId(context: Context, fontId: String): FontFamilyGroup? {
        val catalog = getFontCatalog(context)
        return catalog.firstOrNull { group ->
            group.variants.any { it.id == fontId }
        }
    }

    private fun buildCatalog(context: Context): List<FontFamilyGroup> {
        val assetFiles = collectFontAssets(context, "fonts")
            .filter { hasClockDigits(context, it) }
            .sortedBy { it.lowercase() }

        val grouped = linkedMapOf<String, MutableList<Pair<String, String>>>()
        val tallGrouped = linkedMapOf<String, MutableList<Pair<String, String>>>()

        for (assetPath in assetFiles) {
            val fileName = assetPath.substringAfterLast('/')
            val (family, variant) = classifyFontFile(fileName)
            if (assetPath.startsWith("fonts/tall/", ignoreCase = true)) {
                tallGrouped.getOrPut(family) { mutableListOf() }.add(variant to assetPath)
            } else {
                grouped.getOrPut(family) { mutableListOf() }.add(variant to assetPath)
            }
        }

        val groups = mutableListOf<FontFamilyGroup>()

        // 1. Open-Source Google & System fonts first
        for (name in googleFontNames) {
            groups.add(
                FontFamilyGroup(
                    familyName = name,
                    category = FontCategory.SYSTEM,
                    variants = listOf(FontVariant(id = name, label = "Bold", assetPath = null))
                )
            )
        }

        // 2. Multi-style families, then categorized single-style fonts
        val multiStyleGroups = mutableListOf<FontFamilyGroup>()
        val singleStyleGroups = mutableListOf<FontFamilyGroup>()

        for ((family, items) in grouped) {
            val variants = items.toVariants()
            if (variants.size > 1) {
                multiStyleGroups.add(
                    FontFamilyGroup(
                        familyName = family,
                        category = FontCategory.FAMILIES,
                        variants = variants
                    )
                )
            } else {
                singleStyleGroups.add(
                    FontFamilyGroup(
                        familyName = family,
                        category = resolveDisplayCategory(family),
                        variants = variants
                    )
                )
            }
        }

        groups.addAll(multiStyleGroups.sortedBy { it.familyName.lowercase() })
        groups.addAll(singleStyleGroups.sortedBy { it.familyName.lowercase() })

        // 4. Tall Font subfamily (from assets/fonts/tall/)
        val tallGroups = tallGrouped.entries.map { (family, items) ->
            FontFamilyGroup(
                familyName = family,
                category = FontCategory.TALL,
                variants = items.toVariants(dedupeByLabel = true)
            )
        }.sortedBy { it.familyName.lowercase() }
        groups.addAll(tallGroups)

        return groups
    }

    private fun List<Pair<String, String>>.toVariants(dedupeByLabel: Boolean = false): List<FontVariant> {
        val sorted = if (dedupeByLabel) {
            // Prefer .otf over .ttf when both exist for the same variant label
            sortedBy { if (it.second.endsWith(".otf", ignoreCase = true)) 0 else 1 }
                .distinctBy { it.first.lowercase() }
        } else {
            this
        }
        return sorted.map { (variantLabel, assetPath) ->
            FontVariant(id = assetPath, label = variantLabel, assetPath = assetPath)
        }.distinctBy { it.id }
    }

    private fun resolveDisplayCategory(familyName: String): FontCategory {
        val lower = familyName.lowercase()
        return when {
            lower.startsWith("anime") -> FontCategory.ANIME
            lower.startsWith("cyber") ||
                lower.startsWith("dot matrix") ||
                lower.startsWith("pixel") ||
                lower.contains("player one") ||
                lower.contains("hexaplex") ||
                lower.contains("shuttle") -> FontCategory.CYBER_PIXEL
            lower.startsWith("grunge") ||
                lower.contains("assassin") ||
                lower.contains("toughwall") ||
                lower.contains("wanderer") -> FontCategory.GRUNGE
            lower.startsWith("playful") ||
                lower.contains("goovy") ||
                lower.contains("magicalneverland") ||
                lower.contains("sparkygarden") ||
                lower.contains("staychill") ||
                lower.contains("wortel") ||
                lower.contains("souldaisy") ||
                lower.contains("goldenavocado") ||
                lower.contains("nickelodeon") -> FontCategory.PLAYFUL
            lower.startsWith("studio") ||
                lower.startsWith("rift") ||
                lower.startsWith("luxe") ||
                lower.startsWith("aether") ||
                lower.startsWith("outline") ||
                lower.startsWith("block") ||
                lower.startsWith("athletic") ||
                lower in setOf(
                    "gendy", "graceful", "kreativ", "hanora regular",
                    "harbor nebula", "vantgard",
                    "glance", "boone", "canis major", "six fence", "quick zip"
                ) -> FontCategory.MODERN
            else -> FontCategory.DISPLAY
        }
    }

    private fun collectFontAssets(context: Context, dir: String): List<String> {
        val result = mutableListOf<String>()
        val entries = try {
            context.assets.list(dir) ?: emptyArray()
        } catch (_: Exception) {
            emptyArray()
        }
        for (entry in entries) {
            val fullPath = "$dir/$entry"
            val lower = entry.lowercase()
            if (lower.endsWith(".otf") || lower.endsWith(".ttf")) {
                result.add(fullPath)
            } else if (!entry.contains('.')) {
                result.addAll(collectFontAssets(context, fullPath))
            }
        }
        return result
    }

    private fun classifyFontFile(fileName: String): Pair<String, String> {
        val base = fileName.substringBeforeLast('.')

        // Known multi-variant families
        return when {
            base.startsWith("SFProDisplay-", ignoreCase = true) ->
                "SF Pro" to base.substringAfter('-').ifBlank { "Regular" }
            base.startsWith("SFPro-Semibold-", ignoreCase = true) ->
                "SF Pro" to base.substringAfterLast('-')
            base.equals("SFPro-Semibold", ignoreCase = true) ->
                "SF Pro" to "Semibold"
            base.startsWith("SFMono-", ignoreCase = true) ->
                "SF Mono" to base.substringAfter('-')
            base.startsWith("NewYork-", ignoreCase = true) ->
                "New York" to base.substringAfter('-')
            base.startsWith("SamsungSans-", ignoreCase = true) ->
                "Samsung Sans" to base.substringAfter('-')
            base.startsWith("NeueRemanGt-", ignoreCase = true) ->
                "Neue Reman Gt" to formatCamelVariant(base.substringAfter('-'))
            base.startsWith("Drover", ignoreCase = true) -> {
                val withoutRandom = stripRandomSuffix(base)
                val suffix = withoutRandom.removePrefix("Drover").trim('-', ' ')
                "Drover" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Philosopher", ignoreCase = true) -> {
                val suffix = base.removePrefix("Philosopher").trim('-', ' ')
                "Philosopher" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Classic")
            }
            base.startsWith("Besonda ", ignoreCase = true) ->
                "Besonda" to base.substringAfter(' ')
            base.startsWith("Bohme", ignoreCase = true) -> {
                val suffix = base.removePrefix("Bohme").trim('-', ' ')
                "Bohme" to (suffix.ifBlank { "Regular" })
            }
            base.startsWith("Delphine", ignoreCase = true) ->
                "Delphine" to base.substringAfterLast('-').trim().ifBlank { "Regular" }
            base.startsWith("ForTheWorld", ignoreCase = true) -> {
                val withoutRandom = stripRandomSuffix(base)
                val suffix = withoutRandom.removePrefix("ForTheWorld").trim('-', ' ')
                "For The World" to (suffix.ifBlank { "Regular" })
            }
            base.startsWith("friz-quadrata-", ignoreCase = true) -> {
                val variant = if (base.contains("bold-italic", ignoreCase = true)) "Bold Italic" else "Regular"
                "Friz Quadrata" to variant
            }
            base.startsWith("ZtChintzy", ignoreCase = true) -> {
                val withoutRandom = stripRandomSuffix(base)
                val suffix = withoutRandom.removePrefix("ZtChintzy").trim('-', ' ')
                "Zt Chintzy" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Heavy")
            }
            // Tall font multi-variant families
            base.startsWith("AlienLeagueIi", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("AlienLeagueIi").trim('-', ' ')
                "Alien League II" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("AlienLeague", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("AlienLeague").trim('-', ' ')
                "Alien League" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Bignoodletitling", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Bignoodletitling").trim('-', ' ')
                "Big Noodle Titling" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Brande", ignoreCase = true) && !base.startsWith("Brandel", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Brande").trim('-', ' ')
                "Brande" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Caledo", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Caledo").trim('-', ' ')
                "Caledo" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("CondeSans", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("CondeSans").trim('-', ' ')
                "Conde Sans" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Delirium", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Delirium").trim('-', ' ')
                "Delirium" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("GwGearly", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base)
                    .removePrefix("GwGearly")
                    .removeSuffix("Trial")
                    .trim('-', ' ')
                "Gw Gearly" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Happygraduation", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Happygraduation").trim('-', ' ')
                "Happy Graduation" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Ignotum", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Ignotum").trim('-', ' ')
                "Ignotum" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Northway", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Northway").trim('-', ' ')
                "Northway" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Scantype", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base)
                    .removePrefix("Scantype")
                    .removeSuffix("PersonalUse")
                    .trim('-', ' ')
                "Scantype" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Skyrange", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Skyrange").trim('-', ' ')
                "Skyrange" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Twinster", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Twinster").trim('-', ' ')
                "Twinster" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Zurich", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Zurich").trim('-', ' ')
                "Zurich" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            else -> {
                val cleaned = cleanDisplayName(base)
                cleaned to "Regular"
            }
        }
    }

    private fun stripRandomSuffix(name: String): String {
        // Many font files from marketplaces have a 5-char random hash suffix like "-j9Z5y" or "-6Rejg"
        val dashIdx = name.lastIndexOf('-')
        if (dashIdx > 0) {
            val tail = name.substring(dashIdx + 1)
            val isHash = tail.length in 4..6 && tail.any { it.isDigit() } && tail.any { it.isLetter() }
            if (isHash) {
                return name.substring(0, dashIdx)
            }
        }
        return name
    }

    private fun formatCamelVariant(raw: String): String {
        return raw
            .replace(Regex("([a-z])([A-Z])"), "$1 $2")
            .replace(Regex("([0-9])([A-Z])"), "$1 $2")
            .replace('_', ' ')
            .replace('-', ' ')
            .trim()
    }

    private fun cleanDisplayName(raw: String): String {
        val noHash = stripRandomSuffix(raw)
        return formatCamelVariant(noHash)
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun getTypeface(context: Context, fontName: String): Typeface {
        val resolvedName = legacyOpenFallbackMap[fontName] ?: fontName
        typefaceCache.get(resolvedName)?.let { return it }
        val tf = try {
            val assetPath = if (resolvedName.startsWith("fonts/")) resolvedName else null
            if (assetPath != null) {
                Typeface.createFromAsset(context.applicationContext.assets, assetPath)
            } else {
                when (resolvedName) {
                    "Playfair Display", "Instrument Serif", "DM Serif Display", "Cormorant Garamond" ->
                        Typeface.create(Typeface.SERIF, Typeface.BOLD)
                    "JetBrains Mono", "Space Mono", "IBM Plex Mono" ->
                        Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    "Inter", "Bebas Neue", "Oswald", "Anton", "Barlow Condensed", "Big Shoulders Display" ->
                        Typeface.create("sans-serif-condensed", Typeface.BOLD)
                    "Lilita One", "Syne" ->
                        Typeface.create("sans-serif-black", Typeface.BOLD)
                    "Rubik", "Plus Jakarta Sans", "DM Sans", "Poppins", "Manrope", "Space Grotesk", "Montserrat" ->
                        Typeface.create("sans-serif-medium", Typeface.BOLD)
                    else -> Typeface.create("sans-serif", Typeface.BOLD)
                }
            }
        } catch (_: Exception) {
            Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        typefaceCache.put(resolvedName, tf)
        return tf
    }

    private val glyphSupportCache = ConcurrentHashMap<String, Boolean>()

    fun hasGlyph(context: Context, fontName: String, ch: Char): Boolean {
        val resolvedName = legacyOpenFallbackMap[fontName] ?: fontName
        val key = "$resolvedName|$ch"
        glyphSupportCache[key]?.let { return it }
        val supported = try {
            val paint = Paint().apply {
                typeface = getTypeface(context, resolvedName)
            }
            paint.hasGlyph(ch.toString())
        } catch (_: Exception) {
            false
        }
        glyphSupportCache[key] = supported
        return supported
    }

    private fun hasClockDigits(context: Context, assetPath: String): Boolean {
        return try {
            val tf = Typeface.createFromAsset(context.applicationContext.assets, assetPath)
            val paint = Paint().apply { typeface = tf }
            ('0'..'9').all { digit -> paint.hasGlyph(digit.toString()) }
        } catch (_: Exception) {
            false
        }
    }

    fun getComposeFontFamily(context: Context, fontName: String): FontFamily {
        val resolvedName = legacyOpenFallbackMap[fontName] ?: fontName
        composeFontCache.get(resolvedName)?.let { return it }
        val family = try {
            if (resolvedName.startsWith("fonts/")) {
                FontFamily(getTypeface(context, resolvedName))
            } else if (resolvedName == "Roboto") {
                FontFamily.Default
            } else {
                val googleFont = GoogleFont(resolvedName)
                FontFamily(
                    Font(googleFont = googleFont, fontProvider = googleFontProvider, weight = FontWeight.Bold),
                    Font(googleFont = googleFont, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
                    Font(googleFont = googleFont, fontProvider = googleFontProvider, weight = FontWeight.Normal)
                )
            }
        } catch (_: Exception) {
            FontFamily(getTypeface(context, resolvedName))
        }
        composeFontCache.put(resolvedName, family)
        return family
    }
}

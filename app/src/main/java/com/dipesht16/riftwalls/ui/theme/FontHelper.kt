package com.dipesht16.riftwalls.ui.theme

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.util.LruCache
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.dipesht16.riftwalls.R

enum class FontCategory(val label: String) {
    ALL("All"),
    FAVORITES("Favorites"),
    CUSTOM("Custom"),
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

    const val CUSTOM_FONT_PREFIX = "custom_font:"
    private const val CUSTOM_FONTS_DIR = "custom_fonts"
    private const val MAX_CUSTOM_FONT_BYTES = 20L * 1024L * 1024L

    var customFontsVersion by mutableIntStateOf(0)
        private set

    fun isCustomFontId(fontId: String): Boolean = fontId.startsWith(CUSTOM_FONT_PREFIX)

    private fun getCustomFontsDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, CUSTOM_FONTS_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getCustomFontFile(context: Context, fontId: String): File? {
        if (!isCustomFontId(fontId)) return null
        val fileName = fontId.removePrefix(CUSTOM_FONT_PREFIX)
        if (fileName.isBlank() || fileName.contains('/') || fileName.contains('\\') || fileName.contains("..")) {
            return null
        }
        return File(getCustomFontsDir(context), fileName)
    }

    private fun bumpCustomFontsVersion() {
        cachedCatalog = null
        if (Looper.myLooper() == Looper.getMainLooper()) {
            customFontsVersion++
        } else {
            Handler(Looper.getMainLooper()).post { customFontsVersion++ }
        }
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        } catch (_: Exception) {
        }
        return uri.lastPathSegment?.substringAfterLast('/')
    }

    private fun detectFontExtension(file: File): String? {
        if (!file.exists() || file.length() < 12L) return null
        return try {
            val header = ByteArray(4)
            file.inputStream().use { input ->
                if (input.read(header) != 4) return null
            }
            val b0 = header[0].toInt() and 0xFF
            val b1 = header[1].toInt() and 0xFF
            val b2 = header[2].toInt() and 0xFF
            val b3 = header[3].toInt() and 0xFF
            val isTrueType = (b0 == 0x00 && b1 == 0x01 && b2 == 0x00 && b3 == 0x00)
            val tag = String(header, Charsets.US_ASCII)
            when {
                isTrueType || tag == "true" || tag == "typ1" -> "ttf"
                tag == "OTTO" -> "otf"
                tag == "ttcf" -> "ttc"
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun importCustomFont(context: Context, uri: Uri): Result<FontVariant> {
        val appCtx = context.applicationContext
        val rawName = resolveDisplayName(appCtx, uri) ?: "CustomFont.ttf"
        val rawExt = if (rawName.contains('.')) rawName.substringAfterLast('.').lowercase() else ""
        if (rawExt.isNotEmpty() && rawExt !in setOf("ttf", "otf", "ttc")) {
            return Result.failure(IllegalArgumentException("Please select a .ttf or .otf font file"))
        }

        val dir = getCustomFontsDir(appCtx)
        val tempFile = File(dir, ".tmp_${System.currentTimeMillis()}")
        try {
            val input = appCtx.contentResolver.openInputStream(uri)
                ?: return Result.failure(IllegalStateException("Could not open selected file"))
            var totalBytes = 0L
            input.use { src ->
                FileOutputStream(tempFile).use { dst ->
                    val buf = ByteArray(8192)
                    while (true) {
                        val read = src.read(buf)
                        if (read <= 0) break
                        totalBytes += read
                        if (totalBytes > MAX_CUSTOM_FONT_BYTES) {
                            throw IllegalArgumentException("Font file is too large (max 20 MB)")
                        }
                        dst.write(buf, 0, read)
                    }
                }
            }

            val detectedExt = detectFontExtension(tempFile)
            if (detectedExt == null) {
                tempFile.delete()
                return Result.failure(IllegalArgumentException("Not a valid .ttf or .otf font file"))
            }
            val finalExt = if (rawExt in setOf("ttf", "otf", "ttc")) rawExt else detectedExt

            val rawBase = (if (rawName.contains('.')) rawName.substringBeforeLast('.') else rawName)
                .replace(Regex("[^A-Za-z0-9._ -]"), "_")
                .trim()
                .take(40)
                .ifBlank { "CustomFont" }

            var destFile = File(dir, "$rawBase.$finalExt")
            var suffix = 2
            while (destFile.exists()) {
                destFile = File(dir, "${rawBase}_$suffix.$finalExt")
                suffix++
            }

            if (!tempFile.renameTo(destFile)) {
                tempFile.copyTo(destFile, overwrite = true)
                tempFile.delete()
            }

            val loadedTypeface = try {
                Typeface.createFromFile(destFile)
            } catch (_: Exception) {
                null
            }
            if (loadedTypeface == null) {
                destFile.delete()
                return Result.failure(IllegalArgumentException("Could not load this font file"))
            }

            val fontId = "$CUSTOM_FONT_PREFIX${destFile.name}"
            typefaceCache.put(fontId, loadedTypeface)
            composeFontCache.remove(fontId)
            bumpCustomFontsVersion()
            return Result.success(FontVariant(id = fontId, label = "Custom", assetPath = null))
        } catch (e: Exception) {
            tempFile.delete()
            return Result.failure(e)
        }
    }

    fun deleteCustomFont(context: Context, fontId: String): Boolean {
        val appCtx = context.applicationContext
        val file = getCustomFontFile(appCtx, fontId) ?: return false
        val deleted = if (file.exists()) file.delete() else true
        typefaceCache.remove(fontId)
        composeFontCache.remove(fontId)
        glyphSupportCache.keys.removeAll { it.startsWith("$fontId|") }
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val favs = (prefs.getStringSet(KEY_FAVORITE_FONTS, emptySet()) ?: emptySet()).toMutableSet()
        if (favs.remove(fontId)) {
            prefs.edit().putStringSet(KEY_FAVORITE_FONTS, favs).apply()
        }
        bumpCustomFontsVersion()
        return deleted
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

        // 0. User-imported custom fonts first (newest first)
        val usedCustomNames = mutableSetOf<String>()
        val customFiles = (getCustomFontsDir(context).listFiles() ?: emptyArray())
            .filter { f ->
                f.isFile && !f.name.startsWith(".") &&
                    f.extension.lowercase() in setOf("ttf", "otf", "ttc")
            }
            .sortedByDescending { it.lastModified() }
        for (file in customFiles) {
            val baseName = cleanDisplayName(file.nameWithoutExtension).ifBlank { file.nameWithoutExtension }
            var displayName = baseName
            var count = 2
            while (displayName.lowercase() in usedCustomNames) {
                displayName = "$baseName ($count)"
                count++
            }
            usedCustomNames.add(displayName.lowercase())
            groups.add(
                FontFamilyGroup(
                    familyName = displayName,
                    category = FontCategory.CUSTOM,
                    variants = listOf(
                        FontVariant(
                            id = "$CUSTOM_FONT_PREFIX${file.name}",
                            label = "Custom",
                            assetPath = null
                        )
                    )
                )
            )
        }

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
            val customFile = if (isCustomFontId(resolvedName)) getCustomFontFile(context, resolvedName) else null
            val assetPath = if (resolvedName.startsWith("fonts/")) resolvedName else null
            if (customFile != null && customFile.exists()) {
                Typeface.createFromFile(customFile)
            } else if (assetPath != null) {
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
            if (isCustomFontId(resolvedName) || resolvedName.startsWith("fonts/")) {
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

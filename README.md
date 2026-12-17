<div align="center">

<br/>

<img src="Logo.png" alt="Rift app icon" width="180" />

# Rift

### iOS-style depth effect live wallpapers for Android. AI subject cutout puts the clock behind your photo. Built with Kotlin, Jetpack Compose and ML Kit.

<br/>

[![Latest release](https://img.shields.io/github/v/release/dipesht16/Rift?style=for-the-badge&labelColor=0d1117)](https://github.com/dipesht16/Rift/releases)
[![License](https://img.shields.io/github/license/dipesht16/Rift?style=for-the-badge&labelColor=0d1117)](https://github.com/dipesht16/Rift/blob/main/LICENSE)
[![Downloads](https://img.shields.io/github/downloads/dipesht16/Rift/total?style=for-the-badge&labelColor=0d1117)](https://github.com/dipesht16/Rift/releases)
[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white&labelColor=0d1117)](#download)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white&labelColor=0d1117)](#tech-stack)

<br/>

[**Download**](#download) · [**Features**](#features) · [**Discussions**](https://github.com/dipesht16/Rift/discussions) · [**Tech Stack**](#tech-stack) · [**Build**](#build) · [**License**](#license)

</div>

---

<div align="center">

<!-- Visual Showcase: Add your 3 screenshots to docs/screenshots/ and uncomment this table
<table>
  <tr>
    <td align="center" width="33%"><img src="docs/screenshots/liquid-glass-clock.png" alt="Liquid Glass Clock" width="240" /><br/><sub><b>Liquid Glass Clock</b></sub></td>
    <td align="center" width="33%"><img src="docs/screenshots/studio-editor.png" alt="Studio Depth Editor" width="240" /><br/><sub><b>Studio Depth Editor</b></sub></td>
    <td align="center" width="33%"><img src="docs/screenshots/live-preview.png" alt="Live Preview" width="240" /><br/><sub><b>Live Preview</b></sub></td>
  </tr>
</table>
-->

<h1><a id="features"></a>Features</h1>

<table>
  <tr>
    <td width="50%" valign="top">

#### Depth & Live Wallpaper Engine
- **AI Subject Segmentation** — automatically isolates foreground subjects using Google ML Kit (`play-services-mlkit-subject-segmentation`) so the clock sits cleanly behind the subject.
- **Native `WallpaperService`** — layered Background → Clock → Foreground Cutout → Date HUD rendering in `DepthWallpaperService`, synced to minute boundaries and midnight rollovers.
- **Manual Mask Editor** — refine cutouts with Brush & Eraser tools, Undo/Redo/Reset, and full-resolution PNG export.
- **Zero-Idle-Drain Rendering** — pauses rendering when the screen is off and redraws immediately on wake.

#### Explore & Catalog
- **Explore, Collection & Favorites** — browse curated depth wallpapers grouped by category, save favorites, and preview them in a Liquid Glass bottom sheet before applying directly to your Lock/Home screen.
- **Offline Preview Caching** — caches remote wallpaper assets locally with shimmering Liquid Glass skeleton loading.

    </td>
    <td width="50%" valign="top">

#### Studio Editor & Typography
- **6 Customization Tabs** — Basics, Typography, Effects, Transform, Date, and Date Style with real-time `WallpaperPreview`.
- **Open-Source Typography** — 24 Google Fonts (`Inter`, `Plus Jakarta Sans`, `Playfair Display`, `JetBrains Mono`, `Bebas Neue`, `Oswald`, etc.) plus bundled display & tall fonts.
- **Liquid Glass & AGSL Shaders** — Android 13+ AGSL optical glass clock refraction, shadow, stroke, edge glow, atmospheric depth, rotation, stretch, and 2D skews.
- **Date HUD** — customizable date format, size, position, color, All Caps, Bold, and Liquid Glass toggle.

#### Experience & Updates
- **Liquid Glass UI** — frosted floating navigation bar with hold-glide gesture, scroll-to-top collapse, and 5 customizable app themes.
- **In-App Self-Updater** — checks `version.json`, selects the best ABI APK (`arm64-v8a`, `armeabi-v7a`, `x86_64`, or `universal`), verifies SHA-256 checksums, and updates in-place without losing user data.

    </td>
  </tr>
</table>

</div>

---

<div align="center">

<h1><a id="download"></a>Download</h1>

<a href="https://github.com/dipesht16/Rift/releases" target="_blank" rel="noopener noreferrer"><img src="https://cdn.jsdelivr.net/gh/JMcrafter26/badges@main/src/assets/supported/android/cozy.svg" alt="Download for Android" height="55"/></a>
&nbsp;
<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/dipesht16/Rift" target="_blank" rel="noopener noreferrer"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="55"/></a>

Grab the latest signed APK for your device architecture (`arm64-v8a`, `armeabi-v7a`, `x86_64`, or `universal`) from the [Releases](https://github.com/dipesht16/Rift/releases) page, or add Rift to **Obtainium** for automatic GitHub release tracking. Sideloading requires enabling **"Install unknown apps"** for your browser or installer.

</div>

---

## <a id="tech-stack"></a>Tech Stack

- **Language & UI**: Kotlin, Jetpack Compose (Material 3, Navigation Compose)
- **Graphics & Motion**: Android 13+ AGSL Liquid Glass Shaders, Lottie Compose (`6.6.6`)
- **ML & Imaging**: Google ML Kit Subject Segmentation (`16.0.0-beta1`), Coil (`2.7.0`)
- **Serialization & Build**: Kotlinx Serialization JSON, Gradle (`minSdk = 26`, `targetSdk = 35`)

---

## <a id="build"></a>Build from Source

```bash
git clone https://github.com/dipesht16/Rift.git
cd Rift
./gradlew :app:assembleDebug
```

---

<div align="center">

<h1><a id="license"></a>License</h1>

This project is licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see the [LICENSE](LICENSE) file for details.

**Google Play Services / ML Kit Linking Exception:** As an additional permission under Section 7 of the GNU GPL version 3, you are granted permission to link and distribute this Program with Google Play Services / Google ML Kit (`com.google.android.gms:play-services-mlkit-subject-segmentation`), provided that all other components of the Program remain licensed under the GNU GPL v3.0.

</div>

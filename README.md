<div align="center">

<br/>

<img src="Logo.png" alt="Rift Walls app icon" width="180" />

# Rift Walls

### Build your own iOS-style depth wallpapers directly on Android — or explore ready-made designs.
**On-device AI cutout · Liquid Glass clock · Custom Stickers · Live Gradients · Ultra-low battery usage**

<br/>

[![Latest release](https://img.shields.io/github/v/release/dipesht16/Rift?style=for-the-badge&labelColor=0d1117)](https://github.com/dipesht16/Rift/releases)
[![Downloads](https://img.shields.io/github/downloads/dipesht16/Rift/total?style=for-the-badge&labelColor=0d1117)](https://github.com/dipesht16/Rift/releases)
[![Stars](https://img.shields.io/github/stars/dipesht16/Rift?style=for-the-badge&labelColor=0d1117)](https://github.com/dipesht16/Rift/stargazers)
[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white&labelColor=0d1117)](#download)
[![License](https://img.shields.io/github/license/dipesht16/Rift?style=for-the-badge&labelColor=0d1117)](https://github.com/dipesht16/Rift/blob/main/LICENSE)

<br/>

[**Download**](#download) · [**Why Rift Walls**](#why-rift) · [**Features**](#features) · [**Battery Usage**](#battery) · [**Report an Issue**](#issues) · [**Discussions**](https://github.com/dipesht16/Rift/discussions) · [**Build**](#build)

</div>

---

## <a id="why-rift"></a>Build Your Own Depth Wallpapers — No Editing Apps Needed

Most wallpaper apps only let you download static images. **Rift Walls is a complete on-device depth wallpaper builder**: pick *any* photo from your gallery, automatically separate the subject, refine the mask with a loupe brush or Circle to Add/Remove, layer a **3D Liquid Glass** or **gradient** clock behind (or split across) the subject, add custom stickers, and apply directly to your **Lock Screen, Home Screen, or both**.

Don't feel like building from scratch? Open the **Explore** tab to browse curated, ready-to-apply depth wallpapers grouped by category.

<div align="center">
  <img src="docs/screenshots/banner.png" alt="Rift Walls Showcase Banner" width="100%" />
</div>

<br/>

<div align="center">
<table>
  <tr>
    <td align="center" width="33%"><img src="docs/screenshots/01-liquid-glass-depth.png" alt="3D Liquid Glass Depth Clocks" width="240" /><br/><sub><b>3D Liquid Glass Clocks</b></sub></td>
    <td align="center" width="33%"><img src="docs/screenshots/02-studio-builder.png" alt="On-Device Depth Studio" width="240" /><br/><sub><b>Build From Any Photo</b></sub></td>
    <td align="center" width="33%"><img src="docs/screenshots/03-live-motion.png" alt="Battery-Safe Live Motion" width="240" /><br/><sub><b>Motion With Zero Drain</b></sub></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/screenshots/04-custom-stickers.png" alt="Custom Depth Stickers" width="240" /><br/><sub><b>Custom Depth Stickers</b></sub></td>
    <td align="center" width="33%"><img src="docs/screenshots/05-explore-catalog.png" alt="Explore Catalog" width="240" /><br/><sub><b>Explore Curated Drops</b></sub></td>
    <td align="center" width="33%"><img src="docs/screenshots/06-one-tap-apply.png" alt="One-Tap Apply" width="240" /><br/><sub><b>Preview Live & Apply Fast</b></sub></td>
  </tr>
</table>
</div>

---

<div align="center">

<h1><a id="features"></a>Features</h1>

<table>
  <tr>
    <td width="50%" valign="top">

#### On-Device Depth Studio (7 Tabs)
- **AI Subject Cutout** — automatic foreground separation using Google ML Kit, placing the clock cleanly behind your subject.
- **Mask Refinement Tools** — **Circle to Add / Remove**, Brush & Eraser with a **real-time Magnifier Loupe**, Undo/Redo/Reset, and zoom/pan.
- **Depth Modes** — `Standard` (behind subject), `Hours Forward`, and `Minutes Forward` for layered clock compositions.
- **Photo Framing** — pinch with two fingers on the Studio preview (or use sliders) to zoom and pan both background and subject cutout 1:1.

#### Clock, Gradients & Custom Text
- **AGSL Liquid Glass Clock** — real-time optical refraction, adaptive edge stroke, atmospheric depth, shadows, glow, and optional diagonal **Glass Shimmer**.
- **Standalone Gradient Controls** — dual-color linear gradients for both clock and date with live angle slider, quick directions, swap, curated presets, and optional **Animated Breathing Gradient**.
- **Stacked & Custom Formats** — `HH:MM`, `HHMM`, `HH.MM`, `HH MM`, and stacked `HH/MM` with letter & line spacing, rotation, stretch, and 2D skews.
- **Custom Text Slot** — add a quote, name, or live `{BATTERY}` token styled with the same font, gradient, and Liquid Glass renderer.

    </td>
    <td width="50%" valign="top">

#### Custom Stickers (Local & Private)
- **Import PNG / WebP** or **Cutout from Any Photo** using on-device AI — no sticker store or downloads required.
- **My Stickers Device Library** — every sticker you import or create is cached locally on your device so you can reuse it across wallpapers anytime.
- **Depth-Aware Layering** — place up to 5 stickers **Behind Subject** or **In Front**, with Size, Position, Rotation, and Opacity controls.

#### Explore Catalog & Projects
- **Explore, Collection & Favorites** — browse curated depth wallpapers by category, favorite your picks, and apply in seconds.
- **Separate Apply Targets** — apply your depth wallpaper to **Home Screen**, **Lock Screen**, or **Both**.
- **1:1 Preview Parity** — Studio Preview, Project Cards, Full Preview, and Live Wallpaper all share the exact same renderer.

#### Modern Liquid Glass Experience
- **Frosted Floating UI** — optical glass navigation bar, smooth scroll collapse, custom color picker sheet, and dark-first theming.
- **Curated Font Library** — categorized display, tall, minimal, and playful fonts with live previews.
- **Update Notifications** — checks GitHub releases for new versions with direct browser download links.

    </td>
  </tr>
</table>

</div>

---

## <a id="battery"></a>Battery-Friendly by Design

Rift Walls is **not** a video wallpaper and runs **no background GPS, analytics, or network polling**.

- **Default (Static) Mode:** Only redraws the clock **once per minute** (ultra-low battery usage) and pauses completely when your screen is off or you're inside another app.
- **Optional Motion Mode:** When **Animated Gradient** or **Glass Shimmer** is enabled, it caches the frosted glass background, caps redraws to **~12 fps**, pauses when the current screen doesn't match your Home/Lock target, and **automatically pauses in Android Battery Saver**.
- **Live Battery Impact Badge:** Studio shows your current wallpaper's estimated battery impact right inside **Effects → Live Motion**.

---

<div align="center">

<h1><a id="download"></a>Download</h1>

<a href="https://github.com/dipesht16/Rift/releases" target="_blank" rel="noopener noreferrer"><img src="https://cdn.jsdelivr.net/gh/JMcrafter26/badges@main/src/assets/supported/android/cozy.svg" alt="Download for Android" height="55"/></a>
&nbsp;
<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/dipesht16/Rift" target="_blank" rel="noopener noreferrer"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="55"/></a>

Grab the latest signed APK for your device (`arm64-v8a`, `armeabi-v7a`, `x86_64`, or `universal`) from the [Releases](https://github.com/dipesht16/Rift/releases) page, or track updates automatically with **Obtainium**.

> **Enjoying Rift Walls?** Consider giving the repo a ⭐ **Star** or sharing your lock screen setup in [**GitHub Discussions**](https://github.com/dipesht16/Rift/discussions)!

</div>

---

## <a id="issues"></a>Report an Issue or Request a Feature

Found a bug, crash, or device-specific glitch? Please open an issue so it can be fixed quickly:

- [**Open a Bug Report**](https://github.com/dipesht16/Rift/issues/new) *(include your device model, Android version, app version, and a screenshot or short screen recording if possible)*
- [**Request a Feature or Share Your Setup**](https://github.com/dipesht16/Rift/discussions)

---

## <a id="tech-stack"></a>Tech Stack

- **Language & UI**: Kotlin, Jetpack Compose (Material 3, Navigation Compose)
- **Graphics & Motion**: Android 13+ AGSL RuntimeShader (Liquid Glass & Shimmer), Lottie Compose
- **ML & Imaging**: Google ML Kit Subject Segmentation (on-device), Coil
- **Serialization & Build**: Kotlinx Serialization JSON, Gradle (`minSdk = 26`, `targetSdk = 35`)

---

## <a id="build"></a>Build from Source

```bash
git clone https://github.com/dipesht16/Rift.git
cd Rift
./gradlew :app:assembleDebug
```

---

## <a id="contributing"></a>Contributing

Contributions are welcome! All Pull Requests require review and approval from the repository admin (`@dipesht16`) before merging into `main`. Please read the [Contributing Guidelines](CONTRIBUTING.md) before opening a PR.

---

<div align="center">

<h1><a id="license"></a>License</h1>

This project is licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see the [LICENSE](LICENSE) file for details.

**Google Play Services / ML Kit Linking Exception:** As an additional permission under Section 7 of the GNU GPL version 3, you are granted permission to link and distribute this Program with Google Play Services / Google ML Kit (`com.google.android.gms:play-services-mlkit-subject-segmentation`), provided that all other components of the Program remain licensed under the GNU GPL v3.0.

</div>

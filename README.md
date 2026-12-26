<div align="center">

<img src="Logo.png" alt="Rift Walls app icon" width="140" />

# Shift Walls

[**Download**](#download) · [**Screenshots**](#screenshots) · [**Features**](#features) · [**Battery & Privacy**](#battery) · [**Tech Stack**](#tech-stack) · [**Build**](#build) · [**Issues**](#issues)

<br/>

**Create custom iOS & OriginOS-style depth wallpapers directly on Android — or explore curated drops.**

*On-device AI cutout · AGSL Liquid Glass · Lock/Home Framing · Wake-Up Motion · Ultra-low battery*

<br/>

[![Latest release](https://img.shields.io/github/v/release/dipesht16/Rift?style=for-the-badge&labelColor=0d1117)](https://github.com/dipesht16/Rift/releases)
[![Downloads](https://img.shields.io/github/downloads/dipesht16/Rift/total?style=for-the-badge&labelColor=0d1117)](https://github.com/dipesht16/Rift/releases)
[![Stars](https://img.shields.io/github/stars/dipesht16/Rift?style=for-the-badge&logo=github&labelColor=0d1117)](https://github.com/dipesht16/Rift/stargazers)
[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white&labelColor=0d1117)](#installation)
[![License](https://img.shields.io/github/license/dipesht16/Rift?style=for-the-badge&labelColor=0d1117)](https://github.com/dipesht16/Rift/blob/main/LICENSE)

<br/>

<a id="download"></a>
<table>
  <tr>
    <td valign="middle"><a href="https://github.com/dipesht16/Rift/releases/latest" target="_blank" rel="noopener noreferrer"><img src="https://cdn.jsdelivr.net/gh/JMcrafter26/badges@main/src/assets/available/github/cozy.svg" alt="Get it on GitHub" height="54"/></a></td>
    <td valign="middle"><a href="https://github.com/dipesht16/Rift/releases/latest" target="_blank" rel="noopener noreferrer"><img src="https://cdn.jsdelivr.net/gh/JMcrafter26/badges@main/src/assets/supported/android/cozy.svg" alt="Available on Android" height="54"/></a></td>
    <td valign="middle"><a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/dipesht16/Rift" target="_blank" rel="noopener noreferrer"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="62"/></a></td>
  </tr>
</table>

<br/>

> **Enjoying Rift Walls?** Give the repo a **Star on GitHub** to support development and help others discover it!

</div>

---

<a id="screenshots"></a>
<div align="center">
<table>
  <tr>
    <td align="center" width="25%"><img src="docs/screenshots/02-studio-builder.png" alt="Depth Studio" width="190" /><br/><sub><b>Depth Studio</b></sub></td>
    <td align="center" width="25%"><img src="docs/screenshots/01-liquid-glass-depth.png" alt="Liquid Glass Clocks" width="190" /><br/><sub><b>Liquid Glass</b></sub></td>
    <td align="center" width="25%"><img src="docs/screenshots/03-live-motion.png" alt="Wake & Parallax Motion" width="190" /><br/><sub><b>Wake & Parallax</b></sub></td>
    <td align="center" width="25%"><img src="docs/screenshots/05-explore-catalog.png" alt="Explore Catalog" width="190" /><br/><sub><b>Explore Drops</b></sub></td>
  </tr>
</table>
</div>

---

## <a id="features"></a>Key Features

### 1. On-Device Depth Studio
- **AI Subject Cutout:** Automatic foreground separation using Google ML Kit — 100% on-device.
- **Precision Mask Tools:** **Circle to Add / Remove**, Brush & Eraser with a real-time **Magnifier Loupe**, Undo/Redo, and reset.
- **Split-Depth Modes:** `Standard` (clock behind subject), `Hours Forward`, and `Minutes Forward` for layered compositions.
- **Pinch-to-Zoom Framing:** Two-finger zoom & pan directly on the Studio preview.

### 2. AGSL Liquid Glass & Clocks
- **3D Liquid Glass:** Real-time optical refraction, adaptive edge strokes, atmospheric depth, glow, and diagonal **Glass Shimmer**.
- **Dual-Color Gradients:** Live angle slider, quick directions, swap, curated presets, and **Animated Breathing Gradient**.
- **Layouts & Custom Text:** `HH:MM`, stacked `HH/MM`, rotation, stretch, 2D skews, plus a custom text slot with live `{BATTERY}` token.
- **Curated Fonts:** Categorized display, tall, minimal, and playful fonts with clean glyph-verified previews.

### 3. Wake-Up & Unlock Motion
- **Clock Wake-Up Animations:** Smooth `Stretch`, `Pop-In`, `Rise`, `Tilt`, and `Breathe` effects when the screen wakes — staying cleanly behind the subject cutout.
- **Wallpaper Wake-Up Animations:** Subtle `Zoom Out`, `Zoom In`, `Drift`, and `Rise` depth settle on wake.
- **Continuous Unlock Transition:** Seamless ColorOS/OriginOS-style layer handoff from Lock Screen to Home Screen with 1:1 preview replay in Studio.

### 4. Lock/Home Framing & Parallax
- **Separate Lock vs. Home Framing:** Set distinct zoom & pan framing for Lock Screen and Home Screen, smoothly interpolating between them on unlock.
- **Multi-Plane Parallax:** Optional **Gyro Tilt** + **Launcher Swipe** depth offsets across Background, Clock, Stickers, and Subject Cutout.
- **Live Parallax Preview:** Real-time 3D gyro preview inside Studio and Fullscreen Preview.

### 5. Tone Shift & Precision Controls
- **Time-of-Day Tone Shift:** Subtle **Daylight** crispness, **Golden Hour** warmth, and **Night** OLED dimming by hour, with live `Auto / Day / Golden / Night` preview pills.
- **200% Slider Capacity:** Extended horizontal/vertical position, size, and framing ranges so even oversized fonts fit every screen size.
- **Tactile Grooved Sliders:** Fine dial grooves with subtle OriginOS-style detent haptics (`SEGMENT_TICK` / `CLOCK_TICK`).

### 6. Stickers, Explore & System UI
- **Local Custom Stickers:** Import PNG/WebP or cut out subjects from any photo — stored privately on-device and placed **Behind Subject** or **In Front**.
- **Explore Catalog:** Curated depth wallpapers by category with instant updates and one-tap **Lock / Home / Both** apply targets.
- **Liquid Glass UI & Tools:** Floating OriginOS-style nav bar & Language Picker, plus a **Hide Stock Lock Clock** guide tailored to your phone brand.

---

## <a id="installation"></a>Installation

Rift Walls supports **Android 8.0 (API 26) and higher**. Because it is distributed outside Google Play, install via GitHub Releases or Obtainium:

1. **Download the APK** from [**Latest Release**](https://github.com/dipesht16/Rift/releases/latest) (or add the repo in **Obtainium** for automatic update tracking).
2. **Pick the right build for your device:**
   - **`arm64-v8a`** — Recommended for almost all modern Android phones (smallest size).
   - **`armeabi-v7a`** — For older 32-bit Android devices.
   - **`x86_64`** — For Chromebooks and Android emulators.
   - **`universal`** — Works on any device if you're unsure.
3. **Install & Apply:** Open the APK (allow "Install unknown apps" if prompted), create or pick a wallpaper, and tap **Apply**.
   - *Tip:* If your device shows two lock-screen clocks (OEM + Rift), open **Settings → Hide Stock Lock Clock** for brand-specific instructions (`Vivo/iQOO`, `Realme/Oppo/OnePlus`, `Samsung`, `Xiaomi/POCO`, `Pixel`).

---

## <a id="battery"></a>Battery & Privacy

- **100% On-Device:** All photo segmentation, cutout caching, and sticker storage happen locally on your phone — no analytics, no accounts, no tracking.
- **Static by Default:** Only redraws the clock **once per minute** and pauses completely when the screen is off.
- **Smart Motion Guardrails:** Wake-up and unlock animations run in a single `420ms` pass, shimmer/gradient animations cap frame rates, and **Android Battery Saver** automatically pauses motion effects.

---

## <a id="tech-stack"></a>Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language & UI** | Kotlin, Jetpack Compose (Material 3, Navigation Compose) |
| **Glass & Shaders** | Android 13+ AGSL `RuntimeShader`, `Backdrop` Optical Lens |
| **ML & Imaging** | Google ML Kit Subject Segmentation (on-device), Coil |
| **Data & Build** | Kotlinx Serialization JSON, Gradle (`minSdk = 26`, `compileSdk = 37`) |

---

## <a id="build"></a>Build from Source

```bash
git clone https://github.com/dipesht16/Rift.git
cd Rift
./gradlew :app:assembleDebug
```

---

## <a id="issues"></a>Issues & Contributing

- **Bug Report:** [**Open an Issue**](https://github.com/dipesht16/Rift/issues/new) *(include device model, Android version, and app version)*
- **Feature Ideas & Setups:** [**GitHub Discussions**](https://github.com/dipesht16/Rift/discussions)
- **Contributing:** Pull requests are welcome — see [CONTRIBUTING.md](CONTRIBUTING.md).

---

<div align="center">

### License

Licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see [LICENSE](LICENSE).

*Includes the Section 7 Google Play Services / ML Kit Linking Exception for `com.google.android.gms:play-services-mlkit-subject-segmentation`.*

</div>

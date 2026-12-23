# Contributing to Rift Walls

Thank you for your interest in contributing to **Rift Walls**! Community contributions—bug fixes, localization improvements, performance optimizations, and new features—are welcome.

> **Maintainer Review Policy:** Every Pull Request must be reviewed and explicitly approved by the repository administrator (**`@dipesht16`**) before it can be merged into `main`. Direct pushes to `main` are restricted.

---

## How to Contribute

1. **Fork the repository** on GitHub and clone your fork locally:
   ```bash
   git clone https://github.com/<your-username>/Rift.git
   cd Rift
   ```
2. **Create a dedicated branch** from `main` (never commit directly to `main`):
   ```bash
   git checkout -b fix/your-fix-name
   # or
   git checkout -b feat/your-feature-name
   ```
3. **Make your changes** following the guidelines below.
4. **Verify your build** before opening a Pull Request:
   ```bash
   ./gradlew :app:assembleDebug
   ```
5. **Open a Pull Request** against `main` using the PR template, including a clear description and screenshots/screen recordings for any UI changes.

---

## Contribution Guidelines

### UI & Design Consistency
- **Jetpack Compose & Liquid Glass:** Match the existing dark glass aesthetic (`AppColors`, `liquidGlass`, `LiquidGlassAlertDialog`, `LiquidGlassIconButton`) rather than introducing unstyled Material defaults.
- **No RenderNode Cycles:** Never place a `Modifier.liquidGlass(...)` that reads `LocalAppBackdrop.current` inside a `layerBackdrop(backdrop)` container—pass `backdrop = null` or override `LocalAppBackdrop provides null`.
- **Responsive & Low-End Friendly:** Avoid heavy synchronous bitmap decoding on the main thread; test scrolling and previews smoothly.

### Localization
- All user-facing strings must live in `app/src/main/res/values/strings.xml` (avoid hardcoded English strings in composables).
- When adding new strings, please update all supported locales if possible:
  - `values` (English)
  - `values-pt-rBR` (Portuguese - Brazil)
  - `values-es` (Spanish)
  - `values-hi` (Hindi)
  - `values-in` (Indonesian)
  - `values-ru` (Russian)

### Code Quality & Scope
- Keep Pull Requests focused on one fix or feature.
- Do not include personal keystores, GitHub tokens, API secrets, or unrelated build/IDE artifacts.
- Preserve existing license headers and documentation.

---

## Review & Approval Process

- All PRs are automatically assigned to **`@dipesht16`** via `.github/CODEOWNERS`.
- Only PRs that pass build checks and receive **admin approval from `@dipesht16`** will be merged into `main`.
- If changes are requested during review, please push updates to the same branch rather than opening a duplicate PR.

---

## Reporting Bugs or Suggesting Features

If you'd like to report a bug or propose a major feature before writing code, please open an issue on [GitHub Issues](https://github.com/dipesht16/Rift/issues) with your device model, Android version, and steps to reproduce.

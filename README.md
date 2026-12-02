# Expressive Notes

[![Build & Release](https://github.com/yousuf-ar/expressive-notes/actions/workflows/release.yml/badge.svg)](https://github.com/yousuf-ar/expressive-notes/actions/workflows/release.yml)

A note-taking Android application built with **Material 3 Expressive** and
**Dynamic Colors**, using Kotlin and Jetpack Compose.

Expressive Notes applies Google's research-backed Material 3 Expressive
design system end to end: expressive motion physics, the flexible top app
bar, the floating toolbar with a vibrant FAB, the shape-morphing loading
indicator, and the 35-shape Material shape library — all wrapped in a
wallpaper-driven Dynamic Color theme on Android 12+.

## Features

- Create, edit and delete notes (auto-save on exit)
- Pin important notes — they always sort first
- Live search across titles and content
- Six adaptive color tags per note (derived from the theme, so they always
  harmonize with Dynamic Color)
- Pinned-first, most-recently-updated ordering in a two-column staggered grid
- Light and dark themes following the system

## Material 3 Expressive in action

| Expressive element | Implementation |
| --- | --- |
| Expressive theming | `MaterialExpressiveTheme` + `MotionScheme.expressive()` — spring-based motion everywhere |
| Flexible app bar | `MediumFlexibleTopAppBar` with a dynamic subtitle ("N notes") |
| Floating toolbar | `HorizontalFloatingToolbar` + `FloatingToolbarDefaults.VibrantFloatingActionButton` for the primary "New note" action |
| Loading indicator | Shape-morphing `LoadingIndicator` on first load |
| Shape library | `MaterialShapes.Cookie9Sided` empty-state hero (slow rotating); six cookie shapes as color-tag swatches |
| Dynamic Color | `dynamicLight/DarkColorScheme` on Android 12+; static violet + coral expressive palette below |
| Navigation motion | Expressive slide + fade `AnimatedContent` transitions between list and editor |

Read the full study behind these choices in
[docs/MATERIAL_3_EXPRESSIVE_RESEARCH.md](docs/MATERIAL_3_EXPRESSIVE_RESEARCH.md).

## Tech stack

| Layer | Technology |
| --- | --- |
| UI | Jetpack Compose, Material 3 **1.5.0** (BOM 2026.11.01), Material Icons Extended |
| Theming | Material 3 Expressive, MotionScheme, Dynamic Color (API 31+) |
| Architecture | MVVM (`AndroidViewModel` + Kotlin `Flow`/`StateFlow`) |
| Persistence | Room 2.8.5 (KSP) |
| Build | Gradle 9.6.0, AGP 9.5.3 (built-in Kotlin), Kotlin 2.2.21, JDK 17 |
| SDK | `minSdk 26` (Android 8.0), `targetSdk 36` |

## Project structure

```
app/src/main/java/com/expressivenotes/app/
├── MainActivity.kt
├── data/                    # Room: Note entity, DAO, database
└── ui/
    ├── AppRoot.kt           # List ↔ editor navigation with expressive transitions
    ├── NoteColors.kt        # Theme-derived color-tag mapping
    ├── NotesViewModel.kt    # StateFlow-driven note state
    ├── notes/NotesListScreen.kt
    ├── editor/NoteEditorScreen.kt
    └── theme/               # Expressive theme, palettes, typography
```

## Building

```bash
./gradlew assembleDebug     # debug APK
./gradlew assembleRelease   # release APK (signed with the debug key for demo installs)
```

Requirements: JDK 17. The Android SDK is resolved automatically; open in
Android Studio for the full IDE experience.

## Releases

CI builds debug and release APKs on every push to `main`, and publishes an
installable APK to a GitHub Release for every `v*` tag.

- **[Download v1.0](https://github.com/yousuf-ar/expressive-notes/releases/latest)**
  — grab `ExpressiveNotes-v1.0.apk`, open it on an Android 8.0+ device and
  allow installing from that source.

## License

[MIT](LICENSE)

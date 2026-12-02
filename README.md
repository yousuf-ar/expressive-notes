# Expressive Notes

[![Build & Release](https://github.com/yousuf-ar/expressive-notes/actions/workflows/release.yml/badge.svg)](https://github.com/yousuf-ar/expressive-notes/actions/workflows/release.yml)

A full-featured note-taking Android application built with **Material 3
Expressive** and **Dynamic Colors**, using Kotlin and Jetpack Compose.

Expressive Notes applies Google's research-backed Material 3 Expressive design
system end to end — expressive motion physics, the flexible top app bar, the
floating toolbar with a vibrant FAB, the shape-morphing loading indicator and
the 35-shape Material shape library — and wraps a complete notes feature set:
archive, trash, tags, checklists, voice notes, drawings, alarms, search, sort
and multi-select.

## Features

**Notes**
- Text notes and checklists (convert a note between the two at any time)
- Create, edit, pin, auto-save on exit, share, duplicate
- Six adaptive color tags per note (theme-derived cookie shapes, so they
  harmonize with Dynamic Color)

**Organization**
- **Archive** — tuck notes away without deleting them
- **Trash** — soft delete with restore, delete-forever and automatic purge
  after 30 days, plus "empty trash" and undo snackbars
- **Tags** — create colored tags, assign any number per note, filter the list
  by tag from the drawer or the filter chips
- **Search** — live search across titles, body text, checklist items and tags
- **Sort by** — date modified, date created, title, color or manual order
- **Manual sort** — dedicated reorder screen with drag-and-drop handles
  (long-press the handle and drag)
- **Hold to select** — long-press to enter multi-select; bulk pin, archive,
  delete, restore, recolor and tag from the selection top bar

**Rich content**
- **Voice notes** — record AAC audio attached to any note with an inline
  expressive recording panel (pulsing indicator + timer); play back with the
  built-in player
- **Hand-drawn sketches** — full-screen drawing pad with ink colors, three
  stroke widths, undo/clear, saved as PNG and shown on the note card
- **Reminders** — link an alarm to any note (date + time picker, quick
  presets like "Tomorrow 8 AM"), delivered as a notification that opens the
  note, with *Snooze 1 hour* and *Done* actions; alarms are re-armed after
  reboot and fall back gracefully when exact alarms are not permitted

**Platform**
- Material 3 Expressive theming with `MotionScheme.expressive()`
- Dynamic Color (Material You) on Android 12+, static violet + coral palette
  below
- Light and dark themes, Room database, staggered grid/list view toggle

## Material 3 Expressive in action

| Expressive element | Implementation |
| --- | --- |
| Expressive theming | `MaterialExpressiveTheme` + `MotionScheme.expressive()` — spring-based motion everywhere |
| Flexible app bar | `MediumFlexibleTopAppBar` with a dynamic subtitle; compact `TopAppBar` for selection mode |
| Floating toolbar | `HorizontalFloatingToolbar` + `FloatingToolbarDefaults.VibrantFloatingActionButton` — bottom-end create toolbar (note / voice / drawing / checklist) and the editor action toolbar |
| Loading indicator | Shape-morphing `LoadingIndicator` on first load |
| Shape library | `MaterialShapes.Cookie9Sided` empty-state hero (slow rotating); six cookie shapes as color swatches and tag dots |
| Dynamic Color | `dynamicLight/DarkColorScheme` on Android 12+; static violet + coral expressive palette below |
| Navigation motion | Expressive slide + fade `AnimatedContent` transitions between screens |
| Components | Filter chips, assist chips, `ModalBottomSheet` pickers, Material `DatePicker`/`TimePicker` for reminders |

Read the full study behind these choices in
[docs/MATERIAL_3_EXPRESSIVE_RESEARCH.md](docs/MATERIAL_3_EXPRESSIVE_RESEARCH.md).

## Tech stack

| Layer | Technology |
| --- | --- |
| UI | Jetpack Compose, Material 3 **1.5.0** (BOM 2026.11.01), Material Icons Extended |
| Theming | Material 3 Expressive, MotionScheme, Dynamic Color (API 31+) |
| Architecture | MVVM (`AndroidViewModel` + Kotlin `Flow`/`StateFlow`) |
| Persistence | Room 2.8.5 (KSP) with a versioned 1→2 migration |
| Media | `MediaRecorder` (voice), `MediaPlayer` (playback), Compose `Canvas` + PNG rasterization (drawings) |
| Alarms | `AlarmManager` exact/window alarms, boot receiver, notification actions |
| Build | Gradle 9.6.0, AGP 9.5.3 (built-in Kotlin), Kotlin 2.2.21, JDK 17 |
| SDK | `minSdk 26` (Android 8.0), `targetSdk 36` |

## Project structure

```
app/src/main/java/com/expressivenotes/app/
├── MainActivity.kt          # Notification deep-link entry point
├── data/                    # Room: entities, DAO, migration, attachment files
│   ├── Note.kt              #   Note, Tag, ChecklistItem, Attachment + relations
│   ├── NoteDao.kt           #   All queries (notes, items, attachments, tags)
│   ├── NotesDatabase.kt     #   v2 schema + 1→2 migration
│   └── Attachments.kt       #   Audio/PNG file storage
├── reminders/               # AlarmManager scheduler, notification + boot receivers
└── ui/
    ├── AppRoot.kt           # Screen navigation with expressive transitions
    ├── HomeViewModel.kt     # Sections, search, sort, bulk operations
    ├── NoteColors.kt        # Theme-derived color mapping + cookie shapes
    ├── components/          # NoteCard, empty states, color/tag pickers
    ├── home/HomeScreen.kt   # Drawer, search, chips, grid/list, selection, FAB toolbar
    ├── editor/              # Editor screen + view model + reminder sheet
    ├── drawing/DrawingScreen.kt   # Freehand canvas → PNG attachment
    ├── reorder/ReorderScreen.kt   # Drag-to-reorder manual sort
    └── theme/               # Expressive theme, palettes, typography
```

## Build & release

CI builds debug + release APKs on every push to `main` and publishes a GitHub
Release with the release APK whenever a `v*` tag is pushed.

```bash
./gradlew assembleDebug     # debug APK
./gradlew assembleRelease   # release APK (auto-signed demo key)
```

## License

MIT — see [LICENSE](LICENSE).

# Material 3 Expressive — Deep Research

> Research compiled December 2026 for the **Expressive Notes** project.
> Every claim below is sourced from official Google documentation, the
> Material Design blog, Google's own UX research publications, and primary
> Maven artifacts inspected directly (see [Sources](#11-sources)).

---

## 1. Executive summary

**Material 3 Expressive (M3E)** is Google's most significant evolution of the
Material Design system since its 2014 launch. Announced at Google I/O in May
2025, it is *not* a new version of the design system ("this isn't M4") but a
set of new features, updated components and design tactics layered on top of
Material 3, designed to create "emotionally impactful UX". It became the
default visual language of Android 16, launching first on Pixel devices, and
it is now the stable, recommended theming target for Jetpack Compose:
`androidx.compose.material3:material3:1.5.0` (stable, 18 November 2026) ships
the full Expressive component set with production-ready APIs.

The research backing it is unusually deep for a design system update:
**46 studies with more than 18,000 participants**, with eye-tracking evidence
that users spot key UI elements **up to 4× faster** in expressive layouts, and
that expressive designs erase the usual age-related gap in visual search
speed.

For product teams the practical takeaway is: use bigger, bolder, shape-rich
components with physics-based motion to *steer attention to the important
action*, while keeping established interaction patterns intact.

---

## 2. What Material 3 Expressive is — and is not

| Aspect | Fact |
| --- | --- |
| Announced | Google I/O, May 2025; Compose availability announced 13 May 2025 |
| Relationship to M3 | An evolution/expansion of Material 3, not a deprecation and not "M4" |
| Research base | 46 studies, 18,000+ participants — "most researched update since launch" |
| Platform rollout | Android 16 / Pixel first; Wear OS also adopts it |
| Compose stability | Expressive components stabilized through the 1.4 → 1.5 line; **material3 1.5.0 stable on 18 Nov 2026** ("Build production-ready UIs with expressive components, theming, and improved accessibility") |
| Compose-first | May 2026: "Material Android is Compose-first" — new Material Compose features (stable Expressive components) arrive in Compose before View XML |

The stated goal is emotional impact: "people increasingly see their devices
not as tools, but as extensions of themselves. Expressive interfaces foster
connection by evoking a feeling or mood through visual design and interaction."

---

## 3. The research evidence

Google's UX research team (design.google) published the following findings:

1. **Preference across all ages.** Expressive designs are preferred by people
   of all age groups; younger participants were most enthusiastic, rating the
   designs high in "visual appeal" and "intention to use".
2. **Emotional attribute lift.** M3 Expressive designs were rated higher on
   "playful", "energetic", "creative", "friendly", "emotive" and "positive
   vibe".
3. **Desirability effects.** Measured against established desirability
   research (Warren et al., 2019): **+32% subculture perception** (the brand
   feels "in-the-know"), **+34% modernity**, **+30% rebelliousness** (bold,
   innovative).
4. **4× faster visual search.** Eye-tracking glasses with 10 apps in M3 vs.
   M3 Expressive versions: participants spotted key UI elements up to **4
   times faster** in expressive screens; time-to-tap on key actions dropped
   by seconds.
5. **Age gap erased.** Older adults (45+) normally locate UI elements more
   slowly than younger users; with M3E designs the age effect on fixation
   times was "dramatically erased" — older users performed on par with
   younger ones.
6. **Accessibility wins.** Larger buttons, high-contrast containment and
   similar attributes improved usability for users with varying movement and
   visual abilities.
7. **Context still matters.** Expressive design is not a license to break
   paradigms: a playlist design that abandoned the vertical song list looked
   exciting but scored worse on usability; removing text labels from email
   actions decreased usability. Emphasis tactics should reinforce — not
   replace — standard interaction patterns.

The canonical case study: an email compose screen where **Send** was moved
from a small toolbar button to a large, color-emphasized button above the
keyboard. Participants located it **4× faster** in the expressive version.

---

## 4. The expressive styles (design foundations)

### 4.1 Motion — a physics system, not curves

M3 Expressive replaces duration/easing thinking with **spring physics** in
two families:

- **Spatial springs** — for position, size, shape changes; "mirror the
  physics of how objects actually move, making animations clear and
  predictable".
- **Effects springs** — for color/opacity changes; "seamless transitions".

Two named schemes ship out of the box: `MotionScheme.standard()` (minimal
bounce) and `MotionScheme.expressive()` (the Material-recommended, lively
default). Both are applied through the theme, so every built-in component —
FABs, toolbars, loading indicators — animates consistently without
per-component code. Teams can define a custom `MotionScheme` by overriding
`defaultSpatialSpec()`, `fastSpatialSpec()`, `slowSpatialSpec()`,
`defaultEffectsSpec()`, `fastEffectsSpec()`, `slowEffectsSpec()` — each
returning a spring (Google's example "playful" scheme uses
`spring(dampingRatio = 0.6f, stiffness = 700f)` for the default spatial spec).

Components that animate shape (loading indicator, button groups) use the
built-in **shape-morph** animation.

### 4.2 Typography — emphasis as a first-class axis

The type scale gained **emphasized text styles** (via variable fonts and
static equivalents) that automatically adjust variables for readability and
support "bold editorial layouts". Emphasis is the mechanism that "draws
attention to important actions, like 'begin recording', or information, like
unread messages".

### 4.3 Shape — 35 shapes + built-in morphing

The Material shape library was expanded with **35 iconic shapes** (cookies,
bursts, clovers, suns, hearts…) for "decorative detail for elements like
image crops and avatars", with **shape-morph animation** built in — "a
smooth transition from one shape to another", used internally by the loading
indicator and button groups. In Compose the shapes are exposed as
`MaterialShapes` (35 properties: `Circle`, `Square`, `Arch`, `Arrow`, `Boom`,
`Bun`, `Burst`, `ClamShell`, `Clover4Leaf`, `Clover8Leaf`,
`Cookie4Sided`/`6`/`7`/`9`/`12Sided`, `Diamond`, `Fan`, `Flower`, `Gem`,
`Ghostish`, `Heart`, `Oval`, `Pentagon`, `Pill`, `PixelCircle`,
`PixelTriangle`, `Puffy`, `PuffyDiamond`, `SemiCircle`, `Slanted`,
`SoftBoom`, `SoftBurst`, `Sunny`, `Triangle`, `VerySunny`) and convert to a
Compose `Shape` with `.toShape()` (backed by `androidx.graphics:graphics-shapes`
`RoundedPolygon`). Morphing between two polygons is available through
`androidx.graphics.shapes.Morph`.

### 4.4 Color — vibrant schemes and personalization

Expressive expands the tonal range "to sharpen hierarchy and clarify key
actions", with "rich visual styles" that support personalization and
**dynamic colors**. The Dynamic Color system (Android 12+) derives a full
tonal scheme from the user's wallpaper and remaps it to accessible
contrast — it remains the recommended personalization mechanism and
integrates directly with expressive components.

### 4.5 Expressive tactics

From internal Google product work, Google codified a set of **tactics**:
axes along which components and layouts can be made more expressive —
emphasis through **size, color, shape and containment**, used to direct the
viewer's attention to the most important element of a screen. The guidance is
deliberately flexible ("we encourage you to play around with these elements").

---

## 5. The component inventory (14 new or updated)

M3 Expressive launched with **fourteen new or updated components**, each with
"more configuration capabilities, shape options, emphasized text":

| Component | Status | Highlights |
| --- | --- | --- |
| **App bars** | Updated | New *flexible* variants with collapsible/expanded heights and optional subtitles |
| **Button groups** | New | Connected buttons with connected leading/middle/trailing shapes, overflow menus |
| **Common buttons** | Updated | Emphasis variants, larger press targets |
| **Extended FAB** | Updated | More shapes/configurations |
| **FAB menu** | New | Expanding menu anchored on a FAB |
| **FABs** | Updated | New sizes, expressive press morphing |
| **Icon buttons** | Updated | Multiple diameters |
| **Loading indicator** | New | Shape-morphing spinner (standalone or contained), determinate & indeterminate |
| **Navigation bar / rail** | Updated | Shape and emphasis updates |
| **Progress indicators** | Updated | New *wavy* linear & circular variants |
| **Sliders** | Updated | Expressive handles/active track |
| **Split button** | New | Primary action + adjacent disclosure affordance in one component |
| **Toolbars** | New | *Docked* and *floating* toolbars — "more versatility, greater amounts of actions, and more variety in where it's placed"; can be paired with a FAB and use a *vibrant* color style |

---

## 6. Jetpack Compose implementation guide

### 6.1 Toolchain (verified December 2026, proven in CI)

| Artifact | Version | Note |
| --- | --- | --- |
| `androidx.compose:compose-bom` | **2026.11.01** | Latest stable BOM |
| `androidx.compose.material3:material3` | **1.5.0** | Stable Expressive set (18 Nov 2026); KMP artifact (minSdk 24) |
| `androidx.compose.ui:ui` | 1.13.0 | Requires Kotlin 2.2 and **compileSdk 37.1** (enforced via AAR metadata) |
| `androidx.compose.material:material-icons-extended` | 1.7.8 | Mapped by the BOM |
| Kotlin | 2.2.21 | Pinned through `org.jetbrains.kotlin.plugin.compose` |
| AGP | 9.5.3 | **Built-in Kotlin** (no `kotlin-android` plugin); requires Gradle 9.6.0, JDK 17 |
| Gradle | 9.6.0 | Wrapper distribution |
| Room | 2.8.5 | Latest stable; **KSP 2.3.14** (independent of Kotlin version, supports AGP 9 built-in Kotlin) |

### 6.2 Core APIs

```kotlin
// Theming — the expressive replacement for MaterialTheme:
MaterialExpressiveTheme(
    colorScheme = colorScheme,
    motionScheme = MotionScheme.expressive(), // or MotionScheme.standard()
    typography = …,
    content = content,
)
```

Verified signatures in `material3` 1.5.0 (from the published API-level
metadata):

- `MaterialExpressiveTheme(colorScheme, motionScheme, shapes, typography, content)`
- `MotionScheme.Companion.expressive()` / `MotionScheme.Companion.standard()`
  and per-spec overrides (`defaultSpatialSpec<T>()`, `fastEffectsSpec<T>()`, …)
- `LoadingIndicator(modifier, color, polygons)` — indeterminate, shape-morphing;
  `ContainedLoadingIndicator(…)` wraps it in a tonal container; determinate
  overloads take `progress: () -> Float`
- `HorizontalFloatingToolbar(expanded, floatingActionButton, …, content: RowScope.() -> Unit)`
  (plus `VerticalFloatingToolbar`), with `FloatingToolbarDefaults.standardFloatingToolbarColors()`,
  `FloatingToolbarDefaults.vibrantFloatingToolbarColors()`,
  `FloatingToolbarDefaults.StandardFloatingActionButton` / `VibrantFloatingActionButton`,
  and optional `scrollBehavior = FloatingToolbarDefaults.exitAlwaysScrollBehavior(…)`
- `MediumFlexibleTopAppBar(title, modifier, subtitle, navigationIcon, actions,
  titleHorizontalAlignment, collapsedHeight, expandedHeight, windowInsets,
  colors, scrollBehavior)` and `LargeFlexibleTopAppBar(…)`
- `ButtonGroup(overflowIndicator, …)`, `SplitButton(…)` families with
  connected-shape support via `ButtonGroupDefaults.connected*ButtonShapes`
- `MaterialShapes.*` (35 shapes) + `RoundedPolygon.toShape()` /
  `toPath()` extensions, and `Morph` from `androidx.graphics:graphics-shapes`

### 6.3 Dynamic Color

```kotlin
// Dynamic color is available on Android 12+ (API 31):
val dynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
val colors = when {
    dynamicColor && darkTheme -> dynamicDarkColorScheme(LocalContext.current)
    dynamicColor && !darkTheme -> dynamicLightColorScheme(LocalContext.current)
    darkTheme -> DarkColorScheme
    else -> LightColorScheme
}
```

This is the exact pattern recommended by the official docs. Applications
supporting older devices keep a static brand scheme as fallback. Derived
supporting APIs: `dynamicLightColorScheme(context)`,
`dynamicDarkColorScheme(context)`; the wallpaper-derived scheme is generated
from the user's source color with tonal palettes and tone-mapped contrast
roles (Material You personalization).

---

## 7. Applying M3 Expressive in Expressive Notes (v1.0)

| Expressive element | API used | Where in the app |
| --- | --- | --- |
| Expressive theming | `MaterialExpressiveTheme` + `MotionScheme.expressive()` | `ui/theme/Theme.kt` — every component inherits expressive spring motion |
| Flexible app bar | `MediumFlexibleTopAppBar(title, subtitle)` | Notes list header with a dynamic note-count subtitle |
| Floating toolbar | `HorizontalFloatingToolbar` + `FloatingToolbarDefaults.VibrantFloatingActionButton` | Bottom action bar: vibrant FAB (new note) + search toggle |
| Loading indicator | `LoadingIndicator()` | First-load state (shape-morphing spinner) |
| Shape library | `MaterialShapes.Cookie9Sided.toShape()` | Empty-state hero blob with slow infinite rotation |
| Shape library (2) | `MaterialShapes.Square / Cookie6Sided / Cookie12Sided / Flower / Sunny / Clover8Leaf` | Editor color-tag swatches — one cookie shape per tag |
| Emphasis tactics | Color + containment + size | Vibrant FAB for the primary action; colored tonal containers steer attention to note cards |
| Dynamic Color | `dynamicLight/DarkColorScheme` on API 31+ | Wallpaper-derived schemes; violet+coral static palette below Android 12 |
| Shape-driven color | Theme-derived containers (`primaryContainer`, `secondaryContainer`, `tertiaryContainer`, `errorContainer`, surface containers) | Six note color tags that stay harmonious under Dynamic Color |
| Expressive transitions | Spring-driven `AnimatedContent` slide+fade between list ↔ editor | Navigation motion |

Deliberately conservative choices (per finding #7 — context matters): standard
list/grid interaction patterns are kept intact, search is a conventional
text field, and destructive actions remain behind explicit icon buttons.

---

## 8. Design guidance synthesis

1. **Emphasize one primary action per screen** (the 4× finding) — in
   Expressive Notes that is the vibrant "New note" FAB.
2. **Use springs, not tweens**, for spatial properties; pick the expressive
   scheme unless the product demands restraint.
3. **Spend shapes where they communicate, not everywhere** — decorative
   shapes belong in avatars, empty states, swatches; body UI stays
   conventional.
4. **Keep personalization**: Dynamic Color is the default path on Android 12+;
   design a tasteful static fallback for older devices (and verify both).
5. **Respect platform patterns**: don't trade usability for style; Google's
   own research showed expressive-but-broken layouts lose.

---

## 9. Version timeline

| Date | Event |
| --- | --- |
| May 2025 | Google I/O: M3 Expressive announced; Compose alpha available (13 May); motion-physics blog post (20 May) |
| 2025 | Compose material3 1.4 line stabilizes core Expressive APIs |
| May 2026 | "Material Android is Compose-first" — stable Expressive components prioritized for Compose |
| Sep 2026 | Room 2.8.5 stable |
| Oct 2026 | AGP 9.5 line; Android 17 era tooling; SDK minor versions (37.1) enforced by Compose AAR metadata |
| **18 Nov 2026** | **material3 1.5.0 stable** — expressive components production-ready; Compose ui 1.13.0 (Kotlin 2.2 + compileSdk 37.1 required) |
| Dec 2026 | Expressive Notes v1.0 built on BOM 2026.11.01 with AGP 9.5.3 built-in Kotlin + KSP 2.3.14 |

---

## 10. Open considerations for future versions

- `ButtonGroup` / `SplitButton` are available in 1.5.0 but were not required
  for v1.0's small action set; they are natural fits for a future rich-text
  editing toolbar.
- `WavyLinearProgressIndicator`-style progress could back an export/backup
  flow.
- Adaptive layouts (`material3-adaptive`, window size classes) would extend
  the floating toolbar pattern to tablets with a navigation rail.
- The `Morph` API supports bespoke morph transitions between arbitrary
  shapes (e.g., card → editor shared-element morph), worth exploring in v1.1.

---

## 11. Sources

All URLs verified during this research (December 2026):

1. Material Design — *Start building with Material 3 Expressive* (blog):
   https://m3.material.io/blog/building-with-m3-expressive
2. Material Design — *Adding Motion Physics with Jetpack Compose* (blog,
   20 May 2025): https://m3.material.io/blog/m3-expressive-motion-theming
3. Google Design — *Expressive Design: Google's UX Research*:
   https://design.google/library/expressive-material-design-google-research
4. Google blog — *Android and Wear OS are getting a big refresh*:
   https://blog.google/products-and-platforms/platforms/android/material-3-expressive-android-wearos-launch
5. Material Design — *Jetpack Compose* (announcement log, incl. "Compose
   Material 3 1.5.0 is stable", 18 Nov 2026):
   https://m3.material.io/develop/android/jetpack-compose
6. Material Design — Shape (overview & morph):
   https://m3.material.io/styles/shape/overview-principles ,
   https://m3.material.io/styles/shape/shape-morph
7. Material Design — Toolbars (floating/docked):
   https://m3.material.io/components/toolbars/overview
8. Material Design — Dynamic color:
   https://m3.material.io/styles/color/dynamic
9. Android Developers — *Material Design 3 in Compose* (dynamic color
   pattern): https://developer.android.com/develop/ui/compose/designsystems/material3
10. Android Developers — *Dynamic colors (Views)*: https://developer.android.com/develop/ui/views/theming/dynamic-colors
11. Android Developers — Compose Material 3 releases (1.5.0, 18 Nov 2026):
    https://developer.android.com/jetpack/androidx/releases/compose-material3
12. Android Developers — Compose UI releases (1.13.0, Kotlin 2.2 requirement):
    https://developer.android.com/jetpack/androidx/releases/compose-ui
13. Android Developers — Compose BOM & BOM-to-library mapping (2026.11.01 →
    material3 1.5.0, ui 1.13.0, icons-extended 1.7.8):
    https://developer.android.com/jetpack/compose/bom
14. Android Developers — Room releases (2.8.5, 9 Sep 2026):
    https://developer.android.com/jetpack/androidx/releases/room
15. Android Developers — AGP release notes (8.13.x / 9.5.0 compatibility):
    https://developer.android.com/build/releases/gradle-plugin
16. google/ksp — releases (2.2.21-2.0.5): https://github.com/google/ksp/releases
17. Android Developers blog — *Androidify: Building delightful UIs with
    Compose* (MaterialShapes usage, shared-bounds shape morph):
    https://android-developers.googleblog.com/2025/05/androidify-building-delightful-ui-with-compose.html
18. Primary artifacts inspected directly from Google Maven
    (`dl.google.com/dl/android/maven2/…`): `material3-android-1.5.0.aar`
    (minSdk 24, depends on `graphics-shapes`), `material3-1.5.0-versionMetadata.json`
    (API-level map confirming every Expressive API and all 35 `MaterialShapes`
    entries), `compose-bom-2026.11.01.pom`.

---

## Appendix — v2.0 feature architecture (December 2026)

v1.0 proved the expressive foundation; v2.0 builds a complete notes app on
top of it. The mapping below documents how each new feature is realized and
which expressive primitives it leans on.

### Feature-to-implementation map

| Feature | Implementation | Expressive angle |
| --- | --- | --- |
| Archive & Trash (30-day purge) | `Note.archived/trashed/trashedAt` columns; drawer sections; undo snackbars | Section-aware empty states; selection top bar swaps contextually |
| Tags (many-to-many) | `tags` + `note_tag_cross_ref` tables; filter chips + drawer | Tag dots use the six-cookie `MaterialShapes` swatch set |
| Checklists | `checklist_items` table; text↔list conversion keeps content | Expressive motion on list↔text `AnimatedContent` switches |
| Voice notes | `MediaRecorder` (AAC/M4A) into app-private storage; `MediaPlayer` playback | Pulsing-scale recording indicator; `LoadingIndicator` while DB loads |
| Hand-drawn notes | Compose `Canvas` freehand capture → `android.graphics` PNG rasterization | Full-screen pad, cookie-shaped color swatches |
| Alarms/reminders | `AlarmManager` exact (or 10-min-window fallback when SCHEDULE_EXACT_ALARM is denied); `ReminderReceiver` notification with Snooze/Done; `BootReceiver` re-arm; Material `DatePicker`+`TimePicker` sheet | `AlarmOn/AlarmAdd` top-bar state, reminder chips on cards |
| Search | In-memory filter across title/body/items/tags over a `NoteWithDetails` Flow | Persistent rounded search field directly under the flexible app bar |
| Sort modes | Modified / Created / Title / Color / Manual comparators in `HomeViewModel` | Sort picker lives in the app-bar overflow menu |
| Manual sort | Dedicated reorder screen: `LazyListState.layoutInfo`-based drag with long-press handles, live swap + midpoint math, persisted `sortOrder` | Pinned notes rendered as static top rows |
| Hold-to-select | `combinedClickable` long-press → selection set; per-section bulk actions (pin/archive/trash/restore/delete-forever/color/tags) | Selected cards gain primary border + check badge |

### Schema migration (v1 → v2)

The shipped v1.0 database is migrated, never destroyed: six columns are added
to `notes` (`type`, `archived`, `trashed`, `trashedAt`, `reminderAt`,
`sortOrder` — all `INTEGER NOT NULL DEFAULT 0`, mirrored by `@ColumnInfo`
defaults so Room validation passes), and the `tags`, `checklist_items`,
`attachments` and `note_tag_cross_ref` tables are created. Attachment bytes
(voice `.m4a`, drawing `.png`) live in the app-private attachments directory;
only file names are stored in the database, and every delete path (note
discard, delete-forever, trash purge) removes the corresponding files.

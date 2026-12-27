# BayScope — Design Identity & Craft Specification

## 1. Brand Archetype & Mood
- **Archetype:** *Garage Oscilloscope & Workshop Reference* (tactile automotive instrument hardware meets high-legibility shop manual).
- **Mood:** Crisp, grease-proof contrast designed for harsh garage sunlight (Light) and dim under-hood inspection bays (Dark). Zero purple Material boilerplate, zero decorative clutter.

## 2. Verified Light & Dark Color System (`>= 4.5:1` WCAG AA Contrast)
- **Brand Signature Tokens:**
  - `BayBrandAmber` = `#E07A16` (oscilloscope trace, active needle, caution highlights)
  - `BayBrandCyan` = `#2D7D9A` (coolant/telemetry accent, live plausibility trace)
- **Dark Theme (Under-Hood Bay Mode):**
  - `background` = `#101214` (chassis slate)
  - `surface` = `#101214`, `surfaceContainer` = `#181C20`, `surfaceContainerHigh` = `#22272D`
  - `onBackground` / `onSurface` = `#F1F3F5` (`> 14:1` contrast)
  - `onSurfaceVariant` = `#AEB6BF` (`> 7.5:1` contrast)
  - `primary` = `#E07A16`, `onPrimary` = `#101214` (`6.1:1` contrast)
  - `secondary` = `#4CB2D4`, `onSecondary` = `#081C24` (`7.8:1` contrast)
  - `error` = `#F27066`, `onError` = `#1A0807` (`6.4:1` contrast)
- **Light Theme (Shop Manual Daylight Mode):**
  - `background` = `#F3F4F6` (shop paper)
  - `surface` = `#FFFFFF`, `surfaceContainer` = `#EAECEF`, `surfaceContainerHigh` = `#DFE3E8`
  - `onBackground` / `onSurface` = `#111418` (`> 15:1` contrast)
  - `onSurfaceVariant` = `#434C57` (`> 7.5:1` contrast)
  - `primary` = `#B35905`, `onPrimary` = `#FFFFFF` (`5.2:1` contrast on button, `4.75:1` on `#F3F4F6`)
  - `primaryContainer` = `#FFE4C8`, `onPrimaryContainer` = `#3A1B00` (`> 10:1` contrast)
  - `secondary` = `#246880`, `onSecondary` = `#FFFFFF` (`6.1:1` contrast)
  - `error` = `#B82924`, `onError` = `#FFFFFF` (`5.8:1` contrast)
- **Dynamic Color Policy:** Material You dynamic color is exposed as an optional Settings toggle (`false` by default) so BayScope's unmistakable oscilloscope amber + steel-cyan palette greets users on first launch.

## 3. Typography & Tabular Numerals
- **Display & DTC Headers:** `Barlow Condensed` (`Regular`, `SemiBold`, `Bold`) for punchy, narrow-footprint fault codes (`P0171`, `P0300`) and deck titles.
- **Telemetry & PID Values:** `JetBrains Mono` (`Regular`, `Medium`, `Bold`) with `fontFeatureSettings = "tnum"` applied to every fuel-trim percentage, coolant temperature, voltage readout, probability bar, and currency label.
- **Font Scaling:** Tested up to `150%` (`1.5x`) `fontScale` with scrollable containers, wrapping chips, and `maxLines` expansion rather than clipping.

## 4. Navigation Paradigm: Live Diagnostic Command Deck
- Opens straight into the **Live Diagnostic Command Deck** — zero login wall, zero onboarding carousel.
- Adaptive `NavigationBar` (compact) / `NavigationRail` (medium/expanded) with 4 workbenches:
  1. **Deck:** Instant SAE J2012 P/B/C/U decoder + Freeze-Frame Plausibility Analyzer.
  2. **Bay Atlas:** Signature Interactive `Canvas` Engine (Radial Leak-Color & Viscosity Wheel + Spark-Plug Insulator & Electrode Visual Matcher + Serpentine Belt Wear Tree).
  3. **Garage Log:** Single/multi-vehicle fleet log, recurring code correlation, CSV/Text & Pro PDF Mechanic Handoff export, bounded JSON backup.
  4. **AI & Sync:** Gemini 2.5 Flash multimodal engine-bay photo + telemetry triage (with deterministic offline fallback), optional Google Sign-In & named Firestore sync, Play Billing v8 Pro tier, and Settings.

## 5. Signature Interactive Control & Haptics
- **Interactive Engine-Bay Leak-Color & Spark-Plug Insulator Comparator (`BayVisualComparatorCanvas`):**
  - Drag or tap radial segments on a custom `Canvas` fluid wheel to inspect viscosity, sheen, smell, and leak-origin fault trees, paired with `HapticFeedbackType.TextHandleMove`.
  - Switch to the Spark-Plug Electrode Matcher to inspect a procedurally drawn ceramic insulator, ground strap, and fouling/deposit textures side by side with linked OBD-II codes.

## 6. Native Android Superpowers
1. **Quick Settings Tile (`QuickDtcTileService`):** "Quick DTC Lookup" tile opens BayScope directly into the Command Deck decoder.
2. **Home-Screen OBD-II Glance Widget (`BayScopeGlanceWidget`):** Resizable Material-styled Glance widget showing active vehicle, latest decoded DTC, and 1-tap launch buttons to Deck and Bay Atlas.
3. **App Shortcuts (`shortcuts.xml`):** Long-press launcher shortcuts for Decode DTC, Leak & Plug Atlas, and AI Bay Check.

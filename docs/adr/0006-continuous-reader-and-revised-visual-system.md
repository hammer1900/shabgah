# Continuous reader, visible controls and a revised visual system

Date: 2026-12-15

The first on-device reader build failed in use. The model in ADR 0002 / ADR
0005 was hard to discover and hard to trust: there were no swipe handlers and
turns were instant page jumps; invisible left/right tap zones and small carets
were the only controls; going back opened a separate Preview mode with
`Return to my place` / `Start reading here`; Choose Juz also opened Preview;
the reader's `Home` button opened the Tonight summary instead of Home; the
dimmer set an absolute window brightness and could make a dark-room phone
brighter; and the Home/title/detail hierarchy had no predictable back path.
The page text was also broken visually: assets pre-wrapped lines at ~25 em
while the phone's 30sp text column was ~11 em, so Compose re-wrapped them into
orphan words and the slot-based screen split left half-empty screens. The
brown monochrome palette was muddy and low-separation, with control borders
failing 3:1 contrast on raised surfaces.

## Decision

### Product shape and navigation

- Four destinations: **Home**, **Reader** (main Quran and Al-Kahf share the
  reader), **Choose Juz**, and **Progress**; `Sources & credits` is a detail
  screen from Progress. Duas/Witr remain pending verified texts.
- One primary action per screen. No hidden modes, banners or gestures needed
  to reach reading.
- **Home button means Home.** The top-bar Home control and Android back from
  the reader both return directly to Home. Sub-screens have a visible back
  control that mirrors system back. The Tonight summary screen on exit is
  removed; tonight's facts live in Progress.
- Remove Preview mode completely: no Place-vs-View split, no `Return to my
  place`, no `Start reading here`, no auto-resume, no per-screen Preview
  banner. Choose Juz opens that Juz directly for reading.
- **One saved reading position**: the reader resumes at the last scroll
  position. Jumping via Choose Juz sets the position to that Juz's start but
  does not credit skipped pages. Scrolling forward through pages counts them as
  completed (all their ayat atomically); rereads count toward tonight but not
  duplicate unique pages in the 604-page cycle. Jumping or scrolling backward
  never removes completed pages. This is explicitly a record of pages moved
  through, not a claim that the app can verify attention; no dwell-time or
  scroll-speed heuristics.

### Reader interaction and layout

- **Continuous vertical scrolling** in one scroll container, with native
  Android drag/fling. No horizontal swipe page turns, no edge gestures, no
  invisible tap zones, no caret buttons, no forced page-turn animation.
- Text flows naturally at the actual screen width and chosen text size/font.
  Stored pre-broken line strings are not displayed as fixed lines; page text
  and ayah metadata remain, but the renderer lets the device wrap the text at
  the current font metrics. No orphan-word lines or half-empty screen breaks.
- The bottom footer shows quiet reading facts: `Juz N`, `Page X of Y`, and
  pages left, with a thin progress bar using the accent colour. Juz updates
  happen quietly in the footer; no blocking overlay or page resize. Page
  boundaries are content/accounting boundaries, not visual screens.
- Reader top bar: `Home` on the left, `Display` on the right as a labeled
  control (icon + text, 48dp minimum). Al-Kahf uses the same reader with an
  `Al-Kahf` label.
- Reader stays immersive and screen-awake; system bars restore on leaving.
- Al-Kahf keeps its own position and end-of-track state, shows 12 pages, and
  remains excluded from tonight, averages, plan and khatm totals.
- Khatm complete remains a calm state with `Start a new cycle`; new cycle
  resets position to page 1, clears completed set/latch, keeps nightly history
  and ends the active plan.

### Display panel

- Opened from the visible labeled `Display` control as a standard bottom sheet
  with scrim, `Done`, and tap-outside/back to close. Controls are at least
  48dp with visible labels and values.
- **Brightness:** relative to the phone's current brightness. 100% equals the
  phone's own current brightness; the slider only dims down to about 10% and
  never exceeds system brightness. Leaving the reader restores normal
  brightness. The row keeps the label `Dimmer`.
- **Text size:** clear value with explicit decrease/increase controls (or an
  equivalent labelled slider), applied on release/Done, persisted globally.
- **Arabic font:** multiple readable, licence-cleared faces selectable in the
  Display panel (default chosen by the dark-room device test). Amiri Quran
  remains a candidate; OFL alternatives with full Quranic-mark coverage are to
  be verified on device. Ahsanul Bayan fonts are not bundled without
  permission. No colour picker and no separate settings screen.
- Display geometry is transient; reopening or rotating preserves reading
  position and completes no pages.

### Home, Choose Juz and Progress

- **Home:** quiet wordmark; one large Continue card (`Continue`, Juz/page
  line, pages left, visible affordance) as the only hero; three clearly
  tappable bordered/labeled rows `Choose Juz`, `Al-Kahf`, `Progress` with
  chevrons and pressed states; Friday-only Al-Kahf card. First run shows
  `Begin Juz 1`. No plan line, no summary trap, no bottom navigation.
- **Choose Juz:** visible back control, title, 30 rows with `Juz N` and page
  ranges; the current Juz is marked with both accent and text (`Current`), not
  colour alone; tapping a row opens that Juz directly in the reader.
- **Progress:** clear section headings for Tonight, completed Juz, last 7
  nights, and khatm plan. Tonight remains quiet numbers, no cards/charts/
  streaks. Plan options are full-size selectable controls with a visible
  selected state in text/shape as well as colour. History rows use relative
  labels and zero nights look like any other row. One quiet `Sources & credits`
  entry at the bottom.

### Visual system and palette

Replace the brown monochrome with neutral graphite, warm ivory and one muted
celadon accent. True black stays for the OLED night reader and is an
intentional exception to generic no-pure-black guidance. Accent is used
sparingly for progress, selection and current markers; never large bright
fills and never the only indicator of state.

| Role | Value | Use |
|---|---|---|
| Ground | `#000000` | app and reader ground |
| Surface | `#141719` | cards, rows, bars |
| Surface raised | `#1E2224` | sheets/panel |
| Border subtle | `#2C3134` | dividers only |
| Border strong | `#5F6B70` | control outlines (≥3:1 on raised) |
| Text primary | `#F1EDE5` | warm ivory, ~16:1 on surface |
| Text secondary | `#B0ACA4` | ~8:1 on surface |
| Text muted | `#8F8D87` | ~5.5:1 on surface |
| Reader ink | `#ECE5D9` | Quran/dua Arabic on true black, ~16:1 |
| Accent | `#8FBFAE` | muted celadon progress/selection |
| Accent soft | `#263631` | pressed/selected surface |
| On accent | `#0B1210` | dark text on an accent fill |

- Typography: Literata for screen titles and large numerals; Source Sans 3
  for UI labels, body and buttons. One scale: 32/28 screen title, 20/26 card
  title, 16/24 body, 14/20 controls, 13/18 meta; weights 400 and 600 only.
  Sentence case, no tracked caps. Arabic uses the selected licensed mushaf
  face at the persisted size with comfortable leading; text is never edited,
  dropped or shrunk to fit.
- Spacing: 4/8/12/16/24/32 base; 24dp standard side margins (reader text
  margins may be 16–24dp); 12dp radius for containers and buttons.
- Every interactive control is at least 48dp with 8dp minimum gap, has a
  visible pressed state, an accessible name/role, and does not shift layout on
  press. Icon-only controls require a content description; prefer visible
  labels where an icon is not universally understood.
- One component system: one primary button/card style, one row style, one
  bottom-sheet style, one selection indicator. No gradients, glass,
  neumorphism, shadows, emoji, decorative dots, card grids or religious
  clichés (mosque, crescent, lantern, beads, arabesque, geometric pattern,
  gold foil, fake calligraphy). No violet.
- Motion is functional: native scroll physics, 120–150ms press feedback,
  ~200ms sheet transition, reduced motion respected. No decorative scroll
  animation, parallax, bounce or tilt.

## Supersedes / keeps

- **ADR 0002** (Place vs View, Reading/Preview, Start reading here, Return to
  my place, discrete turns): superseded by this ADR.
- **ADR 0003** (night-first brown palette, Ribbon, reader chrome): visual
  palette/tokens and reader chrome superseded; app name/icon direction and
  no-cliché/offline-night principles remain.
- **ADR 0005** (multi-screen fitted pages, content anchor, Preview/Display
  panel rules): reading/split/preview/font-lock parts superseded; page-based
  Juz ranges, Al-Kahf scope/exclusion, khatm latch, data/persistence
  principles and offline constraints remain.
- **ADR 0004** data source/licences stay. Amendment: the generated line breaks
  in page assets are metadata only and no longer define displayed line breaks;
  the renderer flows the verified text naturally at runtime.
- **ADR 0001** scope stays: offline, Arabic only, no accounts/network/ads/
  notifications, no gamification, no invented religious text.

## Consequences

- The reader becomes one obvious gesture (scroll) with visible, labelled
  controls; no hidden Preview state or second "place" to explain.
- Progress counts pages moved through sequentially while scrolling; jumping
  from Choose Juz never credits skipped pages. The app does not infer reading
  from speed or dwell time.
- Page/Juz/khatm arithmetic stays page-based; page content is the same pinned
  Tanzil text and quran-meta 604-page mapping.
- The rewrite needs new tokens/components, a continuous text flow/layout that
  works at every font and screen size, a relative-brightness controller, new
  accessibility semantics, and updated JVM/device tests. Old Preview/Place/
  screen-split code and tests are replaced rather than patched.
- Font comfort and any additional Arabic face remain subject to the TECNO
  dark-room test and licence verification.

**Amended 2026-12-16 (ADR 0007, dual script).** The Display panel adds a
`Script` selector (Indo-Pak default / Uthmani) above `Arabic font`; the font
list is filtered by active script (Indo-Pak lone selected row `KFGQPC
Nastaleeq`; Uthmani keeps the three OFL faces) and sheet content scrolls on
small/landscape screens. Reader Arabic uses the active script's text asset and
font: Indo-Pak = Quranpedia Hafs Nastaliq + KFGQPC Nastaleeq, line-height
2.05×, Arabic-Indic digit medallion markers; Uthmani unchanged with
line-height 1.7× and `FD3F…FD3E` markers. Everything else in ADR 0006
(palette, navigation, continuous scroll, counting, relative dimmer, 48dp and
accessibility rules) stays. Uthmani crispness remains for a later pass.

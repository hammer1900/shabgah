# Shabgah — design reference

Last updated 2026-12-15. This summarises the locked visual direction from the
Stitch passes. The HTML exports in `docs/design/stitch/` are the exact
reference screens; this file says what we keep and where the Stitch files are
already superseded.

**App name is locked: Shabgah (Urdu شب گاہ). The icon is still undecided.**
Do not put the word "Tahajjud" or a package name in the product UI. Stitch
files use "Tahajjud" only because that was the working title when they were
generated.

## Tokens

| Role | Value |
|---|---|
| Ground | `#000000` true black |
| Raised surface | `#15110C` |
| Primary text | `#C4B08A` warm parchment |
| Secondary text | `#94836A` muted umber |
| Page ink (Arabic / skeleton) | `#BFA982` |
| Ribbon accent | `#A8714F` madder, Place and progress only |
| Hairline | `#2A2318` |
| Button border | `#6B5A3E` |
| Pressed surface | `#231C12` |

- **Latin type:** Literata (regular) for the Juz numeral, screen titles and
  the Friday/Continue hero value; Source Sans 3 (400/600) for all UI labels,
  body and buttons. Sentence case, never tracked caps.
- **Arabic type:** a dedicated Quranic Naskh/Uthmani mushaf face for Quran and
  duas. Amiri Quran (OFL) is available locally as a candidate; KFGQPC
  Uthmani Script Hafs used in the Stitch prompts has an unverified
  redistribution licence. Do not ship either until the licence is checked and
  the script has been seen shaping correctly on a device.
- **Spacing:** 4px base; 4, 8, 12, 16, 24, 32, 48, 64, 72. 24px side margins
  on standard screens; 16px side margins for the fitted page in the reader.
- **Radius:** 12px for all containers and buttons; skeleton bars are pills;
  no other radius scale.
- **Targets:** 48dp minimum for every interactive element; 56dp rows in
  Choose Juz; 64dp primary button.
- **Icons:** Phosphor Light, 24px in 48px targets. Only where a label cannot
  do the job: back, page carets, dimmer/sun. Not emoji.
- **Depth:** no shadows, gradients, glass or blur. One raised tone and 1px
  hairlines.
- **Motion:** page turn 180–220ms, controls 120–150ms, Juz banner in 250ms,
  hold about 3s, out 400ms; ease-out / cubic-bezier(0.2, 0, 0, 1). Reduced
  motion becomes instant. No bounce, tilt, parallax or scroll-jacking.
- **Dimmer:** warm, low-luminance; 100% down to about 35% of the token
  luminance; never above the default. It is the only place text may drop
  below 4.5:1 contrast, and only by the reader's own choice.

No pure white, blue, purple, green/gold cliché, glass, neon, mosque, crescent,
lantern, prayer beads, arabesque, geometric Islamic pattern, gold foil, fake
calligraphy, or invented Quranic/dua text. The Ribbon is the only accent.

## Screen inventory

Stitch reference: `docs/design/stitch/claude/` has the 10 final screens below
(design system in `design-system.md`). `docs/design/stitch/qwen/` is the
competing pass; only its Home Continue block is adopted.

1. **Home — returning reader (Friday state shown)**
2. **Home — first run** (from Qwen's pass, restyled in the Claude system)
3. **Reader — Reading mode**
4. **Reader — Preview mode**
5. **Reader — Juz transition**
6. **Choose Juz**
7. **Al-Kahf reader**
8. **Reader — Dimmer open**
9. **Witr dua detail**
10. **Duas index**
11. **Progress**
12. **Khatm complete** — state when all 604 unique pages complete, not yet
    drawn in Stitch

## Screen rules and superseded Stitch details

### Home — returning reader

- Status bar visible, dim on black. No bottom navigation, no logo mark that
  competes, no plan dashboard. A quiet wordmark may sit top-left once the name
  is chosen; no placeholder product name ships in the UI.
- The hero is the **Qwen-style Continue block**, restyled in the Claude system:
  a raised-surface, 1px-button-border, 12px-radius block about 136px tall,
  left-aligned inside with a 2px ribbon line on its left edge. Three lines:
  `Continue` (small, secondary), `Juz 4, page 9 of 20` (Literata, ~26px,
  parchment), `11 pages left in this Juz` (small, muted). The whole block is
  the tap target.
- Below it, four quiet plain-text actions stacked, 48dp tall:
  `Choose Juz`, `Duas`, `Al-Kahf`, `Progress`.
- **Friday card below the four actions**, only when the device's local
  calendar day is Friday: raised-surface hairline block, `Surah Al-Kahf` in
  Literata 22px and one small secondary line. No explanatory sentence. The
  earlier Claude Home that put this card at the top is superseded.
- No plan line on Home; the plan lives in Progress.
- **First run:** Continue block reads `Begin Juz 1` as the single hero, same
  secondary actions; no onboarding, no slides, no permission prompts.

### Reader — Reading mode

- Immersive: status bar and navigation bar hidden; they return on leaving.
  Screen stays awake while in the reader.
- Top band 56dp, no overlap on the page: `Home` text control left; dimmer icon
  and `Witr` text control right. (The split-circle icon in Stitch is replaced
  by a normal sun/brightness icon.)
- Page area: a standard 15-line Madani mushaf page fitted RTL to the remaining
  height and screen width, no free scrolling, no page frame (Claude's
  full-bleed page is kept; Qwen's rounded frame is not). The page is sacred
  space; no control, toast or banner ever overlays it. **Font face, size and
  leading are not locked yet:** a dark-room comfort test in the real app on
  the TECNO must decide them. Font face and colour are fixed; text size is
  the one user-adjustable reading control (no font/colour picker, no settings
  screen). A page may occupy **1–3 fitted screens** at the chosen size;
  turning between screens is discrete and page/Juz counting stays page-based.
  Revisit exact split/resume behaviour after the real-app test.
- Bottom band 72dp: a 2px ribbon line along its top edge, filled from the
  right to show progress through the current Juz; beneath it, a left caret
  (next page) at far left, a right caret (previous page) at far right, and
  three separate quiet items between them: `Juz 4`, `Page 9 of 20`,
  `11 left` (or `11 pages left`). No middle dots.
- Tap zones: left side turns forward, right side turns back, centre is
  neutral. Exact proportions to be tested on device with one hand; the
  visible carets are the discoverable alternative. Edge swipes are not page
  turns.
- Back gesture / Home returns Home with Place preserved. Back-page viewing
  enters Preview mode and never silently moves Place.

### Reader — Preview mode

- Same reader frame, but a persistent raised banner sits above the page (not
  overlapping text), roughly 24px margins and 12px radius:
  `Previewing Juz 5, Page 1 of 20` (primary) and
  `Your place: Juz 4, Page 9 of 20` (secondary).
- Two actions: **Return to my place** (bordered primary, dark surface) and
  **Start reading here** (plain text). The banner is tall; the page fits the
  remaining height. When Start reading here is tapped, the banner disappears
  and the page is refitted to full height before Reading mode begins.
- Ribbon progress stays fixed at Place's progress. Live page-progress
  indicators are replaced by `Preview`. Carets still turn pages in Preview.
  Nothing here counts.
- System Back or Home from Preview returns to the source screen (or Home)
  with Place untouched.

### Reader — Juz transition

- Forward turn from the last page of Juz N to the first page of Juz N+1 lands
  in Reading mode on the new page. The Juz indicator updates and a brief
  non-blocking banner appears in the bottom band / above the page:
  `Juz 4 complete` (secondary) and `Juz 5 begins` (Literata 20px).
- No dialog, no close button, no celebration, no menu. The forward turn stays
  available. Optional soft haptic once.
- **Superseded:** Claude's transition screen filled the ribbon across the full
  width while showing Juz 5 page 1; that is wrong for a fresh Juz. The ribbon
  resets to the new Juz's start (about one page filled) while the banner
  announces completion of the old Juz. The `Juz 5`, `Page 1 of 20`,
  `19 pages left` state must remain visible with or immediately after the
  banner.

### Khatm complete

- When the 604th unique page of the cycle is completed by a forward turn in
  Reading mode (normally the turn leaving page 604 in a straight read; if gaps
  were filled later, whichever page completes the set), the forward action
  becomes a calm khatm-complete state: `Khatm complete` and a quiet
  `Start a new cycle` action. Starting a new cycle resets Place to Juz 1 page
  1, clears the completed set, keeps nightly history, ends the active plan,
  and starts a fresh 604-page cycle. No confetti, no score, no badge. Not yet
  drawn in Stitch.

### Choose Juz

- Status bar visible. `Home` text control, title `Choose Juz` in Literata 28.
- One vertical list of 30 rows, 56dp tall, hairline dividers. Each row shows
  `Juz N` left and its mushaf page range right: Juz 1 pages 1–21; Juz 6 pages
  102–120; Juz 7 pages 121–141; Juz 10 pages 182–200; Juz 11 pages 201–221;
  Juz 30 pages 582–604; the rest are 20 pages each (Juz 4 pages 62–81, Juz 5
  pages 82–101). Full corrected table in `docs/state.md`.
- Current Juz is marked with a 2px ribbon line on the left and the word
  `Current`; warmer text, no pill.
- Selecting any Juz opens its first page in **Preview mode**, never Reading.
- No grid, icons, checkmarks, completion badges or search box.

### Al-Kahf reader

- Immersive. Same fitted page layout and 15-line treatment as the Reader. Top
  band: `Home` left, small `Al-Kahf` track label centre, dimmer icon right. No
  Witr shortcut.
- Bottom band: carets, `Page 3 of 12`, `9 pages left`; no ribbon, no Juz
  progress, no Juz transition banner.
- Own saved position; never touches Place, Reading/Preview state or khatm
  progress. No Juz state. Track pages are 293–304: page 293 opens with
  17:105–111 then 18:1–4; page 302 begins Juz 16; page 304 ends 18:110.
  Text is never edited; full fitted pages are shown.
- Friday card on Home only on Friday (local calendar day, open item);
  `Al-Kahf` action always opens it.

### Reader — Dimmer open

- Same Reading-mode frame and page, with the bottom metadata band temporarily
  replaced by one raised control (about 56dp tall, 12px radius): label
  `Dimmer`, a dim sun icon, a warm horizontal slider with its thumb around
  40%, a brighter sun icon, and a plain `Done` action.
- Never a white sheet, full-screen overlay, blue light or system brightness
  dialog. The page stays fully visible. Leaving the reader restores normal
  brightness. Tapping outside or Back closes the control without leaving the
  reader.

### Witr dua detail

- Immersive, true black. Top: `Back to page` (or `Back to reading`) left and
  the dimmer icon right. Title `Witr Qunoot` in Literata.
- Centred Arabic text in the mushaf face, large and unhurried.
  **Remove the source line shown in the Stitch screen.**
- No translation, transliteration, hadith heading, explanatory paragraph,
  audio or ornament. Returning from Witr opened in the Reader restores the
  exact Quran page, mode and dimmed state; no system bars light up.
- Exact Arabic wording comes from the user's image (the Hasan ibn Ali
  narration, "Allahumma ihdini fiman hadayta..." to "...tabarakta Rabbana wa
  ta'alayt."), verified before shipping. Do not use the other qunut narration.

### Duas index

- Status bar visible. `Home` text control, title `Duas` in Literata 28.
- Plain list, hairline dividers, 64dp rows, title only. `Witr Qunoot` is
  pinned first with the ribbon line at its left and a small `Pinned` label.
- Then candidates pending the user's confirmation: `Laylatul Qadr`,
  `Beginning of night prayer`, `Waking for Tahajjud`, `After-Witr dhikr`.
- No subtitles, descriptions, essays, source lines, icons or decorative
  imagery. The "For the last rak'ah of Witr" and "Remembrance after Witr"
  wordings in the Stitch files are not locked.

### Progress

- Status bar visible. `Home` text control, title `Progress` in Literata.
  Single quiet column, no cards, charts, rings, streaks or badges.
- **Tonight:** `8 pages` in Literata 40px, `62 ayat`, `Juz 4, page 9 of 20`.
- **Juz completed:** plain list, e.g. `Juz 1, 2, 3`.
- **Last 7 nights:** `6 pages a night`; seven plain rows, zero rows styled
  exactly like the others. Use `Tonight`, `Last night`, `2 nights ago` …
  rather than weekday/date strings, so the history cannot contradict the
  Friday card on Home.
- **Khatm plan:** three text choices `30 nights`, `60 nights`, `No plan`;
  selected one underlined by 2px ribbon line. No plan is the default. Active
  sample: `Night 12 of 30`, `About 30 pages a night to finish on plan`, `At
  your recent pace: around mid-March 2027`.
- **History:** plain rows, relative night label left, pages right.
- **Sources & credits:** one quiet plain-text entry at the bottom, opening the
  licence/source credits (Tanzil attribution, tanzil.net link, data and font
  notices). No settings screen, icons or decorative panels.

## Canonical sample data

Use this identical set in any mockup or test fixture. (The Stitch screens have
older inconsistent figures: Claude used 74 ayat and weekday dates; an earlier
doc draft said 54 ayat; DeepSeek's average did not add up; ChatGPT projected
Night 29 from contradictory data. Those are superseded; 62 is the verified
end-marker count for pages 62–69.)

- Place: Juz 4, Page 9 of 20 (page 70 of the mushaf); 11 pages left in Juz 4;
  8 pages completed tonight.
- Tonight: 8 pages, 62 ayat, Juz 4 in progress.
- Completed Juz: 1, 2, 3.
- Last 7 nights: tonight 8, last night 6, 2 nights ago 7, 3 nights ago 0,
  4 nights ago 9, 5 nights ago 5, 6 nights ago 7. Average: 42 / 7 = 6 pages
  per night.
- Khatm plan: 30 nights, Night 12 of 30. About 30 pages a night to finish on
  plan (69 unique pages completed, 535 remaining; 18 nights after tonight:
  535 / 18 ≈ 30).
- Last 7 nights includes tonight; at current 6-page pace: 535 / 6 ≈ 89 more
  nights, around mid-March 2027.
- Preview sample: Previewing Juz 5, Page 1 of 20; your place Juz 4, Page 9 of
  20. Juz 5 is pages 82–101, so 20 pages, 19 pages left after page 1.
- Al-Kahf sample: Page 3 of 12, 9 pages left.
- History rows: Tonight 8, Last night 6, 2 nights ago 7, 3 nights ago 0,
  4 nights ago 9, 5 nights ago 5, 6 nights ago 7.

## Icon direction (undecided)

No icon is chosen. The user rejected every geometric mark, page-with-ribbon
mark, and AI-rendered gold medallion (pseudo-Arabic). Current direction from
the user: the app name itself as calligraphy, with an open book adjusted at
the bottom so the two read as one composition; flat, night palette, no gold
medallion copy. The name is locked as **Shabgah** (Urdu **شب گاہ**). The mark
must use real Urdu letterforms, not text-to-image output, no Quranic verse and
no registered-mark symbol, and must be tested at 48px. Launcher label
`Shabgah`, package id `io.github.hammer1900.shabgah` and wordmark `Shabgah`
are locked with the name; adaptive
foreground/background/monochrome layers still wait on icon approval.

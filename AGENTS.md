# Shabgah — agent instructions

Cross-app rules (push consent, secrets, public-repo privacy, store process) are
in `../AGENTS.md`. They are not repeated here.

## Identity

- An offline Android Quran reader for one moment: reciting during Tahajjud in
  a dark room, then reading the Witr dua. One dominant Continue action,
  continuous Juz reading, Reading vs Preview place safety, Arabic only, quiet
  progress.
- Display name, launcher label and wordmark: **Shabgah** (Urdu/Persian: place
  of the night; Urdu شب گاہ). Working title Night Quran is retired. Open item 1
  in `docs/state.md` records the lock.
- Package id / namespace: `io.github.hammer1900.shabgah` (slug `shabgah`).
- Repo: local folder still `~/apps/night-quran` (rename to `shabgah` pending),
  no remote yet · Licence: TBD · minSdk: TBD (proposed 26), compile/target SDK
  36.
- Current version: 0.1.0 unreleased, no tag.

## Status

- Repo and docs only, no code. Detail and open items:
  [`docs/state.md`](docs/state.md).
- Grill policy (per `../AGENTS.md`): no local grill agents. Two web-only
  grillers — Qwen (domain/UX/scope) and DeepSeek (build/Android mechanics).
  Prompts are dropped in chat, self-contained (they have no repo access: same
  context block, per-agent job card); the user couriers prompts and pastes
  answers back. Run only when the user explicitly asks.

## Build and verify

- Proposed, not yet started: Kotlin, Jetpack Compose, offline JSON/Quran
  assets, local storage (no server, no network, no Room unless it earns its
  place).
- No build commands yet. Once code lands, put the exact JDK/SDK commands and
  the single "green" command here.
- Split to watch: JVM tests for Place/Preview state, page and ayat counting,
  Juz boundaries, khatm math, averages and plan projections; real-device
  checks for Arabic shaping and 15-line page fit, immersive system bars,
  in-reader dimmer, keep-awake, back gesture and launcher icon at 48px.

## Signing

- Keystore convention: `~/.android/<slug>.jks`, secrets in
  `~/.android/<slug>-signing.properties` (chmod 600). Never the values.
- Gradle reads the properties file when present; without it the build is
  unsigned. Do not invent a key to "fix" that.
- Never generate or replace a release key without asking.

## Release

- Files to bump: `versionCode`, `versionName`, changelog.
- Tag command (greenfield, plain tags): `git tag -a vX.Y.Z -m "<Name> X.Y.Z"`,
  push one tag by name; never `git push --tags`. A tag is immutable once
  pushed.
- Distribution: TBD. Never submit, edit or re-open a store submission without
  asking. Process rules: `../AGENTS.md`.

## Store channels

- None yet. GitHub releases + Orion were used for other apps; not decided for
  this one. No Play, F-Droid or IzzyOnDroid decision.

## Code map

- No code yet.
- `docs/state.md` — resumption point and open items.
- `docs/design.md` — locked visual system and screen rules.
- `docs/design/stitch/claude/` — 10 final Stitch screens + design system
  (visual base).
- `docs/design/stitch/qwen/` — 5 Stitch screens from the competing pass; the
  Home Continue block is the part adopted. All Stitch files are references,
  not app code.
- `docs/adr/` — durable product decisions.

## Known traps

- **Place is not View.** Never update the saved reading position from a jump,
  a Preview page turn, or a backward look. Only a forward turn in Reading mode
  or "Start reading here" moves Place. See ADR 0002.
- **No free scrolling in the reader.** It is one fitted 15-line page per
  screen; jumping is what opens Preview mode. A scroll-based resume is the bug
  this app exists to fix.
- **Do not infer reading from scroll speed or dwell time.** Reading vs viewing
  is an explicit mode, not a heuristic.
- **Page counting:** a page is completed only when left by a forward turn in
  Reading mode. Closing on a page before turning leaves it in progress; ayat
  count when their end marker is passed. Preview and back-viewing never count
  and never complete a Juz.
- **System back vs page turn:** the Android back gesture/button leaves the
  reader for its source screen with Place preserved; it is not "previous page".
  Do not use edge-swipe page turns; they collide with the system back gesture.
- **Juz boundaries are not all page-aligned.** The 604-page Madani Juz 4
  begins on page 62, partway down (3:92 is Juz 3, 3:93 starts Juz 4). The
  Juz 4 → Juz 5 example used in Stitch is clean. Decide mid-page boundary
  handling before coding the Juz state (state.md open item).
- **Fonts:** Amiri Quran is available locally under OFL and is a candidate for
  the Arabic text. KFGQPC Uthmani Script Hafs appears in Stitch prompts but
  its redistribution licence has not been confirmed; do not ship it on
  faith. Stitch mockups used skeleton bars, never real Arabic; never generate
  Quran, hadith or dua text with a model. Source all Arabic from a verified
  text and have the user check it.
- **The Witr Qunoot is the exact wording from the user's image**, beginning
  "Allahumma ihdini fiman hadayta..." and ending "...tabarakta Rabbana wa
  ta'alayt." Do not substitute the other qunut narration. No translations,
  transliteration, source lines or hadith headings on the Witr screen.
- **No religious clichés** in UI or icon: no mosque, crescent, lantern, prayer
  beads, arabesque, geometric Islamic patterns, gold foil, green/gold cliché
  or fake calligraphy. The name is locked as **Shabgah**; the icon direction
  is real Urdu calligraphy of شب گاہ with a minimal open-book base (ADR 0003).
  The final icon is still undecided and needs the user's approval.
- **Stitch HTML files** in `docs/design/stitch/` load Tailwind and fonts from
  CDNs and are references only. Do not copy them into the app.
- **True black is deliberate** (#000000) for the OLED reader; this is an
  explicit exception to a generic "no pure black" rule. Primary buttons stay
  dark raised surfaces with a hairline border, not bright filled brass.

## Do not

- Add translation, transliteration, tafsir, audio, tajweed colouring,
  accounts, cloud, ads, analytics, network permission, notifications or
  reminders in V1.
- Add streaks, badges, red missed-night marks, leaderboards, sharing or
  motivational copy. Progress reports; it does not judge.
- Add a bottom navigation bar, tab bar, dashboard, settings screen, search or
  bookmark button. No "helpful" panels on the reader or under the Arabic.
- Put translation, transliteration, source lines or explanatory paragraphs on
  dua screens. Duas are title + Arabic + back.
- Count Preview pages or ayat, relocate Place silently, or complete a Juz from
  Preview.
- Invent religious text, metrics or sample figures in UI; if sample data is
  needed use the canonical set in `docs/design.md`.
- Start coding, finalize the launcher icon, create a release key or push
  anywhere before the user has approved the icon and asked for code. The name
  and package id are locked; do not change them.

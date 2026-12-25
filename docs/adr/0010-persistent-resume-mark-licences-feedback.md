# Persistent resume mark, minimal licences and feedback handoff

Date: 2026-12-18

The 2026-12-17 (later) user feedback log recorded three open items: the end
mark disappears, Continue follows casual scrolling instead of the mark, and
the Reading mode On indicator is a loud filled block. The owner added two
scope items: move the rich credits material out of the app UI into the repo,
and add a user-initiated feedback mailto row whose email address never appears
in the app interface. The changes were grilled by Qwen (domain/UX/scope) and
DeepSeek (build/Android mechanics) and reconciled against the repo.

## Decisions

### 1. The end mark is a persistent resume anchor (v4 reused)

- The mark means **the ayah to resume from** (start semantics), not the
  last-read pointer. The status line reads `Starts here · <Surah> <ayah>` and
  the accessible custom action (only while Reading mode is On) is
  `Mark resume ayah`. The Display caption keeps teaching the gesture.
- Reuse schema v4's `endMark` (canonical track + page + surah + ayah) as the
  persistent mark. No schema bump, no new field, no offset persistence.
- Continue prefers the active track's mark over `place`. Opening Continue at
  a mark writes that track's `place` to the marked ayah start (credits no
  pages, counts unchanged) and **never clears the mark**. With no mark on the
  active track, Continue opens `place` as before.
- The mark is visible whenever its ayah is rendered, in both Reading mode On
  and Off: accent colour + SemiBold + underline on the marker, and the status
  line when the status slot is not showing a transient notice.
- The mark clears only on: setting a new mark (replaces it), explicit clear
  while Reading mode is On (long-press the same marker again), or starting a
  new khatm cycle. Explicit clear falls back the track's saved page to the
  mark's page if the saved place was elsewhere, so Continue stays predictable.
  Choose Juz, script switching, Continue, scroll saves, and app updates keep
  it. Setting a mark still auto-turns Reading mode Off; creating/moving/clearing
  still requires Reading mode On; toggling Off never clears it.
- One mark field, track-scoped: a main-track mark drives Home Continue; an
  Al-Kahf mark only drives the Al-Kahf track (it never hijacks main Continue).
  Marking a new verse on either track replaces the previous mark. Qwen's
  per-track marks/schema v5 recommendation was overruled: the user described
  one mark, and the singular v4 field satisfies it without migration.
- Al-Kahf marks normalize `17:xxx` on page 293 to `18:1` on write and decode;
  existing normalization tests stay green.

### 2. Calmer Reading mode On indicator

- Remove the full-button accent fill/border. The top-bar toggle is a quiet
  48dp row with `Reading mode`, a 6dp neutral/accent dot, and explicit
  `On`/`Off` text; celadon appears only on the small dot and `On` label.
  Pressed state still uses the shared pressed fill, role remains Switch with
  `On`/`Off` state description. Applies to both reader tracks; wrap behavior,
  gesture rules and 45% guard are unchanged.

### 3. Minimal in-app licence notice replaces Sources & credits

- The rich `CreditsScreen` and its `Sources & credits` row are removed; long
  source prose and checksums live in the repo (`docs/state.md`,
  `tools/sources/SOURCES.md`, `assets/licenses/` texts remain bundled).
- A minimal `Licences` row/screen remains in Progress because the recorded
  licence obligations require user-facing attribution for the distributed
  APK: Tanzil CC BY 3.0 requires the source indicated with a link to
  tanzil.net and the copyright notice reproduced; the KFGQPC EULA must
  accompany the unmodified font (credit + EULA reference); Quranpedia dump
  credit, quran-meta MIT notice, and OFL font notices remain. Repo-only notice
  was rejected as insufficient while the APK is distributed.
- Links are plain quiet links; no religious clichés, no charts/badges.

### 4. Feedback via mailto, address never in the interface

- Progress gains a `Send feedback` row that launches
  `Intent.ACTION_SENDTO` with `mailto:` URI from `FeedbackMail.mailtoUri()`,
  fixed subject `Shabgah feedback`, empty body, no automatic device/app data.
  `FeedbackMail` is the only source file containing the address; it never
  appears in visible text, notices, accessibility content or logs. No new
  permissions/network; the app remains offline and hands off to the user's
  mail app.
- If no mail app resolves the intent, show only `No email app found`.
  A JVM audit test asserts the address exists only in `FeedbackMail.kt` and
  that the URI has only address + subject.

### 5. Versioning and tests

- State schema stays **v4** (existing v4 blobs with an `endMark` become
  persistent; previously consumed marks remain null and are unrecoverable, as
  documented). This is a behaviour change, not a patch-only update: if 0.1.0
  is treated as the baseline, bump to **0.2.0**; no tag/release without user
  consent.
- `./gradlew --no-daemon testDebugUnitTest assembleDebug` green; **52 JVM
  tests**; APK still has no INTERNET permission; asset validation and licence
  files unchanged.

**Amended 2026-12-19 (Progress Quiet Ledger / About Shabgah).** The minimal
`Licences` screen content and obligations are unchanged, but Progress is now
report-only with no utility footer. `How to use`, `Send feedback` and
`Licences` live on `About Shabgah`, a detail screen reached from the fifth
`About` row on Home. `Licences` opens from About with back label
`About Shabgah`; About back returns Home. `Send feedback` still launches
`Intent.ACTION_SENDTO` `mailto:` from `FeedbackMail.mailtoUri()` with fixed
subject `Shabgah feedback`, empty body, no automatic device/app data; the
address remains only in `FeedbackMail.kt` and never appears in UI,
accessibility, notices or logs, with the no-mail-app fallback
`No email app found`. No schema/dependency/permission changes.

**Amended 2026-12-19 (remove persistent status line).** The `Starts here · <Surah> <ayah>` status line is removed; the marker highlight (accent + SemiBold + underline, visible in both modes) is the only mark cue. The status slot shows transient notices only. Long-press marking, On-gating, Continue preferring the mark, and never consuming it are unchanged.

**Amended 2026-12-22 (quiet Support ask + five-row About Shabgah; Qwen + DeepSeek grills reconciled).** About Shabgah's locked three-row contract is replaced by: runtime version meta + one static prayer ask + exactly five rows in fixed order. The support ranking (prayers → star → feedback, Discord secondary community) governs the support rows only, not utility or licence rows.

- **Prayer ask (priority 1):** immutable plain text directly under the version meta, exact copy `Please remember us in your prayers, especially at Tahajjud.` — one unconditional sentence in the project's collective "us" voice, no conditional "if Shabgah helps", no "support" framing, no GitHub/feedback/Discord mention, and no tappable affordance: no button, row, icon, chevron, click role, close, dismiss or "don't show again". 14/20sp `TextSecondary` on the true-black ground (contrast ~9:1, above 4.5:1). Spacing reuses the existing scale: 18dp title→meta (unchanged), 8dp meta→ask, 24dp ask→group. It is the one approved exception to the "no `Tahajjud` in product UI" copy rule; everywhere else the rule stands.
- **Row order (locked):** `How to use` (utility, first), `Star on GitHub`, `Send feedback`, `Join Discord` (help/community, unranked), `Licences` (last). Labels name the user's next action, not an app result. Rows keep the 64dp min height, shared tokens, inset dividers, pressed state, wrapping labels, and single ≥48dp button target/visible-label accessible name. Focus order matches visual order: back → How to use → Star on GitHub → Send feedback → Join Discord → Licences.
- **External rows:** `Star on GitHub` opens only `https://github.com/hammer1900/shabgah`; `Join Discord` opens only `https://discord.gg/C4tnfaMdmk`. Both are bare canonical HTTPS URLs (no query, fragment, ref or UTM) kept solely in the pure `domain/SupportLinks.kt` helper, never shown in UI text, accessibility, dialogs, notices or logs; README's Community links match them. Launch is a direct `Intent(Intent.ACTION_VIEW, Uri.parse(url))` with `startActivity` from the Compose Activity `LocalContext`; no `<queries>`, no `resolveActivity` preflight, no WebView/Custom Tabs/social SDK, no new dependency, and no `INTERNET` permission. Catch only `ActivityNotFoundException` and `SecurityException`; on failure show only the short `No browser found` Toast (no URL, retry UI or other state). `ACTION_VIEW` opens an external handler — the system browser or an installed GitHub/Discord app — not a guaranteed browser-only handoff; the app makes no connectivity check, error dialog or in-app fallback. External rows show a quiet outline external-arrow glyph (same 20dp box and `ArrowTint`); internal rows keep `ThinArrowIcon`. No auto-star, star API/state, return-from-browser detection, "Starred" feedback, automatic Discord join or success claim.
- **Icons:** generic outline star and chat-bubble glyphs only (no GitHub/Discord logos, brand colours, filled marks or new assets/dependencies). `Send feedback` keeps `ACTION_SENDTO` `mailto:` through `FeedbackMail.kt` and `No email app found`; `How to use` tour replay and `Licences` back label `About Shabgah` are unchanged. External rows launch no in-app destination and add no back-stack entry; `ABOUT -> HOME` and `LICENCES -> ABOUT` stay.
- **Scope guard (restated):** About Shabgah = version meta + one static prayer ask + exactly these five rows. No settings creep; donations, website links, in-app browser/WebView, social SDKs and network permission are permanently excluded from About.
- **Verification:** `SupportLinksTest` covers bare canonical URLs, helper-only URL storage, README match and fallback copy; `./gradlew --no-daemon testDebugUnitTest assembleDebug` green with **72 JVM tests**; the debug APK has no `INTERNET` and the merged manifest has no `<queries>`; asset validator passes unchanged. Owed manual/TECNO visual checks: ask wrapping and five rows at 320dp/200% font, scroll to Licences with bottom padding, external rows opening the browser/GitHub/Discord handler, and no-handler `No browser found` fallback.
- **Grill reconciliation:** accepted single static ask with no action verbs; owner row order with How to use first as utility; external-arrow distinction; direct ACTION_VIEW without `<queries>`; narrow catch + application-context Toast; pure `SupportLinks` helper + JVM audit; plain Column and wrapping labels; one static immutable ask. Overruled: Qwen's conditional prayer wording (loses the owner's explicit "especially at Tahajjud" and makes the ask transactional); Qwen's "Discord community" rename and DeepSeek's "Open GitHub to star" rename (labels already name the user's action while forbidding auto-star/auto-join/success claims); DeepSeek's Star-first reorder and Discord-below-group move (breaks the owner's fixed layout; ranking governs support asks only); catch-all `runCatching`/Exception (would mask real defects). No schema, asset, count, navigation, dependency, signing or permission changes; README and open item 17 untouched.

**Amended 2026-12-25 (per-track marks, schema v6 — bugfix).** The single-field decision above was wrong in practice: marking an ayah in the Al-Kahf track overwrote the one shared mark, so main Continue silently lost its pinned resume point (owner-reported after 0.3.0). State schema v6 keeps one mark per track (`endMark` = main, `alKahfEndMark` = Al-Kahf); `setEndMark`/`clearEndMark` touch only their own track's field, `resumeAtEndMark` reads its track's field, and a new cycle clears both. v≤5 blobs migrate their single mark into the field for its stored track. Everything else in this ADR (On-gating, auto-Off on set, never consumed by Continue, highlight-only cue) is unchanged. Qwen's per-track recommendation, overruled in 2026-12-18, is adopted.

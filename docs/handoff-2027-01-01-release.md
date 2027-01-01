# Handoff prompt — Shabgah release day (2027-01-01)

Copy everything below the line into the new session. Owner instruction
for today, given in chat 2027-01-01: "we cut the version put the tag
make the publication today" — that is the consent for this release's
commit/push/tag/GitHub-release. If scope changes beyond the checklist,
stop and ask.

---

You are releasing Shabgah today. Repo: `~/apps/shabgah` (start there),
origin https://github.com/hammer1900/shabgah.git, branch `main`.
Read `AGENTS.md` (app) + `../AGENTS.md` (tiered QA policy + consent
rules) + the tail of `docs/state.md` first. Do not re-derive decisions.

## State of the work (all implemented, uncommitted)

Working tree is dirty with the complete, green next-release feature set
(owner-approved after Claude-build + DeepSeek/Qwen-domain grills,
reconciled in `docs/state.md` 2027-01-01 logs; briefs durable at
`docs/grills/2027-01-01-next-release-brief.md`, Khatt research at
`docs/design/khatt-spike-2027-01-01/`):

- **Duas index** replacing the Home `Witr` row, in night order:
  Tahajjud Dua (Bukhari 1120 matn, `DuaText.TAHAJJUD`), Witr Qunoot
  (unchanged text), Laylatul Qadr Dua (owner-verified Ibn Majah 3850
  wording, B). Surah Al-Qadr was built then removed same day — do not
  re-add it.
- **Reference lines** on each dua screen opening an **English-only
  hadith screen** (occasion + translated dua as readable block + note;
  NO Arabic — full hadith behind the `Read on Sunnah.com` external
  button; texts in `domain/HadithText.kt`). Back: hadith -> dua ->
  Duas -> Home.
- **Page guides**: in-flow page-end hairline (mock A, trailing 20dp row
  inside page items, absent on track-last page) + edge rail kept, both
  independently toggleable in Display > Page guides, **both default ON**
  (fresh + v6 migration, owner-confirmed). Tour rail card revised to
  teach both + toggles (force-shown in practice snapshot only).
- **Schema v7** (`showEdgeRail`/`showPageEndMark`; strict-at-v7 decode,
  frozen v6 fixture test). Progress/place/marks untouched by design.
- **Khatt parked** (tested: font-only FAILS on current Indo-Pak text;
  paired text = third shipped copy, not funded). Tanzil is history
  (removed 2026-12-25); shipped sources are Quranpedia Indo-Pak and
  QPC Hafs Uthmani only. Do not reopen either.

Verified already: **101 JVM tests green** (`testDebugUnitTest`),
`assembleDebug` + signed `assembleRelease` green, asset validator OK,
aapt2 shows no INTERNET (only the AndroidX signature permission).
Signed build was pushed to the owner's TECNO and the owner said the
hadith screen is "perfect" (2027-01-01) — that is the device visual
sign-off; his real v5 -> v7 migration on his own data already ran
clean. Current version in tree is still `0.3.1` / versionCode 4.

## Release checklist (Tier 2, in this order)

1. `git status` + skim the diff. Bump `versionCode 4 -> 5`,
   `versionName "0.3.1" -> "0.4.0"` in `app/build.gradle.kts`.
2. Green gate: `./gradlew --no-daemon testDebugUnitTest assembleDebug
   assembleRelease`, `python3 tools/validate_quran_assets.py`,
   aapt2 permissions on the release APK (no INTERNET, no `<queries>`).
   Signer cert must still be SHA-256
   `773330ea4f1dd451a8e6e0d42f1977ccbedb2bf3042eac4acd5ef51ef6c7822a`.
3. Tier 2 emulator gates on the **signed** APK (default x86_64 images,
   `-gpu software`, never ATD): install-over the exact published
   v0.3.1 APK (GitHub asset `shabgah-v0.3.1-release.apk`, SHA-256
   `ff318bdc55ccff2c68d8725321bafead580067cfff2498424301140df305a583`)
   on API 26 (AVD `u26`) and API 36 (AVD `u36`); launch, core flow
   (Continue/tour-or-restore, reader seam+toggles persist, Duas ->
   each dua -> reference -> hadith -> back chains), force-stop/relaunch
   keeps data + guide toggles, changed screens at 320dp/200% font.
   Traps seen 2027-01-01: (a) API 36 System UI ANR dialog on first
   launch — tap Wait (bounds via uiautomator dump); (b) avd `u36`
   repeatedly shut down ~20s after boot while the TECNO TLS device was
   also connected — disconnect the phone from adb first, pin
   `-s emulator-5554` on every command, and check the emulator log
   before concluding anything; (c) emulator screenshots are fine for
   store/demo captures only (crop top 140px on 1080-wide, never keep
   status/nav bars; demo data only — never screenshot a real record).
4. Refresh `docs/images/01-home.png` if it still shows the old `Witr`
   row label (it does — Home row now reads `Duas`): demo-data emulator
   capture, cropped, per `docs/images/README.md`. Other shots only if
   visibly changed (reader seam line is 1dp; Display sheet gained a
   section but is not in the set).
5. Write `docs/releases/v0.4.0.md` (max 15 lines: version, implementation
   + record commits, APK SHA-256 + size, Tier 2, what ran, result,
   anything skipped). Commit the implementation (incl. version bump +
   screenshot), then commit the release record — the RECORD commit is
   the tag target (same pattern as v0.3.0/v0.3.1).
6. Tag and publish (owner consent given 2027-01-01):
   `git tag -a v0.4.0 -m "Shabgah 0.4.0"`, push `main`, push the single
   tag by name (`git push origin v0.4.0`; NEVER `git push --tags`),
   then `gh release create v0.4.0` with asset
   `shabgah-v0.4.0-release.apk` (rename the built release APK) and
   notes from the record. Verify asset SHA-256 matches the record.
7. Close GitHub issues #1 (page guides) and #2 (duas, as revised) with
   a comment linking the v0.4.0 release. **No Orion or Zapstore
   action**: both track the newest GitHub release automatically
   (Zapstore live since 2026-12-27, indexer-managed). Do not open
   store issues/clients.
8. If you touch the TECNO: phone hygiene first (record
   `accessibility_button_targets`/mode, clear the Daltonizer target,
   confirm `accessibility_display_daltonizer_enabled=0`; raise
   `screen_off_timeout` only while unlocked/face-up) and restore
   exactly afterwards (`Daltonizer` target, mode 1, timeout 30000).
   Phone was at 14% battery on the evening of 2027-01-01 — check
   charge before any long session. Full steps: `../phone-access.md`.

## Hard rules that still apply

- Release order: signed build -> verify -> record -> tag -> publish.
  Tag immutable once pushed; never reuse versionCode 4.
- No new permissions/deps/minSdk changes in this release (already none).
- TalkBack is not a gate; make no accessibility claim anywhere.
- Never commit/paste keystore, `.env` or signing values. Public repo:
  no LAN IPs, phone numbers, or real-record screenshots in commits.
- GPL-3.0-or-later is the licence (root `LICENSE`); bundled third-party
  notices stay as-is.

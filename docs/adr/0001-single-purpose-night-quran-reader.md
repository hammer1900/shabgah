# Single-purpose offline night Quran reader

We build an offline Android app for one moment: reciting the Quran during
Tahajjud and finishing with Witr. The app opens to one dominant Continue
action, reads a fitted 15-line Madani page, turns continuously across Juz,
resumes from a Place browsing cannot overwrite, keeps Witr Qunoot one tap
away, and records pages and ayat quietly. Arabic only; no translation,
transliteration, tafsir, audio, accounts, network, ads, notifications or
gamification in V1.

The test for every screen element: would the person praying at 3am with the
lights off touch it tonight? If not, it stays out, or lives on a separate
screen he deliberately opens. The extras the user asked for — Progress, a
khatm plan, Duas, Al-Kahf — exist, but never between him and the page.

**Context.** The user reads Tahajjud nightly and used Ahsanul Bayan only for
mushaf reading, Juz navigation and the Witr dua. Its other features went
unused. Its resume point moved when he scrolled to the end of a Juz to see how
much remained, so he had to bookmark manually; Witr meant switching to a
gallery image; crossing a Juz meant returning to a menu; and the screen was
not built for a dark room.

**Considered options:** a feature-rich Quran app like Ahsanul Bayan, rejected
— it solves the general problem and gets in the way of this nightly ritual;
manual bookmarks, rejected — the user forgets, and Place should save itself;
translation, transliteration and audio, rejected — the user reads Arabic
script and does not want them while praying; Urdu/English meanings on duas,
rejected — he has never read them in years and they are clutter; streaks,
badges and reminders, rejected — worship is not a scoreboard and
notifications add noise and permissions; a light theme, rejected — lights-off
use is the primary context.

**Open at founding:** app name and icon, package id, licence, repo remote,
minSdk (proposed 26), the exact Quran text dataset and Arabic font, and the
final list of non-Witr duas. Name since locked as **Shabgah**; package id
`io.github.hammer1900.shabgah`. See `docs/state.md`.

**Amended 2026-12-17 (ADR 0009).** Witr Qunoot is reached in one tap from the
Home index row `Witr`; it is not a reader top-bar control. The earlier "one
tap from the reader" wording is superseded by the Home-only entry recorded in
ADR 0009 (reader top bar remains `Home`, `Reading mode`, `Display`).

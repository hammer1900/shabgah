# Night-first, with one ribbon that means Place

> **Partially superseded by ADR 0006 (2026-12-15).** The brown palette,
> Ribbon accent, old reader chrome and page-turn rules are replaced
> by ADR 0006's neutral graphite / warm ivory / muted celadon visual system
> and continuous visible-control reader. The app name, icon direction, night
> restraint and no-cliché rules remain. This ADR is kept as history.

We use the visual system from the Claude Stitch pass (stored in
`docs/design/stitch/claude/`), borrowing Qwen's bordered Continue block for
Home. The design is night-first, not a light app with a dark theme.

- Ground is true black `#000000`; raised surface `#15110C`; primary text
  `#C4B08A`; secondary text `#94836A`; page ink `#BFA982`; hairline
  `#2A2318`; button border `#6B5A3E`.
- One accent: the **Ribbon**, madder `#A8714F`, used as a 2px line that marks
  Place and progress only — beside the Place block on Home, as reader
  progress, and as the current/pinned marker in lists. Never decoration.
- Type: Literata for Juz numerals and screen titles, Source Sans 3 for UI
  text, a dedicated Quranic Naskh/Uthmani face for Arabic. No Inter/Roboto as
  the display face; sentence case, no tracked caps.
- One radius (12dp), a 4dp spacing base, 24px side margins on standard
  screens, 16px page margins in the reader, 48dp minimum touch targets.
- One primary button style: dark raised surface, 1px button-border, parchment
  text, 64px tall, 18px semibold. Quiet actions are plain text. No bright
  filled brass button — it is too luminous for a dark room.
- True black is deliberate for the OLED reader and is an explicit exception
  to a generic no-pure-black rule. Page text uses contrast at least 4.5:1 at
  the default dimmer setting; only the reader's own dimmer may lower it.
- Icons are Phosphor-style line icons only where a label cannot do the job.
  No emoji, decorative status dots, close buttons on transient banners,
  card grids, dashboard chrome, eyebrow labels, or meta strings joined by
  middle dots.
- Motion is quiet and functional: a restrained page turn, a brief Juz
  banner, no tilt, bounce, parallax, scroll-jacking or fade-in of every
  section. Respect reduced motion.
- No religious clichés: no mosque silhouettes, crescents, lanterns, prayer
  beads, arabesque wallpaper, geometric Islamic patterns, gold-foil gradients
  or fake calligraphy. The Arabic text is the only ornament.

**Icon.** Not decided. Rejected so far: Claude's parchment page with a hanging
ribbon (primary and "Slot" alternate), Gemini's geometric Sanctuary Threshold,
Stationary Pillar, Station Marker and Open Ring, and an AI-rendered gold
medallion with pseudo-Arabic. The user's current direction is the app name
itself as calligraphy with an open book adjusted creatively at the bottom,
flat and in the locked palette. The name is locked as **Shabgah** (شب گاہ).
That is an explicit exception to the general "no calligraphy" rule for the
mark only; it must use real Urdu letterforms, never image-generated
pseudo-Arabic, and never Quranic text. Final asset waits on icon approval.

**Considered options:** DeepSeek's filled brass primary button, rejected — too
bright for 3am; Qwen's framed, card-like reader, rejected in favour of
Claude's full-bleed page; the user's gold circular reference, rejected as a
copy and unreadable at 48px; a geometric abstract mark, rejected by the user
as cold; calligraphy + book base, chosen as the direction for exploration.

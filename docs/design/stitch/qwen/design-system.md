---
name: "Tahajjud Night-First Design System"
description: "Ascetic, night-first true-black Android design system for Tahajjud, an offline Arabic-only Quran reader for night prayer."
---

## Overview

Tahajjud is an ascetic, night-first, offline-only Android application built for Tahajjud prayer in a dark room. The interface recedes into true black so the screen never casts glare, using warm parchment ink and muted sand tones with subtle brass accents. Every screen holds one clear idea with generous breathing room, zero visual clutter, and no distractions.

## Colors

The palette is strictly nocturnal: true black ground, warm obsidian surface, faint hairline dividers, parchment and sand inks, and restrained brass borders. No blue, purple, pure white, gradients, glassmorphism, or glow effects are permitted anywhere.

- **Ground (`#000000`):** True black OLED canvas for zero-glare night reading.
- **Warm Surface (`#16110A`):** Subtle warm-tinted container fill for primary action blocks and the transition banner.
- **Hairline (`#2A2114`):** Low-contrast warm divider for list separators, the mushaf page frame, and quiet bordered rows.
- **Parchment (`#D6C29A`):** Primary ink for titles, primary labels, and active actions.
- **Muted Sand (`#A18F6E`):** Secondary ink for helper copy, page counts, and quiet navigation rows.
- **Reader Ink (`#C6B085`):** Dedicated ink for Arabic mushaf and dua skeleton bars.
- **Brass (`#B08D4F`):** Used exclusively for 1px borders on primary containers and small accents; never used as a large fill.

```yaml
colors:
  ground: "#000000"
  on-ground: "#D6C29A"
  warm-surface: "#16110A"
  on-warm-surface: "#D6C29A"
  hairline: "#2A2114"
  parchment: "#D6C29A"
  muted-sand: "#A18F6E"
  reader-ink: "#C6B085"
  brass: "#B08D4F"
```

## Typography

One Latin family is used across all UI chrome: **Literata**, set in sentence case with generous leading. Chrome text scales with the system font size, while the mushaf block scales as one fitted unit. Arabic text uses KFGQPC Uthmanic HAFS in production; in all design mockups, Arabic script is represented exclusively as horizontal skeleton bars in `reader-ink`—never real or invented Arabic glyphs.

Icons use **inline SVGs** matching Phosphor line icons at `1.5` stroke weight (`stroke-width="1.5"`). Only two icons exist in the entire system: a back arrow (`arrow-left`) and a sun-dim dimmer icon (`sun-dim`). Do not load Material Symbols or any other icon font.

```yaml
typography:
  display-sm:
    fontFamily: "Literata"
    fontSize: 26px
    fontWeight: 500
    lineHeight: 34px
    letterSpacing: -0.2px
  headline-md:
    fontFamily: "Literata"
    fontSize: 22px
    fontWeight: 500
    lineHeight: 30px
    letterSpacing: 0px
  wordmark:
    fontFamily: "Literata"
    fontSize: 20px
    fontWeight: 500
    lineHeight: 28px
    letterSpacing: 0px
  title-md:
    fontFamily: "Literata"
    fontSize: 17px
    fontWeight: 500
    lineHeight: 24px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Literata"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "Literata"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Literata"
    fontSize: 13px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  label-sm:
    fontFamily: "Literata"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
    letterSpacing: 0.1px
```

## Layout & Spacing

Designed for Android portrait (`390×844`px), offline-first. Outer page margins are `24px` (`page-margin`). All interactive touch targets—buttons, text rows, icon buttons—have a minimum height and width of `48px` (`touch-target`). Vertical rhythm uses generous true-black negative space rather than stacked cards.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 24px
  gutter-xl: 32px
  page-margin: 24px
  touch-target: 48px
  primary-btn: 56px
  row-lg: 60px
  row-xl: 72px
  continue-card: 136px
```

## Elevation & Depth

Flat, zero-shadow nocturnal hierarchy. Depth is communicated solely through `#000000` ground vs. `#16110A` warm surface fills, `1px` `#B08D4F` brass borders for primary actions, and `1px` `#2A2114` hairline borders for secondary structure. Shadows, blurs, glassmorphism, and glows are strictly forbidden.

## Shapes

A single unified corner radius of `12px` applies to all bounded containers: primary buttons, the Friday continue card, the transition banner, the mushaf frame, and the dimmer popover. Skeleton bars representing Arabic lines use pill-rounded ends (`9999px`).

```yaml
rounded:
  DEFAULT: 12px
  md: 12px
  full: 9999px
```

## Motion & Micro-interaction

Motion is quiet and immediate. Page turns slide over `180ms`. The Juz transition banner fades out after `2400ms` (`2.4s`). All motion honours `prefers-reduced-motion: reduce`.

```yaml
motion:
  page-slide:
    duration: 180ms
    delay: 0ms
    timingFunction: ease-out
  banner-fade:
    duration: 300ms
    delay: 2400ms
    timingFunction: ease-out
```

## Voice & Content Strategy

- **Tone:** Quiet, reverent, unadorned, and private. Copy states only what is necessary in calm sentence case.
- **Capitalisation:** Strict sentence case everywhere (never ALL CAPS labels, never title-cased utility strings).
- **Exclusions:** No streaks, badges, charts, percentages, middle-dot metadata strings (`·`), decorative arrows beside list labels, emojis, or buzzwords.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **List** → `@components/list.html` — `list-single`, `list-two-line`, `list-leading-icon`, `list-trailing-action`, `list-interactive`, `list-interactive-2`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`

## Do's and Don'ts

- **Do** use `#000000` true black ground on every screen.
- **Do** draw all Arabic Quran and dua text in mockups as horizontal skeleton bars in `reader-ink` (`#C6B085`) with rounded ends (`9999px`).
- **Do** use inline Phosphor-style SVGs (`1.5` stroke) for ONLY the back arrow and sun-dim dimmer icon.
- **Do** keep every touch target at least `48px` tall/wide and page margins `24px`.
- **Don't** use blue, purple, pure white (`#FFFFFF`), gradients, glassmorphism, shadows, or glow.
- **Don't** include real or fabricated Arabic glyphs, translations, transliterations, audio controls, bottom navigation, tabs, settings, search, share, or decorative imagery (mosques, lanterns, crescents, arabesques).

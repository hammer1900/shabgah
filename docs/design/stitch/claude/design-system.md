---
name: "Tahajjud"
description: "An ultra-low-light, distraction-free editorial design system for an offline Android Quran night-prayer reader that feels like a printed book in a dark room."
---

## Overview

Tahajjud is designed for reciting the Quran during night prayer (Qiyam al-Layl) in a dark room. The interface is nearly empty, warm, and still—like a printed mushaf page resting under very low candlelight. Every surface is true black (`#000000`) to prevent OLED glare and halation, while warm parchment-toned inks (`#C4B08A`, `#94836A`, `#BFA982`) preserve night vision without pure white or cool hues.

- **Brand personality:** Quiet, reverent, unhurried, and editorial.
- **Target audience:** Returning night-prayer readers on Android phones (390×844 portrait) who want zero distraction.
- **Design style:** Ultra-minimal dark editorial—flat surfaces, hairline dividers, generous negative space, and zero decorative chrome.

## Colors

No other colours are permitted, and pure white (`#FFFFFF`) is strictly forbidden. All text and UI elements use warm parchment and bronze tones against true black (`#000000`) or raised warm-black (`#15110C`).

- **Background (`#000000`):** True black canvas for all screens.
- **Raised Surface (`#15110C`):** Subtle warm elevation used only for the Friday Surah Al-Kahf card, the Juz transition banner, and the primary button fill.
- **Primary Text (`#C4B08A`):** Warm parchment ink for titles, primary labels, and active states.
- **Secondary Text (`#94836A`):** Muted warm umber for metadata, navigation links, and supporting lines.
- **Page Ink (`#BFA982`):** Used at 55% opacity for right-to-left Arabic skeleton lines and small open verse-end rings.
- **Ribbon Accent (`#A8714F`):** Reserved exclusively for the 2px line marking the reader's place and Juz progress.
- **Hairlines (`#2A2318`):** 1px structural dividers between list rows and sections.
- **Button Border (`#6B5A3E`):** 1px border around the primary button.

```yaml
colors:
  background: "#000000"
  on-background: "#C4B08A"
  surface: "#15110C"
  on-surface: "#C4B08A"
  text-secondary: "#94836A"
  page-ink: "#BFA982"
  ribbon: "#A8714F"
  hairline: "#2A2318"
  button-border: "#6B5A3E"
```

## Typography

Two fonts carry the entire hierarchy: **Literata** (regular, 400) for large numerals and titles, and **Source Sans 3** (regular 400 and semibold 600) for all interface text, controls, and secondary lines. Always use sentence case—never tracked capitals or all-caps labels. Generous line height keeps every screen calm and readable in low light.

Icons: Phosphor Light

```yaml
typography:
  display-lg:
    fontFamily: "Literata"
    fontSize: 56px
    fontWeight: 400
    lineHeight: 64px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Literata"
    fontSize: 32px
    fontWeight: 400
    lineHeight: 40px
    letterSpacing: -0.25px
  display-md:
    fontFamily: "Literata"
    fontSize: 40px
    fontWeight: 400
    lineHeight: 48px
    letterSpacing: -0.25px
  display-md-mobile:
    fontFamily: "Literata"
    fontSize: 32px
    fontWeight: 400
    lineHeight: 40px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Literata"
    fontSize: 28px
    fontWeight: 400
    lineHeight: 36px
    letterSpacing: 0px
  headline-md:
    fontFamily: "Literata"
    fontSize: 22px
    fontWeight: 400
    lineHeight: 30px
    letterSpacing: 0px
  headline-sm:
    fontFamily: "Literata"
    fontSize: 20px
    fontWeight: 400
    lineHeight: 28px
    letterSpacing: 0px
  button-lg:
    fontFamily: "Source Sans 3"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Source Sans 3"
    fontSize: 18px
    fontWeight: 400
    lineHeight: 28px
    letterSpacing: 0px
  body-md:
    fontFamily: "Source Sans 3"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Source Sans 3"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
```

## Layout & Spacing

Designed strictly for Android phone portrait (`390×844`) on a 4px base grid with 24px side margins on standard screens and 16px side margins on the mushaf reader page. Every interactive touch target is at least 48px tall so it can be tapped reliably in the dark.

```yaml
spacing:
  xs: 4px
  sm: 8px
  md: 12px
  lg: 16px
  xl: 24px
  2xl: 32px
  3xl: 48px
  4xl: 64px
```

## Elevation & Depth

No shadows, no gradients, no glassmorphism, and no blur effects. Hierarchy is expressed purely through true-black negative space, the single raised surface (`#15110C`), and 1px hairlines (`#2A2318`).

## Shapes

One corner radius across the entire system: `12px`, applied to the primary button, the Friday card, and the Juz transition banner. Arabic skeleton segments use pill-rounded ends (`9999px`), and verse-end markers are small open rings.

```yaml
rounded:
  DEFAULT: 12px
  md: 12px
  full: 9999px
```

## Motion & Micro-interaction

Motion is near-still. Page turns and screen transitions use brief, quiet opacity fades (`150ms`) with zero bounce, zero parallax, and zero looping animations.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  page-turn:
    duration: 180ms
    delay: 0ms
    timingFunction: ease-in-out
```

## Voice & Content Strategy

- **Tone of voice:** Calm, factual, unhurried, and free of motivational fluff, streaks, or celebratory copy.
- **Capitalisation:** Sentence case everywhere (e.g., `"Back to page"`, `"Beginning the night prayer"`, `"Juz 4 complete"`). Never tracked capitals.
- **Arabic placeholder rule:** Never render Arabic letters, scripture, or prayer text. Represent all Arabic text as right-to-left rounded horizontal skeleton segments in `#BFA982` at 55% opacity with varied word-like widths.
- **Exclusions:** No translations, audio controls, settings, search, tab bars, floating buttons, charts, rings, badges, streaks, emoji, or decorative Islamic motifs.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **List** → `@components/list.html` — `list-single`, `list-two-line`, `list-leading-icon`, `list-trailing-action`, `list-interactive`, `list-interactive-2`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`

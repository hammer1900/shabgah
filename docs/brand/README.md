# Shabgah brand assets

- `shabgah-concept-3.svg` / `.vectorcraft` / `-preview.png` — final Concept 3 launcher icon: the ivory page-form mark on a `#090909` night tile.
- `readme-hero.html` → `readme-hero.png` — 1280×540 README title banner (logo mark, wordmark, slogan).
- `social-preview.html` → `social-preview.png` — 1280×640 GitHub social preview card.

Slogan: **A quiet light for the night.**

## Regenerate the repo cards

Run from this folder with Chrome/Chromium and a local file URL:

```sh
chrome --headless=new --no-sandbox --disable-gpu --hide-scrollbars \
  --force-device-scale-factor=1 --window-size=1280,540 --virtual-time-budget=3000 \
  --screenshot="$PWD/readme-hero.png" "file://$PWD/readme-hero.html"

chrome --headless=new --no-sandbox --disable-gpu --hide-scrollbars \
  --force-device-scale-factor=1 --window-size=1280,640 --virtual-time-budget=3000 \
  --screenshot="$PWD/social-preview.png" "file://$PWD/social-preview.html"
```

Both cards use the app's own Literata and Source Sans 3 fonts and
screenshots from `docs/images/`.

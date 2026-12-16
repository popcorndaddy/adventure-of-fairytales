# Adventure Book, Phase 1 (the look): Implementation Plan

> **Status (16 Dec 2026):** SUPERSEDED with `2026-12-06-adventure-book-design.md`: the book was built in the shared book style instead. On the list of replaced designs to delete, waiting for Colten's yes (board #202).

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Produce original book art (cover, parchment spread, ribbon tabs, ornaments), shippable fonts, and five full-size mock-up screens built from the book's real text, for the user to approve before any game code is written.

**Architecture:**
- A Python art kit in `tools/book_art/` generates every texture procedurally at 2× texel density.
- A small layout engine (markup parser, word wrap, paginator) renders real entries into mock-ups at true Minecraft GUI scale.
- The layout engine doubles as the reference the Java screen must match in Phase 2, so its rules are pinned by tests now.

**Tech Stack:** Python 3, Pillow 12, pytest; fonts from `google/fonts` on GitHub (OFL); vanilla item textures from `/home/claude/gk_tc/moj/mc-moj.jar`.

**Spec:** `docs/superpowers/specs/2026-12-06-adventure-book-design.md`

## Global Constraints

- **No copied art.** Book of Dragons is All Rights Reserved; nothing from its jar is used.
- **Fonts:** OFL or CC0 only. Each font's licence text goes in `tools/book_art/fonts/` and later into the jar.
- **No game changes in Phase 1.** Nothing is installed on the PC; nothing touches structures.
- **Book content is read-only.** The source is `overrides/patchouli_books/adventure_book/` (book.json) and `overrides/kubejs/assets/patchouli/patchouli_books/adventure_book/en_us/` (or wherever `install_adventure_book.js` shows the entries live). No content is edited.
- **Page geometry, decided here and pinned by tests:**
  - spread: 292×180 GUI px (two pages of 146×180) in a 316×204 cover;
  - text box per page: 118×150, inset 14 from the outer edge and 14 from the gutter;
  - line height: 10 GUI px.
- **Ribbon tabs:** 16 sections, at most 9 on the right edge and the rest on the left edge, each 12 GUI px tall with a 2 px gap.
- **Mock-ups:** rendered at GUI scale 2 into 1920×1080, plus one at GUI scale 2 into 1366×768.

## Review Focus

1. **Unbreakable long words or item names** wider than the text box: they must hyphen-split, never overflow. *Test:* `test_wrap_splits_overlong_word` in Task 2.
2. **Entries longer than one page:** the overflow continues on the next page and no line is lost. *Test:* `test_paginate_all_real_entries_loses_no_words` in Task 2.
3. **Unknown or malformed markup** (`$(foo)`, an unclosed `$(`): it must render as plain text and be reported, not crash. *Test:* `test_unknown_markup_falls_back` in Task 2.
4. **The smallest common screen** (1366×768 at GUI scale 2): the cover plus the tabs must fit. *Test:* `test_cover_fits_1366x768_scale2` in Task 4.
5. **Contrast:** body text on the darkest parchment must keep a contrast ratio of at least 4.5:1. *Test:* `test_text_contrast_on_parchment` in Task 3.

---

### Task 1: Fonts

**Files:**
- Create: `tools/book_art/fonts/` (font files and OFL texts), `tools/book_art/fontkit.py`
- Test: `tools/book_art/tests/test_fontkit.py`

**Interfaces:**
- Produces:
  - `load(role: str, gui_px: int) -> ImageFont.FreeTypeFont`, where role is `"body"`, `"hand"` or `"title"`;
  - `measure(text: str, role: str) -> int`, the width in GUI px at line height 10.

- [ ] **Step 1: Fetch the fonts.**
  - Run `git clone --depth 1 --filter=blob:none --sparse https://github.com/google/fonts /tmp/gfonts`, then sparse-checkout `ofl/imfellenglish`, `ofl/homemadeapple` (check the licence; take it only if OFL), `ofl/kalam`, `ofl/cinzeldecorative`.
  - Use **IM Fell English** for body, a hand face for letters (Homemade Apple if OFL, else Kalam), and **Cinzel Decorative** for titles.
  - Copy the font files and each `OFL.txt` into `tools/book_art/fonts/`.
  - Expected: the files exist and each licence file says "SIL Open Font License".
- [ ] **Step 2: Write the failing tests.**
  - `test_roles_load`: all three roles load at 10 px.
  - `test_measure_monotonic`: `measure("ab") > measure("a")` for each role.
- [ ] **Step 3: Run** `python3 -m pytest tools/book_art/tests/test_fontkit.py`. Expected: FAIL (no module).
- [ ] **Step 4: Implement `fontkit.py`.** Fonts are rendered at 2× (20 px for a 10 px line), matching the 2× texel art.
- [ ] **Step 5: Run the tests.** Expected: PASS.
- [ ] **Step 6: Commit.**

### Task 2: Markup parser, wrap, paginate

**Files:**
- Create: `tools/book_art/layout.py`
- Test: `tools/book_art/tests/test_layout.py`

**Interfaces:**
- Consumes: `fontkit.measure`.
- Produces:
  - `parse(text: str) -> list[Run]`, where `Run(text: str, style: set[str], color: str|None, link: str|None)`;
  - `wrap(runs, width: int, role: str) -> list[list[Run]]`;
  - `paginate(entry: dict, width=118, lines_per_page=15) -> list[Page]`, where `Page(kind: str, lines: list, data: dict)` and `kind` is one of `text`, `spotlight`, `crafting`, `mixer`;
  - `load_book(root: Path) -> Book`, where `Book(categories: list[dict], entries: dict[str, dict])`.

- [ ] **Step 1: Write the failing tests.**
  - `test_parse_tokens`: `"a$(br2)$(l)b$()$(l:world/x)c$()"` gives runs `a`, newline×2, `b` with style `{"bold_link"}`, and `c` with `link == "world/x"`.
  - `test_unknown_markup_falls_back`: `"x$(foo)y"` gives text `"x$(foo)y"`; `"x$(y"` gives text `"x$(y"`; and `parse.warnings` is non-empty.
  - `test_wrap_splits_overlong_word`: no line is wider than 118 for `"Supercalifragilisticexpialidocious" * 3`.
  - `test_paginate_all_real_entries_loses_no_words`: for all 102 entries, the words in equal the words out.
  - `test_page_kinds_cover_book`: the set of page kinds is within `{"text", "spotlight", "crafting", "mixer"}`.
- [ ] **Step 2: Run them.** Expected: FAIL.
- [ ] **Step 3: Implement `layout.py`.**
  - Supported tokens: `br`, `br2`, `l`, `l:…`, `item`, `thing`, `li`, `#RRGGBB`, `()`.
  - Spotlight and crafting pages take the first 7 lines for their art box and put text below it.
- [ ] **Step 4: Run the tests.** Expected: PASS.
- [ ] **Step 5: Commit.**

### Task 3: Textures

**Files:**
- Create: `tools/book_art/textures.py`, outputting to `dev/adventure_book/textures/`
- Test: `tools/book_art/tests/test_textures.py`

**Interfaces:**
- Produces these PNGs at 2× density:
  - `cover.png` (632×408);
  - `spread.png` (584×360);
  - `ribbon_<n>.png` (one per section colour, 40×24);
  - `ornaments.png` (drop-cap frame, divider, wax seal, corner, page arrows, back);
  - `PALETTE: dict[str, tuple]`.

- [ ] **Step 1: Write the failing tests.**
  - `test_sizes`: each output has the exact dimensions above.
  - `test_deterministic`: same seed gives byte-identical files.
  - `test_text_contrast_on_parchment`: the contrast between `PALETTE["ink"]` and the darkest 5% of `spread.png` pixels inside the text boxes is at least 4.5.
- [ ] **Step 2: Run them.** Expected: FAIL.
- [ ] **Step 3: Implement.**
  - **Cover:** oxblood leather (Perlin grain plus tooling), a blind-tooled double border, brass corner caps, five raised spine bands.
  - **Spread:** a warm parchment base with fibre noise, foxing spots, darkened edges, a gutter shadow and stitch holes.
  - **Ribbons:** silk with a highlight stripe and a forked end.
  - **Ornaments:** hand-built shapes.
  - Fixed seed 1347.
- [ ] **Step 4: Run the tests.** Expected: PASS.
- [ ] **Step 5: Commit.**

### Task 4: Mock-up renderer and the five screens

**Files:**
- Create: `tools/book_art/mockup.py`, outputting to `dev/adventure_book/preview/{cover,contents,guide,letter,recipe,small_1366}.png`
- Test: `tools/book_art/tests/test_mockup.py`

**Interfaces:**
- Consumes: `fontkit`, `layout.load_book`, `layout.paginate`, the texture files, and item icons pulled from `mc-moj.jar` (`assets/minecraft/textures/item|block`).
- Produces: `render(screen: str, size=(1920,1080), gui_scale=2) -> Image`, where `screen` is one of `cover`, `contents`, `guide`, `letter`, `recipe`.

- [ ] **Step 1: Write the failing tests.**
  - `test_cover_fits_1366x768_scale2`: the cover plus the tabs' bounding box lies inside 1366×768 at scale 2.
  - `test_all_screens_render`: every screen returns an image of the requested size.
- [ ] **Step 2: Run them.** Expected: FAIL.
- [ ] **Step 3: Implement the screens.** The background is a darkened, blurred in-game frame taken from the trailer shots.
  - **Cover:** the closed book with the "Adventure Book" lettered title.
  - **Contents:** the left page lists the 16 sections with icons; the right page is "Continue reading"; the ribbons hang on the edges and one is hovered.
  - **Guide:** a real entry from `world`, with a drop cap.
  - **Letter:** the `notes/night` entry in the hand face, with a wax seal.
  - **Recipe:** a real crafting entry with the grid, the icons and a hovered tooltip.
- [ ] **Step 4: Run the tests.** Expected: PASS.
- [ ] **Step 5: Look at every preview at full size.** Fix anything that reads as flat, muddy, misaligned or "Patchouli". Repeat until each holds up next to the bar the user set.
- [ ] **Step 6: Commit and push. Send the six previews to the user and wait for approval.** Phase 2 gets its own plan once the look is approved.

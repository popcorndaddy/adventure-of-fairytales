# How our books and their tab icons are built

Status: standard (always applies). Written by Claude Duet, 28 Dec 2026, at the owner's request ("make sure you push all
the instructions as well, the way the icons and books are supposed to be built and designed, because I'm going to get
it to do the same thing to the other books").

This is the working guide for every book in the pack: the Mystical Bees Field Guide, the Adventure Book, the Book of
Creatures, the Artificer's Journal (Storage and Industry) and any later one. The design and its history are in
`docs/superpowers/specs/2026-12-12-aof-book-style.md`; this file says how to do the work. Read also
`docs/writing-standard.md` (text) and `docs/art/style-guide.md` (pixel art).

## 1. The owner's rules for books

- Every book is in the Book of Creatures style: the pixel book with hand-drawn tab slips, the "Aa" font switch, a
  slanted vanilla-shaped item icon in the book's own colours, no cover (it opens straight to its first page).
- Wording and layout match vanilla and the big mods' guides (Patchouli books, Create's Ponder text, Mystical
  Agriculture's guide): plain, informational English that flows. Never fake old English, even though the pack is
  medieval. Story chapters stay as story and say so.
- Multiblocks get a hologram page with the eye button, so the player can place the outline in the world. Use it
  wherever a book has a build.
- Every tab has its own hand-drawn icon. A blank slip is unfinished work.
- Visual work (icons, item marks, page art) is previewed to the owner and waits for approval.

## 2. Where each book lives

| Book | Pages (Patchouli json) | Theme and sheet written by |
|---|---|---|
| Mystical Bees Field Guide | `mysticalbees-mod/res/assets/mysticalbees/patchouli_books/field_guide/en_us` | `tools/book_style/export_assets.py` |
| Adventure Book | `overrides/patchouli_books/adventure_book`, written by `tools/fairy_book.py`: edit that, then run `tools/adventure_book.sh` | `tools/book_style/export_assets.py` |
| Artificer's Journal | `industry-mod/res/assets/aof_industry/patchouli_books/artificers_journal/en_us` (the json is the source of truth) | `tools/book_style/export_assets.py` |
| Book of Creatures | built by `tools/creature_book` | `tools/creature_book/export_assets.py` |

The screen is our own (`books-lib/src/com/aof/books/BookScreen.java`, with a copy in each of `mysticalbees-mod`, `buddies-mod` and
`industry-mod` under `books/`; change all of them together). It reads the Patchouli json directly: `categories/`, `entries/`, `templates/`. Each category is one tab.

## 3. Writing pages

- One category per tab, `sortnum` sets the order. An entry's file path is its link id
  (`$(l:<namespace>:<folder>/<file>)text$(/l)`), so an entry may sit in a folder that isn't its category.
- Page types the screen draws: `patchouli:text`, `spotlight`, `crafting` (recipe ids), `smithing`, `entity`,
  `multiblock` (with `"enable_visualize": true` for the eye), `image`, and the book's own templates (the Field Guide has
  `infusion`, `centrifuge`, `breeding`). Pages can carry `"advancement"` to stay hidden until it is earned.
- Markup: `$(bold)`, `$(li)` for a list line, `$(br2)` for a paragraph break, `$(item)` for an item name, `$(l:...)` links.
- Keep a text page to what fits (about 8 short lines at the default font). Split long text over two pages, the second
  titled as a continuation ("More Charms").
- A multiblock page needs every block with its real block state (for example `shrine_core[half=lower]`), and its
  pattern lists layers top to bottom, each layer as rows of the same width, with `0` marking the centre.
- After editing, run the link check (section 6). Never regenerate a book from an older generator script: the json is
  the source of truth once a book has been edited by hand.

## 4. Tab icons

Icons are drawn by hand as pixel grids in `tools/book_style/tab_icons.py`. Each book has one dictionary (`BEES_BOOK`,
`ADVENTURE`, `CREATURES`, `JOURNAL`) that maps a **category id** (the category's file name) to an icon.

An icon is a grid plus a colour map:

```python
SEED_SACK = ("""
....OOO....
...OHFSO...
""", {"O": (120, 92, 60), "S": (196, 164, 118), "F": (240, 224, 188), "H": (252, 244, 222)})
```

`.` is clear; each other letter is a colour. `sprites.draw()` turns it into an image at 1 texel per GUI pixel.

Rules (measured against the approved Book of Creatures and Field Guide tabs):

- **Size:** at most 13 px wide and 14 px tall. Slips are 18 px apart, so larger icons touch their neighbours.
- **Colours:** 3 to 6 per icon. The outline is the material's own darkest shade, never pure black (a dark inside, like a
  chest's, can be near black). Light comes from the top left: highlight top left, shadow bottom right.
- **Shape:** one bold silhouette that reads at GUI scale 2. No thin detail, no text, no lettering.
- **Meaning:** show the chapter's own subject, drawn from the mod's own items where it can (the Journal's Getting
  Started tab is its Artificer's Hammer, made smaller). Books share an icon when they mean the same thing (the paw for
  creatures, the horned skull for bosses, the bee for bees), so a player learns it once.
- **Care:** every detail must make sense for what it is, evenly spaced and on purpose. Redraw from scratch rather than
  patching a rejected icon.

### Adding icons

1. Add the grid to `tab_icons.py` and its category id to the book's dictionary.
2. Preview: `python3 tools/book_style/tab_icons.py /tmp/tabs` writes each book's icons on a gray sheet at 8x zoom.
   For the icons on the real slips, `BOOK_ART=$PWD python3 tools/book_style/mockup.py /tmp/out` draws the book.
   Check at true size and at GUI scale 2 next to the existing icons.
3. Send the owner a preview and wait for approval.
4. Export: `BOOK_ART=$PWD python3 tools/book_style/export_assets.py`. It rewrites, for every book, the sheet
   (`textures/gui/books/<book>.png`: the book, slip, arrows, buttons and a row of tab icons), the theme
   (`aof_books/<book>.json`, which maps category ids to icon spots on the sheet) and the item icon. Run
   `tools/creature_book/export_assets.py` first if the shared fonts are missing.
5. Run the link check, `tools/ci/run_checks.py`, commit and push.

A category with no entry in the book's icon dictionary draws a blank slip. If a category is renamed, rename its key.

## 5. Limits of the screen

- **18 tabs at most** (`BookScreen.tabCount`): nine down the right edge, then nine down the left (a theme with
  `tabSpread` splits them in half instead). A 19th category is not shown. Fold a small chapter into a bigger one instead (the Field Guide keeps its Bumblezone pages in New Bees).
- The sheet's icon row starts at x 256, y 40 and wraps every 256 px, 16 px down, so there is room for about 60 icons.

## 6. Checks before a book ships

- `python3 tools/book_style/link_check.py <book en_us dir> <mod res dir> <namespace>`: every link, recipe and item id
  resolves, no category is missing or empty, at most 18 tabs.
- `python3 tools/ci/run_checks.py`.
- In game (owner's PC, ask first): open every tab, press the eye on each multiblock page, switch Aa both ways.

## 7. The Field Guide's icons (28 Dec 2026)

All 18 chapters have an icon. The five sets are one family of elements: bolt, flame, snowflake, leaf and purple skull.

## 8. How the screen lays a page out (28 Dec 2026)

- **Fonts:** headings in Literata 10.5 (`font/book_hand.json`), text in Literata, bold in its own face (`book_bold.json`), never the
  game's smeared bold. The Aa button switches every book, the Book of Creatures included, to the Minecraft font.
- **Titles stay with what they title.** A heading never sits alone at the foot of a page, and a short caption stays under its picture.
- **Long text wraps,** headings, guide buttons and material names included. A few lines left over on a last page make the entry
  close up a little so they fit.
- **Links:** `$(item)Name$()` finds its target by itself: an entry or chapter of that name, else the item, whose recipe opens. A name
  with no target is plain text, so whatever looks like a link is one. Clicking any item picture opens its recipe.
- **Creatures** are measured by their visible pixels and fitted to the frame. One with its wings spread flat is shown from above.
- **Items by tag:** `tag:namespace:name`, as Patchouli writes it. `#namespace:name` stops Patchouli from loading the book.
- **Item counts** have a dark edge, because plain white is lost on the page.

# One book style for every AOF book

> **Status (16 Dec 2026):** IMPLEMENTED and RELEASED: the shared book screen shipped in pack 1.24.0. The line below saying nothing is built is out of date. Not VERIFIED IN-GAME.

Date: 2026-12-12. Status: **previews for approval, nothing built in Java yet.**

Owner's ask (Dec 12): "i actually want all of my books styled like this one. my adventure book (which needs to be
finished anyways) and my mystical bees book as well." Later the Storage and Industry book gets "the same respect".
The Mystical Bees eye button that shows a multiblock as a 3D hologram: "I ABSOLUTELY LOVE that feature and it 10000%
needs to be explored and used in more ways especially the storage and industry one, since it will have many multi
block structures."

## What every book shares

Taken from the approved Book of Creatures (tools/creature_book):

- The pixel book: leather boards, gilt corners, page block, ribbon, torn paper panels, quill-ruled headings in
  Apollo's hand.
- Hand-drawn side tabs (torn parchment slips), nine down the right edge, the rest down the left. The open chapter's
  slip sticks out; hovering one names it. Slips sit **18 px apart** and icons are at most 13x14 px, so neighbouring
  icons never touch (owner, Dec 12: some were "extremely close and touching"). Icons are redrawn from scratch when
  they don't read at GUI scale 2: Apollo's Notes is a sealed letter, Tinkers and Create a brass cog, The End a green
  eye, Cultivars a seed sack; the dragon, paw and bee were redrawn too.
- **Plain, informational wording** (owner, Dec 12, standard for all work: "just because it is a medieval modpack
  does not mean everything needs to be worded or described as such. it is an informational book, it needs to be
  treated as such"). Say what a thing does and how to get it, in everyday words. Story chapters (Apollo's letters,
  the Chronicle) stay as story and are labelled as such.
- **No cover.** Right-clicking a book opens it straight to its main page (owner, Dec 12: "the click to open and
  front cover page of each book can be removed").
- **Literata** is the reading font by default (OFL, instanced at weight 430 and optical size 9 for small screen
  text, in `tools/book_style/fonts`). The owner found IM Fell English "extremely difficult to read"; Literata won a
  side-by-side check at GUI scale 2 and 3 against IM Fell, Alegreya, Cardo, Crimson Pro, EB Garamond, Lora and
  Merriweather. The **Aa** switch at the foot of the right page swaps to the Minecraft pixel font. Headings stay
  hand-lettered, and small stamps ("Befriended") stay in the pixel font, either way. Saved per player.
- **Nothing overlaps.** Tooltips draw on a top layer above models and pictures; text stops above the folio and the
  arrows and carries on to the next spread; stamps sit where the creature or build isn't.
- An inventory and in-hand icon with the vanilla book's slanted shape, in the book's own colours, with its own mark.
- **The hologram page** (new, below).

## What each book keeps

A theme is only colours, tab icons and an item mark (the cover emblems below now live only on the item). Paper and ink are shared, so the books read like
one writer's shelf.

| Book | Leather | Gilt | Accent ink | Emblem | Item mark |
|---|---|---|---|---|---|
| Adventure Book | oxblood red | brass | red | (none; the old crown went with the old story) | gilt star (owner, 27 Dec: "i like it so keep it") |
| Book of Creatures | field green | brass | red | gilt paw | gilt paw |
| Mystical Bees Field Guide | storm slate | honey | storm blue | honeycomb cell struck by a bolt | honeycomb with a cyan spark |
| Storage and Industry | to design with the mod | | | | |

## The hologram page (multiblocks)

Today the Field Guide's Cross Stake page uses Patchouli's multiblock page with `enable_visualize`. We keep that
feeling and make it a first-class part of the style:

- A torn panel with the build drawn from the real blocks, turning slowly; drag to spin it.
- The **eye** button in the panel's corner: pressed, the build hangs in the world where you're looking; press again
  to hide. Same as now.
- A **layer stepper** under the picture ("Layer 2 of 3"): step through the build one layer at a time; layers above
  are drawn faint. The in-world ghost follows the same layer.
- **You'll need**: every block in the build with have/need counted from your inventory, a tick when you have enough.
- **No how-to text.** The eye and the list say how to build it; the page keeps at most one line about what the build
  is (owner, Dec 12: "you dont need the extremely simplified directions on stuff").

Ideas for richer uses, for the owner to pick from:

1. **Build check in the world.** Placed blocks turn solid, missing ones stay ghosted, a wrong block glows red, and a
   line over the hotbar counts what's left ("33 of 51 placed, 1 wrong block"). See `hologram_in_world.png`.
2. **Turn and mirror before you anchor.** Rotate the ghost with the scroll wheel, then lock it to the ground.
3. **Upgrade ghosts.** For a build that grows in tiers, show only the blocks the next tier adds, on top of the build
   you already have. Made for Storage and Industry's big multiblocks.
4. **Labelled parts.** Hover a block in the panel to see what it does: "Controller", "Fuel goes here", "Output".
5. **Build-order playback.** The panel assembles itself block by block, the way you'd build it.
6. **Room check.** Before you anchor, blocks that would clip into terrain show red, so you know where it fits.
7. **Shared ghosts.** In co-op, a ghost one player anchors is visible to their party.
8. **Vanilla builds in the Adventure Book.** Waking the Wither (the T of soul sand and three skulls, ties into the
   Wither boss page), Nether portal, beacon pyramid, conduit, iron golem. See `adventure_hologram.png`.

## How it gets built (proposal, needs the owner's yes)

- **One small shared library, `aof_books`,** holding the screen, theme loading, the Aa switch, tabs, the hologram page
  and the in-world ghost renderer. It ships **inside** each mod's jar (jar-in-jar), so Mystical Bees and Storage and
  Industry stay standalone and nobody installs an extra mod.
- Each book is data: its Patchouli-style entry files plus a `theme.json` (colours, emblem, tab icons, item model).
  So the Mystical Bees redo can change everything inside the mod and the book still looks right.
- The hologram uses our own renderer. Patchouli's multiblock API (`PatchouliAPI.showMultiblock`, `makeMultiblock`)
  stays usable while we build ours, and old pages keep working.
- The Adventure Book follows the Dec 6 plan (`2026-12-06-adventure-book-design.md`): our own screen reading the
  existing entry files, with Patchouli as the fallback.

## What the Adventure Book still needs

1. The book screen itself: the Dec 6 phases 2 to 6 were never built (text pages, item and recipe pages, the seal and
   page animations, boss pages with the live boss and the Elderwyn map, release).
2. Its own item model (drawn today); it is still Patchouli's stock purple book.
3. Hand-drawn tab icons for all 17 chapters (drawn today) and the Aa switch.
4. The "Storage and Industry" chapter describes the design that was erased on Dec 8; it should point to the new
   mod's own book once that exists.
5. The Creatures chapter is thin; it should point to the Book of Creatures.
6. Our own content isn't in the book yet: Ancient Gatekeeper, Withered Sentinel, Gate Knight, Cave Dweller, Leafy
   Traveler (taming and the staff) and the Book of Dragons mod (only Ice and Fire is covered).
7. The Hollow lore hooks (future story work).

## Files

- `tools/book_style/tab_icons.py`: 27 hand-drawn tab icons (17 Adventure, 7 Field Guide, 3 shared with Creatures).
- `tools/book_style/item_icon.py`: the slanted book icon with per-book themes (Creatures output unchanged).
- `tools/book_style/blocks.py`: draws a multiblock from real block-model JSON, solid or as a ghost.
- `tools/book_style/mockup.py`: the preview screens. `BOOK_ART=<repo> TEX=<vanilla textures dir> python3
  tools/book_style/mockup.py dev/book_style/preview`. Vanilla and Mystical Agriculture textures are used for the
  previews only and are not in the repo.
- `dev/book_style/preview/`: the previews.

Book of Creatures (Dec 12, second round): cover screen and cover texture removed, Literata fonts and `book.json`
regenerated by `tools/creature_book/export_assets.py`, `readableFont` defaults to true, stamps in the vanilla font,
the Befriended stamp moved to the card's bottom corner. Java in `buddies-mod/src-pending` is uncompiled.

Untested in game: none of the Java has been compiled or run yet.

## Round 4 (Dec 13): the books built in game code ("Build them")

The Adventure Book and the Mystical Bees Field Guide now open in our own book screen instead of Patchouli's, and
the Book of Creatures is part of the Buddies build. **None of this has been compiled or run yet**: the cloud can't
download Minecraft or Forge, so the first build and test happen on Colten's PC.

- `books-lib/src/com/aof/books/`: the shared engine (BookModel, Markup, BookTheme, BookPrefs, Stacks, Hooks, Holo,
  BookScreen, BookOpener, BookClient). It reads the Patchouli book files we already have, so the books' content
  stays in one place. Page types: text, spotlight, crafting, smithing, entity, multiblock (3D view, eye button for
  the in-world hologram, layer stepper, "You'll need" checklist), and the Field Guide's breeding, centrifuge and
  infusion templates.
- `tools/book_style/sync_lib.py`: copies the engine into `com.aof.buddies.books` and `com.aof.mysticalbees.books`
  so Mystical Bees stays a standalone mod. Edit `books-lib`, then run it (`--check` reports stale copies).
- `tools/book_style/export_assets.py`: writes each book's GUI sheet (`textures/gui/books/<book>.png`), theme
  (`aof_books/<book>.json`) and slanted item icon and model.
- Right-click: `BookOpener` catches the Patchouli book item and opens ours. `config/aof_books.properties` holds
  `readableFont` (the Aa button, shared by all three books including the Book of Creatures) and `classicBook=true`
  to go back to Patchouli's screen.
- Book of Creatures: `book/` and the mind/mc files it needs (MindSpecies, MindNbt, MindHost, MindBody, Perceiver)
  moved from `src-pending` to `src`; `Books.init(bus)` and the MindSpecies reload listener added in BuddiesMod.
  Nothing adds `MindGoal` to a mob, so creature behaviour is unchanged. Leafy's sorting files stay in src-pending.
- Versions: aof_buddies 1.28.0, mysticalbees 1.2.0.

Known gaps: Patchouli image pages show only their caption; `multiblock_id` pages are logged, not drawn; web links
are ignored; bullet lines don't indent. Method names were checked by hand against 1.20.1 Mojang mappings, so
expect the first PC build to flag a few.

# Hand-off to Main: shared book screen (Duet), 13 Dec 2026

Branch: `claude/project-thread-m7p586` (Duet can only push here). It already contains `creature-mind-integration`
at b82cfe4 (merged, Main's side taken on every conflict), so merging it back brings only the book work.

## What's in it
- `books-lib/src/com/aof/books/`: a shared book screen that reads the existing Patchouli book files. Copies live in
  `buddies-mod/src/com/aof/buddies/books/` and `mysticalbees-mod/src/com/aof/mysticalbees/books/`; edit `books-lib`
  and run `python3 tools/book_style/sync_lib.py` (`--check` reports stale copies).
- The Adventure Book (`patchouli:adventure_book`) and the Mystical Bees Field Guide (`mysticalbees:field_guide`) open
  in it on right-click (`BookOpener`; `AdventureBookClient`, `FieldGuideClient`; lines in `BuddiesMod` and
  `MysticalBees`). `config/aof_books.properties`: `readableFont`, `classicBook=true` falls back to Patchouli.
- Art from `tools/book_style/export_assets.py`: GUI sheets, themes, slanted item icons. The Adventure Book's
  `book.json` model is now `aof_buddies:adventure_book` (installer regenerated).
- The Book of Creatures is untouched (Main's version).
- Versions set by the owner: Buddies 1.31.1, Mystical Bees 1.1.6.

## Not done
- **Never compiled.** Method names were checked by hand against 1.20.1 Mojang mappings; expect a few fixes on the first
  `tools/build_mod.sh` run (see the list in `docs/superpowers/specs/2026-12-12-aof-book-style.md`, round 4).
- Not tested in game. The owner will test it himself after Main builds and installs.
- Known gaps: Patchouli image pages show only their caption; `multiblock_id` pages are logged, not drawn.
- The Adventure Book's content is still being finished on this branch (the owner asked Duet to do it).

## Update, Dec 13 (later): Adventure Book content

Colten approved these, and they are now in the generated book (`overrides/patchouli_books/adventure_book` and
`install_adventure_book.js`):

- Six new pages: Ancient Gatekeeper, Withered Sentinel, The Gate Knight (Bosses), Knights (Villages), Leafy
  Traveler and The Cave Dweller (Creatures), each with the creature drawn at the top. The Gate Knight and Sentinel
  pages say nothing about where they're met or what they drop (Colten: not decided yet). The Cave Dweller keeps a page
  even though his spawning is off.
- 13 chapters instead of 17 (Colten's pick, so the side tabs fit inside the cover with a gap): Storage and Industry
  shows under "Crafting and Machines", Trinkets under "Gear and Trinkets", Dragons under "Creatures and Dragons", The End
  under "Other Realms and the End". Entry folders and ids are unchanged, so links and saved read-state still work.
- Engine: `BookTheme.tabSpread` (theme key `tab_spread`, Adventure Book only) splits the tabs evenly between the two
  edges, spread between y 10 and 174. The Book of Creatures and the Mystical Bees book keep the old layout.

Still not compiled or tried in game. Book of Dragons, Creatures, Storage and Industry, and the live boss pages are next.

## Update, Dec 13 (evening): Book of Dragons pages

Approved by Colten and now in `overrides/patchouli_books/adventure_book` (installer regenerated, `node --check` passes, book_check2 0 problems):

- Five overview pages in the Creatures and Dragons chapter: Tamable Dragons, Finding Dragons, Taming a Dragon, Food and Treasure, Riding and Orders.
- A page per dragon (`dragons/bod_<id>.json`), picture first.

Please check on the PC before release:

- The entity ids. Only `bookofdragons:nightfury` is confirmed. The others were taken from the egg item names: `skrill`, `deadly_nadder`, `monstrous_nightmare`, `hiddeous_zippleback` (the mod's own spelling), `gronckle`, `whispering_death`, `terrible_terror`, `speed_stinger`, `hobgobbler`. A wrong id leaves the picture box empty and logs a warning; it doesn't crash.
- The icon items `bookofdragons:*_egg` and `*_scales` exist in 1.4.2.
- Our book screen draws no caption under a `patchouli:entity`, so the Gatekeeper's drops line isn't shown. The dragon pages put their class line in the body text instead.

Nothing here is compiled or tested in game.

## Update, Dec 13 (evening): Book of Creatures page and story boss pages

Approved by Colten and now in the overrides (installer regenerated, `node --check` passes, book_check2 0 problems):

- `creatures/bookofcreatures`: opens the Creatures and Dragons chapter.
- `bosses/story_p01` to `story_p17`: one page per route boss, in `fairy_lore.ROUTE` order, at the start of the Bosses chapter. Boss in 3D, where to find it, how the fight starts, the eye or Crown piece. Purple eye and Crown terms elsewhere still link to the End pages.

Please check on the PC: that each boss draws in its card (entity ids come from `ROUTE`), and how the Harbinger fight starts (its page only says where it is). Storage and Industry pages wait for #190, as Colten chose. Not compiled or tested in game.

## Map of Elderwyn (approved by Colten Dec 13, 5:34 PM)

New entry `bosses/elderwyn_map`, first in the Bosses chapter: a map across both pages that joins the 17 story bosses
along one road, then a spread of plain text explaining it.

- **Art:** `tools/book_style/elderwyn_map.py` (hand-drawn places and land grid). `python3 tools/book_style/elderwyn_map.py export .`
  writes `buddies-mod/res/assets/aof_buddies/textures/gui/books/elderwyn_map.png` (256 x 256: the unbeaten map at the top
  left, then each place painted in and each red stretch of road). `fairy_book.py` writes the page from the same code.
- **Screen code (new, in books-lib and both synced copies):** `BookScreen.MapPage`. Any page with `places`, `roads` and
  `texture` is drawn as a map across the whole spread (it always starts on a left page). The entry's own header is
  skipped when its first page is a map; the text page after it carries the title. Each place and its stretch of road
  are drawn once `kubejs:fairytale/pXX` is done. Pointing at a place shows its boss and whether it's beaten; clicking
  opens `bosses/story_pXX`. Also new: trailing empty pages are trimmed in `rebuild()`.
- **Patchouli's own screen** sees the page as `patchouli:aof_map` (template `templates/aof_map.json`, the left half of
  the map) so it never meets an unknown page type.
- **Needs from Main:** compile Buddies (and Mystical Bees, which carries the same engine copy), then check in game:
  the map sits above the page arrows and the Aa button, places fill in after a story boss kill, the tooltip, the
  click through to the boss page and back (right-click). Not compiled or tested here.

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

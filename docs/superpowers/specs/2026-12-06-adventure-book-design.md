# Adventure Book: a hand-made book screen

> **Status (16 Dec 2026):** Still in force: `2026-12-12-aof-book-style.md` says the Adventure Book follows this design. Phases 2, 3 and 5 (book screen, item pages, boss pages and the Elderwyn map) are IMPLEMENTED and RELEASED in pack 1.24.0 and 1.25.0. Phase 4 (page and cover animations, page sound, wax seals on unread letters) has not been built. Not VERIFIED IN-GAME. Its phase 1 plan was deleted on 16 Dec (Colten's yes).

Date: 2026-12-06. Status: draft for approval. Builder check done (calls marked *my call*).
First of three screens (the Adventure Book, then the intro screen, then the class-choice screen), done one at a time.

## Why

Adventures of Fairytale is heading for a public CurseForge release. The Adventure Book is the player's guide and the spine of the story (Apollo Thorne's letters, the Chronicle of Elderwyn, the route to the End). Right now it is a stock Patchouli book with a recoloured texture. Next to Book of Dragons' journal (custom art, side tabs, page turns, handwriting, live portraits), it looks like an afterthought. The user wants the book to show the same care: something players open and think "they put an insane amount of effort into this."

Standing rule from the user: when the vision needs our own code, we write our own code.

## Goals

- A book screen that looks hand-made: original leather cover art, aged parchment pages, stitched spine, ribbon tabs down the edge (one per section), page-turn animation, page-turn sound.
- Every existing entry still works: all 16 sections and 102 entries, including text, links, item spotlights, crafting grids, the Mixer pages, and the 18 entries that unlock through story advancements.
- The story reads as a story: Apollo's letters and the Chronicle are set in a handwritten face, the guide pages in a clean book face.
- New page types Patchouli can't do, added once the base is solid: boss pages with the live 3D mob, and an illustrated map page of Elderwyn.
- The book feels alive in the hand: it opens with a short cover-lift animation, tabs nudge out on hover, and new story pages show a small wax-seal mark until they have been read.

## Non-goals

- No change to the book's writing. The content generator (`tools/fairy_book.py`) and its output files stay the source of truth.
- No change to structures, worldgen or anything else the user has put on hold.
- No intro-screen or class-screen work in this project. Those get their own design once this one ships.

## Anti-goals (failure even if it technically works)

- Anything that looks like a reskinned Patchouli: centred blocky text on a flat page, Patchouli's own buttons.
- Copied art. Book of Dragons is All Rights Reserved, so every texture is drawn from scratch for us. Fonts must be free to ship (CC0 or OFL), with credits in the jar.
- A book that is slow to open or stutters on page turns on a low-end PC.
- Losing a player's reading progress or unlocked letters when they update the pack.

## Constraints

- Forge 1.20.1 (47.4.28). It lives in our own mod **AOF: Buddies and Bosses** (`aof_buddies`), built with `tools/build_mod.sh` (javac plus SRG remap, no Gradle).
- Patchouli stays installed. The book item is still `patchouli:guide_book` with `{"patchouli:book":"patchouli:adventure_book"}`, because KubeJS gives it, checks for it in the inventory, and keeps it on death. Right-clicking that item opens our screen instead of Patchouli's. A client config option (`useClassicBook`) opens the old Patchouli screen as a fallback.
- Unlocks keep using the same advancements (`kubejs:fairytale/pNN`, `night`, and the others); the client already knows which ones the player has.
- Must look right at every GUI scale (1–4 and Auto) and at 1366×768.
- The user approves the look from previews before anything is installed, and approves each phase before it is pushed. Nothing is called tested in-game without a screenshot or log.

## Approaches considered

| | Approach | Trade-off |
|---|---|---|
| **A (picked by the user)** | Our own screen in `aof_buddies` that reads the existing Patchouli entry files and draws them itself | Full control of the look; content untouched; we re-implement the small subset of Patchouli we use |
| B | Our own screen with a brand-new content format | Most freedom, but rewrites the generator and re-checks all 102 entries for little gain over A |
| C | Keep Patchouli and patch visuals into it | Cheap, but Patchouli's layout can't do side tabs or real page turns, and updates can break it |

## How it's built (decided)

1. **Reading the book.** At client resource reload, read `book.json` from `patchouli_books/adventure_book/` and the categories and entries from the resource pack path Patchouli already uses (`assets/patchouli/patchouli_books/adventure_book/en_us/…`, since the book has `use_resource_pack: true`). Other languages fall back to `en_us`. Support only what we use:
   - Page types: `text`, `spotlight`, `crafting`, `fairytale_mixer`.
   - Markup: `$(br)`, `$(br2)`, `$(l:…)` links, `$(l)`, `$(item)`, `$(thing)`, colours, `$()`, and `$(li)` lists.
   - Anything unknown falls back to plain text and logs one warning.
2. **Layout.** A two-page spread with the left page and right page each holding one "page" from the entry. Text is word-wrapped to the page width; overflow continues on the next page, so pages never clip.
3. **Navigation.**
   - The landing spread is a contents page on the left and "Continue reading" on the right.
   - Ribbon tabs down the right edge, one per section, each with its icon; on hover the tab slides out and shows the name. Too many sections for one edge go to the left edge too.
   - Back, page arrows, mouse wheel and arrow keys all turn pages.
   - The book remembers where you were.
4. **Art**, drawn by us in Python with PIL, at 2× texel density so it stays crisp:
   - a leather cover with tooled border and brass corners;
   - a parchment spread with fibre grain, foxing, edge darkening and a stitched gutter;
   - silk ribbon tabs in the sections' colours;
   - page-turn frames;
   - a wax seal; drop-cap ornaments; divider flourishes.
5. **Type.**
   - Guide pages: a clean book bitmap font.
   - Letters and Chronicle: a handwritten bitmap font, either Monogram italic (CC0) or another CC0/OFL hand.
   - Both are converted to bitmap sheets with credits shipped in the jar.
6. **Motion and sound.** Cover lift on open, page curl on turn, both about 150–250 ms. Turning pages fast skips the animation, so it never makes you wait. Plays a soft page sound.
7. **Item pages.**
   - Spotlight and crafting pages are drawn with our own frames around vanilla item rendering.
   - Hover shows the tooltip; R/U opens JEI as before, through JEI's API if it's present.
   - Clicking an item in a recipe moves to that item's entry if the book has one.
8. **Fallback.** If our screen fails to load the book data, it logs why and opens Patchouli's instead. The player is never left without a book.

## Phases (each one previewed and approved before the next)

1. **Look.** Mock-up images of the cover, the contents spread, a guide page, a letter page and a recipe page, rendered offline at real GUI scale. **User approves the look.** No game changes.
2. **Book screen, text only.** The screen, cover, spread, tabs, navigation, text pages and markup. Installed on the main PC instance (`Adventures of Fairytale (1)`) with the game closed, checked in-game by screenshot. **User approves.**
3. **Items and recipes.** Spotlight, crafting and Mixer pages, tooltips, JEI hooks. **User approves.**
4. **Life.** Page-turn and cover animations, sounds, wax seals on unread letters, and remembering your place. **User approves.**
5. **New pages.** Boss pages with the live mob, and the Elderwyn map. **User approves.**
6. **Release.** Buddies version bump, pack zip, README note, push to `main` and `unpack-pack`.

## Left to the builder

- Exact pixel sizes of the spread, tab spacing and font metrics, within the constraints above.
- Section colours and icons for the ribbons (from each category's existing icon).
- Read-state storage: client-side per world/server, keyed by entry id. *My call:* a small JSON file in the client config folder.
- *My call:* the book's name stays "Adventure Book"; the cover title is lettered art, not live text.
- *My call:* every animation can be turned off in the client config, for players who find them distracting.

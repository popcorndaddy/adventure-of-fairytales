# Release audit plan: Adventures of Fairytale 1.x on CurseForge

Status: PLANNED (owner, 27 Dec 2026). Runs after the new story is built and the last month's new work has had its
final checks. The owner's words: "everything needs a hard check, all configurations, files, recipes, loading times,
errors, optimization, broken or missing anything, skipped items or tasks. the whole thing, not a single step missed,
this needs to be absolutely pristine and perfect before release." After release the team moves on to the next pack.

How it runs:
- Every step below gets a result line here (PASS, FIXED or OPEN) with its evidence: a log, a screenshot, a
  script's output or a test count. Nothing is marked PASS from memory.
- Anything that needs the owner's PC or a second player is batched and asked for ahead of time.
- An OPEN line blocks the release until it's fixed or the owner accepts it in writing.

## 1. Loose ends from the board and the handoffs
- [ ] Every row on `docs/SYNC-BOARD.md` is RELEASED, cancelled or moved to the next pack; nothing IN PROGRESS.
- [ ] Every "still to do", "not tested" and "TEMPORARY" line in `docs/handoff/` is closed (search the folder).
- [ ] Test-only commands removed: any `*test*` command or debug item. (`/aof_dragontest` and `/aof_classtest` are gone, 28 Dec.)
- [ ] Test jars (`*-test.jar`, `*dragontest*`) replaced by release builds with proper versions.

## 2. Mods and files
- [ ] `manifest.json` matches the instance's mods folder exactly (no missing, extra or duplicated mods; versions
      match).
- [ ] Every mod's licence allows redistribution in a CurseForge pack; our own mods have their own CurseForge projects.
- [ ] No duplicate libraries; jar-in-jar conflicts checked.
- [ ] `overrides/`: no leftover, unused, personal or machine-specific files (paths, usernames, tokens, logs, saves).
- [ ] No all-rights-reserved assets copied into overrides.
- [ ] Credits files complete (art, sounds, fonts).

## 3. Load and errors
- [ ] Clean start of a fresh instance from the release zip: `latest.log` and `debug.log` read in full; every ERROR
      and WARN explained, fixed or listed as known-harmless.
- [ ] KubeJS: startup, server and client logs with 0 errors; every script still has a purpose.
- [ ] No missing textures, models, sounds or translations (the purple-black squares and raw `item.x.y` names): the
      game's own missing-resource lines, plus a scan of every registered item and block.
- [ ] No mixin errors or warnings that point at a real problem.
- [ ] Load time measured on the owner's PC (main menu and world join), before and after optimisation.

## 4. Content
- [ ] Recipes: every recipe loads, none conflict, none use a removed item, no dead ends; our own follow the shaped
      recipe rule; JEI shows every item with a way to get it (or it's hidden on purpose).
- [ ] Loot tables: every table parses (the bench showed errors in some `aof_buddies:chests/*` tables); no missing
      items in chests.
- [ ] Questbook: every task, icon and reward item exists; nothing locked by mistake; text plain and clear;
      quest count under 400.
- [ ] Adventure Book: every entry, link and guide button works; nothing stale.
- [ ] Configs: every config read against its mod's defaults; every change has a reason; no option left in a test
      state; our mods' configs complete and sensible.
- [ ] World generation: structures generate and aren't broken; ores and biomes spawn; boss structures are reachable.
- [ ] Bosses: every route boss spawns, fights and gives its eye; the End portal opens with the twelve.
- [ ] Multiplayer: a dedicated server from the server pack starts and two players can join, fight a boss together
      and share loot.

## 5. Performance
- [ ] Frame rate and memory measured on a low-end setting and the owner's PC; spark profile of a busy base, a
      village, the Nether and a boss fight.
- [ ] Performance mods' settings checked; default video and JVM settings chosen for the pack.
- [ ] No mod or script running heavy work every tick for no reason (spark and code review of our mods).

## 6. Wording and layout, the last pass (owner, 28 Dec 2026)
Runs after sections 1 to 5, once no more text is changing. The owner's ask: every quest, JEI page, book, explanation,
menu and interface reads as simply and clearly as vanilla and the major mods and modpacks (`docs/writing-standard.md`),
with no overlapping text, strange characters or text running off a page.

Already redone, so proofread rather than rewrite: the four new quest chapters (226 quests) and the Adventure Book
(121 entries) on 27 Dec, the Artificer's Journal and Industry JEI pages on 23 Dec. Duet is rewriting the Field Guide,
Mystical Bees JEI notes and its 74 quests (board row 232, on Duet's branch); check them once that row is done.

- [ ] Quests: every title and description proofread. Known: about 20 British spellings ("armour"); the pack's text
      uses vanilla's US English ("armor").
- [ ] Adventure Book, Artificer's Journal, Field Guide and Book of Creatures proofread.
- [ ] Full wording pass where no earlier one was found: Buddies and Bosses, the four new dragons, AOF Weather, the
      class screen, and item tooltips and JEI pages across our mods.
- [ ] Every book page fits: text, titles, recipes, pictures and buttons. `tools/book_check2.py` covers the Adventure
      Book only; the other books need the same check.
- [ ] Every quest page and every screen of ours (Industry machines, Assembler, Blueprint Table, Core, Quarry, Sorting
      Station, Pouch, Ledger, class screen) checked at several GUI scales and window sizes.
- [ ] No raw translation keys, stray format codes or missing characters.
- [ ] The owner looks over a short list of screens in game (ask ahead of time).

## 7. Release
- [ ] Version numbers bumped everywhere (manifest, our mods, README "New in").
- [ ] Release zip built from `git ls-files overrides` + manifest + modlist; installed fresh through the CurseForge
      app and played from a new world through the first hour.
- [ ] Server pack built and tested.
- [ ] CurseForge page text, images and changelog ready.
- [ ] The owner's final yes.

# Handoff: everything together, and a full audit (board row 233)

Status: IMPLEMENTED + TESTED on a light test pack; installed on Colten's PC on 28 Dec for his in-game check, not released. Branch `main-session/full-audit-28dec`.
Written by Main (audit chat), 28 Dec 2026. Mods: Buddies 1.34.0, Industry 1.17.0, Mystical Bees 1.7.0, Weather 1.0.1, Title 1.0.0.

## What is on the branch
- Merged: Duet's Mystical Bees rework (`claude/project-thread-2p92gc`, rows 218 to 232), the campfire title screen (208), the 26 Dec
  list (217) and the text layout pass. No other branch has commits this one lacks.
- **Books:** headings and bold in real book faces, titles stay with their picture or recipe, long text wraps, no near-empty last page,
  creatures measured and fitted (winged ones seen from above), readable item counts, chapters in play order, 11 new tab icons, the
  dragon, pickaxe and ore icons redrawn. Every highlighted name leads to its entry or its recipe; every item picture opens its recipe.
  The Book of Creatures shares the font and the Aa setting. How it works: `docs/book-and-icon-guide.md` section 8.
- **Crash fixed:** the Book of Creatures closed the game as soon as it listed a creature that was only glimpsed.
- **Screens:** the class screen fits every GUI scale and shows the player's front; the Quarry status, Leafy's Ledger and the Hearth
  Smelter label stay in their places.
- **Mystical Bees:** a Garden Post charm comes back beside the hand (in the hand, the next click hung it up again); the Frost Chakram's
  ricochet counts a mob right in front of you.
- **Dragon caves:** Dune (sandstone), Thorn (moss) and Astral (calcite, diorite, amethyst) caves in the same biomes as their roosts,
  with stage 4 and 5 dragons and hoards. The Dragon Upgrade Templates moved from the roosts to them.
- **Quests:** the bee chapters rebuilt on the rework (294 quests). Progress in the two old bee chapters starts over.
- Removed: `/aof_dragontest`, `/aof_classtest`, the Book of Creatures' own config file, generators that would undo newer pages.

## Choices Main made, for the owner to confirm
- Damage for Duet's newer set weapons, inside the owner's 50 to 85: Ember Greataxe 80, Verdant Sickle 58, Frost Chakram 55,
  Thornfang Daggers 50 (2.6 hits a second, so the most damage per second).
- Astral Stew recipe (there was none, so Astral dragons couldn't be bred): bowl, glow berries, amethyst shard, glowstone dust.
- The pack's gear buff (`weapon_and_armor_buffs.js`) adds to the sets as to all gear: 28 toughness becomes 40.5, 85 damage 110.5.

## Tested, and how
- A real client with about 115 of the pack's mods: every page of the three books photographed, every link clicked, all of our screens
  opened at GUI scales 2 to 5, all six quest chapters, the three caves placed in the world. Bee self-test 466 passed, 0 failed.
- The full pack (387 mods with libraries) started with the final jars, with no errors from our mods or scripts. It is too heavy for the test machine to play in.

## Not tested
- Playing the full pack; two players; sounds by ear; caves found by exploring (they were placed by command).

## Before a release
- The owner's check in game, then the pack version, README notes and the merge to `main`. Players' updaters follow `main`, so nothing reaches
  anyone else until then.

## Open
- Bee materials in Storage and Industry recipes, Chipped variants, and whether a Source Bee already exists (Duet's requests).

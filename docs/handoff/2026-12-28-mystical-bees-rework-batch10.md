# Handoff: Mystical Bees rework, batch 10 (Field Guide, JEI, quests, cleanup)

Status: READY FOR MAIN (board row 232). Branch `claude/project-thread-2p92gc`. Written by Claude Duet, 28 Dec 2026.
This closes the rework (plan section N.10 in `docs/superpowers/specs/2026-12-27-mystical-bees-rework-plan.md`).

## What changed

**Field Guide** (`mysticalbees-mod/res/assets/mysticalbees/patchouli_books/field_guide/en_us`). The json is now the
source of truth. `tools/quality/rework_b10/field_guide.py` holds this batch's edits and can be run again (it changes the
json in place).
- New chapters: Hybrid Crops (Honeybloom, the five set hybrids, Crown, the side hybrids, the Hive Altar), Hive Jobs, The
  Bee Shrine (a multiblock page with the eye button, the five rituals, the seven Dragon rituals, good timing) and Dragon
  Bees (the bees, nests and Seeker Bees, Dragonblooms and uses, the upgrade templates).
- The five sets: shared stats (40 armour, 28 toughness, 60% knockback resistance, +1 heart a piece), each set's lean,
  ingots from their real recipes, the 32-ingot armour (dragon scale piece ringed by 8), kill-only gauges, the shields.
- The Still: every tonic with its extra, the Dragon tonics, the Mixing Vat. New "Food and Mead" entry (ten dishes, the
  Mead Keg, the Glow Honey Cake, Waxworms). Decor: the 62 blocks and a "Working Pieces" entry (and the Smoker and Veil).
- Bumblezone, the six filler bees and Ancient Amber sit in the New Bees chapter (files in `entries/worlds/`), because
  the book screen shows 18 tabs at most (`BookScreen.tabCount`). 18 chapters now.
- Other mods rewritten (Create, Serene Seasons, Iron's Spells, Ars Nouveau, Farmer's Delight, Hexerei, Forbidden and
  Arcanus, Supplementaries, Born in Chaos, Storage and Industry); new "Trades and Loot" entry; new welcome and roadmap.
- Cut: the Cultivars chapter, Crossing, Sovereign, Warding and Heirloom pages, the Wardweave page, Ancient Nectar.
- The Hybrid Crops tab uses the old Cultivars tab's seed-sack icon (`aof_books/field_guide.json`, `tab_icons.py`).

**JEI** (`compat/MBJeiData.INFO`, `MBJeiPlugin`): information pages for the shrine blocks, Dragon nests, Seeker Bees,
Ancient Amber, the Veil, the Honey Tap and Pot, Mead Keg, Hand Honey Spinner, Candle Rack, Observation Hive, Smoker,
Scarecrow, Hive Altar Core and Waxworm. Text in `lang/en_us.json` under `jei.mysticalbees.info.*`.

**Removed:** `tools/mb_book.py`, `mb_botany.py`, `mb_crossmod.py`, `mb_frost_data.py`, `mb_sets.py`, `mb_still.py`,
`mb_verdant_data.py`, `mb_ancient.py`. They rebuilt pre-rework data and would undo the rework if run. Kept:
`mb_species.py` and `mb_nests.py` (updated during the rework) and `mb_quests.py` (it writes Main's chapter).
No unused art or lang was left: every texture the checks call unused is named by code (bee skins, shrine circles,
armour layers, Dragon ritual wings and scales).

**Quests:** chapter 44 is Main's, so the changes are a board request (row 232): what to remove, rewrite and add.

## Checks run
- Link check of the whole book: every `$(l:...)` link, recipe id and item id resolves; 113 entries, 18 categories.
- Java parse check of the whole mod: clean. `tools/ci/run_checks.py`: 0 problems.
- Bench: `run_worlds` 6/6, `run_ancient` 8/8, `run_shrine` 67/0, `run_tonic` 27/0, `run_jobs` 41/41.
- New SelfTest step "Batch 10: JEI information pages" (every item in each group is registered).

## Not checked (needs Forge)
- The book in game, above all the shrine multiblock page (blockstates `half=lower/upper`, `glow=rest`) and the tabs.
- The JEI pages.

## Still open
- Board requests to Main: the quest chapter (row 232), the Source Bee check and bee materials in Storage and
  Industry recipes (row 230), the Chipped format (row 229).
- 11 of the 18 chapters have no hand-drawn tab icon (only the 7 from the first book style exist), so their tabs are
  blank slips. This was true before the rework for the sets, Still, decor, garden and combos chapters. Drawing them is
  visual work for Colten to approve.

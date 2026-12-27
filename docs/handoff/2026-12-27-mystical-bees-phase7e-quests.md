# Mystical Bees phase 7e: questbook finish (handoff to Main)

Branch `claude/project-thread-2p92gc`, board row 220. Nothing here is compiled or tested in game.

## The Grand Apiary is cut
The owner saw the art previews on 27 Dec and cut it: "cut it, i dont think many people are going to pursue something like
this, they are there to play the game and beat it, explore and learn along the way but also beat it, so something like this
feels pointless". None of it was committed; its code, art tools and previews were deleted. Crowned Essence, Royal Jelly, the
Crowned Hive upgrade and the Crown of the Hive went with it. The phase 7 scope and the design bible say so.

## What changed
- `tools/mb_quests.py` writes 21 new quests into `44_storm_and_pollen.snbt`, all after the existing ones so every earlier
  quest id is the same (checked: the first 235 ids are unchanged, no duplicates):
  - a Nectar Still row (the Still, a first tonic, Splash Tonics);
  - one row each for Emberforged, Frostforged and Verdantforged: the ingot, the set (chestplate), then the two weapons, the
    staff and the shield (Ember's row has the Firebomb in place of a second weapon).
- Existing quests checked against the current tooltips and recipes. Two descriptions corrected: "Eight at Once" (what the
  Hive Altar Core is made of and how to use it) and "Soul Scythe" (heals 1 health a mob, up to 3).
- Bug fix: `still/TonicRules` looked for `mysticalbees:honeybloom_essence` and `mysticalbees:mossbloom_essence`, which don't
  exist (Mystical Agriculture registers them), so the Tonic of the Hive and the Tonic of Verdance could never be brewed. Now
  `mysticalagriculture:`. `run_tonic.sh` 21/21.

## Checks
All bench tests pass; `run_checks.py`: 0 problems, 115 warnings (the usual unused-file and snapshot warnings).

## For Main
Compile, run the self-test, and look over the new chapter rows in game. Brew a Tonic of the Hive and a Tonic of Verdance to
confirm the fix. Item tasks for `mysticalbees:tonic` and `splash_tonic` carry no NBT, so any tonic should tick them: worth a look.

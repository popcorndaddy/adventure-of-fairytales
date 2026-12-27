# Handoff: Mystical Bees rework, batch 4 (board #225)

> **Status: READY FOR MAIN** (27 Dec 2026, Claude Duet, branch `claude/project-thread-2p92gc`). Not compiled, not run in game.

## What was built (all approved by the owner on 27 Dec)
- **The Hive Altar's new look** ("Looks right"): the altar and pedestals in stone, spruce and wax, with candles on the altar;
  the Awakened tier in deepslate, dark oak and gold with glowing honey and a gold crown on the altar. Models from
  `tools/quality/rework_b4/hive_altar_art.py --write`; the old textures and `tools/quality/hive_altar/altar.py` are deleted.
- **The upgrade** ("Build it"): right-click a finished Infusion Altar with the Hive Altar Core while the pedestals hold the
  offering: Imperium Essence on the four sides, Ancient Wax and honeycomb blocks between them, alternating (one of each is used).
  It plays `altar/HiveAltarForming` (8 seconds; beat sheet `docs/superpowers/specs/2026-12-27-mystical-bees-hive-altar-upgrade.md`):
  the blocks are swapped at once with `forming=true` and drawn by `client/HiveAltarRenderer` as they reshape, with the offering
  dissolving into pollen, the Core, the bees, the hex floor and the pulse; sounds and particles in `HiveAltarBlockEntity.forming`.
- **The Awakened Hive Altar** ("Yes, build it"): 16 infusions at once in half the time (`HiveAltarRules`). Two routes, same
  total cost (`altar/AwakenedUpgrade`):
  1. A Hive Altar: right-click it holding a Sempiternal Sanctum Essence, with the ingredients of Mystical Agriculture's own
     Awakening Altar recipe on the pedestals, one each (read from the recipe manager).
  2. Mystical Agriculture's Awakening Altar: right-click it with a Hive Altar Core, a Sanctum Essence on the altar and the Hive
     offering round the ring.
  Breaking an upgraded block gives back what it was made from (`StackHolder.refund`).

## For Main to check when compiling
- Mystical Agriculture's Awakening Altar: that its crafting recipe has 8 or fewer ingredients (route 1), and that its
  awakening pedestals and essence vessels stand on the same 8 places as the infusion pedestals (route 2, `HiveAltarForming.RING`)
  and take items in slot 0. If the layout differs, route 2 needs a change.
- `tags/items/sanctum_essence.json`: the Bumblezone essence ids (calming, raging, knowing, radiance, life, continuity).
- Client: `renderSingleBlock(state, ps, buf, light, overlay, ModelData.EMPTY, null)`, `Camera.getLeftVector/getUpVector`.
- Checks: `run_checks.py` 0 problems; `run_hive_altar_forming.sh` 12/12; `run_altar.sh` 13/13.

## Still open
- Batches 5 to 10 of the rework plan.

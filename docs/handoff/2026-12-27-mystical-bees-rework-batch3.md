# Handoff: Mystical Bees rework, batch 3 (board #224)

> **Status: READY FOR MAIN** (27 Dec 2026, Claude Duet, branch `claude/project-thread-2p92gc`). Not compiled, not run in game.

## What was built (all approved by the owner on 27 Dec)
- **Ancient Wax** replaces Ancient Nectar (also the Luck tonic's ingredient); the Heirloom system is deleted.
- **The shrine** (`shrine/`): a 7 by 7 flagstone floor, the two-high Shrine Core with the caged bee, four pillars with a set
  block and a crystal, four Honey Bowls. Holding the core shows the build outline (ShrineGhost); the core places nothing.
  Spec: `docs/superpowers/specs/2026-12-27-mystical-bees-shrine-design.md`. Rules and timing: `ShrineRules` (pure Java).
- **Five rituals as 8-second set pieces** ("looks good"): `ShrineScenes` is the one script, drawn in game by
  `client/ShrineSceneRenderer`, with particles in `ShrineFx` and the camera shake, white flash and fog in `ShrineScreen`
  (config `ritualScreenEffects`). Beat sheet: `docs/superpowers/specs/2026-12-27-mystical-bees-ritual-beats.md`. Sounds in
  `ShrineCoreBlockEntity.beats`. Previews: `tools/quality/rework_b3/ritual_preview.py` (reads `scenes_dump.sh`).
- **Grove and Wraith Bees**, their combs, Verdant and Soul Essence (now in the Verdantforged and Soulforged ingots), jobs
  thorn_guard and soul_guard, egg looks Green Knight and Banshee.
- **The old set-bee changes are gone** (lightning mutation, lava and frost trips). Each ritual raises its look-alike's odds:
  Thor in a storm with a lightning rod, Phoenix in the Nether, Jack Frost in December, the Green Knight in spring (Serene
  Seasons, or March to May), the Banshee at night with soul fire near.
- **Four rare nests**: Ember (basalt deltas), Frost (Twilight Forest snowy forest and glacier, Aquamirae's Ice Maze), Grove
  (lush cave ceilings), Wraith (soul sand valleys); config lines `*BeeNestChunks` (40).

## For Main to check when compiling
- The client code is the riskiest part (never compiled): `ShrineSceneRenderer` (atlas sprites, `RenderType.entityTranslucent`,
  `RenderType.lightning`), `ShrineScreen` (ViewportEvent.ComputeCameraAngles, RenderFog cancelled, ComputeFogColor,
  RenderGuiOverlayEvent.Post on the vignette), sound ids in `beats` (AMBIENT_SOUL_SAND_VALLEY_MOOD is a Holder, `.value()`).
- Ids to confirm against the jars: the Wraith pillar block (placeholder `deeperdarker:sculk_stone`), `twilightforest:root` and
  `liveroot_block`, `the_bumblezone:royal_jelly_bottle`, Iron's rune ids in `tags/items/shrine_runes/*`.
- Checks: `python3 tools/ci/run_checks.py` 0 problems; `run_shrine.sh` 38/38 (adds set-piece checks: nothing left at the
  end, calm screen at both ends, shake peaks at the change); every other bench test passes.

## Still open
- The shrine recipes (my proposal, waiting for the owner): core, pillar, crystal, honey bowl, flagstone and slab in
  `data/mysticalbees/recipes/shrine/`.
- Batches 4 to 10 of the rework plan; the Field Guide and quests still mention cut items (batch 10).

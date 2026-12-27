# Handoff: Mystical Bees rework, batch 1 (27 Dec 2026)

Status: IMPLEMENTED + TESTED (bench). Not compiled (no Forge toolchain in the cloud). Board row #222.
Branch: `claude/project-thread-2p92gc`. Plan: `docs/superpowers/specs/2026-12-27-mystical-bees-rework-plan.md`,
sections A and B. The owner's words: `docs/superpowers/specs/2026-12-27-mystical-bees-walkthrough.md`.

## What changed
- **Job limits (all hive jobs):** only content or eased bees work (`JobRules.works`); a spot's job waits its turn
  (`HiveMarks.claim`, per job and 8-block cell, 160 ticks), so hives never stack; marks refresh only while bees are
  out (working hours). Guard marks (Glow, Deepslate) last 13000 ticks so they cover the night.
- **New wild bee jobs:** Rime freezes open still water (never water beside farmland), Glow stops natural hostile
  spawns within 6, Grave: undead dying near the hive drop Soul Wax 1 in 4, Cinder warms hot bees' hives within 5 and
  cooks dropped food within 4, Bloom plants the biome's own flowers.
- **Thunder:** guards in any rain; a thunderstorm plus a lightning rod by the hive makes Thor 4 times as likely
  (cap 1 in 25). **Ember:** the furnace job is gone; hostile mobs near the hive catch fire (never players or pets).
- **Crop bees:** 19 jobs (`CropJobs`, `CropBeeJobGoal`, `JobEvents`), crop combs give 1 essence 1 time in 5. Air Bee
  pulls dropped items into the container under its hive. Spider Bee: Bee Silk (new block) holds hostile mobs. The
  Fish Bee's job waits until Tide is read (a mixin would need a refmap Main's build doesn't make).
- **Garden:** bees tend every farm crop (any `CropBlock`, `StemBlock` or `#minecraft:crops`). The Mister is now a
  fertiliser: crops still need bees; in its patch Thriving lasts twice as long and a Thriving crop gets an extra 15%
  growth roll (`GardenRules.MISTER_*`, `GardenData.mist/misted`, in memory only). Thriving's look was already only
  the small shimmer (`GardenFx`), so nothing was added or removed there.
- **Garden Post:** three arms and three hooks, one charm of each slot: growth (front), Thriving (clockwise),
  harvest (the other side). Old worlds' single charm loads into its slot. Empty hand takes the newest charm back.
  Model made by `tools/quality/garden_post.py` (arms reach 2 px past the block so charms never touch).
- **New charms:** Season (lifts Serene Seasons' out-of-season stop, LOWEST priority on `CropGrowEvent.Pre`),
  Orchard, Reed, Herbalist's (extra random ticks, `CharmRules.GROWTH_TICK`), Shepherd's (animals age and breed
  sooner), Rich Soil (FD crops 25% extra harvest via the `garden_charms` loot modifier, Rich Soil Farmland spreads),
  Greater Honeycomb Wreath (40%, Moss Pollen) and Greater Bloom Bundle (2x, Hoarfrost Pollen). Tags
  `mysticalbees:{orchard,reed,herbalists}_charm_plants` let a pack add plants. JEI pages and tooltips added.
- Art drafts: `tools/quality/rework_b1/charm_art.py` (vanilla apple, sugar cane, wheat, fern tied up; the mod's wax
  charm for Season and Rich Soil), `bee_silk_art.py`, previews in `post_preview.py`. **Waiting for the owner's OK.**

## Checks run
- Bench: run_jobs 47/47, run_cropjobs 11/11 (new), run_charms 11/11 (new), run_garden 19/19, every other run_*.sh passes.
- `python3 tools/ci/run_checks.py`: 0 problems.
- A Java parse check of every changed file passed. Not compiled.
- SelfTest updated: three hooks, newest charm back first, new charm slots and plant sorting, Mister needs bees,
  JEI charm page count (+8).

## For Main
- Compile and run `/mysticalbees selftest`. Watch for: `CharmEvents` (new listener), `CharmLoot` (new loot modifier
  `mysticalbees:garden_charms`), `GardenPostBlockEntity` save format (`charm_growth`, `charm_thriving`,
  `charm_harvest`, `order`), `JobEvents` reflection on Productive Bees' `ticksInHive` (logs a warning and turns off if
  missing).

## Still open
- Owner questions in the report: which hook the Season Charm and the Hybrid Pollens take, and the charm names.
- Field Guide and JEI text for the jobs and crop combs is batch 10 (stale lines: crop combs "1 to 2 essence", the
  Ember furnace, Thunder "thunderstorm").
- Next: batch 2 (plan section C onward).

# Mystical Bees phase 1: the living garden (Duet → Main, 14 Dec 2026)

Branch: `claude/project-thread-874y6f`. Design: `docs/superpowers/specs/2026-12-13-mystical-bees-rebuild-design.md`
(owner-approved). Plan: `docs/superpowers/plans/2026-12-13-mystical-bees-phase1-living-garden.md`.

**Nothing here has been built or run in game.** This environment has no Forge toolchain and can't reach the bench
server, so the build, the selftest and the client checks are Main's.

## What Main needs to do
1. Build Mystical Bees with `tools/build_mod.sh` and fix any compile error (none expected, but it was never compiled
   against Minecraft; the new classes are listed below).
2. Run `/mysticalbees selftest` on the bench: expect 0 FAIL. New steps: "Garden health" and "Garden shimmer", plus a
   "Thunder Bell is gone" check under "Items and blocks".
3. Run `python3 tools/bench/garden_growth_scenario.py` (two fields of 15 Iron crops, one tended every 6000 ticks):
   expect the tended field to reach full growth in 0.57 to 0.77 of the time.
4. Bump Mystical Bees to **1.2.0** (network protocol went from 1 to 2, so 1.1.x clients can't join a 1.2.0 server).
5. On a client: look at a Thriving and a Healthy Mystical Agriculture crop and a pollinated wheat crop with Jade; watch
   the purple shimmer over a Thriving crop; open the field guide's new "Thriving Crops" category. Ask the owner before
   using his PC.

## What changed
- **Thunder Bell removed.** Item, recipe, model, texture, config values, book entry and quest gone. Old worlds: any
  Thunder Bell becomes a vanilla Bell (`ForgeEvents.onMissingItems`). The bell's quest ids stay reserved in
  `tools/mb_quests.py` so later quests keep players' progress. Storm Charge now reads "Used to make Stormcharged Arrows."
- **Thriving crops** (`garden/GardenRules`, `garden/GardenData`, `Pollination.visit`): bee visits give points (matching
  bee 2, any other 1; 2 needed). A Thriving crop lasts 10 min, twice as long with 3+ crop kinds within 4 blocks.
  Healthy is exactly Mystical Agriculture's normal behaviour. Cross Stake areas work exactly as before.
- **Faster growth and essence** (`garden/GardenEvents`): on Forge's `CropGrowEvent.Post`, a Thriving crop gets a 50%
  chance of one extra stage (guarded against re-entry). At harvest a Thriving MA crop has a 10% chance of +1 essence,
  independent of the matching-bee mark.
- **Vanilla crops**: wheat, carrots, potatoes, beetroot, melon and pumpkin stems, via the block tag
  `mysticalbees:bee_tended_crops` (other packs can extend it; `vanillaCrops` config switch). Faster growth only.
- **Shimmer** (`garden/GardenFx`, `client/ThriveGlintParticle`, particle `mysticalbees:thrive_glint`, owner-approved
  purple art from `tools/quality/thrive_glint.py`): every 40 ticks per level, at most 200 particles, only near players;
  the same pass forgets plots whose crop was broken. It replaces the Wax On burst when a crop becomes Thriving.
- **Jade** (`net/MBNetwork.infoFor`, `compat/MBJadePlugin`): "Thriving: N min left" or "Healthy (a bee visit can make it
  Thriving)" on MA crops, "Pollinated: grows faster for N min" on vanilla crops. Registered for `CropBlock` and
  `StemBlock`.
- **Config** section `garden`: thrivingTicks 12000, thrivingPoints 2, varietyRadius 4, varietyKinds 3,
  varietyMultiplier 2.0, extraGrowthChance 0.5, thrivingEssenceChance 0.10, vanillaCrops true.
- **Field guide**: new category "Thriving Crops" (4 entries), garden numbers on the reference page, Jade tip updated.
- **Quest**: side quest "A Thriving Crop" (checkmark) under Bloom Pollen in `44_storm_and_pollen`; its ids come after
  every existing quest's, so nothing else moves.
- Adventure book's Stormforged page and the kubejs check lists no longer mention the bell.

## What was tested here
- `bash tools/bench/javatest/run_garden.sh`: 14 passed, 0 failed (the garden rules in plain Java).
- Every field guide JSON parses; the regenerated quest chapter differs from the old one only by the bell's quest
  (removed) and the new side quest (added).

## Untested
Everything that needs Minecraft: compiling, the selftest, the growth scenario, the particle's look in game, the Jade
lines, the book's layout, and the remap of old Thunder Bells.

## After the whole-branch review (14 Dec)
A fresh review found and fixed: a variable declared twice in `SelfTest.java` (would not compile), a shimmer selftest
check placed out of range (always FAIL), and `SimpleParticleType` made through an anonymous subclass so it builds
without Forge's access transformer.

Owner decision (14 Dec, "Any age"): bees now tend Mystical Agriculture crops at any age, so a crop can be Thriving
from planting; harvest-bonus marks still go only on half-grown crops, and Cross Stake areas are unchanged. New
selftest checks under "Garden health": "Bees tend a freshly planted crop", "The matching bee makes a young crop
Thriving", "A young crop gets no harvest-bonus mark", "Bees leave a young Thriving crop alone".

Owner decision (14 Dec, "Matching bee's bonus"): once a crop's matching bee has left its harvest mark, a bee that
doesn't match the crop can't replace it (`Pollination.keepsMark`), and plain bees skip that crop unless it wants a
Thriving visit. Selftest checks: "A plain bee after the matching bee keeps the essence bonus on Inferium", "Plain bees
skip an Inferium crop the matching bee has marked". The field guide says so on the Pollination page.

Worth watching on the bench: Inferium may roll the Thriving essence bonus twice if both crop mixins call `harvest`;
every bee now visits crops about every 30 s, so check Productive Bees comb output near crop farms.

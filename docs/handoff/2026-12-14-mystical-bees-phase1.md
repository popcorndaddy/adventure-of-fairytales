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

## Rulings made during the build (from the work ledger)
- Ruling: no Forge toolchain (/home/claude/gk_tc) or bench server in this container and Forge/Mojang downloads are unreachable, so build + /mysticalbees selftest steps cannot run here — code and selftest checks are written here, javatest (plain Java) runs here, and every build/selftest Expected line is handed to Main's bench in Task 8 — cost if wrong: compile errors or failing checks found later on Main's side.
- Ruling: Task 5's art step runs first (owner was told the shimmer preview comes first; it is the plan's only owner stop) and the rest proceeds while he looks — cost if wrong: none, tasks are independent of the art.
- Task 1: Ruling: fairy_book.py output differs from the committed book only in formatting except stormforged.json — wrote just that entry (tab-indented, as committed) and rebuilt install_adventure_book.js, instead of rewriting all 129 book files — cost if wrong: none, semantic diff checked file by file
- Task 1: Ruling: mb_quests.py draws quest ids in sequence, so deleting the bell quest would shift every later id and reset players' progress; the removed quest's 4 ids are still drawn (REMOVED marker) — verified only the bell's 4 ids left the file — cost if wrong: none
- Task 1: Ruling: history lines that name the Thunder Bell in docs/SYNC-BOARD.md, docs/handoff and dev/quality/audit.md stay, as records of what happened; the Global Constraint targets live references — cost if wrong: a few words of history
- Task 1: Ruling: no toolchain here, so the test command is the reference grep plus parse checks; Steps 4-5 build and selftest go to Main in Task 8 — cost if wrong: a compile error found by Main
- Task 2: Ruling: GardenData.plot treats a record as stale once it is not Thriving and its last visit is older than the longest Thriving time (base x variety multiplier); the plan left 'stale' open — cost if wrong: points from a long-gone visit kept a little longer
- Task 3: Ruling: inside an active Cross Stake area a visit doesn't feed Thriving at all (Review Focus 2: unchanged) — cost if wrong: crossing crops miss the growth bonus until phase 2's Garden Post
- Task 3: Ruling: visitable() checks wantsVisit with the base Thriving time, not the variety-boosted one, so a bee's crop search doesn't scan 243 blocks per candidate — cost if wrong: bees revisit long-lasting variety plots slightly earlier than needed
- Task 3: Ruling: the selftest rig box grows from 14 to 27 blocks wide (findAir) to fit the garden row at y+3; test records are removed from GardenData and PollinationData on cleanup — cost if wrong: none
- Task 3: Ruling: steps 2 and 4 (build + selftest RED/GREEN) run on Main's bench in Task 8; the task-done command here is the plain-Java suite as a regression guard — cost if wrong: a failing selftest found by Main
- Task 4: Ruling: step 0 checked MA's 1.20 branch source (MysticalCropBlock.randomTick calls super.randomTick; Forge's CropBlock patch fires onCropsGrowPost) instead of javap on the jar, which isn't here — no mixin — cost if wrong: Thriving speeds up vanilla crops only; Main's bench run of garden_growth_scenario.py will show it
- Task 4: Ruling: the essence selftest feeds the same one-essence list through Pollination.harvest for a Thriving and a Healthy crop (with a test override for the chance) instead of comparing Block.getDrops, which is random — cost if wrong: none
- Task 4: Ruling: build, selftest and the growth bench run (steps 2, 4) go to Main in Task 8 with tools/bench/garden_growth_scenario.py ready to run — cost if wrong: findings come later
- Task 5: Ruling: wrote GardenFx and the particle before the selftest checks, and the selftest can't run here, so RED was never observed — checks are the plan's three; Main runs them in Task 8 — cost if wrong: a check that passes for the wrong reason.
- Task 5: Ruling: GardenFx.pass has an overload taking watched/stillACrop predicates so the selftest counts only its own plots (a real world may already hold Thriving crops near the player) — cost if wrong: none to players; test seam only.
- Task 5: Ruling: unloaded plots are kept during prune (not loaded to check), so the pass never loads chunks — cost if wrong: a few stale records until they age out.
- Task 5: Ruling: the Thriving burst in Pollination.visit is 8 glints with no speed instead of WAX_ON — matches the approved look — cost if wrong: burst too faint, tune in game.
- Task 5: Ruling: build, selftest and the in-game look deferred to Main (no toolchain here); listed in the handoff — cost if wrong: compile error found later.
- Task 6: Ruling: Jade registers for CropBlock and StemBlock instead of also keeping MysticalCropBlock — MA crops are CropBlocks, and registering a subclass and its parent could show the lines twice — cost if wrong: Jade lines missing on MA crops (check in game).
- Task 6: Ruling: thriving-time check uses the configured THRIVE_TICKS (minus 10) like the other garden checks, not a literal 11990..12000 — same values at defaults, survives a config change — cost if wrong: none.
- Task 6: Ruling: Jade config label renamed to "Mystical Bees crop health and pollination" (uid unchanged, so players' settings carry over) — cost if wrong: a label.
- Task 6: Ruling: selftest and the client look deferred to Main (no toolchain); Colten's PC not used without asking — cost if wrong: compile error found later.
- Task 7: Ruling: the book says "purple shimmer", not the plan's "golden shimmer" — Colten replaced the gold art with purple and approved it — cost if wrong: none.
- Task 7: Ruling: the quest is a side quest hanging off Bloom Pollen (shown just below it) with ids drawn after all other quests, not inserted into the line — inserting it would move every later quest's id and reset players' progress — cost if wrong: it sits beside the line instead of in it.
- Task 7: Ruling: Jade usage lives on the "What Thriving Is" entry's third page rather than its own entry, and the tips page links it — cost if wrong: a reader looks in the wrong spot.
- Task 7: Ruling: the book read in game and the Recipes selftest step are deferred to Main — cost if wrong: a formatting slip found later.
- Task 8: Ruling: step 1's full bench run can't happen here (no toolchain, no bench server); the handoff lists it as Main's first job and pastes only the plain-Java summary — cost if wrong: a compile or selftest failure found by Main.
- Task 8: Ruling: the board on this branch was reset to origin/main's newer board before adding the #193 row and log line, so Main's own updates aren't overwritten on merge — cost if wrong: a merge conflict if Main edits the board again first.
- Final: Ruling: re-graded "SimpleParticleType constructor protected" from Minor to Important — a failed build ships nothing — fixed with an anonymous subclass — cost if wrong: none.
- Final: Ruling: "half-grown rule cuts Thriving growth to ~1.2x on fresh MA crops" not fixed — it changes the design, and Colten's rule is to ask — asked him — cost if wrong: the book overstates the speed-up until he answers.
- Final: Ruling: "plain bee replaces the matching bee's mark on Honeybloom/Inferium" not fixed — which bonus should win is his call — asked him — cost if wrong: matching-bee essence chance swapped for pollen on those two crops (old behaviour).

## Deferred small issues from the review
- on huge farms the same ~660 plots always get the shimmer (fixed map order); start at a random offset.
- Jade says "Healthy (a bee visit can make it Thriving)" on Cross Stake crops and young MA crops; book's "half grown" line isn't true for vanilla crops; config comments for visitRadius and thrivingTicks are out of date.
- Thriving essence may roll twice on Inferium if both mixins call harvest; check on the bench.
- the re-entry check passes by construction (setBlock never posts CropGrowEvent); behaviour correct.
- /mysticalbees tend (op only) ships in the jar.
- every bee now diverts to crops about every 30 s; watch Productive Bees comb output on the bench.

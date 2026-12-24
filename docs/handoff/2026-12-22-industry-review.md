# Industry review: Duet's Storage and Industry work (Main, 22 Dec)

Branch: `main-session/industry-review`, made from Duet's `claude/project-thread-wiqmxr` at 55c44a3f (nothing pushed to Duet's branch).
Scope: Storage and Industry only (`industry-mod`, version 1.13.0). Mystical Bees was not part of this review.

## Results
- Build: compiles after the fixes below (Curios is now converted to Mojang names in the toolchain, `gk_tc/moj/curios-moj.jar`).
- Unit tests: all 28 sets pass.
- In-game bench (game test server): **all 144 required tests pass.**
- `python3 tools/ci/run_checks.py`: 0 problems, 44 warnings (unused-file warnings; the new `sigil_mark_*` textures are found by name in code, so they're fine).
- Starts alone (no Curios, no Create): yes, no class errors.
- Not checked: how anything looks or moves in the real game. Nothing here is TESTED or VERIFIED IN-GAME on the owner's PC.

## Fixes made (in the mod)
1. `Net.java` (Core tab packet) and `client/ClientSetup.java`: two lambda variable names clashed; renamed. These stopped the build.
2. `runecore/RuneCoreBlockEntity.java`: a Core no longer joins another Core (or itself). `rune_core` is in the `assembler_storage` tag, so the Core joined itself and counting its storage looped forever: a server crash.
3. `machine/MachineBlockEntity.java` (Wisdom): with no tank in reach, leftover experience is no longer kept at 1 (it drops to 0), so a tank placed later doesn't get a stray point.
4. `vat/MixingVatBlockEntity.java`: brewing from water now uses the last drip too. A bucket (1000 mB) is three bottles of 333 mB; the 1 mB left over kept the Vat looking non-empty.

## Fixes made (in the bench)
- `TestMod.java`: tests whose machines reach far (Rune Core 24 blocks, Reach and Kindling sigils, the Quarry) now each run in their own batch, and every batch's rigs are taken down the moment its last test ends (chests emptied first so nothing spills). Before, a Core left over from one test drained the chests of later tests, which caused most of the 13 failures (Sorting Station, Reach, Kindling, Quarry, Assembler with Core, smelters).
- `OreTests.brushingTurnsUpFinds` runs in its own batch: it changes a config value mid-run.
- `RuneTests.reachBringsTheSmelterItsOreAndFuel` reports where every item ended up when it fails.

## For the owner to decide (not changed)
- Two recipes fill the whole 3x3: `quarry_controller` and `resonance_cell`. The rule is to shape recipes like the item; a machine block can be close to full (the furnace is 8/9), but these are worth a look.
- Screens: the new ones are the Rune Core (storage and crafting) and the Quarry Controller (settings), which both fit the rules. No machine got a screen.

## Still needed before the one big install
- The owner's look at every new model, texture and animation (Vat, Rune Core and pylons, Wisp Lanterns, Quarry and pillars, tanks, Scrying Orb, spectacles, sigil marks).
- In-game play on the PC.
- Then Main installs everything at once with the owner's OK (Industry 1.13.0, plus Mystical Bees from `main-session/mb-batch2-bench-fixes` with its version bumped).

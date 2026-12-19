# Sorting Crate tiers, channels and the Stamp — Implementation Plan

> **Status (16 Dec 2026):** IMPLEMENTED and RELEASED in Industry (bench crate_tiers 29). The checkboxes below were never ticked. Not VERIFIED IN-GAME.

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Four Sorting Crate tiers four Hearth Smelter tiers (Parallel removed), four Mechanical Press tiers, (Wooden, Iron-bound, Emberbrass, Moonsilver) each adding a behaviour, Moonsilver channels tuned with a dyed fork, Leafy's longer reach and crate memory, and the Stamp + ink system that keeps Leafy out of containers.

**Architecture:** Industry owns the crates (one `SortingCrateBlock`/`BlockEntity` pair parameterised by a `CrateTier` enum, four registered blocks), the fork, Reach and the channel store (`ChannelStore` SavedData). Buddies owns the Stamp, ink, the stamp store (`StampStore` SavedData synced per chunk) and its client renderer, and Leafy's changes; Buddies still has no code link to Industry (tag `#aof_buddies:leafy_inbox` + `CrateFaces`). Tests are bench scenarios over RCON (as before) plus debug commands that call the same APIs a player's click does.

**Tech Stack:** Forge 1.20.1 (47.4.28), Java 17, `tools/build_mod.sh` (no Gradle), Python data gen (`tools/industry_data/gen.py`), PIL art (`tools/industry_art/v5`), bench server `/home/claude/testbench` with `tools/bench/*.py`.

**Spec:** `docs/superpowers/specs/2026-12-07-crate-tiers-design.md`

## Global Constraints

- Capacities (inbox + unsure): Wooden 45+9, Iron-bound 72+9, Emberbrass 99+9, Moonsilver 126+9. Upgrade slots 1/2/3/4.
- Speed: 1.5^n faster per Speed upgrade (max 4), same item as the machines. Reach: +4 blocks gather radius each (max 4); base radius 4.
- Depot chains: at most 16 touching crates, Iron-bound or better.
- Channels: key = owner UUID + dimension + (colourA, colourB); 256 per owner per dimension; crate must be empty to change channel.
- Stamp: 64 uses per inking; 16 dye colours + glow flag; 5x5 mark snapped to the 16x16 grid on the clicked face; one mark per container.
- Leafy: search 32 across (±32 from centre, i.e. `HOME_RADIUS = 32`), ±10 vertically; crate memory per Leafy, same dimension, loaded chunks only.
- Items spill when a crate is broken; crafting a tier carries only upgrades, channel and settings (no contents).
- Existing `aof_industry:sorting_crate` blocks load unchanged as Wooden. Existing `aof_buddies:sorting_crate` migration keeps working.
- Player-facing text natural and short (lang files). No copied all-rights-reserved assets.
- Previews of anything visual not already approved go to the user before install.

## Review Focus

- A crate on a channel broken while another crate on that channel is open: no duplication, inventory lives in `ChannelStore` only.
- Depot spill between two crates that are both full, or a ring of crates: no infinite loop, no item loss.
- Crafting a tier with a crate whose NBT holds items (placed with ctrl-pick or from old saves): the result carries no items.
- Stamp on a container that is then replaced by another block at the same position (piston, `/setblock`): mark removed.
- Leafy's remembered crate unloaded or broken: he falls back to nearby crates, no crash, memory cleared when broken.

---

### Task 1: CrateTier and four crate blocks with sized storage

**Files:**
- Create: `industry-mod/src/com/aof/industry/crate/CrateTier.java`
- Modify: `industry-mod/src/com/aof/industry/crate/SortingCrateBlock.java`, `SortingCrateBlockEntity.java`, `industry-mod/src/com/aof/industry/Registry.java`
- Modify: `tools/industry_data/gen.py` (blockstates, models, loot tables keep name, `#aof_buddies:leafy_inbox` tag gets all four), lang
- Test: `tools/bench/crate_tiers_scenario.py`

**Interfaces:**
- Produces: `enum CrateTier { WOODEN(45,1), IRON(72,2), EMBERBRASS(99,3), MOONSILVER(126,4); int inbox(); int size() /* inbox+9 */; int upgradeSlots(); }`
- Produces: `SortingCrateBlockEntity(BlockPos, BlockState)` reads its tier from `((SortingCrateBlock) state.getBlock()).tier()`; `CrateTier tier()`; `IItemHandler inbox()`, `IItemHandler unsure()` as today; slots `0..inbox-1` inbox, `inbox..size-1` unsure.
- Produces: registry ids `aof_industry:sorting_crate`, `iron_sorting_crate`, `emberbrass_sorting_crate`, `moonsilver_sorting_crate`; one BE type for all four.

- [ ] **Step 1: Write the failing scenario** `crate_tiers_scenario.py`: places each tier with `/setblock`, fills it with `/item replace block ... container.N` up to its last slot, reads back with `data get block`; asserts slot `size-1` exists and slot `size` is refused, and that a Wooden crate saved by the 1.0.0 jar (placed before the swap) still holds its 54 stacks.
- [ ] **Step 2: Run it against the current jar.** Expected: FAIL (unknown block `iron_sorting_crate`).
- [ ] **Step 3: Implement** `CrateTier`, per-tier blocks, sized `SimpleContainer`, NBT save/load unchanged in format (`Items` list) so old crates load.
- [ ] **Step 4: Build, install on bench, run.** `tools/build_mod.sh industry-mod /tmp/aof_industry.jar`, copy to `testbench/server/mods`, `start.sh`, `python3 tools/bench/crate_tiers_scenario.py`. Expected: PASS for all four tiers and the old crate.
- [ ] **Step 5: Commit** `feat(crate): four crate tiers with sized storage`.

### Task 2: Crate screen with scroll and upgrade panel; Speed and Reach

**Files:**
- Create: `industry-mod/src/com/aof/industry/crate/CrateMenu.java`, `industry-mod/src/com/aof/industry/client/CrateScreen.java` (replace the ChestMenu-based one)
- Modify: `machine/Upgrade.java` (add `REACH(4)`), `Registry.java` (`reach_upgrade` item), `SortingCrateBlockEntity.java` (upgrade slots after the unsure row, saved under `Upgrades`)
- Modify: `tools/industry_data/gen.py` (Reach recipe: upgrade frame + 4 amethyst shards + 2 spyglass... shape left to builder, vanilla ingredients required), art export of `reach_upgrade`
- Test: `tools/bench/crate_tiers_scenario.py` (extend)

**Interfaces:**
- Consumes: `CrateTier.upgradeSlots()`; machines' upgrade panel texture `upgrade_panel.png`.
- Produces: `int SortingCrateBlockEntity.upgrades(Upgrade u)` (count installed); `double speedFactor()` = `Math.pow(1.5, upgrades(SPEED))`; `int gatherRadius()` = `4 + 4 * upgrades(REACH)`.
- Produces: `CrateMenu` shows 9 columns, 6 visible inbox rows with a scrollbar (scroll offset synced via `ContainerData`), the unsure row fixed below, upgrade slots in the side panel (only Speed/Reach accepted; slot count = tier's). Shift-click: player → inbox; unsure → player.

- [ ] **Step 1: Extend the scenario**: put 4 Speed + 1 Reach into an Emberbrass crate's upgrade slots via `/item replace`; assert a 5th Speed is refused, a Parallel upgrade is refused, and a Wooden crate accepts only 1 upgrade total.
- [ ] **Step 2: Run.** Expected: FAIL (no upgrade slots).
- [ ] **Step 3: Implement** upgrade slots, `REACH`, menu and screen. Screen fits a 320x240 scaled window (check `imageHeight <= 222`).
- [ ] **Step 4: Build, install, run scenario.** Expected: PASS. Render the screen layout offline for the preview set (Task 9) since the bench cannot draw screens.
- [ ] **Step 5: Commit** `feat(crate): crate screen with scroll, Speed and Reach upgrades`.

### Task 3: Tier crafting that carries upgrades and channel

**Files:**
- Create: `industry-mod/src/com/aof/industry/crate/CrateUpgradeRecipe.java` (extends `ShapedRecipe`, serializer `aof_industry:crate_upgrade`)
- Modify: `Registry.java` (serializer), `tools/industry_data/gen.py` (three recipes per spec), `DebugCommand.java` (`/aofi craft <recipeId> <centreNbt>` assembles the recipe with each ingredient's first item and the given centre stack, prints the result's NBT)
- Test: `tools/bench/crate_craft_scenario.py`

**Interfaces:**
- Produces: `CrateUpgradeRecipe.assemble` copies from the centre crate's `BlockEntityTag` only `Upgrades` and `Channel` into the result's `BlockEntityTag`; never `Items`.
- Consumes: Task 2's `Upgrades` NBT layout; Task 5's `Channel` tag (copied blindly if present).

- [ ] **Step 1: Write the scenario**: `/aofi craft aof_industry:iron_sorting_crate {BlockEntityTag:{Upgrades:[{id:"aof_industry:speed_upgrade",Count:2b}],Items:[{Slot:0b,id:"minecraft:diamond",Count:64b}]}}`; assert the printed result is `iron_sorting_crate` with the Speed upgrades and no `Items`. Same for Emberbrass→Moonsilver with a `Channel` tag.
- [ ] **Step 2: Run.** Expected: FAIL (unknown command / recipe).
- [ ] **Step 3: Implement** the recipe class, serializer, the three recipes (exact ingredients from the spec) and the debug command.
- [ ] **Step 4: Build, install, run.** Expected: PASS; also `/reload` shows no recipe errors in the log.
- [ ] **Step 5: Commit** `feat(crate): Mekanism-style tier crafting`.

### Task 4: Iron-bound depot and Emberbrass gatherer

**Files:**
- Modify: `SortingCrateBlockEntity.java` (tick), Create: `industry-mod/src/com/aof/industry/crate/Depot.java`
- Test: `tools/bench/crate_behaviour_scenario.py`

**Interfaces:**
- Produces: `static List<SortingCrateBlockEntity> Depot.network(Level, BlockPos)` — breadth-first over the 6 neighbours, Iron-bound or better, max 16, visited set (rings safe).
- Produces: inbox insertion (`inbox()` handler) tries this crate first, then the network in BFS order, returning the true remainder (simulate honoured). Gatherer: every `round(20 / speedFactor())` ticks, Emberbrass+ pulls `ItemEntity`s (not picked-up-delay, alive) within `gatherRadius()` into the inbox network; anything that doesn't fit stays on the ground.

- [ ] **Step 1: Write the scenario**: (a) two touching Iron-bound crates, hopper feeding the first with 100 stacks: assert the first is full and the second holds the rest, total count conserved; (b) a ring of 4 full crates plus a hopper: assert the hopper keeps its items and the server tick stays under 50 ms (`/forge tps`); (c) an Emberbrass crate with 3 item stacks summoned 3 blocks away and one 6 blocks away: after 5 s, the near three are inside and the far one is on the ground; with 1 Reach the far one comes in too; (d) a Wooden crate next to an Iron-bound one does not join.
- [ ] **Step 2: Run.** Expected: FAIL.
- [ ] **Step 3: Implement** `Depot`, the spilling inbox handler, gatherer tick with a particle puff and the vanilla item pickup sound.
- [ ] **Step 4: Build, install, run.** Expected: all four cases PASS, counts conserved.
- [ ] **Step 5: Commit** `feat(crate): Iron-bound depot and Emberbrass gatherer`.

### Task 5: Moonsilver channels and the Tuning Fork

**Files:**
- Create: `industry-mod/src/com/aof/industry/crate/ChannelStore.java` (SavedData on the overworld), `TuningForkItem.java`, `ForkDyeRecipe.java` (special recipe: fork + dye; fork + water bucket clears)
- Create: `industry-mod/src/com/aof/industry/client/CrateGemRenderer.java` (BER drawing the two lid gems), Jade line via `IBlockComponentProvider` only if Jade is present (reflection-free: put the provider in a class loaded only when `ModList.isLoaded("jade")`)
- Modify: `SortingCrateBlockEntity.java` (Moonsilver: when `channel != null`, `inbox()`/`unsure()`/menu container read and write the channel's `SimpleContainer`; own storage unused and must be empty), `DebugCommand.java` (`/aofi tune <pos> <owner> <dyeA> <dyeB>` calls the same `TuningForkItem.tune` the item uses)
- Test: `tools/bench/crate_channel_scenario.py`

**Interfaces:**
- Produces: `record ChannelKey(UUID owner, ResourceKey<Level> dim, DyeColor a, DyeColor b)`; `SimpleContainer ChannelStore.get(MinecraftServer).container(ChannelKey)` sized 135; saved as one list per key.
- Produces: `static InteractionResult TuningForkItem.tune(SortingCrateBlockEntity crate, Player owner, DyeColor a, DyeColor b)`; fork NBT `ProngA`/`ProngB` (dye ids); crate NBT `Channel{Owner,A,B}`; synced to client for the gems (`getUpdateTag`).

- [ ] **Step 1: Write the scenario**: two Moonsilver crates 200 blocks apart (forceloaded), tuned red/blue for the same owner; `/item replace` into crate 1 slot 0; assert crate 2 slot 0 has it. Tune a third crate blue/red: assert it is empty and separate. Try to retune a non-empty crate: assert refused. Break crate 1 with `/setblock air destroy`: assert no items drop and crate 2 still has them (no duplication). Different owner, same colours: separate.
- [ ] **Step 2: Run.** Expected: FAIL.
- [ ] **Step 3: Implement** store, fork (prong dyeing, water clears, sneak-use un-tunes), crate behaviour, gem BER, Jade line, lang.
- [ ] **Step 4: Build, install, run.** Expected: PASS, including the no-duplication break case.
- [ ] **Step 5: Commit** `feat(crate): Moonsilver channels and Tuning Fork`.

### Task 6: Leafy's reach and crate memory

**Files:**
- Modify: `buddies-mod/src/com/aof/buddies/leafy/OrganizeChestsGoal.java` (`HOME_RADIUS = 32`, vertical 10, include remembered crate), `TravelerStaffItem.java` (`useOn` a block in `#aof_buddies:leafy_inbox`: owner's tamed Leafys within 32 remember it), `LeafyTravelerEntity.java` (NBT `HomeCrate`, long pos + dim)
- Test: `tools/bench/leafy_reach_scenario.py`

**Interfaces:**
- Consumes: `CrateFaces.isCrate/inbox/unsure`.
- Produces: `Optional<BlockPos> LeafyTravelerEntity.homeCrate()`; `void rememberCrate(BlockPos)`; cleared when that position no longer holds a crate. Debug: `/leafy remember <pos>` uses the same method.

- [ ] **Step 1: Write the scenario**: chests 28 blocks away and 9 blocks above Leafy's home: assert he sorts into them (would fail at 16/6). Crate placed 60 blocks away, remembered via `/leafy remember`: assert its inbox empties into the chests. Break the crate: assert the memory clears (NBT) and nothing crashes.
- [ ] **Step 2: Run.** Expected: FAIL.
- [ ] **Step 3: Implement.** The survey scans chunks only within the new box; the remembered crate is added as a `Box` if its chunk is loaded (`getChunkNow`).
- [ ] **Step 4: Build buddies, install, run this scenario plus the old `crate_scenario.py` and `leafy_scenario.py`.** Expected: all PASS (old behaviour unchanged).
- [ ] **Step 5: Commit** `feat(leafy): 32-block reach and remembered crate`.

### Task 7: Stamp, ink and the keep-out rule

**Files:**
- Create in `buddies-mod/src/com/aof/buddies/stamp/`: `StampItem.java`, `InkItem.java`, `InkRecipes.java` (special recipes: ink sac + dye → ink; ink + glow ink sac → glow ink; stamp + ink → inked stamp), `StampStore.java` (SavedData per level: `Map<Long, Mark>`), `Mark.java` (`record Mark(Direction face, int u, int v, DyeColor colour, boolean glow)`), `StampNetwork.java` (packets: chunk marks on `ChunkWatchEvent.Watch`, single add/remove), `StampEvents.java` (removal when the block entity is gone: `BlockEvent.BreakEvent` + a check on chunk load and on `NeighborNotify` for replaced blocks)
- Create: `buddies-mod/src/com/aof/buddies/stamp/client/StampRenderer.java` (`RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS`; quad on the face plane of `state.getShape(level,pos).bounds()` pushed out 0.001; texture `stamp_mark.png` 5x5 tinted; full-bright when glow)
- Modify: `OrganizeChestsGoal.java` (skip stamped positions in `survey`), `LeafyCommand.java` (`/leafy stamp <pos> <face> <u> <v> <colour> [glow]` calls `StampItem.apply`), `BuddiesMod.java` (register), lang, item models (stamp pad and ink layers tinted via `RegisterColorHandlersEvent.Item`)
- Art: export `stamp.png` (wood with grayscale pad layer `stamp_pad.png`), `ink.png` (jar) + `ink_fill.png` (grayscale), `stamp_mark.png`, from `crate_items.py`
- Test: `tools/bench/stamp_scenario.py`

**Interfaces:**
- Produces: `static boolean StampItem.apply(ServerLevel, BlockPos, Direction face, Vec3 hit, ItemStack stamp)` — snaps `hit` to the face's 16x16 grid (`u,v` = clamp(floor(local*16), 2, 13) so the 5x5 mark stays on the face), stores the mark, uses 1 charge; `static boolean StampStore.isStamped(Level, BlockPos)`.
- Produces: stamp NBT `Ink{Colour, Glow, Left}` (Left 0..64, bar shown when inked); ink NBT `Colour`, `Glow`.

- [ ] **Step 1: Write the scenario**: Leafy organizing with a stamped chest that matches the haul's theme: assert he puts nothing in and takes nothing out, while an identical unstamped chest is used. Stamp via `/leafy stamp` on a barrel then `/setblock ... air`: assert `StampStore` no longer has it (dump via `/leafy stamps`). Craft check via `/leafy craft` is not needed: recipes are verified by `/reload` with no errors plus the ink count rule checked in `apply` (assert `Left` drops 64→63 and a dry stamp refuses).
- [ ] **Step 2: Run.** Expected: FAIL.
- [ ] **Step 3: Implement** items, recipes, store, sync, removal, renderer, Leafy skip, lang (tooltip text from the spec).
- [ ] **Step 4: Build, install, run this scenario and `crate_scenario.py`.** Expected: PASS. The renderer cannot be checked on the bench: say so; it is checked in game by the user.
- [ ] **Step 5: Commit** `feat(stamp): stamp, ink and the keep-out mark`.

### Task 8: Textures, models and lang for everything

**Files:**
- Modify: `tools/industry_art/v5/export.py` (crate tier textures front/side/top/bottom per tier from `crate_tiers.texture`, `tuning_fork.png` + `tuning_fork_prong.png` (grayscale tip layer tinted per prong), `reach_upgrade.png`; skip deleting `sorting_crate*`), `crate_items.py` exports for buddies (stamp, ink, mark)
- Modify: `tools/industry_data/gen.py` (block/item models per tier, fork model with two tinted layers), lang en_us for all new items and messages

**Interfaces:**
- Consumes: approved art grids in `crate_tiers.py`, `crate_items.py`.

- [ ] **Step 1: Export and check**: run the exporters; render every new texture in a gray inventory slot at true size and 8x beside the approved previews (`review.py`); compare pixel-for-pixel with the approved grids.
- [ ] **Step 2: Build both mods; start the bench; grep the log for missing model/texture warnings for our namespaces.** Expected: none.
- [ ] **Step 3: Commit** `art: crate tiers, fork, reach, stamp and ink assets`.

### Task 9: Hearth Smelter tiers (Parallel removed)

**Files:**
- Create: `industry-mod/src/com/aof/industry/machine/SmelterTier.java`
- Modify: `HearthSmelterBlockEntity.java` (`lanes()` = tier lanes, `MAX_LANES = 7`, slots IN 0-6, OUT 7-13, FUEL 14, UPG 15-18; NBT of 1.21.0 smelters: lane slots 0-4/5-9/10/11-14 remapped on load when `Layout` tag is absent), `MachineBlock`/`Registry` (four smelter blocks, one BE type), `Upgrade.java` (remove `PARALLEL`), `SmelterMenu.java`/`SmelterScreen.java` (up to 7 lane columns; only the tier's upgrade slots active), `CrateUpgradeRecipe` reused for smelter tiers (carries `Upgrades`), `MachineRenderers` (tier trim on the smelter model)
- Modify: `tools/industry_data/gen.py` (drop Parallel recipe, model, lang; three smelter tier recipes from the spec; models/loot/blockstates per tier), art: smelter tier trims in `v5/machtex.py` (preview to the user before export)
- Test: `tools/bench/machine_scenario.py` (replace the Parallel cases)

**Interfaces:**
- Produces: `enum SmelterTier { HEARTH(1,2), IRON(3,3), EMBERBRASS(5,4), MOONSILVER(7,4); int lanes(); int upgradeSlots(); }`; registry ids `hearth_smelter`, `iron_hearth_smelter`, `emberbrass_hearth_smelter`, `moonsilver_hearth_smelter`.
- Consumes: `CrateUpgradeRecipe` from Task 3 (serializer copies `Upgrades` only).

- [ ] **Step 1: Rewrite the Parallel cases in `machine_scenario.py`**: each tier with 7 stacks of raw iron in its inputs smelts in exactly `lanes` lanes at once (Speed 0: 1/3/5/7 ingots after one smelt time); `aof_industry:parallel_upgrade` is an unknown item; a 1.21.0-format smelter NBT loads with its input, output, fuel and upgrades in the right slots.
- [ ] **Step 2: Run.** Expected: FAIL.
- [ ] **Step 3: Implement**; preview tier trims and the 7-lane screen offline, send to the user, wait for approval before exporting art.
- [ ] **Step 4: Build, install, run `machine_scenario.py` and `industry_scenario.py`.** Expected: PASS; fuel and Speed numbers unchanged from the 1.21.0 report for the Hearth tier.
- [ ] **Step 5: Commit** `feat(smelter): smelter tiers replace Parallel`.

### Task 10: Mechanical Press tiers

**Files:**
- Create: `industry-mod/src/com/aof/industry/machine/PressTier.java`
- Modify: `MechanicalPressBlockEntity.java` (one stroke completes `min(tier.batch(), affordable)` recipe runs; die damage and fuel per run), `Registry.java` (four press blocks, one BE type), `MachineRenderers` (renderers for all four), `tools/industry_data/gen.py` (three recipes, models, loot, lang), art: press tier trims (previewed with the smelter's)
- Test: `tools/bench/machine_scenario.py` (press cases)

**Interfaces:**
- Produces: `enum PressTier { BASE(1), IRON(3), EMBERBRASS(5), MOONSILVER(7); int batch(); }`; ids `mechanical_press`, `iron_mechanical_press`, `emberbrass_mechanical_press`, `moonsilver_mechanical_press`.
- Consumes: `CrateUpgradeRecipe` (copies `Upgrades` and the die slot item `Die`).

- [ ] **Step 1: Add press cases**: Moonsilver press with 64 raw iron and a crushing die crushes 7 per stroke (count after one stroke time); die wear rises by 7; with only 4 inputs it presses 4; base press still 1 and the 1.21.0 numbers hold.
- [ ] **Step 2: Run.** Expected: FAIL.
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Build, install, run `machine_scenario.py`.** Expected: PASS.
- [ ] **Step 5: Commit** `feat(press): press tiers`.

### Task 11: Release

- [ ] **Step 1:** Run every bench scenario (`crate_tiers`, `crate_craft`, `crate_behaviour`, `crate_channel`, `leafy_reach`, `stamp`, old `crate`, `leafy`, `machine`); save output to `tools/bench/crate_tiers_report.txt`.
- [ ] **Step 2:** Bump `aof_industry` to 1.1.0 and `aof_buddies` to 1.27.0; copy jars to `overrides/mods/` (remove old ones), pack version 1.22.0, README "New in 1.22.0" (natural text: tiers, channels, stamp and ink, Leafy's reach), rebuild the pack zip, commit and push `main`, mirror to `unpack-pack`.
- [ ] **Step 3:** Install on the PC main instance (swap waiter if the game is running), verify hashes.
- [ ] **Step 4:** Tell the user plainly what is bench-tested and what needs an in-game look (screens, gem and stamp rendering, glow ink, particles).

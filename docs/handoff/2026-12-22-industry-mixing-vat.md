# Mixing Vat built, waiting for its compile and bench run (22 Dec 2026, Duet)

Branch `claude/project-thread-wiqmxr` (cut from `main-session/industry-ch1` at e244c26). Board row #190.
Owner, 21 Dec 21:21: approved the preview and the plan ("Build it"); 21:10: compile and bench-test after each piece.

## For the Industry chat: please compile, fix what the compiler finds, and run the bench
Duet's cloud session has no toolchain, so **none of this has been compiled against Minecraft or run in a game.** Checked here:
unit tests (VatMotion 25/25, VatRules 19/19, all other suites pass through `run_checks`), `run_checks` 0 problems, model
checks in `models.py`, and a syntax-only `javac` pass.
1. `tools/build_mod.sh industry-mod <jar>`; fix compile errors (likeliest spots: Forge/JOML calls in `MixingVatRenderer`, the
   anonymous `FluidTank` and `ItemStackHandler` in `MixingVatBlockEntity`, `DyeColor.getColor(ItemStack)` in `VatRecipes`).
2. `tools/bench/gametest/run.sh`: new `VatTests` (7: mounts, heat, brewing a bucket into 3 awkward potions, 9 bottles need 3
   wart, dyeing 4 wool keeps the water, no Create brass, sneak takes back the last item). Farmer's Delight isn't needed for them.
3. Not checkable without a client: the renderer (paddle, brew surface, floating items), smoke particle, block models in game.

## What's built
- `vat/VatMotion` (paddle beats: rest against the north or south rim, lift, pick-up, eased stir with drag and lead, slow, slide
  back to the rim, knock, settle), `vat/VatRules` (bottles from water, brews needed, Create heat names, recipe matching with
  backtracking, most-ingredients-wins, what counts as dyeing). No Minecraft classes; unit-tested.
- `vat/VatRecipes`: reads `create:mixing` and `farmersdelight:cooking` by name (reflection, like `MachineBook`), dyeing from
  crafting recipes, our own `aof_industry:vat_mixing` (`vat/VatRecipe`, JSON in its javadoc; no recipes shipped yet). Leaves out
  outputs in `aof_industry:vat_denied` (items: ingots, nuggets, storage blocks, raw materials; fluids: molten tags, and any fluid
  whose id says molten), superheated recipes, two-fluid recipes.
- `vat/MixingVatBlock`: MOUNT (stand, campfire, campfire_lit, hang) from the block below and a vertical chain above.
- `vat/MixingVatBlockEntity`: 9 input stacks, 6 output stacks, a tank (config, 4000 mB), or a potion in bottles; blaze brews;
  meal servings that need their container. Right-click/drop/pipe in; empty hand out; bottle/bowl/bucket for potions, meals,
  liquid; sneak-empty-hand takes back the last ingredient. A recipe with 2+ ingredient kinds beats brewing. Heat from
  `aof_industry:vat_heat_sources` (LIT honoured; Create's blaze burner by its blaze property). Comparator: full when something
  is finished, else how full. Item handler: inputs in, outputs out, plus potions/meals out when bottles/bowls were piped in.
- Client: `MixingVatRenderer`, `VatSmokeParticle` (colour passed as the particle's speed), particle json `vat_smoke`.
- Data: models and blockstate from `tools/industry_art/vat/models.py` (cutout; bail at 45 degrees, pot 1.5 px lower when
  hanging, owner told), tags (heat sources, denied items and fluids, pickaxe), recipe (cauldron, 2 steel plates, stick, 3 bricks,
  shown to the owner with the preview), loot table, lang, JEI info and catalysts (brewing, Create mixing, FD cooking).
- Config `[mixing_vat]`: createMixing, cookingPot, brewing, dyeing, dropItemsIn, capacity, brewTicks, dyeTicks.

## Known gaps
- Farmer's Delight's cooking experience isn't given out. No JEI category for our own vat recipes (none exist yet).
- The Vat isn't an Assembler machine yet (rest of Ch 8).
- Journal page waits for the Journal pass.

## Also asked (21 Dec 21:22)
Colten asked Duet to redo the designs and animations of the recently added blocks. Duet asked which ones (Reclaimer, Sorting
Station and chest filters, Assembler, Transfer Arm, Conveyor and Item Filter) and is waiting for his answer.

## 22 Dec 04:45: the five blocks redone, and floating items for the Assembler (Duet, same branch, nothing compiled)
Owner approved each preview. All art is drawn at vanilla's pixel density; previews are drawn from the shipped models and the
game's own motion code (PoseDump.java next to each preview script).
- **Reclaimer, Sorting Station:** new art and motion (ReclaimMotion rewritten, SortMotion landing hop).
- **Assembler:** workshop colours (owner's pick, option A) and a full detail pass: every visible face has its own patch on
  `textures/block/assembler_body.png`, painted by `tools/industry_art/assembler_medieval/body.py` (the shared workshop
  painter: stone, wood, iron, brass, steel, boiler, gauge, lens). Stepped plinth, chamber corner straps, cornice. The renderer's
  moving parts still use `assembler_medieval.png` (regions unchanged).
- **Transfer Arm:** new models on the same pivots (`tools/industry_art/arm/models.py`, texture `transfer_arm.png` from the same
  painter). `ArmMotion.Pose` gained `sway` and `tilt` (the wrist's follow-through); `TransferArmRenderer` turns the wrist, jaws
  and held item about the wrist point; a 0.6 px pop after the grip is fixed. ArmTest 17/17.
- **Conveyor and Item Filter:** texture detail pass (same layout). `BeltMesh`: the lower half of each side steps in 0.5 px under
  the rail, bearing caps at open ends, feet are two legs on pads with a tie bar. ConveyorTest 117/117 (shape -1 prints the feet).
- **Assembler floating items** (spec: jobs travel to machines as floating items): `anim/TransitMotion` (beat sheet in its
  javadoc; TransitTest 30/30). `AssemblerBlockEntity`: machine inputs are taken from storage and float from the storage block
  holding them to the machine, going in when they land (up to 4 runs per trip, one trip in the air per machine); results float
  from the machine to the dome lid and are delivered when they land; a step ends only when nothing is in the air; anything in
  the air is saved as held and put down at once on a replan or when broken. `StorageNet.holding()` finds where an item is.
  Client: `AssemblerRenderer.flights()` draws the game's item model (GROUND, so blocks are 3D) turning on three axes, with a
  violet glow (`textures/block/assembler_glow.png`, from `tools/industry_art/transit/glow.py`); `clientTick` leaves a trail of
  violet dust. Render box grows to cover the trips. Bench: machine-test timeouts lengthened, and the furnace test now checks the
  raw iron is in the air at tick 50 and kept by a save.
- **For the Industry chat:** compile and run the bench. Likely error spots: `AssemblerBlockEntity` (Flight record, `land()`,
  `sendRuns`), `AssemblerRenderer.flights()`, `TransferArmRenderer` wrist block, `BeltMesh.boxAt`.
- **Owner to decide (asked separately):** deleting the unused old Assembler atlases (`assembler.png`, `assembler_frame.png`,
  `assembler_arcane.png`) and the arm's old `textures.py`, `arm.py`, `ingame_check.py`; and whether the Assembler should drive
  Tinkers' smeltery now.

## 22 Dec 07:30: Chapter 9, Resonance (Duet)

Plan: `docs/superpowers/specs/2026-12-22-industry-ch9-proposal.md` (APPROVED; owner's changes listed at its top). Art APPROVED:
pocket blocks and crystals, shard, compass, heart, spectacles icon. Worn spectacles sent for OK.

- **New code:** `resonance/` (ResonanceRules, SingingStoneBlock, ResonanceCrystalBlock, ResonancePocketFeature, ResonanceCompassItem,
  SpectaclesItem, Spectacles), `client/ResonanceClient.java`, `client/SpectaclesOverlay.java`; Registry (blocks, items, FEATURES and
  POI_TYPES registers), ServerConfig `[resonance]`, ClientConfig `compassHum`/`compassHumVolume`, Net messages 6 to 8,
  `AssemblerBlockEntity.reach()`.
- **Data:** written by `tools/industry_art/resonance/{art,items,data}.py` (re-runnable; merges tags and lang). Worldgen is vanilla's
  geode with our blocks plus our feature type (rarity from config, Echo Bloom); biome modifier `add_resonance_pockets.json`.
- **Tests:** `tools/bench/javatest/run_resonance.sh` 14/14 here; three new gametests in `ResonanceTests.java` (growth, drops, compass
  finding the stone), not run.
- **For the Industry chat, likely compile spots:** `SpectaclesOverlay.Xray` (RenderType subclass calling `create` with no depth test),
  the `forge:separate_transforms` item model for the worn spectacles, `CompassItemPropertyFunction` lambda, `Equipable` use.
  In game, check: the worn glasses sit on the eyes (my placement is an estimate), pockets generate (`/place feature
  aof_industry:resonance_pocket`; config rarity applies there too, set `pocketRarity` 1 to test), the hum, the outlines.
- **Still to do in Ch 9:** Curios slot for the spectacles (approved in the plan); journal page with the Journal pass.
- **Old file worth deleting (owner to decide):** `tools/industry_data/gen.py` is out of date (no Vat, Arm, Ch 9) and wipes every
  blockstate, model, lang and data file when run.

## 22 Dec 09:10: Ch 9 done on Duet's side; Ch 10 proposed (Duet)
- Worn spectacles APPROVED. Curios support added: `compat/CuriosCompat.java` (worn check), `compat/CuriosClient.java` (draws them on
  the face from the Curios slot), data `data/aof_industry/curios/` and `data/curios/tags/items/head.json`. Needs Curios 5.3+ (uses
  `CuriosApi.getCuriosInventory`); `tools/setup_toolchain.sh` now converts the Curios jar for compiling.
- Ch 10 proposal sent for the owner's OK: `docs/superpowers/specs/2026-12-22-industry-ch10-proposal.md`.

## 22 Dec 09:45: Chapter 10, Holding the Hum (Duet)
Plan `docs/superpowers/specs/2026-12-22-industry-ch10-proposal.md` (APPROVED with both suggestions). Art APPROVED (Cell: iron and brass).
- **Code:** `resonance/` RawResonance (fluid, block, bucket; own registers, always on), ExtractorBlock/BlockEntity (fuel, stone count,
  one per pocket, keeps tank via loot copy_nbt), AttunerBlock/BlockEntity (shards and Raw in, stream particles), CellBlock/BlockEntity
  (stacks fill bottom first, LEVEL 0-8 blockstate), ResonancePhialItem (fill property, mana hook), ResonanceFlow (pure rules);
  `compat/IronsCompat.java` (Iron's `MagicData`, `AttributeRegistry.MAX_MANA`; stops 1 short of full so Iron's regen syncs it);
  ServerConfig `[resonance]` gained the Ch 10 numbers; Spectacles read Cells, Attuner, Extractor.
- **Art/data:** `tools/industry_art/resonance/{liquid,machines,data}.py`.
- **Tests:** `run_resonance_flow.sh` 16/16 here; `HumTests.java` (3 gametests) not run.
- **Likely compile spots:** `RawResonance` static registration order (registers into Registry.BLOCKS/ITEMS from its own class), Iron's API
  names (`io.redspace.ironsspellbooks.api.magic.MagicData`, `...api.registry.AttributeRegistry`), `FluidTank` with a predicate.
  `tools/setup_toolchain.sh` now converts Iron's Spells too.
- **Not done:** Tinkers melting for shards (optional), Cell-to-Cell streams, journal page.

## 22 Dec 16:40 (Duet): owner's Ch 9-11 redesign, and the Phial cut
- **Cut (owner's yes):** the Resonance Phial (item, recipe, models, textures, fill property, config, lang) and `compat/IronsCompat.java`
  (it only served the Phial); `tools/setup_toolchain.sh` no longer converts Iron's Spells. A Cell keeps its charge when broken, so it
  already carries Resonance; Iron's has its own mana potions. The Rune Table will draw from a Cell within 6 blocks instead.
- **Cut (owner):** Ward and Quiet sigils. Ch 11 keeps Kindling, Reach and Glean (Glean proposed; see the Ch 11 proposal).
- **Redesign agreed, previews sent, waiting on "rebuild Ch 9-10":** no Singing Stone concept (the block becomes Budding Resonance, same
  texture); the Extractor has no fuel or tap, draws from every crystal within 6 blocks, crystals dim and go dark (`_dim`/`_dark`
  textures in `art.py`), draining a crystal stops its budding block, drained geodes stay dead (owner's pick; config for regrowth).
  Raw Resonance turns murky violet. The Attuner becomes three stacked blocks: basin, column (three turning rings), crown (floating
  crystal). Art scripts updated in `machines.py`/`art.py`; block assets NOT regenerated and Java not changed yet.

## 22 Dec 19:55 (Duet): Ch 9-10 rebuilt to the owner's redesign (not compiled)
- **Budding Resonance** replaces the Singing Stone (id `budding_resonance`, class `BuddingResonanceBlock`, same texture; POI and compass
  follow). It only grows crystals that are still full.
- **Crystals hold energy:** sliver/bloom/cluster are `ResonanceCrystalBlock.Drainable` with `drain` 0 full / 1 dim / 2 dark (light and
  motes drop with it; `_dim`/`_dark` models and textures). Holds 250 / 600 / 1,500 mB (config). When one goes dark,
  `BuddingResonanceBlock.exhaust` turns the Budding Resonance it grew from into a plain Resonance Block, so a geode is finite
  (`drainedGeodesRegrow`, default false). The Echo Bloom isn't drainable.
- **Extractor:** no fuel, no tap, no stone count, no one-per-pocket rule. Draws 0.5 mB a tick from each charged crystal within 6
  blocks, up to 8 at once, nearest first; blockstate `facing`, `drawing`, `level` 0-8 (multipart belly overlay); client threads of
  light to the fork and a ring now and then; keeps its tank when broken (loot copies `Tank` only).
- **Attuner = three blocks:** `resonance_attuner` (Basin, the block entity: tank, attuning, stream), `resonance_attuner_column`,
  `resonance_attuner_crown` (`AttunerPartBlock`, one `resonance_attuner_part` block entity for client motion only). Works only when
  stacked Basin, Column, Crown; the stream leaves from the Crown. `AttunerRenderer` turns three rings on the Column (ease in and out,
  about two seconds) and floats and turns the Crown's crystal, full bright. Shards no longer go into the Attuner (only the Extractor
  makes Raw Resonance, so nothing is infinite). Rates: 25 Resonance per mB, 50 a tick.
- **Raw Resonance** is murky violet (liquid, bucket, map colour purple).
- **Recipes shaped like the blocks:** Extractor `B B / GSG / PPP`, Basin `P P / P P / BPB`, Column ` G / BGB / G `, Crown
  `B B / R / PBP`.
- **Tests:** `run_resonance_flow.sh` 18/18, `run_resonance.sh` 14/14 here; `HumTests` rewritten (crystals dim and go dark, the root
  dies; the Attuner works only whole and fills Cells bottom first), `ResonanceTests` renamed; gametests not run.
- **Likely compile spots:** `ResonanceCrystalBlock.Drainable` adding a property in `createBlockStateDefinition` of an
  `AmethystClusterBlock` subclass; `AttunerPartBlock.getTicker` returning null on the server; `AttunerRenderer` using
  `MachineRenderers.model` with `LightTexture.FULL_BRIGHT`; the multipart Extractor blockstate.
- **Next:** Chapter 11 (Kindling, Reach, Glean; the Rune Table draws from a Cell within 6 blocks), plan already in the Ch 11 proposal.

## 22 Dec 23:30 (Duet): Chapter 11 built: Rune Table, Runesteel, Kindling, Reach and Glean (not compiled)
- **Rune Table + four Rune Pedestals** (`rune/`): pedestals stand two blocks out on the diagonals. Put the centre item on the table
  by hand, items on the pedestals, then strike the table with any of our hammers or give it a redstone pulse. The ritual
  (`RuneRitualRecipe`, type `aof_industry:rune_ritual`, recipes in `data/aof_industry/recipes/rune_ritual/`) draws its Resonance
  whole from Cells within 6 blocks (`CellBlockEntity.draw`, config `ritualCellReach`). The motion is planned beat by beat in
  `RuneRules` (dip, lift with overshoot, hover, ingredients spiral in and shrink away, glyph drawn, flash, result pops in, heavy fall,
  one small bounce; 84 ticks) and drawn by `client/RuneRenderers`. `run_rune.sh` 18/18 checks it for pops.
- **Rituals:** Runesteel = Steel Ingot + 4 Resonance Shards, 2,000; Blank Sigil x2 = Runesteel + 2 Shards, 1,000; Kindling = Blank +
  2 Ember Charges + 2 Blaze Rods, 5,000; Reach = Blank + 2 Moonsilver Wire + 2 Eyes of Ender, 5,000; Glean = Blank + Sculk Catalyst
  + 2 Bottles o' Enchanting + Lapis Block, 5,000. Crafting: Rune Table `BRB / DDD / D D`, Pedestal ` B / D / DDD`.
- **Sigils bind to a machine face** (sneak-use the sigil on it; sneak-use an empty hand on that face takes it back). One of each kind;
  slots: tiered smelter/press = tier + 1 (base 1, Moonsilver 4), other machines 2. Stored in `MachineBlockEntity` (`Sigils` NBT,
  synced), dropped whole when the machine breaks; `client/SigilMarks` draws each mark on its face, breathing, full bright
  (`textures/block/sigil_mark_*`, 32 px).
- **Kindling:** a fuel-burning machine (or the Ember Boiler, so the whole heat network) lights from Cells within 8 blocks before it
  touches fuel: 100 ticks of fire for 200 Resonance (`kindlingPerTick` 2); with no Resonance it falls back to fuel. Reach won't fetch
  fuel for a kindled machine.
- **Reach:** every second, one stack (up to 16) of something the machine can use floats in from storage within 8 blocks
  (`reachRange`), nearest first, with the Assembler's floating-item motion; from other machines it only takes finished results, never
  from the Rune Table or pedestals. The smelter only takes what it can cook (`reachWants`).
- **Glean:** banks experience from what the machine makes (the smelter: the recipe's own, like a furnace; others 0.1 an item), up to
  level 30's worth (1,395 points). An empty hand takes it all; glass bottles make Bottles o' Enchanting at 8 points each. Breaking the
  machine drops it as orbs.
- **JEI:** a Rune Ritual category (pedestals at the corners, centre in the middle, Resonance cost under the arrow).
- **Tests:** `run_rune.sh` 18/18 here; `RuneTests` gametests (ritual makes Runesteel from a Cell; Kindling smelts with no fuel; slot
  and one-of-each rules; Glean banks and bottles; Reach brings raw gold and coal, leaves dirt) not run.
- **Likely compile spots:** `MachineBlockEntity` sigil section (records `Sigil`/`Flight`, `resultsOnly` handler), `MachineBlock.sigilUse`
  (static, also used by `PressBlock`), `SigilMarks` (`RenderLevelStageEvent.Stage.AFTER_PARTICLES`, `Direction.getRotation`),
  `RuneRenderers` quads, `IndustryJei.RitualCategory`, `RuneRitualRecipe.Serializer` network methods.
- **Next:** Chapter 12 (Floating Items) proposal and previews.

## 23 Dec 01:30 (Duet): Chapter 12 built: the Rune Core (not compiled)

Owner approved the Armillary look, the awakening, the AE2-style Storage tab in three sizes and pylon gems like AE2 cells ("Build it",
22 Dec). Nothing here has been compiled or run; it needs the Industry chat's compile and bench run.

- **Multiblock** (`runecore/`): 5x5 Core Flagstone floor, a Core Pylon at each corner (±2, 0, ±2), the Rune Core in the middle.
  Strike it with a hammer when whole; it wakes over 120 ticks (`CoreRules` beats) and sleeps again if a part is broken.
- **Storage:** each pylon holds one gem (`GemItem`): Rough 8k, Cut 32k, Polished 128k, Radiant 512k items, 63 kinds each, contents
  in the gem's NBT. Sneak with an empty hand takes the gem out whole. Upgrades are Rune Table rituals; `RuneTableBlockEntity.begin`
  copies the gem's tag to the result. `CoreStore` joins the gems with every chest and storage block in range (24 blocks; Wisp
  Lanterns chain the reach 12 blocks each) and our machines' results. Joined chests empty into the gems over time, floating in; a
  chest marked with a sneak-use of the Artificer's Wrench stays joined but isn't emptied. Config: `[rune_core]` in the server config.
- **Screen** (`CoreMenu`, `client/CoreScreen`, packets 9-11 in `Net`, version 4): the Storage tab, three sizes, search (`@mod`), sort
  by count, name or mod, blocks or items only, crafting grid in the medium size. The Craft tab comes with Chapter 13.
- **Renderers** (`client/CoreRenderers`): floor circle lighting from the centre, three rings lifting and tilting, crystal rising,
  shards, beams from each gem coloured by grade, and the turn toward you within 8 blocks (`client/CoreClient`).
- **Art and data:** `tools/industry_art/core/{models,items,data}.py` (run `data.py`); preview `ch12_pylon_gems.png`.
- **Tests:** `tools/bench/javatest/run_core.sh` 18/18 pass here; gametests `CoreTests` added to `TestMod` (not run).
- **Check first when compiling:** JOML calls in `CoreRenderers` (`rotationTo`, `slerp`), `EditBox` focus handling in `CoreScreen`,
  and that the Core's item handler works with the Assembler (tagged `assembler_storage`).

## 23 Dec 02:00 (Duet): Chapter 13 built: the Assembler asks the Core (not compiled)

Owner, 23 Dec: the Craft tab needs an Assembler in the Core's range ("Assembler does it"), so the Assembler stays useful.

- `StorageNet.find`: inside an awake Core's range (`RuneCoreBlockEntity.covering`, cached 5 s), the Assembler's storage is the
  Core's (gems and every joined container, read through `storeNow()`, one `CoreStore` a tick with its kinds cached), plus touching
  storage the Core doesn't join, and its machines are the touching ones plus every machine in the Core's range (`scan` lists them).
  Items float from the Core; results go back into it.
- Machines an Assembler is using are claimed for 2 s (`AssemblerBlockEntity.claimed`) so the Core doesn't empty their results first.
- Kindling machines fall back to Cells within the Core's range around the Core.
- Craft tab: `Net.CoreTab` (packet 12). From the Core it opens the best Assembler in range (yours, then idle, then shortest queue)
  as `AssemblerMenu` with `core` set: tabs drawn on top, kept valid while you stand at the Core. Storage tab goes back.
- Amount is now 1 to 100 on up and down arrows (shift 10, mouse wheel), in the Assembler's own screen too (owner's ask).
- Tall size: your saved recipes show as "Craft" tiles after what's stored; clicking one opens the Craft tab with it picked.
- Test: gametest `anAssemblerInRangeCraftsFromTheCoreAndPutsItBack` (not run). Rule tests: core 18, planner 11, storage 48 pass.

## 23 Dec 03:30 (Duet): Chapter 14 built: the Arcane Quarry, tanks and the Wisdom Sigil (not compiled)
Owner approved the look and controls 23 Dec 02:42 ("Build it this way"). Plan: the Ch 14 section of
`docs/superpowers/specs/2026-12-22-industry-ch12-proposal.md`. Art scripts: `tools/industry_art/quarry/` (machine.py, screen.py,
scene.py, strike.py, data.py) and `tools/industry_art/tanks/`. Run `python3 tools/industry_art/quarry/data.py` to rewrite the game files.
- **New code:** `quarry/` (QuarryRules pure, QuarryPillarBlock, QuarryControllerBlock and BlockEntity, QuarryMenu), `tank/` (TankRules
  pure, TankBlock, TankBlockEntity, TankItem, LiquidExperience fluid), `client/QuarryScreen`, `client/QuarryRenderer` (custom
  see-through render types for the area box), `client/TankRenderer`. Jade providers for tanks and the controller. Config sections
  [quarry] and [tanks]. RuneCoreBlockEntity.receive(stack, from) lets the Quarry send items to the Core.
- **Changed:** the Glean sigil is now the Wisdom Sigil (`wisdom_sigil`, SigilType.WISDOM), tanks only; MachineBlockEntity no longer
  banks experience (madeItems sends it to a Wisdom tank in reach); MachineBlock lost the bottle and hand collection; RuneRules.gleanCap
  removed; TierUpgradeRecipe carries TankFluid and Wisdom.
- **Tests:** `tools/bench/javatest/run_quarry.sh` 20/20 (swings, timing, picks, cost, the area and pillars, plough order, tank
  numbers); RuneRulesTest updated (18/18). Game tests: QuarryTests (pillars found, a 2 x 2 dig with the stone thrown away and the
  coal in the chest, tank experience) added to TestMod; RuneTests' Glean test replaced by a Wisdom tank test. Not run here.
- **Check first in the compile:** QuarryRenderer.Types uses RenderType.create (public through Forge's access transformer) and
  RenderStateShard fields; ExperienceOrb merged count is read through saveWithoutId ("Count"); Direction.getClockWise(Axis).
- **Next:** Chapter 15 is to be planned with the owner; then Main's compile and bench run, then the start-to-end walkthrough.

## 23 Dec 04:20 (Duet): Chapter 15 built: the Scrying Orb and the Quarry's done notes (not compiled). Every chapter is now written.
Owner approved the plan 23 Dec 03:13 ("Build it this way"); plan in the Ch 15 section of the proposal. Data: `python3 tools/industry_art/core/orb_data.py`
(icons from scrying_orb.py, item model with an `aof_industry:attuned` override, recipes, the ritual, Curios charm slot, lang).
- **New code:** `runecore/ScryingOrbItem` (link in NBT "Core" {Dim, Pos}, "Dimensional" flag; `open` loads the Core's chunk, adds a
  region ticket and records a 3-second watch that each `stillValid` call renews; `send` moves inventory slots 9 to 35; `pressed` for
  the key, looks in the inventory, offhand, then Curios), `client/OrbKeys` (KeyMapping Y), `client/NoteToast` (vanilla toast row 32,
  icon, title, line, red title for warnings). Net VERSION 5, packets 13 `OrbKey` (to server) and 14 `Note` (to client).
- **Changed:** CoreMenu.stillValid and AssemblerMenu.stillValid accept a player who is watching through an orb; Net's Assembler
  back-to-Storage handler finds a far Core through `ScryingOrbItem.viewed`. RuneTableBlockEntity copies the orb's tag and sets
  Dimensional when the ritual makes an orb from an orb. CuriosCompat finds the orb in a charm slot. ClientSetup registers the
  `attuned` item property and the key. QuarryControllerBlockEntity saves the starter's UUID and items mined; `tell()` sends a note
  on DONE, FULL, PICK_WORN or NO_POWER (the same warning at most once a minute).
- **Tests:** gametest OrbTests (attuning keeps the link; sneak-use sends the main inventory and leaves the hotbar and the orb) in
  TestMod. Not run here.
- **Check first in the compile:** TicketType.create with a ChunkPos comparator and addRegionTicket; Curios SlotResult.stack();
  GuiGraphics.renderFakeItem in NoteToast; reading a far Core's chunk from a menu tick in another dimension.
- **Known small things:** the ritual can be run on an already attuned orb (wastes the inputs); for the walkthrough.
- **Next:** Main compiles, runs the bench and gametests, reviews; then the start-to-end walkthrough with the owner (raise the Quarry's
  sci-fi look there, as the owner asked).

## 23 Dec 17:30 (Duet): the owner's walkthrough changes, all built (not compiled)
Everything in `docs/superpowers/specs/2026-12-23-industry-walkthrough-changes.md` is built on `claude/project-thread-wiqmxr`, commits
3ab7df3 to c05c5ac, plus the owner's later additions (Core build outline, Quarry controller placement, guide wording rule). The owner
said "Build now" (15:27) and "Please send this off so I can get it tested and installed": it goes to Main for the compile, the bench
and gametests, review and one install. Parse check, `tools/ci/run_checks.py` (0 problems) and all 27 pure-Java bench suites pass here.
- **Early machines (3ab7df3):** Output upgrade deleted; machines push into a touching pipe or container by default, with an on/off
  hopper button on the screens. New `machine/MachineMenu` + `client/MachineScreen` for the Hearth Smelter and Ember Generator only
  (fold-out upgrade tab; the smelter's fuel slot hides while a generator, wheel or shaft powers it). Crusher, Sifter, Crucible take
  thrown items; Crusher/Sifter/Crucible lost their fuel slots (generator heat or rotation). Hand Crank 75%, Speed does nothing while
  cranked. Smelter lanes 2/3/5/7 at 1.1-1.4x (old saves: slot 14 dropped by `remapV1`). Water Wheel: any machine, 4 each at full
  speed, still water 0.8. Ember Boiler renamed **Ember Generator** (registry id `ember_boiler` kept), generator shares at 0.9.
- **Ore chain (eb95bd1):** Crusher 35% second crushed ore; Sifting Table 4 nuggets, Sifter 3, finds via `ore/OreFinds` (tags
  `aof_industry:sifting_finds/<tier>`, trim templates hand-only); conditional alloys for Create, Tinkers and Thermal metals.
- **Belts (377c24d):** Transfer Arm deleted everywhere; filters off belts; belts drop into labelled chests beside them and choose
  forks by label; Assembler finds idle machines within 24 blocks by itself.
- **Resonance and runes (d6b42cc, 31d874d):** Spectacles show crystals through stone; geodes 1-4 budding, 10-30 crystals, budding
  never dies; one-block Attuner; Reach Sigil deleted; new Gathering (entity `SigilMark` on non-machines), Plenty and Mending sigils.
- **Rune Core (987e2ce):** wrench-kept chests are not joined at all; `CoreStore` puts items first into chests whose Item Filter
  names them, never into chests labelled for other things; `drain()` leaves what a label names; `sortOut()` flies matching gem items
  out to labelled chests (`CoreFlight.into`). Chunk loading while awake: `ForgeChunkManager.forceChunk` (ticking), own chunk then
  storage/machine/lantern chunks nearest first, config `runeCore.mostLoadedChunks` 25, released on sleep or break; callback
  registered in `Industry`. Build outline: new `client/MultiblockGhost` draws see-through flagstone and pylons while you hold a Core,
  and stays on a placed Core's missing parts (red where something blocks); the Core never places blocks.
- **Arcane Quarry (a2cba9e):** controller first: the area lies out from its back, centred, nearest pillars `offset` blocks away
  (1-10, config `mostOffset`); new Dig setting Down/Up/Ahead; pillars count only on the outline's spots (pointing out of their
  surface); `pillarA()` and Status NO_PILLAR removed. Screen rebuilt: typed number boxes (button id 10000*(n+1)+value) plus arrows,
  upgrade slots on a fold-out tab, Mekanism-style Ignore List page (item id, #tag, @mod, or drop an item) via new packet
  `Net.QuarryIgnore` (id 15). Wear: 1 durability per 6 blocks (`blocksPerDurability`), `pickaxeWears` option deleted; Mending
  pickaxes mend from the Quarry's XP first. `resonancePerBlock` 16 -> 2. New art from `tools/industry_art/quarry/arcane.py` (old
  `machine.py` deleted); the controller's gem and five orbs are models `quarry_gem`/`quarry_wisp` turned by `QuarryRenderer`;
  missing pillars draw as ghosts. Blocks now stone-sounding.
- **Scrying Orb (2407734):** sneak-use send and the orb's chunk ticket deleted (the Core loads its own area); Rune Table refuses to
  attune an attuned orb, using nothing. Rune-style block textures regenerated with the deeper painter; old Core option preview
  script trimmed to `core/shot.py`.
- **Guide and JEI (c05c5ac):** `tools/industry_book/journal.py` rewritten: 10 topic tabs, 43 entries, spotlight + text + recipe
  pages, Rune Core multiblock page, links checked; it also writes every `jei.aof_industry.info.*` page (new pages for the magic
  chapters, listed in `IndustryJei`). Transfer Arm config removed.
- **Net:** VERSION "6" (packets 7/8 removed earlier in this branch, 15 `QuarryIgnore` added).
- **Configs to reset on the test install:** default changes don't reach an existing `aof_industry-server.toml`: `resonancePerBlock`
  (now 2), `stillWater` (0.8), the removed `pickaxeWears`, `drainedGeodesRegrow`, `reachRange`, `transfer_arm.carry`. Deleting the
  file is simplest.
- **Check first in the compile:** `ForgeChunkManager.setForcedChunkLoadingCallback`/`forceChunk` signatures; `MultiblockGhost.Faded`
  (every abstract `VertexConsumer` method) and `ModelBlockRenderer.renderModel(..., ModelData, RenderType)`; `EditBox` use in
  `QuarryScreen` (setFilter, setEditable, tick, focus with keyPressed); `ForgeRegistries.ITEMS.tags().getTag(...)` in
  `QuarryIgnore`; `MachineScreen`/`MachineMenu`; `SigilMark` entity registration and renderer.
- **Gametests changed or added (not run here):** CoreTests (kept chest unseen; labelled chest keeps and gets its items), QuarryTests
  (rewritten for controller-first, typed sizes, ignore list, wear), OrbTests (send test removed), plus the earlier groups' tests.
- **Not done / for the owner:** in-game look of the new screens, the outline and the guide; the leftover Assembler atlas and arm
  scripts and the stale `tools/industry_data/gen.py` still wait on the owner's word before deleting.
- **23 Dec 18:40 addition (owner: "Remove it"):** the Quarry's hidden 18-slot store is deleted. Mined items go to a Rune Core
  covering a pillar or a container touching the controller; with neither, new status NO_STORAGE ("Place a chest against the
  controller") and it won't start or keeps stopping; overflow drops on top of the controller. Gametest
  `itWontStartWithNowhereToPutItems` added; guide and JEI text updated.

## 24 Dec 01:40 (Duet): fixes from the owner's first test list (not compiled)
The owner tested a build in game and sent a list. Fixed on `claude/project-thread-wiqmxr`:
- **Sorting by kind:** families broadened (owner: "it needs to take ALL of it and sort it where it goes"): `wood` = logs, planks,
  wooden slabs/stairs/fences/gates/doors/trapdoors/buttons/plates, signs, sticks, plus kind `wooden` (wood sound); `stone` adds walls
  and kind `stony` (stone sounds, no block entity); new `farm` (seeds, crops, vegetables, kind `crop`: crop, stem and bush blocks).
  `planks.json` and `seeds.json` deleted. FilterTests updated.
- **Pipes:** an Output end now walks the source's slots from where it stopped last time, so items with nowhere to go no longer hide
  the rest; a double chest is one store from either half (`PipeAccess`), and never sends into its own other half. Gametests
  `eitherHalfOfADoubleChestWorks`, `itFindsWhatHasSomewhereToGo`.
- **Belts:** items thrown onto a Conveyor Belt go onto it (pickup delay ignored, age 4+). Hitting a Drive Belt breaks it:
  `client/BeltPick` checks the attack key against belts nearer than the block in view, packet `Net.BeltCut` (id 16) unties it and
  gives the belts back.
- **Item Filter on a chest:** one plate under the latch, cycling its items every 1.5 s (hitbox shrunk to match).
- **Water Wheel:** aimed through water at the bed or a bank, it still goes on the surface (`WaterWheelItem.useOn`).
- **Extractor:** new `client/ExtractorRenderer`: a steady violet thread from each crystal to the fork with beads running along it.
- **Quarry:** 3 pickaxes to start, 2 more per Speed Upgrade (max 11; QuarryRulesTest updated); idle pickaxes turned upright.
- **Mixing Vat:** a chain above wins over a campfire below, so a hung pot stays hung (it's still heated by the fire).
- **Already done in the walkthrough build** (the owner's test build predates it): belts branching into labelled chests, Spectacles
  showing crystals through stone, the Quarry's hidden store.
- **Not reproduced:** the Assembler's craft animation (code shows 4 s first craft, 1 s repeats; check on the new build). Mixing Vat
  potions: waiting for the owner to say how he pictured them. Mystical Bees items went to the Bees task.
- **24 Dec 01:55, Mixing Vat potions (owner: throwing blaze powder, nether wart and a golden carrot in at once gave a Mundane
  Potion):** `findBrew` now plans the order (`firstStep`/`search`: every order of the different ingredients, most brews first, then
  not ending on Mundane/Thick/Water, then keeping Blaze Powder as fuel; Blaze Powder is only an ingredient when more is there than
  the fire needs). Dropping things into a dry pot knocks on the iron instead of splashing. Gametest `itWorksOutTheOrder`.
- **24 Dec 02:40, Rune Core outline and brighter magic (owner's second test notes):** the held Core's outline now puts the floor on
  the ground you look at (Core one above; on a laid floor it stays on top), and the outline is fainter (alpha 0.22) to build through.
  New `client/Glow` render type (eyes shader, block atlas, lightning blending: adds light) and `textures/block/magic_glow.png`
  (from `tools/industry_art/transit/glow.py`, replaces `assembler_glow.png`): every halo, beam and trail now uses it. Beams are a wide
  coloured glow round a pale core; pylon beams carry sparks into the crystal; pylon gems glow in their grade's colour. New
  `client/Flights` draws every TransitMotion flight (Core, Assembler, Quarry): a puff over the block it leaves, a fading violet trail
  with sparks, the item full bright, a violet glow. TransitMotion twirls more (TURN 9, tumble 38/26; TransitTest limit 45 degrees).
  Main: check in game that the glows read in daylight without washing items out, and that Fabulous graphics draws them.
- **24 Dec 03:30, journal tab icons and tidy-up (owner: icons missing, journal messy; approved the icons and the plan):** the
  journal's 10 tabs had no icons (`tab_icons.JOURNAL` only had `stage_1`). Ten hand-drawn icons added to
  `tools/book_style/tab_icons.py` (hammer from the Artificer's Hammer, shared cog, flame, raw ore, chest, crafting grid, crystal, rune
  stone, Core ring, pickaxe) and exported; the journal now spreads its tabs five a side (`tab_spread`). `journal.py`: Spectacles moved
  to Resonance, Create shafts folded into Drive Belts (plus how to take a belt down), Blank Sigil and each sigil get their own entry
  with a ritual page (new `aof_industry:ritual` template, read from the ritual recipes). Book engine fix in `books-lib` (synced to all
  three copies): an entry whose first page spotlights an item with the entry's own name no longer prints the name twice. Hammer and
  pickaxe icons were redrawn on the owner's notes: the hammer is approved, and the pickaxe is now vanilla's iron pickaxe, pixel for pixel.
- **24 Dec 03:35, cleanup and Sorting Station trails (owner: "clear out the old files and give the sorting station the new
  trails"):** deleted the unused Assembler atlases (`assembler.png`, `assembler_frame.png`, `assembler_arcane.png`), the scripts that
  drew them and the old preview scripts that needed the cut Transfer Arm (`assembler/{textures,frame_textures,concepts,concept3,
  anim,sequence}.py`, `assembler_magic/`), and the stale `tools/industry_data/gen.py` (briefing and MOD_REGISTRY updated). Kept
  `assembler/{models,motion,screen}.py` (live models, the beat sheet, the approved screen mock-up). The Sorting Station's items now
  get the violet glow and trail too (drawn in block space after its turned pose).

## 25 Dec, Blueprints (Duet, `claude/project-thread-wiqmxr`; spec `docs/superpowers/specs/2026-12-24-industry-blueprints.md`)
Owner approved the art (24 Dec) and all 15 buildings (25 Dec, then: "Don't send any more previews. Just fix it and move on").
Not compiled: parse check, `tools/bench/javatest/run_blueprint.sh` and `run_checks.py` pass. Needs Main's compile, gametests and a
look in game.
- **Package `com.aof.industry.blueprint`:** `BlueprintRules` (no Minecraft: run-length cells, quarter turns, Stake placement, Quill
  box; bench test), `Blueprint` (palette + cells, building order bottom first and full blocks before what hangs on them, costs:
  water bucket for water, dirt for farmland/paths, two slabs for a double, door tops free; what the Quill keeps: tags
  `aof_industry:blueprint_keep`/`blueprint_skip`, config `keepStorageBlocks`), `BlueprintRecipe` (the ready-made ones are recipes
  of type `aof_industry:blueprint` so they sync to clients), `BlueprintItem` (NBT `Recipe` or `Plan`, `Turn`; sneak-use turns;
  use on the ground sets a Stake one block in front, centred, `ground` layers below), `BlueprintQuillItem`, `BlueprintTableBlock`
  (+BE, Menu: Write/Copy/Name through `Net.BlueprintAct`, materials list every second through `Net.BlueprintView`, counting
  storage within `storageRange` or the covering Core's store), `BuildersStakeBlock` (+BE: no item, drops the Blueprint;
  right-click lists what's missing), `BlueprintBuilder` (Ch 13: the awake Core sends the next missing block it has, as a
  `CoreFlight` with `Build`, which lands as the block; boats last), `FoundBlueprints` (loot modifier, `foundChance`).
- **Data:** `recipes/blueprints/*.json` from `tools/industry_art/blueprints/export.py` (format in its header); loot modifier
  `loot_modifiers/found_blueprints.json` (which chests hold which); recipes for Blank Blueprint, Quill, Table; loot tables; axe tag.
- **Client:** `BlueprintClient` (held Blueprint shows the building where a Stake would put it, Quill shows its box),
  `BlueprintRenderers.Stake` (missing blocks, line round the building) and `.Table` (small turning model, outer blocks only),
  `BlueprintTableScreen`; `MultiblockGhost.ghost` is public now (liquids show as tinted glass). JEI category Blueprints.
- **Other edits:** `RuneCoreBlockEntity` (build tick, `sendOut`, Build flights saved, `handlerAt` public), `CoreFlight` (+`build`),
  `ServerConfig` `[blueprints]`, `Registry`, `Net` (17, 18), `ClientSetup`, lang, journal entries `automation/blueprints` and
  `core/building`, gametests `BlueprintTests`.
- **Art:** `tools/industry_art/blueprints/items.py` (approved item grids), `textures/block/drafting_board.png` and the table model
  (approved 24 Dec), Builder's Stake model (stripped oak post with the Blueprint pinned on, drawn from vanilla textures; no preview,
  per the owner).
- **To check:** owner, 25 Dec: keep the Stake; the Core's screen doesn't list what Stakes need (the Stake and the table do),
  the Core just builds. Watch the outline's frame rate on the biggest buildings (it draws at most 3000 see-through blocks).

# Industry 1.10.0: the Assembler, part 1 (20 Dec 2026, Main, Industry chat)

Branch `main-session/industry-ch1`. Board row #190. Follows `docs/handoff/2026-12-20-industry-no-dead-ends.md`.

## What the owner decided
- The look: the 3-long design (boiler, glass chamber, dome, beam, stacks) in the magic palette ("yes!", 20:28).
- Storage: no wrench linking. "it needs to link to storage automatically ... make it simple" (20:32), then "the sophisticated
  storage route" (20:39): storage touching the Assembler joins, the connection spreads through touching storage (16 blocks,
  config), and a Storage Bridge crosses gaps. Machines will join the same way (part 2). Recorded in the spec.

## What's built (bench-tested, not seen in a client yet)
- `assembler/AssemblerBlock`: 3x2x1 multiblock placed whole by one item (FACING + PART; controller = middle bottom). Breaking
  any part removes all and gives one item back (creative: none).
- `assembler/StorageNet`: the storage search. Block tags `aof_industry:assembler_storage` (forge chests/barrels, shulker boxes,
  our crates, Sophisticated shulker boxes and limited barrels, Ender Storage chest) and `aof_industry:assembler_bridge` (our Storage
  Bridge and Sophisticated's Storage Connectors). Double-chest halves read separately. At most 512 blocks.
- `assembler/Planner` (no Minecraft classes, unit-tested): result counts from the recipe, crafts round up, extras go back,
  chains made first, the most-stocked wood chosen, missing raw items reported. `CraftBook` indexes every crafting recipe
  (skips special recipes and ones needing items with data).
- `assembler/AssemblerBlockEntity`: queue of 8; plans, crafts one at a time (first 80 ticks, repeats 20), parts for chains
  kept inside, finished items pile in the dome, then go to storage (what doesn't fit pops out in front); waits and re-plans
  when something goes missing; only plain items (no data) are ever used. Saved recipes (config `savedRecipes`, 20).
  Pop-up toast to whoever asked. Sounds: amethyst chime per craft, enchanting sound when sending home.
- `assembler/AssemblerMenu` + `client/AssemblerScreen`: the approved mock-up (saved list, ghost grid, result, Make -/+, Save,
  plan cells Missing/Need/Have, status line, Start/Cancel). JEI: transfer button, drag items onto the ghost grid, arrow opens
  crafting recipes. Without JEI: click a ghost cell with the item in your hand.
- `anim/AssemblerMotion` (unit-tested against motion.py): FIRST (approved), REPEAT and SEND (new, preview sent:
  `tools/industry_art/assembler/sequence.py`). `client/AssemblerRenderer` draws the moving parts as the preview does.
  `client/RuneSmokeParticle`: vanilla smoke sprites tinted green.
- Baked models from `tools/industry_art/assembler/models.py` (also the item model); back valve wheel added (was in the approved
  preview, missing from the first model).
- Storage Bridge: `tools/industry_art/storage_bridge/bridge.py` (hand grid), recipe 4 from planks + iron nuggets.
- Assembler recipe: glass, amethyst shard, glass / moonsilver plate, crafting table, moonsilver plate / mossy stone bricks,
  steel gear, mossy stone bricks.

## Checks
- In-game bench: 94/94 (AssemblerTests: placed whole and broken whole, storage by touching and bridges, a torch chain from
  logs, waiting for missing items, never using named items, the screen planning/saving/starting).
- Unit: planner 11/11, Assembler motion 19/19, arm 12/12. Start-up check: no data errors. `run_checks`: 0 problems.
- Not seen in a client: the renderer, smoke, screen, JEI hooks, toast, item icon. These need the owner's look in game.

## Waiting on the owner
- OK on the batch animation (`assembler_batch.gif`) and the Storage Bridge look. Then install 1.10.0.
- Screen: I kept Save and Start and left out a separate "Make once" button (Start already makes without saving). Ask if he
  wants it back.
- The machines row is left off the screen until part 2 makes machines work; ask if he'd rather see it now.
- Still open from before: what "affix" means for the Reclaimer.

## Next
- Part 2: machines join by touching (vanilla furnace, Tinkers smeltery, Create, ours), machine recipes in the plan; crafting from
  the crate search.
- Then the Mixing Vat and Reclaimer (Ch 8), Ch 9-15.

## 21:20 update: Industry 1.11.0, part 2a (machines)
- Owner approved the batch animation, the Storage Bridge and the screen choices ("I think it's good, move on"); 1.10.0 was
  installed (hash 515f51a306c7b7a8), then 1.11.0.
- Machines join by touching, like storage (they don't pass the connection on). Which blocks count is data:
  `data/<ns>/assembler_machines/*.json` (`MachineKinds`): blocks or tags, recipe types, input/output/fuel sides, optional
  `above` (Create's press/mixer, one or two blocks up), `below` (blaze burner for heated recipes), optional `mod`. Shipped:
  furnace, blast furnace, smoker, our Hearth Smelters, presses, Crusher, Alloy Crucible, Create depot+press, basin+mixer,
  basin+press, millstone.
- `MachineBook` reads those recipe types from the game's own recipe list; skips fluid recipes and data items; our press only
  offers recipes for the die fitted; heated basin recipes need a lit burner under the basin.
- The planner mixes machine steps into chains (raw iron -> ingot -> nuggets). The block entity loads machines (up to 4 runs per
  machine every half second), feeds fireboxes from storage (never an item the plan needs), collects only the expected result,
  says "No fuel in storage" or "The <machine> isn't working" after a minute of no progress.
- Screen: the machines row is back (grouped by block with counts, arrows past 10 kinds, "N touching").
- Tests: 98/98 including a furnace chain, waiting for fuel, the Hearth Smelter, and Create's depot under a powered press.

## Waiting on the owner
- Mock-up of crafting from the crate search (`tools/screen_mock/craft_from_search.py`, pictures not committed).

## Next
- Crafting from the crate search (after the mock-up is approved).
- Tinkers' smeltery (needs fluids: melt in the smeltery, cast on a table; its own step).
- The spec's "items travel to machines as floating items" look (needs a preview).

## 21 Dec 08:20: Industry 1.12.0 and Buddies 1.32.1 (owner's morning changes)
- **Crates removed** (owner: "the sorting crate is super useless ... we can remove that", then "That can stay but it's
  strictly for leafy"). Gone from Industry: all four crate tiers, depots, crate search (and its packets), Moonsilver channels,
  Tuning Fork and fork dyeing, Reach Upgrade, crate feeding (and every machine's intake method), crate lid/latch motion,
  outline renderer (its line helper moved into WrenchOverlay), crate debug commands and settings, their art/data/sound
  generators, tests and bench scripts. The tier recipe type is now `aof_industry:tier_upgrade` (`machine/TierUpgradeRecipe`).
- **Leafy's crate is back in Buddies** (1.32.1): no longer hands itself to Industry, craftable again, tooltip "Leafy's inbox";
  Buddies remaps `aof_industry:*sorting_crate` blocks/items/block entity to its crate, so placed crates survive (anything past
  54 slots of an upgraded crate is lost: the owner was told to empty crates first). Built with compile stand-ins for its two
  library mixin targets (`tools/build_stubs/buddies/`). Not bench-tested: the bench has no GeckoLib. Buddies 1.32.1 also ships
  the Map of Elderwyn page that was merged on main but not released before.
- **Adventure Book:** industry pages updated (tiers, upgrades; crate page is now "Leafy's Crate"; channels page gone);
  installer regenerated; KubeJS check lists updated (+ the staff recipe the list was missing).
- **One Assembler per player** (`AssemblerRecords`, saved data `aof_industry_assemblers`): a second is refused with the first's
  position; breaking frees it; Assemblers built before register themselves; their old saved lists move to the player.
- **JEI "+" button** (`compat/AssemblerSaveButton`): beside the bookmark star on every crafting recipe (not special) and every
  recipe type in the machine files; "Save recipe to Assembler"; pressing again takes it off. The server sends each player the
  types, their saved list and whether they have an Assembler (`Net.AssemblerState`, on login, reload and changes).
- The Assembler's screen now takes machine recipes too (grid filled with the inputs); says "No machine that makes this is
  touching it" when none can.
- Craft-from-search mock-up dropped.
- Tests: in-game 99/99; all unit suites pass. Not seen in a client: the JEI button, the renamed crate.
- **Install waits** for the owner to empty his crates (and the PC was offline at 08:20).
- Owner wants to revisit Leafy's role next to this mod.

## 21 Dec 17:30: Industry 1.13.0, the Sorting Station (crate undone and replaced)

The owner said making the crate Leafy-only was a mistake. Buddies is back to 1.32.0 exactly and Leafy is left alone (his own
crate in Buddies is untouched). The industry crate is gone (code, art, assets, recipe, tests, the `leafy_inbox` tag file).
In its place, the **Sorting Station** (look B5, approved 16:57; motion approved 17:10):
- `sorting/`: `SortRules` (filter > where it is now > remembered home > family for never-homed items > wait; overflow to the
  nearest chest touching or one block away that's empty or holds it; a filter keeps a chest out), `SortMotion` (beat sheet),
  `Families` (data files `data/aof_industry/sorting_families/*.json`, kinds for armour slots, tools, books, potions, food;
  stems that make planks are wood), the 2 x 2 block, block entity, menu. Pipes get an Output end on any pillar end, front or
  back; belts are followed to where their line ends. Items leave the station only when their animation reaches the port.
  Hoppers and pipes can't reach into it (no item capability).
- Client: `SortingStationRenderer` (hovering top orb, items through the column, sparks, motes, rune glow laid over from
  `sorting_station_glow.png`; backpack sign glows when holding a backpack, ports when holding a pipe or belt),
  `SortingStationScreen` (chest rows plus a "Waiting" list: red for a full chest with its position).
- Art: `tools/industry_art/sorting_station/` (`station.py` writes textures, models, blockstate; `anim.py`, `views.py`,
  `concepts.py` make the previews).
- Recipe: amethyst, glass, Item Filters, an Eye of Ender, polished deepslate, a Moonsilver plate.

Checks: unit tests 33/33 (`run_sort.sh`), planner 11, motion 19, arm 12, anim 56; in-game bench 107/107 (8 new station
tests: sorting by home, family, waiting with a notice, overflow, full in red, a dry home kept, belts, no hopper access);
`run_checks` 0 problems. The shipped block model was rendered and matches the approved look.
**Not seen in a client:** the renderer, glow, screen, item model transforms, sounds. Not installed.

## Next
- Owner: OK to install 1.13.0 (PC on, game closed), then try it in game.
- Item Filter rework (families, ignore data, clip onto chests) is the next piece; the station already uses pipe-end filters.
- Journal page for the station (journal.py) when the Journal pass comes.

## 21 Dec 18:55: Item Filters, broad, and on chests (still 1.13.0, not installed)
Owner, 21 Dec 17:27: keep building and testing on the branch; install everything into the pack at once when it's all done.
- Filters: one item stands for its family; clicking again with the same item switches it to only that item. Data never
  counts. Ores (owner 18:46) take raw and crushed ore, nuggets, and gems (diamond, emerald, amethyst, lapis, quartz);
  ingots, dusts stay their own families. `aof_industry:crushed_ores` tag added.
- Chest filters: `filter/ChestFilter` (an entity on the chest face; right-click storage with an Item Filter to clip it on;
  hit it to take it off; falls off when the storage goes), `ChestFilterRenderer` (two plates beside the latch, two items at a
  time, turning every 2 s; just under the lid so they don't float when it opens). Pipes' Import ends and the Sorting
  Station respect it; Jade shows what it takes.
- In-game bench 110/110. Note: the sifting "brushing finds" test can fail when the bench's saved server config is stale;
  delete `testbench/gametest/world/serverconfig/aof_industry-server.toml` before a run.

## 21 Dec 20:40: the Reclaimer (still 1.13.0, not installed)
- Ores family takes ingots too (owner 18:54: "ingots and ores are basically the same").
- Reclaimer (look and motion approved 20:23-20:33 after a second art pass; grindstone cut): `reclaim/` (`ReclaimMotion` beats,
  `Reclaiming` rules, block, block entity), `client/ReclaimerRenderer`. Right-click gear onto the anvil; the hammer lifts off
  its side, swings round its grip three times, the item shatters and its parts and raw experience pop out of the front onto the
  ground (no pipes, owner 19:07). Returns: 75% of the crafting materials scaled by durability; netherite gives its ingot and
  the diamond gear taken apart; enchantments as about half their cost in experience; Apotheosis `affix_data.rarity` gives 1-2
  of `apotheosis:<rarity>_material`; `affix_data.gems` come back, one rarity lower under 25% durability after a warning.
  Config: `reclaimer.materials/experience/wornBelow`. Tag `aof_industry:reclaimable` for stackable extras (empty).
- Art: `tools/industry_art/reclaimer/` (`art.py` atlas, `anim.py` preview and model, `check.py` geometry checks). Lesson
  (owner 20:27): study vanilla and mod blocks before drawing; tiers, bevelled faces drawn to size, contrasting parts.
- Checks: in game 116/116 (6 new Reclaimer tests), unit reclaim 13/13, sort 33/33; run_checks clean. Not seen in a client.

## 21 Dec 21:05: hand-off point (Mixing Vat next; nothing installed since 1.11.0)
Owner wants the rest built, tested on this branch and installed all at once at the end. The next session can start here.
**Mixing Vat: look approved, rules agreed, code not started.**
- Look (owner 20:50-21:00, "absolutely perfect"): a witch's cauldron, one block. Art and geometry: `tools/industry_art/vat/`
  (`art.py` atlas -> `textures/block/mixing_vat.png`, already written; `anim.py` has `pot(dy, legs)`, `STAND`, `HANG`,
  `ON_FIRE`, `fire_floor()`, `licks()`, `paddle()`). Three mounts, picked from neighbours: on the floor (STAND); on a campfire
  (ON_FIRE: sits down onto the logs, `fire_floor` hides the campfire flame, one small centred flame tongue per side flickering
  gently); with a chain above, hanging from a bail (HANG). No fire of its own.
- Rules (spec, "Mixing Vat rules"): runs Create mixing, Farmer's Delight cooking pot, vanilla/Forge brewing, dyeing and our
  own vat recipes at exactly the source machine's cost and yield (8 potions = 3 brewing batches with their ingredients and
  the brewing stand's blaze powder rate; dyeing as vanilla crafts it). Heat only for recipes that need it, from the block
  below (campfire, fire, lava, magma, our hearths; Create superheated recipes skipped). No metal alloying or melting: a deny
  list (data tag) on outputs such as forge:ingots and molten fluids. No screen: right-click items and buckets in, take
  results by hand with the right container (bowl, bottle, bucket) or by pipe. Smoke and brew colour match what it makes
  (dye colour, potion colour, plain steam for food).
- Create 6.0.8 and Farmer's Delight 1.3.4 are on the test bench, not the compile classpath: read their recipes through
  `RecipeManager` by type id and reflection on their public methods (as `assembler/MachineBook` does for fluids).
- Then: board #190 rest of Ch 8 (Assembler handing work to machines with the floating-items look, preview first; the
  Assembler and Tinkers' smeltery, owner to decide if wanted now), Ch 9-15, the one big install with owner OK.
Lessons from today (owner): study vanilla and major mod blocks before drawing; check every preview yourself (geometry
checks, several angles) before sending; keep effects modest.

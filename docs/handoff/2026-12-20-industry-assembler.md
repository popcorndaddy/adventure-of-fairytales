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

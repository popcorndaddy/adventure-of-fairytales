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

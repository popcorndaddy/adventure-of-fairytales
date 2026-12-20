# Storage and Industry 1.7.0: no dead ends (20 Dec 2026)

Branch `main-session/industry-ch1`. Board row #190. The owner asked for "no true dead ends": every item and block should
tie into other mods or our own progression, and he likes items having several uses. He approved each part below.

## What changed
- **Crusher grinds everyday things** (`recipes/crushing/grind_*.json`, made by `tools/industry_data/grinding.py`):
  cobble/stone to gravel, gravel to sand, sandstone to 4 sand, bone to 5 bone meal, blaze rod to 3 powder, sugar cane to 2
  sugar, wool to 4 string, clay, glowstone, amethyst blocks, flowers to double dye. With Create: wheat to 2 flour, netherrack
  to cinder flour. With Productive Bees: honeycomb to 2 wax.
- **Sifter sifts loose ground** (new recipe type `aof_industry:sifting_finds`, `ore/SiftingFinds.java`, tables made by
  `tools/industry_data/sifting_finds.py`). Gravel, sand, red sand and soul sand each give one weighted find or nothing.
  Finds may name a mod (Mystical Agriculture essence and prosperity shards); those are skipped when the mod is missing.
  Loose ground waits for an empty output slot (`SifterBlockEntity.room`). The Sifting Table is unchanged (ore only).
- **Tinkers' Construct materials** Moonsilver and Emberbrass (`tools/industry_data/tinkers.py`):
  - Iron tier. Moonsilver: lightweight + smite, consecrated armour, holy ranged. Emberbrass: fiery, fire-protection armour.
  - Molten fluids, blocks and buckets in `compat/Molten.java`, registered only when Tinkers is installed.
  - Melting (ingot, nugget, plate, wire, gear, raw ore, ore) and casting (ingot, nugget, plate, gear; gold and sand casts).
  - 358 part textures in `res/assets/tconstruct/textures/item/tool/**/_aof_industry_*.png`, made by
    `tools/industry_art/tinkers/parts.py` from Tinkers' own greyscale parts with our palettes. `check` rebuilds Tinkers'
    silver to within about 1 colour level of theirs. Molten textures come from Tinkers' molten silver the same way.
  - Steel already worked: our ingot is in `forge:ingots/steel`, which Tinkers, Epic Knights (71 recipes) and Spartan use.
- **Magic**: Ember Charge is an Iron's Spells fire focus; Moonsilver ingot is a holy focus; Ars Nouveau imbuement makes
  Fire Essence from a source gem with 3 Ember Dust (`recipes/compat/ars_fire_essence_from_ember_dust.json`).
- Help text for Crusher and Sifter updated.

## Checked
- In-game tests 78/78 (new: `CompatTests`, `crusherGrindsMoreThanOre`), also 78/78 with Tinkers + Mantle loaded with no
  Tinkers errors (86 materials loaded). Without Create: starts, no recipe errors.
- With Ars Nouveau loaded the Ars recipe parses; `brushingTheTable` then fails because Ars casts the mock test player to a
  real player. That is the test harness, not the mod.
- Not seen on a client: the Tinkers tool textures in game, the molten fluid look, the Iron's runes. The owner approved the
  tool preview.

## Next
- Owner tests 1.7.0 in the main pack.
- Moonsilver Bee for Mystical Bees: request written to Claude Duet on the board (main).
- Then Chapter 7 continues: Item Filter, Transfer Arm, Emberbrass tiers (previews first).

## 1.7.1: JEI pass (owner, 20 Dec: simpler JEI pages, every way to make things shown in JEI)
- Every `jei.aof_industry.info.*` page rewritten short and plain, the way a professional pack words them; "other uses"
  lines added where an item now feeds another mod. Dead screen-era lang keys removed.
- New JEI categories: **Sifter Finds** (gravel, sand, red sand, soul sand, each find with its chance in this pack) and
  **Brushing Finds** (what brushing crushed ore on the Sifting Table can turn up). Shared `compat/ChanceCategory.java`.
- Molten Moonsilver and Emberbrass (fluid and bucket) get a JEI info page; Tinkers' own JEI shows melting and casting.
- Compiled and in-game tests 78/78; the JEI pages themselves have not been seen in a client.

## 1.8.0: Item Filter (Chapter 7, look approved 20 Dec)
- `filter/ItemFilter.java` (up to 9 items, matched by item only), `filter/FilterUse.java` (click rules), item `item_filter`
  (recipe: Emberbrass plate over iron plate, iron bars, iron plate; makes 2).
- Belts: `ConveyorBlockEntity.filter`, gate at the edge items come in over (`gateSide()`); `choose()` sends named items their
  way first and only lets them take another way when theirs is full; `enter()` turns away anything the filter doesn't allow.
  `ConveyorBlock.use` clips on and sets it (clicks near that edge or up among the posts); the gate adds to the outline shape only.
- Pipe ends: `ItemPipeBlockEntity.filters[6]`; Output ends pull only what's allowed, Import ends (checked in `room`) take only
  what's allowed. `ItemPipeBlock.use` works on the end nearest the click.
- Drawn by `client/FilterRenderer.java` (models `item_filter_belt`, `item_filter_pipe`; texture and icon from
  `tools/industry_art/filter/filter.py`); Jade lists all the items. JEI info page added.
- In-game tests 82/82 (new `FilterTests`). Not yet seen in a client.
- Next: the Transfer Arm (fixed behind to front, jointed Emberbrass arm with pincer); preview its look and animation first.

## 1.9.0: Transfer Arm (Chapter 7)
- Look went through four previews; v4 approved. Design studied Create's Mechanical Arm and vanilla copper, anvil, blackstone and
  blast furnace first. Atlas `textures/block/transfer_arm.png` (`tools/industry_art/arm/textures.py`), part models from
  `tools/industry_art/arm/models.py`, preview `preview.py`, and `ingame_check.py` draws the real models with the renderer's steps.
- Motion `anim/ArmMotion.java` (beat sheet in its comment, ported from `arm.py`), unit tests `run_arm.sh` (12: no pops, jaws never
  cross, nothing frozen, the cycle closes). Renderer `client/TransferArmRenderer.java`.
- Logic `arm/TransferArmBlockEntity.java`: starts only if the block behind has an allowed item the front can take; grips at tick 21,
  lets go at 38; waits holding it if the front filled up; open air in front: sets it down; redstone stops it. Both sides run the clock.
- Recipe: Emberbrass plates and gear, iron plates, a piston. In-game tests 88/88 (new `ArmTests`). Not seen in a client yet.
- Next in Chapter 7: nothing left but the Emberbrass tiers already built; then Chapter 8 (Assembler, Mixing Vat, Reclaimer).

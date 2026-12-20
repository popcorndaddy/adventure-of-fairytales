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

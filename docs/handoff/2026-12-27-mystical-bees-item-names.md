# Item names for Goldengrain, Witchbloom and Skybloom (27 Dec 2026)

For Duet, row #223 (batch 2, "Left for later"). Branch `main-session/mb-item-names`. Docs only.

Read from the jars installed in Colten's pack: Farmer's Delight 1.3.4, Hexerei 0.4.2.3, Aether 1.5.2, Aether Redux 2.0.19,
Deep Aether 1.1.7. Every id below has an English name and an item model, and appears in its mod's code. "How players get it"
comes from the jars' recipes and loot tables. Nothing was loaded in game.

This note gives names only. Which item goes in which recipe is Colten's choice.

## Shared (Mystical Agriculture)
- Middle of the altar: `mysticalagriculture:prosperity_seed_base`
- Tertium: `mysticalagriculture:tertium_essence`
- Seeds and essence follow your other hybrids: `mysticalagriculture:<crop>_seeds` and `mysticalagriculture:<crop>_essence`.
- `goldengrain`, `witchbloom` and `skybloom` are not used as names in the Farmer's Delight, Hexerei or Aether jars.

## Goldengrain: Farmer's Delight (mod id `farmersdelight`)
| Id | Name | How players get it |
|---|---|---|
| `farmersdelight:rice_panicle` | Rice Panicle | Harvest rice |
| `farmersdelight:rice` | Rice | Cut or craft from Rice Panicles; wild rice |
| `farmersdelight:straw` | Straw | Cut Rice Panicles; harvest grass, wheat or rice with a knife |
| `farmersdelight:rice_bale` | Rice Bale | Crafted from Rice Panicles |
| `farmersdelight:straw_bale` | Straw Bale | Crafted from Straw |
| `farmersdelight:rice_bag` | Bag of Rice | Crafted from Rice |
| `farmersdelight:wheat_dough` | Wheat Dough | Crafted |
| `farmersdelight:tomato`, `farmersdelight:tomato_seeds` | Tomato, Tomato Seeds | Crop, wild tomatoes |
| `farmersdelight:onion` | Onion | Crop (also its own seed), wild onions |
| `farmersdelight:cabbage`, `farmersdelight:cabbage_leaf`, `farmersdelight:cabbage_seeds` | Cabbage, Cabbage Leaf, Cabbage Seeds | Crop, wild cabbages |
| `farmersdelight:canvas`, `farmersdelight:rope` | Canvas, Rope | Crafted |
| `farmersdelight:rich_soil`, `farmersdelight:organic_compost` | Rich Soil, Organic Compost | Compost turns into Rich Soil |

Tags: `forge:crops/rice` and `forge:grain/rice` (Rice), `forge:storage_blocks/rice_panicle` (Rice Bale),
`forge:storage_blocks/straw` (Straw Bale). Straw and Rice Panicle have no `forge` tag in this jar, so use their ids.

Block ids that are not items: `rice_panicles`, `tomatoes`, `budding_tomatoes`, `tomatoes_on_rope`, `onions`, `cabbages`.

## Witchbloom: Hexerei (mod id `hexerei`)
| Fresh | Dried (Drying Rack) |
|---|---|
| `hexerei:belladonna_flowers` Belladonna Flowers | `hexerei:dried_belladonna_flowers` |
| `hexerei:belladonna_berries` Belladonna Berries | none |
| `hexerei:mandrake_flowers` Mandrake Flowers | `hexerei:dried_mandrake_flowers` |
| `hexerei:mandrake_root` Mandrake Root | none |
| `hexerei:mugwort_flowers` Mugwort Flowers | `hexerei:dried_mugwort_flowers` |
| `hexerei:mugwort_leaves` Mugwort Leaves | `hexerei:dried_mugwort_leaves` |
| `hexerei:yellow_dock_flowers` Yellow Dock Flowers | `hexerei:dried_yellow_dock_flowers` |
| `hexerei:yellow_dock_leaves` Yellow Dock Leaves | `hexerei:dried_yellow_dock_leaves` |
| `hexerei:sage` Sage | `hexerei:dried_sage` |

- The seed is `hexerei:sage_seed` (no "s"), named Sage Seeds.
- Plants as items: `hexerei:belladonna_plant`, `hexerei:mandrake_plant`, `hexerei:mugwort_bush`, `hexerei:yellow_dock_bush`.
- Other materials: `hexerei:selenite_shard`, `hexerei:moon_dust` (Mixing Cauldron), `hexerei:infused_fabric` (Mixing Cauldron),
  `hexerei:mindful_trance_blend` (Pestle and Mortar).

Tags: `hexerei:flower_biproduct` (Hexerei's own spelling) is exactly the four herbs' fresh flowers and leaves, plus Belladonna
Berries. **Don't use `hexerei:herbs` for this recipe:** it also holds wheat, carrots, apples and Farmer's Delight crops.

The pack's own recipes already use Mandrake Root (seed bases, Book of Shadows) and Sage Seeds
(`overrides/kubejs/server_scripts/recipes/mystical_agriculture.js`, `guide_book_recipes.js`).

## Skybloom: Aether (mod id `aether`)
| Id | Name | How players get it |
|---|---|---|
| `aether:ambrosium_shard` | Ambrosium Shard | Ambrosium Ore |
| `aether:zanite_gemstone` | Zanite Gemstone | Zanite Ore, dungeon chests |
| `aether:aechor_petal` | Aechor Petal | Aechor Plants, Silver Dungeon chests |
| `aether:blue_berry` | Blue Berry | Berry Bushes |
| `aether:enchanted_berry` | Enchanted Berry | Blue Berry in the Altar |
| `aether:white_apple` | White Apple | Crystal Fruit Leaves |
| `aether:swet_ball` | Swet Ball | Blue Swets |
| `aether:golden_amber` | Golden Amber | Golden Oak Logs |
| `aether:purple_flower`, `aether:white_flower` | Purple Flower, White Flower | Picked in the Aether |
| `aether:cold_aercloud`, `aether:blue_aercloud`, `aether:golden_aercloud` | Cold, Blue, Golden Aercloud | Mined; Blue also in the Freezer, Golden in the Altar |
| `aether:holystone`, `aether:quicksoil`, `aether:icestone` | Holystone, Quicksoil, Icestone | Mined |
| `aether:enchanted_gravitite` | Enchanted Gravitite | Gravitite Ore in the Altar, Gold Dungeon chests |

Tags: `aether:aerclouds`, `aether:swet_balls`, `aether:processed/gravitite`. Zanite is in `aether:gems/zanite`, not `forge:gems/zanite`.

The Aether's two add-ons are separate mods. A recipe using these needs its own mod-loaded condition:
- `deep_aether`: `skyjade` (Skyjade Gemstone), `goldenleaf_berries`, `aerglow_blossom`, `golden_grass_seeds`, and the flowers
  `sky_tulips`, `radiant_orchid`, `aerlavender`, `echaisy`, `iaspove`, `enchanted_blossom`.
- `aether_redux`: `wynd_oats`, `wynd_oat_panicle`, `zanberry`, `veridium_ingot`, and the flowers `aurum`, `iridia`, `zyatrix`,
  `lumina`, `golden_clover` (Lucky Clover).

## Recipe condition
`{"type": "forge:mod_loaded", "modid": "farmersdelight"}`, or `hexerei` / `aether`, as in your Farmer's Delight recipes.

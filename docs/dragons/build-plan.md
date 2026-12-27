# New dragon types: full build plan (Colten, 27 Dec 2026: "finish the dragon stuff entirely" before the rest of the list)

Approved designs: concept sheets 26 Dec (colours, rare skins, model extras, forges, skulls), answers in
`docs/handoff/2026-12-26-colten-list.md`. Technical base: `docs/dragons/iaf-type-audit.md`.

## The four types

| Type | Body (Ice and Fire model) | Lives | Breath | Rare skins |
|---|---|---|---|---|
| Dune | fire | deserts, badlands; comes out in sandstorms | scouring sand: Sand-Blind, slow, armour wear, sand to sandstone | Glassed, Mirage |
| Astral | lightning | highest peaks, flies at night, rarest | violet starfire: magic damage, pull, falling stars | Constellation, Eclipse |
| Thorn | ice | jungles, lush caves, dark forests | spore-thorn cloud: roots, poisons, plants grow | Bloom, Blight |
| Umbral | ice | deep caves, Deep Dark, shuns daylight | shadow mist: blinds lightly, withers, puts out lights (config) | Soulfire, Wraith |

Everything registers under Ice and Fire's name (`iceandfire:`), so Jade and JEI say Ice and Fire (Colten, 27 Dec).

## Per type (matching what Ice and Fire gives its own dragons)

- Entity: own `DragonType`, Ice and Fire's AI and renderer on its body; 4 everyday colours; rare skins (1 in 10, eggs
  pass them on) with their own slow animation (Constellation and Eclipse at the previewed speed); model extras.
- Eggs: one per colour, own egg entity, hatches under its own condition (Dune: desert sun; Astral: open night sky;
  Thorn: under leaves; Umbral: darkness).
- Drops: scales (4 colours), blood, heart, flesh, skull (placed skull = its body's head plus its extras, in bone).
- Dragonsteel: ingot, block, sword, axe, pickaxe, shovel, hoe, armour; same stats as Ice and Fire's dragonsteel,
  type effect on hit (Dune blind and slow; Astral pull and star trail; Thorn root; Umbral blind and drain).
- Scale armour: per colour, protects against its own breath.
- Blood-dipped dragonbone sword: Dune blinds; Astral stronger at night; Thorn poisons; Umbral withers.
- Forge: bricks, brick grill, core, input; Ice and Fire's structure and rules; runs only on its own dragon's breath;
  recipes in Ice and Fire's `dragonforge` recipe format with `"dragon_type": "dune"` etc.; JEI category.
- World: roosts/dens with loot, biome spawn rules, rarity configs.
- Bramble letters and "Name the Title" dragon names; book page.
- Ice and Fire body fixes: eyes layer, rider seat (Astral), dragon armour textures, by `NewDragon.body()`.
- Remove `/aof_dragontest` before release.

## Order

1. Shared framework: one generic dragon class with a per-type `Kind`; generic breath; items and blocks registered in
   loops from the `Kind` table; texture tools build every type's art.
2. Dune complete, then a Colten in-game check.
3. Astral, Thorn, Umbral (with the body fixes), each checked in game.

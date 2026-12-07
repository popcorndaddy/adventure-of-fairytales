# Adventures of Fairytale: pixel art style guide

How our textures, items and screens should be drawn so they sit next to vanilla Minecraft and the big mods
(Create especially) without looking out of place. Written 2026-12-07 from measurements of the vanilla 1.20.1
textures and the mods in our pack, and from the guides listed at the end. Reference textures are studied locally
only (`/home/claude/refstudy`, never committed); nothing of theirs is copied.

## Process for every new texture

1. Find the closest vanilla and Create (or other big mod) textures and lay them beside the draft at 1x and 6x.
2. Build the colour ramp first, then the silhouette, then the shading, then the surface detail.
3. Check it in an inventory slot on Minecraft gray (139,139,139), at true size, next to the references.
4. Run `tools/art/measure.py` and compare with the numbers below. Fix anything outside the ranges.
5. Show a preview and wait for approval before it goes into the game.

## Items (16 x 16)

| Rule | Measured in references | 
|---|---|
| Outline is the darkest shade of the material, never black | Outline brightness 60-88 (about 40-50% of the fill); black only for black materials (coal) |
| 7 to 9 colours, at most about 12 for complex items | Ingots 8, dusts 7, Create parts 8-16 |
| Leave a margin: most items are 12-14 px wide | Ingot 16x12, dust 12x11, sheet 14x9-10, nugget 8x6 |
| Value range is wide: dark outline to a near-white highlight on metals | Iron 53 to 255; gold (117,40,2) to (255,253,224) |
| Hue shifts along the ramp: warm and saturated in shadow, yellower and paler in highlights | Gold hue 20 to 57; Create brass 11 to 54; copper 15 to 11 at the top |
| Light comes from the top left; top faces are lightest | All items |
| Outlines are shaded too (selective): a touch lighter on lit edges | Vanilla ingots and sheets |
| Dusts are a compact mound, speckled, not scattered grains | Gunpowder, redstone, glowstone: 12x11, 88 px |
| No pillow shading, no noise that adds no information, no banding or jaggies | Blockbench style guide |

### Ingots (approved design, use for every new ingot)

`tools/industry_art/v5/ingot_grid.py` holds the approved ingot, placed pixel by pixel. Every new ingot starts from it:
recolour it with the material's 8-step ramp and add the material's own mark by hand. Never generate ingots with shape maths.

- Every edge steps exactly 3 pixels across for every 1 down (vanilla's angle, not 2:1 isometric).
- Flat, lit top face; a one-pixel bright ridge along the top-front edge that turns down the front-left corner.
- Shaded front face below the ridge; a crisp dark column closing the right end.
- Top outline a mid-dark tone, bottom outline the darkest.
- A signature so it can't be confused with vanilla or another mod (Emberbrass: glowing crack; Moonsilver: midnight
  shading and a sheen animation).

## Blocks

- Ores: 4 to 6 irregular, flattish clusters that follow the stone, with darker ore-coloured shadow pixels on their
  lower edge. No round blobs, no dark ring around each cluster. Drawn as an overlay on vanilla stone.
- Machines and casings (Create-like): a clean bevelled frame 1-2 px wide with highlights on the top and left, a
  clear centre panel, and structured variation (grain, dithering along the material) instead of random speckles.
  Create casings use 15 to 23 colours with smooth hue-shifted gradients.
- Every block texture must tile: check a 3 x 3 wall.
- Model rules: as few elements as possible, one texture pixel per model pixel, never stretched, no elements under
  1 px, curves by rotation not stairs.

## Screens

- Vanilla look: light gray (198,198,198) panel, black edge with clipped corners, white top-left and gray (85,85,85)
  bottom-right bevels, slots 18 x 18 with (55,55,55) top-left, white bottom-right and (139,139,139) inside, dark
  gray text (64,64,64) with no shadow.
- Fuel flame: thin wavy tongues 1-2 px wide with a 1 px gray drop shadow, red at the tips, orange, yellow, white low
  down. The empty state is the same tongues drawn into the panel in gray. 14 x 14.
- Progress arrow: a 3 px white shaft with a 1 px gray shadow and a large head, 24 x 17 with its shadow; the empty
  arrow is drawn into the panel in (139,139,139).
- Side tabs (upgrades) use the same panel style.

## Sources

- Blockbench Minecraft Style Guide: https://www.blockbench.net/wiki/guides/minecraft-style-guide
- Faithful texturing guidelines (Jappa's principles): https://docs.faithfulpack.net/pages/textures/f32-texturing-guidelines
- Lospec, pixel art outlines (selective outlining): https://lospec.com/articles/pixel-art-outlines-part-2-using-color
- MCreator forum note on vanilla colour counts: https://mcreator.net/node/119390
- Measurements: vanilla 1.20.1 assets, Create 6.0.8, Sophisticated Core 1.5.37.

# Adventures of Fairytale: pixel art style guide

Read `docs/creative-directive.md` first: it is the standard every design, asset and system in this project is held to.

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

Draw by hand. Write the texture as a pixel grid (tone digits per pixel) and place every pixel deliberately. Shape maths
(rotated boxes, polygons, circles) rounds to half-pixels and gives soft, jagged or banded results; use code only to
recolour a hand-drawn grid, to build previews, or for repeating surfaces.

Check at large zoom with a pixel grid overlay, side by side with the reference (`/tmp/ingot_zoom.png` style). Most
faults only show there: uneven steps (3, 4, 1 instead of 3, 3, 3), a highlight that stops short, a soft end.

## Items (16 x 16)

| Rule | Measured in references | 
|---|---|
| Outline is usually the darkest shade of the material. Extremely harsh black outlines are discouraged (owner, 13 Dec: "i do not like the really harsh black outlines"; "there is not a no black rule"); black is fine where it belongs, like a chest's dark inside | Outline brightness 60-88 (about 40-50% of the fill); black only for black materials (coal) |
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

### Owner decisions on the 13 Dec icon redesign

- Approved and in the mod: raw Emberstone and raw Moonsilver (vanilla two-lump chunks), Ember Dust, Ember Charge,
  both ingots, the three plates (square tiles, stamped rim), the four dies (front-facing steel, recessed cavities),
  the upgrade frame and upgrades (octagonal brass medallion, bold coloured symbols), the diagonal Tuning Fork.
  Scripts: `tools/industry_art/v6/items_b1.py`, `items_b2.py`, `items_b3.py`.
- **Kept as they were** (owner: "the gear looks horrible and so does the wire and spring. the older designers were
  better"): the Emberbrass gear, Moonsilver wire and Moonsilver spring. Don't redraw them without asking.
  (20 Dec: he asked for the wire and spring to be redrawn after all; see `tools/industry_art/parts/`. The gear stays.)

## Telling our materials apart

Before choosing colours, measure the hue, saturation and value of every comparable texture in the pack (all ~330 mods
plus vanilla); `tools/art/measure.py` and the hue survey in the 2026-12-07 history show how. The brass, copper and gold
band (hue 10-50) and pale silvers (hue 180-230, low saturation) are crowded. A new material needs a signature beyond
colour: a hand-placed mark, a distinctive shading (Moonsilver's midnight shadows), or an animation (`.mcmeta` frame
strips: a sheen sweep, an ember pulse, a twinkle). Look at the nearest look-alikes and avoid their idea too (Twilight
Forest's fiery ingot is dark metal with a glowing rim; Soulsweapons' moonstone ore is pastel and iridescent).

## Block detail standard (owner, 29 Dec 2026: permanent, for every block)

The owner, on the batch 1 Industry previews: the shapes were right but the blocks "look flat ... like the issue we have
been having", and asked for this to be "a permanent rule to work by, like how every block should be made". A block
that looks flat is not finished, whatever its shape. Every block, model and block item in every one of our mods is
held to all of this before a preview is sent.

1. **Enough tones:** each material gets its own hand-built ramp of 7 to 9 hue-shifted tones (warmer, more saturated
   shadows; paler, yellower highlights; near-white glints on metal). A surface drawn with 4 to 6 tones reads as flat.
2. **Bevels on every part:** every frame, plate, beam and band has a lit top-left edge and a shaded bottom-right
   edge, sized for that part (a 2 px beam gets a 2 px bevel). Plates sit visibly in front of or behind their frames.
3. **Material detail you can read:** wood grain and board joins, metal wear, scratches and hammer marks, stone
   chips. Detail is structured along the material, never random noise.
4. **Fixings that catch light:** rivets, bolts and pins each get a highlight pixel and a shadow pixel.
5. **Size to fit the detail:** use 32 x 32 (or larger) wherever 16 x 16 can't hold the detail the part needs.
6. **Models with real depth:** recessed panels, proud frames, flanges, collars, stepped rounds. Never two faces on
   one plane where both show.
7. **Each face drawn for its own size, by hand:** never stretch or crop one swatch across many parts.
8. **Start from vanilla:** where vanilla or the base mod has the material or part, start from its texture and adjust.
9. **Preview honestly:** render from the real model files with the game's flat face shading plus smooth-lighting
   corner shadows (zview `ao_image`), close up and at normal play distance, beside vanilla and Create references.
10. **Critique before sending:** list what still looks flat, then fix it. Only then send the preview. Real in-game
    screenshots on the owner's PC are the final check, asked for ahead of time.
11. **No overlapping faces, ever (owner, 31 Dec 2026, after the Rancher's hay feeder flickered: "dont do that again.
    check to make sure no faces overlap like that on anything. and any in the future"):** two faces that point the same
    way on the same plane flicker in game. Every model, old and new, in every mod, runs
    `python3 tools/art_checks/zfight.py <models folder>` before a preview is sent and before a build, and must report
    0 problems. Design parts so they don't share a plane (sink the inner part, raise the trim). Where an overlap can't be
    designed out, `--fix` moves the later element's face out by 0.1 px, too small to see.

## Blocks

- Ores: 4 to 6 irregular, flattish clusters that follow the stone, brightest inside, with a few stray single pixels.
  Each cluster sits in a "socket" of slightly darker stone (a translucent shadow, so one overlay works on stone and
  deepslate), not inside a coloured ring. No round blobs. Drawn as an overlay on vanilla stone and deepslate.
- Machines and casings (Create-like): a clean bevelled frame 1-2 px wide with highlights on the top and left, a
  clear centre panel, and structured variation (grain, dithering along the material) instead of random speckles.
  Create casings use 15 to 23 colours with smooth hue-shifted gradients.
- Our machine look (approved): dark weathered iron panels with brass trim, rivets, a riveted brass band, glowing
  fire ports, side gears; everything fits inside one block. Brass stays bright (lift its tones), iron stays dark.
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

## Doing the research again

- Vanilla 1.20.1 textures (study only): `git clone --depth 1 --branch 1.20.1 --filter=blob:none --sparse
  https://github.com/InventivetalentDev/minecraft-assets.git` then `git sparse-checkout set assets/minecraft/textures/item
  assets/minecraft/textures/block assets/minecraft/textures/gui/container`.
- Mod textures: unzip `assets/*/textures/*` from the bench server's mod jars (`/home/claude/testbench/server/mods`).
- Keep all of it outside the repo; previews that show reference pixels are sent to the user but never committed.

## Sources

- Blockbench Minecraft Style Guide: https://www.blockbench.net/wiki/guides/minecraft-style-guide
- Faithful texturing guidelines (Jappa's principles): https://docs.faithfulpack.net/pages/textures/f32-texturing-guidelines
- Lospec, pixel art outlines (selective outlining): https://lospec.com/articles/pixel-art-outlines-part-2-using-color
- MCreator forum note on vanilla colour counts: https://mcreator.net/node/119390
- Measurements: vanilla 1.20.1 assets, Create 6.0.8, Sophisticated Core 1.5.37.

## Breaking particles (owner, 25 Dec)
A block breaks into pieces of its model's `particle` texture. A packed sheet makes those pieces look like garbage, so every
Industry block model's particle is a whole texture of its main material: a 16 x 16 piece cut from its own sheet, or the vanilla
block it's made of. `tools/industry_art/particles.py` sets them; run it after any model generator.

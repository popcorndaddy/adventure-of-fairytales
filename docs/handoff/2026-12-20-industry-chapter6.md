# Storage and Industry, Chapter 6 (Ore into More): handoff, 20 Dec 2026

Branch `main-session/industry-ch1`, board row #190 (Main, Industry chat). Code in `ore/`, drawing in
`client/OreRenderers`, art in `tools/industry_art/sifting/` (look approved by Colten, 20 Dec: "Looks great").

- **Crusher:** 1 raw ore into 1 crushed ore (iron, gold, copper, Moonsilver), 100 ticks; Raw Emberstone into 2 Ember Dust.
  Runs on fuel, shared heat or turning. Recipe type `aof_industry:crushing`.
- **Sifting Table:** holds 8 crushed ores. Hold right-click with any brush: 8 strokes (about 4 seconds) clears it in four
  looks. Each ore gives a Sifted Ore and 6 nuggets; 1% a piece to find something old (tags `sifting_finds/common` and
  `/rare`; the rare list is Better Archeology's shards and fossil parts when it's installed). Better Archeology's brushes
  are faster, read from their own speed (`getBrushingSpeed`).
- **Sifter:** the same nuggets, 200 ticks an ore, no finds, fuel or shared heat. Recipe type `aof_industry:sifting`.
- Server settings: `sifting.nuggetsPerOre`, `tableHolds`, `strokes`, `findChance`.

## Main's picks, for Colten to confirm
- **Sifted Ore is new.** The spec said you keep the crushed ore, but then one ore could be sifted for ever. Sifted ore
  smelts into 1 ingot and can't be crushed or sifted again. Icons drawn, not yet approved.
- **Moonsilver Nugget is new** (nine make an ingot). Icon not yet approved. Copper uses Create's nugget; with no mod that
  has one, there's a two in three chance of a second Sifted Copper instead.
- Create's crushed iron, gold and copper can be sifted too.
- Recipes: Crusher = 2 steel plates, hopper, 2 steel gears, Emberbrass gear, 2 brick blocks, furnace. Sifting Table = 3
  planks, 1 Emberbrass plate, 4 sticks. Sifter = Sifting Table, 4 iron plates, steel gear, 2 brick blocks, furnace.

## Fixed on the way
The press's Crushing Die gave 1 Ember Dust although the plan and the JEI page say 2. It gives 2 now.

## Tests
In game 48 (`OreTests`, including a player holding a real brush), run repeatedly on the flat world. Unseen in game: all
screens, animations and JEI pages.

**The test world was never flat until now.** The bench's game data lists the normal dimensions as data files, and those beat
both `level-type` and the world preset swapped in earlier today, so gravel still fell into scenes about one run in fifteen.
`run.sh` now replaces the overworld dimension itself, and warns if the saved world isn't flat.

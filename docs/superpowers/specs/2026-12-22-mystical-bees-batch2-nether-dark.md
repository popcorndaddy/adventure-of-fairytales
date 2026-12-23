# Mystical Bees phase 3, batch 2: the Nether and dark bees (proposal, 22 Dec 2026)

> **Status:** DONE 22 Dec on the branch, READY FOR MAIN (board #210, handoff 2026-12-22). Question 5 (easter eggs) open.
> Was: PROPOSAL. Owner said "Start batch 2" (21 Dec). Nothing is built until each question below is answered.
> Sources: design bible `docs/superpowers/specs/2026-12-17-mystical-bees-design-bible.md` (lines 85-91, 128-137,
> 180-181, 299-302), phase 3 scope `docs/superpowers/specs/2026-12-20-mystical-bees-phase3-scope.md`, and the batch 1
> plan, whose kit (species file, Productive Bees' model, wild nest, job goal, climate, Field Guide, Jade, quests,
> selftest) this batch reuses.

## Rules that carry over

- Productive Bees' model, renderer, movement and spawn egg design; our own colours; default bee sounds.
- Combs on Productive Bees' comb texture, tinted; pollen on our pollen shape; every item has a real use in other mods
  (briefing rule 27, no dead ends); no screens; plain wording; a rarity line per wild species in `[wild_bees]`.
- Each bee takes a fitting existing block or its new flower; each new flower grows wild only in its own place
  (owner, 20 Dec): Emberbell in the Nether, Echo Bloom in the deep dark.
- Relationships between species (Grave makes living bees uneasy, Echo dislikes busy neighbours, Ember and Frost clash)
  stay in batch 3 with the rest of comfort, as in batch 1.
- Every item id and recipe type is checked against the pack's installed mods before building.

## Proposal: species, products and jobs (question 1)

| Bee | Found | Climate | Flower | Comb gives (plus honey and wax) | Our item and its uses | Job |
| --- | --- | --- | --- | --- | --- | --- |
| Cinder | Nests in nether wastes and basalt deltas | hot | Emberbell, or magma block or nether wart | charcoal 1-3, magma cream (20%) | Ember Pollen: Ars Nouveau Fire Essence; Iron's Spells fire focus | Melts snow and ice within 5 blocks of its hive, so crops keep growing in Serene Seasons' winter |
| Ember | A Cinder Bee whose hive has lava within 4 blocks may turn into one | hot | Emberbell, or magma block | blaze powder 1-2, Ember Essence (20%), Ember Honey (15%) | Ember Essence: Iron's Spells fire materials, the Ember set (phase 5). Ember Honey: a warming food (Fire Resistance for a short while, thaws freezing) | Furnaces, smokers and blast furnaces within 4 blocks of its hive cook about 25% faster |
| Grave | Nests in soul sand valleys | none: undead, never uneasy | wither rose, soul fire or soul campfire | bones 1-3, soul sand (20%) | Soul Wax (in place of normal wax): counts as wax; 4 soul torches from Soul Wax and sticks; Iron's Spells blood focus | Nether wart within 6 blocks of its hive grows faster |
| Echo | Nests in the deep dark (and Deeper and Darker's Otherside) | mild | Echo Bloom, or sculk or a sculk catalyst | sculk 1-2, Bottle o' Enchanting (10%), Echo Shard (2%) | Echo Pollen: Ars Nouveau Manipulation Essence; Iron's Spells eldritch focus | Sculk sensors and shriekers within 8 blocks of its hive stay quiet |

New flowers: **Emberbell** (wild in nether wastes and basalt deltas; plantable on netherrack, soul soil or beside
fire or lava in the Overworld) and **Echo Bloom** (wild in the deep dark; sways when a sculk sensor fires nearby).

## Questions for the owner (one at a time)

1. Products, uses and jobs in the table above.
   **Answer (22 Dec): "Looks right".**
2. How a Cinder Bee becomes an Ember Bee (proposed: each time it comes home to a hive with lava within 4 blocks,
   about 1 in 20, sure by the tenth time, like the Thunder Bee's lightning rule). Also rare in bastions?
   **Answer (22 Dec): "Lava only".** No bastion nests; lava is the only way.
3. Grave Bee climate: never uneasy (undead), or hot like its valley?
   **Answer (22 Dec): "Never uneasy".**
4. Looks: bees, combs, items, flowers and nests, previewed before anything goes in.
   **Bees (22 Dec):** colours previewed (batch1_bees_batch2_v2); Grave redrawn undead at the owner's ask (half skull,
   ribs, spine; not like Productive Bees' Zombie or Skeletal Bee): "Looks right".
   **Items (22 Dec):** combs, Ember and Echo Pollen, Ember Essence, Ember Honey, Soul Wax (`batch2_items_art.py`):
   "Looks right". Effects (ember flicker, ember comb glow, echo pulse, soul glints): "Add them".
   **Flowers (22 Dec):** Emberbell and Echo Bloom (`batch2_flowers_art.py`): "Looks right, with glow" (faint light like
   glow berries; slow flicker on the Emberbell, pulse on the Echo Bloom).
   **Nests (22 Dec):** first try (recoloured Meadow Nests) turned down; second try: Echo Nest kept ("echo nest is
   cool"), Cinder and Grave too far from a bee nest; third try for those two (a bee nest's build in their own
   materials, `batch2_nest_art.py`): "Looks right".
5. Easter eggs for this batch, if the owner wants more.

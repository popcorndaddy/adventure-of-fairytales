Status: PROPOSED (27 Dec 2026), waiting for the owner's approval. Board row #224.

# Mystical Bees: the ritual shrine and the five set rituals (rework batch 3)

Built from plan section D (`2026-12-27-mystical-bees-rework-plan.md`) and the owner's answers in the walk-through
(stop 5 and stop 6). Preview: `tools/quality/rework_b3/shrine.py --preview`.

## The shrine
- **Shrine Core** (1 block): a stone brick plinth with corner posts, an Ancient Wax body and a chiseled stone cap with a
  cradle where the Bee Cage sits.
- **Shrine Pillar** (2 blocks tall, placed as one item, like the Garden Post): plinth, shaft, a wax collar and a capital
  with wax running over its edge. Four of them stand at the corners, two blocks out from the core on each side (a 5x5 shrine).
- **Ancient Wax Block**: vanilla's honeycomb block recoloured to Ancient Wax. Stone parts use vanilla's own stone brick,
  chiseled stone brick and smooth stone textures.
- Recipes (cheap where it can be, Ancient Wax where it counts):
  - Shrine Pillar: 2 Ancient Wax and 4 stone bricks, in a pillar shape.
  - Shrine Core: 4 Ancient Wax and 4 stone bricks around a chiseled stone brick.
  - Ancient Wax Block: 4 Ancient Wax.
- Holding the core shows the outline of the pillars, and the outline stays until all four are placed. The core never
  places blocks.

## A ritual
1. Put the set's own block on top of each pillar (see the table).
2. Right-click the core with a Bee Cage holding the base bee. The cage sits in the cradle.
3. Right-click the core with each ingredient. They float in a slow ring over the core, as on Mystical Agriculture's altar.
4. Right-click the core with an empty hand to start. The ritual takes about 5 seconds (100 ticks) and turns the caged bee
   into the set bee. The ingredients are used up; the pillar blocks stay (proposed).

| Set bee | Base bee | Rune (Iron's Spells) | Pillar block | Ingredients |
|---|---|---|---|---|
| Thunder | Gale | Lightning | Aether blue aercloud | 4 Stormbloom Essence, 4 Tertium, rune, Royal Jelly, 2 Nursery Wax |
| Ember | Cinder | Fire | Ice and Fire dragonforge fire bricks | 4 Cinderbloom Essence, 4 Tertium, rune, Royal Jelly, 2 Nursery Wax |
| Frost | Rime | Ice | Twilight Forest aurora block | 4 Rimebloom Essence, 4 Tertium, rune, Royal Jelly, 2 Nursery Wax |
| Grove | Bloom | Nature | Twilight Forest root block | 4 Mossbloom Essence, 4 Tertium, rune, Royal Jelly, 2 Nursery Wax |
| Wraith | Grave | Blood | a Deeper and Darker block | 4 Duskshade Essence, 4 Tertium, rune, Royal Jelly, 2 Nursery Wax |

Every item and block name is checked against the pack's jars before the recipes are written.

## The five animations (100 ticks each, under docs/animation-directive.md)
Shared frame: ticks 0 to 20 anticipation, 20 to 60 build-up, 60 to 75 the ingredients stream into the cage, 75 to 80 the
peak, 80 to 100 follow-through and settle. The floating ring speeds up and rises through the build-up, with eased motion,
never constant speed.

- **Thunder:** small clouds puff from the aercloud tops; a little storm cloud gathers three blocks over the core; sparks arc
  from each pillar to the cloud, faster as it builds; at the peak a harmless bolt (no fire, no damage) strikes the cage
  with a flash; sparks scatter and the cloud thins away.
- **Ember:** embers lift from each pillar top and spiral inward and up into a ring; heat shimmer over the core; at the peak
  a column of flame rises from the cradle; embers drift down and cool into smoke.
- **Frost:** frost creeps across the ground from each pillar toward the core (particles only, no blocks change); ice
  crystals form on the pillars; a snow vortex spins up around the core; at the peak it bursts outward in snowflakes; it
  settles into falling snow.
- **Grove (earthy, not flowery):** the ground rumbles with dirt and root dust at each pillar; roots creep along the ground
  to the core; moss and soil spread over the core's plinth; at the peak a deep thump heaves soil and leaves up from the
  core; soil falls back and the shrine goes quiet.
- **Wraith (haunted):** nearby torches and lanterns gutter with soul flame and smoke; whispers; pale souls rise from each
  pillar and circle the core, lower and faster; at the peak a sculk shriek and the souls dive into the cage; a few drift up
  and fade.

Each ritual's motion is planned beat by beat, sampled between keys and previewed as a GIF before it is installed.

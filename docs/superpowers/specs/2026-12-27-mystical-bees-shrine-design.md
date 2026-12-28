# Mystical Bees: the ritual shrine and the five set rituals (rework batch 3)

> **Status: APPROVED** (owner: "Looks right", 27 Dec 15:54 UTC), second design, after the owner found the first "boring"
> and "low effort". Built on board row #224; the animations wait for their previews.

Built from plan section D (`2026-12-27-mystical-bees-rework-plan.md`) and the owner's answers in the walk-through
(stop 5 and stop 6). Preview: `tools/q## The shrine
- **Dais:** a 7x7 floor of Shrine Flagstone (dark polished stone). The core draws a honeycomb circle over it that glows
  honey gold at rest and floods with the set's colour in a ritual. A step of slabs around it is decoration, not required.
- **Shrine Core** (middle, two blocks tall): a hive-shaped body of glowing honey glass in brass bands on a stepped stone
  base; on top, a brass-framed bell jar where the Bee Cage sits.
- **Shrine Pillar** (each corner, two blocks tall): brass-trimmed shaft with a honey glass lantern, Glow Wax candles at the
  foot. The set's own block goes on top, then a **Shrine Crystal** (brass prongs holding a crystal that glows in the set's
  colour during a ritual).
- **Honey Bowl** (middle of each side): a brass bowl on a short pedestal, holding one ingredient.
- Holding the core shows the outline, which stays until every block is placed. The core never places blocks.

## A ritual
1. Put the set's own block on each pillar and a Shrine Crystal on each.
2. Right-click the core with a Bee Cage holding the base bee, and with 2 Nursery Wax (they go into the jar).
3. Put one ingredient in each bowl: 4 of the set's hybrid essence, 4 Tertium Essence, the rune, 1 Royal Jelly.
4. Right-click the core with an empty hand. About 5 seconds (100 ticks) later the cage holds the set bee. The ingredients
   are used up; the pillar blocks and crystals stay (approved with the second design, 27 Dec: "Looks right").

| Set bee | Base bee | Rune (Iron's Spells) | Pillar block |
|---|---|---|---|
| Thunder | Gale | Lightning | Aether blue aercloud |
| Ember | Cinder | Fire | Ice and Fire dragonforge fire bricks |
| Frost | Rime | Ice | Twilight Forest aurora block |
| Grove | Bloom | Nature | Twilight Forest root block |
| Wraith | Grave | Blood | a Deeper and Darker block |

Every item and block name is checked against the pack's jars before the recipes are written. Recipes for the shrine's
blocks are proposed with the build (Ancient Wax in the core, pillars and crystals).

y Wax |
| Wraith | Grave | Blood | a Deeper and Darker block | 4 Duskshade Essence, 4 Tertium, rune, Royal Jelly, 2 Nursery Wax |

Every item and block name is checked against the pack's jars before the recipes are written.

## The five animations (100 ticks each, under docs/animation-directive.md)
Shared frame: ticks 0 to 20 anticipation, 20 to 60 build-up, 60 to 75 the ingredients stream into the cage, 75 to 80 the
peak, 80 to 100 follow-through and settle. The ingredients lift out of the bowls and drift toward the jar through the build-up, the crystals lift and
brighten, all with eased motion, never constant speed.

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

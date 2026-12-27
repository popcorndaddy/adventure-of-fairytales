# Mystical Bees: the shrine rituals as set pieces (beat sheet)

> **Status: PROPOSED** (previews sent 27 Dec; waiting for the owner's approval)

The owner turned down the first rituals on 27 Dec ("they just look like particles ... these rituals should feel SO flashy
and cool and like a movie scene for a few seconds") and said "go" to set pieces. Each ritual now lasts 160 ticks (8
seconds). The script is `mysticalbees-mod/src/com/aof/mysticalbees/shrine/ShrineScenes.java`: for every tick it gives the
shapes to draw (block-textured boxes and panels, lightning), the screen shake, flash and darkness, and the particles.
The game draws it (`client/ShrineSceneRenderer`, `ShrineFx`, `ShrineScreen`) and so do the previews
(`tools/quality/rework_b3/ritual_preview.py`, through `tools/bench/javatest/scenes_dump.sh`). Nothing is placed in the
world, so everything is gone at the end. `run_shrine.sh` checks that each set piece is empty before and after, that
everything it raised has gone by tick 160, that the screen is calm at both ends and that the shake peaks at the change.

## The shared frame (ShrineRules)
| Ticks | Beat |
|---|---|
| 0 to 30 | anticipation: the circle and crystals take the set's colour, the first signs |
| 30 to 100 | build-up: the set piece grows |
| 100 to 122 | the ingredients stream into the jar |
| 122 to 130 | the peak; the cage changes at 124 with the biggest shake |
| 130 to 160 | settle: everything clears |

## Thunder
- 4 to 50: a storm cloud gathers 7 blocks up, white turning dark grey; the light dims and fog closes a little.
- 30 to 132: rain falls inside the shrine; splashes on the floor.
- 40 to 100: lightning crawls between the crystals.
- 100, 106, 112, 118: a bolt strikes each pillar's crystal (flash, small shake, impact sound).
- 124: the main bolt and three branches hit the jar, a white flash, the hardest shake, and a visual-only vanilla bolt.
- 132 to 160: the cloud breaks apart and drifts off.

## Ember
- 18 to 70: magma cracks open from each pillar to the core, with smoke and lava pops; the light turns to evening.
- 34 to 124: flames wreath and climb each pillar.
- 52, 58, 64, 70: basalt columns burst up from the floor (chips, a jolt each).
- 62 to 124: a fire tornado tightens round the jar and speeds up.
- 124: the eruption: a column of fire out of the jar, a ring of flame across the floor, an explosion and a big shake.
- 136 to 160: the cracks cool and close, the columns sink.

## Frost
- 6 to 132: snow falls inside the shrine and settles over the floor in one to three layers, from the pillars inward.
- 50 to 71: eight ice spikes erupt in a ring (chips, a jolt each).
- 64 to 96: the pillars freeze over.
- 70 to 124: a blizzard spins round the core, tighter and faster.
- 90 to 124: an ice shell grows over the jar; at 124 it shatters into shards and a ring of ice rushes outward.
- 138 to 160: everything melts away.

## Grove
- 6 to 122: the earthquake: a steady rumble and dust shaken up off the floor.
- 16 to 90: moss spreads over the floor from the pillars inward, in patches so the circle shows through.
- 22 to 100: vines climb each pillar, one face after another.
- 52, 58, 64, 70: stone pillars bound in roots thrust up round the core.
- 76 to 118: great roots arch from each pillar to the jar.
- 124: dirt and leaves burst from the jar, the hardest shake.
- 134 to 160: the roots pull back, the moss and vines wither, the pillars sink.

## Wraith
- 4 to 40: the light dies and fog closes in round the shrine.
- 8 to 154: soul fire flickers up round the circle's edge.
- 18 to 124: four hooded spirits rise from the floor and circle the cage, lower, closer and faster, facing it.
- 66 to 124: soul chains run from each crystal to the jar, sag, then pull tight.
- 124: the shriek: the spirits dive into the cage, soul particles burst, a shake.
- 130 to 160: the light comes back.

## Sounds
Vanilla sounds at the beats (ShrineCoreBlockEntity.beats): far thunder and rain, lightning impacts; lava, basalt breaking,
blaze burning, an explosion; powder snow, glass, wind, glass breaking; the Warden digging as the quake, stone breaking,
moss, rooted dirt; soul escapes, the soul sand valley mood, chains, the sculk shrieker.

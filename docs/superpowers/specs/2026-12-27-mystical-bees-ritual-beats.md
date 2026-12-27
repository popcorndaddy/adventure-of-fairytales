# Mystical Bees: the five shrine rituals, beat by beat (rework batch 3)

> **Status: PROPOSED** (27 Dec 2026), waiting for the owner's approval of the previews. Board row #224.

Written under `docs/animation-directive.md`. The code is `shrine/ShrineRules.java` (timing and curves, tested by
`tools/bench/javatest/run_shrine.sh`), `client/ShrineFx.java` (particles), `client/ShrineRenderers.java` (crystals,
beams, circle, the caged bee, the drifting ingredients) and the sounds in `shrine/ShrineCoreBlockEntity.beats`. The
previews come from `tools/quality/rework_b3/ritual_preview.py`, which follows the same numbers.

## The shared frame (100 ticks, about 5 seconds)
| Ticks | Beat | What every ritual does |
|---|---|---|
| 0 to 20 | Anticipation | The crystals dip a little (they gather themselves), the circle and crystals start to glow, a low chime. |
| 20 to 60 | Build-up | The crystals rise half a block, eased; the beams appear faint and thin; the ingredients lift off their bowls. |
| 60 to 75 | Stream | The ingredients arc in to the jar, shrinking, along the beams; the beams thicken. |
| 75 to 80 | Peak | The crystals jump a quarter block higher; at tick 76 the cage changes, with each set's own climax. |
| 80 to 100 | Settle | The crystals sink back with a small overshoot, the glow fades, each set's own falling-away. |

Every amount and position follows an eased curve (smoothstep), never a constant rate. Sampled every half tick, the
largest step of the crystals' lift is 0.041 blocks (no pops). The caged bee hovers in the jar, wings beating; in a
ritual it turns faster and lifts with the glow.

## Thunder (Gale Bee to Thunder Bee): a little storm
- 0 to 20: small clouds puff from the aercloud tops, more as it goes.
- 14 to 60: a storm cloud gathers three blocks over the core, wide at first and drawing in tighter and denser.
- 20 to 75: sparks arc from each crystal up to the cloud, rarely at first and nearly every tick by the end; low thunder at
  ticks 20 and 44.
- 60 to 75: sparks run along the beams to the jar.
- 75: a harmless bolt (no fire, no damage) strikes the jar, a flash and a burst of sparks.
- 80 to 100: the cloud thins and drifts apart.

## Ember (Cinder Bee to Ember Bee): a spiral of embers, a column of flame
- 0 to 20: small flames flicker on the crystals.
- 20 to 75: embers lift from all round and spiral inward and upward into a tightening ring, turning faster; heat haze
  (smoke) over the jar.
- 60 to 75: flame runs along the beams.
- 76 to 84: a column of flame shoots up from the jar, lava pops at its base; a blaze's roar.
- 84 to 100: embers drift down and cool into smoke.

## Frost (Rime Bee to Frost Bee): frost creeps in, a snow vortex, a burst
- 4 to 56: frost creeps across the ground from each pillar's foot toward the core; ice forms on the pillars.
- 24 to 75: a snow vortex spins up around the core, taller and tighter and faster; crunching snow at 20 and 40.
- 60 to 75: snow runs along the beams.
- 76: the vortex bursts outward in a ring of snowflakes; glass shatters.
- 80 to 100: it settles into gently falling snow.

## Grove (Bloom Bee to Grove Bee): earthy, not flowery
- 0 to 30: the ground rumbles at each pillar: dirt and root dust jump up; rooted dirt cracking at ticks 4, 12, 26 and 42.
- 16 to 60: roots creep along the ground from each pillar to the core, moss in their track.
- 40 to 75: moss and soil spread over the core's plinth.
- 60 to 75: motes of earth (never petals) run along the beams.
- 76: a deep thump (the Warden's dig sound) heaves soil and a few leaves up from the core.
- 80 to 100: the soil falls back and the shrine goes quiet.

## Wraith (Grave Bee to Wraith Bee): haunted
- 0 to 70: the pillars' lanterns and every torch and lantern within 8 blocks gutter with soul flame and smoke; whispers
  (soul sounds) at ticks 6, 24, 44 and 58.
- 10 to 75: a pale soul leaves each crystal and circles the core in a violet mist, lower and closer and faster.
- 60 to 75: violet mist runs along the beams.
- 76: a sculk shriek, and the souls dive into the cage.
- 82 to 100: a few souls drift up out of the jar and fade.

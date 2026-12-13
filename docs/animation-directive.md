# Professional animation engineering (owner's directive, 12 Dec 2026)

Applies to **every** custom animation in Adventures of Fairytale: mobs, bosses, creatures, NPCs and animated objects
(machines, crate lids, floating tools), existing and future, unless a deliberate stylistic exception is written down
here. The quality standard is never lowered for later work.

**Benchmark:** Book of Dragons, for craftsmanship, fluidity, creature personality, convincing movement and
presentation. Never copy its (or anyone's) models, animations or assets.

## Principles (owner)
1. Plan deliberately, frame by frame.
2. Every motion has anticipation, action, follow-through and recovery.
3. Keyframes dense enough, and placed carefully enough, for fluid motion.
4. The right interpolation, easing and timing curves.
5. No robotic linear movement, abrupt transitions, frozen body parts, mechanical repetition or unnatural poses.
6. Weight, momentum, balance and believable movement.
7. Secondary motion where it belongs: tails, wings, ears, cloth, head, body recoil.
8. Transitions blend naturally between idle, locomotion, combat and other states.
9. Each creature moves with its own personality.
10. Optimised for Minecraft without giving up visual quality.

"Frame by frame" means every part of the timeline is deliberately controlled: authored keys, intermediate poses,
motion curves and sampling. It does not mean keying every rendered frame when interpolation or procedural motion
does it better.

## Workflow (every animation)
1. Inspect the existing animation code and files for that creature or object.
2. Work out its anatomy, proportions, movement style and personality (the species file's traits say who it is).
3. Plan the timeline and the key poses (a written beat sheet: tick, pose, intent).
4. Author keys and interpolation.
5. Implement in the right framework (below).
6. **Sample it at intermediate timestamps**, not just the first and last pose: contact sheets and motion curves.
7. Look for clipping, jitter, snapping, unnatural rotation and inconsistent movement.
8. Refine timing, posing, interpolation and transitions.
9. Test in game whenever possible (ask the owner first: it uses his PC and his credit).
10. Document the animation and how it's built.

## Quality gate
An animation is never done because it compiles. It's reviewed for fluidity, natural motion, timing, weight,
character, transitions, visual consistency, performance and technical correctness. If it fails any of these in a
way that matters, it is revised first. Preview images or a GIF go to the owner for approval before anything is
installed (standing rule).

## How animation is built in this project
- **Creatures (GeckoLib 4.8.5):** `.geo.json` and `.animation.json` in `buddies-mod/res/assets/aof_buddies/`,
  authored by script (no Blockbench or Blender in the cloud session). Geo frame quirks: rotations apply as
  Rz(-z) Ry(y) Rx(-x), x and pivots mirrored from the Bedrock file (as GeckoLib does).
- **Machines and objects:** block-entity renderers driven by the pure-Java motion core
  `industry-mod/src/com/aof/industry/anim/` (Ease, Spring, PressStroke, Flywheel, LidMotion, MachineMotion), with
  unit tests in `tools/bench/javatest/run_anim.sh`. Server sends state changes; clients interpolate every frame.
- **Previews:** `tools/creature_book/geo_render.py` renders a model. **It only poses the first keyframe today**, so the
  first animation task builds the in-between sampler (`tools/anim/`): evaluate every bone at any time t with
  GeckoLib's interpolation (linear, catmullrom, bezier, step), render contact sheets (e.g. every 2 ticks), plot each
  bone channel's curve, flag pops (a jump in angle between neighbouring samples), and assemble a preview GIF.
- **States and transitions:** creatures pick animations from their real state (the Creature Mind's intent and
  expression, hiding, working, moving). Never from a timer. GeckoLib controllers cross-fade with transition ticks;
  machines cross-fade in `StateClock`.

## Exceptions
None yet.

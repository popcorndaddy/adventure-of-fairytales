> **Status (19 Dec 2026):** DRAFT, waiting for the owner. Board #208. Owner, 19 Dec 22:30–22:33: a menu screen like
> the Minecraft Dungeons menus: "your character sitting around a campfire with a dragon in the background", "YOUR
> character skin", "an actual Ice and Fire dragon silhouette flying in the background by the castle, back and forth",
> "poking the fire and like kicking rocks into it or resting his hand on his cheek so it feels alive while the fire
> crackles". Reference: his concept picture (moonlit campfire, castle on a cliff with waterfalls, lake, purple
> flowers, lanterns, a dragon by the moon). Choices: a 3D foreground with a painted backdrop; redesign the whole
> layout (buttons and logo too).

# The campfire title screen

## What the player sees
A night scene that is never quite still. On the left, the player's own character (their real skin, and their cape
if they have one) sits on a log by a campfire, in 3D. Flames flicker, sparks rise and smoke drifts; the fire
crackles. Behind, across a lake, a castle stands on a cliff with lit windows and waterfalls, under a big moon and
stars. Far away, an Ice and Fire dragon flies back and forth by the castle as a dark silhouette. The logo sits at
the top centre; the buttons sit where the scene is darkest.

## The scene, in three depths
1. **Foreground (real 3D, Minecraft's own blocks and models):** the log seat, the campfire (the real campfire
   model, with our own flame, spark and smoke particles), a stone ring, a sword leaning on the log, two lanterns on
   posts, a barrel and a bit of fence, grass and purple flowers, tree trunks and leaves framing the edges. Fireflies
   drift through it. The camera sits low and slightly to the side, like the reference.
2. **The player (real 3D):** the local player's skin and cape, the player model posed by our own animation.
3. **Backdrop (painted by hand in the pack's pixel style, in layers):** sky gradient with twinkling stars, the moon,
   drifting clouds; the castle on its cliff (windows flicker softly), two waterfalls (animated), the lake (moonlight
   shimmers on it); distant tree silhouettes. Layers shift a little with the mouse (parallax) so it feels deep.

## The character: alive, not looping
An idle cycle that never repeats in the same order, planned beat by beat under `docs/animation-directive.md`
(anticipation, action, follow-through, recovery; eased, with weight), each previewed as frames for approval:

| Action | What happens | About |
|---|---|---|
| Rest | Sits, breathing; head drifts a little; now and then glances around | the default, 6–12 s |
| Poke the fire | Leans in, prods the logs with a stick; a puff of sparks, the flames flare for a moment | 3 s |
| Kick a pebble | Shifts his weight, flicks a pebble into the fire with his boot; it lands with a few sparks | 2.5 s |
| Chin on hand | Elbow on knee, chin on his hand, watching the flames | 5–8 s |
| Watch the dragon | When the dragon crosses near the moon, his head turns to follow it, then back to the fire | while it passes |
| Warm hands | Holds both hands out to the fire, rubs them | 3 s |

## The dragon
- **The real Ice and Fire dragon model**, flying a slow loop by the castle and turning back, wings beating then
  gliding, drawn as a dark silhouette against the sky (a faint rim of moonlight on its edge). It changes between fire,
  ice and lightning dragons from visit to visit.
- **How:** Ice and Fire's own model is drawn on the title screen (we use their mod as it is, we copy nothing). This
  needs a small stand-in world on the menu, which some mods do; it's the hardest part. If it can't be done safely,
  the fallback is a silhouette animation captured from their model (frames rendered from it), and Colten is asked
  before using it.
- Without Ice and Fire installed, a plain dragon silhouette of our own is used.

## Sound
The fire's crackle (Minecraft's campfire sounds) under the pack's menu music, a soft night ambience, and a faint
distant wing beat when the dragon passes closest. All follow the game's volume sliders.

## Layout (redesigned)
- **Logo (owner, 22:34: not the concept picture's logo):** top centre, close to the installed loading-screen logo
  (chunky Minecraft-style stone letters, "ADVENTURES OF" over "FAIRYTALE", vines and flowers), re-lit for night:
  cool moonlit stone with a soft silver rim on the top edges, deep blue shadows, the vines hung with a few tiny
  glowing lanterns and fireflies, and the flowers purple to match the scene. Hand-drawn pixel art, not a filter.
- **Buttons:** Singleplayer, Multiplayer, Mods, Options, Quit, plus a small row for Language and Accessibility; on the
  right, over the lake's darker area, styled like the pack's books (parchment and brass). World Host's button
  stays. Other mods' title-screen buttons are kept, not lost.
- Splash text and version in the bottom corners, small.

## How it's built
- In AOF: Buddies and Bosses (client only), as a new title screen; FancyMenu stops customising the title screen
  (its other menus stay). The old video background is removed from the pack.
- A setting turns the live scene off (a still image of it instead) for slow computers, and it pauses when the
  window isn't focused (Dynamic FPS already helps).
- Never crashes the game: if anything in the scene fails, the plain still image shows instead.

## Previews and approval, in order
1. A still mock-up of the whole screen (layout, scene, logo, buttons) for approval.
2. The backdrop, hand-drawn, layer by layer.
3. Each idle action as a frame sheet and GIF; the dragon's flight.
4. The full screen running on Colten's PC (asked first).

## Settled
- Logo: based on the installed loading-screen logo, re-lit for night (owner, 22:34). Buttons: redesigned (owner liked
  them).

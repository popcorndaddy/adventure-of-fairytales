# Hand-off: Storage & Industry, rotation (Main, Industry chat, 20 Dec 2026)

Branch `main-session/industry-ch1`. Stage II, Ch 4, part 2. Not released, not installed, not seen in game by the owner.

## Built
- **Create shafts** (`compat/CreateShafts`, loaded only with Create): any turning shaft running into a machine's face turns
  it. No extra block and no mixin: the cost (4 SU per RPM for each machine) is written on the shaft's own entry in its
  Create network and checked every 5 ticks. Slowest shaft that works: 4 RPM, so every Create power source counts.
- **Water Wheel** (`wheel/`, `anim/WheelMotion`, `client/WaterWheelRenderer`, art `tools/industry_art/wheel/wheel.py`).
  Reads the moving water above, below and beside it and turns the right way. Look APPROVED by Colten 20 Dec ("the water
  wheel looks good").
- **Server settings** `rotation`: enabled, speed (0.75), createStress, createMinimumSpeed.
- **Faster wins** (redesign v2 §3): a turned machine with fuel or boiler heat uses that instead. Before, turning stopped it
  lighting its own fuel. Crates don't feed fuel to a machine while it's being turned.

## Fixed in what was already built
- A press run by the crank or the boiler dropped its "working" flag every tick (jerky animation, two updates a tick).
- Higher-tier presses made 1 item a stroke instead of 3/5/7 unless they burned their own fuel. Turned: full batch, free.
  Heated: full batch, the boiler pays for the extra items.
- The Ember Boiler never went out. It now goes out 2 seconds after the last machine runs out of work.
- The Hand Crank turned anticlockwise though its code says clockwise.

## Item Pipes, Drive Belts and the Wrench (owner, 20 Dec 08:05 and 08:10)
His words: the belt must be "an item you have in your inventory and you can just place it"; "I want the wrench to be used on
pipes and belts more so than the machine itself"; the crate end's mouth widens for output, the chest end is slightly
narrower for import, with a coloured band; belts "thin", with "a little bit of slack when they rotate"; pulled out the way
belts are placed in Find The Needle; "farther than 5 blocks away you should need some kind of post". "After this is
finished you can move on."
- **Water Wheel** stands alone on a trestle (`DEEP` = legs to the stream bed). No longer fixed to a machine.
- **Drive Belt** (`belt/`): `BeltNode` (wheel or post) holds links; `Belts` has every rule (path, reach, cost, problems,
  what a wheel turns). Right-click one end, the belt follows you (`client/BeltPreview`, green/red, stops where the belts
  run out), right-click the other end. One belt a block, 5 blocks at most, clear path needed. Wheel turns up to 4 machines.
- **Belt Post**: up to 4 belts, stacks, any number in a run.
- **Item Pipe** (`pipe/`): glass and copper, items visible inside. Every end starts as Import; nothing moves until one is
  Output (the rule Pipez and Mekanism share). The pipe that took items owns them until they arrive; a full end sends them
  to another end, then home, then they wait. On our machines a pipe finds the right slots from any side
  (`PipeAccess`, `goesWithInputs`), so machine faces rarely need the wrench. Face settings on machines still work.
- **Wrench**: pipe end = Import, Output, off; pipe join = on/off; either end of a belt = take it off; sneak = pick a pipe up
  (heat pipes too).
- Settings: `rotation.beltLength`, `rotation.machinesPerWheel`, `itemPipes.*`.
- Art: `tools/industry_art/hand.py` (shared palette and packer), `wheel/`, `belt/`, `pipe/`; `pipe/preview.py` draws the scenes.
- Recipes are Main's picks: Item Pipe (2 copper, 1 glass = 4), Drive Belt (2 leather, 1 string = 4), Belt Post (iron plate,
  2 fences = 2), Water Wheel (4 planks, 4 iron plates, Emberbrass gear).
- **Not seen in game:** everything drawn by the client (belt, pull-out preview, items in pipes, pipe ends). It compiles and
  the previews use the real models, but only the owner's PC can show it.

### Colten's review, 20 Dec 08:43
- Pipes "look cool" and the see-through glass stays. Not the bright orange metal (wants it "slightly more rustic") nor the
  white dots on the glass. Redrawn: worn rails, iron collars, even glass tint, duller bands. Three materials drawn
  (`pipe.py <assets> bronze|iron|oak`); bronze is in the branch until he picks. Delete the other two sets after that.
- Belts cut through the post (his screenshot). The post's plate is now an open fork (`BeltRenderer.forks`): belts running the
  same way sit side by side, others go on the next fork up. Belts may run off a post at 35 degrees at most. `Belts.problem`
  checks both strands, hanging, against every block and the machine itself (`wrong_side`).

## Tests
- `tools/bench/javatest/run_wheel.sh`: 26/0, `run_pipe.sh`: 9/0. All other sets pass.
- **New: real in-game tests** `tools/bench/gametest/run.sh`: Forge's automatic test mode with our mod and Create, no PC files
  needed. 30/30 on 20 Dec (running, still and falling water, shafts, stress, closed faces, overstress, tier batches, fuel
  first, crank, boiler and heat pipe, belts, posts, the belt item and wrench, item pipes: delivery, full chests, breaks, saving, feeding a press). `NO_CREATE=1` checks the mod starts alone: it does. Needs `EULA=true`; Colten agreed to
  Minecraft's EULA for this test server on 20 Dec. Setup is in the script's header. Add a test class for each new machine.
- Not covered: anything drawn on screen, and JEI.

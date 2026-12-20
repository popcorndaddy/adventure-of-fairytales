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

## Open: where the wheel goes (owner's decision)
Colten, 20 Dec: it "feels kind of weird having it attached to a block like that", and with several machines touching
"there's almost no way to even use it". The placement in `WaterWheelBlock` (on a machine's side) is to be replaced once he
has picked an option. Its recipe (4 planks, 4 iron plates, 1 Emberbrass gear) is Main's pick and needs his OK too.

## Tests
- `tools/bench/javatest/run_wheel.sh`: 26/0. All other sets pass.
- **New: real in-game tests** `tools/bench/gametest/run.sh`: Forge's automatic test mode with our mod and Create, no PC files
  needed. 15/15 on 20 Dec (running, still and falling water, shafts, stress, closed faces, overstress, tier batches, fuel
  first, crank, boiler and pipe). `NO_CREATE=1` checks the mod starts alone: it does. Needs `EULA=true`; Colten agreed to
  Minecraft's EULA for this test server on 20 Dec. Setup is in the script's header. Add a test class for each new machine.
- Not covered: anything drawn on screen, and JEI.

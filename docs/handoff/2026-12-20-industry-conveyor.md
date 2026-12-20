# Storage and Industry, Conveyor Belt (Ch 7): handoff, 20 Dec 2026

Branch `main-session/industry-ch1`, board row #190 (Main, Industry chat). **Built, look approved by Colten** (movement "looks fantastic",
colour set B). Nobody has seen it on screen in the game yet.

- **One block** (`conveyor/ConveyorBlock`). Facing is the way it runs. `ConveyorRules` works the shape out from the belts around it and
  writes it in the block state (`shape`, 78 of them, listed in `BeltPath`), so both sides of the game always agree.
- **The curve** (`BeltPath`) is everything: belt, rails, slats, items and riders follow it. No Minecraft classes. `ConveyorTest` checks that
  every pair of pieces meets at the same place and angle. Lengths are whole slats (8), so slats never jump at a joint.
- **Drawing:** `BeltMesh` makes the pieces, `client/ConveyorModel` bakes them into the world's mesh (the leather is an animated texture, so long
  lines cost nothing), `client/ConveyorRenderer` draws slats (within 40 blocks) and items.
- **Items** (`ConveyorBlockEntity`) move a pixel a tick on both sides; the server only sends what a client can't know, and a correction
  every 5 seconds. A fixed speed, because the leather's texture can't follow a setting.
- **Pipes:** a belt running into a pipe hands it lots through `ItemPipeBlockEntity.accept`. A pipe joins a belt by itself only at the belt's start
  or from above; on a side, set it to Output with the wrench to pull things off.
- **Riders** are pushed in `stepOn`, not on upright belts. Setting: `conveyor.carriesRiders`.
- Art: `tools/industry_art/conveyor/` (`conveyor.py` textures, `preview.py` draws the real mesh through `ConveyorTest`).

## Tests
In game 69 (`ConveyorTests` 11), `tools/bench/javatest/run_conveyor.sh` 117. Not tested: anything on the client, a multiplayer client's view of a
busy line, Create's belts, funnels and arms against it.

Installed on Colten's main pack for him to test, 20 Dec: `2026-12-20-owner-test-install.md`.

## Next
Item Filter (one item for pipes, belts and arms; on a Y it sends only those items that way), then the Transfer Arm. Previews first.

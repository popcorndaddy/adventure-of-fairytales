# 25 Dec: Storage & Industry, owner's test list (Duet)

**Branch:** `claude/project-thread-wiqmxr`, merged into `main` on Colten's word (25 Dec 05:34Z: "just move everything to main, I'll get it to install all my fixes").
**State:** written and parse-checked only. Duet's cloud session has no Minecraft jars, so nothing here is compiled. **Main: compile, run
the bench (unit tests and gametests) and fix any compile slips before installing.** Pure-Java tests run here: CoreRules 14/14, Quarry 25/25,
ResonanceFlow 25/25; `tools/ci/run_checks.py` 0 problems.

## What changed (the list is `docs/superpowers/specs/2026-12-25-industry-owner-test-list.md`)
1. Resonance Attuner: glass tub with a liquid level (blockstate LEVEL 0-8).
2. Attuner to Cell: a stream like the crystals' (renderer), no particle motes.
3. Crystals fade in 6 steps (`_drain1`..`_drain5`, `_dark`), sound and light per step.
4. Quarry no longer skips: stop rewinds to the earliest unfinished pick; waits on unloaded chunks.
5. Our pop-ups (Assembler, notes) in the dark achievement look, 1.15x and 26 px lower. The quest mod's pop-up is left as is (owner).
6. Core screen drawn larger (up to 1.75x, whole pixels), mouse scaled to match.
7. Break particles: every model breaks into a whole material texture (`tools/industry_art/particles.py`).
8. The Rune Core holds the items (saved on the Core, kept in its item when broken); gems only add room; gems redden as it fills; Jade on
   pylons and the Core; up to 8 extra Core Pylons anywhere in range (config `extraPylons`). `GemItem` lost its ledger; `CoreRules.insertAll/extractAll` deleted.
9-10. Core outline alpha 0.18 with faces between outline blocks left out; `RuneCoreItem` places the Core where the held outline shows it.
11-13. Quarry outline: thin white line only; Show Area works while running; start/stop sounds `quarry.start/stop`.
14-15. Idle pickaxes spread over standing pillars; upgrades: Speed (faster), new Pickaxe Upgrade (+2 pickaxes), Efficiency; 4 of each max.
16. Sigil marks face out of the block the right way round (`RuneRenderers.quad` winding); Plenty and Mending bind to the Quarry Controller
    (Plenty: chance of an extra drop; Mending: mined experience repairs any pickaxe).
17. Spectacles draw at AFTER_WEATHER so nothing hides them.
18. Assembler: live updates went through `load()` and reset the animation; `onDataPacket` now calls `readSync`. Ingredients float in from
    the Core or chests (state GATHERING) before each new part.
Also: Assembler amount can be typed (1-100), recipe grid can't be clicked or dragged onto (ghost packet removed); one chute per double
chest, in its middle; Jade shows a Drive Belt you look at (`addRayTraceCallback`, `fakeBlock`).

## For Main to check first (most likely compile or API slips)
- `JadePlugin`: `addRayTraceCallback`, `blockAccessor()...fakeBlock(...)`, `isFakeBlock()/getFakeBlock()` (Jade 11 API, written blind).
- `RuneCoreItem.updatePlacementContext`, `BlockPlaceContext.at`.
- `MultiblockGhost`: `model.getQuads(state, dir, rand, ModelData.EMPTY, null)` and `VertexConsumer.putBulkData(pose, quad, r, g, b, light, overlay)`.
- `CoreScreen` zoom: mouse handling overrides.
- Gametests changed: `CoreTests` (new: core holds items, extra pylon adds room, broken Core keeps items).

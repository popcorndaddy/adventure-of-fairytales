# Storage and Industry, Phase A (Foundation) Implementation Plan

> **Status (16 Dec 2026):** IN PROGRESS: Phase A of the 13 Dec redesign; see the progress ledger at the end. Board #190.

**Updated 13 Dec for the approved redesign** (`docs/superpowers/specs/2026-12-13-storage-industry-redesign.md`):
this is its Phase A. Changes: sounds wait for CC0 library access (no placeholders), the Artificer's Journal chapter
system and JEI information pages are added (Tasks 9-10), Mekanism is out. Progress ledger at the end.

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans. Master Academy departments:
> Studio, Animation, VFX, Audio, Optimization, QA, Minecraft modpacks.

**Goal (design bible §9, P1):** the shared foundation every later machine stands on. The smelter, press and crate move
onto it **with no change in behaviour**; the animation, VFX, outline and sound libraries exist; client config and
debug commands exist. No new content in this phase.

**Spec:** `docs/superpowers/specs/2026-12-08-industrial-fantasy-design-bible.md` (§5, §7, §8, §9, §10).
**Directive:** `docs/industrial-fantasy-directive.md` (§5, §11, §12, §13, §14, §15).
**Owner's go-ahead:** 2026-12-11, "finishing my storage and industry mod step by step exactly how it was planned".

## Approval gate (end of Phase 1)

1. Every existing bench scenario gives the same result as before (crate_tiers 29, crate_craft 15, crate_behaviour 6,
   crate_channel 11, machine_tiers 12, stamp 12, leafy_reach 4, review_fixes 6; machine_scenario numbers identical).
2. A test scene (`/aofi testscene`) shows each outline primitive and each particle preset. **This part needs the
   owner's PC** (the bench server can't render). Ask before testing.
3. Old saves load: a world saved on 1.1.3 opens on the new version with every machine, item and upgrade in place.

## Global constraints

- Forge 1.20.1 / 47.4.28, Java 17, Mojang names remapped to SRG by `tools/build_mod.sh` (no Gradle).
- `core/` and `anim/` never import another mod's classes. Compat lives in `compat/<mod>/`, loaded only when the mod is.
- The server sends **state changes only** (state + start tick). Clients animate. No per-tick packets.
- Idle machines emit nothing and tick nothing extra. Effects follow the client config (density, reduced mode, distance).
- NBT stays compatible: keep the existing keys (`Items`, `BurnLeft`, `BurnTotal`, `Progress`) and add, never rename.
- Never claim a visual works until it has been seen in a real client.

## Environment status (2026-12-12)

This cloud session has **no build toolchain** (`/home/claude/gk_tc`) and **no bench server**: earlier sessions staged
both from the owner's PC (`Claude outputs\aof_build_toolchain.tar.gz`), and Forge, Mojang and mod-download sites are
blocked here. Pure-Java parts can be compiled and tested with the JDK alone; anything that touches Minecraft classes
can't be compiled until one of these is true:
- the session's network allows `maven.minecraftforge.net`, `piston-meta.mojang.com`, `piston-data.mojang.com`,
  `libraries.minecraft.net` (to rebuild the toolchain) and a mod download site (to rebuild the bench server); or
- the owner's PC is linked (Remote Control), so the toolchain backup can be staged again.

## Tasks

### Task 1. Animation core, pure Java ✅ done 2026-12-12

Files: `industry-mod/src/com/aof/industry/anim/{Ease,Spring,AnimState,StateClock,PressStroke,Flywheel,LidMotion,FloatBob}.java`
Tests: `tools/bench/javatest/AnimTest.java`, run with `tools/bench/javatest/run_anim.sh` (**55/55 pass**).

- `Ease`: eased curves (quad, cubic, sine, smoothstep, outBack).
- `Spring`: closed-form settle (same pose on every client) and a stateful follower for procedural motion.
- `AnimState`: IDLE, ACTIVATE, OPERATE, PAUSE, STARVED, SHUTDOWN, JAMMED, AWAKENING; network id = ordinal, append only.
- `StateClock`: (state, start tick) → elapsed time and an 8-tick eased cross-fade; ignores repeated packets; lag-safe.
- `PressStroke`: the bible's 24-tick stroke (rise 7 → strike 3 → hold 3 with 1 px shake → spring recovery 11), placed
  at the end of each recipe cycle so the item is pressed as the hold ends; fast cycles squeeze it; one impact per cycle.
- `Flywheel`: 16-tick spin-up, 30-tick coast-down, 4-tick stutter on impact.
- `LidMotion`: crate lid 20° with a spring pop, 10-tick hold, bounce on close; reopening never jumps.
- `FloatBob`: ±1.5 px two-wave drift with a per-part phase.

These classes are not used by the mod yet (Task 3 wires them in), so 1.1.3's behaviour is unchanged.

### Task 2. Machine core (`core/`) — needs the toolchain

- Move `machine/MachineBlockEntity` to `core/MachineCore` with three additions: an `AnimState` field set by the server
  from what already happens (burning + work = OPERATE, fuel but no input = STARVED, output full = PAUSE, die missing
  for a die recipe = JAMMED, fire just lit = ACTIVATE for 16 ticks, fire out = SHUTDOWN), a `long stateStart`, and
  `syncState()` that sends a block update only when the state changes.
- `HearthSmelterBlockEntity` and `MechanicalPressBlockEntity` extend it unchanged otherwise. The press's own
  `working/rate/progress` sync stays until Task 3 replaces it, so behaviour can be compared side by side.
- Crate: `SortingCrateBlockEntity` records `lastDelivery` (game time) when items enter; synced the same way.
- Proof: all bench scenarios unchanged; new bench check `anim_state_scenario.py` reads `/aofi anim <pos>` for each
  state transition (light, feed, starve, fill output, pull die, put out).

### Task 3. Client animation driver (`anim/client/`) — needs the toolchain

- `MachineAnimator` per block entity on the client: holds a `StateClock`, a `Flywheel`, and the last stroke tick;
  `clientTick()` advances them; renderers read poses with `partialTick`.
- Press renderer uses `PressStroke.ram()` and `shake()` (replacing `STAMP_START/STAMP_HIT/HOLD_END`), the flywheel
  for the gear, and fires impact effects from `impactBetween()` (once per stroke, same tick on every client).
- Crate renderer draws the lid as a separate model turned by `LidMotion.angle()`.
- Detail levels from client config: Full / Reduced (no shake, no idle sway) / Minimal (key motion only); distance
  cut-off (default 32 blocks) beyond which only the key motion plays.
- `/aofi anim <pos> <state>` forces a state; F3-style overlay toggle shows state, tick and weight; slow-motion toggle.

### Task 4. VFX library (`vfx/`) — needs the toolchain, art first

- Particle types: spark, dust puff (tinted), rune glyph, Resonance mote, trail ribbon, pulse ring. Sprites hand-drawn
  4–8 frames each following `docs/art/style-guide.md`; **previews to the owner before they go in**.
- Emitter presets as JSON (`assets/aof_industry/vfx/*.json`): size, colour ramp, lifetime, rate, velocity, count.
  Machines play a preset by name (`press_impact_metal`, `press_impact_stone`, `smelter_ember`, `crate_dust`).
- Client config: particle density 0–100%, reduced-effects mode, distance cut-off. Idle machines emit nothing.

### Task 5. Outline and highlight renderer (`outline/`) — needs the toolchain

- One renderer on `RenderLevelStageEvent` (after translucent blocks): edge box with corner markers, translucent volume,
  ghost block (35% alpha, tinted), animated connection line with moving dots, layer slice, direction arrow, labels.
- States: valid (soft teal, solid), invalid (amber-red, dashed), obstructed (grey, dotted), active (pale gold, solid).
  Pattern differs as well as colour. Faint pass through walls, full pass depth-tested. Never places blocks.
- First user: the Tuning Fork shows crate channel links while held, fading over 0.5 s.

### Task 6. Sound library (`sound/`) — **waits for CC0 library access** (owner, 13 Dec); no placeholders

- `sounds.json` with ~30 events and variants; a `MachineSounds` helper with ±6–10% pitch, a cooldown so fast cycles
  don't stack, positional falloff, and a looping gear sound that follows the flywheel's speed.
- Sources: Kenney (CC0), OpenGameArt (CC0 only), Freesound (CC0). Every file listed in `CREDITS-SOUNDS.md` with its
  source and licence.

### Task 7. Client config and debug commands — needs the toolchain

- `aof_industry-client.toml`: animation detail, particle density, reduced effects, effect distance, connection lines.
- `/aofi anim`, `/aofi testscene` (builds a floor with one of each machine and each outline primitive), overlay toggle.

### Task 9. JEI information pages (owner, 13 Dec)

- A shared `compat/jei` helper that adds an information page to any item from the lang file
  (`jei.aof_industry.info.<item>`), so every chapter only writes text.
- First pages: Emberstone and Moonsilver ores (height band, how common, which pickaxe; numbers taken from the
  worldgen data and checked with `/aofi count`), Ember Charge, the Sorting Crate tiers, the Tuning Fork, the dies.
- Proof: bench JEI isn't visible, so a unit check that every info key exists in `en_us.json`, plus the in-game look.

### Task 10. Artificer's Journal: chapter system and look

- The look follows the Book of Creatures style (owner rule for every book). **Mock-ups to the owner first.**
- Chapters come from data (`assets/aof_industry/journal/chapters/*.json`: goal, new things, pages); a chapter's goal is
  an advancement; finishing it unlocks the next and plays a chime. Industry must stay standalone, so the screen lives
  in Industry, not Buddies.

### Task 8. Gate

Run every bench scenario, compare with the 1.1.3 results in `tools/bench/*report*.txt`, write the Phase 1 handoff,
bump to 1.2.0 on a branch, and **ask the owner before the in-game test scene check**.

## Ledger
- Task 1: done (12 Dec), AnimTest 55/55.
- Task 2: done in place in `machine/` and `crate/` (12 Dec; states set by the server, synced on change). Ruling: kept
  in `machine/` rather than moving to `core/`, since moving files changes nothing for the player.
- Task 3: partly done (12 Dec): press and smelter motion and the hinged lid. Left: detail levels, distance cut-off,
  overlay and slow motion.
- Task 9: done (13 Dec): JEI info pages for the ores (from the worldgen data), raw materials, Ember Dust and Charge,
  dies, Upgrade Frame, Efficiency and Auto-output; `tools/bench/jei_info_check.py` (fails on a missing key: seen).
- Task 7 (part): client settings `aof_industry-client.toml`: animation detail (Full/Reduced) and effect distance,
  driving the press shudder. Ruling: only settings that do something exist; density and lines come with their effects.
- Task 5 (part): `client/OutlineRenderer`: boxes with corner marks (solid or dotted) and links with travelling dots,
  fading over 0.5 s; first user, the Tuning Fork showing Moonsilver crates and their channels. Ruling: depth-tested
  pass only for now; the faint through-walls pass needs its own render type and comes with the quarry.
- Removed: the old press stroke code (`headDrop`, `STAMP_*`, `stroke()`, `hitThisStroke`).
- Bench after these: crate_tiers 29, crate_craft 15, crate_behaviour 6, crate_channel 11, machine_tiers 12,
  crate_lamp 4, stamp 12, review_fixes 6. Not seen in game yet.
- 13 Dec: sounds (Task 6) done from the Kenney CC0 library: press stamp and lift, crate lid open and shut, Tuning Fork
  (owner's picks), Industry 1.2.1.
- 13 Dec: **crates feed the factory** (redesign §9.3, approved; Phase B pulled forward because it's pure logic the bench
  can prove): `ServerConfig` (`aof_industry-server.toml`: on/off, machines per tier 1/2/4/6), crate `feeds()` in face
  order, machines take one craft's worth and coal-strength fuel, results into the inbox; `/aofi setting crateFeeding`.
  Bench `crate_feed_scenario.py` 9/9 (seen failing first). Industry 1.3.0. Ruling: the Wrench's link lines wait for
  the Wrench (Ch 1 art). `crate_lamp_scenario` now polls instead of sleeping (it was flaky).
- 13 Dec: **machines wear in** (§9.3 mechanic 3): `Made` count saved on machines, kept on the item (loot copy_nbt),
  carried by tier-upgrade crafting; steps at 500/5,000/25,000 (+5% each, settings `seasoning.*`); tooltip
  "Seasoned N: X made"; `/aofi machine <pos>`. Bench `seasoning_scenario.py` 11/11 (seen failing first); machine_tiers
  12, crate_feed 9, stamp 12, review_fixes 6. Industry 1.3.1. The look of each step (handles, brass, maker's mark) waits
  for art previews.

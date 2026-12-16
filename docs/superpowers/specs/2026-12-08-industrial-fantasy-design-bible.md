# AOF: Storage and Industry, Industrial Fantasy design bible (audit + 10 planning documents)

> **Status (16 Dec 2026):** In force only where `2026-12-13-storage-industry-redesign.md` (APPROVED 13 Dec) says nothing. Read that first.

**Revised by `2026-12-13-storage-industry-redesign.md` (13 Dec): read that first; this document stands wherever it says nothing.**

Date: 2026-12-08. Status: **for owner review. Nothing in sections 3–10 is built.**
Governing documents:
- `docs/industrial-fantasy-directive.md`: the owner's master directive, verbatim.
- The owner's 56-screenshot roadmap (Phases 0–11, Parts II–V).

Owner, 2026-12-08: "Completely start this idea over and erase any idea you had before. What I'm sending you is the new directive for this mod."
Earlier idea files are marked superseded. Working features of the mod are **kept**, as the directive requires ("Preserve existing project features and working machines").

Departments (Master Academy): Studio, Game design, Animation, VFX, Audio, UI/UX, Optimization, QA, Minecraft modpacks.

---

## 1. Project audit

| Item | Finding |
|---|---|
| Target | Minecraft 1.20.1, Forge 47.4.28, Java 17, Mojang mappings remapped to SRG. Matches the directive |
| Build | `tools/build_mod.sh`: javac → jar → ForgeAutoRenamingTool → LinkCheck. **No Gradle:** the sandbox has no network, so Gradle can't fetch dependencies. The directive says to keep the established setup, so we keep this one |
| Mod | `industry-mod/`, id `aof_industry`, version 1.1.3, 34 Java files (about 3,100 lines). Standalone: no hard dependency |
| Tests | Dedicated bench server (`/home/claude/testbench`) driven by RCON scripts in `tools/bench/`. Headless: it proves behaviour, never visuals |
| Animation today | A block-entity renderer (`client/MachineRenderers`) moves the press head and gear with eased curves. No shared animation system, no GeckoLib in this mod. **GeckoLib 4.8.5 is already in the pack**, and our Buddies mod uses it |
| VFX today | Vanilla particles only; no particle types of our own |
| Sound today | **None of our own:** no `sounds.json` and no audio files in the mod |
| UI | Vanilla-style screens: smelter, press, crate (with scrolling), side upgrade panel |
| Compat | JEI plugin (pressing category, info pages), Jade plugin, Adventure Book category |
| Pack neighbours | Create 6.0.8, Ars Nouveau 4.12.7, Iron's Spells 3.16.4, Sophisticated Storage 1.5.19, JEI 15.20, Jade 11.13, Quark, Supplementaries, Waystones, Tinkers' Construct, Apotheosis, Farmer's Delight. **Mekanism and AE2 are not in the pack** |
| APIs checked in the jars | Create: `KineticBlockEntity`, `BlockStressValues`, `ArmInteractionPointType`, `MovementBehaviour`, and the `ProcessingRecipe` recipe types. Ars Nouveau: `SourceUtil`, `EffectResolveEvent`. Iron's Spells: `SpellOnCastEvent` (school, mana) |
| Environment limits | **No network:** no Gradle, Blender or new libraries, and no Mekanism or AE2 jars to compile against. **No game client:** I can't launch Minecraft with graphics here, so the in-game look and recordings need the owner's PC. See section 11 |

## 2. Current feature inventory (kept)

| Feature | State | Where it goes in the new design |
|---|---|---|
| Emberstone ore → ember dust → Ember Charge (fuel, 15× coal) | Works, bench-tested | Stage I heat fuel |
| Moonsilver ore and ingot | Works | Precision metal; the base of Resonance work |
| Emberbrass (copper + gold + ember dust) | Works | **The mod's brass** (directive: brass) |
| Hearth Smelter, 4 tiers (1/3/5/7 lanes) | Works | Stage I–II multi-item smelter; gets the new animation and sound |
| Mechanical Press, 4 tiers (1/3/5/7 per stroke), dies | Works | **The Phase 2 visual prototype** (directive Phase 2 names the press) |
| Sorting Crate, 4 tiers, depot, gatherer, channels | Works | The storage backbone; its lid and inbox get animated |
| Upgrades (Speed, Efficiency, Output, Reach) on a side panel | Works | Kept; runes and Awakened parts are added on top (directive §3) |
| Tuning Fork (channel pairing) | Works | Becomes the **Binding Tool** (directive §7, Phase 6) |
| Stamp and ink (Buddies) | Works | Unchanged |

---

## 3. Design bible

**Fantasy:**
- A craftsman's workshop becomes an awakened workshop.
- Engineering discovers Resonance; magic is the next chapter of engineering, not a separate tree.

**Pillars** (every feature has to serve one):
1. **You can see it work.** Every machine shows its process with weight: anticipation, impact, recovery.
2. **Upgrade, never replace.** Old machines gain runes and awakened parts and learn new abilities.
3. **Calm until it matters.** Idle is quiet and still; effects grow only when something meaningful happens.

**Material language:**

| Stage | Materials | Palette notes |
|---|---|---|
| I, Craftsman's Workshop | oak and spruce, cobble and stone brick, copper, iron, leather, rope | warm wood, raw copper orange |
| II, Mechanical Industry | Emberbrass, **Steel** (new), dark iron, rivets | bright brass against gunmetal; riveted bands (already approved) |
| III, Discovery of Resonance | Moonsilver, **Resonance Crystal** (new) | pale silver; the crystal is a muted teal-violet, not neon |
| IV, Enchanted Engineering | **Runesteel** (new: steel, Moonsilver, Resonance), engraved runes | runes sit dark when idle and light amber-teal in sequence |
| V, Awakened Workshop | awakened components, floating tools | floating parts, restrained glow, sparks only on impact |

**Visual rules:**
- Blocky geometry, 16×16 texel density, hand-drawn pixel art following the approved style guide (`docs/art/style-guide.md`).
- No neon, terminals, screens or glass labs.
- Glow is earned: it shows only while a machine works or for a moment.

**Interface rules:**
- Screens look like workshop instruments and journal pages: parchment, brass bezels, vanilla slot shapes.
- One icon set throughout.
- Every error explains itself in a plain sentence.

**Writing:** natural and short, in the voice of a craftsman's notebook.

## 4. Complete item and block catalog

**Scope check against the directive's targets:**

| Category | Target | Planned |
|---|---|---|
| Industrial machines | 12–18 | 16 |
| Storage and logistics | 15–20 | 18 |
| Magical machines and devices | 12–16 | 14 |
| Tools and equipment | 15–20 | 17 |
| Utility and decoration | 25–40 | 30 families |
| Materials and components | 30–50 | 44 |

Phase numbers (P#) say when each entry arrives. ✓ = already exists.

### 4.1 Industrial machines (16)

| # | Machine | Power | Job | P |
|---|---|---|---|---|
| 1 | Artificer's Workbench | none | Crafting grid that keeps its contents, plus hammer-step assembly of parts | 3 |
| 2 | Hearth Smelter ✓ | heat | Multi-item smelting, 1/3/5/7 lanes | 2–3 |
| 3 | Mechanical Press ✓ | heat or rotation | Stamping plates, gears and wire with dies | **2** |
| 4 | Crusher | rotation | Ores and stone → crushed ore, gravel, sand. Its doubling is gated to the late tier (owner ruling, 2026-12-08) | 3 |
| 5 | Cutting Mill | rotation | Logs and stone → planks, rods, slabs, bulk stonecutting | 3 |
| 6 | Alloy Crucible | heat | Molten alloys cast into ingots: steel, Emberbrass, Runesteel (see question Q4) | 3 |
| 7 | Washing Trough | water + rotation | Crushed ore → nuggets plus byproducts. Step 2 of the ore chain | 3 |
| 8 | Assembler | rotation | Automates the workbench's multi-step part recipes | 3 |
| 9 | Kiln | heat | Bricks, glass, charcoal and ceramic parts in bulk | 3 |
| 10 | Mixing Vat | rotation | Mixes fluids and solids: dyes, mortar, quenching oil, alchemical reagents | 3 |
| 11 | Reclaimer | rotation | Breaks crafted parts back down to part of their materials | 3 |
| 12 | Hand Crank | player | The first rotation | 3 |
| 13 | Water Wheel | water | Steady rotation | 3 |
| 14 | Windmill Sails (multiblock) | wind | Rotation that grows with height and weather | 3 |
| 15 | Ember Engine | heat → rotation | Piston-and-flywheel engine burning fuel. Traditional machinery, no pressure gauges for show | 3 |
| 16 | Resonant Purifier | resonance | Ore chain step 3 (late-game multiplication) | 6 |

### 4.2 Storage and logistics (18)

| # | Device | Job | P |
|---|---|---|---|
| 1 | Sorting Crate, 4 tiers ✓ | Inbox, sorting, depot, gathering, channels | 2 (animated lid) |
| 2 | Bulk Bin | One item type, huge count, shown on its front | 4 |
| 3 | Component Cabinet | Labelled drawers for small parts | 4 |
| 4 | Portable Crate | Pick it up with its contents (iron-banded, slow to carry) | 4 |
| 5 | Grain Silo (multiblock) | Bulk storage for one category, with an outlet chute | 4 |
| 6 | Buffer Chest | Input-only and output-only faces | 4 |
| 7 | Overflow Grate | Destroys extra copies of marked items | 4 |
| 8 | Stock Keeper | Holds a minimum stock and asks the network to fill it | 4 |
| 9 | Conveyor Belt | Our own belts; work alongside Create's | 4 |
| 10 | Chute | Gravity transport for items | 4 |
| 11 | Sorting Chute | Chute with filters that send items to a side | 4 |
| 12 | Item Lift | Bucket elevator for items | 4 |
| 13 | Transfer Arm | Mechanical arm that moves items between blocks in range | 4 |
| 14 | Item Filter | Filter card (item, tag, mod) used by the routers above | 4 |
| 15 | Copper Pipe and valve | Fluids for the washer, vat and crucible | 3 |
| 16 | Copper Tank | Fluid storage with a sight-glass | 3 |
| 17 | Shaft, Gearbox and Clutch | Rotation transmission when Create isn't installed | 3 |
| 18 | Belt Pulley | Long-distance rotation, by rope or leather belt | 3 |

### 4.3 Magical machines and devices (14)

| # | Device | Job | P |
|---|---|---|---|
| 1 | Resonance Crystal cluster (worldgen) | Grows in cave pockets and hums | 6 |
| 2 | Arcane Collector | Gathers Resonance from crystals nearby | 6 |
| 3 | Resonance Reservoir | Stores Resonance | 6 |
| 4 | Runic Engraver | Engraves rune plates. **Runes fitted to existing machines unlock new functions** (directive §3) | 6 |
| 5 | Binding Pedestal | Where constructs and awakened parts are bound, with the Binding Tool | 6 |
| 6 | Arcane Anchor | Endpoint on a container or machine. Its links are drawn as connection lines | 6 |
| 7 | Floating Grasper | Floating hand that moves items between anchors | 6 |
| 8 | Wisp Lantern | Lights and signals: pauses or resumes linked machines on conditions | 6 |
| 9 | Runic Distributor | Shares Resonance to linked machines | 6 |
| 10 | Awakening Core | Installed in a machine: the **awakening sequence**, then floating parts and self-feeding | 6 |
| 11 | Arcane Atelier (multiblock) | Physical autocrafting: retrieve, arrange, combine, deliver | 9 |
| 12 | Blueprint Scribe | Table for structure and recipe blueprints | 7 |
| 13 | Construction Engine (multiblock) | Builds blueprints with floating manipulators | 7 |
| 14 | Quarry Core (multiblock) | The Arcane Quarry with floating pickaxes | 8 |

### 4.4 Tools and equipment (17)

| # | Item | Job | P |
|---|---|---|---|
| 1 | Artificer's Wrench | Rotate, configure and pick up our blocks | 3 |
| 2 | Artificer's Hammer | Workbench assembly steps; strikes plates by hand | 3 |
| 3 | Inspector's Monocle | Shows machine status, speed, Resonance and connections while worn | 4 |
| 4 | Binding Tool (the Tuning Fork, extended) ✓ | Pairs crates and binds anchors, graspers and machines. Shows connection lines | 6 |
| 5 | Artificer's Control Ledger | Orders, blueprints, quarry, priorities, anchors, construction | 9 |
| 6 | Surveyor's Rod | Picks two corners for the quarry or a blueprint | 7 |
| 7 | Blueprint (blank and written) | A saved structure or recipe | 7 |
| 8 | Prospector's Compass | Points to the nearest chosen ore | 4 |
| 9 | Dowsing Rod | Finds Resonance pockets by its swing | 6 |
| 10 | Magnet Gauntlet | Pulls in nearby drops (with a toggle) | 4 |
| 11 | Parts Pouch | Holds components and small parts only; complements Sophisticated Backpacks | 4 |
| 12 | Oil Can | Speeds a machine up briefly and quiets its squeak (lubrication) | 3 |
| 13 | Resonance Phial | Carries Resonance to top up a machine by hand | 6 |
| 14 | Steel tool set | Pickaxe, axe, shovel, hoe, sword between iron and diamond, repaired with steel | 3 |
| 15 | Runesteel tool upgrade | A smithing upgrade that adds a rune effect (vein, auto-smelt or reach) | 6 |
| 16 | Work Apron (chest slot) | Extra reach and faster crafting at workbenches | 4 |
| 17 | Stamp ✓ (Buddies) | Unchanged | — |

### 4.5 Utility and decoration families (30, each with a use; Supplementaries and Quark spirit, P10)

**Workshop furniture:**
- Tool Rack: hangs tools and shows them.
- Workbench Vise: holds a block for the Hammer.
- Material Display Shelf: a label plate that counts what's stored.
- Parts Bin wall shelf.

**Mechanical utilities:**
- Winch and Rope: lifts a block or mob.
- Pulley Lift Platform.
- Chain Hoist.
- Gear Clock: shows the time; a redstone pulse at set hours.
- Workshop Bell: rings to report a finished order.
- Fill Gauge: a needle shows how full a container is, plus a redstone signal.
- Crank Lever.
- Counterweight Door.

**Storage details:**
- Labelled Crate Plate.
- Chalk Marks: labels on any container.
- Item Frame Label.

**Building:**
- Dark Metal Frame, Iron Grate, Riveted Plate.
- Copper Panel (oxidises).
- Reinforced Planks (all wood types).
- Brass Catwalk and Railing.
- Steel Beam.
- Gearwork Wall.
- Brass Pipe (decorative, connects).
- Stair, slab and wall sets.

**Magical decor:**
- Crystal Lamp.
- Rune Display: shows a linked machine's state.
- Enchanted Lectern.
- Resonance Glass.
- Wisp Jar: ambient light.

### 4.6 Materials and components (44)

| Group | Items |
|---|---|
| Ores and raw (8) | Emberstone ore ✓ (stone and deepslate), raw Emberstone ✓, Moonsilver ore ✓, raw Moonsilver ✓, Resonance cluster with buds and a budding block, Resonance shard |
| Metals (12) | Ember dust ✓, Ember Charge ✓; Emberbrass ✓, Moonsilver ✓, Steel and Runesteel, each as ingot, nugget and block |
| Ore chain (5) | Crushed iron, copper, gold and Moonsilver; washing byproduct "slag" |
| Parts (14) | Plates (iron ✓, Emberbrass ✓, Moonsilver ✓, copper, steel); gears (Emberbrass ✓, iron, steel); spring ✓; wire (Moonsilver ✓, copper); shaft rod; bearing; clockwork mechanism |
| Frames (3) | Wooden, Brass and Steel machine casings |
| Arcane (6) | Blank rune plate, engraved rune plates (4 runes: Haste, Reach, Bind, Ward), Resonance Core, Attuned Component, Awakening Core, Moonsilver Filament |

---

## 5. Machine specifications (format, applied to every machine; the prototype is in full in §10)

Every machine gets a one-page spec in this format before it's built:

```
MACHINE / STAGE / PILLAR
PURPOSE        what problem it solves for the player
RECIPE         shapes and ingredients (vanilla mixed in)
INPUT/OUTPUT   slots, faces, fluids, rates
TIME/COST      ticks per operation, heat/rotation/Resonance cost
UPGRADES       panel upgrades, runes and what each unlocks
STATES         idle / activate / operate / pause / starved / shutdown / jammed
ANIMATION      moving parts, timing (anticipation / impact / recovery), easing
VFX / SOUND    per state; layers and pitch variation
UI             layout sketch, status icons, error sentences
COMPAT         recipes it shares or reads; JEI catalysts
BALANCE        compared with vanilla and the matching Create machine
DONE WHEN      the acceptance list (directive §17) with how each is proven
```

The specs for the Phase 3 machines are the first document of Phase 3. Writing all 16 now would just be repeated before the framework is proven.

## 6. Progression and recipe plan

| Stage | The player unlocks | Gate |
|---|---|---|
| I, Craftsman's Workshop | Workbench, Hammer, Wrench, wooden crate, smelter, press, Hand Crank, Kiln, Chute | Copper, iron, Emberstone fuel |
| II, Mechanical Industry | Water Wheel, windmill, Ember Engine, shafts, Crusher (1:1), Cutting Mill, Washing Trough, belts, lifts, arms, the Iron-bound and Emberbrass tiers, Bulk Bin, Silo | Emberbrass gears, then **Steel** from the Alloy Crucible |
| III, Discovery of Resonance | Dowsing Rod finds crystals; Arcane Collector; Reservoir; Moonsilver tier; Monocle | Finding a Resonance pocket (exploration) |
| IV, Enchanted Engineering | Runic Engraver; **runes on existing machines** (for example the Haste rune on a press doubles its strokes, the Bind rune lets a crate feed linked anchors); Anchors, Graspers, Wisp Lanterns, Distributor; Crusher late tier ×2; Resonant Purifier ×3 | Runesteel |
| V, Awakened Workshop | Awakening Core, Blueprint Scribe, Construction Engine, Arcane Quarry, Atelier, Ledger | Awakened components (Runesteel + Resonance Core + Moonsilver filament) |

**Ore chain:**
- Raw → Crusher.
  - Early: 1 crushed.
  - Late tier: 2 crushed.
- Crushed → Washing Trough: 9 nuggets plus a byproduct chance.
- Late: crushed → Resonant Purifier.
  - 3 ingot-equivalents.
  - Needs Resonance.
- Create's own crushing still gives its usual ~1.75×, so our early crusher never beats Create's.

**Recipe rules:**
- Vanilla ingredients mixed into every recipe (owner rule).
- Tags (`forge:ingots/steel` and others) used everywhere.
- Each tier needs the tier below it, Mekanism-style.

## 7. Compatibility architecture

```
industry-mod/src/com/aof/industry/
  core/        machine core, inventories, power, recipes, states   (no other mod's classes)
  anim/ vfx/ outline/ sound/                                         (shared client systems)
  compat/jei/  compat/jade/  compat/create/  compat/ars/  compat/irons/  compat/sophisticated/
               each loaded only after ModList.isLoaded(...); never referenced from core
```

**Universal recipes, in two directions:**

1. **Export: other mods' machines run our recipes.**
   - We ship data recipes in their formats: `create:crushing`, `create:milling`, `create:pressing`, `create:mixing`, and `mekanism:crushing` / `mekanism:enriching`.
   - Each is wrapped in a `forge:mod_loaded` condition.
   - This is data only, needs no compiling, and is safe when the mod is absent. That's how Mekanism support can exist even though Mekanism can't be compiled here.
2. **Import: our machines run other mods' recipes.**
   - Each machine reads recipe *types* through adapters.
   - Example: the Crusher reads `create:crushing`.
   - The adapter maps the recipe to our internal view: ingredients, chance outputs, time, and the heat or fluid it needs.
   - It **refuses any recipe whose requirements the machine can't meet**, and JEI is fed from the same adapter, so JEI never shows a recipe a machine can't run.
   - A Create adapter can be built (the jar is here). A Mekanism adapter waits until a Mekanism jar is available (Q1).

**The other integrations:**

| Mod | Integration |
|---|---|
| JEI | One category per operation (Crushing, Pressing, Alloying …). The catalysts are every machine able to run it, ours and other mods'. Recipe transfer into our workbench and the Atelier |
| Create | A Kinetic Coupling (rotation in and out); Mechanical Arm interaction points; belts feed our machines; our machines on contraptions where safe (later) |
| Sophisticated Storage | Standard item faces; its filters and locks respected. Graspers and the Ledger treat its chests as normal inventories (bench-tested) |
| Ars Nouveau | The Arcane Collector can draw Source as Resonance. Ignite heats the Crucible or Smelter |
| Iron's Spells | Fire-school casts heat machines. Mana charges Resonance Phials |
| AE2 (not in pack) | Standard item faces only, so pattern providers can push into our machines. Nothing else |

## 8. Animation and VFX production plan

**Animation system (`anim/`):**
- **GeckoLib 4.8.5**, already in the pack (directive: check existing systems before adding dependencies), for multi-part machines and floating tools.
- Model formats:
  - `.geo.json` for complex models, authored as data by script. Blockbench and Blender aren't available here (no network); the pipeline is already proven on the Buddies mod's Gate Knight.
  - Plain block models where a block entity renderer is enough.
- **One shared state machine:**
  - Every animated block entity exposes `AnimState { IDLE, ACTIVATE, OPERATE, PAUSE, STARVED, SHUTDOWN, JAMMED, AWAKENING }`.
  - The server sends only state changes and their start tick.
  - Clients play the motion with **eased curves interpolated every frame** (`partialTick`) and cross-fade between states (6–10 ticks).
- **Layers:**
  - base (machine motion);
  - additive (vibration, impact shake, idle sway);
  - overlay (runes lighting in sequence).
- Bones can be overridden procedurally: spring-damper settle, flywheel inertia (spin-up and coast-down), noise bob for floating parts.
- **Attachment points:** named bones carry the item being worked on (the plate on the press bed, the ore held by a grasper).
- **Floating tools are "visual actors", not entities:**
  - The server owns the tasks.
  - Clients fly the tool along a path that rises over blocks along the route (raycast arc, no clipping): lift → travel with ease-in-out → orient → strike → return.
  - Each tool gets a phase offset so several never move in lockstep.
  - Cheap at hundreds.
- **Detail levels** (client config `aof_industry-client.toml`):
  - animation detail Full / Reduced / Minimal;
  - beyond a set distance, machines show only their key motion.
- **Debug tools:**
  - `/aofi anim <pos> <state>` forces a state;
  - a client overlay shows the state, tick and easing;
  - a slow-motion toggle.

**VFX library (`vfx/`):**
- Our own particle types with hand-drawn 4–8 frame sprites:
  - spark;
  - dust puff, tinted by material;
  - rune glyph;
  - Resonance mote;
  - trail ribbon;
  - pulse ring.
- **Emitter presets are data** (JSON): size, colour ramp, lifetime, rate, velocity.
  - A machine plays a preset by name (`press_impact_iron`), so every machine shares one look.
- Effects play from the same state events as the animation, so they stay in sync in multiplayer.
- Client options: particle density 0–100%, reduced-effects mode, distance cutoff.
- **Idle machines emit nothing.**

**Outline and highlight renderer (`outline/`):**
- One renderer, hooked on `RenderLevelStageEvent` after translucent blocks.
- Primitives:
  - edge box with corner markers;
  - translucent volume;
  - ghost block (block model drawn at 35% alpha with a tint);
  - animated connection line with moving dots;
  - layer slice;
  - direction arrow;
  - dimension labels.
- States with fixed colours: valid (soft teal), invalid (amber-red), obstructed (grey), active (pale gold).
  - Every state also differs by line pattern, so colour isn't the only cue.
- A faint pass draws through walls; the full pass is depth-tested.
- **It never places blocks in the world.**
- Shown only while the Binding Tool, Rod or Ledger is held or open, then fades over 0.5 s. A toggle keeps it on.

**Sound (`sound/`):**
- A library of about 30 events with layered variants:
  - mechanical: start, gear loop, stroke, impact by material, cut, chain, steam puff;
  - magical: charge, rune click, connect, awakening swell, tool whoosh;
  - quarry: strike by block class;
  - construction: place.
- Pitch varies ±6–10%, there's a short cooldown so fast cycles don't stack, and volume falls off by position.
- **The sources are an open question (Q2)**, because we have no audio of our own yet.

## 9. Phase implementation schedule (the directive's phases; each ends at an approval gate)

| Phase | Delivers | Proof at the gate |
|---|---|---|
| **P0** Audit | This document | Owner's approval |
| **P1** Foundation | `core/` machine framework (moving the smelter, press and crate onto it with no change in behaviour); `anim/`, `vfx/`, `outline/` and `sound/` libraries; client config; debug commands | All existing bench scenarios unchanged (35+ checks). A test scene renders each primitive |
| **P2** Visual prototype | §10: the press, an animated crate lid, one floating tool, one anchor with connection lines, the activation particle sequence, a journal-style screen, a sound set | **Seen in game on the owner's PC.** Owner says yes |
| P3 | Mechanical foundation: power, the new machines, steel, the ore chain, transmission, tools | Bench throughput; in-game look per machine |
| P4 | Factory and storage ecosystem: logistics, storage, tools | A factory runs standalone |
| P5 | Recipe interoperability, and JEI showing every route | JEI accurate with and without Create |
| P6 | Resonance, runes, anchors, graspers, awakening | Awakening sequence in multiplayer |
| P7 | Blueprints: scribe, preview, construction | Build, pause, resume, nothing duplicated |
| P8 | Arcane Quarry | Never mines outside its region; respects claims; chunk safety |
| P9 | Ledger and Atelier | A queue of 64 crafts with reservations and recovery |
| P10 | Utility and decoration families | Each one useful |
| P11 | The integration test matrix, performance, release | Directive §17 for every feature |

## 10. First visual prototype specification (Phase 2)

**Subject: the Mechanical Press.** It already works, so all the effort goes into feel. Shown beside it on a test floor:
- the crate lid;
- one Floating Grasper flying between two Arcane Anchors;
- the anchor connection lines.

**Press parts (geo bones):**
- base and bed;
- two frame columns;
- top beam;
- crank wheel and connecting rod;
- ram;
- die;
- side flywheel;
- a fire-box door for the heat version;
- a plate on the bed (an attachment point that shows the real item).

**States and timing (20 ticks = 1 s):**

| State | Motion | VFX / sound |
|---|---|---|
| IDLE | Flywheel coasts to a stop over 30 t; the ram rests at the top with a 1 px sway | none |
| ACTIVATE | Fire-box door opens or the clutch engages; the flywheel spins up with an ease-in over 16 t | heavy *clunk*; ember flicker in the fire-box |
| OPERATE (one stroke, 24 t) | Rise and anticipation 7 t (ease-out) → strike 3 t (ease-in, cubic) → **impact hold 3 t** (1 px frame shake, flywheel stutters) → recovery 11 t (spring settle with a slight overshoot). The plate flattens on impact | **Impact:** dust puff tinted by the material, 3–6 sparks for metals, a layered *thud* plus metal ring (pitch ±8%). Gear whir during the loop |
| PAUSE (output full) | Finishes the stroke, parks the ram halfway, flywheel idles | one soft *tick* |
| STARVED (no fuel or input) | Ram up, flywheel slows; a small tag on the front flips to "empty" | none, which is the calm idle the directive asks for |
| SHUTDOWN | Coast down over 30 t | descending whir |
| JAMMED (die broken or missing) | Two short stutters, then stops; the die slot flashes amber in the screen | grinding *clack* |

**The other prototype pieces:**
- **Crate lid:** lifts 20° when items enter, with a spring settle, and closes 10 t later.
- **Floating Grasper:** idle bob ±1.5 px with a phase offset. Then: travel arc → turn to face the container → open hand → grab → item on the attachment point → fly → place.
- **Anchor:** a rune ring pulses each time something moves through the link. The connection line shows only while the Binding Tool is held.
- **Journal-style press screen:**
  - parchment panel with a brass bezel;
  - a gauge needle for heat;
  - a stroke counter dial;
  - vanilla-shaped slots;
  - an error line in plain words.

**Acceptance for Phase 2:** directive §17, every item, **seen in a real game client** (on the owner's PC) in:
- single player;
- a two-player LAN or World Host game;
- after a world reload;
- with reduced effects on.

The frame cost is measured with spark next to 50 working presses.

---

## 11. Decisions only the owner can make (blocking or shaping)

1. **Q1, Mekanism and AE2.** They aren't in the pack and can't be downloaded here.
   - Export recipes (data with a `mod_loaded` condition) work without them; those I can write now.
   - Real adapters that let *our* machines run Mekanism recipes need the Mekanism jar.
   - Options: add it to the pack, or supply the jar, or limit Mekanism support to data export.
2. **Q2, sound sources.** We have no audio. Options:
   - **(a)** I synthesise and layer sounds procedurally (fully original; quality is the risk);
   - **(b)** allow network access so I can pull CC0 libraries;
   - **(c)** you record or supply source sounds.
3. **Q3, seeing it in game.** The directive needs real in-game proof and a gallery, but I can't run the game client here.
   - Options: I drive your PC by computer use when it's linked (uses more of your usage), or you test and send screenshots.
   - You said earlier you didn't want in-game recording. The directive now asks for recordings, so I'm flagging the clash rather than picking one.
4. **Q4, alloying.** Earlier ruling: "a press combines ingredients" (alloys are made in the press). The directive lists an Alloy Crucible.
   - Proposal: the Crucible takes over alloys from Phase 3; the press keeps stamping.
   - Existing press alloy recipes stay until then, so saves aren't affected.
5. **Q5, metals.** Proposal:
   - keep Emberbrass as the mod's brass;
   - add Steel (Stage II) and Runesteel (Stage IV);
   - Moonsilver stays the precision and Resonance metal.

## 11a. Owner's answers (2026-12-08)

1. **Universal recipes, owner's words:** "any mod with the capability to make one of our items should have that ability in its respective categories and JEI should also show that." That goes well beyond Create and Mekanism; see §7a.
2. **Network access:** the owner asked how to turn it on. Steps were given in chat; it is owner-controlled, and a new chat picks up the change.
3. **Testing in game:** "just ask ahead of time in between phases or when something needs to be tested". It depends on whether the owner is at the PC and has usage left. **Rule: ask before every in-game test or recording.**
4. **Alloy Crucible:** approved, "as long as everything has a direct purpose and use."
5. **Metals:** approved. Emberbrass, Steel and Runesteel; Moonsilver stays. "I enjoy having custom ores and steels."

## 7a. Universal recipe coverage (replaces the Mekanism-only idea)

A scan of the pack's 342 jars found these **processing categories that can make or use metals, ores, dusts, plates and crystals**. Our items join each one where it makes sense:

| Mod | Categories found in the pack (recipe count) | Our items |
|---|---|---|
| Create | crushing 217, milling 240, pressing 39, mixing 1406, splashing 53, cutting 34, sequenced_assembly 353, deploying 112, filling 35, haunting 23, item_application 40 | ores → crushed; plates; alloys by heated mixing; washing; assembly of clockwork parts |
| Tinkers' Construct | melting 534, ore_melting 94, casting table 477 / basin 149, alloy 22, material 235 | molten Emberbrass, Steel, Moonsilver and Runesteel; casting ingots and plates. Possibly Moonsilver as a tool material (to judge on balance) |
| Mekanism (recipes shipped by other mods) | crushing 50, enriching 48 | its ore chain, data only, with a `mod_loaded` condition |
| Mystical Agriculture | infusion 219, reprocessor 142 | Emberstone and Moonsilver seeds and essence, if that fits the pack's balance |
| Productive Bees | centrifuge 427, bee_conversion 114 | Emberstone and Moonsilver bees (configurable bees) |
| Ars Nouveau | crush 26, imbuement, enchanting_apparatus 76 | crushing; Resonance crystal imbuement |
| Farmer's Delight | cutting 223 | the cutting board for our wooden parts |
| Alchemistry, Hexerei, Iron's Spells | combiner, mixing cauldron, alchemist cauldron | only where an item really fits |

**How it's built:**

- **Tags first.** Every item gets the standard tags: `forge:ores/…`, `forge:raw_materials/…`, `forge:ingots/…`, `forge:nuggets/…`, `forge:dusts/…`, `forge:plates/…`, `forge:gears/…`, `forge:storage_blocks/…`. Many mods' tag-driven recipes then pick our items up with no extra work.
- **Exported recipes.**
  - A generator (`tools/industry_data/interop.py`) writes each mod's recipe format for our items.
  - Each recipe carries a `forge:mod_loaded` condition, so nothing loads when that mod is missing.
  - They are real recipes in that mod's own category, so **JEI shows them there automatically**.
- **Imported recipes: our machines run other mods' recipes.**
  - A reload listener reads foreign recipe files (for example `create:crushing`, `mekanism:crushing`, `tconstruct:ore_melting`) as plain data, following their conditions. We don't need to compile against those mods.
  - An adapter accepts a recipe only if our machine can meet every requirement it has (heat, fluid, catalyst, time, byproducts).
  - JEI lists our machine as a catalyst only for the recipes it accepted.
- **Checks on the bench server:**
  - every exported recipe loads in the full pack;
  - none fails when its mod is missing;
  - no output doubles twice, for example crushing in one mod and then washing in another;
  - the balance rule holds: no route beats the owner-approved late-game ×2/×3 chain.

## 12. Handoff

```
DATE: 2026-12-08
DONE: audit + design bible; directive saved; old idea files marked superseded
  files: docs/industrial-fantasy-directive.md, this file, 2026-12-08-arcane-industry-{plan,roster}.md (header only)
VERIFIED: audit facts read from the repo, jars and bench server | NOT VERIFIED: nothing was built
OPEN QUESTIONS: Q1–Q5 above
NEXT STEP: on approval, Phase 1 (framework), then the Phase 2 press prototype
```

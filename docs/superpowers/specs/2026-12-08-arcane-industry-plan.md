# AOF: Storage and Industry, the Arcane Industry expansion (audit and plan)

> **Status (16 Dec 2026):** SUPERSEDED 8 Dec (banner below). On the list of replaced designs to delete, waiting for Colten's yes (board #202).

> **SUPERSEDED 2026-12-08.** Owner: "Completely start this idea over and erase any idea you had before." Replaced by `docs/industrial-fantasy-directive.md` and `2026-12-08-industrial-fantasy-design-bible.md`. Kept only as history.


Date: 2026-12-08. Status: **plan only. Owner (2026-12-08): "I just want a plan and ideas before anything moves forward." Nothing below is built.**
Source: the owner's "Arcane Industry — Lead Game Design & Development Directive" (pasted 2026-12-08).
Owner ruling (2026-12-08): "This is something that will clearly be a part of the AOF: Storage and Industry mod."
So this expands `aof_industry`; it is not a new mod.


## 0. Direction change (owner, 2026-12-08). This replaces section 7's constructs.

Owner's words:
- "the machines are 'sentient' with magic involved, like floating things moving itself around and working on its own with magic sources"
- "a huge combination and compliment to sophisticated storage, AE2, mekanism, and mostly create. A stand alone mod that uses the best parts of all of these."
- "The creatures should be 'workable' and 'useful' but apart of the buddies and bosses mod. Not a requirement."

The proposal (ideas only; nothing is approved to build):
- **Awakening.** Machines start out mechanical (Stages I–II). Installing an **Animus Core** awakens one: its parts float and move by themselves, it reaches nearby linked storage with spectral hands, pulls its own inputs and puts away its own outputs. The machine is its own logistics.
- **Anima, the one magic power.**
  - It flows as visible motes.
  - Sources: Resonance Crystals, Ember heat at a low rate, Ars Source jars, and Iron's mana cast into a Wellspring.
  - Without Anima, an awakened machine falls asleep and goes back to ordinary mechanical work.
- **Conductor's Baton.** It grows out of the Tuning Fork. The player directs the machines with it: point at a crate, then at a machine, and the machine learns that job. Commanding works through magic, never through menus of wires.
- **Personality through behaviour.** Machines idle, hum, doze when there's no work, perk up when you come near, and struggle visibly when they're starved or blocked. They never speak.
- **The Workshop Heart.** It replaces the Loom. A keystone defines one workshop, and awakened machines inside it share needs.
  - **Request an item and the workshop makes it.** Machines learn recipes when you show them once, then pass items to each other through the air.
  - AE2-style autocrafting, but physical and visible.
- **What we take from each mod:**
  - **Create:** visible motion, and rotation as power (accepted).
  - **Mekanism:** tiers, upgrades, and a staged ore chain with late-game multipliers (doubling is allowed).
  - **Sophisticated Storage:** awakened crates that keep themselves sorted and restacked, and pull stray items in from their neighbours.
  - **AE2:** search, requests and autocrafting, through the Workshop Heart.
  - All of these are complements: their blocks work beside ours.
  - AE2 and Mekanism aren't in the pack today. Either they get added, or they stay inspiration only.
- **Creatures move to Buddies & Bosses** (Grasper, Courier, Wisp; Leafy as foreman).
  - They're optional, useful helpers for the early and mid game, before awakening.
  - They find machines through tags and item faces, so the industry mod never requires them.

---

## 1. Audit: what exists today (industry 1.1.3, pack 1.22.6)

| Area | What's there | State |
|---|---|---|
| Resources | Emberstone ore (stone and deepslate, -48 to 16), Moonsilver ore (y 80+), raw forms, ember dust, Ember Charge (fuel, 15× coal), Emberbrass and Moonsilver ingots, iron/Emberbrass/Moonsilver plates, Emberbrass gear, Moonsilver spring and wire | Working, bench-tested (counts across 64 chunks, drops, no duplication) |
| Mechanical Press | Crushing, alloying and stamping, chosen by die; data-driven `aof_industry:pressing` recipes; 4 tiers (1/3/5/7 items per stroke); eased head animation | Working, bench-tested |
| Hearth Smelter | A furnace with lanes: 4 tiers (1/3/5/7 lanes); Mekanism-style tier crafting | Working, bench-tested |
| Upgrades | Upgrade Frame plus Speed, Efficiency, Output (auto-push) and Reach, in a side panel | Working; Parallel was removed (owner) |
| Sorting Crate | Wooden, Iron-bound, Emberbrass and Moonsilver tiers (54 to 135 slots). Inbox and an "unsure" row. Touching crates form a depot that spills into itself. Emberbrass crates pull in dropped items. Moonsilver crates share a channel, paired with the Tuning Fork | Working, bench-tested |
| Leafy (Buddies & Bosses) | Unloads backpacks, sorts into crates by type, remembers a crate, avoids stamped chests, hides from bosses | Working |
| Compat | JEI (pressing category, info pages), Jade, Adventure Book category (8 entries) | Working; visuals not seen in game yet |
| Code size | 34 Java files, about 3,100 lines; built with `tools/build_mod.sh` (no Gradle) | Compiles |

**Not seen in game yet:** the screens, lid gems, stamp marks, rivets, JEI tab and book pages. The bench server has no display.
**Known minors (deferred):**
- Speed does nothing on Wooden and Iron-bound crates.
- Moonsilver crates on the same channel over-count free space on a test insert.
- Upgrades are lost if a crate is destroyed without dropping.
- Leafy's remembered crate doesn't store its dimension.

### Architecture to keep
- `MachineBlock` / `MachineBlockEntity` with tiers, the upgrade panel, and fuel as the power source in a fire-box.
- Data-driven recipes, generated by `tools/industry_data/gen.py`.
- Standard Forge item faces (`IItemHandler`). Hoppers, Create funnels, Sophisticated and AE2 can all use our blocks without any compat code.
- Compat classes loaded only when their mod is present, as already done for JEI and Jade.
- SavedData stores, like `ChannelStore`, for anything shared across the world.
- Bench-server RCON scenarios in `tools/bench/` as the test suite.

### Needs redesign or a decision
- The directive asks for a crusher or pulverizer, but the owner ruled **no ore doubling**. I recommend keeping that ruling (see the questions in section 9).
- The directive asks for rotational power in Stage II, but the approved rule is **"Fuel is power"**. This needs the owner's ruling (see section 9).
- The directive lists an Alloy Crucible, but alloying already happens in the press. The owner said "a press combines ingredients", so the crucible is not added.

## 2. Research: what the other mods really offer (checked inside the pack's own jars)

| Mod (version in pack) | Verified API in the jar | What we use it for |
|---|---|---|
| Create **6.0.8** | `KineticBlockEntity`; `BlockStressValues.IMPACTS`; `ArmInteractionPointType`; `MovementBehaviour`; `DirectBeltInputBehaviour` | A Kinetic Coupling block (registered only when Create is installed) that turns shaft rotation into drive for the press. Mechanical Arms and belts work with our machines. Crates can later ride on contraptions |
| Ars Nouveau **4.12.7** | `SourceUtil.takeSource(pos, level, range, amount)`; `EffectResolveEvent`, `SpellResolveEvent`; `IWandable`; `ISourceTile` | Arcane machines draw Source from nearby jars. Ignite cast on a smelter heats it |
| Iron's Spells **3.16.4** | `SpellOnCastEvent` (player, spell id, `SchoolType`, mana cost), `SpellDamageEvent`, `ChangeManaEvent`, `SpellRegistry` | Casting a fire-school spell at a smelter heats it. Spending mana at the Runic Attuner charges Resonance |
| Sophisticated Storage **1.5.19** | Standard `IItemHandler` capability; its own handler applies its filters and locks | No compat code. A bench test makes sure Graspers and Leafy respect those filters and locks |
| AE2 | **Not in the pack** (Mekanism isn't either) | Our machines already expose standard item faces, so AE2 pattern providers will work for players who add it. No AE2 code is written until AE2 is in the pack |

What's still an **assumption** until a bench test proves it:
- Which Ars glyph raises `EffectResolveEvent` on a block.
- Whether Iron's spells hit blocks at all; otherwise we use a raycast when the spell is cast.
- Whether Create's Mechanical Arm picks up our machines' item faces without registering an interaction point.

## 3. Creative direction

**One sentence:** a fantasy industrial revolution. You start at a smith's bench, build ember-fired machines and brass gearwork, then bind small magical constructs that carry, sort and run the workshop for you.

**Pillars** (every feature must serve one):
1. **You can see it work.** Presses stamp, hands carry, orbs fly, threads glow between the things that are linked. Nothing is invisible automation.
2. **Craft before magic.** Machinery stays useful to the end. Magic adds new abilities: reach, coordination, living helpers. It is never a "×2 speed" button.
3. **Workshops, not networks.** Storage and logistics are physical and local: crates, depots, Leafy, Graspers, Couriers. No terminals or digital storage; AE2 stays the choice for players who want that.

**Look:** keep the existing approved style: dark iron, bright brass, rivets, wood, ember orange.

## 4. Materials and progression

One job per material (the owner's rule: "many materials, each with its own job").

| Material | Where | Job | Stage | Status |
|---|---|---|---|---|
| Emberstone → ember dust → Ember Charge | Deep, deepslate | Heat (fuel) | I | Exists |
| Emberbrass (copper + gold + ember dust) | Pressed alloy | Frames and gears: everything mechanical | II | Exists |
| Moonsilver | Mountains, y 80+ | Precision parts (springs, wire). It also **carries magic**: every arcane item uses it | II–IV | Exists |
| **Resonance Crystal** | Rare clusters that grow in deep caves near amethyst; a cave holding one hums softly | Holds and relays an arcane signal: anchors, relays, attunement | IV | New |
| **Verdant Crystal** | Grows in lush caves, like amethyst | Binds living things: construct cores and Leafy upgrades | IV | Planned already (foundation, project 3) |
| **Duskiron** | Nether basalt deltas | Heavy casings for the top tier and for the Loom | III | Planned already (foundation, project 2) |
| Essences | Rare mob drops | Small amounts in masterwork parts | V | Planned already |

**Stages, and what each adds:**
- **I, Workshop:** wooden crate, base press and smelter (fuel-fired), dies, Leafy.
- **II, Mechanical:** Iron-bound and Emberbrass tiers, the upgrade panel, auto-output, depots. Rotation as a second kind of power, if the owner approves (section 9).
- **III, Precision:** the **Artificer's Bench**, Duskiron, Moonsilver tier, channels, workshop search, reserve stock.
- **IV, Arcane:** Resonance Crystal, Runic Anchors, **Graspers**, the **Runic Attuner**, Couriers, Ars and Iron's hooks.
- **V, Masterwork:** the **Arcane Loom**.

**Discovery:**
- Resonance clusters hum, so you can find them by sound.
- Lightweight **Abandoned Workshop** ruins (one small structure) hold Artificer's Bench blueprints and a spare Grasper core. That way the arcane tier is found, not just shown in a recipe book.
- No large worldgen overhaul.

## 5. Stations and machines, judged one by one

| Directive idea | Verdict | Why |
|---|---|---|
| Mechanical Workbench | **Cut** | The vanilla crafting table already does this job |
| Machine Press | **Keep (exists)** | |
| Alloy Crucible | **Merged into the press** | Owner: "a press combines ingredients" |
| Mechanical Cutter | **Cut** | The press dies already make gears, wire and plates; Create's saw covers the rest |
| Pulverizer | **Keep, late game (Stage III, Duskiron, rotation only)** | Owner allowed late-game doubling, 2026-12-08 |
| **Assembly Table → Artificer's Bench** | **Keep, new (Stage III)** | **Hands-on, step-by-step assembly**: place a core, then strike it with a hammer or set a part in a socket, step by step, and you see the item build on the bench. This is how precision and arcane parts are made |
| Material Infuser + Runic Attuner + Essence Condenser | **Merged into one: the Runic Attuner (Stage IV)** | Gives a Moonsilver part an attunement (Binding, Reach, Warmth, Swiftness). The magic comes from a Resonance Crystal, Ars Source or Iron's mana: one machine, several ways to feed it |
| Reclaimer | **Later (Stage III, low priority)** | Gives back 50% of a crafted part's materials. Useful, but not part of the identity |
| Arcane Loom | **Keep (Stage V, the signature)** | See section 7 |

## 6. Storage and logistics

Add new behaviours, not bigger boxes; the crates already cover capacity.

- **Workshop search, the Finder's Lens (Stage III).**
  - Hold the lens and name an item; every crate in the depot holding it glows through walls for a few seconds, along with how many there are.
  - It's AE2-style search with no terminal.
- **Reserve stock, as a crate upgrade (Stage III).** A crate keeps at least N of the items you mark, and Leafy or a Grasper tops it up from the depot.
- **Leafy feeds machines.** This is already planned (foundation, project 3): fuel and ore go from the crate into the smelter and press.
- **Graspers (Stage IV):** short-range item moving, magical.
- **Couriers (Stage IV):** long-range item moving, magical.
- **Cut:** pipes, cables and terminals. Create's belts, hoppers and AE2 already cover them.

## 7. The signature system: Arcane Engineering

The components are cut down to the few that each have a clear job.

| Component | Job |
|---|---|
| **Runic Anchor** | A rune plate placed on any container or machine face. It marks "a place my constructs work with". Each anchor shows its colour and its links as faint threads |
| **Tuning Fork (exists, extended)** | The binding tool. It already pairs crates by channel; now it also links anchors to constructs. One tool to learn, not three |
| **Resonance Relay** | Extends range between anchors, for couriers and the Loom |
| **Grasper (construct)** | A floating brass-and-moonsilver hand bound between two anchors, about 8 blocks apart at most. It picks up from one, carries the stack visibly and puts it in the other. Upgrades change its stack size and speed. If the target is full it waits, holding the stack, and shows a small "full" sign. **It is not a real mob:** the block entity on its anchor does the work, and clients draw the hand moving along the path. Hundreds of them stay cheap |
| **Courier Orb (construct)** | Takes a limited payload (1 to 4 stacks by tier) between a Dispatch Shrine and any anchor in range, flying through the air. Travel time is real |
| **Wisp Lantern** | Conditions: send a signal when a crate is full, empty or holds X; pause or resume what's linked. The Loom's building block |

**Cut:** Sprite (Leafy already is the workshop sprite), Spellbound Cog (a speed bump, which pillar 2 forbids), Wayward Orb, Glyph Plate and Conjured Grasper (repeats of the above).

**The Arcane Loom (Stage V).**
- A Duskiron-and-Moonsilver frame with a heart block in the middle.
- You link anchors, graspers, couriers and wisps to it with the fork.
- Its screen shows **threads**: plain-language rules built from pick-lists, for example:
  - "Keep **Press A** fed with **iron ingots** from **Depot B**."
  - "Move its output to **Crate C**."
  - "Stop while **C** is full."
- In the world, each active thread glows between the linked blocks.
- It coordinates machines and does no processing itself. You never write a script.

**Leafy stays Leafy.** He keeps his limits, gets his Verdant upgrades (carry size, reach), and adds new reactions, for example watching a Grasper work. He does not become a robot.

## 8. Integrations

| Mod | Plan | Milestone |
|---|---|---|
| Create | Kinetic Coupling: shaft rotation drives the press, and the stress cost is registered through `BlockStressValues`. Mechanical Arm and belt tests | M2 (the slice) |
| Sophisticated Storage | Bench test: Graspers and Leafy respect its filters and locks. No code expected | M2 |
| Ars Nouveau | The Attuner and Loom can burn Source via `SourceUtil`. Ignite heats a smelter | M4 |
| Iron's Spells | Fire-school casts heat a smelter. Mana charges the Attuner | M4 |
| AE2 | Nothing to write while it isn't in the pack; our standard item faces already work with it | Recorded only |

Every compat class sits in `compat/<mod>/` and is touched only after a `ModList.isLoaded` check. The bench runs once with the mod and once without.

## 9. Owner's answers (2026-12-08)

- **Power:** the press runs on **fuel or rotation** (our own wheel or crank, or Create's shafts). The smelter stays fuel-only.
- **Ore doubling:** **allowed in the late game.** This replaces the earlier no-doubling ruling for Stage III and later.
  - Plan: a **Pulverizer**, built on a Duskiron frame and driven by rotation only.
  - It turns 1 raw ore into 2 dusts, which smelt into 2 ingots.
  - Early game stays at 1:1, so mining still matters.
  - It doesn't stack with other doubling mods' outputs: dusts only smelt, so they can't be fed back in.
- **Name:** keep "AOF: Storage and Industry"; "Arcane Engineering" is its magic tier.
- **Plan approval:** not yet. Ideas only for now.

## 9a. The original questions

1. **Power.**
   - Approved rule: "fuel is power".
   - Directive: rotation in Stage II.
   - My recommendation: the press runs on **fuel or rotation**, whichever is connected. Rotation costs no fuel but needs a build: our own Water Wheel or Hand Crank, or Create's shafts through the Kinetic Coupling. The smelter stays fuel-only, because heat is its whole point.
   - Old worlds keep working.
2. **No ore doubling.** I recommend it stays, so the pulverizer stays cut.
3. **Name.** The mod is still "AOF: Storage and Industry", and the arcane tier is called "Arcane Engineering" inside it. The other option is renaming the mod to "AOF: Arcane Industry". The mod id `aof_industry` stays either way, so worlds are safe.

## 10. Milestones (each tested on the bench and shown to the owner before the next)

| # | Milestone | Ends with |
|---|---|---|
| M0 | This audit and plan | Owner's approval and the answers to section 9 |
| M1 | **Look:** pixel art for the Resonance Crystal (cluster and item), Artificer's Bench, Runic Anchor, Grasper, Kinetic Coupling, plus a GIF of the Grasper's motion | Owner approves the previews |
| M2 | **Vertical slice, "the first bound hand":** Resonance worldgen; the Artificer's Bench with 4 assembly recipes; Runic Anchor; Grasper (tier I); fork binding; Kinetic Coupling for Create; Sophisticated test; JEI and book pages | The full loop works on the bench: find a crystal, assemble a Grasper, bind it between a crate and the press, and it feeds the press and empties it. Also: Create drives a press. The world reloads cleanly. 100 Graspers measured for tick cost |
| M3 | **Precision depth:** Duskiron, the Finder's Lens, the Reserve stock upgrade, Leafy feeding machines, our own water wheel and crank (if approved), the Abandoned Workshop ruin | Bench scenarios for each |
| M4 | **Arcane depth:** Runic Attuner and attunements, Courier Orb and Dispatch Shrine, Wisp Lantern, Resonance Relay, the Ars and Iron's hooks | Bench runs with and without Ars and Iron's |
| M5 | **The Arcane Loom** | A three-machine line runs untouched for an in-game day; pause and resume work |
| M6 | **Polish:** sound for every machine, balance pass, finished book category, performance with 200 constructs, the deferred minors fixed | Release with the owner's in-game check |

## 11. Technical risks

| Risk | Plan |
|---|---|
| We have no Mojang-mapped copies of Create, Ars Nouveau or Flywheel to compile against | Remap their jars with the same rename tool used for JEI. Iron's already has a mapped copy. This is the first task of M2, so a failure shows up early |
| Create's kinetic classes would be loaded even without Create | The Coupling block is registered from a class that only loads when Create is present |
| Constructs cost too much with hundreds of them | No real AI or entities: work happens on the anchor at set intervals, and motion is client-side interpolation. A tick-cost budget is measured on the bench |
| Visuals can't be checked on the bench, and the PC bridge is offline right now | Previews are rendered offline for approval; the owner checks in game; nothing is claimed as seen until a screenshot shows it |
| Worldgen conflicts with the pack's many worldgen mods | Only small features and one small structure, each with its own biome tag; ore counts compared before and after |
| Existing worlds | No ids are renamed; any new block-entity data gets default values; old-save loads are tested on the bench |
| Scope (this is months of work) | One milestone at a time, each released on its own. Ideas that are cut go in the cut list below |

## Cut list (not now; kept so nothing is lost)
- Mechanical Cutter.
- Sprite; Spellbound Cog.
- Custom Iron's spells: Binding Hand, Arcane Pulse and the rest. They come only if the M4 hooks feel thin.
- AE2 crafting-endpoint code.
- Ritual-unlocked manufacturing (Ars).
- Crates riding on contraptions.
- Reclaimer, if M3 runs long.

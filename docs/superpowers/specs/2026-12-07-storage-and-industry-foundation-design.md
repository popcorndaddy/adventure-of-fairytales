# AOF: Storage and Industry, foundation (v2)

> **Status (16 Dec 2026):** APPROVED 7 Dec. IMPLEMENTED and RELEASED (Industry materials and machines). Revised by `2026-12-13-storage-industry-redesign.md`, which wins where the two differ.

Date: 2026-12-07. Status: approved 2026-12-07 (no ore doubling). Revised after the user's review: a press combines ingredients;
the smelter starts as a normal furnace with a Mekanism-style upgrade panel; Emberstone becomes a fuel ingredient,
not a fuel or the base of everything; many materials, each with its own job.

## Why

The user wants the pack to have its own storage and industry backbone: a standalone mod with its own ores, materials,
machines and upgrade system. It should do what players know from popular tech mods (Mekanism's factories,
AE2-style upgrade slots), with its own twist, in a medieval setting with no electricity. Over time it should be full
of things to gather, make and build. This first piece starts small and safe.

## The whole mod (direction; later projects get their own designs)

| Material | Source | Job |
|---|---|---|
| Emberstone | Deep, rare, mostly deepslate | Crushed into ember dust, then pressed into **Ember Charges**, the premium fuel |
| Moonsilver | High mountains, exposed stone (y 80+) | Fine parts: springs, wire; **Speed** upgrades |
| Verdant crystal | Grows in lush caves, like amethyst | Living storage: **capacity** upgrades, Leafy items (project 3) |
| Duskiron | The Nether, in basalt | Heavy frames and casings for top tiers (project 2) |
| Essences | Rare mob drops | Small amounts in the best upgrades (project 2) |
| Structure parts | Dungeon and ruin loot only | The highest tiers (project 2) |

| Project | Contents |
|---|---|
| **1. Foundation (this design)** | Emberstone, Moonsilver, the Mechanical Press, Ember Charges, the Hearth Smelter, the upgrade panel and four upgrades, the Sorting Crate moved in |
| 2. Deeper | Duskiron, essences, structure parts, higher upgrade tiers, more machines |
| 3. Storage | Verdant crystal; the crate starts at 27 slots and grows with capacity upgrades; speed upgrades for intake and how much Leafy carries |

## Rules every machine follows

- **Fuel is power.**
  - Every machine has a fire-box that burns any furnace fuel.
  - **Ember Charges** burn 15× longer than coal.
  - A machine shows its fuel as a heat gauge.
- **Upgrades go in a side panel.**
  - Every machine's screen has an Upgrades tab on its side that opens a column of upgrade slots.
  - Upgrades go in and come out freely, like Mekanism or AE2.
  - Each machine accepts the upgrade kinds that make sense for it, up to a set number of each.
- **Automation:** hoppers and pipes use the same faces as a vanilla furnace: input on top, fuel on the sides, output
  on the bottom.
- **Standalone:** no dependency on any other mod.
  - Leafy (Buddies & Bosses) finds the crate through the block tag `#aof_buddies:leafy_inbox` and standard item faces.
  - JEI support, if present, comes from a plugin class that only JEI loads.

## Goals (foundation)

1. **Emberstone ore**
   - Stone and deepslate variants, about as rare as gold, at heights −48 to 16, weighted toward deepslate.
   - It glows faintly and drops raw Emberstone.
   - **Not a fuel by itself.**
2. **Moonsilver ore**
   - Uncommon, in stone at y 80 and above (mountains and hills).
   - Drops raw Moonsilver, which smelts into Moonsilver ingots.
3. **Mechanical Press**: one machine, three kinds of work, chosen by what you put in.

   | Kind of work | What goes in | What comes out |
   |---|---|---|
   | Crushing (crushing die) | raw Emberstone | 1 ember dust |
   | Alloying (no die, up to 3 inputs) | ember dust + coal or charcoal | 2 Ember Charges |
   | Alloying (no die, up to 3 inputs) | 2 copper + 1 gold + 1 ember dust | 2 Emberbrass ingots (the heat-proof alloy for fire-boxes and the Parallel upgrade) |
   | Stamping (plate, gear or wire die) | an ingot | plates, gears, springs (Moonsilver) and wire |

   - **No ore doubling** (user decision): crushing only processes Emberstone, one raw to one dust. Iron, copper, gold
     and Moonsilver are smelted as usual and can't be crushed for extra.
   - The dies are craftable, durable items that sit in their own slot.
   - Recipes are data (`aof_industry:pressing` JSON), so more can be added later without code.
4. **Hearth Smelter:** it starts exactly like a furnace, one input and one output, at vanilla speed.

   | Upgrade | Effect | Made from |
   |---|---|---|
   | **Speed** | Each makes it 1.5× faster but burns fuel 1.3× faster (up to 4) | Moonsilver springs and wire, on an Upgrade Frame |
   | **Parallel** | Each adds a lane: one more input and output pair, smelting side by side (up to 4, so 5 lanes) | Emberbrass gears, on a frame |
   | **Efficiency** | Each makes fuel last 1.25× longer (up to 4) | Ember dust, Emberbrass plate, on a frame |
   | **Auto-output** | Pushes results into a container next to it (1) | Iron plate, a hopper, on a frame |

   The **Upgrade Frame**, the shared base, is made from iron plates and a Moonsilver plate.
5. **The press uses the same upgrade panel:** Speed, Efficiency and Auto-output (Parallel doesn't apply).
6. **The Sorting Crate moves in** from Buddies & Bosses, unchanged in behaviour.
   - Any crate already placed is carried over with its contents by a remap kept in Buddies.
   - Its top and side faces are the inbox; its bottom face is the unsure row.

7. **Motion and light (user, 2026-12-07):** every machine moves and lights up like Create's.
   - Press: the head travels on a smooth eased curve, interpolated every frame (not stepped per tick): a quick stamp,
     a short hold with a puff of dust on impact, a slower rise. The gear turns smoothly; the item on the bed shows and
     flattens.
   - Smelter: lights its surroundings while burning, fire ports flicker, chimney smoke, the gear spins; dark and still
     without fuel.
   - Ores: Emberstone glows and flickers (done in Phase 2); Moonsilver twinkles.

## Non-goals (foundation)

Verdant crystal, Duskiron, essences, structure parts, upgrade tiers beyond I, crate capacity upgrades, and Leafy
loading machines. They are all listed above for later projects; the machines' faces are ready for Leafy now.

## Anti-goals

- Depending on another mod, or being a reskin of one.
- One material doing everything.
- Art that looks generated. Everything is hand-composed pixel art in the crate's iron, brass and leaf style,
  approved before it ships.
- Breaking existing worlds.
- Machines that cost the server noticeably when idle: they sleep when there's no fuel or no work.

## Constraints

- Forge 1.20.1 (47.4.28). Built with `tools/build_mod.sh`. The project lives in `industry-mod/`, mod id
  `aof_industry`, name "AOF: Storage and Industry".
- Every behaviour is proven on the bench server before release.
- Pushed to `main` and `unpack-pack` with a README note and a pack version bump.

## Approaches considered

| | Approach | Trade-off |
|---|---|---|
| **A (picked)** | A new mod project in the repo with its own id and jar; mods connect through tags and standard faces | Truly standalone; other mods' pipes work too |
| B | A Gradle project like the Gatekeeper's | Can't build in the sandbox (needs downloads) |
| C | A new namespace inside Buddies & Bosses | Not standalone; the user ruled it out |

Power: **fire-box fuel** (picked) over a hand crank (slow to automate) or water and wind (placement rules everything).

## Phases (each bench-tested and shown before the next)

1. **Look:** pixel art for both ores and their raw forms, dusts, ingots, Ember Charge, dies, plates, gears, springs,
   wire, the frame and four upgrades, and both machines and their screens with the upgrade panel. The user approves
   it.
2. **Materials:** ores and worldgen, plus press recipes. Bench: ore counts across 64 chunks, drops, no duplication possible,
   alloy and stamping outputs, Ember Charge burn time.
3. **Machines and upgrades:** the panel, the four upgrades, both machines. Bench: throughput with 0 to 4 Speed and
   Parallel, fuel use with Efficiency, Auto-output into a chest, hopper faces.
4. **The crate moves:** the remap, plus Leafy through the tag. Bench: rerun the crate scenarios.
5. **Release:** with an in-game check by the user (the screens and panel, ores in a real world).

## Left to the builder

- Exact ore glow and particles.
- Die durability.
- Screen layout within the crate-style look.
- Recipe shapes for the frame, upgrades and dies.

## Next: crate tiers (user, 2026-12-07; to be designed in full before building)

- Released first: the foundation ships as pack 1.21.0 while crate tiers are designed.
- Tiers upgraded in place with a kit, contents kept, each kit only fits the tier below (no skipping): Wooden 45+9,
  Iron-bound 72+9, Emberbrass 99+9, Moonsilver 126+9 (proposal), with 1-4 upgrade slots in the same side panel.
- Crate upgrades: Reach (how far Leafy works from it), Collector (pulls nearby dropped items in), and the machines'
  own **Speed** upgrade (user: one item, not a separate one) for intake and backpack drain.
- Touching crates work as one: a full inbox spills into its neighbour; Leafy takes from any of them.
- Leafy: base chest range 32 (10 up/down); crates found from 48 plus Reach, for big rooms with the crate by the door.
- Recipes everywhere mix in vanilla ingredients (user), not only mod parts.

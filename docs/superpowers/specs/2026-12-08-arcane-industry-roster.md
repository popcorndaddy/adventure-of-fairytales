# AOF: Storage and Industry: the full content roster (ideas, not approved to build)

> **Status (16 Dec 2026):** SUPERSEDED 8 Dec (banner below). On the list of replaced designs to delete, waiting for Colten's yes (board #202).

> **SUPERSEDED 2026-12-08.** Owner: "Completely start this idea over and erase any idea you had before." Replaced by `docs/industrial-fantasy-directive.md` and `2026-12-08-industrial-fantasy-design-bible.md`. Kept only as history.


Date: 2026-12-08. Status: **ideas only.** Owner: "I just want a plan and ideas before anything moves forward."

Owner's direction, verbatim:
- "AE2 and Mekanism: treated only as inspiration."
- "a single core idea would be cool if done correctly make it feel 'grand'"
- "I want new stuff, a whole bunch of new items for the mod, not just a couple of things ... not 're designing' and 'upgrading' pre existing equipment."
- "It shouldn't be a 'small' mod by any means ... different machines doing different things ... for different areas in a players gameplay and life."
- "Think like a player and game development team."

Companion to `2026-12-08-arcane-industry-plan.md`. Where the two differ, this file wins on content; the plan wins on process.

## How we read the brief as a team

A player's life in Minecraft has areas: mining, smelting, crafting, storing, moving things, farming, ranching, defending, building, travelling, gearing up. Big mods feel big because they touch most of those areas, and each machine owns one job in one of them. So this roster is organised by **area of a player's life**. Every entry is new; nothing is an upgrade of an existing block.

**Checked against the pack so we don't repeat it.** The pack already has Waystones (teleporting), Tinkers' Construct (molten metal and casting), Apotheosis (enchanting), Farmer's Delight (cooking), an elevator mod, Quark and Supplementaries. None of our items do those jobs.

**Three powers, each with its own personality:**
- **Heat** (fire-boxes, Ember): melts, fires and hardens.
- **Motion** (our wheels and springs, or Create's shafts): grinds, presses and drills.
- **Anima** (magic): wakes machines, moves things through the air, wards and grows.

A machine uses whichever power fits its job, so every power stays useful until the end.

---

## THE GRAND CORE: the Heartforge

One structure the player builds in the middle of their base. While it beats, **everything inside its domain is awakened.**

- **What it is.**
  - A multiblock: a Duskiron foundation ring, four Resonance spires, and a floating **Animus Heart** in the centre.
  - The Heart beats slowly when idle and quickly under load.
  - It glows the colour of whatever it's working on.
  - Anima motes stream from it to every busy machine.
- **The domain.** Machines inside it:
  - float their moving parts;
  - pull their own inputs from storage in the domain and put away their own outputs;
  - pass items to each other through the air, so you can see the factory work.
- **It grows.** The Heart earns **Renown** from work done in its domain, like experience. Each rank makes it physically bigger (more spires, a larger heart, a crown of orbiting rings) and unlocks a new ability for the whole workshop:

| Rank | Domain | Unlocks |
|---|---|---|
| I, Kindled | 16 blocks | Machines feed and empty themselves |
| II, Ember-hearted | 24 | **Recipe memory:** show a machine a recipe once and it repeats it. The Awakened Crafter works |
| III, Moonbound | 32 | **Requests:** order an item from the Workshop Ledger and the workshop gathers or makes it. Ward Stones work |
| IV, Resonant | 48 | **Outposts:** Heart Sigils at a farm or mine join that place to the domain |
| V, Sovereign | 64 | **Masterwork recipes** at the Artificer's Bench; the Heart can be named, and its name shows on the boss-style bar when you're home |

- **The Heart has moods.**
  - **Starved:** dim and slow; machines doze.
  - **Content:** steady beat.
  - **Overworked:** too many tasks; sparks fly and the Heart asks for more spires.
  - The player reads the factory's health at a glance, without opening a screen.
- **One Heartforge per player or team in the first version.** That keeps it special and keeps server cost predictable.

---

## 1. POWER

| Item | Power | What it does |
|---|---|---|
| **Hand Crank** | Motion | Stage I: click to turn it, enough to run one press slowly |
| **Treadwheel** | Motion | A big wheel that a lead animal (pig, cow, horse) walks in forever. Cheap, charming, early |
| **Millrace Wheel** | Motion | Water wheel; its speed depends on how fast the water flows |
| **Windvane Sail** | Motion | Stronger the higher it is built; weather changes its output |
| **Driveshaft / Gearbox / Clutch** | Motion | Carries rotation. The Clutch cuts it off with redstone. A minimal set, for when Create isn't installed |
| **Mainspring** | Motion (storage) | A clockwork battery: wind it up with rotation and it unwinds later. You can watch the coil tighten |
| **Kinetic Coupling** | Motion | Create's shafts drive our machines (only registered when Create is present) |
| **Hearth Flue** | Heat | Chimney pieces that carry one fire-box's heat to the machines next to it. One big fire for a whole row |
| **Bellows** | Heat + Motion | Pumped by rotation: the attached fire-box burns hotter and faster |
| **Resonance Cluster** | Anima | Grows slowly from a Resonance budding block; harvested for crystal |
| **Anima Well** | Anima | Draws Anima from crystals planted around it |
| **Moonwell** | Anima | A pool that gathers Anima at night; a full moon gives triple, a new moon nothing. Works on the moon's calendar |
| **Ember Kiln** | Heat → Anima | Converts heat to Anima at a poor rate. The early bridge into magic |
| **Soulwick Lantern** | Anima | Gains Anima when mobs die near it, so mob farms also power the workshop |
| **Wellspring** | Anima | Takes Ars Source or Iron's mana cast into it (only when those mods are present) |
| **Anima Conduit** | Anima | A floating ribbon of motes that carries Anima over gaps. Visible, and pretty |
| **Reliquary** | Anima (storage) | Stores Anima, like a battery |

## 2. MINING AND ORE

Late-game multiplication was approved; Mekanism is the model, as inspiration only.

| Item | Power | What it does |
|---|---|---|
| **Prospector's Pendulum** | none | Set it to an ore; it swings toward the nearest one and quickens as you get close |
| **Ore Pulverizer** | Motion | 1 raw ore → 2 dust (×2) |
| **Washing Sluice** | Water + Motion | Dust → clean dust, plus a byproduct chance (iron sometimes gives gold flecks). Step 2: ×3 |
| **Resonant Crystalliser** | Anima | Clean dust → ore crystals → ×4. The endgame chain |
| **Delving Engine** | Motion + Anima | An awakened quarry. Floating picks dig a marked area layer by layer, keep only what your filter allows, light the hole as they go, and send the finds home through the domain |
| **Survey Stakes** | none | Mark an area for the Delving Engine or the Excavator |
| **Geode Saw** | Motion | Cuts budding blocks (amethyst, Resonance) out whole, so geodes can be moved home |

## 3. METALLURGY AND MATERIALS (no molten metal; Tinkers owns that)

| Item | Power | What it does |
|---|---|---|
| **Firing Kiln** | Heat | Fires clay, glass and ceramic parts. Makes **Resonance Glass** and porcelain insulators |
| **Quenching Trough** | Water / oil | Hot Duskiron parts dipped here become **Tempered** parts, needed for the top tiers. Timing matters: the parts glow from red to orange, and you pull them out at the right moment, or let a machine do it |
| **Rolling Mill** | Motion | Plates → sheets and foil; rods → wire coils. Its own recipe type |
| **Wire Spinner** | Motion | Wire → braided cable and Moonsilver filament |
| **Lapidary Wheel** | Motion | Cuts crystals into lenses and facets (Resonance lens, Verdant facet) |
| **Reclaimer** | Motion | Breaks crafted parts back down to about 50% of their materials |

**New intermediate parts** (the long-chain feel big mods have):
- brass bearing, clockwork movement, tempered Duskiron beam, Resonance lens, Verdant facet;
- rune plate, porcelain insulator, Moonsilver filament, Anima vial;
- Animus seed and Animus Heart (the Heartforge's core);
- **Starwrought**: Moonsilver infused at a full moon, the final metal.

## 4. CRAFTING AND MANUFACTURE

| Item | What it does |
|---|---|
| **Artificer's Bench** | Hands-on, step-by-step assembly: strike, fit, bind, and watch the part come together. Makes all precision and arcane parts |
| **Artificer's Hammer** | The bench's tool. It also rotates and wrenches our blocks and picks them up |
| **Awakened Crafter** | A 3×3 autocrafter whose ingredients float into its grid. Learns from Recipe Scrolls |
| **Recipe Scroll** | Shows a crafter or machine a recipe once and remembers it |
| **Runic Attuner** | Gives a part an attunement (Binding, Reach, Warmth, Swiftness, Ward); attuned parts unlock the next machines |
| **Pattern Lectern** | Holds many Recipe Scrolls and lends them to any crafter in the domain |

## 5. STORAGE AND ORGANISATION (works beside Sophisticated Storage, never replacing it)

| Item | What it does |
|---|---|
| **Bulk Bin** | Holds one item type in huge numbers and shows the count on its face. For cobblestone, dirt and wheat |
| **Archive Cabinet** | Drawers that each lock to an item and show it. Small-parts storage |
| **Workshop Ledger** | A book that lists every item in the domain with counts. Search it, then **request**: the items fly to you or to a Receiving Pedestal. This is AE2's terminal as a real in-world book |
| **Receiving Pedestal** | Where requested items land |
| **Finder's Lens** | Shows through walls which containers hold an item |
| **Overflow Grate** | Destroys extra copies of marked items so they don't jam the farms |
| **Compacting Crate** | Packs nine items into their block automatically (nuggets, ingots, crops) |
| **Quartermaster's Satchel** | A bag that restocks your hotbar from the domain while you're home (torches, food, blocks) |

## 6. FARMING, RANCHING AND THE LAND

| Item | Power | What it does |
|---|---|---|
| **Awakened Harvester** | Anima | Floating sickles harvest ripe crops in an area, replant them and send the harvest home |
| **Verdant Lamp** | Anima | A grow-light that speeds up crops and saplings under it, even underground |
| **Shepherd's Bell** | Anima | Ranches the animals in its pen: shears, milks, breeds up to a cap you set, and collects drops |
| **Orchard Lattice** | none | Trellis blocks that let you grow saplings as a tidy hedge, which the Harvester can pick |
| **Rain Chime** | Anima | Brings rain over your farm for a while; it costs a lot of Anima |
| **Compost Mill** | Motion | Farm waste → bone meal and rich soil |

## 7. DEFENCE AND SAFETY

| Item | What it does |
|---|---|
| **Ward Stone** | Stops hostile mobs spawning in the domain; it costs Anima while it's active |
| **Sentinel Ballista** | An awakened turret that fires bolts at hostiles in range; refilled from the domain |
| **Armourer's Rack** | Gear hung on it slowly repairs using materials and Anima |
| **Alarm Gong** | Rings when a hostile or a stranger enters; also gives a redstone signal |
| **Bastion Lantern** | Gives allies in range a small buff during raids and boss fights |

## 8. BUILDING AND THE WORLD

| Item | What it does |
|---|---|
| **Excavator** | Clears or fills the area between Survey Stakes using blocks from the domain. Helps builders terraform |
| **Lift Platform** | An Anima-floated platform between the floors of your factory (a different job from the pack's elevator block) |
| **Wisp Lamps** | Lights that drift slowly around a room; decorative and functional |
| **Decoration set** | Brass catwalks and railings, riveted plates, Duskiron beams, Resonance Glass panes, gearwork walls, cosmetic pipes, workshop signs. Builders love a full set |

## 9. TOOLS AND PERSONAL GEAR

| Item | What it does |
|---|---|
| **Conductor's Baton** | Commands machines: point at a source, then a machine, and it learns the job. Assigns machines to the Heart |
| **Moonsilver Goggles** | Show item flows, Anima levels and machine moods as overlays |
| **Anima Phial** | Carries Anima to top up a far machine by hand |
| **Engineer's Gauntlet** | Pulls items toward you; longer reach for placing and using blocks |
| **Clockwork Pick** | Wind it up with a Mainspring; it digs much faster until it runs down |
| **Workshop Ledger (pocket)** | A smaller Ledger for requests when the Heart is Moonbound or higher |

## 10. CONTROL (no computers, no wires to code)

| Item | What it does |
|---|---|
| **Signal Sigils** | Conditions such as "crate has X", "Anima below Y", "Heart overworked". They give a redstone signal or put linked machines to sleep |
| **Workshop Bell** | Ring it and every machine finishes its current job and puts everything away. "End of shift" |
| **Heart Sigil** | Makes an outpost: a remote mine or farm joins the domain (Heart rank IV) |

---

## Rough count

- About **20 machines**.
- About **25 blocks** (power, storage, control).
- About **15 tools and gear**.
- **30+ new parts and materials.**
- A full **decoration set**.
- One **multiblock centrepiece** that grows.

That's the size of a real "big mod", not an add-on.

## A player's first hours to their last

1. Crank a press by hand; a pig walks a treadwheel; one fire runs a row of machines through flues.
2. Water wheels and windvanes; the ore chain reaches ×2; Bulk Bins and the Compacting Crate tidy the base.
3. Duskiron, tempering, the Artificer's Bench; ore chain ×3; the first Anima from an Ember Kiln and a Moonwell.
4. **The Heartforge is built.** The base wakes up: harvesters harvest, crafters craft, items fly home.
5. The Heart grows: you request items from the Ledger, link outposts, run the ×4 crystal chain, and make Starwrought masterworks. You walk in and the Heart's bar shows the name you gave it.

## Buddies & Bosses (optional, never required)
- Graspers, Couriers and Wisps as creatures; Leafy as the foreman.
- They help before the Heartforge, then stay around as charming helpers.
- They find machines through tags and item faces.

## Open questions for the owner (later)

1. One Heartforge per player or team, or several?
2. Should the Heart's moods ever have consequences beyond slowing down? For example, an overworked Heart that sparks and sets things alight. That's fun, but it can be frustrating.
3. Release order. The team pick would be:
   1. Power and ore chain.
   2. Storage and Ledger.
   3. Heartforge.
   4. Farm and defence.
   5. Building and gear.
   6. Masterwork.

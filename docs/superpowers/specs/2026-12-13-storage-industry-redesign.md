# AOF: Storage and Industry, redesign (revises the 8 Dec design)

> **Status (16 Dec 2026):** APPROVED 13 Dec. IN PROGRESS (board #190): built up to Industry 1.4.0; the Wrench, Workbench, Artificer's Journal, learning from your hands and Brimstone are still to come.

Date: 13 Dec 2026. Status: **approved by the owner, 13 Dec 2026 (his answers are in §8).**

This revises `2026-12-08-industrial-fantasy-design-bible.md` (called "the 8 Dec design" below). Where this document
says nothing, the 8 Dec design still stands. The governing prompt is `docs/industrial-fantasy-directive.md`, followed
as written, with the one addition the owner made on 13 Dec.

## 0. What the owner asked for

- **His instruction (13 Dec):** "move on to the full re-design and full re-build/ proper mod build with the storage
  and industry mod, the same rule applies to take that prompt exactly as it came with the one exception im telling you
  know that this needs to be fun and interactive and worked towards, but also a simplified and non confusing system.
  this stuff can get a little confusing but it shouldnt by any standard be overwhelming."
- **His answers (13 Dec):**
  - Start point: revise the 8 Dec design.
  - Size: the full size the prompt asks for, but paced, so the player only meets a few new things at a time.
  - "Proper mod build": release-ready on its own.
  - Storage: "keep leafy as he is, the crate is full game though, the staff stays untouched." Read here as: Leafy's
    sorting and the Traveler's Staff are not changed by this redesign, and the Sorting Crate is part of the whole
    game's progression, so it is redesigned with the rest. *If that reading is wrong, say so and §4 changes.*
- **His earlier answers that still stand (8 Dec):** machines run on fuel or rotation (the smelter on fuel only); the
  metals are Emberbrass, Steel, Runesteel and Moonsilver; the Alloy Crucible is in, as long as everything has a direct
  use; any mod able to make one of our items gets that recipe in its own category, shown in JEI; ore doubling only in
  the late game.

## 1. The ten documents the prompt asks for (§18), and where each is

| # | Document | Where |
|---|---|---|
| 1 | Project audit | 8 Dec §1, still accurate. Since then: Industry 1.1.4 (crate waiting lamp) is installed; the source holds an unreleased animation core and press, smelter and lid motion (1.2.0), unit-tested but never shown in game |
| 2 | Current feature inventory | 8 Dec §2, unchanged |
| 3 | Design bible | 8 Dec §3, plus a fourth pillar (§2 below) |
| 4 | Item and block catalog | §3 below: the same catalog, now arranged as a journey of 15 chapters |
| 5 | Machine specifications | 8 Dec §5 format; each machine's spec is written at the start of its chapter's build |
| 6 | Progression and recipe plan | §3 below (the chapters) and 8 Dec §6 (ore chain, recipe rules) |
| 7 | Compatibility architecture | 8 Dec §7 and §7a, plus "release-ready on its own" (§6 below) |
| 8 | Animation and VFX plan | 8 Dec §8, unchanged |
| 9 | Phase schedule | §7 below (replaces 8 Dec §9) |
| 10 | First visual prototype | §7 below: the whole of Stage I as one polished, playable slice, with the press as its centrepiece |

## 2. The new pillar: "Never overwhelming"

The 8 Dec pillars stay (you can see it work; upgrade, never replace; calm until it matters). The fourth:

**4. One step at a time.** The mod is big, but the player only ever faces a few new things, with one clear goal.

How that works, concretely:

1. **Chapters.** The five stages are split into 15 short chapters. Each chapter has **one goal** and brings
   **at most five new things**. Decoration never counts towards that (see 5).
2. **The Artificer's Journal** (a book in the Book of Creatures style, with the 3D hologram for every multiblock)
   shows the current chapter: its goal in one sentence, the new things, and how to build them. Finishing the goal
   opens the next chapter with a small chime. Earlier chapters stay readable.
3. **Worked towards, not locked.** Nothing is hidden behind invisible locks. Each chapter's key material simply
   needs the machine from the chapter before (a plate needs the press, steel needs the crucible, Resonance needs a
   crystal you found). So progress is earned by building, and a player who skips ahead just finds they're missing a
   part, with the journal telling them which.
4. **One new idea per stage.** Stage I: heat (fire). Stage II: rotation. Stage III: Resonance. Stage IV: runes on
   machines you already have. Stage V: awakened machines that work by themselves. A player never learns two new power
   types at once.
5. **Decoration is free.** The 30 utility and decoration families (8 Dec §4.5) unlock with their material and live
   on the journal's "Workshop" pages, never inside a chapter, so they add choice without adding load.
6. **JEI shows everything** (owner, 13 Dec), from the start, with nothing hidden. Anything that isn't
   self-explanatory gets a JEI information page: where each ore and crystal is found (height, biome, how common), what
   a block does that its recipe can't show, and how a multiblock is built.
7. **Every screen does one job.** Plain words, vanilla-style slots, and every problem explained in one sentence
   ("Needs fuel", "Output is full", "Missing a Steel Gear").
8. **One upgrade does the same thing everywhere.**
9. **Fold a job into something the player already has** (owner, 13 Dec, on the Wrench merge: "that kind of logic
   needs to be used moving forward"). Before adding a block or item, check whether an existing tool or block can do
   the job instead. A Speed upgrade speeds up any machine (existing ruling).

## 3. The journey (the full catalog, paced)

Each chapter lists its goal, the new things it brings, and its **hands-on moment**: the part that makes it fun to do
rather than just craft. Item details are in 8 Dec §4; nothing from there is lost (cuts and merges are in §5).

### Stage I: Craftsman's Workshop (heat)

| Ch | Goal | New things | Hands-on moment |
|---|---|---|---|
| 1. A proper bench | Make your first iron plate | Artificer's Workbench, Artificer's Hammer, Artificer's Wrench, Parts Pouch, the journal | Hammer a hot plate on the bench: every strike shows on the metal, and a strike on the beat counts double. Nothing fails, it's just better with rhythm |
| 2. Fire and fuel | Smelt a batch with Ember Charge | Emberstone ore, Ember Charge, Hearth Smelter, Kiln, Wooden Sorting Crate | Feed the first charge: the fire-box catches with a whoomp and the gauge climbs |
| 3. The first machine | Stamp your first gear | Mechanical Press and dies, Hand Crank, Oil Can, Chute, Component Cabinet (drawers for dies and small parts) | Crank the press by hand and feel each stroke land. A squeaky machine runs faster once oiled |

### Stage II: Mechanical Industry (rotation)

| Ch | Goal | New things | Hands-on moment |
|---|---|---|---|
| 4. Water and wind | Run the press with no hands | Water Wheel, Windmill Sails, shaft, gearbox and clutch, Belt Pulley | Raise the windmill: higher sails turn faster, and storms spin them hardest |
| 5. Brass and steel | Pour your first steel ingot | Alloy Crucible, Steel (with tools), Ember Engine, Iron-bound crate tier, Bulk Bin | Pour the crucible and watch the metal run into the mould |
| 6. Ore into more | Run one ore through the line | Crusher (1:1), Washing Trough, Copper Pipe and valve, Copper Tank | Watch one ore become a pile of nuggets on its way down the line |
| 7. Things move themselves | A line that feeds itself | Conveyor Belt, Item Lift, Transfer Arm, Item Filter, Emberbrass crate tier | Ring the Workshop Bell from the line when an order is done |
| 8. A busy workshop | Automate a part recipe | Assembler, Cutting Mill, Mixing Vat, Reclaimer, Stock Keeper (keeps a set amount in stock) | Set the Assembler to copy what you did on the bench by hand |

### Stage III: Discovery of Resonance

| Ch | Goal | New things | Hands-on moment |
|---|---|---|---|
| 9. Something hums | Find a Resonance pocket | Dowsing Rod, Resonance crystals (in caves), Inspector's Monocle, Prospector's Compass, Portable Crate (carry a haul home with its contents) | The rod swings harder the closer you get; the cave hums when you find it |
| 10. Holding the hum | Store Resonance | Arcane Collector, Resonance Reservoir, Resonance Phial, Moonsilver crate tier, Magnet Gauntlet | The reservoir's crystal brightens as it fills |

### Stage IV: Enchanted Engineering (runes on old machines)

| Ch | Goal | New things | Hands-on moment |
|---|---|---|---|
| 11. Runes on old friends | Give a Stage I machine a new ability | Runesteel, Runic Engraver, rune plates (Haste, Reach, Bind, Ward), Runesteel tool upgrade | Engrave a rune and fit it to your old press: its runes light in sequence and it learns something new |
| 12. Hands without hands | Move items with no belts | Arcane Anchor, Floating Grasper, Binding Tool (the Tuning Fork, grown up), Runic Distributor, Wisp Lantern | Watch a floating hand carry items between anchors |

### Stage V: Awakened Workshop

| Ch | Goal | New things | Hands-on moment |
|---|---|---|---|
| 13. Awakening | Awaken a machine | Binding Pedestal, Awakening Core, Resonant Purifier (late ×3), late Crusher (×2), Awakened crate tier | The awakening ceremony: parts lift, runes circle, the machine wakes |
| 14. The Arcane Quarry | Mine a region you chose | Quarry Core and anchors, Surveyor's Rod, Grain Silo (bulk storage for what the quarry brings), Overflow Grate (throws away the extra cobblestone) | Floating pickaxes fly out, strike, and bring the ore home |
| 15. Blueprints and the Atelier | Build from a blueprint; craft an order by itself | Blueprint Scribe, Blueprints, Construction Engine, Arcane Atelier, Artificer's Logbook | Watch a saved building rise block by block, and the Atelier craft an order with no one at the bench |

**Count against the prompt's targets:** 16 machines (12–18), 16 storage and logistics devices (15–20), 14 magic
devices (12–16), 15 tools (15–20), 30 utility and decoration families (25–40), 44 materials and parts (30–50). All in
range, and no filler: each has a job.

## 4. The Sorting Crate, across the whole game

The crate becomes the one block that grows with the player from the first hour to the last:

| Tier | Arrives | What it adds |
|---|---|---|
| Wooden | Ch 2 | Inbox and sorting (today's crate) |
| Iron-bound | Ch 5 | More room; the depot |
| Emberbrass | Ch 7 | Feeds and is fed by belts, lifts and arms |
| Moonsilver | Ch 10 | Channels, linking crates at a distance |
| **Awakened** (new) | Ch 13 | Pulls from linked anchors by itself; its lid opens for floating hands |

- Leafy works with every tier exactly as he does today; nothing in his sorting changes. The staff is untouched.
- Existing crates in old worlds keep their tier, contents and channels.
- The waiting lamp you approved stays on every tier.

## 5. What got simpler (approved 13 Dec)

Only two merges, so the size stays where you chose:
- **Buffer Chest → the Wrench.** Instead of a special chest with input and output faces, the Wrench sets any face of
  any of our blocks to "in", "out" or "both". One tool you already have, no extra block to learn.
- **Sorting Chute → Chute plus a filter.** One chute; put an Item Filter in it and it sorts. One block instead of two.

Cut: the Work Apron (extra reach at workbenches is redundant). The owner agreed.

## 6. Release-ready on its own

The mod must be ready for its own CurseForge page and work outside our pack:
- **No required mods.** It runs with Forge alone. JEI, Jade, Create, Ars Nouveau, Iron's Spells and Sophisticated
  Storage support are all optional, each loaded only when that mod is installed. Leafy's support stays in Buddies, so
  Industry never needs Buddies.
- **Old worlds keep working.** Every existing block and item id stays (crates, smelter, press, upgrades, metals).
- **Settings files:** client (effects density, animation detail, reduced-effects mode, connection lines) and server
  (balance numbers). Sensible defaults for low-end PCs.
- **Complete text:** every name, tooltip, journal page and message in plain English (`docs/writing-standard.md`),
  nothing missing from the language file.
- **Page-ready:** logo, description, credits, licence and changelog; screenshots and a short video from your PC
  (asked for first) once each stage is done.
- **Dev tools stay hidden:** debug commands only for operators and off by default.
- **Proven on a dedicated server:** every chapter has bench scenarios (behaviour) on top of the in-game check (looks).

## 7. Build order (replaces 8 Dec §9)

Each phase ends with a check: the bench for behaviour, and **your PC for looks, asked for first**.

| Phase | Builds | Proof |
|---|---|---|
| A. Foundation | The shared machine core (smelter, press and crate moved onto it with no change in behaviour), the animation core already written (eased motion, flywheel, springs, hinged lid), effects, outlines, sounds, settings, the journal's chapter system | Every existing bench scenario unchanged; the animation core's unit tests |
| **B. Stage I, the polished slice** (the prompt's "one exceptionally polished playable machine prototype") | Chapters 1–3 in full: workbench and hammer rhythm, smelter, kiln, wooden crate, the press with hand crank and oil can, chute, the journal's first chapters. The press is the centrepiece, finished to the 8 Dec §10 standard | Played on your PC from a new world to a stamped gear. You approve before Stage II |
| C. Stage II | Chapters 4–8 | Bench throughput; your PC |
| D. Recipes everywhere | Our recipes in every mod able to make them, and theirs in ours, all shown correctly in JEI (8 Dec §7a) | JEI checked with and without each mod |
| E. Stage III | Chapters 9–10 | Bench; your PC |
| F. Stage IV | Chapters 11–12 | Bench; your PC (multiplayer for anchors) |
| G. Stage V | Chapters 13–15 | Quarry never leaves its region; blueprints never duplicate items; your PC |
| H. Workshop pages | The 30 decoration and utility families | Each one has a use |
| I. Release | Page, settings, text audit, performance pass, release build | The prompt's §17 list for every feature |

## 8. Owner's answers (13 Dec)

1. **Ledgers:** the Industry one is the **Artificer's Logbook**. Leafy keeps the Storage Ledger.
2. **JEI:** shows everything, with information pages for ores and anything not self-explanatory (now §2.6).
3. **Sounds:** the owner will allow free sound libraries (CC0) in his network settings, for all our mods. Every sound
   used goes in a credits file with its source and licence. Until access is on, sounds wait; nothing is synthesised
   as a stopgap.
4. **Merges:** approved. The Wrench idea is now a standing rule (§2.9). The Apron is cut.
5. **Mekanism:** strictly inspiration. No Mekanism support of any kind, data or code (this replaces the Mekanism
   parts of 8 Dec §7 and §11 Q1).

## 8a. The questions as asked

1. **Two "ledgers".** The prompt names an "Artificer's Logbook" (Stage V, for orders, blueprints and the
   quarry), and Leafy already has the "Storage Ledger". Keep both names, or rename the Industry one (for example
   "Artificer's Logbook") so players don't mix them up?
2. **JEI before you get there.** Should JEI show every item from the start (the journal does the pacing), or hide each
   chapter's items until you reach it?
3. **Sounds.** We have no sounds of our own yet (8 Dec question 2 was never settled). Options: I make them from
   scratch by synthesis, or you turn on network access so I can use free (CC0) sound libraries, or you supply
   recordings.
4. **The two merges and the one "maybe later"** in §5: yes or no?
5. **Mekanism** isn't in the pack, so its support can only be data (recipes that appear when Mekanism is installed),
   not code. Is that enough, or do you want Mekanism added to the pack?

## 9. Making it a mod players want (owner, 13 Dec, 17:18): workshopped for balance, **approved by the owner 13 Dec, 17:49**

**His words** (the bar he set for Mystical Bees, "slightly more in depth" here because this is a full mod): "it needs
to be something players seriously consider adding to their modpack for its features and content, make something a
player would enjoy with strong progression and cool mechanics that combine the two mods seamlessly, with a bunch of
new content as well."

For this mod, "the two" are its own halves: **storage and industry should feel like one system**, not a storage mod
and a machine mod sharing a jar.

### 9.1 The one-sentence pitch
"A hands-on workshop that grows with you: your crates are the heart of the factory, and your machines learn from your
hands, wear in with use, and end up waking to work for you."

### 9.2 Success looks like
- A player who already runs Create, Mekanism or Sophisticated Storage would still add it, for things those don't do
  (9.3), not as a copy of them.
- Every chapter has one moment players remember (already in §3) **and one thing they're proud to show a friend**.
- A brand-new player is never lost (§2 stands), and someone 50 hours in still has something to work towards.

### 9.3 Five signature mechanics (workshopped 13 Dec: what makes a player reach for it, and what keeps it fair)

The owner liked the ideas and asked for them to feel like something a player would use, and that a pack developer
wouldn't think too broken or overpowered. So each one has four parts: the rule (one sentence), why a player uses it,
the limits that keep it fair, and how the player sees it working. **Every number below is a server setting**
(`aof_industry-server.toml`), and each mechanic can be switched off, so pack makers can tune them to their pack.

**1. Crates feed the factory**
- *Rule:* a machine touching a Sorting Crate takes its ingredients and fuel from the crate and puts its results back.
- *Why a player uses it:* it's the easiest automation there is. Put a press next to the crate you already have, and
  it works through the pile on its own. No pipes to learn on day one, and Leafy keeps sorting the crate as before.
- *Limits:*
  - A crate can only feed so many machines, set by its tier: Wooden 1, Iron-bound 2, Emberbrass 4, Moonsilver 6,
    Awakened 8. It's a reason to upgrade the crate, and it stops one crate from running a whole factory.
  - "Touching" means a face directly against the crate. Reach further only with belts, lifts and arms, which cost
    their own materials and space.
  - A machine takes one craft's worth at a time and only when it can start, so it never empties a crate into itself.
  - Results go into the crate's inbox, and Leafy sorts them, so it can't fill your chests faster than he works.
- *How you see it:* hold the Wrench and a thin link line joins each crate to the machines it feeds (the outline
  renderer). A crate that's feeding its limit shows it in the line's colour, and in one plain sentence on hover.

**2. Machines learn from your hands**
- *Rule:* the Assembler can repeat any recipe you've made yourself at an Artificer's Workbench.
- *Why a player uses it:* no recipe screens or pattern slots. You make a gear assembly once, and from then on the
  Assembler can make it for you. It feels like teaching an apprentice.
- *Limits:*
  - Only Workbench recipes (our parts and components), not every crafting recipe in the pack. It's a parts maker,
    not a replacement for other mods' autocrafters.
  - An Assembler remembers 3 recipes at a time (5 once Runesteel-upgraded); you choose which from your list.
  - It's slower than doing it by hand, but it never gets tired.
  - Recipes belong to the player who made them by hand, and are shared with their team on a server.
- *How you see it:* the Workbench gives a small chime and a line in the Logbook ("The Assembler can make this now")
  the first time you craft something there.

**3. Machines wear in**
- *Rule:* a machine gets a little faster the more it works, and shows it.
- *Why a player uses it:* it rewards keeping your first machines instead of replacing them, and it's something to
  show off. Your first press, still stamping at the end of the game, is the best press you own.
- *Limits:*
  - Three steps, at 500, 5,000 and 25,000 items made, each +5% speed: +15% at most, smaller than one Speed upgrade
    (+30%).
  - It never breaks, never needs repairs, never wears down. It only ever adds.
  - The count stays with the machine when you break and move it (it's in the item), so nothing is lost.
- *How you see it:* each step changes the machine's look: worn handles, then polished brass, then a maker's mark
  with its builder's name. Jade, or looking at it with the Inspector's Monocle, shows "Seasoned 2: 6,412 made".

**4. Work orders**
- *Rule:* write an order in the Artificer's Logbook ("64 steel gears") and your workshop fills it from your crates,
  ringing the Workshop Bell when it's done.
- *Why a player uses it:* it's the payoff of the whole mod. Instead of feeding each machine, you ask for what you
  want and watch the workshop work it out.
- *Limits:*
  - It never makes anything from nothing: it only uses machines you've built, recipes they know (and Assembler
    recipes you've taught), and materials already in your crates.
  - 3 orders at once (5 with an Awakened Core). An order that's missing something waits, and says exactly what in one
    line ("Needs 12 more iron ingots").
  - Arrives in the last chapter (Ch 15), so it crowns the journey instead of skipping it.
- *How you see it:* machines working on an order glow faintly with its colour, and the Logbook shows each order's
  progress as a filling bar with the item's picture.

**5. Resonance is found, not made**
- *Rule:* Resonance comes from humming crystal pockets in the world that slowly regrow.
- *Why a player uses it:* it gives a reason to explore and a reason to choose where to build. Finding a big pocket
  near your base feels like striking gold.
- *Limits:*
  - Each pocket holds a set amount (small 500, large 2,000) and regrows about 1 every 10 seconds while its chunk is
    loaded. Tapping faster than it regrows drains it, and a drained pocket goes dark until it refills.
  - Pockets are rare (a few per region of chunks), and the Dowsing Rod is how you find them.
  - No machine makes Resonance from coal or power. You can carry it in Phials (100 each) or tap a pocket in place.
- *How you see it:* a pocket's crystals glow brighter the fuller it is, and hum quieter as it drains.

### 9.3a Balance at a glance

| Mechanic | Gain | Cap | Cost to the player |
|---|---|---|---|
| Crates feed machines | No pipes needed early | 1/2/4/6/8 machines per crate by tier | Crate upgrades; belts to reach further |
| Assembler learns | No recipe screens | Workbench recipes only; 3 (5) at once; slower than by hand | Making it once by hand |
| Wear-in | Up to +15% speed | 3 steps; less than one Speed upgrade | Time (500 / 5,000 / 25,000 items) |
| Work orders | Workshop fills requests | Only known recipes and stocked materials; 3 (5) orders | The whole journey (Ch 15) |
| Resonance | Late-game magic | Pocket size, slow regrowth, rarity | Exploration and building where pockets are |

### 9.4 New content this adds
- **Artificer's Plaques** (decoration, collectable): finishing each chapter gives a small plaque for that chapter to
  hang in your workshop, 15 in all, with a framed set for finishing a stage. Something to show for the journey.
- **Maker's Marks:** seasoned machines show the name of the player who built them (shared servers: you can see who
  built what).
- **Workshop Bell** moves from decoration into Ch 7, as the order-done signal.
- **Crate-fed machines** need no new block; the **Assembler's "learned" recipes** need no new item (the Wrench rule).
- Total: 15 plaques plus 3 stage frames, all decoration. The catalogue counts in §3 stay in range.

### 9.5 Anti-goals (a failure even if it works)
- A grind: a progress bar with nothing to see or do.
- Anything that punishes: no breakdowns, repairs or fuel decay. Seasoning only ever adds.
- Recipe screens full of slots and numbers: you show the Assembler, you write an order in a sentence.
- A copy of Create, Mekanism or AE2's mechanics with our textures on top.

### 9.6 What changes in the build order
- **Phase B (Stage I slice)** gains crate-fed machines (the press and smelter use a touching crate), the bench
  remembering what you made by hand (shown in a later chapter), and seasoning on the press and smelter. These are what
  make the slice feel like this mod rather than any machine mod.
- **Phase C** gains the Assembler learning from the bench, and the Workshop Bell.
- **Phase G** gains full work orders and the plaques.

## 10. Exploration across dimensions (owner, 13 Dec, 17:53): **approved by the owner 13 Dec, 18:06**

**His words:** "dont forget there are other dimensions, so make players explore and travel for certain things and
items for the mod. make exploration worth it for progression."

### 10.1 Rules
- **Every stage sends you somewhere new**, for one thing you can't get at home. The Artificer's Journal says where
  to look in one line ("Brimstone forms around the basalt vents of the Nether").
- **Required finds come from vanilla places only** (the Overworld, its Deep Dark and Ancient Cities, the Nether, the
  End), so the mod still works on its own (§6). The pack's other dimensions give **bonuses** when they're installed
  (10.3), never requirements.
- **Small amounts, not a grind:** a trip brings back enough for the next chapter. Where something is needed in bulk
  later, there's a way to grow or make more of it at home once you've found it (for example, Brimstone can be
  crushed for more, and the Resonance pockets regrow).
- **Worth the danger:** the most dangerous places hold the best optional rewards (10.4).

### 10.2 Where each stage takes you (required)

| Stage | Go to | Bring back | Used for |
|---|---|---|---|
| I. Workshop | Overworld: deep caves and mountain tops | Emberstone (deep), Moonsilver (high), as now | Ember Charge, Emberbrass, Moonsilver parts |
| II. Mechanical | **The Nether**: basalt deltas and soul sand valleys | **Brimstone** (a new ore) and blaze rods | Brimstone flux makes Steel in the crucible, and Blazing Charge (a stronger fuel); a blaze rod is the Ember Engine's heart |
| III. Resonance | **The Deep Dark** | The largest Resonance pockets grow among the sculk (it's about vibration, so it fits) | Ch 9-10: the richest place to tap |
| IV. Runes | **Ancient Cities** (in the Deep Dark), then **the End** | Echo shards; shulker shells | Echo shards are ground into rune ink for the Runic Engraver; shulker shells let the Arcane Anchor and Floating Grasper float |
| V. Awakening | **The End**, after the dragon | Dragon's breath | The Awakening Core: the "breath" that wakes a machine |

### 10.3 The pack's other dimensions (bonuses when installed)

| Dimension (mod) | What it adds |
|---|---|
| The Otherside (Deeper and Darker) | The biggest, fastest-regrowing Resonance pockets in the game |
| The Twilight Forest | Our Lost Workshop structures can appear there (10.4), with its own plaques |
| The Aether (and Deep Aether) | "Skyforged" rune plates in its dungeons: a rarer version of each rune with a stronger effect |
| Alex's Caves | Resonance pockets in its magnetic caves; Brimstone in its toxic caves too |

Each is data that loads only when that mod is present, so the mod stays standalone.

### 10.4 Things worth the trip (optional, never required)
- **Lost Workshops:** three new small structures, hand-built: an **Abandoned Workshop** (Overworld, Stage I-II), a
  **Forgotten Foundry** (Nether, near basalt deltas) and a **Sky Foundry** (End islands). Each holds a Logbook page
  of lore, loot, and one **Master Die** chance.
- **Master Dies:** dies that never wear out. Found only in Lost Workshops, Bastion remnants and End cities. They're
  a convenience, not a power jump, so they're worth hunting without breaking balance.
- **Explorer's Plaques:** a plaque for each Lost Workshop and dimension visited, hung with the chapter plaques (§9.4).
- **The Prospector's Compass** (Ch 9) points to the nearest Lost Workshop or Brimstone vent you haven't found, so
  exploring has a direction.

### 10.5 New content this adds
Brimstone ore (Nether, plus a basalt variant), raw Brimstone, Brimstone dust, Brimstone flux, Blazing Charge, rune
ink, 3 structures, 4 Master Dies, 4 Skyforged rune plates (Aether only), explorer's plaques. The catalogue stays inside
the prompt's ranges (materials 44 → 49, still under 50).

### 10.6 Balance
- Nothing a stage needs is behind a modded dimension or a boss the pack makes optional; the dragon (Stage V) is the
  one boss, and it's at the very end, where vanilla also puts it.
- Every required find has a JEI information page saying exactly where to look (§2.6).
- Bonus items are better, never required, and a server setting can turn the modded-dimension bonuses off.

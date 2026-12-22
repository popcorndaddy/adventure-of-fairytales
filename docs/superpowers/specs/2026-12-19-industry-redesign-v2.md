> **Status (19 Dec 2026):** APPROVED 19 Dec 21:37 by Colten ("yes"). Written by Main after the owner's brainstorm (19 Dec, 19:41)
> and his answer (19:54): "i trust your full opinion on this one ... make it work how it makes sense for a player to
> enjoy and progress through ... do what you feel is right from a game developer, mod developer, and player
> standpoint." Revises the journey in `2026-12-13-storage-industry-redesign.md` §3–§5 and §7; everything else there
> (the pillars, §6 release-ready, §9 signature mechanics, §10 dimensions) still stands unless this file says otherwise.

# Storage & Industry, redesign v2: heat, sigils and the Rune Core

**Teams:** everything here belongs to the player's team, not one player (owner, 19 Dec 21:32;
`2026-12-19-teams-design.md`). Where this file says "owner" or "player" for a block's rights, read "team".

## 0. The owner's ideas, and what this design does with each

| Owner's idea (19 Dec) | What this design does |
|---|---|
| Fuel and heat are the main power; rotation optional, a bit slower, never required | **Kept, and made the mod's only power idea.** Stage II's water wheels, windmills, shafts and gearboxes are gone. Rotation is an optional input on compatible machines (Create's shafts, or our Hand Crank and Water Wheel), at 75% speed, using no fuel. |
| Crates become a searchable storage system; Sophisticated compat matters a lot | **Kept, without another network.** Search grows in two steps (a depot's own crates in Ch 5, everything bound to the Core in Ch 13). The Core reads any inventory, so a whole Sophisticated Storage controller counts as one. |
| A central Rune Core (floating crystals, spell circles, engraved stone, brass, Runesteel) linking storage, machines and crafting | **Kept, with three clear jobs** (§5): storage brain, rune power, crafting across the base. It absorbs four planned blocks. |
| Physical runes from a Rune Table, bound with sneak-right-click, shown on the block, removable | **Kept, called Sigils** so they never clash with Iron's Spells' runes in JEI. Sigils add new behaviour; upgrades stay the numbers. |
| A Rune Table ritual with floating ingredients and a 3D crafting animation, inspired by Pastel | **Kept, merged with the planned Runic Engraver** (one block). Easy to use: place, strike with your hammer, watch. |
| Start with ordinary tables, anvils and fuel; then brass and steam; then magical automation; old machines stay useful | **Kept as the five stages** (§2). Old machines stay useful through tiers, upgrades, seasoning and sigil slots. |

## 1. Why these calls (game, mod and player view)

- **One power idea per stage, and only one kind of power.** Heat runs everything. A player never learns a second
  power system; they learn better ways to make and share heat, then (Stage IV) a way to replace fuel with Resonance.
- **Don't rebuild what the pack already does well.** Create owns rotation and schematics; Sophisticated Storage owns
  storage blocks and controllers; Ars Nouveau already has a storage lectern; Ender Storage links chests. We work with
  all of them and add what none has: sorting (Leafy), machines fed by crates, sigils, and crafting that runs itself.
- **Pastel-level moments, kept short.** Three ceremonies carry the late game: the Rune Table (Ch 11), awakening the
  Core (Ch 13) and a big craft finishing (Ch 15). Each is a few seconds, skippable by walking away, and never repeats so
  often that it becomes a wait.
- **Fewer, better blocks.** Cuts and merges in §8 remove about 14 planned blocks that copied other mods or vanilla.
- **Standalone first.** Forge alone runs the whole mod. Create, Tinkers, Ars, Iron's, Sophisticated, JEI and Jade are
  optional, each loaded only when installed (unchanged from the approved §6).

## 2. The journey: 5 stages, 15 chapters

Each chapter: one goal, at most five new things, one hands-on moment. ✔ = already in the mod.

### Stage I: The Workshop (heat by hand)

| Ch | Goal | New things | Hands-on moment |
|---|---|---|---|
| 1. A Proper Bench | Make your first iron plate | ✔ Artificer's Anvil, ✔ hammers, ✔ Wrench, ✔ Parts Pouch, ✔ Journal | Strike on the coals' beat |
| 2. Fire and Fuel | Smelt a batch with Ember Charge | ✔ Emberstone ore, Ember Dust **hammered on the anvil**, Ember Charge **crafted by hand**, ✔ Hearth Smelter (**iron plates only**), ✔ Sorting Crate | Hammer raw Emberstone into glowing dust |
| 3. The First Machine | Stamp your first gear | ✔ Mechanical Press and dies, **Hand Crank**, ✔ Emberbrass, ✔ machine upgrades | Crank the press yourself and feel each stroke land |

Recipe changes so the chapters and the game agree: Hearth Smelter = iron plates, a furnace and bricks (no Emberbrass
plate). Ember Charge = 1 Ember Dust + 1 coal or charcoal, shapeless, makes 2 (the press recipe stays, same ratio).
Raw Emberstone on the anvil: laid and struck like an ingot (six points, so the beat still halves it), it gives 1
Ember Dust. The press's Crushing Die gives 2, so the press is the upgrade, not a replacement.

### Stage II: Brass and Steam (shared heat)

| Ch | Goal | New things | Hands-on moment |
|---|---|---|---|
| 4. Shared Heat | Run three machines from one fire | Ember Boiler, Brass Heat Pipe, Iron-bound tiers (✔ crate, ✔ smelter, ✔ press), Water Wheel, Create rotation input | Light the boiler: the pipes tick and glow as heat travels |
| 5. Steel | Pour your first steel ingot | Alloy Crucible, Steel (ingot, plate, gear), depot search across touching crates | Tip the crucible and watch the metal run into the mould |
| 6. Ore into More | Get more than one ingot from an ore | Crusher, Sifting Table (brush crushed ore for bonus nuggets and finds), Sifter (the automatic version) | Brush the gravel away: nuggets glint, and now and then something old turns up |
| 7. Things Move Themselves | A line that feeds itself | Conveyor Belt, Item Lift, Transfer Arm, Item Filter, Emberbrass tiers | Watch one ore ride the belt, climb the lift and drop into the press with no help |
| 8. A Busy Workshop | Ask for something and have it made | Assembler (recipes from JEI, saves 20 or makes once, sees your storage, shows what's missing, uses your machines), Mixing Vat, Reclaimer | Ask for 16 of something; the Assembler pulls the parts from your crates and builds it |

### Stage III: Resonance (go exploring)

| Ch | Goal | New things | Hands-on moment |
|---|---|---|---|
| 9. Something Hums | Find a Resonance pocket | Resonance Compass, Resonance pockets and shards, Inspector's Monocle, Portable Crate | Follow the compass; near the pocket you start to hear it |
| 10. Holding the Hum | Turn raw Resonance into magic | Resonance Extractor, Raw Resonance, Resonance Attuner, Resonance Cell and Phial, ✔ Moonsilver tiers | Raw Resonance pours glowing into the Attuner and comes out as light flowing to your cells |

### Stage IV: Sigils (old machines learn new tricks)

| Ch | Goal | New things | Hands-on moment |
|---|---|---|---|
| 11. The Rune Table | Bind your first sigil | Runesteel, Rune Table, Blank Sigil, sigils: Kindling, Reach, Ward, Quiet | The ritual: stones lift, ingredients spiral in, the glyph is drawn in light |
| 12. Floating Items | Move items with no belts | Arcane Anchor, Flow sigil, Runesteel Wrench (the wrench learns to bind), Wisp Lantern | Items lift off on their own and drift through the air, turning slowly, from anchor to anchor (owner, 19 Dec: no hands) |

### Stage V: The Rune Core (the workshop wakes)

| Ch | Goal | New things | Hands-on moment |
|---|---|---|---|
| 13. The Core Awakens | Awaken a Rune Core | Rune Core (multiblock), Core Key, Binding sigil, Awakened crate tier, Core search | The awakening: rings unfold, crystals rise, the Core lights every bound block |
| 14. The Arcane Quarry | Mine a region you chose | Quarry Core and anchors, Surveyor's Rod, Overflow Grate | Floating pickaxes fly out, strike, and bring the ore home |
| 15. The Whole Workshop | Run several crafts across your base at once | Core-wide crafting (every Assembler and bound machine works together, several crafts at once), starting a craft from anywhere with the Core Key, crafted pop-ups, Echo sigil, Artificer's Plaques | Start a craft from the field; machines across the base glow in turn; a pop-up slides in when it's done |

## 3. Power: heat, with rotation as an option

- **Stage I:** every machine has its own firebox and burns its own fuel (as today). Ember Charge burns 15x coal.
- **Stage II, Ember Boiler:** burns fuel and heats our machines touching it, plus any machine joined to it by Brass
  Heat Pipes (up to 6 machines, 16 blocks of pipe). Shared heat uses **20% less fuel** than each machine burning its
  own: the reason to build it. Machines without heat simply wait; nothing breaks.
- **Rotation (optional):** the press, Crusher, Mixing Vat and Assembler accept rotation on any face set to "in".
  - **Speed:** 75% of fuelled speed, no fuel. Heat and rotation don't stack; the machine uses whichever is faster.
  - **Hand Crank (Ch 3):** right-click and hold to turn; one press stroke per few turns. Fun at the start, never
    needed later.
  - **Water Wheel (Ch 4):** one block on running water, turns only the machine it touches. Slow and free.
  - **Create (optional compat):** a Create shaft into the machine counts as rotation, from any Create power source:
    windmills, water wheels, steam engines, hand cranks, or anything from Create add-ons (owner, 19 Dec: anything that
    produces power should work). It asks Create for a small, fixed stress cost (configurable) and needs a minimum
    speed. No Create, no change.
- **Stage IV, Kindling sigil:** a machine with it runs on Resonance from a Resonance Cell or the Core instead of fuel.
- **Config:** every number above is a server setting, and rotation input can be turned off.

## 4. Sigils and the Rune Table

### Sigils (replace the planned "rune plates")
- **Rule:** upgrades change numbers (speed, fuel, output, reach of pickup). **Sigils add a new behaviour.** No sigil
  repeats an upgrade.
- **Slots:** a machine or crate has sigil slots by tier: base 1, Iron-bound 2, Emberbrass 3, Moonsilver 4,
  Awakened 5. This is how your first machines stay worth keeping.
- **Binding:** hold a sigil and sneak-right-click a face of our block: the glyph is drawn onto that face in light
  (about one second), then stays as a softly glowing mark in the sigil's colour. The sigil item is used up.
- **Removing:** sneak-right-click with an empty hand takes off the last sigil you added and gives it back whole.
  Nothing is ever lost (approved anti-goal: nothing punishes).
- **What you see:** the glowing marks on the block; Jade and the Monocle list them; the Wrench shows the free slots.

| Sigil | Ch | What it does | Limits |
|---|---|---|---|
| Kindling (ember orange) | 11 | Runs the machine on Resonance instead of fuel | Draws Resonance; stops when the supply is empty |
| Reach (sky blue) | 11 | The machine feeds from crates up to 8 blocks away, not only touching ones | Still counts against each crate's feed limit |
| Ward (pale gold) | 11 | Explosions, mobs and other players (on servers) can't break it or take from it | Owner and team only |
| Quiet (soft grey) | 11 | No sounds or particles from this block | Cosmetic |
| Flow (teal) | 12 | Sends finished items to a bound crate or anchor anywhere within 32 blocks | One target |
| Binding (violet) | 13 | Joins the block to the Core: its storage is searchable, and the Assembler can use it | Within the Core's range |
| Echo (silver) | 15 | 10% chance of one extra result on part recipes (plates, gears, wire, springs) | Never on ore, dust or ingots; one Echo per machine |

### The Rune Table (merges the planned Runic Engraver)
- **Use, in three steps:** right-click ingredients onto it (up to 6; they float in a slow ring); right-click a Blank
  Sigil or Runesteel onto the centre; strike it with your hammer.
- **The ceremony (about 4 seconds), planned beat by beat under `docs/animation-directive.md`:**
  1. Anticipation: the table's engraved stone ring lifts a hand's width and begins to turn; the ring's glyphs light one
     by one.
  2. Action: the ingredients leave their orbit and spiral inward, each dissolving into a ribbon of its own colour.
  3. Peak: the ribbons meet above the centre; the sigil's glyph is drawn line by line in light; a soft chime rises.
  4. Follow-through: a flash, the ring settles back with a stone-on-stone thud, sparks drift down.
  5. Recovery: the finished item hovers, turning slowly, until you take it.
- **Cost:** most sigils need a Resonance Phial (or a Resonance Cell or Core nearby) as well as their ingredients. Better
  sigils need things found by exploring (Resonance crystals, Moonsilver, and items from other dimensions, per the
  approved §10).
- **Automation:** hoppers can fill it and take from it; a redstone pulse strikes instead of the hammer.
- **Iron's Spells (optional):** a Blank Runestone can stand in for a Blank Sigil, and Iron's Arcane Essence is an
  alternative ingredient in the higher sigils.

## 5. The Rune Core

### What it does (three jobs, nothing vague)
1. **Storage brain.** Search, take and put away across everything bound to it, in one screen: our crates and any
   container bound with the Runesteel Wrench (vanilla chests, barrels, other mods' storage, and a whole Sophisticated
   Storage controller as one inventory). Items moved by the Core travel as little streams of light between blocks.
2. **Rune power.** Sigils on blocks within the Core's range draw from it. Outside its range they dim and stop
   working, so where you build your Core matters. Kindling machines in range need no fuel at all.
3. **Crafting across the base.** The Ch 15 finale: ask for "64 steel gears" and the Core picks the Assemblers,
   machines and materials it can reach; a pop-up slides in when it's done (§9a). It never makes anything from nothing (approved §9.3).

### Range, tiers and limits
- **Range:** 24 blocks at first; each Resonance Crystal pylon added to the multiblock adds 8 (4 pylons, 56 at most).
- **Bound blocks:** up to 64, plus 16 per pylon. Every number is a server setting.
- **Crafts at once:** 3, or 5 with all four pylons.
- **One Core per team** (setting), so it stays the heart of a base, not a spam block.

### The multiblock (the Doctor Strange and Doctor Doom feeling, in our own shapes)
- A 5x5 engraved base of Runesteel-banded stone; four brass pylons at the corners, each holding a floating crystal; in
  the centre, the Core crystal floating above three nested rings of glyphs, turning at different speeds and angles.
- **Its own symbols only**: our glyph set, our colours (violet light, brass, deep green-black stone). No shapes
  from the films or comics, no masks, no copied mandalas.
- **Awakening (once, Ch 13):** rings unfold from the floor, crystals rise into place, a pulse runs out along every
  bound block, then the Core settles into a slow idle turn. The journal's Ch 13 plaque arrives with it.

### Portable access
- **Core Key:** opens the Core's screen within the Core's range; a Moonsilver Core Key works anywhere in the same
  dimension.
- **Sophisticated Backpacks:** a Core Key can live in a backpack and still works from there. A dedicated backpack
  upgrade is a later, optional idea (it depends on their mod's code staying stable).
- **Multiplayer:** a Core belongs to its owner's team; others can't open it, its Key, or its bound storage
  (Ward-style protection), and on servers a Key only works for its team.

## 6. Storage across the whole game

| When | What you get |
|---|---|
| Ch 2 | Sorting Crate: Leafy's inbox; machines touching it are fed (approved §9.3) |
| Ch 5 | Iron-bound depot: touching crates share space, and the crate screen gets a **search box across the depot** |
| Ch 7 | Emberbrass crates: belts, lifts and arms feed them; they pick up dropped items |
| Ch 10 | Moonsilver channels: linked crates at a distance (✔ already in the mod) |
| Ch 13 | The Core: search everything bound, Core Key, streams of light |

- **Sophisticated Storage and Backpacks:** works from day one: hoppers, the Wrench's faces and Leafy already use
  the standard item interface their blocks offer; the Core binds a Sophisticated controller as one inventory; a
  backpack can feed a crate. Nothing in our mod needs their code, so updates on their side can't break ours.
- **Ender Storage, Ars's Storage Lectern:** left as they are. Ours is for a workshop that sorts and crafts for you.

## 7. Other mods (all optional)

| Mod | What we do |
|---|---|
| Create | Rotation input (§3); our crushing and pressing shown in JEI next to Create's; Create's iron sheet counts as our iron plate (✔ today) |
| Tinkers' Construct | Our metals melt and cast in the smeltery (Emberbrass, Moonsilver, Steel, Runesteel); Runesteel as a tool material later, data only |
| Iron's Spells | Blank Runestone and Arcane Essence as alternative sigil ingredients (§4) |
| Ars Nouveau | No overlap by design; Source and Resonance stay separate |
| Sophisticated Storage/Backpacks | §6 |
| JEI, Jade | Every recipe, ritual and sigil in JEI; Jade shows sigils, heat and seasoning |

## 8. Cuts and merges (from the approved 13 Dec catalogue)

| Change | Why |
|---|---|
| Cut: Windmill Sails, shafts, gearbox and clutch, Belt Pulley, Ember Engine (as rotation) | Rotation is optional now; Create does networks far better. The Ember Engine's job goes to the Ember Boiler (heat). |
| Cut: Kiln | Vanilla's smoker and blast furnace already do it |
| Cut: Oil Can | A maintenance chore; seasoning already rewards using old machines |
| Cut: Component Cabinet, Bulk Bin, Grain Silo | The Parts Pouch, Sophisticated Storage and crates cover them |
| Cut: Chute (and its filter) | Hoppers with Wrench faces do it; the Item Filter moves to belts and arms |
| Cut: Cutting Mill, Resonant Purifier, late Crusher | Each repeated another machine's job with bigger numbers |
| Cut: Workshop Bell | Crafted pop-ups replace it (owner, 19 Dec) |
| Cut: Stock Keeper | The Assembler already sees your storage and plans what's missing (owner, 19 Dec) |
| Replace: Washing Trough with the Sifting Table and Sifter; Dowsing Rod with the Resonance Compass; Resonance Collector with the Extractor, Attuner and Cells | §9a |
| Cut: Blueprint Scribe, Blueprints, Construction Engine | Create's schematics and Schematicannon already do it, better |
| Cut: Steel tools | Tinkers and the pack's other tools cover them; steel stays a material |
| Merge: Runic Engraver into the Rune Table | One ritual block |
| Merge: Awakening Core, Arcane Atelier, Runic Distributor, Resonance Reservoir into the Rune Core | One heart for the late game |
| Merge: Binding Tool into the Runesteel Wrench; cut the Floating Grasper (items float on their own, owner 19 Dec) | The Wrench grows up instead of a new tool |
| Rename: rune plates to Sigils | Iron's Spells already has items called runes |

Counts after this (approximate): 14 machines, 12 storage and logistics, 10 magic, 12 tools, the 30 decoration
families (unchanged, approved §2.5), 7 sigils. Smaller than the 13 Dec catalogue, and every piece has a clear job.

## 9. Fun without overwhelming the average player

- Five new things a chapter at most; the journal shows the current chapter's goal in one line.
- Nothing is locked; each chapter's key material needs the machine before it, and the journal says what's missing.
- No new power types after Stage I; Stage IV's sigils are "give an old friend a trick", not a new system to learn.
- Late game is shown, not read: ceremonies, streams of light, glowing glyphs, the crafted pop-ups.
- Every effect has a client setting (reduced effects), and the Quiet sigil silences any one block.

## 9a. Owner's changes, 19 Dec 21:19 (they replace anything above that disagrees)

### Ore processing: the Sifting Table, using archaeology (replaces the Washing Trough)
- The Crusher turns 1 raw ore into 1 Crushed Ore. Smelting crushed ore gives 1 ingot (the same as raw ore), so the
  bonus is all in sifting.
  (Built 20 Dec: sifting turns it into Sifted Ore, which still smelts into 1 ingot, so nothing can be sifted twice.)
- **Sifting Table:** lay crushed ore on it and brush it like suspicious sand: ~6 nuggets come out on top of the
  crushed ore you keep (about 1.6 ingots per ore in total, a server setting). Any brush works; better brushes are
  faster (vanilla's, and Better Archeology's iron, diamond and netherite brushes).
- **Finds:** now and then the gravel holds something old: vanilla pottery sherds, and, when Better Archeology is
  installed, its artifact shards and fossil pieces (from its own loot tables, so its Archeology Table identifies them
  as usual). Small chances, never loot that skips their structures.
- **Sifter (Ch 6, the automatic version):** heat-powered, slower than brushing by hand, no finds (finds are the
  reward for doing it yourself). Numbers checked against Create's crushing and washing so neither makes the other
  pointless.

### The Assembler (owner, 19 Dec 21:28; the Stock Keeper is cut; replaces approved §9.3 mechanic 2)
- **Quality bar:** Oritech's animated multiblock machines and Refined Storage's autocrafting are the benchmarks for
  how this should look and how useful it should be (studied, never copied).
- **Recipes come from JEI.** In the Assembler's screen, JEI's transfer button sends any recipe to it. Then choose:
  - **Save** it (up to 20 saved recipes, server setting) for things you make often; or
  - **Make once**: no save, for late-game things you only need one or two of.
  Without JEI, a ghost 3x3 grid in the screen does the same.
- **Sees your storage:** everything in your crates and depots (from Ch 13, everything bound to the Core).
- **Plans before it starts:** what you have, what it will make first, and what's **missing, in red, with how many**.
  It starts only when nothing is missing and sets the ingredients aside so nothing else takes them mid-job.
- **Uses your machines (from Ch 8):** link machines to it with the Wrench (within 16 blocks). When a recipe needs a
  part that only a machine makes (a plate from the press, steel from the crucible, an ingot from a smelter), it sends
  the inputs to that machine, waits for the result, and carries on with the craft.
  - Our machines work out of the box (their recipes are known).
  - Other mods' machines work through a **machine recipe**: pick it in JEI (or set inputs and outputs by hand) and
    link the machine; the Assembler puts the inputs in and takes the outputs out. Machines that need something done
    in the world (Create's press on a depot, for example) may need their own setup; documented per mod.
- **Moving items:** jobs travel to and from machines as floating items (§2 Ch 12 style), so you see the work happen.
- **Ch 15 grows it to the whole base** (below).

- **Screens (owner, 20 Dec 19:33):** the no-screens rule is for things that are more "machine". Blocks actually meant for
  crafting and inventory management keep a screen, and the Assembler's is "extremely useful and required", exactly as above.

- **Screen layout (owner, 20 Dec 19:41):** top half as mocked up (saved recipes, ghost grid, Make, Save / Make once). The plan
  below is a grid of cells like a crafting preview: "Have: 8", "Need: 4" (made first), "Missing: 2" in red, each beside its item;
  missing first, then what it makes, then what you have; scrolls. Linked machines are grouped by kind (one icon and a count per
  kind, arrows when there are more kinds than fit, "11 linked" overall) so a big workshop doesn't crowd it.
- **Any mod's machines (owner, 20 Dec 19:41):** linked machines must work with other mods directly: the vanilla furnace, Tinkers'
  smeltery, Create's blocks and machines, and so on. The Assembler knows which JEI recipe types a linked block handles.

- **Crafting from storage (owner, 20 Dec 19:46): replaced (owner, 21 Dec 07:47).** The craft-from-search idea was dropped
  ("I don't like the way that works ... it will simplify everything"). Instead JEI shows a small **+** beside its bookmark star
  on every recipe the Assembler can make (crafting and machine recipes); hovering says "Save recipe to Assembler", pressing saves
  it to your Assembler (again: takes it off). Making things happens at the Assembler itself ("otherwise it would have no use").
- **Sorting Station (owner, 21 Dec 15:20-16:48):** replaces the Sorting Crate (the single crate is dropped; nothing is live).
  An "intelligent" import bus, Leafy in block form without the busywork: a small multiblock (2 long, 1 deep, 2 tall), later
  game like the Assembler and harder to get, smart and crafted rather than sci-fi. You fill it by right-clicking with a
  backpack in hand, placing a backpack on top, or through its screen; it never takes from your own inventory. It sends each
  item once down touching belts and pipes, never pulls from chests to re-sort. Where an item goes, in order: (1) an Item Filter
  on a chest; (2) the item's remembered home (learned from what the chests hold, kept when that chest runs dry; if in two,
  the one holding most); (3) where it is now (moving things by hand moves the home); (4) for items that never had a home,
  the chest holding most of its family; (5) otherwise it waits in the station, listed in its screen. No guessing what an item
  is "for". Overflow from a full chest goes to the nearest chest touching it or one block away that is empty or holds the
  same item; a filter keeps a chest separate. When an item's chests are full, its screen says so in red.
- **Item Filters, broad (owner, 21 Dec 15:55-16:01):** data never matters (enchantments, durability, affixes, stats, spell
  levels). Each item belongs to a family read from tags (all ores, all logs, all planks, all stone building blocks, ingots,
  nuggets, gems, dusts, raw ores, each armour slot, swords, each tool, bows, arrows, enchanted books, spell scrolls, gems,
  wool, glass, dyes, seeds, saplings, flowers, food, potions); one item in a filter takes its family. Sneak-click an icon for
  "only this item". Hovering says what it takes. Filters also clip onto chests. Families are data files.
  Nether stems (owner, 21 Dec): crimson and warped stems make planks, so they count as wood; vine- or leaf-like things
  (twisting and weeping vines, wart blocks, roots) do not. The rule for any modded "stem": it is wood only if it crafts into planks.
- **Leafy, later (owner idea, 21 Dec 16:48):** instead of fully organizing, Leafy could tidy loose ends: move duplicates spread
  over several chests into the one that holds more of them and fits best with what else is in it. Leafy is left alone for now.
- **One Assembler per player (owner, 21 Dec):** "you only need one ... it should be able to access everything you have as one
  single machine." Placing a second is refused with where the first is; saved recipes belong to the player and stay when it's
  broken.
- **Sorting Crates removed (owner, 21 Dec):** all four tiers, their depots, search, channels, Tuning Fork, Reach Upgrade and
  crate feeding. The basic crate is Leafy's inbox and lives in Buddies again ("strictly for leafy"); crates already placed come
  back as Leafy's crate. The owner wants to revisit Leafy's role next to this mod.

- **Multiblocks (owner, 20 Dec 19:47, 19:49):** bigger structures and items should be more than one block wherever that helps;
  it gives room for detail. This goes beyond the Assembler: the magic side will need multiblock and bench-like structures, and the
  Rune Core must be a real multiblock structure, like Pastel's. The Assembler is placed whole by one item, like a bed (owner).
- **Assembler shape (owner, 20 Dec):** a mix of the two block-outs: the glass front with the ingredients floating in a ring (B) and
  the overhead gantry with its claw (A).

- **Assembler look (owner, 20 Dec 19:55 to 20:07):** 3 long, 1 deep, 2 tall: a copper boiler with twin stacks, a glass-fronted
  chamber (rune plate, crystal in armillary rings), an output dome on a stand, a bronze beam over the top. No bars, no gauge, no
  green circles, no claw ("a little sci-fi"). The magic is purple runes: when a craft is done the crystal flashes purple, a smooth
  purple swirl takes the item from the middle, and it reappears in the dome in the same swirl.
- **The dome with several crafts (owner, 20 Dec):** each finished item appears in the dome and builds up (a small stack with a
  count); when the batch is done it dissolves in purple into your storage and the next recipe starts with an empty dome.
- **Repeats (owner, 20 Dec):** the first item plays the full 4-second craft; after that the rings keep spinning and each item
  takes about 1 second with a quick flash and swirl.

- **Assembler look approved (owner, 20 Dec 20:28, "yes!"):** the 3-long design (boiler, glass chamber, dome, beam, stacks) in the
  magic palette of docs/art/magic-direction.md: mossy dark stone, aged wood, black iron, worn copper boiler with a green
  sight-glass, brass ring, violet rune strips, amethyst crystal, green smoke. Preview tools: tools/industry_art/assembler/anim.py
  with PALETTE=medieval, atlas textures/block/assembler_medieval.png. The older atlases (transfer-arm-style bronze,
  assembler.png, assembler_frame.png, assembler_arcane.png) are superseded for the Assembler.

### Chapter 8 machines (owner, 20 Dec 19:33)
- **Assembler storage and machines: no linking (owner, 20 Dec 20:32 and 20:39, "the sophisticated storage route").** The Assembler is
  the controller, like Sophisticated Storage's. Storage touching it joins, and the connection spreads block to block through touching
  storage (any mod's chests, barrels, crates, drawers), up to 16 blocks away (config). A cheap **Storage Bridge** block carries the
  connection across a gap (a doorway, a walkway). Machines join the same way (touching the Assembler, the storage or a bridge) and are
  only ever used as machines, never read as storage, so a furnace's fuel is never taken for a craft. No wrench linking. The owner
  expects the move to the late game (the Rune Core network) soon after.
- **Mixing Vat:** "super cool, enormous potential across many mods": mixes solids and liquids, and should tie into the pack's
  mods (cooking, alchemy, dyes, molten metal and so on). Design to be proposed.
- **Mixing Vat rules (owner, 21 Dec 20:46):** it runs other machines' recipes (Create mixing, Farmer's Delight cooking pot,
  potions, dyeing, our own) at exactly their own cost and yield: 8 potions take the ingredients a brewing stand would use for
  8 (3 batches of up to 3), dyeing takes the dye vanilla takes, and so on; it never makes another machine obsolete. No metal
  alloying or melting (that's Tinkers' smeltery and our Crucible): limits on what may go in, a deny list in data. Fun and
  multi-purpose. The smoke or steam matches what it's making (pink dye, pink smoke; a potion's colour; plain steam for food).
- **Mixing Vat look (owner, 21 Dec 20:50-20:53):** a witch's cauldron, one block ("absolutely perfect"). No fire of its own:
  recipes that need heat look for a heat source in the block below (campfire, fire, lava, magma, our hearths); the rest need
  none. On a campfire it sits down onto the logs on its own legs and the fire spreads up round its belly in small tongues
  (owner 20:57; the trivet legs were cut); with a chain above it hangs from a bail instead of standing.
- **Reclaimer:** breaks crafted gear and parts back into some of their materials, balanced. Enchantments come back as some
  experience; affixes and socketed gems come back too; heavily damaged items degrade a gem one step, with a warning first.

### Crafted pop-ups (owner, 19 Dec 21:31; replace the Workshop Bell, which is cut)
- When an Assembler's craft finishes, a small tab slides in on the right side of the screen, like Minecraft's
  advancement and recipe toasts: the item's icon, "Steel Gear x16 crafted", and the machine's name in small text. It
  stays a few seconds, then slides off. A missing-ingredient stop shows the same way ("Steel Gear x16 waiting: needs
  12 iron ingots").
- It goes only to the player who started that craft (owner, 19 Dec 21:33), wherever they are.
- Client settings: turn the pop-ups off, or show only finished crafts.

### Finding and using Resonance
- **Resonance Compass (replaces the Dowsing Rod):** points to the nearest pocket within 6 chunks, like a lodestone
  compass. The hum is only heard **while the compass is in your hand or hotbar**, quietly and in short pulses that
  come faster as you get close. Without the compass, pockets make no sound at all.
- **Pockets never drain.** A pocket is a cave cluster of Resonance crystals that grows shards slowly, like amethyst.
- **Two ways to get Raw Resonance (a glowing liquid):**
  1. **Resonance Extractor** (heat-powered) sits on a pocket and pulls Raw Resonance out steadily, forever. Bigger
     pockets give more; one Extractor per pocket.
  2. **Harvest shards** and melt them: in our Resonance Attuner, or, if Tinkers' Construct is installed, in its
     smeltery (optional, never required).
- **Resonance Attuner:** turns Raw Resonance into Resonance, the magic energy that sigils, the Rune Table and the
  Core use. Store it in **Resonance Cells**; carry it in **Phials**. Resonance moves between our Resonance blocks
  within 12 blocks as a visible drifting stream of light, with no pipes.
- This replaces approved §9.3 mechanic 5's draining pockets (owner: extracted, not drained).

## 9b. Owner's changes, 20 Dec (they replace anything above that disagrees)
- The Water Wheel stands on its own and turns machines through **Drive Belts** (an item: pull it from one end to the other;
  5 blocks at most, then a **Belt Post**). Belts and posts join Ch 4.
- **Item Pipes** join the mod: the Artificer's Wrench sets each end to Import or Output, shown by its mouth and a coloured
  band. The Wrench is mainly for pipes and belts, less for machine faces.
- **Steel** is two metals melted in the crucible, from the Overworld (3 iron + 1 Emberbrass makes 4), with no coal in the
  recipe. Brimstone isn't part of it.
- **The press has no screen and no dies.** Lay metal on it by hand; it makes plates, or another shape when a **shape plate**
  (gear, wire) lies on the bed. Shape plates never wear out. It only shapes metal: crushing is the anvil's and the Crusher's
  job, alloys are the crucible's. It burns nothing itself; something has to turn it.
- The Hand Crank goes on top of the press; a Water Wheel's belt goes to its back (a pulley on top looked "goofy"). Pressed wire is bare; two sticks wind it onto a spool for the
  upgrades.
- **Ember Engine:** the Water Wheel's job done with fuel, at twice the speed. It turns every machine it stands next to, with no
  belts (belts are the Water Wheel's). One slot, any furnace fuel, Ember Charge included. It costs steel, so it comes
  after the wheel: Hand Crank (Ch 3), Water Wheel (Ch 4), Ember Engine (Ch 5).
- **Fuel gauge**, upright with tick marks, built into every screen that uses fuel. Hovering over it says in plain words how much
  is left, how fast it burns, what each item takes and how many more it can make.
- No drive shafts of our own: Create has them.
- **Ch 7 keeps the conveyor, arm and filter** (owner, 20 Dec), so the mod works without Create and beside it. The conveyor **runs for
  free**: "it makes things too complicated and less fun any other way". It must look right flat, sloped, straight up, round corners
  and split in a Y. Built 20 Dec; look approved (colour B: charcoal belt, worn iron, Emberbrass straps):
  - One block. Each piece shapes itself to its neighbours; there are no separate corner, slope, lift or splitter blocks. The climbing
    belt takes the Item Lift's place.
  - Every piece is one curve from edge to edge, and neighbours meet at the same height and angle. Corners are always flat: a belt
    climbs or turns in one block, never both.
  - A Y shares items out in turn. An Item Filter on one way sends only those items there. If one way is full, the other takes them.
  - Belts can also join: a side belt feeds in where there's a gap, so items never overlap.
  - It carries mobs and players on the level and up slopes, **never straight up** ("that would make no sense"). Sneaking stands still.
  - A belt run into an Item Pipe feeds it with no wrench, and a pipe feeds a belt at its start or from above.
  - Still to build in Ch 7: the Item Filter, then the Transfer Arm.
  - **Item Filter** (owner, 20 Dec): a clip-on plate, no screen. Right-click a belt or a pipe end with it to clip it on; right-click
    the filter with an item to add that item (up to 9), sneak with an empty hand to take the last one off. On a belt it stands as
    an iron gate over the belt's start with the items shown on its plate; on a pipe end it is a grate in the mouth with a tag on top.
    Look approved 20 Dec ("I like the way that looks a lot"); built in Industry 1.8.0. At a split, named items wait for their way
    while it's only busy, and take the other way only when it's full. An empty filter lets everything through.
  - **Transfer Arm** (owner, 20 Dec): fixed in front and behind (takes from the block behind, gives to the block in front, like an
    inserter), runs free, one item a swing. Look v4 approved ("It looks good") after "more steampunk and darker" and "use references
    from other blocks and other mods": designed 32px atlas (blackened iron, aged bronze, gauge, lens claw with hinged jaws, steam piston,
    copper line). Built in Industry 1.9.0; takes an Item Filter; a redstone signal stops it; open air in front: sets items down.
- **The Alloy Crucible and Emberbrass move to Ch 3,** because the first gear needs Emberbrass. Steel stays in Ch 5.

## 10. Already built, and what changes for it

- **Chapter 1** (branch `main-session/industry-ch1`): built, unchanged.
- **Recipes to change for Ch 2:** Hearth Smelter (no Emberbrass plate); Ember Charge by hand; Ember Dust on the anvil.
- **Journal:** chapters follow §2 exactly; pages are written as each chapter is built (owner, 19 Dec: the book can
  wait until the items are done).
- **Old worlds:** every existing block, item and id stays; existing machines gain sigil slots with none filled.

## 11. Build order and testing (owner, 19 Dec: no one gets this until it is all done and tested properly)

| Phase | Builds | Proof before moving on |
|---|---|---|
| B1 | Stage I complete: Ch 2 recipe changes and anvil crushing, Hand Crank | Bench scenarios; unit tests for the rules; owner plays a new world from nothing to a stamped gear |
| C | Stage II: Boiler and heat pipes, rotation input (and Create compat), Crucible and steel, Crusher, Sifting Table and Sifter, belts, lifts, arms, filter, Assembler, Vat, Reclaimer, depot search | Bench throughput and fuel numbers; owner's PC |
| E | Stage III: pockets, rod, monocle, collector, phials, magnet, portable crate | Bench; owner's PC |
| F | Stage IV: Runesteel, Rune Table and ceremony, sigils, anchors and grasper, Runesteel Wrench | Ceremony previewed as frames and approved first; bench; multiplayer check |
| G | Stage V: the Core, Key, quarry, base-wide crafting, plaques | Core never duplicates items; quarry stays in its region; owner's PC, single and multiplayer |
| H | Journal pages for every chapter, decoration families, compat pass (Create, Tinkers, Iron's, Sophisticated) | JEI with and without each mod |
| I | Release | Full playthrough on the owner's PC; the approved §6 checklist |

Nothing is released, installed for players or merged to `main` until phase I is approved.

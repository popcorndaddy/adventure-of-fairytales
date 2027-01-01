# Storage and Industry rework plan (29 Dec 2026)

> **Status:** APPROVED by the owner 29 Dec 18:43 UTC ("Go ahead"). Built from the walk-through
> (`2026-12-29-industry-full-pass-walkthrough.md`, the owner's words stop by stop), the audit
> (`2026-12-29-industry-full-pass-audit.md`), the cross-mod map (`2026-12-29-industry-cross-mod-map.md`), the chapters 1 to 8
> draft and the branches draft. Where those drafts and this plan disagree, this plan and the walk-through win. Board row 234.

## Rules for every batch (the owner's, 29 Dec unless dated)
- Names are plain and logical, and would fit in a non-medieval pack. No "hearth".
- Power travels (pipes, belts, shafts); touching is only a shortcut.
- Everything works with any item and any mod by tags and recipes; recipes use vanilla and other mods where logical.
- Early blocks stay useful later; automation never takes over the world.
- Magic, never sci-fi. Recipes shaped like their item; decor cheap and mostly vanilla.
- Art: start from vanilla or the base mod's texture, soft dark edges, larger than 16x16 where it helps, checked beside the
  references before any preview. Animations follow `docs/animation-directive.md`.
- Plain, vanilla-style wording in every tooltip, JEI page and journal entry.
- Each batch: checks, previews for the owner, board row, handoff to Main. Install all at once at the end.

## A. Power and connections
- Every machine is a fire machine (Ember Smelter, Alloy Crucible, Mixing Vat) or a turning machine (Mechanical Press,
  Crusher, Sifter, Sawmill, Pump, Harvester, Tree Feller, Rancher). The Reclaimer stays unpowered (an anvil).
- **Emberforge** (was the Ember Generator; block id kept for old saves): burns any fuel; heats fire machines through Heat
  Pipes or by touching. With a **Flywheel** on its side it also turns machines through shafts and belts.
- **Shafts** (wood, iron) and a **Gearbox** (corners and splits); **Drive Belts** hook onto shafts, gearboxes and the
  flywheel. Hand Crank and Water Wheel feed the same network; Create shafts still count. (Replaces the 20 Dec "no shafts".)
- **Cut:** Ember Engine. Crusher and Sifter lose heat; the Ember Smelter loses turning.
- **Mixing Vat:** heat only from the block under it (campfire, fire, lava, magma, Emberforge, Blaze Burner, Farmer's Delight
  heat sources).
- **Item Pipes** in Copper, Emberbrass, Moonsilver, Cinderite, Voidstone: 16, 32, 64, 128, 256 items a second.
  **Fluid Pipes** in the same metals: 1, 2, 4, 8, 16 buckets a second. Upgrade a placed pipe by right-clicking it with the
  metal, or craft 8 old pipes around 1 metal into 8 new ones.
- A pipe network is a storage network: the Assembler and the Bin Controller use every container a pipe reaches.
  **Cut:** Storage Bridge. Machines push output into any connected pipe, belt or container.
- Conveyor Belt recipe makes 6.

## B. Metals and ore
- Blocks, nuggets and raw blocks for every metal (Emberbrass, Moonsilver, Steel, Runesteel, Cinderite; raw Emberstone,
  Moonsilver and Cinderite). Molten Steel and Runesteel; Runesteel a Tinkers material and an Iron's Spells focus.
- **Cinderite** (Nether: basalt deltas and blackstone): ore, raw, ingot, nugget, plate, crushed and sifted; the fourth
  machine tier (Ember Smelter, Press, tanks); Blazing Charge (Ember Charge plus Cinderite dust, the hottest fuel); Heat
  Pipes reach further on Cinderite.
- Crusher, Sifter and compacting take every ore by tag. Bonus ore spots in other dimension mods when installed.
- Echo Shards from Ancient Cities go into the higher rituals.
- New turning machines: **Sawmill** (6 planks a log plus sawdust, every wood by tag; Sawdust
  is fuel, compost and Mixing Vat bone meal, 4 make 2 Particle Board, 4 Particle Board make 2 planks; Particle Board makes
  the Pin Board, a wall board you pin items, maps and stickers on) and **Pump** (water, lava or any
  liquid into a tank or pipe; water is endless from a 2x2 pool, each lava source gives about 2 buckets then is used up,
  lava pumps at 1 bucket every 4 s, water 1 a second, 8-block reach; all in the config).
- Hearth Smelter renamed **Ember Smelter** (id kept).

## C. Storage Bins
- Bins with 1, 2 or 4 compartments in one block (the 4 being the small ones), mixed items, item and count on the front,
  click to put in or take out. An optional Compactor block on the bin network stores any compressible item packed and
  always hands back ingots (the Compacting Bin is cut, owner 30 Dec).
- Capacity upgrades shown as a coloured trim (iron x2, Emberbrass x4, Moonsilver x8, Cinderite x16, Voidstone x32), plus a
  void upgrade. Base per drawer: 1-drawer 32 stacks, 2-drawer 16 each, 4-drawer 8 each. The Stack upgrade is cut (owner,
  30 Dec: "Drop it, use these").
- **Bin Controller:** joins the bins and chests its pipes reach; right-click or a placed backpack (emptying over time) puts
  items away: a bin holding it, then a chest filtered for it. Items with no place stay in the controller ("These items don't
  have a location yet"); once placed, a spot is remembered for good, even when empty. The Core later uses those spots.
- **Cut:** Sorting Station.

## D. Magic, the Core and the Quarry
- **Rune Core** powers machines in its range on Resonance only; free fire and water run first.
- Core reach from its best gem: Rough 16, Cut 24, Polished 32, Radiant 48. **Cut:** Wisp Lanterns.
- Every Rune Core ritual needs a **Resonant Heart**. Our Echo Bloom renamed **Heart Crystal**.
- Bonus Resonance pockets: larger in the Deep Dark, richest in Deeper and Darker's Otherside, also in Alex's Caves.
- **Rune Table** is the magic workbench: Void Links, Weather Ward, the Core Link's void upgrade and the top bin upgrades are
  made there.
- Kindling Sigil kept, for machines outside a Core's range.
- Scrying Orb renamed **Core Link**; a Voidstone upgrade lets it reach every dimension (replaces the Rune Table attunement).
- Core and Assembler craft screens: +1, +10, +20 and -1, -10, -20 buttons, and the amount can still be typed.
- **Quarry pillar tiers:** Steel 16x16, 3 pickaxes, 2 Resonance a block; Moonsilver 32, 6, 1.5, 25% faster; Cinderite 48,
  9, 1, 50% faster; Voidstone 96, 12, 0.5, twice as fast. The weakest pillar sets the tier. **Cut:** Pickaxe Upgrade.
- The Quarry seals liquids: each source inside the area becomes cobblestone (from its own mined stone) as it digs down, and
  it walls its border where liquid touches it.

## E. Voidstone (the End)
- Ore and shard; **Void-bound** fifth tier (Ember Smelter, Press, tanks); Voidstone pipes; the Voidstone Quarry pillar.
- **Void Link:** crafted as a linked pair; whatever goes into one comes out of the other (items, liquids, heat, turning),
  across dimensions; each keeps its own chunk loaded (config switch). A small part that clips onto any block face or any pipe
  (item, fluid, heat pipes and drive belts all take it); a dyed ring round its lens marks its pair.
- **Void Pouch** (the Parts Pouch upgrade: picks up parts), the top bin upgrades, the Radiant Gem's ritual.

## F. Gear (made at the anvil)
- **Parts Pouch** feeds the anvil and the Assembler.
- **Builder's Wand** (3x3 to 9x9, blocks from your inventory, bins or the Core), **Grapple** (the Voidstone one pulls mobs
  and items), **Tool Belt** (worn, 6 slots for anything, a key opens a wheel and the pick goes into your hotbar
  slot). **Cut:** Ember Satchel (Sophisticated Backpacks already smelts as you go).

## G. Working the world
- **Harvester** (9x9, any crop by tags, replants), **Tree Feller** (10x10 in front, about one tree every 30 s, any tree by
  tags, replants; logs, saplings, sticks, apples and some Sawdust go to its slots for item pipes), **Rancher** (15x15
  around it, one job about every 5 s: shears, milks into buckets, picks up eggs and drops; no breeding, Animal Feeding
  Trough does that), **Sprinkler** (9x9, water from a tank beside it or a Pump piped in; the water spins it, no shaft). The other three run on shaft power; one
  size each, no tiers; areas, speeds and "follow Serene Seasons" (on) in the config.
- **Weather Ward:** keeps AOF Weather and seasonal snow out of 1 chunk (3x3 and 5x5 at higher tiers), runs on Resonance,
  on/off switch, never loads chunks.

## H. Discovery
- Three abandoned workshops (Overworld, Nether, End) built like a real player would, with loot, rare blueprints and the old
  artificers' notes for the Journal. Rare press shapes found only there (for example the Clockwork Shape the Grapple and
  Tool Belt need; the Ember Satchel was cut). An Artificer villager working at the anvil.

## I. Decor and fun
- **Metal Cutter** (a stonecutter for metal): plate, riveted, cut and other variants for vanilla, our and other mods' metal
  blocks by tag.
- Grates (iron, copper, gold and ours, walkable, see-through), catwalks and railings in several kinds with catwalk stairs,
  Resonant Slate in many stonecutter variants, framed glass and lamps.
- **Telescope** (owner, 31 Dec): craftable, placed on its tripod; look through it at night to see constellations and
  shooting stars (details in batch 9). A broken one stands in the End workshop.
- Wall clock (real time or game time), Tool Rack, Rain Barrel, Music Box (carried; plays from the hotbar or hand; tunes
  swapped like a bundle), Sky Lanterns (dyeable, several sizes), Snow Globes (a set to collect), Kettle with 15 or more teas
  from any mod's plants, Mailbox (Bramble carries the post; a small Buddies change).

## J. Other mods
- Pack ties through KubeJS and mod ties inside the mod, as in the cross-mod map.

## K. Finishing
- Every existing texture and model redrawn, one family at a time, with previews.
- Every recipe reshaped like its item, with vanilla and other mods' items where logical.
- The Artificer's Journal rewritten, with the 3D hologram for every multiblock; JEI pages; config entries for every new system.
- Every cut block, item, file and test deleted; old saves: cut blocks drop their ingredients.

## M. To check before building
Each new name against the pack's jars (Supplementaries' clock and other look-alikes); pack-tie item ids (Create andesite
alloy and brass, Tinkers' seared bricks and cobalt, Twilight ironwood, Ars Source Gem, Iron's Arcane Essence, Mystical
Agriculture Prosperity Shard, Alex's Caves Scarlet Neodymium, Forbidden and Arcanus Arcane Crystal Dust, Deeper and Darker Heart
of the Deep, Aether Gravitite); Curios and Accessories belt slot; Paragliders' warm-air hook; Serene Seasons; Bountiful's
bounty data; Loot Integrations' format; AOF Weather's hooks for the Weather Ward; Bramble's courier code; old-save ids.

## N. Build order (each batch: checks, previews, board row, handoff to Main)
1. Power and connections (A).
2. Metals, Cinderite, ore processing, Sawmill and Pump (B).
3. Storage Bins and the Bin Controller (C).
4. Magic, the Core and the Quarry (D).
5. Voidstone (E).
6. Gear (F).
7. Working the world and the Weather Ward (G).
8. Discovery (H).
9. Decor and fun (I).
10. Other mods (J).
11. Art redo of everything already in the mod (K).
12. Journal, JEI, recipe shapes, quests (a request to Main), deleting cut files, final checks and handoff (K).
Then Main compiles, checks and installs; one play-through on the owner's PC, asked ahead.

## Who owns the files
`industry-mod/` is with Main (rows 217 and 233) until handed back; building starts then. The questbook, `overrides/kubejs`
and `buddies-mod` are Main's: quests, pack ties and the Bramble change go to Main as requests. `weather-mod` is Main's:
the Weather Ward reads its hooks only.

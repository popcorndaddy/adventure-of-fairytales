# Storage & Industry: Blueprints (spec, 24 Dec 2026)

> **Status:** IMPLEMENTED 25 Dec (not compiled; Duet, `claude/project-thread-wiqmxr`, package `com.aof.industry.blueprint`).
> PLAN APPROVED by the owner (24 Dec 03:26: "that is exactly what i wanted"); art and all 15 buildings approved 24-25 Dec
> (owner, 25 Dec: "Don't send any more previews. Just fix it and move on").

Brought back after the 19 Dec cut ("Create's schematics already do it"), because ours does what
Create can't: **the Rune Core builds a Blueprint for you, from your own storage.**

## Owner's words
- 24 Dec 03:19: "a blueprint table and crafting blueprints, and the ability to outline a structure and create a blueprint of it,
  and when placed in a blueprint table or another type of block, it shows an outline of the entire structure and on the blueprint
  and inside that block it shows what blocks you need and how many, obviously if its pre-built structure all of the interior
  decorations will be left out, like beds and stuff, everything except the lights and building blocks."
- 24 Dec 03:26: "at least 10-15 pre existing blueprints should exist, and can be crafted or found rarely throughout the world."
- Standing rules that apply: magic and medieval, never sci-fi; multiblock outlines stay until built and never place blocks for
  you (the Core's building is you asking it to, from your own items); art starts from the vanilla texture and is recoloured;
  journal and JEI wording like vanilla and the big mods; full but simple config.

## Where it sits in the progression
- **Chapter 8 (with the Assembler):** Blueprint Table, Blueprint Quill, Blank Blueprints, the crafted ready-made Blueprints, the
  Builder's Stake. You build by hand from the outline.
- **Chapter 13 (the Core reaches further):** a Stake inside an awake Rune Core's range is built by the Core from its storage.

## The pieces
1. **Blank Blueprint** (item). Shapeless: paper + lapis lazuli, makes 2 (a cheap, blue sheet, like a map from paper).
   Texture: vanilla `map.png` recoloured to blueprint blue.
2. **Blueprint Quill** (tool). Shaped like a quill over ink: feather, ink sac, iron nugget. Right-click a block for the first corner,
   another for the second; the box shows as an outline (same lines as the Quarry's area). Right-click the Blueprint Table with
   the quill and a Blank Blueprint in the table: it saves the box. Largest box 32 x 32 x 32 (config). Texture: vanilla `feather.png`
   recoloured, nib inked.
3. **Blueprint Table** (block). Shaped like a drafting desk (vanilla cartography table as the starting texture, recoloured to
   dark oak and blue paper). It holds one Blueprint and shows:
   - the structure's outline floating over the table, slowly turning (a small model of it);
   - the materials list on its screen: every block and how many, and beside each how many your storage within 16 blocks holds
     (the Core's whole storage once it's awake), green when you have enough;
   - three buttons: **Write** (a ready-made Blueprint onto a Blank, from the list of ones you can craft), **Copy** (any Blueprint
     you hold onto a Blank, found ones included), **Name** (rename it).
4. **Builder's Stake** (block, placed by using a Blueprint on the ground; owner kept it, 25 Dec). Holding a Blueprint shows the outline where you look;
   sneak-right-click turns it 90 degrees; right-click places a Stake at its corner holding the Blueprint. The outline stays on
   every block still missing (red where something else is in the way), like the Rune Core's. Break the Stake to get the
   Blueprint back and clear the outline. Right-click the Stake to see what's still missing.
5. **What a captured Blueprint keeps:** building blocks (anything solid and full, slabs, stairs, walls, fences, panes, doors,
   trapdoors, glass), and lights (torches, lanterns, glowstone, sea lanterns, candles, shroomlights, our Wisp Lanterns). It
   leaves out beds, chests and other storage, item frames, paintings, carpets, banners, flower pots, crops, plants, heads,
   armour stands, machines and anything with an inventory. Tag `aof_industry:blueprint_keep` and `aof_industry:blueprint_skip`
   let pack makers change it; config switch to keep storage blocks too.
6. **The Core builds it (Ch 13).** An awake Core with a Stake inside its range takes each missing block from storage and floats
   it out (the Flights trail) into its place, bottom layer first, 4 blocks a second (config). It only uses blocks it has, never
   breaks anything in the way, pauses when it runs out and goes on when they come in. The Stake and the Blueprint Table show
   what's missing; the Core's screen doesn't (owner, 25 Dec: "the core should just pull blocks out and build it for you"). Nothing is ever made from nothing.

## Ready-made Blueprints (15)
Owner, 24 Dec 03:27: "they dont have to be enormous structures, but they needs to be actual structures that work and are decent,
i mean people will be sending real material on them so they should at least do their job." So each one is modest (most fit in
about 11 x 11 and none past 21 across), and each must work: a door you can walk through, windows, a roof that keeps rain out,
lit inside so nothing spawns, floors and stairs you can use, and room for what it's named for (the Blacksmith's Workshop's forge corner, the
Barn's chests, the Mill House's wheel spot). Each building's size and material cost goes in its preview.
Owner, 25 Dec: every block must be placeable the way a player places it, nothing floating or unattached, full chimneys tied
into the roof, matching windows, no doors to nowhere, lanterns for light, and a stair step up to every entrance.
tools/industry_art/blueprints/check.py checks all of this and every building must pass it before a preview goes out.
Owner, 24 Dec 03:36: "these should actually looks nice, use more than one or two blocks per building color, make some beautiful
structures that have color and texture and depth, look up a bunch of our mods structures for heavy referencing." So each is
designed from the pack's structure mods first (studied side by side), with a full palette: stone mixes, timber frames, trims,
stairs, slabs and walls for depth, roofs with overhangs, and a lit, finished look.

Owner, 24 Dec 03:35: no Rune Core, Arcane Quarry or Rune Table Blueprints (each already shows its own build outline; the Rune
Table gets one like the Core's), and no Wall and Gatehouse ("doesnt seem like an actual building"). In their place:

Crafted at the table (Write) from a Blank Blueprint, from Chapter 8:
1. **Settler's Cottage** (one room, oak and cobblestone)
2. **Family House** (at least three rooms: a bedroom, a kitchen and a proper storage room)
3. **Artificer's Workshop** (stone and timber, room for the Ch 1-6 machines)
4. **Storage Barn** (spruce barn with a loft)
5. **Watchtower** (stone, three floors, lantern on top)
6. **Blacksmith's Workshop** (open forge front, chimney, a 2 x 2 water trough that refills itself; Colten renamed it from Smithy, 25 Dec)
7. **Mill House** (waterside, with the Water Wheel's spot marked)
8. **Stone Bridge** (one arch, 12 long)
9. **Greenhouse** (glass, for bees and plants: room for hives and flower beds)
10. **Farm Plot** (four 9 x 9 plots, each with one water block in the middle so every block of the plot is watered, paths
    between them, a fence round it all with lanterns; 21 x 21)
11. **Dock** (a wooden dock over water with 3 boats moored at it; the boats count as part of the build: by hand you set them at
    the marked spots, and the Core sets them from boat items in storage)

Found only, rarely, in chests (never crafted; copy them at the table once you have one):
12. **Wizard's Tower** (village, ruined portal and stronghold library chests)
13. **Great Hall** (woodland mansion and bastion chests)
14. **Castle Keep** (stronghold and ancient city chests)
15. **Hilltop Chapel** (village and pillager outpost chests)
Chance about 4% per chest (config), added by a loot modifier, one Blueprint per chest at most.

Ready-made Blueprints are written by hand, so they also hold what makes them work (farmland and water in the Farm Plot, water
under the Dock); like captured ones they leave out beds, chests and decorations, but keep the spaces for them.

Each ready-made Blueprint is a data file (`data/aof_industry/recipes/blueprints/<name>.json`, recipe type
`aof_industry:blueprint`: size, palette, run-length cells, boats; written by `tools/industry_art/blueprints/export.py`, whose
header gives the format), so pack makers can add their own. They are recipes only so they reach every client: the table's Write
list and JEI's Blueprints category read them there.

## Config (`aof_industry-server.toml`, new `[blueprints]`)
`largestBox` 32, `storageRange` 16, `coreBuildsPerSecond` 4, `foundChance` 0.04, `keepStorageBlocks` false, `coreBuilds` true.

## Previews to draw before building
Blueprint, Quill, Table and Stake icons and models (from vanilla textures); the table's screen; the outline in the world; each of
the 11 buildings and 4 found ones, rendered from their data files.

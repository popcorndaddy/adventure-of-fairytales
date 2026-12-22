# Chapter 9, "Something Hums": proposal (Duet, 22 Dec 2026, for the owner's OK)

> **Status:** APPROVED (owner, 22 Dec) and IMPLEMENTED on claude/project-thread-wiqmxr, not compiled yet. Owner's changes: the
Monocle became Inspector's Spectacles (round wire glasses); its lens needs a Resonance Shard; the shard and compass are recolours of
vanilla's amethyst shard and recovery compass; pockets are round, like geodes. From the v2 spec (§2 Ch 9 and "Finding and using Resonance"): the Resonance Compass,
Resonance pockets and shards, the Inspector's Monocle, and the Portable Crate.

## The player's moment
You craft a compass that doesn't point north. Underground it starts to tick softly in your hand, faster as you close in, until
you break into a hidden pocket where the walls are dark slate veined with violet and pale crystals stand in clusters. You mine
the ripe ones and leave the rest to grow back. The pocket is yours for good: it never runs out.

## 1. Resonance pockets (worldgen, data plus two small block classes)
- **Shape:** built on vanilla's geode feature with our own blocks, so it generates as reliably as amethyst geodes:
  an outer shell of **Resonant Slate** (dark slate with faint violet veins), a thin inner lining, and a core of **Singing Stone**
  (the budding block) with crystals on its faces.
- **Crystals grow in three stages:** sliver, bloom, cluster. Only a full cluster drops **Resonance Shards** (2 to 4, Fortune
  helps). Singing Stone never stops growing them and can't be picked up, even with Silk Touch (as budding amethyst), so a
  pocket never drains, as the spec says.
- **Look apart from amethyst:** long thin prisms, a pale moonlight core with violet edges, a faint light (level 4) and a few
  motes drifting off the clusters. No chime when walked on, so pockets are silent without the compass.
- **Where and how often:** Overworld caves, y -50 to 20, about one per 25 chunks (geodes are one per 24), so there's usually one
  within the compass's 6-chunk reach. Deeper pockets are a little larger. All numbers in the config.
- **A reason to find more than one (my suggestion):** about one large pocket in five has an **Echo Bloom** at its heart, a single
  big crystal that drops a **Resonant Heart**. Later chapters need a few (the Rune Core's pylons in Ch 13), which turns pocket
  hunting into a real expedition instead of a one-time find.

## 2. Resonance Compass
- Points to the nearest pocket within 6 chunks, like a lodestone compass. It knows where pockets are because Singing Stone is
  registered as a point of interest (the way villages track beds and bells), so it's cheap and needs no saved list.
- The hum: only while the compass is in your hand or hotbar, a short soft chime that pulses from every 2 seconds at the edge of
  range to several times a second when you're on top of it, rising a little in pitch. Out of range the needle spins slowly.
- Recipe idea: a compass, a Moonsilver ingot (Ch 3 ore) and an amethyst shard, so it needs no Resonance to make.

## 3. Inspector's Monocle
Jade already says what a block is. The Monocle shows the workshop's hidden workings while you wear it (head slot, or a Curios
slot if Curios is installed):
- **Your network:** a faint violet outline on every chest, bridge and machine joined to your Assembler, through walls within
  16 blocks, so you can see what it reaches and what it doesn't.
- **Flow:** small arrows along belts, pipe ends and Transfer Arms showing which way items go, and what an Item Filter takes.
- **Machine readouts:** look at a machine for its status in plain words (Working, No fuel, Output full), its progress and speed.
- **Pockets:** look at Singing Stone for how many clusters are ripe and how long the next one takes. From Ch 10 it shows
  Resonance in cells and phials; from Ch 11, a machine's sigils.

## 4. Portable Crate: cut (my suggestion)
The crates were removed on 21 Dec (owner: Leafy's crate is "strictly for leafy"), and the pack's backpacks already carry a haul
home. A portable crate with nothing else to belong to would be a leftover. If you want something here instead, a sturdy
**Shard Satchel** for pocket trips is an option, but I'd leave the chapter without it.

## Build order once approved
Art previews first (pocket blocks and crystals, compass, monocle, each against vanilla amethyst and lodestone compass), then
worldgen and blocks, compass, monocle; unit tests for the hum timing and the growth rules; bench tests for generation, growth,
drops and the compass target; journal page later with the Journal pass.

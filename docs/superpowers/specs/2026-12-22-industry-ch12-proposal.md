# Chapter 12, "Floating Items": proposal (Duet, 22 Dec 2026, for the owner's OK)

> **Status:** PROPOSED 22 Dec. Nothing built or drawn yet. From the v2 spec (§2 Ch 12 and §4's Flow sigil): the Arcane Anchor, the
> Flow sigil, the Runesteel Wrench and the Wisp Lantern. Two changes suggested below (cut Flow; the Lantern becomes a relay).

## The player's moment
You put an Arcane Anchor on a chest full of raw ore and another on your smelter, click one then the other with the Runesteel Wrench,
and a faint teal line joins them. A second later the chest's anchor ring spins up, a handful of ore lifts out of the chest and
drifts across the room, turning slowly, and sinks into the smelter. No belts, no pipes, no hands. Later the ingots float back to a
storage chest on the far side of the base, stopping to circle the Wisp Lanterns that light the way.

## What already moves items, so Chapter 12 doesn't repeat it
- Conveyors, pipes and the Transfer Arm move items between touching or nearby blocks.
- The Reach sigil (Ch 11) pulls what a machine needs from storage within 8 blocks.
- Chapter 12's own job is **sending items far and on purpose**: from any container to any other, across a base, sorted in the air.

## 1. Arcane Anchor
- **What it is:** a small block you put on the top or side of any container, ours or another mod's (vanilla chests and barrels,
  Sophisticated Storage, Create vaults, Productive Bees hives, our crates and machines). A brass collar with a Runesteel ring
  floating over it and a teal crystal heart.
- **Sending:** every second, a linked anchor lifts up to 8 items out of the block it sits on and sends them to the anchor it's
  linked to, which puts them into its own block. On one of our machines it only takes finished results, never ingredients or fuel.
  If the target has no room, nothing is sent (nothing ever drops on the floor).
- **Several links:** an anchor can send to up to 4 anchors, taking turns, and receive from any number.
- **Sorting in the air:** right-click an anchor with an Item Filter to put it in. A receiving anchor with a filter only accepts what
  the filter allows, and the sender skips it for anything else. So one chest's anchor can send ore to the smelter, wood to the
  sawmill and everything else to storage.
- **Range:** 32 blocks a link (setting). No screen.

## 2. Runesteel Wrench (the Artificer's Wrench, grown up)
- Made at the Rune Table: Artificer's Wrench in the centre, 2 Runesteel and an Ender Pearl on the pedestals.
- Does everything the old wrench does (face settings, turning blocks), and **links**: sneak-use one anchor or lantern, then use
  another to link the first to the second. Use the same pair again to unlink.
- While you hold it, every link nearby shows as a faint teal arc with small beads moving along it in the direction items go.

## 3. Wisp Lantern: suggested as a relay and a light
- The spec had it pausing and resuming machines on conditions. That overlaps redstone and our wrench's face settings, and nobody
  would build it for that, so I'd suggest something you'd actually want:
- **A relay:** link anchor to lantern to lantern to anchor to go further than 32 blocks. Items reaching a lantern slow down, circle
  its wisp once and go on.
- **A light:** light level 15, hangs from a ceiling or stands like a vanilla lantern. The wisp inside drifts lazily, and flares
  when items pass through, so your item routes show up across the base at night.
- Crafted: emberbrass ingot on top, glass at the sides, a Resonance Shard in the middle, an iron plate below (shaped like a lantern).

## 4. The Flow sigil: suggested cut
- Flow would send a machine's finished items to an anchor within 32 blocks. An anchor on the machine already does exactly that, and
  works on every container, so the sigil would be a second way to do one thing. I'd cut it (sigils stay Kindling, Reach, Glean, and
  Binding in Chapter 13).

## 5. Cost and where it comes from
- **Arcane Anchor ×4:** Rune Table: Runesteel in the centre, a Shulker Shell and 2 Resonance Shards on the pedestals, 1,500 Resonance.
  The shell is what lets things float (approved progression, §10: the End). So anchors are an after-the-End reward, which fits a
  late chapter.
- **Wisp Lantern:** crafting, above.

## 6. Motion (to be planned beat by beat under `docs/animation-directive.md`, previewed before building)
- **The hop:** the Assembler's approved floating-item motion: lift with a small overshoot, aim, drift on an arc turning slowly, settle,
  sink in. The sending anchor's ring speeds up as the item lifts and eases back; the receiving ring gives a small dip as it catches it.
- **Through a lantern:** the item slows into one easy circle round the wisp, the wisp brightens, and the item leaves on the next arc.
- **Anchor at rest:** the ring floats a pixel up and down and turns slowly; the crystal glows softly.

## 7. Previews I'd draw once you OK the plan
1. The Anchor on a chest and on a Hearth Smelter, beside vanilla's lantern and a Create item vault for scale.
2. The Wisp Lantern hanging and standing, lit and in the dark.
3. The Runesteel Wrench next to the old wrench.
4. A strip of frames: ore lifting from a chest, passing a lantern, sinking into a smelter, with the link arcs shown.

## Settings
`[anchors]`: link range (32), items a send (8), ticks between sends (20), links an anchor can send to (4).

## Tests
- Rules (no Minecraft): the hop and the lantern circle have no jumps; round-robin and filter choice.
- In game: ore goes chest to smelter; a filtered receiver is skipped; a full target stops sending; anchors on our machines only take
  results; a lantern relays past 32 blocks; breaking a target drops what's in the air at it.

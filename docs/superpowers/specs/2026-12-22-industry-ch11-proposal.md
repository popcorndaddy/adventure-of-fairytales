# Chapter 11, "The Rune Table": proposal (Duet, 22 Dec 2026, for the owner's OK)

> **Status:** PROPOSED. Nothing built yet. From the v2 spec (§2 Ch 11 and §4 "Sigils and the Rune Table"): Runesteel, the Rune
Table and its ceremony, Blank Sigils, and the first four sigils (Kindling, Reach, Ward, Quiet).

## The player's moment
You set ingredients on the pedestals around the Rune Table, lay a Blank Sigil on it and strike it with your hammer. The stone ring
lifts and turns, its glyphs light one by one, the ingredients leave the pedestals as coloured ribbons and spiral in, and the sigil's
glyph is drawn in the air in lines of light. A chime, a flash, a thud as the ring settles, and the finished sigil hangs there,
turning, until you take it. Then you press it onto your oldest Hearth Smelter and it learns to run on Resonance.

## 1. Rune Table: a small built multiblock (my suggestion, per your multiblock rule for the magic side)
- **The table** (one block): engraved deep green-black stone, a brass rim and a stone ring of glyphs that floats a hand's width up
  during the ceremony. You lay the centre item on it.
- **Up to four Rune Pedestals** on the diagonals, two blocks out: carved stone posts the ingredients float above (one each). Recipes
  use 1 to 4 ingredients, so a first sigil needs only a pedestal or two. The journal's eye icon shows the layout as a hologram.
- **Strike** the table with any of our hammers, or give it a redstone pulse. Hoppers can fill the pedestals and take the result.
- No screen.

## 2. Runesteel and Blank Sigils
- **Runesteel ingot:** made at the Rune Table: a steel ingot in the centre and a full Resonance Phial on a pedestal (the Phial comes
  back empty). It's the chapter's first ceremony, so you learn the table on something simple. Melts in Tinkers' smeltery like our other
  metals (optional).
- **Blank Sigil:** a Runesteel ingot in the centre and a Resonance Shard on a pedestal makes **two**.

## 3. Sigils (the spec's rule: upgrades change numbers, sigils add a behaviour)
- **Binding:** hold a sigil and sneak-right-click a face of one of our machines: the glyph draws itself onto that face in light (about
  a second) and stays as a soft glowing mark. Sneak-right-click with an empty hand takes the last one off, whole. Nothing is lost.
- **Slots:** by tier: base 1, Iron-bound 2, Emberbrass 3, Moonsilver 4 (Awakened 5 in Ch 13). Machines without tiers (the
  Assembler, Mixing Vat, Reclaimer, Sorting Station, Transfer Arm, Extractor, Attuner) get 2.
- **Kindling** (ember orange): runs the machine on Resonance from Cells within 8 blocks instead of fuel. 2 Resonance per tick of
  burning, so a piece of coal is worth 3,200 Resonance. A pocket with 8 stones feeds about two busy machines for good.
- **Reach** (sky blue): **changed, because the crates it fed from are gone.** It joins the machine to an Assembler's network from up to
  8 blocks away, without touching storage or a bridge, so you can lay out a workshop the way you like.
- **Ward** (pale gold): explosions, mobs and other players can't break the block or take from it. Owner and team only.
- **Quiet** (soft grey): no sounds or particles from the block. It's cosmetic, so it's the cheapest sigil.
- **What you see:** the glowing marks on the block; the Spectacles and Jade list them; the Wrench shows free slots.
- **How it's kept:** sigils are stored per world against the block's position (not inside each machine), so every machine of ours takes
  them without changing each one, and they come off cleanly if the block is broken (they drop as items).

## 4. Costs (each recipe also needs a Resonance Phial on a pedestal, which comes back empty)
- Kindling: Blank Sigil + Ember Charge + Blaze Powder.
- Reach: Blank Sigil + Moonsilver Wire + Ender Pearl.
- Ward: Blank Sigil + Obsidian + a Shield (or Iron's Arcane Essence instead of the Shield).
- Quiet: Blank Sigil + Wool.
- **Iron's Spells (optional):** a Blank Runestone can stand in for a Blank Sigil, and Arcane Essence for the rarer ingredient.

## 5. My opinions
- **Quiet is weak as a sigil,** since it spends a slot on comfort. I'd keep it cheap rather than cut it: people with big workshops
  want it.
- **The ceremony is the chapter's centrepiece,** so I'll plan it beat by beat under the animation directive and send it to you as
  frames and a short animation before building it, as the spec asks.

## Build order once approved
Art first: Runesteel ingot, Blank Sigil and the four sigils' glyphs, the Rune Table and pedestals; then the ceremony as frames. Then
the table and its recipes, binding and the four sigils, Iron's link; unit tests for slots, Kindling's draw and recipe matching; bench
tests for a ceremony, binding and removing, Kindling running a smelter, Ward against an explosion.

# Chapter 11, "The Rune Table": proposal (Duet, 22 Dec 2026, for the owner's OK)

> **Status:** IMPLEMENTED 22 Dec 23:30 by Duet (owner's "Build it" for Kindling, Reach and Glean), not compiled; see the handoff's newest section. Earlier: revised 22 Dec (sigils, Runesteel, Extractor fixes; Phial cut, Ward and Quiet cut). From the v2 spec (§2 Ch 11 and §4 "Sigils and the Rune Table"): Runesteel, the Rune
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

## 3. Sigils, revised 22 Dec after the owner's note ("make sure the sigils have purpose and aren't merely upgrades, they should
have some true benefits since it's so late game")
- **Binding and slots** stay as above: sneak-right-click to bind, empty hand to take the last one off whole; slots by tier (base 1,
  Iron-bound 2, Emberbrass 3, Moonsilver 4, Awakened 5); machines without tiers get 2. Kept per world against the block's position.
- **Kindling** (ember orange): runs the machine on Resonance from Cells within 8 blocks (or the Core) instead of fuel, with no
  warm-up. **On an Ember Boiler it runs the whole heat network on Resonance,** so one kindled boiler frees a workshop from coal for
  good. 2 Resonance per tick of burning.
- **Reach** (sky blue): the machine **fetches its own inputs** from any storage within 8 blocks (chests, our crates, Sophisticated
  Storage, other machines' outputs), and you see the items drift across to it. With Flow (Ch 12) sending results out, a machine needs
  no belts, arms or hoppers at all. (Joining an Assembler's network from a distance comes with it.)
- **Ward** (pale gold): the machine **and every block of ours within 4 blocks** can't be broken by explosions, mobs or other players
  (owner and team only), and **hostile mobs can't spawn within 16 blocks.** One Ward makes a workshop creeper-proof.
- **Glean** (experience green, **proposed in place of Quiet**): the machine keeps the experience its work makes (what a furnace would
  give, and a little for crushing and alloying) and stores up to 30 levels. Right-click to take it, or it fills glass bottles into
  Bottles o' Enchanting. Ties the workshop to enchanting and the Deep Dark.
- **Quiet becomes a free Wrench toggle** (sneak-right-click with the Wrench silences a block), so nobody spends a late-game slot on
  comfort.

## 4. Costs (each ceremony also draws Resonance from a Cell within 6 blocks of the table; late-game ingredients on purpose)
(Owner, 22 Dec: the Resonance Phial is cut, since a Cell already carries Resonance and keeps it when broken.)
- Kindling: Blank Sigil + Ember Charge + Blaze Rod.
- Reach: Blank Sigil + Moonsilver Wire + Eye of Ender.
- Ward: Blank Sigil + Crying Obsidian + Shulker Shell.
- Glean: Blank Sigil + Sculk Catalyst + Bottle o' Enchanting.
- **Iron's Spells (optional):** a Blank Runestone can stand in for a Blank Sigil, and Arcane Essence for the rarer ingredient.

## 4a. Runesteel art (owner, 22 Dec)
Glowing violet cracks through the bar, pulsing slowly (tools/industry_art/runes/items.py).

## 4b. Extractor fixes found while drawing it at work (Ch 10, proposed)
- The firebox fire shows only while it burns (it glowed even when cold): a cold door in the block model, the fire as
  resonance_extractor_fire drawn when lit=true.
- The belly shows how full the tank is, in eighths (resonance_extractor_level_1..8), like the Cells; it was a fixed amount.
- Faint violet motes drift from each Singing Stone it counts into the tap, so you can see which stones are in range.
The art script (tools/industry_art/resonance/machines.py) has the first two; the block assets are regenerated once approved.

## 5. My opinions
- **Quiet is weak as a sigil,** since it spends a slot on comfort. I'd keep it cheap rather than cut it: people with big workshops
  want it.
- **The ceremony is the chapter's centrepiece,** so I'll plan it beat by beat under the animation directive and send it to you as
  frames and a short animation before building it, as the spec asks.

## Build order once approved
Art first: Runesteel ingot, Blank Sigil and the four sigils' glyphs, the Rune Table and pedestals; then the ceremony as frames. Then
the table and its recipes, binding and the four sigils, Iron's link; unit tests for slots, Kindling's draw and recipe matching; bench
tests for a ceremony, binding and removing, Kindling running a smelter, Ward against an explosion.

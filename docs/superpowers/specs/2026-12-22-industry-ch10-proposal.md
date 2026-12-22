# Chapter 10, "Holding the Hum": proposal (Duet, 22 Dec 2026, for the owner's OK)

> **Status:** APPROVED (owner, 22 Dec 09:02, with both suggestions: the Phial restores Iron's mana; Moonsilver channels dropped). IMPLEMENTED on claude/project-thread-wiqmxr, not compiled. Art approved: liquid and
Phial; Cell in iron and brass (owner's pick of three). The Extractor burns furnace fuel only (no Ember Boiler heat: pockets are far
from boilers). Cells don't pass to other Cells yet; the Attuner sends to the nearest stack with room. From the v2 spec (§2 Ch 10 and "Finding and using Resonance"): Resonance Extractor, Raw
Resonance, Resonance Attuner, Resonance Cell and Phial, streams of light between Resonance blocks, no pipes.
>
> **22 Dec, owner:** the Resonance Phial is cut (a Cell carries Resonance and keeps it when broken; Iron's has its own mana potions). The Extractor and Attuner were redesigned and rebuilt the same day (crystals feed the Extractor, drained geodes stay dead, the Attuner is three blocks); see the handoff's 19:55 section.

## The player's moment
You set an Extractor into the wall of your pocket and light it. It drinks from the Singing Stones and fills with glowing Raw
Resonance. Back home you pour it into the Attuner: the liquid swirls, brightens, and leaves as a ribbon of light that drifts
through the air into your Cells, which fill up like jars of moonlight.

## 1. Raw Resonance (a liquid)
- A glowing pale-cyan liquid with a slow shimmer, light level 10, a bucket of its own. Two ways to get it, as the spec says:
  the Extractor, or melting shards (one shard = 100 mB) in the Attuner. With Tinkers' installed, shards also melt in the
  smeltery (optional, never needed).
- Our Molten metals register only with Tinkers; Raw Resonance always registers, since the chapter needs it.

## 2. Resonance Extractor (one block, no screen)
- Placed touching a Singing Stone, inside a pocket. It burns any furnace fuel (or takes Ember Boiler heat) and draws Raw
  Resonance: 1 mB a second for each Singing Stone within 6 blocks, up to 12 stones. A pocket with 8 stones fills a bucket in about
  2 minutes. One Extractor per pocket: a second one in range stays dark and says why (readout and Jade).
- **It keeps its tank (8 buckets) when you break it,** like a shulker box. Pockets are deep and far from home, so you carry the
  full Extractor back, or empty it into buckets, or run Create's or another mod's pipes from it.
- Look (to preview): a brass and dark-iron tap driven into the stone, a glass belly that fills and glows, a small firebox.

## 3. Resonance Attuner (one block, no screen)
- Pour Raw Resonance in (bucket, or any mod's pipe), or drop shards in. It turns it into **Resonance**, the energy the Rune
  Table, sigils and the Core use from Ch 11 on: 1 mB of Raw makes 10 Resonance, at 200 Resonance a second. No fuel: attuning is
  the crystal's own song, and the Extractor already cost fuel.
- The hands-on moment: the liquid swirls up in its glass dome and leaves as light.

## 4. Resonance Cells and Phials
- **Cell** (one block): stores 50,000 Resonance. Shown as a jar of light that fills in 8 steps. Stack Cells and they
  share their charge, like the old depot crates.
- **Phial** (item): carries 1,000. Fill it by right-clicking a Cell or the Attuner; later chapters spend it.
- **Streams of light, no pipes:** the Attuner sends to the nearest Cell with room within 12 blocks, as a visible drifting ribbon;
  Cells pass to Cells the same way. You see where your Resonance goes.

## 5. Things I'd change or add (your call)
- **Resonance has no use until Ch 11.** That's a whole chapter of filling jars with nothing to spend them on. My suggestion: a
  **Phial restores mana** for Iron's Spells (a full Phial gives back a third of your mana, with a short cooldown), and the
  Spectacles show Resonance in Cells. It ties the workshop into the pack's magic right away. Ars Nouveau's Source stays
  separate, as the spec says.
- **Moonsilver channels (the spec's Ch 10 storage step) no longer exist:** they were linked crates, and the crates were removed on
  21 Dec. I'd drop that row; the Assembler network and, later, the Rune Core already cover storage at a distance.
- **Moonsilver tiers** are already in the mod (✔ in the spec), so nothing to do there.

## Build order once approved
Art previews first (liquid, bucket, Extractor, Attuner, Cell, Phial, the light stream), then the blocks, the fluid, the
streams, the Iron's Spells link; unit tests for rates, sharing and the stream choice; bench tests for extraction, attuning,
carrying the Extractor and filling a Phial. Journal page later with the Journal pass.

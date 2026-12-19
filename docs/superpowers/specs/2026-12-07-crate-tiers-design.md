# Sorting Crate tiers, Moonsilver channels and the Stamp (design)

> **Status (16 Dec 2026):** APPROVED 7 Dec (owner's words above). IMPLEMENTED and RELEASED in Industry (bench crate_tiers 29, crate_channel 11, stamp 12). Revised where `2026-12-13-storage-industry-redesign.md` speaks (the crate grows through five tiers there). Not VERIFIED IN-GAME.

Date: 2026-12-07. Status: approved by the user in conversation (tiers "the direction is good"; fork "looks great";
stamp and ink "great system"). Part of AOF: Storage and Industry. Standard: `docs/creative-directive.md`.
Art: `tools/industry_art/v5/crate_tiers.py`, `crate_items.py` (previews approved).

## Why

Big storage rooms need a crate that is handy (by the door, by a farm) while Leafy works among the chests, and players
want a reason to invest in their crate. Tiers that only add rows would be a grind; each tier changes how the crate is
used. Players also need a way to keep Leafy out of chests that hold things for a purpose.

## Crate tiers

| Tier | Inbox + unsure | Upgrade slots | What it adds |
|---|---|---|---|
| Wooden (today) | 45 + 9 | 1 | Inbox, unsure row, backpack pour |
| Iron-bound | 72 + 9 | 2 | **Depot**: when its inbox is full, items spill into a touching Iron-bound-or-better crate (chains of up to 16) |
| Emberbrass | 99 + 9 | 3 | **Gatherer**: pulls dropped items within 4 blocks into the inbox |
| Moonsilver | 126 + 9 | 4 | **Channels**: crates on the same channel share one inventory (see below) |

- **Crafting, Mekanism-style (user):** each tier is crafted in a crafting table with the previous tier's crate in the
  centre, ringed by that tier's metal plus vanilla ingredients. No upgrade kits (scrapped by the user).
  - Iron-bound: Wooden crate, 4 iron plates, 2 iron ingots, 1 barrel, 1 iron block.
  - Emberbrass: Iron-bound crate, 4 Emberbrass plates, 2 Emberbrass gears, 1 hopper, 1 Emberbrass ingot.
  - Moonsilver: Emberbrass crate, 4 Moonsilver plates, 2 springs, 2 ender pearls.
  - The crafted crate keeps the old crate's upgrades, channel and settings. Items spill when a crate is broken, as now
    (no shulker-style carry: huge item NBT corrupts chunks and kicks players on servers).
- **Upgrades** (side panel, same look as the machines): the machines' **Speed** upgrade (the same item, user) makes
  backpack pour, depot spill and gathering 1.5x faster each; **Reach** (new) widens the gatherer by 4 blocks each.
  Both max 4; total slots per tier as in the table.
- Existing Wooden crates in worlds stay Wooden and keep their contents.

## Moonsilver channels and the Tuning Fork

- **Tuning Fork** (Moonsilver ingots + amethyst shard). Each of its two prongs takes a dye colour: fork + dye in a
  crafting grid dyes the next undyed prong; fork + water bucket clears both. 16 x 16 = 256 channels; red/blue and
  blue/red differ.
- Use a dyed fork on a Moonsilver crate to put it on that channel. All Moonsilver crates on the same channel (same
  owner, same dimension) share one inventory, like Ender Storage. A crate must be empty to change channel ("Empty the
  crate first"). Sneak-use with the fork takes it off its channel.
- The two colours show as two small gems on corners of the lid; Jade shows "Channel: Red / Blue".
- Channels belong to the player who tuned the crate.

## The Stamp and ink (in the Buddies mod, works without Industry)

- **Stamp**: a wooden hand-stamp. Tooltip: "Stamp a chest or container so Leafy leaves it alone. Sneak-use to remove the mark."
- **Ink**: ink sac + any dye = a jar of ink in that colour (16). Ink + glow ink sac = glow ink (the mark glows in the dark).
- Stamp + ink in a crafting grid = an inked stamp in that colour, holding 64 stamps (a bar like durability). Re-ink any
  time to refill or change colour. A dry stamp does nothing ("The stamp is dry").
- Using an inked stamp on any container (vanilla or modded) puts a 5x5 round mark centred on the pixel clicked, snapped
  to the 16x16 grid, on that face. One mark per container: stamping again moves it; sneak-use removes it (no ink used).
  Breaking the container removes it. On chests the mark sits on the chest's real surface (its shape, not the full block).
  A mark on a chest lid does not lift with the lid (accepted).
- Every colour means the same thing; colours are for the player's own colour-coding. Leafy never takes from or puts
  into a stamped container.

## Hearth Smelter tiers (user: "the same tier system with the furnace", Mekanism-style)

| Tier | Lanes | Upgrade slots | Crafted from (centre + ring) |
|---|---|---|---|
| Hearth Smelter (today) | 1 | 2 | as now |
| Iron-bound | 3 | 3 | Hearth Smelter + 4 iron plates, 2 iron ingots, blast furnace, iron block |
| Emberbrass | 5 | 4 | Iron-bound + 4 Emberbrass plates, 2 Emberbrass gears, 2 ember dust |
| Moonsilver | 7 | 4 | Emberbrass + 4 Moonsilver plates, 2 springs, 2 ender pearls |

- Tiers replace the Parallel upgrade, which is removed outright (user: not yet in anyone's hands). Upgrade slots take
  Speed, Efficiency and Output. Crafting a tier keeps the upgrades; contents drop when broken, as now.
- Each tier wears its trim (iron straps, emberbrass glow, moonsilver inlay) on the existing smelter; previewed first.

## Mechanical Press tiers (user: "do the mechanical press the same way")

| Tier | Items per stroke | Crafted from (centre + ring) |
|---|---|---|
| Mechanical Press (today) | 1 | as now |
| Iron-bound | 3 | Press + 4 iron plates, 2 iron ingots, piston, iron block |
| Emberbrass | 5 | Iron-bound + 4 Emberbrass plates, 2 Emberbrass gears, 2 ember dust |
| Moonsilver | 7 | Emberbrass + 4 Moonsilver plates, 2 springs, 2 ender pearls |

- One stroke runs the recipe up to N times if inputs, die wear and output room allow; dies wear per item; fuel per
  stroke scales with items pressed (no free work). Upgrade slots (Speed, Efficiency, Auto-output) unchanged.
- Crafting keeps upgrades and the die; contents drop when broken. Tier trims as the smelter, previewed first.

## Leafy

- Chest search range 32 blocks across, 10 up or down (was 16 and 6).
- Show him a crate: use his staff on a crate and your tamed Leafys within 32 blocks remember it. He uses it from
  anywhere in loaded chunks in the same dimension, so the crate need not be near the chests.

## Look

Approved previews: the four tiers as one family (iron straps; emberbrass funnel top and glowing lock; moonsilver trim
with a moon on the lid and two channel gems), the two-pronged fork with a long handle and amethyst pommel, the wooden
stamp with a coloured pad, corked ink jars per colour, the 5x5 mark.

## Non-goals and anti-goals

Non-goals: cross-dimension channels, item filters, Verdant crystal tiers. Anti-goals: tiers that are only bigger
numbers; anything that duplicates items; breaking crates already in worlds; a keep-out mark that looks like a trapped
chest (no red-latch look, buckle stays vanilla).

## Approaches considered

| | Approach | Trade-off |
|---|---|---|
| **A (picked)** | Each tier adds capacity plus one new behaviour | More to build, but every tier is a reason to progress |
| B | Capacity-only tiers | Simple, but a grind with no new play |
| C | Leafy searches a huge radius for crates | No setup, but costly scans and still misses far crates |

Tier upgrade by in-place kits was dropped for Mekanism-style crafting (user). A ribbon and then a buckle colour for the
keep-out mark were dropped for the Stamp (user).

## Left to the builder

Screen layout (9 columns, 6 visible inbox rows with a scrollbar, unsure row fixed below), gatherer tick rate, exact
recipe shapes, sound and particle details.

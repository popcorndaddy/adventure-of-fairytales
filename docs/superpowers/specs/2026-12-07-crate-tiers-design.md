# Sorting Crate tiers (design)

Date: 2026-12-07. Status: direction approved by the user ("the direction is good"); details below are the plan.
Part of AOF: Storage and Industry. Standard: `docs/creative-directive.md`.

## Why

Big storage rooms need a crate that is handy (by the door, by a farm) while Leafy works among the chests, and players
want a reason to invest in their crate. Tiers that only add rows would be a grind; each tier must change how the crate
is used.

## Player experience

| Tier | Holds (inbox + unsure) | Upgrade slots | What it adds | Kit (vanilla + ours) |
|---|---|---|---|---|
| Wooden (today) | 45 + 9 | 1 | Inbox, unsure row, backpack pour and drain | crafted: chest, planks, leaves |
| Iron-bound | 72 + 9 | 2 | **Depot**: touching Iron-bound or better crates act as one; a full inbox spills into the neighbour; unsure rows shared | iron plates, a barrel, iron ingots |
| Emberbrass | 99 + 9 | 3 | **Gatherer**: pulls dropped items within 4 blocks into the inbox | Emberbrass plates and gears, a hopper |
| Moonsilver | 126 + 9 | 4 | **Attuned pair**: bind two Moonsilver crates with a Moonsilver Tuning Fork; what goes into one arrives in the other, any distance in the same dimension (loaded chunks) | Moonsilver plates and springs, an ender pearl |

- Kits upgrade a crate in place (right-click), contents kept; each kit fits only the tier below, so every tier is earned.
- Upgrades in the crate's side panel: the machines' **Speed** upgrade (one item for both; user) speeds intake, drain and
  gathering 1.5x each; **Reach** (new) widens the gatherer by 4 blocks each (max 4).
- **Moonsilver Tuning Fork** (Moonsilver ingot + amethyst shard: amethyst rings, so it attunes): sneak-use on one crate,
  then the other; the pair shimmers when items cross.
- **Leafy**: chest range 32 (10 up or down). Show him a crate with his staff and he remembers it from anywhere in loaded
  chunks, so the crate no longer needs to be near the chests.

## Look

Each tier visibly reinforces the same crate: Wooden (leaves and planks) → iron straps and corner brackets → a glowing
Emberbrass lock plate → Moonsilver inlay that twinkles like the ore. Readable at a glance; one family, not four
unrelated chests. Screens: vanilla gray, wider grids for bigger tiers, sized to fit a 320 x 240 scaled screen.

## Non-goals

Cross-dimension attunement, item filters, Verdant crystal tiers (project 3).

## Anti-goals

Tiers that are only bigger numbers; a crate that replaces chests outright; anything that duplicates items; breaking
crates already in worlds (they stay Wooden).

## Approaches considered

| | Approach | Trade-off |
|---|---|---|
| **A (picked)** | Each tier adds capacity plus one new behaviour | More to build, but every tier is a reason to progress |
| B | Capacity-only tiers (Iron Chests style) | Simple, but a grind with no new play |
| C | Leafy searches a huge radius for crates | No setup, but costly scans and still misses far crates |

## Left to the builder

Screen layouts per tier, gatherer tick rate, kit recipe shapes, sound and particle details.

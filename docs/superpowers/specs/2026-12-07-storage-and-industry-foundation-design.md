# AOF: Storage and Industry, foundation

Date: 2026-12-07. Status: draft for approval.

## Why

The user wants the pack to have its own storage and industry backbone: a standalone mod with its own ores, materials,
machines and upgrade system. It should do what players know from popular tech mods (Mekanism's factory smelters,
Sophisticated's upgrades), with its own twist, in a medieval setting with no power grid. It should feel fully
fleshed out over time; this first piece starts small and safe.

## The whole mod (direction, built in later projects)

| Project | Contents |
|---|---|
| 1. Foundation (this design) | Emberstone (the heat source), Emberbrass, the upgrade system, Hearth Smelter tiers 1 and 2, the Sorting Crate moved in |
| 2. Higher tiers | Smelter tiers 3 and 4; parallel and speed upgrades; structure-only parts (clockwork heart, arcane core) added to existing dungeon and ruin loot |
| 3. Storage | Crate starts at 27 slots and grows with storage upgrades; speed upgrades for intake and how much Leafy carries |
| 4. More | Further machines and blocks, once the base feels right |

## Goals (foundation)

- **A standalone mod**, `AOF: Storage and Industry` (id `aof_industry`): its own jar, and no dependency on any other
  mod. When Leafy (Buddies & Bosses), JEI or Sophisticated are present, they connect without either side importing
  the other's code.
- **Emberstone ore**, the heat source:
  - stone and deepslate variants; rare, about as scarce as gold;
  - glows faintly and gives off ember particles when mined.
  - It drops **Emberstone shards**, a fuel that burns 32,000 ticks: 160 items in a vanilla furnace, where coal does 8.
  - Nine shards make a **Block of Emberstone**, which works as fuel and decoration.
- **Emberbrass**, the material every machine and upgrade is made from:
  1. 2 copper ingots + 1 gold ingot + 1 Emberstone shard make 2 Emberbrass blend;
  2. smelting the blend gives Emberbrass ingots;
  3. ingots also come as nuggets and a block.
- **The upgrade system:**
  - An **Upgrade Frame** (Emberbrass and iron) is the base for every upgrade.
  - Upgrade items carry a kind and a tier.
  - Machines have upgrade slots and declare which kinds they accept and how many.
  - The foundation ships **Speed Upgrade I**: each one makes the machine 1.5× faster, up to 4 per machine.
- **Hearth Smelter, tier 1:** smelts **3 items side by side** at vanilla furnace speed, on any normal furnace fuel.
- **Ember Smelter, tier 2:** smelts **5 side by side** at twice vanilla speed. It **only runs on Emberstone**; coal
  isn't hot enough.
- **Tier Kits:** right-click a tier 1 smelter with an Ember Tier Kit and it becomes tier 2 in place, keeping its
  items, fuel and upgrades (as Mekanism's tier installers do).
- **Automation:**
  - each smelter takes input from the top and fuel from the sides, and gives output from the bottom, like a vanilla
    furnace;
  - hoppers, pipes and (later) Leafy all use the same sides.
- **The Sorting Crate moves in** from Buddies & Bosses, unchanged in behaviour.
  - It's tagged as an inbox (`#aof_buddies:leafy_inbox`, added from this mod's data, so no code link is needed).
  - Its top and side faces are the inbox; its bottom face is the unsure row.
  - Leafy finds crates through that tag and those faces.

## Non-goals (foundation)

- Higher smelter tiers, parallel upgrades, structure-only parts and crate upgrades (later projects).
- Leafy loading smelters with ore. The smelters expose the right sides now; teaching Leafy which items to smelt
  is its own feature later.
- A power or energy system. Emberstone heat is the whole idea.

## Anti-goals

- Depending on another mod, or being a reskin of one.
- Art that looks generated. Everything is hand-composed pixel art in the crate's iron, brass and leaf style,
  previewed and approved before it ships.
- Breaking existing worlds. Pack 1.20.0's Sorting Crate becomes the new mod's crate, carried over by Forge's
  remapping so any crate already placed keeps its contents.
- Machines that cost the server noticeably when idle.

## Constraints

- Forge 1.20.1 (47.4.28). Built with `tools/build_mod.sh`. The project lives in `industry-mod/` (src, res,
  META-INF).
- Every behaviour is proven on the bench server before release.
- Pushed to `main` and `unpack-pack`, with a README note and a pack version bump.

## Approaches considered

| | Approach | Trade-off |
|---|---|---|
| **A (picked)** | A new mod project in the repo with its own id and jar; mods connect through tags and the standard item faces | Truly standalone; other mods' pipes work too |
| B | A Gradle project like the Gatekeeper's | Can't build in the sandbox (needs downloads) |
| C | A new namespace inside Buddies & Bosses | Not standalone; the user ruled it out |

## How it's built (decided)

1. **Worldgen:** a configured and placed feature for each ore variant.
   - Veins of 3–6 blocks, 2 tries per chunk, from height −48 to 16, weighted toward deepslate.
   - Added to overworld biomes through a Forge biome modifier.
2. **Heat:** smelters store heat as burn ticks.
   - Tier 1 accepts any item with a furnace burn time.
   - Tier 2 accepts only items tagged `#aof_industry:ember_fuel` (shards and blocks), so packs can add their own.
3. **Smelting:** each of a smelter's parallel lanes runs vanilla smelting recipes. Progress needed = the recipe's
   cook time ÷ the tier's speed ÷ (1.5 per Speed Upgrade). Heat burns only while at least one lane is working.
4. **Upgrades:** one `UpgradeItem` class with kind and tier. Machines use one shared upgrade-slot handler and declare
   their accepted kinds in code. The screen shows the upgrade slots in a side panel.
5. **Screens:** our own textures in the crate style: a heat gauge, one progress arrow per lane, and the side panel.
6. **Leafy link** (in Buddies & Bosses): a crate is any block in `#aof_buddies:leafy_inbox`. Its handler on the UP face
   is the inbox, and on the DOWN face is the unsure row. No class from the other mod is referenced.
7. **Moving the crate:** Buddies & Bosses keeps a missing-mappings handler that remaps
   `aof_buddies:sorting_crate` (block, item, block entity) to `aof_industry:sorting_crate`.

## Phases (each bench-tested and shown before the next)

1. **Look:** pixel art for the ore, shard, blend, ingot, block, frame, upgrade, kit, both smelters and their screen.
   The user approves it.
2. **Materials:** ore, worldgen, shards, Emberbrass. Bench: ore counts per chunk across 64 chunks, drops, fuel time,
   the recipes.
3. **Machines:** both smelters, Speed Upgrade, Tier Kit, automation faces. Bench: throughput by tier and upgrades,
   fuel rules, hopper loading and unloading, the kit keeping contents.
4. **The crate moves:** the remap, plus Leafy through the tag. Bench: rerun the crate scenarios.
5. **Release:** with an in-game check by the user (the screens, the ore in a real world).

## Left to the builder

- Exact ore glow, particles and sounds.
- The upgrade frame and upgrade recipes.
- Screen layout details within the crate-style look.

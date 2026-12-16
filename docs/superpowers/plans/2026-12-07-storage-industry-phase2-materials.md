# Storage and Industry, Phase 2 (Materials) Implementation Plan

> **Status (16 Dec 2026):** IMPLEMENTED and RELEASED (Industry materials). Not VERIFIED IN-GAME.

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans. Steps use checkbox (`- [x]`) syntax.

**Goal:** The `aof_industry` mod exists and loads: its 21 items, three ore blocks that generate in the world, loot,
tags, crafting and smelting recipes, Ember Charges as fuel, and the `aof_industry:pressing` recipe type with its
recipes. The press and smelter blocks come in Phase 3.

**Architecture:** A standalone Forge 1.20.1 mod in `industry-mod/` built by `tools/build_mod.sh`. Registries via
`DeferredRegister`; ores, worldgen, loot, tags and recipes as data JSON; a small op-only `/aofi` command lets the
bench prove behaviour over RCON.

**Spec:** `docs/superpowers/specs/2026-12-07-storage-and-industry-foundation-design.md` (Phase 2 row).

## Global Constraints

- Forge 1.20.1 (47.4.28), mod id `aof_industry`, display name "AOF: Storage and Industry", no mod dependencies.
- No ore doubling: crushing accepts only raw Emberstone, 1 raw -> 1 ember dust. Nothing turns iron, copper, gold or
  Moonsilver into more of itself.
- Ember Charge burns 15x coal: 24000 ticks. Emberstone itself is not a fuel.
- Emberstone ore: stone and deepslate, about as rare as gold, y -48 to 16, weighted to deepslate; glows faintly.
- Moonsilver ore: stone, y 80 and above; raw Moonsilver smelts into Moonsilver ingots.
- Textures are the approved v5 art already in `industry-mod/res/assets/aof_industry/textures`.

## Review Focus

1. An old world: new ores only appear in newly generated chunks; nothing breaks on load.
2. Fortune and Silk Touch on our ores behave like vanilla ores (silk touch gives the ore block).
3. The press recipe matcher with stacks in any slot order, extra items, or a die that doesn't fit: no false match.
4. Hoppers putting Ember Charges into a vanilla furnace: burns 24000 ticks.
5. JEI absent: the mod must not reference JEI classes.

---

### Task 1: Skeleton, items, creative tab, lang
**Files:** `industry-mod/META-INF/mods.toml`, `src/com/aof/industry/{Industry,Registry,EmberChargeItem}.java`,
`res/assets/aof_industry/{models/item/*.json,lang/en_us.json}`.
- [x] Register the 21 items (names = texture names) and a creative tab "AOF: Storage and Industry".
- [x] `EmberChargeItem#getBurnTime` returns 24000.
- [x] Build: `tools/build_mod.sh industry-mod /tmp/aof_industry-0.2.0.jar`. Expected: "built", only the known link leftovers.

### Task 2: Ore blocks
**Files:** `Registry.java` (blocks + block items), `res/assets/aof_industry/{blockstates,models/block}/…`,
`res/data/aof_industry/loot_tables/blocks/*.json`, `res/data/{minecraft,forge}/tags/…`.
- [x] `emberstone_ore`, `deepslate_emberstone_ore`, `moonsilver_ore`: vanilla ore strengths, iron pickaxe,
      Emberstone light level 3. Model = base stone/deepslate cube + overlay cube (cutout), Emberstone overlay faces full-bright.
- [x] Loot: silk touch -> block, else raw item with `ore_drops` fortune bonus and explosion decay.
- [x] Tags: mineable/pickaxe, needs_iron_tool, forge ores/raw/ingots/plates/gears/dusts, `aof_industry:dies`.

### Task 3: Worldgen
**Files:** `res/data/aof_industry/worldgen/{configured_feature,placed_feature}/*.json`, `res/data/aof_industry/forge/biome_modifier/*.json`.
- [x] Emberstone: stone and deepslate targets, size 8, 4 per chunk, trapezoid -48..16.
- [x] Moonsilver: stone target, size 7, 6 per chunk, uniform 80..256.
- [x] Biome modifier: `#minecraft:is_overworld`, step `underground_ores`.

### Task 4: Pressing recipe type and recipes
**Files:** `src/com/aof/industry/press/{PressingRecipe,PressingSerializer}.java`, `res/data/aof_industry/recipes/pressing/*.json`.
- [x] `PressingRecipe.matches(List<ItemStack> inputs, ItemStack die)`: the die ingredient (or none) must fit; every
      counted ingredient must be met by a distinct input; no input may be left unused.
- [x] Recipes: crushing (raw emberstone -> ember dust), alloying (dust + coal or charcoal -> 2 charges;
      2 copper + gold + dust -> 2 Emberbrass), stamping (iron, Emberbrass and Moonsilver plates, Emberbrass gear,
      Moonsilver spring, Moonsilver wire).

### Task 5: Crafting and smelting
- [x] Smelting and blasting: raw Moonsilver -> Moonsilver ingot.
- [x] Shaped: four dies (no plates needed, so there's no chicken-and-egg), Upgrade Frame (iron plates + Moonsilver
      plate), four upgrades from the spec's ingredients.

### Task 6: Bench proof
**Files:** `src/com/aof/industry/DebugCommand.java`, `tools/bench/industry_scenario.py`.
- [x] `/aofi count <chunks>`, `/aofi press <die|none> <items…>`, `/aofi burn <item>`, `/aofi loot <block> <tool>`.
- [x] Scenario: forceload 64 chunks of fresh terrain, count ores by height band; press every recipe plus the
      no-doubling negatives; burn time 24000; loot with plain, Fortune III and Silk Touch picks. Save the report.

## Result (2026-12-07, bench)

All tasks done; report in `tools/bench/industry_report_phase2.txt`.
- Ruling: added `res/pack.mcmeta` (generated by `tools/industry_data/gen.py`) — without it Forge skipped all of the
  mod's data; found because the first bench run showed no ores and no drops.
- Ruling: in this pack Almost Unified turns the press's iron plate into Create's iron sheet (shared `forge:plates/iron`
  tag). Kept: one iron plate in the game, our recipes take the tag, our plate still exists without Create.
- Moonsilver: 12 attempts per chunk at y 80-256 gives ~14 ore per mountain chunk and ~0 elsewhere.

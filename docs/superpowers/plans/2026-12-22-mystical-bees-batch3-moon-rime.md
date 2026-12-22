# Mystical Bees phase 3, batch 3: Moon, Rime and Frost Bees, relationships, rare combinations, swarms

> **Status (22 Dec 2026):** every design answer and every piece of art approved by the owner (spec below). Building on
> `claude/project-thread-874y6f`; not built here (no Minecraft toolchain in the cloud), Main builds it with #206 and #210.

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans
> to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add the Moon Bee, split batch 1's wild snowy bee into the Rime Bee (wild) and a made Frost Bee, and add the
bee relationships, Unhappy, the four rare combinations with their new items (Mist, Ghost and Hush combs, Mister, Calm
Hive upgrade, Ectoplasm, Raise Swarm, Muffling Charm, Charged Pollen's new use), wild swarms, and the three look-alikes.

**Architecture:** Every new rule lives in plain classes with no Minecraft types (`species/jobs/JobRules.java` grows a
little; new `species/Relations.java`, `swarm/SwarmRules.java`, `combos/ComboRules.java`), tested in plain Java under
`tools/bench/javatest/`. The world code only asks them. Species, combs and recipes come from `tools/mb_species.py`
and `tools/mb_crossmod.py`; nests from `tools/mb_nests.py`; art from the approved `tools/quality/batch3_*_art.py`
scripts with `--write`. Comfort becomes one function, `MysticalBee.comfortReport()`, that lists every problem and
every fix near the hive, so Jade, the angry puff, the hive time and the swarm departure all read the same answer.

**Tech Stack:** Forge 47.4.28, Minecraft 1.20.1, Mojang names, `tools/build_mod.sh` (Main), Productive Bees
1.20.1-12.6.0, Mystical Agriculture 1.20.1, Iron's Spells 'n Spellbooks 1.20.1, Ars Nouveau 1.20.1, Curios (soft),
Twilight Forest and Aquamirae (biome ids only), plain-Java tests in `tools/bench/javatest/`, `/mysticalbees selftest`.

**Spec:** `docs/superpowers/specs/2026-12-22-mystical-bees-batch3-moon-rime.md` (the owner's answers win over the
bible `docs/superpowers/specs/2026-12-17-mystical-bees-design-bible.md`).

## Global Constraints

- Productive Bees' model, renderer, movement and spawn egg design; default bee sounds; combs on PB's comb texture,
  tinted; pollens on our pollen shape (owner 19 to 21 Dec).
- Every item has real uses in other mods (rule 27); no screens where the world will do (rule 26); plain wording.
- Every wild species has its own `wild_bees` line; made bees (Frost, Thunder, Ember) have no nest ("Keep them made
  only"). New config lines only where the spec names one (swarm rate, look-alike odds).
- Blend Productive Bees and Mystical Agriculture first (owner 22 Dec); features with depth, never a plain drop.
- Uneasy is half speed, eased three quarters, Unhappy (two problems at once) a quarter; feuding bees scuffle and sting
  now and then but a sting never takes a bee below 2 health and never kills the stinger.
- Never load a chunk for any job, relationship, combination or swarm check.
- Every item, biome and spell id is checked against the 1.20.1 source or jar before use; every cross-mod recipe carries
  a `forge:mod_loaded` condition; cross-mod classes sit behind `ModList` checks in their own compat class.
- Delete replaced files and names outright; no compatibility shims beyond the one-time id migration in Task 1.

## Review Focus

1. **A test world from 1.4.0 with wild `frost_bee` bees, combs, pollen and nests:** bees load as Rime Bees (Jack
   Frost ones as Snow Queens), the nest and pollen as Rime's, nothing is lost or crashes.
2. **A hive with three problems at once** (wrong climate, a feud and Echo crowding) is Unhappy, not something worse, and
   a Moon Bee or Calm Hive upgrade lifts it the way the spec says.
3. **A swarm in a glass-roofed farm full of flowers:** never; and never two within 64 blocks, even across a reload.
4. **A sting while the target is at 2 health or less:** no damage; the stinger never dies or loses its stinger.
5. **The Mister or a swarm block in an unloaded chunk edge:** reaches no further than loaded chunks.

---

## File structure

- `species/SpeciesItems.java`: `RIME_BEE`, `FROST_BEE` (new), `MOON_BEE`; combs `rime_comb`, `frost_comb` (new
  bee), `moon_comb`, `ghost_comb`, `hush_comb` (no Mist comb: Rime, Frost, Cinder and Ember combs gain Mist Pollen by
  the steaming pot); items `rime_pollen`, `frost_essence`, `moon_pollen`, `mist_pollen`,
  `ectoplasm`, `hush_pollen`, `calm_hive_upgrade`, `muffling_charm`; blocks Moonpetal (with half and closed states),
  potted Moonpetal, Mister, Swarm.
- `species/Migration.java`: Forge `MissingMappingsEvent` remaps (`frost_pollen` to `rime_pollen`, `frost_bee_nest` to
  `rime_bee_nest`, `frost_bee_spawn_egg` to `rime_bee_spawn_egg`) and the one-time entity change for old wild bees.
- `species/Relations.java` (pure): pairs, ranges, fixes, comfort with Unhappy.
- `species/jobs/{FrostGuard,MoonCalm}.java`; `breeding/FrostMaking.java` (Rime to Frost in the right biomes).
- `combos/{SteamGarden,StormField,MoonlitGraveyard,SilentGrove}.java` and `combos/ComboRules.java` (pure).
- `combos/MisterBlock*.java`, `client/MisterRenderer.java`; `combos/CalmHiveUpgrade.java`.
- `combos/Ectoplasm.java` (Soul Jar use), `compat/irons/RaiseSwarmSpell.java` and `compat/irons/GhostBee.java`,
  `compat/CuriosCompat.java`, `combos/MufflingCharm.java`.
- `swarm/{SwarmRules,SwarmSpawner,SwarmBlock,SwarmBlockEntity}.java`, `client/SwarmRenderer.java`.
- `flowers/MoonpetalBlock.java`; nests by `tools/mb_nests.py` (Moon Nest).
- `MBConfig.java`: `wild_bees.rimeBeeNestChunks` (renamed), `moonBeeNestChunks`, `swarmEveryDays`,
  `easter_eggs.sleepyheadOdds`, `snowQueenOdds`.
- Data: `tools/mb_species.py`, `tools/mb_crossmod.py`, `tools/mb_book.py`, `tools/mb_quests.py`.

### Task 1: Rime and Frost

**Files:** `SpeciesItems`, `Migration`, `MysticalBee`, `EasterEggs`, `MBConfig`, `breeding/FrostMaking.java`,
`species/jobs/FrostGuard.java`, `tools/mb_species.py`, `tools/mb_nests.py`, textures (`batch3_bee_art.py --write`),
lang, book, quests; Test `SpeciesDataTest`, `JobRulesTest`, `EasterEggsTest` (new if missing).

- [ ] **Step 1: Failing tests:** `frost guard slows only hostile mobs within 6 of the hive` (pure rule:
  `JobRules.frostGuard(hostile, protectedMob, distance)`), `a Rime Bee turns into a Frost Bee only in the listed biomes
  and only in a player's hive` (`JobRules.frostChanges(trip, biomeOk, wildNest, roll)`, sure on trip 10 like lava),
  `a Snow Queen becomes Jack Frost` (`EasterEggs.afterFrost`), `an old wild frost bee migrates to rime`
  (`Migration.oldWildFrost(hasMadeFlag)`), species file `rime_bee` parses with job `powder_snow`, `frost_bee` with
  `frost_guard`.
- [ ] **Step 2: Run** `run_species.sh`, `run_jobs.sh`. Expected: new tests FAIL.
- [ ] **Step 3: Implement.** Batch 1's wild bee becomes `rime_bee` (keeps nest, Frost Bloom, powder snow job, look,
  rime pollen); new `frost_bee` (glacier colours, cold, Frost Bloom or blue/packed ice, comb: blue ice 1, Frost Essence
  20%, `irons_spellbooks:permafrost_shard` 10%; Frost Essence in `irons_spellbooks:ice_focus`). Made only: a Rime Bee
  leaving a player's hive in `twilightforest:snowy_forest`, `twilightforest:glacier` or Aquamirae's Ice Maze biome
  (ids checked) counts trips like the Cinder Bee and changes (genes, name, home kept; Snow Queen becomes Jack Frost;
  made bees carry `MBMade`). Frost guard gives Slowness II for 3 s to hostile mobs within 6 of its hive, every 2 s.
  Jack Frost rolls on new Frost Bees, Snow Queen on Rime Bees; both STRONGER; odds lines.
- [ ] **Step 4: Run** all javatests and `python3 tools/ci/run_checks.py`. Expected: PASS, 0 problems.
- [ ] **Step 5: Commit and push.**

### Task 2: The Moon Bee, Moonpetal and Moon Nest

**Files:** `SpeciesItems`, `flowers/MoonpetalBlock.java`, `species/jobs/MoonCalm.java`, `mb_species.py`,
`mb_nests.py`, worldgen, textures (`batch3_bee_art.py`, `batch3_flowers_art.py`, `batch3_nest_art.py`,
`batch3_items_art.py`, `batch3_egg_art.py --write`); Test `JobRulesTest`.

- [ ] **Step 1: Failing tests:** `moonpetal stage by day time` (`JobRules.moonpetalStage(dayTime)`: closed by day,
  half at dusk and dawn, open at night), `moon bee goes out only at night`, `amethyst growth tick every N ticks within
  4`, `moon calm only at night within 6`.
- [ ] **Step 2: Implement.** Moon Bee: cold, flower Moonpetal or amethyst cluster, comb amethyst shard 1-2, Moon
  Pollen 25%, `irons_spellbooks:arcane_essence` 10%; Moon Pollen in `irons_spellbooks:holy_focus` and Ars Abjuration
  Essence imbuement. Nest above y 120 in mountain biomes (lilac geode nest). Moonpetal opens at sunset, closes at
  sunrise in two steps, faint light at night, wild only high on mountains; potted. Sleepyhead (Zz particle while in
  or near the hive at rest).
- [ ] **Step 3: Run tests and checks. Step 4: Commit and push.**

### Task 3: Relationships, feuds and Unhappy

**Files:** `species/Relations.java`, `MysticalBee`, `compat/MBJadePlugin.java`; Test `RelationsTest.java` (new,
`run_relations.sh`).

- [ ] **Step 1: Failing tests:** `hot and cold hives within 5 feud`, `6 apart don't`, `a lit steaming pot within 5 of
  both ends the feud`, `grave vs living within 5 feud unless moonpetal within 3`, `echo uneasy with 3 or more hives
  within 8`, `two problems is Unhappy at quarter speed` (`timeInHive` gains `UNHAPPY -> base * 4`), `moon calm lifts
  one level at night`, `calm hive upgrade means content`, `a sting never goes below 2 health`, `unhappy for 3 in-game
  days sends one bee out as a swarm`.
- [ ] **Step 2: Implement** `comfortReport()` (problems and fixes, cached per hive for 40 ticks); feud scuffles
  (chase, bump, angry puff) and a sting about once a minute per pair with no stinger loss; Jade names each problem.
  Good pairs: Meadow and Bloom (Thriving 25% sooner), Gale and Thunder (storm bonus shared).
- [ ] **Step 3: Run, commit, push.**

### Task 4: Rare combinations and their items

**Files:** `combos/*`, `compat/irons/*`, `compat/CuriosCompat.java`, `client/MisterRenderer.java`,
`tools/mb_crossmod.py`; Test `ComboRulesTest.java`.

- [ ] **Step 1: Failing tests:** `steam garden needs a water cauldron on a lit campfire within 5 of a cold and a hot
  hive`, `mister keeps a 5 by 5 Thriving while fed and uses one pollen per N minutes`, `storm field: one stage per
  storm pass, hybrids x3`, `charged pollen doubles a growth accelerator for one day`, `ghost comb only under a full
  moon with grave and moon hives within 8`, `hush comb only with echo and moon hives and no other hive within 8`,
  `ectoplasm adds a few souls and never past the jar's cap`.
- [ ] **Step 2: Implement.** Mist Pollen; Mister (model approved, copper; hand or hopper fed; arms spin while fed);
  Calm Hive upgrade (PB upgrade item; checked in the hive's upgrade slots); Charged Pollen on an MA Growth Accelerator
  (ids checked); Ghost Comb (soul sand, `mysticalagriculture:soulium_dust`, Ectoplasm); Ectoplasm on an MA Soul Jar;
  Raise Swarm (Iron's blood school spell, ghostly bees for 15 s; spell class checked against Iron's 1.20.1 API);
  Hush Comb (echo shard, Hush Pollen); Muffling Charm (Curios charm slot or inventory, cancels sculk vibrations from
  the wearer; a warden within 8 still notices). The Verdant and Necromancy sets wait for phase 5.
- [ ] **Step 3: Recipes page** listing every cross-mod recipe with checked ids; owner's OK before it goes in, as in
  batch 1.
- [ ] **Step 4: Run, commit, push.**

### Task 5: Swarms

**Files:** `swarm/*`, `client/SwarmRenderer.java`, `MBConfig`; Test `SwarmRulesTest.java`.

- [ ] **Step 1: Failing tests:** `no swarm within 64 of another`, `one per area per 1 to 2 days`, `flower bonus caps at
  8`, `needs natural leaves with open sky`, `only when the species would be out and in its biome`, `cage takes 1 of 3`,
  `empty hive within 4 takes all`, `gene step and look-alike chance`, `moon swarm leaves moonpetal seeds`.
- [ ] **Step 2: Implement** the spawner (server tick, per-player area, saved last-swarm times in a level `SavedData`),
  the swarm block hanging under leaves (comb clump, six bee models crawling and one flyer as previewed; leaves after
  about ten minutes), catching and moving in.
- [ ] **Step 3: Run, commit, push.**

### Task 6: Field Guide, Jade, quests, selftest, review and handoff

Field Guide entries for each bee, flower, nest, combination and the swarm; Jade lines; side quests appended (ids only
added); selftest checks per bee, combo and the migration; a final whole-branch review on the most capable model; a
handoff for Main with the PC test list; board row #211. Ask the owner before any PC test.

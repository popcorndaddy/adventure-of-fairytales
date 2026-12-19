# Mystical Bees phase 2: the Meadow Bee (vertical slice) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship one complete species, the Meadow Bee, as a real Productive Bees bee in our own code, with its own model,
animations, sounds, wild nest, comb and crop tending, to prove the quality bar before the other 12 species.

**Architecture:** The Meadow Bee is its own entity type (`mysticalbees:meadow_bee`) extending Productive Bees'
`ProductiveBee`, tagged `minecraft:beehive_inhabitors`. That is exactly how Productive Bees registers its own special
bees (Lumber, Quarry, Rancher, Farmer...), so its hives, cages, JEI pages, genes, breeding and upgrades pick our bee up
with no patching. Species values come from one JSON file per species. A GeckoLib renderer draws our own model.

**Tech Stack:** Forge 47.4.28 on Minecraft 1.20.1, Mojang names, `tools/build_mod.sh` (no Gradle), Productive Bees
1.20.1 (installed file 5566102, expected 12.6.0; Main confirms the jar name when building), GeckoLib 4.8.5, plain-Java
tests in `tools/bench/javatest/`, `/mysticalbees selftest` on the bench.

**Spec:** `docs/superpowers/specs/2026-12-17-mystical-bees-design-bible.md` (live copy:
https://claude.ai/artifact/Xn5mSHKxyRQJNNKfmoabNt; the Doc wins where they differ). Phase 2 is bible section 28 item 2.

## Status

Draft for Colten's review, 19 Dec 2026. Nothing is built. The decisions in "Questions for Colten" change the tasks
marked **[Q#]**; the tasks are written against my suggested answer and get updated with his.

## What the Productive Bees check found (19 Dec)

The bible's first step was to read Productive Bees' code on Colten's PC. Its source is public, so I read it from its
official repository (branch `dev-1.20.0`, `mod_version=1.20.1-12.6.0`) instead, and his PC isn't needed for this.

- Productive Bees registers its own special bees as separate entity types whose classes extend `ProductiveBee`
  (`ModEntities.createHiveBee("lumber_bee", LumberBee::new, ...)`), tagged `minecraft:beehive_inhabitors`.
- `BeeIngredientFactory.getOrCreateList()` turns every entity type in `minecraft:beehive_inhabitors` into a bee
  ingredient, so JEI, filters, breeding and hive produce accept `mysticalbees:meadow_bee` by name.
- Hive produce is data: `productivebees:advanced_beehive` recipes with `"ingredient": "<entity id>"`
  (see its `bee_produce/rancher_bee.json`). Breeding is `productivebees:bee_breeding` with entity ids.
- Bee cages save the entity id and its full NBT, so our own fields survive caging.
- Its JEI bee icons and bee jars draw bees through Minecraft's normal entity render dispatcher, so a GeckoLib renderer
  shows up there too.
- Gene sampling uses `getEncodeId()` for non-configurable bees, so the type gene reads `mysticalbees:meadow_bee`.

Conclusion: our own animated bee inside Productive Bees works without the fallback (data bees plus our code).

## Questions for Colten

1. **Crop tending during the change [Q1]:** today every bee tends crops through a goal added to all bees. Suggested:
   keep that for now, and give the Meadow Bee the new, cheaper way (a crop list kept per hive). Every bee moves over in
   phase 3, when the other species exist, so nobody's farm stops working in between.
2. **What the Meadow Bee makes [Q2]:** suggested: a Meadow Comb in the hive, which Productive Bees' centrifuge opens
   into honey (as Productive Bees already gives it), Productive Bees' own Wax as the Beeswax, and Wild Pollen at a
   25% chance. No separate Wild Honey item, since honey already exists. Wild Pollen is new and goes into the Bloom
   Bundle charm beside Bloom Pollen.
3. **The wild nest [Q3]:** suggested: a Meadow Nest hanging under oak and birch leaves in plains, meadows, sunflower
   plains and flower forests, about as rare as vanilla bee nests there, holding 2 or 3 Meadow Bees. It counts as a
   hive for the Bumblezone portal. Its art is previewed before it goes in.
4. **The journal [Q4]:** the bible puts the journal in this phase. Suggested: build it in phase 3 instead, when there
   are several species to discover; a journal with one entry shows very little. The Meadow Bee gets a Field Guide page
   now.
5. **Sounds [Q5]:** the bible's small open point. Suggested: only CC0 sounds (Kenney, CC0-filtered Freesound) or
   sounds we make ourselves, each previewed to you as a short clip before it goes in.
6. **Building it [Q6]:** suggested: the same as phases 1 and 2, where I build it myself with one full review at the
   end. Art, animation and sounds each stop for your approval first.

## Global Constraints

- Minecraft 1.20.1, Forge 47.4.28; required mods: Productive Bees and GeckoLib (bible decision 3). Mystical
  Agriculture stays optional for everything added here.
- Informational text (tooltips, Jade, JEI, Field Guide, quests) is written plainly, not in a medieval voice.
- Art: researched first, hand-drawn as pixel grids per `docs/art/style-guide.md`, outlines are the material's darkest
  shade (no harsh black), checked at true GUI size on Minecraft gray, previewed and approved before it goes in.
- Animation: GeckoLib 4.8.5 under `docs/animation-directive.md`: planned frame by frame, sampled between keys,
  previewed and approved; Meadow Bee personality is "busy and fussy groomer" (bible section 19).
- One shared bee model for every species, told apart by colour (bible decision 2). The Meadow Bee's model is that
  shared model.
- Sounds: CC0 or our own only [Q5]; every sound has a subtitle; positional sounds are mono; about 8% pitch and volume
  variation.
- The server decides everything; clients only animate from synced state.
- Replaced code and files are deleted, not kept. Ask Colten before any test on his PC.
- Off limits: The Hollow, structures (paused), storage/ledger, Storage and Industry.

## Review Focus

1. **A Meadow Bee caged, released, put in a hive and taken out again across a server restart** keeps its type, genes
   and name. Selftest check in Task 2.
2. **A world without Mystical Agriculture** loads, spawns Meadow Nests and runs the hive with no errors. Check in Task 9
   (minimum-mods list for the PC test).
3. **A Meadow Bee with no crops nearby** must cost nothing per tick beyond Productive Bees' own work. Plain-Java test on
   the crop list in Task 5.
4. **Breaking a crop or placing a new one inside a hive's range** updates that hive's list without a rescan. Test in
   Task 5.
5. **An old 1.3.0 world** (the 27 recolour bees in hives) loads unchanged; nothing is converted in this phase. Old-save
   check in Task 9.

---

### Task 1: Species data format

**Files:**
- Create: `mysticalbees-mod/src/com/aof/mysticalbees/species/SpeciesData.java` (record, no Minecraft imports)
- Create: `mysticalbees-mod/src/com/aof/mysticalbees/species/SpeciesLoader.java` (reload listener for `data/*/mb_species/*.json`)
- Create: `mysticalbees-mod/res/data/mysticalbees/mb_species/meadow_bee.json`
- Test: `tools/bench/javatest/SpeciesDataTest.java`, `tools/bench/javatest/run_species.sh`

**Interfaces:**
- Produces: `record SpeciesData(String id, Climate climate, String flowerTag, int primaryColor, int secondaryColor, Map<String,Integer> startingGenes, boolean tendsCrops, int tendRadius)`; `enum Climate { COLD, MILD, HOT }`; `static SpeciesData SpeciesData.parse(String id, String json)` (throws `IllegalArgumentException` naming the bad field); `SpeciesLoader.get(String id) -> SpeciesData` (null if missing).

- [ ] **Step 1: Write the failing tests** `parsesMeadowBee` (climate MILD, flowerTag `minecraft:flowers`, tendsCrops true, tendRadius 6), `rejectsUnknownClimate` (message contains "climate"), `rejectsMissingFlower`, `defaultsGenesWhenAbsent` (empty map).
- [ ] **Step 2: Run** `bash tools/bench/javatest/run_species.sh`. Expected: compile failure, `SpeciesData` missing.
- [ ] **Step 3: Implement** `SpeciesData.parse` with a small hand-written JSON reader (no Gson, so the test runs without Minecraft), then `SpeciesLoader` (a `SimpleJsonResourceReloadListener` that calls `parse` with the JSON's string form).
- [ ] **Step 4: Run** the script. Expected: `4/4 passed`.
- [ ] **Step 5: Commit** "Mystical Bees: species data format".

### Task 2: The Meadow Bee entity inside Productive Bees

**Files:**
- Create: `species/MysticalBee.java` (abstract, extends `cy.jdkdigital.productivebees.common.entity.bee.ProductiveBee`)
- Create: `species/MeadowBee.java`
- Create: `species/MBEntities.java` (`DeferredRegister<EntityType<?>>`, spawn egg)
- Modify: `MysticalBees.java` (register `MBEntities`), `META-INF/mods.toml` (Productive Bees and GeckoLib mandatory, Mystical Agriculture optional, version 1.4.0, network protocol 4)
- Create: `res/data/minecraft/tags/entity_types/beehive_inhabitors.json` (`"replace": false`, `mysticalbees:meadow_bee`)
- Create: `res/data/mysticalbees/recipes/bee_produce/meadow_bee.json` (`productivebees:advanced_beehive`, result `mysticalbees:meadow_comb`) **[Q2]**
- Create: `res/data/mysticalbees/recipes/centrifuge/meadow_comb.json` (honey as Productive Bees gives it, `productivebees:wax`, `mysticalbees:wild_pollen` at 25%) **[Q2]**
- Modify: `res/data/mysticalbees/recipes/bloom_bundle.json` (accepts Wild Pollen beside Bloom Pollen) **[Q2]**
- Modify: `SelfTest.java`

**Interfaces:**
- Consumes: `SpeciesLoader.get("meadow_bee")`.
- Produces: `MBEntities.MEADOW_BEE: RegistryObject<EntityType<MeadowBee>>` (size 0.7 x 0.6, like Productive Bees' hive bees); `MysticalBee.species(): SpeciesData`; items `meadow_comb`, `wild_pollen`.

- [ ] **Step 1: Write the selftest checks** "Meadow Bee is a beehive inhabitor", "Productive Bees lists the Meadow Bee as a bee ingredient" (`BeeIngredientFactory.getOrCreateList().containsKey("mysticalbees:meadow_bee")`), "A caged Meadow Bee comes back with its genes" (spawn, set productivity gene 2, `BeeCage.captureEntity`, release, compare), "A hive with a Meadow Bee makes Meadow Combs" (advance the hive's timer, read its output).
- [ ] **Step 2: Syntax check** with javac and the missing-symbol filter. Expected: the four checks fail to compile (no `MBEntities`).
- [ ] **Step 3: Implement** `MysticalBee` (applies `species().startingGenes()` on first spawn, flower check uses `flowerTag`) and `MeadowBee`.
- [ ] **Step 4: Syntax check** clean. The selftest runs on the bench or PC in Task 9.
- [ ] **Step 5: Commit** "Mystical Bees: the Meadow Bee as a Productive Bees bee".

### Task 3: Art: model, texture, comb, pollen, spawn egg (preview gate)

**Files:**
- Create: `dev/meadow_bee/meadow_bee.bbmodel`, `res/assets/mysticalbees/geo/mystical_bee.geo.json` (the shared model)
- Create: `res/assets/mysticalbees/textures/entity/meadow_bee.png`, `textures/item/meadow_comb.png`, `textures/item/wild_pollen.png`
- Create: `tools/quality/meadow_bee_preview.py` (true-size and 8x sheets beside vanilla and Productive Bees bees)

- [ ] **Step 1: Research** vanilla's bee, Productive Bees' bees and The Bumblezone's bees at GUI and world scale; write the reference notes into `dev/meadow_bee/notes.md`.
- [ ] **Step 2: Draw** the shared bee model (round and friendly, whole-pixel cubes, room for a wing layer and an effects layer for high tiers) and the Meadow Bee's colours by hand.
- [ ] **Step 3: Render previews** to `/mnt/project-files/aof-previews/mystical-bees/meadow_bee_v1.png`; check edges (no harsh black), 7-9 colours per sprite.
- [ ] **Step 4: Stop for Colten's approval.** Redraw from scratch on a no.
- [ ] **Step 5: Commit** the approved art.

### Task 4: Animation (preview gate)

**Files:**
- Create: `res/assets/mysticalbees/animations/mystical_bee.animation.json`
- Create: `client/MysticalBeeRenderer.java`, `client/MysticalBeeModel.java` (GeckoLib `GeoEntityRenderer` / `GeoModel`)
- Modify: `species/MysticalBee.java` (implements `GeoEntity`, animation controller), `client/ClientSetup.java`
- Create: `tools/anim/meadow_bee.py` (frame plan and preview GIFs through `tools/anim/anim.py`)

**Interfaces:**
- Consumes: Task 3's model bones.
- Produces: animations `idle_hover`, `fly`, `take_off`, `land`, `pollinate`, `groom` (the Meadow Bee's own personality beat), `alarm`, `sting`, `death`; procedural layer: banking into turns, body bob out of step with the wings, per-bee offset (bible section 19).

- [ ] **Step 1: Write the frame plan** per animation (anticipation, action, follow-through, recovery) into `dev/meadow_bee/animation_plan.md`.
- [ ] **Step 2: Build** the animations and run `tools/anim/anim.py pops` on them. Expected: no snaps, loops seamless.
- [ ] **Step 3: Render GIFs** at intermediate timestamps to `/mnt/project-files/aof-previews/mystical-bees/`.
- [ ] **Step 4: Stop for Colten's approval.**
- [ ] **Step 5: Wire the renderer**; beyond 24 blocks, half-rate animation and no procedural layer. Commit.

### Task 5: Crop tending from the hive [Q1]

**Files:**
- Create: `species/HiveCropList.java` (pure logic: positions in range, add, remove, next to visit)
- Create: `species/HiveCrops.java` (per-level saved data keyed by hive position; block place and break events)
- Modify: `species/MeadowBee.java` (visit goal reads the hive's list, then calls the existing `Pollination.visit(level, pos, species, bee)`)
- Modify: `ForgeEvents.java` (skip adding `CropVisitGoal` to `MysticalBee`, which has its own)
- Test: `tools/bench/javatest/HiveCropListTest.java`, `run_hivecrops.sh`

**Interfaces:**
- Produces: `HiveCropList.add(long pos)`, `remove(long pos)`, `next(int tick) -> long` (rotates through the list; `Long.MIN_VALUE` when empty), `size()`.

- [ ] **Step 1: Write the failing tests** `emptyListGivesNothing`, `addedCropIsVisited`, `removedCropIsNeverVisited`, `visitsRotateAcrossCrops` (three crops, three calls, three different positions), `outOfRangeIsIgnored` (radius 6 from the species data).
- [ ] **Step 2: Run** the script. Expected: compile failure.
- [ ] **Step 3: Implement**; a slow staggered recheck of one hive per few seconds catches changes the events miss.
- [ ] **Step 4: Run.** Expected: `5/5 passed`.
- [ ] **Step 5: Commit** "Mystical Bees: Meadow Bees tend crops from their hive's list".

### Task 6: The Meadow Nest (art preview gate) [Q3]

**Files:**
- Create: `nests/WildNestBlock.java` (extends vanilla `BeehiveBlock`, so it is a hive to the game), `nests/WildNestFeature.java`
- Create: `res/data/mysticalbees/worldgen/configured_feature/meadow_nest.json`, `placed_feature/meadow_nest.json`, `res/data/mysticalbees/forge/biome_modifier/meadow_nest.json`
- Create: block textures, model, loot table, `res/data/minecraft/tags/blocks/beehives.json` (`"replace": false`)
- Modify: `SelfTest.java`

- [ ] **Step 1: Selftest checks** "A Meadow Nest holds Meadow Bees after it is placed", "A Meadow Nest is in the beehives tag", "Caging a bee from a nest leaves it able to refill".
- [ ] **Step 2: Draw** the nest; preview beside vanilla's bee nest; **stop for Colten's approval**.
- [ ] **Step 3: Implement** the block and feature (finds oak or birch leaves above the surface and hangs the nest under them; rarity from `MBConfig.meadowNestRarity`).
- [ ] **Step 4: Syntax check** clean. Bumblezone's portal tag is checked in game in Task 9.
- [ ] **Step 5: Commit.**

### Task 7: Sounds (preview gate) [Q5]

**Files:**
- Create: `res/assets/mysticalbees/sounds.json`, `res/assets/mysticalbees/sounds/meadow_bee/*.ogg`, subtitles in `lang/en_us.json`
- Modify: `CREDITS-SOUNDS.md`

- [ ] **Step 1: Pick** 2 to 4 Meadow chirp variants and a groom buzz from CC0 sources; note each source and licence.
- [ ] **Step 2: Edit** to mono, trim and normalise; put clips in `/mnt/project-files/aof-previews/mystical-bees/sounds/`.
- [ ] **Step 3: Stop for Colten's approval.**
- [ ] **Step 4: Wire** them over Productive Bees' normal bee sounds; commit.

### Task 8: Jade, JEI, Field Guide and quest text [Q4]

**Files:**
- Modify: `compat/MBJadePlugin.java` (Meadow Bee: species, climate band, home flower), `tools/mb_book.py` (a Meadow Bee page and a Meadow Nest page; regenerate), `tools/mb_quests.py` (append "Find a Meadow Nest" and "House Meadow Bees" at the end, so no earlier quest id moves; regenerate), `res/assets/mysticalbees/lang/en_us.json`
- Modify: `overrides/kubejs/server_scripts/checks/fairytale_test.js` and `quest_item_check.js` (new items)

- [ ] **Step 1: Write** the text plainly; run the book generator. Expected: no missing link targets, tab-indented output.
- [ ] **Step 2: Check** the quest id diff shows only added ids.
- [ ] **Step 3: Commit.**

### Task 9: Review, handoff and the PC test list

**Files:**
- Create: `docs/handoff/2026-12-XX-mystical-bees-meadow-bee.md`
- Modify: `docs/SYNC-BOARD.md`

- [ ] **Step 1: Final whole-branch review** on the most capable model; fix Critical and Important findings with a failing check first.
- [ ] **Step 2: Write the handoff** for Main: build with Productive Bees and GeckoLib on the class path, bump to 1.4.0, run `/mysticalbees selftest`, and the in-game list: caging across a restart, a hive making combs, nests in a new plains world, the Bumblezone portal from a Meadow Nest, Thriving from Meadow Bees, a world with only Forge, Productive Bees, GeckoLib and Mystical Bees, and an old 1.3.0 world loading unchanged.
- [ ] **Step 3: Ask Colten** before any of it runs on his PC.
- [ ] **Step 4: Push** and update the sync board.

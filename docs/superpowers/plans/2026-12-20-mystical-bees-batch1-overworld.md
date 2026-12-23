# Mystical Bees phase 3, batch 1: the Overworld bees Implementation Plan

> **Status (21 Dec 2026):** APPROVED 20 Dec. DONE on the branch, READY FOR MAIN (board #206, handoff 2026-12-21). Not built here.

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add the Bloom, Glow, Frost, Gale and Thunder Bees as real Productive Bees bees, each with a useful comb, its own
item with cross-mod uses, a job in the world, a wild nest (all but Thunder), a config rarity line, and the Frost Bloom
flower.

**Architecture:** The Meadow Bee code becomes a kit that every species reuses: one bee class whose species comes from
its entity type, one wild-nest block class and one nest feature, both driven by data. Each species adds a JSON species
file, an entity type, a nest, data recipes and textures. Jobs are small goals picked by name from the species file.

**Tech Stack:** Forge 47.4.28, Minecraft 1.20.1, Mojang names, `tools/build_mod.sh`, Productive Bees 1.20.1-12.6.0,
plain-Java tests in `tools/bench/javatest/`, `/mysticalbees selftest`.

**Spec:** `docs/superpowers/specs/2026-12-17-mystical-bees-design-bible.md` sections 4 to 8 and 10, with the owner's
phase 3 answers in `docs/superpowers/specs/2026-12-20-mystical-bees-phase3-scope.md` (those answers win).

## Global Constraints

- Our bees use Productive Bees' model, renderer and movement; only the texture differs, in colours clearly unlike
  vanilla's bee (owner 19 and 20 Dec). Default bee sounds.
- Combs use Productive Bees' comb textures, tinted; pollens use our pollen shape, recoloured (owner 20 Dec).
- Every comb gives useful items straight from the centrifuge, and every item of ours has real uses that tie into the
  pack's mods (owner 20 Dec: "this is a PROPER add on").
- Every wild species has its own `wild_bees` line in `mysticalbees-common.toml`; no other new config lines.
- A bee with a new flower also accepts a fitting existing block. New flowers grow wild only in their own place.
- Cross hints go in the Field Guide, one plain line each. Mystical Agriculture stays required.
- Plain wording everywhere. Art previewed and approved before it goes in. Ask before any PC test.

## Review Focus

1. **A species file with a job name that doesn't exist** must fail loudly on load, not crash a bee later.
2. **A Thunder strike near a hive with no Gale Bees** changes nothing and costs no search beyond the hives in range.
3. **Jobs in unloaded chunks:** a bee's job never loads a chunk or touches a block outside loaded chunks.
4. **Frost Bee job on a full cauldron or a water cauldron** leaves it alone.
5. **Two nests' worth of worldgen in one chunk** (two species sharing a biome) stays within each species' rarity.

---

## Species in this batch (from the bible and the owner's 20 Dec answers)

| Bee | Found | Flower (new or existing) | Comb gives (plus honey and wax) | Its item and uses | Job |
| --- | --- | --- | --- | --- | --- |
| Bloom | flower forests (uncommon) | any flower (owner, 21 Dec: "Keep any flower") | bone meal, a small flower | Verdant Pollen: fertiliser that grows a crop two stages; Farmer's Delight Organic Compost; Ars Nouveau Earth Essence | spreads grass and small flowers onto bare dirt near its hive; saplings near it grow faster |
| Glow | lush caves | glow berries or azalea | glowstone dust, glow berries, glow ink sac (rare) | Glow Wax: counts as wax (`forge:wax`); candles | cave vines near its hive grow berries faster |
| Frost | snowy slopes, ice spikes, frozen peaks | Frost Bloom (new) or ice, packed ice, snow | snowballs, packed ice | Frost Pollen: Ars Nouveau Water Essence; Iron's Spells Permafrost Shard | fills a cauldron beside its hive with powder snow |
| Gale | windswept hills, stony peaks | Stormbloom only (Mystical Agriculture hybrid; owner 20 Dec) | feathers, phantom membrane (rare) | Storm Pollen: Ars Nouveau Air Essence | its hive works twice as fast in thunderstorms |
| Thunder | lightning striking near a Gale Bee hive | Stormbloom only | redstone, Iron's Spells Bottle o' Lightning (rare) | Storm Essence: Iron's Spells Lightning Rune; the Storm set in phase 5 | storm guard: in a thunderstorm it strikes hostile mobs that come close to its hive (owner 20 Dec) |

Thunder has no wild nest in this batch (the bible's Aether storm nests are phase 6).

## Thor, the rare Thunder Bee (owner, 20 Dec)

Owner, 20 Dec, asked whether to merge the older Storm Bee (bred, Stormbloom crop, Storm Resin) and the new Thunder Bee: "Keep both, Thor is Thunder".
Owner: "for the storm bee, there should be an EXREMELY rare version of him that looks like thor, with the little helmet
and red cape and a tiny little hammer ... his name can even show up as Thor, and he could be like slightly stronger than
a normal one or something, he couldnt be purposefully breed or anything, just a random spawn rate. i like the little
easter eggs like that".

- A Thunder Bee that appears (from lightning or breeding) has a tiny chance to be Thor; proposed 1 in 1,000, with its
  own `wild_bees` config line (owner's rarity rule). Young of a Thor are ordinary Thunder Bees, so it can't be bred on
  purpose.
- Shown as "Thor": a small winged helmet, a red cape and a tiny hammer, drawn as an extra layer on Productive Bees'
  model (the bee underneath stays Productive Bees' own); previewed first. A generic Norse look, nothing from films or
  comics.
- Slightly stronger (proposed): one level higher productivity and endurance than it would roll, and a little more
  health. Saved on the bee, so caging and hives keep it.
- One Field Guide line hints that it exists, without saying how to find it.

## More easter eggs (owner, 20 Dec: "i like them all")

Built the same way as Thor (a flag saved on the bee, an extra layer on Productive Bees' model, a config chance line,
not passed to young, previewed first, one hint line in the Field Guide):

- **Jack Frost:** a very rare Frost Bee in a tiny blue scarf, named Jack; grass where he lands gets a short-lived frost
  look (snow layer on grass blocks only, melts in warm biomes).
- **May Queen:** a very rare Bloom Bee with a flower crown, named May Queen; her hive's flower spreading works faster.
- **jeb_ rainbow:** naming any of our bees "jeb_" with a name tag makes it cycle through rainbow colours, like
  vanilla's sheep (client-side tint only).

## Art approved 20 Dec

Bee colours (Gale: silver body, frosted white stripes), items with subtle effects (owner: "storm pollen and anything
storm related needs subtle glowing/ flickering lightning effects"), Glow Wax from the owner's reference lump, the Glow
Bee's soft night glow, and the four nests ("Looks right"). The Glow Nest gives off a soft light like glow berries
(offered with the nest preview, which the owner approved); build it with light level 6 in Task 6.

## Decisions to confirm with the owner before building (one at a time)

1. **Thunder Bee job:** settled 20 Dec. The lightning rod idea was turned down; the owner chose the storm guard.
2. **Gale and Thunder flower:** settled 20 Dec: "Stormbloom only".
3. **Comfort:** settled 20 Dec: climate starts in this batch (a bee outside its climate band works at half speed,
   reason in Jade, nothing dies); relationships between species stay in batch 3. Added to Task 4 as `ClimateComfort`.
4. **Recipes in other mods:** settled 20 Dec ("Looks right" to the list in Task 7).

## File structure

- `species/MysticalBee.java`: becomes concrete; `speciesId()` reads the entity type's id. `MeadowBee.java` is deleted.
- `species/SpeciesData.java`: adds `job` (one of `tend_crops`, `spread_bloom`, `ripen_vines`, `powder_snow`,
  `storm_hive`, `storm_guard`), `flowerBlocks` (extra existing blocks), `comb` (item id).
- `species/MBEntities.java`: one entity type per species, from a list.
- `species/jobs/*.java`: one small goal or handler per job.
- `nests/WildNest*.java`: the Meadow Nest classes renamed and driven by a `NestKind` (block id, host blocks, bee count,
  where it hangs or sits, config line). `MeadowNest*` are deleted.
- `MBConfig.java`: `wild_bees.bloomBeeNestChunks`, `glowBeeNestChunks`, `frostBeeNestChunks`, `galeBeeNestChunks`.
- `res/data/mysticalbees/mb_species/<bee>.json`, recipes, tags, worldgen per species.
- `flowers/FrostBloom*.java` and its worldgen.
- `client/ClientSetup.java`: one tint per comb.
- `tools/quality/<bee>_art.py`, `tools/mb_book.py`, `tools/mb_quests.py`.

### Task 1: Turn the Meadow Bee code into a species kit

**Files:** Modify `species/MysticalBee.java`, `species/MBEntities.java`, `species/SpeciesData.java`; delete
`species/MeadowBee.java`; rename `nests/MeadowNest*` to `nests/WildNest*`; Test `tools/bench/javatest/SpeciesDataTest.java`.

**Interfaces:**
- Produces: `MysticalBee(EntityType<? extends Bee>, Level)` with `String speciesId()` = the type's registry id;
  `MBEntities.register(String path)` returning `RegistryObject<EntityType<MysticalBee>>`; `SpeciesData.job()`
  (`String`), `SpeciesData.flowerBlocks()` (`List<String>`), `SpeciesData.comb()` (`String`);
  `WildNest.register(NestKind)` returning the block, item and block entity; `NestKind` record (path, hostBlocks, hang
  or sit, minBees, maxBees, configChunks supplier).

- [ ] **Step 1: Write the failing tests:** `parses a job name`, `refuses an unknown job` (message names `job`),
  `reads extra flower blocks`, `the Meadow file still parses with job tend_crops`.
- [ ] **Step 2: Run** `sh tools/bench/javatest/run_species.sh`. Expected: the 4 new tests FAIL.
- [ ] **Step 3: Implement** the fields in `SpeciesData`; the Meadow file gains `"job": "tend_crops"`. Move the Meadow
  code onto the kit with the same block, item, entity and config ids, so worlds and the handoff stay valid.
- [ ] **Step 4: Run** the species and hive-crop tests. Expected: all PASS. `python3 tools/ci/run_checks.py`: 0 problems.
- [ ] **Step 5: Commit.**

### Task 2: Species files, entity types and combs for the five bees

**Files:** `res/data/mysticalbees/mb_species/{bloom,glow,frost,gale,thunder}_bee.json`; entity types; tag
`minecraft:beehive_inhabitors`; `recipes/bee_produce/*.json`; `recipes/centrifuge/*_comb.json`; items
`<bee>_comb`, `verdant_pollen`, `glow_wax`, `frost_pollen`, `storm_pollen`, `storm_essence`; lang; comb tints.

- [ ] **Step 1: Selftest checks** (one per bee): tagged, species file loaded, Productive Bees lists it, starting genes
  applied, hive makes its comb, centrifuge recipe present.
- [ ] **Step 2: Write** the data. Centrifuge outputs as in the species table (counts and chances in the Task 7
  preview). Glow Wax in `forge:wax`.
- [ ] **Step 3: Run** `run_checks.py` and the JSON parse check. Expected: 0 problems.
- [ ] **Step 4: Commit.**

### Task 3: Art, previewed first

Five bee textures on Productive Bees' layout (`tools/quality/<bee>_art.py`, each from the Meadow script's method), four
nest blocks, the Frost Bloom, and recoloured pollens. One preview sheet per bee beside vanilla's bee and the Meadow
Bee, sent to the owner; nothing committed until approved.

### Task 4: Jobs

**Files:** `species/jobs/{SpreadBloomGoal,RipenVinesGoal,PowderSnowGoal,StormHive,StormGuard}.java`; Test
`tools/bench/javatest/JobRulesTest.java` for the pure rules (which block a job may change, odds, limits).

- [ ] **Step 1: Write the failing tests:** `bloom only plants on dirt or grass with air above`, `powder snow skips a
  full or water cauldron` (Review Focus 4), `storm hive doubles time only in a thunderstorm`, `storm guard only strikes hostile mobs, only in a thunderstorm,
  and at most once every few seconds per hive`.
- [ ] **Step 2: Run** `sh tools/bench/javatest/run_jobs.sh`. Expected: FAIL.
- [ ] **Step 3: Implement.** Each goal works only within the species' radius of its hive and only in loaded chunks
  (Review Focus 3). Storm Hive adds ticks to Gale inhabitants' `ticksInHive` (public in Productive Bees'
  `AdvancedBeehiveBlockEntityAbstract.Inhabitant`) while it thunders. Storm Guard strikes a hostile mob within the
  species' radius of a Thunder hive in a thunderstorm, with a visual-only bolt and set damage, so it starts no fires and
  never hurts players, pets or villagers.
- [ ] **Step 4: Run** the tests. Expected: PASS. **Step 5: Commit.**

### Task 5: Thunder Bees from lightning

**Files:** `breeding/LightningMutation.java`; Test in `JobRulesTest.java`.

- [ ] **Step 1: Failing tests:** `a strike with no Gale hive in 8 blocks changes nothing` (Review Focus 2), `the fifth
  strike near the same hive always changes a bee`, `one bee changes per strike`.
- [ ] **Step 2: Implement:** on a lightning bolt joining the level, look only at hives within 8 blocks; each try has a
  25% chance and a counter per hive guarantees the fifth; the changed bee keeps its genes and name.
- [ ] **Step 3: Run, commit.**

### Task 6: Wild nests and the Frost Bloom

Four nests on the kit (Bloom on the ground among flowers in flower forests; Glow on the ceilings of lush caves; Frost
on packed ice or snow in snowy slopes, ice spikes and frozen peaks; Gale on stone in windswept hills and stony peaks),
each with its biome tag, placed feature (count 1), biome modifier, Bumblezone tag and config line. Frost Bloom grows
wild only in frozen biomes and has a potted version. Selftest: each nest holds its bees, refills only in its biomes,
and its config line is read (Review Focus 5).

### Task 7: Recipes in other mods (preview first)

Proposed list (20 Dec, for the owner's OK). Iron's Spells makes its runes from "focus" item tags
(`irons_spellbooks:<school>_focus`, checked in its 1.20.1 source: ice is Frozen Bone, lightning is Bottle o'
Lightning, nature is Poisonous Potato), so joining a tag is the smoothest link.

- **Verdant Pollen:** used on a crop it grows two stages; Farmer's Delight Organic Compost (four in place of the tree
  bark); Ars Nouveau Earth Essence (Imbuement Chamber: source gem with Verdant Pollen on the pedestals); Iron's Spells
  nature focus.
- **Glow Wax:** in `forge:wax` (works wherever Productive Bees takes wax); Glow Wax and string make two candles.
- **Frost Pollen:** Ars Nouveau Water Essence (as above); Iron's Spells ice focus (Ice Runes, ice upgrades).
- **Storm Pollen:** Ars Nouveau Air Essence (as above); a second Storm Charge recipe (two Storm Pollen, redstone and
  gunpowder make four), which makes our Stormcharged Arrows.
- **Storm Essence:** Iron's Spells lightning focus (Lightning Runes, lightning upgrades); the Storm set in phase 5.

One page listing every recipe (Verdant Pollen fertiliser and compost, Ars Nouveau imbuement recipes for Earth, Water
and Air Essence, Iron's Spells Permafrost Shard and Lightning Rune, Glow Wax candles) with ids checked against the
installed mods; each recipe carries a `forge:mod_loaded` condition. Built after the owner approves the page.

### Task 8: Field Guide, Jade, quests, review and handoff

Field Guide entries per bee with its flower, nest, products, job and cross hint; Jade lines; side quests appended in
`tools/mb_quests.py` (ids only added); a final whole-branch review on the most capable model; a handoff for Main and
the PC test list. Ask the owner before any PC test.

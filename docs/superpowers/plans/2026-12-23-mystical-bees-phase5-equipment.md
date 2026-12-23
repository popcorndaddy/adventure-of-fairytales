# Mystical Bees Phase 5 (Equipment) Implementation Plan

> **Status (23 Dec 2026):** APPROVED (owner approved every part of phase 5 on 22 and 23 Dec). DONE on the branch, READY FOR MAIN (board #213, handoff 2026-12-23). Not built here.

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the approved Soulforged and Stormforged sets on the shared baseline: ingots, normal-shape recipes, Charge and Souls, the new weapons with their 3D models, worn armour art, book, quests and self-test. The Hive Altar waits for the owner's answers and is not in this plan.

**Architecture:** Pure rule classes (no Minecraft imports) hold every number and decision and are tested with the javatest runners. Thin Forge classes call them: `sets/` holds what both sets share (baseline armour, built-in enchantments, magic attributes, the per-player meter storage), `storm/` and `soul/` hold each set's items and events. Art comes from the approved scripts in `tools/quality/batch5_soulforged/`, which write straight into `res/`.

**Tech Stack:** Forge 1.20.1 (47.4), Mojang names, Mystical Agriculture (essence items, infusion recipes), Iron's Spells (attributes, optional), Ars Nouveau (mana attribute, optional), Python 3 + Pillow generators. No Gradle here: syntax via `sh .superpowers/syncheck.sh`, data via `python3 tools/ci/run_checks.py`, rules via the javatest runners; Main builds with `tools/build_mod.sh`.

**Spec:** `docs/superpowers/specs/2026-12-22-mystical-bees-phase5-equipment-scope.md` (sections A, E, F and the owner's answers), with the design bible section 13 (`docs/superpowers/specs/2026-12-17-mystical-bees-design-bible.md`).

## Global Constraints

- Baseline for every set: armour 7, 12, 10, 7 (36); toughness 20 (5 a piece); knockback resistance 40% (10% a piece); unbreakable.
- Built in: Protection V every piece; Respiration III and Aqua Affinity (helmet); Swift Sneak III (leggings); Feather Falling IV and Depth Strider III (boots).
- Magic per piece: +125 Iron's max mana, +5% school spell power, +50 Ars max mana. Full set: +25% school spell power, +15% school resistance. Storm school: lightning. Soulforged school: blood (Iron's necromancy school; my ruling, report it).
- Owner's extras: +1 heart (2 health) and 10% magic resistance per piece (full set +4 hearts, 40%).
- Set ingot on Mystical Agriculture's Infusion Altar: Netherite Ingot in the middle; around it 2 Insanium Ingots, 2 family essence, 2 hybrid essence, 2 rare item. Stormforged: Storm Essence, Stormbloom Essence, Charged Pollen. Soulforged: Duskshade Essence, Ectoplasm, Soul Wax.
- Armour in normal shapes (helmet 5, chestplate 8, leggings 7, boots 4 ingots). Weapons in shapes that look like the item, blaze rod handles (Storm), bone handles (Soulforged); never fill the 3x3 by default.
- Existing item ids `stormforged_helmet/chestplate/leggings/boots/shield` stay (saves keep them). Retired and deleted outright: `stormforged_sword`, `stormforged_axe`, `stormforged_bow`, `stormforged_shovel`, every `stormforged_*_plating`, `stormforged_plate`, the `storm_core` template and their smithing recipes.
- Weapon damage is one shared provisional tier until the owner's PC comparison: hammer 20 (speed 0.9), scythe 16 (1.1), spear 14 melee / 16 thrown. Mark these provisional in the handoff.
- Informational text plain, not medieval. Ask the owner before any PC test. Push finished work without asking.

## Review Focus

1. A player wearing two sets mixed (2 Storm + 2 Soul): baseline stats count per piece, set bonuses need four of one set. Test in Task 1.
2. Charge or Souls on death, dimension change and logout: kept on logout and dimension change, cleared on death. Test in Task 3.
3. Spear thrown by a player who then dies or logs out: the spear drops as an item, never lost. Test via self-test step in Task 5.
4. Last Breath with Totem of Undying in hand: the totem fires first; Last Breath only on a death the totem did not stop. Test in Task 7.
5. Ghost bees from Souls or the staff in peaceful or with no hostiles near: they still expire on time and never attack players, pets or villagers. Test in Task 7 (rules) and self-test.

---

### Task 1: Shared set baseline (`sets/`)

**Files:**
- Create: `mysticalbees-mod/src/com/aof/mysticalbees/sets/SetRules.java` (pure), `sets/SetArmorItem.java`, `sets/SetMaterial.java`, `sets/SetMagic.java`, `sets/SetEnchants.java`
- Modify: `storm/StormArmor.java`, `storm/StormMaterials.java`, `storm/StormEnchants.java` (deleted: replaced by `SetEnchants`), `storm/StormAbilities.java` (magic resistance now from `SetRules`)
- Test: `tools/bench/javatest/SetRulesTest.java`, `tools/bench/javatest/run_sets.sh`

**Interfaces:**
- Produces: `SetRules.DEFENCE = {7,12,10,7}` (head..feet), `TOUGHNESS_PER_PIECE = 5`, `KNOCKBACK_PER_PIECE = 0.10`, `HEALTH_PER_PIECE = 2.0`, `MAGIC_RESIST_PER_PIECE = 0.10`; `static double magicResist(int pieces)`; `static boolean fullSet(int piecesOfOneSet)`; `enum SetId { STORM, SOUL }`; `SetArmorItem(SetId set, ArmorItem.Type type)` with `static int pieces(Player p, SetId set)` and `static boolean fullSet(Player p, SetId set)`.

- [ ] **Step 1: Write `SetRulesTest`** asserting: total defence 36; `magicResist(0)==0`, `magicResist(2)==0.20`, `magicResist(4)==0.40`; `fullSet(3)==false`, `fullSet(4)==true`; knockback total 0.40; mixed 2+2 gives `magicResist(4)==0.40` but neither set full.
- [ ] **Step 2: Run `sh tools/bench/javatest/run_sets.sh`**, expect a compile failure (no `SetRules`).
- [ ] **Step 3: Implement `SetRules`**, then `SetMaterial` (defence from `SetRules`, toughness 5, enchantment value 30, equip sound netherite), `SetArmorItem extends` Mystical Agriculture's essence armour (keeps 3 augment slots, tier 5), unbreakable, adds health, knockback and the magic modifiers from `SetMagic` (Iron's mana, school power, Ars mana: looked up by registry name, skipped when the mod is absent), `SetEnchants` built-in levels per slot from the constraints. `StormArmor` becomes four thin subclasses of `SetArmorItem(STORM, …)`; magic resistance in `StormAbilities` reads `SetRules.magicResist(pieces of any set)`.
- [ ] **Step 4: Run the test, `syncheck.sh` and `run_checks.py`**; expect PASS, no syntax errors, 0 problems.
- [ ] **Step 5: Commit** "Sets: shared baseline; Stormforged armour moved onto it".

### Task 2: Ingots and recipes; retire the old chain

**Files:**
- Create: `tools/mb_sets.py` (generator for everything data in Tasks 2 to 8: item models, recipes, lang, tags)
- Modify: `MysticalBees.java` (register `stormforged_ingot`, `soulforged_ingot`; remove retired items), delete retired recipe and model JSON and textures, `compat/MBJeiData.java`
- Test: `tools/ci/run_checks.py` (recipe references resolve)

**Interfaces:**
- Produces: items `mysticalbees:stormforged_ingot`, `mysticalbees:soulforged_ingot`; recipes `recipes/infusion/<set>_ingot.json`, `recipes/sets/<item>.json`.

- [ ] **Step 1: Write the generator's recipe table** (infusion per the constraints; armour normal shapes; weapons: hammer `III / .R. / .R.` with blaze rods, spear `..I / .R. / R..`, staff `.I. / .R. / .R.` with the ingot head; scythe `II. / ..B / .B.`-style with bones, Gravecaller `.I. / .B. / .B.`, bow `.IS / B.S / .IS` with string, shields `IBI / III / .I.` shapes as items look).
- [ ] **Step 2: Run `python3 tools/mb_sets.py` then `run_checks.py`**; expect the new JSON written and 0 problems; grep confirms no file still names a retired id.
- [ ] **Step 3: Commit** "Sets: ingots on the Infusion Altar, normal-shape recipes; old plating chain removed".

### Task 3: Charge and Souls meters

**Files:**
- Create: `sets/MeterRules.java` (pure), `sets/Meters.java` (player persistent data, sync packet), `net/MeterSync.java`, `client/MeterHud.java`
- Test: `tools/bench/javatest/MeterRulesTest.java`, `run_meters.sh`

**Interfaces:**
- Produces: `MeterRules.CHARGE_MAX = 100`, `chargeGain(Source s, boolean raining)` with `Source {HIT, HAMMER_HIT, BLOCK}` giving 5, 8, 5 (doubled in rain); `THUNDER = 100` (fill); `SOULS_MAX = 20`, `soulGain(SoulSource s)` with `{KILL=1, SCYTHE_KILL=2, BLOCK=1}`; `static int add(int now, int gain, int max)`, `static boolean canSpend(int now, int cost)`. `Meters.charge(Player)`, `Meters.souls(Player)`, `Meters.addCharge(ServerPlayer,int)`, `Meters.spendCharge(ServerPlayer,int): boolean`, same for souls; kept on logout and dimension change, cleared on death (Review Focus 2).

- [ ] **Step 1: Write `MeterRulesTest`**: rain doubles; add caps at max; spend fails below cost; thunder fills to 100; souls cap 20.
- [ ] **Step 2: Run, expect failure. Step 3: implement. Step 4: run tests, syncheck. Step 5: commit** "Sets: Charge and Souls".

HUD: a thin bar above the hotbar while holding a set weapon or wearing two or more pieces; cyan for Charge, pale soul blue for Souls.

### Task 4: Stormforged weapons

**Files:**
- Create: `storm/ThunderHammer.java`, `storm/TempestSpear.java`, `storm/ThrownTempestSpear.java`, `storm/StormcallerStaff.java`
- Modify: `storm/StormWeapons.java` (keeps only the Bulwark), `storm/StormAbilities.java` (chain lightning reused: `static void chain(ServerLevel, LivingEntity source, LivingEntity first, int maxTargets)`), `storm/StormEffects.java`, `species/MBEntities.java`
- Test: `tools/bench/javatest/StormRulesTest.java`, `run_storm.sh` with `storm/StormRules.java` (pure)

**Interfaces:**
- Produces: `StormRules.HAMMER_CHAIN = 3`, `SLAM_RADIUS = 5`, `SLAM_COST = 100`, `STAFF_COST = 50`, `DASH_COST = 30`, `DASH_COOLDOWN_TICKS = 60`, `boolean slamReady(int charge, boolean crouching, boolean onGround)`, `boolean spearCallsLightning(int charge)` (true at 100), `float spearSpeed(boolean raining)` (2.5, 3.0 in rain).

- [ ] **Step 1: Write `StormRulesTest`** for every value and both booleans' edge cases (99 charge, airborne slam).
- [ ] **Step 2: fail; Step 3: implement** the rules, then the items: hammer hits chain to 3; crouch + attack on the ground at full Charge slams (shockwave, knockback, a strike on each hostile in 5 blocks, Charge to 0). Spear: trident-like throw, returns to the thrower (dropped as an item if the thrower is gone: Review Focus 3), lightning where it lands at full Charge (spends it), faster in rain. Staff: right-click with 50 Charge casts chain lightning at the looked-at mob (or nearest hostile in 12 blocks), no mana; carries Iron's lightning-school staff attributes when Iron's is loaded. Bulwark: blocked hits add Charge; blocking at full Charge releases a thunderclap (knockback 4 blocks, Charge to 0).
- [ ] **Step 4: tests, syncheck. Step 5: commit** "Stormforged: Thunderstrike Hammer, Tempest Spear, Stormcaller Staff, Bulwark with Charge".

### Task 5: Stormforged full-set ability

**Files:**
- Modify: `storm/StormAbilities.java`, `net/` (dash packet), `client/ClientSetup.java` (double-tap jump in the air sends the dash), `species/jobs/` storm-guard job (Thunder Bees within 16 blocks target what hurts a full-set wearer)

- [ ] **Step 1:** extend `StormRulesTest` with `dashAllowed(int charge, long now, long lastDash, boolean onGround)` (needs 30 Charge, 60-tick cooldown, airborne).
- [ ] **Step 2-4:** fail, implement (dash: forward 1.6 velocity, lightning trail particles; lightning immunity for a full set; Thunder Bee defence), pass.
- [ ] **Step 5: commit** "Stormforged: Storm Dash, lightning immunity, Thunder Bee guard".

### Task 6: Soulforged armour and weapons

**Files:**
- Create: `soul/SoulArmor.java` (four `SetArmorItem(SOUL, …)` subclasses), `soul/SoulScythe.java`, `soul/GravecallerStaff.java`, `soul/WailingBow.java`, `soul/SoulWisp.java` (entity), `soul/BoneWard.java`, `soul/SoulRules.java` (pure)
- Modify: `MysticalBees.java`, `species/MBEntities.java`, `combos/GhostBee.java` (a `summon(ServerPlayer owner, int lifeTicks)` used by both the full-Souls burst and the staff)
- Test: `tools/bench/javatest/SoulRulesTest.java`, `run_soul.sh`

**Interfaces:**
- Produces: `SoulRules.SCYTHE_HEAL_PER_HIT = 1.0f`, `SCYTHE_MAX_HEAL_PER_SWING = 3.0f`, `STAFF_COST_PER_BEE = 5`, `STAFF_MAX_BEES = 3`, `FULL_BURST_BEES = 3`, `BURST_TICKS = 300` (15 s), `WISP_RANGE = 12`, `WISP_DAMAGE = 4f`, `LAST_BREATH_COOLDOWN = 6000` (5 min), `LAST_BREATH_HEALTH = 8f` (4 hearts); `int beesFor(int souls)`; `boolean lastBreath(boolean fullSet, long now, long lastUsed, boolean totemUsed)`.

- [ ] **Step 1: Write `SoulRulesTest`**: heal cap per swing; `beesFor(4)==0`, `beesFor(15)==3`, `beesFor(20)==3`; Last Breath false when the totem fired (Review Focus 4), false inside the cooldown, true otherwise for a full set.
- [ ] **Step 2: fail. Step 3: implement**: scythe sweep heals per mob hit, kills give 2 Souls; staff right-click spends 5 Souls a bee (up to 3), Iron's blood-school staff attributes when loaded; bow arrows that hit leave a wisp that seeks the nearest hostile in 12 blocks (never players, pets, villagers: Review Focus 5); Bone Ward block gives 1 Soul; full Souls on a kill bursts 3 ghost bees for 15 s; Last Breath on a lethal hit (after totems) leaves the player at 4 hearts, once per 5 minutes, with a soul flash.
- [ ] **Step 4: tests, syncheck. Step 5: commit** "Soulforged: armour, Soul Scythe, Gravecaller Staff, Wailing Bow, Bone Ward, Souls and Last Breath".

### Task 7: Art into the game

**Files:**
- Modify: `tools/quality/batch5_soulforged/*.py` (add `--write` to put textures and model JSON into `res/`), `client/StormGlowLayer.java` → `client/SetGlowLayer.java` (one layer for both sets, reads a per-set table), `client/StormAccents.java` (keeps Storm), create `client/SoulAccents.java` (from `accents.java()` output), `client/StaffRenderer.java` (BEWLR: GUI, ground and frame draw the flat or 3D model; hands draw the body and spin the skull or orb with game time and a bob, plus two billboard flames or sparks at full brightness), `client/TempestSpearRenderer.java`, `client/ClientSetup.java`
- Test: `run_checks.py` (every model and texture a JSON names exists)

- [ ] **Step 1: Write every texture and model** with the scripts' `--write`; models: hammer, spear and Stormcaller use their 3D JSON with a `gui` display rotation (Iron's staff angles); Gravecaller and Stormcaller items use `builtin/entity` with display transforms for the BEWLR; the scythe, bow (+3 pulling), armour icons and ingots are flat 32 px; armour layers, glow layers and accents go to `textures/models/armor/soulforged_*`; the Bone Ward uses the vanilla shield model with its texture.
- [ ] **Step 2: run `run_checks.py`**, expect 0 problems. **Step 3: commit** "Phase 5 art in the game".

### Task 8: Book, quests, JEI, self-test, review, handoff

**Files:**
- Modify: `tools/mb_book.py` (Stormforged pages rewritten for Charge and the new weapons; a Soulforged category), `tools/mb_quests.py` (one quest per ingot, per set, per weapon line), `SelfTest.java` (craft each ingot through the infusion recipe manager, wear a full set and read the attributes, add and spend Charge and Souls, throw a spear and check it returns or drops), `docs/handoff/2026-12-23-mystical-bees-phase5-equipment.md`, `docs/SYNC-BOARD.md` (row #213 READY FOR MAIN)

- [ ] **Step 1:** generators, then `run_checks.py` 0 problems, all javatest runners pass, syncheck clean.
- [ ] **Step 2:** whole-branch review (one fresh reviewer, most capable model); fix Critical and Important with a test each.
- [ ] **Step 3:** handoff (what's untested in game, the provisional damage tier, the blood-school ruling, the Hive Altar still waiting), board row #213, commit and push.

### Task 9: Hive Altar (owner, 23 Dec: "8 at once, every recipe")

**Files:**
- Create: `altar/HiveAltarRules.java` (pure), `altar/HiveAltarBlock.java`, `altar/HiveAltarBlockEntity.java`, `altar/HivePedestalBlock.java`, `altar/HivePedestalBlockEntity.java`, `altar/HiveAltarCoreItem.java`, `client/HiveAltarRenderer.java`
- Test: `tools/bench/javatest/HiveAltarRulesTest.java`, `run_altar.sh`

**Interfaces:**
- Produces: `HiveAltarRules.MAX_BATCH = 8`; `int batch(int centreCount, int[] pedestalCounts, int[] needed)` = the smallest of the centre stack, each pedestal's stack divided by what the recipe needs there, and 8; at least 1 when a single craft fits.

- [ ] **Step 1: Write `HiveAltarRulesTest`**: 8 of everything gives 8; 64 gives 8; one pedestal with 3 gives 3; an empty pedestal the recipe needs gives 0; a pedestal the recipe doesn't use is ignored.
- [ ] **Step 2: fail. Step 3: implement**: the Hive Altar Core (infusion: Crownflower Essence in the middle, the seven other hybrid essences and a Nether Star around it; my ruling for the eighth slot, report it). Right-clicking an assembled Mystical Agriculture Infusion Altar with the Core swaps the altar and its 8 pedestals for Hive versions (keeping their items); pedestals hold a stack each and show it; the altar runs any of Mystical Agriculture's infusion recipes for `batch(...)` crafts at once with the same activation as Mystical Agriculture's altar; bees circle it while crafting; breaking it drops the Core and the stacks. No screen.
- [ ] **Step 4: tests, syncheck. Step 5:** art preview of the Core and the Hive Altar and Pedestals goes to the owner before the textures are final; commit "Hive Altar: up to 8 crafts at once".

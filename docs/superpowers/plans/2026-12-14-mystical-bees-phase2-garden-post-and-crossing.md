# Mystical Bees Phase 2: The Garden Post and Crossing — Implementation Plan

> **Status (16 Dec 2026):** IMPLEMENTED and RELEASED in Mystical Bees 1.3.0; the old-save Cross Stake check passed on the bench. Not VERIFIED IN-GAME.

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The Cross Stake becomes the Garden Post (one charm on its hook, 7x7 effect, charms never wear out), and new hybrid seeds are found by crossing two different Thriving crops in the open field, explained in JEI and the field guide.

**Architecture:** The pure rules (which pairs cross, when a cross may roll, the post's reach, how charms change numbers) live in one plain-Java class, `garden/CrossRules`, unit-tested with `tools/bench/javatest`. The post is a block with a block entity on its bottom piece that holds one charm; an in-memory `garden/PostIndex` per level (kept by the block entity's load and removal) answers "which charms reach this crop" without scanning blocks. Bees remember the last Thriving crop they pollinated (entity persistent data), and `Pollination.visit` rolls a cross when the next one is a different kind nearby. Everything in game is checked by new `/mysticalbees selftest` steps.

**Tech Stack:** Forge 1.20.1 (47.4.x), Mojang mappings, `tools/build_mod.sh` (no Gradle); Mystical Agriculture API; Productive Bees (`PBCompat`); JEI API (new `compat/MBJeiPlugin`); Patchouli book from `tools/mb_book.py`; FTB Quests from `tools/mb_quests.py`.

**Spec:** `docs/superpowers/specs/2026-12-13-mystical-bees-rebuild-design.md` — build-order step 2, sections 2.3 (crossing) and 2.5 (Garden Post), with the section 8 rules for existing worlds. Section 2.4 (bee jobs and pairs) gets its own plan after this one, because it touches all 23 bees and the centrifuge data and can be reviewed on its own.

## Owner questions

Answered 14 Dec (Colten: "i like it"): all six suggested answers approved. He added: "make sure the flowers get a re design to look FAR better than they do. they should resemble the mystical agg flowers mostly." (Task 1, Step 2b.)

1. **Hybrid pollens.** Suggested: the existing pollens become the hybrids' pollens, keeping their ids: Bloom = Honeybloom, Warding = Wardlace, Charged = Stormbloom, Sovereign = Crownflower. A Thriving hybrid crop sometimes drops its pollen at harvest, and that pollen hangs on a post as the Hybrid Pollen charm. This keeps every Storm gear recipe working unchanged.
2. **Crownflower before the Grand Apiary.** Suggested: keep its infusion recipe until phase 4 builds the Grand Apiary, so Storm gear stays reachable meanwhile.
3. **Cinderbloom, Tidebloom, Stonebloom.** Suggested: add them with their paths (step 5), since the spec wants every hybrid to have a visible use and their paths don't exist yet.
4. **Honeybloom's "flower crop".** Suggested: a block tag `mysticalbees:flower_crops` holding Mystical Agriculture's flower-themed crops found on the bench plus vanilla Torchflower and Pitcher crops; other packs can add to it.
5. **Starting numbers (all config).** Suggested: two crops cross when within 2 blocks of each other (at most one block between) and the same bee pollinates both within 60 s; 5% chance per qualifying visit, ×5 with the matching Hybrid Pollen charm; a crop gives at most one hybrid seed per growth (until harvested); Honeycomb Wreath +0.25 extra-stage chance per growth; Essence Charm +0.05 per MA tier (Inferium 0.05 … Insanium 0.30) on the harvest extra-essence chance of every MA crop in range; Bloom Bundle makes Thriving last 1.5×; hybrid pollen drops at 0.15 per Thriving hybrid harvest; the same charm on two overlapping posts counts once.
6. **When to build.** Spec step 1 says phase 1 is shown in game before more. Suggested: write and test phase 2 here now, and send it to Main only after Colten has seen phase 1 in game.

## Global Constraints

- Bees, posts and charms only ever help: nothing makes a crop grow slower or drop less than without this mod.
- Charms never wear out, are never consumed by use, and one post holds exactly one charm (owner, 13 Dec).
- Post reach is 7x7: |dx| ≤ 3 and |dz| ≤ 3 from the post's bottom piece, dy from -1 to +1 (the Cross Stake's reach today).
- Crossing happens in the open field; no block or machine is needed for it.
- Honeybloom keeps its infusion recipe; Wardlace's and Stormbloom's infusion recipes are deleted (spec 2.3). Crownflower per owner question 2.
- Existing worlds: placed Cross Stakes become Garden Posts with their facing kept, Cross Stake items become Garden Post items, and no other item id changes in this phase.
- Informational text (field guide, tooltips, JEI, quests) is written plainly, not in a medieval voice.
- Art is researched, hand-drawn per `docs/art/style-guide.md`, checked at true GUI size, and shown to Colten as a preview; it goes in only after his approval. Motion follows `docs/animation-directive.md`.
- Replaced code and files are deleted, not kept. No reference to `cross_stake`, `CrossStakeBlock`, `Pollination.Cross` or `CROSSES` remains except the remap entry.
- Must work in other packs: JEI and Jade are optional (`ModList` guarded), the flower list is a tag.
- Builds and in-game tests run where the toolchain is; Main builds, bumps the version and releases; testing on Colten's PC is asked for first.
- Commit by path, end messages with `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`, push to `claude/project-thread-874y6f` after each commit.

## Review Focus

1. **A bee that pollinates crop A, then a far-away crop B** of another kind gives no seed (not side by side). Test in Task 2 (`CrossRules`) and Task 5 (selftest).
2. **One bee going back and forth between two crops** can't farm seeds: each crop gives at most one seed until it is harvested or broken. Test in Task 5.
3. **A post that is broken, or whose charm is taken off,** stops affecting crops at once, and a post in a chunk that unloads and reloads affects crops again. Test in Task 3.
4. **Old worlds:** a placed three-piece Cross Stake loads as a three-piece Garden Post facing the same way, and a Cross Stake item in a chest becomes a Garden Post item. Test in Task 3.
5. **Two overlapping posts with the same charm** count once; two posts with different charms both apply. Test in Task 2 and Task 4.

---

### Task 1: Art previews for the post and charms

**Files:**
- Create: `tools/quality/garden_post.py` (pixel grids → textures and preview sheets), `previews/phase2/*.png` (not shipped)

- [ ] **Step 1:** Research: Supplementaries' hanging signs and flower boxes, Farmer's Delight's rope and canvas, vanilla lantern chains and the current Cross Stake model. Note what makes each read at 16 px.
- [ ] **Step 2:** Draw the Garden Post (three pieces, wooden post, a hook at the top that a charm hangs from) and the charms: Honeycomb Wreath, Bloom Bundle, and one Essence Charm per tier (Inferium, Prudentium, Tertium, Imperium, Supremium, Insanium) in each tier's essence colours. The four pollens keep their current textures.
- [ ] **Step 2b:** Redraw the four hybrid flower blocks (`honeybloom_flower`, `stormbloom_flower`, `wardlace_flower`, `crownflower_flower`) from scratch so they mostly resemble Mystical Agriculture's crop flowers (study MA's crop flower textures first), each in its hybrid's colour. Show old and new side by side in the preview, in a slot and placed in the world.
- [ ] **Step 3:** Render a preview sheet: each item in an inventory slot on Minecraft gray at 1× and 4× with a pixel grid, beside vanilla and Supplementaries references, plus the post in a farm scene mock with a charm hanging.
- [ ] **Step 4:** Send the sheet to Colten and wait. Redraw rejected pieces from scratch. Only approved art goes on to Task 3.

### Task 2: Crossing and charm rules (plain Java)

**Files:**
- Create: `mysticalbees-mod/src/com/aof/mysticalbees/garden/CrossRules.java` (no Minecraft imports)
- Create: `tools/bench/javatest/CrossRulesTest.java`, `tools/bench/javatest/run_cross.sh` (same shape as `run_garden.sh`)

**Interfaces:**
- Produces:
  - `record Hybrid(String result, String parentA, String parentB)` where a parent starting with `#` means "any crop in this tag"; `static Hybrid match(List<Hybrid> table, String cropA, Set<String> tagsA, String cropB, Set<String> tagsB)` — order-independent, null when no pair matches or both crops are the same kind.
  - `static boolean sideBySide(int ax,int ay,int az, int bx,int by,int bz, int maxGap)` — true when the Chebyshev distance on x/z is ≤ maxGap + 1 and |dy| ≤ 1.
  - `static boolean inWindow(long firstTick, long secondTick, long window)`.
  - `static double crossChance(double base, boolean matchingPollenCharm, double pollenMultiplier)` — capped at 1.0.
  - `static boolean reaches(int postX,int postY,int postZ, int x,int y,int z)` — the 7x7 rule from Global Constraints.
  - `static double essenceBonus(Set<Integer> essenceCharmTiers, double perTier)` — the highest tier in range times `perTier` (same charm twice counts once; two tiers take the higher).

- [ ] **Step 1:** Write `CrossRulesTest` with checks: `"Iron and Obsidian cross into Wardlace"`, `"Order of parents doesn't matter"`, `"Two crops of the same kind don't cross"`, `"Inferium crosses with any crop in the flower tag"`, `"Crops three blocks apart are not side by side"`, `"Crops one block apart diagonally are side by side"`, `"A second visit after 60 s is outside the window"`, `"The matching pollen charm multiplies the chance by 5"`, `"Chance never exceeds 1"`, `"A crop 3 blocks out and 1 up is in reach"`, `"A crop 4 blocks out is out of reach"`, `"Two Inferium charms count once"`, `"Imperium and Inferium charms give Imperium's bonus"` (0.20 with perTier 0.05).
- [ ] **Step 2:** Run `bash tools/bench/javatest/run_cross.sh`. Expected: compile failure (no `CrossRules`).
- [ ] **Step 3:** Implement `CrossRules`.
- [ ] **Step 4:** Run `run_cross.sh` and `run_garden.sh`. Expected: all checks pass in both.
- [ ] **Step 5:** Commit and push.

### Task 3: The Garden Post replaces the Cross Stake

**Files:**
- Create: `garden/GardenPostBlock.java` (the three-piece block, moved from `CrossStakeBlock` with the same `PART` and `FACING` properties), `garden/GardenPostBlockEntity.java` (on the bottom piece; holds one `ItemStack` charm, saved to NBT, synced to clients), `garden/PostIndex.java` (per-level `Map<ChunkPos, Set<BlockPos>>`), `garden/Charms.java` (which items are charms and what each does), `client/GardenPostRenderer.java` (draws the charm hanging from the hook with a slow sway)
- Modify: `MysticalBees.java` (register `garden_post` block, item, block entity type; drop `CROSS_STAKE*`), `ForgeEvents.java` (missing-mappings remap `cross_stake` → `garden_post` for blocks and items), `Pollination.java` (delete `Cross`, `CROSSES`, `stakeNear`, `crossFor`, `activeCross` and every branch using them), `net/MBNetwork.java` (drop the cross fields from `Info`; bump `VERSION` to `"3"`), `compat/MBJadePlugin.java` (drop the cross lines), lang, blockstate/models/textures (approved art), recipe `garden_post.json` (same shape as `cross_stake.json`)
- Delete: `CrossStakeBlock.java`, `cross_stake` recipe, blockstate, models, textures and lang keys
- Test: `SelfTest.java` new step `"Garden Post"`

**Interfaces:**
- Consumes: `CrossRules.reaches`, `CrossRules.essenceBonus`.
- Produces: `PostIndex.get(ServerLevel)`; `List<ItemStack> PostIndex.charmsReaching(ServerLevel, BlockPos)` (each distinct charm item once); `Charms.isCharm(ItemStack)`; `Charms.Kind Charms.kind(ItemStack)` with `enum Kind { WREATH, ESSENCE, BLOOM, POLLEN }`; `int Charms.essenceTier(ItemStack)`; `String Charms.pollenHybrid(ItemStack)` (the hybrid crop id a pollen crosses toward).

- [ ] **Step 1:** Add selftest checks: `"A charm hangs on the post"` (use on the top piece with Bloom Bundle in hand stores it and shrinks the stack by one), `"A second charm doesn't replace the first"`, `"Sneak-use with an empty hand takes the charm back"`, `"A crop 3 blocks away sees the charm"`, `"A crop 4 blocks away doesn't"`, `"Breaking the post drops the post and its charm, and the crop stops seeing it"`, `"The index is rebuilt after the chunk reloads"` (remove the level's index entry for the chunk, call the block entity's `onLoad`, check again), `"Nothing named cross_stake is registered"`, `"A cross_stake item remaps to garden_post"` (feed the remap handler a mapping, assert the target).
- [ ] **Step 2:** Build; run `/mysticalbees selftest` on the bench. Expected: the new checks fail.
- [ ] **Step 3:** Implement the post, block entity, index, charms registry, renderer and remap; delete the Cross Stake code, data and assets; remove the cross paths from `Pollination`, `MBNetwork` and Jade.
- [ ] **Step 4:** Old-world check on the bench: load a saved test world that has a placed Cross Stake (make it with the current release jar first). Expected: three Garden Post pieces, same facing; a Cross Stake in a chest is now a Garden Post.
- [ ] **Step 5:** Build and selftest. Expected: every check passes, including all phase 1 checks except the removed cross-stake ones. `rg -n "cross_stake|CrossStake|CROSSES" mysticalbees-mod tools` finds only the remap line.
- [ ] **Step 6:** Commit and push.

### Task 4: Charm effects

**Files:**
- Modify: `garden/GardenEvents.java` (Wreath on growth, Bloom Bundle on Thriving duration), `Pollination.java` (`harvest`: Essence Charm bonus; `visit`: Bloom Bundle duration), `MBConfig.java` (section `garden_post`: `wreathChance` 0.25, `essencePerTier` 0.05, `bloomMultiplier` 1.5)
- Register the charm items in `MysticalBees.java` (`honeycomb_wreath`, `bloom_bundle`, `inferium_charm` … `insanium_charm`; Insanium only when Agradditions is loaded) with recipes from honey, wax and essence and tooltips that say the effect and the 7x7 range.

**Interfaces:**
- Consumes: `PostIndex.charmsReaching`, `Charms.*`, `CrossRules.essenceBonus`.

- [ ] **Step 1:** Selftest checks: `"The Wreath gives extra growth stages"` (chance override 1.0: one natural growth adds two stages), `"No Wreath, no extra stage"` on a plain Healthy crop, `"An Essence Charm adds essence at harvest"` (chance override 1.0: harvest gives one more essence than without), `"Two Inferium charms add one essence, not two"`, `"The Bloom Bundle makes Thriving last 1.5 times as long"`, `"A charm never leaves the post after a hundred harvests"`.
- [ ] **Step 2:** Build and selftest. Expected: the new checks fail.
- [ ] **Step 3:** Implement the effects with the config values.
- [ ] **Step 4:** Build and selftest. Expected: all pass.
- [ ] **Step 5:** Commit and push.

### Task 5: Crossing in the field

**Files:**
- Create: `garden/Hybrids.java` (the phase 2 table: Honeybloom = `mysticalagriculture:inferium` + `#mysticalbees:flower_crops`; Wardlace = `mysticalagriculture:iron` + `mysticalagriculture:obsidian`; Stormbloom = `mysticalagriculture:air` + `mysticalagriculture:redstone`), `res/data/mysticalbees/tags/blocks/flower_crops.json`
- Modify: `Pollination.java` (`visit`: remember the last Thriving crop on the bee and roll a cross; `harvest`: hybrid pollen drop), `garden/GardenData.java` (a per-plot `crossed` flag cleared on harvest or prune), `MBConfig.java` (`crossGap` 1, `crossWindowTicks` 1200, `crossChance` 0.05, `pollenMultiplier` 5.0, `pollenDrop` 0.15)
- Delete: `res/data/mysticalbees/recipes/infusion/wardlace_seeds.json`, `stormbloom_seeds.json`

**Interfaces:**
- Consumes: `CrossRules.match`, `sideBySide`, `inWindow`, `crossChance`; `PostIndex.charmsReaching`; `Charms.pollenHybrid`.
- Produces: bee persistent-data keys `mysticalbees:last_crop`, `mysticalbees:last_pos`, `mysticalbees:last_time`.

- [ ] **Step 1:** Selftest checks: `"Every hybrid parent is a crop in this pack"` (each id resolves in MA's crop registry; each tag is non-empty), `"Iron then Obsidian drops a Wardlace seed between them"` (chance override 1.0; an item entity with `wardlace_seeds` within 1 block of the midpoint), `"Obsidian then Iron works too"`, `"Iron then Iron drops nothing"`, `"Crops three blocks apart drop nothing"`, `"A second visit after the window drops nothing"`, `"A crop that already gave a seed gives no second one before harvest"`, `"A Healthy parent drops nothing"`, `"Warding Pollen on a post raises the Wardlace chance five times"` (read the chance the roll used), `"A Thriving Stormbloom harvest can drop Charged Pollen"`, `"Wardlace and Stormbloom have no infusion recipe; Honeybloom still has one"`.
- [ ] **Step 2:** Build and selftest. Expected: the new checks fail.
- [ ] **Step 3:** Implement crossing and the pollen drops; delete the two infusion recipes.
- [ ] **Step 4:** On the bench, list MA's registered crops (with Agradditions and Adaptations) into `tools/bench/results/ma_crops.txt` and confirm every parent and the flower tag entries are there. If one is missing, stop and ask Colten for a replacement pair.
- [ ] **Step 5:** Build and selftest. Expected: all pass.
- [ ] **Step 6:** Commit and push.

### Task 6: JEI pages

**Files:**
- Create: `compat/MBJeiPlugin.java` (`@JeiPlugin`, loaded only when JEI is present), `compat/CharmCategory.java`, `compat/CrossingCategory.java`
- Modify: lang

- [ ] **Step 0:** Check the JEI API jar is on the build classpath (`ls $TC/moj | grep -i jei`). If not, add it the way the other compile-only jars are added in `tools/build_mod.sh`.
- [ ] **Step 1:** Garden Post charms page: catalyst Garden Post; one recipe per charm showing the charm and its effect in one plain line ("Crops grow faster", "+0.10 chance of extra essence", "Thriving lasts 1.5 times as long", "Crossing toward Wardlace is 5 times as likely") and "Reaches 7x7 around the post".
- [ ] **Step 2:** Crossing page: parent seed + parent seed → hybrid seed, with "Both Thriving, side by side, pollinated by the same bee" and the chance.
- [ ] **Step 3:** Build, open JEI on the bench client if one is available, otherwise selftest `"JEI plugin loads"` (the plugin class resolves and registers both categories without error). Expected: pass.
- [ ] **Step 4:** Commit and push.

### Task 7: Field guide, quests, handoff

**Files:**
- Modify: `tools/mb_book.py` (new entries "The Garden Post" with the charm list and a 7x7 diagram, and "Crossing" with the hybrid table; the Cross Stake entries and the stake-based cross entries deleted; Wardlace's and Stormbloom's pages show crossing instead of infusion), `tools/mb_quests.py` (the Cross Stake quest becomes "Hang a Charm"; a new "Your First Hybrid" quest after "A Thriving Crop"), `docs/SYNC-BOARD.md`, new `docs/handoff/2026-12-XX-mystical-bees-phase2.md`
- Regenerate the book and quest files.

- [ ] **Step 1:** Update and regenerate; run the book JSON parse check (`python3 -c` load of every generated file). Expected: "book ok".
- [ ] **Step 2:** `rg -n "Cross Stake|cross stake" mysticalbees-mod tools overrides` finds nothing.
- [ ] **Step 3:** Write the handoff (what changed, what Main builds and tests, what's untested) and the board line asking Main to build, selftest and release.
- [ ] **Step 4:** Commit and push.

## After the last task

Final whole-branch review on the most capable model with the Review Focus list, one fix pass, then the handoff to Main.

# Leafy Quartermaster, Phase 1 (categories): Implementation Plan

> **Status (16 Dec 2026):** UNVERIFIED: storage was simplified on 13 Dec (Leafy sorts by resemblance), so this plan may be replaced. Main to confirm before anyone works from it.

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Leafy files every item in the pack into the user's categories, with fallback families, and never drops an
item into an unrelated chest.

**Architecture:** A new `LeafyCategories` class owns the categories, their families and the classification rules
(tags first, then whole words of the item id, then item class). `OrganizeChestsGoal` asks it for categories and
fits. A server command, `/leafy categories`, dumps every registered item's category to a TSV file, so the bench can
check the real pack.

**Tech Stack:** Java 17, Forge 1.20.1 (`tools/build_mod.sh`); Python bench (`tools/bench`).

**Spec:** `docs/superpowers/specs/2026-12-06-leafy-quartermaster-design.md`

## Global Constraints

- **Categories (ids are stable, they are saved in data later):** `blocks`, `workstations`, `lighting`, `redstone`,
  `minerals`, `gems`, `books`, `weapons`, `armor`, `tools`, `trinkets`, `potions`, `food`, `farming`, `misc`.
- **Families (the fallback):**

  | Family | Categories |
  |---|---|
  | building | blocks, workstations, lighting, redstone |
  | minerals | minerals, gems |
  | gear | weapons, armor, tools, trinkets |
  | provisions | food, farming, potions |
  | books | books |
  | misc | misc |

- **Fit order** (higher wins):

  | Chest | Score |
  |---|---|
  | Labelled for the category and already holds the exact item | 100 |
  | Labelled for the category | 90 |
  | Themed for the category and already holds the exact item | 80 |
  | Themed for the category | 70 |
  | Labelled or themed for the same family | 50 |
  | Not for the category or family, but already holds the exact item | 40 |
  | Anything else | 0 (never) |

- **No random chest.** The "emptiest unsorted chest" fallback is removed. An item with no fit stays in his backpack,
  and he doesn't pick it up again for two minutes. (Phase 2 sends these to the crate's unsure slots.)

## Review Focus

1. **Placeable non-blocks.** Torch, lantern, sign, rail, painting, item frame and flower pot must not be `blocks`.
   Pinned by the bench test's expectation table.
2. **Workstations.** Enchanting table, anvil, furnace, crafting table and modded machines (block entities with a
   menu) must not be plain blocks.
3. **Mod items with misleading names.** Pinned by `expect` rows taken from the pack.
4. **Ping-pong.** A family-fit chest must never pull an item out of an exact-category chest. Pinned by the scenario:
   one exact chest and one family chest, and the item stays in the exact one.
5. **No item ever left in a chest of an unrelated family.** Checked by the scenario dump.

---

### Task 1: `LeafyCategories` and the dump command

**Files:**
- Create: `buddies-mod/src/com/aof/buddies/leafy/LeafyCategories.java`
- Create: `buddies-mod/src/com/aof/buddies/leafy/LeafyCommand.java`
- Modify: `OrganizeChestsGoal.java`, which uses the new class and drops its old `category()`
- Test: `tools/bench/test_categories.py`

**Interfaces:**
- Produces:
  - `static String category(ItemStack s)`
  - `static String family(String category)`
  - `static int fit(String chestCat, boolean labelled, String itemCat, boolean holdsSame)`
  - the command `/leafy categories` (op level 2), which writes `leafy_categories.tsv` (`item_id<TAB>category`) to the
    server directory.

- [ ] **Step 1: Write the bench test.** It asserts an expectation table against the TSV.
  - Vanilla rows:

    | Category | Items |
    |---|---|
    | lighting | torch, lantern, oak_sign, painting, flower_pot, candle |
    | redstone | rail, minecart, redstone_torch, repeater |
    | workstations | enchanting_table, anvil, furnace, crafting_table, smithing_table |
    | minerals | amethyst_shard, gunpowder, iron_ore, raw_iron, iron_ingot, coal, redstone, quartz |
    | gems | diamond, emerald |
    | books | book, enchanted_book, writable_book |
    | misc | string, rotten_flesh, kelp, bone, stick |
    | food | bread, cooked_cod |
    | farming | wheat_seeds, oak_sapling |
    | blocks | oak_planks, stone, glass |
    | weapons | iron_sword, bow |
    | armor | iron_helmet |
    | tools | iron_pickaxe |
    | potions | potion |

  - Modded rows: `irons_spellbooks:*spell_book*` is books, `create:mechanical_bearing` is workstations or blocks,
    `create:belt_connector` is not trinkets.
  - Coverage: at most 15% of all items fall in `misc`.
- [ ] **Step 2: Run it against the current jar.** Expected: FAIL (the command doesn't exist).
- [ ] **Step 3: Implement both classes.** Build with `tools/build_mod.sh`, install on the bench, restart.
- [ ] **Step 4: Run the test.** Expected: PASS. Look at the 40 most common `misc` mod namespaces and add tag or word
  rules for any whose items have an obvious home.
- [ ] **Step 5: Commit.**

### Task 2: Fits, families, no random chest

**Files:**
- Modify: `OrganizeChestsGoal.java` (`fit`, `place`, `findChest` step 1)
- Test: `tools/bench/leafy_scenario.py` (gains a family chest and an exact chest)

- [ ] **Step 1: Extend the scenario.**
  - Add a chest labelled `armor` (frame: iron_helmet) and one labelled `weapons`.
  - C_mixed gains an iron_pickaxe (tools: no tools chest exists, so the family fit sends it to the armor or weapons
    chest) and a torch (lighting: no chest at all, so it stays where it is).
- [ ] **Step 2: Run it on Task 1's jar.** Record the result.
- [ ] **Step 3: Implement fits by family; remove the emptiest-chest fallback.**
- [ ] **Step 4: Run it.** Expected:

  | Item | Ends up |
  |---|---|
  | pickaxe | the weapons chest (gear family) |
  | torch | stays in C_mixed |
  | sword | the weapons chest |
  | helmet | the armor chest |
  | food | the food chest |

  Nothing moves twice.
- [ ] **Step 5: Commit, then show the user the before and after.**

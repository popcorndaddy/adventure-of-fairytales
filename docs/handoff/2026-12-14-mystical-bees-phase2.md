# Mystical Bees phase 2: Garden Post and crossing (Duet → Main, 14 Dec 2026)

Branch: `claude/project-thread-874y6f` (on top of phase 1). Design: `docs/superpowers/specs/2026-12-13-mystical-bees-rebuild-design.md`.
Plan: `docs/superpowers/plans/2026-12-14-mystical-bees-phase2-garden-post-and-crossing.md`.

**Nothing here has been built or run in game.** This environment has no Forge toolchain and no bench server. The plain-Java
tests pass (`tools/bench/javatest/run_cross.sh` 21/21, `run_sway.sh` 7/7, `run_garden.sh` 14/14); everything that needs
Minecraft is Main's. **The owner wants phase 2 sent only after he has seen phase 1 in game**, so build and test phase 1
first (`docs/handoff/2026-12-14-mystical-bees-phase1.md`).

## What Main needs to do
1. Build Mystical Bees with `tools/build_mod.sh` and fix any compile error. New classes: `garden/GardenPostBlock`,
   `GardenPostBlockEntity`, `Charms`, `PostIndex`, `CrossRules`, `Hybrids`, `compat/MBJeiData`, `compat/MBJeiPlugin`,
   the Garden Post block-entity renderer (charm sway) in `client/`.
2. Run `/mysticalbees selftest`: expect 0 FAIL. New steps "Garden Post", "Charm effects" and "Crossing in the field"
   replace "Cross Stake crosses". The selftest rig now needs clear air from the origin to +24, +10, +6.
3. Bump Mystical Bees to **1.3.0**: the network protocol went from 2 to 3 (the Jade packet lost its cross fields).
4. Regenerated data is already committed: the field guide (`tools/mb_book.py`), the quest chapter
   (`tools/mb_quests.py` → `44_storm_and_pollen.snbt`), the Adventure Book (`tools/fairy_book.py` +
   `tools/book_installer_js.py`) and the book/quest item checks.
5. **Old worlds, before release:** load a save from before phase 2 that has a placed Cross Stake and a Cross Stake item
   in a chest. Both should come back as a Garden Post facing the same way. The remap in `ForgeEvents.onMissingItems`
   was never run against a real save (neither was phase 1's Thunder Bell remap). If either vanishes, Forge isn't
   aliasing the old name and the remap needs another route.
6. On a client (ask the owner before using his PC): place a Garden Post, hang a charm, watch it sway; open JEI on the
   post (two pages: Garden Post charms, Crossing); open the field guide's "Garden Posts and Crossing" category; check
   the Storm and Pollen quest line reads in order. Take a charm off (right-click with an empty hand, with a shield in the
   off-hand too) and check it disappears from the post at once; log out and back in and check charms don't all do the
   big "just hung" swing.

## What changed
- **Cross Stake removed, Garden Post added.** A 3-block-tall post (copper, honeycomb, a fence) that holds one charm.
  Old worlds: `cross_stake` items and blocks remap to `garden_post` (`ForgeEvents`). Use with a charm hangs it; a
  second charm doesn't replace the first; use with an empty main hand takes it back (not sneak-only, because vanilla
  skips a block's use for a sneaking player holding anything in the off-hand); breaking the post drops the charm. Charms never wear
  out. Reach: the 7x7 area around the post, from one block below its base to one above (`CrossRules.reaches`).
- **Charms** (`garden_post` config section):
  - Honeycomb Wreath: 25% chance of one extra growth stage each time a crop grows (any tended crop).
  - Bloom Bundle: Thriving lasts 1.5 times as long.
  - Essence charms, Inferium to Insanium (Insanium only with Mystical Agradditions): 5% per tier of +1 essence at
    harvest. Charms in range don't add up: the highest tier counts.
  - Hybrid pollen (Charged, Warding, Sovereign): makes its own cross 5 times as likely.
- **Crossing** (`crossing` config section, `garden/Hybrids`): a bee that pollinates one Thriving crop, then within 60 s a
  different Thriving crop at most one block away, has a 5% chance to drop a hybrid seed between them. Both crops are
  marked and can't cross again until harvested. Pairs: Honeybloom = Inferium + `#mysticalbees:flower_crops`;
  Wardlace = Iron + Obsidian; Stormbloom = Air + Redstone; Crownflower = Stormbloom + Wardlace (the owner chose this).
  Thriving hybrids drop their pollen at harvest 15% of the time.
- **Recipes:** Garden Post, Honeycomb Wreath, Bloom Bundle and six essence charms. The Stormbloom and Wardlace infusion
  recipes are deleted; Honeybloom and Crownflower keep theirs as a second route.
- **Quests:** "The Cross Stake" became "Hang a Charm". The pollen and seed quests swapped places (seed first, then its
  pollen), and the ids stayed in their slots, so a player who finished "Charged Pollen" before now has "Stormbloom"
  ticked (and the same for Wardlace and Crownflower). New side quest "Your First Hybrid" after "A Thriving Crop".
- **Lang, Jade, mods.toml:** plain descriptions; the Jade cross line is gone.

## Untested here
Everything in game: placement and the 3-block shape, the renderer, charm effects, crossing, JEI layout, the book and
quest screens. The charm recipes are Duet's design and wait on the owner's review.

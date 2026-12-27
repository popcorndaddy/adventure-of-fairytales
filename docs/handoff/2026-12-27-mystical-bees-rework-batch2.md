# Handoff: Mystical Bees rework, batch 2 (27 Dec 2026)

Status: IMPLEMENTED + TESTED (bench). Not compiled. Board row #223. Branch `claude/project-thread-2p92gc`.
Plan section C of `docs/superpowers/specs/2026-12-27-mystical-bees-rework-plan.md`; the owner's choices (27 Dec, 14:31 to
14:49 UTC) are in the task's working notes.

## What changed
- **Field crossing is gone** (Hybrids.afterVisit, CrossRules.match/sideBySide/inWindow/crossChance, the crossing config
  section, the storm field's x3 hybrid bonus, JEI's Crossing page). `Hybrids` now only maps each hybrid to the pollen a
  Thriving harvest drops. Hybrid Pollens are no longer Garden Post charms.
- **Hybrid seeds on the Infusion Altar, made the way Mystical Agriculture makes its own** (owner, 27 Dec 15:07 and 15:10:
  "for linear purposes they should all be the same"): a Prosperity Seed Base in the middle; around it 4 of the tier's
  essence and 2 of each parent's essence. Honeybloom: Prudentium, Inferium Essence and Bloom Pollen. Set hybrids: Imperium
  and their two parents (Air and Redstone, Fire and Nether, Ice and Water, Nature and Wood, Soulium and Zombie).
  Crownflower: Supremium, Honeybloom Essence and any set hybrid's essence (`#mysticalbees:set_hybrid_essences`).
- **Charged Pollen** also makes 4 Storm Charges (with redstone and gunpowder) for Stormcharged Arrows, which fire from any bow.
- **Crown Essence:** the crop `mysticalbees:crownflower` is named "Crown" (lang `crop.mysticalbees.crownflower`), so its
  items read Crown Essence and Crown Seeds. Ids unchanged. Bloom Bees working within 6 of Crownflower add 10% to its
  Thriving extra-essence chance (`GardenRules.crownEssenceChance`, Bloom hives mark "bloom").
- **Set ingots:** Netherite Ingot in the middle; 2 Insanium Ingots, 2 Crown Essence, 2 of the set bee's item (Storm, Ember,
  Frost Essence, Verdant Pollen, Ectoplasm) and 2 of the set pollen (Charged, Smoulder, Hoarfrost, Moss, Dusk).
- **Shields:** Wardweave is gone; each shield is 5 ingots, 1 Nursery Wax and 1 of the set's hybrid essence (shield shape kept).
- **Hive Altar Core:** crafted, 4 Crown Essence around a Nether Star with 4 Imperium Essence in the corners (owner, stop 8).
- **Nursery Bee:** the Honeybloom Bee's display name (id `mysticalbees:honeybloom` kept, so its breeding and comb still work).
- **Cut and deleted:** Storm, Ward and Crown Bees (bee data, breeding, produce, combs), Wardlace (crop, flower, heirloom
  recipe, models), the Crownflower and Wardlace flower blocks, Storm, Ward and Royal Resin, Royal Seal, Crown Sigil,
  Wardweave, Warding and Sovereign Pollen, the Storm Resin Storm Charge recipe, the Storm Bee sparks and `StormBeeCheck`.
  The Stormbloom flower stays: it is the Thunder Bee's flower, like the other set hybrids' flowers.

## Checks
- Bench: run_garden 20/20, run_cross 6/6, run_combos 9/9, run_charms 11/11, run_jobs 47/47. `run_checks.py`: 0 problems.
- Parse check of every changed Java file passed. SelfTest updated (hybrid seed recipes both ways, cut items gone, pollen
  drops, the Hive Altar test uses the new ingot ring).

## Left for later
- Other-mod hybrids approved (27 Dec): Goldengrain (Farmer's Delight), Witchbloom (Hexerei), Skybloom (Aether), seeds made
  like Mystical Agriculture's at Tertium. They wait for the exact item names from the pack's jars (Main has them).
- Batch 10: the Field Guide (cultivars category, Wardlace, Crownflower and Hive Altar entries) and quest chapter 44 still
  name cut items; the generator scripts `tools/mb_book.py`, `mb_quests.py`, `mb_sets.py` and the art scripts too.

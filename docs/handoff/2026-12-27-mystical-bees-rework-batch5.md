# Handoff: Mystical Bees rework, batch 5 (the five sets)

Branch `claude/project-thread-2p92gc`, board row #226. Plan: `docs/superpowers/specs/2026-12-27-mystical-bees-rework-plan.md`
section I. Written by Duet, 27 Dec 2026.

## What changed
**Stats (owner, 27 Dec: "keep the base at 40 armor, 28 toughness, and 60% knockback resistance with its own stats still attached ... nothing should come close")**
- Every set: 8/13/11/8 armour (40), 7 toughness a piece (28), 15% knockback resistance a piece (60%), +1 heart a piece,
  never breaks, enchantability 20. `sets/SetRules.java`, `sets/SetMaterial.java`.
- Each set's lean on top, a quarter a piece (`SetArmor.lean`): Storm +15% speed, Ember +10% attack damage, Frost +2
  armour and +2 toughness, Verdant +2 hearts, Soul +10% spell power. No trade-offs.
- No built-in enchantments on armour any more (`SetEnchants` keeps the shield's Thorns and the weapons' own).
- **Weapon stats and weapon enchantments are untouched: Main is boosting the weapons.**

**Recipes**
- Every set's armour: its dragon's scale armour piece in the centre, ringed by 8 set ingots (32 a set). Storm lightning,
  Ember fire, Frost ice, Verdant Thorn (moss, fern, bark, lichen), Soul Umbral (void, slate, abyss, gloam). Tags
  `mysticalbees:dragonscale/<dragon>_<piece>` (optional entries). Thorn and Umbral come from Main's new dragons on
  `main-session/colten-list-26dec` (`iceandfire:armor_<colour>_<piece>`, `dragonscales_<colour>`, `dragonsteel_<dragon>_ingot`).
- Dragon bone handles (`iceandfire:dragonbone`) on the Thunderstrike Hammer, Tempest Spear, Ember Greataxe, Soul Scythe
  and the five staffs; those 9 recipes need Ice and Fire loaded.

**Gauges (`sets/SetGauges.java`, `MeterRules.killGain`)**
- Only kills of hostile mobs fill a gauge: 10 kills from empty to full, for anyone holding a set weapon or wearing a piece.
- Half as much again in the set's own place: rain (Storm), the Nether (Ember), falling snow (Frost), daylight under open
  sky (Verdant), night (Soul).
- Each armour piece with its own dragon's upgrade adds 15% to every kill (owner, 27 Dec: "make it 15% faster").
- No more gains from hits, blocks, ignites, freezes, thunderstorms or lightning, and no cooling, melting or fading.
  Gauges now stay on death (`Meters.onClone`).
- Bone Ward had only its Soul-on-block; it now heals 1 health a block instead (`SoulRules.BONE_WARD_HEAL`). **Duet's
  pick, put to the owner.**
- The bar is 3 px wide (`client/MeterHud.java`).
- Removed: every hit/block gain, the per-second decay in each set's `second()`, `EmberAbilities.ignited` and
  `surroundings`, Verdant's `outdoors` and `flowersWithin`, and the Rules functions and tests that only served them.

**Dragon Upgrade Templates (new package `dragon/`)**
- Seven items, `{fire,ice,lightning,thorn,umbral,dune,astral}_dragon_upgrade_smithing_template`, vanilla's Netherite Upgrade
  recoloured (`tools/quality/rework_b5/dragon_template_art.py`). Previews sent to the owner.
- Loot: half of the dragon hoard chests hold their dragon's template: the cave chests
  (`iceandfire:chest/<dragon>_dragon_{female,male}_cave`, fire, ice, lightning and Umbral) and the Thorn roost
  (`chest/thorn_dragon_roost`, Thorn has no cave). `DragonLoot`, `dragon_templates` loot modifier.
- Copy: 7 diamonds, the template and one of that dragon's scales make 2 (`recipes/sets/dragon/*_copy.json`).
- Smithing: template + a set armour piece of the same dragon + that dragon's dragonsteel ingot keeps the piece and its
  enchantments and adds NBT `mysticalbees_dragon` (`DragonUpgradeRecipe`, serializer `mysticalbees:dragon_upgrade`).
- Dune and Astral (owner, "Give them more", then "Both"): wild templates that fit a piece of any set. A set wearing one
  counts a desert (Dune, `forge:is_desert`) or the night (Astral) as its own place for kills; no 15% bonus. They come
  from their dragons' roost chests until Main adds caves (requested on the board), then from the caves.
- Each upgraded piece takes 25% off its dragon's breath (`iceandfire:dragon_fire|dragon_ice|dragon_lightning`, and
  Main's `dragon_thorn`, `dragon_shadow` (Umbral), `dragon_sand` (Dune) and `dragon_starfire` (Astral)); four pieces take none. Tooltip line on upgraded pieces.

## Checks run
- `python3 tools/ci/run_checks.py`: 0 problems.
- Bench: every `run_*.sh` passes; new `run_dragon.sh` (9), `run_sets.sh` (20), `run_meters.sh` (17).
- SelfTest updated for the new gauges, stats (40/28/60%, Verdant 32 health) and a Fire Dragon Upgrade breath check.
  Not run: it needs the game (Main's compile and the owner's PC).

## For Main to confirm against the jars
- `SmithingTemplateItem`'s 7-argument constructor and `SmithingRecipe.isIncomplete` in Forge 47.4.28.
- Ice and Fire ids: dragonscale piece items, `dragonsteel_<dragon>_ingot`, `dragonscales_<colour>`, the cave chest
  tables and the three breath damage types.
- JEI: the custom smithing recipe may not show in JEI's smithing category; batch 10 handles JEI.

## Needs Main's dragon branch
- The Verdant and Soul recipes, their templates' loot and their breath cut need `main-session/colten-list-26dec` merged;
  without it those tags are empty and the two sets can't be made (the other three are fine).

## Left for later batches
- Field Guide pages on Heat, Frost, Bloom, Charge and Souls still describe the old gains: batch 10 rewrites the guide.
- Dragon Bees for all seven dragons (batch 6) can now use Main's Dune, Astral, Thorn and Umbral dragons.

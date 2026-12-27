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
- Storm, Ember and Frost armour: the matching Ice and Fire dragonscale piece in the centre, ringed by 8 set ingots (32 a
  set). Tags `mysticalbees:dragonscale/<dragon>_<piece>` (optional entries). Verdant and Soul keep their old recipes until
  the owner's Thorn and Umbral dragons exist.
- Dragon bone handles (`iceandfire:dragonbone`) on the Thunderstrike Hammer, Tempest Spear, Ember Greataxe, Soul Scythe
  and the five staffs; those 9 recipes need Ice and Fire loaded.

**Gauges (`sets/SetGauges.java`, `MeterRules.killGain`)**
- Only kills of hostile mobs fill a gauge: 10 kills from empty to full, for anyone holding a set weapon or wearing a piece.
- Half as much again in the set's own place: rain (Storm), the Nether (Ember), falling snow (Frost), daylight under open
  sky (Verdant), night (Soul).
- Each armour piece with its own dragon's upgrade adds 5% to every kill.
- No more gains from hits, blocks, ignites, freezes, thunderstorms or lightning, and no cooling, melting or fading.
  Gauges now stay on death (`Meters.onClone`).
- Bone Ward had only its Soul-on-block; it now heals 1 health a block instead (`SoulRules.BONE_WARD_HEAL`). **Duet's
  pick, put to the owner.**
- The bar is 3 px wide (`client/MeterHud.java`).
- Removed: every hit/block gain, the per-second decay in each set's `second()`, `EmberAbilities.ignited` and
  `surroundings`, Verdant's `outdoors` and `flowersWithin`, and the Rules functions and tests that only served them.

**Dragon Upgrade Templates (new package `dragon/`)**
- Three items, `{fire,ice,lightning}_dragon_upgrade_smithing_template`, vanilla's Netherite Upgrade recoloured
  (`tools/quality/rework_b5/dragon_template_art.py`). Preview sent to the owner.
- Loot: half of Ice and Fire's dragon cave chests (`iceandfire:chest/<dragon>_dragon_{female,male}_cave`) hold their
  dragon's template (`DragonLoot`, `dragon_templates` loot modifier).
- Copy: 7 diamonds, the template and one of that dragon's scales make 2 (`recipes/sets/dragon/*_copy.json`).
- Smithing: template + a set armour piece of the same dragon + that dragon's dragonsteel ingot keeps the piece and its
  enchantments and adds NBT `mysticalbees_dragon` (`DragonUpgradeRecipe`, serializer `mysticalbees:dragon_upgrade`).
- Each upgraded piece takes 25% off its dragon's breath (`iceandfire:dragon_fire|dragon_ice|dragon_lightning`); four
  pieces take none. Tooltip line on upgraded pieces.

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

## Left for later batches
- Field Guide pages on Heat, Frost, Bloom, Charge and Souls still describe the old gains: batch 10 rewrites the guide.
- Verdant and Soul dragonscale recipes and templates wait for the owner's Thorn and Umbral dragons.

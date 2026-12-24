# Mystical Bees phase 7a: Nectar Still and other-mod links (handoff to Main)

Branch `claude/project-thread-874y6f`. Scope: `docs/superpowers/specs/2026-12-23-mystical-bees-phase7-scope.md` (7a, approved
23 Dec). Nothing here is compiled or tested in game yet; syntax checks and the Java rule tests pass.

## What it adds
- **Nectar Still** (`still/`): block, block entity, renderer (liquid in the glass head, tonic colour, glows and rolls while
  brewing). No screen. Honey bottles, honey buckets or piped `forge:honey` fluid in; an essence; gunpowder for splash.
  1 honey bottle + 1 essence = 3 tonics in 400 ticks. Glass bottles take them out. Item handler: slot 0 takes anything the
  still uses (honey bottles leave their bottle inside), slot 1 gives bottled tonics using stored bottles (hopper below).
- **Tonics** (`TonicItem`, NBT `Tonic`): `tonic` (drink) and `splash_tonic` (throw, `ThrownTonic` entity). Rules in
  `TonicRules` (test `tools/bench/javatest/run_tonic.sh`, 21/21). Growth/Hive/Calm always splash. Effects in `TonicEffects`;
  hive and calm marks in `TonicMarks` (SavedData; Hive tonic adds time to Productive Bees inhabitants every 20 ticks; Calm read
  by `HiveSurvey`). Mana through `IronsSpells.addMana`.
- **Effects:** `frost_ward` (clears freezing), `hush` (cancels STEP/HIT_GROUND/SWIM/SPLASH game events).
- **Create:** 20 `create:pressing` recipes from our centrifuge recipes (`tools/mb_still.py`).
- **Serene Seasons:** `compat/Seasons` (reflection) shifts the climate band; `JobRules.seasonal` (jobs test 37/37).
- **Farmer's Delight:** `ember_glazed_ham` (bowl meal), `honey_cake_slice`; cooking pot recipes with mod_loaded conditions.
- **Hexerei:** our flowers in `hexerei:herbs`, our waxes in `hexerei:tallow_meltable`.
- **Tinkers:** data-driven modifiers `mysticalbees:stormcharged` (channeling, melee) and `soul_siphon` (lifesteal on undead),
  with `tconstruct:modifier` recipes. Uses module types from Tinkers 1.20.1's current branch; check the log if the pack's
  Tinkers is older.
- Field Guide: new Nectar Still category (still, tonics) and Reference > Other Mods; climate page has Seasons.
- Self-test: step "Phase 7a: the Nectar Still and its tonics".

## Art (waiting on Colten's approval when written)
`tools/quality/batch7/`: `still_art.py --write` (textures, model, blockstate, item model), `tonic_art.py --write`,
`effect_art.py --write`, `fd_food_art.py --write`; then `python3 tools/mb_still.py` writes the tonic item models. FD food
item models: plain `item/generated`.

## Untested risks
- The still's translucent model (`render_type: minecraft:translucent`) with the BER liquid.
- `IronsSpells.addMana`: `AttributeRegistry.MAX_MANA`, `MagicData.setMana`, `ClientboundSyncMana` names per Iron's 1.20.1.
- `VanillaGameEvent` cancel for Hush.

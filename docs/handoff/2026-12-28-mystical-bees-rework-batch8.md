# Mystical Bees rework, batch 8: other mods, trades, loot and the Elder Wyrm

Status: IMPLEMENTED (28 Dec). Colten approved the preview on 28 Dec ("all look good except the veil"); the Veil was redrawn from scratch at 32x32 and he said to fix it and move on, so it is READY FOR MAIN. Board row 230. Branch
`claude/project-thread-2p92gc`. Not built here (no Forge in the cloud): parse check, `tools/ci/run_checks.py` and the bench
tests below only.

Plan: `docs/superpowers/specs/2026-12-27-mystical-bees-rework-plan.md` sections E and K, with the walkthrough answers
(27 Dec, stop 10). Preview page: https://claude.ai/artifact/93GcTZto2HWyZDNRVkiywN

## What was built
- **Iron's Spells** (`compat/irons`, `spells/`): Honey Trap (nature, a sticky pool: Slowness IV and no jumping for enemies
  in it, not players or pets), Pollen Burst (heals the caster, players and tamed pets around, cures Poison, a golden pollen
  wave), Stinger Volley (a fan of poison stingers, 2 + level). New entities `honey_trap`, `pollen_wave`, `stinger`;
  renderers in `client/SpellRenderers.java`. Royal Command is cut. Icons and the stinger texture from
  `tools/quality/rework_b8/spell_art.py`. The Honey Trap pool's spread was checked by sampling (`honey_trap_frames.py`):
  ease out over 7 ticks with no bounce, as thick honey runs.
- **Ars Nouveau** (`compat/ars`): Summon Swarm glyph (conjuration, tier 2, 80 mana: 3 golden spirit bees for 30 s,
  Amplify adds bees and sting, Extend Time adds 10 s, summoning sickness). Conjured bees are the Raise Swarm ghost bees with
  a `CONJURED` flag (gold texture, wax particles). Thriving crops send the Agronomic Sourcelink a second grow event, so they
  count double. Glyph icon from Ars's own Summon Wolves tile (`glyph_art.py`), recipe in `recipes/ars_nouveau`.
- **Hexerei:** our waxes and wax candles are in `hexerei:tallow_meltable`; its herbs are in `bee_tended_crops`.
- **Forbidden and Arcanus:** Hephaestus Forge inputs (`mysticalbees/forbidden_arcanus/hephaestus_forge/input`): Ectoplasm 2
  souls, Soul Wax 1. Golden Orchids are a Moon Bee flower.
- **Create:** Ember Honey on a Blaze Burner superheats it for 800 ticks (`compat/create/BlazeBurnerHoney`, by reflection on
  `activeFuel` and `remainingBurnTime`, Create mc1.20.1/0.5.1; does nothing on an unknown version). Create honey is in
  `forge:honey` (the Still takes it by pipe), and each honey-bottle vat tonic has a `_create_honey` twin that takes 250 mB.
- **Storage and Industry Press:** `recipes/industry/pressing`, 18 combs give their Create pressing recipe's main yield
  (`press_data.py`). Meadow and Moonsilver combs only have wax as a sure result, so they stay with Create and the Centrifuge.
- **Supplementaries:** our bee entity types and Productive Bees' configurable bee are `supplementaries:jar_catchable`; Ember
  Honey and Mead are Moonlight soft fluids.
- **Beekeeper's Veil** (`decor/work/BeekeepersVeil`): dungeon loot only; worn in a Curios charm slot or carried, bees never
  target you (cancels `LivingChangeTargetEvent` and drops their anger). Curios through `MufflingCharm.inCurios`, no compile
  dependency. Art `veil_art.py`, 32x32: a coiled straw hat (vanilla wheat's shades) with a white band and knot, and a black diamond net hanging to a gathered white hem.
- **Born in Chaos:** `grave_undead` tag counts its walking dead for the Grave Bee's Soul Wax; `pumpkin_mobs` within 32 blocks
  make a new Grave Bee roll the Headless Horseman at four times the odds.
- **Field Notes** (`ancient/NotesTrades`): Beekeeper villagers (`productivebees:beekeeper`) take pages for Bee Cages, Bloom
  Pollen, honey treats, an Iron's bee spell scroll (expert) and a caged wild bee (master). The wandering trader sometimes
  has one wild bee's spawn egg (never a dragon bee's). Four new hint pages: `pumpkin_rider`, `green_knight`, `keening`,
  `crowned`.
- **Dungeon loot** (`ancient/NotesLoot`, rates in `AncientRules`): in vanilla dungeons and mineshafts and the structure mods'
  chests, each on its own roll: caged wild bee 5%, Ancient Amber 8%, Waxworms 12%, the Veil 3%, a bee spell scroll 5%.
- **The Elder Wyrm:** any Dragon Bee, 1 in 200 (`elderWyrmOdds` in the config); a small gold crown with a ruby between the
  horns (`elder_wyrm_art.py`, `client/EggParts.ELDER_WYRM`, one texture `bee/elder_wyrm_crown.png`); a stronger look-alike.

## Held back
- **Pufferfish's Skills:** the pack has only Iron's magic skill trees (Dynamic Skill Trees), no farming tree, so beekeeping
  experience has nowhere to go. Our nature spells already earn nature experience. Told Colten.
- **Source Bee:** waits on Main's check (board request).
- **Bee materials in Storage and Industry recipes:** Main's files; board request.

## For Main
- Compile classpath: Ars Nouveau 1.20.1 (for `compat/ars`) alongside Iron's. Create and Curios are reached by reflection.
- New SelfTest step "Batch 8: other mods, trades, loot and the Elder Wyrm".
- In game, please check: Honey Trap pool and slowing, Pollen Burst heal, Stinger Volley spread; the Summon Swarm glyph in
  the Scribe's table and its bees; Ember Honey on a Blaze Burner (it should turn blue for 40 s, then back to normal heat);
  a bee in a Supplementaries jar; a Beekeeper's trades; the Veil (break a hive while carrying it).

## Tests run
- `run_ancient.sh` 7/7 (two new checks), `run_eggglow.sh`, `run_jobs.sh` 41/41, `run_shrine.sh` 67/0, `run_tonic.sh` 27/0.
- Parse check clean; `tools/ci/run_checks.py` 0 problems.

# Storage and Industry: what to delete after the full pass (31 Dec 2026)

> **Status:** READY FOR BUILD (board row 234). Owner's standing rule: delete old or replaced systems and leftover files
> outright. Found by searching the mod as it stood on 29 Dec (paths under `industry-mod/`); search again when the
> files come back from Main, in case rows 217 and 233 added more.

## Cut blocks and items, and every file that belongs to them
**Ember Engine** (turning now comes from the Flywheel): `src/com/aof/industry/engine/` (EmberEngineBlock,
EmberEngineBlockEntity), `client/EngineRenderer.java`; blockstate, block models `ember_engine*.json` (7), item model,
texture, loot table, recipe, journal entry `power/ember_engine.json`, JEI page `info.ember_engine`, lang keys.

**Sorting Station** (its job went to the Bin Controller): `src/com/aof/industry/sorting/` (Block, BlockEntity, Menu),
`client/SortingStationRenderer.java`, `client/SortingStationScreen.java`; blockstate, models `sorting_station*.json` (2),
item model, textures (3), loot table, recipe, journal entry `logistics/sorting_station.json`, JEI page, the
`[sorting_station]` config section, lang keys.

**Storage Bridge** (a pipe network is now a storage network): blockstate, model, item model, texture, loot table, recipe,
the `assembler_bridge` block tag, JEI page, the Assembler journal page's mention, lang keys.

**Wisp Lantern** (the Core's reach comes from its gems): `runecore/WispLanternBlock.java`,
`runecore/WispLanternBlockEntity.java`; blockstate, models (2), item model, loot table, recipe, journal entry
`core/wisp_lantern.json`, lang keys.

**Pickaxe Upgrade** (the Quarry's pillars set the pickaxes): item model, texture, recipe, the `upgrades` item tag entry,
JEI page, lang keys.

**Stack Upgrade** (cut 30 Dec) and **Compacting Bin** (cut 30 Dec): never built; delete any preview art still in the mod.

## References to remove in shared files
`Registry.java`, `Industry.java`, `ServerConfig.java`, `client/ClientSetup.java`, `compat/IndustryJei.java`,
`compat/JadePlugin.java`, `books/Outline.java`, `belt/DriveBeltItem.java`, `filter/ChestFilter.java`, `filter/FilterUse.java`,
`filter/ItemFilter.java`, `pipe/ItemPipeBlock.java`, `pipe/ItemPipeBlockEntity.java`, `quarry/QuarryControllerBlockEntity.java`,
`quarry/QuarryRules.java`, `runecore/RuneCoreBlockEntity.java`, the `blueprint_keep` tag and the `mineable/axe` and
`mineable/pickaxe` tags: each names one of the cut blocks. About 20 lang keys in `lang/en_us.json`.

## Renamed, ids kept for old saves
Hearth Smelter to Ember Smelter (`hearth_smelter`, `*_hearth_smelter`), Ember Generator to Emberforge (`ember_boiler`),
Scrying Orb to Core Link (`scrying_orb`), Echo Bloom to Heart Crystal (`echo_bloom`). Only names, lang and art change.

## Old saves
A cut block left in a world is replaced on load by air, and drops the ingredients of its recipe where it stood (a
missing-mappings handler for the five cut ids). A cut item in an inventory becomes its ingredients the same way.

## Old journal and quest text
The journal is rebuilt from `2026-12-31-industry-journal-text.md`, so every old entry file is replaced. Quest changes are
in `2026-12-31-industry-quests-request.md`.

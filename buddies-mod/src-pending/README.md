# src-pending: game-side code for the Creature Mind, not yet compiled

The creature mind itself (`buddies-mod/src/com/aof/buddies/mind/**`) is plain Java with no Minecraft imports. It is
part of the normal build and has 92 automated checks (`tools/bench/javatest/run_mind.sh`).

The files here connect it to Minecraft. They were written in a cloud session that can't download Forge or
Minecraft, so **none of them have been compiled yet**. They live outside `src/` so `tools/build_mod.sh` keeps
building the mod exactly as before.

## Moving them into the build (on the PC, with /home/claude/gk_tc)
1. Copy `src-pending/com/...` into `src/com/...`.
2. Build with `tools/build_mod.sh buddies-mod <out.jar>` and fix any compile errors (expect a few: method names
   checked by hand against 1.20.1 Mojang mappings, not by a compiler).
3. Register in `BuddiesMod`:
   - `MinecraftForge.EVENT_BUS.addListener(com.aof.buddies.mind.mc.MindSpecies::onAddReloadListeners);`
   - in the existing RegisterCommandsEvent handler: `com.aof.buddies.mind.mc.CreatureCommand.register(e.getDispatcher());`
4. Wire Leafy's sorting (two edits, see the top of `leafy/LeafyPlacer.java`). `LeafyPlacer.ENABLED = false` turns
   it back to the old placement at once.
5. Test in game (see the test plan in `docs/creature-mind/HANDOFF-2026-12-12.md`).

## What's here
| File | What it does |
|---|---|
| `mind/mc/MindSpecies.java` | Loads `data/*/aof_species/*.json` on world load and /reload |
| `mind/mc/MindNbt.java` | Mind save data to and from NBT |
| `mind/mc/Items.java` | ItemStack to ItemFacts (cached per item) |
| `mind/mc/Perceiver.java` | What a creature notices, in one box query every 10-40 ticks |
| `mind/mc/MindHost.java` | Attaches a mind to any mob with a species file; `MindGoal` runs it and moves the body |
| `mind/mc/MindBody.java` | Lets an entity do its own verbs (Leafy hiding in his pack, the Cave Dweller's scream) |
| `mind/mc/CreatureCommand.java` | `/creature inspect`, `/creature species`, `/creature species check` |
| `mind/mc/SortRulesData.java` | Each player's sorting rules; copies the old Leafy memory in on first use |
| `leafy/LeafyPlacer.java` | Leafy's chest survey to the new destination resolver, plus learning and "why there?" |

# Our mods

Generated: 2026-12-16 by `tools/chatgpt_snapshot.py`, from commit `eee430a` on `claude/project-thread-zl1zd7`. Do not edit by hand.
Pack version: 1.25.0 (Minecraft 1.20.1, forge-47.4.28). Our mods: AOF: Buddies and Bosses 1.32.0, AOF: Storage and Industry 1.4.0, Mystical Bees 1.3.0.
Sources: `*/META-INF/mods.toml`, `manifest.json`, `docs/CLAUDE-DUET-BRIEFING.md §3`.
Not yet seen working in game (UNVERIFIED in game): see the list in `ROADMAP_AND_ACTIVE_TASKS.md`.

---

| Mod | Mod id | Version | Folder | Needs |
|---|---|---|---|---|
| AOF: Buddies and Bosses | `aof_buddies` | 1.32.0 | `buddies-mod/` | Forge, Minecraft, geckolib, sophisticatedbackpacks |
| AOF: Storage and Industry | `aof_industry` | 1.4.0 | `industry-mod/` | Forge, Minecraft |
| Mystical Bees | `mysticalbees` | 1.3.0 | `mysticalbees-mod/` | Forge, Minecraft, mysticalagriculture, productivebees |

The pack lists 342 CurseForge mods in `manifest.json`; our own jars are in `overrides/mods/`.

## What each mod holds

| Mod | Folder | Notes |
|---|---|---|
| AOF: Buddies and Bosses (`aof_buddies`) | `buddies-mod/` | **1.32.0.** Bunny Courier Bramble, Leafy Traveler, Gate Knight, Ancient Gatekeeper, Withered Sentinel, Cave Dweller, classes ("Choose Your Path"), stamps, Creature Mind, Book of Creatures, the shared book screen, the Adventure Book. |
| AOF: Storage and Industry (`aof_industry`) | `industry-mod/` | **1.4.0.** Sorting Crate (tiers, channels, tuning fork, crate screen), Mechanical Press, Hearth Smelter, upgrades, machines that wear in, crates that feed machines, Emberbrass / Steel / Runesteel / Moonsilver. Being rebuilt under the 13 Dec redesign (board #190). |
| Mystical Bees (`mysticalbees`) | `mysticalbees-mod/` | **1.3.0.** Mystical Agriculture + Productive Bees add-on ending in Stormforged gear (the strongest gear in the pack). Rebuilt under the 13 Dec design: the living garden and the Garden Post with crossing are released. |
| Book library | `books-lib/` | The shared book screen code used by our books. |

Build without Gradle: `tools/build_mod.sh <mod-dir> <out.jar>` (toolchain in `gk_tc`; Buddies needs `EXTRA_CP` with
Resourceful Lib and Platform). Bench server: `tools/bench/` (`deploy.sh`, RCON scenarios). Data JSON for Industry is
written by the scripts under `tools/industry_art/` and `tools/industry_data/` (the old all-in-one `gen.py` is gone).

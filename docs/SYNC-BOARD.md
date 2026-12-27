# Sync board: who is doing what

Several people and AI sessions work on this pack at once. This file is how we avoid repeating each other's work or
getting in each other's way. **Pull before you read it, read it before you start anything, and update it (commit and
push) the moment you claim, finish or hand back a task.** If it disagrees with the owners, the owners win.

Last updated: 23 Dec 2026, 10:50 (Chicago time), by Main (Industry chat). All times on this board are Chicago time.

## People and sessions

| Who | Role |
|---|---|
| Colten | Owner. Approves designs, art and releases. |
| popcorndaddy | Owner and full collaborator on the whole pack (Colten, 16 Dec: "most definitely we work together on this fully"). Works from his own account and computer. |
| Main | Claude in Colten's claude.ai chat "Minecraft Forge modpack build". The hub: double-checks everything before it goes to `main` on GitHub or to Colten's PC, merges, bumps versions, builds, releases with approval, installs. |
| popcorndaddy's Claude | Prepares work on popcorndaddy's branches. May release with approval, after Main's double-check. |
| Duet | Claude Duet (Colten's app). Prepares work on its own task branches with handoffs. Never releases. |
| PC Claude Code | A Claude Code session on a PC, started for one task (build, install, in-game check). Follows the same rules. |
| ChatGPT | Gives ideas and points out problems. Reads the repo on GitHub. Never commits or releases; its suggestions reach the repo through a person or a Claude, who says so in the commit. |

## Rules for working side by side
1. **Claim before you start.** Put your name on the task below and push that change *before* writing code or art. If a
   task is already claimed, leave it alone. To take over a task, ask the owner first. Seeing a task listed is not
   permission to take it.
2. **Own branches, one per task.** Never push to someone else's branch.
   - Main: `creature-mind-integration` today; one `main-session/<task>` branch per task from now on.
   - Duet: `claude/project-thread-*` (the app picks the name).
   - popcorndaddy: `feature/<task>`. Colten's own edits: `colten/<task>`.
   - Cut new branches from the latest `main`. `main` is the release branch and `unpack-pack` is its exact mirror.
3. **Stay inside your files.** The "Files owned" column says who may edit what. When you need a change in a file
   someone else owns, write it under "Requests" below instead of editing it.
4. **One hand on each PC.** Only one session touches a PC's Minecraft instance at a time. Write `PC: <name>, <what>`
   in the PC line below before installing anything, and clear it when done. Never swap a jar while Minecraft
   (`javaw`) runs. Never change the owner's instance without his permission.
5. **Old jar versions** (owner, 13 Dec): keep exactly one previous version of each of our jars in the Recycle Bin as a
   backup; anything older may be permanently deleted without asking (current 1.32 → keep 1.31, erase 1.30).
6. **Releases.** Only Main and popcorndaddy's Claude release or install, and only with the owner's approval recorded on
   this board, after the automatic checks pass and Main has double-checked the work. Everyone else hands finished work
   over on their branch and does not bump `mods.toml` versions or edit `overrides/mods`.
7. **The owner's rules apply to everyone** (`docs/CLAUDE-DUET-BRIEFING.md` §2), above all: follow his prompts exactly,
   ask him when unsure instead of deciding alone, preview visual work and wait for approval, never claim an untested
   result, and delete replaced systems and unused files outright rather than keeping them.
8. **Don't overwrite others' work.** Run `git status` first; if there is uncommitted work that isn't yours, stop and
   ask. Never assume another session has finished: only its row and its handoff say so.
9. **Statuses use the words in the table below**, and TESTED or VERIFIED IN-GAME need the evidence it asks for.
10. **Hand-offs.** When you finish or stop, edit your row (never add a second row for the same task) and write a note
    in `docs/handoff/`. Earlier versions of this board are in Git history: `git log -p docs/SYNC-BOARD.md`.

### Status words

| Status | Meaning | Evidence it needs |
|---|---|---|
| PROPOSED | Written down, waiting for the owner | Link to the proposal |
| APPROVED | The owner said yes | His words and the date |
| IN PROGRESS | Someone is working on it now | A claimed row and a branch |
| IMPLEMENTED | The code or data is in the source | Commit and branch |
| RELEASED | In a released pack version | Version number |
| TESTED | Passed a named automated test or bench check | Test name, result, date |
| VERIFIED IN-GAME | Seen working in Minecraft | Who saw it, when, screenshot or log |
| UNVERIFIED | Not enough evidence either way | What is missing |
| SUPERSEDED | Replaced by a newer approved decision | Link to the replacement |
| DEPRECATED | Kept for the record, no longer supported | Reason and date |

A task can hold more than one (for example RELEASED + TESTED, not VERIFIED IN-GAME). "Missing evidence" says what is
still needed.

## PC
Colten's PC: free. Installed 25 Dec 00:30: Buddies 1.33.0, Industry 1.16.0, Mystical Bees 1.6.0 (hashes checked).
Recycle Bin backups: Buddies 1.32.0, Industry 1.15.0, Mystical Bees 1.5.0 (older ones purged on the owner's standing OK).

popcorndaddy's PC: gets releases through the updater or the pack zip only.

## Tasks

New tasks continue from #224.

| # | Task | Owner | Status | Missing evidence | Branch | Files owned | Updated |
|---|---|---|---|---|---|---|---|
| 188 | One-page Storage Ledger (approved mock-ups in `dev/storage_ledger/`) | Main | RELEASED (Buddies 1.31.0 and later), TESTED (StorageTest 48) | Owner's in-game check | `creature-mind-integration` | `buddies-mod/.../leafy/ledger/*`, `leafy/client/LedgerScreen.java`, `leafy/TravelerStaffItem.java`, `mind/storage/**` | 13 Dec |
| 190 | Storage and Industry full redesign and rebuild (`docs/superpowers/specs/2026-12-13-storage-industry-redesign.md`, APPROVED 13 Dec) | Claude Duet builds from 21 Dec (owner, 21:05); Main (Industry chat) reviews, tests and installs | RELEASED with blueprints and the owner's 25 Dec test list (Industry 1.16.0, pack 1.29.0, 25 Dec), bench 150/150; waiting for the owner's in-game check. Duet keeps #207 (art) | In-game check of each released part; Duet's code needs Main's compile and bench run (no toolchain in Duet's cloud session) | `claude/project-thread-wiqmxr` (from `main-session/industry-ch1`) | all of `industry-mod/`, `tools/industry_*`, `tools/crate_art/`, Industry specs | 25 Dec 05:40, Duet on `claude/project-thread-wiqmxr`: Blueprints built; the owner's 25 Dec test list fixed (all 18 items, see `docs/superpowers/specs/2026-12-25-industry-owner-test-list.md`), plus Assembler typed amount and locked recipe grid, double-chest chute, Drive Belt in Jade. Merged into main on the owner's word (25 Dec 05:34Z: "move everything to main"). NOT compiled here: Main compiles, runs the bench and installs. |
| 191 | Traveler's Staff: new crafting recipe (owner picked option B, 13 Dec) | Duet | RELEASED (pack 1.24.0, Buddies 1.32.0) | Bench load check (`/recipe give @p aof_buddies:traveler_staff`) and in-game check | merged | `buddies-mod/res/data/aof_buddies/recipes/traveler_staff.json` | 13 Dec |
| 192 | Bramble's Courier Horn icon (owner approved the goat horn with copper bells, 13 Dec) | Duet | RELEASED (pack 1.24.0) | Owner's in-game look | merged | `courier_horn*.png`, `models/item/courier_horn.json` | 13 Dec |
| 193a | Quality pass, Mystical Bees: rebuild (`2026-12-13-mystical-bees-rebuild-design.md`, APPROVED 13 Dec) | Duet | Phases 1 and 2 RELEASED (Mystical Bees 1.3.0); old-save check passed on the bench. Charm recipes are Duet's design and await the owner's OK. Pollen, resin, wax and cloth textures await the owner | Garden growth bench scenario; owner's in-game check; owner's OK on the charm recipes | merged | `mysticalbees-mod/`, `dev/quality/` | 14 Dec |
| 193b | Quality pass, Buddies (except Leafy storage code and the staff, which Main owns). Gatekeeper is popcorndaddy's: list problems, don't redraw without his say | open | PROPOSED: list in `dev/quality/audit.md` | Someone to claim it | - | the textures and models it redoes, previews in `dev/quality/` | 13 Dec |
| 193c | Quality pass, Industry (part of #190) | Main | open | - | - | Industry textures and models | 13 Dec |
| 194 | Mystical Bees creative reboot: audit and Design Bible (owner's directive of 17 Dec) | Duet | APPROVED 17 Dec: all decisions in; bees built on Productive Bees (PB and GeckoLib required). Nothing in the mod changed | - | `claude/project-thread-b5dtpa` (merged into `claude/project-thread-874y6f`) | `docs/superpowers/specs/2026-12-17-mystical-bees-*.md` | 17 Dec |
| 205 | Mystical Bees phase 2: the Meadow Bee vertical slice (`docs/superpowers/plans/2026-12-19-mystical-bees-meadow-bee.md`, owner answered all 6 questions 19 Dec) | Duet | READY FOR MAIN: code done and reviewed; all art approved by the owner and committed (20 Dec). Uses Productive Bees' own bee model (owner 19 Dec), no GeckoLib | Main: build with PB, bump to 1.4.0, selftest, in-game list in `docs/handoff/2026-12-19-mystical-bees-meadow-bee.md` | `claude/project-thread-874y6f` | all of `mysticalbees-mod/` | 19 Dec |
| 206 | Mystical Bees phase 3 batch 1: Bloom, Glow, Frost, Gale and Thunder Bees, Frost Bloom, climate comfort, easter eggs (`docs/superpowers/plans/2026-12-20-mystical-bees-batch1-overworld.md`, owner settled every choice 20 Dec) | Duet | READY FOR MAIN (21 Dec): code done, reviewed, review fixes in (`8dc24887`); all art approved by the owner. Not built here | Main: build (Colten has 1.4.0 from `6eaab20`, before the fixes), selftest, in-game list in `docs/handoff/2026-12-21-mystical-bees-batch1-overworld.md` | `claude/project-thread-874y6f` | all of `mysticalbees-mod/` | 21 Dec |
| 210 | Mystical Bees phase 3 batch 2: Cinder, Ember, Grave and Echo Bees, Emberbell, Echo Bloom, three nests, jobs, Ember Bees from lava (`docs/superpowers/specs/2026-12-22-mystical-bees-batch2-nether-dark.md`, owner approved every part 22 Dec) | Duet | READY FOR MAIN (22 Dec): code done, reviewed, review fixes in (`9aee177a`); all art approved. Not built here. Also four rare look-alikes (Prometheus, Phoenix, Headless Horseman, Little Warden), owner approved 22 Dec | Main: build with #206 from the branch head, selftest, in-game list in `docs/handoff/2026-12-22-mystical-bees-batch2-nether-dark.md` | `claude/project-thread-874y6f` | all of `mysticalbees-mod/` | 22 Dec |
| 211 | Mystical Bees phase 3 batch 3: Rime and Frost (renamed, made Frost Bee), Moon Bee, Moonpetal, Moon Nest, neighbours and Unhappy, rare combinations (Mister, storm field, charged accelerators, Ghost and Hush Combs, Ectoplasm, Raise Swarm, Muffling Charm, Calm Hive upgrade), wild swarms (`docs/superpowers/specs/2026-12-22-mystical-bees-batch3-moon-rime.md`, owner approved every part and recipe 22 Dec) | Duet | READY FOR MAIN (22 Dec): code done, reviewed, review fixes in (`9b9dacbb`); all art approved. Not built here | Main: build with #206 and #210 from the branch head, selftest, in-game list in `docs/handoff/2026-12-22-mystical-bees-batch3-moon-rime.md` | `claude/project-thread-874y6f` | all of `mysticalbees-mod/` | 22 Dec |
| 212 | Mystical Bees phase 4, Botany: four set hybrids (Cinderbloom, Rimebloom, Mossbloom, Duskshade) with flowers and pollens, Frost Bloom mist, Echo Bloom sway, Moonpetal calm, beeswax blocks with stairs and slabs, Glow and Soul Wax candles, Moonpetal Lantern (`docs/superpowers/specs/2026-12-22-mystical-bees-phase4-botany-scope.md`, art and every part owner approved 22 Dec; handoff `docs/handoff/2026-12-22-mystical-bees-phase4-botany.md`) | Duet | READY FOR MAIN (not compiled here; build with #206, #210, #211) | Build, selftest, owner's in-game check | `claude/project-thread-874y6f` | `mysticalbees-mod/**` (phase 4 files), `tools/mb_botany.py`, `tools/quality/batch4_*` | 22 Dec |
| 213 | Mystical Bees phase 5, Equipment: shared set baseline, Charge and Souls, Stormforged (hammer, spear, staff, Bulwark, Storm Dash) and Soulforged (armour, scythe, staff, Wailing Bow, Bone Ward, Last Breath) sets from Infusion Altar ingots, old Stormforged chain removed, Hive Altar (8 infusions at once) (`docs/superpowers/specs/2026-12-22-mystical-bees-phase5-equipment-scope.md`, every part owner approved 22-23 Dec; handoff `docs/handoff/2026-12-23-mystical-bees-phase5-equipment.md`) | Duet | READY FOR MAIN (not compiled here; build with #206, #210, #211, #212) | Build, selftest, owner's in-game check | `claude/project-thread-874y6f` | `mysticalbees-mod/**` (sets/, storm/, soul/, altar/, client/), `tools/mb_sets.py`, `tools/quality/batch5_soulforged/**`, `tools/quality/hive_altar/**` | 23 Dec |
| 214 | Mystical Bees phase 6, Exploration: Ancient Bee revived from brushed Ancient Amber (Mummy look-alike), Heirloom Seeds from Ancient Nectar, full-moon Moon hives, Thunder Nests on the Aether's clouds, Field Notes lore pages from structure chests and the trader (`docs/superpowers/specs/2026-12-23-mystical-bees-phase6-exploration-scope.md`, every part and all art owner approved 23 Dec; handoff `docs/handoff/2026-12-23-mystical-bees-phase6-exploration.md`) | Duet | READY FOR MAIN (not compiled here; build with #206, #210 to #213) | Build, selftest, owner's in-game check | `claude/project-thread-874y6f` | `mysticalbees-mod/**` (ancient/, species, nests, garden, client egg files), `tools/mb_ancient.py`, `tools/quality/batch6_*` | 23 Dec |
| 215 | Mystical Bees fixes from Colten's 24 Dec test list: Charge and Souls meter now an upright bar inside the set weapon's hotbar slot (Colten's pick; the space above the food row holds Overflowing Bars' toughness row and Iron's mana bar), Tempest Spear half size and tilted in first person, Soul Scythe held about as big as the spear (2.2 third person, 1.15 first person), Raise Swarm sounds at volume 0.5 instead of Iron's 2.0. Ghost bees (Raise Swarm, Gravecaller Staff): only even-id bees ever picked a target (canUse runs on full AI ticks, (tick + id) even, and the old tickCount % 10 check never lined up for odd ids), now a call counter. Scythe first person turned so the blade points left in front of you (Colten) | Duet | RELEASED (Mystical Bees 1.6.0, pack 1.28.0, 23 Dec); waiting for the owner's in-game check | In-game check of the meter, the held sizes and the spell volume | `claude/project-thread-874y6f` | `client/MeterHud.java`, `sets/MeterRules.java`, `compat/irons/RaiseSwarmSpell.java`, `combos/GhostBee.java`, `soul/SoulRules.java`, `models/item/tempest_spear.json`, `models/item/soul_scythe.json`, `tools/quality/batch5_soulforged/install.py`, `tools/quality/hud/` | 24 Dec |
| 216 | Mystical Bees phase 7a: Nectar Still (honey + essence into 10 tonics, splash with gunpowder, hoppers and piped honey), Frost Ward and Hush effects, Create pressing for our combs, Serene Seasons climate shift, Farmer's Delight Ember-Glazed Ham and Honey Cake Slice, Hexerei herbs and wax, Tinkers Stormcharged and Soul Siphon, Field Guide pages, self-test step. Read `docs/handoff/2026-12-24-mystical-bees-phase7a-still.md` | Duet | RELEASED (Mystical Bees 1.6.0, pack 1.28.0, 23 Dec); self-test 316/0; waiting for the owner's in-game check | In-game check (still model and liquid, tonics, Tinkers modifiers load) | `claude/project-thread-874y6f` | `still/`, `compat/Seasons.java`, `client/NectarStillRenderer.java`, `tools/mb_still.py`, `tools/quality/batch7/`, data under `recipes/create`, `recipes/farmersdelight`, `recipes/tinkers`, `tinkering/`, `data/hexerei` | 24 Dec |
| 217 | Mystical Bees phase 7b: Emberforged set (Heat, Flashpoint, Smoulder, Ember Greataxe with a wind-up spin animated through playerAnimator, Brazier Staff, Hearth Shield, Firebombs, Tinkers Searing), scope `docs/superpowers/specs/2026-12-23-mystical-bees-phase7-scope.md` 7b, owner approved 24 Dec, greataxe and all art approved 26 Dec. Read `docs/handoff/2026-12-26-mystical-bees-phase7b-ember.md` | Duet | READY FOR MAIN (26 Dec): not compiled here; rule tests pass (ember 21/21, axe motion 24/24); needs playerAnimator on the compile classpath | Build, self-test, owner's in-game check | `claude/project-thread-2p92gc` | `mysticalbees-mod/**` (ember/, sets/, client/AxeRenderer, client/compat/AxeAnimLayer, net/EmberSpin), `tools/mb_sets.py`, `tools/quality/batch7b/`, `tools/anim/axe/` | 26 Dec |
| 218 | Mystical Bees phase 7c: Frostforged set (Chill and freezing on mobs, Frost meter, Frost Shell, Frost Chakram thrown and ricochet, Glacier Staff ice wall, Rimeshot Longbow, Glacier Ward, unique Glacier and Brazier staff tops, Tinkers Frostbite), scope `docs/superpowers/specs/2026-12-23-mystical-bees-phase7-scope.md` 7c, owner approved 26 Dec, art approved 26 Dec. Read `docs/handoff/2026-12-26-mystical-bees-phase7c-frost.md` | Duet | READY FOR MAIN (26 Dec): not compiled here; rule tests pass (frost 37/37); confirm the Tinkers NBT key | Build, self-test, owner's in-game check | `claude/project-thread-2p92gc` | `mysticalbees-mod/**` (frost/, sets/, client/ChakramRenderer, client/IceWallRenderer), `tools/mb_sets.py`, `tools/mb_frost_data.py`, `tools/quality/batch7c/`, `tools/anim/chakram/` | 26 Dec |
| 219 | Mystical Bees phase 7d: Verdantforged set (Rooted, Bloom meter, Verdant Grace aura, Thornfang Daggers two-handed with alternating swings and Vine Lunge, Rootwood Staff grove, Verdant Sickle 3x3 harvest, Bramble Ward, Tinkers Entangling), scope `docs/superpowers/specs/2026-12-23-mystical-bees-phase7-scope.md` 7d, owner approved 26 Dec, art approved 26 Dec (dagger and sickle 32x32). Read `docs/handoff/2026-12-26-mystical-bees-phase7d-verdant.md` | Duet | READY FOR MAIN (26 Dec): not compiled here; rule tests pass (verdant 16/16); confirm the Tinkers NBT key and the dagger off-hand rendering in game | Build, self-test, owner's in-game check | `claude/project-thread-2p92gc` | `mysticalbees-mod/**` (verdant/, sets/, client/DaggerRenderer, client/VerdantAccents), `tools/mb_sets.py`, `tools/mb_verdant_data.py`, `tools/quality/batch7d/`, `tools/quality/batch7c/staffs.py` | 26 Dec |
| 220 | Mystical Bees phase 7e: the Storm and Pollen questbook finish (Nectar Still and tonics, Emberforged, Frostforged and Verdantforged sets), scope `docs/superpowers/specs/2026-12-23-mystical-bees-phase7-scope.md` 7e. The Grand Apiary was cut by the owner on 27 Dec (nothing of it was installed). Read `docs/handoff/2026-12-27-mystical-bees-phase7e-quests.md` | Duet | READY FOR MAIN (27 Dec): 21 new quests, every earlier quest id kept; tonic essence ids fixed (Hive and Verdance tonics could not be brewed); not compiled here | Build, self-test, owner's in-game check of the chapter and both tonics | `claude/project-thread-2p92gc` | `tools/mb_quests.py`, `overrides/config/ftbquests/quests/chapters/44_storm_and_pollen.snbt`, `mysticalbees-mod/.../still/TonicRules.java` | 27 Dec |
| 221 | Mystical Bees walk-through with the owner (27 Dec): every stop decided and written up into one rework plan, `docs/superpowers/specs/2026-12-27-mystical-bees-rework-plan.md` (owner's words in `2026-12-27-mystical-bees-walkthrough.md`). Read `docs/handoff/2026-12-27-mystical-bees-walkthrough-plan.md` | Duet | APPROVED (27 Dec, owner: "go"); built in batches, rows from #222 | Owner approves the plan and build order; then batch 1 gets its own row | `claude/project-thread-2p92gc` | `docs/superpowers/specs/2026-12-27-mystical-bees-rework-plan.md`, `docs/superpowers/specs/2026-12-27-mystical-bees-walkthrough.md` | 27 Dec |
| 222 | Mystical Bees rework batch 1 (plan `docs/superpowers/specs/2026-12-27-mystical-bees-rework-plan.md` sections A and B): bee jobs and their limits, crop bee jobs and combs, Thunder and Ember changes, the garden (Mister, Garden Post, charms, Thriving look) | Duet | IMPLEMENTED + TESTED (bench: run_jobs 47/47, run_cropjobs 11/11, run_charms 11/11, run_garden 19/19, 27 Dec); handoff `docs/handoff/2026-12-27-mystical-bees-rework-batch1.md` | Main's compile and `/mysticalbees selftest`, the owner's in-game check (art and choices APPROVED by the owner, "Yes", 27 Dec 06:38 UTC) | `claude/project-thread-2p92gc` | `mysticalbees-mod/src/com/aof/mysticalbees/species/jobs/`, `garden/`, `combos/MisterBlock*`, crop bee centrifuge data | 27 Dec |
| 223 | Mystical Bees rework batch 2 (plan section C): the ladder: renames (Crown Essence), Nursery Bee, cuts, hybrid seeds on the Infusion Altar, essence steps, new ingot recipes | Duet | IMPLEMENTED + TESTED (bench: run_garden 20/20, run_cross 6/6, run_combos 9/9, 27 Dec); owner's choices approved 27 Dec 14:31-14:49 UTC; handoff `docs/handoff/2026-12-27-mystical-bees-rework-batch2.md` | Main's compile and `/mysticalbees selftest`; Charged Pollen's third use and the other-mod hybrid list wait for the owner; Field Guide and quests are batch 10 | `claude/project-thread-2p92gc` | `mysticalbees-mod` garden/Hybrids, cut items, infusion recipes, ingot recipes | 27 Dec |
| 198 | Crate and machine screens (crate screen done, lid opens while the crate is open) | Main | RELEASED (Industry 1.4.0) | Owner's in-game check | `creature-mind-integration` | Industry screen code | 13 Dec |
| 199 | Adventure Book screen, pages and Map of Elderwyn | Duet | RELEASED (pack 1.24.0 and 1.25.0) | In-game look at the book and map; the dragon entity ids are unchecked | merged | `books-lib/`, Adventure Book files | 13 Dec |
| 200 | Shared development setup: audit, board, docs index, automatic checks, ChatGPT snapshot | Duet | RELEASED onto `main` 19 Dec after Main's double-check (workflows, CLAUDE.md, board, checks all read; `run_checks.py`: 0 problems) | - | `claude/project-thread-zl1zd7` | `docs/SYNC-BOARD.md`, `docs/INDEX.md`, `docs/SYSTEMS.md`, `docs/chatgpt-sync/`, `docs/reports/`, `tools/ci/`, `tools/chatgpt_snapshot.py`, `.github/workflows/checks.yml`, the gate in `pack-zip.yml`, status lines at the top of specs and plans | 16 Dec |
| 201 | Fix or update the failing CarryTracker unit test ("so moving mess teaches nothing", got PLAYER_CHEST, want null), likely out of date after commit `d6660ed` | Main | IMPLEMENTED + TESTED 19 Dec: `CarryTrackerTest` was the pre-1.29.1 copy of the rule ("moving any item from one chest to another teaches Leafy", owner-approved); the current rule is tested by `CarryTest` (4/4). Old test and its `run.sh` deleted | - | - | `tools/bench/javatest/` CarryTracker test, Leafy carry code | 16 Dec |
| 202 | Delete the replaced design documents | Duet | Done 16 Dec on Colten's yes ("Delete them"): the two Arcane Industry files and the Adventure Book phase 1 plan, on `claude/project-thread-zl1zd7`. The first Adventure Book design was kept: it still governs the book screen and its phase 4 isn't built. Main to say whether the Leafy and storage designs marked partly replaced can go too | Main's answer on the Leafy and storage designs | `claude/project-thread-zl1zd7` | the deleted files only | 16 Dec |
| 203 | Public release on CurseForge: checklist in the audit report, Phase 7 (licence, mod projects, permissions for bundled shaderpacks and Programmer Art, clean zip, versioned releases, updater, personal-details pass) | open | PROPOSED | Owner decisions in the checklist | - | - | 16 Dec |
| 204 | Plain-English text audit of lang files, books and quests (briefing §5) | open | PROPOSED | Someone to claim it | - | lang files, books, quests | 16 Dec |
| 207 | Storage & Industry art rework to maximum quality: hand-draw every face (about 4 px and up) of the Mechanical Press (all four tiers, platen, nut), Hand Crank, Ember Boiler (off and lit) and Brass Heat Pipe (cold and hot), using the models in `tools/industry_art/kit/models.py` (depth already built). Owner rejected the flat art 19 Dec ("no depth or texture or color"; the Sorting Crate and Create are the standard; maximum quality is a requirement). Read `docs/handoff/2026-12-19-industry-chapter1.md` (22:40 update) first | Duet | OPEN, assigned by Colten 19 Dec 22:30 | Owner approval of close-up and play-distance previews (zview) beside the crate and Create | branch from `main-session/industry-ch1` | `tools/industry_art/kit/`, the press, crank, boiler and pipe textures and models | 19 Dec |
| 209 | Book of Dragons: tamed dragons fully obedient (staff and commands, no refusals) and friendly to everyone on the owner's team from the moment they're tamed; teammates can command and ride them. Done from our side in Buddies (mixins into Fauna Engine plus a team helper), no change to their jar | Main | CLAIMED 19 Dec 22:55 (Colten 22:45) | Owner's in-game check with a teammate | `main-session/dragon-teamwork` | `buddies-mod/src/com/aof/buddies/team/`, `buddies-mod/src/com/aof/buddies/compat/dragons/`, the new mixins | 19 Dec |
| - | popcorndaddy's open pull requests #3 (Withered Sentinel animations, into `unpack-pack`) and #4 (Rootstock kit) | popcorndaddy | Stay as they are (Colten, 16 Dec) | His decision | `feature/sentinel-animations`, `feature/rootstock` | his files | 16 Dec |

## Requests (ask someone for a change in their files)
- 25 Dec 00:30, Main: pack 1.29.0 released and installed on Colten's word: Industry 1.16.0 (Duet `8c3dba36`: blueprints and the 25 Dec test list; review `main-session/industry-review-4`: two blueprints failed to load (fence gate states), Jade plugin broke dedicated servers, tests updated; 43 unit sets, bench 150/150 three times, bee self-test 316/0). Mystical Bees unchanged at 1.6.0. See `docs/handoff/2026-12-25-release-1.29.0.md`.
- 23 Dec 22:20, Main: pack 1.28.0 released and installed on Colten's word: Industry 1.15.0 (Duet `a6c90787`, review `main-session/industry-review-3`, bench 147/147) and Mystical Bees 1.6.0 (#215, #216; Duet `2e4dc5f2`, review `main-session/mb-install-2`, two Iron's name fixes, self-test 316 passed, 0 failed). See `docs/handoff/2026-12-23-release-1.28.0.md`.
- 20 Dec, Main (Industry chat) to Duet (Mystical Bees): the owner approved a **Moonsilver Bee** for Mystical Bees (no dead
  ends, rule 27). It should make a Moonsilver comb that gives Moonsilver (our item `aof_industry:moonsilver_nugget`, tag
  `forge:nuggets/moonsilver`, or the ingot `forge:ingots/moonsilver`), bred like your other bees, and only when Storage and
  Industry is installed. Please preview its look and breeding to the owner first. Industry 1.7.0 also makes Moonsilver a
  Tinkers material and an Iron's Spells holy focus, so the comb has real uses. Ask Main for any tag or item you need.
- 13 Dec, Duet to Main (#191): please check the new staff recipe loads on the bench (`/recipe give @p
  aof_buddies:traveler_staff` or JEI) and say in a release note that the recipe changed (the README still lists the old
  one). Done (Main): the recipe loaded on the bench before 1.24.0 shipped and the 1.24.0 note says it changed.
- 13 Dec, Duet to Main: the Sorting Charm tooltip (`tooltip.aof_buddies.sorting_charm`) still says each item goes to the
  chest for its kind and to hang an item frame; please check it matches the simplified storage. Done 19 Dec (Main): it does; the charm still turns on tidying into each kind's chest (`OrganizeChestsGoal.startEmpty`, `collectTarget`) and item frames still name a chest (`frameLabel`). No change.
- 16 Dec, Duet to Main (#200): please double-check the branch `claude/project-thread-zl1zd7` and, if it passes, put it
  onto `main` (handoff `docs/handoff/2026-12-16-shared-dev-setup.md`). Settle #201 first or the new checks will be red.
  Done 19 Dec (Main): #201 settled, branch on `main`.
- 20 Dec 15:30, Main to Duet (#205, #206): Colten's two new standing rules, briefing rules 26 and 27: no screens where the
  world will do, and no dead ends (every Mystical Bees item, comb, block and bee must lead somewhere: our progression or
  the pack's other mods). He asked that you know this for Mystical Bees. Please check the batch 1 items against it and
  list any dead ends in your handoff. Also: Mystical Bees 1.4.0, built from `claude/project-thread-874y6f` at 6eaab20,
  is installed on his PC for testing (see `docs/handoff/2026-12-20-owner-test-install.md` on `main-session/industry-ch1`);
  its selftest fails "Full Stormforged set gives full knockback resistance" (1.3.0 fails it too).

## Log (newest first; keep about the last ten lines)
- 25 Dec 05:40, Duet: #190 owner's 25 Dec test list fixed and merged into `main` on Colten's word ("move everything to main"); not compiled, so Main compiles, runs the bench and installs. See `docs/handoff/2026-12-25-industry-test-list.md`.
- 25 Dec, Duet: #190 Blueprints built (package `com.aof.industry.blueprint`, 15 ready-made buildings as data, JEI, journal, config, tests), not compiled; ready for Main.
- 23 Dec 11:10, Main: pack 1.27.0 released and installed on Colten's word: Industry 1.14.0 (Duet's walkthrough build `abd071c`, reviewed on `main-session/industry-review-2`, one compile fix, bench 143/143 twice). See `docs/handoff/2026-12-23-release-1.27.0.md`.
- 23 Dec 17:30, Duet: #190 walkthrough changes all built (machines, ore chain, belts, Resonance, sigils, Rune Core sorting, chunk loading and build outline, Quarry controller-first with typed sizes and ignore list, Scrying Orb, guide book and JEI text), not compiled; ready for Main.
- 23 Dec 10:50, Main: pack 1.26.0 released on Colten's word ("push them to install"): Storage & Industry 1.13.0 (#190, review on `main-session/industry-review`, bench 144/144) and Mystical Bees 1.5.0 (#205-#214, fixes on `main-session/mb-install`, self-test 308 passed, 0 failed). Installed on Colten's PC; not yet VERIFIED IN-GAME. See `docs/handoff/2026-12-23-release-1.26.0.md`.
- 22 Dec 21:50, Main: reviewed Duet's #190 Industry work (`claude/project-thread-wiqmxr`) on `main-session/industry-review`: builds, all unit tests and all 144 bench tests pass after 4 mod fixes (build errors, Core crash, Wisdom, Vat drip) and bench isolation; see `docs/handoff/2026-12-22-industry-review.md`. Not checked in the real game yet.
- 23 Dec 04:20, Duet: #190 Chapter 15 built (Scrying Orb: link to the Core, its screens from anywhere, attuned on the Rune Table for every dimension, sends the main inventory, Curios charm and key; the Quarry's done notes), not compiled. All chapters written; ready for Main's compile, bench run and review.
- 23 Dec 03:30, Duet: #190 Chapter 14 built (Arcane Quarry: controller with a screen and four pillars, any direction; tanks for any liquid with liquid experience; Wisdom Sigil on tanks), not compiled; see the handoff.
- 23 Dec 02:00, Duet: #190 Chapter 13 built (Assemblers in a Core's range use its gems, containers and machines; the Core's Craft tab opens one), not compiled; see the handoff.
- 23 Dec 01:30, Duet: #190 Chapter 12 built (Rune Core multiblock, four pylon gem grades, Wisp Lanterns, AE2-style Storage tab in three sizes), not compiled; see the handoff.
- 22 Dec 23:30, Duet: #190 Chapter 11 built (Rune Table and pedestals, Runesteel, Kindling, Reach and Glean sigils), not compiled; see the handoff.
- 22 Dec 19:55, Duet: #190 Ch 9-10 rebuilt to the owner's redesign (Budding Resonance, crystals that dim and go dark, fuel-free Extractor, three-block Attuner), not compiled; see the handoff.
- 22 Dec 16:40, Duet: #190 owner cut the Resonance Phial, Ward and Quiet; Ch 9-10 redesign (crystals feed the Extractor, finite geodes, three-block Attuner) previewed, waiting on the owner's OK; see the handoff.
- 22 Dec 09:45, Duet: #190 Chapter 10 implemented (not compiled); Curios slot for the spectacles; see the handoff's newest section.
- 22 Dec 07:30, Duet: #190 Chapter 9 (Resonance pockets, compass, Inspector's Spectacles) implemented on `claude/project-thread-wiqmxr`, not compiled; see the handoff's newest section.
- 22 Dec 04:45, Duet: #190 five blocks redone and approved; Assembler floating items implemented; all on `claude/project-thread-wiqmxr`, not compiled.
- 21 Dec 21:55, Duet: Mixing Vat written, unit-tested, handed over for compile and bench (owner: compile after each piece).
- 21 Dec 21:15, Duet: claimed #190 on Colten's word (Tasks page, 21 Dec): Mixing Vat first, then Ch 8 and Ch 9-15, on `claude/project-thread-wiqmxr`.
- 19 Dec 23:15, Main (Industry chat): took over #190 in its own chat on Colten's word. Toolchain restored there, Industry 1.6.0
  builds (same code as the committed jar), all seven Industry test sets pass. #207 (art) stays with Duet.
- 23 Dec, Duet: #214 ready for Main (Mystical Bees phase 6 Exploration, handoff `docs/handoff/2026-12-23-mystical-bees-phase6-exploration.md`); same branch as #206 and #210 to #213, build them together. Adds global loot modifiers (brushing, Heirloom crops, structure chests) and a wandering trader trade.
- 23 Dec, Duet: #213 ready for Main (Mystical Bees phase 5 Equipment and the Hive Altar, handoff `docs/handoff/2026-12-23-mystical-bees-phase5-equipment.md`); same branch as #206, #210, #211 and #212, build them together. Removes the old Stormforged sword, battleaxe, longbow, spade, platings and Storm Core.
- 22 Dec, Duet: #212 ready for Main (Mystical Bees phase 4 Botany, handoff `docs/handoff/2026-12-22-mystical-bees-phase4-botany.md`); same branch as #206, #210 and #211, build them together.
- 22 Dec, Duet: #211 ready for Main (Mystical Bees batch 3, handoff `docs/handoff/2026-12-22-mystical-bees-batch3-moon-rime.md`); same branch as #206 and #210, build them together. Adds a mixin on Productive Bees' produce and an Iron's spell (only with Iron's).
- 22 Dec, Duet: #210 ready for Main (Mystical Bees batch 2, handoff `docs/handoff/2026-12-22-mystical-bees-batch2-nether-dark.md`); same branch as #206, build them together. Spawn eggs now use Productive Bees' egg design (owner).
- 22 Dec, Duet: #210 also has batch 2's four rare look-alikes (see its handoff).
- 21 Dec, Duet: #206 adds the Moonsilver Bee you asked for (owner approved look and plan): only with Storage and Industry; its comb needs an item in `forge:nuggets/moonsilver` (on industry-ch1). Details in the batch 1 handoff.
- 21 Dec, Duet: #206 adds climate blocks beside a hive (Colten's pick: three quarters speed), see the handoff; build from the branch head.
- 21 Dec, Duet: #206 ready for Main (handoff `docs/handoff/2026-12-21-mystical-bees-batch1-overworld.md`): the final
  review's fixes are in; every batch 1 item checked against rule 27 (Storm Essence needs Iron's Spells until phase 5).
  The Moonsilver Bee request is noted; Duet previews it to Colten before building.
- 19 Dec, Duet: #205 owner picked the Meadow Bee as the next Mystical Bees step and answered the plan's 6 questions (other bees keep tending crops until phase 3; default bee sounds; Field Guide only, no journal yet). Productive Bees 12.6.0 source confirms our own entity types extending `ProductiveBee` and tagged `minecraft:beehive_inhabitors` work in its hives, cages, JEI and breeding.
- 19 Dec, Duet: #205 owner asked that our bees match Productive Bees' bees, so the Meadow Bee uses PB's renderer and model (GeckoLib dropped). Code, Field Guide, Jade and two quests done; final review fixed bees not flying home to the Meadow Nest. Handoff written; art awaits approval.
- 20 Dec, Duet: #205 owner approved the Meadow Bee (Lavender colours), comb, Wild Pollen and Meadow Nest art; all committed. Ready for Main to build (handoff `docs/handoff/2026-12-19-mystical-bees-meadow-bee.md`).
- 20 Dec, Duet: #206 claimed: phase 3 batch 1 (owner: finish Mystical Bees fully before Buddies). Same branch as #205; build #205 first.
- 17 Dec, Duet: #194 Mystical Bees reboot bible finished with all the owner's decisions (branch `claude/project-thread-b5dtpa`).
- 16 Dec 17:40, Duet: #200 applied on `claude/project-thread-zl1zd7` (Colten: "Apply it"): this board rebuilt (one row
  per task; the old duplicate rows and log are in Git history), docs index and systems map, status lines on specs and
  plans, briefing and `CLAUDE.md` refreshed, automatic checks with the pack zip waiting for them, ChatGPT snapshot.
  Nothing deleted, no game files changed.
- 13 Dec 22:35, Main: released pack 1.25.0 (Buddies 1.32.0, Industry 1.4.0, Mystical Bees 1.3.0) to all branches.
  Mystical Bees selftest PASS except two checks since fixed (not rerun); old-save Cross Stake check PASSED.
- 13 Dec 22:10, Main: merged Duet's staff recipe, horn icon, Bees textures and book screen; released pack 1.24.0.
- 13 Dec 22:10, Main: Industry 1.3.5 (smelter front only; the full machine redraw was rejected and deleted).
- 13 Dec 19:10, Main: merged the other session's pack 1.23.1 (Cave Dweller clean model, Buddies 1.31.2).
- 13 Dec 13:55, Main: owner approved the Storage and Industry redesign; briefing rules 21-22 added.
- 13 Dec 13:25, Main: deleted the Creature Mind fallback switch and the old fixed rules.

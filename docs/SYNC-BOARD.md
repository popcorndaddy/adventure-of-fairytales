# Sync board: who is doing what

Several people and AI sessions work on this pack at once. This file is how we avoid repeating each other's work or
getting in each other's way. **Pull before you read it, read it before you start anything, and update it (commit and
push) the moment you claim, finish or hand back a task.** If it disagrees with the owners, the owners win.

Last updated: 21 Dec 2026, 21:15 (Chicago time), by Duet. All times on this board are Chicago time.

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
Colten's PC: free. Installed 13 Dec 22:10: Buddies 1.32.0, Industry 1.4.0, Mystical Bees 1.3.0 (hashes checked).
Recycle Bin backups: Buddies 1.31.2, Industry 1.3.5, Mystical Bees 1.1.6.

popcorndaddy's PC: gets releases through the updater or the pack zip only.

## Tasks

New tasks continue from #205.

| # | Task | Owner | Status | Missing evidence | Branch | Files owned | Updated |
|---|---|---|---|---|---|---|---|
| 188 | One-page Storage Ledger (approved mock-ups in `dev/storage_ledger/`) | Main | RELEASED (Buddies 1.31.0 and later), TESTED (StorageTest 48) | Owner's in-game check | `creature-mind-integration` | `buddies-mod/.../leafy/ledger/*`, `leafy/client/LedgerScreen.java`, `leafy/TravelerStaffItem.java`, `mind/storage/**` | 13 Dec |
| 190 | Storage and Industry full redesign and rebuild (`docs/superpowers/specs/2026-12-13-storage-industry-redesign.md`, APPROVED 13 Dec) | Claude Duet builds from 21 Dec (owner, 21:05); Main (Industry chat) reviews, tests and installs | IN PROGRESS: claimed by Duet 21 Dec 21:15 on `claude/project-thread-wiqmxr` (cut from `main-session/industry-ch1` at e244c26). Done and TESTED on the bench (116/116), not installed: Sorting Station, broad Item Filters and chest filters, Reclaimer (Industry 1.13.0). Mixing Vat IMPLEMENTED 22 Dec on Duet's branch (look and plan APPROVED 21 Dec 21:21); Reclaimer, Sorting Station, Assembler, Transfer Arm, conveyor and filters redone and APPROVED 22 Dec; Assembler floating items (look APPROVED 22 Dec 04:40) IMPLEMENTED; Transfer Arm carries 16 (APPROVED); Chapter 9 Resonance (pockets, Singing Stone, compass, Inspector's Spectacles; art APPROVED 22 Dec) IMPLEMENTED 22 Dec 07:30; Chapter 10 (Raw Resonance, Extractor, Attuner, Cells; art APPROVED) IMPLEMENTED 22 Dec 09:45, rebuilt to the owner's redesign 19:55; Chapter 11 (Rune Table, Runesteel, Kindling, Reach and Glean sigils) IMPLEMENTED 22 Dec 23:30; Chapter 12 (Rune Core, pylon gems, Wisp Lanterns, Storage tab; look APPROVED 22 Dec) IMPLEMENTED 23 Dec 01:30; Chapter 13 (Assembler reaches the Core's range, Craft tab) IMPLEMENTED 23 Dec 02:00; Chapter 14 (Arcane Quarry with controller and pillars, tanks and liquid experience, Wisdom Sigil; look APPROVED 23 Dec) IMPLEMENTED 23 Dec 03:30. None compiled: waiting for the Industry chat's compile and bench run (`docs/handoff/2026-12-22-industry-mixing-vat.md`, newest section). Ch 15 (Scrying Orb, Quarry done notes) built 23 Dec, not compiled: every chapter is now written. The owner walked the whole mod with Duet on 23 Dec and agreed a change list (`docs/superpowers/specs/2026-12-23-industry-walkthrough-changes.md`); IMPLEMENTED 23 Dec 17:30 (commits 3ab7df3 to c05c5ac, guide book and JEI text rewritten), not compiled: ready for Main's compile, bench and gametests, review and one install (handoff 17:30 section). Blueprints (Blueprint Table, Quill, Blank Blueprint, Builder's Stake, the Core building Stakes, 15 ready-made buildings, all approved 24-25 Dec) IMPLEMENTED 25 Dec, not compiled (handoff 25 Dec section). Installed in the pack: 1.11.0. Owner: install everything at once at the end, after Main's review | In-game check of each released part; Duet's code needs Main's compile and bench run (no toolchain in Duet's cloud session) | `claude/project-thread-wiqmxr` (from `main-session/industry-ch1`) | all of `industry-mod/`, `tools/industry_*`, `tools/crate_art/`, Industry specs | 25 Dec |
| 191 | Traveler's Staff: new crafting recipe (owner picked option B, 13 Dec) | Duet | RELEASED (pack 1.24.0, Buddies 1.32.0) | Bench load check (`/recipe give @p aof_buddies:traveler_staff`) and in-game check | merged | `buddies-mod/res/data/aof_buddies/recipes/traveler_staff.json` | 13 Dec |
| 192 | Bramble's Courier Horn icon (owner approved the goat horn with copper bells, 13 Dec) | Duet | RELEASED (pack 1.24.0) | Owner's in-game look | merged | `courier_horn*.png`, `models/item/courier_horn.json` | 13 Dec |
| 193a | Quality pass, Mystical Bees: rebuild (`2026-12-13-mystical-bees-rebuild-design.md`, APPROVED 13 Dec) | Duet | Phases 1 and 2 RELEASED (Mystical Bees 1.3.0); old-save check passed on the bench. Charm recipes are Duet's design and await the owner's OK. Pollen, resin, wax and cloth textures await the owner | Garden growth bench scenario; owner's in-game check; owner's OK on the charm recipes | merged | `mysticalbees-mod/`, `dev/quality/` | 14 Dec |
| 193b | Quality pass, Buddies (except Leafy storage code and the staff, which Main owns). Gatekeeper is popcorndaddy's: list problems, don't redraw without his say | open | PROPOSED: list in `dev/quality/audit.md` | Someone to claim it | - | the textures and models it redoes, previews in `dev/quality/` | 13 Dec |
| 193c | Quality pass, Industry (part of #190) | Main | open | - | - | Industry textures and models | 13 Dec |
| 198 | Crate and machine screens (crate screen done, lid opens while the crate is open) | Main | RELEASED (Industry 1.4.0) | Owner's in-game check | `creature-mind-integration` | Industry screen code | 13 Dec |
| 199 | Adventure Book screen, pages and Map of Elderwyn | Duet | RELEASED (pack 1.24.0 and 1.25.0) | In-game look at the book and map; the dragon entity ids are unchecked | merged | `books-lib/`, Adventure Book files | 13 Dec |
| 200 | Shared development setup: audit, board, docs index, automatic checks, ChatGPT snapshot | Duet | RELEASED onto `main` 19 Dec after Main's double-check (workflows, CLAUDE.md, board, checks all read; `run_checks.py`: 0 problems) | - | `claude/project-thread-zl1zd7` | `docs/SYNC-BOARD.md`, `docs/INDEX.md`, `docs/SYSTEMS.md`, `docs/chatgpt-sync/`, `docs/reports/`, `tools/ci/`, `tools/chatgpt_snapshot.py`, `.github/workflows/checks.yml`, the gate in `pack-zip.yml`, status lines at the top of specs and plans | 16 Dec |
| 201 | Fix or update the failing CarryTracker unit test ("so moving mess teaches nothing", got PLAYER_CHEST, want null), likely out of date after commit `d6660ed` | Main | IMPLEMENTED + TESTED 19 Dec: `CarryTrackerTest` was the pre-1.29.1 copy of the rule ("moving any item from one chest to another teaches Leafy", owner-approved); the current rule is tested by `CarryTest` (4/4). Old test and its `run.sh` deleted | - | - | `tools/bench/javatest/` CarryTracker test, Leafy carry code | 16 Dec |
| 202 | Delete the replaced design documents | Duet | Done 16 Dec on Colten's yes ("Delete them"): the two Arcane Industry files and the Adventure Book phase 1 plan, on `claude/project-thread-zl1zd7`. The first Adventure Book design was kept: it still governs the book screen and its phase 4 isn't built. Main to say whether the Leafy and storage designs marked partly replaced can go too | Main's answer on the Leafy and storage designs | `claude/project-thread-zl1zd7` | the deleted files only | 16 Dec |
| 203 | Public release on CurseForge: checklist in the audit report, Phase 7 (licence, mod projects, permissions for bundled shaderpacks and Programmer Art, clean zip, versioned releases, updater, personal-details pass) | open | PROPOSED | Owner decisions in the checklist | - | - | 16 Dec |
| 204 | Plain-English text audit of lang files, books and quests (briefing §5) | open | PROPOSED | Someone to claim it | - | lang files, books, quests | 16 Dec |
| 207 | Storage & Industry art rework to maximum quality: hand-draw every face (about 4 px and up) of the Mechanical Press (all four tiers, platen, nut), Hand Crank, Ember Boiler (off and lit) and Brass Heat Pipe (cold and hot), using the models in `tools/industry_art/kit/models.py` (depth already built). Owner rejected the flat art 19 Dec ("no depth or texture or color"; the Sorting Crate and Create are the standard; maximum quality is a requirement). Read `docs/handoff/2026-12-19-industry-chapter1.md` (22:40 update) first | Duet | OPEN, assigned by Colten 19 Dec 22:30 | Owner approval of close-up and play-distance previews (zview) beside the crate and Create | branch from `main-session/industry-ch1` | `tools/industry_art/kit/`, the press, crank, boiler and pipe textures and models | 19 Dec |
| - | popcorndaddy's open pull requests #3 (Withered Sentinel animations, into `unpack-pack`) and #4 (Rootstock kit) | popcorndaddy | Stay as they are (Colten, 16 Dec) | His decision | `feature/sentinel-animations`, `feature/rootstock` | his files | 16 Dec |

## Requests (ask someone for a change in their files)
- 13 Dec, Duet to Main (#191): please check the new staff recipe loads on the bench (`/recipe give @p
  aof_buddies:traveler_staff` or JEI) and say in a release note that the recipe changed (the README still lists the old
  one). Done (Main): the recipe loaded on the bench before 1.24.0 shipped and the 1.24.0 note says it changed.
- 13 Dec, Duet to Main: the Sorting Charm tooltip (`tooltip.aof_buddies.sorting_charm`) still says each item goes to the
  chest for its kind and to hang an item frame; please check it matches the simplified storage. Done 19 Dec (Main): it does; the charm still turns on tidying into each kind's chest (`OrganizeChestsGoal.startEmpty`, `collectTarget`) and item frames still name a chest (`frameLabel`). No change.
- 16 Dec, Duet to Main (#200): please double-check the branch `claude/project-thread-zl1zd7` and, if it passes, put it
  onto `main` (handoff `docs/handoff/2026-12-16-shared-dev-setup.md`). Settle #201 first or the new checks will be red.
  Done 19 Dec (Main): #201 settled, branch on `main`.

## Log (newest first; keep about the last ten lines)
- 25 Dec, Duet: #190 Blueprints built (package `com.aof.industry.blueprint`, 15 ready-made buildings as data, JEI, journal, config, tests), not compiled; ready for Main.
- 23 Dec 17:30, Duet: #190 walkthrough changes all built (machines, ore chain, belts, Resonance, sigils, Rune Core sorting, chunk loading and build outline, Quarry controller-first with typed sizes and ignore list, Scrying Orb, guide book and JEI text), not compiled; ready for Main.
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

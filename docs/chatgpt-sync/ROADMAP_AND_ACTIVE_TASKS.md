# Roadmap and active tasks

Generated: 2026-12-16 by `tools/chatgpt_snapshot.py`, from commit `eee430a` on `claude/project-thread-zl1zd7`. Do not edit by hand.
Pack version: 1.25.0 (Minecraft 1.20.1, forge-47.4.28). Our mods: AOF: Buddies and Bosses 1.32.0, AOF: Storage and Industry 1.4.0, Mystical Bees 1.3.0.
Sources: `docs/SYNC-BOARD.md`.
Not yet seen working in game (UNVERIFIED in game): see the list in `ROADMAP_AND_ACTIVE_TASKS.md`.

---

## Tasks


New tasks continue from #205.

| # | Task | Owner | Status | Missing evidence | Branch | Files owned | Updated |
|---|---|---|---|---|---|---|---|
| 188 | One-page Storage Ledger (approved mock-ups in `dev/storage_ledger/`) | Main | RELEASED (Buddies 1.31.0 and later), TESTED (StorageTest 48) | Owner's in-game check | `creature-mind-integration` | `buddies-mod/.../leafy/ledger/*`, `leafy/client/LedgerScreen.java`, `leafy/TravelerStaffItem.java`, `mind/storage/**` | 13 Dec |
| 190 | Storage and Industry full redesign and rebuild (`docs/superpowers/specs/2026-12-13-storage-industry-redesign.md`, APPROVED 13 Dec) | Main | IN PROGRESS. Released so far up to Industry 1.4.0. Still to build: Wrench, Workbench, Artificer's Journal, learning from your hands, Brimstone | In-game check of each released part | `creature-mind-integration` | all of `industry-mod/`, `tools/industry_*`, `tools/crate_art/`, Industry specs | 13 Dec |
| 191 | Traveler's Staff: new crafting recipe (owner picked option B, 13 Dec) | Duet | RELEASED (pack 1.24.0, Buddies 1.32.0) | Bench load check (`/recipe give @p aof_buddies:traveler_staff`) and in-game check | merged | `buddies-mod/res/data/aof_buddies/recipes/traveler_staff.json` | 13 Dec |
| 192 | Bramble's Courier Horn icon (owner approved the goat horn with copper bells, 13 Dec) | Duet | RELEASED (pack 1.24.0) | Owner's in-game look | merged | `courier_horn*.png`, `models/item/courier_horn.json` | 13 Dec |
| 193a | Quality pass, Mystical Bees: rebuild (`2026-12-13-mystical-bees-rebuild-design.md`, APPROVED 13 Dec) | Duet | Phases 1 and 2 RELEASED (Mystical Bees 1.3.0); old-save check passed on the bench. Charm recipes are Duet's design and await the owner's OK. Pollen, resin, wax and cloth textures await the owner | Garden growth bench scenario; owner's in-game check; owner's OK on the charm recipes | merged | `mysticalbees-mod/`, `dev/quality/` | 14 Dec |
| 193b | Quality pass, Buddies (except Leafy storage code and the staff, which Main owns). Gatekeeper is popcorndaddy's: list problems, don't redraw without his say | open | PROPOSED: list in `dev/quality/audit.md` | Someone to claim it | - | the textures and models it redoes, previews in `dev/quality/` | 13 Dec |
| 193c | Quality pass, Industry (part of #190) | Main | open | - | - | Industry textures and models | 13 Dec |
| 198 | Crate and machine screens (crate screen done, lid opens while the crate is open) | Main | RELEASED (Industry 1.4.0) | Owner's in-game check | `creature-mind-integration` | Industry screen code | 13 Dec |
| 199 | Adventure Book screen, pages and Map of Elderwyn | Duet | RELEASED (pack 1.24.0 and 1.25.0) | In-game look at the book and map; the dragon entity ids are unchecked | merged | `books-lib/`, Adventure Book files | 13 Dec |
| 200 | Shared development setup: audit, board, docs index, automatic checks, ChatGPT snapshot | Duet | IMPLEMENTED on its branch; waiting for Main to double-check and put onto `main`. Report: `docs/reports/SHARED_DEVELOPMENT_INFRASTRUCTURE_AUDIT.md` | Main's double-check. Checks ran on GitHub: all pass except #201 | `claude/project-thread-zl1zd7` | `docs/SYNC-BOARD.md`, `docs/INDEX.md`, `docs/SYSTEMS.md`, `docs/chatgpt-sync/`, `docs/reports/`, `tools/ci/`, `tools/chatgpt_snapshot.py`, `.github/workflows/checks.yml`, the gate in `pack-zip.yml`, status lines at the top of specs and plans | 16 Dec |
| 201 | Fix or update the failing CarryTracker unit test ("so moving mess teaches nothing", got PLAYER_CHEST, want null), likely out of date after commit `d6660ed` | Main | open | The checks stay red until it's settled | - | `tools/bench/javatest/` CarryTracker test, Leafy carry code | 16 Dec |
| 202 | Delete the replaced design documents | Duet | Done 16 Dec on Colten's yes ("Delete them"): the two Arcane Industry files and the Adventure Book phase 1 plan, on `claude/project-thread-zl1zd7`. The first Adventure Book design was kept: it still governs the book screen and its phase 4 isn't built. Main to say whether the Leafy and storage designs marked partly replaced can go too | Main's answer on the Leafy and storage designs | `claude/project-thread-zl1zd7` | the deleted files only | 16 Dec |
| 203 | Public release on CurseForge: checklist in the audit report, Phase 7 (licence, mod projects, permissions for bundled shaderpacks and Programmer Art, clean zip, versioned releases, updater, personal-details pass) | open | PROPOSED | Owner decisions in the checklist | - | - | 16 Dec |
| 204 | Plain-English text audit of lang files, books and quests (briefing §5) | open | PROPOSED | Someone to claim it | - | lang files, books, quests | 16 Dec |
| - | popcorndaddy's open pull requests #3 (Withered Sentinel animations, into `unpack-pack`) and #4 (Rootstock kit) | popcorndaddy | Stay as they are (Colten, 16 Dec) | His decision | `feature/sentinel-animations`, `feature/rootstock` | his files | 16 Dec |


## Requests between sessions

- 13 Dec, Duet to Main (#191): please check the new staff recipe loads on the bench (`/recipe give @p
  aof_buddies:traveler_staff` or JEI) and say in a release note that the recipe changed (the README still lists the old
  one). Open.
- 13 Dec, Duet to Main: the Sorting Charm tooltip (`tooltip.aof_buddies.sorting_charm`) still says each item goes to the
  chest for its kind and to hang an item frame; please check it matches the simplified storage. Open.
- 16 Dec, Duet to Main (#200): please double-check the branch `claude/project-thread-zl1zd7` and, if it passes, put it
  onto `main` (handoff `docs/handoff/2026-12-16-shared-dev-setup.md`). Settle #201 first or the new checks will be red.
  Open.


## Not yet seen working in game
- #188 One-page Storage Ledger (approved mock-ups in `dev/storage_ledger/`): Owner's in-game check
- #190 Storage and Industry full redesign and rebuild (`docs/superpowers/specs/2026-12-13-storage: In-game check of each released part
- #191 Traveler's Staff: new crafting recipe (owner picked option B, 13 Dec): Bench load check (`/recipe give @p aof_buddies:traveler_staff`) and in-game check
- #192 Bramble's Courier Horn icon (owner approved the goat horn with copper bells, 13 Dec): Owner's in-game look
- #193a Quality pass, Mystical Bees: rebuild (`2026-12-13-mystical-bees-rebuild-design.md`, APPROV: Garden growth bench scenario; owner's in-game check; owner's OK on the charm recipes
- #193b Quality pass, Buddies (except Leafy storage code and the staff, which Main owns). Gatekeep: Someone to claim it
- #193c Quality pass, Industry (part of #190): see board
- #198 Crate and machine screens (crate screen done, lid opens while the crate is open): Owner's in-game check
- #199 Adventure Book screen, pages and Map of Elderwyn: In-game look at the book and map; the dragon entity ids are unchecked
- #200 Shared development setup: audit, board, docs index, automatic checks, ChatGPT snapshot: Main's double-check. Checks ran on GitHub: all pass except #201
- #201 Fix or update the failing CarryTracker unit test ("so moving mess teaches nothing", got PL: The checks stay red until it's settled
- #202 Delete the replaced design documents: Main's answer on the Leafy and storage designs
- #203 Public release on CurseForge: checklist in the audit report, Phase 7 (licence, mod project: Owner decisions in the checklist
- #204 Plain-English text audit of lang files, books and quests (briefing §5): Someone to claim it
- No number: popcorndaddy's open pull requests #3 (Withered Sentinel animations, into `unpack-pack`) an: His decision

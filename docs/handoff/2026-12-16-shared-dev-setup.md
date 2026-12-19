# Handoff: shared development setup applied (board #200), 16 Dec 2026

From Claude Duet, branch `claude/project-thread-zl1zd7`. For **Main** to double-check and, if it passes, put onto
`main`. Departments (Master Academy): studio pipeline, memory and large tasks, QA and debugging, Minecraft modpacks.

Colten approved the plan in `docs/reports/SHARED_DEVELOPMENT_INFRASTRUCTURE_AUDIT.md` on 16 Dec ("Apply it"). Scope:
documents and automatic checks only. **No game code, assets, recipes, mod versions or released files changed. Only the three
files below were deleted, on Colten's yes. No branch was merged, deleted or rewritten. Nothing went onto `main`.**

## What changed

| File | Change |
|---|---|
| `docs/SYNC-BOARD.md` | Rebuilt: people and roles, status words, rules (rule 2 now matches real branch names, rule 6 says who releases), one PC line per PC, one row per task with a "Missing evidence" column, new rows #199-#204, open requests kept. Old duplicate rows and the long log were removed; Git history keeps them. |
| `docs/CLAUDE-DUET-BRIEFING.md` | §1 refreshed (popcorndaddy as full collaborator, branches, public release; the personal PC folder path replaced by a description). Rule 6 reconciled with rules 17 and 19. Rules renumbered in order (20 moved up). New rules 23 (who does what), 24 (checks before anything goes out) and 25 (popcorndaddy's work stays), each with Colten's words. §3 versions now 1.32.0, 1.4.0, 1.3.0. §5 open work now points at the board. |
| `CLAUDE.md` | Who works on the pack, the index, and ten short rules for every AI session. |
| `docs/INDEX.md` (new) | Every document, what it's for and its status; which document wins. |
| `docs/SYSTEMS.md` (new) | One block per system: purpose, status, code, tests, latest decision. |
| 21 specs and plans | One status line added under the title of each. No other edits. |
| `tools/ci/run_checks.py` (new) | The automatic checks (blocking: unit tests, JSON, textures and models in all three mods, translation keys, versions, secrets, duplicate board numbers; warnings: old-English words, unused textures, docs). |
| `.github/workflows/checks.yml` (new) | Runs the checks on every push to a work branch and every pull request. |
| `.github/workflows/pack-zip.yml` | The zip job now `needs:` the checks, so the pack zip is only built when they pass. |
| `tools/bench/javatest/run_mind.sh` | Now runs from the repo root wherever it's started (it failed from its own folder). |
| `tools/chatgpt_snapshot.py` (new) and `docs/chatgpt-sync/` (5 files) | The ChatGPT snapshot. The releasing Claude reruns it at each release and commits the diff. |
| `docs/reports/SHARED_DEVELOPMENT_INFRASTRUCTURE_AUDIT.md` | A short "Applied" note at the top. |

## What I checked (this session, 16 Dec)
- `python3 tools/ci/run_checks.py`: every check passed except **one known unit test failure** (fixed 19 Dec, #201), CarryTrackerTest "so
  moving mess teaches nothing" (got PLAYER_CHEST, want null). Unit tests otherwise: Mind 149, Storage 48, Anim 74,
  Cross 21, Garden 14, CrateSort 9, Sway 7, Carry 4. JSON: 922 files read. Assets: nothing missing in all three mods.
  Lang: no missing keys. Versions: mods.toml and `overrides/mods` jars match. Secrets: none found.
- I broke a model's texture path and duplicated a board number on purpose: both were caught, then restored.
- The Checks workflow ran on GitHub for this branch (run 49933517071, commit `c33d20c`): same result as here, every
  check passed except the CarryTracker test, so the run is red. The pack-zip gate only runs on `main` and
  `unpack-pack`, so it has not run yet.

## Before this goes onto `main` (Main)
1. **Settle board #201 (CarryTracker test) first.** The test is probably out of date after commit `d6660ed`. Once
   this is on `main`, a red check stops the pack zip from being built, which is the point of the gate.
2. Read the board rows I wrote for your tasks (#188, #190, #193c, #198, #201) and correct anything I got wrong.
3. The warnings are for you and the owners to judge, never to act on blindly:
   - `buddies-mod/res/META-INF/mods.toml` is a second mods.toml (says 1.2.0); the build uses `buddies-mod/META-INF/`.
     It looks like the stray copy you deleted from Mystical Bees.
   - `tools/export-pack.ps1` holds a personal Windows folder path; the repo is public (public release checklist).
   - 28 textures that no file mentions (some may be built by name in code).
   - `aof_buddies:adventure_book` and `mysticalbees:field_guide` have no item name in their mod's lang file (may be named elsewhere).
4. After merging, run `python3 tools/chatgpt_snapshot.py` on `main` and commit, so the snapshot names the right commit.

## Deleted on Colten's yes (board #202)
Colten said "old designs need to be deleted" and, shown the list, "Delete them" (16 Dec). Deleted on this branch:
1. `docs/superpowers/specs/2026-12-08-arcane-industry-plan.md` (owner replaced it on 8 Dec)
2. `docs/superpowers/specs/2026-12-08-arcane-industry-roster.md` (same)
3. `docs/superpowers/plans/2026-12-06-adventure-book-phase1-look.md` (the "look" was replaced by the shared book style)

**Kept, though it was on the list:** `docs/superpowers/specs/2026-12-06-adventure-book-design.md`. Before deleting I
found that `2026-12-12-aof-book-style.md` says the Adventure Book follows it, and its phase 4 (page and cover
animations, page sound, wax seals on unread letters) isn't in `BookScreen.java`. Its status line now says so. Colten
was told.

Main should say whether these are partly or fully replaced, so they can be deleted or cut down:
`2026-12-06-leafy-quartermaster-design.md`, `plans/2026-12-06-leafy-phase1-categories.md` and parts of
`2026-12-13-storage-index-design.md`. The design bible's file list (line ~522) still names the two deleted Arcane files
as history.

## Not done, on purpose
- Only the three files above deleted (Colten's yes); no branch touched, no GitHub settings changed, nothing pushed to `main` or `unpack-pack`.
- The public release checklist (#203) is only listed; each item needs the owners' decisions.

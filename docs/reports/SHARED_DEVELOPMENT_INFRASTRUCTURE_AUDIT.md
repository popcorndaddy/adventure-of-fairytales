# Shared development infrastructure: audit and proposed plan

| | |
|---|---|
| Date | 16 Dec 2026 |
| Written by | Claude Duet (Claude Code session), branch `claude/project-thread-zl1zd7` |
| Repository state audited | `main` at `2553f63` ("Pack zip 1.25.0", 13 Dec 2026 22:20 Chicago), full history fetched |
| Pack version | 1.25.0 (Forge 1.20.1, 47.4.28). Our mods: Buddies & Bosses 1.32.0, Storage and Industry 1.4.0, Mystical Bees 1.3.0 |
| Sources read | `CLAUDE.md`, `docs/CLAUDE-DUET-BRIEFING.md`, `docs/SYNC-BOARD.md`, `docs/writing-standard.md`, `docs/animation-directive.md`, the headings of `docs/creative-directive.md`, `docs/industrial-fantasy-directive.md` and `docs/art/style-guide.md`, every file in `docs/handoff/`, the specs and plans in `docs/superpowers/`, `docs/creature-mind/`, `README.md` headings, `.github/workflows/pack-zip.yml`, `tools/` (build, bench, checks), `overrides/aof-update.ps1`, every remote branch and both open pull requests, the GitHub release and Actions history, and the newest turns of the owner's "Minecraft Forge modpack build" chat (last activity 14 Dec 04:23 UTC) |
| Scope | Read-only audit and plan. **Nothing in the game, the mods, the docs, the branches or the GitHub settings was changed.** This report is the only file added. |

**How to read the evidence marks.** **[Verified]** means I checked it myself in this session (a command, a file or the
GitHub API), and the check is named. **[Reported]** means a document or the chat says so and I did not re-check it.
**[Assumption]** means my own inference. Nothing here was compiled against Minecraft, run in a game client or tested on
the owner's PC: this cloud session can't reach the Forge and Mojang download sites.

---

## Summary

The project already has most of what a shared setup needs: one rulebook (`CLAUDE.md` pointing to the briefing, the
board and the standards), a board for claiming work, dated handoff notes, approved specs, a no-Gradle build script, a
test bench and 300+ pure-Java unit tests, and a GitHub Action that builds the pack zip. It was designed for **two
Claude sessions**, not for **two humans plus several AI tools**, and the board has grown by appending instead of
editing, so it now holds duplicate rows and stale statuses.

The fixes are mostly about **records, not code**:

1. Tidy the sync board into one row per task with a clear status, an owner of any kind (Colten, popcorndaddy, a Claude
   session or ChatGPT-assisted) and a "verified how" column, and move its history to an archive file.
2. Add a short documentation index and a status vocabulary, and put a status line on each spec.
3. Write down a branch workflow that matches how branches are actually named.
4. Add a small, generated ChatGPT snapshot folder.
5. Add one GitHub Action that runs the checks we already have (unit tests, asset check) on every push.

Two pieces of unmerged work belong to popcorndaddy (open PRs #3 and #4) and need his decision. The repository is
**public**, which matters for what the docs contain and for any ChatGPT plan. One unit test fails today.

---

## Phase 1: current state

### 1.1 Repository and branches

**[Verified]** `git fetch --unshallow`, then `git rev-list` and `git cherry` against `origin/main` for every branch:

| Branch | Last commit | Commits not on `main` | State |
|---|---|---|---|
| `main` | 13 Dec | 0 | Release branch. Pack 1.25.0. The player updater reads it. |
| `unpack-pack` | 13 Dec | 0 | Same commit as `main` (mirror). The Action also builds a zip from it. |
| `creature-mind-integration` | 13 Dec | 0 | Same commit as `main`. The board calls it Main's working branch. |
| `claude/project-thread-zl1zd7` | 13 Dec | 0 | This audit's branch (cut from `main`). |
| `claude/project-thread-874y6f` | 14 Dec | 0 | Duet: Mystical Bees phases 1 and 2. Fully merged (pack 1.25.0). |
| `claude/project-thread-m7p586` | 13 Dec | 0 | Duet: book screen, Adventure Book, Map of Elderwyn. Fully merged. |
| `claude/project-thread-2zwkhh` | 13 Dec | 0 | Duet: Courier Horn icon. Fully merged. |
| `claude/project-thread-s8jzhj` | 13 Dec | 0 | Duet: Traveler's Staff recipe. Fully merged. |
| `feature/cave-dweller-smooth` | 13 Dec | 0 | popcorndaddy: Cave Dweller. Fully merged (1.23.1). |
| `storage-industry` | 7 Dec | 0 | Fully merged. |
| `leafy-quartermaster` | 6 Dec | 0 | Fully merged. |
| `book-phase1` | 6 Dec | 0 | Fully merged; its "look v2" is not the target (briefing §4). |
| `feature/withered-sentinel-knight` | 28 Nov | 0 | popcorndaddy. Fully merged (PR #5 closed). |
| `feature/gatekeeper-boss` | 23 Nov | 0 | popcorndaddy. Fully merged (PR #2 closed). |
| **`feature/sentinel-animations`** | 6 Dec | **3 (2 unique changes)** | popcorndaddy. **Open PR #3** into `unpack-pack`: Withered Sentinel howl attack, a 12-animation rebuild, Blender-to-GeckoLib preview tools. |
| **`feature/rootstock`** | 22 Nov | **3 (all unique)** | popcorndaddy. **Open PR #4** into `main`: "Rootstock v1.65", a Claude Code project kit (its own `CLAUDE.md`, `.claude/settings.json` hooks, 9 skills, ~30 Python tools, FLAGS/LESSONS/WIKI method docs, about 33,600 lines). |

- **[Verified]** 12 of the 16 branches are fully contained in `main`. Only the two popcorndaddy branches above hold work
  that `main` doesn't have.
- **[Verified]** `crate-tiers` (named in the briefing) no longer exists on GitHub; it was merged on 7 Dec.
- **[Verified]** Commit authors across all branches: Claude 362, popcorndaddy 50, Colten 2. Claude commits don't say
  which session (Main or Duet) made them; only the message text tells.
- **[Verified]** GitHub: the repository is **public**, default branch `main`, issues on, merge and squash merges both
  allowed, "delete branch on merge" off. Branch protection could not be read with this session's access (HTTP 403), so
  whether `main` is protected is **unknown**.
- **[Verified]** Repository size: `.git` is 1.8 GB locally, about 1.78 GB on GitHub. 81 commits add or change a pack
  zip, and the mod jars live in `overrides/mods/`. The current root zip is 53.6 MB.

### 1.2 Documentation and what each file is for

| File | Purpose | Notes from the audit |
|---|---|---|
| `CLAUDE.md` | Entry point: read the board, the briefing, the writing standard, the animation directive and the newest handoff | Short and good. Doesn't mention popcorndaddy, the creative directive, ChatGPT or branches. |
| `docs/CLAUDE-DUET-BRIEFING.md` | Project facts, 22 owner rules, our mods, current decisions, open work | The real rulebook. Parts are stale (see 1.6). |
| `docs/SYNC-BOARD.md` | Task claims, file ownership, PC line, requests, log | See Phase 4. |
| `docs/writing-standard.md` | Plain-English rule for all text | Current. |
| `docs/animation-directive.md` | Animation standard and workflow | Current. |
| `docs/creative-directive.md` (551 lines) | Creative and design standard | Current per briefing rule 12. |
| `docs/industrial-fantasy-directive.md` (481 lines) | Governing prompt for Storage and Industry | Current per briefing §4. |
| `docs/art/style-guide.md` | Pixel art process and rulings | Current. |
| `docs/superpowers/specs/` (13) and `plans/` (8) | Designs and step plans | Only 3 of 13 specs carry a status line. Several are superseded with no mark. |
| `docs/handoff/` (13) | Dated handoffs | No handoff for the 1.25.0 release; it's only in the board's log. |
| `docs/creature-mind/` | Authoring guide, compliance, template, 12 Dec handoff | Current. |
| `README.md` (542 lines) | Player-facing "Play it" plus a changelog for every version since 1.5.0 | Doubles as release notes. |
| `PERFORMANCE.md`, `CREDITS-SOUNDS.md` | Performance profile; sound credits | Not reviewed in depth. |
| `tools/bench/README.md` | How the test server works | Current. |

- **[Verified]** There is **no documentation index**: nothing lists every doc with one line on what it is.
- **[Verified]** No file mentions ChatGPT.
- **[Verified]** Some shared knowledge lives **outside the repo**: the Duet side keeps a spec digest and per-task working
  notes in its own project folder, and the Main side keeps its working memory in the owner's claude.ai chat. Neither is
  visible to popcorndaddy, his own Claude, or ChatGPT.

### 1.3 Development and release workflow today

**[Verified from the board and the release handoffs]**

1. Main (the modpack chat's Claude) works on `creature-mind-integration`, and since 13 Dec that branch equals `main`.
2. Duet works on one `claude/project-thread-*` branch per task (its sessions can only push to that name), writes a
   handoff and a board line, and hands the branch to Main.
3. Main merges Duet's branches, bumps versions, builds the jars with `tools/build_mod.sh`, runs the bench where usage
   allows, commits the jars to `overrides/mods`, updates the README changelog, and pushes `main`, `unpack-pack` and
   `creature-mind-integration` to the same commit.
4. Main installs on the owner's PC through Remote Control (after checking the game is closed), keeps one older jar in
   the Recycle Bin, and records it on the board's PC line.
5. Players update with `Update Pack.bat` (`overrides/aof-update.ps1`), which reads `main` through GitHub's public API,
   or import the zip from the "Pack: main" release.
6. popcorndaddy works on `feature/*` branches and merges into `unpack-pack`/`main` himself or through PRs. **[Verified]**
   On 13 Dec his 1.23.1 release went straight to `main` without a board line, and Main asked on the board for future
   releases to go through Main.

### 1.4 Build and test automation

| What | Where | Status in this audit |
|---|---|---|
| Pack zip on every push to `main` and `unpack-pack`, published to the "Pack: <branch>" pre-release (old asset replaced each time) | `.github/workflows/pack-zip.yml` | **[Verified]** 99 of the last 100 runs succeeded; 1 failed at the Publish step (14 Dec 04:05 UTC, `unpack-pack`), the next run passed. |
| Build a mod without Gradle | `tools/build_mod.sh` | **[Verified]** Needs a toolchain folder that only exists in Main's environment; not present here, so not run. |
| Test server and RCON scenarios (40+ scenarios) | `tools/bench/` | **[Reported]** Used by Main. Not run here (needs the server files from the PC). |
| Pure-Java unit tests (no Minecraft) | `tools/bench/javatest/run*.sh` | **[Verified, run today with Java 21 at `--release 17`]** Mind 149, Storage 48, Anim 74, Cross 21, Garden 14, CrateSort 9, Sway 7, Carry 4: **326 passed.** `run.sh` (CarryTracker): **11 passed, 1 FAILED** ("so moving mess teaches nothing": got `PLAYER_CHEST`, wanted nothing). `run_mind.sh` only works from the repo root. |
| Model and blockstate references exist | `tools/check_assets.py` | **[Verified, run today]** "missing: none". Covers Buddies and Industry, not Mystical Bees. |
| Creature species files | `tools/creature_check.sh` | Exists; not run. |
| Quest audit, log scanner | `tools/quest_audit.py`, `tools/log_scan.py` | Exist. `quest_audit.py` reads a file from `/tmp` that only exists in a previous session, so it can't run as is. |
| JSON validity | none | **[Verified]** A strict parse of 1,178 JSON files finds 33 "failures", and all of them are on purpose: species files open with `//` comments (our own reader allows it) and several mod configs are JSON5. A validator must allow for both. |
| Localization, duplicate resources, unused assets, secret scanning, doc consistency | none | No tool exists. |

**[Assumption]** The failing CarryTracker check looks like a test that wasn't updated when the 13 Dec storage change
made "moving any item between chests teach Leafy" (commit `d6660ed`); the board's own test list names `CarryTest 4`,
not this one. Main should confirm before anyone edits it.

### 1.5 How the Claudes fit in today

- **Main** (the owner's claude.ai chat, with Remote Control on Colten's PC): the only session that builds jars, bumps
  versions, releases and installs. It owns Storage and Industry, Leafy's storage code and the staff.
- **Claude Duet** (this app, cloud sessions): one session per task, one `claude/project-thread-*` branch each; owns the
  tasks the board gives it (recently: staff recipe, horn, quality pass, Mystical Bees rebuild, Adventure Book). It
  can't build or install.
- **Claude Desktop / Claude Code on a PC:** **[Reported]** a Claude Code session on Colten's PC is blocked by a hook
  that needs Git Bash. **[Assumption]** The hook may come from the Rootstock kit (PR #4 adds hooks in
  `.claude/settings.json`) or from a plugin; I couldn't confirm which from here.
- **popcorndaddy's own AI setup:** unknown. **[Assumption]** Rootstock suggests he uses Claude Code with that kit.

### 1.6 Outdated documentation and unresolved decisions

**[Verified]** by comparing the docs with the branches and the release log:

- **Briefing §1** names `creature-mind-integration` as the newest work branch and lists `crate-tiers`; all three
  release branches are now one commit and `crate-tiers` is gone. "Installed on the PC (13 Dec)" lists Buddies 1.31.1 and
  Industry 1.1.4; the PC now has 1.32.0, 1.4.0 and 1.3.0.
- **Briefing §3** describes Industry as 1.1.4 with unreleased 1.2.0 work, and says the Mystical Bees redesign is
  "planned after Storage and Industry"; Industry is 1.4.0 and Bees phases 1 and 2 shipped as 1.3.0.
- **Briefing §5** still lists the staff recipe, the horn and the Adventure Book as open; they shipped in 1.24.0 and
  1.25.0 (not yet seen in game).
- **Briefing rules** are numbered 19, 21, 22, 20 at the end. **Rule 6** ("delete to the Recycle Bin, never hard-delete")
  conflicts with **rules 17 and 19** (delete replaced systems outright; erase older jars). This task's own rule ("do not
  delete files or historical records") adds a third reading. The owner should say which applies to documents.
- **Board rule 2** says Duet uses `duet/<task>` branches cut from `creature-mind-integration`; Duet can only push
  `claude/project-thread-*`, and the log itself says to cut from `main`.
- **Specs:** `2026-12-13-mystical-bees-rebuild-design.md` says "Nothing here is built yet" (phases 1 and 2 are built).
  `2026-12-08-arcane-industry-plan.md` and `-roster.md` were replaced by the industrial fantasy directive (owner, chat
  turn 1175) but aren't marked. `2026-12-06-adventure-book-design.md` and the `book-phase1` plan were replaced by the
  Book of Creatures style. The 13 Dec storage simplification replaced parts of `2026-12-06-leafy-quartermaster-design.md`
  and the rooms/networks parts of `2026-12-13-storage-index-design.md` (its §9 is current).
- **Open owner decisions on record:** Mystical Bees charm recipes (Duet's design, waiting for the owner's OK); pollens,
  resins, wax and cloth textures; Mystical Bees eggs in the creative tab or JEI; the cutting board; the rest of Industry
  (Wrench, Workbench, Artificer's Journal, "learn from your hands", Brimstone); CurseForge projects for our three mods;
  The Hollow and structures on hold.
- **Waiting on in-game checks (none seen in game yet, per the 1.24.0 and 1.25.0 notes):** the Storage Ledger (#188), the
  new book screen and each dragon picture (only Night Fury's id confirmed), the story boss pages, the crate screen, the
  lid opening with the screen, the lid lighting, the lid with a backpack on top, Mystical Bees garden growth (skipped),
  two Bees self-test checks that were fixed but not rerun.

### 1.7 Potential branch conflicts

- **[Verified]** No active task branch is ahead of `main` except PRs #3 and #4.
- **PR #3 (`feature/sentinel-animations`)** targets `unpack-pack` and was cut before the Withered Sentinel rework that
  `main` got on 29 Nov. It touches `withered_sentinel.animation.json` and the boss's KubeJS startup script. Merging it
  could undo newer Sentinel work. **[Assumption]** It may be partly superseded; only popcorndaddy can say.
- **PR #4 (`feature/rootstock`)** replaces the root `CLAUDE.md` and adds a second set of process docs (lessons, flags,
  wiki, workflows) and Claude Code hooks. Merged as is, it would compete with the current `CLAUDE.md` and docs, which this
  task says to keep. It should be a decision, not a merge.

### 1.8 How ChatGPT can use the project knowledge today

- **[Verified]** Nothing is prepared for it. The knowledge is spread over about 70 Markdown files, several of them
  450-550 lines, plus a 542-line changelog; too much to paste each time, and some of it is stale.
- **[Assumption]** The practical routes are: uploading a few files to a ChatGPT project, or, if their ChatGPT plan
  offers a GitHub connection, letting it read the repo. I haven't checked what either person's ChatGPT plan offers.
- Because the repo is public, anything written for ChatGPT is also public.

### 1.9 Missing infrastructure (short list)

1. A one-page documentation index with a status for each doc.
2. A single status vocabulary used by the board, specs and handoffs.
3. A board that has one row per task, supports human owners, and separates "built", "tested" and "seen in game".
4. A written branch and worktree workflow for two humans and several sessions.
5. A CI check job (unit tests and data checks) on every branch; today CI only zips the pack.
6. A ChatGPT snapshot and a way to refresh it.
7. A short note on what may and may not go into a public repo.

---

## Phase 2: one source of truth (proposal)

Keep every existing document. Add one index, one status vocabulary and status lines; nothing gets a competing copy.

### 2.1 Precedence (written down, mostly as it already is)

1. The owner's newest explicit words (Colten's, and popcorndaddy's for his own systems such as the Gatekeeper and the
   Withered Sentinel; see question Q1).
2. `docs/CLAUDE-DUET-BRIEFING.md` §2 standing rules, and the standards it names (writing, animation, creative, art,
   industrial fantasy).
3. A spec whose status line says APPROVED, then the newest handoff about that system.
4. Older specs and plans, read only where nothing newer speaks.

A conversation idea is never APPROVED unless the owner's approval is recorded with his words and the date.

### 2.2 Status vocabulary

| Status | Meaning | Evidence required |
|---|---|---|
| PROPOSED | Written down, waiting for the owner | Link to the proposal |
| APPROVED | The owner said yes | His words and the date |
| IN PROGRESS | Someone is working on it now | A claimed board row and a branch |
| IMPLEMENTED | The code or data is in the source | Commit and branch |
| TESTED | Passed a named automated test | Test name and result, date |
| VERIFIED IN-GAME | Seen working in Minecraft | Who saw it, when, screenshot or log |
| UNVERIFIED | Not enough evidence either way | What is missing |
| SUPERSEDED | Replaced by a newer approved decision | Link to the replacement |
| DEPRECATED | Kept for the record, no longer supported | Reason and date |

A system can carry more than one at once (for example IMPLEMENTED + TESTED, not VERIFIED IN-GAME). The board shows the
highest one reached plus what's still missing.

### 2.3 Where each piece lives

- **New `docs/INDEX.md`:** one line per document with its status; specs and plans grouped by system.
- **New `docs/SYSTEMS.md`:** one short block per significant system (Leafy and the Creature Mind, Storage Ledger, Sorting
  Crate, Industry machines, Mystical Bees, books, bosses, classes, updater and release), each with purpose, status,
  code location, dependencies, spec, tests and verification, latest decision and open questions. It links to the specs
  instead of repeating them.
- **Existing specs:** add a status line at the top of each (no other edits). Superseded ones get "SUPERSEDED by <file>".
- **Briefing:** refresh the stale facts in §1, §3 and §5, renumber the rules, and point "open work" at the board so it
  isn't kept in two places.

---

## Phase 3: two humans and several AI sessions (proposal)

### 3.1 Rules every AI session follows (added to `CLAUDE.md` in a few lines)

1. Pull, then read `CLAUDE.md`, the briefing, the board and the newest handoff before doing anything.
2. Say which branch you are on, and only work on a branch made for your task.
3. Claim a board row and push that claim before writing code or art. Seeing a task listed is not permission to take it.
4. Don't edit files another active row owns; write a request on the board instead.
5. Never overwrite uncommitted work. Run `git status` first; if anything is uncommitted that isn't yours, stop and ask.
6. Never assume another session has finished. Only its board row and handoff say so.
7. Record decisions (with the owner's words) and changed files in the handoff; never claim TESTED or VERIFIED IN-GAME
   without the evidence the status table asks for.
8. Write a handoff when you stop, finished or not.

### 3.2 Branches

| Who | Branch | Notes |
|---|---|---|
| Release | `main` | Stable. Only the release manager pushes here. `unpack-pack` stays an exact mirror until the owner says it can retire (the updater still falls back to it). |
| Main (modpack chat) | `creature-mind-integration` today; proposed: `main-session/<task>` per task | Keeps today's habit working while moving to one branch per task. |
| Claude Duet | `claude/project-thread-*` (fixed by the app) | Board rule 2 updated to say so. |
| popcorndaddy | `feature/<task>` | As today. |
| Colten (hand edits) | `colten/<task>` | New. |
| ChatGPT-assisted work | The branch of the human or Claude session that applies it | ChatGPT doesn't push; a person or Claude applies its suggestions and says so in the commit. |

**Worktrees:** when two sessions work on the same PC, each uses its own `git worktree` folder (for example
`..\aof-<task>`), so two agents never share one working folder. One folder per session, one branch per task.

**Commits:** add a trailer saying who made it, e.g. `Session: Main`, `Session: Duet`, `Session: popcorndaddy's Claude`,
so the history shows which session did what.

**Merging:** task branches reach `main` through a pull request (or Main's merge, as today), after the board row says
APPROVED where the owner's approval is needed. No branch is deleted as part of this work.

### 3.3 The release manager

Today only Main releases and installs. The plan keeps that unless the owner chooses otherwise (Q2), and adds one line:
popcorndaddy's releases also get a board line and a version bump that doesn't collide with Main's.

---

## Phase 4: the sync board

### 4.1 What the audit found

**[Verified]** by reading `docs/SYNC-BOARD.md` against the commits:

- **Duplicate task IDs:** #190 appears twice, #191 twice, #192 twice, #193 three times. Rows were appended instead of
  updated, so each task shows its old and new status at once.
- **Conflicting statuses:** #190 says both "Phase A in progress" and "no game code until he approves" (code has since
  shipped in Industry 1.2.0 to 1.4.0). #191 and #192 say both "Open, free to claim" and "Done".
- **Done but shown as open:** #191 (staff recipe) and #192 (horn) shipped in 1.24.0; #193's Mystical Bees phases 1 and 2
  shipped in 1.25.0; #189 is done. The board never records "released".
- **Missing rows:** #198 (crate and machine screens) is named in the log and shipped in Industry 1.4.0 but has no row.
  The Adventure Book, Map of Elderwyn, Cave Dweller and the 1.25.0 release have no rows.
- **Needs a clear owner:** #193's Buddies part ("Buddies: open"); Main's Industry quality part ("Main: open"); the
  remaining Industry content; CurseForge projects; the text audit (briefing §5.5).
- **Waiting for owner approval:** the Mystical Bees charm recipes; pollens, resins, wax and cloth textures; Bees eggs
  placement; the cutting board.
- **Waiting for compile, tests or in-game checks:** listed in 1.6 above; the board doesn't track any of them.
- **Header and log:** "Last updated 13 Dec 13:10" is stale; the PC section has two "PC: free" lines; the log is out of
  order and mixes Chicago time with UTC (the "14 Dec" Duet entries happened before the "13 Dec 22:35" Main entry).
- **Requests:** two are unanswered (the staff recipe bench check, which shipped without a recorded bench run, and the
  Sorting Charm tooltip wording) and one line still reads "(none yet)".
- **Who it supports:** only "Main" and "Duet". popcorndaddy, a PC Claude Code session and ChatGPT have no place.

### 4.2 Proposed structure (history kept)

- **`docs/SYNC-BOARD.md`** becomes the live board only:
  - Header with "last updated", in one time zone (Chicago).
  - Rules (the current 8, with rule 2 fixed and the 3.1 rules folded in).
  - People and sessions: Colten, popcorndaddy, Main, Duet, PC Claude Code sessions, ChatGPT-assisted.
  - PC line: one line, newest only.
  - **One table, one row per task:** `ID | Task | Owner | Status | Missing evidence | Branch | Files owned | Updated`.
    When a task changes, its row is edited, never appended.
  - Requests, with "answered" marks.
- **New `docs/board-archive/2026-12.md`** keeps the full current board text word for word, plus every future log line,
  so nothing historical is deleted.
- Task IDs stay as they are; the next new ID continues from the highest used (#198, so new tasks start at #199).

An AI only takes a row whose Owner is blank or names it, and only after pushing its claim.

---

## Phase 5: ChatGPT knowledge package (proposal)

Folder `docs/chatgpt-sync/`, small enough to upload in one go (target: under about 60 KB in total):

| File | Holds | Built from |
|---|---|---|
| `MASTER_CONTEXT.md` | What the pack is, who's who, the owner's rules in short form, how to read statuses | Briefing §1-2, writing and animation standards (summarised, with links) |
| `MOD_REGISTRY.md` | Our three mods: id, version, folders, main systems, dependencies on other mods | `mods.toml` files, `manifest.json`, briefing §3 |
| `SYSTEMS_AND_DEPENDENCIES.md` | The system blocks from `docs/SYSTEMS.md` | `docs/SYSTEMS.md` |
| `ROADMAP_AND_ACTIVE_TASKS.md` | The live board table and open owner questions | `docs/SYNC-BOARD.md` |
| `DECISIONS_AND_CHANGE_HISTORY.md` | Recorded owner rulings (with dates) and the last ~5 releases | Briefing, spec status lines, README changelog |

Each file opens with: generated date, the Git commit it was made from, pack and mod versions, the source files used,
and a list of anything UNVERIFIED.

**How it's refreshed:** a small script, `tools/chatgpt_snapshot.py`, writes the five files from the sources above. A
person or a Claude session runs it after a release or a board change, reviews the diff, and commits it. A CI check
(Phase 6) can warn when the snapshot's commit is older than the latest release.

**How ChatGPT reads it:** someone uploads the folder to ChatGPT (or points ChatGPT at it, if their plan can read GitHub).
This is a manual refresh, not a live sync. ChatGPT reviews and plans; its suggestions reach the repo only through a
person or a Claude session, who notes it in the commit.

**Public repo note:** the snapshot will be public like the rest of the repo, so it carries no personal paths, account
names or anything private.

---

## Phase 6: automation (proposal)

Reuse what exists; add only checks that are fast and catch real problems.

| Check | Recommendation | Cost |
|---|---|---|
| Build verification | Keep on Main's toolchain for now. **[Assumption]** A GitHub-hosted runner can reach the Forge and Mojang sites, so a later Gradle or toolchain job is possible, but it's a separate project. | Later |
| Unit tests | New workflow `checks.yml`: run all `tools/bench/javatest/run*.sh` on every push and PR (Java 17, about a minute). Fix the working-folder assumption in `run_mind.sh`. | Small |
| JSON and resources | Extend `tools/check_assets.py` to Mystical Bees and add a JSON parse that allows `//` comments in species files and skips JSON5 configs and shaderpacks. | Small |
| Missing localization | A check that every registered item, block and our tooltip keys exist in `en_us.json`. | Small |
| Duplicate resources | Flag the same file path in two mods, or two identical textures under different names. Report only. | Small |
| Unused assets | Report textures and models nothing references. **Report only, never deletes.** | Small |
| Dependency validation | Compare `manifest.json` with each `mods.toml` dependency and the Forge version. | Small |
| Secret detection | Run gitleaks (or a simple pattern check) on pushes. **[Verified]** A pattern scan of `main` today found no tokens or keys; the bench RCON password is a local test-server default, low risk. | Small |
| Writing standard | The `grep` the writing standard already gives, run over lang files, books and quests. Report only. | Small |
| Documentation consistency | Check that the board has no duplicate IDs, every board link exists, every spec has a status line, and the ChatGPT snapshot isn't older than the latest release. | Small |
| Release artifacts | Keep `pack-zip.yml`. Consider adding a versioned release per pack version (e.g. `v1.25.0`) so old zips aren't lost, and stopping committing the zip to the repo root (Q8). | Owner's choice |

No check blocks a push at first; they report. The owner can make them required later.

---

## Final deliverable

### 1. What already works

- One entry point (`CLAUDE.md`) and one rulebook (the briefing), with clear standards for writing, animation, art and
  design.
- Claiming work on a board, per-task branches for Duet, dated handoffs, and approved specs with recorded rulings.
- Main's release routine: merge, build, bench, commit jars, push all release branches, install on the PC safely, keep
  one backup jar.
- The player updater and the automatic pack zip (99 of 100 recent runs green).
- 326 passing pure-Java unit tests and a clean asset check, run today.
- No unmerged work is stranded on any Claude branch.

### 2. What needs fixing

- The sync board: duplicate IDs, conflicting and stale statuses, missing rows, unordered mixed-time log, no human
  owners, no evidence column.
- Stale facts in the briefing (§1, §3, §5), out-of-order rule numbers, and the Recycle Bin rule that contradicts rules
  17 and 19.
- Board rule 2's branch naming.
- Specs without status lines, and superseded specs not marked.
- No handoff for the 1.25.0 release.
- One failing unit test (CarryTracker), and `run_mind.sh` only working from the repo root.
- CI only zips; it doesn't test.
- Knowledge kept outside the repo (the Duet spec digest and working notes, the Main chat) that other people can't see.

### 3. What should be preserved

Every file named in the task (`CLAUDE.md`, the briefing, the board, the four directives and standards), all specs,
plans and handoffs, all branches, both open PRs, the task numbering, the release routine, the updater, the pack zip
workflow, and the bench and test tools.

### 4. What should be consolidated

- Open work: one place (the board), with the briefing pointing to it.
- Board history: one archive file instead of duplicate rows.
- Spec status: a line on each spec plus the index, instead of status scattered in the board, briefing and chat.
- Shared knowledge from outside the repo: the parts that are decisions go into the briefing or spec status lines.

### 5. New files that are actually needed

| File | Why |
|---|---|
| `docs/INDEX.md` | One-page map of the docs with statuses |
| `docs/SYSTEMS.md` | One block per system: purpose, status, code, tests, spec, open questions |
| `docs/board-archive/2026-12.md` | Keeps the current board's history word for word |
| `docs/chatgpt-sync/` (5 files) and `tools/chatgpt_snapshot.py` | ChatGPT package and its generator |
| `.github/workflows/checks.yml` | Runs the existing tests and checks |
| `docs/handoff/2026-12-13-release-1.25.0.md` (optional) | Fills the missing release handoff from the board log |

Everything else is an edit to an existing file (the board, the briefing, `CLAUDE.md`, spec status lines,
`tools/check_assets.py`).

### 6. Recommended order

1. **Owner answers** the questions below. (Nothing changes before this.)
2. **Board:** archive the current text, rebuild the live table, fix rule 2, add people and the evidence column.
3. **Status lines and index:** add the vocabulary, a status line on each spec, `docs/INDEX.md`.
4. **Briefing refresh:** stale facts, rule numbering, the Recycle Bin wording (per Q12), point open work at the board.
5. **`CLAUDE.md`:** add the 3.1 rules and the branch table in a few lines.
6. **`docs/SYSTEMS.md`.**
7. **CI checks** (`checks.yml`, extended asset and JSON checks), report-only.
8. **ChatGPT snapshot** script and first snapshot.
9. **Branch decisions** for PRs #3 and #4 and the merged branches, only as the owners decide.

Steps 2 to 6 touch documentation only; step 7 adds a workflow and tools; none of them change gameplay, assets, recipes
or released versions.

### 7. Owner decisions and permissions needed

- **Q1.** Should popcorndaddy have the same authority as Colten over every part of the pack, or only over his own
  systems (the Gatekeeper, the Withered Sentinel, the Cave Dweller)? If you two disagree, whose word wins?
- **Q2.** Should Main stay the only one who releases to `main` and installs on Colten's PC, or should popcorndaddy also
  release, using a board line first?
- **Q3.** Is it OK to rebuild the sync board as one row per task, with the current text moved word for word to
  `docs/board-archive/2026-12.md`?
- **Q4.** Do you approve the branch names in 3.2 (`colten/<task>`, `feature/<task>` for popcorndaddy, `main-session/<task>`
  for Main, Duet's `claude/project-thread-*`), or would you rather keep Main on `creature-mind-integration`?
- **Q5.** Should `unpack-pack` keep being mirrored, or can it retire later once every player's updater reads `main`?
- **Q6.** popcorndaddy: what should happen to PR #3 (Withered Sentinel animations and howl)? Merge it, close it as
  replaced by the 29 Nov rework, or keep it open for now?
- **Q7.** popcorndaddy: what should happen to PR #4 (Rootstock)? It would replace `CLAUDE.md` and add its own process
  docs and hooks. Adopt parts of it, keep it only on your machine, or close it? Is it the hook that needs Git Bash on
  Colten's PC?
- **Q8.** The repo is 1.8 GB because every pack zip and jar is committed. Should new pack zips go only to GitHub
  releases from now on (one release per version), with the jars still committed for the updater? This rewrites no
  history.
- **Q9.** The repo is public. Are you both happy for the docs (names, PC folder names, plans) to be public, or should
  the repo become private? Note that the player updater reads GitHub without signing in, so a private repo would stop
  it working for players until it's changed.
- **Q10.** How will ChatGPT get the snapshot: will you upload the `docs/chatgpt-sync/` files to a ChatGPT project, or
  does your ChatGPT plan read GitHub directly?
- **Q11.** May I add a `checks.yml` GitHub Action that runs the existing tests and data checks on every push and pull
  request, report-only at first?
- **Q12.** For documents (not jars), which rule applies: delete old docs outright (rules 17 and 19), or keep them marked
  SUPERSEDED? The Recycle Bin rule (rule 6) says not to hard-delete, which contradicts rules 17 and 19.
- **Q13.** One unit test fails (CarryTracker: "moving mess teaches nothing"). Should Main check whether the test or the
  code is right? Fixing it is a code change, so it's outside this task.
- **Q14.** Should Duet's spec digest and working notes (kept outside the repo) be copied into the repo, so popcorndaddy
  and ChatGPT can see the same decisions?
- **Q15.** I didn't claim a row on the sync board for this audit, because this task allowed only this one file. Should
  the follow-up work get a board row (I'd suggest #199) before it starts?

---

## Handoff

- **DATE:** 16 Dec 2026, Claude Duet, branch `claude/project-thread-zl1zd7`.
- **DONE:** this audit and plan. Files: `docs/reports/SHARED_DEVELOPMENT_INFRASTRUCTURE_AUDIT.md` (new). No other file
  changed.
- **VERIFIED:** branch containment (`git rev-list`, `git cherry`), GitHub settings, releases, PRs and Actions runs (API),
  pure-Java unit tests (326 pass, 1 fail), `tools/check_assets.py` (missing: none), strict JSON parse (33 intentional
  non-strict files), a secret pattern scan of `main` (nothing found).
- **NOT VERIFIED:** any build, bench run or in-game behaviour; branch protection on `main`; what popcorndaddy's PC setup
  and ChatGPT plans offer; which hook needs Git Bash.
- **OPEN QUESTIONS:** Q1 to Q15 above.
- **NEXT STEP:** wait for the owners' answers, then follow the order in section 6. No infrastructure change happens
  before that.

# Shared development infrastructure: audit and proposed plan

| | |
|---|---|
| Date | 16 Dec 2026 |
| Written by | Claude Duet (Claude Code session), branch `claude/project-thread-zl1zd7` |
| Repository state audited | `main` at `2553f63` ("Pack zip 1.25.0", 13 Dec 2026 22:20 Chicago), full history fetched |
| Pack version | 1.25.0 (Forge 1.20.1, 47.4.28). Our mods: Buddies & Bosses 1.32.0, Storage and Industry 1.4.0, Mystical Bees 1.3.0 |
| Sources read | `CLAUDE.md`, `docs/CLAUDE-DUET-BRIEFING.md`, `docs/SYNC-BOARD.md`, `docs/writing-standard.md`, `docs/animation-directive.md`, the headings of `docs/creative-directive.md`, `docs/industrial-fantasy-directive.md` and `docs/art/style-guide.md`, every file in `docs/handoff/`, the specs and plans in `docs/superpowers/`, `docs/creature-mind/`, `README.md` headings, `.github/workflows/pack-zip.yml`, `tools/` (build, bench, checks), `overrides/aof-update.ps1`, every remote branch and both open pull requests, the GitHub release and Actions history, and the newest turns of the owner's "Minecraft Forge modpack build" chat (last activity 14 Dec 04:23 UTC) |
| Updated | 16 Dec 2026, with Colten's answers to the six main questions and the four follow-up questions |
| Scope | Read-only audit and plan. **Nothing in the game, the mods, the docs, the branches or the GitHub settings was changed.** This report is the only file added. |

> **Applied 16 Dec 2026** (Colten: "Apply it"), on this branch only, for Main to double-check: the board, the docs
> index and systems map, status lines, the briefing and `CLAUDE.md`, the automatic checks with the pack-zip gate, and
> the ChatGPT snapshot. What changed and what is left: `docs/handoff/2026-12-16-shared-dev-setup.md`. Nothing deleted
> yet; the list of replaced designs waits for Colten (board #202). The "Scope" line below describes the audit itself.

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
   session or ChatGPT-assisted) and a "verified how" column. Old rows are removed (Git history still holds them).
2. Add a short documentation index and a status vocabulary, put a status line on each current spec, and (with the
   owner's approval of the list) delete the design documents that were replaced.
3. Write down a branch workflow that matches how branches are actually named.
4. Add a small, generated ChatGPT snapshot folder.
5. Add one GitHub Action that runs the checks we already have (unit tests, asset check) on every push.

Two pieces of unmerged work belong to popcorndaddy (open PRs #3 and #4) and need his decision. The repository is
**public**, which matters for what the docs contain and for any ChatGPT plan. One unit test fails today.

---

## Owner answers, 16 Dec 2026, and how the plan changes

Colten answered the six main questions on 16 Dec (his words, copied exactly). The plan below already follows them.

| Question | Colten's answer | What it means for the plan |
|---|---|---|
| Q1: popcorndaddy's say | "most definitely we work together on this fully" | popcorndaddy is an equal contributor over the whole pack, not only his own bosses. The board, the briefing and `CLAUDE.md` name both of you as owners. |
| Q2: who releases | "Claude should be the only one to release anything with given approval. Chat will help with ideas and correct mistakes" | Every release to `main`, and every install on a PC, is done by a Claude session and only after the owner approves it. People don't push releases by hand. ChatGPT ("Chat") suggests ideas and points out mistakes; it never releases. |
| Q6 and Q7: popcorndaddy's open PRs | "anything he has made will stay there, we work together from two separate accounts and computers. We're trying to combine everything so we are all on the same page" | PRs #3 and #4 and all of popcorndaddy's branches stay exactly as they are: nothing is merged, closed or deleted. The board lists them as his. Two accounts on two computers is the main case the branch and worktree rules are for. |
| Q9: public repo | "it's fine the way it is for now." | The repo stays public. New docs and the ChatGPT snapshot carry no personal paths, account names or private details. |
| Q11: automatic checks | "can what? If there's any way to run a check before something if pushed publicly or to either of our computers to test, it should be. I shouldn't receive a project that has issues or problems" | The checks become a **release gate**, not report-only (Phase 6). Nothing reaches `main`, the pack zip or either computer unless its checks pass. |
| Q10: ChatGPT | "I believe chat cpt will read them on its own from GitHub" | The ChatGPT snapshot lives on `main`, where ChatGPT reads the repo; there is no upload step. **[Assumption]** ChatGPT can read this public repo; nobody has checked it yet. |

**One limit, stated plainly:** automatic checks catch failing tests, broken data files, missing textures and models,
missing text and leaked secrets. They can't play the game, so a problem that only shows in game (a wrong animation, a
screen that looks off) still needs the in-game check the board tracks. The plan keeps that step.

### Follow-up answers (16 Dec, Colten's words copied exactly)

| Question | Colten's answer | What it means for the plan |
|---|---|---|
| R1: which Claude releases | "can it be both with approval?" | Yes: both Main (the Claude in Colten's modpack chat) and popcorndaddy's own Claude may release, each only with approval. |
| R2: the failing Leafy test, and roles | "the main clause is the main "hub" for everything. So your goal is to prepare the stuff, chat will give ideas and help guide issues, and main claude will double check everything before it is published to GitHub and my PC" | **Main is the hub.** Claude Duet prepares work on its own branches; ChatGPT gives ideas and helps find problems; Main double-checks everything before it goes to `main` on GitHub or to Colten's PC. So anything popcorndaddy's Claude wants to release also passes Main's check first. The CarryTracker test goes to Main to settle. |
| R3: old design documents | "old designs need to be deleted. There is no reason to hold on to things no longer being used. When the modpack is finished it will be published to the public for download. Plan for that" | Replaced designs are **deleted**, not marked and kept. Git history still holds every deleted file, so nothing is truly lost. The deletion list goes to Colten for approval first, as its own step. The plan adds a section on preparing for the public release (Phase 7). |
| R4: GitHub's required-checks setting | "N/A" | Not used. The release gate rests on the checks plus Main's double-check (Phase 6). |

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
- **Existing specs:** add a status line at the top of each current one (no other edits). Replaced ones are deleted in a
  separate, approved cleanup step (owner's answer R3); until that step, they get "SUPERSEDED by <file>" so nobody
  builds on them by mistake. Candidates found so far: `2026-12-08-arcane-industry-plan.md` and `-roster.md`,
  `2026-12-06-adventure-book-design.md` and its `book-phase1` plan. Older specs that are only partly replaced
  (`2026-12-06-leafy-quartermaster-design.md`, `2026-12-13-storage-index-design.md`) need Main to say which parts still
  hold before anything is cut.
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

Owner's answers (Q2, R1, R2): only a Claude session releases or installs, and only with approval. Two Claudes may
release: **Main** and **popcorndaddy's own Claude**. Main is the hub and double-checks everything before it is
published to `main` on GitHub or installed on Colten's PC.

| Who | Role |
|---|---|
| Claude Duet (this app) | Prepares work on its own task branches, with handoffs. Never releases. |
| ChatGPT | Gives ideas, reviews, and points out problems. Never commits or releases. |
| popcorndaddy's Claude | Prepares work on popcorndaddy's branches; may release with approval, after Main's double-check. |
| Main | The hub: merges, double-checks, bumps versions, builds, releases with approval, installs on Colten's PC. |

Before any release or install, the releasing Claude:
1. confirms the owner's approval for that release on the board (with his words and the date),
2. confirms the commit's GitHub checks passed (Phase 6) and that Main has double-checked it,
3. bumps versions, builds, releases, refreshes the ChatGPT snapshot, and writes the board line and handoff.

Installs on popcorndaddy's computer happen through the updater or the pack zip, so they only ever get a checked
release.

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
- Old duplicate rows and finished log lines are **removed** (owner's answer R3: nothing unused is kept). Git history
  keeps every earlier version of the board, so it can still be looked up with `git log -p docs/SYNC-BOARD.md`.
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

**How ChatGPT reads it (owner's answer, Q10):** ChatGPT reads the repo on GitHub itself, so the snapshot is committed
to `main` and refreshed by the releasing Claude at every release. ChatGPT should be pointed at
`docs/chatgpt-sync/MASTER_CONTEXT.md` first. This is a refresh at each release, not a live sync. ChatGPT reviews and plans; its suggestions reach the repo only through a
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

**Release gate (owner's answer, Q11).** The checks run on every push to every branch and on every pull request, so
problems show up on the task branch before anything is released. Then:
- A commit only goes to `main` (and so to the updater, the pack zip and both computers) after its checks passed.
- `pack-zip.yml` is changed to build and publish the zip only after the checks pass for that commit.
- A Claude installs on a PC only a commit whose checks passed.
- The report-only checks (unused assets, duplicate resources, writing-standard words) warn but don't block, because
  they can be wrong; the owner decides on each warning.
- Main double-checks every release before it reaches `main` or Colten's PC (owner's answer R2). GitHub's own
  required-checks setting is not used (R4: "N/A").
- **Before the gate is switched on,** Main settles the one failing unit test (CarryTracker), or it would block every
  release.

---

## Phase 7: preparing for the public release (owner's answer R3)

Colten: "When the modpack is finished it will be published to the public for download. Plan for that." Nothing here is
done now; these are checks to build in so the public release isn't a scramble. Items marked **[Check]** need the
current rules looked up when the time comes.

1. **Our three mods on CurseForge.** The chat already lists this as open: each of our mods needs its own CurseForge
   project so the public pack can reference it instead of shipping the jar. **[Check]** CurseForge's current modpack
   rules on jars in `overrides`.
2. **Permissions for bundled files.** `overrides/shaderpacks` holds Complementary with Euphoria Patches and
   `overrides/resourcepacks` holds Quark Programmer Art. **[Check]** each one's licence allows bundling, or switch to
   letting players download them.
3. **A licence and credits.** **[Verified]** The repo has no `LICENSE` file, and our mods state none. Colten and
   popcorndaddy choose a licence for our own code and art. `CREDITS-SOUNDS.md` already covers the sounds.
4. **A clean player download.** The zip already holds only `manifest.json`, `modlist.html` and `overrides`, so `dev/`
   and `tools/` never ship. A release check confirms no test or preview files slipped into `overrides`.
5. **Versioned releases.** One GitHub (and CurseForge) release per pack version, with its changelog, instead of only the
   "Pack: main" pre-release that is replaced on every push.
6. **The updater.** `Update Pack.bat` follows `main` for the two of you. Decide later whether public players use it, or
   only CurseForge updates, so testing on `main` never reaches strangers.
7. **Release checklist** on the board: checks green, Main's double-check, in-game check done, versions bumped,
   changelog written, ChatGPT snapshot refreshed, approval recorded.
8. **The public repo.** The repo stays public (owner's answer Q9). Before the public launch, the docs get one pass for
   personal details (PC folder names, account names).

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
- Board history: old rows removed; Git history keeps them.
- Replaced designs: deleted after Colten approves the list (Git history keeps them).
- Spec status: a line on each spec plus the index, instead of status scattered in the board, briefing and chat.
- Shared knowledge from outside the repo: the parts that are decisions go into the briefing or spec status lines.

### 5. New files that are actually needed

| File | Why |
|---|---|
| `docs/INDEX.md` | One-page map of the docs with statuses |
| `docs/SYSTEMS.md` | One block per system: purpose, status, code, tests, spec, open questions |
| `docs/chatgpt-sync/` (5 files) and `tools/chatgpt_snapshot.py` | ChatGPT package and its generator |
| `.github/workflows/checks.yml` | Runs the existing tests and checks |
| `docs/handoff/2026-12-13-release-1.25.0.md` (optional) | Fills the missing release handoff from the board log |

Everything else is an edit to an existing file (the board, the briefing, `CLAUDE.md`, spec status lines,
`tools/check_assets.py`).

### 6. Recommended order

1. **Colten approves the plan.** (Nothing changes before this.)
2. **Board:** rebuild the live table, remove the duplicate rows, fix rule 2, add people, roles and the evidence column.
3. **Status lines and index:** add the vocabulary, a status line on each current spec, mark replaced ones, `docs/INDEX.md`.
4. **Briefing refresh:** stale facts, rule numbering, the roles in 3.3, the delete rule (R3) in place of the Recycle Bin
   wording for documents, point open work at the board.
5. **`CLAUDE.md`:** add the 3.1 rules and the branch table in a few lines.
6. **`docs/SYSTEMS.md`.**
7. **CI checks** (`checks.yml`, extended asset and JSON checks) on every branch. Main settles the failing CarryTracker
   test (R2).
8. **Release gate:** `pack-zip.yml` waits for the checks; the release routine in 3.3 is written into the board rules.
9. **ChatGPT snapshot** script and first snapshot.
10. **Cleanup:** the list of replaced design documents goes to Colten; on his yes they are deleted.
11. **Public release checklist** (Phase 7) added to the board.

Everything is prepared on this task branch and handed to Main, who double-checks it and puts it on `main` with the next
approved release.

popcorndaddy's branches and PRs #3 and #4 stay as they are (owner's answer). Steps 2 to 6 touch documentation only;
steps 7 to 9 add a workflow, change the zip workflow and add tools; step 10 deletes only documents Colten approves. None of them change gameplay, assets, recipes or
released versions.

### 7. Owner decisions and permissions needed

**Answered by Colten on 16 Dec** (see "Owner answers" at the top): Q1 equal partners, Q2 only Claude releases with
approval, Q6 and Q7 popcorndaddy's work stays as it is, Q9 stays public, Q10 ChatGPT reads GitHub, Q11 checks gate
every release.

**Answered on 16 Dec (follow-up):** R1 both Main and popcorndaddy's Claude may release with approval; R2 Main is the hub
and double-checks everything, and settles the failing test; R3 replaced designs are deleted, and the public release is
planned for (Phase 7); R4 not used.

**Still open:** only Colten's approval to apply the plan.

**Left as they are unless you say otherwise** (my defaults, no change needed from you):
- Q3: the board is rebuilt as one row per task; old rows are removed and stay in Git history.
- Q4: branch names stay as they are today; new per-task names are optional, not required.
- Q5: `unpack-pack` keeps being mirrored.
- Q8: pack zips keep going into the repo as now.
- Q14: decisions kept outside the repo (Duet's spec digest) are written into the briefing and spec status lines, so
  popcorndaddy and ChatGPT see them.
- Q15: the follow-up work gets board row #199 before it starts.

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
- **DECISIONS:** Colten's answers of 16 Dec (both rounds), recorded word for word in "Owner answers" at the top.
- **OPEN QUESTIONS:** none, apart from Colten's approval to apply the plan.
- **NEXT STEP:** on Colten's approval, follow the order in section 6.
  No infrastructure change happens before that.

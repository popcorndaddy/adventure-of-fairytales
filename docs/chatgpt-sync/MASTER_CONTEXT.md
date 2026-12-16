# Adventures of Fairytale: master context for ChatGPT

Generated: 2026-12-16 by `tools/chatgpt_snapshot.py`, from commit `7bf5019` on `claude/project-thread-zl1zd7`. Do not edit by hand.
Pack version: 1.25.0 (Minecraft 1.20.1, forge-47.4.28). Our mods: AOF: Buddies and Bosses 1.32.0, AOF: Storage and Industry 1.4.0, Mystical Bees 1.3.0.
Sources: `docs/CLAUDE-DUET-BRIEFING.md §1-2`, `docs/SYNC-BOARD.md`, `docs/writing-standard.md`, `docs/animation-directive.md`.
Not yet seen working in game (UNVERIFIED in game): see the list in `ROADMAP_AND_ACTIVE_TASKS.md`.

---

## How to use this folder
You (ChatGPT) give ideas and point out problems. You never commit or release; a person or a Claude applies your suggestions and says so in the commit. Read this file first, then the others in this folder. Where this snapshot and the live repo disagree, the live repo (`docs/SYNC-BOARD.md`, `docs/CLAUDE-DUET-BRIEFING.md`) wins.

## Status words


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


## Who does what


| Who | Role |
|---|---|
| Colten | Owner. Approves designs, art and releases. |
| popcorndaddy | Owner and full collaborator on the whole pack (Colten, 16 Dec: "most definitely we work together on this fully"). Works from his own account and computer. |
| Main | Claude in Colten's claude.ai chat "Minecraft Forge modpack build". The hub: double-checks everything before it goes to `main` on GitHub or to Colten's PC, merges, bumps versions, builds, releases with approval, installs. |
| popcorndaddy's Claude | Prepares work on popcorndaddy's branches. May release with approval, after Main's double-check. |
| Duet | Claude Duet (Colten's app). Prepares work on its own task branches with handoffs. Never releases. |
| PC Claude Code | A Claude Code session on a PC, started for one task (build, install, in-game check). Follows the same rules. |
| ChatGPT | Gives ideas and points out problems. Reads the repo on GitHub. Never commits or releases; its suggestions reach the repo through a person or a Claude, who says so in the commit. |


## The project

- **Adventures of Fairytale**: a Forge **1.20.1 (47.4.28)** adventure modpack, about 330 CurseForge mods, for CurseForge
  publishing. Built by **Colten** (Windows) and **popcorndaddy**, as full equal collaborators on the whole pack
  (Colten, 16 Dec: "most definitely we work together on this fully"). They work from two separate accounts and
  computers. Mystical and medieval, steampunk at most
  (Create fits; nothing futuristic). Difficult but rewarding, co-op first. Goal: players should feel an insane amount of
  effort went into it.
- **Repo:** `popcorndaddy/adventure-of-fairytales` (public). Release branch `main` (mirrored to `unpack-pack`, which
  the updater falls back to). Work happens on one branch per task (board rule 2). Main still uses
  `creature-mind-integration`. All older work branches are already in `main`, except popcorndaddy's
  `feature/sentinel-animations` (open PR #3) and `feature/rootstock` (open PR #4), which stay as they are.
- **Owner's PC instance:** the CurseForge instance "Adventures of Fairytale (1)" on Colten's PC (Main knows the
  folder). `AOF TEST` is a separate test instance. Players update with `Update Pack.bat` (runs
  `overrides/aof-update.ps1`, which reads `main` from the public GitHub repo).
- **Maps:** Xaero's Minimap and World Map (FTB Chunks' map must never show instead).
- **What is installed on each PC:** see the PC line on the board. Released pack version on 16 Dec: **1.25.0**.
- **Public release:** the finished pack will be published for download (Colten, 16 Dec: "When the modpack is finished
  it will be published to the public for download. Plan for that"). Checklist: board #203 and the audit report,
  Phase 7.


## The owners' standing rules

1. **Writing: explain it like a Minecraft mod.** Medieval setting or not, every mod in this pack is a Minecraft mod and
   must be explained properly: plain, clear, modern English, never fake old English or broken, clipped prose. This
   covers **books included**, tooltips, JEI pages, quests, chat messages, README, changelogs and docs. Story text
   (letters, journals, lore books) may have voice, but must read like a real person wrote it. Full standard with
   examples: **`docs/writing-standard.md`**.
2. **Push finished changes to GitHub** without asking.
3. **Ask before any in-game test on the owner's PC**, between phases or when something needs testing. It depends on
   whether he's home and how much usage credit he has. He is usage-conscious: don't redo work or iterate blindly.
4. **Visual work: preview first** (image/GIF), wait for approval before installing.
5. **Never claim something was tested in game unless a log or screenshot shows it.** Say plainly what is untested.
6. **Ask before destructive actions.** On the owner's PC, delete to the Recycle Bin (old jar versions follow rule 19).
   In the repo, replaced designs and unused files are deleted outright (rule 17), once the owner has said yes to the
   list; Git history keeps them. Branches are never deleted without the owner's say.
7. **Never swap a mod jar while the game runs** (check `Get-Process javaw`; use the hidden waiter `logs\aof_swap.ps1`).
8. **Don't copy all-rights-reserved assets.** Keep popcorndaddy's Ancient Gatekeeper.
9. **Build our own code when the vision needs it**; don't settle for a limited workaround. Full effort, every ability.
10. **Art:** research first (vanilla, Create, the pack's own mods), then hand-place pixels; follow
    `docs/art/style-guide.md`. Redraw from scratch from references rather than reworking rejected art.
11. **Master Academy skill** for all work: pick departments, follow its rules, write handoff notes, list changed files.
12. **Creative standard:** `docs/creative-directive.md`. Work as a designer and creative director, challenge weak ideas
    with better ones, give every feature a reason a player would care.
13. **Animation:** every animation follows `docs/animation-directive.md` (owner's professional animation
    engineering directive, 12 Dec 2026; benchmark Book of Dragons). Plan beats, sample between keys, review for
    weight, timing and character, preview to the owner, never "done because it compiles".
14. **Structures are paused** (no changes until the owner says so). **The Hollow is on hold** (its design bible is
    kept; don't build it yet).
15. **Leafy is a living character, not a pet or a tool** (owner, 12 Dec 2026). He has emotions and feelings like a
    person, and everything about him should treat him that way: his face (expressions that change through a blink,
    eyes that glance, meet yours and wince; see `LeafyTravelerRenderer.Model`), his voice, body language, behaviour
    and how text talks about him. Anyone can open his backpack or upgrade it, not only his main owner. His usual
    face already reads as happy, so happiness shows in his body, not a separate face.
16. **Do as told** (owner, 13 Dec, his words): "you need to do as you're told and follow the prompts directly as they
    make sense, don't assume and guess and make executive decisions on your own. If you are unsure, ask me before you
    make a choice on your own."
17. **Delete, don't keep** (owner, 13 Dec): old or replaced systems and leftover unused code and files are deleted
    outright, not kept "just in case". Things in the Recycle Bin that belong to the pack are erased too.
18. **Simple, never overwhelming** (owner, 13 Dec): systems should be fun, interactive and worked towards, and may be a
    little involved, but they must never be confusing or overwhelming.
19. **Recycle Bin backups** (owner, 13 Dec): keep exactly one previous version of each of our jars in the Recycle Bin;
    older ones may be permanently deleted without asking.
20. **The Creature Mind is the only mind** (owner, 13 Dec): the fallback switch and the old fixed rules were deleted.
21. **Fold a job into what the player already has** (owner, 13 Dec): before adding a block or item, check whether an
    existing tool or block can do it (like the Wrench setting any face to in/out instead of a Buffer Chest).
22. **JEI shows everything**, with information pages for where ores are found and anything not self-explanatory.
23. **Who does what** (Colten, 16 Dec, his words): "the main claude is the main "hub" for everything. So your goal is
    to prepare the stuff, chat will give ideas and help guide issues, and main claude will double check everything
    before it is published to GitHub and my PC." Only a Claude releases, and only with approval: "Claude should be the
    only one to release anything with given approval. Chat will help with ideas and correct mistakes." Asked whether
    both his main Claude and popcorndaddy's Claude may release: "can it be both with approval?" So Main and
    popcorndaddy's Claude may release with approval, after Main's double-check; Claude Duet prepares and never
    releases; ChatGPT never commits. The full table is on the board.
24. **Checks before anything goes out** (Colten, 16 Dec): "If there's any way to run a check before something if pushed
    publicly or to either of our computers to test, it should be. I shouldn't receive a project that has issues or
    problems." The automatic checks (`.github/workflows/checks.yml`) must pass before a release; the pack zip is only
    built after they pass. Checks can't play the game, so in-game checks still go on the board.
25. **popcorndaddy's work stays** (Colten, 16 Dec): "anything he has made will stay there, we work together from two
    separate accounts and computers. We're trying to combine everything so we are all on the same page."


## Writing and animation standards
All player-facing and informational text is plain, clear Minecraft-mod English (`docs/writing-standard.md`). Every animation follows `docs/animation-directive.md`: planned beat by beat, sampled between keys, reviewed, previewed and approved.

# Adventures of Fairytale: read this first

Several people and AI sessions work on this pack: Colten and popcorndaddy (the owners), Main (the hub Claude in
Colten's modpack chat), popcorndaddy's Claude, Claude Duet, PC Claude Code sessions, and ChatGPT for ideas.

0. `docs/SYNC-BOARD.md`: pull, read it, and claim a task there (push the claim) before starting.
1. `docs/CLAUDE-DUET-BRIEFING.md`: the project, the owners' standing rules, our mods, roles, current decisions.
2. `docs/writing-standard.md`: all player-facing and informational text (books included) is written as plain, clear
   Minecraft-mod English, never fake old English or broken prose, even though the pack is medieval.
2b. `docs/art/style-guide.md`, section "Block detail standard": the owner's permanent rule for how every block is
   made (enough tones, bevels, readable detail, real model depth, honest previews). A flat-looking block is not done.
3. `docs/animation-directive.md`: every animation (creatures, bosses, NPCs, machines, objects) follows the owner's
   professional animation standard: planned beat by beat, sampled between keys, reviewed, previewed, approved.
4. The newest note in `docs/handoff/`.
5. `docs/INDEX.md` lists every document and its status; `docs/SYSTEMS.md` sums up each system.

## Rules for every AI session
1. Say which branch you are on, and work only on a branch made for your task (board rule 2). Never push to someone
   else's branch.
2. Claim a board row and push the claim before writing code or art. Don't edit files another row owns; write a
   request on the board.
3. Run `git status` first. Never overwrite uncommitted work that isn't yours; stop and ask.
4. Never assume another session has finished; only its board row and handoff say so.
5. Use the board's status words. Never claim TESTED or VERIFIED IN-GAME without the evidence the board asks for.
6. Ask the owners rather than deciding alone. Preview visual work and wait for approval.
7. Only Main and popcorndaddy's Claude release or install, with the owner's approval, after the checks in
   `.github/workflows/checks.yml` pass and Main has double-checked. Claude Duet prepares and never releases. ChatGPT
   never commits.
8. Before you push, run `python3 tools/ci/run_checks.py` (the same checks GitHub runs).
9. The repo is public: never commit passwords, tokens, personal paths or private details.
10. When you stop, finished or not, edit your board row and write a note in `docs/handoff/`.

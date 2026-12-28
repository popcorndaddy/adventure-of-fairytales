# Documentation index

One line per document, with what it is for and its status. Status words are defined on the sync board
(`docs/SYNC-BOARD.md`). Last updated 16 Dec 2026.

## Which document wins

1. The owners' newest explicit words (Colten's, and popcorndaddy's), with the date.
2. The standing rules in `CLAUDE-DUET-BRIEFING.md` §2 and the standards listed below.
3. A spec whose status line says APPROVED, then the newest handoff about that system.
4. Older specs and plans, only where nothing newer speaks.

An idea from a conversation is never APPROVED unless the owner's words and the date are written down.

## Start here

| Document | What it is for |
|---|---|
| `../CLAUDE.md` | Entry point for every AI session: what to read and the working rules |
| `SYNC-BOARD.md` | Live board: who is doing what, status of each task, PC line, requests |
| `CLAUDE-DUET-BRIEFING.md` | The project, the owners' standing rules, our mods, roles |
| `SYSTEMS.md` | One short block per system: purpose, status, code, tests, latest decision |
| `handoff/` | Dated notes left when a session stops (newest first by file name) |
| `chatgpt-sync/` | Generated snapshot for ChatGPT, refreshed at each release by `tools/chatgpt_snapshot.py` |
| `reports/SHARED_DEVELOPMENT_INFRASTRUCTURE_AUDIT.md` | The 16 Dec audit of how we work together, with the owners' answers |
| `story/story-bible.md`, `story/acts.md` | The new story (The Dragon Mother): approved outline and act-by-act plan. ON HOLD until the owner picks it back up |
| `release/release-audit-plan.md` | The full pre-release audit: every check that must PASS, with evidence, before the pack is published. PLANNED |

## Standards (always apply)

| Document | What it is for |
|---|---|
| `writing-standard.md` | All player-facing and informational text is plain, clear English |
| `animation-directive.md` | Professional animation standard for every animated thing |
| `creative-directive.md` | Design like an experienced game developer (owner's directive) |
| `art/style-guide.md` | How textures, items and screens are drawn |
| `book-and-icon-guide.md` | How every book's pages and hand-drawn tab icons are built, previewed, exported and checked |
| `industrial-fantasy-directive.md` | The owner's master directive for Storage and Industry (verbatim) |

## Designs (specs) and plans, by system

The status line at the top of each file is the one to trust.

**Storage and Industry**
| Document | Status |
|---|---|
| `superpowers/specs/2026-12-13-storage-industry-redesign.md` | APPROVED 13 Dec, IN PROGRESS (board #190). Read first |
| `superpowers/specs/2026-12-19-industry-chapter1-design.md` | APPROVED 19 Dec (board #190): Chapter 1, the Workbench, Hammer, Wrench, Parts Pouch and Journal |
| `superpowers/specs/2026-12-19-industry-redesign-v2.md` | Storage & Industry v2: heat as the only power, sigils, Rune Table, Rune Core, revised 15 chapters | APPROVED 19 Dec |
| `superpowers/specs/2026-12-19-popups-design.md` | Pop-ups (toasts) for all our mods: letters, Bramble, Leafy, orders, seasoning, chapters, bees | APPROVED 19 Dec |
| `superpowers/specs/2026-12-19-teams-design.md` | Teams: everything in our mods belongs to the team (FTB Teams, vanilla teams, or solo) | APPROVED 19 Dec |
| `superpowers/specs/2026-12-08-industrial-fantasy-design-bible.md` | In force where the 13 Dec redesign says nothing |
| `superpowers/specs/2026-12-07-storage-and-industry-foundation-design.md` | APPROVED, IMPLEMENTED, revised by the 13 Dec redesign |
| `superpowers/specs/2026-12-07-crate-tiers-design.md` | APPROVED, IMPLEMENTED |
| `superpowers/plans/2026-12-12-industry-phase1-foundation.md` | IN PROGRESS (Phase A, progress ledger at the end) |
| `superpowers/plans/2026-12-07-crate-tiers.md` | IMPLEMENTED |
| `superpowers/plans/2026-12-07-storage-industry-phase2-materials.md` | IMPLEMENTED |
| `superpowers/plans/2026-12-07-storage-industry-phase3-machines.md` | IMPLEMENTED |

**Leafy, storage and the Creature Mind**
| Document | Status |
|---|---|
| `superpowers/specs/2026-12-12-creature-mind-design.md` | IMPLEMENTED, TESTED (MindTest) |
| `superpowers/specs/2026-12-12-creature-mind-audit.md` | Reference only, out of date |
| `superpowers/specs/2026-12-13-storage-index-design.md` | Phase 1 IMPLEMENTED; partly replaced, Main to confirm |
| `superpowers/specs/2026-12-06-leafy-quartermaster-design.md` | Partly SUPERSEDED, Main to confirm |
| `superpowers/plans/2026-12-06-leafy-phase1-categories.md` | UNVERIFIED whether still current, Main to confirm |
| `creature-mind/AUTHORING.md` | How to add a creature to the mind (species file) |
| `creature-mind/COMPLIANCE.md` | 12 Dec check of the creature prompt against the code |
| `creature-mind/HANDOFF-2026-12-12.md` | Creature Mind handoff, 12 Dec |
| `creature-mind/TEMPLATE.json` | Species file template |

**Mystical Bees**
| Document | Status |
|---|---|
| `superpowers/specs/2026-12-17-mystical-bees-design-bible.md` | APPROVED 17 Dec, the reboot. Read first |
| `superpowers/plans/2026-12-19-mystical-bees-meadow-bee.md` | APPROVED 19 Dec, code done, art approved 20 Dec; with Main to build (board #205) |
| `superpowers/specs/2026-12-20-mystical-bees-phase3-scope.md` | Phase 3 scope, owner's answers 20 Dec |
| `superpowers/plans/2026-12-20-mystical-bees-batch1-overworld.md` | APPROVED 20 Dec, IN PROGRESS (board #206): batch 1 (Bloom, Glow, Frost, Gale, Thunder) |
| `superpowers/specs/2026-12-17-mystical-bees-research.md` | Reference |
| `superpowers/specs/2026-12-13-mystical-bees-rebuild-design.md` | APPROVED, phases 1 and 2 RELEASED (1.3.0); later phases replaced by the 17 Dec bible |
| `superpowers/plans/2026-12-13-mystical-bees-phase1-living-garden.md` | RELEASED (1.3.0) |
| `superpowers/plans/2026-12-14-mystical-bees-phase2-garden-post-and-crossing.md` | RELEASED (1.3.0) |

**Books**
| Document | Status |
|---|---|
| `superpowers/specs/2026-12-12-aof-book-style.md` | IMPLEMENTED, RELEASED (1.24.0) |
| `superpowers/specs/2026-12-06-adventure-book-design.md` | Still in force for the Adventure Book screen; phase 4 (page animations, sounds, wax seals) not built |

## Other files at the repository root

| File | What it is for |
|---|---|
| `../README.md` | The pack's description and changelog |
| `../PERFORMANCE.md` | Performance notes |
| `../CREDITS-SOUNDS.md` | Credits for the CC0 sounds |
| `../tools/bench/README.md` | How to run the bench scenarios |
| `../tools/bench/gametest/run.sh` | Storage and Industry's automatic in-game tests (setup in its header) |

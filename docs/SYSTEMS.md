# Systems map

One short block per significant system. It links to the specs instead of repeating them; the status words are the
board's. Last updated 16 Dec 2026 from the repo at pack 1.25.0. "Not seen in game" means nobody has recorded an
in-game check for it on the board.

## Leafy Traveler and the Creature Mind
- **Purpose:** Leafy is a living companion who sorts your haul into the right chests; the Creature Mind is how our
  creatures think (emotions, memory, learning), set per creature by a species file.
- **Status:** RELEASED (Buddies 1.32.0). TESTED: MindTest 149, CarryTest 4. Not seen in game.
- **Code:** `buddies-mod/src/com/aof/buddies/leafy/`, `.../mind/`. Species files: `buddies-mod/res/data/aof_buddies/aof_species/`.
- **Specs:** `superpowers/specs/2026-12-12-creature-mind-design.md`; how to add a creature: `creature-mind/AUTHORING.md`.
- **Latest decisions:** the mind is the only mind (13 Dec); Leafy is a living character (briefing rule 15).

## Storage (marked chests and the Storage Ledger)
- **Purpose:** sneak-use the Traveler's Staff to mark chests; the one-page ledger shows your chests and what Leafy learned.
- **Status:** RELEASED (Buddies 1.31.0 and later). TESTED: StorageTest 48. Not seen in game (board #188).
- **Code:** `buddies-mod/src/com/aof/buddies/mind/storage/`, `.../leafy/ledger/`, `.../leafy/client/LedgerScreen.java`.
- **Specs:** `superpowers/specs/2026-12-13-storage-index-design.md` §9; briefing §4.
- **Latest decision:** storage was simplified on 13 Dec (no rooms, networks or overflow).

## Storage and Industry (`aof_industry`)
- **Purpose:** fire-powered industry and automation: Mechanical Press, Hearth Smelter, Crusher, Sifter, Alloy Crucible,
  pipes, belts, filters, the Transfer Arm, the Assembler and the Sorting Station, paced into chapters. Storage is vanilla and
  other mods' (chests, barrels, Sophisticated Storage); the Sorting Crate is gone (21 Dec, owner). The Sorting Station
  (2 x 2 multiblock) takes a backpack's contents and sends each item through touching pipes and belts to where it lives
  (filter, where it is, remembered home, family, overflow), lifting it through its glass column; item families are data
  files (`data/*/sorting_families/`). Leafy's own crate in Buddies is untouched.
- **Status:** IN PROGRESS (board #190). Industry 1.13.0 on `main-session/industry-ch1`, not installed. In-game bench 107/107.
- **Code:** `industry-mod/src/com/aof/industry/` (`assembler/`, `sorting/`, `machine/`, `press/`, `ore/`, `pipe/`, `conveyor/`, `anim/`).
- **Specs:** `superpowers/specs/2026-12-19-industry-redesign-v2.md` (read first).

## Mystical Bees (`mysticalbees`)
- **Purpose:** Mystical Agriculture and Productive Bees add-on: bees make crops Thriving, the Garden Post and its
  charms, hybrid crossing, ending in Stormforged gear.
- **Status:** phases 1 and 2 RELEASED (1.3.0). TESTED: GardenRulesTest 14, CrossRulesTest 21, CharmSwayTest 7; bench
  selftest and old-save check. Garden growth scenario not run. Not seen in game.
- **Code:** `mysticalbees-mod/src/com/aof/mysticalbees/` (`garden/`, `storm/`). In-game check: `/mysticalbees selftest`.
- **Specs:** `superpowers/specs/2026-12-13-mystical-bees-rebuild-design.md`.
- **Open:** the charm recipes and the pollen, resin, wax and cloth textures await the owner (board #193a).

## Books (Book of Creatures, Adventure Book, Mystical Bees book)
- **Purpose:** every book uses one book style: hand-drawn tabs, the "Aa" font toggle, 3D multiblock holograms.
- **Status:** Adventure Book REDONE 27 Dec (questbook order, guide buttons, old story removed), BUILT, not seen in
  game. Earlier: RELEASED in pack 1.24.0 and 1.25.0.
- **Code:** `books-lib/src/com/aof/books/`, `buddies-mod/src/com/aof/buddies/books/` and `.../book/` (Book of Creatures).
- **Specs:** `superpowers/specs/2026-12-12-aof-book-style.md`. Text follows `writing-standard.md`.

## Bosses and creatures
- **Purpose:** Ancient Gatekeeper (popcorndaddy's), Gate Knight, Withered Sentinel (popcorndaddy's animations in open
  PR #3), knights and bounties, Cave Dweller, butterflies.
- **Status:** RELEASED in Buddies. Bench scenarios cover boss threat and Cave Dweller spawning.
- **Code:** `buddies-mod/src/com/aof/buddies/` (`gatekeeper/`, `gateknight/`, `knights/`, `cavedweller/`, `butterfly/`).
- **Rules:** every animation follows `animation-directive.md`. popcorndaddy's work stays as it is.

## Classes and couriers
- **Purpose:** "Choose Your Path" classes (Tome of Rebirth); Bramble the Bunny Courier delivers letters and errands
  (Courier Horn).
- **Status:** RELEASED in Buddies.
- **Code:** `buddies-mod/src/com/aof/buddies/classes/`, `.../courier/`.

## Pack, updater and release
- **Purpose:** the CurseForge pack (`manifest.json`, `overrides/`), the player updater (`Update Pack.bat` runs
  `overrides/aof-update.ps1`, reading `main`, falling back to `unpack-pack`), and the pack zip.
- **Status:** pack 1.25.0 released. `.github/workflows/pack-zip.yml` publishes "Pack: <branch>" after
  `.github/workflows/checks.yml` passes.
- **Who releases:** Main and popcorndaddy's Claude, with approval, after the checks and Main's double-check (briefing rule 23).
- **Open:** public release checklist (board #203).

## Shared development setup
- **Purpose:** how two owners and several AI sessions share the work: the board, the docs index, the checks, the
  ChatGPT snapshot.
- **Status:** IMPLEMENTED on a Duet branch, waiting for Main's double-check (board #200).
- **Files:** `docs/SYNC-BOARD.md`, `docs/INDEX.md`, this file, `tools/ci/`, `tools/chatgpt_snapshot.py`,
  `docs/chatgpt-sync/`. Report: `reports/SHARED_DEVELOPMENT_INFRASTRUCTURE_AUDIT.md`.

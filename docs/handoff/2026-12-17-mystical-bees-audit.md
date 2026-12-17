# Handoff: Mystical Bees creative reboot, audit and Design Bible (17 Dec 2026)

**Who:** Duet Claude (thread for the owner's "Mystical Bees complete creative reboot" directive, 17 Dec).
**Scope:** Part XIII only: Audit A (the mod), Audit B (the pack), Audit C (outside research), then the Design Bible.
**State:** written and sent to the owner for review. **Nothing in the mod, the pack or any config was changed.**

## What's here

- `docs/superpowers/specs/2026-12-17-mystical-bees-design-bible.md`: snapshot of the bible. The live copy (where the
  owner reads and comments) is the Claude Doc https://claude.ai/artifact/Xn5mSHKxyRQJNNKfmoabNt. If they differ, the
  Doc wins; refresh this file from it.
- `docs/superpowers/specs/2026-12-17-mystical-bees-research.md`: the full research write-up (17 references, top 15
  lessons, facts to check in game).
- `docs/SYNC-BOARD.md`: task #194 claimed by Duet, and a log line.

## Key findings

- The directive says "Progressive Bees"; the pack has **Productive Bees** (+ Productive Bees Upgrades). No Progressive
  Bees mod exists in the pack. The bible reads it as Productive Bees and asks the owner to confirm (decision 1).
- Today's 27 bees are Productive Bees data recolours (23 use an MA crop as their flower); no models, animations or
  sounds of our own. They can't meet the directive without our own bee system (decision 2).
- Mystical Agriculture is a hard dependency today; the directive wants the mod to stand alone (decision 3).
- Stormforged today: 44 armour, 24 toughness, Protection V + Blast Protection V built in, +16 health, 15% magic
  resistance per piece, 34 sword damage. Conflicts with the new "equal baseline across sets" rule (decision 5).
- Performance risks in current code: `CropVisitGoal` injected into every Bee by reflection, ~1,000-block scans per
  visit attempt (radius 6), variety cube scans, shimmer on the same ~660 plots.
- Several items in the bible change the 13 Dec approved design (sets, machines, genetics). These are flagged as
  decisions, not silently changed.

## What the next session needs

1. The owner's answers to the 12 decisions (in the Doc, section "Decisions only you can make").
2. Exact versions of Productive Bees, MA and add-ons, Bumblezone, Iron's, Serene Seasons, Apothic Attributes: a file
   listing of the PC's mods folder. CurseForge lookups are blocked from the cloud.
3. After approval: start phase 2 (vertical slice: Apiary, colony simulation, Meadow Bee complete). Ask the owner before
   any test that needs his PC. Structures stay paused until he lifts it; The Hollow stays on hold.

## Not done / not verified

- No in-game checks were possible (no toolchain or bench server in this cloud container).
- Apothic Attributes' armour formula, Bumblezone portal tags, a Productive Bees Java API, and MA's 1.20.1 seed list are
  unverified and listed under "Facts still to check in game" in the bible.

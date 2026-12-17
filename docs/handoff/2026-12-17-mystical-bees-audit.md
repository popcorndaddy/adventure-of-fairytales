# Handoff: Mystical Bees creative reboot, audit and Design Bible (17 Dec 2026)

**Who:** Duet Claude (thread for the owner's "Mystical Bees complete creative reboot" directive, 17 Dec).
**Scope:** Part XIII only: Audit A (the mod), Audit B (the pack), Audit C (outside research), then the Design Bible.
**State:** reviewed by the owner on 17 Dec; all 12 decisions answered and the bible updated to match. **Nothing in the mod, the pack or any config was changed.**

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

## The owner's decisions (17 Dec)

- Productive Bees is the bee mod; our bees are our own species **built on Productive Bees** ("a faithful addition to productive bees ... the perfect add on"): real PB bees in our code, using its hives, cages, centrifuge, genes, breeding and upgrades. PB and GeckoLib are required; MA and the rest optional.
- One shared bee model in each species' colours; high-tier species get unique effects.
- Sets at launch: Storm, Ember, Frost, Verdant. Same baseline stats with built-in enchantments (approved 17 Dec: Protection V on every piece; helmet Respiration III and Aqua Affinity; leggings Swift Sneak III; boots Feather Falling IV and Depth Strider III). All unbreakable.
- Magic (approved 17 Dec, owner: "increase your mana by like 100-125 per piece", "+25% lightning spell damage or something similar when you have a full set", "Our stuff should blend with other mods well. Use ideas."): +125 `irons_spellbooks:max_mana` per piece; full set +25% school spell power (Storm `lightning_spell_power`, Ember `fire_spell_power`, Frost `ice_spell_power`, Verdant `nature_spell_power`). Three proposed extras wait for his yes: +5% school power per piece, +15% school resistance with the full set (`*_magic_resist`), +50 `ars_nouveau:ars_nouveau.perk.max_mana` per piece. All these attributes already appear in the pack's `config/attributefix.json`.
- Breeding: both PB breeding/genes and our habitat rules.
- The 27 current bees: convert where they fit the new design, retire otherwise; no shortcuts.
- Machines: Nectar Still kept, Grafting Press out; Honey Press dropped (17 Dec; PB centrifuge opens combs).
- Bumblezone: our wild nests (any dimension) open the portal like vanilla hives; player-built blocks don't.
- Structures designed here first, built when the pause lifts. Animation: GeckoLib, full frame-by-frame pipeline.

## What the next session needs

1. The owner's answer on the three proposed magic extras (section 13).
2. Read the installed Productive Bees jar on the owner's PC to confirm our bees can be their own entity types on PB's bee class with our own renderer (fallback: PB data bees plus our code).
3. Exact versions of Productive Bees, MA and add-ons, Bumblezone, Iron's, Serene Seasons, Apothic Attributes: a file
   listing of the PC's mods folder. CurseForge lookups are blocked from the cloud.
4. After approval: start phase 2 (vertical slice: Meadow Bee complete as a PB bee with model, animations, sounds, wild nest and Thriving). Ask the owner before
   any test that needs his PC. Structures stay paused until he lifts it; The Hollow stays on hold.

## Not done / not verified

- No in-game checks were possible (no toolchain or bench server in this cloud container).
- Apothic Attributes' armour formula, Bumblezone portal tags, a Productive Bees Java API, and MA's 1.20.1 seed list are
  unverified and listed under "Facts still to check in game" in the bible.

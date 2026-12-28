# Mystical Bees phase 7c: Frostforged set (26 Dec 2026)

Board row 218. Branch `claude/project-thread-2p92gc`. Scope: `docs/superpowers/specs/2026-12-23-mystical-bees-phase7-scope.md`, section 7c.
Owner approved the plan ("Yes build it", with the Frost Chakram as the main weapon), then the second art draft ("Yes").

## What it is
- **Chill** on hostile mobs (persistent data `mysticalbees_chill`, `_chill_at`, `_frozen_until`): 3 stacks freeze a mob for 1.5 s
  (Slowness VII, navigation stopped, its attacks cancelled, creeper fuse held, vanilla shiver via ticksFrozen). Stacks fade after
  4 s; no Chill builds for 2 s after a thaw. Bosses (`forge:bosses`) are only slowed (Slowness II).
- **Frost** meter (0-100) on the shared bar, synced in MeterSync (now 4 values; network VERSION 8). +5 Chill hit, +10 freeze,
  +8 Ward block, +6 hit taken; melts 1/s out of a fight, 3/s beside fire (uses EmberAbilities.surroundings, now public).
- **Frost Shell** (full set): every 20 s a hit over 8 damage is halved and its attacker freezes; boots walk on powder snow; no freeze damage.
- **Frost Chakram** (11 dmg, 1.6 speed): melee adds 1 Chill. Right-click throws ThrownChakram (12 blocks out, hang, back; flight
  in ChakramMotion, previewed and approved); cuts each mob once for 10 dmg + 1 Chill. Sneak + right-click (40 Frost): ricochet
  between up to 4 mobs, 2 Chill each. Returns to the slot it left.
- **Glacier Staff** (Iron's ice staff): 30 Frost raises IceWall (entity, 3x2x0.8, solid, stops projectiles, never saved, never blocks).
- **Rimeshot Longbow** (owner swapped it in for the crossbow): EssenceBowItem, draw 0.75, +8 damage, Power V, Punch I; arrows are
  marked on join and add 2 Chill.
- **Glacier Ward**: block +8 Frost and 1 Chill; at full Frost a block freezes all hostiles within 3 and empties the bar.
- **Tinkers' Frostbite** (data modifier with no modules): FrostAbilities reads `tic_modifiers` from the tool's NBT for
  `mysticalbees:frostbite`. **Main: please confirm that NBT key against the Tinkers jar.**

## Art (all approved 26 Dec)
- `tools/quality/batch7c/frost_art.py install`: armour (Stormforged recoloured to frosted silver; seams turned to ice inlay,
  glow layers thinned to glints), icy ingot, slim chakram, Glacier Ward, Rimeshot Longbow (vanilla bow recoloured).
- `tools/quality/batch7c/frost_accents.py`: Frostforged's own raised pieces, written to `client/FrostAccents.java` (SetGlowLayer uses it).
- `tools/quality/batch7c/staffs.py install`: unique staff tops (owner: "they should all be unique but close"). **The Brazier Staff
  (7b) was redone** as an open fire bowl with a floating coal; the Glacier Staff is a crystal cluster with a floating shard. Each has its
  own texture; `emberforged_weapons.png` is deleted (nothing used it any more).
- Previews: tools/anim/chakram (sampler + preview), page https://claude.ai/artifact/MK55nD3Q9rk5d6gbcduwTy (owner only).

## Checks
- `run_frost.sh` 37/37, `run_sets.sh` 14/14; `run_checks.py` 0 problems. **Not compiled here** (no Forge in the cloud).
- Self-test step "Phase 7c: Frostforged gear" covers Chill, freezing, throws, ricochet, wall, longbow arrows, Ward, Frostbite, Shell.

## For Main / the owner's in-game check
1. Compile; fix anything the cloud couldn't see (EssenceBowItem constructor as WailingBow uses it; IceWall spawn packet).
2. Run the self-test. 3. In game: chakram throw and catch, ricochet, wall collision and look (translucent ice), frozen mobs, the
Frost bar, armour accents on a player, both staffs in hand and GUI, longbow draw states.

## Next
7d Verdant set (owner: main weapon dual daggers, two-handed, off hand must stay empty with a message, very fast, shortest reach).

# Mystical Bees phase 7d: Verdantforged set (26 Dec 2026)

Board row 219. Branch `claude/project-thread-2p92gc`. Scope: `docs/superpowers/specs/2026-12-23-mystical-bees-phase7-scope.md`, section 7d.
Owner approved the plan ("The rooted should last 2 seconds at least the test looks great"), then the art over four drafts on
26 Dec (the rest of the set first, then the dagger and sickle, redrawn at 32x32 from his references: "Install").

## What it is
- **Rooted** on hostile mobs (persistent data `mysticalbees_rooted_until`; mobs held in a weak set): held in place for 2 s
  (Slowness VII, navigation stopped, no sideways movement; it can still swing at what's beside it), then 3 s before it can be
  rooted again. Bosses (`forge:bosses`) are only slowed (Slowness II).
- **Bloom** meter (0-100) on the shared bar, synced in MeterSync (now 5 values; network VERSION 9). +3 a hit (+2 more under open
  sky or near flowers), +8 a kill, +5 a Ward block; fades 1/s out of a fight, rises 1/s standing among flowers.
- **Verdant Grace** (full set): every 4 s Regeneration I for the wearer and players within 6, and a chance of an extra growth tick
  for crops within 4.
- **Thornfang Daggers** (7 dmg, 2.6 speed, 1 block less reach): one item, two daggers; **the off hand must stay empty** (owner):
  anything put there goes back to the inventory with a message. Swings alternate hands (client: `DaggerRenderer.onAttack` swings
  the off hand every other attack; the off-hand dagger is drawn in first person and on the player model). Every fourth hit roots.
  Right-click (30 Bloom): **Vine Lunge**, a 6-tick dash that cuts (6 dmg) and roots every hostile it passes.
- **Rootwood Staff**: 40 Bloom plants a **Bloom Grove** (entity, radius 4, 8 s, never saved): each second players inside get
  Regeneration II and hostiles inside are rooted.
- **Verdant Sickle** (12 dmg, 1.4 speed): 1 in 3 hits roots; right-click a crop harvests a 3x3 and replants, keeping one seed.
- **Bramble Ward**: a block gives Bloom and roots the attacker; a block at full Bloom heals 4 hearts and empties the bar.
- **Tinkers' Entangling** (data modifier, 15% a level to root, max 2): read from `tic_modifiers` in the tool's NBT, as Frostbite.
  **Main: please confirm that NBT key against the Tinkers jar.**

## Art (approved 26 Dec)
- `tools/quality/batch7d/verdant_art.py install`: armour (Soulforged icons and layers recoloured to leaf green and gold; the
  helmet icon's horns turned to bark with green points and a vine band), leaf-green metal ingot with a gold vein inlay, Bramble
  Ward (Bulwark with a leaf), and the dagger and sickle.
- `tools/quality/batch7d/verdant_blades.py`: **the Thornfang Dagger and Verdant Sickle are 32x32** (owner: a larger texture is
  fine when it gets the item right). Original designs in the style of his references (not traced: the pack is public): a curved
  green blade with thorns on its spine, a guard of two gold leaves round a gem; a sickle blade that is a true arc.
- `tools/quality/batch7d/verdant_accents.py`: the worn armour's raised pieces, written to `client/VerdantAccents.java`
  (vine-wound bark horns with green points, brow blossom, brooch, leaf pauldrons, vine wraps, moss pads and cuffs). The vine
  bands use `new CubeDeformation(0.25f)` per box.
- `tools/quality/batch7c/staffs.py install`: Rootwood Staff (four evenly spaced branches curling over a floating cup blossom, a
  vine spiralling down the handle). StaffRenderer uses cy 26.3 for it.
- Previews: page https://claude.ai/artifact/UGxgVk7qL1mpWEe9mJsEB9 (owner only). The dagger swing is vanilla's own swing, so no
  separate animation was authored; check the alternating swing and the off-hand dagger in game.

## Checks
- `run_verdant.sh` 16/16, `run_sets.sh` (schools now include VERDANT "nature"), every other bench test passes; `run_checks.py`
  0 problems. **Not compiled here** (no Forge in the cloud).
- Self-test step "Phase 7d: Verdantforged gear" covers rooting, Bloom, Grace, the lunge, the grove, the sickle harvest and the Ward.

## For Main / the owner's in-game check
1. Compile; look hardest at `client/DaggerRenderer` (RenderHandEvent for the empty off hand, InputEvent swing swap, the player
   model layer added in ClientSetup) and `BloomGrove` (spawn packet, Noop renderer).
2. Run the self-test. 3. In game: daggers in both hands (first and third person), alternating swings, the off-hand message,
   Vine Lunge, rooted mobs, the grove's petals, the sickle harvest, the Bloom bar, the horns and vine bands on a worn helmet,
   the Rootwood Staff in hand and GUI, the 32x32 dagger and sickle in hand.

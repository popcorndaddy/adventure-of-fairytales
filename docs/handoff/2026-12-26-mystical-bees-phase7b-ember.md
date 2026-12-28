# Mystical Bees phase 7b: the Emberforged set (handoff to Main)

Branch `claude/project-thread-2p92gc` (cut from `main` at `5f20ae57`; the old Mystical Bees branch `874y6f` is already in
`main`). Board row #217. Scope: `docs/superpowers/specs/2026-12-23-mystical-bees-phase7-scope.md`, section 7b, approved by
Colten 24 Dec ("Build it"); the axe changed to a greataxe on his ask, 26 Dec. All art approved by Colten 26 Dec.
Nothing here is compiled or tested in game yet (no Forge jars in the cloud). The Java rule tests and `run_checks.py` pass.

## What it adds
- **Heat** (`ember/EmberRules`, test `run_ember.sh` 21/21): 0 to 100 on the same upright bar as Charge and Souls, orange.
  +6 hitting a burning mob (melee or arrow), +4 setting one alight, +5 blocking with the Hearth Shield, +1 a second within
  2 blocks of fire, lava, magma or a lit campfire (+3 standing in fire or lava). Cools 1 a second after 5 seconds out of a
  fight. Kept in `Meters` ("heat"), synced by `MeterSync` (now three numbers; channel version 7).
- **Flashpoint:** full Heat and a melee hit: +6 damage to the target, 6 to every hostile within 3 blocks, all set alight for 5
  seconds; the bar empties. The ring's own ignitions give no Heat.
- **Emberforged armour** (`ember/EmberArmor`, `SetId.EMBER`, fire school): shared baseline. Full set, Smoulder: Fire
  Resistance kept up (ambient, refreshed each second), melee attackers set alight 4 seconds, hot floor damage cancelled.
- **Ember Greataxe** (`ember/EmberAxe`, id `ember_axe`, on Mystical Agriculture's `EssenceAxeItem`): 19 damage, 0.95 speed,
  Sharpness V and Looting III built in, every hit sets alight 4 seconds. Hold right-click (needs 30 Heat) to wind up; let go
  after 10 ticks to spin: the hit lands 6 ticks after release (`EmberAbilities.spin`): 10 damage, knockback, 5 seconds of
  fire to every hostile within 3.5 blocks, 30 Heat (each ignition gives 4 back), 30 tick cooldown.
  - Animation: `ember/AxeMotion` (pure beat sheet; test `run_axe_motion.sh` 24/24 checks continuity and the hand-over from
    the wind-up). Drawn by `client/compat/AxeAnimLayer` through **playerAnimator** (KosmX `player-animation-lib-forge`,
    already in the pack for Iron's Spells): **needs it on the compile classpath**; only loaded when the mod is present.
    `client/AxeRenderer` (BEWLR) draws the 3D model and, in third person, turns the axe -90 degrees about its X axis in the
    grip (times the pose weight) so it runs out along the arms. `net/EmberSpin` (id 5) starts the spin for everyone in sight.
- **Brazier Staff** (`ember/BrazierStaff`): Iron's fire staff attributes; right-click throws `BrazierEmber` (slow, hostiles
  only, 5 damage, 4 s fire) that bursts into a `FirePatch` (3 s, 2 damage and fire every half second to hostiles within 2
  blocks). No fire blocks. 30 tick cooldown, no Heat cost.
- **Hearth Shield** (`SetShield(EMBER)`): blocks give 5 Heat and set the attacker alight 4 seconds.
- **Firebomb** (`ember/FirebombItem`, `ThrownFirebomb`): 4 from 1 Ember Honey + 4 Gunpowder; splash 2.5 blocks, 4 damage,
  5 s fire, Slowness II 4 s, hostiles only; dispensers throw it.
- **Emberforged Ingot** on the Infusion Altar (`tools/mb_sets.py`): Netherite Ingot centre; insanium ingot, Ember Essence,
  Cinderbloom Essence, Ember Honey, twice. Gear recipes in normal shapes; blaze rod handles; Wardweave in the shield.
- **Tinkers' Searing** (data only): +2 damage a level to burning targets, up to 3 (3 Ember Essence, 2 Blaze Powder).
  Note: Tinkers' seared materials already have the Scorching trait, which does the same; Colten was told.
- Field Guide: new Emberforged category (8 entries); Other Mods page lists Searing; the Charge and Souls pages now say the
  meter stands beside the set weapon in the hotbar (it moved there in #215).
- Self-test: step "Phase 7b: Emberforged gear" (burning hits, Flashpoint, the spin and its cancel, the shield, Firebombs,
  the fire patch, cooling, Smoulder, +4 hearts).

## Art (approved, written)
`tools/quality/batch7b/ember_art.py install` (Stormforged armour, layers and accents recoloured; the Stormcaller model
recoloured for the Brazier Staff; the Bulwark with a flame for the shield; vanilla's splash potion for the Firebomb) and
`tools/quality/batch7b/greataxe.py install` (3D model `ember_axe_model`, texture `ember_greataxe`, item `ember_axe` as
`builtin/entity` with the hammer's display). Worn armour uses the Stormforged accent shapes (`SetGlowLayer`). Animation
previews: `tools/anim/axe/axe_preview.py`.

## Rulings to know
- The netherite goes in as the altar's middle Netherite Ingot, as for the other sets (the plan said Netherite Scrap).
- Embers, fire patches and Firebombs never place fire blocks and never hurt players, pets or villagers.
- An ember that flies out of range fizzles; it only leaves a fire patch where it lands.
- Surroundings only warm Heat for someone with Emberforged gear.

## Please check in game
1. The spin: wind-up pose, the turn, the axe running out along the arms (if it points the wrong way, flip the sign in
   `AxeRenderer`), other players see it, first person keeps vanilla arms. Without playerAnimator the spin still works,
   with no body animation.
2. The Heat bar's colour and fill, Flashpoint ring, Smoulder Fire Resistance.
3. Brazier Staff in hand (coal spins, small flame), its ember and fire patch; Firebomb throw and dispenser.
4. Hearth Shield blocking pose and flame; worn armour and accents.
5. Searing loads (check the log for Tinkers module errors).

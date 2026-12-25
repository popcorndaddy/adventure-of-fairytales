# Handoff: Mystical Bees phase 5, Equipment (23 Dec 2026)

Board #213. Branch `claude/project-thread-874y6f`, commits 6a672b04 to the head. Scope with every owner answer:
`docs/superpowers/specs/2026-12-22-mystical-bees-phase5-equipment-scope.md`; plan
`docs/superpowers/plans/2026-12-23-mystical-bees-phase5-equipment.md`. Not compiled or run here (no Minecraft toolchain
in the cloud): `syncheck` clean on every file, `run_checks.py` 0 problems, rule tests pass (`run_sets` 14, `run_meters`
9, `run_storm` 14, `run_soul` 13, `run_altar` 9). Review was a self-review against the plan (no fresh reviewer was run).
Build it together with #206, #210, #211 and #212 from the branch head.

## What it adds

- **Shared set baseline** (`sets/`): armour 7/12/10/7, toughness 5 a piece, 10% knockback resistance, +1 heart and 10%
  magic resistance a piece, unbreakable, built-in enchantments per slot. Iron's: +125 mana, +5% school power a piece;
  full set +25% school power, +15% school resistance. Ars: +50 mana a piece. Stormforged's school is lightning,
  Soulforged's is blood.
- **Charge and Souls** (`sets/MeterRules`, `sets/Meters`, `net/MeterSync`, `client/MeterHud`): kept through logout and
  leaving the End, cleared on death; a 2 px bar in the gap above the hotbar.
- **Ingots and recipes** (`tools/mb_sets.py`): Stormforged and Soulforged Ingots on Mystical Agriculture's Infusion
  Altar; armour and weapons in normal shapes. Both shields use Wardweave (owner: "Use them both").
- **Stormforged** (`storm/`): Thunderstrike Hammer (full swings chain to 3, crouch-strike at full Charge slams),
  Tempest Spear (own thrown entity, always returns, drops if the thrower is gone, lightning at full Charge), Stormcaller
  Staff (50 Charge chain burst, Iron's lightning staff), Bulwark (Charge on block, thunderclap at full). Full set:
  Storm Dash (double-tap jump, `net/StormDash`), no harm from lightning, Thunder Bees within 16 strike the attacker.
- **Soulforged** (`soul/`): armour, Soul Scythe (own sweep, heals up to 3 a swing, 2 Souls a kill), Gravecaller Staff
  (5 Souls a ghost bee, up to 3; Iron's blood staff), Wailing Bow (soul wisp seeks the nearest hostile in 12), Bone
  Ward (a Soul a block). Filling the Souls lets out 3 ghost bees for 15 s. Full set: Last Breath (4 hearts, every 5 min,
  after totems).
- **Hive Altar** (`altar/`, owner: "8 at once, every recipe"): the Core (Crown Sigil in the middle, seven other hybrid
  essences and a Nether Star) turns a complete Infusion Altar into a Hive Altar, items kept. Altar and pedestals hold a
  whole stack; one activation (redstone or Mystical Agriculture's wand) runs up to 8 of any infusion recipe. Bees circle
  while it works. A steady redstone signal keeps it running batch after batch; it waits when the output slot is full
  (self-review fix, `HiveAltarRulesTest` 13/13). Breaking it gives back the Core and the Infusion Altar (a pedestal gives back its Infusion Pedestal).
  Models use Mystical Agriculture's own altar and pedestal models as parents with our textures.
- **Removed:** sword, battleaxe, longbow, spade, plate, every plating, the Storm Core and the smithing recipes. Old
  Stormforged armour and the Bulwark keep their ids.
- **Art** (all owner approved): `tools/quality/batch5_soulforged/install.py` and `tools/quality/hive_altar/altar.py
  --install` write everything into `res/`. 3D hammer, spear and staffs; the staffs use a BEWLR (`client/StaffRenderer`)
  that turns the skull or orb in hand. `client/SetGlowLayer` replaces `StormGlowLayer` for both sets.
- **Field Guide** (Stormforged rewritten, new Soulforged category, Hive Altar entry), **quests** (every existing id kept,
  48 in the chapter), **Adventure Book** gear entry edited by hand, **self-test** steps for both sets and the altar.

## Rulings to report to the owner

- Soulforged's Iron's school is blood. The Core's eighth ring slot is a Nether Star.
- Weapon damage is provisional until the PC comparison: hammer 20 (0.9 speed), scythe 16 (1.1), spear 14 (16 thrown),
  staffs 7. Config: `stormforged.chainDamage` 10, `chainRadius` 4, `slamDamage` 16.
- Stormcharged Arrows now chain to 2 more mobs from any bow (the Longbow they needed is gone; owner told).
- Built in: hammer and scythe Sharpness V and Looting III, Wailing Bow Power V and Punch II.
- The staffs' flames and sparks are client particles in third person, not billboards.
- Display transforms for the upright 3D models copy Iron's Spellbooks' staffs.
- `tools/fairy_book.py` no longer matches the live Adventure Book (it stops on `food/tide`), so only
  `gear/stormforged.json` was edited by hand.

## Check in game (ask the owner first)

- Every held 3D model's position in first and third person, the GUI and on the ground; the spear's throwing pose (no
  override) and the thrown spear's rotation; the staffs' turning heads.
- Charge and Souls bars; slam, spear lightning, staff, thunderclap, Storm Dash, the Thunder Bee guard.
- Soul wisps, ghost bee bursts, Last Breath after a totem.
- Hive Altar: Core swap keeps items, an 8-at-once craft, results stacking, breaking returns the right items.
- Run `/mysticalbees selftest`: new steps "Stormforged gear", "Soulforged gear", "Hive Altar".

# Handoff: crate, smelter and press tiers; channels; the Stamp (pack 1.22.0)

DATE: 2026-12-07
DONE (Storage and Industry 1.1.0, Buddies & Bosses 1.27.0), branch `crate-tiers` merged into `main`:
- Crate tiers Wooden/Iron-bound/Emberbrass/Moonsilver (54/81/108/135 slots, 1-4 upgrade slots), scrolling crate screen with upgrade panel -> `industry-mod/src/com/aof/industry/crate/{CrateTier,CrateMenu,SortingCrateBlock,SortingCrateBlockEntity}.java`, `client/CrateScreen.java`
- Mekanism-style tier crafting (keeps Upgrades/Channel, never Items) -> `crate/CrateUpgradeRecipe.java`, recipes in `tools/industry_data/gen.py`
- Iron-bound depot spill, Emberbrass gatherer, Speed/Reach -> `crate/Depot.java`, `SortingCrateBlockEntity.java`, `machine/Upgrade.java`
- Moonsilver channels + Tuning Fork (dye recipe, gems renderer, Jade line) -> `crate/{ChannelStore,TuningForkItem,ForkDyeRecipe}.java`, `client/CrateGemRenderer.java`, `compat/JadePlugin.java`
- Smelter tiers 1/3/5/7 lanes (Parallel removed, 1.21.0 NBT remapped), press tiers 1/3/5/7 per stroke -> `machine/{HearthSmelterBlockEntity,MechanicalPressBlockEntity,SmelterMenu,MachineBlock}.java`, `client/SmelterScreen.java`
- Leafy: 32 across / 10 vertical, remembers a crate shown with the staff -> `buddies-mod/.../leafy/{OrganizeChestsGoal,TravelerStaffItem,LeafyTravelerEntity,LeafyCommand}.java`
- Stamp + ink (16 colours, glow), marks synced per chunk and drawn on the clicked face -> `buddies-mod/.../stamp/*`
- Art -> `tools/industry_art/v5/{crate_tiers,crate_items,machine_tiers,export_crates}.py`; asset check `tools/check_assets.py`
- Debug commands: `/aofi cratemenu|insert|tune|contents|craft|craftgrid|useon`, `/leafy remember|stamp|stamps`

VERIFIED (dedicated bench server, RCON scripts in `tools/bench/`): crate_tiers 29/29, crate_craft 15/15, crate_behaviour 6/6,
crate_channel 11/11, machine_tiers 12/12, stamp 12/12, leafy_reach 4/4, review_fixes 6/6 (real right-click path via a fake
player); crate_scenario identical to the 1.26.0 baseline; machine_scenario numbers identical to 1.21.0.
NOT VERIFIED (the bench cannot render): crate screen and scrollbar, 7-lane smelter screen, lid gems, fork prong colours,
stamp marks and glow ink, tier textures in game, Jade line. A fresh-context reviewer read the whole branch; its
Critical/Important findings were fixed with tests (see the ledger lines in this note's commit message history).

DECISIONS (owner's words): "The direction is good"; "you should just be able to use the same speed upgrade";
"the upgrade kits need to be scrapped ... fully built in a crafting table requiring the old crate, just as mekanism does";
"Tuning fork looks great. It needs a longer handle"; stamp: "make the stamp smaller ... just call it a stamp ... dye and
ink together makes a new color of ink"; smelter: "The parallel system can go"; "do the mechanical press the same way";
Iron-bound machines: "Some rivets and stuff to help it stand out is a good design choice".
MY RULINGS worth checking: ink needs a glass bottle (ink sac + dye was already Book of Dragons' paintball); machine tiers
add lanes, not more upgrade room; machine tier crafting carries no upgrades (machines drop them when broken); crate screen
shows 5 inbox rows plus the unsure row to stay vanilla-sized.

OPEN QUESTIONS / deferred minors: Speed does nothing on Wooden/Iron-bound crates (pour interval fixed); same-channel
Moonsilver crates in one depot over-report room on simulated inserts; a stamp mark near a chest's top edge can overhang;
Leafy's remembered crate has no dimension; upgrades are lost if a crate is destroyed without dropping.
NEXT STEP: owner checks the unverified visuals in game; then the deferred minors.

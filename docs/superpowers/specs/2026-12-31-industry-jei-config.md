# Storage and Industry: JEI info pages and config (31 Dec 2026)

> **Status:** READY FOR BUILD (batch 12; owner 19:16 UTC "Finish batch 12"). Written to the journal text's wording
> (`2026-12-31-industry-journal-text.md`), shorter. Keys follow the mod's `jei.aof_industry.info.*` pattern in
> `compat/IndustryJei.java` and `lang/en_us.json`. `{name}` is filled from the config at runtime.

## JEI info pages
One short page per item: what it does, then how to use it. Existing pages not listed here stay as they are.

### Changed
- **info.boiler** (Emberforge): Burns any fuel and heats fire machines, through Heat Pipes or by touching them. Put a Flywheel on its side and it also turns machines through Shafts and Drive Belts.
- **info.smelter** (Ember Smelter, every tier): A furnace with several lanes that smelt side by side. Heated by an Emberforge or a Kindling Sigil, it needs no fuel. Each tier adds lanes and speed.
- **info.crusher / info.sifter:** A turning machine. Takes every mod's ores by tag. (Drop every mention of heat.)
- **info.item_pipe:** Moves items; machines push what they make into it. Five tiers, {pipe_speeds} items a second. Right-click a placed pipe with the next metal to upgrade it. Every container a pipe network reaches counts as one storage.
- **info.assembler:** Crafts from your storage network, parts included. Set the amount with +1, +10, +20 and -1, -10, -20, or type it. Uses idle machines on the network.
- **info.conveyor:** Carries items, players and mobs with no power. (Recipe makes 6.)
- **info.hand_crank, info.water_wheel, info.drive_belt:** add "or a Shaft" wherever they name a machine.
- **Renamed:** Hearth Smelter to Ember Smelter, Ember Generator to Emberforge, Scrying Orb to Core Link, Echo Bloom to Heart Crystal (ids unchanged).

### New
- **wood_shaft / iron_shaft:** Carries turning in a straight line from a turning block to the machines along it.
- **gearbox:** Turns a Shaft line round a corner or splits it.
- **flywheel:** On the side of an Emberforge, it turns while the forge burns.
- **fluid_pipe:** Moves liquids. Five tiers, {fluid_pipe_speeds} buckets a second; upgrades like Item Pipes.
- **blazing_charge:** The hottest fuel. Heat Pipes reach further on it.
- **cinderite_ore / raw_cinderite:** Found in the Nether's basalt deltas and blackstone. Needs an iron pickaxe.
- **voidstone_ore / voidstone_shard:** Found on the End islands. The material of the Void-bound tier.
- **bin_1 / bin_2 / bin_4:** Stores large amounts of a few items: 1 drawer of 32 stacks, 2 of 16 or 4 of 8. Right-click to put in, left-click to take out.
- **capacity_upgrade (each metal):** On a Bin, multiplies what every drawer holds (Iron x2 up to Voidstone x32).
- **void_upgrade:** On a Bin, deletes extra items once a drawer is full.
- **compactor:** Optional. Stores packable items on the bin network packed down, and hands them back as ingots.
- **bin_controller:** Puts items away into the Bins and chests its pipes reach, and remembers each item's place for good.
- **sawmill:** A turning machine. A log gives 6 planks and some Sawdust. Any mod's wood.
- **sawdust:** Fuel, compost, and bone meal in a Mixing Vat. 4 make 2 Particle Board.
- **particle_board:** 4 make 2 planks. Makes the Pin Board.
- **pump:** A turning machine. Draws liquid from the world: endless water from a 2x2 pool, about {lava_per_source} buckets per lava source. Reaches {pump_reach} blocks.
- **harvester:** A turning machine. Picks and replants grown crops in a {harvester_area} area in front of it.
- **tree_feller:** A turning machine. Cuts and replants a tree in a {feller_area} area in front of it, about one every {feller_seconds} seconds.
- **rancher:** A turning machine. Shears, milks and collects eggs and drops in a {rancher_area} area around it. Doesn't breed.
- **sprinkler:** Waters a {sprinkler_area} area so crops grow faster. Runs on water from a tank or a Pump; needs no shaft.
- **builders_wand:** Places a square of blocks (3x3 to 9x9) from your inventory, Bins or a Rune Core. Sneak and scroll to change the size.
- **grapple_gun / void_grapple_gun:** Fires Grapple Rope from your inventory and pulls you in. The Voidstone one pulls mobs and items too.
- **grapple_rope / chain_line:** Ammunition for the Grapple Gun; one reaches {rope_reach} blocks and is wound back in.
- **tool_belt:** Worn in the belt slot; holds 6 items. Press {tool_belt_key} to pick one into your hand.
- **void_pouch:** A Parts Pouch that also picks up parts you walk over.
- **resonant_heart:** Every Rune Core ritual needs one. Made from a Heart Crystal.
- **weather_ward:** Keeps rain and seasonal snow out of its chunk. Runs on Resonance. Never loads chunks.
- **void_link:** Made as a pair: what goes into one comes out of the other, items, liquids, heat and turning, across dimensions.
- **quarry_pillar (each tier):** Sets the Quarry's area, pickaxes, cost and speed. The weakest pillar sets the tier.
- **metal_cutter:** A stonecutter for metal blocks: plating, riveted, cut, checker plate, tiles and pillar, plus grates, catwalks and railings.
- **telescope:** Look through it at night to see constellations and shooting stars.
- **wall_clock:** Shows real time or game time; right-click to switch.
- **tool_rack / rain_barrel / mailbox / pin_board / sticker_base / sticky_note / letter:** one line each, from their journal entries.
- **music_box / music_cylinder:** Plays from your hand or hotbar. Cylinders are found, like music discs.
- **sky_lantern:** Three sizes, any dye colour.
- **snow_globe:** A set to collect, one for each place.
- **kettle / teacup / tea:** Heat on a campfire, stove or Heat Pipe, add a plant, pour into a Teacup. Each tea counts as its own food for Spice of Life.
- **gear_fragment / lost_blueprint / old_cylinder:** Found by brushing ruins. Gear Fragments become decor in the Metal Cutter; Lost Blueprints hold rare shapes; Old Cylinders play in the Music Box.

### Removed
info.storage_bridge, info.sorting_station, info.ember_engine, info.pickaxe_upgrade, and the Wisp Lantern's page.

## Config (aof_industry-server.toml)
New sections and options. Existing sections stay; `sorting_station` is deleted.

```toml
[power]
heatPipeReach = 16          # Heat Pipes from an Emberforge (blocks of pipe)
heatPipeReachBlazing = 24   # on Blazing Charges
forgeMachines = 6           # fire machines one Emberforge can heat
shaftLengthWood = 16        # blocks a Wooden Shaft line reaches
shaftLengthIron = 32
flywheelSpeed = 1.0         # turning speed from an Emberforge's Flywheel

[pipes]
itemSpeeds = [16, 32, 64, 128, 256]   # items a second: Copper, Emberbrass, Moonsilver, Cinderite, Voidstone
fluidSpeeds = [1, 2, 4, 8, 16]        # buckets a second

[bins]
baseStacks = [32, 16, 8]   # per drawer, for 1, 2 and 4 drawers
capacityMultipliers = [2, 4, 8, 16, 32]

[pump]
reach = 8
lavaPerSource = 2          # buckets before a lava source is used up
waterSeconds = 1.0         # seconds per bucket
lavaSeconds = 4.0
endlessWaterPool = true    # a 2x2 pool or larger never runs dry

[farming]
harvesterArea = 9
treeFellerArea = 10
treeFellerSeconds = 30
rancherArea = 15
rancherSeconds = 5
sprinklerArea = 9
followSereneSeasons = true

[gear]
wandMaxSize = 9
ropeReach = 32
grappleDurability = 750
voidGrappleDurability = 2000

[void_link]
keepsChunkLoaded = true

[weather_ward]
enabled = true
resonancePerMinute = 100

[quarry]
# existing options stay; new pillar tiers: area, pickaxes, Resonance per block, speed
pillarSteel = [16, 3, 2.0, 1.0]
pillarMoonsilver = [32, 6, 1.5, 1.25]
pillarCinderite = [48, 9, 1.0, 1.5]
pillarVoidstone = [96, 12, 0.5, 2.0]
sealLiquids = true

[rune_core]
# existing options stay; reach from the best gem
gemReach = [16, 24, 32, 48]

[resonance_pockets]
deepDarkBonus = true
othersideBonus = true
alexsCavesBonus = true

[decor]
wallClockRealTimeDefault = false   # a new clock starts on game time
```

The Tool Belt key is a client key binding (default G), not a server option.

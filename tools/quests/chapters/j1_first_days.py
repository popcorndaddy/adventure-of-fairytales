"""Chapter I: First Days. From the first crafting table to a lit Nether portal: iron and diamonds up the middle,
and on each side the mods a player reaches at that point (cooking, storage, letters, farming, Storage and Industry,
Create, Tinkers' Construct, arms and armour, bees, travel and backpacks).

Layout: the main path runs straight up from the hub. Each mod's row starts beside the main-path quest where a player
is ready for it. No quest needs another chapter."""
from questlib import *

ch = Chapter('j1_first_days', 'First Days', numeral='I', group='The Journey', icon='minecraft:iron_pickaxe',
             subtitle='From your first crafting table to the Nether.')
ch.section('hub', None, 'gold')
ch.section('main', None, 'gold')
ch.section('goal', None, 'gold')
ch.section('path', 'YOUR PATH', 'violet', label_at=(-2.9, 2.6))
ch.section('home', 'HOME', 'amber')
ch.section('food', 'COOKING', 'green')
ch.section('letters', 'LETTERS AND QUESTS', 'rose')
ch.section('farm', 'FARMING', 'green')
ch.section('workshop', 'THE WORKSHOP', 'amber')
ch.section('forge', 'THE FORGE', 'crimson')
ch.section('create', 'CREATE', 'steel')
ch.section('arms', 'ARMS AND ARMOUR', 'crimson')
ch.section('steam', 'STEEL AND STEAM', 'amber')
ch.section('bees', 'BEES', 'gold')
ch.section('travel', 'TRAVEL', 'sky')
ch.section('packs', 'BACKPACKS AND CHESTS', 'teal')

# ------------------------------------------------------------------ the main path, straight up
ch.q('hub', 'Welcome to Fairytale', 'minecraft:writable_book', at=(0, 0), section='hub', shape='gear', size=2.0,
     tasks=[check()], rewards=[crate('common')], subtitle='Start here',
     desc=['This questbook follows the pack from your first night to the End.',
           '',
           'The main path runs up the middle of each chapter. The rows on each side are the mods you can start on at '
           'that point. Nothing is locked: if you get somewhere early, the quests there still count.',
           '',
           'Quests give reward crates, useful items and progress for your path. Tick this quest to begin.'])
ch.q('table', 'A Crafting Table', 'minecraft:crafting_table', at=(0, -1.4), section='main', deps=['hub'],
     tasks=[item('minecraft:crafting_table')], rewards=[give('minecraft:oak_log', 8), xp(20)],
     desc=['Most recipes need the full 3x3 grid of a crafting table.'])
ch.q('wood_pick', 'Wooden Pickaxe', 'minecraft:wooden_pickaxe', at=(0, -2.8), section='main', deps=['table'],
     tasks=[item('minecraft:wooden_pickaxe')], rewards=[xp(20)],
     desc=['A wooden pickaxe mines stone. Get a stack of cobblestone for better tools and a furnace.'])
ch.q('stone_pick', 'Stone Tools', 'minecraft:stone_pickaxe', at=(0, -4.2), section='main', deps=['wood_pick'],
     tasks=[item('minecraft:stone_pickaxe'), item('minecraft:stone_axe')], rewards=[give('minecraft:coal', 8), xp(25)],
     desc=['A stone pickaxe can mine iron ore. Iron shows up in any cave and in stone near the surface.'])
ch.q('furnace', 'A Furnace', 'minecraft:furnace', at=(0, -5.6), section='main', deps=['stone_pick'],
     tasks=[item('minecraft:furnace')], rewards=[give('minecraft:coal', 16), xp(25)],
     desc=['A furnace smelts raw ore into ingots and cooks food. Coal or charcoal keeps it burning.'])
ch.q('iron', 'The Iron Age', 'minecraft:iron_ingot', at=(0, -7.0), section='main', deps=['furnace'], shape='hexagon', size=1.6,
     tasks=[item('minecraft:iron_ingot', 16)], rewards=[crate('rare'), progress(60), xp(100)], subtitle='Milestone',
     desc=['Iron makes better tools, armour, buckets and nearly every machine in the pack.',
           '',
           'With iron in hand, the workshop and the forge on either side are open to you.'])
ch.q('iron_kit', 'Iron Tools and Armour', 'minecraft:iron_chestplate', at=(0, -9.4), section='main', deps=['iron'],
     tasks=[item('minecraft:iron_pickaxe'), item('minecraft:iron_chestplate'), item('minecraft:shield')],
     rewards=[give('minecraft:torch', 32), xp(50)],
     desc=['An iron pickaxe mines diamonds, gold, redstone and emeralds. Iron armour and a shield will keep you alive '
           'in the deeper caves.'])
ch.q('diamonds', 'Diamonds', 'minecraft:diamond', at=(0, -11.8), section='main', deps=['iron_kit'],
     tasks=[item('minecraft:diamond', 5)], rewards=[xp(60)],
     desc=['Diamonds are most common near the bottom of the world. Look around lava lakes and in deepslate caves.'])
ch.q('diamond_pick', 'Diamond Pickaxe', 'minecraft:diamond_pickaxe', at=(0, -13.2), section='main', deps=['diamonds'],
     tasks=[item('minecraft:diamond_pickaxe')], rewards=[give('minecraft:water_bucket'), xp(60)],
     desc=['Only a diamond pickaxe or better can mine obsidian.'])
ch.q('enchant', 'Enchanting', 'minecraft:enchanting_table', at=(0, -14.6), section='main', deps=['diamond_pick'],
     tasks=[item('minecraft:enchanting_table'), item('minecraft:bookshelf', 15)], rewards=[give('minecraft:lapis_lazuli', 16), xp(100)],
     desc=['An enchanting table with 15 bookshelves around it, one block away, gives the strongest enchantments. '
           'Enchanting costs lapis lazuli and experience levels.'])
ch.q('portal', 'A Gate of Fire', 'minecraft:obsidian', at=(0, -16.4), section='goal', deps=['enchant'], shape='hexagon', size=1.8,
     tasks=[item('minecraft:obsidian', 10), item('minecraft:flint_and_steel')], rewards=[crate('epic'), progress(100), xp(200)],
     subtitle='Chapter goal',
     desc=['Ten obsidian make a Nether portal frame, four wide and five tall. Light it with flint and steel.',
           '',
           'Water poured over a still lava pool turns it to obsidian.',
           '',
           'Chapter II, Into the Nether, starts on the other side.'])

# ------------------------------------------------------------------ your path, below the hub
ch.q('path', 'Choose Your Path', 'aof_buddies:emblem_knight', at=(0, 2.6), section='path', deps=['hub'], shape='hexagon', size=1.5,
     tasks=[adv('aof_buddies:path/chosen')], rewards=[crate('common')],
     desc=['Pick one of seven paths. Each one makes you better at some things and worse at others, and gives you two '
           'abilities.',
           '',
           'Type /class to open the path screen if it has closed.'])
ch.q('ability', 'Signature Ability', 'aof_buddies:emblem_ranger', at=(-1.6, 3.9), section='path', deps=['path'],
     tasks=[adv('aof_buddies:path/ability')], rewards=[progress(40), xp(25)],
     desc=['Press Y to use your path\'s signature ability. When it is ready again you will hear a chime.'])
ch.q('rank2', 'Rank II', 'aof_buddies:emblem_mage', at=(1.6, 3.9), section='path', deps=['path'],
     tasks=[adv('aof_buddies:path/rank_2')], rewards=[crate('rare')],
     desc=['Your path earns rank as you do its work. Rank II unlocks your second ability.',
           '',
           'Press Alt+V or use the tab on your inventory to see your rank.'])
ch.q('second', 'Second Ability', 'aof_buddies:emblem_rogue', at=(1.6, 5.3), section='path', deps=['rank2'],
     tasks=[adv('aof_buddies:path/second')], rewards=[progress(60), xp(40)],
     desc=['Sneak and press Y to use your second ability. The path screen (Alt+V) lists what it does.'])
ch.q('rank3', 'Rank III', 'aof_buddies:emblem_farmer', at=(1.6, 6.7), section='path', deps=['second'],
     tasks=[adv('aof_buddies:path/rank_3')], rewards=[crate('rare')],
     desc=['At Rank III your signature ability becomes stronger.'])

L, R = (-1.8, 0), (1.8, 0)

# ------------------------------------------------------------------ beside the hub
ch.row('home', 'hub', (-2.2, 0), step=L, entries=[
    ('backpack', 'A Backpack', 'sophisticatedbackpacks:backpack', [item('sophisticatedbackpacks:backpack')],
     [give('minecraft:leather', 8), xp(25)],
     ['A backpack carries a chest\'s worth of items. Later it takes upgrades, from more room to picking things up '
      'for you.']),
    ('chest', 'Sophisticated Chests', 'sophisticatedstorage:chest', [item('sophisticatedstorage:chest')],
     [give('minecraft:chest', 2), xp(25)],
     ['Sophisticated Storage chests and barrels can be upgraded in place to hold more, without emptying them.']),
    ('leafy', 'A Leafy Traveler', 'aof_buddies:traveler_staff', [item('aof_buddies:traveler_staff')],
     [give('minecraft:sweet_berries', 16), xp(40)],
     ['Leafy Travelers live in small groups in the wild and can be tamed with berries.',
      '',
      'Use the staff to tell a tamed one to follow you, stay put, or sort its backpack into nearby chests by item '
      'type.']),
])
ch.row('food', 'hub', (2.2, 0), step=R, entries=[
    ('knife', 'Flint Knife', 'farmersdelight:flint_knife', [item('farmersdelight:flint_knife')], [xp(20)],
     ['A knife cuts food on a cutting board and gets extra drops from grass and animals.']),
    ('board', 'Cutting Board', 'farmersdelight:cutting_board', [item('farmersdelight:cutting_board')], [xp(20)],
     ['Place food on a cutting board and use a knife on it to cut it into ingredients.']),
    ('pot', 'Cooking Pot', 'farmersdelight:cooking_pot', [item('farmersdelight:cooking_pot')], [give('minecraft:bowl', 8), xp(40)],
     ['A cooking pot over a heat source makes soups, stews and meals that feed far better than raw food.']),
    ('stove', 'A Stove', 'farmersdelight:stove', [item('farmersdelight:stove')], [xp(40)],
     ['A stove heats a pot or skillet on top and cooks up to six items placed on it.']),
    ('stew', 'A Hearty Meal', 'farmersdelight:beef_stew', [item('farmersdelight:beef_stew')], [give('farmersdelight:rich_soil', 4), xp(50)],
     ['Meals from the pot give Nourishment or Comfort as well as filling you up. Beef stew is a good one to start with.']),
])

# ------------------------------------------------------------------ beside Stone Tools
ch.row('letters', 'stone_pick', (-2.2, -4.2), step=L, entries=[
    ('questbook', 'The Realm Quest Book', 'realmrpg_quests:quest_book', [item('realmrpg_quests:quest_book')], [xp(30)],
     ['Villagers in the realm post their own jobs. The quest book lists the ones you have taken and what they pay.']),
    ('horn', 'Courier\'s Horn', 'aof_buddies:courier_horn', [item('aof_buddies:courier_horn')], [xp(40)],
     ['Blow the horn to call Bramble, the bunny courier. He brings your letters and turns in finished Realm quests '
      'for you.']),
    ('bounty', 'The Bounty Board', 'bountiful:bountyboard', [item('bountiful:bountyboard')], [give('minecraft:emerald', 4), xp(40)],
     ['Bounty boards in villages post jobs that pay in emeralds and loot. Build one at home and the bounties come to '
      'you.']),
], free=True)
ch.row('farm', 'stone_pick', (2.2, -4.2), step=R, entries=[
    ('calendar', 'A Calendar', 'sereneseasons:calendar', [item('sereneseasons:calendar')], [give('minecraft:wheat_seeds', 16), xp(25)],
     ['The seasons change as the days go by, and most crops only grow in some of them. The calendar tells you the '
      'season and how long it has left. Crops in a greenhouse with glass above them grow in any season.']),
    ('compost', 'Organic Compost', 'farmersdelight:organic_compost', [item('farmersdelight:organic_compost')], [xp(25)],
     ['Organic compost slowly turns into rich soil, faster in light and next to mushrooms or water.']),
    ('rich_soil', 'Rich Soil', 'farmersdelight:rich_soil_farmland', [item('farmersdelight:rich_soil')], [give('farmersdelight:rice', 4), xp(40)],
     ['Crops on rich soil farmland grow faster, and mushrooms planted on rich soil grow into colonies.']),
])

# ------------------------------------------------------------------ beside The Iron Age
ch.row('workshop', 'iron', (-2.2, -7.0), step=L, entries=[
    ('anvil', 'The Artificer\'s Anvil', 'aof_industry:artificers_anvil',
     [item('aof_industry:artificers_anvil'), item('aof_industry:artificers_hammer')], [xp(40)],
     ['Storage and Industry starts at the Artificer\'s Anvil. Lay an ingot on it and strike with the hammer in time '
      'with the coals: good strikes take fewer hits.']),
    ('plate', 'Your First Plate', 'aof_industry:iron_plate', [item('aof_industry:iron_plate', 4)], [give('minecraft:iron_ingot', 4), xp(40)],
     ['Iron plates are the base of nearly every machine in the workshop.']),
    ('ember', 'Ember Charge', 'aof_industry:ember_charge', [item('aof_industry:ember_dust'), item('aof_industry:ember_charge', 4)],
     [give('minecraft:coal', 8), xp(40)],
     ['Emberstone ore glows in the stone. Hammer raw Emberstone on the anvil for Ember Dust, then craft the dust with '
      'coal or charcoal into Ember Charge, a fuel that burns hot.']),
    ('smelter', 'Hearth Smelter', 'aof_industry:hearth_smelter', [item('aof_industry:hearth_smelter')], [xp(50)],
     ['The Hearth Smelter smelts faster than a furnace and runs best on Ember Charge.']),
    ('press', 'The Mechanical Press', 'aof_industry:mechanical_press',
     [item('aof_industry:mechanical_press'), item('aof_industry:hand_crank')], [xp(50)],
     ['Put the Hand Crank on top of the press and lay metal on its bed by hand. Each turn of the crank presses it '
      'into a plate.',
      '',
      'Lay a shape plate on the bed first to press gears or wire instead.']),
    ('emberbrass', 'Emberbrass', 'aof_industry:emberbrass_ingot',
     [item('aof_industry:alloy_crucible'), item('aof_industry:emberbrass_ingot', 4)], [xp(60)],
     ['The Alloy Crucible melts metals together. Emberbrass is the workshop\'s first alloy, and its first gear needs '
      'it.']),
    ('wheel', 'Water Wheel and Belts', 'aof_industry:water_wheel',
     [item('aof_industry:water_wheel'), item('aof_industry:drive_belt')], [crate('rare'), xp(80)],
     ['A Water Wheel in flowing water turns your machines through Drive Belts. Pull a belt from the wheel to a '
      'machine\'s back. A belt reaches five blocks; a Belt Post carries it further.']),
])
ch.row('forge', 'iron', (2.2, -7.0), step=R, entries=[
    ('part_builder', 'Part Builder', 'tconstruct:part_builder',
     [item('tconstruct:part_builder'), item('tconstruct:pattern', 4)], [give('tconstruct:pattern', 8), xp(40)],
     ['Tinkers\' Construct tools are built from parts. The Part Builder carves tool parts from wood, stone and other '
      'materials using patterns.']),
    ('tinker_station', 'Tinker Station', 'tconstruct:tinker_station', [item('tconstruct:tinker_station')],
     [give('tconstruct:grout', 16), xp(40)],
     ['The Tinker Station puts parts together into tools and repairs them.']),
    ('seared', 'Seared Bricks', 'tconstruct:seared_bricks', [item('tconstruct:seared_brick', 32)], [give('tconstruct:grout', 16), xp(40)],
     ['Grout smelted in a furnace makes seared bricks, the walls of the smeltery.']),
    ('smeltery', 'The Smeltery', 'tconstruct:smeltery_controller',
     [item('tconstruct:smeltery_controller'), item('tconstruct:seared_heater')], [xp(80)],
     ['A smeltery melts ores into liquid metal, with more metal per ore than a furnace. Build a ring of seared bricks '
      'with a controller and a tank, and fuel it with lava or a heater.']),
    ('casting', 'Casting', 'tconstruct:seared_table',
     [item('tconstruct:seared_table'), item('tconstruct:seared_basin'), item('tconstruct:seared_faucet')], [xp(60)],
     ['Pour metal from the smeltery through a faucet onto a casting table for ingots and parts, or into a basin for '
      'blocks.']),
    ('tinker_pick', 'A Tinkered Pickaxe', 'tconstruct:pickaxe', [item('tconstruct:pickaxe')], [crate('rare'), xp(80)],
     ['Cast metal tool parts and build a pickaxe. Each material adds its own traits, and the tool levels up as you '
      'use it.']),
])

# ------------------------------------------------------------------ beside Iron Tools and Armour
ch.row('create', 'iron_kit', (-2.2, -9.4), step=L, entries=[
    ('alloy', 'Andesite Alloy', 'create:andesite_alloy', [item('create:andesite_alloy', 8)], [give('create:shaft', 8), xp(40)],
     ['Andesite alloy is the base of Create: shafts, cogwheels and most of the early machines are made from it.']),
    ('goggles', 'Goggles and Wrench', 'create:goggles', [item('create:goggles'), item('create:wrench')], [xp(30)],
     ['Engineer\'s goggles show how much stress a machine puts on its power source. The wrench turns and picks up '
      'Create blocks.']),
    ('water_wheel', 'Rotational Power', 'create:water_wheel', [item('create:water_wheel'), item('create:cogwheel', 4)],
     [give('create:cogwheel', 4), xp(40)],
     ['Machines in Create run on rotation. A water wheel in flowing water is the easiest source; shafts and '
      'cogwheels carry the rotation to your machines.']),
    ('millstone', 'The Millstone', 'create:millstone', [item('create:millstone')], [xp(40)],
     ['The millstone grinds ores into crushed ore, which smelts into more than one ingot.']),
    ('cpress', 'Pressing Sheets', 'create:mechanical_press', [item('create:mechanical_press'), item('create:iron_sheet', 4)], [xp(50)],
     ['The mechanical press flattens ingots into sheets on a depot or belt below it.']),
    ('belts', 'Belts and Depots', 'create:belt_connector', [item('create:belt_connector'), item('create:depot')], [xp(40)],
     ['Mechanical belts carry items and rotation between two shafts. Depots hold one stack for a machine to work on.']),
    ('fan', 'Encased Fan', 'create:encased_fan', [item('create:andesite_casing'), item('create:encased_fan')], [xp(50)],
     ['A fan blowing through water washes items, through lava or fire smelts them, and through a campfire smokes '
      'them, all in bulk.']),
    ('mixer', 'Mixer and Basin', 'create:mechanical_mixer', [item('create:mechanical_mixer'), item('create:basin')],
     [crate('rare'), xp(80)],
     ['A mixer over a basin makes alloys and doughs. Brass needs heat under the basin: a Blaze Burner, from the '
      'Nether.']),
])
ch.row('arms', 'iron_kit', (2.2, -9.4), step=R, entries=[
    ('spartan', 'Spartan Weapons', 'spartanweaponry:iron_longsword', [item('spartanweaponry:iron_longsword')], [xp(40)],
     ['Spartan Weaponry adds daggers, longswords, spears, halberds, hammers and more, each with its own reach and '
      'speed. Find the one that suits how you fight.']),
    ('longbow', 'A Longbow', 'spartanweaponry:iron_longbow', [item('spartanweaponry:iron_longbow')], [give('minecraft:arrow', 32), xp(40)],
     ['A longbow takes longer to draw than a bow but hits much harder at range.']),
    ('knight_armour', 'Knight\'s Armour', 'magistuarmory:armet',
     [item('magistuarmory:armet'), item('magistuarmory:chainmail_chestplate')], [xp(60)],
     ['Epic Knights armour is made at a crafting table from iron and leather. It protects as well as vanilla armour, '
      'and many pieces can be dyed or decorated.']),
    ('heater', 'A Knight\'s Shield', 'magistuarmory:iron_heatershield', [item('magistuarmory:iron_heatershield')], [crate('common'), xp(50)],
     ['Heater shields block like a vanilla shield and hold a banner\'s pattern.']),
], free=True)

# ------------------------------------------------------------------ beside Diamonds
ch.row('steam', 'diamonds', (-2.2, -11.8), step=L, entries=[
    ('boiler', 'Shared Heat', 'aof_industry:ember_boiler',
     [item('aof_industry:ember_boiler'), item('aof_industry:brass_heat_pipe', 4)], [xp(60)],
     ['The Ember Boiler heats every machine its Brass Heat Pipes reach, so one fire can run several machines.']),
    ('steel', 'Steel', 'aof_industry:steel_ingot', [item('aof_industry:steel_ingot', 4)], [xp(60)],
     ['Melt three iron and one Emberbrass in the Alloy Crucible to make four steel.']),
    ('engine', 'The Ember Engine', 'aof_industry:ember_engine', [item('aof_industry:ember_engine')], [xp(60)],
     ['The Ember Engine burns any furnace fuel and turns every machine it stands next to, twice as fast as a Water '
      'Wheel and with no belts.']),
    ('crusher', 'Ore into More', 'aof_industry:crusher', [item('aof_industry:crusher'), item('aof_industry:sifting_table')], [xp(60)],
     ['The Crusher breaks ore into crushed ore. Brush it on the Sifting Table for bonus nuggets, and now and then '
      'something old. The Sifter does the brushing for you.']),
    ('conveyor', 'Things Move Themselves', 'aof_industry:conveyor', [item('aof_industry:conveyor', 8)], [xp(50)],
     ['Conveyor belts run for free and shape themselves to their neighbours: flat, sloped, around corners and split '
      'in two.']),
    ('pipes', 'Pipes and Filters', 'aof_industry:item_pipe',
     [item('aof_industry:item_pipe', 8), item('aof_industry:item_filter'), item('aof_industry:artificers_wrench')], [xp(50)],
     ['Item pipes move items between blocks. Use the wrench on a pipe end to set it to take or give. Clip an Item '
      'Filter onto a belt or pipe end to choose what passes.']),
    ('assembler', 'The Assembler', 'aof_industry:assembler', [item('aof_industry:assembler')], [crate('epic'), xp(120)],
     ['Ask the Assembler for something and it pulls the parts from your storage and builds it, using your machines '
      'for the steps they do. It shows what is missing.']),
])
ch.row('bees', 'diamonds', (2.2, -11.8), step=R, entries=[
    ('bee_cage', 'A Bee Cage', 'productivebees:bee_cage', [item('productivebees:bee_cage')], [give('productivebees:honey_treat', 4), xp(40)],
     ['A bee cage catches a bee to carry home. Productive Bees has bees for almost every resource, bred from the ones '
      'you find in the wild.']),
    ('hive', 'Advanced Beehive', 'productivebees:advanced_oak_beehive', [item('productivebees:advanced_oak_beehive')], [xp(40)],
     ['Advanced hives hold more bees, take upgrades, and keep the combs inside for you to collect.']),
    ('centrifuge', 'The Centrifuge', 'productivebees:centrifuge', [item('productivebees:centrifuge')], [crate('common'), xp(50)],
     ['The centrifuge spins combs into their resource, honey and wax.']),
])

# ------------------------------------------------------------------ beside Enchanting
ch.row('travel', 'enchant', (-2.2, -14.6), step=L, entries=[
    ('waystone', 'Waystones', 'waystones:waystone', [item('waystones:waystone')], [give('waystones:warp_scroll', 2), xp(50)],
     ['Waystones stand in villages and along roads. Use one to remember it; from any waystone you can travel to '
      'every other one you know. Place your own at home.']),
    ('paraglider', 'Paraglider', 'paraglider:paraglider', [item('paraglider:paraglider')], [xp(50)],
     ['The paraglider lets you glide from any height. Stamina sets how long you can stay in the air.']),
    ('stamina', 'More Stamina', 'paraglider:stamina_vessel', [item('paraglider:spirit_orb')], [crate('common'), xp(50)],
     ['Spirit Orbs are found in chests across the world. Trade four at a Goddess Statue for a Heart Container or a '
      'Stamina Vessel.']),
])
ch.row('packs', 'enchant', (2.2, -14.6), step=R, entries=[
    ('iron_pack', 'Bigger Backpacks', 'sophisticatedbackpacks:iron_backpack', [item('sophisticatedbackpacks:iron_backpack')], [xp(40)],
     ['Upgrade a backpack at a crafting table with iron, then gold, diamond and netherite. It keeps everything '
      'inside.']),
    ('pack_upgrades', 'Backpack Upgrades', 'sophisticatedbackpacks:pickup_upgrade',
     [item('sophisticatedbackpacks:upgrade_base'), item('sophisticatedbackpacks:pickup_upgrade')], [xp(40)],
     ['Upgrades go in the slots on the side of the backpack: pick-up, magnet, feeding, crafting, restock and many '
      'more.']),
    ('storage_tier', 'Bigger Chests', 'sophisticatedstorage:basic_to_iron_tier_upgrade',
     [item('sophisticatedstorage:basic_to_iron_tier_upgrade')], [xp(40)],
     ['Use a tier upgrade on a placed Sophisticated chest or barrel to make it bigger, items and all.']),
    ('controller', 'The Storage Controller', 'sophisticatedstorage:controller', [item('sophisticatedstorage:controller')],
     [crate('rare'), xp(60)],
     ['A controller joins every Sophisticated chest and barrel touching it into one inventory you can open from any '
      'of them.']),
])

CHAPTER = ch

"""Chapter I: First Days. From the first crafting table to a lit Nether portal: iron and diamonds up the middle,
and on each side the mods a player reaches at that point (cooking, storage, letters, farming, Storage and Industry,
Create, Tinkers' Construct, arms and armor, bees, travel and backpacks).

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
ch.section('arms', 'ARMS AND Armor', 'crimson')
ch.section('steam', 'STEEL AND STEAM', 'amber')
ch.section('world', 'WORKING THE WORLD', 'green')
ch.section('gear', 'GEAR FROM THE ANVIL', 'steel')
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
     desc=['Iron makes better tools, armor, buckets and nearly every machine in the pack.',
           '',
           'With iron in hand, the workshop and the forge on either side are open to you.'])
ch.q('iron_kit', 'Iron Tools and Armor', 'minecraft:iron_chestplate', at=(0, -9.4), section='main', deps=['iron'],
     tasks=[item('minecraft:iron_pickaxe'), item('minecraft:iron_chestplate'), item('minecraft:shield')],
     rewards=[give('minecraft:torch', 32), xp(50)],
     desc=['An iron pickaxe mines diamonds, gold, redstone and emeralds. Iron armor and a shield will keep you alive '
           'in the deeper caves.'])
ch.q('diamonds', 'Diamonds', 'minecraft:diamond', at=(0, -11.8), section='main', deps=['iron_kit'],
     tasks=[item('minecraft:diamond', 5)], rewards=[xp(60)],
     desc=['Diamonds are most common near the bottom of the world. Look around lava lakes and in deepslate caves.'])
ch.q('diamond_pick', 'Diamond Pickaxe', 'minecraft:diamond_pickaxe', at=(0, -14.4), section='main', deps=['diamonds'],
     tasks=[item('minecraft:diamond_pickaxe')], rewards=[give('minecraft:water_bucket'), xp(60)],
     desc=['Only a diamond pickaxe or better can mine obsidian.'])
ch.q('enchant', 'Enchanting', 'minecraft:enchanting_table', at=(0, -17.0), section='main', deps=['diamond_pick'],
     tasks=[item('minecraft:enchanting_table'), item('minecraft:bookshelf', 15)], rewards=[give('minecraft:lapis_lazuli', 16), xp(100)],
     desc=['An enchanting table with 15 bookshelves around it, one block away, gives the strongest enchantments. '
           'Enchanting costs lapis lazuli and experience levels.'])
ch.q('portal', 'A Gate of Fire', 'minecraft:obsidian', at=(0, -18.8), section='goal', deps=['enchant'], shape='hexagon', size=1.8,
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
    ('anvil', "Artificer's Anvil", 'aof_industry:artificers_anvil',
     [item('aof_industry:artificers_anvil'), item('aof_industry:artificers_hammer')], [xp(40)],
     ["Storage and Industry starts here. Put an ingot on the Artificer's Anvil and strike it with the hammer to make a plate. A strike while the coals glow counts double."]),
    ('plate', 'First Plate', 'aof_industry:iron_plate',
     [item('aof_industry:iron_plate', 4)], [give('minecraft:iron_ingot', 4), xp(40)],
     ['Plates go into nearly every recipe in the mod.']),
    ('pouch', 'Parts Pouch', 'aof_industry:parts_pouch',
     [item('aof_industry:parts_pouch')], [xp(40)],
     ['Holds 9 stacks of plates, gears and other parts. The anvil and the Assembler take parts straight from it.']),
    ('bins', 'Bins', 'aof_industry:oak_bin_1',
     [adv('aof_industry:quests/bin')], [xp(50)],
     ['A Bin stores up to 32 stacks of one item in a single block. Bins come with 1, 2 or 4 drawers, in oak, spruce or dark oak, and upgrades make them hold far more.'], {'deps': ['plate']}),
    ('ember', 'Emberstone', 'aof_industry:raw_emberstone',
     [item('aof_industry:raw_emberstone', 4)], [xp(40)],
     ['Emberstone Ore is found deep underground, most often around Y -16. Hammer Raw Emberstone on the anvil for Ember Dust.'], {'deps': ['anvil']}),
    ('charge', 'Ember Charge', 'aof_industry:ember_charge',
     [item('aof_industry:ember_charge', 4)], [give('minecraft:coal', 8), xp(40)],
     ['A fuel made from Ember Dust that burns 15 times longer than coal.']),
    ('boiler', 'Emberforge', 'aof_industry:ember_boiler',
     [item('aof_industry:ember_boiler')], [xp(60)],
     ['The Emberforge burns any fuel and sends heat to your fire machines, so they need no fuel of their own.']),
    ('heat_pipes', 'Heat Pipes', 'aof_industry:brass_heat_pipe',
     [item('aof_industry:brass_heat_pipe', 4)], [xp(40)],
     ['Heat Pipes carry heat from the Emberforge to every fire machine they touch.']),
    ('smelter', 'Ember Smelter', 'aof_industry:hearth_smelter',
     [item('aof_industry:hearth_smelter')], [xp(50)],
     ['A furnace with several lanes that smelt side by side. Each tier is crafted around the one before it.'], {'deps': ['boiler']}),
    ('crucible', 'Alloy Crucible', 'aof_industry:alloy_crucible',
     [item('aof_industry:alloy_crucible')], [xp(50)],
     ['Melts metals together into alloys. Put the metals in, wait, and pull the lever to pour an ingot.'], {'deps': ['boiler']}),
    ('emberbrass', 'Emberbrass and Steel', 'aof_industry:emberbrass_ingot',
     [item('aof_industry:emberbrass_ingot', 4), item('aof_industry:steel_ingot', 4)], [crate('rare'), xp(80)],
     ["The mod's two key alloys. Emberbrass is copper, gold and Ember Dust; Steel is iron and a little Emberbrass."]),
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

# ------------------------------------------------------------------ beside Iron Tools and Armor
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
    ('knight_armour', 'Knight\'s Armor', 'magistuarmory:armet',
     [item('magistuarmory:armet'), item('magistuarmory:chainmail_chestplate')], [xp(60)],
     ['Epic Knights armor is made at a crafting table from iron and leather. It protects as well as vanilla armor, '
      'and many pieces can be dyed or decorated.']),
    ('heater', 'A Knight\'s Shield', 'magistuarmory:iron_heatershield', [item('magistuarmory:iron_heatershield')], [crate('common'), xp(50)],
     ['Heater shields block like a vanilla shield and hold a banner\'s pattern.']),
], free=True)

# ------------------------------------------------------------------ beside Diamonds
ch.row('steam', 'diamonds', (-2.2, -11.8), step=L, entries=[
    ('wheel', 'First Turning', 'aof_industry:water_wheel',
     [adv('aof_industry:quests/turning')], [xp(50)],
     ['Some machines need something turning them. Place a Hand Crank on a machine and hold right-click, or set a Water Wheel on water and run a Drive Belt from it.']),
    ('press', 'Mechanical Press', 'aof_industry:mechanical_press',
     [item('aof_industry:mechanical_press')], [xp(50)],
     ['Presses ingots into plates while it turns. With a shape on it, it makes gears or wire instead.']),
    ('shafts', 'Shafts and Belts', 'aof_industry:gearbox',
     [adv('aof_industry:quests/shaft'), item('aof_industry:gearbox'), item('aof_industry:drive_belt')], [xp(50)],
     ['Shafts carry turning in a straight line, a Gearbox takes it round a corner, and a Drive Belt carries it across a gap.']),
    ('engine', 'Flywheel', 'aof_industry:flywheel',
     [item('aof_industry:flywheel')], [xp(60)],
     ['Put a Flywheel on the side of an Emberforge and the forge turns machines as well as heating them.']),
    ('crusher', 'Crusher', 'aof_industry:crusher',
     [item('aof_industry:crusher')], [xp(60)],
     ["Crushes any mod's raw ore into Crushed Ore, with a chance of a second one from each."], {'deps': ['press']}),
    ('sifter', 'Sifter', 'aof_industry:sifter',
     [item('aof_industry:sifter')], [xp(60)],
     ['Sifts Crushed Ore for extra nuggets, and gravel, sand and soul sand for other finds.']),
    ('moonsilver', 'Moonsilver', 'aof_industry:moonsilver_ingot',
     [item('aof_industry:moonsilver_ingot', 4)], [xp(60)],
     ['Moonsilver Ore is found in mountains and cliffs, from Y 80 upward. It makes the third tier of machines and pipes.'], {'deps': ['press']}),
    ('tier', 'Iron Tier', 'aof_industry:iron_hearth_smelter',
     [adv('aof_industry:quests/iron_tier')], [xp(60)],
     ['Machines are upgraded by crafting the next tier around the one you have, so nothing you built early is wasted.'], {'deps': ['press']}),
    ('pipes', 'Item Pipes', 'aof_industry:item_pipe',
     [item('aof_industry:item_pipe', 8)], [xp(50)],
     ['Item Pipes move items between blocks. Use the wrench on a pipe end to set it to Output, and items go to the nearest end with room.'], {'deps': ['press']}),
    ('bin_controller', 'Bin Controller', 'aof_industry:bin_controller',
     [item('aof_industry:bin_controller')], [xp(80)],
     ['Joins every Bin and chest its pipes reach, and puts away whatever you give it. It remembers where each item goes.']),
    ('assembler', 'Assembler', 'aof_industry:assembler',
     [item('aof_industry:assembler')], [crate('epic'), xp(120)],
     ['Crafts from everything on your pipe network, parts included, and uses your machines for the steps they do. It shows what is missing.']),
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
ch.row('travel', 'enchant', (-2.2, -17.0), step=L, entries=[
    ('waystone', 'Waystones', 'waystones:waystone', [item('waystones:waystone')], [give('waystones:warp_scroll', 2), xp(50)],
     ['Waystones stand in villages and along roads. Use one to remember it; from any waystone you can travel to '
      'every other one you know. Place your own at home.']),
    ('paraglider', 'Paraglider', 'paraglider:paraglider', [item('paraglider:paraglider')], [xp(50)],
     ['The paraglider lets you glide from any height. Stamina sets how long you can stay in the air.']),
    ('stamina', 'More Stamina', 'paraglider:stamina_vessel', [item('paraglider:spirit_orb')], [crate('common'), xp(50)],
     ['Spirit Orbs are found in chests across the world. Trade four at a Goddess Statue for a Heart Container or a '
      'Stamina Vessel.']),
])
ch.row('packs', 'enchant', (2.2, -17.0), step=R, entries=[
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

# ------------------------------------------------------------------ off the Diamond Pickaxe: what the workshop leads to
ch.row('world', 'diamond_pick', (-2.2, -14.4), step=L, entries=[
    ('sawmill', 'Sawmill', 'aof_industry:sawmill',
     [item('aof_industry:sawmill')], [xp(50)],
     ["Saws a log of any mod's wood into 6 planks and some Sawdust."]),
    ('pump', 'Pump', 'aof_industry:pump',
     [item('aof_industry:pump')], [xp(60)],
     ['Draws water, lava and other liquids from the world into a tank or Fluid Pipe. A 2x2 pool of water never runs out.']),
    ('sprinkler', 'Sprinkler', 'aof_industry:sprinkler',
     [item('aof_industry:sprinkler')], [xp(60)],
     ['Waters a 9x9 area so crops grow faster. It takes water from a tank or a Pump, and needs no turning.']),
    ('farmhand', 'Farm Machines', 'aof_industry:harvester',
     [adv('aof_industry:quests/farm_machine')], [crate('rare'), xp(80)],
     ['The Harvester picks and replants crops, the Tree Feller cuts and replants trees, and the Rancher shears, milks and gathers. Make any one of them.']),
])
ch.row('gear', 'diamond_pick', (2.2, -14.4), step=R, entries=[
    ('belt', 'Tool Belt', 'aof_industry:tool_belt',
     [item('aof_industry:tool_belt')], [xp(60)],
     ["Made on the Artificer's Anvil. It's worn on your belt and holds 6 items; press the Tool Belt key (G) for the wheel."]),
    ('wand', "Builder's Wand", 'aof_industry:builders_wand',
     [item('aof_industry:builders_wand')], [xp(60)],
     ["Made on the Artificer's Anvil. It places a whole square of blocks against the face you click, from your inventory or your Bins."]),
    ('grapple', 'Grapple Gun', 'aof_industry:grapple_gun',
     [item('aof_industry:grapple_gun')], [crate('rare'), xp(100)],
     ["Made on the Artificer's Anvil. It needs Clockwork, pressed with a shape found in the abandoned workshops of the Overworld."]),
])

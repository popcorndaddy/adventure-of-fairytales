"""The Journey, Chapter II: Iron and Industry. From iron tools to a Nether portal, with the first step into Create
and our Storage and Industry, Tinkers' Construct, Productive Bees and the paraglider."""
from questlib import *

ch = Chapter('j2_iron_and_industry', 'Iron and Industry', numeral='II', group='The Journey', icon='minecraft:diamond_pickaxe',
             subtitle='From iron tools to the Nether.')
ch.section('hub', None, 'gold')
ch.section('goal', 'THE GOAL', 'gold', label_at=(0, -7.1))
ch.section('deep', 'DIGGING DEEPER', 'steel', label_at=(3.0, -2.6))
ch.section('machines', 'MACHINES', 'amber', label_at=(-4.2, -2.3))
ch.section('forge', 'THE FORGE', 'crimson', label_at=(3.9, -1.1))
ch.section('path', 'YOUR PATH', 'violet', label_at=(-2.9, 2.6))
ch.section('wild', 'BEES AND THE SKY', 'green', label_at=(4.9, 3.0))

ch.q('hub', 'Iron Tools', 'minecraft:iron_pickaxe', at=(0, 0), section='hub', shape='gear', size=2.0, deps=['j1_first_days/iron'],
     tasks=[item('minecraft:iron_pickaxe')], rewards=[crate('common'), give('minecraft:torch', 32)],
     subtitle='Chapter II',
     desc=['An iron pickaxe mines diamonds, gold, redstone and emeralds.',
           '',
           'This chapter takes you to the Nether, and opens the first machines, the forge, bees and the paraglider '
           'along the way.'])

# ---- straight up to the goal
ch.q('diamonds', 'Diamonds', 'minecraft:diamond', at=(0, -1.8), section='deep', deps=['hub'],
     tasks=[item('minecraft:diamond', 3)], rewards=[xp(50)],
     desc=['Diamonds are most common deep underground, near the bottom of the world. Look around lava lakes and in '
           'deepslate caves.'])
ch.q('diamond_pick', 'Diamond Pickaxe', 'minecraft:diamond_pickaxe', at=(0, -3.3), section='deep', deps=['diamonds'],
     tasks=[item('minecraft:diamond_pickaxe')], rewards=[give('minecraft:water_bucket'), xp(60)],
     desc=['Only a diamond pickaxe or better can mine obsidian.'])
ch.q('portal', 'A Gate of Fire', 'minecraft:obsidian', at=(0, -5.2), section='goal', deps=['diamond_pick'], shape='hexagon', size=1.7,
     tasks=[item('minecraft:obsidian', 10), item('minecraft:flint_and_steel')], rewards=[crate('rare'), progress(80), xp(150)],
     subtitle='Chapter goal',
     desc=['Ten obsidian make a Nether portal frame, four wide and five tall. Light it with flint and steel.',
           '',
           'Water poured over a lava pool turns its source blocks to obsidian.',
           '',
           'Completing this opens Chapter III, Into the Nether, and the chapters for machines, the forge, bees and '
           'far horizons.'])

# ---- machines: Create and our Storage and Industry, each forking from the hub
ch.q('alloy', 'Andesite Alloy', 'create:andesite_alloy', at=(-2.6, -1.0), section='machines', deps=['hub'],
     tasks=[item('create:andesite_alloy', 8)], rewards=[give('create:shaft', 8), xp(40)],
     desc=['Andesite alloy is the base of Create: shafts, cogwheels and most of the early machines are made from it.'])
ch.q('smelter', 'Hearth Smelter', 'aof_industry:hearth_smelter', at=(-2.6, 1.0), section='machines', deps=['hub'],
     tasks=[item('aof_industry:hearth_smelter')], rewards=[give('minecraft:coal', 16), xp(40)],
     desc=['The Hearth Smelter is the first machine of Storage and Industry. It smelts ore faster than a furnace and '
           'gets more out of it.'])

# ---- the forge: Tinkers' Construct, a straight line
ch.q('part_builder', 'Part Builder', 'tconstruct:part_builder', at=(2.6, 0), section='forge', deps=['hub'],
     tasks=[item('tconstruct:part_builder'), item('tconstruct:pattern', 4)], rewards=[give('tconstruct:pattern', 8), xp(40)],
     desc=['Tinkers\' Construct tools are built from parts. The Part Builder carves tool parts from wood, stone and '
           'other materials using patterns.'])
ch.q('tinker_station', 'Tinker Station', 'tconstruct:tinker_station', at=(4.4, 0), section='forge', deps=['part_builder'],
     tasks=[item('tconstruct:tinker_station')], rewards=[give('tconstruct:grout', 16), xp(50)],
     desc=['The Tinker Station puts parts together into tools and repairs them. Later, the smeltery casts parts from '
           'molten metal.'])

# ---- your path
ch.q('second', 'Second Ability', 'aof_buddies:emblem_rogue', at=(0, 2.6), section='path', deps=['hub', 'j1_first_days/rank2'],
     tasks=[adv('aof_buddies:path/second')], rewards=[progress(60), xp(40)],
     desc=['Sneak and press Y to use your second ability. Each path\'s second ability is listed on the path screen '
           '(Alt+V).'])
ch.q('rank3', 'Rank III', 'aof_buddies:emblem_farmer', at=(0, 4.1), section='path', deps=['second'],
     tasks=[adv('aof_buddies:path/rank_3')], rewards=[crate('rare')],
     desc=['At Rank III your signature ability becomes stronger.'])

# ---- bees and the sky
ch.q('bee_cage', 'Bee Cage', 'productivebees:bee_cage', at=(2.6, 1.9), section='wild', deps=['hub'],
     tasks=[item('productivebees:bee_cage')], rewards=[give('productivebees:honey_treat', 4), xp(40)],
     desc=['A bee cage catches a bee to carry home. Productive Bees has bees for almost every resource, bred from the '
           'ones you find in the wild.'])
ch.q('glider', 'Paraglider', 'paraglider:paraglider', at=(1.6, 3.8), section='wild', deps=['hub'],
     tasks=[item('paraglider:paraglider')], rewards=[xp(50)],
     desc=['The paraglider lets you glide from any height. Stamina sets how long you can stay in the air.'])

CHAPTER = ch

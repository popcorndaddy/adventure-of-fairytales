"""The Journey, Chapter I: First Days. From the first crafting table to iron, choosing a path on the way, with the
first step into the storage, travel and cooking mods that the next chapters build on."""
from questlib import *

ch = Chapter('j1_first_days', 'First Days', numeral='I', group='The Journey', icon='minecraft:iron_ingot',
             subtitle='From your first crafting table to iron.')
ch.section('hub', None, 'gold')
ch.section('goal', 'THE GOAL', 'gold', label_at=(0, -7.3))
ch.section('tools', 'TOOLS', 'steel', label_at=(-5.0, -4.9))
ch.section('path', 'YOUR PATH', 'violet', label_at=(-3.4, 3.0))
ch.section('home', 'HOME AND TRAVEL', 'amber', label_at=(4.8, -3.3))
ch.section('food', 'COOKING', 'green', label_at=(4.3, 3.3))

ch.q('hub', 'Welcome to Fairytale', 'minecraft:writable_book', at=(0, 0), section='hub', shape='gear', size=2.0,
     tasks=[check()], rewards=[crate('common')],
     subtitle='Start here',
     desc=['This questbook follows the pack from your first night to the End.',
           '',
           'The Journey chapters are the main path. Each one ends with a goal that opens the next chapter and the '
           'chapters for the mods you are ready for. Quests give reward crates, items and progress for your path.',
           '',
           'Tick this quest to begin.'])

# ---- tools, up to iron
ch.q('table', 'A Crafting Table', 'minecraft:crafting_table', at=(-2.3, -0.7), section='tools', deps=['hub'],
     tasks=[item('minecraft:crafting_table')], rewards=[give('minecraft:oak_log', 8), xp(20)],
     desc=['Most recipes need the full 3x3 grid of a crafting table.'])
ch.q('wood_pick', 'Wooden Pickaxe', 'minecraft:wooden_pickaxe', at=(-3.8, -2.0), section='tools', deps=['table'],
     tasks=[item('minecraft:wooden_pickaxe')], rewards=[xp(20)],
     desc=['A wooden pickaxe mines stone. Get a stack of cobblestone for better tools and a furnace.'])
ch.q('stone_pick', 'Stone Tools', 'minecraft:stone_pickaxe', at=(-3.8, -3.9), section='tools', deps=['wood_pick'],
     tasks=[item('minecraft:stone_pickaxe'), item('minecraft:stone_axe')], rewards=[give('minecraft:coal', 8), xp(25)],
     desc=['A stone pickaxe can mine iron ore. Iron shows up in any cave and in stone near the surface.'])
ch.q('furnace', 'A Furnace', 'minecraft:furnace', at=(-2.3, -5.2), section='tools', deps=['stone_pick'],
     tasks=[item('minecraft:furnace')], rewards=[give('minecraft:coal', 16), xp(25)],
     desc=['A furnace smelts raw ore into ingots and cooks food. Coal or charcoal keeps it burning.'])
ch.q('iron', 'The Iron Age', 'minecraft:iron_ingot', at=(0, -6.0), section='goal', deps=['furnace'], shape='hexagon', size=1.7,
     tasks=[item('minecraft:iron_ingot', 16)], rewards=[crate('rare'), progress(60), xp(100)],
     subtitle='Chapter goal',
     desc=['Iron makes better tools, armour, buckets and nearly every machine in the pack.',
           '',
           'Completing this opens Chapter II, Iron and Industry, and the chapters for cooking, storage and the wild.'])

# ---- your path
ch.q('path', 'Choose Your Path', 'aof_buddies:emblem_knight', at=(0, 2.8), section='path', deps=['hub'], shape='hexagon', size=1.5,
     tasks=[adv('aof_buddies:path/chosen')], rewards=[crate('common')],
     desc=['Pick one of seven paths. Each one makes you better at some things and worse at others, and gives you two '
           'abilities.',
           '',
           'Type /class to open the path screen if it has closed.'])
ch.q('ability', 'Signature Ability', 'aof_buddies:emblem_ranger', at=(-1.8, 4.0), section='path', deps=['path'],
     tasks=[adv('aof_buddies:path/ability')], rewards=[progress(40), xp(25)],
     desc=['Press Y to use your path\'s signature ability. When it is ready again you will hear a chime.'])
ch.q('rank2', 'Rank II', 'aof_buddies:emblem_mage', at=(1.8, 4.0), section='path', deps=['path'],
     tasks=[adv('aof_buddies:path/rank_2')], rewards=[crate('rare')],
     desc=['Your path earns rank as you do its work. Rank II unlocks your second ability: sneak and press Y.',
           '',
           'Press Alt+V or use the tab on your inventory to see your rank.'])

# ---- home and travel: the first step into the mods the next chapters build on
ch.q('backpack', 'A Backpack', 'sophisticatedbackpacks:backpack', at=(2.4, -1.1), section='home', deps=['hub'],
     tasks=[item('sophisticatedbackpacks:backpack')], rewards=[give('minecraft:leather', 8), xp(25)],
     desc=['A backpack carries a chest\'s worth of items. It takes upgrades later, from more space to auto-pickup.'])
ch.q('waystone', 'A Waystone', 'waystones:waystone', at=(4.2, -2.2), section='home', deps=['backpack'],
     tasks=[item('waystones:waystone')], rewards=[give('waystones:warp_stone'), xp(40)],
     desc=['Place a waystone at home. Waystones you have activated let you travel back to them from any other.'])
ch.q('horn', 'Courier\'s Horn', 'aof_buddies:courier_horn', at=(4.4, -0.3), section='home', deps=['backpack'],
     tasks=[item('aof_buddies:courier_horn')], rewards=[xp(40)],
     desc=['Blow the horn to call Bramble, the bunny courier. He brings your letters and turns in finished Realm '
           'quests for you.'])

# ---- cooking: the first step into Farmer's Delight
ch.q('knife', 'Flint Knife', 'farmersdelight:flint_knife', at=(2.4, 1.1), section='food', deps=['hub'],
     tasks=[item('farmersdelight:flint_knife')], rewards=[xp(20)],
     desc=['A knife cuts food on a cutting board and gets extra drops from grass and animals.'])
ch.q('pot', 'Cooking Pot', 'farmersdelight:cooking_pot', at=(4.2, 2.2), section='food', deps=['knife'],
     tasks=[item('farmersdelight:cooking_pot')], rewards=[give('minecraft:bowl', 8), xp(40)],
     desc=['A cooking pot over a heat source makes soups, stews and meals that feed far better than raw food.'])

CHAPTER = ch

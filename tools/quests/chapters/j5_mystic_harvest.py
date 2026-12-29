"""The Mystic Harvest: Mystical Agriculture one essence tier at a time, up the middle, with the altar and machines beside it."""
from questlib import *

MA, MG = 'mysticalagriculture:', 'mysticalagradditions:'
ch = Chapter('42_the_mystic_harvest', 'The Mystic Harvest', numeral=None, group='Bees and the Mystic Harvest', icon=MA + 'infusion_altar',
             subtitle='Grow your resources, one essence tier at a time.')
for k, lab, col in [('hub', None, 'green'), ('main', None, 'gold'), ('goal', None, 'gold'), ('altar', 'THE INFUSION ALTAR', 'violet'),
                    ('seeds', 'SEEDS', 'green'), ('machines', 'MACHINES', 'steel'), ('awaken', 'AWAKENING', 'crimson')]:
    ch.section(k, lab, col)
L, R = (-1.8, 0), (1.8, 0)

ch.q('inferium', 'Inferium', MA + 'inferium_essence', at=(0, 0), section='hub', shape='gear', size=2.0,
     tasks=[item(MA + 'inferium_essence', 16)], rewards=[give('minecraft:iron_ingot', 8), xp(60)], subtitle='The Mystic Harvest',
     desc=['Mystical Agriculture grows resources as crops. Everything in it starts with Inferium Essence, from Inferium '
           'Ore. Mobs sometimes drop it too.'])
ch.row('altar', 'inferium', (-2.4, 0), step=L, entries=[
    ('prosperity', 'Prosperity Shards', MA + 'prosperity_shard', [item(MA + 'prosperity_shard', 8)], [give('minecraft:gold_ingot', 6), xp(60)],
     ['Prosperity Shards come from Prosperity Ore.']),
    ('altar', 'The Infusion Altar', MA + 'infusion_altar', [item(MA + 'infusion_altar')], [give('create:brass_ingot', 8), xp(120)],
     ['Seeds are made on the Infusion Altar. It is built with brass from Create.']),
    ('pedestals', 'Eight Pedestals', MA + 'infusion_pedestal', [item(MA + 'infusion_pedestal', 8)], [crate('common'), xp(100)],
     ['The altar needs eight Infusion Pedestals around it. Place the altar and it shows where they go.']),
])
ch.row('seeds', 'pedestals', (2.4, 0), step=R, entries=[
    ('inferium_seeds', 'Inferium Seeds', MA + 'inferium_seeds', [item(MA + 'inferium_seeds')], [give('minecraft:bone_meal', 32), xp(100)],
     ['Your first essence crop. Crops only drop a second seed on Essence Farmland, and more often on farmland of their own '
      'tier.']),
    ('seed_base', 'Prosperity Seed Base', MA + 'prosperity_seed_base', [item(MA + 'prosperity_seed_base')], [give('minecraft:wheat_seeds', 16), xp(100)],
     ['Every resource seed starts from a Prosperity Seed Base. Each one needs a mandrake root.']),
])
ch.q('crystal', 'Infusion Crystal', MA + 'infusion_crystal', at=(0, -2.4), section='main', deps=['inferium'],
     tasks=[item(MA + 'infusion_crystal')], rewards=[give('minecraft:diamond'), xp(120)],
     desc=['The Infusion Crystal turns each essence tier into the next. It wears out after 500 uses.'])
ch.q('prudentium', 'Prudentium', MA + 'prudentium_essence', at=(0, -4.4), section='main', deps=['crystal'],
     tasks=[item(MA + 'prudentium_essence', 8)], rewards=[give(MA + 'inferium_essence', 16), xp(150)],
     desc=['Mix 4 Inferium Essence with an Infusion Crystal in a Create Mechanical Mixer. The crystal comes back with one '
           'use spent.'])
ch.q('tertium', 'Tertium', MA + 'tertium_essence', at=(0, -6.4), section='main', deps=['prudentium'],
     tasks=[item(MA + 'tertium_essence', 8)], rewards=[give('minecraft:coal_block', 8), xp(200)],
     desc=['Mix 4 Prudentium Essence with an Infusion Crystal.'])
ch.q('imperium', 'Imperium', MA + 'imperium_essence', at=(0, -8.6), section='main', deps=['tertium'], shape='hexagon', size=1.5,
     subtitle='Milestone', tasks=[item(MA + 'imperium_essence', 8)], rewards=[crate('rare'), xp(300)],
     desc=['Mix 4 Tertium Essence with an Infusion Crystal in a heated mixer. Put a lit Blaze Burner under the basin.'])
ch.row('machines', 'tertium', (2.4, -6.4), step=R, entries=[
    ('frame', 'Machine Frame', MA + 'machine_frame', [item(MA + 'machine_frame')], [give('create:brass_casing', 4), xp(150)],
     ["Mystical Agriculture's machines are built from this frame, which is made with a Brass Casing."]),
])
ch.q('master', 'Master Infusion Crystal', MA + 'master_infusion_crystal', at=(0, -10.8), section='main', deps=['imperium'],
     tasks=[item(MA + 'master_infusion_crystal')], rewards=[give('minecraft:experience_bottle', 16), xp(600)],
     desc=['A crystal that never wears out, made with a Nether Star. The last two tiers need it.'])
ch.q('supremium', 'Supremium', MA + 'supremium_essence', at=(0, -12.8), section='main', deps=['master'],
     tasks=[item(MA + 'supremium_essence', 8)], rewards=[give('create:blaze_cake', 4), xp(500)],
     desc=['Mix 4 Imperium Essence with the Master Infusion Crystal in a heated mixer.'])
ch.row('awaken', 'supremium', (-2.4, -17.4), step=L, entries=[
    ('awakening', 'The Awakening Altar', MA + 'awakening_altar', [item(MA + 'awakening_altar')], [crate('epic'), xp(1000)],
     ['The Awakening Altar is built with Ignitium from Ignis. It turns Supremium gear into Awakened Supremium.']),
])
ch.q('insanium', 'Insanium', MG + 'insanium_essence', at=(0, -15.0), section='main', deps=['supremium'],
     tasks=[item(MG + 'insanium_essence', 4)], rewards=[give('minecraft:diamond_block', 2), xp(800)],
     desc=['The last tier. Mix 4 Supremium Essence with the Master Infusion Crystal in a superheated mixer: feed the Blaze '
           'Burner a Blaze Cake.'])
ch.q('insanium_gear', 'Insanium Gear', 'mysticaladaptations:insanium_chestplate', at=(0, -17.4), section='goal',
     deps=['insanium', 'awakening'], shape='hexagon', size=1.8, subtitle='Chapter goal',
     tasks=[item('mysticaladaptations:insanium_chestplate')], rewards=[crate('legendary'), xp(1200)],
     desc=['Insanium Ingots and Insanium Gemstones upgrade a piece of Awakened Supremium gear. It keeps its enchantments, '
           'gems and name.'])

CHAPTER = ch

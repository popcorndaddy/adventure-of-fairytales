"""Storm and Pollen: Mystical Bees, from the first hive to the five elemental sets (rework batches 1 to 10, 28 Dec 2026).
The main path runs up the middle: garden, hybrids, shrine, Hive Altar, dragons. The wild bees, the Nectar Still and the
rare pairings branch off where they become useful, and each set is one row. The Field Guide is the reference for the text."""
from questlib import *

MB, MA = 'mysticalbees:', 'mysticalagriculture:'
ch = Chapter('44_storm_and_pollen', 'Storm and Pollen', numeral=None, group='Bees and the Mystic Harvest', icon=MB + 'bloom_comb',
             subtitle='Mystical Bees, from the first hive to the elemental sets.')
for k, lab, col in [('hub', None, 'gold'), ('main', None, 'gold'), ('goal', None, 'gold'),
                    ('wild', 'WILD BEES', 'green'), ('nether', 'BEES OF THE DEEP', 'crimson'), ('still', 'THE NECTAR STILL', 'teal'),
                    ('pairs', 'RARE COMBINATIONS', 'violet'), ('ancient', 'SEALED IN AMBER', 'stone'), ('wax', 'BEESWAX', 'gold'),
                    ('storm', 'STORMFORGED', 'teal'), ('ember', 'EMBERFORGED', 'crimson'), ('frost', 'FROSTFORGED', 'steel'),
                    ('verdant', 'VERDANTFORGED', 'green'), ('soul', 'SOULFORGED', 'violet')]:
    ch.section(k, lab, col)
L, R = (-1.8, 0), (1.8, 0)

ch.q('hub', 'Bees and Crops', 'productivebees:honey_treat', at=(0, 0), section='hub', shape='gear', size=2.0,
     tasks=[check()], rewards=[give('productivebees:bee_cage', 4), xp(25)], subtitle='Storm and Pollen',
     desc=['Bees that visit a crop twice make it Thriving for 10 minutes. A Thriving crop grows faster, and Mystical '
           'Agriculture crops can drop extra essence. A bee that matches the crop does it in one visit.',
           '',
           'Look for the purple shimmer, or look at a crop with Jade.'])
ch.row('wild', 'hub', (-2.4, 0), step=L, free=True, entries=[
    ('meadow', 'Meadow Bees', MB + 'meadow_comb', [item(MB + 'meadow_comb', 4)], [give('productivebees:honey_treat', 8), xp(80)],
     ['Meadow Nests hang under oak and birch leaves in plains, meadows and flower forests. Catch the bees with a Bee '
      'Cage and let them out near a hive with flowers close by.']),
    ('bloom', 'Bloom Bees', MB + 'bloom_comb', [item(MB + 'bloom_comb')], [xp(80)],
     ['Bloom Nests sit on the grass in flower forests.']),
    ('glow', 'Glow Bees', MB + 'glow_comb', [item(MB + 'glow_comb')], [xp(80)],
     ['Glow Nests hang from the ceilings of lush caves.']),
    ('rime', 'Rime Bees', MB + 'rime_comb', [item(MB + 'rime_comb')], [xp(80)],
     ['Rime Nests sit on snow and ice in snowy slopes, ice spikes and frozen peaks.']),
    ('gale', 'Gale Bees', MB + 'gale_comb', [item(MB + 'gale_comb')], [xp(80)],
     ['Gale Nests sit on bare stone in windswept hills and stony peaks.']),
])
ch.row('nether', 'hub', (2.4, 0), step=R, free=True, entries=[
    ('cinder', 'Cinder Bees', MB + 'cinder_comb', [item(MB + 'cinder_comb')], [xp(100)],
     ['Cinder Nests sit on netherrack and basalt in nether wastes and basalt deltas.']),
    ('grave', 'Grave Bees', MB + 'grave_comb', [item(MB + 'grave_comb')], [xp(100)],
     ['Grave Nests sit on soul soil in soul sand valleys.']),
    ('moon', 'Moon Bees', MB + 'moon_comb', [item(MB + 'moon_comb')], [xp(100)],
     ['Moon Nests are geodes high on mountain peaks and slopes, from Y 120 up. Their bees only come out at night.']),
    ('echo', 'Echo Bees', MB + 'echo_comb', [item(MB + 'echo_comb')], [xp(120)],
     ['Echo Nests sit on sculk in the deep dark.']),
])
ch.q('bloom_pollen', 'Bloom Pollen', MB + 'bloom_pollen', at=(0, -2.4), section='main', deps=['hub'],
     tasks=[item(MB + 'bloom_pollen', 4)], rewards=[give(MA + 'inferium_essence', 32), xp(80)],
     desc=['Harvest crops that your bees have pollinated and some will drop Bloom Pollen. Keep a hive within 6 blocks of '
           'the crops.'])
ch.q('post', 'The Garden Post', MB + 'garden_post', at=(0, -4.4), section='main', deps=['bloom_pollen'],
     tasks=[item(MB + 'garden_post')], rewards=[give('minecraft:copper_block', 4), xp(100)],
     desc=['A Garden Post holds charms, such as a Honeycomb Wreath, that help every crop within 3 blocks. Charms on a '
           'post never wear out.'])
ch.q('honeybloom', 'Honeybloom', MA + 'honeybloom_seeds', at=(0, -6.4), section='main', deps=['post'], shape='hexagon', size=1.5,
     subtitle='Milestone', tasks=[item(MA + 'honeybloom_seeds')], rewards=[crate('rare'), xp(150)],
     desc=['Honeybloom is the first hybrid crop. Its seeds are made on the Infusion Altar: a Prosperity Seed Base in the '
           'middle, Prudentium Essence, Inferium Essence and Bloom Pollen around it.',
           '',
           'JEI shows the exact recipe for every hybrid.'])
ch.row('wax', 'post', (-2.4, -4.4), step=L, entries=[
    ('beeswax', 'Beeswax Blocks', MB + 'smooth_beeswax', [item(MB + 'smooth_beeswax', 8)], [give('minecraft:honeycomb', 8), xp(60)],
     ['Wax from your bees makes building blocks in several colors, with bricks, tiles, stairs and slabs.']),
    ('candle', 'Glow Wax Candle', MB + 'glow_wax_candle', [item(MB + 'glow_wax_candle')], [xp(60)],
     ['A Glow Wax Candle is always lit and keeps glowing underwater. Use an empty hand to turn it off and on.']),
])
ch.row('still', 'post', (2.4, -4.4), step=R, entries=[
    ('nectar_still', 'The Nectar Still', MB + 'nectar_still', [item(MB + 'nectar_still')], [give('minecraft:honey_bottle', 4), xp(120)],
     ['The Nectar Still brews honey and an essence into tonics. Pour in a Honey Bottle, add an essence and wait about 20 '
      'seconds. Take the 3 tonics out with Glass Bottles.']),
    ('tonic', 'A First Tonic', MB + 'tonic', [item(MB + 'tonic')], [give('minecraft:glass_bottle', 6), xp(100)],
     ['The essence decides the tonic: Storm Essence for speed, Ember Essence for fire resistance, and more. The Field '
      'Guide lists them all.']),
    ('splash', 'Splash Tonics', MB + 'splash_tonic', [item(MB + 'splash_tonic')], [give('minecraft:gunpowder', 8), xp(120)],
     ['Add Gunpowder before the essence and the whole batch comes out as Splash Tonics, which you throw.']),
    ('mead', 'Mead', MB + 'mead', [item(MB + 'mead')], [xp(120)],
     ['Fill a Mead Keg with honey bottles and as much water. After 5 minutes it holds that many bottles of Mead.']),
])
ch.q('sets_seed', 'Set Hybrids', MA + 'stormbloom_seeds', at=(0, -8.8), section='main', deps=['honeybloom'],
     tasks=[item(MA + 'stormbloom_seeds')], rewards=[give(MA + 'imperium_essence', 8), xp(200)],
     desc=['Each armor set has its own hybrid crop, made on the Infusion Altar with Imperium Essence and the essence of two '
           'crops. Stormbloom comes from Air and Redstone.',
           '',
           'The others are Cinderbloom, Rimebloom, Mossbloom and Duskshade. Grow the one for the set you want.'])
ch.row('pairs', 'honeybloom', (-2.4, -6.4), step=L, free=True, entries=[
    ('steam', 'A Steam Garden', MB + 'mist_pollen', [item(MB + 'mist_pollen', 4)], [give(MA + 'prudentium_essence', 16), xp(200)],
     ['Put a water cauldron on a lit campfire within 5 blocks of a hot hive and a cold hive. Their bees bring home Mist '
      'Pollen, which a Mister uses to keep crops Thriving.']),
    ('ghost', 'Moonlit Graveyard', MB + 'ghost_comb', [item(MB + 'ghost_comb')], [give(MA + 'soulium_dust', 8), xp(250)],
     ['Keep a Grave Bee hive and a Moon Bee hive within 8 blocks of each other. At night they can bring home Ghost Comb.']),
    ('hush', 'The Silent Grove', MB + 'hush_comb', [item(MB + 'hush_comb')], [give('minecraft:sculk_sensor', 2), xp(250)],
     ['Keep an Echo Bee hive and a Moon Bee hive within 8 blocks of each other, with no other hive that close. They bring '
      'home Hush Comb.']),
])
ch.row('ancient', 'honeybloom', (2.4, -6.4), step=R, entries=[
    ('amber', 'Ancient Amber', MB + 'ancient_amber', [item(MB + 'ancient_amber')], [give('minecraft:honeycomb', 6), xp(200)],
     ['Brush suspicious sand and gravel in desert temples, desert wells and trail ruins. Now and then you find a bee '
      'sealed in amber.']),
    ('ancient_bee', 'The Ancient Bee', MB + 'ancient_comb', [item(MB + 'ancient_comb')], [crate('rare'), xp(300)],
     ['Ancient Amber on the Infusion Altar gives a Bee Cage with an Ancient Bee inside. Keep a Moon Bee hive within 8 '
      'blocks so it works at full speed.']),
    ('notes', "Beekeeper's Notes", MB + 'field_notes', [item(MB + 'field_notes')], [give('minecraft:emerald', 3), xp(150)],
     ["Pages from an old beekeeper's notebook turn up in dungeon and ruin chests. Use one to add it to the Field Guide."],
     {'deps': ['amber']}),
])
ch.q('shrine', 'The Bee Shrine', MB + 'shrine_core', at=(0, -11.0), section='main', deps=['sets_seed'], shape='hexagon', size=1.5,
     subtitle='Milestone', tasks=[item(MB + 'shrine_core'), item(MB + 'shrine_crystal', 4)], rewards=[crate('epic'), xp(300)],
     desc=['The Bee Shrine turns wild bees into the five elemental bees. Hold the Shrine Core to see where every block '
           'goes, or use the eye button in the Field Guide.',
           '',
           'It needs Ancient Wax, so find some Ancient Amber first.'])
ch.q('ritual', 'The Thunder Ritual', MB + 'thunder_comb', at=(0, -13.2), section='main', deps=['shrine'],
     tasks=[item(MB + 'thunder_comb')], rewards=[give('productivebees:honey_treat', 16), xp(300)],
     desc=['Put a caged Gale Bee and 2 Nursery Wax in the core, fill the four bowls, then use an empty hand on the core. '
           'The Gale Bee becomes a Thunder Bee.',
           '',
           'The Ember, Frost, Grove and Wraith rituals work the same way with their own bee, essence, rune and pillars.'])
ch.q('crown', 'The Crown Crop', MA + 'crownflower_seeds', at=(0, -15.4), section='main', deps=['ritual'],
     tasks=[item(MA + 'crownflower_seeds')], rewards=[give(MA + 'supremium_essence', 8), xp(400)],
     desc=["Honeybloom Essence and any set hybrid's essence around Supremium make the Crown seeds. Crown Essence goes into "
           'every set ingot.'])
ch.q('hive_altar', 'Eight at Once', MB + 'hive_altar_core', at=(0, -17.6), section='main', deps=['crown'], shape='hexagon', size=1.5,
     subtitle='Milestone', tasks=[item(MB + 'hive_altar_core')], rewards=[crate('epic'), xp(500)],
     desc=['A Hive Altar Core turns a finished Infusion Altar into a Hive Altar, which runs up to 8 of one infusion at '
           'once. A full armor set takes 32 ingots, so build it early.'])

SETS = [
    ('storm', 'Stormforged', 'stormforged', 'Storm Essence and Charged Pollen', "Lightning Dragon's", 'storm_essence',
     'Kills fill your Charge. With the full set, press jump again in the air to Storm Dash.',
     ('thunderstrike_hammer', 'Thunderstrike Hammer', 'A full swing chains lightning to more mobs. At full Charge, crouch and strike the ground to slam everything around you.'),
     ('stormforged_shield', 'The Bulwark', 'A block at full Charge throws attackers back.')),
    ('ember', 'Emberforged', 'emberforged', 'Ember Essence and Smoulder Pollen', "Fire Dragon's", 'ember_essence',
     'Kills fill your Heat. When it is full, your next hit sets off a Flashpoint.',
     ('ember_axe', 'Ember Greataxe', 'Every hit sets the target on fire. Hold right-click to wind up, then let go to spin.'),
     ('hearth_shield', 'Hearth Shield', 'Blocking a hit sets the attacker on fire.')),
    ('frost', 'Frostforged', 'frostforged', 'Frost Essence and Hoarfrost Pollen', "Ice Dragon's", 'frost_essence',
     'Kills fill your Frost, and three hits of Chill freeze a mob.',
     ('frost_chakram', 'Frost Chakram', 'Right-click to throw it through every mob in its path and back.'),
     ('glacier_ward', 'Glacier Ward', 'A block at full Frost freezes every mob close to you.')),
    ('verdant', 'Verdantforged', 'verdantforged', 'Verdant Essence and Moss Pollen', "Thorn Dragon's", 'verdant_essence',
     'Kills fill your Bloom. The full set slowly heals you and players near you.',
     ('thornfang_daggers', 'Thornfang Daggers', 'Very fast with a short reach. Every fourth hit roots the target.'),
     ('bramble_ward', 'Bramble Ward', 'A block at full Bloom heals you.')),
    ('soul', 'Soulforged', 'soulforged', 'Soul Essence and Dusk Pollen', "Umbral Dragon's", 'soul_essence',
     'Kills fill your Souls. When they are full, ghost bees fight beside you.',
     ('soul_scythe', 'Soul Scythe', 'A full swing cuts every hostile mob in front of you and heals you for each one.'),
     ('bone_ward', 'Bone Ward', 'Five Soulforged Ingots and Nursery Wax make a shield that gathers Souls as you block.')),
]
SPOTS = [(-2.6, -15.4, L), (2.6, -15.4, R), (-2.6, -17.6, L), (2.6, -17.6, R), (-2.6, -13.2, L)]
for (key, name, pre, ring, dragon, ess, gauge, (wid, wname, wdesc), (sid, sname, sdesc)), (x, y, step) in zip(SETS, SPOTS):
    ch.row(key, 'crown', (x, y), step=step, entries=[
        (key + '_ingot', f'{name} Ingot', f'{MB}{pre}_ingot', [item(f'{MB}{pre}_ingot')], [give('minecraft:netherite_scrap', 2), xp(400)],
         [f'A Netherite Ingot on the Infusion Altar, with Insanium Ingots, Crown Essence, {ring} around it.']),
        (key + '_armor', f'{name} Armor', f'{MB}{pre}_chestplate', [item(f'{MB}{pre}_chestplate')], [give(f'{MB}{pre}_ingot', 2), xp(800)],
         [f'Each piece is the {dragon} scale armor of that kind with 8 ingots around it. {gauge}'], {'shape': 'hexagon', 'size': 1.3}),
        (key + '_weapon', wname, MB + wid, [item(MB + wid)], [give(MB + ess, 4), xp(500)], [wdesc]),
        (key + '_shield', sname, MB + sid, [item(MB + sid)], [give(MB + ess, 4), xp(400)], [sdesc], {'deps': [key + '_armor']}),
    ])
ch.q('dragon_nest', 'Dragon Bees', MB + 'fire_seeker_bee', at=(0, -19.8), section='main', deps=['hive_altar'],
     tasks=[item(MB + 'fire_dragon_comb')], rewards=[crate('epic'), xp(500)],
     desc=['A sleeping stage 5 dragon has a Dragon Bee Nest a few blocks away. A Seeker Bee flies toward the nearest one. '
           'The Dragon rituals at the Bee Shrine make these bees too.',
           '',
           'Collect a comb from Fire Dragon Bees.'])
ch.q('template', 'Dragon Upgrade', MB + 'fire_dragon_upgrade_smithing_template', at=(0, -22.0), section='goal', deps=['dragon_nest'],
     shape='hexagon', size=1.8, subtitle='Chapter goal', tasks=[item(MB + 'fire_dragon_upgrade_smithing_template')],
     rewards=[crate('legendary'), xp(1000)],
     desc=["Dragon hoards can hold that dragon's Upgrade Template. At a smithing table, the template and a dragonsteel ingot "
           'upgrade a set piece: more gauge from every kill, and less damage from that dragon\'s breath.'])

CHAPTER = ch

"""Chapter II: Into the Nether. From the first step through the portal to the Wither and a beacon, with the magic
mods, brass-age Create, the late Storage and Industry chapters, nether metals and netherite gear beside it."""
from questlib import *

ch = Chapter('j2_into_the_nether', 'Into the Nether', numeral='II', group='The Journey', icon='minecraft:netherrack',
             subtitle='Blaze, netherite and the first magic.')
for k, lab, col in [('hub', None, 'crimson'), ('main', None, 'gold'), ('goal', None, 'gold'), ('path', 'YOUR PATH', 'violet'),
                    ('irons', 'IRON\'S SPELLS', 'sky'), ('ars', 'ARS NOUVEAU', 'teal'), ('create', 'CREATE: BRASS', 'amber'),
                    ('forbidden', 'FORBIDDEN AND ARCANUS', 'violet'), ('hex', 'HEXEREI', 'green'),
                    ('apoth', 'APOTHEOSIS', 'gold'), ('arcane', 'THE ARCANE WORKSHOP', 'violet'),
                    ('tinkers', 'NETHER METALS', 'crimson'), ('netherite', 'ADVANCED NETHERITE', 'stone'),
                    ('storage', 'BACKPACKS AND ENDER STORAGE', 'teal')]:
    ch.section(k, lab, col, label_at=(-2.9, 2.6) if k == 'path' else None)

ch.q('hub', 'Into the Nether', 'minecraft:netherrack', at=(0, 0), section='hub', shape='gear', size=2.0,
     tasks=[dim('minecraft:the_nether')], rewards=[crate('common'), give('minecraft:golden_carrot', 8)],
     subtitle='Chapter II',
     desc=['The Nether is hot, dangerous and full of things you need: blaze rods, nether wart, quartz and ancient '
           'debris.',
           '',
           'Bring a stack of blocks, food and a way back. Beds and respawn anchors work differently here: a bed '
           'explodes.'])
ch.q('blaze', 'Rods of Fire', 'minecraft:blaze_rod', at=(0, -2.4), section='main', deps=['hub'],
     tasks=[item('minecraft:blaze_rod', 6)], rewards=[give('minecraft:snowball', 16), xp(80)],
     desc=['Blazes spawn in Nether fortresses. Their rods make brewing stands, Blaze Burners and Eyes of Ender.'])
ch.q('brewing', 'Brewing', 'minecraft:brewing_stand', at=(0, -4.8), section='main', deps=['blaze'],
     tasks=[item('minecraft:brewing_stand'), item('minecraft:nether_wart', 8)], rewards=[give('minecraft:glass_bottle', 6), xp(60)],
     desc=['Nether wart grows on soul sand and is the base of almost every potion. Blaze powder fuels the brewing '
           'stand.'])
ch.q('debris', 'Ancient Debris', 'minecraft:ancient_debris', at=(0, -7.2), section='main', deps=['brewing'], shape='hexagon', size=1.5,
     tasks=[item('minecraft:ancient_debris', 4)], rewards=[crate('rare'), xp(100)], subtitle='Milestone',
     desc=['Ancient debris hides low in the Nether, around Y 15. It does not burn in lava and resists explosions, so '
           'beds or TNT can open up large areas to search.'])
ch.q('netherite', 'Netherite', 'minecraft:netherite_ingot', at=(0, -9.6), section='main', deps=['debris'],
     tasks=[item('minecraft:netherite_ingot'), item('minecraft:netherite_upgrade_smithing_template')], rewards=[xp(120)],
     desc=['Four netherite scrap and four gold make a netherite ingot. Upgrade diamond gear at a smithing table with an '
           'ingot and a smithing template, found in bastions.'])
ch.q('skulls', 'Skulls of the Damned', 'minecraft:wither_skeleton_skull', at=(0, -12.0), section='main', deps=['netherite'],
     tasks=[item('minecraft:wither_skeleton_skull', 3), item('minecraft:soul_sand', 4)], rewards=[give('minecraft:golden_apple', 2), xp(100)],
     desc=['Wither skeletons in fortresses sometimes drop their skulls. Three skulls on a T of soul sand summon the '
           'Wither.',
           '',
           'Summon it far from home, or deep underground where it cannot fly away.'])
ch.q('wither', 'The Wither', 'minecraft:nether_star', at=(0, -13.4), section='main', deps=['skulls'],
     tasks=[kill('minecraft:wither')], rewards=[crate('epic'), progress(150), xp(300)],
     desc=['The Wither fires exploding skulls and gains armor against arrows at half health. Smite, milk for the '
           'wither effect, and a strong sword help.'])
ch.q('beacon', 'A Beacon', 'minecraft:beacon', at=(0, -15.2), section='goal', deps=['wither'], shape='hexagon', size=1.8,
     tasks=[item('minecraft:beacon')], rewards=[crate('epic'), give('minecraft:iron_block', 9), xp(200)], subtitle='Chapter goal',
     desc=['A beacon on a pyramid of iron, gold, emerald, diamond or netherite blocks gives everyone nearby a lasting '
           'effect, such as Haste or Speed.',
           '',
           'Chapter III, Legends of the Deep, takes you to other realms and the great beasts of the world.'])

ch.q('rank4', 'Rank IV', 'aof_buddies:emblem_miner', at=(0, 2.6), section='path', deps=['hub'], shape='hexagon', size=1.4,
     tasks=[adv('aof_buddies:path/rank_4')], rewards=[crate('rare'), xp(100)],
     desc=['Rank IV makes your path\'s mastery stronger. Check the path screen (Alt+V) for what changed.'])

L, R = (-1.8, 0), (1.8, 0)

# ---- beside the hub: the two big magic mods
ch.row('irons', 'hub', (-2.2, 0), step=L, entries=[
    ('inscription', 'The Inscription Table', 'irons_spellbooks:inscription_table', [item('irons_spellbooks:inscription_table')], [xp(40)],
     ['Iron\'s Spells and Spellbooks: the inscription table writes spell scrolls into a spell book. A spell in a book '
      'can be cast again and again with mana.']),
    ('spellbook', 'A Spell Book', 'irons_spellbooks:iron_spell_book', [item('irons_spellbooks:iron_spell_book')], [xp(50)],
     ['Better spell books hold more spells. Press R to cast the selected spell, and hold the key to choose another.']),
    ('essence', 'Arcane Essence', 'irons_spellbooks:arcane_essence', [item('irons_spellbooks:arcane_essence', 8)], [xp(40)],
     ['Arcane essence comes from old scrolls and magic loot. It goes into inks, runes and magic gear.']),
    ('scroll_forge', 'The Scroll Forge', 'irons_spellbooks:scroll_forge', [item('irons_spellbooks:scroll_forge'), item('irons_spellbooks:common_ink')],
     [xp(60)],
     ['The scroll forge makes scrolls of any spell you have seen. Better ink makes a higher level scroll.']),
    ('cauldron', 'The Alchemist Cauldron', 'irons_spellbooks:alchemist_cauldron', [item('irons_spellbooks:alchemist_cauldron')], [xp(50)],
     ['Over a fire, the alchemist cauldron brews inks and breaks unwanted scrolls back down into essence.']),
    ('arcane_anvil', 'The Arcane Anvil', 'irons_spellbooks:arcane_anvil', [item('irons_spellbooks:arcane_anvil')], [crate('rare'), xp(80)],
     ['The arcane anvil upgrades magic armor and puts a spell onto a weapon or a ring.']),
])
ch.row('ars', 'hub', (2.2, 0), step=R, entries=[
    ('notebook', 'The Worn Notebook', 'ars_nouveau:worn_notebook', [item('ars_nouveau:worn_notebook')], [xp(20)],
     ['Ars Nouveau lets you build your own spells from glyphs. The worn notebook is its guide.']),
    ('novice', 'A Novice Spell Book', 'ars_nouveau:novice_spell_book', [item('ars_nouveau:novice_spell_book')], [xp(40)],
     ['The novice book comes with a few glyphs. Combine a form (how the spell travels) with effects (what it does).']),
    ('source_jar', 'Source', 'ars_nouveau:source_jar', [item('ars_nouveau:source_jar'), item('ars_nouveau:volcanic_sourcelink')], [xp(50)],
     ['Source is the power behind Ars machines. Sourcelinks make it (the volcanic one burns fuel) and jars store it.']),
    ('imbuement', 'The Imbuement Chamber', 'ars_nouveau:imbuement_chamber', [item('ars_nouveau:imbuement_chamber'), item('ars_nouveau:source_gem', 4)],
     [xp(50)],
     ['The imbuement chamber fills lapis or amethyst with source, making source gems.']),
    ('scribe', 'The Scribe\'s Table', 'ars_nouveau:scribes_table', [item('ars_nouveau:scribes_table')], [xp(50)],
     ['The scribe\'s table makes new glyphs to add to your spell book.']),
    ('apparatus', 'The Enchanting Apparatus', 'ars_nouveau:enchanting_apparatus',
     [item('ars_nouveau:enchanting_apparatus'), item('ars_nouveau:arcane_core')], [xp(60)],
     ['The apparatus on an arcane core, with pedestals around it, crafts Ars\' bigger items and applies enchantments.']),
    ('apprentice', 'An Apprentice Spell Book', 'ars_nouveau:apprentice_spell_book', [item('ars_nouveau:apprentice_spell_book')],
     [crate('rare'), xp(80)],
     ['The apprentice book holds more and stronger glyphs.']),
])

# ---- beside the blaze rods
ch.row('create', 'blaze', (-2.2, -2.4), step=L, entries=[
    ('burner', 'The Blaze Burner', 'create:blaze_burner', [item('create:blaze_burner')], [xp(60)],
     ['Catch a blaze in an empty Blaze Burner. Fed with fuel, it heats a basin for brass and other heated mixing.']),
    ('brass', 'Brass', 'create:brass_ingot', [item('create:brass_ingot', 8)], [xp(50)],
     ['Mix copper and zinc in a heated basin to make brass, the metal of Create\'s better machines.']),
    ('brass_casing', 'Brass Casing', 'create:brass_casing', [item('create:brass_casing', 4)], [xp(40)],
     ['Brass casing houses the brass-tier machines.']),
    ('precision', 'Precision Mechanism', 'create:precision_mechanism', [item('create:precision_mechanism')], [xp(80)],
     ['Precision mechanisms are made in a sequence of steps on a belt: gold sheet, cogwheels, a small cogwheel and '
      'iron nuggets.']),
    ('deployer', 'Deployers and Arms', 'create:deployer', [item('create:deployer'), item('create:mechanical_arm')], [xp(60)],
     ['A deployer uses items like a player would. A mechanical arm moves items between blocks you choose.']),
    ('steam', 'Steam Power', 'create:steam_engine', [item('create:steam_engine'), item('create:fluid_tank', 4)], [xp(80)],
     ['A steam engine on a fluid tank over heat makes a lot of rotation. More tank and more heat mean more power.']),
    ('trains', 'Trains', 'create:track', [item('create:track', 32), item('create:railway_casing')], [crate('rare'), xp(100)],
     ['Create trains run on tracks you lay yourself, with stations and schedules.']),
])
ch.row('forbidden', 'blaze', (2.2, -2.4), step=R, entries=[
    ('arcane_crystal', 'Arcane Crystals', 'forbidden_arcanus:arcane_crystal', [item('forbidden_arcanus:arcane_crystal', 4)], [xp(40)],
     ['Forbidden and Arcanus: arcane crystals grow deep underground. They go into most of its items.']),
    ('forge', 'The Hephaestus Forge', 'forbidden_arcanus:hephaestus_forge', [item('forbidden_arcanus:hephaestus_forge')], [xp(60)],
     ['The Hephaestus Forge runs rituals with pedestals around it, using essences you collect: aureal, souls, blood '
      'and experience.']),
    ('deorum', 'Deorum', 'forbidden_arcanus:deorum_ingot', [item('forbidden_arcanus:deorum_ingot', 4)], [xp(60)],
     ['Deorum is a golden metal made in the forge, used in the mod\'s better tools and blocks.']),
    ('clibano', 'The Clibano', 'forbidden_arcanus:clibano_core', [item('forbidden_arcanus:clibano_core')], [crate('rare'), xp(80)],
     ['The Clibano is a furnace you build as a multiblock. It smelts faster, and with soul or enchanted fire it does '
      'even more.']),
])

# ---- beside brewing
ch.row('hex', 'brewing', (-2.2, -4.8), step=L, entries=[
    ('book_shadows', 'The Book of Shadows', 'hexerei:book_of_shadows', [item('hexerei:book_of_shadows')], [xp(30)],
     ['Hexerei is witchcraft: herbs, oils, potions and brooms. The Book of Shadows explains it all.']),
    ('herbs', 'Herbs', 'hexerei:sage_seed', [item('hexerei:sage_seed'), item('hexerei:herb_jar')], [xp(30)],
     ['Grow sage, mandrake and other herbs, and keep them dried in herb jars.']),
    ('mixing', 'The Mixing Cauldron', 'hexerei:mixing_cauldron', [item('hexerei:mixing_cauldron')], [xp(50)],
     ['The mixing cauldron brews Hexerei\'s potions and blade oils from herbs and fluids.']),
    ('broom', 'A Willow Broom', 'hexerei:willow_broom', [item('hexerei:willow_broom')], [crate('rare'), xp(80)],
     ['A witch\'s broom flies. Add a brush, a satchel and other parts to make it faster or carry more.']),
])
ch.row('apoth', 'brewing', (2.2, -4.8), step=R, entries=[
    ('hellshelf', 'Hellshelves', 'apotheosis:hellshelf', [item('apotheosis:hellshelf', 4)], [xp(50)],
     ['Apotheosis changes enchanting: shelves set the table\'s power, chance of rare enchantments and more. '
      'Hellshelves raise the power past the vanilla limit.']),
    ('gem_table', 'Gems', 'apotheosis:gem_cutting_table', [item('apotheosis:gem_cutting_table')], [xp(50)],
     ['Gems from monsters go into sockets on your gear. The gem cutting table raises a gem\'s rarity.']),
    ('salvage', 'Salvaging', 'apotheosis:salvaging_table', [item('apotheosis:salvaging_table')], [xp(40)],
     ['Break unwanted affix gear down into the materials that make it.']),
    ('reforge', 'Reforging', 'apotheosis:reforging_table', [item('apotheosis:reforging_table')], [crate('rare'), xp(80)],
     ['Reforging rolls new affixes on a piece of gear.']),
])

# ---- beside the ancient debris
ch.row('arcane', 'debris', (-2.2, -7.2), step=L, entries=[
    ('cinderite', 'Cinderite', 'aof_industry:cinderite_ingot',
     [item('aof_industry:cinderite_ingot', 4)], [xp(80)],
     ['Cinderite Ore is found in the basalt deltas and blackstone. It makes the fourth tier of machines and pipes.']),
    ('blazing', 'Blazing Charge', 'aof_industry:blazing_charge',
     [item('aof_industry:blazing_charge')], [xp(60)],
     ['The hottest fuel. An Emberforge burning one sends heat further through its pipes.']),
    ('res_shard', 'Resonance', 'aof_industry:resonance_shard',
     [item('aof_industry:resonance_shard', 4)], [xp(60)],
     ['Resonance crystals grow in geodes deep in the Overworld. Break a full cluster for its shards, and leave the budding blocks in place so more grow.'], {'deps': ['debris']}),
    ('extractor', 'Extractor and Attuner', 'aof_industry:resonance_attuner',
     [item('aof_industry:resonance_extractor'), item('aof_industry:resonance_attuner')], [xp(80)],
     ['The Extractor draws Raw Resonance from crystals, and the Attuner turns it into the energy used by runes, the Rune Core and the Quarry.']),
    ('rune_table', 'Rune Table', 'aof_industry:rune_table',
     [item('aof_industry:rune_table'), item('aof_industry:rune_pedestal', 4)], [xp(80)],
     ['Place the four pedestals on the diagonals, two blocks out from the table. Put the ingredients on them, then strike the table with a hammer.']),
    ('runesteel', 'Runesteel', 'aof_industry:runesteel_ingot',
     [item('aof_industry:runesteel_ingot', 4)], [xp(80)],
     ["Steel and Resonance, made at the Rune Table. It's also a Tinkers' Construct material and a focus for Iron's Spells."]),
    ('quarry', 'The Quarry', 'aof_industry:quarry_controller',
     [item('aof_industry:quarry_controller'), item('aof_industry:quarry_pillar', 4)], [crate('epic'), xp(150)],
     ['Digs out a whole area on Resonance. The pillars set its size, speed and pickaxes: start with Steel.']),
    ('heart', 'Resonant Heart', 'aof_industry:resonant_heart',
     [item('aof_industry:resonant_heart')], [xp(100)],
     ['Made from a Heart Crystal, a rare crystal in Resonance pockets.'], {'deps': ['rune_table']}),
    ('rune_core', 'The Rune Core', 'aof_industry:rune_core',
     [adv('aof_industry:quests/core_awake')], [crate('epic'), xp(150)],
     ['Build the Core with its floor and four pylons, then strike it with a hammer to wake it. It joins every chest and Bin in range into one inventory.']),
])
ch.row('tinkers', 'debris', (2.2, -7.2), step=R, entries=[
    ('cobalt', 'Cobalt', 'tconstruct:cobalt_ingot', [item('tconstruct:cobalt_ingot', 4)], [xp(60)],
     ['Cobalt ore is found throughout the Nether. It makes light, fast tool parts.']),
    ('manyullyn', 'Manyullyn', 'tconstruct:manyullyn_ingot', [item('tconstruct:manyullyn_ingot')], [xp(80)],
     ['Alloy cobalt and ancient debris in the smeltery for manyullyn, one of the strongest tool metals.']),
    ('foundry', 'The Foundry', 'tconstruct:foundry_controller', [item('tconstruct:scorched_brick', 32), item('tconstruct:foundry_controller')],
     [xp(80)],
     ['The foundry is the smeltery\'s bigger brother, built from scorched bricks. It gets byproducts from every ore '
      'it melts.']),
    ('hepatizon', 'Hepatizon', 'tconstruct:hepatizon_ingot', [item('tconstruct:hepatizon_ingot')], [crate('rare'), xp(80)],
     ['Hepatizon is copper, cobalt and quartz, alloyed in the foundry.']),
])

# ---- beside netherite
ch.row('netherite', 'netherite', (-2.2, -9.6), step=L, entries=[
    ('an_iron', 'Netherite and Iron', 'advancednetherite:netherite_iron_ingot', [item('advancednetherite:netherite_iron_ingot')], [xp(60)],
     ['Advanced Netherite combines netherite with other metals and gems for gear past netherite. Each kind adds its '
      'own bonus.']),
    ('an_gold', 'Netherite and Gold', 'advancednetherite:netherite_gold_ingot', [item('advancednetherite:netherite_gold_ingot')], [xp(60)],
     ['Gold netherite gear keeps piglins calm and brings better bartering.']),
    ('an_emerald', 'Netherite and Emerald', 'advancednetherite:netherite_emerald_ingot', [item('advancednetherite:netherite_emerald_ingot')],
     [xp(60)],
     ['Emerald netherite gear brings better trades and more experience.']),
    ('an_diamond', 'Netherite and Diamond', 'advancednetherite:netherite_diamond_ingot', [item('advancednetherite:netherite_diamond_ingot')],
     [crate('epic'), xp(120)],
     ['Diamond netherite is the strongest of them, and its tools mine fastest.']),
], free=True)
ch.row('storage', 'netherite', (2.2, -9.6), step=R, entries=[
    ('gold_pack', 'A Gold Backpack', 'sophisticatedbackpacks:gold_backpack', [item('sophisticatedbackpacks:gold_backpack')], [xp(40)],
     ['Gold and better backpacks hold more and take more upgrades.']),
    ('netherite_pack', 'A Netherite Backpack', 'sophisticatedbackpacks:netherite_backpack', [item('sophisticatedbackpacks:netherite_backpack')],
     [xp(80)],
     ['The netherite backpack is the largest, and like netherite it survives fire and lava.']),
    ('ender_chest', 'Ender Storage', 'enderstorage:ender_chest', [item('enderstorage:ender_chest')], [xp(60)],
     ['An Ender Storage chest shares its items with every other chest of the same three colors, anywhere in any '
      'world.']),
    ('ender_pouch', 'The Ender Pouch', 'enderstorage:ender_pouch', [item('enderstorage:ender_pouch')], [crate('rare'), xp(80)],
     ['The pouch opens an Ender Storage chest of its colors from wherever you are.']),
])

CHAPTER = ch

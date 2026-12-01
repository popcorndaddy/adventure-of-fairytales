"""Adds new quest chapters to Adventures of Fairytale (FTB Quests, same SNBT style as the pack).
Usage: python3 fairy_quests_new.py <ftbquests/quests dir>"""
import os, re, sys, random

QDIR = sys.argv[1]
CH = os.path.join(QDIR, 'chapters')

existing = set()
for f in os.listdir(CH):
    if f[:2].isdigit() and int(f[:2]) >= 36: continue   # our own chapters: regenerate with the same ids
    existing |= set(re.findall(r'\bid: "([0-9A-F]{16})"', open(os.path.join(CH, f)).read()))   # definitions only
rnd = random.Random(20261117)
def nid():
    while True:
        s = rnd.choice('1234567') + ''.join(rnd.choice('0123456789ABCDEF') for _ in range(15))   # FTB Quests ids are signed longs
        if s not in existing:
            existing.add(s); return s

def q_item(item, count=1): return ('item', item, count)
def q_kill(entity, n=1): return ('kill', entity, n)
def q_dim(dim): return ('dimension', dim)
def q_check(): return ('checkmark',)

def task_snbt(t):
    i = nid()
    if t[0] == 'item':
        return f'''\t\t\t\t{{
\t\t\t\t\tid: "{i}"
\t\t\t\t\ttype: "item"
\t\t\t\t\titem: {{ Count: 1b, id: "{t[1]}" }}
\t\t\t\t\tcount: {t[2]}L
\t\t\t\t\tconsume_items: false
\t\t\t\t}}'''
    if t[0] == 'kill':
        return f'''\t\t\t\t{{
\t\t\t\t\tid: "{i}"
\t\t\t\t\ttype: "kill"
\t\t\t\t\tentity: "{t[1]}"
\t\t\t\t\tvalue: {t[2]}L
\t\t\t\t}}'''
    if t[0] == 'dimension':
        return f'''\t\t\t\t{{
\t\t\t\t\tid: "{i}"
\t\t\t\t\ttype: "dimension"
\t\t\t\t\tdimension: "{t[1]}"
\t\t\t\t}}'''
    return f'''\t\t\t\t{{
\t\t\t\t\tid: "{i}"
\t\t\t\t\ttype: "checkmark"
\t\t\t\t}}'''

def esc(s): return s.replace('\\', '\\\\').replace('"', '\\"')

def chapter(fname, title, subtitle, icon, group, order, first_dep, quests):
    out = [f'''{{
\tfilename: "{fname}"
\tid: "{nid()}"
\tgroup: "{group}"
\torder_index: {order}
\ttitle: "{esc(title)}"
\tsubtitle: [ "{esc(subtitle)}" ]
\ticon: "{icon}"
\tdefault_hide_dependency_lines: false
\timages: [ ]
\tquest_links: [ ]
\tquests: [''']
    prev = first_dep
    qs = []
    for n, (qtitle, desc, qicon, task, reward, rcount, xp) in enumerate(quests):
        qid = nid()
        qs.append(f'''\t\t{{
\t\t\tid: "{qid}"
\t\t\ttitle: "{esc(qtitle)}"
\t\t\tdescription: [
\t\t\t\t"{esc(desc)}"
\t\t\t]
\t\t\tx: {n * 2}.0d
\t\t\ty: 0.0d
\t\t\ticon: "{qicon}"
\t\t\tshape: "circle"
\t\t\tdependencies: [
\t\t\t\t"{prev}"
\t\t\t]
\t\t\ttasks: [
{task_snbt(task)}
\t\t\t]
\t\t\trewards: [
\t\t\t\t{{
\t\t\t\t\tid: "{nid()}"
\t\t\t\t\ttype: "item"
\t\t\t\t\titem: "{reward}"
\t\t\t\t\tcount: {rcount}
\t\t\t\t}},
\t\t\t\t{{
\t\t\t\t\tid: "{nid()}"
\t\t\t\t\ttype: "xp"
\t\t\t\t\txp: {xp}
\t\t\t\t}}
\t\t\t]
\t\t}}''')
        prev = qid
    out.append(',\n'.join(qs))
    out.append('\t]\n}\n')
    open(os.path.join(CH, fname + '.snbt'), 'w').write('\n'.join(out))
    return len(quests)

G_START, G_ADV, G_MAGIC, G_LEG, G_REALMS = '01FA0B74B5D0B1FB', '5A734B321110FED6', '0367FDC07E543102', '03F7C10E6FAF5CEC', '71E49019A27AF73C'
total = 0

total += chapter('36_tides_and_journals', 'Tides and Journals', 'Tide fishing: rods you build, fish you collect and a journal to fill.',
    'tide:fishing_journal', G_START, 35, '07FA7B65AC5E8BAA', [
    ('The Fishing Journal', 'Every fish you catch with Tide gets written into this journal, along with where it bites. Filling it is half the fun.', 'tide:fishing_journal', q_item('tide:fishing_journal'), 'minecraft:cod', 4, 40),
    ('The Angling Table', "The Angling Table is where you fit gear like hooks onto Tide's rods.", 'tide:angling_table', q_item('tide:angling_table'), 'minecraft:string', 8, 50),
    ('Bait', 'Bait goes into a rod and makes fish bite sooner.', 'tide:bait', q_item('tide:bait', 4), 'minecraft:wheat_seeds', 16, 40),
    ('Iron Fishing Rod', "Tide's rods get tougher the further you take them. Repair them on an anvil with string.", 'tide:iron_fishing_rod', q_item('tide:iron_fishing_rod'), 'minecraft:iron_ingot', 6, 80),
    ('A Full Net', 'Catch ten different kinds of fish, then open your journal to see where the rest are hiding. Claim this when you have.', 'minecraft:tropical_fish', q_check(), 'minecraft:emerald', 6, 120),
    ('Crystal Fishing Rod', "A rarer, stronger Tide rod. Your Aquaculture rods still work too, so use whichever suits you.", 'tide:crystal_fishing_rod', q_item('tide:crystal_fishing_rod'), 'minecraft:diamond', 2, 150),
    ("Neptunium", "Fish long enough with any rod and the sea sometimes coughs up Neptune's Bounty, a sealed chest from the deep. Open it for Neptunium.", 'aquaculture:neptunium_ingot', q_item('aquaculture:neptunium_ingot'), 'minecraft:diamond', 3, 250),
])

total += chapter('37_wings_and_sails', 'Wings and Sails', 'Glide off cliffs, sail the seas and lay down rails.',
    'paraglider:paraglider', G_ADV, 36, '702EF2166DE21E63', [
    ('A Leap of Faith', 'Hold a Paraglider while falling to glide. Fires make updrafts you can ride upward.', 'paraglider:paraglider', q_item('paraglider:paraglider'), 'minecraft:feather', 8, 60),
    ('Spirit Orbs', 'Spirit Orbs drop from mob spawners and turn up in loot. Save them.', 'paraglider:spirit_orb', q_item('paraglider:spirit_orb', 4), 'minecraft:experience_bottle', 4, 80),
    ('The Goddess Statue', 'Find a Goddess Statue out in the world. It trades your Spirit Orbs for vessels.', 'paraglider:goddess_statue', q_check(), 'minecraft:gold_ingot', 4, 100),
    ('Stamina Vessel', 'Raises your maximum stamina, so you can glide and sprint for longer.', 'paraglider:stamina_vessel', q_item('paraglider:stamina_vessel'), 'minecraft:golden_carrot', 8, 120),
    ('Heart Container', 'One more heart, for good.', 'paraglider:heart_container', q_item('paraglider:heart_container'), 'minecraft:golden_apple', 1, 150),
    ('Raise the Sail', 'Every ship in Small Ships needs sails. Cotton Sails are stitched from wool and string.', 'smallships:cotton_sails', q_item('smallships:cotton_sails'), 'minecraft:white_wool', 8, 60),
    ('A Ship of Your Own', 'Ships are built at a Dockyard now. Place one by the water, feed it planks, wool, string and iron, and it raises the ship for you. Start with a Cog: sturdy, with plenty of cargo room.', 'smallships:dockyard', q_item('smallships:dockyard'), 'minecraft:chest', 2, 120),
    ('Arm the Decks', 'Cannons mount on the side of a ship and fire Cannon Balls stored aboard.', 'smallships:cannon', q_item('smallships:cannon'), 'minecraft:gunpowder', 8, 100),
    ('Ammunition', 'Keep a stack on board before you go looking for trouble at sea.', 'smallships:cannon_ball', q_item('smallships:cannon_ball', 16), 'minecraft:iron_ingot', 8, 100),
    ('Steam on the Rails', "Steam 'n' Rails adds new parts for Create trains, like fuel tanks for long journeys.", 'railways:fuel_tank', q_item('railways:fuel_tank'), 'create:andesite_alloy', 16, 150),
])

total += chapter('38_lost_paths', 'Lost Paths', 'Catacombs, taverns and forgotten dungeons hidden all over the world.',
    'explorerscompass:explorerscompass', G_ADV, 37, '702EF2166DE21E63', [
    ("Explorer's Compass", 'Pick a structure from the list and the compass points to the nearest one.', 'explorerscompass:explorerscompass', q_item('explorerscompass:explorerscompass'), 'minecraft:map', 4, 80),
    ('The Catacombs', "YUNG's Better Dungeons adds catacombs, spider caves and undead fortresses. Find any of them and claim this.", 'minecraft:bone', q_check(), 'minecraft:bone_block', 4, 100),
    ('Into the Deep Dark Halls', 'Dungeon Crawl builds huge underground dungeons with random layouts. Find one and claim this.', 'minecraft:mossy_cobblestone', q_check(), 'minecraft:torch', 32, 120),
    ('A Warm Tavern', 'Dungeons and Taverns puts taverns, towers and ruins along the roads. Stop at a tavern and claim this.', 'minecraft:barrel', q_check(), 'minecraft:cooked_beef', 8, 80),
    ('The Rebuilt Stronghold', "Strongholds here are YUNG's redesigned ones, full of traps and hidden rooms. Find one and claim this.", 'minecraft:end_portal_frame', q_check(), 'minecraft:ender_pearl', 4, 150),
    ('The Pale Garden', 'Vanilla Backport adds the Pale Garden, a grey forest where the Creaking wakes at night. Find one and claim this.', 'minecraft:white_wool', q_check(), 'minecraft:lantern', 4, 120),
])

total += chapter('39_the_hexed_cauldron', 'The Hexed Cauldron', 'Hexerei witchcraft: herbs, cauldrons and flying brooms.',
    'hexerei:mixing_cauldron', G_MAGIC, 38, '63F73E7E78668532', [
    ('Sage Seeds', 'Sage is the first herb most witches grow.', 'hexerei:sage_seed', q_item('hexerei:sage_seed', 4), 'minecraft:bone_meal', 16, 40),
    ('Mandrake Root', 'Find a mandrake plant out in the world and harvest its root.', 'hexerei:mandrake_root', q_item('hexerei:mandrake_root'), 'minecraft:flower_pot', 4, 60),
    ('The Mixing Cauldron', 'Most of Hexerei is made in this cauldron. Check JEI for every recipe.', 'hexerei:mixing_cauldron', q_item('hexerei:mixing_cauldron'), 'minecraft:cauldron', 1, 100),
    ('Herb Jar', 'Keeps a big stack of one herb.', 'hexerei:herb_jar', q_item('hexerei:herb_jar'), 'minecraft:glass', 8, 60),
    ('The Dipper', 'Dips wicks into wax to make candles.', 'hexerei:candle_dipper', q_item('hexerei:candle_dipper'), 'minecraft:honeycomb', 6, 60),
    ('Selenite', 'Selenite grows from budding selenite. Mine a shard.', 'hexerei:selenite_shard', q_item('hexerei:selenite_shard'), 'minecraft:amethyst_shard', 8, 80),
    ('Book of Shadows', "A witch's own guide to the mod.", 'hexerei:book_of_shadows', q_item('hexerei:book_of_shadows'), 'minecraft:paper', 16, 80),
    ('Broom Brush', 'Every broom needs a brush.', 'hexerei:broom_brush', q_item('hexerei:broom_brush'), 'minecraft:wheat', 16, 80),
    ('Willow Broom', 'Your own flying broom. Upgrades add storage and better handling.', 'hexerei:willow_broom', q_item('hexerei:willow_broom'), 'minecraft:phantom_membrane', 4, 200),
    ('Crystal Ball', 'A crystal ball for the coven.', 'hexerei:crystal_ball', q_item('hexerei:crystal_ball'), 'minecraft:ender_eye', 2, 150),
])

total += chapter('40_beasts_of_legend', 'Beasts of Legend', "Mowzie's Mobs: overworld bosses that leave you their powers.",
    'mowziesmobs:wrought_axe', G_LEG, 39, '38FD4768AD8882EB', [
    ('The Ferrous Wroughtnaut', 'It sleeps in a chamber underground. It only takes damage from behind, right after it swings.', 'minecraft:iron_block', q_kill('mowziesmobs:ferrous_wroughtnaut'), 'minecraft:iron_block', 4, 400),
    ('Axe of a Thousand Metals', "The Wroughtnaut's axe. It never breaks.", 'mowziesmobs:wrought_axe', q_item('mowziesmobs:wrought_axe'), 'minecraft:diamond', 4, 200),
    ('The Frostmaw', 'A huge ice beast asleep in the snow. It guards an Ice Crystal.', 'minecraft:blue_ice', q_kill('mowziesmobs:frostmaw'), 'minecraft:blue_ice', 8, 500),
    ('Ice Crystal', 'Steal it from a sleeping Frostmaw, or take it after the fight. Either way it wakes up angry.', 'mowziesmobs:ice_crystal', q_item('mowziesmobs:ice_crystal'), 'minecraft:diamond', 6, 250),
    ('Umvuthi the Sunbird', 'The ruler of the Umvuthana groves.', 'minecraft:sunflower', q_kill('mowziesmobs:umvuthi'), 'minecraft:gold_block', 4, 600),
])

total += chapter('41_above_the_clouds', 'Above the Clouds', 'The Aether, with Deep Aether and Redux: a floating realm of dungeons and gods.',
    'aether:ambrosium_shard', G_REALMS, 40, '38FD4768AD8882EB', [
    ('A Glowstone Portal', 'Build a portal frame out of glowstone and light it with a bucket of water.', 'minecraft:glowstone', q_dim('aether:the_aether'), 'minecraft:glowstone', 10, 150),
    ('Skyroot Pickaxe', 'Aether tools start with skyroot wood.', 'aether:skyroot_pickaxe', q_item('aether:skyroot_pickaxe'), 'minecraft:stick', 16, 60),
    ('Holystone Pickaxe', "The Aether's stone tier.", 'aether:holystone_pickaxe', q_item('aether:holystone_pickaxe'), 'minecraft:cobblestone', 32, 60),
    ('Ambrosium', 'Ambrosium is fuel for Aether machines and heals you a little when eaten.', 'aether:ambrosium_shard', q_item('aether:ambrosium_shard', 8), 'minecraft:coal', 16, 80),
    ('Zanite', "Zanite tools get stronger as they wear down.", 'aether:zanite_gemstone', q_item('aether:zanite_gemstone', 4), 'minecraft:lapis_lazuli', 16, 100),
    ('The Enchanter', 'Enchants Aether gear and turns gravitite into Enchanted Gravitite, powered by ambrosium.', 'aether:altar', q_item('aether:altar'), 'minecraft:experience_bottle', 8, 120),
    ('Bronze Key', 'Beat the Slider at the end of a Bronze Dungeon. Its key opens the treasure chest.', 'aether:bronze_dungeon_key', q_item('aether:bronze_dungeon_key'), 'minecraft:gold_ingot', 8, 400),
    ('Silver Key', 'The Valkyrie Queen guards the Silver Dungeon.', 'aether:silver_dungeon_key', q_item('aether:silver_dungeon_key'), 'minecraft:diamond', 4, 600),
    ('Gold Key', 'The Sun Spirit waits at the top of the Gold Dungeon.', 'aether:gold_dungeon_key', q_item('aether:gold_dungeon_key'), 'minecraft:netherite_scrap', 2, 800),
    ('Enchanted Gravitite', 'Gravitite floats once mined. Enchant it for the best Aether gear.', 'aether:enchanted_gravitite', q_item('aether:enchanted_gravitite'), 'minecraft:diamond', 4, 300),
    ('Skyjade', 'A Deep Aether gem for a new tier of tools and armor.', 'deep_aether:skyjade', q_item('deep_aether:skyjade', 4), 'minecraft:emerald', 8, 150),
    ('Brass Key', 'Deep Aether adds the Brass Dungeon and its storm boss.', 'deep_aether:brass_dungeon_key', q_item('deep_aether:brass_dungeon_key'), 'minecraft:diamond', 6, 700),
    ('Veridium', "Redux adds veridium, a new Aether metal for tools.", 'aether_redux:veridium_ingot', q_item('aether_redux:veridium_ingot', 4), 'minecraft:gold_block', 2, 300),
])

total += chapter('42_the_mystic_harvest', 'The Mystic Harvest', 'Mystical Agriculture, earned one tier at a time.',
    'mysticalagriculture:infusion_altar', G_MAGIC, 41, '63F73E7E78668532', [
    ('Inferium', 'Inferium ore gives the essence everything here is built from. Mobs drop it rarely too.', 'mysticalagriculture:inferium_essence', q_item('mysticalagriculture:inferium_essence', 16), 'minecraft:iron_ingot', 8, 60),
    ('Prosperity', 'Prosperity shards come from prosperity ore.', 'mysticalagriculture:prosperity_shard', q_item('mysticalagriculture:prosperity_shard', 8), 'minecraft:gold_ingot', 6, 60),
    ('The Infusion Altar', 'Built from Create brass and arcane essence. Seeds are infused here, with pedestals around it.', 'mysticalagriculture:infusion_altar', q_item('mysticalagriculture:infusion_altar'), 'create:brass_ingot', 8, 120),
    ('Pedestals', 'The altar needs eight pedestals around it to infuse anything.', 'mysticalagriculture:infusion_pedestal', q_item('mysticalagriculture:infusion_pedestal', 8), 'minecraft:chiseled_stone_bricks', 16, 100),
    ('Inferium Seeds', 'Infuse wheat seeds with inferium essence and sage seeds. Crops only drop a second seed on Essence Farmland, and more often on farmland of their own tier.', 'mysticalagriculture:inferium_seeds', q_item('mysticalagriculture:inferium_seeds'), 'minecraft:bone_meal', 32, 100),
    ('Prosperity Seed Base', 'Every resource seed starts from one of these, and each needs a mandrake root.', 'mysticalagriculture:prosperity_seed_base', q_item('mysticalagriculture:prosperity_seed_base'), 'minecraft:wheat_seeds', 16, 100),
    ('Infusion Crystal', 'Crafts essence into ingots and gear. It wears out after 500 uses.', 'mysticalagriculture:infusion_crystal', q_item('mysticalagriculture:infusion_crystal'), 'minecraft:diamond', 1, 120),
    ('Prudentium', 'In a Create mixer, eight inferium essence and one polished rose quartz make four prudentium.', 'mysticalagriculture:prudentium_essence', q_item('mysticalagriculture:prudentium_essence', 8), 'create:polished_rose_quartz', 8, 150),
    ('Tertium', 'Eight prudentium and a steeleaf ingot make four tertium.', 'mysticalagriculture:tertium_essence', q_item('mysticalagriculture:tertium_essence', 8), 'twilightforest:steeleaf_ingot', 4, 200),
    ('Machine Frame', 'Mystical machines are built on a Create brass casing.', 'mysticalagriculture:machine_frame', q_item('mysticalagriculture:machine_frame'), 'create:brass_casing', 4, 150),
    ('Imperium', 'Eight tertium and a knightmetal ingot make four imperium, in a heated mixer.', 'mysticalagriculture:imperium_essence', q_item('mysticalagriculture:imperium_essence', 8), 'twilightforest:knightmetal_ingot', 4, 300),
    ('Supremium', 'Eight imperium and enchanted gravitite from the Aether make four supremium, in a heated mixer.', 'mysticalagriculture:supremium_essence', q_item('mysticalagriculture:supremium_essence', 8), 'aether:enchanted_gravitite', 2, 500),
    ('Master Infusion Crystal', 'A crystal that never wears out. It needs a Nether Star.', 'mysticalagriculture:master_infusion_crystal', q_item('mysticalagriculture:master_infusion_crystal'), 'minecraft:experience_bottle', 16, 600),
    ('Insanium', 'Eight supremium and a bottle of dragon\'s breath make four insanium, in a superheated mixer. The last tier.', 'mysticalagradditions:insanium_essence', q_item('mysticalagradditions:insanium_essence', 4), 'minecraft:diamond_block', 2, 800),
    ('The Awakening Altar', 'Built with Ignitium from Ignis. It awakens supremium into the best gear in the mod.', 'mysticalagriculture:awakening_altar', q_item('mysticalagriculture:awakening_altar'), 'minecraft:netherite_ingot', 2, 1000),
])


total += chapter('43_the_second_school', 'The Second School', "Ars Nouveau: spells you build yourself, and how they feed Iron's magic.",
    'ars_nouveau:novice_spell_book', G_MAGIC, 17, '404160F0E92F1D4B', [
    ('The Worn Notebook', "A book and some lapis make Ars Nouveau's own guide. Iron's Inscription Table is bound with one, so make two.", 'ars_nouveau:worn_notebook', q_item('ars_nouveau:worn_notebook'), 'minecraft:paper', 8, 40),
    ('Archwood', 'Archwood trees grow in their own bright forests. Their planks build most Ars machines.', 'ars_nouveau:archwood_planks', q_item('ars_nouveau:archwood_planks', 16), 'minecraft:oak_sapling', 4, 60),
    ('A Jar of Source', 'Source is the power behind Ars magic. Source Jars store it and feed nearby machines.', 'ars_nouveau:source_jar', q_item('ars_nouveau:source_jar'), 'minecraft:glass', 8, 60),
    ('Making Source', 'A Volcanic Sourcelink burns fuel into Source. Place it next to your jar and keep it fed.', 'ars_nouveau:volcanic_sourcelink', q_item('ars_nouveau:volcanic_sourcelink'), 'minecraft:coal', 16, 80),
    ('The Imbuement Chamber', 'Soaks an item in Source and changes it. Lapis or amethyst becomes a Source Gem. With lapis on a pedestal beside it, an amethyst shard becomes two Arcane Essence for Iron\'s Spells instead.', 'ars_nouveau:imbuement_chamber', q_item('ars_nouveau:imbuement_chamber'), 'minecraft:gold_ingot', 4, 100),
    ('A Block of Source', "Nine Source Gems make a block. Iron's Scroll Forge is built around one.", 'ars_nouveau:source_gem_block', q_item('ars_nouveau:source_gem_block'), 'minecraft:experience_bottle', 4, 120),
    ('Your First Spell Book', 'A book and four iron tools. Glyphs you learn are written into it.', 'ars_nouveau:novice_spell_book', q_item('ars_nouveau:novice_spell_book'), 'minecraft:iron_ingot', 4, 100),
    ("The Scribe's Table", 'Where new glyphs are written, using Source Gems and other items.', 'ars_nouveau:scribes_table', q_item('ars_nouveau:scribes_table'), 'minecraft:feather', 8, 100),
    ('Elemental Essence', "Imbue a Source Gem with three items on pedestals around the chamber. Every element's essence can also etch an Iron's rune with a Blank Rune.", 'ars_nouveau:fire_essence', q_item('ars_nouveau:fire_essence'), 'minecraft:blaze_powder', 4, 150),
    ("The Mage's Spell Book", "The first upgrade needs Iron's Arcane Essence, along with diamonds, quartz and blaze rods.", 'ars_nouveau:apprentice_spell_book', q_item('ars_nouveau:apprentice_spell_book'), 'minecraft:diamond', 2, 300),
    ('The Archmage', "The last upgrade needs a Nether Star, a Wilden Tribute and two of Iron's Arcane Ingots.", 'ars_nouveau:archmage_spell_book', q_item('ars_nouveau:archmage_spell_book'), 'minecraft:emerald_block', 2, 800),
])

# keep the finale last

# Iron's chapter leans on the Ars chapter: Inscription Table after the Worn Notebook,
# Scroll Forge after the Source Gem Block (ids read from the chapter just written).
ars = open(os.path.join(CH, '43_the_second_school.snbt')).read()
ars_ids = dict((t, i) for i, t in re.findall(r'\n\t\t\tid: "([0-9A-F]{16})"\n\t\t\ttitle: "([^"]+)"', ars))
irons_p = os.path.join(CH, '18_irons_spells_n_spellbooks.snbt'); t = open(irons_p).read()
for base, title in (('404160F0E92F1D4B', 'The Worn Notebook'), ('63F73E7E78668532', 'A Block of Source')):
    t = re.sub(r'dependencies: \[\n\t\t\t\t"%s"\n(\t\t\t\t"[0-9A-F]{16}"\n)?\t\t\t\]' % base,
               'dependencies: [\n\t\t\t\t"%s"\n\t\t\t\t"%s"\n\t\t\t]' % (base, ars_ids[title]), t, count=1)
open(irons_p, 'w').write(t)

# chapter order: Ars (43) sits right before Iron's (18); the crown stays last.
# Original order was filename number - 1, so this is idempotent.
for f in os.listdir(CH):
    if not f[:2].isdigit(): continue
    n = int(f[:2])
    order = 17 if n == 43 else 43 if n == 35 else (n - 1) + (1 if n >= 18 else 0)
    path = os.path.join(CH, f); t = open(path).read()
    open(path, 'w').write(re.sub(r'order_index: \d+', f'order_index: {order}', t, count=1))
print('quests added:', total)

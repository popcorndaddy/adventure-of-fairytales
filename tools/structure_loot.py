"""Loot tables for the sea ruins and camps: every structure has its own set, one table per kind of room, stocked with
what the people who lived there would actually have kept. Every item id is checked against a whitelist built from
the vanilla Items class and the mods' own registries (lang files / block inventories) so no table can fail to load.

Usage: structure_loot.py <res/data/aof_buddies dir> <whitelist.txt>"""
import json, os, sys

ENCH_SEA = ['minecraft:respiration', 'minecraft:aqua_affinity', 'minecraft:depth_strider', 'minecraft:luck_of_the_sea', 'minecraft:lure', 'minecraft:impaling', 'minecraft:riptide', 'minecraft:loyalty']
ENCH_HOLY = ['minecraft:mending', 'minecraft:unbreaking', 'minecraft:protection', 'minecraft:smite', 'minecraft:fire_protection']
ENCH_WAR = ['minecraft:sharpness', 'minecraft:protection', 'minecraft:projectile_protection', 'minecraft:power', 'minecraft:punch', 'minecraft:knockback', 'minecraft:unbreaking']


def I(name, w=10, lo=1, hi=1, ench=None, lvl=None, dmg=None, title=None, potion=None, mapto=None, lore=None):
    name = name if ':' in name else 'minecraft:' + name
    f = []
    if hi > 1 or lo > 1: f.append({'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}})
    if ench is not None: f.append({'function': 'minecraft:enchant_randomly', **({'enchantments': ench} if ench else {})})
    if lvl: f.append({'function': 'minecraft:enchant_with_levels', 'levels': {'type': 'minecraft:uniform', 'min': lvl[0], 'max': lvl[1]}, 'treasure': lvl[0] > 20})
    if dmg: f.append({'function': 'minecraft:set_damage', 'damage': {'type': 'minecraft:uniform', 'min': dmg[0], 'max': dmg[1]}})
    if potion: f.append({'function': 'minecraft:set_potion', 'id': potion})
    if mapto:
        f.append({'function': 'minecraft:exploration_map', 'destination': mapto, 'decoration': 'monument', 'zoom': 1, 'search_radius': 60, 'skip_existing_chunks': False})
    if title: f.append({'function': 'minecraft:set_name', 'entity': 'this', 'name': json.dumps({'text': title, 'italic': False})})
    if lore: f.append({'function': 'minecraft:set_lore', 'entity': 'this', 'lore': [json.dumps({'text': l, 'color': 'gray'}) for l in lore], 'replace': True})
    e = {'type': 'minecraft:item', 'name': name, 'weight': w}
    if f: e['functions'] = f
    return e


def pool(lo, hi, *entries, empty=0):
    es = list(entries) + ([{'type': 'minecraft:empty', 'weight': empty}] if empty else [])
    return {'rolls': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}, 'bonus_rolls': 0, 'entries': es}


def table(*pools): return {'type': 'minecraft:chest', 'pools': list(pools)}


FISH = [I('cod', 12, 2, 6), I('salmon', 10, 2, 5), I('tropical_fish', 6, 1, 3), I('aquaculture:atlantic_herring', 6, 1, 4), I('aquaculture:pollock', 5, 1, 3),
        I('aquaculture:fish_fillet_raw', 6, 2, 6), I('aquaculture:tuna', 3, 1, 2)]
SEA_FOOD = [I('cooked_cod', 10, 2, 6), I('cooked_salmon', 8, 2, 5), I('dried_kelp', 12, 4, 12), I('farmersdelight:kelp_roll', 5, 1, 3),
            I('farmersdelight:fish_stew', 4), I('farmersdelight:baked_cod_stew', 4), I('aquaculture:fish_fillet_cooked', 6, 2, 5), I('aquaculture:sushi', 4, 1, 3)]
CAMP_FOOD = [I('bread', 14, 2, 6), I('cooked_beef', 8, 1, 4), I('cooked_mutton', 8, 1, 4), I('baked_potato', 10, 2, 6), I('apple', 10, 1, 5),
             I('farmersdelight:beef_stew', 5), I('farmersdelight:vegetable_soup', 5), I('farmersdelight:bacon_sandwich', 4, 1, 2),
             I('farmersdelight:mutton_wrap', 4, 1, 2), I('farmersdelight:roast_chicken_block' if False else 'farmersdelight:chicken_sandwich', 3, 1, 2)]
COIN = [I('emerald', 10, 1, 4), I('gold_nugget', 12, 3, 12), I('iron_nugget', 10, 3, 12), I('gold_ingot', 4, 1, 3)]
KNIGHT_ARMS = [I('magistuarmory:iron_shortsword', 8, dmg=(.5, .95)), I('magistuarmory:iron_bastardsword', 5, dmg=(.5, .95)), I('magistuarmory:iron_heavymace', 5, dmg=(.5, .95)),
               I('magistuarmory:iron_heatershield', 6, dmg=(.5, .95)), I('magistuarmory:kettlehat', 5, dmg=(.5, .95)), I('magistuarmory:gambeson_chestplate', 5, dmg=(.6, 1)),
               I('magistuarmory:brigandine_chestplate', 3, dmg=(.5, .9)), I('magistuarmory:armet', 2, dmg=(.5, .9))]
RUSTED = [I('magistuarmory:rustedgreathelm', 6, dmg=(.2, .6)), I('magistuarmory:rusted_bastardsword', 6, dmg=(.2, .6)), I('magistuarmory:rusted_heavymace', 6, dmg=(.2, .6))]

T = {}
# ------------------------------------------------------------------ Pearlhollow, the reef town
T['pearlhollow/home'] = table(
    pool(3, 6, *SEA_FOOD, *FISH[:4], I('sea_pickle', 6, 1, 4), I('prismarine_shard', 6, 2, 6), I('prismarine_crystals', 5, 1, 5), I('string', 6, 2, 6),
         I('candle', 4, 1, 3), I('lantern', 3), I('ink_sac', 5, 1, 4), I('glow_ink_sac', 3, 1, 3), I('paper', 4, 1, 4), I('book', 2), I('bowl', 3, 1, 3)),
    pool(0, 1, I('nautilus_shell', 4), I('scute', 3), I('fishing_rod', 5, ench=[]), I('aquaculture:iron_fishing_rod', 3), I('emerald', 6, 1, 3),
         I('potion', 4, potion='minecraft:water_breathing'), I('aquaculture:message_in_a_bottle', 2), empty=6))
T['pearlhollow/diver'] = table(
    pool(3, 5, *FISH, I('aquaculture:worm', 8, 2, 8), I('aquaculture:iron_hook', 4), I('aquaculture:light_hook', 3), I('aquaculture:heavy_hook', 3),
         I('aquaculture:fishing_line', 5), I('aquaculture:bobber', 4), I('aquaculture:algae', 4, 1, 3), I('aquaculture:driftwood', 4, 1, 3), I('lead', 3)),
    pool(1, 2, I('aquaculture:iron_fishing_rod', 6, ench=[]), I('aquaculture:gold_fishing_rod', 3), I('turtle_helmet', 3, dmg=(.5, .9)),
         I('potion', 8, potion='minecraft:water_breathing'), I('potion', 4, potion='minecraft:long_water_breathing'), I('potion', 4, potion='minecraft:night_vision'),
         I('artifacts:snorkel', 1), I('artifacts:flippers', 1), I('aquaculture:neptunium_nugget', 3, 1, 3), I('aquaculture:lockbox', 2),
         I('map', 3, mapto='aof_buddies:on_velmara_maps', title="Diver's Chart to Vel'Mara"), I('map', 2, mapto='aof_buddies:on_cathedral_maps', title='Chart of the Drowned Cathedral')))
T['pearlhollow/market'] = table(
    pool(4, 7, I('emerald', 14, 1, 5), I('prismarine_shard', 8, 4, 10), I('prismarine_crystals', 6, 2, 6), I('sea_lantern', 4, 1, 3), I('sponge', 1),
         I('tube_coral_block', 4, 1, 3), I('brain_coral_block', 4, 1, 3), I('horn_coral_block', 4, 1, 3), I('fire_coral_block', 3, 1, 2), I('bubble_coral_block', 3, 1, 2),
         I('pink_dye', 5, 2, 6), I('cyan_dye', 5, 2, 6), I('light_blue_dye', 5, 2, 6), I('white_wool', 4, 2, 6), I('ink_sac', 5, 2, 6), I('glow_ink_sac', 4, 1, 4),
         *SEA_FOOD[:4]),
    pool(0, 1, I('nautilus_shell', 5), I('potion', 5, potion='minecraft:water_breathing'), I('aquaculture:neptunium_nugget', 3, 1, 4), I('golden_carrot', 4, 2, 5), empty=4))
T['pearlhollow/spire'] = table(
    pool(2, 4, I('prismarine', 8, 2, 8), I('prismarine_bricks', 6, 2, 6), I('dark_prismarine', 5, 2, 6), I('sea_lantern', 5, 1, 3), I('prismarine_crystals', 6, 3, 8),
         I('nautilus_shell', 5, 1, 2), I('candle', 3, 2, 4)),
    pool(1, 2, I('heart_of_the_sea', 2), I('book', 8, ench=ENCH_SEA), I('conduit', 1), I('aquaculture:neptunium_ingot', 3), I('potion', 5, potion='minecraft:long_water_breathing'),
         I('trident', 1, dmg=(.3, .7))))
T['pearlhollow/whale'] = table(
    pool(3, 5, I('bone', 10, 3, 10), I('bone_block', 6, 1, 4), I('gold_ingot', 8, 2, 6), I('emerald', 8, 2, 6), I('nautilus_shell', 6, 1, 3), I('prismarine_crystals', 5, 3, 8),
         I('aquaculture:neptunium_nugget', 5, 2, 6), I('diamond', 3, 1, 2)),
    pool(1, 2, I('aquaculture:neptunium_ingot', 6, 1, 2), I('aquaculture:neptunes_bounty', 3), I('heart_of_the_sea', 3), I('golden_apple', 5),
         I('enchanted_golden_apple', 1), I('music_disc_wait', 2), I('aquaculture:treasure_chest', 2), I('book', 6, lvl=(25, 35)),
         I('artifacts:charm_of_sinking', 1), I('artifacts:anglers_hat', 1)))
# ------------------------------------------------------------------ the Drowned Cathedral
T['drowned_cathedral/altar'] = table(
    pool(3, 5, I('gold_ingot', 12, 2, 7), I('gold_nugget', 10, 6, 18), I('candle', 8, 2, 6), I('white_candle', 6, 2, 6), I('emerald', 8, 1, 4), I('golden_carrot', 6, 2, 6),
         I('glistering_melon_slice', 4, 1, 4), I('lapis_lazuli', 6, 3, 9), I('gold_block', 2)),
    pool(1, 2, I('book', 10, ench=ENCH_HOLY), I('golden_apple', 6), I('enchanted_golden_apple', 1), I('totem_of_undying', 1), I('artifacts:cross_necklace', 2),
         I('irons_spellbooks:blank_rune', 3), I('irons_spellbooks:rare_ink', 3), I('golden_helmet', 3, ench=[], title='Bishop\'s Mitre')))
T['drowned_cathedral/crypt'] = table(
    pool(3, 6, I('bone', 14, 2, 8), I('rotten_flesh', 10, 2, 6), I('iron_nugget', 8, 3, 9), I('gold_nugget', 6, 2, 8), I('cobweb', 4, 1, 3), I('candle', 4, 1, 3),
         I('skeleton_skull', 2), I('chainmail_helmet', 4, dmg=(.2, .6)), I('chainmail_chestplate', 3, dmg=(.2, .6)), *RUSTED),
    pool(0, 1, I('book', 6, ench=ENCH_HOLY), I('artifacts:obsidian_skull', 1), I('irons_spellbooks:arcane_essence', 4, 2, 6), I('name_tag', 3), I('golden_sword', 3, ench=[]), empty=4))
T['drowned_cathedral/reliquary'] = table(
    pool(2, 4, I('gold_nugget', 12, 4, 12), I('candle', 8, 1, 4), I('paper', 6, 2, 6), I('book', 5), I('emerald', 6, 1, 3), I('amethyst_shard', 5, 1, 4), I('glow_berries', 4, 2, 6)),
    pool(1, 1, I('golden_apple', 4), I('writable_book', 3), I('gold_ingot', 6, 1, 3), I('artifacts:cross_necklace', 1), I('book', 4, ench=ENCH_HOLY)))
T['drowned_cathedral/vestry'] = table(
    pool(3, 5, I('purple_wool', 8, 2, 6), I('white_wool', 8, 2, 6), I('purple_carpet', 6, 2, 6), I('candle', 8, 2, 6), I('purple_candle', 5, 1, 4), I('paper', 6, 2, 8),
         I('ink_sac', 5, 1, 4), I('feather', 5, 1, 4), I('book', 6, 1, 3), I('gold_nugget', 6, 3, 9)),
    pool(0, 1, I('leather_chestplate', 5, title="Acolyte's Robe"), I('irons_spellbooks:magic_cloth', 3), I('irons_spellbooks:common_ink', 4, 1, 3), I('golden_apple', 2), empty=3))
T['drowned_cathedral/belfry'] = table(
    pool(2, 4, I('rope' if False else 'string', 8, 3, 9), I('iron_ingot', 6, 1, 4), I('copper_ingot', 8, 2, 8), I('chain', 6, 2, 6), I('lead', 4, 1, 2), I('candle', 4, 1, 3)),
    pool(0, 1, I('bell', 3), I('spyglass', 4), I('book', 3, ench=[]), I('heart_of_the_sea', 1), empty=3))
# ------------------------------------------------------------------ Vel'Mara
T['velmara/house'] = table(
    pool(3, 6, I('prismarine_shard', 10, 2, 8), I('prismarine_crystals', 6, 1, 5), I('gold_nugget', 10, 3, 10), I('sea_pickle', 6, 1, 4), I('kelp', 6, 2, 8),
         I('dried_kelp', 6, 2, 8), I('bowl', 4, 1, 3), I('candle', 4, 1, 3), I('bone', 6, 1, 4), I('angler_pottery_sherd', 2), I('shelter_pottery_sherd', 2),
         I('heart_pottery_sherd', 1), I('ink_sac', 5, 1, 4), I('iron_nugget', 6, 3, 9), I('cooked_cod', 4, 1, 4)),
    pool(0, 1, I('emerald', 6, 1, 3), I('gold_ingot', 5, 1, 3), I('nautilus_shell', 4), I('golden_carrot', 4, 1, 4), I('potion', 4, potion='minecraft:water_breathing'),
         I('trident', 1, dmg=(.1, .4)), I('aquaculture:message_in_a_bottle', 2), empty=5))
T['velmara/library'] = table(
    pool(3, 6, I('book', 14, 1, 4), I('paper', 12, 2, 8), I('writable_book', 4), I('ink_sac', 6, 1, 4), I('glow_ink_sac', 4, 1, 3), I('feather', 6, 1, 4),
         I('candle', 5, 1, 4), I('lapis_lazuli', 5, 2, 8), I('compass', 3), I('clock', 2), I('spyglass', 2), I('irons_spellbooks:common_ink', 4, 1, 3)),
    pool(1, 2, I('book', 12, ench=ENCH_SEA + ENCH_HOLY), I('book', 4, lvl=(20, 30)), I('irons_spellbooks:copper_spell_book', 2), I('irons_spellbooks:arcane_essence', 4, 2, 6),
         I('irons_spellbooks:rare_ink', 2), I('map', 3, mapto='aof_buddies:on_cathedral_maps', title='Chart of the Drowned Cathedral'), I('experience_bottle', 4, 2, 6)))
T['velmara/temple'] = table(
    pool(3, 5, I('gold_ingot', 10, 2, 6), I('gold_nugget', 10, 5, 15), I('candle', 6, 2, 6), I('lapis_lazuli', 6, 3, 9), I('prismarine_crystals', 6, 2, 6),
         I('amethyst_shard', 5, 2, 6), I('emerald', 6, 1, 4), I('golden_carrot', 4, 2, 5)),
    pool(1, 1, I('golden_apple', 8), I('book', 8, ench=ENCH_HOLY + ENCH_SEA), I('totem_of_undying', 1), I('trident', 2, dmg=(.4, .8)), I('irons_spellbooks:blank_rune', 3),
         I('heart_of_the_sea', 1), I('artifacts:cross_necklace', 1)))
T['velmara/tower'] = table(
    pool(3, 5, I('arrow', 12, 6, 18), I('iron_ingot', 8, 1, 4), I('iron_nugget', 8, 4, 12), I('prismarine_shard', 6, 2, 6), I('string', 6, 2, 6), I('chain', 4, 1, 4),
         I('crossbow', 4, dmg=(.3, .8)), I('bow', 4, dmg=(.3, .8)), I('shield', 3, dmg=(.3, .8)), *KNIGHT_ARMS[:4]),
    pool(0, 1, I('trident', 3, dmg=(.3, .8), ench=['minecraft:impaling', 'minecraft:loyalty']), I('iron_sword', 4, ench=ENCH_WAR), I('magistuarmory:noble_sword', 2, dmg=(.4, .8)),
         I('turtle_helmet', 2), I('aquaculture:neptunium_sword', 1), empty=3))
T['velmara/treasury'] = table(
    pool(6, 9, I('gold_ingot', 14, 6, 16), I('gold_block', 4, 1, 3), I('diamond', 8, 2, 5), I('emerald', 10, 3, 9), I('gold_nugget', 10, 10, 30),
         I('prismarine_crystals', 6, 4, 10), I('lapis_block', 3, 1, 2), I('amethyst_shard', 5, 3, 8), I('golden_apple', 4)),
    pool(1, 2, I('heart_of_the_sea', 3), I('enchanted_golden_apple', 2), I('trident', 3, ench=[]), I('golden_helmet', 3, ench=[], title="A Steward's Circlet"),
         I('aquaculture:neptunium_ingot', 4, 1, 3), I('book', 6, lvl=(25, 35)), I('artifacts:crystal_heart', 1), I('artifacts:lucky_scarf', 1), I('music_disc_otherside', 1)))
T['velmara/throne'] = table(
    pool(6, 10, I('gold_block', 8, 1, 4), I('gold_ingot', 12, 6, 16), I('diamond', 10, 3, 7), I('emerald_block', 3, 1, 2), I('emerald', 8, 4, 10),
         I('prismarine_crystals', 6, 6, 14), I('sea_lantern', 4, 2, 4), I('golden_apple', 6, 1, 2)),
    pool(2, 3, I('heart_of_the_sea', 6), I('enchanted_golden_apple', 3), I('trident', 5, lvl=(30, 39), title='Trident of the Drowned King'),
         I('golden_helmet', 3, lvl=(25, 35), title="The Drowned King's Crown", lore=['Still cold from the deep.']),
         I('aquaculture:neptunium_helmet', 2), I('aquaculture:neptunium_chestplate', 1), I('aquaculture:neptunium_leggings', 2), I('aquaculture:neptunium_boots', 2),
         I('book', 6, lvl=(30, 39)), I('totem_of_undying', 2), I('artifacts:crystal_heart', 1), I('conduit', 2)))
# ------------------------------------------------------------------ the tourney field
T['tourney_camp/pavilion'] = table(
    pool(3, 5, *CAMP_FOOD[:6], I('white_banner', 4), I('red_banner', 3), I('blue_banner', 3), I('red_wool', 4, 1, 4), I('yellow_wool', 4, 1, 4), I('leather', 6, 1, 4),
         I('string', 5, 1, 4), I('candle', 3, 1, 3), I('saddle', 2), *COIN[:2]),
    pool(0, 1, *KNIGHT_ARMS, I('iron_horse_armor', 3), I('golden_horse_armor', 2), I('name_tag', 2), empty=5))
T['tourney_camp/armory'] = table(
    pool(3, 5, *KNIGHT_ARMS, I('shield', 6, dmg=(.5, 1)), I('iron_sword', 5, dmg=(.5, 1)), I('stick', 6, 2, 8), I('iron_ingot', 6, 1, 4), I('leather', 5, 1, 4)),
    pool(0, 1, I('iron_horse_armor', 4), I('diamond_horse_armor', 1), I('magistuarmory:noble_sword', 2), I('iron_sword', 4, ench=ENCH_WAR), empty=3))
T['tourney_camp/lord'] = table(
    pool(3, 5, I('gold_ingot', 8, 1, 4), I('gold_nugget', 10, 4, 12), I('emerald', 10, 2, 6), I('cake', 3), I('golden_carrot', 6, 2, 6), I('farmersdelight:honey_glazed_ham', 3),
         I('honey_bottle', 4, 1, 3), I('farmersdelight:apple_cider', 4, 1, 3), I('paper', 4, 1, 4)),
    pool(1, 1, I('golden_apple', 5), I('golden_horse_armor', 4), I('book', 4, ench=ENCH_WAR), I('magistuarmory:noble_sword', 3, ench=[]), I('magistuarmory:armet', 2),
         I('diamond', 3, 1, 2), I('name_tag', 3)))
T['tourney_camp/supply'] = table(
    pool(4, 7, *CAMP_FOOD, I('wheat', 6, 4, 12), I('hay_block', 4, 1, 3), I('farmersdelight:horse_feed', 4, 1, 3), I('arrow', 6, 4, 12), I('torch', 6, 2, 8),
         I('coal', 5, 2, 6), I('lead', 3, 1, 2), I('string', 4, 2, 6), I('iron_nugget', 5, 2, 8)))
# ------------------------------------------------------------------ the road fort
T['road_fort/barracks'] = table(
    pool(3, 5, *CAMP_FOOD[:5], I('arrow', 8, 4, 12), I('torch', 6, 2, 6), I('leather', 4, 1, 3), I('string', 4, 1, 4), I('iron_nugget', 6, 2, 8), I('paper', 3, 1, 3),
         I('leather_boots', 3, dmg=(.4, .9)), I('leather_helmet', 3, dmg=(.4, .9))),
    pool(0, 1, *KNIGHT_ARMS[:6], I('emerald', 6, 1, 2), empty=5))
T['road_fort/armory'] = table(
    pool(3, 6, *KNIGHT_ARMS, I('crossbow', 5, dmg=(.5, 1)), I('bow', 5, dmg=(.5, 1)), I('arrow', 10, 8, 24), I('shield', 6, dmg=(.5, 1)), I('iron_ingot', 5, 2, 5),
         I('chainmail_chestplate', 3, dmg=(.5, 1)), I('chainmail_helmet', 3, dmg=(.5, 1))),
    pool(0, 1, I('iron_sword', 5, ench=ENCH_WAR), I('crossbow', 4, ench=['minecraft:quick_charge', 'minecraft:piercing', 'minecraft:multishot']), I('book', 3, ench=ENCH_WAR), empty=2))
T['road_fort/cookhouse'] = table(
    pool(4, 7, *CAMP_FOOD, I('farmersdelight:onion', 6, 2, 6), I('farmersdelight:cabbage', 6, 1, 4), I('farmersdelight:tomato', 6, 2, 6), I('farmersdelight:rice', 5, 2, 8),
         I('carrot', 6, 2, 6), I('potato', 6, 2, 6), I('salt' if False else 'sugar', 4, 1, 4), I('egg', 5, 2, 6), I('milk_bucket', 2), I('bowl', 5, 2, 4), I('coal', 5, 2, 6)),
    pool(0, 1, I('farmersdelight:iron_knife', 4), I('farmersdelight:cooking_pot', 1), I('farmersdelight:skillet', 2), I('cake', 2), empty=3))
T['road_fort/watch'] = table(
    pool(2, 4, I('arrow', 10, 6, 16), I('bread', 6, 1, 3), I('torch', 6, 2, 6), I('coal', 4, 1, 4), I('flint_and_steel', 3), I('paper', 3, 1, 2)),
    pool(1, 1, I('spyglass', 8), I('map', 4, mapto='aof_buddies:on_camp_maps', title='Patrol Map'), I('bell', 2), I('crossbow', 3, dmg=(.5, 1)), I('goat_horn', 2)))
T['road_fort/captain'] = table(
    pool(3, 5, I('paper', 6, 2, 6), I('book', 5), I('writable_book', 3), I('ink_sac', 4, 1, 3), I('candle', 4, 1, 3), I('emerald', 8, 2, 5), I('gold_ingot', 5, 1, 3),
         I('compass', 4), *CAMP_FOOD[:3]),
    pool(1, 1, I('magistuarmory:noble_sword', 3, dmg=(.6, 1)), I('magistuarmory:armet', 3), I('magistuarmory:brigandine_chestplate', 3), I('iron_horse_armor', 3),
         I('book', 3, ench=ENCH_WAR), I('aof_buddies:courier_horn', 1)))
# ------------------------------------------------------------------ the stream camp
T['stream_camp/tent'] = table(
    pool(3, 5, *CAMP_FOOD[:6], I('leather', 4, 1, 3), I('string', 4, 1, 4), I('torch', 5, 2, 6), I('stick', 5, 2, 8), I('flint', 4, 1, 3), I('iron_nugget', 4, 2, 6)),
    pool(0, 1, *KNIGHT_ARMS[:5], I('emerald', 5, 1, 2), I('saddle', 2), empty=4))
T['stream_camp/fishing'] = table(
    pool(3, 6, *FISH, I('aquaculture:worm', 8, 2, 8), I('aquaculture:fishing_line', 5), I('aquaculture:bobber', 3), I('aquaculture:iron_hook', 4), I('string', 5, 2, 6),
         I('aquaculture:tin_can', 2), I('aquaculture:fish_bones', 3, 1, 4), I('bucket', 3), I('salmon_bucket', 2)),
    pool(0, 1, I('fishing_rod', 6, ench=['minecraft:lure', 'minecraft:luck_of_the_sea']), I('aquaculture:iron_fishing_rod', 4), I('aquaculture:iron_fillet_knife', 3),
         I('aquaculture:box', 3), I('artifacts:anglers_hat', 1), empty=3))
T['stream_camp/supply'] = T['tourney_camp/supply']
# ------------------------------------------------------------------ the old siege camp
T['siege_camp/quartermaster'] = table(
    pool(3, 6, I('cobblestone', 8, 4, 12), I('gunpowder', 6, 1, 5), I('arrow', 8, 4, 14), I('string', 5, 1, 4), I('rotten_flesh', 4, 1, 4), I('iron_nugget', 6, 2, 8),
         I('stick', 6, 2, 8), I('torch', 5, 1, 4), I('chain', 4, 1, 3), I('bone', 4, 1, 4), *RUSTED),
    pool(0, 1, I('tnt', 2), I('crossbow', 4, dmg=(.2, .6)), I('map', 2, mapto='aof_buddies:on_camp_maps', title='A Siege Plan'), I('book', 2, ench=ENCH_WAR), empty=3))
T['siege_camp/tent'] = table(
    pool(2, 4, I('rotten_flesh', 8, 1, 4), I('bone', 8, 1, 4), I('string', 6, 1, 3), I('leather', 4, 1, 2), I('cobweb', 3), I('iron_nugget', 5, 1, 5), I('paper', 3, 1, 2),
         I('leather_helmet', 3, dmg=(.1, .4)), I('candle', 3)),
    pool(0, 1, *RUSTED, I('emerald', 4), I('name_tag', 2), empty=4))
T['siege_camp/grave'] = table(
    pool(2, 4, I('bone', 12, 2, 6), I('rotten_flesh', 8, 1, 3), I('iron_nugget', 6, 1, 6), I('gold_nugget', 4, 1, 5), I('poppy', 4, 1, 3), I('candle', 3)),
    pool(1, 1, *RUSTED, I('chainmail_helmet', 4, dmg=(.1, .4)), I('iron_sword', 3, dmg=(.1, .4)), I('artifacts:cross_necklace', 1), I('artifacts:superstitious_hat', 1)))
T['siege_camp/captain'] = table(
    pool(2, 4, I('paper', 6, 2, 6), I('book', 4), I('compass', 3), I('emerald', 6, 1, 4), I('gold_ingot', 4, 1, 3), I('candle', 4, 1, 3), I('ink_sac', 3, 1, 2)),
    pool(1, 1, I('magistuarmory:rustedgreathelm', 4), I('magistuarmory:noble_sword', 3, dmg=(.2, .6)), I('book', 4, ench=ENCH_WAR),
         I('map', 3, mapto='aof_buddies:on_camp_maps', title="The Captain's Map"), I('aof_buddies:courier_horn', 1)))
# ------------------------------------------------------------------ the deserters' hideout
T['deserter_hideout/stash'] = table(
    pool(4, 7, I('gold_ingot', 8, 1, 5), I('emerald', 10, 2, 6), I('iron_ingot', 8, 1, 5), I('gold_nugget', 8, 4, 12), I('leather', 6, 2, 6), I('saddle', 4),
         I('lead', 4, 1, 2), I('wheat', 4, 3, 9), I('bread', 6, 2, 5), I('cooked_beef', 5, 1, 4), I('farmersdelight:apple_cider' , 3, 1, 2), I('honey_bottle', 3, 1, 2)),
    pool(1, 2, I('iron_horse_armor', 5), I('golden_horse_armor', 3), I('diamond', 3, 1, 2), I('magistuarmory:brigandine_chestplate', 3), I('book', 3, ench=ENCH_WAR),
         I('golden_apple', 2), I('artifacts:lucky_scarf', 1), I('artifacts:villager_hat', 1)))
T['deserter_hideout/loot'] = table(
    pool(3, 5, *KNIGHT_ARMS, *RUSTED, I('arrow', 8, 4, 12), I('crossbow', 5, dmg=(.4, .9)), I('iron_ingot', 4, 1, 3)),
    pool(0, 1, I('iron_sword', 4, ench=ENCH_WAR), I('magistuarmory:noble_sword', 2), I('shield', 4, dmg=(.5, 1)), empty=2))
T['deserter_hideout/lookout'] = table(
    pool(2, 4, I('arrow', 10, 4, 12), I('bread', 6, 1, 3), I('torch', 5, 1, 4), I('coal', 4, 1, 3), I('string', 4, 1, 3), I('rotten_flesh', 3, 1, 2)),
    pool(1, 1, I('spyglass', 6), I('crossbow', 4, dmg=(.4, .9)), I('goat_horn', 2), I('map', 3, mapto='aof_buddies:on_camp_maps', title='Marked Road')))
T['deserter_hideout/captain'] = table(
    pool(3, 5, I('gold_ingot', 6, 2, 6), I('emerald', 8, 3, 8), I('paper', 4, 1, 3), I('book', 3), I('candle', 3, 1, 3), I('farmersdelight:apple_cider', 3, 1, 2), I('cooked_beef', 4, 1, 3)),
    pool(1, 1, I('magistuarmory:noble_sword', 4, ench=ENCH_WAR), I('magistuarmory:armet', 3, ench=[]), I('diamond', 4, 1, 3), I('golden_apple', 3),
         I('iron_horse_armor', 3), I('book', 3, lvl=(15, 25))))

TAGS = {'on_velmara_maps': ['aof_buddies:great_city'], 'on_cathedral_maps': ['aof_buddies:drowned_cathedral'],
        'on_camp_maps': ['aof_buddies:knight_camp', 'aof_buddies:deserter_camp']}


def items_in(obj):
    if isinstance(obj, dict):
        if obj.get('type') == 'minecraft:item': yield obj['name']
        for v in obj.values(): yield from items_in(v)
    elif isinstance(obj, list):
        for v in obj: yield from items_in(v)


if __name__ == '__main__':
    D, wl = sys.argv[1], sys.argv[2]
    ok = set(open(wl).read().split())
    bad = sorted({(k, n) for k, t in T.items() for n in items_in(t) if n not in ok})
    if bad:
        for b in bad: print('NOT VERIFIED', b)
        sys.exit(1)
    for k, t in T.items():
        p = os.path.join(D, 'loot_tables', 'chests', k + '.json'); os.makedirs(os.path.dirname(p), exist_ok=True)
        json.dump(t, open(p, 'w'), indent=2)
    for k, v in TAGS.items():
        p = os.path.join(D, 'tags', 'worldgen', 'structure', k + '.json'); os.makedirs(os.path.dirname(p), exist_ok=True)
        json.dump({'replace': False, 'values': v}, open(p, 'w'), indent=2)
    print(len(T), 'tables,', sum(len(list(items_in(t))) for t in T.values()), 'entries, all ids verified')

"""Chapter III: Legends of the Deep. Dragons up the middle (Ice and Fire), with the other realms, the deep caves, the
sea and the great bosses of the world on each side."""
from questlib import *

ch = Chapter('j3_legends_of_the_deep', 'Legends of the Deep', numeral='III', group='The Journey', icon='iceandfire:dragonbone',
             subtitle='Other realms, great beasts and dragons.')
for k, lab, col in [('hub', None, 'teal'), ('main', None, 'gold'), ('goal', None, 'gold'), ('path', 'YOUR PATH', 'violet'),
                    ('twilight', 'THE TWILIGHT FOREST', 'green'), ('aether', 'THE AETHER', 'sky'),
                    ('darker', 'DEEPER AND DARKER', 'teal'), ('caves', 'ALEX\'S CAVES', 'amber'),
                    ('sea', 'THE SEA', 'sky'), ('iaf', 'CREATURES OF MYTH', 'crimson'),
                    ('cataclysm', 'CATACLYSM', 'crimson'), ('beasts', 'BEASTS OF LEGEND', 'stone'),
                    ('souls', 'SOULS AND CHAOS', 'violet'), ('httyd', 'DRAGON RIDERS', 'gold')]:
    ch.section(k, lab, col, label_at=(-2.9, 2.6) if k == 'path' else None)

ch.q('hub', 'Legends of the Deep', 'aof_buddies:book_of_creatures', at=(0, 0), section='hub', shape='gear', size=2.0,
     tasks=[item('aof_buddies:book_of_creatures')], rewards=[crate('rare')], subtitle='Chapter III',
     desc=['The world is full of things bigger than you: bosses in their lairs, realms through strange portals, and '
           'dragons.',
           '',
           'The Book of Creatures fills in as you meet them, with what each one drops and how to fight it. Bring '
           'friends: most of this chapter is easier together.'])
ch.q('bestiary', 'The Bestiary', 'iceandfire:bestiary', at=(0, -2.4), section='main', deps=['hub'],
     tasks=[item('iceandfire:bestiary')], rewards=[xp(50)],
     desc=['The Ice and Fire bestiary describes dragons and the other creatures of myth. Add a creature\'s drop to it to '
           'unlock its page.'])
ch.q('dragonbone', 'Dragon Remains', 'iceandfire:dragonbone', at=(0, -4.8), section='main', deps=['bestiary'],
     tasks=[item('iceandfire:dragonbone', 8)], rewards=[xp(80)],
     desc=['Dead dragons leave skeletons in the world, and their bones make strong weapons and a bow.'])
ch.q('dragon', 'Slay a Dragon', 'iceandfire:dragon_skull_fire', at=(0, -7.2), section='main', deps=['dragonbone'], shape='hexagon', size=1.6,
     tasks=[kill('iceandfire:fire_dragon')], rewards=[crate('epic'), progress(150), xp(300)], subtitle='Milestone',
     desc=['Fire dragons nest in hills and mountains, ice dragons in snow, lightning dragons in deserts and badlands. '
           'Adults guard a hoard of gold.',
           '',
           'Fire resistance and strong armour help, and a team helps most.'])
ch.q('forge', 'The Dragon Forge', 'iceandfire:dragonforge_fire_core',
     at=(0, -9.6), section='main', deps=['dragon'],
     tasks=[item('iceandfire:dragonforge_fire_core'), item('iceandfire:dragonforge_fire_brick', 16)], rewards=[xp(150)],
     desc=['A dragon forge melts iron and dragon blood into dragonsteel. It only works while a dragon breathes fire on '
           'it, so you need a tame dragon of that kind.'])
ch.q('dragonsteel', 'Dragonsteel', 'iceandfire:dragonsteel_fire_ingot', at=(0, -11.4), section='goal', deps=['forge'], shape='hexagon', size=1.8,
     tasks=[item('iceandfire:dragonsteel_fire_ingot', 4)], rewards=[crate('legendary'), progress(200), xp(400)], subtitle='Chapter goal',
     desc=['Dragonsteel makes the strongest weapons and armour in the world below the End.',
           '',
           'Chapter IV, The End and Beyond, starts with finding the eyes to open the End portal.'])

ch.q('rank5', 'Rank V', 'aof_buddies:emblem_human', at=(0, 2.6), section='path', deps=['hub'], shape='hexagon', size=1.4,
     tasks=[adv('aof_buddies:path/rank_5')], rewards=[crate('epic'), xp(150)],
     desc=['Rank V is the top of your path. Your signature ability is at its strongest.'])

L, R = (-1.8, 0), (1.8, 0)
K = lambda e, n=1: [kill(e, n)]

# ---- beside the hub: the two realms
ch.row('twilight', 'hub', (-2.2, 0), step=L, entries=[
    ('tf_portal', 'The Twilight Forest', 'twilightforest:magic_map', [dim('twilightforest:twilight_forest')], [give('twilightforest:magic_map'), xp(60)],
     ['Throw a diamond into a pool of water ringed with flowers to open a portal to the Twilight Forest.',
      '',
      'Its bosses are meant to be fought in order. Each one lifts a curse on the next part of the forest.']),
    ('naga', 'The Naga', 'twilightforest:naga_scale', K('twilightforest:naga'), [xp(80)],
     ['The Naga coils in a stone courtyard. Its scales make good armour.']),
    ('lich', 'The Lich', 'twilightforest:lifedrain_scepter', K('twilightforest:lich'), [xp(100)],
     ['The Lich waits at the top of its tower. Hit its fireballs back at it to break its shields.']),
    ('minoshroom', 'The Minoshroom', 'twilightforest:diamond_minotaur_axe', K('twilightforest:minoshroom'), [xp(100)],
     ['The Minoshroom is deep in the Labyrinth under the swamp.']),
    ('hydra', 'The Hydra', 'twilightforest:fiery_blood', K('twilightforest:hydra'), [xp(120)],
     ['The Hydra lives in the Fire Swamp. Its blood makes fiery ingots.']),
    ('knight_phantom', 'The Knight Phantoms', 'twilightforest:knightmetal_ingot', K('twilightforest:knight_phantom', 6), [xp(120)],
     ['Six Knight Phantoms guard the stronghold in the Dark Forest. Knightmetal from the stronghold makes good gear.']),
    ('ur_ghast', 'The Ur-Ghast', 'twilightforest:fiery_ingot', K('twilightforest:ur_ghast'), [xp(150)],
     ['The Ur-Ghast rules the Dark Tower. Its tears make fiery gear.']),
    ('yeti', 'The Alpha Yeti', 'twilightforest:alpha_yeti_fur', K('twilightforest:alpha_yeti'), [xp(120)],
     ['The Alpha Yeti\'s cave is in the Snowy Forest. Its fur makes warm, strong armour.']),
    ('snow_queen', 'The Snow Queen', 'twilightforest:ice_bomb', K('twilightforest:snow_queen'), [crate('epic'), xp(200)],
     ['The Snow Queen is at the top of the Aurora Palace in the Glacier, and the last boss of the forest so far.']),
])
ch.row('aether', 'hub', (2.2, 0), step=R, entries=[
    ('aether_portal', 'The Aether', 'aether:skyroot_pickaxe', [dim('aether:the_aether')], [xp(60)],
     ['Build a frame of glowstone like a Nether portal and pour water into it to reach the Aether, a realm of floating '
      'islands.']),
    ('zanite', 'Zanite', 'aether:zanite_gemstone', [item('aether:zanite_gemstone', 4), item('aether:ambrosium_shard', 8)], [xp(50)],
     ['Zanite gear gets stronger as it wears down. Ambrosium fuels the Aether\'s furnace and its altar.']),
    ('altar', 'The Altar', 'aether:altar', [item('aether:altar')], [xp(50)],
     ['The altar uses ambrosium to enchant Aether items and repair tools.']),
    ('slider', 'The Slider', 'aether:bronze_dungeon_key', K('aether:slider'), [xp(100)],
     ['The Slider is a stone block that wakes when you hit it, deep in the bronze dungeon. Only a pickaxe hurts it.']),
    ('valkyrie', 'The Valkyrie Queen', 'aether:silver_dungeon_key', K('aether:valkyrie_queen'), [xp(120)],
     ['The Valkyrie Queen rules the silver dungeon in the clouds. Speak to her to start the fight.']),
    ('sun_spirit', 'The Sun Spirit', 'aether:gold_dungeon_key', K('aether:sun_spirit'), [xp(150)],
     ['The Sun Spirit waits in the gold dungeon on a burning island. Turn its own ice crystals back at it.']),
    ('gravitite', 'Gravitite', 'aether:enchanted_gravitite', [item('aether:enchanted_gravitite', 4)], [xp(80)],
     ['Enchanted gravitite makes the Aether\'s best gear. Gravitite armour lets you jump very high.']),
    ('skyjade', 'Deeper Skies', 'deep_aether:skyjade', [item('deep_aether:skyjade', 4), item('aether_redux:veridium_ingot', 2)],
     [crate('epic'), xp(120)],
     ['Deep Aether and Aether Redux add more biomes, ores and gear: skyjade from the yagroot swamps, veridium from the '
      'sky caves.']),
])

# ---- beside the bestiary: the deep caves
ch.row('darker', 'bestiary', (-2.2, -2.4), step=L, entries=[
    ('warden_heart', 'The Heart of the Deep', 'deeperdarker:heart_of_the_deep', [item('deeperdarker:heart_of_the_deep')], [xp(100)],
     ['Ancient cities hold the way to the Otherside. A warden drops the heart of the deep, which lights the portal frame '
      'there.']),
    ('otherside', 'The Otherside', 'deeperdarker:soul_crystal', [dim('deeperdarker:otherside'), item('deeperdarker:soul_crystal')],
     [xp(100)],
     ['The Otherside is a dark realm of sculk. Move slowly: everything there hears you.']),
    ('resonarium', 'Resonarium', 'deeperdarker:resonarium_chestplate', [item('deeperdarker:resonarium', 4)], [xp(80)],
     ['Resonarium from the Otherside makes gear that hits harder the louder you are.']),
    ('warden_gear', 'Warden Gear', 'deeperdarker:warden_carapace', [item('deeperdarker:warden_carapace', 4)], [xp(120)],
     ['Warden carapace upgrades netherite into warden gear at a smithing table.']),
    ('sonorous', 'The Sonorous Staff', 'deeperdarker:sonorous_staff', [item('deeperdarker:sonorous_staff')], [crate('epic'), xp(150)],
     ['The sonorous staff fires the warden\'s sonic boom.']),
])
ch.row('caves', 'bestiary', (2.2, -2.4), step=R, entries=[
    ('cave_map', 'A Cave Map', 'alexscaves:cave_map', [item('alexscaves:cave_tablet')], [xp(50)],
     ['Alex\'s Caves adds five huge cave biomes deep underground. Cave tablets, found in caves and ruins, show the way: '
      'trade one to a cartographer for a map to that biome.']),
    ('magnetic', 'Magnetic Caves', 'alexscaves:azure_neodymium_ingot',
     [item('alexscaves:azure_neodymium_ingot'), item('alexscaves:scarlet_neodymium_ingot')], [xp(80)],
     ['The magnetic caves hold azure and scarlet neodymium, which push and pull each other. The galena gauntlet lifts '
      'metal blocks and mobs.']),
    ('primordial', 'Primordial Caves', 'alexscaves:dinosaur_chop', [item('alexscaves:dinosaur_chop')], [xp(80)],
     ['Dinosaurs live in the primordial caves, under a glowing sky of rock. Some can be tamed and ridden.']),
    ('toxic', 'Toxic Caves', 'alexscaves:hazmat_mask', [item('alexscaves:hazmat_mask'), item('alexscaves:fissile_core')], [xp(80)],
     ['The toxic caves are radioactive. A hazmat suit keeps you safe.']),
    ('abyss', 'The Abyssal Chasm', 'alexscaves:diving_helmet', [item('alexscaves:diving_helmet')], [xp(80)],
     ['The abyssal chasm is a deep, dark sea under the ocean floor. Diving gear lets you breathe and see down there.']),
    ('forlorn', 'Forlorn Hollows', 'alexscaves:dreadbow', [item('alexscaves:dreadbow')], [xp(100)],
     ['The forlorn hollows are the darkest caves of all. The dreadbow is made from what lives there.']),
    ('caves_boss', 'The Luxtructosaurus', 'alexscaves:primordial_helmet', K('alexscaves:luxtructosaurus'), [crate('epic'), xp(200)],
     ['The Luxtructosaurus is a burning giant found in the primordial caves\' volcanoes.']),
], free=True)

# ---- beside the dragon bones
ch.row('sea', 'dragonbone', (-2.2, -4.8), step=L, entries=[
    ('frozen_key', 'The Ship Graveyard', 'aquamirae:frozen_key', [item('aquamirae:frozen_key')], [xp(60)],
     ['Aquamirae\'s ice maze hides frozen chests. Frozen keys open them.']),
    ('cornelia', 'Captain Cornelia', 'aquamirae:fin', K('aquamirae:captain_cornelia'), [xp(120)],
     ['Captain Cornelia sails the frozen seas. Ring the shell horn on her ship\'s deck to call her.']),
    ('maze_mother', 'The Maze Mother', 'aquamirae:abyssal_heaume', K('aquamirae:maze_mother'), [xp(120)],
     ['The Maze Mother guards the ice maze. Her drops make abyssal armour.']),
    ('kraken', 'The Kraken', 'block_factorys_bosses:kraken_tooth', K('block_factorys_bosses:kraken'), [xp(150)],
     ['The Kraken rises at sea near sunken ships. Its teeth make the kraken trident.']),
    ('leviathan', 'The Leviathan', 'cataclysm:tidal_claws', K('cataclysm:the_leviathan'), [crate('epic'), xp(250)],
     ['The Leviathan lives in the sunken city deep under the ocean. Bring water breathing and a lot of armour.']),
], free=True)
ch.row('iaf', 'dragonbone', (2.2, -4.8), step=R, entries=[
    ('cyclops', 'The Cyclops', 'iceandfire:cyclops_eye', K('iceandfire:cyclops'), [xp(100)],
     ['Cyclopes keep sheep near their caves by the shore. Their eye works as a light that weakens nearby monsters.']),
    ('myrmex', 'Myrmex Hives', 'iceandfire:myrmex_desert_resin', [item('iceandfire:myrmex_desert_resin', 4)], [xp(80)],
     ['Myrmex are giant ants that build hives under deserts and jungles. Their resin and chitin make armour.']),
    ('ice_hydra', 'The Hydra', 'iceandfire:hydra_heart', K('iceandfire:hydra'), [xp(150)],
     ['The Ice and Fire hydra lives in swamps. Every head you cut off grows back as two unless you burn it.']),
    ('serpent', 'The Sea Serpent', 'iceandfire:sea_serpent_fang', K('iceandfire:sea_serpent'), [crate('rare'), xp(150)],
     ['Sea serpents swim in deep oceans. Their scales make armour that lets you breathe under water.']),
], free=True)

# ---- beside Slay a Dragon: the great bosses
ch.row('cataclysm', 'dragon', (-2.2, -7.2), step=L, entries=[
    ('monstrosity', 'The Netherite Monstrosity', 'cataclysm:ancient_metal_ingot', K('cataclysm:netherite_monstrosity'), [xp(200)],
     ['L_Ender\'s Cataclysm adds huge bosses in their own structures. The Netherite Monstrosity sleeps in a soul '
      'black-smith forge in the Nether.']),
    ('ignis', 'Ignis', 'cataclysm:ignitium_ingot', K('cataclysm:ignis'), [xp(250)],
     ['Ignis is a burning knight in the Nether\'s burning arena. Its drops make ignitium.']),
    ('remnant', 'The Ancient Remnant', 'cataclysm:cursium_ingot', K('cataclysm:ancient_remnant'), [xp(250)],
     ['The Ancient Remnant is buried in a desert tomb.']),
    ('harbinger', 'The Harbinger', 'cataclysm:witherite_ingot', K('cataclysm:the_harbinger'), [xp(250)],
     ['The Harbinger is a war machine in a factory deep underground.']),
    ('maledictus', 'Maledictus', 'cataclysm:mechanical_fusion_anvil', K('cataclysm:maledictus'), [xp(250)],
     ['Maledictus haunts a frosted prison in the snowy mountains.']),
    ('scylla', 'Scylla', 'cataclysm:void_core', K('cataclysm:scylla'), [crate('legendary'), xp(300)],
     ['Scylla is a storm-calling boss of the sea, and one of Cataclysm\'s hardest fights.']),
], free=True)
ch.row('beasts', 'dragon', (2.2, -7.2), step=R, entries=[
    ('wroughtnaut', 'The Ferrous Wroughtnaut', 'mowziesmobs:wrought_axe', K('mowziesmobs:ferrous_wroughtnaut'), [xp(150)],
     ['The Wroughtnaut stands in an underground chamber. Hit it in the back after it swings.']),
    ('frostmaw', 'The Frostmaw', 'mowziesmobs:ice_crystal', K('mowziesmobs:frostmaw'), [xp(150)],
     ['The Frostmaw sleeps in snowy biomes. Its ice crystal freezes enemies.']),
    ('umvuthi', 'Umvuthi the Sunbird', 'mowziesmobs:sol_visage', K('mowziesmobs:umvuthi'), [xp(150)],
     ['Umvuthi leads the Umvuthana in the savanna.']),
    ('night_lich', 'The Night Lich', 'bosses_of_mass_destruction:soul_star', K('bosses_of_mass_destruction:lich'), [xp(150)],
     ['Bosses of Mass Destruction: the Night Lich waits at the top of a tower in the snow.']),
    ('void_blossom', 'The Void Blossom', 'bosses_of_mass_destruction:void_thorn', K('bosses_of_mass_destruction:void_blossom'), [xp(150)],
     ['The Void Blossom grows in a cavern deep underground.']),
    ('gauntlet', 'The Gauntlet', 'bosses_of_mass_destruction:obsidian_heart', K('bosses_of_mass_destruction:gauntlet'), [crate('epic'), xp(200)],
     ['The Gauntlet guards an arena in the Nether.']),
], free=True)

# ---- beside the dragon forge
ch.row('souls', 'forge', (-2.2, -9.6), step=L, entries=[
    ('dead_king', 'The Dead King', 'irons_spellbooks:dead_king_phylactery', K('irons_spellbooks:dead_king'), [xp(200)],
     ['The Dead King rests in the catacombs. Defeat him for some of the best magic loot in Iron\'s Spells.']),
    ('moonstone', 'Moonstone', 'soulsweapons:moonstone', [item('soulsweapons:moonstone', 4)], [xp(60)],
     ['Marium\'s Soulslike Weaponry: moonstone ore is the start of its weapons, made at its forge.']),
    ('draugr', 'The Old Champion', 'soulsweapons:moonstone', K('soulsweapons:draugr_boss'), [xp(150)],
     ['The Old Champion\'s remains guard a ruin, with a strong weapon for whoever beats it.']),
    ('moonknight', 'The Fallen Icon', 'soulsweapons:moonlight_greatsword', K('soulsweapons:moonknight'), [xp(200)],
     ['The Fallen Icon fights in two phases and calls down beams of moonlight.']),
    ('chaos_monarch', 'The Chaos Monarch', 'soulsweapons:chaos_crown', K('soulsweapons:chaos_monarch'), [xp(200)],
     ['The Chaos Monarch drops its crown, a strong but cursed reward.']),
    ('dark_metal', 'Dark Metal', 'born_in_chaos_v1:dark_metal_ingot', [item('born_in_chaos_v1:dark_metal_ingot', 4)], [xp(60)],
     ['Born in Chaos fills the nights with new monsters. Dark metal from their drops makes its gear.']),
    ('pumpkinhead', 'Sir Pumpkinhead', 'born_in_chaos_v1:evilometer', K('born_in_chaos_v1:sir_pumpkinhead'), [crate('epic'), xp(200)],
     ['Sir Pumpkinhead rides out on autumn nights at the head of his army.']),
], free=True)
ch.row('httyd', 'forge', (2.2, -9.6), step=R, entries=[
    ('book_dragons', 'The Book of Dragons', 'bookofdragons:book_of_dragons', [item('bookofdragons:book_of_dragons')], [xp(40)],
     ['The Book of Dragons covers the dragons you can train and ride: where they live, what they eat, and how to win '
      'their trust.']),
    ('roost_map', 'Finding a Roost', 'bookofdragons:cliff_roost_map', [item('bookofdragons:cliff_roost_map')], [xp(60)],
     ['Roost maps lead to where each kind of dragon nests.']),
    ('whistle', 'The Dragon Whistle', 'bookofdragons:dragon_whistle', [item('bookofdragons:dragon_whistle')], [xp(80)],
     ['Once you have trained a dragon, the whistle calls it to you.']),
    ('gronckle_iron', 'Gronckle Iron', 'bookofdragons:gronckle_iron', [item('bookofdragons:gronckle_iron', 4), item('bookofdragons:viking_anvil')],
     [xp(80)],
     ['Gronckle iron is the strongest metal of the dragon riders, worked on the viking anvil.']),
    ('scalemail', 'Fireproof Scalemail', 'bookofdragons:fireproof_scalemail', [item('bookofdragons:fireproof_scalemail')],
     [crate('epic'), xp(120)],
     ['Armour made from shed dragon scales shrugs off fire.']),
])

CHAPTER = ch

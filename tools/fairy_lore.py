"""The bosses who carry the twelve eyes and the Crown pieces, and the other big fights whose loot is shared.
Shared by the Adventure Book and the boss script (tools/fairy_bosses_js.py). The old story's pages were removed
(owner, 27 Dec); the new story is in docs/story/."""

# (id, boss display name, entity ids, reward item)
ROUTE = [
    ('p01', 'the Ferrous Wroughtnaut', ['mowziesmobs:ferrous_wroughtnaut'], 'endrem:lost_eye'),
    ('p02', 'the Frostmaw', ['mowziesmobs:frostmaw'], 'endrem:cold_eye'),
    ('p03', 'Umvuthi', ['mowziesmobs:umvuthi'], 'endrem:rogue_eye'),
    ('p04', 'Sir Pumpkinhead', ['born_in_chaos_v1:sir_pumpkinhead', 'born_in_chaos_v1:sir_pumpkinhead_without_horse'], 'endrem:witch_eye'),
    ('p05', 'the Dead King', ['irons_spellbooks:dead_king'], 'endrem:undead_eye'),
    ('p06', 'Captain Cornelia', ['aquamirae:captain_cornelia'], 'endrem:black_eye'),
    ('p07', 'the Twilight Lich', ['twilightforest:lich'], 'endrem:magical_eye'),
    ('p08', 'the Night Lich', ['bosses_of_mass_destruction:lich'], 'endrem:evil_eye'),
    ('p09', 'the Sandworm', ['block_factorys_bosses:sandworm'], 'endrem:exotic_eye'),
    ('p10', 'the Ancient Remnant', ['cataclysm:ancient_remnant'], 'endrem:old_eye'),
    ('p11', 'the Leviathan', ['cataclysm:the_leviathan'], 'endrem:guardian_eye'),
    ('p12', 'the Netherite Monstrosity', ['cataclysm:netherite_monstrosity'], 'endrem:nether_eye'),
    ('p13', 'the Underworld Knight', ['block_factorys_bosses:underworld_knight'], 'kubejs:crown_band'),
    ('p14', 'the Void Blossom', ['bosses_of_mass_destruction:void_blossom'], 'kubejs:crown_jewel'),
    ('p15', 'the Wither', ['minecraft:wither'], 'kubejs:crown_crest'),
    ('p16', 'the Harbinger', ['cataclysm:the_harbinger'], 'kubejs:crown_setting'),
    ('p17', 'the Ender Dragon', ['minecraft:ender_dragon'], 'kubejs:dragons_heart'),
]

# other big fights whose loot is shared the same way (no page, no eye)
OTHER_BOSSES = [
    'cataclysm:ignis', 'cataclysm:ender_guardian', 'cataclysm:maledictus',
    'bosses_of_mass_destruction:gauntlet', 'bosses_of_mass_destruction:obsidilith',
    'block_factorys_bosses:kraken', 'aquamirae:maze_mother',
    'born_in_chaos_v1:lord_pumpkinhead',
    'soulsweapons:moonknight', 'soulsweapons:frost_giant', 'soulsweapons:draugr_boss',
    'soulsweapons:chaos_monarch', 'soulsweapons:accursed_lord_boss',
    'twilightforest:naga', 'twilightforest:minoshroom', 'twilightforest:knight_phantom', 'twilightforest:hydra',
    'twilightforest:ur_ghast', 'twilightforest:alpha_yeti', 'twilightforest:snow_queen',
    'iceandfire:fire_dragon', 'iceandfire:ice_dragon', 'iceandfire:lightning_dragon',
    'iceandfire:sea_serpent', 'iceandfire:myrmex_queen', 'iceandfire:cyclops', 'iceandfire:hydra',
    'aether:slider', 'aether:valkyrie_queen', 'aether:sun_spirit',
    'minecraft:warden', 'minecraft:elder_guardian',
]

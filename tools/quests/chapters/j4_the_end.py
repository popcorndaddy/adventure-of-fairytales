"""Chapter IV: The End and Beyond. The twelve End Remastered eyes (each one from a boss, see
overrides/kubejs/server_scripts/story/boss_route_pages_and_loot.js), the Gatekeeper, the End and its bosses."""
from questlib import *

ch = Chapter('j4_the_end', 'The End and Beyond', numeral='IV', group='The Journey', icon='minecraft:ender_eye',
             subtitle='Twelve eyes, the Gatekeeper and the dragon.')
for k, lab, col in [('hub', None, 'violet'), ('main', None, 'gold'), ('goal', None, 'gold'),
                    ('eyes_a', 'EYES OF THE WORLD', 'teal'), ('eyes_b', 'EYES OF THE DEEP', 'crimson'),
                    ('city', 'END CITIES', 'violet'), ('kitchen', 'END KITCHEN', 'green'),
                    ('cataclysm', 'THE ENDER GUARDIAN', 'crimson'), ('bomd', 'THE OBSIDILITH', 'stone')]:
    ch.section(k, lab, col)

ch.q('hub', 'The Way to the End', 'minecraft:ender_eye', at=(0, 0), section='hub', shape='gear', size=2.0,
     tasks=[check()], rewards=[crate('rare')], subtitle='Chapter IV',
     desc=['The End portal in this world needs twelve different eyes, and they cannot be crafted. Each one is carried '
           'by one of the great bosses of the world, and every player who fights the boss gets their own.',
           '',
           'Any eye that did not come from a boss crumbles to dust. Tick this quest to see which boss holds each one.'])

L, R = (-1.8, 0), (1.8, 0)
def eye(key, title, eye_id, boss, where):
    return (key, title, eye_id, [item(eye_id)], [xp(100)], [f'{boss} carries this eye. {where}'])

ch.row('eyes_a', 'hub', (-2.2, 0), step=L, entries=[
    eye('lost', 'The Lost Eye', 'endrem:lost_eye', 'The Ferrous Wroughtnaut', 'It stands in a chamber underground.'),
    eye('cold', 'The Cold Eye', 'endrem:cold_eye', 'The Frostmaw', 'It sleeps in snowy lands.'),
    eye('rogue', 'The Rogue Eye', 'endrem:rogue_eye', 'Umvuthi the Sunbird', 'It leads the Umvuthana in the savanna.'),
    eye('witch', 'The Witch Eye', 'endrem:witch_eye', 'Sir Pumpkinhead', 'He rides out on autumn nights.'),
    eye('undead', 'The Undead Eye', 'endrem:undead_eye', 'The Dead King', 'He rests in the catacombs.'),
    eye('magical', 'The Magical Eye', 'endrem:magical_eye', 'The Twilight Lich', 'It waits at the top of its tower in the Twilight Forest.'),
], free=True)
ch.row('eyes_b', 'hub', (2.2, 0), step=R, entries=[
    eye('black', 'The Black Eye', 'endrem:black_eye', 'Captain Cornelia', 'She sails the frozen seas.'),
    eye('evil', 'The Evil Eye', 'endrem:evil_eye', 'The Night Lich', 'It waits in a tower in the snow.'),
    eye('exotic', 'The Exotic Eye', 'endrem:exotic_eye', 'The Sandworm', 'It hunts under the desert sand.'),
    eye('old', 'The Old Eye', 'endrem:old_eye', 'The Ancient Remnant', 'It is buried in a desert tomb.'),
    eye('guardian', 'The Guardian Eye', 'endrem:guardian_eye', 'The Leviathan', 'It lives in a sunken city deep under the ocean.'),
    eye('nether', 'The Nether Eye', 'endrem:nether_eye', 'The Netherite Monstrosity', 'It sleeps in a forge in the Nether.'),
], free=True)

ch.q('gatekeeper', 'The Ancient Gatekeeper', 'minecraft:end_portal_frame', at=(0, -2.4), section='main', deps=['hub'],
     shape='hexagon', size=1.6, subtitle='Milestone',
     tasks=[kill('aof_buddies:gatekeeper')], rewards=[crate('epic'), progress(150), xp(300)],
     desc=['The Ancient Gatekeeper guards the End portal room. Nobody passes it without a fight.',
           '',
           'Put the twelve eyes into the portal frame to open the way.'])
ch.q('the_end', 'The End', 'minecraft:end_stone', at=(0, -4.8), section='main', deps=['gatekeeper'],
     tasks=[dim('minecraft:the_end')], rewards=[give('minecraft:ender_pearl', 8), xp(150)],
     desc=['The End is a dark island in the void. The dragon heals from the crystals on top of the obsidian pillars: '
           'break them first. Some are caged and need climbing or a good bow.'])
ch.q('dragon', 'The Ender Dragon', 'minecraft:dragon_head', at=(0, -7.2), section='main', deps=['the_end'], shape='hexagon', size=1.6,
     tasks=[kill('minecraft:ender_dragon')], rewards=[crate('legendary'), progress(200), xp(500)], subtitle='Milestone',
     desc=['Kill the Ender Dragon. A gateway opens to the outer islands, where the End cities are.'])
ch.q('beyond', 'Beyond', 'minecraft:dragon_egg', at=(0, -9.4), section='goal', deps=['dragon'], shape='hexagon', size=1.8,
     tasks=[item('minecraft:dragon_egg'), item('minecraft:elytra')], rewards=[crate('legendary'), xp(500)], subtitle='Chapter goal',
     desc=['The dragon leaves its egg on the portal. Push it off with a piston or hit it once and catch it where it '
           'lands.',
           '',
           'With an elytra, the whole world is open to you.'])

ch.row('city', 'the_end', (-2.2, -4.8), step=L, entries=[
    ('shulker', 'Shulker Boxes', 'minecraft:shulker_box', [item('minecraft:shulker_shell', 2)], [xp(80)],
     ['Shulkers guard the End cities. Two shells and a chest make a shulker box, which keeps its items when you break '
      'it.']),
    ('elytra', 'Wings of the End', 'minecraft:elytra', [item('minecraft:elytra')], [crate('epic'), xp(200)],
     ['Some End cities have a ship. The elytra hangs inside it. Fireworks push you through the air.']),
    ('void_link', 'Void Link', 'aof_industry:void_link', [item('aof_industry:void_link', 2)], [crate('epic'), xp(200)],
     ['Made in pairs at the Rune Table from Voidstone, found on the End islands. What goes into one comes out of the other, in any '
      'dimension. Voidstone also makes the last tier of machines, pipes and Quarry Pillars.'], {'deps': ['the_end']}),
])
ch.row('kitchen', 'the_end', (2.2, -4.8), step=R, entries=[
    ('end_stove', 'An End Stone Stove', 'endersdelight:endstone_stove', [item('endersdelight:endstone_stove')], [xp(60)],
     ['Ender\'s Delight cooks with what grows and lives in the End. Its stove is made from end stone.']),
    ('paella', 'Ender Paella', 'endersdelight:ender_paella', [item('endersdelight:ender_paella')], [crate('rare'), xp(80)],
     ['End meals give effects you cannot get any other way.']),
])
ch.row('cataclysm', 'dragon', (-2.6, -7.2), step=L, entries=[
    ('ender_guardian', 'The Ender Guardian', 'cataclysm:enderite_ingot', [kill('cataclysm:ender_guardian')], [xp(300)],
     ['The Ender Guardian waits in a ruined castle on the outer islands.']),
    ('enderite', 'Enderite', 'cataclysm:enderite_ingot', [item('cataclysm:enderite_ingot', 2)], [crate('legendary'), xp(200)],
     ['Enderite from the Guardian makes Cataclysm\'s End gear.']),
])
ch.row('bomd', 'dragon', (2.6, -7.2), step=R, entries=[
    ('obsidilith', 'The Obsidilith', 'bosses_of_mass_destruction:obsidian_heart', [kill('bosses_of_mass_destruction:obsidilith')], [xp(300)],
     ['The Obsidilith is a living obsidian pillar on the outer islands. Watch the color of its runes to know what is '
      'coming.']),
    ('obsidian_heart', 'Obsidian Heart', 'bosses_of_mass_destruction:obsidian_heart', [item('bosses_of_mass_destruction:obsidian_heart')],
     [crate('legendary'), xp(200)],
     ['The Obsidilith\'s heart makes a charm that shields you from damage.']),
])

CHAPTER = ch

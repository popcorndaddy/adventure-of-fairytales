"""Breaking particles for the Industry blocks (owner, 25 Dec: "all blocks when broken have a horrible texture ... they need their own
texture or breaking block texture like every other block"). Most of our models paint every face from one packed sheet, and a block's
particles sample a corner of its "particle" texture, so they showed scraps of the sheet. This sets each model's particle to a whole
texture of the block's main material: a 16 x 16 piece cut from its own sheet where the sheet has one, or the vanilla block it's made
of. Run it after any model generator (it only changes "particle"):
    python3 tools/industry_art/particles.py"""
import glob, json, os, re
from PIL import Image

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../industry-mod/res/assets/aof_industry')
T = A + '/textures/block/'
# pieces cut from a sheet: new texture <- (sheet, x, y), each a fully drawn 16 x 16 face
CUTS = {'rune_stone_particle': ('rune_core', 0, 0), 'ember_boiler_particle': ('ember_boiler', 34, 0),
        'press_particle': ('mechanical_press', 0, 0), 'sorting_station_particle': ('sorting_station', 0, 0)}
# sheet -> the particle texture to use instead
SWAP = {'aof_industry:block/rune_core': 'aof_industry:block/rune_stone_particle',
        'aof_industry:block/rune_table': 'aof_industry:block/rune_stone_particle',
        'aof_industry:block/quarry_machine': 'aof_industry:block/rune_stone_particle',
        'aof_industry:block/ember_boiler': 'aof_industry:block/ember_boiler_particle',
        'aof_industry:block/mechanical_press': 'aof_industry:block/press_particle',
        'aof_industry:block/iron_mechanical_press': 'aof_industry:block/press_particle',
        'aof_industry:block/emberbrass_mechanical_press': 'aof_industry:block/press_particle',
        'aof_industry:block/moonsilver_mechanical_press': 'aof_industry:block/press_particle',
        'aof_industry:block/sorting_station': 'aof_industry:block/sorting_station_particle',
        'aof_industry:block/assembler_body': 'minecraft:block/stone_bricks',
        'aof_industry:block/brass_heat_pipe_core': 'minecraft:block/gold_block',
        'aof_industry:block/mixing_vat': 'minecraft:block/polished_deepslate',
        'aof_industry:block/reclaimer': 'minecraft:block/polished_deepslate',
        'aof_industry:block/resonance_machines': 'minecraft:block/polished_deepslate',
        'aof_industry:block/hand_crank': 'minecraft:block/spruce_planks'}
TANKS = {'copper': 'minecraft:block/copper_block', 'emberbrass': 'minecraft:block/raw_gold_block', 'moonsilver': 'minecraft:block/iron_block'}


def main():
    for name, (sheet, x, y) in CUTS.items():
        im = Image.open(T + sheet + '.png').convert('RGBA').crop((x, y, x + 16, y + 16))
        assert im.getextrema()[3][0] == 255, name + ' has see-through pixels'
        im.save(T + name + '.png')
    changed = 0
    for f in sorted(glob.glob(A + '/models/block/*.json')):
        m = json.load(open(f)); t = m.get('textures')
        if not t or 'particle' not in t: continue
        p = t['particle']
        while isinstance(p, str) and p.startswith('#'): p = t.get(p[1:])
        new = SWAP.get(p)
        if p == 'aof_industry:block/tanks':
            base = os.path.basename(f)
            new = next((v for k, v in TANKS.items() if base.startswith(k)), 'minecraft:block/copper_block')
        if new and t['particle'] != new:
            text = open(f).read()                                               # change only that value, keeping the file's layout
            text2 = re.sub(r'("particle"\s*:\s*)"[^"]*"', lambda g: g.group(1) + '"' + new + '"', text, count=1)
            if text2 != text: open(f, 'w').write(text2); changed += 1
    print('models changed:', changed)


if __name__ == '__main__':
    main()

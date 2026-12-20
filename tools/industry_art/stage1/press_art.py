"""The Mechanical Press, redesigned (owner, 19 Dec 22:09, from his concept render: an open four-post press in slate,
light steel and copper, a wide platen hung from the screw, and the Hand Crank on top; inspiration, not a copy).
Clean textures with soft mottling, drawn by hand as pixel grids; edges are each material's darker shade, never black.
Each tier recolours the copper trim from the tier's existing machine brass.

    python3 tools/industry_art/stage1/press_art.py <assets/aof_industry>
"""
import sys
from PIL import Image

COPPER = {'0': (118, 60, 26), '1': (158, 86, 36), '2': (190, 110, 48), '3': (212, 132, 62), '4': (230, 158, 84), '5': (244, 190, 120)}
STEEL = {'0': (108, 120, 132), '1': (136, 150, 162), '2': (156, 170, 182), '3': (174, 188, 198), '4': (192, 204, 212), '5': (212, 222, 228)}
SLATE = {'0': (46, 52, 64), '1': (60, 68, 82), '2': (74, 84, 98), '3': (88, 98, 112), '4': (104, 114, 128), '5': (122, 132, 146)}
PLATE = {'0': (80, 90, 104), '1': (96, 108, 122), '2': (110, 122, 136), '3': (124, 136, 150), '4': (140, 152, 166), '5': (158, 170, 182)}
BASE = {'0': (34, 38, 48), '1': (44, 50, 62), '2': (56, 62, 76), '3': (68, 76, 90), '4': (82, 90, 104), '5': (98, 106, 120)}
WOOD = {'0': (74, 40, 24), '1': (98, 56, 34), '2': (122, 72, 44), '3': (144, 90, 56), '4': (164, 110, 70), '5': (184, 132, 88)}
DOT = {'b': (232, 170, 80), 'B': (250, 214, 140), 'd': (150, 86, 36)}

# a clean panel: a lit top-left edge, a soft dark bottom-right edge, broad gentle patches
PANEL = """
4444444444444443
4333333333333332
4332233333333322
4322333333223332
4333333332233332
4333333333333332
4333344333333322
4333443333333332
4333333333322332
4332233333332232
4333223333333332
4333333344333332
4333333443333322
4333333333333332
4333333333333332
3222222222222221"""
# copper trim: brighter, a little brushed
TRIM = """
5555555555555554
4444444444444443
4443344444443343
4444444444444443
4444444443344443
4433444444444443
4444444444444443
4444443344444443
4444444444444443
4334444444433443
4444444444444443
4444444444444443
4444433444444443
4444444444443343
3333333333333332
2222222222222221"""
# steel post: lit from the left, soft shading to the right
POST = """
3455554444333332
3455554444333332
3455544444333332
3455554444333332
3455554444433332
3455554444333332
3455554444333332
3455444444333332
3455554444333332
3455554444333332
3455554444332332
3455554444333332
3455554444333332
3454554444333332
3455554444333332
3455554444333332"""
# the platen's front: the panel with two brass bolt heads
PLATEN = PANEL.strip('\n').split('\n')
PLATEN[6] = PLATEN[6][:3] + 'Bb' + PLATEN[6][5:11] + 'Bb' + PLATEN[6][13:]
PLATEN[7] = PLATEN[7][:3] + 'bd' + PLATEN[7][5:11] + 'bd' + PLATEN[7][13:]
PLATEN = '\n'.join(PLATEN)
# wood (the crank's handle): grain along its length
WOOD_G = """
2343324332433432
2343324332433432
2343324332433432
2343324332433432
2343324332433432
2343324332433432
2343324332433432
2343324332433432
2343324332433432
2343324332433432
2343324332433432
2343324332433432
2343324332433432
2343324332433432
2343324332433432
2343324332433432"""

def grid(rows, pal):
    pal = {**pal, **DOT}
    rows = rows.strip('\n').split('\n')
    im = Image.new('RGBA', (16, 16))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r): im.putpixel((x, y), pal[ch] + (255,))
    return im

def tier_trim(assets, tier):
    src = Image.open(f'{assets}/textures/block/machine_brass_{tier}.png').convert('RGB').crop((0, 0, 16, 16))
    cols = sorted(set(src.get_flattened_data() if hasattr(src, 'get_flattened_data') else src.getdata()),
                  key=lambda c: 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2])
    pick = lambda q: cols[min(len(cols) - 1, int(q * (len(cols) - 1)))]
    return {str(i): pick(q) for i, q in enumerate((0.02, 0.2, 0.42, 0.62, 0.82, 0.98))}

def write(assets):
    d = f'{assets}/textures/block'
    for name, rows, pal in (('press_trim', TRIM, COPPER), ('press_post', POST, STEEL), ('press_beam', PANEL, SLATE),
                            ('press_plate', PANEL, PLATE), ('press_platen', PLATEN, PLATE), ('press_base', PANEL, BASE),
                            ('press_wood', WOOD_G, WOOD)):
        grid(rows, pal).save(f'{d}/{name}.png')
    for tier in ('iron', 'emberbrass', 'moonsilver'):
        grid(TRIM, tier_trim(assets, tier)).save(f'{d}/press_trim_{tier}.png')

if __name__ == '__main__':
    write(sys.argv[1])

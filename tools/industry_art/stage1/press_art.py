"""The Mechanical Press, redesigned (owner, 19 Dec 22:02, from his rough concept: an open four-post press with brass
trim, light steel posts, dark iron beams, a deep brown base and a turning hand-wheel on top; inspiration, not a copy).
Five 16x16 textures drawn by hand as pixel grids, plus each tier's trim recoloured from the tier's existing machine
brass so the four tiers still read apart. Edges are each material's darkest shade, never black.

    python3 tools/industry_art/stage1/press_art.py <assets/aof_industry>
"""
import os, sys
from PIL import Image

BRASS = {'0': (112, 62, 22), '1': (158, 96, 34), '2': (198, 136, 48), '3': (226, 174, 78), '4': (244, 210, 126), '5': (255, 238, 186)}
STEEL = {'0': (78, 86, 98), '1': (106, 116, 128), '2': (136, 146, 158), '3': (166, 176, 186), '4': (196, 204, 212), '5': (224, 230, 236)}
IRON = {'0': (30, 32, 40), '1': (44, 48, 58), '2': (58, 62, 74), '3': (74, 80, 92), '4': (98, 104, 116), '5': (128, 134, 146)}
PLINTH = {'0': (52, 24, 18), '1': (76, 36, 24), '2': (100, 50, 32), '3': (126, 66, 40), '4': (150, 86, 52), '5': (172, 108, 66)}
WOOD = {'0': (62, 40, 22), '1': (92, 60, 34), '2': (122, 82, 48), '3': (150, 106, 64), '4': (176, 130, 82), '5': (198, 154, 102)}

# brass trim: a bright top edge, brushed bands, a soft dark lip underneath
TRIM = """
5555555555555555
4444444444444444
3344333334433333
3333333333333333
3332233333322333
3333333333333333
2233322223332222
3333333333333333
3332233333322333
3333333333333333
2233333223333322
3333333333333333
3333322333333333
2222222222222222
1111111111111111
0000000000000000"""
# steel post: lit from the left, a highlight stripe, shaded right, darkest at the edges
POST = """
1345544332222110
1345544332222110
1345543332222110
1345544332222110
1345544332221110
1345544332222110
1345544332222110
1345443332222110
1345544332222110
1345544332222110
1345544332122110
1345544332222110
1345544332222110
1344544332222110
1345544332222110
1345544332222110"""
# dark iron beam: a lighter top edge, two rivet lines, worn
BEAM = """
4444444444444444
3333333333333333
2252222222222522
2232222222222322
2222222222222222
2222221222222222
2222222222222222
2222222222222222
2222222222122222
2222222222222222
2222222222222222
2122222222222222
2252222222222522
2232222222222322
1111111111111111
0000000000000000"""
# deep brown base: heavy planks with grain, darker at the floor
BASE = """
4444444444444444
3343333333433333
3333333333333333
2333332333333332
3333333332333333
2222222222222222
1111111111111111
3333333333343333
3433333333333333
3333332333333333
2333333333333323
3333333233333333
2222222222222222
1111111111111111
1111111111111111
0000000000000000"""
# the hand-wheel: end grain with growth rings (top and bottom), bark-dark rim
WHEEL = """
0011111111111100
0122222222222210
1223333333333221
1233444444443321
1234433333344321
1234344444434321
1234345555434321
1234345225434321
1234345225434321
1234345555434321
1234344444434321
1234433333344321
1233444444443321
1223333333333221
0122222222222210
0011111111111100"""

def grid(rows, pal):
    rows = rows.strip('\n').split('\n')
    im = Image.new('RGBA', (16, 16))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r): im.putpixel((x, y), pal[ch] + (255,))
    return im

def tier_trim(assets, tier):
    """The trim recoloured with the tier's metal: its existing machine brass, sorted by brightness, picked at the
    same brightness steps as ours (so the drawing stays the same and only the metal changes)."""
    src = Image.open(f'{assets}/textures/block/machine_brass_{tier}.png').convert('RGB').crop((0, 0, 16, 16))
    cols = sorted(set(src.getdata()), key=lambda c: 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2])
    pick = lambda q: cols[min(len(cols) - 1, int(q * (len(cols) - 1)))]
    return {str(i): pick(q) for i, q in enumerate((0.02, 0.2, 0.42, 0.62, 0.82, 0.98))}

def write(assets):
    d = f'{assets}/textures/block'
    for name, rows, pal in (('press_trim', TRIM, BRASS), ('press_post', POST, STEEL), ('press_beam', BEAM, IRON),
                            ('press_base', BASE, PLINTH), ('press_wheel', WHEEL, WOOD)):
        grid(rows, pal).save(f'{d}/{name}.png')
    for tier in ('iron', 'emberbrass', 'moonsilver'):
        grid(TRIM, tier_trim(assets, tier)).save(f'{d}/press_trim_{tier}.png')

if __name__ == '__main__':
    write(sys.argv[1])

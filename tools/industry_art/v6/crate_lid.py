"""Crate redesign around its opening lid (owner, 13 Dec: "you have the crate with a chest opening noise, its design needs
to represent that in some way"). The lid (top 3 px of each side, plus the top) is a metal-rimmed band with a seam
under it; a mechanical latch on the front spans the seam (the click); spring struts on the sides run from the body
into the lid (the spring-loaded thunk). New faces for when it's open: the inside and the lid's underside.
Grids are hand-placed; one tier palette recolours them. Usage: python3 crate_lid.py <outdir> [tier]"""
import os, sys
from PIL import Image

# f frame dark, F frame, h frame light, S seam, W/w/v wood light/mid/dark, B/b brass label, X slot,
# G gauge panel, 1/2/3 lamps, L latch plate, C catch, P pivot, r strut rod, c/K strut cylinder dark/light, p strut foot
FRONT = [
    "fhhhhhhhhhhhhhhf",
    "fhWWWWWLLWWWWWFf",
    "fFFFFFFLLFFFFFFf",
    "fSSSSSSCCSSSSSSf",
    "fhwwwwwCCwwwwwFf",
    "fhwwBBBBBBBBwwFf",
    "fhwwBXXXXXXbwwFf",
    "fhwwbbbbbbbbwwFf",
    "fhvvvvvvvvvvvvFf",
    "fhwwGGGGGGGGwwFf",
    "fhwwG1G2GG3GwwFf",
    "fhwwGGGGGGGGwwFf",
    "fhvvvvvvvvvvvvFf",
    "fhWWwwwwwwwwwwFf",
    "fhwwwwwwwwwwvvFf",
    "ffffffffffffffff",
]
SIDE = [
    "fhhhhhhhhhhhhhhf",
    "fhWWWWWPPWWWWWFf",
    "fFFFFFFrrFFFFFFf",
    "fSSSSSSrrSSSSSSf",
    "fhwwwwKccKwwwwFf",
    "fhwwwwKccKwwwwFf",
    "fhvvvvKccKvvvvFf",
    "fhwwwwwppwwwwwFf",
    "fhwwwwwwwwwwwwFf",
    "fhvvvvvvvvvvvvFf",
    "fhWWwwwwwwwwwwFf",
    "fhwwwwwwwwwwwwFf",
    "fhvvvvvvvvvvvvFf",
    "fhwwwwwwwwwwwwFf",
    "fhwwwwwwwwwwvvFf",
    "ffffffffffffffff",
]
TOP = [  # the lid seen from above; row 0 is the front edge, with the latch tab
    "fhhhhhhLLhhhhhhf",
    "fhFFFFFLLFFFFFFf",
    "fhwwwwwwwwwwwwFf",
    "fhWWWWWWWWWWWWFf",
    "fhwwGGGGGGGGwwFf",
    "fhwwG1GGGG2GwwFf",
    "fhvvGGGGGGGGvvFf",
    "fhwwGGG3GGGGwwFf",
    "fhWWGGGGGG1GwwFf",
    "fhwwGG2GGGGGwwFf",
    "fhvvGGGGGGGGvvFf",
    "fhwwwwwwwwwwwwFf",
    "fhWWWWWWWWWWWWFf",
    "fhFFFFFFFFFFFFFf",
    "fhPPhhhhhhhhPPhf",
    "ffffffffffffffff",
]
INSIDE = [  # the open crate seen from above: rim, shadowed walls, a plank floor
    "fhhhhhhhhhhhhhhf",
    "hFFFFFFFFFFFFFFF",
    "hFvvvvvvvvvvvvSF",
    "hFvwwwwwwwwwwvSF",
    "hFvwvvvvvvvvwvSF",
    "hFvwwwwwwwwwwvSF",
    "hFvwvvvvvvvvwvSF",
    "hFvwwwwwwwwwwvSF",
    "hFvwvvvvvvvvwvSF",
    "hFvwwwwwwwwwwvSF",
    "hFvwvvvvvvvvwvSF",
    "hFvwwwwwwwwwwvSF",
    "hFvvvvvvvvvvvvSF",
    "hFSSSSSSSSSSSSSF",
    "hFFFFFFFFFFFFFFF",
    "ffffffffffffffff",
]
UNDER = [  # the lid's underside
    "ffffffffffffffff",
    "fFFFFFFFFFFFFFFf",
    "fFwwwwwwwwwwwwFf",
    "fFvvvvvvvvvvvvFf",
    "fFwwwwwwwwwwwwFf",
    "fFvvvvvvvvvvvvFf",
    "fFwwwwwwwwwwwwFf",
    "fFvvvvvLLvvvvvFf",
    "fFwwwwwLLwwwwwFf",
    "fFvvvvvvvvvvvvFf",
    "fFwwwwwwwwwwwwFf",
    "fFvvvvvvvvvvvvFf",
    "fFwwwwwwwwwwwwFf",
    "fFvvvvvvvvvvvvFf",
    "fFFFFFFFFFFFFFFf",
    "ffffffffffffffff",
]
WOOD = {'W': (204, 160, 100), 'w': (166, 120, 70), 'v': (122, 82, 46)}
LAMPS = {'1': (150, 230, 110), '2': (84, 160, 70), '3': (52, 96, 46), 'G': (64, 56, 50), 'X': (58, 48, 46)}
BRASS = {'B': (232, 190, 98), 'b': (170, 122, 50)}
TIERS = {
    'wooden': {'f': (82, 86, 96), 'F': (112, 116, 126), 'h': (176, 182, 190), 'S': (70, 60, 56),
               'L': (232, 190, 98), 'C': (170, 122, 50), 'P': (150, 156, 166), 'r': (196, 202, 208),
               'K': (150, 156, 166), 'c': (104, 108, 118), 'p': (112, 116, 126)},
}

def paint(grid, tier):
    pal = {}; pal.update(WOOD); pal.update(LAMPS); pal.update(BRASS); pal.update(TIERS[tier])
    im = Image.new('RGBA', (16, 16))
    for y, row in enumerate(grid):
        assert len(row) == 16, (y, row)
        for x, ch in enumerate(row): im.putpixel((x, y), pal[ch] + (255,))
    return im

def faces(tier='wooden'):
    return {k: paint(g, tier) for k, g in
            (('front', FRONT), ('side', SIDE), ('top', TOP), ('inside', INSIDE), ('under', UNDER))}

if __name__ == '__main__':
    od = sys.argv[1]; tier = sys.argv[2] if len(sys.argv) > 2 else 'wooden'; os.makedirs(od, exist_ok=True)
    for k, im in faces(tier).items(): im.save(os.path.join(od, f'{tier}_{k}.png'))
    print('ok')

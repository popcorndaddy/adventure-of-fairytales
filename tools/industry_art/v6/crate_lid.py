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
    "fhWWWWWWWWWWWWFf",
    "fFFFFFFFFFFFFFFf",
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
    "fhhhhhhhhhhhhhhf",
    "fhFFFFFFFFFFFFFf",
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
INSIDE = [  # the open crate from above: the metal rim, the wall tops, then a dark interior like a vanilla chest
    "FFFFFFFFFFFFFFFF",
    "FvvvvvvvvvvvvvvF",
    "FvDDDDDDDDDDDDvF",
    "FvDXXXXXXXXXXDvF",
    "FvDXXXXXXXXXXDvF",
    "FvDXXXXXXXXXXDvF",
    "FvDXXXXXXXXXXDvF",
    "FvDXXXXXXXXXXDvF",
    "FvDXXXXXXXXXXDvF",
    "FvDXXXXXXXXXXDvF",
    "FvDXXXXXXXXXXDvF",
    "FvDXXXXXXXXXXDvF",
    "FvDXXXXXXXXXXDvF",
    "FvDDDDDDDDDDDDvF",
    "FvvvvvvvvvvvvvvF",
    "FFFFFFFFFFFFFFFF",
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
EMBER_TOP = [  # Emberbrass lid: a vent with a glowing core
    "fhhhhhhhhhhhhhhf",
    "fhFFFFFFFFFFFFFf",
    "fhwwwwwwwwwwwwFf",
    "fhWWWWWWWWWWWWFf",
    "fhwwEEEEEEEEwwFf",
    "fhwwEddddddEwwFf",
    "fhvvEdkkkkdEvvFf",
    "fhwwEdkyykdEwwFf",
    "fhWWEdkyykdEwwFf",
    "fhwwEdkkkkdEwwFf",
    "fhvvEddddddEvvFf",
    "fhwwEEEEEEEEwwFf",
    "fhWWWWWWWWWWWWFf",
    "fhFFFFFFFFFFFFFf",
    "fhPPhhhhhhhhPPhf",
    "ffffffffffffffff",
]
MOON_TOP = [  # Moonsilver lid: a crescent moon; gem sockets at (11-12, 3-4) and (3-4, 10-11), where the code draws the gems
    "fhhhhhhhhhhhhhhf",
    "fhFFFFFFFFFFFFFf",
    "fhnnnnnnnnnnnnFf",
    "fhnnnnnnnnnggnFf",
    "fhnnnmmmnnnggnFf",
    "fhnnmmqnnnnnnnFf",
    "fhnmmqnnnnnsnnFf",
    "fhnmmqnnnnnnnnFf",
    "fhnmmqnnnnnnnnFf",
    "fhnnmmqnnnnnnnFf",
    "fhnggmmmnnnnsnFf",
    "fhnggnnnnnnnnnFf",
    "fhnnnnnnnnnnnnFf",
    "fhFFFFFFFFFFFFFf",
    "fhPPhhhhhhhhPPhf",
    "ffffffffffffffff",
]
WOOD = {'W': (204, 160, 100), 'w': (166, 120, 70), 'v': (122, 82, 46)}
LAMPS = {'1': (150, 230, 110), '2': (84, 160, 70), '3': (52, 96, 46), 'G': (64, 56, 50), 'X': (58, 48, 46)}
BRASS = {'B': (232, 190, 98), 'b': (170, 122, 50)}
DARK = {'D': (40, 31, 24), 'X': (24, 19, 15)}        # the inside only (overrides the slot colour there)
STRUT_STEEL = {'P': (150, 156, 166), 'r': (196, 202, 208), 'K': (150, 156, 166), 'c': (104, 108, 118), 'p': (112, 116, 126)}
TIERS = {
    'wooden': dict(f=(82, 86, 96), F=(112, 116, 126), h=(176, 182, 190), S=(70, 60, 56), L=(232, 190, 98), C=(170, 122, 50), **STRUT_STEEL),
    'iron': dict(R=(230, 232, 236), f=(88, 92, 102), F=(132, 136, 144), h=(204, 208, 214), S=(66, 62, 60), L=(208, 212, 218), C=(132, 136, 144), **STRUT_STEEL),
    'emberbrass': dict(f=(118, 62, 38), F=(192, 108, 48), h=(242, 172, 92), S=(74, 56, 50), L=(255, 204, 116), C=(176, 96, 40),
                       P=(196, 110, 48), r=(242, 172, 92), K=(196, 110, 48), c=(140, 70, 34), p=(150, 86, 40),
                       E=(232, 148, 66), d=(78, 58, 52), k=(58, 42, 38), y=(255, 196, 76)),
    'moonsilver': dict(f=(76, 86, 132), F=(140, 152, 192), h=(212, 222, 245), S=(60, 66, 104), L=(214, 224, 246), C=(128, 140, 184),
                       P=(152, 166, 206), r=(212, 222, 245), K=(152, 166, 206), c=(96, 108, 156), p=(110, 122, 168),
                       n=(52, 60, 110), m=(232, 238, 252), q=(170, 184, 220), s=(255, 255, 255), g=(40, 46, 96)),
}
PREFIX = {'wooden': '', 'iron': 'iron_', 'emberbrass': 'emberbrass_', 'moonsilver': 'moonsilver_'}
LID_TOP = {'wooden': 'TOP', 'iron': 'TOP', 'emberbrass': 'EMBER_TOP', 'moonsilver': 'MOON_TOP'}
WAIT_DIM, WAIT_BRIGHT = (180, 110, 34), (255, 200, 90)   # the approved amber lamp, breathing between these
WAIT_LAMP = (10, 10)                                      # the gauge's last lamp ('3' in FRONT)

def paint(grid, tier, inside=False):
    pal = {}; pal.update(WOOD); pal.update(LAMPS); pal.update(BRASS); pal.update(TIERS[tier])
    if inside: pal.update(DARK)
    im = Image.new('RGBA', (16, 16))
    for y, row in enumerate(grid):
        assert len(row) == 16, (y, row)
        for x, ch in enumerate(row): im.putpixel((x, y), pal[ch] + (255,))
    return im

def iron_bound(grid):
    """The Iron tier: the plank seams at rows 8 and 12 become riveted steel bands (so it reads as iron-bound)."""
    g = [list(r) for r in grid]
    for y in (8, 12):
        for x in range(2, 14):
            if g[y][x] == 'v': g[y][x] = 'F'
        g[y][2] = 'h'; g[y][13] = 'R'
    return [''.join(r) for r in g]

LATCH = [  # the latch's own texture: cols 0-1 its face (a strap with a hook at the bottom), col 2 its edge
    "LLb.............",
    "LLb.............",
    "LLb.............",
    "BLb.............",
    "CCb.............",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
]

def latch(tier):
    pal = dict(TIERS[tier]); pal['b'] = TIERS[tier]['C']; pal['B'] = TIERS[tier]['h']
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(LATCH):
        for x, ch in enumerate(row):
            if ch != '.': im.putpixel((x, y), pal[ch] + (255,))
    return im

def faces(tier='wooden'):
    front, side = (iron_bound(FRONT), iron_bound(SIDE)) if tier == 'iron' else (FRONT, SIDE)
    out = {'front': paint(front, tier), 'side': paint(side, tier), 'top': paint(globals()[LID_TOP[tier]], tier),
           'inside': paint(INSIDE, tier, inside=True), 'under': paint(UNDER, tier)}
    a, b = out['front'].copy(), out['front'].copy()
    a.putpixel(WAIT_LAMP, WAIT_DIM + (255,)); b.putpixel(WAIT_LAMP, WAIT_BRIGHT + (255,))
    strip = Image.new('RGBA', (16, 32)); strip.paste(a, (0, 0)); strip.paste(b, (0, 16))
    out['front_waiting'] = strip
    out['latch'] = latch(tier)
    return out

if __name__ == '__main__':
    import json
    od = sys.argv[1]; os.makedirs(od, exist_ok=True)
    for tier in TIERS:
        for k, im in faces(tier).items():
            im.save(os.path.join(od, f'{PREFIX[tier]}sorting_crate_{k}.png'))
            if k == 'front_waiting':
                json.dump({'animation': {'interpolate': True, 'frametime': 20}}, open(os.path.join(od, f'{PREFIX[tier]}sorting_crate_{k}.png.mcmeta'), 'w'))
    print('ok')

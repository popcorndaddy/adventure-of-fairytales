"""Chapter 9 items: Resonance Shard and Resonance Compass are recolours of vanilla's amethyst shard and recovery compass (the
owner's call, 22 Dec: "a reskin of amethyst", the recovery compass "is SICK"); Inspector's Spectacles (round wire glasses, the
owner's call over a monocle) and the Resonant Heart (a slow pulse) are hand-placed grids. Studied first: vanilla compass and recovery compass, amethyst and echo shards, heart of the sea,
spyglass, ender eye, nether star; our Moonsilver ingot (the compass's case and the monocle's rim are Moonsilver).
    python3 items.py <assets/aof_industry>      (writes textures/item/*.png)"""
import math, os, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(__file__)); from art import PAL as RES
PAL = dict(RES)
PAL.update({'o': '404880', 'p': '6475AD', 'q': '8E9ECD', 'r': 'B7C4E5', 's': 'D8E0F5', 't': 'F7FAFF',   # Moonsilver
            'A': '1C1F2B', 'B': '262A38', 'C': '313646', 'D': '3D4356',                                # slate dial
            })

def img(rows):
    im = Image.new('RGBA', (16, 16))
    for y, r in enumerate(rows):
        assert len(r) == 16, (y, r, len(r))
        for x, c in enumerate(r):
            if c == '.': continue
            h, al = GLASS[c] if c in GLASS else (PAL[c], 255)
            im.putpixel((x, y), tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (al,))
    return im

# Recolours: each vanilla shade maps to one of ours (Resonance for the crystal and glow, Moonsilver for the case, slate for the dial).
VANILLA = os.environ.get('VANILLA_ITEMS', '/tmp/vanilla/tex/item')   # vanilla 1.20.1 item textures, fetched for reference only
SHARD_MAP = {'54398A': '34407A', '6F4FAB': '4A5BA8', '8D6ACC': '6B7FD6', 'B38EF3': '8FB4EC', 'CFA0F3': '9FE6F2', 'FECBE6': 'D2F7FA',
             'FFFDD5': 'F4FFFF'}
COMPASS_MAP = {'0D0D0D': '1A1D33', '212E2B': '2C3256', '0B1612': '1C1F2B', '474444': '383F6E', '5E5E5E': '4B5795', '828282': '6475AD',
               'A8A8A8': '8E9ECD', 'FFFFFF': 'D8E0F5', '105257': '34407A', '005479': '4A5BA8', '006694': '6B7FD6', '138E99': '6B7FD6',
               '14BBC6': '8FB4EC', '29DFEB': '9FE6F2'}
def recolour(name, mapping):
    src = Image.open(f'{VANILLA}/{name}.png').convert('RGBA'); out = Image.new('RGBA', src.size)
    for y in range(src.height):
        for x in range(src.width):
            r, g, b, a = src.getpixel((x, y))
            if a:
                h = mapping['%02X%02X%02X' % (r, g, b)]   # every shade is mapped by hand; a missing one stops the script
                out.putpixel((x, y), tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,))
    return out

# Inspector's Spectacles: round Moonsilver wire frames, see-through Resonance glass with a glint, light caught on the lower edge.
GLASSES = ["................",
           "................",
           "................",
           "................",
           "p..............o",
           ".p............o.",
           "..pqqo....pqqo..",
           ".qnmxxoppqmxxxo.",
           ".pmxxyo..pxxxyo.",
           ".pxxyyo..pxxyyo.",
           ".oxyyko..oxyyko.",
           "..oooo....oooo..",
           "................",
           "................",
           "................",
           "................"]
GLASS = {'x': ('8FB4EC', 110), 'y': ('6B7FD6', 140)}

# Resonant Heart: a cut gem, even on both sides (flat table on top, pointed below), light gathered inside it; the core pulses slowly (an animated texture).
HEART = ["................",
         "................",
         "................",
         "....hhhhhhhh....",
         "...hkllkkjjih...",
         "..hklkjjkjiihg..",
         "..hjkjijjiiihg..",
         "...gij{[]}ihg...",
         "....gi{[}ihg....",
         ".....gi{ihg.....",
         "......gihg......",
         ".......gg.......",
         "................",
         "................",
         "................",
         "................"]
PULSE = [('l', 'm', 'n'), ('m', 'n', 'n'), ('l', 'm', 'n'), ('k', 'l', 'm'), ('j', 'k', 'l'), ('k', 'l', 'm')]   # {, [, ] tones per frame
def heart():
    sheet = Image.new('RGBA', (16, 16 * len(PULSE)))
    for i, (a, b, c) in enumerate(PULSE):
        sheet.paste(img([r.replace('{', a).replace('[', b).replace(']', c).replace('}', a) for r in HEART]), (0, 16 * i))
    return sheet

if __name__ == '__main__':
    T = sys.argv[1] + '/textures/item/'; os.makedirs(T, exist_ok=True)
    recolour('amethyst_shard', SHARD_MAP).save(T + 'resonance_shard.png')
    for k in range(32): recolour(f'recovery_compass_{k:02d}', COMPASS_MAP).save(T + f'resonance_compass_{k:02d}.png')
    img(GLASSES).save(T + 'inspectors_spectacles.png')
    heart().save(T + 'resonant_heart.png')
    open(T + 'resonant_heart.png.mcmeta', 'w').write('{"animation": {"frametime": 6, "interpolate": false}}\n')
    print('ok')

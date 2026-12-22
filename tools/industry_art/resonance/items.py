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

# The spectacles on your head: thin Moonsilver frames over the eyes, a bridge, and arms back along the sides of the head. Model
# units map to the head as vanilla's carved pumpkin does (1 head pixel = 1.6 units, the face at z 1.6, the eyes at y 6.4 to 8).
WORN_TEX = ["qqrr............", "qqrr............", "ooopp...........", "ooopp...........", "xxxxnm..........", "xxxxm...........",
            "xxxxx...........", "xxxxx...........", "................", "................", "................", "................",
            "................", "................", "................", "................"]
def worn_model():
    T = "aof_industry:item/inspectors_spectacles_worn"
    def box(lo, hi, uv=(0, 0, 2, 2)):
        return {"from": lo, "to": hi, "faces": {f: {"uv": list(uv), "texture": "#t"} for f in ("north", "south", "east", "west", "up", "down")}}
    def lens(x0):   # straight sides and four short corner pieces at 45 degrees, so the frames read round; the glass inside
        x1 = x0 + 4
        els = [box([x0 + 0.8, 8.8, 1.0], [x1 - 0.8, 9.2, 1.4]), box([x0 + 0.8, 5.2, 1.0], [x1 - 0.8, 5.6, 1.4], (2, 2, 4, 4)),
               box([x0, 6.0, 1.0], [x0 + 0.4, 8.4, 1.4]), box([x1 - 0.4, 6.0, 1.0], [x1, 8.4, 1.4], (2, 2, 4, 4)),
               {"from": [x0 + 0.4, 5.6, 1.2], "to": [x1 - 0.4, 8.8, 1.2],
                "faces": {"north": {"uv": [0, 4, 5, 8], "texture": "#t"}, "south": {"uv": [0, 4, 5, 8], "texture": "#t"}}}]
        for cx, cy, a in ((x0 + 0.45, 8.75, 45), (x1 - 0.45, 8.75, -45), (x0 + 0.45, 5.65, -45), (x1 - 0.45, 5.65, 45)):
            c = box([cx - 0.5, cy - 0.2, 1.0], [cx + 0.5, cy + 0.2, 1.4], (0, 0, 2, 2) if cy > 7 else (2, 2, 4, 4))
            c["rotation"] = {"origin": [cx, cy, 1.2], "axis": "z", "angle": a}
            els.append(c)
        return els
    els = lens(2.8) + lens(9.2)
    els += [box([6.8, 7.6, 1.0], [9.2, 8.0, 1.4]),                                    # bridge
            box([1.2, 8.0, 1.0], [2.8, 8.4, 1.4]), box([13.2, 8.0, 1.0], [14.8, 8.4, 1.4]),   # hinges
            box([1.2, 8.0, 1.4], [1.6, 8.4, 9.0], (2, 2, 4, 4)), box([14.4, 8.0, 1.4], [14.8, 8.4, 9.0], (2, 2, 4, 4))]   # arms
    return {"render_type": "minecraft:translucent", "textures": {"t": T, "particle": T}, "elements": els}

if __name__ == '__main__':
    T = sys.argv[1] + '/textures/item/'; os.makedirs(T, exist_ok=True)
    recolour('amethyst_shard', SHARD_MAP).save(T + 'resonance_shard.png')
    for k in range(32): recolour(f'recovery_compass_{k:02d}', COMPASS_MAP).save(T + f'resonance_compass_{k:02d}.png')
    img(GLASSES).save(T + 'inspectors_spectacles.png'); img(WORN_TEX).save(T + 'inspectors_spectacles_worn.png')
    import json; os.makedirs(sys.argv[1] + '/models/item/worn', exist_ok=True)
    json.dump(worn_model(), open(sys.argv[1] + '/models/item/worn/inspectors_spectacles.json', 'w'), indent=2)
    heart().save(T + 'resonant_heart.png')
    open(T + 'resonant_heart.png.mcmeta', 'w').write('{"animation": {"frametime": 6, "interpolate": false}}\n')
    print('ok')

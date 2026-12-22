"""Chapter 9 items, hand-placed pixel grids: Resonance Shard, Resonance Compass (32 needle frames), Inspector's Monocle,
Resonant Heart (a slow pulse). Studied first: vanilla compass and recovery compass, amethyst and echo shards, heart of the sea,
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
            if c != '.': im.putpixel((x, y), tuple(int(PAL[c][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    return im

# Resonance Shard: a double-pointed crystal, lit on its upper-left face with a bright core, darker toward its root.
SHARD = ["................",
         "...........hg...",
         "..........hmjg..",
         ".........hmnkig.",
         "........hmnljig.",
         ".......hmnlkjig.",
         "......hmmnkjig..",
         ".....hlmnkjig...",
         "....hlmnkjiig...",
         "...hkllkjiig....",
         "..hkllkjiig.....",
         ".hjkkjiiig......",
         ".hkjjihig.......",
         ".hiihhig........",
         "..hggg..........",
         "................"]

# Resonance Compass: a Moonsilver case seen a little from above, a slate dial with a faint ring, a Resonance stud on top.
COMPASS = ["........n.......",
           ".......nml......",
           ".....ookjoo.....",
           "...oossrrssoo...",
           "..osrBBBBBBrso..",
           ".osBBCCCCCCBBro.",
           ".orBCCDDDDCCBqo.",
           ".orBCDCCCCDCBqo.",
           ".oqBCCDDDDCCBqo.",
           ".oqpBBCCCCBBpqo.",
           ".oqrpBBBBBBpqpo.",
           "..oqrrppppqqpo..",
           "...oqqrsrqqpo...",
           ".....oooooo.....",
           "................",
           "................"]
PIVOT = (8, 7)
def compass_frame(k):
    """Frame k of 32, like vanilla's: 0 points down (the pocket is behind you), 8 left, 16 up (ahead), 24 right. The needle is a
    pale crystal sliver with a bright tip; its short tail is dark indigo."""
    rows = [list(r) for r in COMPASS]
    a = math.radians(k * 11.25); dx, dy = -math.sin(a), math.cos(a)
    def at(t):
        return PIVOT[0] + round(dx * t), PIVOT[1] + round(dy * t * 0.75)
    for t, c in ((-1, 'g'), (1, 'k'), (2, 'l'), (3, 'm'), (4, 'n')):
        x, y = at(t)
        if rows[y][x] in 'BCD': rows[y][x] = c
    rows[PIVOT[1]][PIVOT[0]] = 's'
    return img([''.join(r) for r in rows])

# Inspector's Monocle: Resonance glass in a Moonsilver rim, a glint on the glass and light caught along its lower edge, a Moonsilver chain.
MONOCLE = ["................",
           ".....oooooo.....",
           "....orsssrqo....",
           "...osinmiiihpo..",
           "..osinmiiihhhpo.",
           "..orimiiihhhkpo.",
           "..oriiiihhhhkpo.",
           "..oqiiihhhhkkpo.",
           "...oqihhhhkkpo..",
           "....oqqrrqqo....",
           "...q.oooooo.....",
           "..p.............",
           "..q.............",
           "...p............",
           "....qp..........",
           "................"]

# Resonant Heart: a cut gem (flat table on top, pointed below), light gathered inside it; the core pulses slowly (an animated texture).
HEART = ["................",
         "................",
         "....hhhhhhhh....",
         "...hkllkkjjih...",
         "..hklkjjkjiiih..",
         ".hjjkjijjiiihhg.",
         ".gijj{[]}jiihgg.",
         "..gij{[}iihhg...",
         "...gii{ihhhg....",
         "....ghiihhg.....",
         ".....ghhgg......",
         "......ghg.......",
         ".......g........",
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
    img(SHARD).save(T + 'resonance_shard.png'); img(MONOCLE).save(T + 'inspectors_monocle.png')
    for k in range(32): compass_frame(k).save(T + f'resonance_compass_{k:02d}.png')
    heart().save(T + 'resonant_heart.png')
    open(T + 'resonant_heart.png.mcmeta', 'w').write('{"animation": {"frametime": 6, "interpolate": false}}\n')
    print('ok')

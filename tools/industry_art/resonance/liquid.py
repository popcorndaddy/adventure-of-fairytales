"""Chapter 10 items and liquid: Raw Resonance (still and flowing, a recolour of vanilla's lava so it moves and glows the same way),
its bucket (vanilla's lava bucket recoloured), and the Resonance Phial in four fill levels (hand-placed grid).
    python3 liquid.py <assets/aof_industry>      (writes textures/block and textures/item)"""
import json, os, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(__file__)); from art import PAL as RES
VANILLA = os.environ.get('VANILLA_TEX', '/tmp/vanilla/tex')   # vanilla 1.20.1 textures, fetched for reference only
RAMP = [RES[c] for c in 'hijklmn']   # indigo to near-white: the liquid's darkest swirl is a deep periwinkle, its bright veins white
def hexrgb(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))

def ramp_recolour(src):
    """Each pixel takes our ramp's colour at its brightness rank within the texture, so lava's swirls become ours."""
    lum = lambda p: 0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2]
    ps = [lum(src.getpixel((x, y))) for y in range(src.height) for x in range(src.width) if src.getpixel((x, y))[3]]; lo, hi = min(ps), max(ps)
    out = Image.new('RGBA', src.size); R = [hexrgb(h) for h in RAMP]
    for y in range(src.height):
        for x in range(src.width):
            p = src.getpixel((x, y))
            if not p[3]: continue
            t = (lum(p) - lo) / (hi - lo) * (len(R) - 1); i = min(int(t), len(R) - 2); f = t - i
            out.putpixel((x, y), tuple(round(R[i][k] + (R[i + 1][k] - R[i][k]) * f) for k in range(3)) + (p[3],))
    return out

BUCKET_MAP = {'E38C3F': '8FB4EC', 'CC4628': '6B7FD6', 'E4D25C': 'D2F7FA', '7F3E2C': '34407A', '9F7F78': '8790B8', 'B68C7B': '9FA8CC'}
def bucket():
    src = Image.open(f'{VANILLA}/item/lava_bucket.png').convert('RGBA'); out = src.copy()
    for y in range(16):
        for x in range(16):
            r, g, b, a = src.getpixel((x, y)); h = '%02X%02X%02X' % (r, g, b)
            if a and h in BUCKET_MAP: out.putpixel((x, y), hexrgb(BUCKET_MAP[h]) + (a,))
    return out

PAL = dict(RES); PAL.update({'o': '404880', 'p': '6475AD', 'q': '8E9ECD', 'r': 'B7C4E5',   # Moonsilver stopper
                             'I': '9AAAC6', 'H': '46526E', 'G': 'DCE8F4'})                 # glass: lit edge, shaded edge, glint
# A slim vial with a Moonsilver stopper. '*' is liquid: its tone depends on the row and the fill level; empty glass shows through.
PHIAL = ["................",
         "......oooo......",
         "......oqro......",
         "......opqo......",
         ".....IGGGGH.....",
         "......IGGH......",
         ".....IG***H.....",
         ".....IG***H.....",
         ".....I****H.....",
         ".....I****H.....",
         ".....I****H.....",
         ".....I****H.....",
         ".....I****H.....",
         "......I**H......",
         ".......HH.......",
         "................"]
LIQUID = {6: 'lkk', 7: 'lkk', 8: 'lkkj', 9: 'kkjj', 10: 'kjji', 11: 'jjii', 12: 'jiih', 13: 'ih'}   # top rows brightest
def phial(level):
    """level 0 (empty) to 3 (full): the liquid fills from the bottom row up."""
    top = {0: 99, 1: 11, 2: 9, 3: 6}[level]
    im = Image.new('RGBA', (16, 16))
    for y, row in enumerate(PHIAL):
        k = 0
        for x, c in enumerate(row):
            if c == '.': continue
            if c == '*':
                tone = LIQUID[y][k]; k += 1
                if y >= top: im.putpixel((x, y), hexrgb(PAL['m' if y == top else tone]) + (255,))   # a bright meniscus
                else: im.putpixel((x, y), hexrgb(PAL['G']) + (70,))                               # faint empty glass
                continue
            im.putpixel((x, y), hexrgb(PAL[c]) + (255,))
    return im

if __name__ == '__main__':
    A = sys.argv[1]; T = A + '/textures/'
    os.makedirs(T + 'block', exist_ok=True); os.makedirs(T + 'item', exist_ok=True)
    for n, f in (('still', 'lava_still'), ('flow', 'lava_flow')):
        ramp_recolour(Image.open(f'{VANILLA}/block/{f}.png').convert('RGBA')).save(T + f'block/raw_resonance_{n}.png')
        json.dump({"animation": {"frametime": 3}}, open(T + f'block/raw_resonance_{n}.png.mcmeta', 'w'))
    bucket().save(T + 'item/raw_resonance_bucket.png')
    for lv in range(4): phial(lv).save(T + f'item/resonance_phial_{lv}.png')
    print('ok')

"""Chapter 10 items and liquid: Raw Resonance (still and flowing, a recolour of vanilla's lava so it moves and glows the same way),
and its bucket (vanilla's lava bucket recoloured). (The Resonance Phial was cut, owner 22 Dec. Resonance itself, the liquid, is resonance_liquid.py.)
    python3 liquid.py <assets/aof_industry>      (writes textures/block and textures/item)"""
import json, os, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(__file__)); from art import PAL as RES
VANILLA = os.environ.get('VANILLA_TEX', '/tmp/vanilla/tex')   # vanilla 1.20.1 textures, fetched for reference only
RAMP = ['1E1330', '2E1B4A', '42286A', '5A3A8C', '7653AE', '9E7FD0', 'C9B5EC']   # murky violet (owner, 22 Dec): raw, cloudy, unlike pure Resonance's bright blue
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

BUCKET_MAP = {'E38C3F': '9E7FD0', 'CC4628': '7653AE', 'E4D25C': 'C9B5EC', '7F3E2C': '42286A', '9F7F78': '8790B8', 'B68C7B': '9FA8CC'}
def bucket():
    src = Image.open(f'{VANILLA}/item/lava_bucket.png').convert('RGBA'); out = src.copy()
    for y in range(16):
        for x in range(16):
            r, g, b, a = src.getpixel((x, y)); h = '%02X%02X%02X' % (r, g, b)
            if a and h in BUCKET_MAP: out.putpixel((x, y), hexrgb(BUCKET_MAP[h]) + (a,))
    return out

if __name__ == '__main__':
    A = sys.argv[1]; T = A + '/textures/'
    os.makedirs(T + 'block', exist_ok=True); os.makedirs(T + 'item', exist_ok=True)
    for n, f in (('still', 'lava_still'), ('flow', 'lava_flow')):
        ramp_recolour(Image.open(f'{VANILLA}/block/{f}.png').convert('RGBA')).save(T + f'block/raw_resonance_{n}.png')
        json.dump({"animation": {"frametime": 3}}, open(T + f'block/raw_resonance_{n}.png.mcmeta', 'w'))
    bucket().save(T + 'item/raw_resonance_bucket.png')
    print('ok')

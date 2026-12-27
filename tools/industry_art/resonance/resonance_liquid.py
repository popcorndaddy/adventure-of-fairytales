"""Resonance, the attuned liquid (owner, 26 Dec: it replaces the Resonance Cell and comes in a bucket). Its still and flowing
textures and its bucket are made from Raw Resonance's (liquid.py, the approved lava recolour) taken into the crystals' indigo-to-cyan
light: each pixel keeps its brightness and takes the ramp colour at that brightness, so it reads as the same family, clearer.

    python3 resonance_liquid.py      (from anywhere; writes into industry-mod/res)"""
import os, shutil
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); T = os.path.join(HERE, '../../../industry-mod/res/assets/aof_industry/textures')
RAMP = ['34407A', '4A5BA8', '6B7FD6', '8FB4EC', '9FE6F2', 'D2F7FA', 'F4FFFF']     # the crystals' tones, dark to bright
RAMP = [tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) for h in RAMP]
def lum(p): return 0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2]
def violet(p): return p[3] > 0 and p[2] > p[1] + 20 and p[0] > p[1]        # Raw Resonance's purple, not the bucket's iron
def recolour(src, dst, only_violet=False):
    im = Image.open(src).convert('RGBA'); px = list(im.getdata())
    ls = [lum(p) for p in px if p[3] > 0 and (not only_violet or violet(p))]
    lo, hi = min(ls), max(ls)
    out = []
    for p in px:
        if p[3] == 0 or (only_violet and not violet(p)): out.append(p); continue
        t = (lum(p) - lo) / max(1, hi - lo) * (len(RAMP) - 1); i = min(len(RAMP) - 2, int(t)); f = t - i
        c = tuple(round(RAMP[i][k] + (RAMP[i + 1][k] - RAMP[i][k]) * f) for k in range(3))
        out.append(c + (p[3],))
    im.putdata(out); im.save(dst)
for kind in ('still', 'flow'):
    recolour(f'{T}/block/raw_resonance_{kind}.png', f'{T}/block/resonance_{kind}.png')
    shutil.copy(f'{T}/block/raw_resonance_{kind}.png.mcmeta', f'{T}/block/resonance_{kind}.png.mcmeta')
recolour(f'{T}/item/raw_resonance_bucket.png', f'{T}/item/resonance_bucket.png', only_violet=True)
print('ok')

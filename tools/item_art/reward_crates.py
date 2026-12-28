"""Quest reward crates: the vanilla chest, recoloured per tier (owner: items with a vanilla counterpart are recoloured
vanilla textures), shown in the inventory as a real 3D chest like the vanilla one.

  common     oak, iron latch (the vanilla look)
  rare       spruce, diamond latch
  epic       dark oak, amethyst latch
  legendary  gold-trimmed crimson wood, gold latch

The texture keeps the vanilla chest layout (64x64); the item model is three boxes (base, lid, latch) mapped onto it,
with the vanilla block display so it sits in a slot like a block.

Usage: python3 reward_crates.py <vanilla entity/chest/normal.png> <assets/aof_buddies dir> [preview.png]"""
import sys, os, json
from PIL import Image

SRC, ASSETS = sys.argv[1:3]
TIERS = {
    'common':    (['#3a2810', '#5f4219', '#8a6129', '#b4823b', '#cfa155'], ['#3b3b3b', '#6c6c6c', '#a8a8a8', '#d8d8d8']),
    'rare':      (['#24180c', '#3d2a17', '#5a3f24', '#765534', '#8f6b45'], ['#0d4a4a', '#1f8f87', '#4fd8cc', '#a8fff2']),
    'epic':      (['#160e06', '#2a1c0c', '#3f2a14', '#56391d', '#6c4a28'], ['#2c1650', '#5a2f9a', '#9a6ae0', '#d4bcfa']),
    'legendary': (['#3a0c10', '#64161a', '#8e2424', '#b03a2e', '#d05a3a'], ['#6a4413', '#b07a22', '#e8b84a', '#fbe69a']),
}
def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))
def lum(c): return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]

def ramp(cols, t):
    t = max(0.0, min(1.0, t)) * (len(cols) - 1); i = min(int(t), len(cols) - 2); k = t - i
    a, b = rgb(cols[i]), rgb(cols[i + 1])
    return tuple(round(a[j] + (b[j] - a[j]) * k) for j in range(3))

def recolour(src, tier):
    wood, metal = TIERS[tier]
    out = src.copy(); px = out.load()
    lo, hi = 20, 200                                # the vanilla chest's darkest outline and brightest plank
    for y in range(64):
        for x in range(64):
            r, g, b, a = px[x, y]
            if not a: continue
            l = lum((r, g, b))
            if x < 6 and y < 5:                         # the latch
                px[x, y] = ramp(metal, (l - 40) / 150) + (a,)
            elif l < 8:                                 # the black inside stays black
                continue
            elif tier != 'common' and l < 52:           # better crates are bound in their metal along every edge
                px[x, y] = ramp(metal, 0.25 + (l - 20) / 90) + (a,)
            else:
                px[x, y] = ramp(wood, (l - lo) / (hi - lo)) + (a,)
    return out

def uv(x0, y0, x1, y1): return [x0 / 4, y0 / 4, x1 / 4, y1 / 4]

def model(tier):
    tex = f'aof_buddies:item/{tier}_reward_crate'
    def box(frm, to, faces): return {'from': frm, 'to': to, 'faces': {k: {'uv': v, 'texture': '#t'} for k, v in faces.items()}}
    return {
        'parent': 'minecraft:block/block', 'gui_light': 'side', 'textures': {'t': tex, 'particle': tex},
        'elements': [
            box([1, 0, 1], [15, 10, 15], {'north': uv(42, 33, 56, 43), 'south': uv(14, 33, 28, 43), 'east': uv(0, 33, 14, 43),
                                         'west': uv(28, 33, 42, 43), 'down': uv(14, 19, 28, 33)}),
            box([1, 9, 1], [15, 14, 15], {'north': uv(42, 14, 56, 19), 'south': uv(14, 14, 28, 19), 'east': uv(0, 14, 14, 19),
                                         'west': uv(28, 14, 42, 19), 'up': uv(28, 0, 42, 14), 'down': uv(14, 0, 28, 14)}),
            box([7, 7, 0], [9, 11, 1], {'north': uv(1, 1, 3, 5), 'south': uv(4, 1, 6, 5), 'east': uv(0, 1, 1, 5),
                                       'west': uv(3, 1, 4, 5), 'up': uv(1, 0, 3, 1), 'down': uv(3, 0, 5, 1)}),
        ],
    }

if __name__ == '__main__':
    src = Image.open(SRC).convert('RGBA')
    os.makedirs(f'{ASSETS}/textures/item', exist_ok=True); os.makedirs(f'{ASSETS}/models/item', exist_ok=True)
    texs = {}
    for t in TIERS:
        texs[t] = recolour(src, t)
        texs[t].save(f'{ASSETS}/textures/item/{t}_reward_crate.png')
        with open(f'{ASSETS}/models/item/{t}_reward_crate.json', 'w') as f: json.dump(model(t), f, indent=2); f.write('\n')
    if len(sys.argv) > 3:
        # a quick slot preview: the front, the side and the top of each crate, laid out as the inventory shows a block
        from PIL import ImageDraw
        pv = Image.new('RGBA', (4 * 200 + 20, 220), (139, 139, 139, 255))
        for i, (t, tx) in enumerate(texs.items()):
            S = 180; im = Image.new('RGBA', (S, S))
            def face(region, quad, shade):
                reg = tx.crop(region); w, h = reg.size
                for v in range(h):
                    for u in range(w):
                        c = reg.getpixel((u, v))
                        if not c[3]: continue
                        pts = [quad(u / w, v / h), quad((u + 1) / w, v / h), quad((u + 1) / w, (v + 1) / h), quad(u / w, (v + 1) / h)]
                        ImageDraw.Draw(im).polygon(pts, fill=tuple(round(ch * shade) for ch in c[:3]) + (255,))
            cx, top = S / 2, 20
            # iso axes: x to the right-down, z to the left-down, y up
            def P(x, y, z): return (cx + (x - z) * 5.6, top + (x + z) * 2.8 + (16 - y) * 5.6)
            face((28, 0, 42, 14), lambda a, b: P(1 + 14 * a, 14, 1 + 14 * b), 1.0)                         # lid top
            face((42, 14, 56, 19), lambda a, b: P(1 + 14 * a, 14 - 5 * b, 15), 0.8)                       # lid front
            face((42, 33, 56, 43), lambda a, b: P(1 + 14 * a, 10 - 10 * b, 15), 0.8)                      # base front
            face((28, 14, 42, 19), lambda a, b: P(15, 14 - 5 * b, 15 - 14 * a), 0.62)                     # lid side
            face((28, 33, 42, 43), lambda a, b: P(15, 10 - 10 * b, 15 - 14 * a), 0.62)                    # base side
            face((1, 1, 3, 5), lambda a, b: P(7 + 2 * a, 11 - 4 * b, 16), 0.85)                            # latch
            pv.alpha_composite(im, (20 + i * 200, 20))
        pv.save(sys.argv[3])

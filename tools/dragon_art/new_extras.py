"""Model extras for the four new dragon types (concept, owner 26 Dec 22:53): parts on Ice and Fire's own bones, in the
same dragon_extras JSON format the game reads. Writes the JSON and solid textures painted from a colour's ramp.
python3 new_extras.py <out dir>"""
import json, os, sys, random
from PIL import Image
sys.path.insert(0, os.path.dirname(__file__))
from horns import paint, pack

def P(parent, name, dims, pos, rot, tex, offset=None, scale=None, **kw):
    w, h, d = dims
    p = {'parent': parent, 'name': name, 'dims': dims, 'pos': pos, 'offset': offset or [-w / 2, -h / 2, 0], 'rot': rot, 'uv': [0, 0], 'tex': tex}
    if scale: p['scale'] = scale
    p.update(kw); return p

CURL0, CURL = 10, -32          # rises from the snout tip, then curls back toward the eyes
def dune():
    parts = []
    # a thin, ribbed sail down the neck, tallest at the shoulders, its top edge serrated (painted, see tex_for)
    for bone, top, z, h, ln in (('BodyUpper', -2.2, -1.5, 4, 6), ('Neck1', -1.9, -3.0, 4, 5), ('Neck2', -2.6, -2.0, 3, 6), ('Neck3', -1.5, -2.8, 2, 6)):
        parts.append(P(bone, f'frill_{bone}', [1, h, ln], [0, top + .4, z], [-22, 0, 0], 'frill', offset=[-.5, -h, -ln / 2], scale=[.22, 1, 1]))
    # a thin horn rising from the snout tip and curling up and back (owner, 23:18: not thick, curled upwards)
    parts.append(P('HeadFront', 'nose1', [1, 2, 1], [0, -1.3, -4.3], [CURL0, 0, 0], 'horn', offset=[-.5, -2, -.5], scale=[1.1, 1, 1.1], grows=True))
    parts.append(P('nose1', 'nose2', [1, 2, 1], [0, -1.8, 0], [CURL, 0, 0], 'horn', offset=[-.5, -2, -.5], scale=[.8, 1, .8]))
    parts.append(P('nose2', 'nose3', [1, 2, 1], [0, -1.8, 0], [CURL, 0, 0], 'horn', offset=[-.5, -2, -.5], scale=[.6, 1, .6], minStage=4))
    return parts

def astral():
    parts = []
    def shard(parent, name, z, s, tilt=0):            # a long crystal point, turned 45 degrees so it reads as a diamond
        parts.append(P(parent, name, [1, 1, 3], [0, 0, z], [tilt, 0, 45], 'star', offset=[-.5, -.5, -.4], scale=[s, s, s], glow=True, grows=True))
    for bone, z in (('HornL3', 2.6), ('HornR3', 2.6), ('HornL6', 1.8), ('HornR6', 1.8), ('HornL8', 1.6), ('HornR8', 1.6)):
        shard(bone, f'star_{bone}', z, .7)
    for s_ in (1, 3, 5, 8, 10, 12, 14, 16):
        shard(f'spike{s_}', f'star_s{s_}', 2.4, .6)
    return parts

def thorn():
    parts = []
    for side, sx in (('L', 1), ('R', -1)):                                     # leaf frills fanning back from the head
        for i, (y, ry, rx, ln) in enumerate(((-1.4, 32, 18, 6), (-.2, 44, 4, 5), (1.0, 54, -12, 4))):
            parts.append(P('Head', f'leaf{side}{i}', [1, 3, ln], [2.4 * sx, y, -.6], [rx, ry * sx, 0], 'leaf', offset=[-.5, -1.5, 0], scale=[.25, 1, 1], grows=True))
    for s in range(1, 17):                                                      # curved, mossy thorns along the spine
        parts.append(P(f'spike{s}', f'thorn{s}', [1, 1, 2], [0, 0, 1.5], [-10, 0, 0], 'thorn', offset=[-.5, -.5, 0], scale=[.95, .95, 1]))
        parts.append(P(f'thorn{s}', f'thornTip{s}', [1, 1, 2], [0, 0, 1.8], [-24, 0, 0], 'thorn', offset=[-.5, -.5, 0], scale=[.55, .55, 1]))
    return parts

def umbral():
    parts = []
    for side, sx in (('L', 1), ('R', -1)):                                     # long, ragged horns sweeping back
        parts.append(P(f'Horn{side}3', f'horn{side}x', [1, 1, 4], [0, 0, 1.8], [-8, 6 * sx, 0], 'horn', offset=[-.5, -.8, 0], minStage=3))
        parts.append(P(f'horn{side}x', f'horn{side}y', [1, 1, 4], [0, 0, 3.6], [-6, 8 * sx, 0], 'horn', offset=[-.5, -.8, 0], scale=[.8, .8, 1], minStage=4))
        parts.append(P(f'horn{side}y', f'horn{side}z', [1, 1, 3], [0, 0, 3.6], [6, 6 * sx, 0], 'horn', offset=[-.5, -.8, 0], scale=[.6, .6, 1], minStage=5))
        parts.append(P(f'horn{side}x', f'barb{side}', [1, 1, 2], [0, -.3, 2], [-55, 0, 0], 'horn', offset=[-.5, -.5, 0], scale=[.6, .6, 1], minStage=4))
    return parts

TYPES = {'dune': ('firedragon', dune), 'astral': ('lightningdragon', astral), 'thorn': ('icedragon', thorn), 'umbral': ('icedragon', umbral)}

RES = 4                                                                     # extras textures are painted at 4x their layout size

def tex_for(parts, tones_by_tex, W=64, H=64):
    """Paint every part's box on its texture at RES x; returns {tex: image} and sets each part's uv (layout units)."""
    import numpy as np
    out = {}
    for tex in {p['tex'] for p in parts}:
        group = [p for p in parts if p['tex'] == tex]; uvs = pack_into(group, W, H)
        img = Image.new('RGBA', (W, H), (0, 0, 0, 0))
        for p in group:
            p['uv'] = uvs[p['name']]
            paint(img, p, p['uv'], tones_by_tex[tex], hash(p['name']) & 0xffff)
        big = np.asarray(img.resize((W * RES, H * RES), Image.NEAREST)).copy()
        done = set()
        for p in group:
            key = tuple(p['uv'])
            if key in done: continue
            done.add(key); detail(big, p, tex, tones_by_tex[tex])
        out[tex] = Image.fromarray(big)
    return out

def detail(a, p, tex, tones):
    """Hand-made detail at 4x: the frill's ribs and serrated top, the crystals' bright facets, the thorns' mossy base."""
    import numpy as np
    w, h, d = p['dims']; u, v = p['uv']; R = RES
    sides = [((u) * R, (v + d) * R, d * R, h * R), ((u + d + w) * R, (v + d) * R, d * R, h * R)]
    if tex == 'frill':
        a[v * R:(v + d) * R, (u + d) * R:(u + d + w) * R, 3] = 0              # no top face: the edge is the serration
        dark = np.array(tones[0], np.uint8)
        for (x0, y0, fw, fh) in sides:
            for x in range(fw):
                tooth = abs(((x % 6) / 6) * 2 - 1)                            # teeth 6 px apart, up to 5 px deep
                cut = int(round(5 * (1 - tooth)))
                a[y0:y0 + cut, x0 + x, 3] = 0
                if x % 6 == 3:                                                # a rib under each tooth
                    a[y0 + cut:y0 + fh, x0 + x, :3] = dark
                    if x + 1 < fw: a[y0 + cut:y0 + fh, x0 + x + 1, :3] = (dark.astype(int) + a[y0 + cut:y0 + fh, x0 + x + 1, :3].astype(int)) // 2
    elif tex == 'star':
        hi = np.array([255, 255, 255], np.uint8)
        for (x0, y0, fw, fh) in sides:                                         # a bright facet line down each side
            a[y0 + 1:y0 + fh - 1, x0 + fw // 2, :3] = hi
    elif tex == 'thorn':
        moss = np.array([92, 128, 52], np.uint8); rnd = random.Random(hash(p['name']))
        for (x0, y0, fw, fh) in sides:                                         # moss creeping up from the base
            for x in range(fw):
                for y in range(fh):
                    if x < fw * .35 + rnd.random() * 3: a[y0 + y, x0 + x, :3] = moss if rnd.random() < .7 else moss // 4 * 3

def pack_into(parts, W, H):
    x = y = row = 0; out = {}
    seen = {}
    for p in parts:
        key = tuple(p['dims'])
        if key in seen: out[p['name']] = seen[key]; continue                   # same-size parts share one painted area
        w, h, d = p['dims']; bw, bh = 2 * (w + d), d + h
        if x + bw > W: x, y, row = 0, y + row, 0
        out[p['name']] = seen[key] = [x, y]; x += bw; row = max(row, bh)
    return out

"""Draws an item as an inventory slot shows it, for previews: flat items as their texture, block-like and modelled
items (JSON elements) in 3D with their own GUI display rotation, lit like the game's side lighting.

    icon(item_id, size, roots) -> PIL image
roots: folders that hold assets/<namespace>/ (the vanilla assets, unzipped mod jars, our own res)."""
import os, json, math
from PIL import Image, ImageDraw

def _find(roots, ns, kind, path, ext):
    for r in roots:
        p = os.path.join(r, 'assets', ns, kind, path + ext)
        if os.path.exists(p): return p
    return None

def _split(ref, default_ns='minecraft'):
    ns, _, p = ref.partition(':')
    return (ns, p) if p else (default_ns, ns)

def load_model(roots, ref):
    """The model with its parents merged: textures, elements, display."""
    textures, elements, display, chain = {}, None, {}, []
    while ref:
        ns, p = _split(ref)
        f = _find(roots, ns, 'models', p, '.json')
        if not f: break
        m = json.load(open(f))
        chain.append(p)
        for k, v in m.get('textures', {}).items(): textures.setdefault(k, v)
        if elements is None and 'elements' in m: elements = m['elements']
        for k, v in m.get('display', {}).items(): display.setdefault(k, v)
        ref = m.get('parent')
        if ref in ('builtin/generated', 'minecraft:builtin/generated', 'builtin/entity'): chain.append(ref); break
    return textures, elements, display, chain

def _tex(roots, textures, key, depth=0):
    v = textures.get(key.lstrip('#'))
    if v is None or depth > 8: return None
    if v.startswith('#'): return _tex(roots, textures, v, depth + 1)
    ns, p = _split(v)
    f = _find(roots, ns, 'textures', p, '.png')
    if not f: return None
    im = Image.open(f).convert('RGBA')
    if im.height > im.width: im = im.crop((0, 0, im.width, im.width))       # animated strips: first frame
    return im

def _rot(v, rx, ry, rz):
    x, y, z = v
    for ang, axis in ((ry, 'y'), (rx, 'x'), (rz, 'z')):
        a = math.radians(ang); c, s = math.cos(a), math.sin(a)
        if axis == 'x': y, z = y * c - z * s, y * s + z * c
        elif axis == 'y': x, z = x * c + z * s, -x * s + z * c
        else: x, y = x * c - y * s, x * s + y * c
    return (x, y, z)

FACES = {  # corners in order (u0v0, u1v0, u1v1, u0v1) and the outward normal
    'north': (lambda a, b: [(b[0], b[1], a[2]), (a[0], b[1], a[2]), (a[0], a[1], a[2]), (b[0], a[1], a[2])], (0, 0, -1)),
    'south': (lambda a, b: [(a[0], b[1], b[2]), (b[0], b[1], b[2]), (b[0], a[1], b[2]), (a[0], a[1], b[2])], (0, 0, 1)),
    'west':  (lambda a, b: [(a[0], b[1], a[2]), (a[0], b[1], b[2]), (a[0], a[1], b[2]), (a[0], a[1], a[2])], (-1, 0, 0)),
    'east':  (lambda a, b: [(b[0], b[1], b[2]), (b[0], b[1], a[2]), (b[0], a[1], a[2]), (b[0], a[1], b[2])], (1, 0, 0)),
    'up':    (lambda a, b: [(a[0], b[1], a[2]), (b[0], b[1], a[2]), (b[0], b[1], b[2]), (a[0], b[1], b[2])], (0, 1, 0)),
    'down':  (lambda a, b: [(a[0], a[1], b[2]), (b[0], a[1], b[2]), (b[0], a[1], a[2]), (a[0], a[1], a[2])], (0, -1, 0)),
}
SHADE = {'up': 1.0, 'down': 0.5, 'north': 0.8, 'south': 0.8, 'west': 0.6, 'east': 0.6}

# items whose inventory look comes from code (a custom model loader or an entity renderer): the closest JSON model
ALIASES = {'minecraft:chest': ('model', 'aof_buddies:item/common_reward_crate'),
           'sophisticatedbackpacks:backpack': ('model', 'sophisticatedbackpacks:block/backpack_base')}

def icon(item_id, size, roots):
    if item_id in ALIASES:
        kind, ref = ALIASES[item_id]
        textures, elements, display, chain = load_model(roots, ref)
        if elements: return _draw(textures, elements, display, size, roots)
    ns, p = _split(item_id)
    textures, elements, display, chain = load_model(roots, f'{ns}:item/{p}')
    if not chain and _find(roots, ns, 'models', f'block/{p}', '.json'):        # no item model here: use the block's
        textures, elements, display, chain = load_model(roots, f'{ns}:block/{p}')
    if not chain and not textures:
        f = _find(roots, ns, 'textures', f'item/{p}', '.png')
        if f: textures = {'layer0': f'{ns}:item/{p}'}
    if elements is None:
        layer = _tex(roots, textures, 'layer0')
        if layer is None: return None
        out = layer.resize((size, size), Image.NEAREST)
        l1 = _tex(roots, textures, 'layer1')
        if l1: out.alpha_composite(l1.resize((size, size), Image.NEAREST))
        return out
    return _draw(textures, elements, display, size, roots)

def _draw(textures, elements, display, size, roots):
    gui = display.get('gui', {'rotation': [30, 225, 0], 'translation': [0, 0, 0], 'scale': [0.625] * 3})
    rx, ry, rz = gui.get('rotation', [30, 225, 0]); sc = gui.get('scale', [0.625] * 3)[0]; tr = gui.get('translation', [0, 0, 0])
    S = size * 4
    img = Image.new('RGBA', (S, S)); dr = ImageDraw.Draw(img)
    polys = []
    for el in elements:
        a, b = el['from'], el['to']
        for fname, face in el.get('faces', {}).items():
            corners, normal = FACES[fname]
            n = _rot(normal, rx, ry, rz)
            if n[2] < 0.01: continue                     # facing away (+z is towards the viewer here)
            tex = _tex(roots, textures, face['texture'])
            if tex is None: continue
            uv = face.get('uv') or [0, 0, 16, 16]
            pts = [_rot((c[0] - 8, c[1] - 8, c[2] - 8), rx, ry, rz) for c in corners(a, b)]
            depth = sum(pp[2] for pp in pts) / 4
            polys.append((depth, pts, tex, uv, SHADE[fname]))
    polys.sort(key=lambda t: t[0])
    k = S / 16 * sc
    def proj(pp): return (S / 2 + (pp[0] + tr[0]) * k, S / 2 - (pp[1] + tr[1]) * k)
    for _, pts, tex, uv, shade in polys:
        tw, th = tex.size
        u0, v0, u1, v1 = uv
        nu = max(1, round(abs(u1 - u0) * tw / 16)); nv = max(1, round(abs(v1 - v0) * th / 16))
        P = [proj(pp) for pp in pts]
        for j in range(nv):
            for i in range(nu):
                tu = (u0 + (u1 - u0) * (i + 0.5) / nu) * tw / 16; tv = (v0 + (v1 - v0) * (j + 0.5) / nv) * th / 16
                c = tex.getpixel((min(tw - 1, int(tu)), min(th - 1, int(tv))))
                if c[3] < 10: continue
                def at(fi, fj):
                    top = (P[0][0] + (P[1][0] - P[0][0]) * fi, P[0][1] + (P[1][1] - P[0][1]) * fi)
                    bot = (P[3][0] + (P[2][0] - P[3][0]) * fi, P[3][1] + (P[2][1] - P[3][1]) * fi)
                    return (top[0] + (bot[0] - top[0]) * fj, top[1] + (bot[1] - top[1]) * fj)
                q = [at(i / nu, j / nv), at((i + 1) / nu, j / nv), at((i + 1) / nu, (j + 1) / nv), at(i / nu, (j + 1) / nv)]
                col = tuple(round(ch * shade) for ch in c[:3]) + (255,)
                dr.polygon(q, fill=col, outline=col)
    return img.resize((size, size), Image.LANCZOS)

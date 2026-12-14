"""Render a Minecraft block-model JSON (cuboid elements, no rotations) with blockview, seen from the block's front
(north) and its west side, as a player standing in front of a north-facing block sees it. Study/preview only."""
import json, os
from PIL import Image
import blockview as bv

def load(path, root):
    d = json.load(open(path)); tex = {}; els = None
    while True:
        for k, v in d.get('textures', {}).items(): tex.setdefault(k, v)
        if els is None and 'elements' in d: els = d['elements']
        p = d.get('parent', '')
        if not p.startswith('aof_industry:'): break
        d = json.load(open(os.path.join(root, 'models', p.split(':')[1] + '.json')))
    def resolve(ref, seen=0):
        while ref.startswith('#') and seen < 8: ref = tex.get(ref[1:], ''); seen += 1
        return ref
    return els or [], resolve

def parts_of(path, root, texdir=None, overrides=None, rot=None):
    els, resolve = load(path, root); parts = []; cache = {}
    def img(ref):
        r = resolve(ref)
        if overrides and r in overrides: return overrides[r]
        if r not in cache:
            ns, p = r.split(':') if ':' in r else ('minecraft', r)
            f = os.path.join(texdir or os.path.join(root, 'textures'), p + '.png')
            im = Image.open(f).convert('RGBA'); cache[r] = im.crop((0, 0, 16, 16)) if im.height > im.width else im
        return cache[r]
    for e in els:
        (x1, y1, z1), (x2, y2, z2) = e['from'], e['to']
        lo, hi = (16 - x2, y1, 16 - z2), (16 - x1, y2, 16 - z1)   # turn 180°: north becomes the viewer-facing front
        fm = {}
        for mc, bvname, default in (('north', 'front', (16 - x2, 16 - y2, 16 - x1, 16 - y1)),
                                    ('west', 'side', (z1, 16 - y2, z2, 16 - y1)),
                                    ('up', 'up', (x1, z1, x2, z2))):
            f = e['faces'].get(mc)
            if not f: continue
            uv = f.get('uv', default); u0, v0, u1, v1 = uv
            if u0 > u1: u0, u1 = u1, u0
            if v0 > v1: v0, v1 = v1, v0
            if u1 - u0 < 1: u1 = u0 + 1
            if v1 - v0 < 1: v1 = v0 + 1
            fm[bvname] = (img(f['texture']), (int(u0), int(v0), int(round(u1)), int(round(v1))))
        parts.append((lo, hi, fm, rot))
    return parts

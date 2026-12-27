"""Placed skulls for the new types (owner, 26 Dec 23:10: skulls are one bone colour for every dragon, and the placed
skull must match too). Ice and Fire draws a placed skull as the dragon model's Head (and everything on it) with the
type's skeleton texture; ours add the type's head extras, painted in the same bone, so the skull matches the dragon.
python3 skulls.py <out dir>"""
import json, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, os.path.dirname(__file__))
import tbl_render
from tbl_render import render, load
from sheet import crop
from new_extras import TYPES, tex_for, RES

SRC = '/tmp/iaf/assets/iceandfire'
SKEL = {'firedragon': 'fire_skeleton', 'icedragon': 'ice_skeleton', 'lightningdragon': 'lightning_skeleton'}

def head_names(tbl):
    d, cubes = load(tbl); names = set()
    def walk(cs, inside):
        for c in cs:
            ins = inside or c['name'] == 'Head'
            if ins: names.add(c['name'])
            walk(c.get('children', []), ins)
    walk(cubes, False); return names

def bone_tones(skel, tbl):
    """The skull's own horn colours (its horn parts' texture areas), so extras join the horns without a colour step."""
    import zipfile
    a = np.asarray(Image.open(skel).convert('RGBA')).astype(float); d = json.loads(zipfile.ZipFile(tbl).read('model.json'))
    k = a.shape[1] / d['textureWidth']; m = np.zeros(a.shape[:2], bool)
    def walk(cs):
        for c in cs:
            if c['name'].startswith('Horn'):
                w, h, dd = c['dimensions']; u, v = c['txOffset']
                m[int(v * k):int((v + dd + h) * k), int(u * k):int((u + 2 * dd + 2 * w) * k)] = True
            walk(c.get('children', []))
    walk(d['cubes'])
    px = a[m & (a[..., 3] > 200)][:, :3]
    L = px @ np.array([.3, .59, .11]); o = px[np.argsort(L)]
    return [tuple(int(c) for c in o[int(len(o) * f)]) for f in (.15, .45, .75, .95)]

def skull_parts(tname, folder):
    tbl = f'{SRC}/models/tabula/{folder}/{folder}_base_male.tbl'; heads = head_names(tbl)
    parts = TYPES[tname][1](); ours = {p['name'] for p in parts}
    def on_head(p):
        while p['parent'] in ours: p = next(q for q in parts if q['name'] == p['parent'])
        return p['parent'] in heads
    keep = [dict(p) for p in parts if on_head(p)]
    for p in keep:
        p['tex'] = 'bone'; p.pop('glow', None)
        if tname == 'thorn' and p['name'].startswith('leaf'):     # soft leaves don't survive on a skull: the bony frill ridges under them do
            p['scale'] = [.3, .45, .8]
    return keep

if __name__ == '__main__':
    OUT = sys.argv[1]; os.makedirs(OUT, exist_ok=True)
    font = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 17)
    sheet = Image.new('RGB', (1600, 430), (40, 46, 58)); d = ImageDraw.Draw(sheet)
    for i, (tname, (folder, _)) in enumerate(TYPES.items()):
        tbl = f'{SRC}/models/tabula/{folder}/{folder}_base_male.tbl'; skel = f'{SRC}/textures/models/{folder}/{SKEL[folder]}_5.png'
        parts = skull_parts(tname, folder); tones = bone_tones(skel, tbl)
        texs = tex_for(parts, {'bone': tones}); tbl_render.EXTRA_SCALE.update({k: RES for k in texs})
        paths = {}
        for k, im in texs.items(): p = os.path.join(OUT, f'{tname}_{k}.png'); im.save(p); paths[k] = p
        jp = os.path.join(OUT, f'{tname}_skull.json'); json.dump({'parts': parts}, open(jp, 'w'), indent=1)
        json.dump({'parts': parts, 'textures': {'bone': {'size': [64, 64]}}}, open(jp, 'w'), indent=1)
        im = crop(render(tbl, skel, 235, 18, size=(900, 700), parts=jp, only='Head', extra_tex=paths)); im.thumbnail((380, 340))
        sheet.paste(im, (i * 400 + (400 - im.width) // 2, 60 + (340 - im.height) // 2), im)
        d.text((i * 400 + 16, 16), f'{tname.capitalize()} skull, placed ({folder[:-6]} dragon head)', font=font, fill=(240, 240, 240))
    sheet.save(os.path.join(OUT, 'skulls-placed.png'))

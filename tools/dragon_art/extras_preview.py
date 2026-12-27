"""Concept previews of the new types' model extras (new_extras.py) on their everyday colours."""
import json, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, os.path.dirname(__file__))
import tbl_render
from tbl_render import render
from sheet import crop
from new_extras import TYPES, tex_for, RES
from rares import membranes
from skins import recolour
from concepts import TYPES as CT

SRC = '/tmp/iaf/assets/iceandfire'; OUT = sys.argv[1]; os.makedirs(OUT, exist_ok=True)
TONES = {'star': [(150, 120, 255), (200, 182, 255), (240, 232, 255), (255, 255, 255)],
         'leaf': [(28, 66, 18), (48, 104, 30), (78, 146, 48), (136, 196, 86)],
         'thorn': [(42, 30, 20), (72, 54, 34), (102, 84, 52), (156, 170, 96)]}
font = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 18)
for tname, (folder, fn) in TYPES.items():
    title = tname.capitalize(); body_folder, base, _, cols = CT[title]
    ramp = cols[0][1]
    parts = fn(); tbl = f'{SRC}/models/tabula/{folder}/{folder}_base_male.tbl'
    tones = dict(TONES)
    tones['horn'] = [(70, 70, 74), (118, 116, 112), (160, 156, 148), (206, 202, 192)] if tname == 'umbral' else [tuple(int(c) for c in ramp[i]) for i in (1, 3, 4, 5)]
    tones['frill'] = [tuple(int(c * .9) for c in ramp[i]) for i in (1, 2, 3, 4)]
    texs = tex_for(parts, tones); tbl_render.EXTRA_SCALE.update({k: RES for k in texs})
    extra_paths = {}
    for k, im in texs.items():
        p = os.path.join(OUT, f'{tname}_{k}.png'); im.save(p); extra_paths[k] = p
    spec = {'parts': parts}; jp = os.path.join(OUT, f'{tname}.json'); json.dump(spec, open(jp, 'w'), indent=1)
    # the body texture: the type's first everyday colour
    img, lum, a = recolour(f'{SRC}/textures/models/{folder}/{base}_5.png', ramp)
    if tname == 'umbral':                                   # ash-grey bone horns and torn trailing edges on the wings
        import zipfile
        d = json.loads(zipfile.ZipFile(tbl).read('model.json')); k = img.shape[1] / d['textureWidth']
        def walk(cs):
            for c in cs:
                if c['name'].startswith('Horn'):
                    w, h, dd = c['dimensions']; u, v = c['txOffset']
                    ys, xs = slice(int(v * k), int((v + dd + h) * k)), slice(int(u * k), int((u + 2 * dd + 2 * w) * k))
                    L = lum[ys, xs][..., None]; img[ys, xs, :3] = np.array([70, 68, 66]) + L * np.array([150, 146, 138])
                walk(c.get('children', []))
        walk(d['cubes'])
        rects, frac = membranes(tbl, lum.shape)
        yy, xx = np.mgrid[0:img.shape[0], 0:img.shape[1]]
        tear = (np.nan_to_num(frac) > .78) & ((((xx * 7 + (xx // 5) * 13) % 11) < 5) | (np.nan_to_num(frac) > .93)) & (((xx // 3) % 4) != 0)
        img[tear & ~np.isnan(frac), 3] = 0
    tp = os.path.join(OUT, f'{tname}_body.png'); Image.fromarray(img.astype(np.uint8)).save(tp)
    sheet = Image.new('RGB', (1500, 520), (40, 46, 58)); dr = ImageDraw.Draw(sheet)
    dr.text((16, 10), f'{title} dragon: model extras (on {cols[0][0]})', font=font, fill=(240, 240, 240))
    tbl_render.STAGE[0] = 5
    full = crop(render(tbl, tp, 205, 26, size=(1100, 760), parts=jp, extra_tex=extra_paths)); full.thumbnail((700, 470))
    sheet.paste(full, (10, 40 + (470 - full.height) // 2), full)
    for j, (yaw, pitch) in enumerate(((250, 14), (150, 20))):
        hd = crop(render(tbl, tp, yaw, pitch, size=(900, 700), parts=jp, only='Neck1', extra_tex=extra_paths)); hd.thumbnail((380, 460))
        sheet.paste(hd, (730 + j * 385, 40 + (470 - hd.height) // 2), hd)
    sheet.save(os.path.join(OUT, f'concept-{tname}-extras.png')); print(tname)

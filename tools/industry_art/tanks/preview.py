"""Previews of the three tanks, from the real model files with zview: each with a liquid in it (water, lava, liquid experience),
beside a vanilla glass block and Create-style scale. The liquid is drawn as the renderer will draw it: a box inside the glass,
its top at the fill level.
    python3 preview.py <assets dir> <out png>"""
import os, sys, json, tempfile
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview')
import zview as Z
from PIL import Image, ImageDraw, ImageFont
import numpy as np
A = sys.argv[1]; MB = A + '/models/block'
ROOTS = {'aof_industry': A + '/textures', 'minecraft': '/tmp/vanilla/tex'}
D = tempfile.mkdtemp()
def liquid(tex, level, w):
    p = f'{D}/{tex.split("/")[-1]}_{level}_{w}.json'
    f = {k: {"texture": "#t", "uv": [0, 0, 16, 16]} for k in ('north', 'south', 'east', 'west', 'up', 'down')}
    json.dump({"textures": {"t": tex}, "elements": [{"from": [8 - w / 2 + .6, 1.5, 8 - w / 2 + .6], "to": [8 + w / 2 - .6, 1.5 + 13 * level, 8 + w / 2 - .6], "faces": f}]}, open(p, 'w'))
    return p
if __name__ == "__main__":
    # tinted water for the preview (in game the renderer tints it)
    a = np.asarray(Image.open('/tmp/vanilla/tex/block/water_still.png').convert('RGBA'), float)[:16]
    a[..., :3] *= np.array([0x3F, 0x76, 0xE4]) / 255.0; Image.fromarray(a.astype(np.uint8)).save('/tmp/vanilla/tex/block/water_tinted.png')
    names = (('copper_tank', 'minecraft:block/water_tinted', .55, 'Copper Tank: 8 buckets', 8),
             ('emberbrass_tank', 'minecraft:block/lava_still', .75, 'Emberbrass Tank: 32 buckets', 10),
             ('moonsilver_tank', 'aof_industry:block/experience_preview', .85, 'Moonsilver Tank: 128 buckets', 12))
    W = 380; sheet = Image.new('RGB', (W * 3, 470), (139, 139, 139)); d = ImageDraw.Draw(sheet)
    f = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 19)
    for i, (m, tex, lv, label, w) in enumerate(names):
        S = Z.Scene(ROOTS, scale=17, size=(W, 420), centre=(8, 9, 8), yaw=35, pitch=24)
        S.model(liquid(tex, lv, w), D); S.model(f'{MB}/{m}.json', MB)
        sheet.paste(S.image(), (i * W, 0)); tw = d.textlength(label, font=f); d.text((i * W + (W - tw) / 2, 430), label, fill=(255, 255, 255), font=f)
    sheet.save(sys.argv[2])

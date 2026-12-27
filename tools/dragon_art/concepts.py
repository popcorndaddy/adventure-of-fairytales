"""Concept sheets for the four new dragon types (owner, 26 Dec 22:26-22:32): Dune, Astral, Thorn, Umbral.
Each borrows one of Ice and Fire's dragon bodies; four everyday colours and two rare skins per type, made the same way
skins.py makes the real ones (a colour ramp over Ice and Fire's own shading, plus a full-bright glow layer).
python3 concepts.py <iceandfire textures/models dir> <out dir>"""
import os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, os.path.dirname(__file__))
from skins import recolour, part_map, bolts, seams, glow_layer
from tbl_render import render
from sheet import crop
from rares import make_rare
ANIM = {}

# type: (body folder, base colour, breath colours, [(name, ramp, rare glow or None)])
FR = 16
TYPES = {
 'Dune': ('firedragon', 'gray', [(120, 84, 40), (222, 184, 120), (250, 232, 190)], [
    ('Sandstone', [(70, 50, 30), (118, 88, 56), (164, 128, 86), (198, 164, 114), (222, 196, 146), (240, 224, 186)], None),
    ('Red Sand',  [(64, 28, 16), (110, 52, 28), (156, 82, 44), (190, 112, 66), (214, 146, 96), (234, 186, 140)], None),
    ('Saffron',   [(72, 46, 10), (124, 84, 20), (176, 126, 36), (210, 164, 60), (230, 198, 104), (246, 228, 162)], None),
    ('Ashen',     [(52, 48, 44), (88, 82, 74), (124, 116, 104), (158, 150, 136), (190, 184, 170), (222, 218, 206)], None),
    ('Glassed (rare)', [(34, 18, 6), (62, 34, 12), (94, 56, 20), (128, 82, 32), (164, 112, 48), (200, 148, 72)], 'glassed'),
    ('Mirage (rare)',  [(110, 96, 70), (150, 134, 102), (186, 170, 136), (214, 200, 166), (234, 224, 196), (250, 244, 226)], 'mirage'),
 ]),
 'Astral': ('lightningdragon', 'black', [(70, 30, 150), (170, 110, 255), (250, 230, 255)], [
    ('Midnight', [(8, 10, 26), (16, 20, 46), (28, 34, 74), (44, 52, 108), (70, 80, 146), (110, 120, 188)], None),
    ('Dusk',     [(22, 10, 26), (42, 18, 48), (66, 30, 76), (96, 48, 108), (132, 78, 146), (176, 124, 188)], None),
    ('Nebula',   [(6, 20, 28), (12, 38, 54), (22, 62, 84), (40, 92, 118), (70, 128, 154), (118, 172, 194)], None),
    ('Moonlit',  [(38, 40, 50), (66, 70, 84), (98, 102, 118), (134, 138, 154), (170, 174, 190), (210, 214, 228)], None),
    ('Constellation (rare)', [(4, 4, 10), (8, 8, 18), (14, 14, 30), (22, 22, 44), (34, 34, 62), (52, 52, 86)], 'constellation'),
    ('Eclipse (rare)', [(5, 5, 9), (10, 10, 16), (18, 18, 26), (28, 28, 38), (42, 42, 54), (62, 62, 78)], 'eclipse'),
 ]),
 'Thorn': ('icedragon', 'white', [(60, 110, 30), (150, 200, 70), (220, 240, 150)], [
    ('Moss',   [(20, 34, 14), (36, 58, 24), (56, 86, 36), (80, 114, 50), (110, 144, 70), (150, 180, 104)], None),
    ('Fern',   [(16, 42, 12), (30, 74, 22), (48, 108, 34), (72, 140, 48), (104, 170, 70), (150, 204, 110)], None),
    ('Bark',   [(32, 22, 14), (56, 40, 26), (84, 62, 40), (112, 86, 58), (142, 114, 80), (176, 150, 112)], None),
    ('Lichen', [(40, 46, 38), (68, 76, 62), (98, 108, 90), (128, 138, 116), (160, 170, 146), (196, 204, 182)], None),
    ('Bloom (rare)',  [(26, 52, 22), (44, 84, 34), (66, 116, 48), (92, 146, 66), (124, 176, 92), (168, 208, 130)], 'bloom'),
    ('Blight (rare)', [(18, 10, 22), (32, 20, 38), (48, 32, 56), (66, 48, 74), (90, 68, 98), (120, 96, 128)], 'blight'),
 ]),
 'Umbral': ('icedragon', 'white', [(20, 16, 30), (70, 60, 100), (150, 140, 190)], [
    ('Void',   [(6, 6, 8), (12, 12, 16), (20, 20, 26), (30, 30, 38), (44, 44, 54), (64, 64, 76)], None),
    ('Slate',  [(18, 20, 24), (32, 36, 42), (48, 54, 62), (66, 74, 84), (88, 98, 110), (118, 128, 140)], None),
    ('Abyss',  [(4, 12, 14), (8, 24, 28), (14, 38, 44), (22, 54, 62), (34, 74, 84), (52, 100, 110)], None),
    ('Gloam',  [(14, 8, 20), (26, 16, 36), (40, 26, 54), (56, 38, 74), (78, 56, 98), (106, 82, 128)], None),
    ('Soulfire (rare)', [(4, 6, 8), (8, 12, 16), (14, 20, 26), (22, 30, 38), (32, 44, 54), (46, 62, 74)], 'soulfire'),
    ('Wraith (rare)',   [(96, 98, 108), (132, 134, 146), (164, 166, 178), (192, 194, 204), (218, 220, 228), (240, 242, 248)], 'wraith'),
 ]),
}

def custom_glow(kind, core, halo, lum, a, parts, seed):
    h, w = lum.shape; r = np.random.default_rng(seed); g = np.zeros((h, w, 4), np.float32)
    solid = a > 8; wgt = parts if parts is not None else np.full((h, w), .5, np.float32)
    if kind in ('veins', 'edges'):
        base = glow_layer(kind, lum, a, seed, parts)
        lit = base[..., 3] > 0; hot = base[..., 3] > 150
        g[lit] = halo; g[hot] = core; return g
    if kind == 'smoke':                                   # dark smoke curling over the pale scales
        m = bolts(solid, r, max(6, int(solid.sum() / 260)), kinks=.05)
    else:                                                 # points: stars, flowers, spore spots
        dens = {'stars': 1 / 70, 'flowers': 1 / 140, 'spots': 1 / 160}[kind]
        m = (r.random((h, w)) < dens * (.4 + wgt)) & solid
        if kind != 'stars':                               # flowers and spores are little clusters, not single pixels
            m2 = m.copy()
            for dy, dx in ((0, 1), (1, 0), (1, 1)): m2 |= np.roll(np.roll(m, dy, 0), dx, 1)
            m = m2 & solid
    near = np.zeros_like(m)
    for dy, dx in ((0, 1), (0, -1), (1, 0), (-1, 0)): near |= np.roll(np.roll(m, dy, 0), dx, 1)
    near &= ~m & solid
    g[near] = halo; g[m] = core
    return g

def main(src, out):
    os.makedirs(out, exist_ok=True); tmp = os.path.join(out, 'tex'); os.makedirs(tmp, exist_ok=True)
    try: font = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 17); big = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 30)
    except OSError: font = big = ImageFont.load_default()
    for tname, (folder, base, breath, cols) in TYPES.items():
        tbl = os.path.join(src, '..', '..', 'models', 'tabula', folder, f'{folder}_base_male.tbl')
        cw, ch = 520, 250; sheet = Image.new('RGB', (cw * 3, ch * 2 + 120), (40, 46, 58)); d = ImageDraw.Draw(sheet)
        d.text((20, 18), f'{tname} dragon', font=big, fill=(245, 245, 245))
        d.text((20, 62), f"body: Ice and Fire's {folder.replace('dragon', ' dragon')}   breath:", font=font, fill=(210, 214, 222))
        bx = 20 + int(d.textlength(f"body: Ice and Fire's {folder.replace('dragon', ' dragon')}   breath:", font=font)) + 12
        for i in range(140):                               # breath colour, dark to bright
            f = i / 139; c = breath[0] if f < .5 else breath[1]; c2 = breath[1] if f < .5 else breath[2]; t = (f % .5) * 2
            d.line([(bx + i, 64), (bx + i, 82)], fill=tuple(int(c[k] * (1 - t) + c2[k] * t) for k in range(3)))
        for i, (name, ramp, glow) in enumerate(cols):
            p = os.path.join(src, folder, f'{base}_5.png')
            img, lum, a = recolour(p, ramp)
            gp = None; frame = None
            if isinstance(glow, str):                       # the animated rare skins (rares.py)
                img, frame = make_rare(glow, p, ramp, tbl, i * 97 + len(tname))
                gp = os.path.join(tmp, f'{tname}_{i}_glow.png'); Image.fromarray(np.clip(frame(.2), 0, 255).astype(np.uint8)).save(gp)
                ANIM.setdefault(tname, []).append((name, img, frame))
            tp = os.path.join(tmp, f'{tname}_{i}.png'); Image.fromarray(img.astype(np.uint8)).save(tp)
            if glow and frame is None:
                parts = part_map(tbl, lum.shape)
                g = custom_glow(glow[0], glow[1], glow[2], lum, a, parts, i * 97 + len(tname))
                gp = os.path.join(tmp, f'{tname}_{i}_glow.png'); Image.fromarray(np.clip(g, 0, 255).astype(np.uint8)).save(gp)
            im = crop(render(tbl, tp, 205, 30, size=(1100, 760), glow_path=gp)); im.thumbnail((cw - 16, ch - 40))
            x, y = (i % 3) * cw, 110 + (i // 3) * ch
            sheet.paste(im, (x + (cw - im.width) // 2, y + 32 + (ch - 40 - im.height) // 2), im)
            d.text((x + 16, y + 6), name, font=font, fill=(255, 226, 150) if 'rare' in name else (236, 236, 236))
        sheet.save(os.path.join(out, f'concept-{tname.lower()}-colours.png'))
        frames = []                                         # the two rare skins moving, side by side
        for f in range(FR):
            fr = Image.new('RGB', (cw * 2, ch + 10), (40, 46, 58)); dd = ImageDraw.Draw(fr)
            for k, (name, img, frame) in enumerate(ANIM.get(tname, [])):
                tp = os.path.join(tmp, f'{tname}_a{k}.png'); gp = os.path.join(tmp, f'{tname}_a{k}_g.png')
                if f == 0: Image.fromarray(img.astype(np.uint8)).save(tp)
                Image.fromarray(np.clip(frame(f / FR), 0, 255).astype(np.uint8)).save(gp)
                im = crop(render(tbl, tp, 205, 30, size=(1000, 700), glow_path=gp)); im.thumbnail((cw - 16, ch - 30))
                fr.paste(im, (k * cw + (cw - im.width) // 2, 34 + (ch - 30 - im.height) // 2), im)
                dd.text((k * cw + 16, 8), name, font=font, fill=(255, 226, 150))
            frames.append(fr)
        if frames: frames[0].save(os.path.join(out, f'concept-{tname.lower()}-rares.gif'), save_all=True, append_images=frames[1:], duration=110, loop=0)
        print(tname, 'done')

if __name__ == '__main__': main(sys.argv[1], sys.argv[2])

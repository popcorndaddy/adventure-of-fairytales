"""Concept sheets for the new types' forge blocks, dragonsteel, weapons and drops (owner, 26 Dec 23:00). Every icon is
one of Ice and Fire's own textures recoloured by brightness (so it keeps its exact shapes and shading), the way the
pack recolours vanilla counterparts. python3 forge_concepts.py <iceandfire textures dir> <out dir>"""
import os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont

def ramp(lum, stops):
    stops = np.array(stops, np.float32); n = len(stops) - 1
    x = np.clip(lum, 0, 1) * n; i = np.clip(x.astype(int), 0, n - 1); f = (x - i)[..., None]
    return stops[i] * (1 - f) + stops[i + 1] * f

def _load(path, frame=0):
    a = np.asarray(Image.open(path).convert('RGBA')).astype(np.float32)
    return a[frame * a.shape[1]:(frame + 1) * a.shape[1]] if a.shape[0] > a.shape[1] else a

def shared_mask(pattern, base):
    """Pixels Ice and Fire leaves the same in its fire, ice and lightning versions (grips, glass, cork, steel): kept
    exactly. Where the three differ in shape, the pixels that aren't coloured (greys) count as shared."""
    v = {t: _load(pattern.format(t)) for t in ('fire', 'ice', 'lightning')}
    a = v[base]
    if all(x.shape == a.shape for x in v.values()):
        same = np.ones(a.shape[:2], bool)
        for x in v.values(): same &= np.abs(x - a).max(-1) < 6
        return same
    mx, mn = a[..., :3].max(-1), a[..., :3].min(-1)
    return (mx - mn) / np.maximum(mx, 1) < .12

def recolour(path, stops, keep_hot=None, frame=0, keep=None):
    a = _load(path, frame)
    lum = (.299 * a[..., 0] + .587 * a[..., 1] + .114 * a[..., 2]) / 255
    v = lum[a[..., 3] > 8]; lo, hi = (np.percentile(v, 1), np.percentile(v, 99)) if v.size else (0, 1)
    out = a.copy(); out[..., :3] = ramp(np.clip((lum - lo) / max(1e-3, hi - lo), 0, 1), stops)
    if keep_hot is not None:                                   # the glowing parts (forge fire) get their own colours
        mx, mn = a[..., :3].max(-1), a[..., :3].min(-1)
        hot = ((mx - mn) / np.maximum(mx, 1) > .45) & (mx > 160)       # the bright, strongly coloured forge fire, in any base
        out[hot, :3] = ramp(lum[hot], keep_hot)
    if keep is not None: out[keep] = a[keep]                    # Ice and Fire's shared pixels stay exactly as they are
    return Image.fromarray(out.astype(np.uint8))

# per type: metal ramp, forge stone ramp, forge fire ramp, blood colour ramp, everyday colour ramps (for eggs, scales)
TYPES = {
 'Dune':   dict(base='fire', metal=[(58, 40, 18), (110, 80, 36), (166, 126, 62), (208, 172, 104), (236, 214, 160), (252, 244, 214)],
                stone=[(92, 66, 38), (142, 108, 66), (186, 150, 98), (214, 186, 132), (232, 214, 170)],
                fire=[(150, 90, 20), (230, 160, 50), (255, 226, 150)], blood=[(70, 40, 12), (150, 96, 34), (226, 172, 90)]),
 'Astral': dict(base='lightning', metal=[(6, 10, 36), (14, 26, 78), (28, 50, 124), (64, 94, 166), (200, 186, 136), (252, 242, 204)],     # night sky into starlight silver
                stone=[(6, 13, 32), (10, 22, 50), (16, 33, 70), (25, 48, 94), (40, 68, 124)],
                fire=[(170, 160, 120), (240, 232, 200), (255, 255, 248)], blood=[(8, 12, 34), (34, 52, 120), (160, 180, 236)]),
 'Thorn':  dict(base='ice', metal=[(20, 34, 16), (42, 70, 32), (72, 108, 50), (112, 146, 74), (160, 190, 112), (214, 230, 170)],
                stone=[(42, 50, 36), (66, 78, 56), (92, 106, 76), (120, 136, 98), (150, 166, 122)],
                fire=[(60, 120, 30), (150, 210, 70), (225, 250, 160)], blood=[(26, 50, 14), (70, 120, 34), (150, 200, 80)]),
 'Umbral': dict(base='ice', metal=[(6, 6, 6), (16, 16, 17), (30, 30, 32), (50, 50, 52), (82, 82, 84), (132, 132, 134)],
                stone=[(10, 10, 13), (18, 18, 23), (28, 28, 35), (42, 42, 51), (60, 60, 72)],
                fire=[(200, 196, 212), (60, 56, 72), (8, 6, 12)], blood=[(10, 10, 14), (44, 42, 54), (118, 116, 130)]),   # a dark core with a pale smoky rim
}

def iso(tex_top, tex_side, tex_front_special, s=40):
    """A small isometric 3x3x3 forge: bricks all round, the input on the front middle and a grill on top."""
    W, H = s * 8, s * 8; img = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    def face(tex, quad, shade):
        t = tex.convert('RGBA').resize((64, 64), Image.NEAREST)
        a = np.asarray(t).astype(np.float32); a[..., :3] *= shade; t = Image.fromarray(a.astype(np.uint8))
        (x0, y0), (x1, y1), (x3, y3) = quad[0], quad[1], quad[3]           # map the texture's corners onto the face
        M = np.array([[x1 - x0, x3 - x0, x0], [y1 - y0, y3 - y0, y0], [0, 0, 1]], np.float32) / np.array([[64, 64, 1], [64, 64, 1], [1, 1, 1]])
        inv = np.linalg.inv(M)
        layer = t.transform((W, H), Image.AFFINE, tuple(inv[:2].flatten()), Image.NEAREST); img.alpha_composite(layer)
    ox, oy = W / 2, s * 2.2
    def P(x, y, z): return (ox + (x - z) * s * .866, oy + (x + z) * s * .5 - y * s)
    for y in range(3):
        for z in range(3):
            for x in range(3):
                top = tex_side['grill'] if (x, y, z) == (1, 2, 1) else tex_top
                if y == 2: face(top, [P(x, y + 1, z), P(x + 1, y + 1, z), P(x + 1, y + 1, z + 1), P(x, y + 1, z + 1)], 1.0)
                if z == 2:
                    front = tex_front_special if (x, y) == (1, 1) else tex_side['brick']
                    face(front, [P(x, y + 1, z + 1), P(x + 1, y + 1, z + 1), P(x + 1, y, z + 1), P(x, y, z + 1)], .78)
                if x == 2: face(tex_side['brick'], [P(x + 1, y + 1, z + 1), P(x + 1, y + 1, z), P(x + 1, y, z), P(x + 1, y, z + 1)], .62)
    return img

def main(src, out):
    os.makedirs(out, exist_ok=True)
    font = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 16); big = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 26)
    B, I = os.path.join(src, 'block'), os.path.join(src, 'item')
    for name, t in TYPES.items():
        b = t['base']
        hl = [tuple(int(c + (255 - c) * .35) for c in t['blood'][2])]       # highlights: a lighter shade of the type's own blood
        def R(pattern, stops, hot=None, recol=True):
            path = pattern.format(b)
            if not recol: return Image.open(path).convert('RGBA')
            return recolour(path, stops, hot, keep=shared_mask(pattern, b))
        icons = [  # (label, image): Ice and Fire's own art for this body's type, only its coloured pixels changed
            ('Forge bricks', R(B + '/dragonforge_{}_brick.png', t['stone'])),
            ('Brick grill', R(B + '/dragonforge_{}_brick_grill.png', t['stone'], t['fire'])),
            ('Forge core', R(B + '/dragonforge_{}_core.png', t['stone'], t['fire'])),
            ('Forge input', R(B + '/dragonforge_{}_input_active.png', t['stone'], t['fire'])),
            ('Dragonsteel block', R(B + '/dragonsteel_{}_block.png', t['metal'])),
            ('Dragonsteel ingot', R(I + '/dragonsteel_{}_ingot.png', t['metal'])),
            ('Dragonsteel sword', R(I + '/dragonsteel_{}_sword.png', t['metal'])),
            ('Dragonsteel axe', R(I + '/dragonsteel_{}_axe.png', t['metal'])),
            ('Dragonsteel helmet', R(I + '/dragonsteel_{}_helmet.png', t['metal'])),
            ('Dragonsteel chestplate', R(I + '/dragonsteel_{}_chestplate.png', t['metal'])),
            ('Blood-dipped bone sword', R(I + '/dragon_sword_{}.png', t['blood'] + hl)),
            ('Dragon blood', R(I + '/{}_dragon_blood.png', t['blood'] + hl)),
            ('Dragon heart', R(I + '/{}_dragon_heart.png', t['blood'] + hl)),
            ('Dragon skull', R(I + '/dragon_skull_{}.png', None, recol=False)),
        ]
        sheet = Image.new('RGB', (1500, 660), (40, 46, 58)); d = ImageDraw.Draw(sheet)
        d.text((20, 14), f'{name} dragon: forge, dragonsteel and drops', font=big, fill=(245, 245, 245))
        bt = {'brick': icons[0][1], 'grill': icons[1][1]}
        f = iso(icons[0][1], bt, icons[3][1], s=52); f = f.crop(f.getbbox()); sheet.paste(f, (20 + (320 - f.width) // 2, 80), f)
        d.text((60, 80 + f.height + 10), 'The forge, assembled (3 x 3 x 3)', font=font, fill=(210, 214, 222))
        from concepts import TYPES as CT                     # eggs and scales in each everyday colour
        d.text((20, 470), 'Eggs and scales, in the four everyday colours', font=font, fill=(210, 214, 222))
        for k, (cname, cramp, glow) in enumerate([c for c in CT[name][3] if 'rare' not in c[0]]):
            egg = recolour(f"{I}/dragonegg_{ {'fire': 'red', 'ice': 'blue', 'lightning': 'electric'}[t['base']] }.png", cramp).resize((112, 112), Image.NEAREST)
            sc = recolour(f"{I}/scales_{ {'fire': 'red', 'ice': 'blue', 'lightning': 'electric'}[t['base']] }.png", cramp).resize((112, 112), Image.NEAREST)
            x = 20 + k * 370
            sheet.paste(egg, (x, 500), egg); sheet.paste(sc, (x + 130, 500), sc)
            d.text((x, 620), f'{cname} egg and scales', font=font, fill=(230, 230, 230))
        for i, (label, im) in enumerate(icons):
            cx, cy = 360 + (i % 7) * 160, 70 + (i // 7) * 200
            big_im = im.resize((128, 128), Image.NEAREST)
            sheet.paste(big_im, (cx, cy), big_im if big_im.mode == 'RGBA' else None)
            lines = label.split(' ', 1) if len(label) > 15 else [label]
            for j, ln in enumerate(lines): d.text((cx, cy + 134 + j * 18), ln, font=font, fill=(230, 230, 230))
        sheet.save(os.path.join(out, f'concept-{name.lower()}-forge.png')); print(name)

if __name__ == '__main__': main(sys.argv[1], sys.argv[2])

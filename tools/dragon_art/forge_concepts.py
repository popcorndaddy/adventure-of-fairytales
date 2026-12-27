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

def recolour(path, stops, keep_hot=None, frame=0):
    im = Image.open(path).convert('RGBA'); a = np.asarray(im).astype(np.float32)
    if a.shape[0] > a.shape[1]: a = a[frame * a.shape[1]:(frame + 1) * a.shape[1]]          # animated strip: one frame
    lum = (.299 * a[..., 0] + .587 * a[..., 1] + .114 * a[..., 2]) / 255
    v = lum[a[..., 3] > 8]; lo, hi = (np.percentile(v, 1), np.percentile(v, 99)) if v.size else (0, 1)
    out = a.copy(); out[..., :3] = ramp(np.clip((lum - lo) / max(1e-3, hi - lo), 0, 1), stops)
    if keep_hot is not None:                                   # the glowing parts (forge fire) get their own colours
        hot = (a[..., 0] - a[..., 2] > 60) & (a[..., 0] > 150)
        out[hot, :3] = ramp(lum[hot], keep_hot)
    return Image.fromarray(out.astype(np.uint8))

# per type: metal ramp, forge stone ramp, forge fire ramp, blood colour ramp, everyday colour ramps (for eggs, scales)
TYPES = {
 'Dune':   dict(metal=[(58, 40, 18), (110, 80, 36), (166, 126, 62), (208, 172, 104), (236, 214, 160), (252, 244, 214)],
                stone=[(92, 66, 38), (142, 108, 66), (186, 150, 98), (214, 186, 132), (232, 214, 170)],
                fire=[(150, 90, 20), (230, 160, 50), (255, 226, 150)], blood=[(70, 40, 12), (150, 96, 34), (226, 172, 90)]),
 'Astral': dict(metal=[(6, 8, 22), (16, 22, 52), (34, 46, 96), (70, 88, 146), (150, 166, 206), (240, 244, 255)],     # night sky into starlight silver
                stone=[(10, 14, 30), (18, 24, 48), (28, 36, 66), (42, 52, 88), (62, 74, 114)],
                fire=[(170, 160, 120), (240, 232, 200), (255, 255, 248)], blood=[(8, 12, 34), (34, 52, 120), (160, 180, 236)]),
 'Thorn':  dict(metal=[(20, 34, 16), (42, 70, 32), (72, 108, 50), (112, 146, 74), (160, 190, 112), (214, 230, 170)],
                stone=[(42, 50, 36), (66, 78, 56), (92, 106, 76), (120, 136, 98), (150, 166, 122)],
                fire=[(60, 120, 30), (150, 210, 70), (225, 250, 160)], blood=[(26, 50, 14), (70, 120, 34), (150, 200, 80)]),
 'Umbral': dict(metal=[(8, 8, 12), (22, 20, 30), (42, 38, 56), (70, 64, 90), (110, 104, 134), (168, 162, 190)],
                stone=[(22, 22, 26), (36, 36, 42), (54, 54, 62), (76, 76, 86), (102, 102, 114)],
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
        icons = [  # (label, image)
            ('Forge bricks', recolour(f'{B}/dragonforge_fire_brick.png', t['stone'])),
            ('Brick grill', recolour(f'{B}/dragonforge_fire_brick_grill.png', t['stone'], t['fire'])),
            ('Forge core', recolour(f'{B}/dragonforge_fire_core.png', t['stone'], t['fire'])),
            ('Forge input', recolour(f'{B}/dragonforge_fire_input_active.png', t['stone'], t['fire'])),
            ('Dragonsteel block', recolour(f'{B}/dragonsteel_fire_block.png', t['metal'])),
            ('Dragonsteel ingot', recolour(f'{I}/dragonsteel_fire_ingot.png', t['metal'])),
            ('Dragonsteel sword', recolour(f'{I}/dragonsteel_fire_sword.png', t['metal'])),
            ('Dragonsteel axe', recolour(f'{I}/dragonsteel_fire_axe.png', t['metal'])),
            ('Dragonsteel helmet', recolour(f'{I}/dragonsteel_fire_helmet.png', t['metal'])),
            ('Dragonsteel chestplate', recolour(f'{I}/dragonsteel_fire_chestplate.png', t['metal'])),
            ('Blood-dipped bone sword', recolour(f'{I}/dragon_sword_fire.png', t['blood'] + [(240, 236, 220)])),
            ('Dragon blood', recolour(f'{I}/fire_dragon_blood.png', t['blood'] + [(255, 250, 240)])),
            ('Dragon heart', recolour(f'{I}/fire_dragon_heart.png', t['blood'] + [(255, 240, 230)])),
            ('Dragon skull', recolour(f'{I}/dragon_skull_fire.png', t['stone'])),
        ]
        sheet = Image.new('RGB', (1500, 660), (40, 46, 58)); d = ImageDraw.Draw(sheet)
        d.text((20, 14), f'{name} dragon: forge, dragonsteel and drops', font=big, fill=(245, 245, 245))
        bt = {'brick': icons[0][1], 'grill': icons[1][1]}
        f = iso(icons[0][1], bt, icons[3][1], s=52); f = f.crop(f.getbbox()); sheet.paste(f, (20 + (320 - f.width) // 2, 80), f)
        d.text((60, 80 + f.height + 10), 'The forge, assembled (3 x 3 x 3)', font=font, fill=(210, 214, 222))
        from concepts import TYPES as CT                     # eggs and scales in each everyday colour
        d.text((20, 470), 'Eggs and scales, in the four everyday colours', font=font, fill=(210, 214, 222))
        for k, (cname, cramp, glow) in enumerate([c for c in CT[name][3] if 'rare' not in c[0]]):
            egg = recolour(f'{I}/dragonegg_red.png', cramp).resize((112, 112), Image.NEAREST)
            sc = recolour(f'{I}/scales_red.png', cramp).resize((112, 112), Image.NEAREST)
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

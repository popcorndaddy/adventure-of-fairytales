"""Hive Altar and Hive Pedestal textures and a 3D preview beside Mystical Agriculture's own altar.
The Hive versions keep Mystical Agriculture's shapes and layout, so they read as the same altar, upgraded: the stone
becomes dark hive-wood bricks, the red cloth runner becomes a honeycomb runner (hand-drawn cells, below), the gold trim stays."""
import json, sys, os
from PIL import Image
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '../batch5_soulforged'))
import staff3d

MA = '/home/user/ref/ma/src/main/resources/assets/mysticalagriculture/'
MB = '/home/user/aof/mysticalbees-mod/res/assets/mysticalbees/'
# dark hive-wood bricks for the frame (Mystical Agriculture's grey stone), so the honey runner and gold trim stand out
WOOD = {'1': (44, 26, 14), '2': (64, 40, 22), '3': (84, 56, 32), '4': (106, 72, 42), '5': (128, 92, 56)}
BRICK = ["1111111111111111",
         "4433333124433331",
         "4333332124333321",
         "3332222123332221",
         "1111111111111111",
         "3312443333331244",
         "3212433333321243",
         "2212333222221233",
         "1111111111111111",
         "4433333124433331",
         "4333332124333321",
         "3332222123332221",
         "1111111111111111",
         "3312443333331244",
         "3212433333321243",
         "2212333222221233"]
AMBER = {'1': (112, 52, 8), '2': (150, 76, 12), '3': (194, 108, 20), '4': (226, 146, 36), '5': (246, 190, 80), '6': (255, 226, 150)}
# one honeycomb cell, drawn by hand: lit upper left, honey pooling low
CELL = [".4554.",
        "445544",
        "444443",
        "444433",
        "433332",
        ".3322."]
def comb():
    g = [['2'] * 16 for _ in range(16)]
    for ox, oy in ((1, 1), (9, 1), (5, 9), (13, 9), (-3, 9)):
        for j, r in enumerate(CELL):
            for i, c in enumerate(r):
                if c != '.': g[(oy + j) % 16][(ox + i) % 16] = c
    # the wall right under each cell is in shadow
    for ox, oy in ((1, 1), (9, 1), (5, 9), (13, 9), (-3, 9)):
        for i in range(1, 5):
            y = (oy + 6) % 16; x = (ox + i) % 16
            if g[y][x] == '2': g[y][x] = '1'
    return g

def kind(c):
    r, g, b, a = c
    if not a: return None
    if r > 180 and g > 150 and b < 120: return 'gold'
    if r > g + 40: return 'cloth'
    return 'stone'

def hive(name):
    src = Image.open(MA + f'textures/block/{name}.png').convert('RGBA')
    g = comb(); out = Image.new('RGBA', (16, 16))
    golds = sorted({src.getpixel((x, y)) for x in range(16) for y in range(16) if kind(src.getpixel((x, y))) == 'gold'}, key=sum)
    ramp = [(196, 136, 20), (236, 184, 40), (255, 222, 90), (255, 244, 170)]
    for y in range(16):
        for x in range(16):
            c = src.getpixel((x, y)); k = kind(c)
            if k == 'stone': out.putpixel((x, y), WOOD[BRICK[y][x]] + (255,))
            elif k == 'cloth': out.putpixel((x, y), AMBER[g[y][x]] + (255,))
            elif k == 'gold':
                i = golds.index(c) * len(ramp) // max(1, len(golds)); out.putpixel((x, y), ramp[min(i, 3)] + (255,))
    return out

def atlas(texs, k=4):
    A = Image.new('RGBA', (16 * k * len(texs), 16 * k))
    for i, t in enumerate(texs): A.paste(t.resize((16 * k, 16 * k), Image.NEAREST), (16 * k * i, 0))
    return A

def elements(model, keys, k=4):
    out = []
    for e in model['elements']:
        f = {}
        for d, face in e['faces'].items():
            if face['texture'].lstrip('#') not in keys: face = dict(face, texture='#' + keys[0])
            u0, v0, u1, v1 = face.get('uv', [0, 0, 16, 16]); t = keys.index(face['texture'].lstrip('#'))
            u0, u1 = sorted((min(16, max(0, u0)), min(16, max(0, u1)))); v0, v1 = sorted((min(16, max(0, v0)), min(16, max(0, v1))))
            f[d] = (int(round(16 * k * t + u0 * k)), int(round(v0 * k)), int(round(16 * k * t + u1 * k)), int(round(v1 * k)))
            x0, y0, x1, y1 = f[d]; lim = 16 * k * (t + 1)
            x0 = min(x0, lim - 1); y0 = min(y0, 16 * k - 1); x1 = min(max(x1, x0 + 1), lim); y1 = min(max(y1, y0 + 1), 16 * k)
            f[d] = (x0, y0, x1, y1)
        out.append({'from': e['from'], 'to': e['to'], 'faces': f})
    return out

def scene(altar_tex, ped_tex):
    am = json.load(open(MA + 'models/block/infusion_altar.json')); pm = json.load(open(MA + 'models/block/infusion_pedestal.json'))
    A = atlas([altar_tex['side'], altar_tex['bottom'], altar_tex['top']])
    P = atlas([ped_tex])
    alt = staff3d.render([(e, None) for e in elements(am, ['1', '2', '3'])], 0.6, 0.45, 300, 11, (8, 7, 8), tex_img=A)
    ped = staff3d.render([(e, None) for e in elements(pm, ['1'])], 0.6, 0.45, 300, 11, (8, 8, 8), tex_img=P)
    return alt, ped

if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/altar'
    ma = {n: Image.open(MA + f'textures/block/infusion_{n}.png').convert('RGBA') for n in ('altar_side', 'altar_bottom', 'pedestal_top')}
    hv = {n: hive('infusion_' + n) for n in ('altar_side', 'altar_bottom', 'pedestal_top')}
    for n, im in hv.items(): im.save(f'{out}/hive_{n}.png')
    import core
    W = Image.new('RGBA', (1240, 760), (139, 139, 139, 255))
    for row, t in enumerate((ma, hv)):
        alt, ped = scene({'side': t['altar_side'], 'bottom': t['altar_bottom'], 'top': t['pedestal_top']}, t['pedestal_top'])
        W.paste(alt, (0, row * 310)); W.paste(ped, (300, row * 310))
        for i, n in enumerate(('altar_side', 'altar_bottom', 'pedestal_top')):
            W.paste(t[n].resize((128, 128), Image.NEAREST), (620 + i * 140, row * 310 + 80))
    ci = core.img(core.CORE)
    W.paste(ci.resize((160, 160), Image.NEAREST), (40, 620 - 30), ci.resize((160, 160), Image.NEAREST))
    W.paste(ci.resize((32, 32), Image.NEAREST), (240, 680), ci.resize((32, 32), Image.NEAREST))
    W.save(f'{out}/hive_altar_preview.png'); print('ok')

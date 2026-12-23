"""Hive Altar and Hive Pedestal textures and a 3D preview beside Mystical Agriculture's own altar.
The Hive versions keep Mystical Agriculture's shapes and layout, so they read as the same altar, upgraded: the stone
becomes black stone bricks, the red cloth runner becomes a honeycomb runner (hand-drawn cells, below), the gold trim stays."""
import json, sys, os
from PIL import Image
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '../batch5_soulforged'))
import staff3d

MA = '/home/user/ref/ma/src/main/resources/assets/mysticalagriculture/'
MB = '/home/user/aof/mysticalbees-mod/res/assets/mysticalbees/'
# dark hive-wood bricks for the frame (Mystical Agriculture's grey stone), so the honey runner and gold trim stand out
WOOD = {'1': (12, 10, 12), '2': (22, 19, 22), '3': (34, 30, 33), '4': (48, 43, 46), '5': (64, 58, 60)}   # black stone (owner, 23 Dec: "make it black")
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
AMBER = {'1': (52, 32, 10), '2': (84, 54, 14), '3': (156, 106, 22), '4': (198, 148, 38), '5': (222, 180, 64), '6': (240, 210, 116)}   # honey, toned down (owner, 23 Dec)
# one honeycomb cell, drawn by hand: 6 wide, 4 tall, one highlight pixel, honey pooling low. Rows of cells sit 5 px
# apart and half a cell over, with 2 px walls, so the comb reads calmly (owner, 23 Dec: "slightly crowded ... tone it down")
CELL = [".4554.",
        "445644",
        "344443",
        ".3333."]
def comb():
    g = [['2'] * 16 for _ in range(16)]
    for row in range(4):
        oy = row * 5; shift = 4 if row % 2 else 0
        for col in range(-1, 3):
            ox = col * 8 + shift
            for j, r in enumerate(CELL):
                for i, c in enumerate(r):
                    x, y = ox + i, oy + j
                    if c != '.' and 0 <= x < 16 and 0 <= y < 16: g[y][x] = c
    for y in range(16):          # the wall right under each row of cells is in shadow
        if y % 5 == 4: g[y] = ['1' if c == '2' else c for c in g[y]]
    return g

def kind(c):
    r, g, b, a = c
    if not a: return None
    if r > 180 and g > 150 and b < 120: return 'gold'
    if r > g + 40: return 'cloth'
    return 'stone'

# the pedestal's own layout (owner, 23 Dec: "slightly too much yellow on the pilons"): a slim honeycomb cross,
# a 4 px band across and a 2 px stripe up, framed in gold, with more black stone round it. S stone, G gold trim, C comb.
PEDESTAL = ["SSSSSSGCCGSSSSSS",
            "SSSSSSGCCGSSSSSS",
            "SSSSSSGCCGSSSSSS",
            "SSSSSSGCCGSSSSSS",
            "SSSSSSGCCGSSSSSS",
            "GGGGGGGCCGGGGGGG",
            "CCCCCCCCCCCCCCCC",
            "CCCCCCCCCCCCCCCC",
            "CCCCCCCCCCCCCCCC",
            "CCCCCCCCCCCCCCCC",
            "GGGGGGGCCGGGGGGG",
            "SSSSSSGCCGSSSSSS",
            "SSSSSSGCCGSSSSSS",
            "SSSSSSGCCGSSSSSS",
            "SSSSSSGCCGSSSSSS",
            "SSSSSSGCCGSSSSSS"]

def pedestal():
    g = comb(); out = Image.new('RGBA', (16, 16))
    for y, r in enumerate(PEDESTAL):
        for x, k in enumerate(r):
            if k == 'S': c = WOOD[BRICK[y][x]]
            elif k == 'C': c = AMBER[g[y][x]]
            else: c = (176, 104, 16) if (x > 8 or y > 8) else (234, 170, 52)   # trim: lit toward the top left
            out.putpixel((x, y), c + (255,))
    return out

def hive(name):
    src = Image.open(MA + f'textures/block/{name}.png').convert('RGBA')
    g = comb(); out = Image.new('RGBA', (16, 16))
    golds = sorted({src.getpixel((x, y)) for x in range(16) for y in range(16) if kind(src.getpixel((x, y))) == 'gold'}, key=sum)
    ramp = [(132, 72, 10), (176, 104, 16), (212, 138, 28), (234, 170, 52)]   # orange-gold trim, apart from the yellow comb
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
    out = sys.argv[1] if len(sys.argv) > 1 and not sys.argv[1].startswith('--') else '/tmp/altar'
    ma = {n: Image.open(MA + f'textures/block/infusion_{n}.png').convert('RGBA') for n in ('altar_side', 'altar_bottom', 'pedestal_top')}
    hv = {n: hive('infusion_' + n) for n in ('altar_side', 'altar_bottom')}
    hv['pedestal_top'] = pedestal()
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

def install():
    """Writes the approved textures, block models (on Mystical Agriculture's own shapes, as parents), blockstates and
    item models into the mod, and the Core's icon."""
    import core
    res = '/home/user/aof/mysticalbees-mod/res/assets/mysticalbees/'
    tex = {'hive_altar_side': hive('infusion_altar_side'), 'hive_altar_bottom': hive('infusion_altar_bottom'), 'hive_pedestal_top': pedestal()}
    for n, im in tex.items(): im.save(res + f'textures/block/{n}.png')
    core.img(core.CORE).save(res + 'textures/item/hive_altar_core.png')
    def w(path, obj): open(res + path, 'w').write(json.dumps(obj, indent=1) + '\n')
    w('models/block/hive_altar.json', {"parent": "mysticalagriculture:block/infusion_altar", "textures": {
        "1": "mysticalbees:block/hive_altar_side", "2": "mysticalbees:block/hive_altar_bottom", "3": "mysticalbees:block/hive_pedestal_top",
        "particle": "mysticalbees:block/hive_altar_side"}})
    w('models/block/hive_pedestal.json', {"parent": "mysticalagriculture:block/infusion_pedestal", "textures": {
        "1": "mysticalbees:block/hive_pedestal_top", "particle": "mysticalbees:block/hive_pedestal_top"}})
    for b in ('hive_altar', 'hive_pedestal'):
        w(f'blockstates/{b}.json', {"variants": {"": {"model": f"mysticalbees:block/{b}"}}})
        w(f'models/item/{b}.json', {"parent": f"mysticalbees:block/{b}"})
    w('models/item/hive_altar_core.json', {"parent": "minecraft:item/generated", "textures": {"layer0": "mysticalbees:item/hive_altar_core"}})

if __name__ == '__main__' and '--install' in sys.argv:
    install(); print('installed')

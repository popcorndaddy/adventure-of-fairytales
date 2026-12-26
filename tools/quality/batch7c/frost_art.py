"""Frostforged art (phase 7c), built from textures that already exist, as the owner asked (24 Dec: "take a base design for
an item, and change it a little and re colour it ... close to the other sets, with subtle differences"):

- armour icons, worn layers, glow layers and raised accents: the Stormforged ones, recoloured. Dark steel becomes pale
  frosted silver, the silver trims become ice blue, and the lightning seams become a soft white-blue frost glow.
- ingot: the approved set ingot grid in the frost palette.
- Glacier Staff: the Stormcaller's 3D body and floating head, recoloured, so the head is a glowing orb of ice.
- Glacier Ward: the Stormforged Bulwark's shield texture (vanilla's shield layout), recoloured, with a snowflake for the bolt.
- Rimeshot Longbow: vanilla's bow textures (all four draw states), the limbs frosted silver, the string white-blue.
- Frost Chakram: no vanilla or set item to start from, so a ring drawn in the set's palette, shaded like vanilla tools.

    python3 tools/quality/batch7c/frost_art.py            # writes the preview sheets only
    python3 tools/quality/batch7c/frost_art.py install    # also writes the textures and models into the mod
"""
import json, math, shutil, sys
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[3]
RES = ROOT / 'mysticalbees-mod/res/assets/mysticalbees'
TEX, MOD, ARM = RES / 'textures/item', RES / 'models/item', RES / 'textures/models/armor'
VAN = Path('/home/user/ref/mcassets/assets/minecraft')   # vanilla 1.20.1 assets (not in the repo)
OUT = Path('/mnt/project-files/aof-previews/mystical-bees')
sys.path.insert(0, str(ROOT / 'tools/quality/batch5_soulforged'))
from conv import ch          # noqa: E402  (Stormforged colour -> tone letter)
import w2                    # noqa: E402  (the approved ingot grid)

# Frost palette on the Stormforged tone letters: pale frosted silver plates, ice-blue trims, a soft frost glow.
# Outlines are a deep slate blue, never pure black.
FP = {'o': (54, 68, 94),
      '1': (82, 98, 124), '2': (100, 116, 140), '3': (120, 136, 160), '4': (140, 156, 178), '5': (164, 180, 200), '6': (188, 202, 220),
      '7': (210, 222, 236), '8': (232, 240, 248),
      'a': (58, 104, 150), 'b': (78, 132, 182), 'c': (104, 164, 210), 'd': (140, 196, 234), 'e': (186, 226, 250),
      'g': (110, 160, 214), 'h': (150, 198, 240), 'i': (198, 228, 252), 'j': (242, 250, 255)}
GLOW = {FP[k] for k in 'ghij'}

def recolour(im):
    im = im.convert('RGBA'); px = im.load()
    out = Image.new('RGBA', im.size, (0, 0, 0, 0)); po = out.load()
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            p = px[x, y]
            if p[3] == 0: continue
            po[x, y] = FP[ch(p[:3])] + (p[3],)
    return out

def armour_icons():
    return {n: recolour(Image.open(TEX / f'stormforged_{n}.png')) for n in ('helmet', 'chestplate', 'leggings', 'boots')}

def armour_layers():
    """The worn layers in frosted silver. Stormforged's lightning seams become ice-blue inlay on the plates, and the glow
    layers keep only scattered glints along them, so the armour sparkles with frost instead of crackling. The raised
    accent pieces are Frostforged's own (frost_accents.py)."""
    out = {}
    for n in ('layer_1', 'layer_2'):
        src = Image.open(ARM / f'stormforged_{n}.png').convert('RGBA'); sp = src.load()
        im = recolour(src); p = im.load()
        for y in range(im.size[1]):
            for x in range(im.size[0]):
                if sp[x, y][3] and ch(sp[x, y][:3]) in 'ghij':
                    p[x, y] = FP['c' if ch(sp[x, y][:3]) in 'gh' else 'd'] + (255,)
        out[n] = im
    for n in ('glow_1', 'glow_2'):
        im = recolour(Image.open(ARM / f'stormforged_{n}.png')); p = im.load()
        for y in range(im.size[1]):
            for x in range(im.size[0]):
                if p[x, y][3] and (x * 7 + y * 13) % 5 not in (0, 3):
                    p[x, y] = (0, 0, 0, 0)          # most of the seam goes; what's left is a scatter of glints
                elif p[x, y][3]:
                    p[x, y] = FP['j' if (x + y) % 2 else 'i'] + (255,)
        out[n] = im
    import frost_accents
    out['accents'], out['accents_glow'] = frost_accents.TEX, frost_accents.GLOW
    return out

ORB = ["bcdeedcb", "cdeiiedc", "deijjied", "eijjjjie", "eijjjjie", "deijjied", "cdeiiedc", "bcdeedcb"]

def weapons_atlas():
    """The Stormforged weapons atlas recoloured; the Stormcaller's storm orb (atlas 82,16 to 90,24) repainted as a glowing ice orb."""
    im = recolour(Image.open(TEX / 'stormforged_weapons.png')); p = im.load()
    for y, row in enumerate(ORB):
        for x, c in enumerate(row): p[82 + x, 16 + y] = FP[c] + (255,)
    return im

ICE = {'o': 'o', '3': 'a', '4': 'b', '5': 'b', '6': 'c', '7': 'd', '8': 'e'}

def ingot():
    """The set ingot grid in clear ice blue rather than silver, its streak a frost glow, with white rime crusted along the
    top edge and two small icicles hanging from the bottom (owner, 26 Dec: it read like a silver ingot)."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); p = im.load()
    for y, r in enumerate(w2.ING):
        for x, c in enumerate(r):
            if c != '.': p[x, y] = FP[ICE.get(c, c)] + (255,)
    for x in range(16):                         # rime: the top pixel of each column, every other one frosted white
        ys = [y for y in range(16) if p[x, y][3]]
        if ys and x % 2 == 0 and p[x, ys[0]][:3] != FP['o']: p[x, ys[0]] = FP['8'] + (255,)
        if ys and x % 3 == 1: p[x, ys[0]] = FP['j'] + (255,)
    for (x, y, c) in ((5, 13, 'd'), (5, 14, 'e'), (10, 12, 'd'), (10, 13, 'e')):   # icicles under the bottom edge
        if not p[x, y][3] or p[x, y][:3] == FP['o']: p[x, y] = FP[c] + (255,)
    return im

SNOW = [  # the Glacier Ward's emblem: a six-armed snowflake in place of the Bulwark's bolt; two frames that twinkle
    ["....h....", ".h..i..h.", "..h.i.h..", "...hih...", "hiiijiiih", "...hih...", "..h.i.h..", ".h..i..h.", "....h...."],
    ["....g....", ".g..h..g.", "..h.i.h..", "...iji...", "ghiijiihg", "...iji...", "..h.i.h..", ".g..h..g.", "....g...."]]

def shield():
    im = recolour(Image.open(TEX / 'stormforged_shield_model.png')); p = im.load()
    for f in range(im.size[1] // 64):
        y0 = 64 * f
        for y in range(y0 + 7, y0 + 18):
            for x in range(2, 12):
                if p[x, y][:3] in GLOW: p[x, y] = FP['5'] + (255,)
        shape = SNOW[0 if f in (0, 1, 3, 4) else 1]
        for yy, row in enumerate(shape):
            for xx, c in enumerate(row):
                if c != '.': p[3 + xx, y0 + 8 + yy] = FP[c] + (255,)
    return im

def chakram():
    """A slim 16 px ring, 13 px across: a two-pixel silver band lit from the top left, a one-pixel ice cutting edge round
    the outside, and four small blades swept the way it spins (clockwise). Its edge is a darker shade of the metal."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); p = im.load()
    c0 = 7.5
    lx, ly = -0.707, -0.707
    R_IN, R_EDGE, R_OUT = 4.15, 5.55, 6.45
    for y in range(16):
        for x in range(16):
            dx, dy = x - c0, y - c0
            r = math.hypot(dx, dy)
            if r < R_IN or r > R_OUT: continue
            lit = (dx * lx + dy * ly) / r
            if r > R_EDGE:
                c = 'e' if lit > 0.35 else 'd' if lit > -0.35 else 'c'
            else:
                c = '8' if lit > 0.45 else '7' if lit > -0.1 else '6' if lit > -0.6 else '5'
                if r < R_IN + 0.6: c = {'8': '6', '7': '5', '6': '5', '5': '4'}[c]   # the inner lip, a shade darker
            p[x, y] = FP[c] + (255,)
    # four blades: the 12 o'clock one leaves the rim and trails right; the others are it turned a quarter at a time
    top = [(8, 0, 'e'), (9, 0, 'd'), (10, 1, 'c')]
    def turn(x, y, k):
        for _ in range(k): x, y = 15 - y, x
        return x, y
    for k in range(4):
        for (x, y, c) in top:
            X, Y = turn(x, y, k)
            p[X, Y] = FP[{'e': 'd', 'd': 'c', 'c': 'b'}[c] if k in (1, 2) else c] + (255,)
    rim = [(x, y) for y in range(16) for x in range(16) if not p[x, y][3] and any(
        0 <= x + ox < 16 and 0 <= y + oy < 16 and p[x + ox, y + oy][3] for ox, oy in ((1, 0), (-1, 0), (0, 1), (0, -1)))]
    for (x, y) in rim:
        p[x, y] = (FP['3'] if math.hypot(x - c0, y - c0) < R_IN else FP['2']) + (255,)
    return im

def bow_recolour(im):
    """Vanilla bow: the brown limbs on a frosted-silver ramp with ice-blue tips, the grey string white-blue like frost, the
    grip wrapped in ice blue. The nocked arrow keeps vanilla's head and fletching."""
    im = im.convert('RGBA'); px = im.load()
    out = Image.new('RGBA', im.size, (0, 0, 0, 0)); po = out.load()
    wood = [FP['2'], FP['3'], FP['4'], FP['5'], FP['6'], FP['7'], FP['8']]
    for y in range(16):
        for x in range(16):
            pp = px[x, y]
            if not pp[3]: continue
            r, g, b = pp[:3]
            L = 0.3 * r + 0.59 * g + 0.11 * b
            if r == g == b and r == 68: c = FP['e']                      # string
            elif r == g == b and r in (107, 150): c = FP['c' if r == 107 else 'd']   # grip
            elif r >= g + 10 and g > b: c = FP[{40: 'o', 73: '3', 104: '5', 137: '7'}.get(r, '6')]   # limbs: outline, shadow, body, highlight
            else: c = (r, g, b)                                           # the arrow
            po[x, y] = c + (pp[3],)
    # ice crystals at both limb tips
    for (x, y, c) in ((14, 0, 'e'), (15, 1, 'd'), (15, 0, 'e'), (0, 14, 'e'), (1, 15, 'd'), (0, 15, 'e')):
        if not po[x, y][3]: po[x, y] = FP[c] + (255,)
    return out

BOW = ('', '_pulling_0', '_pulling_1', '_pulling_2')

def bows():
    return {n: bow_recolour(Image.open(VAN / f'textures/item/bow{n}.png')) for n in BOW}

# --- preview ----------------------------------------------------------------------------------------------------------
def sheet(path):
    icons = armour_icons(); cb = bows()
    tiles = [('Helmet', icons['helmet'].crop((0, 0, 32, 32)), Image.open(TEX / 'stormforged_helmet.png').crop((0, 0, 32, 32))),
             ('Chestplate', icons['chestplate'].crop((0, 0, 32, 32)), Image.open(TEX / 'stormforged_chestplate.png').crop((0, 0, 32, 32))),
             ('Leggings', icons['leggings'].crop((0, 0, 32, 32)), Image.open(TEX / 'stormforged_leggings.png').crop((0, 0, 32, 32))),
             ('Boots', icons['boots'].crop((0, 0, 32, 32)), Image.open(TEX / 'stormforged_boots.png').crop((0, 0, 32, 32))),
             ('Ingot', ingot(), Image.open(TEX / 'stormforged_ingot.png')),
             ('Frost Chakram', chakram(), None),
             ('Rimeshot Longbow', cb[''], Image.open(VAN / 'textures/item/bow.png')),
             ('Longbow (drawn)', cb['_pulling_2'], Image.open(VAN / 'textures/item/bow_pulling_2.png'))]
    S = 6; cell = 32 * S; pad = 14
    W = pad + len(tiles) * (cell + pad); H = cell + cell // 2 + 90
    out = Image.new('RGBA', (W, H), (139, 139, 139, 255)); d = ImageDraw.Draw(out)
    for i, (name, new, ref) in enumerate(tiles):
        x0 = pad + i * (cell + pad)
        big = new.resize((cell, cell), Image.NEAREST); out.paste(big, (x0, pad), big)
        d.text((x0, pad + cell + 6), name, fill=(20, 20, 20))
        if ref is not None:
            r = ref.convert('RGBA').resize((cell // 2, cell // 2), Image.NEAREST); out.paste(r, (x0, pad + cell + 26), r)
        g = new.resize((32, 32), Image.NEAREST) if new.size[0] == 16 else new
        out.paste(g, (x0 + cell // 2 + 20, pad + cell + 26), g)
        d.text((x0, pad + cell + 26 + cell // 2 + 4), 'started from / real size' if ref is not None else 'new / real size', fill=(40, 40, 40))
    out.save(path)

def sheet3d(path):
    """The worn armour (front, three quarters, back) with its own raised pieces, and the Glacier Ward beside the Bulwark."""
    from armor3d import Scene, skin_body, wear
    import frost_accents
    L = armour_layers()
    out = Image.new('RGBA', (1500, 860), (139, 139, 139, 255))
    for i, yaw in enumerate((0.0, 0.7, math.pi)):
        sc = Scene(380, 10.5, yaw, 0.12, (0, 16, 0)); skin_body(sc)
        wear(sc, L['layer_1'], L['layer_2'], L['glow_1'], L['glow_2']); frost_accents.draw(sc); out.paste(sc.img, (i * 360, 0))
    for k, f in enumerate((0, 2)):
        sh = shield().crop((0, 64 * f, 64, 64 * f + 64)).resize((200, 200), Image.NEAREST)
        out.paste(sh, (620 + k * 210, 440), sh)
    bw = Image.open(TEX / 'stormforged_shield_model.png').convert('RGBA').crop((0, 0, 64, 64)).resize((128, 128), Image.NEAREST)
    out.paste(bw, (680, 680), bw)
    d = ImageDraw.Draw(out)
    d.text((620, 650), 'Glacier Ward (two twinkle frames), started from the Bulwark:', fill=(20, 20, 20))
    out.save(path)

def install():
    for n, im in armour_icons().items():
        im.save(TEX / f'frostforged_{n}.png')
        shutil.copy(TEX / f'stormforged_{n}.png.mcmeta', TEX / f'frostforged_{n}.png.mcmeta')
        m = json.loads((MOD / f'stormforged_{n}.json').read_text()); m['textures']['layer0'] = f'mysticalbees:item/frostforged_{n}'
        (MOD / f'frostforged_{n}.json').write_text(json.dumps(m, indent=1) + '\n')
    ingot().save(TEX / 'frostforged_ingot.png')
    for n, im in armour_layers().items(): im.save(ARM / f'frostforged_{n}.png')
    weapons_atlas().save(TEX / 'frostforged_weapons.png')
    for part in ('body', 'orb'):
        s = (MOD / f'stormcaller_staff_{part}.json').read_text().replace('mysticalbees:item/stormforged_weapons', 'mysticalbees:item/frostforged_weapons')
        (MOD / f'glacier_staff_{part}.json').write_text(s)
    (MOD / 'glacier_staff.json').write_text((MOD / 'stormcaller_staff.json').read_text().replace('stormforged_weapons', 'frostforged_weapons'))
    shield().save(TEX / 'glacier_ward_model.png')
    shutil.copy(TEX / 'stormforged_shield_model.png.mcmeta', TEX / 'glacier_ward_model.png.mcmeta')
    for v in ('', '_blocking'):
        s = (MOD / f'stormforged_shield{v}.json').read_text().replace('stormforged_shield_model', 'glacier_ward_model').replace('stormforged_shield_blocking', 'glacier_ward_blocking')
        (MOD / f'glacier_ward{v}.json').write_text(s)
    chakram().save(TEX / 'frost_chakram.png')
    (MOD / 'frost_chakram.json').write_text(json.dumps({"parent": "minecraft:item/handheld", "textures": {"layer0": "mysticalbees:item/frost_chakram"}}, indent=1) + '\n')
    wb = json.loads((MOD / 'wailing_bow.json').read_text())        # the Wailing Bow's display and draw overrides
    for n, im in bows().items():
        im.save(TEX / f'rimeshot_longbow{n}.png')
        if n == '':
            m = json.loads(json.dumps(wb)); m['textures']['layer0'] = 'mysticalbees:item/rimeshot_longbow'
            for o in m.get('overrides', []): o['model'] = o['model'].replace('wailing_bow', 'rimeshot_longbow')
            for k, v in m.get('display', {}).items():           # held a little larger: a longbow
                if 'person' in k: v['scale'] = [round(x * 1.15, 3) for x in v.get('scale', [1, 1, 1])]
            (MOD / 'rimeshot_longbow.json').write_text(json.dumps(m, indent=1) + '\n')
        else:
            (MOD / f'rimeshot_longbow{n}.json').write_text(json.dumps({"parent": "mysticalbees:item/rimeshot_longbow",
                "textures": {"layer0": f"mysticalbees:item/rimeshot_longbow{n}"}}, indent=1) + '\n')
    print('installed')

if __name__ == '__main__':
    OUT.mkdir(parents=True, exist_ok=True)
    sheet(OUT / 'frostforged_v1.png')
    sheet3d(OUT / 'frostforged_worn_v1.png')
    if len(sys.argv) > 1 and sys.argv[1] == 'install': install()
    print('ok')

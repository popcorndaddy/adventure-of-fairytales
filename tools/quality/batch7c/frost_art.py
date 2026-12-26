"""Frostforged art (phase 7c), built from textures that already exist, as the owner asked (24 Dec: "take a base design for
an item, and change it a little and re colour it ... close to the other sets, with subtle differences"):

- armour icons, worn layers, glow layers and raised accents: the Stormforged ones, recoloured. Dark steel becomes pale
  frosted silver, the silver trims become ice blue, and the lightning seams become a soft white-blue frost glow.
- ingot: the approved set ingot grid in the frost palette.
- Glacier Staff: the Stormcaller's 3D body and floating head, recoloured, so the head is a glowing orb of ice.
- Glacier Ward: the Stormforged Bulwark's shield texture (vanilla's shield layout), recoloured, with a snowflake for the bolt.
- Rimeshot Crossbow: vanilla's crossbow textures (all six draw states), the wood as frosted silver and the string as ice.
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
FP = {'o': (30, 40, 60),
      '1': (52, 64, 86), '2': (68, 82, 106), '3': (88, 104, 128), '4': (110, 128, 152), '5': (134, 152, 176), '6': (158, 176, 198),
      '7': (182, 198, 216), '8': (206, 218, 232),
      'a': (72, 120, 156), 'b': (96, 150, 186), 'c': (126, 180, 212), 'd': (162, 210, 234), 'e': (204, 236, 250),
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
    return {n: recolour(Image.open(ARM / f'stormforged_{n}.png')) for n in ('layer_1', 'layer_2', 'glow_1', 'glow_2', 'accents', 'accents_glow')}

ORB = ["bcdeedcb", "cdeiiedc", "deijjied", "eijjjjie", "eijjjjie", "deijjied", "cdeiiedc", "bcdeedcb"]

def weapons_atlas():
    """The Stormforged weapons atlas recoloured; the Stormcaller's storm orb (atlas 82,16 to 90,24) repainted as a glowing ice orb."""
    im = recolour(Image.open(TEX / 'stormforged_weapons.png')); p = im.load()
    for y, row in enumerate(ORB):
        for x, c in enumerate(row): p[82 + x, 16 + y] = FP[c] + (255,)
    return im

def ingot():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(w2.ING):
        for x, c in enumerate(r):
            if c != '.': im.putpixel((x, y), FP[c] + (255,))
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
    """A 16 px ring, 13 px across: a bevelled silver band lit from the top left with a pale ice cutting edge round the
    outside, four short blades swept the way it spins (clockwise), and a frost-blue wrap on the inner edge where it is
    held. Its edge is a darker shade of the metal, never black."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); p = im.load()
    c0 = 7.5
    lx, ly = -0.707, -0.707
    R_IN, R_EDGE, R_OUT = 3.45, 5.6, 6.45
    for y in range(16):
        for x in range(16):
            dx, dy = x - c0, y - c0
            r = math.hypot(dx, dy)
            if r < R_IN or r > R_OUT: continue
            nx, ny = dx / r, dy / r
            lit = nx * lx + ny * ly
            if r > R_EDGE:                                     # the cutting edge
                c = 'e' if lit > 0.55 else 'd' if lit > -0.1 else 'c' if lit > -0.6 else 'b'
            elif r < R_IN + 0.75:                              # the inner lip, lit from the far side
                c = '6' if lit < -0.4 else '5' if lit < 0.3 else '4'
            else:
                u = (r - R_IN - 0.75) / (R_EDGE - R_IN - 0.75)
                t = (1 - abs(u - 0.45) * 2) * 0.5 + lit * 0.5
                c = '8' if t > 0.6 else '7' if t > 0.3 else '6' if t > 0.0 else '5' if t > -0.3 else '4'
            p[x, y] = FP[c] + (255,)
    # four blades: the 12 o'clock one leaves the rim and sweeps right; the others are it turned a quarter at a time
    top = [(7, 0, 'd'), (8, 0, 'e'), (9, 0, 'e'), (10, 0, 'd'), (11, 1, 'c')]
    def turn(x, y, k):
        for _ in range(k): x, y = 15 - y, x
        return x, y
    for k in range(4):
        for (x, y, c) in top:
            X, Y = turn(x, y, k)
            shade = {'e': 'd', 'd': 'c', 'c': 'b'}[c] if k in (1, 2) else c   # the lower right blades are in shadow
            p[X, Y] = FP[shade] + (255,)
    # the grip: a wrap across the band at the lower left
    for (x, y) in ((3, 10), (4, 11), (4, 10), (5, 11), (3, 9), (5, 12)):
        if p[x, y][3]: p[x, y] = (FP['1'] if (x + y) % 2 else FP['a']) + (255,)
    # a soft rim: empty pixels touching the metal take its darkest shade
    rim = [(x, y) for y in range(16) for x in range(16) if not p[x, y][3] and any(
        0 <= x + ox < 16 and 0 <= y + oy < 16 and p[x + ox, y + oy][3] for ox, oy in ((1, 0), (-1, 0), (0, 1), (0, -1)))]
    for (x, y) in rim:
        inner = math.hypot(x - c0, y - c0) < R_IN
        p[x, y] = (FP['3'] if inner else FP['2']) + (255,)
    p[5, 4] = FP['8'] + (255,)   # a glint
    return im

def crossbow_recolour(im):
    """Vanilla crossbow: the brown wood on a frosted-silver ramp, the grey string and fittings as ice; the loaded bolt
    (white and its own colours) is left as vanilla draws it."""
    im = im.convert('RGBA'); px = im.load()
    out = Image.new('RGBA', im.size, (0, 0, 0, 0)); po = out.load()
    wood = [FP['o'], FP['1'], FP['2'], FP['3'], FP['4'], FP['5'], FP['6'], FP['7'], FP['8']]
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            pp = px[x, y]
            if not pp[3]: continue
            r, g, b = pp[:3]
            L = 0.3 * r + 0.59 * g + 0.11 * b
            if r == g == b and r in (68, 109, 150, 151):   # vanilla's string and iron fittings
                c = {68: FP['b'], 109: FP['c'], 150: FP['d'], 151: FP['e']}[r]
            elif r > g + 10 and g > b:                     # wood
                c = wood[min(8, 1 + int(L / 17))]
            else:
                c = (r, g, b)                              # the bolt or firework
            po[x, y] = c + (pp[3],)
    return out

CROSSBOW = ('standby', 'pulling_0', 'pulling_1', 'pulling_2', 'arrow', 'firework')

def crossbows():
    return {n: crossbow_recolour(Image.open(VAN / f'textures/item/crossbow_{n}.png')) for n in CROSSBOW}

# --- preview ----------------------------------------------------------------------------------------------------------
def sheet(path):
    icons = armour_icons(); cb = crossbows()
    tiles = [('Helmet', icons['helmet'].crop((0, 0, 32, 32)), Image.open(TEX / 'stormforged_helmet.png').crop((0, 0, 32, 32))),
             ('Chestplate', icons['chestplate'].crop((0, 0, 32, 32)), Image.open(TEX / 'stormforged_chestplate.png').crop((0, 0, 32, 32))),
             ('Leggings', icons['leggings'].crop((0, 0, 32, 32)), Image.open(TEX / 'stormforged_leggings.png').crop((0, 0, 32, 32))),
             ('Boots', icons['boots'].crop((0, 0, 32, 32)), Image.open(TEX / 'stormforged_boots.png').crop((0, 0, 32, 32))),
             ('Ingot', ingot(), Image.open(TEX / 'stormforged_ingot.png')),
             ('Frost Chakram', chakram(), None),
             ('Rimeshot (standby)', cb['standby'], Image.open(VAN / 'textures/item/crossbow_standby.png')),
             ('Rimeshot (loaded)', cb['arrow'], Image.open(VAN / 'textures/item/crossbow_arrow.png'))]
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
    """The worn armour (front, three quarters, back), the Glacier Staff from two sides, and the Glacier Ward beside the Bulwark."""
    from armor3d import Scene, skin_body, wear
    import storm3d, staff3d
    L = armour_layers()
    out = Image.new('RGBA', (1500, 860), (139, 139, 139, 255))
    for i, yaw in enumerate((0.0, 0.7, math.pi)):
        sc = Scene(380, 10.5, yaw, 0.12, (0, 16, 0)); skin_body(sc)
        wear(sc, L['layer_1'], L['layer_2'], L['glow_1'], L['glow_2']); out.paste(sc.img, (i * 360, 0))
    atlas = weapons_atlas()
    els = [(e, None) for e in storm3d.T] + [(e, storm3d.spin(0.6, 0.0)) for e in storm3d.ORB]
    for i, (yaw, pitch) in enumerate(((0.5, 0.3), (2.0, 0.2))):
        im = staff3d.render(els, yaw, pitch, size=420, scale=9.5, centre=(8, 10, 8), tex_img=atlas, glowset=GLOW)
        out.paste(im.crop((60, 0, 360, 420)), (1080, 0) if i == 0 else (1080, 430))
        im = staff3d.render(els, yaw, pitch, size=300, scale=20, centre=(8, 23, 8), tex_img=atlas, glowset=GLOW)
        out.paste(im, (i * 300, 430 + 130))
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
    for n, im in crossbows().items():
        im.save(TEX / f'rimeshot_crossbow_{n}.png')
        m = json.loads((VAN / f'models/item/crossbow{"" if n == "standby" else "_" + n}.json').read_text())
        if n == 'standby':
            m['parent'] = 'minecraft:item/generated'
            for o in m['overrides']: o['model'] = o['model'].replace('item/crossbow', 'mysticalbees:item/rimeshot_crossbow')
            m['textures']['layer0'] = 'mysticalbees:item/rimeshot_crossbow_standby'
            (MOD / 'rimeshot_crossbow.json').write_text(json.dumps(m, indent=1) + '\n')
        else:
            m['parent'] = 'mysticalbees:item/rimeshot_crossbow'
            m['textures']['layer0'] = f'mysticalbees:item/rimeshot_crossbow_{n}'
            (MOD / f'rimeshot_crossbow_{n}.json').write_text(json.dumps(m, indent=1) + '\n')
    print('installed')

if __name__ == '__main__':
    OUT.mkdir(parents=True, exist_ok=True)
    sheet(OUT / 'frostforged_v1.png')
    sheet3d(OUT / 'frostforged_worn_v1.png')
    if len(sys.argv) > 1 and sys.argv[1] == 'install': install()
    print('ok')

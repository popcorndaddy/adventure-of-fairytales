"""Emberforged art (phase 7b), built from textures that already exist, as the owner asked (24 Dec: "take a base design
for an item, and change it a little and re colour it ... close to the other sets, with subtle differences"):

- armour icons, worn layers, glow layers and raised accents: the Stormforged ones, recoloured. Steel becomes char-black
  iron running to ember red, the silver trims become brass, and the lightning seams become glowing embers.
- ingot: the approved set ingot grid, with a molten seam where Soulforged has its soul streak.
- Brazier Staff: the Stormcaller's 3D body and floating head, recoloured, so the head is a glowing coal in a brass cage.
- Hearth Shield: the Stormforged Bulwark's shield texture (vanilla's shield layout), recoloured.
- Ember Axe: vanilla's Netherite Axe at double size, recoloured, with a glowing edge.
- Firebomb: vanilla's splash potion bottle, the liquid tinted Ember Honey orange, and the cork swapped for a lit fuse.

    python3 tools/quality/batch7b/ember_art.py preview      # writes the preview sheet only
    python3 tools/quality/batch7b/ember_art.py install      # also writes the textures and models into the mod
"""
import json, shutil, sys
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[3]
RES = ROOT / 'mysticalbees-mod/res/assets/mysticalbees'
TEX, MOD, ARM = RES / 'textures/item', RES / 'models/item', RES / 'textures/models/armor'
VAN = Path('/home/user/ref/mcassets/assets/minecraft/textures/item')   # vanilla 1.20.1 item textures
sys.path.insert(0, str(ROOT / 'tools/quality/batch5_soulforged'))
from conv import ch          # noqa: E402  (Stormforged colour -> tone letter, the same reader Soulforged used)
import w2                    # noqa: E402  (the approved ingot grid)

# Ember palette on the Stormforged tone letters. Outlines are the darkest char, never pure black.
EP = {'o': (30, 12, 9),
      '1': (30, 24, 24), '2': (42, 33, 32), '3': (55, 43, 41), '4': (70, 55, 51), '5': (88, 69, 62), '6': (108, 85, 75),
      '7': (130, 103, 90), '8': (156, 126, 108),
      'a': (112, 76, 36), 'b': (148, 102, 42), 'c': (188, 138, 56), 'd': (220, 176, 80), 'e': (246, 212, 124),
      'g': (176, 52, 12), 'h': (236, 112, 22), 'i': (255, 178, 58), 'j': (255, 236, 150)}

def recolour(im):
    """Every opaque pixel read as a Stormforged tone and written in the ember palette; alpha kept."""
    im = im.convert('RGBA'); px = im.load()
    out = Image.new('RGBA', im.size, (0, 0, 0, 0)); po = out.load()
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            p = px[x, y]
            if p[3] == 0: continue
            po[x, y] = EP[ch(p[:3])] + (p[3],)
    return out

def tone_ramp(im, ramp):
    """Vanilla art: map each pixel's brightness onto a ramp (darkest first), keeping alpha."""
    im = im.convert('RGBA'); px = im.load()
    lums = sorted({round(0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2]) for p in im.getdata() if p[3]})
    lo, hi = lums[0], lums[-1]
    out = Image.new('RGBA', im.size, (0, 0, 0, 0)); po = out.load()
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            p = px[x, y]
            if not p[3]: continue
            L = 0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2]
            i = min(len(ramp) - 1, int((L - lo) / max(1, hi - lo) * len(ramp)))
            po[x, y] = ramp[i] + (p[3],)
    return out

# --- pieces -----------------------------------------------------------------------------------------------------------
def armour_icons():
    return {n: recolour(Image.open(TEX / f'stormforged_{n}.png')) for n in ('helmet', 'chestplate', 'leggings', 'boots')}

def ingot():
    """The set ingot grid, two tones darker than the other sets' so it reads as blackened iron, with the molten seam."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(w2.ING):
        for x, c in enumerate(r):
            if c == '.': continue
            if c.isdigit(): c = str(max(1, int(c) - 2))
            im.putpixel((x, y), EP[c] + (255,))
    return im

def armour_layers():
    return {n: recolour(Image.open(ARM / f'stormforged_{n}.png')) for n in ('layer_1', 'layer_2', 'glow_1', 'glow_2', 'accents', 'accents_glow')}

def weapons_atlas():
    return recolour(Image.open(TEX / 'stormforged_weapons.png'))

FLAME = [  # the Hearth Shield's emblem: a hearth flame in place of the Bulwark's lightning bolt, two shapes that flicker
    ["...g....", "...hg...", "..ghh...", "..hih.g.", ".ghiihg.", ".hiijih.", "ghijjihg", "hijjjjih", ".hijjih.", "..hiih.."],
    ["....g...", "...gh...", "...hhg..", ".g.hih..", ".ghiihg.", ".hijiih.", "ghijjihg", "hijjjjih", ".hijjih.", "..hiih.."]]

def shield():
    """The Bulwark's texture recoloured; on the front face the lightning bolt is cleared to plain plate and a hearth flame
    flickers in its place (six frames, like the Bulwark's bolt)."""
    im = recolour(Image.open(TEX / 'stormforged_shield_model.png')); p = im.load()
    glow = {EP[k] for k in 'ghije'}
    for f in range(im.size[1] // 64):
        y0 = 64 * f
        for y in range(y0 + 7, y0 + 18):
            for x in range(2, 12):
                if p[x, y][:3] in glow: p[x, y] = EP['3'] + (255,)
        shape = FLAME[f % 2]
        dim = f in (2, 5)   # a softer frame twice a cycle
        for yy, row in enumerate(shape):
            for xx, c in enumerate(row):
                if c == '.': continue
                if dim: c = {'j': 'i', 'i': 'h', 'h': 'g', 'g': 'g'}[c]
                p[3 + xx, y0 + 7 + yy] = EP[c] + (255,)
    return im

def axe():
    """Vanilla Netherite Axe at 32 px: the head in char iron (netherite's warm highlights become ember red), the handle in dark
    wood, and the cutting edge on the left of the head glowing. Six frames: the edge glow swells and settles, like the other
    sets' pulse."""
    van = Image.open(VAN / 'netherite_axe.png').convert('RGBA')
    vp = van.load()
    small = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); ps = small.load()
    head_rows = {}
    for y in range(16):
        for x in range(16):
            p = vp[x, y]
            if not p[3]: continue
            r, g, b = p[:3]
            L = 0.3 * r + 0.59 * g + 0.11 * b
            warm = r > b + 12 and r > 60
            if y >= 8:   # the handle, running down to the bottom left
                ramp = [EP['o'], (50, 30, 22), (72, 44, 30), (96, 60, 40)]
                ps[x, y] = (EP['c'] if warm else ramp[min(3, int(L / 45))]) + (255,)
            else:        # the head
                ps[x, y] = (EP['5'] if warm and L < 90 else EP['g'] if warm else [EP['o'], EP['1'], EP['3'], EP['5'], EP['7'], EP['8']][min(5, int(L / 30))]) + (255,)
                head_rows.setdefault(y, []).append(x)
    big = small.resize((32, 32), Image.NEAREST)
    edge = []   # the leftmost two pixels of each head row at 32 px are the cutting edge
    for y, xs in head_rows.items():
        if 2 <= y <= 6:
            x0 = min(xs) * 2
            for yy in (2 * y, 2 * y + 1):
                edge += [(x0, yy, 0), (x0 + 1, yy, 1)]
    frames = []
    for lvl in (0, 1, 2, 3, 2, 1):
        im = big.copy(); p = im.load()
        for (x, y, inner) in edge:
            k = max(0, min(3, lvl + (1 if inner == 0 else 0) - (1 if inner else 0)))
            p[x, y] = EP['ghij'[k]] + (255,)
        frames.append(im)
    strip = Image.new('RGBA', (32, 32 * 6))
    for i, im in enumerate(frames): strip.paste(im, (0, 32 * i))
    return strip

def firebomb():
    """Vanilla splash potion: the glass as it is, the liquid tinted Ember Honey orange, the cork swapped for a fuse with a spark."""
    bottle = Image.open(VAN / 'splash_potion.png').convert('RGBA')
    over = Image.open(VAN / 'potion_overlay.png').convert('RGBA')
    tint = (240, 138, 30)
    liquid = Image.new('RGBA', over.size, (0, 0, 0, 0)); pl = liquid.load(); po = over.load()
    for y in range(16):
        for x in range(16):
            p = po[x, y]
            if p[3]: pl[x, y] = tuple(int(p[i] * tint[i] / 255) for i in range(3)) + (p[3],)
    im = Image.alpha_composite(liquid, bottle); pi = im.load(); pb = bottle.load()
    # the cork: vanilla's brown pixels at the top of the neck become a dark fuse cap
    for y in range(0, 5):
        for x in range(16):
            p = pb[x, y]
            if p[3] and p[0] > p[2] + 20: pi[x, y] = ((66, 36, 22) if (x + y) % 2 else (88, 50, 28)) + (255,)
    top = min(y for y in range(16) for x in range(16) if pb[x, y][3])
    rx = max(x for x in range(16) if pb[x, top][3])          # the neck's top right corner (vanilla's bottle leans right)
    for (x, y, c) in ((rx + 1, top - 1, (104, 92, 78)), (rx + 2, top - 2, EP['i']), (rx + 1, top - 2, EP['h']), (rx + 2, top - 1, EP['g'])):
        if 0 <= y < 16 and 0 <= x < 16: pi[x, y] = c + (255,)
    return im

# --- preview ----------------------------------------------------------------------------------------------------------
def sheet(path):
    icons = armour_icons()
    tiles = [('Helmet', icons['helmet'].crop((0, 0, 32, 32)), Image.open(TEX / 'stormforged_helmet.png').crop((0, 0, 32, 32))),
             ('Chestplate', icons['chestplate'].crop((0, 0, 32, 32)), Image.open(TEX / 'stormforged_chestplate.png').crop((0, 0, 32, 32))),
             ('Leggings', icons['leggings'].crop((0, 0, 32, 32)), Image.open(TEX / 'stormforged_leggings.png').crop((0, 0, 32, 32))),
             ('Boots', icons['boots'].crop((0, 0, 32, 32)), Image.open(TEX / 'stormforged_boots.png').crop((0, 0, 32, 32))),
             ('Ingot', ingot(), Image.open(TEX / 'soulforged_ingot.png')),
             ('Ember Axe', axe().crop((0, 96, 32, 128)), Image.open(VAN / 'netherite_axe.png')),
             ('Firebomb', firebomb(), Image.open(VAN / 'splash_potion.png'))]
    S = 6; cell = 32 * S; pad = 14
    W = pad + len(tiles) * (cell + pad); H = cell * 2 + 120
    out = Image.new('RGBA', (W, H), (139, 139, 139, 255))
    from PIL import ImageDraw
    d = ImageDraw.Draw(out)
    for i, (name, new, ref) in enumerate(tiles):
        x0 = pad + i * (cell + pad)
        big = new.resize((cell, cell), Image.NEAREST) if new.size[0] == 32 else new.resize((cell, cell), Image.NEAREST)
        out.paste(big, (x0, pad), big)
        r = ref.convert('RGBA').resize((cell // 2, cell // 2), Image.NEAREST)
        out.paste(r, (x0, pad + cell + 30), r)
        g = new.resize((32, 32), Image.NEAREST) if new.size[0] == 16 else new.resize((32, 32), Image.NEAREST)
        out.paste(g, (x0 + cell // 2 + 20, pad + cell + 30), g)
        d.text((x0, pad + cell + 6), name, fill=(20, 20, 20))
        d.text((x0, pad + cell + 30 + cell // 2 + 4), 'started from / real size', fill=(40, 40, 40))
    out.save(path)

def sheet3d(path):
    """The worn armour (front, three quarters, back), the Brazier Staff from two sides and the Hearth Shield beside the Bulwark."""
    import math
    from armor3d import Scene, skin_body, wear
    import storm3d, staff3d
    L = armour_layers()
    out = Image.new('RGBA', (1500, 860), (139, 139, 139, 255))
    for i, yaw in enumerate((0.0, 0.7, math.pi)):
        sc = Scene(380, 10.5, yaw, 0.12, (0, 16, 0)); skin_body(sc)
        wear(sc, L['layer_1'], L['layer_2'], L['glow_1'], L['glow_2']); out.paste(sc.img, (i * 360, 0))
    atlas = weapons_atlas()
    glow = {EP[k] for k in 'ghij'}
    els = [(e, None) for e in storm3d.T] + [(e, storm3d.spin(0.6, 0.0)) for e in storm3d.ORB]
    for i, (yaw, pitch) in enumerate(((0.5, 0.3), (2.0, 0.2))):
        im = staff3d.render(els, yaw, pitch, size=420, scale=9.5, centre=(8, 10, 8), tex_img=atlas, glowset=glow)
        out.paste(im.crop((60, 0, 360, 420)), (1080 + i * 0, 0) if i == 0 else (1080, 430))
        im = staff3d.render(els, yaw, pitch, size=300, scale=20, centre=(8, 23, 8), tex_img=atlas, glowset=glow)
        out.paste(im, (i * 300, 430 + 130))
    sh = shield().crop((0, 0, 64, 64)).resize((256, 256), Image.NEAREST)
    bw = Image.open(TEX / 'stormforged_shield_model.png').convert('RGBA').crop((0, 0, 64, 64)).resize((128, 128), Image.NEAREST)
    out.paste(sh, (640, 440), sh); out.paste(bw, (910, 440), bw)
    out.save(path)

def install():
    ic = armour_icons()
    for n, im in ic.items():
        im.save(TEX / f'emberforged_{n}.png')
        shutil.copy(TEX / f'stormforged_{n}.png.mcmeta', TEX / f'emberforged_{n}.png.mcmeta')
        m = json.loads((MOD / f'stormforged_{n}.json').read_text()); m['textures']['layer0'] = f'mysticalbees:item/emberforged_{n}'
        (MOD / f'emberforged_{n}.json').write_text(json.dumps(m, indent=1) + '\n')
    ingot().save(TEX / 'emberforged_ingot.png')
    for n, im in armour_layers().items(): im.save(ARM / f'emberforged_{n}.png')
    weapons_atlas().save(TEX / 'emberforged_weapons.png')
    for part in ('body', 'orb'):
        s = (MOD / f'stormcaller_staff_{part}.json').read_text().replace('mysticalbees:item/stormforged_weapons', 'mysticalbees:item/emberforged_weapons')
        (MOD / f'brazier_staff_{part}.json').write_text(s)
    s = (MOD / 'stormcaller_staff.json').read_text().replace('stormforged_weapons', 'emberforged_weapons')
    (MOD / 'brazier_staff.json').write_text(s)
    shield().save(TEX / 'hearth_shield_model.png')
    shutil.copy(TEX / 'stormforged_shield_model.png.mcmeta', TEX / 'hearth_shield_model.png.mcmeta')
    for v in ('', '_blocking'):
        s = (MOD / f'stormforged_shield{v}.json').read_text().replace('stormforged_shield_model', 'hearth_shield_model').replace('stormforged_shield_blocking', 'hearth_shield_blocking')
        (MOD / f'hearth_shield{v}.json').write_text(s)
    axe().save(TEX / 'ember_axe.png')
    (TEX / 'ember_axe.png.mcmeta').write_text(json.dumps({"animation": {"frametime": 3}}))
    m = json.loads((MOD / 'soul_scythe.json').read_text()) if False else None
    (MOD / 'ember_axe.json').write_text(json.dumps({"parent": "minecraft:item/handheld", "textures": {"layer0": "mysticalbees:item/ember_axe"}}, indent=1) + '\n')
    firebomb().save(TEX / 'firebomb.png')
    (MOD / 'firebomb.json').write_text(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": "mysticalbees:item/firebomb"}}, indent=1) + '\n')
    print('installed')

if __name__ == '__main__':
    sheet('/mnt/project-files/aof-previews/mystical-bees/emberforged_v1.png')
    sheet3d('/mnt/project-files/aof-previews/mystical-bees/emberforged_worn_v1.png')
    if len(sys.argv) > 1 and sys.argv[1] == 'install': install()
    print('ok')

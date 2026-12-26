"""Verdantforged art (phase 7d). Its own design, as the owner asked (26 Dec: each set "unique but close"):

- armour icons and worn layers: the Soulforged ones (a different cut from Stormforged), recoloured to the bible's leaf green
  and gold: the plates in leaf greens, the bone trims in gold, the soul glow in a bright spring-green bloom.
- raised pieces: its own (verdant_accents.py): a crown of branches with leaf tufts, leaf pauldrons, vine wraps, moss
  kneepads, moss cuffs and root toe caps.
- ingot: the set ingot grid in leaf-green metal with a thin gold leaf-vein inlay along its top.
- Thornfang Daggers and Verdant Sickle: 32x32, original designs in the style of the owner's references (verdant_blades.py).
- Bramble Ward: the Bulwark's shield texture (vanilla's shield layout) recoloured, with a leaf for the bolt.

    python3 tools/quality/batch7d/verdant_art.py            # previews only
    python3 tools/quality/batch7d/verdant_art.py install    # also writes the textures and models into the mod
"""
import json, math, shutil, sys
from pathlib import Path
from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[2]
RES = ROOT / 'mysticalbees-mod/res/assets/mysticalbees'
TEX, MOD, ARM = RES / 'textures/item', RES / 'models/item', RES / 'textures/models/armor'
OUT = Path('/mnt/project-files/aof-previews/mystical-bees')
sys.path.insert(0, str(ROOT / 'tools/quality/batch5_soulforged')); sys.path.insert(0, str(HERE))
import sf                    # noqa: E402  (the Soulforged palette: letter -> colour)
from conv import ch          # noqa: E402  (Stormforged colour -> letter)
import w2                    # noqa: E402

VP = {'o': (24, 34, 16),
      '1': (30, 44, 20), '2': (40, 60, 26), '3': (52, 78, 32), '4': (66, 98, 40), '5': (84, 120, 48), '6': (104, 144, 58),
      '7': (130, 170, 72), '8': (164, 200, 98),
      'a': (112, 80, 30), 'b': (152, 112, 40), 'c': (196, 152, 56), 'd': (228, 192, 86), 'e': (250, 228, 142),
      'g': (70, 176, 64), 'h': (116, 218, 84), 'i': (180, 246, 124), 'j': (238, 255, 204),
      # bark, for the grips and branches
      'w': (46, 30, 18), 'x': (68, 46, 26), 'y': (94, 64, 36), 'z': (122, 88, 52),
      # blossom petals
      'p': (226, 136, 170), 'q': (246, 186, 208), 'r': (255, 232, 240),
      'k': (206, 234, 150)}   # the bright sharp edge of a blade
GLOW = {VP[k] for k in 'ghij'}
SOUL = {v: k for k, v in sf.PAL.items()}

def from_soul(im):
    im = im.convert('RGBA'); px = im.load()
    out = Image.new('RGBA', im.size, (0, 0, 0, 0)); po = out.load()
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            p = px[x, y]
            if p[3]: po[x, y] = VP[SOUL[p[:3]]] + (p[3],)
    return out

def from_storm(im):
    im = im.convert('RGBA'); px = im.load()
    out = Image.new('RGBA', im.size, (0, 0, 0, 0)); po = out.load()
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            p = px[x, y]
            if p[3]: po[x, y] = VP[ch(p[:3])] + (p[3],)
    return out

def armour_icons():
    """The Soulforged icons recoloured. On the helmet the bone horns become bark horns, as on the worn helmet: their
    points turn to living green, and a band of vine winds round each one partway up."""
    out = {n: from_soul(Image.open(TEX / f'soulforged_{n}.png')) for n in ('helmet', 'chestplate', 'leggings', 'boots')}
    src = Image.open(TEX / 'soulforged_helmet.png').convert('RGBA'); sp = src.load(); im = out['helmet']; p = im.load()
    for f in range(im.size[1] // 32):
        horn = {}
        for y in range(32 * f, 32 * f + 12):
            for x in list(range(0, 9)) + list(range(23, 32)):
                if sp[x, y][3] and SOUL[sp[x, y][:3]] in 'abcde':
                    horn[(x, y)] = 'zyxw'['edcba'.index(SOUL[sp[x, y][:3]]) % 4]
        for side in (True, False):
            mine = {k: c for k, c in horn.items() if (k[0] < 16) == side}
            if not mine: continue
            top = min(y for (_, y) in mine)
            for (x, y), c in mine.items():
                if y <= top + 1: c = '7' if c in 'zy' else '6'                     # the green point
                elif y == top + 4: c = '6' if c in 'zy' else '5'                   # the vine band
                p[x, y] = VP[c] + (255,)
            tx = min(x for (x, y) in mine if y == top)
            p[tx, top] = VP['h'] + (255,)                                          # glowing at the very tip
    return out

def armour_layers():
    out = {n: from_soul(Image.open(ARM / f'soulforged_{n}.png')) for n in ('layer_1', 'layer_2', 'glow_1', 'glow_2')}
    import verdant_accents
    out['accents'], out['accents_glow'] = verdant_accents.TEX, verdant_accents.GLOW
    return out

def ingot():
    """The set ingot shape in leaf-green metal, a shade lighter than the other sets' so it reads as metal, with a thin gold
    vein inlaid along its top like a leaf's, its side veins branching off, and glints on the top edge."""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); p = im.load()
    for y, r in enumerate(w2.ING):
        for x, c in enumerate(r):
            if c == '.': continue
            p[x, y] = VP['1' if c == 'o' else '8' if c in 'hij' else str(max(1, int(c) - 1))] + (255,)
    for (x, y, c) in ((3, 6, 'b'), (4, 6, 'c'), (5, 5, 'c'), (6, 5, 'd'), (7, 5, 'c'), (8, 4, 'c'), (9, 4, 'd'), (10, 4, 'c'), (11, 3, 'b'),
                      (6, 4, 'b'), (9, 3, 'b'), (7, 6, 'b'), (10, 5, 'b'),          # the side veins
                      (13, 6, 'k'), (1, 6, '8'), (8, 7, '8'), (9, 7, '8')):          # glints
        p[x, y] = VP[c] + (255,)
    return im

def dagger():
    """A Thornfang Dagger, 32x32 (verdant_blades.py). You hold one in each hand; the inventory shows one."""
    import verdant_blades
    return verdant_blades.tidy(verdant_blades.dagger())

def sickle():
    """The Verdant Sickle, 32x32 (verdant_blades.py), held like vanilla's hoe."""
    import verdant_blades
    return verdant_blades.tidy(verdant_blades.sickle())

LEAF = [  # the Bramble Ward's emblem in place of the Bulwark's bolt: a leaf with a gold vein; two frames that sway
    ["....gh...", "...ghhg..", "..ghhhg..", "..ghdhhg.", ".ghhdhhg.", ".ghhdhg..", "..ghdhg..", "...gdg...", "....d....", "....d...."],
    ["...gh....", "..ghhg...", "..ghhhg..", ".ghhdhg..", ".ghhdhhg.", "..ghdhhg.", "..ghdhg..", "...gdg...", "....d....", "....d...."]]

def shield():
    im = from_storm(Image.open(TEX / 'stormforged_shield_model.png')); p = im.load()
    for f in range(im.size[1] // 64):
        y0 = 64 * f
        for y in range(y0 + 7, y0 + 18):
            for x in range(2, 12):
                if p[x, y][:3] in GLOW: p[x, y] = VP['4'] + (255,)
        shape = LEAF[0 if f in (0, 1, 5) else 1]
        for yy, row in enumerate(shape):
            for xx, c in enumerate(row):
                if c != '.': p[3 + xx, y0 + 7 + yy] = VP[c] + (255,)
    return im

# --- preview ----------------------------------------------------------------------------------------------------------
def sheet(path):
    icons = armour_icons()
    tiles = [('Helmet', icons['helmet'].crop((0, 0, 32, 32)), Image.open(TEX / 'soulforged_helmet.png').crop((0, 0, 32, 32))),
             ('Chestplate', icons['chestplate'].crop((0, 0, 32, 32)), Image.open(TEX / 'soulforged_chestplate.png').crop((0, 0, 32, 32))),
             ('Leggings', icons['leggings'].crop((0, 0, 32, 32)), Image.open(TEX / 'soulforged_leggings.png').crop((0, 0, 32, 32))),
             ('Boots', icons['boots'].crop((0, 0, 32, 32)), Image.open(TEX / 'soulforged_boots.png').crop((0, 0, 32, 32))),
             ('Ingot', ingot(), None), ('Thornfang Daggers', dagger(), None),
             ('Verdant Sickle', sickle(), None)]
    S = 6; cell = 32 * S; pad = 14
    out = Image.new('RGBA', (pad + len(tiles) * (cell + pad), cell + cell // 2 + 90), (139, 139, 139, 255)); d = ImageDraw.Draw(out)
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
    from armor3d import Scene, skin_body, wear
    import verdant_accents
    L = armour_layers()
    out = Image.new('RGBA', (1500, 640), (139, 139, 139, 255))
    for i, yaw in enumerate((0.0, 0.7, math.pi)):
        sc = Scene(420, 10.0, yaw, 0.12, (0, 19, 0)); skin_body(sc)
        wear(sc, L['layer_1'], L['layer_2'], L['glow_1'], L['glow_2']); verdant_accents.draw(sc); out.paste(sc.img, (i * 360, 0))
    for k, f in enumerate((0, 2)):
        sh = shield().crop((0, 64 * f, 64, 64 * f + 64)).resize((200, 200), Image.NEAREST)
        out.paste(sh, (1090 + (k % 2) * 200, 40 + 0), sh)
    ImageDraw.Draw(out).text((1090, 20), 'Bramble Ward (two sway frames)', fill=(20, 20, 20))
    out.save(path)

def install():
    for n, im in armour_icons().items():
        im.save(TEX / f'verdantforged_{n}.png')
        mc = TEX / f'soulforged_{n}.png.mcmeta'
        if mc.exists(): shutil.copy(mc, TEX / f'verdantforged_{n}.png.mcmeta')
        m = json.loads((MOD / f'soulforged_{n}.json').read_text()); m['textures']['layer0'] = f'mysticalbees:item/verdantforged_{n}'
        (MOD / f'verdantforged_{n}.json').write_text(json.dumps(m, indent=1) + '\n')
    ingot().save(TEX / 'verdantforged_ingot.png')
    for n, im in armour_layers().items(): im.save(ARM / f'verdantforged_{n}.png')
    dagger().save(TEX / 'thornfang_daggers.png')
    (MOD / 'thornfang_daggers.json').write_text(json.dumps({"parent": "minecraft:item/handheld", "textures": {"layer0": "mysticalbees:item/thornfang_daggers"}}, indent=1) + '\n')
    sickle().save(TEX / 'verdant_sickle.png')
    (MOD / 'verdant_sickle.json').write_text(json.dumps({"parent": "minecraft:item/handheld", "textures": {"layer0": "mysticalbees:item/verdant_sickle"}}, indent=1) + '\n')
    shield().save(TEX / 'bramble_ward_model.png')
    shutil.copy(TEX / 'stormforged_shield_model.png.mcmeta', TEX / 'bramble_ward_model.png.mcmeta')
    for v in ('', '_blocking'):
        s = (MOD / f'stormforged_shield{v}.json').read_text().replace('stormforged_shield_model', 'bramble_ward_model').replace('stormforged_shield_blocking', 'bramble_ward_blocking')
        (MOD / f'bramble_ward{v}.json').write_text(s)
    print('installed')

if __name__ == '__main__':
    OUT.mkdir(parents=True, exist_ok=True)
    sheet(OUT / 'verdantforged_v1.png')
    sheet3d(OUT / 'verdantforged_worn_v1.png')
    if len(sys.argv) > 1 and sys.argv[1] == 'install': install()
    print('ok')

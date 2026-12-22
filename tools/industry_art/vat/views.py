"""Mixing Vat previews drawn from the shipped models (models.py) and the game's own paddle motion (VatMotion.java, run through
PoseDump.java), so what the owner sees is what the game draws.
    python3 views.py <assets/aof_industry> <vanilla textures> <vanilla models> <out dir>
Writes: vat_mounts.png (the four mounts beside a campfire and a chain, each with a different brew), vat_stir.gif (the paddle
at rest, picking up, stirring a pink dye with pink smoke, slowing and settling), vat_brews.png (the colours by what it makes)."""
import sys, os, json, math, subprocess, tempfile, importlib.util
from PIL import Image, ImageDraw
H = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(H + '/../../..')
sys.path.insert(0, H + '/../zview'); from zview import Scene
sp = importlib.util.spec_from_file_location('vat_models', H + '/models.py'); M = importlib.util.module_from_spec(sp); sp.loader.exec_module(M)
V = M.V; ART = V.ART
A, VT, VM, OUT = sys.argv[1:5]
TMP = tempfile.mkdtemp(); T = TMP + '/textures'; os.makedirs(T + '/block', exist_ok=True)
DY = {'stand': V.STAND, 'hang': V.HANG, 'campfire': V.ON_FIRE, 'campfire_lit': V.ON_FIRE}

def poses(rows):
    """Poses for (a0, t, ts) rows from the game's own VatMotion."""
    o = tempfile.mkdtemp()
    subprocess.run(['javac', '-nowarn', '-d', o, ROOT + '/industry-mod/src/com/aof/industry/vat/VatMotion.java', H + '/PoseDump.java'], check=True, capture_output=True)
    r = subprocess.run(['java', '-cp', o, 'PoseDump'], input='\n'.join(f'{a} {b} {c}' for a, b, c in rows), capture_output=True, text=True, check=True)
    return [tuple(map(float, l.split())) for l in r.stdout.strip().splitlines()]

def tinted(name, rgb, alpha=255):
    """Vanilla water tinted to a colour, the way the renderer tints it."""
    w = Image.open(VT + '/block/water_still.png').convert('RGBA').crop((0, 0, 16, 16)); px = w.load()
    for y in range(16):
        for x in range(16):
            r, g, b, a = px[x, y]; v = (r + g + b) / 3 / 255
            px[x, y] = tuple(int(min(255, c * (0.55 + 0.75 * v))) for c in rgb) + (alpha,)
    w.save(f'{T}/block/{name}.png'); return 'tmp:block/' + name
def puff_tex(name, rgb, alpha):
    im = Image.new('RGBA', (8, 8))
    for y in range(8):
        for x in range(8):
            r = math.hypot(x - 3.5, y - 3.5)
            if r < 3.6: im.putpixel((x, y), tuple(min(255, c + (14 if r < 2.2 else 0)) for c in rgb) + (alpha,))
    im.save(f'{T}/block/{name}.png'); return 'tmp:block/' + name

def save_model(els, tex):
    p = TMP + '/m.json'; json.dump({"textures": tex, "elements": els}, open(p, 'w')); return p
def context(s, mount):
    """The campfire under it, or the chain above it."""
    if mount.startswith('campfire'):
        d = json.load(open(VM + '/block/template_campfire.json')); lit = mount == 'campfire_lit'
        els = [e for e in d['elements'] if lit or all(f['texture'] != '#fire' for f in e['faces'].values())]
        tex = {'log': 'minecraft:block/campfire_log', 'lit_log': 'minecraft:block/campfire_log_lit' if lit else 'minecraft:block/campfire_log',
               'fire': 'minecraft:block/campfire_fire', 'particle': 'minecraft:block/campfire_log'}
        s.model(save_model(els, tex), A + '/models', move=lambda p: (p[0], p[1] - 16, p[2]))
    if mount == 'hang':
        d = json.load(open(VM + '/block/chain.json'))
        s.model(save_model(d['elements'], {'all': 'minecraft:block/chain'}), A + '/models', move=lambda p: (p[0], p[1] + 16, p[2]))

def boxed(s, lo, hi, faces, frame):
    """A box in its own frame (x across, y along, z through) placed by frame(point)."""
    s.model(save_model([{"from": lo, "to": hi, "faces": faces}], {"a": "aof_industry:block/mixing_vat"}), A + '/models', move=frame)
def paddle(s, pose, dy):
    R = 16 + dy
    bx, by, bz, tx, ty, tz = pose
    B = (8 + bx, R + by, 8 + bz); Tp = (8 + tx, R + ty, 8 + tz)
    d = [Tp[i] - B[i] for i in range(3)]; L = math.sqrt(sum(c * c for c in d)); d = [c / L for c in d]
    rad = (bx, 0, bz); n = math.hypot(bx, bz) or 1; rad = (bx / n, 0, bz / n)
    u = (-rad[2], 0, rad[0])                                          # across: round the pot
    v = (d[1] * u[2] - d[2] * u[1], d[2] * u[0] - d[0] * u[2], d[0] * u[1] - d[1] * u[0])
    frame = lambda p: tuple(B[i] + p[0] * u[i] + p[1] * d[i] + p[2] * v[i] for i in range(3))
    stick = {f: {"texture": "#a", "uv": [9, 1.5, 15, 2], "rotation": 90} for f in ('north', 'south', 'east', 'west')}
    stick['up'] = stick['down'] = {"texture": "#a", "uv": [9, 1.5, 9.5, 2]}
    boxed(s, [-.5, 0, -.5], [.5, L, .5], stick, frame)
    blade = {f: {"texture": "#a", "uv": [9, 2, 10.5, 4]} for f in ('north', 'south', 'east', 'west', 'up', 'down')}
    boxed(s, [-1.5, -1.75, -.5], [1.5, 1.75, .5], blade, frame)

def scene(mount, brew=None, fill=1.0, pose=None, bubbles=(), puffs=(), size=(420, 520), scale=15, centre=None):
    dy = DY[mount]
    c = centre or (8, 8 + (dy if mount.startswith('campfire') else 0) + (4 if mount == 'hang' else 0), 8)
    s = Scene({'aof_industry': A + '/textures', 'minecraft': VT, 'tmp': T}, scale, size, c, 30, 26)
    context(s, mount)
    s.model(A + f'/models/block/mixing_vat_{mount}.json', A + '/models')
    lo, hi = M.SURFACE[mount]; y = lo + (hi - lo) * fill
    if brew: s.model(save_model([{"from": [3.2, y, 3.2], "to": [12.8, y + .01, 12.8], "faces": {"up": {"texture": "#b", "uv": [0, 0, 16, 16]}}}], {"b": brew}), A + '/models')
    if pose: paddle(s, pose, dy)
    for (x, z, k, tex) in bubbles:
        s.model(save_model([{"from": [x - k, y + .02, z - k], "to": [x + k, y + .02 + k * .8, z + k], "faces": {"up": {"texture": "#b", "uv": [0, 0, 16, 16]}, "north": {"texture": "#b", "uv": [0, 0, 16, 16]}, "east": {"texture": "#b", "uv": [0, 0, 16, 16]}}}], {"b": tex}), A + '/models')
    for (x, py, z, k, tex) in puffs:
        s.model(save_model([{"from": [x - k, y + py - k, z], "to": [x + k, y + py + k, z + .01], "faces": {"north": {"texture": "#b", "uv": [0, 0, 16, 16]}}}], {"b": tex}), A + '/models')
    return s.image().convert('RGB')

def label(im, text):
    d = ImageDraw.Draw(im); d.rectangle((0, im.height - 26, im.width, im.height), fill=(60, 60, 60)); d.text((10, im.height - 20), text, fill=(240, 240, 240)); return im

def rise(f, n, tex, spread=2.5):
    out = []
    for i in range(n):
        t = ((f / 30.0) + i / n) % 1
        if t < 0.9: out.append((8 + spread * math.sin(i * 1.9 + t * 3), 1 + 14 * t, 7 + 2 * math.cos(i * 2.3), 0.8 + 1.6 * t, tex))
    return out
def boil(f, tex):
    out = []
    for (x, z, ph) in ((5.5, 9.5, 0), (10, 6, 11), (7, 5.5, 19), (10.5, 10.5, 6)):
        t = ((f + ph) % 30) / 30.0
        if t < 0.7: out.append((x, z, 0.3 + 0.9 * (t / 0.7), tex))
    return out

if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    PINK, SWIFT, BROTH, WATER, LIME = (243, 139, 170), (124, 175, 198), (154, 106, 58), (63, 118, 228), (128, 199, 31)
    pink = tinted('pink', PINK); swift = tinted('swift', SWIFT); broth = tinted('broth', BROTH); water = tinted('water', WATER)
    ppuff = puff_tex('ppuff', (238, 150, 196), 255); steam = puff_tex('steam', (236, 236, 236), 190); spuff = puff_tex('spuff', (170, 205, 222), 255)
    pbub = puff_tex('pbub', (250, 196, 222), 255); bbub = puff_tex('bbub', (196, 150, 104), 255)
    rest = poses([(-math.pi / 2, 0, -1)])[0]
    # 1. the four mounts
    tiles = [label(scene('stand', pink, 0.8, rest, boil(3, pbub), rise(3, 4, ppuff)), 'On the floor: dyeing (pink smoke)'),
             label(scene('campfire', water, 1.0, rest), 'On a campfire, unlit: water'),
             label(scene('campfire_lit', broth, 1.0, rest, boil(9, bbub), rise(9, 4, steam)), 'On a lit campfire: a stew (plain steam)'),
             label(scene('hang', swift, 0.5, rest, (), rise(5, 3, spuff)), 'Hanging from a chain: a potion')]
    sheet = Image.new('RGB', (sum(t.width for t in tiles), tiles[0].height)); x = 0
    for t in tiles: sheet.paste(t, (x, 0)); x += t.width
    sheet.save(OUT + '/vat_mounts.png')
    # 2. the stir, at 2 game ticks a frame: rest, pick up, stir, slow and settle, rest
    a0 = -math.pi / 2; STIR = 76
    ticks = [t * 2 for t in range(-5, (STIR + 36 + 10) // 2)]
    ps = poses([(a0, max(0, t), STIR) for t in ticks])
    frames = []
    for i, (t, p) in enumerate(zip(ticks, ps)):
        working = 0 <= t <= STIR + 6
        im = scene('stand', pink, 0.8, p, boil(i, pbub) if working else (), rise(i, 4, ppuff) if working else (), size=(420, 500))
        frames.append(label(im, f'tick {t:4d}  ' + ('at rest' if t < 0 else 'lift and pick up' if t < 10 else 'stirring' if t <= STIR else
                                                     'slowing' if t <= STIR + 14 else 'sliding to the rim' if t <= STIR + 26 else 'knock and settle' if t <= STIR + 36 else 'at rest')))
    pal = frames[20].quantize(colors=255, method=Image.Quantize.MEDIANCUT)
    q = [fr.quantize(palette=pal, dither=Image.Dither.NONE) for fr in frames]
    q[0].save(OUT + '/vat_stir.gif', save_all=True, append_images=q[1:], duration=100, loop=0, disposal=1)
    # 3. colours by what it makes
    cols = [('Pink dye: pink smoke', pink, ppuff), ('Swiftness potion: its colour', swift, spuff),
            ('Stew: plain steam', broth, steam), ('Lime dye: lime smoke', tinted('lime', LIME), puff_tex('lpuff', (150, 214, 70), 255))]
    tiles = [label(scene('stand', b, 0.8, rest, (), rise(7, 4, pf), size=(300, 380), scale=11), n) for n, b, pf in cols]
    sheet = Image.new('RGB', (sum(t.width for t in tiles), tiles[0].height)); x = 0
    for t in tiles: sheet.paste(t, (x, 0)); x += t.width
    sheet.save(OUT + '/vat_brews.png')
    print('wrote', OUT)

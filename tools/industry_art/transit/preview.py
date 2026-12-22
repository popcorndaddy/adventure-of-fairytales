"""Preview of the Assembler sending work to a machine as floating items, moved by the game's own TransitMotion (PoseDump.java):
raw iron lifts out of a barrel touching the Assembler, floats to a furnace touching the barrel, the furnace smelts it, and the
ingot floats back to the Assembler's dome. Uses vanilla textures, so keep the output outside the repo.
python3 preview.py <assets/aof_industry> <vanilla textures> <out folder>"""
import math, os, sys, subprocess, tempfile, glob, json
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview')
import numpy as np
from PIL import Image, ImageDraw
from zview import Scene
A, VT, OUT = sys.argv[1:4]
R = {'aof_industry': A + '/textures', 'minecraft': VT}

def poses(rows):
    root = H + '/../../..'; o = tempfile.mkdtemp()
    subprocess.run(['javac', '--release', '17', '-d', o] + glob.glob(root + '/industry-mod/src/com/aof/industry/anim/*.java') + [H + '/PoseDump.java'], check=True, capture_output=True)
    r = subprocess.run(['java', '-cp', o, 'PoseDump'], input='\n'.join(' '.join(map(str, x)) for x in rows), capture_output=True, text=True, check=True)
    out = []
    for l in r.stdout.split('\n'):
        if not l.strip(): continue
        v = l.split(); out.append(dict(p=np.array([float(v[0]), float(v[1]), float(v[2])]), yaw=float(v[3]), pitch=float(v[4]), roll=float(v[5]),
                                      scale=float(v[6]), glow=float(v[7]), gone=v[8] == 'true', D=float(v[9])))
    return out

def Ry(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
def Rz(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
def Rx(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
TEX = {}
def tex(name):
    if name not in TEX: TEX[name] = np.asarray(Image.open(f'{VT}/item/{name}.png').convert('RGBA').crop((0, 0, 16, 16)), np.float32)
    return TEX[name]
GLINT = np.zeros((2, 2, 4), np.float32); GLINT[:] = (200, 160, 255, 255)

HALO = None
def halo_tex():
    """A soft violet glow: brightest in the middle, fading to nothing at the edge."""
    global HALO
    if HALO is None:
        y, x = np.mgrid[0:32, 0:32]; r = np.hypot(x - 15.5, y - 15.5) / 16; a = np.clip(1 - r, 0, 1) ** 1.6 * 140
        HALO = np.zeros((32, 32, 4), np.float32); HALO[..., :3] = (180, 120, 255); HALO[..., 3] = np.where(a > 9, a, 0)
    return HALO
def item(s, q, name, block=None):
    """An item as the game draws it in the air: a flat sprite (0.45 blocks), or a real 3D block (0.3 blocks) for a block item,
    turned by its yaw, pitch and roll; then its faint violet glow, facing the camera."""
    c = q['p'] * 16; M = Ry(q['yaw']) @ Rx(q['pitch']) @ Rz(q['roll'])
    if block:
        k = 0.3 * 16 / 2 * q['scale']; side, top = block
        def corner(x, y, z): return c + M @ np.array([x * k, y * k, z * k])
        F = {'up': ((-1, 1, -1), (1, 1, -1), (-1, 1, 1), top), 'down': ((-1, -1, 1), (1, -1, 1), (-1, -1, -1), top),
             'north': ((1, 1, -1), (-1, 1, -1), (1, -1, -1), side), 'south': ((-1, 1, 1), (1, 1, 1), (-1, -1, 1), side),
             'east': ((1, 1, 1), (1, 1, -1), (1, -1, 1), side), 'west': ((-1, 1, -1), (-1, 1, 1), (-1, -1, -1), side)}
        for f, (a, b, d, t) in F.items():
            n = M @ np.array({'up': (0, 1, 0), 'down': (0, -1, 0), 'north': (0, 0, -1), 'south': (0, 0, 1), 'east': (1, 0, 0), 'west': (-1, 0, 0)}[f], float)
            sh = 0.6 + 0.4 * max(0, n[1]) + 0.2 * max(0, -abs(n[1]) + 1) * 0.5     # lit from above, like the game
            s.face((corner(*a), corner(*b), corner(*d)), blk(t), (0, 0, 16, 16), 0, min(1, sh))
    else:
        k = 0.45 * 16 / 2 * q['scale']; w, u = M @ np.array([k, 0, 0.0]), M @ np.array([0, k, 0.0])
        for flip in (1, -1): s.face((c - w * flip + u, c + w * flip + u, c - w * flip - u), tex(name), (0, 0, 16, 16), 0, 1)
    if q['glow'] > 0.02:
        g = 0.42 * 16 * (0.6 + 0.4 * q['glow']) * q['scale']; R_, U_ = s.r * g, s.u * g; h = halo_tex().copy(); h[..., 3] *= q['glow']
        h[..., 3] = np.where(h[..., 3] > 9, h[..., 3], 0)
        o = c + s.d * 4                                            # just behind the item
        for f in (1, -1): s.face((o - R_ * f + U_, o + R_ * f + U_, o - R_ * f - U_), h, (0, 0, 16, 16), 0, 1)
BLK = {}
def blk(name):
    if name not in BLK: BLK[name] = np.asarray(Image.open(f'{VT}/block/{name}.png').convert('RGBA').crop((0, 0, 16, 16)), np.float32)
    return BLK[name]
def glint(s, p, size):
    k = size * 16 / 2; c = p * 16; w = np.array([k, 0, 0]); u = np.array([0, k, 0])
    for f in (1, -1): s.face((c - w * f + u, c + w * f + u, c - w * f - u), GLINT, (0, 0, 2, 2), 0, 1)

def cube(path, faces):
    """A vanilla cube block as one model file (zview stops at vanilla parents): faces = {side: texture}."""
    json.dump({"textures": {f: t for f, t in faces.items()}, "elements": [{"from": [0, 0, 0], "to": [16, 16, 16],
               "faces": {f: {"texture": "#" + f, "uv": [0, 0, 16, 16]} for f in faces}}]}, open(path, 'w'))
TMP = tempfile.mkdtemp()
side = lambda t, top, bottom, north=None: {'up': top, 'down': bottom, 'north': north or t, 'south': t, 'east': t, 'west': t}
cube(TMP + '/barrel.json', side('minecraft:block/barrel_side', 'minecraft:block/barrel_top', 'minecraft:block/barrel_bottom'))
for on in ('', '_on'): cube(TMP + f'/furnace{on}.json', side('minecraft:block/furnace_side', 'minecraft:block/furnace_top', 'minecraft:block/furnace_top', f'minecraft:block/furnace_front{on}'))

def scene(furnace_lit, extra):
    s = Scene(R, 10, (900, 600), (22, 15, 8), 26, 20)
    s.model(A + '/models/block/assembler_bottom.json', A + '/models')
    s.model(A + '/models/block/assembler_top.json', A + '/models', move=lambda p: (p[0], p[1] + 16, p[2]))
    s.model(TMP + '/barrel.json', TMP, move=lambda p: (p[0] + 32, p[1], p[2]))
    s.model(TMP + f'/furnace{"_on" if furnace_lit else ""}.json', TMP, move=lambda p: (p[0] + 48, p[1], p[2]))
    extra(s)
    return s.image().convert('RGB')

if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    barrel, furnace, dome = (2.5, 1, 0.5), (3.5, 1, 0.5), (1.5, 1.3, 0.5)       # block tops, in blocks (json x / 16)
    SMELT = 30; GAP = 12
    d1 = poses([(0,) + barrel + furnace])[0]['D']; d2 = poses([(0,) + furnace + dome])[0]['D']
    # raw iron and then an oak log go to the furnace; once both are in it smelts; the ingot and the charcoal come back
    trips = [('raw_iron', None, 0, barrel, furnace), (None, ('oak_log', 'oak_log_top'), GAP, barrel, furnace),
             ('iron_ingot', None, d1 + GAP + SMELT, furnace, dome), ('charcoal', None, d1 + 2 * GAP + SMELT, furnace, dome)]
    T = int(d1 + 2 * GAP + SMELT + d2 + 12)
    P = [poses([(t - t0,) + a + b for t in range(T)]) for _, _, t0, a, b in trips]
    frames = []
    for t in range(T):
        def extra(s, t=t):
            for (name, block, t0, a, b), Pt in zip(trips, P):
                lt = t - t0
                if lt < 0 or Pt[t]['gone']: continue
                for back in (1, 2, 3, 4, 5, 6):                            # a faint violet trail of glints while it drifts
                    if 14 + back <= lt <= Pt[t]['D'] - 13 and t - back >= 0: glint(s, Pt[t - back]['p'] + [0, 0.06 * math.sin(t + back * 2.1), 0], 0.11 * (1 - back / 7))
                item(s, Pt[t], name, block)
        frames.append(scene(d1 + GAP <= t < d1 + GAP + SMELT + 10, extra))
    frames[0].save(f'{OUT}/transit.gif', save_all=True, append_images=frames[1:], duration=50, loop=0)
    picks = [3, 10, 20, 30, 42, 52, 75, 92, 105, 118]
    sheet = Image.new('RGB', (5 * 450, 2 * 300), (139, 139, 139)); dr = ImageDraw.Draw(sheet)
    for i, t in enumerate(picks):
        sheet.paste(frames[t].resize((450, 300)), ((i % 5) * 450, (i // 5) * 300)); dr.text(((i % 5) * 450 + 6, (i // 5) * 300 + 6), f'tick {t}', fill=(255, 255, 255))
    sheet.save(f'{OUT}/transit_sheet.png'); print(T, d1, d2)
    big = frames[30].resize((1350, 900), Image.NEAREST); big.save(f'{OUT}/transit_close.png')

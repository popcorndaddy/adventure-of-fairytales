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
        v = l.split(); out.append(dict(p=np.array([float(v[0]), float(v[1]), float(v[2])]), yaw=float(v[3]), lean=float(v[4]), scale=float(v[5]),
                                      heading=float(v[6]), gone=v[7] == 'true', D=float(v[8])))
    return out

def Ry(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
def Rx(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
TEX = {}
def tex(name):
    if name not in TEX: TEX[name] = np.asarray(Image.open(f'{VT}/item/{name}.png').convert('RGBA').crop((0, 0, 16, 16)), np.float32)
    return TEX[name]
GLINT = np.zeros((2, 2, 4), np.float32); GLINT[:] = (200, 160, 255, 255)

def item(s, q, name):
    """A dropped-item style sprite (0.4 blocks), turned by its yaw, leaning along its heading; both sides."""
    k = 0.4 * 16 / 2 * q['scale']; c = q['p'] * 16
    M = Ry(q['heading']) @ Rx(-q['lean']) @ Ry(q['yaw'] - q['heading'])
    w, u = M @ np.array([k, 0, 0.0]), M @ np.array([0, k, 0.0])
    for flip in (1, -1):
        s.face((c - w * flip + u, c + w * flip + u, c - w * flip - u), tex(name), (0, 0, 16, 16), 0, 1)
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
    SMELT = 30
    d1 = poses([(0,) + barrel + furnace])[0]['D']; d2 = poses([(0,) + furnace + dome])[0]['D']
    T = int(d1 + SMELT + d2 + 12)
    rows1 = [(t,) + barrel + furnace for t in range(T)]; rows2 = [(t - d1 - SMELT,) + furnace + dome for t in range(T)]
    P1, P2 = poses(rows1), poses(rows2)
    frames = []; keys = {}
    for t in range(T):
        def extra(s, t=t):
            for P, name, t0 in ((P1, 'raw_iron', 0), (P2, 'iron_ingot', d1 + SMELT)):
                lt = t - t0
                if lt < 0 or P[t]['gone']: continue
                for back in (1, 2, 3, 4, 5, 6):                            # a faint violet trail of glints while it travels
                    if 8 + back <= lt <= P[t]['D'] - 8 and t - back >= 0: glint(s, P[t - back]['p'] + [0, 0.06 * math.sin(t + back * 2.1), 0], 0.11 * (1 - back / 7))
                item(s, P[t], name)
        im = scene(d1 <= t < d1 + SMELT, extra); frames.append(im)
    frames[0].save(f'{OUT}/transit.gif', save_all=True, append_images=frames[1:], duration=50, loop=0)
    picks = [2, 6, int(8 + (d1 - 16) / 2), int(d1 - 6), int(d1 - 2), int(d1 + SMELT / 2), int(d1 + SMELT + 4), int(d1 + SMELT + 8 + (d2 - 16) / 2),
             int(d1 + SMELT + d2 - 6), int(d1 + SMELT + d2 - 2)]
    sheet = Image.new('RGB', (5 * 450, 2 * 300), (139, 139, 139)); dr = ImageDraw.Draw(sheet)
    for i, t in enumerate(picks):
        sheet.paste(frames[t].resize((450, 300)), ((i % 5) * 450, (i // 5) * 300)); dr.text(((i % 5) * 450 + 6, (i // 5) * 300 + 6), f'tick {t}', fill=(255, 255, 255))
    sheet.save(f'{OUT}/transit_sheet.png'); print(T, d1, d2)

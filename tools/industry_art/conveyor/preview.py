"""The conveyor as the game builds it (its mesh comes from conveyor/BeltMesh.java, through ConveyorTest):
    python3 preview.py <assets/aof_industry> <out folder> [gif]"""
import os, subprocess, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview')
import numpy as np
from PIL import Image
from zview import Scene
A, OUT = sys.argv[1:3]; V = lambda *a: np.array(a, float)
UPS, DOWNS, FOOT, RISE, HEAD, DROP, FALL, LAND = 64, 68, 72, 73, 74, 75, 76, 77
def flat(i, o): return i | o << 3
TURN = {'s': lambda p: p, 'w': lambda p: p @ np.array([[0, 0, 1], [0, 1, 0], [-1, 0, 0]], float), 'n': lambda p: p * V(-1, 1, -1), 'e': lambda p: p @ np.array([[0, 0, -1], [0, 1, 0], [1, 0, 0]], float)}
FRAME = np.asarray(Image.open(A + '/textures/block/conveyor_frame.png').convert('RGBA'), np.float32); BELT = np.asarray(Image.open(A + '/textures/block/conveyor_belt.png').convert('RGBA'), np.float32)
def mesh(keys):
    """{(shape, phase): quads}"""
    out = {}; cur = None
    for l in subprocess.run(['sh', H + '/../../bench/javatest/run_conveyor.sh'] + [f'{s}:{p}' for s, p in keys], capture_output=True, text=True).stdout.splitlines():
        if l.startswith('shape '): s, p = l[6:].split(':'); cur = out.setdefault((int(s), float(p)), []); continue
        v = np.array([float(x) for x in l.split()]); cur.append((v[0] == 1, v[1:4], [v[4 + 5 * i:7 + 5 * i] for i in range(4)], [v[7 + 5 * i:9 + 5 * i] for i in range(4)]))
    return out
def draw(s, quads, at, face, tick):
    r = TURN[face]
    for belt, n, p, uv in quads:
        n = r(n); n = n / np.linalg.norm(n)
        if n @ s.d > .02: continue
        p = [r(q - 8) + 8 + V(*at) * 16 for q in p]; ax = int(np.argmax(np.abs(n))); sh = (.6, 1 if n[1] > 0 else .5, .8)[ax]      # the game shades by the nearest side
        t = BELT[tick % 8 * 16:tick % 8 * 16 + 16] if belt else FRAME
        s.face((p[0], p[3], p[1]), t, (uv[0][0], uv[0][1], uv[3][0], uv[1][1]), 0, sh)
        if np.abs(p[1] + p[3] - p[0] - p[2]).max() > .02: s.face((p[2], p[1], p[3]), t, (uv[2][0], uv[2][1], uv[1][0], uv[3][1]), 0, sh)
ICON = {}
def item(s, spot, name):
    if name not in ICON: ICON[name] = np.asarray(Image.open(f'{A}/textures/item/{name}.png').convert('RGBA').crop((0, 0, 16, 16)), np.float32)
    p, t, w, n = spot; k = 8 / 2
    for lift, dim in ((1, .6), (1.3, .75), (1.6, 1)): q = p + n * lift; s.face((q - w * k + t * k, q + w * k + t * k, q - w * k - t * k), ICON[name], (0, 0, 16, 16), 0, dim) if s.d @ n < 0 else None
if __name__ == '__main__':
    F = flat(1, 1); END = flat(1, 0); cells = [((0, 0, -1), 's', flat(0, 1)), ((0, 0, 0), 's', F), ((0, 0, 1), 's', flat(1, 6)), ((3, 0, 1), 's', flat(1, 3)), ((3, 0, 0), 's', flat(0, 1)), ((3, 0, 2), 's', flat(1, 0)), ((4, 0, 1), 'e', flat(1, 0)),
        ((-1, 0, 1), 's', flat(2, 1)), ((-1, 0, 2), 's', UPS + 1), ((-1, 1, 3), 's', UPS + 2), ((-1, 2, 4), 's', F), ((-1, 2, 5), 's', DOWNS * 0 + END),
        ((1, 0, 1), 's', flat(4, 1)), ((1, 0, 2), 's', F), ((1, 0, 3), 's', FOOT), ((1, 1, 3), 's', RISE), ((1, 2, 3), 's', HEAD), ((1, 2, 4), 's', F), ((1, 2, 5), 's', END)]
    M = mesh(sorted({(c[2], float(p)) for c in cells for p in range(8)} | {(-1, 0.0)})); n = 8 if len(sys.argv) > 3 else 1; fr = []
    for k in range(n):
        s = Scene({}, 8, (900, 720), (8, 20, 45), 52, 24)
        for at, f, sh in cells:
            draw(s, M[(sh, float(k))], at, f, k)
            if at[1] == 0 and sh < UPS: draw(s, M[(-1, 0.0)], at, f, k)            # level pieces on the ground stand on their feet
        fr.append(s.image().convert('RGB'))
    fr[0].save(OUT + '/conveyor.png')
    if n > 1: q = [f.quantize(96) for f in fr]; q[0].save(OUT + '/conveyor_mesh.gif', save_all=True, append_images=q[1:], duration=50, loop=0)

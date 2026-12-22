"""Transfer Arm preview from the shipped models, moved by the game's own ArmMotion (through PoseDump.java) with the same steps as
client/TransferArmRenderer.java: a GIF of one cycle at game speed (half-tick frames) and a sheet of key ticks.
python3 preview.py <assets/aof_industry> <vanilla textures> <out folder>     (vanilla textures: keep the output outside the repo)"""
import math, os, sys, subprocess, tempfile, glob
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview')
import numpy as np
from PIL import Image, ImageDraw
from zview import Scene
A, VAN, OUT = sys.argv[1:4]
M = A + '/models'; R = {'aof_industry': A + '/textures', 'minecraft': VAN}
SH_Y, UPPER, FORE = 8, 10, 9

def poses(ticks):
    root = H + '/../../..'; o = tempfile.mkdtemp()
    subprocess.run(['javac', '--release', '17', '-d', o] + glob.glob(root + '/industry-mod/src/com/aof/industry/anim/*.java') + [H + '/PoseDump.java'], check=True)
    r = subprocess.run(['java', '-cp', o, 'PoseDump'], input='\n'.join(map(str, ticks)), capture_output=True, text=True, check=True)
    return [dict(zip(('yaw', 'shoulder', 'elbow', 'jaws', 'sway', 'tilt'), map(float, l.split()))) for l in r.stdout.split('\n') if l.strip()]

def Rx(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def Ry(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
def Rz(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])

def frame(p, yaw0=38, size=(520, 560), scale=16, extra=None):
    s = Scene(R, scale, size, (8, 13, 8), yaw0, 22)
    def draw(name, mat, off): s.model(f'{M}/block/transfer_arm{"_" + name if name else ""}.json', M, lambda q: tuple(mat @ np.array(q, float) + off))
    if extra: extra(s)
    draw('', np.eye(3), np.zeros(3))
    Y = Ry(-p['yaw']); C = np.array([8, 0, 8.0])
    def place(name, at, mat, pre=np.eye(3), pivot=None):            # the renderer's part(): pivot (8,8,8) at `at`, then the turret's turn
        m = Y @ pre @ mat; o = C + Y @ (pre @ (np.array(at, float) - (pivot if pivot is not None else C)) + ((pivot if pivot is not None else C) - C))
        draw(name, m, o - m @ np.array([8, 8, 8.0]))
    m = Y; draw('turret', m, C - m @ C)
    sh, el = math.radians(p['shoulder']), math.radians(p['elbow'])
    S = np.array([8, SH_Y + 1, 8.0]); E = S + [0, UPPER * math.sin(sh), -UPPER * math.cos(sh)]; W = E + [0, FORE * math.sin(el), -FORE * math.cos(el)]
    for side in (-1, 1): place('gear', S + [side * 4.75, 0, 0], Rx(p['shoulder'] * 2))
    place('upper', S, Rx(p['shoulder']))
    a0 = np.array([8, 6, 11.0]); a1 = np.array([8, S[1] - 1.5 * math.cos(sh) + 5 * math.sin(sh), S[2] - 1.5 * math.sin(sh) - 5 * math.cos(sh)])
    L = np.linalg.norm(a1 - a0); pitch = math.degrees(math.atan2(a1[1] - a0[1], -(a1[2] - a0[2])))
    for name, k in (('cylinder', .55), ('rod', 1)): place(name, a0, Rx(pitch) @ np.diag([1, 1, L * k / 16]))
    place('knuckle', E, Rx(p['shoulder'])); place('fore', E, Rx(p['elbow']))
    hang = Rz(p['sway']) @ Rx(p['tilt'])                              # the wrist's follow-through, about the wrist point
    place('housing', W, np.eye(3), hang, W)
    for side in (-1, 1): place('jaw', W + [0, -3.5, side * 1.6], Rx(-side * max(-3, p['jaws'])) @ (Ry(180) if side < 0 else np.eye(3)), hang, W)
    return s.image()

if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    def floor(s):                                                      # two blocks to work between: a barrel behind, a chest in front
        pass
    ts = [i / 2 for i in range(0, 85)]
    ps = poses(ts)
    frames = [frame(p).convert('P', palette=Image.ADAPTIVE) for p in ps]
    frames[0].save(f'{OUT}/arm_cycle.gif', save_all=True, append_images=frames[1:], duration=25, loop=0)
    keys = [0, 3, 9, 14, 17, 20, 21.5, 25, 30, 35, 37, 39]
    sheet = Image.new('RGB', (4 * 520, 3 * 560), (139, 139, 139)); d = ImageDraw.Draw(sheet)
    for i, (t, p) in enumerate(zip(keys, poses(keys))):
        sheet.paste(frame(p), ((i % 4) * 520, (i // 4) * 560)); d.text(((i % 4) * 520 + 8, (i // 4) * 560 + 8), f'tick {t}', fill=(255, 255, 255))
    sheet.save(f'{OUT}/arm_sheet.png')
    big = Image.new('RGB', (1600, 900), (139, 139, 139))
    for i, yaw0 in enumerate((38, 218)): big.paste(frame(ps[0], yaw0, (800, 900), 32), (i * 800, 0))
    big.save(f'{OUT}/arm_rest.png')

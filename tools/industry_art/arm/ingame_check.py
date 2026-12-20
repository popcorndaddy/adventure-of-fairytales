"""Draws the arm from the real part models with the same steps as client/TransferArmRenderer.java, to check the game will match
the approved preview.   python3 ingame_check.py <assets/aof_industry> <vanilla textures> <out png> [ticks...]"""
import math, os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview'); sys.path.insert(0, H)
import numpy as np
from PIL import Image
from zview import Scene
import arm
A, VAN, OUT = sys.argv[1:4]; ticks = [float(t) for t in sys.argv[4:]] or [0, 19, 30, 38.5]
M = A + '/models'; R = {'aof_industry': A + '/textures', 'minecraft': VAN}
def Rx(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def Ry(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
def draw(s, name, mat, off):
    s.model(f'{M}/block/transfer_arm_{name}.json' if name else f'{M}/block/transfer_arm.json', M, lambda p: tuple(mat @ np.array(p, float) + off))
def frame(t):
    s = Scene(R, 15, (500, 520), (8, 12, 8), 38, 24); p = arm.pose(t)
    draw(s, '', np.eye(3), np.zeros(3))
    Y = Ry(-p['yaw']); C = np.array([8, 0, 8.0])
    def yawed(local_mat, at):                                    # block-space part: turn about the middle by the yaw
        return Y @ local_mat, C + Y @ (np.array(at, float) - C)
    def piv(name, at, mat):                                      # part pivot (8,8,8) placed at `at` (yawed space)
        m, o = yawed(mat, at); draw(s, name, m, o - m @ np.array([8, 8, 8.0]))
    m, o = yawed(np.eye(3), C); draw(s, 'turret', m, o - m @ C)
    sh, el = math.radians(p['shoulder']), math.radians(p['elbow'])
    S = np.array([8, arm.SH[1] + 1, 8]); E = S + np.array([0, arm.UPPER * math.sin(sh), -arm.UPPER * math.cos(sh)]); W = E + np.array([0, arm.FORE * math.sin(el), -arm.FORE * math.cos(el)])
    for side in (-1, 1): piv('gear', S + [side * 4.75, 0, 0], Rx(p['shoulder'] * 2))
    piv('upper', S, Rx(p['shoulder']))
    a0 = np.array([8, 6, 11.0]); a1 = np.array([8, S[1] - 1.5 * math.cos(sh) + 5 * math.sin(sh), S[2] - 1.5 * math.sin(sh) - 5 * math.cos(sh)])
    L = np.linalg.norm(a1 - a0); pitch = math.degrees(math.atan2(a1[1] - a0[1], -(a1[2] - a0[2])))
    for name, k in (('cylinder', .55), ('rod', 1)): piv(name, a0, Rx(pitch) @ np.diag([1, 1, L * k / 16]))
    piv('knuckle', E, Rx(p['shoulder'])); piv('fore', E, Rx(p['elbow'])); piv('housing', W, np.eye(3))
    for side in (-1, 1): piv('jaw', W + [0, -3.5, side * 1.6], Rx(-side * max(-3, p['fingers'])) @ (Ry(180) if side < 0 else np.eye(3)))
    return s.image()
o = Image.new('RGB', (500 * len(ticks), 520))
for i, t in enumerate(ticks): o.paste(frame(t), (i * 500, 0))
o.save(OUT)

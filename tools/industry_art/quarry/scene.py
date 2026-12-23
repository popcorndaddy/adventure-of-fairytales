"""The Arcane Quarry at work, rendered from the real model files with zview: the Quarry on the surface beside the square the
Surveyor's Rod marked, its lens sending light across and down the shaft, glowing picks at the bottom (one winding up, one striking,
one carrying), and what they break riding the light up to the Quarry. A strip of one pick's strike, beat by beat, follows.
    python3 scene.py <assets dir written by models.py> <out dir>"""
import math, os, sys, json, tempfile
import numpy as np
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview'); sys.path.insert(0, H)
import zview as Z
from PIL import Image, ImageDraw, ImageFont
from preview import quarry, scale, rot_x, MB, ROOTS
OUT = sys.argv[2]
CUBES = tempfile.mkdtemp()
def cube(name, tex, top=None):
    p = f'{CUBES}/{name}.json'
    if not os.path.exists(p):
        f = {k: {"texture": "#s", "uv": [0, 0, 16, 16]} for k in ('north', 'south', 'east', 'west', 'down')}
        f['up'] = {"texture": "#t", "uv": [0, 0, 16, 16]}
        json.dump({"textures": {"s": tex, "t": top or tex}, "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": f}]}, open(p, 'w'))
    return p

class Shot:
    """A zview scene with soft additive light drawn last (halos and beams), as in the Rune Core's previews."""
    def __init__(self, size, scale, centre, yaw=35, pitch=30):
        self.S = Z.Scene(ROOTS, scale=scale, size=size, centre=centre, yaw=yaw, pitch=pitch); self.late = []
    def glow(self, rgb, peak):
        n = 32; yy, xx = np.mgrid[0:n, 0:n]; d = np.hypot(xx - n / 2 + .5, yy - n / 2 + .5) / (n / 2)
        T = np.zeros((n, n, 4), np.float32); T[..., :3] = rgb; T[..., 3] = np.clip(np.clip(1 - d, 0, 1) ** 2 * peak, 0, 245); return T
    def halo(self, c, r, rgb=(200, 170, 255), peak=110): self.late.append(('h', c, r, rgb, peak))
    def beam(self, p0, p1, w, rgb=(196, 160, 255), peak=150): self.late.append(('b', p0, p1, w, rgb, peak))
    def sprite(self, c, r, tex):
        """An item as it floats: a flat sprite facing the camera."""
        im = np.asarray(Image.open(tex).convert('RGBA'), np.float32); c = np.asarray(c, float); R, U = self.S.r * r, self.S.u * r
        self.S.face((tuple(c - R + U), tuple(c + R + U), tuple(c - R - U)), im, (0, 0, 16, 16), 0, 1.0)
    def image(self):
        for it in self.late:
            if it[0] == 'h':
                _, c, r, rgb, pk = it; c = np.asarray(c, float); R, U = self.S.r * r, self.S.u * r
                self.S.face((tuple(c - R + U), tuple(c + R + U), tuple(c - R - U)), self.glow(rgb, pk), (0, 0, 16, 16), 0, 1.0)
            else:
                _, p0, p1, w, rgb, pk = it; p0, p1 = np.asarray(p0, float), np.asarray(p1, float)
                side = np.cross(p1 - p0, self.S.d); side = side / np.linalg.norm(side) * w
                n = 16; T = np.zeros((n, n, 4), np.float32); T[..., :3] = rgb
                k = np.abs(np.arange(n) - n / 2 + .5) / (n / 2); T[..., 3] = (np.clip(1 - k, 0, 1) ** 1.5 * pk)[None, :]
                T[:, k < .25, :3] = 255
                cs = (tuple(p1 - side), tuple(p1 + side), tuple(p0 - side))
                if np.cross(np.asarray(cs[1]) - cs[0], np.asarray(cs[2]) - cs[0]) @ self.S.d <= 0: cs = (tuple(p1 + side), tuple(p1 - side), tuple(p0 + side))
                self.S.face(cs, T, (0, 0, 16, 16), 0, 1.0)
        return self.S.image()

# the ground: 8 x 8 blocks, 6 deep; the marked square is x 3..6, z 1..4, dug 4 layers down; a few ores in the walls and floor
PIT = (4, 8, 0, 4); DEPTH = 4                     # at the north-east corner, so the cut shows inside
def layer_block(x, y, z):
    if y == 5: return cube('grass', 'minecraft:block/grass_block_side', 'minecraft:block/grass_top_tinted')
    if y == 4: return cube('dirt', 'minecraft:block/dirt')
    ores = {(4, 1, 1): 'iron_ore', (6, 1, 3): 'coal_ore', (5, 1, 4): 'copper_ore', (3, 2, 2): 'iron_ore', (7, 1, 2): 'diamond_ore', (5, 0, 2): 'iron_ore', (3, 3, 1): 'coal_ore'}
    if (x, y, z) in ores: return cube(ores[(x, y, z)], 'minecraft:block/' + ores[(x, y, z)])
    if y == 3 and (x + z) % 5 == 0: return cube('andesite', 'minecraft:block/andesite')
    if y == 2 and (x * 3 + z) % 7 == 0: return cube('gravel', 'minecraft:block/gravel')
    return cube('stone', 'minecraft:block/stone')
def ground(S, dug):
    for x in range(8):
        for z in range(6):
            for y in range(6):
                inside = PIT[0] <= x < PIT[1] and PIT[2] <= z < PIT[3]
                if inside and y >= 6 - dug: continue
                S.model(layer_block(x, y, z), CUBES, move=Z.shift(x * 16, y * 16, z * 16))

def pick(S, at, ang_y, tilt, k=.55):
    """A pick at a world point, turned to face along ang_y, its head tilted by `tilt` degrees (0 = up, + = swung forward)."""
    S.model(f'{MB}/quarry_pick.json', MB, move=Z.chain(Z.shift(0, 5, 0), rot_x(tilt, 8, 8), Z.shift(0, -5, 0), scale(k), Z.rot_y(ang_y), Z.shift(at[0] - 8, at[1] - 8, at[2] - 8)))

def scene(t=0.0):
    sh = Shot((1100, 900), 8.5, (72, 62, 34), yaw=30, pitch=30); S = sh.S
    ground(S, DEPTH)
    q = (1 * 16, 6 * 16, 1 * 16)                                                      # the Quarry on the grass, west of the square
    quarry(S, True, at=q, t=t, n=0)
    lens = np.array([q[0] + 8, q[1] + 17, q[2] + 8], float)
    floor_y = (6 - DEPTH) * 16
    top = np.array([(PIT[0] + PIT[1]) / 2 * 16, 6 * 16 + 14, (PIT[2] + PIT[3]) / 2 * 16])
    sh.beam(lens, top, 1.6); sh.beam(top, (top[0], floor_y + 4, top[2]), 2.6, peak=120)      # across, then down the shaft
    sh.halo(lens, 6, peak=150); sh.halo(top, 5, peak=120)
    # the marked square: a thin violet frame on the surface
    y = 6 * 16 + .3; x0, x1, z0, z1 = PIT[0] * 16, PIT[1] * 16, PIT[2] * 16, PIT[3] * 16
    for a, b in (((x0, y, z0), (x1, y, z0)), ((x1, y, z0), (x1, y, z1)), ((x1, y, z1), (x0, y, z1)), ((x0, y, z1), (x0, y, z0))): sh.beam(a, b, .45, peak=200)
    # three picks at the bottom: winding up, striking (a flash where it lands), carrying up
    pick(S, (x0 + 16, floor_y + 12, z0 + 34), -30, -40, .9)
    pick(S, (x0 + 46, floor_y + 9, z0 + 18), 150, 60, .9); sh.halo((x0 + 50, floor_y + 1, z0 + 22), 9, (255, 236, 200), 210)
    for k, h in enumerate((18, 34, 52, 70)):                                          # what they broke, riding the light up
        c = (top[0] + 2.5 * math.sin(k * 2.1), floor_y + h, top[2] + 2.5 * math.cos(k * 2.1))
        sh.sprite(c, 4.2, '/tmp/vanilla/tex/item/' + ('raw_iron', 'coal', 'raw_copper', 'diamond')[k] + '.png'); sh.halo(c, 5, peak=80)
    pick(S, (top[0] + 12, floor_y + 44, top[2] + 4), -30, 0, .9)
    return sh.image()

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    scene(.8).save(OUT + '/ch14_quarry_at_work.png')

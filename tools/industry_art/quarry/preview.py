"""Previews of the Arcane Quarry's four Corners, rendered from the real model files with zview: one Corner close up (idle with its
pickaxes circling, and at work), and the four set round a square with light running between them. The pickaxes are a real
diamond pickaxe's item texture, drawn flat with a soft glow as the renderer will draw the item.
    python3 preview.py <assets dir written by machine.py> <out dir>"""
import math, os, sys
import numpy as np
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview')
import zview as Z
from PIL import Image, ImageDraw, ImageFont
A = sys.argv[1]; MB = A + '/models/block'
ROOTS = {'aof_industry': A + '/textures', 'minecraft': '/tmp/vanilla/tex'}
PICK = '/tmp/vanilla/tex/item/diamond_pickaxe.png'
def scale(k, c=(8, 8, 8)): return lambda p: (c[0] + (p[0] - c[0]) * k, c[1] + (p[1] - c[1]) * k, c[2] + (p[2] - c[2]) * k)
def rot_x(deg, cy=8, cz=8):
    a = math.radians(deg); return lambda p: (p[0], cy + (p[1] - cy) * math.cos(a) - (p[2] - cz) * math.sin(a), cz + (p[1] - cy) * math.sin(a) + (p[2] - cz) * math.cos(a))

class Shot:
    """A zview scene with soft light drawn last (halos and beams) and flat item sprites."""
    def __init__(self, size, scale, centre, yaw=35, pitch=26):
        self.S = Z.Scene(ROOTS, scale=scale, size=size, centre=centre, yaw=yaw, pitch=pitch); self.late = []
    def model(self, name, move=None): self.S.model(f'{MB}/{name}.json', MB, move=move)
    def glow(self, rgb, peak):
        n = 32; yy, xx = np.mgrid[0:n, 0:n]; d = np.hypot(xx - n / 2 + .5, yy - n / 2 + .5) / (n / 2)
        T = np.zeros((n, n, 4), np.float32); T[..., :3] = rgb; T[..., 3] = np.clip(np.clip(1 - d, 0, 1) ** 2 * peak, 0, 245); return T
    def halo(self, c, r, rgb=(200, 170, 255), peak=110): self.late.append(('h', c, r, rgb, peak))
    def beam(self, p0, p1, w, rgb=(196, 160, 255), peak=150): self.late.append(('b', p0, p1, w, rgb, peak))
    def item(self, c, size, tex, yaw=0.0, roll=0.0):
        """An item floating in the world: its sprite on a square turned by yaw (about up) and roll (in its own plane)."""
        im = np.asarray(Image.open(tex).convert('RGBA'), np.float32); c = np.asarray(c, float); h = size / 2
        a, r = math.radians(yaw), math.radians(roll)
        right = np.array([math.cos(a), 0, -math.sin(a)]); up = np.array([0, 1, 0.])
        rr = right * math.cos(r) + up * math.sin(r); uu = -right * math.sin(r) + up * math.cos(r)
        for side in (1, -1):
            R = rr * h * side; U = uu * h
            self.S.face((tuple(c - R + U), tuple(c + R + U), tuple(c - R - U)), im if side == 1 else im[:, ::-1], (0, 0, 16, 16), 0, 1.0)
    def image(self, bg=(139, 139, 139)):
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
        return self.S.image(bg)

LENS = 24.5
def corner(sh, at=(0, 0, 0), lit=False, t=0.0, picks=0):
    """A Quarry Pillar (quarry/machine.py): the light leaves from the emitter lens on top; your pickaxe circles it while idle."""
    sh.model('quarry_pillar' + ('_lit' if lit else ''), Z.shift(*at))
    hub = np.array([at[0] + 8, at[1] + LENS, at[2] + 8], float)
    if lit: sh.halo(hub, 4, (150, 200, 255), 150)
    for k in range(picks):
        a = math.radians(k * 360 / picks + t * 20)
        c = (at[0] + 8 + 12 * math.cos(a), at[1] + 16 + math.sin(t * 2 + k * 1.7), at[2] + 8 - 12 * math.sin(a))
        sh.item(c, 9, PICK, yaw=-30 + 25 * math.sin(t + k), roll=45); sh.halo(c, 4, peak=60)
    return hub

if __name__ == "__main__":
    out = sys.argv[2]; os.makedirs(out, exist_ok=True)
    f = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 19)
    sheet = Image.new('RGB', (900, 520), (139, 139, 139)); d = ImageDraw.Draw(sheet)
    for i, (lit, picks, label) in enumerate(((False, 3, 'Pillar, idle: your pickaxe circles it'), (True, 0, 'Pillar, at work: lamps and vents lit'))):
        sh = Shot((450, 470), 12, (8, 13, 8)); corner(sh, lit=lit, t=.6, picks=picks)
        sheet.paste(sh.image(), (i * 450, 0)); d.text((i * 450 + 16, 485), label, fill=(255, 255, 255), font=f)
    sheet.save(out + '/ch14_quarry_pillar.png')
    # the Quarry Controller: idle, at work (glyph lit), and from behind
    sheet = Image.new('RGB', (900, 470), (139, 139, 139)); d = ImageDraw.Draw(sheet)
    for i, (yaw, lit, label) in enumerate(((35, False, 'Controller, idle'), (35, True, 'While the Quarry digs'), (215, True, 'From behind'))):
        sh = Shot((300, 420), 11, (8, 9, 8), yaw=yaw)
        sh.model('quarry_controller' + ('_lit' if lit else ''))
        sheet.paste(sh.image(), (i * 300, 0)); d.text((i * 300 + 16, 435), label, fill=(255, 255, 255), font=f)
    sheet.save(out + '/ch14_quarry_controller.png')

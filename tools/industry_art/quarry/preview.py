"""Previews of the Arcane Quarry rendered from the real model files with zview: close up (asleep and at work, picks docked),
the pick on its own, beside the Rune Core's pylon and a vanilla furnace for scale.
    python3 preview.py <assets dir written by models.py> <out png>"""
import math, os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview')
import zview as Z
from PIL import Image, ImageDraw, ImageFont
A = sys.argv[1]; MB = A + '/models/block'
ROOTS = {'aof_industry': A + '/textures', 'minecraft': '/tmp/vanilla/tex'}
def scale(k, c=(8, 8, 8)): return lambda p: (c[0] + (p[0] - c[0]) * k, c[1] + (p[1] - c[1]) * k, c[2] + (p[2] - c[2]) * k)
def rot_x(deg, cy=8, cz=8):
    a = math.radians(deg); return lambda p: (p[0], cy + (p[1] - cy) * math.cos(a) - (p[2] - cz) * math.sin(a), cz + (p[1] - cy) * math.sin(a) + (p[2] - cz) * math.cos(a))
def quarry(S, lit, at=(0, 0, 0), t=0, n=2):
    S.model(f'{MB}/arcane_quarry{"_lit" if lit else ""}.json', MB, move=Z.shift(*at))
    ly = 17 + (math.sin(t) * .5 if lit else -.8)
    S.model(f'{MB}/quarry_lens.json', MB, move=Z.chain(Z.rot_y(t * 40), Z.shift(at[0], at[1] + ly - 8, at[2])))
    S.model(f'{MB}/quarry_ring{"_lit" if lit else ""}.json', MB, move=Z.chain(Z.rot_y(t * 25), rot_x(10 if lit else 0), Z.shift(at[0], at[1] + 14.5 - 8, at[2])))
    for k in range(n):                                              # idle picks circle the lens outside the claws, heads up
        a = k * 360 / n + t * 12
        S.model(f'{MB}/quarry_pick.json', MB, move=Z.chain(scale(.5), Z.rot_y(a), Z.shift(11 * math.cos(math.radians(a)), at[1] + ly - 8 - 3 + math.sin(t * 2 + k) * .8, -11 * math.sin(math.radians(a))), Z.shift(at[0], 0, at[2])))
if __name__ == "__main__":
    W, Hh = 1200, 620; sheet = Image.new('RGB', (W, Hh), (139, 139, 139)); d = ImageDraw.Draw(sheet)
    f = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 20)
    for i, (lit, name) in enumerate(((False, 'Idle'), (True, 'With 4 Speed Upgrades: 5 picks'))):
        S = Z.Scene(ROOTS, scale=15, size=(400, 560), centre=(8, 12, 8), yaw=35, pitch=24); quarry(S, lit, t=.7, n=2 if not lit else 5)
        sheet.paste(S.image(), (i * 400, 0)); d.text((i * 400 + 20, 575), name, fill=(255, 255, 255), font=f)
    S = Z.Scene(ROOTS, scale=22, size=(400, 560), centre=(8, 8, 8), yaw=20, pitch=10)
    S.model(f'{MB}/quarry_pick.json', MB)
    sheet.paste(S.image(), (800, 0)); d.text((820, 575), 'Glowing pick (shown large)', fill=(255, 255, 255), font=f)
    sheet.save(sys.argv[2])

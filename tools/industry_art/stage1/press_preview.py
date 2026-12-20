"""Preview of the redesigned Mechanical Press with the Hand Crank on top, rendered depth-correct from the real model
files (tools/industry_art/zview): each tier, the platen down, and a GIF of the crank held and let go (anim/CrankMotion)
with the platen working. Study only.  python3 press_preview.py <assets/aof_industry> <vanilla assets> <out dir>"""
import math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'zview'))
from PIL import Image, ImageDraw
import zview as Z

A, VAN, OUT = sys.argv[1:4]
MODELS = os.path.join(A, 'models')
ROOTS = {'aof_industry': os.path.join(A, 'textures'), 'minecraft': os.path.join(VAN, 'textures')}
m = lambda n: os.path.join(MODELS, 'block', n + '.json')

def up_above(p):   # the crank's blockstate for facing=up (x 270), in the block above the press
    x, y, z = p
    return (x, 16 - z + 16, y)

def scene(tier='', drop=0.0, crank=None, nut=0.0, size=(560, 600)):
    sc = Z.Scene(ROOTS, scale=17, size=size, centre=(8, 12, 8))
    sc.model(m((tier + '_' if tier else '') + 'mechanical_press'), MODELS)
    sc.model(m('mechanical_press_head'), MODELS, move=Z.shift(dy=-drop))
    sc.model(m('mechanical_press_wheel'), MODELS, move=Z.rot_y(nut))
    if crank is not None:
        sc.model(m('hand_crank'), MODELS, move=up_above)
        sc.model(m('hand_crank_arm'), MODELS, move=Z.chain(Z.rot_z(-crank), up_above))
    return sc.image()

def label(im, t): ImageDraw.Draw(im).text((12, 10), t, fill=(25, 25, 25)); return im

cells = [label(scene(t, crank=40), n) for t, n in (('', 'Mechanical Press'), ('iron', 'Iron-bound'), ('emberbrass', 'Emberbrass'), ('moonsilver', 'Moonsilver'))]
cells.append(label(scene('', drop=3, crank=40), 'Platen down (pressing)'))
cells.append(label(scene(''), 'Without a crank'))
W, H = cells[0].size
sheet = Image.new('RGB', (W * 3, H * 2), (139, 139, 139))
for i, c in enumerate(cells): sheet.paste(c, ((i % 3) * W, (i // 3) * H))
sheet.save(os.path.join(OUT, 'press_redesign.png'))

def nxt(v, held):   # anim/CrankMotion.next
    if held: return min(18, v + 1.5 + v * 0.5)
    s = v * 0.72 - 0.3; return s if s > 0 else 0
frames, v, ang = [], 0.0, 0.0
for t in range(64):                        # held 44 ticks, then let go; the platen strokes once a second while turned
    v = nxt(v, t < 44); ang += v
    k = (t % 20) / 20.0
    drop = 3 * math.sin(math.pi * min(1, k / 0.6)) if t < 48 else 0
    frames.append(scene('', drop=drop, crank=ang, nut=ang * 0.5, size=(420, 460)))
frames[0].save(os.path.join(OUT, 'crank_spin.gif'), save_all=True, append_images=frames[1:], duration=50, loop=0)
print('ok')

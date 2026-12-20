"""Preview of the redesigned Mechanical Press: each tier at rest, the platen down on an iron ingot, and a GIF of the
Hand Crank turning continuously on the press's side rail (anim/CrankMotion: spin up, steady, coast down). Study only."""
import math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'v6'))
from PIL import Image, ImageDraw
import blockview as bv
from modelview import parts_of
from crank_preview import crank_parts

ROOT = sys.argv[1]; OUT = sys.argv[2]
M = lambda n: os.path.join(ROOT, 'models/block', n + '.json')
key = lambda q: (q[0][0] + q[1][0]) / 2 + (q[0][2] + q[1][2]) / 2 + (q[0][1] + q[1][1]) / 2

def press(tier='', drop=0.0):
    name = (tier + '_' if tier else '') + 'mechanical_press'
    body = parts_of(M(name), ROOT)
    head = [((lo[0], lo[1] - drop, lo[2]), (hi[0], hi[1] - drop, hi[2]), fm, r) for lo, hi, fm, r in parts_of(M('mechanical_press_head'), ROOT)]
    wheel = parts_of(M('mechanical_press_wheel'), ROOT)
    return body + head + wheel

def draw(parts, s=14, size=520):
    im = Image.new('RGBA', (size, size), (139, 139, 139, 255))
    for p in sorted(parts, key=key):
        im.alpha_composite(bv.render([p], s=s, size=size))
    return im

def label(im, t):
    ImageDraw.Draw(im).text((12, 10), t, fill=(25, 25, 25)); return im

tiers = [('', 'Mechanical Press'), ('iron', 'Iron-bound'), ('emberbrass', 'Emberbrass'), ('moonsilver', 'Moonsilver')]
sheet = Image.new('RGBA', (520 * 3, 520 * 2), (139, 139, 139, 255))
for i, (t, n) in enumerate(tiers):
    sheet.alpha_composite(label(draw(press(t)), n), ((i % 3) * 520, (i // 3) * 520))
sheet.alpha_composite(label(draw(press('', 3)), 'Platen down (pressing)'), (520, 520))
# crank on the right rail: rail centre y 8, z 8; blockview's +x side is the press's right as you face it
def crank_on(angle): return [((lo[0], lo[1], lo[2]), hi, fm, r) for lo, hi, fm, r in crank_parts(angle)]
sheet.alpha_composite(label(draw(press() + crank_on(30)), 'With a Hand Crank'), (1040, 520))
sheet.save(os.path.join(OUT, 'press_redesign.png'))

def speed_next(v, held):   # anim/CrankMotion.next
    if held: return min(18, v + 1.5 + v * 0.5)
    s = v * 0.72 - 0.3; return s if s > 0 else 0
frames, v, ang = [], 0.0, 0.0
base = press()
for t in range(70):                      # held for 50 ticks, then let go; one frame a tick
    v = speed_next(v, t < 50); ang += v
    frames.append(draw(base + crank_on(ang), s=12, size=440).convert('RGB'))
frames[0].save(os.path.join(OUT, 'crank_spin.gif'), save_all=True, append_images=frames[1:], duration=50, loop=0)
print('ok')

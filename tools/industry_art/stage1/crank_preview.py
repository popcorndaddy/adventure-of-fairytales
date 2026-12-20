"""Preview of the Hand Crank on the east side of a Mechanical Press: still frames of one quarter turn sampled every
half tick (the beat sheet in anim/CrankMotion), and a GIF of the crank held for two full turns. Study only."""
import json, math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'v6'))
from PIL import Image, ImageDraw
import blockview as bv
from modelview import parts_of

ROOT = sys.argv[1]; OUT = sys.argv[2]
TEX = Image.open(os.path.join(ROOT, 'textures/block/hand_crank.png')).convert('RGBA')

def turn(t):   # anim/CrankMotion.turn
    k = min(1, max(0, t / 4)); s = lambda x: 0.5 - 0.5 * math.cos(math.pi * min(1, max(0, x)))
    return 1.05 * s(k / 0.75) if k < 0.75 else 1.05 - 0.05 * s((k - 0.75) / 0.25)

def crank_parts(angle):
    """The crank in blockview coordinates, on the press's +x (east) side; the arm turns about the x axis at (8, 8)."""
    f = lambda uv: (TEX, uv)
    plate = ((16, 5, 5), (17, 11, 11), {'side': f((0, 0, 6, 6)), 'up': f((0, 0, 6, 1)), 'front': f((0, 0, 1, 6))}, None)
    hub = ((17, 6.5, 6.5), (19.5, 9.5, 9.5), {'side': f((8, 0, 11, 3)), 'up': f((8, 2, 11, 4)), 'front': f((8, 2, 11, 4))}, None)
    r = (angle, (8, 8))
    arm = ((19.5, 7, 7), (20.5, 15, 9), {'side': f((0, 6, 8, 8)), 'up': f((0, 6, 2, 7)), 'front': f((0, 7, 8, 8)), 'down': f((0, 6, 2, 7))}, r)
    handle = ((20.5, 13, 7), (25.5, 15, 9), {'side': f((12, 8, 14, 10)), 'up': f((0, 8, 5, 10)), 'front': f((0, 8, 5, 10)), 'down': f((0, 8, 5, 10))}, r)
    return [plate, hub, arm, handle]

def frame(angle, press, s=10, size=420):
    im = Image.new('RGBA', (size, size), (139, 139, 139, 255))
    key = lambda q: (q[0][0] + q[1][0]) / 2 + (q[0][2] + q[1][2]) / 2 + (q[0][1] + q[1][1]) / 2
    for p in sorted(press + crank_parts(angle), key=key):
        im.alpha_composite(bv.render([p], s=s, size=size))
    return im

press = parts_of(os.path.join(ROOT, 'models/block/mechanical_press.json'), ROOT,
                 texdir=None)
press = [(lo, hi, fm, r) for lo, hi, fm, r in press]
# stills: one turn every half tick
stills = [frame(90 * turn(t / 2), press) for t in range(0, 9)]
sheet = Image.new('RGBA', (420 * 3, 420 * 3), (139, 139, 139, 255))
for i, im in enumerate(stills):
    d = ImageDraw.Draw(im); d.text((10, 10), f"tick {i / 2:.1f}  angle {90 * turn(i / 2):.1f}", fill=(20, 20, 20))
    sheet.alpha_composite(im, ((i % 3) * 420, (i // 3) * 420))
sheet.save(os.path.join(OUT, 'crank_turn_sheet.png'))
# GIF: held for 8 turns, 20 frames a second (each tick sampled twice)
frames = []
for half in range(8 * 8):
    t = half / 2; n = int(t // 4)
    frames.append(frame(90 * n + 90 * turn(t - 4 * n), press).convert('RGB'))
frames[0].save(os.path.join(OUT, 'crank_held.gif'), save_all=True, append_images=frames[1:], duration=50, loop=0)
print('ok')

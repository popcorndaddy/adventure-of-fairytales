"""Preview sheet for Chapter 1: the bench (empty, each flattening step, the beat glow) and the four icons."""
import sys; sys.path.insert(0, '../v6')
from modelview import parts_of
import blockview as bv
from PIL import Image, ImageDraw
import bench

TINT = {'iron': (222, 222, 226), 'copper': (232, 132, 92)}
def metal_parts(step, metal):
    w = Image.open('/tmp/bp/textures/block/worked_metal.png').convert('RGBA'); t = TINT[metal]
    px = w.load()
    for y in range(16):
        for x in range(16):
            r, g, b, a = px[x, y]
            if a: px[x, y] = (r * t[0] // 255, g * t[1] // 255, b * t[2] // 255, a)
    sx, sz, h = bench.STEPS[step]; cx, cy, cz = bench.PLATE_CENTRE
    x0, x1 = 16 - (cx + sx / 2), 16 - (cx - sx / 2); z0, z1 = 16 - (cz + sz / 2), 16 - (cz - sz / 2)
    u, v, hh = int(round(sx)), int(round(sz)), max(1, int(round(h)))
    return [((x0, cy, z0), (x1, cy + h, z1), {'front': (w, (0, 0, u, hh)), 'side': (w, (0, 0, v, hh)), 'up': (w, (0, 0, u, v))}, None)]

def frame(step=None, metal='iron', glow=False, s=9):
    p = parts_of('/tmp/bp/models/block/artificers_workbench.json', '/tmp/bp')
    if glow:   # the beat: the coals brighten
        bright = bench.grid(["hij", "jij", "hih"])
        p = [(lo, hi, ({**fm, 'up': (bright, (0, 0, 3, 3))} if 'up' in fm and fm['up'][1] == (4, 0, 7, 3) else fm), rot) for lo, hi, fm, rot in p]
    # the preview renderer sorts faces roughly, so the small parts standing on the bench top are drawn as a second
    # layer over it (they always sit in front of the top); the game's renderer has a real depth buffer
    base = [q for q in p if q[0][1] < 13]; top = [q for q in p if q[0][1] >= 13]
    if step is not None: top += metal_parts(step, metal)
    im = bv.render(base, s=s, size=int(30 * s))
    im.alpha_composite(bv.render(top, s=s, size=int(30 * s)))
    return im

if __name__ == '__main__':
    out = sys.argv[1]
    shots = [('Empty, between beats', dict()), ('On the beat (coals glow)', dict(glow=True)),
             ('Iron ingot laid down', dict(step=0)), ('After 2 strikes', dict(step=2)),
             ('Last strike, then the plate pops up', dict(step=4)), ('Copper, halfway', dict(step=2, metal='copper'))]
    W = 270; c = Image.new('RGBA', (W * 3, W * 2 + 230), (139, 139, 139, 255)); d = ImageDraw.Draw(c)
    for i, (label, kw) in enumerate(shots):
        x, y = (i % 3) * W, (i // 3) * W
        c.alpha_composite(frame(**kw), (x, y)); d.text((x + 8, y + 6), label, fill=(20, 20, 20))
    y0 = W * 2 + 10
    for i, n in enumerate(['artificers_hammer', 'artificers_wrench', 'parts_pouch', 'artificers_journal']):
        im = Image.open(f'/tmp/ch1/{n}.png')
        c.alpha_composite(im.resize((160, 160), Image.NEAREST), (20 + i * 200, y0))
        c.alpha_composite(im.resize((32, 32), Image.NEAREST), (184 + i * 200, y0 + 128))
        c.alpha_composite(im, (184 + i * 200, y0 + 108))
        d.text((20 + i * 200, y0 + 166), n.replace('_', ' ').title(), fill=(20, 20, 20))
    c.convert('RGB').save(out)

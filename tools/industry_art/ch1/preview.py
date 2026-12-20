"""Preview sheet for Chapter 1: the bench (empty, each flattening step, the beat glow) and the four icons."""
import sys; sys.path.insert(0, '../v6')
from modelview import parts_of
import blockview as bv
from PIL import Image, ImageDraw
import bench

TINT = {'iron': (222, 222, 226), 'copper': (232, 132, 92)}
GLOWRAMP = [(0.0, (110, 22, 12)), (0.45, (214, 74, 26)), (0.75, (255, 158, 58)), (1.0, (255, 226, 150))]
def glowcol(k):
    for (k0, c0), (k1, c1) in zip(GLOWRAMP, GLOWRAMP[1:]):
        if k <= k1:
            f = (k - k0) / (k1 - k0); return tuple(int(c0[i] + (c1[i] - c0[i]) * f) for i in range(3))
    return GLOWRAMP[-1][1]
def heat(step):
    """The metal comes off the forge glowing and cools a little with each strike (game: same numbers)."""
    return 1.0 - 0.2 * step
ITEMS = {'iron': ('/tmp/ref/vanilla/assets/minecraft/textures/item/iron_ingot.png',
                 '/home/claude/adventure-of-fairytales/industry-mod/res/assets/aof_industry/textures/item/iron_plate.png'),
         'copper': ('/tmp/ref/vanilla/assets/minecraft/textures/item/copper_ingot.png',
                    '/tmp/ref/create/assets/create/textures/item/copper_sheet.png')}
def hot_icon(path, k):
    """The item's own texture, glowing: each pixel keeps its shading but takes the glow colour for its brightness."""
    im = Image.open(path).convert('RGBA').crop((0, 0, 16, 16)); px = im.load()
    for y in range(16):
        for x in range(16):
            r, g, b, a = px[x, y]
            if not a: continue
            tone = (r + g + b) / 765
            hc = glowcol(min(1, k * (0.55 + 0.45 * tone)))
            m = min(1, k * 1.25)
            px[x, y] = tuple(int((r, g, b)[i] + (hc[i] - (r, g, b)[i]) * m) for i in range(3)) + (a,)
    return im

def metal_parts(step, metal, hot=None, size=None):
    kind, sx, sz, h = bench.STEPS[step] if size is None else size
    k = heat(step) if hot is None else hot
    icon = hot_icon(ITEMS[metal][0 if kind == 'ingot' else 1], k)
    cx, cy, cz = bench.PLATE_CENTRE
    x0, x1 = 16 - (cx + sx / 2), 16 - (cx - sx / 2); z0, z1 = 16 - (cz + sz / 2), 16 - (cz - sz / 2)
    return [((x0, cy, z0), (x1, cy + h, z1), {'up': (icon, (0, 0, 16, 16))}, None)]

def frame(step=None, metal='iron', glow=False, s=9):
    p = parts_of('/tmp/bp/models/block/artificers_workbench.json', '/tmp/bp')
    if glow:   # the beat: the coals brighten
        bright = bench.grid(["hij", "jij", "hih"])
        p = [(lo, hi, ({**fm, 'up': (bright, (0, 0, 3, 3))} if 'up' in fm and fm['up'][1] == (4, 0, 7, 3) else fm), rot) for lo, hi, fm, rot in p]
    # the preview renderer sorts faces roughly, so each box is drawn on its own and the boxes are stacked back to front
    # (the game's renderer has a real depth buffer)
    if step is not None: p += metal_parts(step, metal)
    key = lambda q: (q[0][0] + q[1][0]) / 2 + (q[0][2] + q[1][2]) / 2 + (q[0][1] + q[1][1]) / 2
    im = None
    for q in sorted(p, key=key):
        layer = bv.render([q], s=s, size=int(30 * s))
        if im is None: im = layer
        else: im.alpha_composite(layer)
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

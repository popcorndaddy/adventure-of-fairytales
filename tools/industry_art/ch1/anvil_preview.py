"""Preview of the Artificer's Anvil: still frames of each flattening step, and three strikes (off the beat, on the beat,
the last one) with the real ingot shape, sparks, the flash and the lantern's beat glow (timings from strike.py)."""
import sys, random
sys.path.insert(0, '../v6')
from PIL import Image, ImageDraw
import blockview as bv
from modelview import parts_of
import anvil, ingot3d, strike
GLOWRAMP = [(0.0, (110, 22, 12)), (0.45, (214, 74, 26)), (0.75, (255, 158, 58)), (1.0, (255, 226, 150))]
def glowcol(k):
    for (k0, c0), (k1, c1) in zip(GLOWRAMP, GLOWRAMP[1:]):
        if k <= k1:
            f = (k - k0) / (k1 - k0); return tuple(int(c0[i] + (c1[i] - c0[i]) * f) for i in range(3))
    return GLOWRAMP[-1][1]
ITEMS = {'iron': ('/tmp/ref/vanilla/assets/minecraft/textures/item/iron_ingot.png',
                 '/home/claude/adventure-of-fairytales/industry-mod/res/assets/aof_industry/textures/item/iron_plate.png'),
         'copper': ('/tmp/ref/vanilla/assets/minecraft/textures/item/copper_ingot.png',
                    '/tmp/ref/create/assets/create/textures/item/copper_sheet.png')}

ROOT = '/tmp/ap'
CENTRE = (8.0, 16.0, 8.0)
LANTERN = (7.5, 4.5, 2.5)          # the glow's centre: the coals
def heat(step): return 1.0 - 0.2 * step

def boxes_layer(parts, s, size, dy=0.0):
    key = lambda q: (q[0][0] + q[1][0]) / 2 + (q[0][2] + q[1][2]) / 2 + (q[0][1] + q[1][1]) / 2
    im = Image.new('RGBA', (size, size))
    for lo, hi, fm, r in sorted(parts, key=key):
        im.alpha_composite(bv.render([((lo[0], lo[1] - dy, lo[2]), (hi[0], hi[1] - dy, hi[2]), fm, r)], s=s, size=size))
    return im

def palette(metal, kind):
    return ingot3d.metal_palette(Image.open(ITEMS[metal][0 if kind == 'ingot' else 1]).convert('RGBA').crop((0, 0, 16, 16)))

def hot(k):
    def f(c):
        lum = sum(c) / 765; hc = glowcol(min(1, k * (0.55 + 0.45 * lum))); m = min(1, k * 1.25)
        return tuple(int(c[i] + (hc[i] - c[i]) * m) for i in range(3))
    return f

def glow_sprite(r, col, a):
    im = Image.new('RGBA', (2 * r, 2 * r)); d = ImageDraw.Draw(im)
    for i in range(r, 0, -1):
        k = 1 - i / r; d.ellipse((r - i, r - i, r + i, r + i), fill=col + (int(a * 255 * k * k),))
    return im

def to_screen(p, s, size):
    x, y, z = p; px, py = bv.project((16 - x, y, 16 - z), s); return size * 0.5 + px, size * 0.62 + py

def scene(s, size, step=None, metal='iron', k=None, lantern=0.0, dy=0.0, squash=1.0, spread=1.0, shape=None):
    parts = parts_of(ROOT + '/models/block/artificers_anvil.json', ROOT)
    im = boxes_layer(parts, s, size, dy)
    if True:   # the coals always glow softly; the beat brightens them
        lx, ly = to_screen(LANTERN, s, size); spr = glow_sprite(int(4.5 * s), (255, 140, 50), 0.35 + 0.55 * lantern)
        im.alpha_composite(spr, (int(lx - spr.width / 2), int(ly - spr.height / 2)))
    if step is not None:
        kind = 'ingot' if step < 3 else 'plate'
        cx, cy, cz = CENTRE
        ingot3d.draw(im, (cx, cy - dy, cz), shape or ingot3d.STEPS[step], palette(metal, kind), s, size * 0.5, size * 0.62,
                     glow=hot(heat(step) if k is None else k), squash=squash, spread=spread)
    return im

def stills(out):
    S, SIZE = 9, 270
    shots = [('Empty, on the beat (the coals flare)', dict(lantern=1.0)), ('Iron ingot laid down', dict(step=0)),
             ('After 1 strike', dict(step=1)), ('After 2 strikes', dict(step=2)), ('After 3: a plate', dict(step=3)),
             ('Last strike, then it pops off', dict(step=4))]
    c = Image.new('RGBA', (SIZE * 3, SIZE * 2 + 30), (139, 139, 139, 255)); d = ImageDraw.Draw(c)
    for i, (label, kw) in enumerate(shots):
        x, y = (i % 3) * SIZE, (i // 3) * SIZE
        c.alpha_composite(scene(S, SIZE, **kw), (x, y)); d.text((x + 8, y + 6), label, fill=(20, 20, 20))
    c.convert('RGB').save(out)

def lerp_step(a, b, k): return tuple(a[i] + (b[i] - a[i]) * k for i in range(5))

def gif(out):
    S, SIZE = 10, 300
    rng = random.Random(7)
    strikes = [(5, False), (16, True), (32, True)]; steps = [(1, 2), (2, 3), (3, 4)]
    sparks, frames = [], []
    cx, cy, cz = CENTRE
    for half in range(0, 100):
        t = half / 2
        last = max([i for i, (ts, _) in enumerate(strikes) if ts <= t], default=None)
        if half % 2 == 0:
            for ts, beat in strikes:
                if int(t) == ts: sparks += strike.burst(rng, (cx / 16, (cy + 1.5) / 16, cz / 16), beat)
            for sp in sparks: sp.step(16.2 / 16 if abs(sp.x * 16 - 8) < 5 and abs(sp.z * 16 - 8) < 8 else 0.0)
            sparks = [sp for sp in sparks if sp.age < sp.life]
        g = strike.glow(int(t))
        if last is not None and strikes[last][1]: g = max(g, 1 - strike.ease_out(min(1, (t - strikes[last][0]) / 6)))
        if last is None: im = scene(S, SIZE, step=1, lantern=g)
        else:
            dt = t - strikes[last][0]; a, b = steps[last]
            k = strike.work(dt); shape = lerp_step(ingot3d.STEPS[a], ingot3d.STEPS[b], k)
            if last == 2 and dt >= 1:                                  # the finished plate pops off
                im = scene(S, SIZE, lantern=g)
                py = cy + dt * 1.6 - 0.2 * dt * dt
                if py > 0:
                    ingot3d.draw(im, (cx - dt * 0.4, py, cz - dt * 0.2), ingot3d.STEPS[4], palette('iron', 'plate'), S,
                                 SIZE * 0.5, SIZE * 0.62, glow=hot(0.25))
            else:
                im = scene(S, SIZE, step=b, k=heat(a + (b - a) * k), lantern=g, dy=strike.drop(dt) / 16 * 16 * 0.06,
                           squash=strike.squash(dt), spread=1 + (1 - strike.squash(dt)) * 0.15, shape=shape)
            f = strike.flash(dt, strikes[last][1])
            if f > 0:
                sx, sy = to_screen((cx, cy + 1.5, cz), S, SIZE)
                spr = glow_sprite(int((2.6 if strikes[last][1] else 1.8) * S), (255, 240, 200), f)
                im.alpha_composite(spr, (int(sx - spr.width / 2), int(sy - spr.height / 2)))
        d = ImageDraw.Draw(im)
        for sp in sparks:
            a_ = to_screen((sp.px * 16, sp.py * 16, sp.pz * 16), S, SIZE); b_ = to_screen((sp.x * 16, sp.y * 16, sp.z * 16), S, SIZE)
            c = sp.colour()
            if (a_[0] - b_[0]) ** 2 + (a_[1] - b_[1]) ** 2 > 4: d.line([a_, b_], fill=c + (150,), width=2)
            r = S * 0.22; d.rectangle([b_[0] - r, b_[1] - r, b_[0] + r, b_[1] + r], fill=c + (255,))
        for i, (ts, beat) in enumerate(strikes):
            if ts <= t < ts + 8: d.text((8, 8), ['Strike off the beat', 'Strike on the beat (counts double)', 'Last strike: the plate pops off'][i], fill=(20, 20, 20, 255))
        fr = Image.new('RGBA', im.size, (139, 139, 139, 255)); fr.alpha_composite(im); frames.append(fr.convert('RGB'))
    frames[0].save(out, save_all=True, append_images=frames[1:], duration=25, loop=0)

if __name__ == '__main__':
    stills(sys.argv[1]); gif(sys.argv[2])

"""Animated preview of three strikes on the bench (off the beat, on the beat, and the last one), from strike.py."""
import sys, random, math
sys.path.insert(0, '../v6')
from PIL import Image, ImageDraw
import blockview as bv
from modelview import parts_of
import bench, strike
from preview import metal_parts

S = 10; SIZE = 30 * S
ANVIL_LO_Y = 12
def turned(x, y, z): return (16 - x, y, 16 - z)
def to_screen(x, y, z):
    px, py = bv.project(turned(x, y, z), S)
    return SIZE * 0.5 + px, SIZE * 0.62 + py

def layer(parts):
    key = lambda q: (q[0][0] + q[1][0]) / 2 + (q[0][2] + q[1][2]) / 2 + (q[0][1] + q[1][1]) / 2
    im = Image.new('RGBA', (SIZE, SIZE))
    for q in sorted(parts, key=key): im.alpha_composite(bv.render([q], s=S, size=SIZE))
    return im

def shift(parts, dy):
    return [((lo[0], lo[1] - dy, lo[2]), (hi[0], hi[1] - dy, hi[2]), fm, r) for lo, hi, fm, r in parts]

def metal(step_a, step_b, k, sq, dy):
    """Between two steps: each box eases from its old size to the new one (a box that goes away shrinks into the
    one below), squashed by the strike."""
    a, b = bench.STEPS[step_a], bench.STEPS[step_b]
    n = max(len(a), len(b)); boxes = []
    for i in range(n):
        ba = a[i] if i < len(a) else (a[-1][0], a[-1][1], 0.0)
        bb = b[i] if i < len(b) else (b[-1][0] * 0.9, b[-1][1] * 0.9, 0.0)
        sx, sz, h = (ba[j] + (bb[j] - ba[j]) * k for j in range(3))
        sx *= 1 + (1 - sq) * 0.15; sz *= 1 + (1 - sq) * 0.15; h *= sq
        if h > 0.05: boxes.append((sx, sz, h))
    from preview import heat
    return shift(metal_parts(step_b, 'iron', hot=heat(step_a + (step_b - step_a) * k), boxes=boxes), dy)

def glow_sprite(r, col, a):
    im = Image.new('RGBA', (2 * r, 2 * r)); d = ImageDraw.Draw(im)
    for i in range(r, 0, -1):
        k = 1 - i / r
        d.ellipse((r - i, r - i, r + i, r + i), fill=col + (int(a * 255 * k * k),))
    return im

def main(out):
    allp = parts_of('/tmp/bp/models/block/artificers_workbench.json', '/tmp/bp')
    anvil = [q for q in allp if q[0][1] >= 12 and (q[2].get('up') or q[2].get('front'))[0].size == (16, 16) and 4 <= q[0][2] <= 12 and q[0][0] >= 3.5]
    anvil = [q for q in allp if q[0][1] >= 12 and 4.9 <= q[0][2] and q[1][2] <= 11.1 and q[1][0] >= 3]
    static = [q for q in allp if q not in anvil]
    bg = layer(static)
    rng = random.Random(7)
    strikes = [(5, False), (16, True), (32, True)]          # (tick, on the beat)
    steps = [(2, 3), (3, 4), (4, 4)]
    sparks, embers, frames = [], [], []
    cx, cy, cz = bench.PLATE_CENTRE
    for half in range(0, 2 * 50):
        t = half / 2
        last = max([i for i, (ts, _) in enumerate(strikes) if ts <= t], default=None)
        if half % 2 == 0:                                   # spawn and step particles once per tick
            for i, (ts, beat) in enumerate(strikes):
                if int(t) == ts:
                    sparks += strike.burst(rng, ((cx) / 16, (cy + 1.2) / 16, cz / 16), beat)
                    if beat: embers += [strike.Spark(3 / 16, 18 / 16, 14 / 16, rng, False) for _ in range(5)]
            for sp in sparks: sp.step(17 / 16 if abs(sp.x * 16 - 8) < 5 and abs(sp.z * 16 - 8) < 3 else 12 / 16)
            for sp in embers: sp.step(17 / 16)
            sparks = [s for s in sparks if s.age < s.life]; embers = [s for s in embers if s.age < s.life]
        im = bg.copy()
        # forge glow: the beat cue, brighter when a strike lands on it
        g = strike.glow(int(t))
        if last is not None and strikes[last][1]: g = max(g, 1 - strike.ease_out(min(1, (t - strikes[last][0]) / 6)))
        if g > 0:
            fx, fy = to_screen(3, 13.5, 11)
            spr = glow_sprite(int(3.2 * S), (255, 150, 60), 0.9 * g)
            im.alpha_composite(spr, (int(fx - spr.width / 2), int(fy - spr.height / 2)))
        # the anvil and the metal
        if last is None: sa, sb, k, sq, dy = 2, 2, 0, 1, 0
        else:
            ts = strikes[last][0]; dt = t - ts; sa, sb = steps[last]
            k, sq, dy = strike.work(dt), strike.squash(dt), strike.drop(dt)
        top = shift(anvil, dy)
        plate_flying = last == 2
        if not plate_flying: top += metal(sa, sb, k, sq, dy)
        im.alpha_composite(layer(top))
        if plate_flying:                                    # the finished plate pops up and away
            dt = t - strikes[2][0]
            px, py, pz = cx - dt * 0.35, cy + 1 + dt * 1.6 - 0.12 * dt * dt * 1.6, cz - dt * 0.25
            if py > 10:
                plate = metal_parts(4, 'iron', hot=0.3)
                lo, hi, fm, r = plate[0]
                ox, oz = (16 - px) - (lo[0] + hi[0]) / 2, (16 - pz) - (lo[2] + hi[2]) / 2
                plate = [((lo[0] + ox, py, lo[2] + oz), (hi[0] + ox, py + hi[1] - lo[1], hi[2] + oz), fm, None)]
                im.alpha_composite(layer(plate))
        # the flash
        if last is not None:
            dt = t - strikes[last][0]; f = strike.flash(dt, strikes[last][1])
            if f > 0:
                sx_, sy_ = to_screen(cx, cy + 1.5, cz)
                spr = glow_sprite(int((2.6 if strikes[last][1] else 1.8) * S), (255, 240, 200), f)
                im.alpha_composite(spr, (int(sx_ - spr.width / 2), int(sy_ - spr.height / 2)))
        d = ImageDraw.Draw(im)
        for sp in sparks + embers:
            a = to_screen(sp.px * 16, sp.py * 16, sp.pz * 16); b = to_screen(sp.x * 16, sp.y * 16, sp.z * 16)
            c = sp.colour()
            if (a[0] - b[0]) ** 2 + (a[1] - b[1]) ** 2 > 4: d.line([a, b], fill=c + (150,), width=max(1, S // 5))
            r = S * 0.22
            d.rectangle([b[0] - r, b[1] - r, b[0] + r, b[1] + r], fill=c + (255,))
        lab = ImageDraw.Draw(im)
        for i, (ts, beat) in enumerate(strikes):
            if ts <= t < ts + 8:
                lab.text((8, 8), ['Strike off the beat', 'Strike on the beat (counts double)', 'Last strike: the plate pops off'][i], fill=(20, 20, 20, 255))
        if strike.glow(int(t)) > 0.5 and not any(ts <= t < ts + 8 for ts, _ in strikes): lab.text((8, 8), 'The beat: the forge glows', fill=(20, 20, 20, 255))
        f = Image.new('RGBA', im.size, (139, 139, 139, 255)); f.alpha_composite(im)
        frames.append(f.convert('RGB'))
    frames[0].save(out, save_all=True, append_images=frames[1:], duration=25, loop=0)
    # a contact sheet of the on-beat strike, every half tick
    sheet = Image.new('RGB', (SIZE * 4, SIZE * 2), (139, 139, 139))
    for i, h in enumerate(range(32, 40)):
        sheet.paste(frames[h].resize((SIZE, SIZE)), ((i % 4) * SIZE, (i // 4) * SIZE))
    sheet.save(out.replace('.gif', '_sheet.png'))

if __name__ == '__main__': main(sys.argv[1])

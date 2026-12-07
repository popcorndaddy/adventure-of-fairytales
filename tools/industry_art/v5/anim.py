"""Animated textures (frame strips + .mcmeta) that give our materials a signature no other metal in the pack has."""
import json
from PIL import Image
from pal import RAMPS, C

def tone_of(c, ramp):
    for i, r in enumerate(RAMPS[ramp]):
        if tuple(c[:3]) == r: return i + 1
    return None

def sheen(base, ramp, frames=8, rest=70):
    """A diagonal glint sweeps across the item once, then it rests. Outline pixels are left alone."""
    out = [base.copy()]
    for k in range(frames):
        im = base.copy(); px = im.load()
        band = -6 + k * 3.2
        for y in range(16):
            for x in range(16):
                c = px[x, y]
                if not c[3]: continue
                t = tone_of(c, ramp)
                if t is None or t <= 2: continue
                d = abs((x - y) - band)
                if d < 1.0: px[x, y] = C(ramp, min(8, t + 2))
                elif d < 2.0: px[x, y] = C(ramp, min(8, t + 1))
        out.append(im)
    meta = {"animation": {"frames": [{"index": 0, "time": rest}] + [{"index": i + 1, "time": 1} for i in range(frames)]}}
    return out, meta

def pulse(base, ramp, steps=(0, 1, 2, 1, 0, -1), time=3):
    """Glowing pixels of `ramp` brighten and dim together, like embers breathing."""
    out = []
    for s in steps:
        im = base.copy(); px = im.load()
        for y in range(16):
            for x in range(16):
                c = px[x, y]
                if c[3] < 255: continue
                t = tone_of(c, ramp)
                if t and t >= 3: px[x, y] = C(ramp, max(3, min(8, t + s)))
        out.append(im)
    return out, {"animation": {"frametime": time, "interpolate": True}}

def twinkle(base, points, ramp, cycle=40):
    """A tiny four-point star flares on a few cores in turn."""
    out = [base.copy()]
    for (x, y) in points:
        for size in (1, 2, 1):
            im = base.copy(); px = im.load()
            px[x, y] = C(ramp, 8)
            if size >= 1:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    if 0 <= x + dx < 16 and 0 <= y + dy < 16 and (px[x + dx, y + dy][3] or True): px[x + dx, y + dy] = C(ramp, 7 if size == 2 else 6)
            if size == 2:
                for dx, dy in ((2, 0), (-2, 0), (0, 2), (0, -2)):
                    if 0 <= x + dx < 16 and 0 <= y + dy < 16: px[x + dx, y + dy] = C(ramp, 6)
            out.append(im)
    frames = [{"index": 0, "time": cycle}]
    for i in range(1, len(out)): frames.append({"index": i, "time": 2})
    return out, {"animation": {"frames": frames}}

def strip(frames):
    im = Image.new("RGBA", (16, 16 * len(frames)))
    for i, f in enumerate(frames): im.alpha_composite(f, (0, 16 * i))
    return im

def save(frames, meta, path):
    strip(frames).save(path)
    if len(frames) > 1: open(path + ".mcmeta", "w").write(json.dumps(meta, indent=2) + "\n")

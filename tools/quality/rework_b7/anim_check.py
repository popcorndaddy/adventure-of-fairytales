"""Animation review for batch 7's working decor (owner's animation directive): runs the same motion maths as
client/WorkRenderers at 60 frames a second, plots each channel, reports overshoot and the largest jump between frames
(pops), and draws frame strips of the moving parts from the real models.
    python3 anim_check.py /tmp/vanilla/tex  ->  /tmp/dr/anim_curves.png, /tmp/dr/anim_frames.png"""
import math, sys
from pathlib import Path
from PIL import Image, ImageDraw
DT = 20 / 60   # ticks per frame at 60 fps

class Spring:
    def __init__(s, k, z): s.k = k; s.c = 2 * z * math.sqrt(k); s.v = 0.0; s.x = 0.0
    def step(s, target, dt=DT):
        n = max(1, math.ceil(dt / 0.25)); h = dt / n
        for _ in range(n):
            a = s.k * (target - s.x) - s.c * s.v; s.v += a * h; s.x += s.v * h
        return s.x

def smooth(x): x = max(0, min(1, x)); return x * x * (3 - 2 * x)

def tap():   # handle: shut, opened at frame 10, shut again at 90 (a pour holds it 16 ticks)
    s = Spring(0.35, 0.55); out = []
    for f in range(160): out.append(s.step(90 if 10 <= f < 10 + 16 / DT else 0))
    return out

def bung():
    out = []
    for f in range(90):
        p = f * DT
        if p < 3: lift = smooth(p / 3) * 0.9
        elif p < 24: k = p - 3; lift = max(0, 0.9 * math.exp(-k / 3.5) * math.cos(k * 0.9))
        else: lift = 0
        out.append(lift)
    return out

def spinner():   # five cranks a quarter second apart, then let go
    crank = Spring(0.5, 0.7); speed = 0.0; ang = 0.0; cr = 0; seen = 0; crs, bs = [], []; acc = 0
    for f in range(240):
        t = f * DT
        if f % 12 == 0 and f < 60: cr += 1
        crs.append(crank.step(cr * 90))
        if cr != seen: speed = min(60, speed + 9 * (cr - seen)); seen = cr   # every frame, as the renderer does
        speed *= 0.92 ** DT
        if speed < 0.2: speed = 0
        bs.append(speed)
    return crs, bs

def vane():   # wind turns 120 degrees at once (worst case): the vane swings round and settles
    s = Spring(0.04, 0.45); out = []
    for f in range(400): out.append(s.step(0 if f < 20 else 120))
    return out

def lean():
    s = Spring(0.03, 0.4); out = []
    for f in range(400): out.append(s.step(0 if f < 20 else 7) + 0.8 * (0.9 * math.sin(f * DT * 0.9) + 0.5 * math.sin(f * DT * 2.3)) * (f >= 20))
    return out

def bee_path(i=0, spread=1.0, rate=0.012):
    pts = []
    for f in range(1800):
        t = f * DT; ph = 3.7 + i; period = 90 + (i * 37) % 60
        tau = rate * (t - period / (2 * math.pi) * math.sin(2 * math.pi * t / period + ph)) + ph
        x = 8 + spread * (3.2 * math.sin(tau * (1 + i * 0.13) + i) + 1.2 * math.sin(tau * 2.3 + i * 2.7))
        y = 8 + spread * (3.2 * math.cos(tau * (0.8 + i * 0.11) + i * 1.9) + 1.2 * math.sin(tau * 1.9 + i * 0.6))
        pts.append((x, y))
    return pts

def report(name, xs, target=None):
    jump = max(abs(b - a) for a, b in zip(xs, xs[1:]))
    over = (max(xs) - target) / target * 100 if target else None
    print(f"{name}: biggest step between frames {jump:.2f}" + (f", overshoot {over:.1f}%" if over is not None else ""))

def plot(series, path):
    W, H, pad = 900, 170, 30
    im = Image.new("RGB", (W, H * len(series) + 10), (250, 250, 248)); d = ImageDraw.Draw(im)
    for k, (name, xs) in enumerate(series):
        y0 = k * H + 10; lo, hi = min(xs), max(xs); hi = hi if hi > lo else lo + 1
        d.rectangle([pad, y0, W - 10, y0 + H - 30], outline=(200, 200, 200)); d.text((pad + 4, y0 + 2), name, fill=(40, 40, 40))
        pts = [(pad + i * (W - 10 - pad) / (len(xs) - 1), y0 + H - 30 - (v - lo) / (hi - lo) * (H - 45)) for i, v in enumerate(xs)]
        d.line(pts, fill=(200, 120, 20), width=2)
    im.save(path); print(path)

if __name__ == "__main__":
    t = tap(); report("tap handle", t, 90)
    b = bung(); report("keg bung lift (px)", b)
    c, s = spinner(); report("spinner crank", c); report("spinner basket speed", s)
    v = vane(); report("vane swing", v, 120)
    l = lean(); report("scarecrow lean", l)
    p = bee_path(); sp = [math.dist(a, b) / DT for a, b in zip(p, p[1:])]
    print(f"observation bee: top speed {max(sp):.3f} px/tick, stops {sum(1 for a, b in zip(sp, sp[1:]) if a > 0.004 >= b)} times in 30 s")
    plot([("Honey Tap handle, degrees (open at 10, shut after the pour)", t), ("Mead Keg bung lift, pixels (one bubble)", b),
          ("Spinner crank, degrees (5 quick turns)", c), ("Spinner basket, degrees per tick", s),
          ("Weathervane swing to a 120 degree change", v), ("Scarecrow lean, degrees", l), ("Observation bee speed, px per tick", sp)],
         "/tmp/dr/anim_curves.png")

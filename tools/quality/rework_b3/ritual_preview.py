"""Previews of the five shrine rituals (rework batch 3), for the owner's approval under docs/animation-directive.md.

Mirrors the game's timing (shrine/ShrineRules.java) and particles (client/ShrineFx.java) one for one: the same eased
curves, the same beats, the same spawn places, counts and speeds. The shrine is drawn from its real block models
(shrine2.py, zview) at night; particles are drawn as coloured sprites with each kind's own life, fall and drift, as
vanilla's are, so the picture is close to the game's but not exact. Writes, for each ritual, a GIF (every second tick,
played at game speed), a contact sheet every 10 ticks, and one chart of the shared curves sampled every half tick.

    python3 tools/quality/rework_b3/ritual_preview.py VANILLA_TEXTURES OUT_DIR
"""
import math, os, random, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont

V, OUT = sys.argv[1], sys.argv[2]
HERE = os.path.dirname(os.path.abspath(__file__))
sys.argv = [sys.argv[0], V, os.path.join(OUT, "shrine")]
sys.path.insert(0, HERE)
import shrine2 as S2   # noqa: E402  (writes its textures and models into OUT/shrine)
Z = S2.Z

# ---------------------------------------------------------------- ShrineRules, line for line
LENGTH, ANT, BUILD, STREAM, PEAK, CHANGE = 100, 20, 60, 75, 80, 76
def ease(t, a, b):
    if t <= a: return 0.0
    if t >= b: return 1.0
    u = (t - a) / (b - a); return u * u * (3 - 2 * u)
def lift(t):
    if t <= 0 or t >= LENGTH: return 0.0
    dip = -0.06 * math.sin(math.pi * ease(t, 0, ANT)); rise = 0.5 * ease(t, ANT - 4, BUILD)
    peak = 0.25 * ease(t, STREAM, PEAK) * (1 - ease(t, PEAK, PEAK + 6)); settle = 1 - ease(t, PEAK, LENGTH)
    over = -0.05 * math.sin(math.pi * ease(t, PEAK + 6, LENGTH)) if t > PEAK else 0
    return (dip + rise) * settle + peak + over
def glow(t):
    if t <= 0 or t >= LENGTH: return 0.0
    return max(0.35 * ease(t, 0, ANT) + 0.45 * ease(t, ANT, BUILD) + 0.2 * ease(t, STREAM, PEAK), 0) * (1 - ease(t, PEAK, LENGTH))
def tint(t):
    if t <= 0 or t >= LENGTH: return 0.0
    return ease(t, 0, 10) * (1 - ease(t, LENGTH - 10, LENGTH))
def drift(t):
    if t <= ANT: return 0.0
    return 0.12 * ease(t, ANT, BUILD) + 0.88 * ease(t, BUILD, STREAM)
def drift_h(t): return 0.35 * ease(t, ANT, BUILD) + 1.6 * math.sin(math.pi * min(1, drift(t)))

CORNERS = [(-3, -3), (3, -3), (-3, 3), (3, 3)]
SIDES = [(0, -3), (0, 3), (-3, 0), (3, 0)]
CORE = np.array([3, 1, 3], float)
COLOURS = {"thunder": (154, 210, 255), "ember": (255, 122, 30), "frost": (143, 228, 255), "grove": (143, 207, 85), "wraith": (167, 123, 255)}

# ---------------------------------------------------------------- particles, roughly as vanilla's behave
KINDS = {  # life (ticks), colour, size (px at scale 1), gravity per tick, drag, rise per tick
    "cloud": (16, (235, 238, 245), 5, 0, .96, .004), "large_smoke": (22, (70, 70, 78), 6, 0, .96, .01),
    "smoke": (16, (120, 120, 126), 3, 0, .96, .012), "spark": (6, (210, 236, 255), 2, 0, .9, 0),
    "flash": (3, (255, 255, 255), 26, 0, 1, 0), "small_flame": (10, (255, 196, 80), 2, 0, .96, .004),
    "flame": (14, (255, 140, 40), 3, 0, .96, .004), "lava": (18, (255, 110, 20), 3, .04, .98, 0),
    "snow": (22, (250, 252, 255), 2, .002, .97, 0), "ice": (18, (170, 210, 245), 2, .04, .98, 0),
    "dirt": (18, (110, 78, 50), 2, .04, .98, 0), "moss": (18, (88, 120, 40), 2, .04, .98, 0),
    "soil": (18, (80, 58, 38), 2, .04, .98, 0), "leaves": (20, (60, 110, 40), 2, .03, .98, 0),
    "soul": (24, (120, 230, 255), 3, 0, .96, .002), "soul_flame": (10, (100, 220, 255), 2, 0, .96, .004),
    "soul_mist": (10, (166, 122, 255), 2, 0, .96, 0), "earth_mote": (10, (132, 158, 69), 2, 0, .96, 0),
    "explosion": (8, (180, 172, 160), 22, 0, 1, 0), "shriek": (14, (70, 210, 220), 0, 0, 1, 0),
}

class Sim:
    def __init__(self, key, seed=7):
        self.key, self.p, self.rng = key, [], random.Random(seed)
    def r(self): return self.rng.random()
    def add(self, kind, at, v=(0, 0, 0)): self.p.append([kind, np.array(at, float), np.array(v, float), 0])
    def count(self, n): w = int(n); return w + (1 if self.r() < n - w else 0)
    def jit(self, v, s): return np.array(v, float) + np.array([(self.r() - .5) * s for _ in range(3)])
    def step(self):
        alive = []
        for q in self.p:
            kind, pos, vel, age = q; life, _, _, g, drag, rise = KINDS[kind]
            pos += vel; vel *= drag; vel[1] += rise - g; q[3] += 1
            if q[3] < life: alive.append(q)
        self.p = alive

def jar(): return CORE + (0.5, 1.35, 0.5)
def crystal(i, t): k = CORNERS[i]; return CORE + (k[0] + .5, 3.55 + lift(t), k[1] + .5)
def foot(i): k = CORNERS[i]; return np.array([CORE[0] + k[0] + .5, CORE[1] + .05, CORE[2] + k[1] + .5])
def centre(): return CORE + (.5, 0, .5)
def lerp(a, b, f): return np.asarray(a) + (np.asarray(b) - np.asarray(a)) * f

def along_beams(s, t, kind, n):
    for i in range(4):
        for _ in range(s.count(n)): s.add(kind, s.jit(lerp(crystal(i, t), jar(), s.r()), .15))

def thunder(s, t):
    e = lambda a, b: ease(t, a, b); cloud = CORE + (.5, 4.2, .5)
    if t < 20:
        for i in range(4):
            if s.count(.25 + .35 * e(0, 20)) > 0: s.add("cloud", s.jit(crystal(i, t) + (0, -.9, 0), .5), (0, .02, 0))
    if 14 <= t < 82:
        size, dense = 1.6 - .7 * e(20, 60), 1.5 + 4 * e(14, 60) - 5 * e(78, 82)
        for _ in range(s.count(dense)):
            a, r = s.r() * math.tau, size * math.sqrt(s.r())
            s.add("large_smoke" if t % 3 == 0 else "cloud", cloud + (math.cos(a) * r, (s.r() - .5) * .4, math.sin(a) * r))
    if 20 <= t < 76:
        rate = .15 + .85 * e(20, 70)
        for i in range(4):
            if s.r() < rate:
                for k in range(6):
                    f = k / 5; s.add("spark", s.jit(lerp(crystal(i, t), cloud, f) + (0, math.sin(math.pi * f) * .6, 0), .25))
    if 60 <= t < 76: along_beams(s, t, "spark", .8)
    if t == CHANGE:
        s.add("flash", jar())
        for _ in range(40): s.add("spark", jar(), ((s.r() - .5) * .9, s.r() * .5, (s.r() - .5) * .9))
    if t > 80:
        for _ in range(s.count(1.2 * (1 - e(80, 100)))): s.add("cloud", s.jit(cloud, 1.6), (0, .03, 0))

def ember(s, t):
    e = lambda a, b: ease(t, a, b); c = centre()
    if t < 20:
        for i in range(4):
            if s.count(.2 + .4 * e(0, 20)) > 0: s.add("small_flame", s.jit(crystal(i, t), .3), (0, .01, 0))
    if 20 <= t < 76:
        turn, radius, up = t * .12 + .35 * t * e(20, 76), 4.2 - 3.0 * e(20, 72), 1.2 + 1.4 * e(20, 60)
        n = s.count(6 + 8 * e(20, 70))
        for k in range(n):
            a = turn + k * (math.tau / max(1, n)) + s.r() * .3
            s.add("small_flame" if k % 3 == 0 else "flame", c + (math.cos(a) * radius, up + (s.r() - .5) * .3, math.sin(a) * radius), (0, .005, 0))
        if s.count(.3 * e(30, 70)) > 0: s.add("smoke", s.jit(jar() + (0, .6, 0), .6), (0, .03, 0))
    if 60 <= t < 76: along_beams(s, t, "flame", .6)
    if CHANGE <= t < 84:
        for _ in range(14): s.add("flame", s.jit(jar(), .4), (0, .25 + s.r() * .25, 0))
        if t == CHANGE:
            for _ in range(6): s.add("lava", jar(), ((s.r() - .5) * .2, .2 + s.r() * .2, (s.r() - .5) * .2))
    if t > 84:
        for _ in range(s.count(2 * (1 - e(84, 100)))): s.add("small_flame" if s.r() < .5 else "smoke", s.jit(c + (0, 3, 0), 3), (0, -.03, 0))

def frost(s, t):
    e = lambda a, b: ease(t, a, b); c = centre()
    if t < 60:
        for i in range(4):
            reach, to = e(4, 56), np.array([c[0], CORE[1] + .05, c[2]])
            for _ in range(s.count(1.5 + 1.5 * e(4, 40))): s.add("snow", s.jit(lerp(foot(i), to, reach * s.r()), .35) + (0, .05, 0), (0, .002, 0))
            if s.count(.25 * e(10, 50)) > 0: s.add("ice", s.jit(crystal(i, t) + (0, -1.6, 0), .6))
    if 24 <= t < 76:
        radius, spin, height = 1.9 - .9 * e(40, 74), t * (.2 + .5 * e(24, 70)), .4 + 2.2 * e(24, 60)
        for k in range(s.count(3 + 6 * e(24, 70))):
            a = spin + k * 2.4; y = s.r() * height
            s.add("snow", c + (math.cos(a) * radius, y + .2, math.sin(a) * radius), (-math.sin(a) * .08, .01, math.cos(a) * .08))
    if 60 <= t < 76: along_beams(s, t, "snow", .6)
    if t == CHANGE:
        for _ in range(70):
            a, sp = s.r() * math.tau, .25 + s.r() * .35
            s.add("snow", jar(), (math.cos(a) * sp, (s.r() - .3) * .2, math.sin(a) * sp))
    if t > 80:
        for _ in range(s.count(3 * (1 - e(80, 100)))): s.add("snow", s.jit(c + (0, 4.5, 0), 6), (0, -.04, 0))

def grove(s, t):
    e = lambda a, b: ease(t, a, b); c = centre()
    if t < 30:
        for i in range(4):
            for _ in range(s.count(1 + 2 * e(0, 20) - 1.5 * e(20, 30))): s.add("dirt", s.jit(foot(i), 1) + (0, .1, 0), (0, .06, 0))
    if 16 <= t < 64:
        for i in range(4):
            tip = lerp(foot(i), [c[0], CORE[1] + .05, c[2]], e(16, 60))
            for _ in range(s.count(2.5)): s.add("dirt", s.jit(tip, .3) + (0, .05, 0), (0, .04, 0))
            for _ in range(s.count(1.5)): s.add("moss", s.jit(lerp(foot(i), tip, s.r()), .15) + (0, .05, 0))
    if 40 <= t < 76:
        for _ in range(s.count(1 + 2 * e(40, 70))):
            a, r = s.r() * math.tau, .5 + .5 * s.r()
            s.add("moss" if s.r() < .5 else "soil", c + (math.cos(a) * r, .3, math.sin(a) * r), (0, .01, 0))
    if 60 <= t < 76: along_beams(s, t, "earth_mote", .6)
    if t == CHANGE:
        for k in range(60):
            a, sp = s.r() * math.tau, .1 + s.r() * .25
            s.add("leaves" if k % 4 == 0 else "soil" if k % 2 == 0 else "dirt", c + (0, .6, 0), (math.cos(a) * sp, .35 + s.r() * .3, math.sin(a) * sp))
        s.add("explosion", c + (0, .3, 0))
        for k in range(48):
            a = k * math.tau / 48
            s.add("moss" if k % 3 == 0 else "dirt", c + (math.cos(a) * .8, .1, math.sin(a) * .8), (math.cos(a) * .32, .12, math.sin(a) * .32))

def wraith(s, t):
    e = lambda a, b: ease(t, a, b); c = centre()
    if t < 70:
        for i in range(4):
            if s.r() < .15 + .35 * e(0, 30):
                k = CORNERS[i]; lamp = CORE + (k[0] + .5, 1.45, k[1] + .5)
                s.add("soul_flame", s.jit(lamp, .35), (0, .01, 0)); s.add("smoke", s.jit(lamp, .3), (0, .02, 0))
    if 10 <= t < 76:
        for i in range(4):
            spin = t * (.05 + .18 * e(20, 72)) + i * math.pi / 2
            r, y = 4.2 - 2.8 * e(20, 72), 3.4 - 1.8 * e(30, 72)
            at = c + (math.cos(spin) * r, y, math.sin(spin) * r)
            if t < 24: at = lerp(crystal(i, t), at, e(10, 24))
            s.add("soul", at, (0, .005, 0))
            if s.count(.5) > 0: s.add("soul_mist", s.jit(at, .3))
    if 60 <= t < 76: along_beams(s, t, "soul_mist", .6)
    if t == CHANGE:
        s.add("shriek", jar() + (0, .3, 0))
        for _ in range(24):
            a = s.r() * math.tau; fr = c + (math.cos(a) * 1.6, 1.8, math.sin(a) * 1.6)
            s.add("soul", fr, (jar() - fr) * .25)
    if t > 82:
        for _ in range(s.count(.5 * (1 - e(82, 100)))): s.add("soul", s.jit(jar(), .8), (0, .04, 0))

FX = {"thunder": thunder, "ember": ember, "frost": frost, "grove": grove, "wraith": wraith}
BOWL_ITEM = (210, 170, 60)

# ---------------------------------------------------------------- the shrine at night, crystals lifted as in game
def render_shrine(key, t, size=(760, 600), scale=3.6):
    S = Z.Scene({"mb": S2.A + "/textures", "minecraft": V}, scale=scale, size=size, centre=(56, 40, 56), yaw=18, pitch=30)
    def put(name, bx, by, bz, move=None):
        mv = Z.shift(bx * 16, by * 16, bz * 16); S.model(os.path.join(S2.MB, name + ".json"), S2.MB, move=mv if move is None else Z.chain(move, mv))
    for x in range(-2, 10):
        for z in range(-2, 10): put("grass", x, -1, z)
    for x in range(-1, 8):
        for z in range(-1, 8):
            if x in (-1, 7) or z in (-1, 7): put("step", x, 0, z)
    for x in range(7):
        for z in range(7): put("flagstone", x, 0, z)
    active, b = 0 < t < LENGTH, tint(t)
    def blend(kind):
        ref = f"blend:{kind}"; a, z = S.tex(f"mb:block/{kind}_rest"), S.tex(f"mb:block/{kind}_{key}")
        S.cache[ref] = a * (1 - b) + z * b; return ref
    S.face(((0, 16.02, 0), (112, 16.02, 0), (0, 16.02, 112)), S.tex(blend("shrine_circle")), (0, 0, 16, 16), 0, 1.0)
    crystal_ref = blend("shrine_crystal")
    put("shrine_core", 3, 1, 3); put("shrine_core_jar", 3, 2, 3)
    L = lift(t) * 16
    for (x, z) in ((0, 0), (6, 0), (0, 6), (6, 6)):
        put("shrine_pillar_bottom", x, 1, z); put("shrine_pillar_top", x, 2, z); put("set_block_stand_in", x, 3, z)
        S.model(os.path.join(S2.MB, "shrine_crystal_rest.json"), S2.MB, move=Z.chain(Z.shift(0, L, 0), Z.shift(x * 16, 64, z * 16)),
                textures={"mb:block/shrine_crystal_rest": crystal_ref})
    for (x, z) in ((3, 0), (3, 6), (0, 3), (6, 3)): put("shrine_bowl", x, 1, z)
    img = S.img.copy()
    mask = np.zeros(img.shape[:2], bool)                    # night: everything but what glows is dimmed
    for ref in ["mb:block/shrine_honey_glass", "blend:shrine_crystal", "blend:shrine_circle"]:
        for col in np.unique(S.tex(ref)[..., :3].reshape(-1, 3), axis=0):
            if col.sum() < 60: continue
            for sh in (1.0, .8, .6, .5): mask |= np.all(np.abs(img[..., :3] - col * sh) < 2.5, axis=-1)
    dim = (img[..., 3] > 0) & ~mask; img[..., :3][dim] *= 0.28 + 0.12 * glow(t)
    S.img = img
    return S

def draw_frame(key, t, sim, size=(760, 600)):
    S = render_shrine(key, t, size)
    im = S.image((18, 20, 30)).convert("RGBA")
    over = Image.new("RGBA", im.size, (0, 0, 0, 0)); d = ImageDraw.Draw(over)
    P = lambda b: S.proj(np.asarray(b, float) * 16)
    g, col = glow(t), COLOURS[key]
    for i in range(4):                                       # crystal halos
        x, y, _ = P(crystal(i, t)); r = 10 + 18 * g
        hc = tuple(int(a * (1 - tint(t)) + z * tint(t)) for a, z in zip((248, 216, 120), col))
        d.ellipse([x - r, y - r, x + r, y + r], fill=hc + (int(40 + 90 * g),))
    if ANT <= t < PEAK:                                      # beams
        a = g * (.35 + .65 * ease(t, BUILD, STREAM))
        for i in range(4):
            x0, y0, _ = P(crystal(i, t)); x1, y1, _ = P(jar())
            d.line([x0, y0, x1, y1], fill=col + (int(255 * a),), width=max(1, int(2 + 3 * g)))
    if 0 < t < STREAM:                                       # the bowls' ingredients drifting to the jar
        for (sx, sz) in SIDES:
            b = CORE + (sx + .5, .95, sz + .5); dd = drift(t)
            at = lerp(b, jar(), dd) + (0, drift_h(t) if t > ANT else 0, 0)
            x, y, _ = P(at); r = 5 * (1 - .6 * ease(t, BUILD + 8, STREAM))
            d.rectangle([x - r, y - r, x + r, y + r], fill=BOWL_ITEM + (255,))
    for kind, pos, vel, age in sim.p:                        # particles
        life, c, sz, *_ = KINDS[kind]; x, y, _ = P(pos); fade = 1 - age / life
        if kind == "shriek":
            r = 6 + age * 4; d.ellipse([x - r, y - r * .5, x + r, y + r * .5], outline=c + (int(220 * fade),), width=2); continue
        r = max(1, sz * (1 - .4 * age / life))
        d.rectangle([x - r, y - r, x + r, y + r], fill=c + (int(255 * min(1, fade * 1.6)),))
    im.alpha_composite(over)
    ImageDraw.Draw(im).text((10, 8), f"{key.title()} ritual   tick {t:3d}   " + beat(t), fill=(235, 235, 235, 255))
    return im

def beat(t):
    return ("anticipation" if t < ANT else "build-up" if t < BUILD else "ingredients stream in" if t < STREAM
            else "peak" if t < PEAK else "settle" if t <= LENGTH else "rest")

def curves_chart(path):
    W, H = 900, 360; im = Image.new("RGB", (W, H), (250, 248, 244)); d = ImageDraw.Draw(im)
    x0, y0, x1, y1 = 50, 20, W - 20, H - 40
    for k, tick in enumerate((0, ANT, BUILD, STREAM, PEAK, LENGTH)):
        x = x0 + (x1 - x0) * tick / LENGTH; d.line([x, y0, x, y1], fill=(210, 205, 196)); d.text((x - 8, y1 + 6), str(tick), fill=(80, 80, 80))
    for name, f, c, sc in (("crystal lift (blocks x2)", lift, (60, 110, 200), 2), ("glow", glow, (220, 140, 30), 1), ("ingredient drift", drift, (60, 150, 80), 1)):
        pts = [(x0 + (x1 - x0) * t / LENGTH, y1 - (y1 - y0) * (0.1 + 0.85 * f(t) * sc / 1.0)) for t in np.arange(0, LENGTH + .5, .5)]
        d.line(pts, fill=c, width=2); d.text((pts[len(pts) // 3][0] + 4, pts[len(pts) // 3][1] - 14), name, fill=c)
    d.text((x0, 2), "Shared curves, sampled every half tick (ShrineRules): eased, no jumps; the crystals dip first, rise, peak at 80, settle", fill=(40, 40, 40))
    im.save(path)

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    curves_chart(os.path.join(OUT, "curves.png"))
    for key in FX:
        sim = Sim(key); frames, sheet = [], []
        for t in range(0, LENGTH + 11):
            if t <= LENGTH: FX[key](sim, t)
            sim.step()
            if t % 2 == 0:
                fr = draw_frame(key, t, sim)
                frames.append(fr.convert("RGB").resize((570, 450), Image.LANCZOS))
                if t % 10 == 0: sheet.append(fr)
        frames[0].save(os.path.join(OUT, f"{key}.gif"), save_all=True, append_images=frames[1:], duration=100, loop=0)
        cols = 4; w, h = 380, 300
        cs = Image.new("RGB", (cols * w, math.ceil(len(sheet) / cols) * h), (18, 20, 30))
        for i, fr in enumerate(sheet): cs.paste(fr.convert("RGB").resize((w, h), Image.LANCZOS), ((i % cols) * w, (i // cols) * h))
        cs.save(os.path.join(OUT, f"{key}_sheet.png")); print(key, "ok")

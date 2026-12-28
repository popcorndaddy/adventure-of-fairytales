"""Previews of the shrine's five rituals as set pieces, drawn from the game's own script.

The shapes, screen shake, flash, darkness and particles come from ShrineScenes.java tick by tick (through
tools/bench/javatest/scenes_dump.sh), so what is previewed is what the game draws. The shrine is drawn from its real
models (shrine2.py), the set pieces from vanilla's own block textures (basalt, moss, packed ice, fire, chains, vines,
mangrove roots) and our spirit textures (spirit_art.py). Rain and snow use stand-ins here: the game uses vanilla's own
environment/rain.png and snow.png, which this cloud copy of the textures does not have.

Usage: python3 ritual_preview.py VANILLA_TEXTURES OUT_DIR [ritual ...]
"""
import json, math, os, random, subprocess, sys
import numpy as np
from PIL import Image, ImageDraw

V, OUT = sys.argv[1], sys.argv[2]
ONLY = sys.argv[3:]
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.join(HERE, "..", "..", "..")
sys.argv = [sys.argv[0], V, os.path.join(OUT, "shrine")]
sys.path.insert(0, HERE)
import shrine2 as S2   # noqa: E402  (writes its textures and models into OUT/shrine)
Z = S2.Z
MBTEX = os.path.join(ROOT, "mysticalbees-mod/res/assets/mysticalbees/textures")

LENGTH, CHANGE = 160, 124
BEATS = [(30, "anticipation"), (100, "build-up"), (122, "the ingredients stream in"), (130, "the peak"), (160, "settle")]
CORNERS = [(-3, -3), (3, -3), (-3, 3), (3, 3)]
SIDES = [(0, -3), (0, 3), (-3, 0), (3, 0)]
COLOURS = {"thunder": (154, 210, 255), "ember": (255, 122, 30), "frost": (143, 228, 255), "grove": (143, 207, 85), "wraith": (167, 123, 255)}
DRAGON_GLOW = {"fire": 0xFF6A2A, "ice": 0x9EDCFF, "lightning": 0xB088EE, "dune": 0xE8C070, "astral": 0xC8B8FF, "thorn": 0xA9C84C, "umbral": 0x8C7CC8}
COLOURS.update({k + "_dragon": ((c >> 16) & 255, (c >> 8) & 255, c & 255) for k, c in DRAGON_GLOW.items()})   # rework batch 6
BOWL_ITEM = (236, 170, 40)
OFF = np.array([3, 1, 3], float)        # the scene's origin (the core's lower block) in preview blocks

def beat(t):
    for end, name in BEATS:
        if t < end: return name
    return "rest"

def frames_of(key):
    out = subprocess.run(["sh", os.path.join(ROOT, "tools/bench/javatest/scenes_dump.sh"), key], capture_output=True, text=True, check=True)
    return [json.loads(l) for l in out.stdout.splitlines() if l.startswith("{")]

# ---------------------------------------------------------------- particles, roughly as vanilla's behave
KINDS = {  # life, colour, size, gravity, drag, rise
    "splash": (6, (150, 172, 222), 2, .04, .9, 0), "spark": (7, (215, 238, 255), 2, 0, .88, 0), "flash": (3, (255, 255, 255), 30, 0, 1, 0),
    "lava": (18, (255, 110, 20), 3, .04, .98, 0), "smoke": (20, (90, 88, 92), 4, 0, .96, .012), "explosion": (8, (190, 180, 168), 26, 0, 1, 0),
    "snow": (24, (250, 252, 255), 2, .003, .96, 0), "soul": (26, (120, 230, 255), 3, 0, .96, .003), "shriek": (16, (70, 210, 220), 0, 0, 1, 0),
    "flame": (14, (255, 170, 60), 2, 0, .96, .004), "end_rod": (30, (240, 236, 255), 2, 0, .96, 0), "ink": (20, (24, 22, 30), 3, .01, .92, 0),
}
BLOCK_COL = {}
def kind_of(k):
    if not k.startswith("block:"): return KINDS[k]
    if k not in BLOCK_COL:
        n = k.split(":")[2]; f = next(os.path.join(V, "block", n + s + ".png") for s in ("", "_side", "_top") if os.path.exists(os.path.join(V, "block", n + s + ".png")))
        a = np.asarray(Image.open(f).convert("RGB").crop((0, 0, 16, 16)), np.float32)
        BLOCK_COL[k] = (18, tuple(int(c) for c in a.reshape(-1, 3).mean(0)), 3, .045, .98, 0)
    return BLOCK_COL[k]

class Sim:
    def __init__(self): self.p = []
    def add(self, e): self.p.append([e[0], np.array(e[1:4], float), np.array(e[4:7], float), 0])
    def step(self):
        alive = []
        for q in self.p:
            life, _, _, g, drag, rise = kind_of(q[0])
            q[1] += q[2]; q[2] *= drag; q[2][1] += rise - g; q[3] += 1
            if q[1][1] < 0 and g: q[1][1] = 0; q[2][:] = 0
            if q[3] < life: alive.append(q)
        self.p = alive

# ---------------------------------------------------------------- the shrine and the set pieces
def stand_ins(S):
    """Rain and snow sheets (stand-ins for vanilla's environment textures) and tinted or faded copies of textures."""
    rng = random.Random(3)
    rain = np.zeros((16, 16, 4), np.float32)
    for x in range(0, 16, 2):
        y0 = rng.randrange(16)
        for k in range(5): rain[(y0 + k) % 16, x + rng.randrange(2)] = (168, 188, 228, 200 - 25 * k)
    snow = np.zeros((16, 16, 4), np.float32)
    for k in range(14):
        x, y = rng.randrange(15), rng.randrange(15); snow[y, x] = (250, 252, 255, 235)
        if k % 3 == 0: snow[y, x + 1] = snow[y + 1, x] = (236, 240, 248, 200)
    S.cache["env:rain"], S.cache["env:snow"] = rain, snow

def variant(S, ref, tint, alpha):
    key = f"{ref}|{tint}|{alpha:.2f}"
    if key not in S.cache:
        a = S.tex(ref).copy()
        if tint != 0xFFFFFF: a[..., :3] *= np.array([(tint >> 16) & 255, (tint >> 8) & 255, tint & 255], np.float32) / 255
        if alpha < 0.999: a[..., 3] = np.minimum(a[..., 3], 249) * alpha
        S.cache[key] = a
    return S.cache[key]

def P16(p): return (np.asarray(p, float) + OFF) * 16

def turn(yaw, cx, cz):
    a = math.radians(yaw); c, s = math.cos(a), math.sin(a)
    return lambda p: (cx + (p[0] - cx) * c - (p[2] - cz) * s, p[1], cz + (p[0] - cx) * s + (p[2] - cz) * c)

def draw_cube(S, q):
    _, front, side, top, x, y, z, sx, sy, sz, yaw, alpha, glow, tint = q
    o = P16((x, y, z)); lo = (o[0] - sx * 8, o[1], o[2] - sz * 8); hi = (o[0] + sx * 8, o[1] + sy * 16, o[2] + sz * 8)
    rot = turn(yaw, o[0], o[2])
    for name in ("north", "south", "east", "west", "up", "down"):
        ref = front if name == "north" else top if name in ("up", "down") else side
        w = sx if name in ("north", "south", "up", "down") else sz
        h = sz if name in ("up", "down") else sy
        uv = (0, 0, min(16, w * 16), min(16, h * 16))
        S.face([rot(c) for c in Z.corners(name, lo, hi)], variant(S, ref, tint, alpha), uv, 0, 1.0 if glow else Z.SHADE[name])

def draw_plane(S, q):
    _, ref, x, y, z, w, h, yaw, alpha, glow, tint = q
    o = P16((x, y, z)); a = math.radians(yaw); r = np.array([math.cos(a), 0, math.sin(a)]) * w * 8
    up = np.array([0, h * 16, 0]); A, B, C, D = o - r + up, o + r + up, o - r, o + r
    tex = variant(S, ref, tint, alpha)
    S.face((A, B, C), tex, (0, 0, 16, 16), 0, 1.0 if glow else .9)
    S.face((B, A, D), tex, (0, 0, 16, 16), 0, 1.0 if glow else .9)

def draw_shape(S, q):
    _, side, top, v, alpha, glow, tint = q
    c, ax, ay, az = (np.array(v[i:i + 3], float) for i in (0, 3, 6, 9))
    k = lambda sx, sy, sz: P16(c + sx * ax + sy * ay + sz * az)
    w, h, d = (2 * np.linalg.norm(a) for a in (ax, ay, az))
    for (o, e, f), ref, fw, fh in ((((-1, 1, 1), (1, 1, 1), (-1, -1, 1)), side, w, h), (((1, 1, -1), (-1, 1, -1), (1, -1, -1)), side, w, h),
                                   (((1, 1, 1), (1, 1, -1), (1, -1, 1)), side, d, h), (((-1, 1, -1), (-1, 1, 1), (-1, -1, -1)), side, d, h),
                                   (((-1, 1, -1), (1, 1, -1), (-1, 1, 1)), top, w, d), (((-1, -1, 1), (1, -1, 1), (-1, -1, -1)), top, w, d)):
        S.face((k(*o), k(*e), k(*f)), variant(S, ref, tint, alpha), (0, 0, min(16, fw * 16), min(16, fh * 16)), 0, 1.0 if glow else .85, cull=False)

def draw_quad(S, q):
    _, ref, v, alpha, glow, tint = q
    A, B, C, D = (P16(v[i:i + 3]) for i in (0, 3, 6, 9))
    tex = variant(S, ref, tint, alpha)
    S.face((A, B, D), tex, (0, 0, 16, 16), 0, 1.0 if glow else .9, tri=True, cull=False)
    if np.linalg.norm(C - D) > 1e-6: S.face((C, D, B), tex, (16, 16, 0, 0), 0, 1.0 if glow else .9, tri=True, cull=False)

DRAW = {"cube": lambda S, p: draw_cube(S, p), "plane": lambda S, p: draw_plane(S, p), "shape": lambda S, p: draw_shape(S, p), "quad": lambda S, p: draw_quad(S, p)}

def glows(p): return (p[0] == "cube" and p[12]) or (p[0] == "plane" and p[9]) or (p[0] in ("shape", "quad") and p[-2])
def faded(p): return (p[0] == "cube" and p[11] < .999) or (p[0] == "plane" and (p[8] < .999 or p[1].startswith("env:"))) or (p[0] in ("shape", "quad") and p[-3] < .999)

# vanilla stand-ins for the set blocks on the pillars (the game uses the modded blocks: aercloud, dragonforge brick, aurora
# block, Twilight Forest root, the Wraith's block)
SET_STAND_IN = {"thunder": "blue_ice", "ember": "red_nether_bricks", "frost": "packed_ice", "grove": "dark_oak_log", "wraith": "sculk"}
SET_STAND_IN.update({k + "_dragon": "bone_block_side" for k in DRAGON_GLOW})   # Ice and Fire's dragon bone block

CLOSE = False   # set by a caller for a close-up of the jar (the Dragon ritual's spirit growing its horns)

def render(key, fr, size=(760, 640), scale=3.2):
    if key.endswith("_dragon"): scale = 4.0 if CLOSE else 1.55   # the dragon flies and hovers well above the shrine: a wider shot
    centre = (56, 66, 56) if key == "thunder" else ((CLOSE if isinstance(CLOSE, tuple) else (56, 62, 56)) if CLOSE else (56, 120, 20)) if key.endswith("_dragon") else (56, 50, 56)
    S = Z.Scene({"mb": S2.A + "/textures", "mysticalbees": MBTEX, "minecraft": V}, scale=scale, size=size, centre=centre, yaw=58 if key.endswith("_dragon") else 18, pitch=24 if key.endswith("_dragon") else 30)
    stand_ins(S)
    def put(name, bx, by, bz, move=None):
        mv = Z.shift(bx * 16, by * 16, bz * 16); S.model(os.path.join(S2.MB, name + ".json"), S2.MB, move=mv if move is None else Z.chain(move, mv))
    for x in range(-2, 10):
        for z in range(-2, 10): put("grass", x, -1, z)
    for x in range(-1, 8):
        for z in range(-1, 8):
            if x in (-1, 7) or z in (-1, 7): put("step", x, 0, z)
    for x in range(7):
        for z in range(7): put("flagstone", x, 0, z)
    b = fr["tint"]
    def blend(kind):
        ref = f"blend:{kind}"; a, z = S.tex(f"mb:block/{kind}_rest"), S.tex(f"mb:block/{kind}_{key}")
        S.cache[ref] = a * (1 - b) + z * b; return ref
    S.face(((0, 16.02, 0), (112, 16.02, 0), (0, 16.02, 112)), S.tex(blend("shrine_circle")), (0, 0, 16, 16), 0, 1.0)
    crystal_ref = blend("shrine_crystal")
    put("shrine_core", 3, 1, 3); put("shrine_core_jar", 3, 2, 3)
    L = fr["lift"] * 16
    for (x, z) in ((0, 0), (6, 0), (0, 6), (6, 6)):
        put("shrine_pillar_bottom", x, 1, z); put("shrine_pillar_top", x, 2, z); S.model(os.path.join(S2.MB, "set_block_stand_in.json"), S2.MB, move=Z.shift(x * 16, 48, z * 16),
                textures={"minecraft:block/blue_ice": "minecraft:block/" + SET_STAND_IN[key]})
        S.model(os.path.join(S2.MB, "shrine_crystal_rest.json"), S2.MB, move=Z.chain(Z.shift(0, L, 0), Z.shift(x * 16, 64, z * 16)),
                textures={"mb:block/shrine_crystal_rest": crystal_ref})
    for (x, z) in ((3, 0), (3, 6), (0, 3), (6, 3)): put("shrine_bowl", x, 1, z)
    prims = fr["prims"]
    solid = [p for p in prims if p[0] != "bolt" and not glows(p) and not faded(p)]
    for p in solid: DRAW[p[0]](S, p)
    if fr["dark"] > 0:                                    # the storm's sky or the dying light: all but what glows goes dim
        img = S.img; mask = np.zeros(img.shape[:2], bool)
        for ref in ["mb:block/shrine_honey_glass", "blend:shrine_crystal", "blend:shrine_circle"]:
            for col in np.unique(S.tex(ref)[..., :3].reshape(-1, 3), axis=0):
                if col.sum() < 60: continue
                for sh in (1.0, .8, .6, .5): mask |= np.all(np.abs(img[..., :3] - col * sh) < 2.5, axis=-1)
        dim = (img[..., 3] > 0) & ~mask; img[..., :3][dim] *= 1 - 0.8 * fr["dark"]
    for p in [p for p in prims if p[0] != "bolt" and glows(p) and not faded(p)]: DRAW[p[0]](S, p)
    for p in [p for p in prims if p[0] != "bolt" and faded(p)]: DRAW[p[0]](S, p)
    return S

def draw_frame(key, fr, sim, size=(760, 640)):
    t = fr["t"]; S = render(key, fr, size)
    sky = np.array([150, 182, 220]) * (1 - 0.85 * fr["dark"])
    im = S.image(tuple(int(c) for c in sky)).convert("RGBA")
    over = Image.new("RGBA", im.size, (0, 0, 0, 0)); d = ImageDraw.Draw(over)
    P = lambda p: S.proj(P16(p))
    g, col = fr["glow"], COLOURS[key]
    crystals = [(c[0] + .5, 3.55 + fr["lift"], c[1] + .5) for c in CORNERS]
    jar = (0.5, 1.35, 0.5)
    for c in crystals:                                    # crystal halos
        x, y, _ = P(c); r = 10 + 18 * g
        hc = tuple(int(a * (1 - fr["tint"]) + z * fr["tint"]) for a, z in zip((248, 216, 120), col))
        d.ellipse([x - r, y - r, x + r, y + r], fill=hc + (int(40 + 90 * g),))
    if 30 <= t < 130:                                     # the beams from the crystals to the jar
        a = g * (.35 + .65 * min(1, max(0, (t - 100) / 22)))
        for c in crystals:
            x0, y0, _ = P(c); x1, y1, _ = P(jar)
            d.line([x0, y0, x1, y1], fill=col + (int(255 * a),), width=max(1, int(2 + 3 * g)))
    if 0 < t < 122:                                       # the bowls' ingredients drifting to the jar
        for (sx, sz) in SIDES:
            b = np.array((sx + .5, .95, sz + .5)); dd = fr["drift"]
            at = b + (np.array(jar) - b) * dd + (0, fr["driftH"] if t > 30 else 0, 0)
            x, y, _ = P(at); r = 5 * (1 - .6 * min(1, max(0, (t - 108) / 14)))
            d.rectangle([x - r, y - r, x + r, y + r], fill=BOWL_ITEM + (255,))
    for p in fr["prims"]:                                 # lightning: a white core inside a coloured edge
        if p[0] != "bolt": continue
        pts = [P(p[1][k:k + 3])[:2] for k in range(0, len(p[1]), 3)]; a = int(255 * p[4]); w = max(2, int(p[2] * 16 * 3.2 / 2))
        c = ((p[3] >> 16) & 255, (p[3] >> 8) & 255, p[3] & 255)
        d.line(pts, fill=c + (int(a * .55),), width=w * 3, joint="curve"); d.line(pts, fill=(255, 255, 255, a), width=max(1, w), joint="curve")
    for kind, pos, vel, age in sim.p:                     # particles
        life, c, sz, *_ = kind_of(kind); x, y, _ = P(pos); fade = 1 - age / life
        if kind == "shriek":
            r = 8 + age * 6; d.ellipse([x - r, y - r * .5, x + r, y + r * .5], outline=c + (int(220 * fade),), width=3); continue
        r = max(1, sz * (1 - .4 * age / life))
        d.rectangle([x - r, y - r, x + r, y + r], fill=c + (int(255 * min(1, fade * 1.6)),))
    im.alpha_composite(over)
    if fr["flash"] > 0: im.alpha_composite(Image.new("RGBA", im.size, (255, 255, 255, int(215 * fr["flash"]))))
    sh = fr["shake"]
    if sh > 0:                                            # the screen shake, seeded per tick as the game's is
        rng = random.Random(t * 7919); dx, dy = (rng.random() - .5) * 14 * sh, (rng.random() - .5) * 10 * sh
        im = Image.fromarray(np.roll(np.roll(np.asarray(im), int(round(dy)), 0), int(round(dx)), 1))
    ImageDraw.Draw(im).text((10, 8), f"{key.title()} ritual   tick {t:3d}   {beat(t)}" + ("   (the cage changes)" if t == CHANGE else ""), fill=(235, 235, 235, 255))
    return im

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    import shutil
    for key in COLOURS:   # the Dragon rituals' crystal and circle textures are the mod's own (rework_b6/dragon_ritual_art.py)
        if key.endswith("_dragon"):
            for n in ("shrine_crystal_", "shrine_circle_"): shutil.copy(os.path.join(MBTEX, "block", n + key + ".png"), os.path.join(S2.A, "textures", "block", n + key + ".png"))
    for key in (ONLY or list(COLOURS)):
        frs, sim, frames, sheet = frames_of(key), Sim(), [], []
        for fr in frs:
            for e in fr["emits"]: sim.add(e)
            sim.step()
            if fr["t"] % 2 == 0:
                im = draw_frame(key, fr, sim)
                frames.append(im.convert("RGB").resize((570, 480), Image.LANCZOS))
                if fr["t"] % 10 == 0: sheet.append(im)
        frames[0].save(os.path.join(OUT, f"{key}.gif"), save_all=True, append_images=frames[1:], duration=100, loop=0)
        cols = 4; w, h = 380, 320
        cs = Image.new("RGB", (cols * w, math.ceil(len(sheet) / cols) * h), (18, 20, 30))
        for i, fr in enumerate(sheet): cs.paste(fr.convert("RGB").resize((w, h), Image.LANCZOS), ((i % cols) * w, (i // cols) * h))
        cs.save(os.path.join(OUT, f"{key}_sheet.png")); print(key, "ok", flush=True)

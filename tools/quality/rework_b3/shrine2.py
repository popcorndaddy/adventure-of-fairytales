"""The ritual shrine, second design (rework batch 3, after the owner found the first one plain, 27 Dec).

Art direction (docs/art/magic-direction.md): dark old stone, warm honey light, brass that grows ornate, colour held in glass
and crystal. Bee themed: a hive-shaped core of glowing honey glass, a honeycomb circle cut into the floor, crystal pillars.

Layout, a 7x7 dais of Shrine Flagstone (a step of slabs around it is decoration, not required):
  - the Shrine Core in the middle (two blocks tall: the hive-shaped body and a bell jar where the Bee Cage sits),
  - a Shrine Pillar at each corner (two blocks tall), the set's own block on top, and a Shrine Crystal on that,
  - a Honey Bowl in the middle of each side, holding one ingredient.
The circle on the floor is drawn by the core; it glows honey gold at rest and floods with the set's colour in a ritual.

    python3 tools/quality/rework_b3/shrine2.py VANILLA_TEXTURES OUT_DIR
Writes textures and models into OUT_DIR/assets (preview only until approved) and the preview sheet OUT_DIR/shrine2.png.
"""
import json, math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "..", "..", "industry_art", "zview"))
import zview as Z

V, OUT = sys.argv[1], sys.argv[2]
A = os.path.join(OUT, "assets"); T = os.path.join(A, "textures", "block"); MB = os.path.join(A, "models", "block")
os.makedirs(T, exist_ok=True); os.makedirs(MB, exist_ok=True)

def vt(n): return np.asarray(Image.open(os.path.join(V, "block", n + ".png")).convert("RGBA").crop((0, 0, 16, 16)), np.float32)
def lum(a): return a[..., 0] * .299 + a[..., 1] * .587 + a[..., 2] * .114
def remap(src, ramp, alpha=None):
    L = lum(src); lo, hi = L[src[..., 3] > 0].min(), L[src[..., 3] > 0].max()
    t = np.clip((L - lo) / max(1, hi - lo), 0, .999); idx = (t * len(ramp)).astype(int)
    out = np.zeros_like(src); out[..., :3] = np.array(ramp, np.float32)[idx]; out[..., 3] = src[..., 3] if alpha is None else alpha
    return out
def save(name, arr): Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8)).save(os.path.join(T, name + ".png"))

BRASS = [(92, 58, 22), (128, 86, 30), (168, 118, 40), (204, 152, 58), (232, 190, 92), (250, 226, 150)]
HONEY = [(176, 92, 10), (214, 128, 18), (240, 164, 30), (252, 196, 60), (255, 222, 110), (255, 242, 180)]
SETS = {"rest": [(150, 104, 28), (196, 146, 46), (232, 186, 74), (248, 216, 120), (255, 236, 178), (255, 250, 228)],
        "thunder": [(30, 64, 150), (52, 110, 210), (90, 160, 245), (150, 205, 255), (205, 232, 255), (245, 250, 255)],
        "ember": [(120, 28, 8), (180, 52, 12), (226, 96, 20), (250, 148, 40), (255, 200, 90), (255, 236, 170)],
        "frost": [(40, 96, 140), (70, 150, 196), (110, 200, 232), (160, 230, 248), (210, 246, 255), (245, 254, 255)],
        "grove": [(24, 66, 22), (40, 102, 30), (70, 140, 40), (112, 176, 60), (168, 210, 96), (220, 240, 160)],
        "wraith": [(42, 22, 78), (70, 40, 120), (106, 70, 170), (146, 112, 214), (196, 168, 244), (236, 224, 255)]}

save("shrine_brass", remap(vt("gold_block"), BRASS))
save("shrine_honey_glass", remap(vt("honey_block_side"), HONEY))
for k, ramp in SETS.items(): save("shrine_crystal_" + k, remap(vt("amethyst_block"), ramp))
dark = vt("polished_blackstone"); save("shrine_dark", dark)
bee = np.zeros((16, 16, 4), np.float32); bee[..., 3] = 255
for y in range(16): bee[y, :, :3] = (250, 196, 40) if (y // 3) % 2 == 0 else (52, 34, 20)
save("shrine_bee", bee)

# ---- the floor circle (7x7 blocks, 112 px): a ring of honeycomb cells, an inner ring, glyph cells, spokes to the pillars
def circle_tex(ramp, lit):
    N = 112; im = Image.new("RGBA", (N, N), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    dim = ramp[1] if not lit else ramp[3]; mid = ramp[3] if lit else ramp[2]; hot = ramp[5] if lit else ramp[3]
    c = N / 2
    def hexagon(cx, cy, r, col, w=1):
        pts = [(cx + r * math.cos(math.radians(60 * i + 30)), cy + r * math.sin(math.radians(60 * i + 30))) for i in range(6)]
        d.line(pts + [pts[0]], fill=col, width=w)
    d.ellipse([c - 52, c - 52, c + 52, c + 52], outline=mid, width=1)
    d.ellipse([c - 49, c - 49, c + 49, c + 49], outline=dim, width=1)
    for i in range(18):                                   # the ring of cells, like comb round the edge
        a = math.radians(i * 20); hexagon(c + 42 * math.cos(a), c + 42 * math.sin(a), 5.2, hot if i % 3 == 0 else mid)
    d.ellipse([c - 32, c - 32, c + 32, c + 32], outline=mid, width=1)
    for i in range(6):                                    # six cells round the core
        a = math.radians(i * 60 + 30); hexagon(c + 22 * math.cos(a), c + 22 * math.sin(a), 7, mid)
    hexagon(c, c, 12, hot, 1)
    for sx in (-1, 1):                                    # spokes to the pillars (corners) and the bowls (sides)
        for sy in (-1, 1): d.line([c + sx * 14, c + sy * 14, c + sx * 46, c + sy * 46], fill=dim, width=1)
    for (dx, dy) in ((1, 0), (-1, 0), (0, 1), (0, -1)): d.line([c + dx * 33, c + dy * 33, c + dx * 52, c + dy * 52], fill=mid, width=1)
    arr = np.asarray(im, np.float32).copy(); arr[..., 3] = np.where(arr[..., 3] > 0, 255, 0); return arr
for k in SETS: save("shrine_circle_" + k, circle_tex(SETS[k], k != "rest"))

def face(tex, uv, rot=0): return {"texture": "#" + tex, "uv": uv, **({"rotation": rot} if rot else {})}
def el(f, t, tex, top=None, name=None):
    (x0, y0, z0), (x1, y1, z1) = f, t
    top = top or tex
    def uvw(a0, a1, b0, b1): return [a0 % 16 if a1 - a0 < 16 else 0, b0 % 16 if b1 - b0 < 16 else 0, (a0 % 16) + min(16, a1 - a0) if a1 - a0 < 16 else 16, (b0 % 16) + min(16, b1 - b0) if b1 - b0 < 16 else 16]
    fs = {"north": face(tex, uvw(16 - x1, 16 - x0, 16 - y1 % 16 if y1 % 16 else 0, 16 - y0 % 16)), "south": face(tex, uvw(x0, x1, 0, y1 - y0)),
          "east": face(tex, uvw(z0, z1, 0, y1 - y0)), "west": face(tex, uvw(z0, z1, 0, y1 - y0)),
          "up": face(top, uvw(x0, x1, z0, z1)), "down": face(top, uvw(x0, x1, z0, z1))}
    for k, f2 in fs.items():
        u0, v0, u1, v1 = f2["uv"]; f2["uv"] = [max(0, min(16, u0)), max(0, min(16, v0)), max(0, min(16, u1)), max(0, min(16, v1))]
    return {"from": list(f), "to": list(t), "faces": fs}

def model(name, elements, tex):
    json.dump({"textures": tex, "elements": elements}, open(os.path.join(MB, name + ".json"), "w"), indent=1)

TX = {"dark": "mb:block/shrine_dark", "tiles": "minecraft:block/deepslate_tiles", "pol": "minecraft:block/polished_deepslate",
      "chis": "minecraft:block/chiseled_deepslate", "brass": "mb:block/shrine_brass", "honey": "mb:block/shrine_honey_glass",
      "glass": "minecraft:block/glass", "bee": "mb:block/shrine_bee"}

# the core's body: a hive shape of glowing honey glass in brass bands on a stepped dark stone base
core = [el([0, 0, 0], [16, 2, 16], "pol"), el([1, 2, 1], [15, 4, 15], "tiles", "pol"), el([2, 4, 2], [14, 5, 14], "brass"),
        el([3, 5, 3], [13, 8, 13], "honey"), el([2.5, 8, 2.5], [13.5, 9, 13.5], "brass"), el([3.5, 9, 3.5], [12.5, 12, 12.5], "honey"),
        el([3, 12, 3], [13, 13, 13], "brass"), el([4.5, 13, 4.5], [11.5, 15, 11.5], "honey"), el([4, 15, 4], [12, 16, 12], "chis")]
for (x, z) in ((2.5, 7.5), (12.5, 7.5)): core.append(el([x, 5, 7], [x + 1, 12, 9], "brass"))
for (x, z) in ((7, 2.5), (7, 12.5)): core.append(el([7, 5, z], [9, 12, z + 1], "brass"))
model("shrine_core", core, TX)
# the bell jar on brass claws (the block above the core)
jar = [el([4, 0, 4], [12, 1, 12], "brass"), el([5, 1, 5], [11, 9, 11], "glass"), el([6, 9, 6], [10, 10, 10], "glass"),
       el([4.5, 9, 4.5], [11.5, 9.5, 11.5], "brass"),
       el([4.6, 1, 4.6], [5.4, 9, 5.4], "brass"), el([10.6, 1, 4.6], [11.4, 9, 5.4], "brass"),
       el([4.6, 1, 10.6], [5.4, 9, 11.4], "brass"), el([10.6, 1, 10.6], [11.4, 9, 11.4], "brass"),
       el([7.5, 10, 7.5], [8.5, 12, 8.5], "brass"), el([7, 12, 7], [9, 13, 9], "honey")]
for (x, z) in ((4, 4), (11, 4), (4, 11), (11, 11)): jar.append(el([x, 0, z], [x + 1, 4, z + 1], "brass"))
jar += [el([7, 2, 6.5], [9, 4, 9.5], "bee"), el([6.5, 3.5, 7], [7, 4.5, 9], "glass"), el([9, 3.5, 7], [9.5, 4.5, 9], "glass")]
model("shrine_core_jar", jar, TX)
# the pillar, lower and upper block: plinth, shaft, a honey lantern in brass, a chiseled capital
pb = [el([1, 0, 1], [15, 2, 15], "pol"), el([2, 2, 2], [14, 3, 14], "brass"), el([3, 3, 3], [13, 5, 13], "tiles", "pol"),
      el([5, 5, 5], [11, 16, 11], "tiles"), el([4, 13, 4], [12, 14, 12], "brass")]
pt = [el([5, 0, 5], [11, 3, 11], "tiles"), el([4, 3, 4], [12, 4, 12], "brass"), el([4.5, 4, 4.5], [11.5, 9, 11.5], "honey"),
      el([4, 9, 4], [12, 10, 12], "brass"), el([5, 10, 5], [11, 12, 11], "tiles"), el([2, 12, 2], [14, 16, 14], "chis", "pol")]
for (x, z) in ((4, 4), (11, 4), (4, 11), (11, 11)): pt.append(el([x, 4, z], [x + 1, 9, z + 1], "brass"))
model("shrine_pillar_bottom", pb, TX); model("shrine_pillar_top", pt, TX)
# the crystal on brass prongs (on top of the set's block)
for k in SETS:
    cr = [el([4, 0, 4], [12, 1.5, 12], "brass"), el([6, 1.5, 6], [10, 13, 10], "c" + k), el([6.5, 13, 6.5], [9.5, 15, 9.5], "c" + k)]
    for (x, z) in ((5, 5), (10, 5), (5, 10), (10, 10)): cr.append(el([x, 1.5, z], [x + 1, 6, z + 1], "brass"))
    model("shrine_crystal_" + k, cr, dict(TX, **{"c" + k: "mb:block/shrine_crystal_" + k}))
# the honey bowl: a short pedestal with a brass bowl, honey glass inside
bowl = [el([3, 0, 3], [13, 2, 13], "pol"), el([5, 2, 5], [11, 9, 11], "tiles"), el([4.5, 6, 4.5], [11.5, 7, 11.5], "brass"),
        el([3, 9, 3], [13, 10, 13], "brass"), el([3, 10, 3], [13, 12, 4], "brass"), el([3, 10, 12], [13, 12, 13], "brass"),
        el([3, 10, 4], [4, 12, 12], "brass"), el([12, 10, 4], [13, 12, 12], "brass"), el([4, 10, 4], [12, 10.5, 12], "honey")]
model("shrine_bowl", bowl, TX)
model("flagstone", [el([0, 0, 0], [16, 16, 16], "dark", "pol")], TX)
model("step", [el([0, 0, 0], [16, 8, 16], "pol")], TX)
model("set_block_stand_in", [el([0, 0, 0], [16, 16, 16], "s")], {"s": "minecraft:block/blue_ice"})
for k, n in (("candle", "candle"),):
    model("glow_candle", [el([7, 0, 7], [9, 5, 9], "w"), el([7.5, 5, 7.5], [8.5, 6.5, 8.5], "f")], {"w": "mb:block/shrine_crystal_frost", "f": "mb:block/shrine_honey_glass"})
model("grass", [{"from": [0, 15.9, 0], "to": [16, 16, 16], "faces": {"up": {"texture": "#g", "uv": [0, 0, 16, 16]}}}], {"g": "mb:block/grass_tint"})
g = vt("grass_block_top"); g[..., 0] *= .45; g[..., 1] *= .70; g[..., 2] *= .32; save("grass_tint", g)

GLOWS = {"shrine_honey_glass", "shrine_crystal_", "shrine_circle_", "shrine_bee"}

def scene(set_key="rest", night=False, ritual=0.0, size=(980, 760), scale=4.9, yaw=18, pitch=30, steps=True, centre=(56, 34, 56)):
    S = Z.Scene({"mb": A + "/textures", "minecraft": V}, scale=scale, size=size, centre=centre, yaw=yaw, pitch=pitch)
    M = Z.Scene({"mb": A + "/textures", "minecraft": V}, scale=scale, size=size, centre=centre, yaw=yaw, pitch=pitch)
    black = np.zeros((16, 16, 4), np.float32); black[..., 3] = 255
    def put(name, bx, by, bz, move=None):
        mv = Z.shift(bx * 16, by * 16, bz * 16)
        f = mv if move is None else Z.chain(move, mv)
        S.model(os.path.join(MB, name + ".json"), MB, move=f)
        M.model(os.path.join(MB, name + ".json"), MB, move=f)
    # ground, steps, the dais
    for x in range(-2, 10):
        for z in range(-2, 10): put("grass", x, -1, z)
    if steps:
        for x in range(-1, 8):
            for z in range(-1, 8):
                if x in (-1, 7) or z in (-1, 7): put("step", x, 0, z)
    for x in range(7):
        for z in range(7): put("flagstone", x, 0 if not steps else 0, z, move=Z.shift(0, 0, 0)) if False else None
    for x in range(7):
        for z in range(7): put("flagstone", x, 0, z)
    # the circle decal over the flagstones (drawn by the core in game)
    for sc in (S, M):
        tex = sc.tex("mb:block/shrine_circle_" + set_key)
        sc.face(((0, 16.02, 0), (112, 16.02, 0), (0, 16.02, 112)), tex, (0, 0, 16, 16), 0, 1.0)
    put("shrine_core", 3, 1, 3); put("shrine_core_jar", 3, 2, 3)
    for (x, z) in ((0, 0), (6, 0), (0, 6), (6, 6)):
        put("shrine_pillar_bottom", x, 1, z); put("shrine_pillar_top", x, 2, z); put("set_block_stand_in" if set_key != "rest" else "set_block_stand_in", x, 3, z)
        lift = 2.0 * math.sin(ritual * math.pi) if ritual else 0
        put("shrine_crystal_" + set_key, x, 4, z, move=Z.shift(0, lift, 0))
        for (cx, cz) in ((1.5, 1.5), (13.5, 1.5), (1.5, 13.5), (13.5, 13.5)):
            put("glow_candle", x, 1, z, move=Z.shift(cx - 8, 2, cz - 8))
    for (x, z) in ((3, 0), (3, 6), (0, 3), (6, 3)): put("shrine_bowl", x, 1, z)
    img = S.img.copy()
    if night:
        mask = np.zeros(img.shape[:2], bool)
        # what glows: the honey glass, crystals, the circle, candle flames (colours from the glow textures)
        for ref in ["shrine_honey_glass", "shrine_crystal_" + set_key, "shrine_circle_" + set_key]:
            cols = np.unique(S.tex("mb:block/" + ref)[..., :3].reshape(-1, 3), axis=0)
            for c in cols:
                if c.sum() < 60: continue
                for sh in (1.0, .8, .6, .5): mask |= np.all(np.abs(img[..., :3] - c * sh) < 2.5, axis=-1)
        dim = (img[..., 3] > 0) & ~mask; img[..., :3][dim] *= 0.28
    S.img = img
    halos = []
    if night:
        hrgb = SETS[set_key][3]
        for (x, z) in ((0, 0), (6, 0), (0, 6), (6, 6)): halos.append(((x * 16 + 8, 4 * 16 + 9 + (2 * math.sin(ritual * math.pi) if ritual else 0), z * 16 + 8), 14 + 10 * ritual, hrgb, 150 + 60 * ritual))
        halos.append(((56, 2 * 16 + 4, 56), 20 + 26 * ritual, HONEY[3] if set_key == "rest" else hrgb, 140 + 80 * ritual))
        for (x, z) in ((3, 0), (3, 6), (0, 3), (6, 3)): halos.append(((x * 16 + 8, 26, z * 16 + 8), 8, HONEY[3], 110))
    def glow_tex(rgb, peak):
        n = 32; yy, xx = np.mgrid[0:n, 0:n]; dd = np.hypot(xx - n / 2 + .5, yy - n / 2 + .5) / (n / 2)
        Tt = np.zeros((n, n, 4), np.float32); Tt[..., :3] = rgb; Tt[..., 3] = np.clip(np.clip(1 - dd, 0, 1) ** 2 * peak, 0, 245); return Tt
    for (c, r, rgb, pk) in halos:
        c = np.asarray(c, float); R, U = S.r * r, S.u * r
        S.face((tuple(c - R + U), tuple(c + R + U), tuple(c - R - U)), glow_tex(rgb, pk), (0, 0, 16, 16), 0, 1.0)
    if ritual:                                            # beams from each crystal to the jar
        hrgb = SETS[set_key][4]
        for (x, z) in ((0, 0), (6, 0), (0, 6), (6, 6)):
            p0 = np.array([x * 16 + 8, 4 * 16 + 9 + 2 * math.sin(ritual * math.pi), z * 16 + 8], float); p1 = np.array([56, 2 * 16 + 6, 56], float)
            side = np.cross(p1 - p0, S.d); side = side / np.linalg.norm(side) * 1.6
            n = 16; Tt = np.zeros((n, n, 4), np.float32); Tt[..., :3] = hrgb
            kk = np.abs(np.arange(n) - n / 2 + .5) / (n / 2); Tt[..., 3] = (np.clip(1 - kk, 0, 1) ** 1.5 * 230)[None, :]; Tt[:, kk < .25, :3] = 255
            cs = (tuple(p1 - side), tuple(p1 + side), tuple(p0 - side))
            if np.cross(np.asarray(cs[1]) - cs[0], np.asarray(cs[2]) - cs[0]) @ S.d <= 0: cs = (tuple(p1 + side), tuple(p1 - side), tuple(p0 + side))
            S.face(cs, Tt, (0, 0, 16, 16), 0, 1.0)
    return S.image((22, 24, 34) if night else (139, 139, 139))

def closeup(names, size=(260, 300), scale=10):
    S = Z.Scene({"mb": A + "/textures", "minecraft": V}, scale=scale, size=size, centre=(8, 14, 8), yaw=35, pitch=24)
    for (n, dy) in names: S.model(os.path.join(MB, n + ".json"), MB, move=Z.shift(0, dy * 16, 0))
    return S.image()

if __name__ == "__main__":
    try: font = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 17)
    except Exception: font = ImageFont.load_default()
    day = scene("rest"); night = scene("rest", night=True); rit = scene("frost", night=True, ritual=0.5)
    big = Image.new("RGB", (2000, 1700), (40, 40, 46)); d = ImageDraw.Draw(big)
    d.text((16, 10), "Ritual shrine, second design: a 7x7 dais, a hive-shaped core, crystal pillars and four honey bowls", fill=(235, 235, 235), font=font)
    big.paste(day, (16, 40)); d.text((16, 804), "by day", fill=(220, 220, 220), font=font)
    big.paste(night, (1004, 40)); d.text((1004, 804), "at night, at rest: the honey glass, crystals and floor circle glow gold", fill=(220, 220, 220), font=font)
    big.paste(rit, (16, 840)); d.text((16, 1604), "during a Frost ritual: the crystals rise, the circle floods with the set's colour, beams meet at the jar", fill=(220, 220, 220), font=font)
    x, y = 1004, 840
    for label, parts in (("core and jar", [("shrine_core", 0), ("shrine_core_jar", 1)]), ("pillar", [("shrine_pillar_bottom", 0), ("shrine_pillar_top", 1), ("set_block_stand_in", 2), ("shrine_crystal_rest", 3)]), ("honey bowl", [("shrine_bowl", 0)])):
        im = closeup(parts, size=(300, 380), scale=6.5 if label == "pillar" else 9)
        big.paste(im, (x, y)); d.text((x, y + 386), label, fill=(220, 220, 220), font=font); x += 316
    sw = 1004; sy = 1290
    d.text((sw, sy), "crystal colour by set:", fill=(220, 220, 220), font=font)
    for i, k in enumerate(SETS):
        t = Image.open(os.path.join(T, "shrine_crystal_" + k + ".png")).resize((64, 64), Image.NEAREST)
        big.paste(t, (sw + i * 80, sy + 28)); d.text((sw + i * 80, sy + 96), k, fill=(200, 200, 200), font=font)
    d.text((sw, sy + 140), "The blue ice block on each pillar stands in for the set's own block.", fill=(200, 200, 200), font=font)
    big.save(os.path.join(OUT, "shrine2.png")); print("ok")


# ---------------------------------------------------------------- into the mod (owner, 27 Dec: "Looks right")
def write_mod(root):
    """Copies the approved textures and models into the mod, with blockstates, item models and loot tables."""
    import shutil
    res = os.path.join(root, "mysticalbees-mod", "res")
    tex, mod, bs = (os.path.join(res, "assets/mysticalbees", p) for p in ("textures/block", "models/block", "blockstates"))
    item, loot = os.path.join(res, "assets/mysticalbees/models/item"), os.path.join(res, "data/mysticalbees/loot_tables/blocks")
    for d in (tex, mod, bs, item, loot): os.makedirs(d, exist_ok=True)
    for n in ["shrine_brass", "shrine_honey_glass", "shrine_dark"] + ["shrine_crystal_" + k for k in SETS] + ["shrine_circle_" + k for k in SETS]:
        shutil.copy(os.path.join(T, n + ".png"), os.path.join(tex, n + ".png"))
    def put(src, name, cutout=False, drop=0):
        m = json.load(open(os.path.join(MB, src + ".json")))
        if drop: m["elements"] = m["elements"][:-drop]
        used = {f["texture"][1:] for e in m["elements"] for f in e["faces"].values()}
        m["textures"] = {k: v.replace("mb:block/", "mysticalbees:block/") for k, v in m["textures"].items() if k in used}
        m["textures"]["particle"] = "minecraft:block/deepslate_tiles"
        out = {"parent": "minecraft:block/block"}
        if cutout: out["render_type"] = "minecraft:cutout"
        out.update(m)
        json.dump(out, open(os.path.join(mod, name + ".json"), "w"), indent=1)
    put("flagstone", "shrine_flagstone"); put("step", "shrine_flagstone_slab")
    top = json.load(open(os.path.join(mod, "shrine_flagstone_slab.json")))
    for e in top["elements"]: e["from"][1] += 8; e["to"][1] += 8
    json.dump(top, open(os.path.join(mod, "shrine_flagstone_slab_top.json"), "w"), indent=1)
    put("shrine_core", "shrine_core_lower", True); put("shrine_core_jar", "shrine_core_upper", True, drop=3)   # the caged bee is drawn live
    put("shrine_pillar_bottom", "shrine_pillar_lower"); put("shrine_pillar_top", "shrine_pillar_upper")
    for k in SETS: put("shrine_crystal_" + k, "shrine_crystal_" + k, True)
    put("shrine_bowl", "honey_bowl")
    J = lambda p, o: json.dump(o, open(p, "w"), indent=2)
    J(os.path.join(bs, "shrine_flagstone.json"), {"variants": {"": {"model": "mysticalbees:block/shrine_flagstone"}}})
    J(os.path.join(bs, "shrine_flagstone_slab.json"), {"variants": {"type=bottom": {"model": "mysticalbees:block/shrine_flagstone_slab"},
                                                                   "type=top": {"model": "mysticalbees:block/shrine_flagstone_slab_top"},
                                                                   "type=double": {"model": "mysticalbees:block/shrine_flagstone"}}})
    for n in ("shrine_core", "shrine_pillar"):
        J(os.path.join(bs, n + ".json"), {"variants": {"half=lower": {"model": f"mysticalbees:block/{n}_lower"},
                                                       "half=upper": {"model": f"mysticalbees:block/{n}_upper"}}})
    J(os.path.join(bs, "shrine_crystal.json"), {"variants": {f"glow={k}": {"model": f"mysticalbees:block/shrine_crystal_{k}"} for k in SETS}})
    J(os.path.join(bs, "honey_bowl.json"), {"variants": {"": {"model": "mysticalbees:block/honey_bowl"}}})
    for n, m in (("shrine_flagstone", "shrine_flagstone"), ("shrine_flagstone_slab", "shrine_flagstone_slab"), ("shrine_core", "shrine_core_lower"),
                 ("shrine_pillar", "shrine_pillar_lower"), ("shrine_crystal", "shrine_crystal_rest"), ("honey_bowl", "honey_bowl")):
        J(os.path.join(item, n + ".json"), {"parent": f"mysticalbees:block/{m}"})
    def drops(n, cond=None, count=None):
        entry = {"type": "minecraft:item", "name": f"mysticalbees:{n}"}
        if count: entry["functions"] = [count]
        pool = {"rolls": 1, "entries": [entry], "conditions": [{"condition": "minecraft:survives_explosion"}]}
        if cond: pool["conditions"].append(cond)
        J(os.path.join(loot, n + ".json"), {"type": "minecraft:block", "pools": [pool]})
    half = lambda n: {"condition": "minecraft:block_state_property", "block": f"mysticalbees:{n}", "properties": {"half": "lower"}}
    for n in ("shrine_flagstone", "shrine_crystal", "honey_bowl"): drops(n)
    for n in ("shrine_core", "shrine_pillar"): drops(n, half(n))
    drops("shrine_flagstone_slab", count={"function": "minecraft:set_count", "count": 2, "add": False,
                                          "conditions": [{"condition": "minecraft:block_state_property", "block": "mysticalbees:shrine_flagstone_slab",
                                                          "properties": {"type": "double"}}]})


if "--write" in sys.argv: write_mod(os.path.join(HERE, "..", "..", ".."))

"""The ritual shrine (rework batch 3): its Ancient Wax texture, its block models and a preview of the whole shrine.

The shrine is a Shrine Core with a Shrine Pillar at each corner, two blocks out on each side. A pillar is two blocks tall
(placed as one, like the Garden Post); the set's own block sits on top of each pillar. Stone parts use vanilla's own stone
brick textures straight from the model (nothing vanilla is copied into the repo); the wax parts use Ancient Wax Block,
vanilla's honeycomb block recoloured to the Ancient Wax amber.

    python3 tools/quality/rework_b3/shrine.py VANILLA_TEXTURES ASSETS_DIR [--write] [--preview OUT.png]
"""
import importlib.util, json, math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location("gp", os.path.join(HERE, "..", "garden_post.py"))
gp = importlib.util.module_from_spec(spec); spec.loader.exec_module(gp)

RAMP = [(104, 60, 24), (132, 82, 32), (160, 106, 42), (186, 130, 56), (208, 154, 74), (228, 180, 100)]

def lum(c): return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]

def wax_block(V):
    src = Image.open(os.path.join(V, "block/honeycomb_block.png")).convert("RGBA")
    px = [src.getpixel((x, y)) for y in range(16) for x in range(16)]
    lo, hi = min(lum(p) for p in px), max(lum(p) for p in px)
    out = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            p = src.getpixel((x, y)); t = (lum(p) - lo) / max(1, hi - lo)
            out.putpixel((x, y), RAMP[min(5, int(t * 6))] + (255,))
    return out

# texture keys in the models
T = {"bricks": "minecraft:block/stone_bricks", "chiseled": "minecraft:block/chiseled_stone_bricks",
     "smooth": "minecraft:block/smooth_stone", "wax": "mysticalbees:block/ancient_wax_block"}

def cube(f, t, side, top=None, bottom=None):
    """An element with every face textured, uv taken from the element's own position (as vanilla's models do)."""
    (x0, y0, z0), (x1, y1, z1) = f, t
    top = top or side; bottom = bottom or top
    uv = {"north": [16 - x1, 16 - y1, 16 - x0, 16 - y0], "south": [x0, 16 - y1, x1, 16 - y0],
          "east": [16 - z1, 16 - y1, 16 - z0, 16 - y0], "west": [z0, 16 - y1, z1, 16 - y0],
          "up": [x0, z0, x1, z1], "down": [x0, 16 - z1, x1, 16 - z0]}
    tex = {"north": side, "south": side, "east": side, "west": side, "up": top, "down": bottom}
    return {"from": list(f), "to": list(t), "faces": {k: {"uv": v, "texture": "#" + tex[k]} for k, v in uv.items()}}

def drips(y, sides=(2, 14)):
    """Small runs of wax hanging under a ledge at height y, two on each side, so the wax reads as poured, not tiled."""
    a, b = sides
    out = []
    for (x0, z0, x1, z1, h) in [(5, a - 1, 6, a, 2), (10, a - 1, 11, a, 1), (5, b, 6, b + 1, 1), (10, b, 11, b + 1, 2),
                                (a - 1, 6, a, 7, 1), (a - 1, 10, a, 11, 2), (b, 6, b + 1, 7, 2), (b, 10, b + 1, 11, 1)]:
        out.append(cube([x0, y - h, z0], [x1, y, z1], "wax"))
    return out

MODELS = {
    # the core: a stone brick plinth with corner posts, an Ancient Wax body, a chiseled cap with wax poured over its rim and
    # a shallow cradle for the Bee Cage
    "shrine_core": [
        cube([0, 0, 0], [16, 3, 16], "bricks", "smooth", "smooth"),
        cube([1, 3, 1], [4, 12, 4], "bricks"), cube([12, 3, 1], [15, 12, 4], "bricks"),
        cube([1, 3, 12], [4, 12, 15], "bricks"), cube([12, 3, 12], [15, 12, 15], "bricks"),
        cube([3, 3, 3], [13, 11, 13], "wax"),
        cube([1, 11, 1], [15, 14, 15], "chiseled", "smooth"),
        cube([2, 14, 2], [14, 15, 4], "wax"), cube([2, 14, 12], [14, 15, 14], "wax"),
        cube([2, 14, 4], [4, 15, 12], "wax"), cube([12, 14, 4], [14, 15, 12], "wax"),
    ] + drips(11, (1, 15)),
    # the pillar's lower block: a wide plinth and the shaft
    "shrine_pillar_bottom": [
        cube([2, 0, 2], [14, 2, 14], "bricks", "smooth", "smooth"),
        cube([3, 2, 3], [13, 4, 13], "bricks", "smooth", "smooth"),
        cube([5, 4, 5], [11, 16, 11], "bricks"),
        cube([4, 12, 4], [12, 14, 12], "chiseled", "smooth"),
    ],
    # the upper block: the shaft, a wax collar, and a wide capital with wax running over its edge, where the set's block rests
    "shrine_pillar_top": [
        cube([5, 0, 5], [11, 10, 11], "bricks"),
        cube([4, 4, 4], [12, 6, 12], "wax"),
        cube([3, 10, 3], [13, 12, 13], "bricks", "smooth", "smooth"),
        cube([2, 12, 2], [14, 16, 14], "chiseled", "smooth"),
        cube([2, 15, 2], [14, 16, 14], "wax"),
    ] + drips(15, (2, 14)),
}

def model_json(name):
    return {"parent": "block/block", "ambientocclusion": True,
            "textures": dict({"particle": T["bricks"]}, **T), "elements": MODELS[name]}

def quads(elements, texmap, dx=0, dy=0, dz=0):
    q = []
    for e in elements:
        lo = np.array(e["from"], float) / 16 + [dx, dy, dz]; hi = np.array(e["to"], float) / 16 + [dx, dy, dz]
        for face, f in e["faces"].items():
            a, b, c = gp.FACES[face]
            pts = [lo + (hi - lo) * np.array(v) for v in (a, b, c)]
            q.append((pts, f["uv"], face, texmap[f["texture"][1:]]))
    return q

def full_block(img, dx, dy, dz):
    e = cube([0, 0, 0], [16, 16, 16], "x")
    return quads([e], {"x": np.asarray(img)}, dx, dy, dz)

def shrine_quads(V, wax, tops=None):
    tm = {"bricks": np.asarray(Image.open(os.path.join(V, "block/stone_bricks.png")).convert("RGBA")),
          "chiseled": np.asarray(Image.open(os.path.join(V, "block/chiseled_stone_bricks.png")).convert("RGBA")),
          "smooth": np.asarray(Image.open(os.path.join(V, "block/smooth_stone.png")).convert("RGBA")),
          "wax": np.asarray(wax)}
    q = quads(MODELS["shrine_core"], tm, 0, 0, 0)
    for i, (px, pz) in enumerate([(-2, -2), (2, -2), (-2, 2), (2, 2)]):
        q += quads(MODELS["shrine_pillar_bottom"], tm, px, 0, pz) + quads(MODELS["shrine_pillar_top"], tm, px, 1, pz)
        if tops: q += full_block(tops[i], px, 2, pz)
    grass = Image.open(os.path.join(V, "block/grass_block_top.png")).convert("RGBA")
    g = np.asarray(grass).copy(); g[..., 0] = (g[..., 0] * 0.49).astype(np.uint8); g[..., 1] = (g[..., 1] * 0.73).astype(np.uint8); g[..., 2] = (g[..., 2] * 0.33).astype(np.uint8)
    for x in range(-3, 4):
        for z in range(-3, 4):
            q += quads([{"from": [0, 15.99, 0], "to": [16, 16, 16], "faces": {"up": {"uv": [0, 0, 16, 16], "texture": "#g"}}}], {"g": g}, x, -1, z)
    return q

def preview(V, wax, out):
    try: font = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 18)
    except Exception: font = ImageFont.load_default()
    tops = [Image.open(os.path.join(V, "block/" + n + ".png")).convert("RGBA") for n in ("packed_ice", "packed_ice", "packed_ice", "packed_ice")]
    big = Image.new("RGBA", (1640, 760), (48, 48, 52, 255)); d = ImageDraw.Draw(big)
    d.text((16, 10), "Ritual shrine: a Shrine Core with a two-block Shrine Pillar at each corner, two blocks out", fill=(235, 235, 235), font=font)
    v1 = gp.render(shrine_quads(V, wax), None, yaw=215, pitch=28, scale=5.4, size=(700, 560), origin=(0.5, 0.9, 0.5), oy=340)
    v2 = gp.render(shrine_quads(V, wax, tops), None, yaw=160, pitch=22, scale=5.4, size=(700, 560), origin=(0.5, 0.9, 0.5), oy=340)
    for i, (im, label) in enumerate([(v1, "as built, before a ritual"), (v2, "with a set's blocks on the pillars (packed ice stands in)")]):
        x = 16 + i * 716
        d.rectangle([x, 44, x + 699, 603], fill=(139, 139, 139)); big.alpha_composite(im, (x, 44))
        d.text((x, 612), label, fill=(220, 220, 220), font=font)
    core = gp.render(quads(MODELS["shrine_core"], {k: v for k, v in [("bricks", np.asarray(Image.open(os.path.join(V, "block/stone_bricks.png")).convert("RGBA"))),
           ("chiseled", np.asarray(Image.open(os.path.join(V, "block/chiseled_stone_bricks.png")).convert("RGBA"))),
           ("smooth", np.asarray(Image.open(os.path.join(V, "block/smooth_stone.png")).convert("RGBA"))), ("wax", np.asarray(wax))]}),
           None, yaw=215, pitch=28, scale=11, size=(190, 260), oy=220)
    d.rectangle([1448, 44, 1637, 303], fill=(139, 139, 139)); big.alpha_composite(core, (1448, 44))
    d.text((1448, 312), "the core, close up", fill=(220, 220, 220), font=font)
    d.rectangle([1448, 350, 1637, 539], fill=(139, 139, 139)); big.alpha_composite(wax.resize((160, 160), Image.NEAREST), (1462, 365))
    d.text((1448, 548), "Ancient Wax Block", fill=(220, 220, 220), font=font)
    d.text((16, 650), "Holding the core shows the outline; the core never places blocks. The Bee Cage sits in the core's cradle.", fill=(220, 220, 220), font=font)
    big.save(out)

if __name__ == "__main__":
    V, A = sys.argv[1], sys.argv[2]
    wax = wax_block(V)
    if "--write" in sys.argv:
        wax.save(os.path.join(A, "textures/block/ancient_wax_block.png"))
        for n in MODELS:
            json.dump(model_json(n), open(os.path.join(A, "models/block", n + ".json"), "w"), indent=1)
    if "--preview" in sys.argv: preview(V, wax, sys.argv[sys.argv.index("--preview") + 1])

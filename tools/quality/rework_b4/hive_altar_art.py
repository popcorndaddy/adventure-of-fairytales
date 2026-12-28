"""Batch 4: the Hive Altar's and Hive Pedestal's new look, and the Awakened Hive Altar's (rework plan, section H: "wood and
stone with small wax touches, shaped after Pastel's altars"). Built from vanilla's own textures: stone bricks, polished
andesite, stripped spruce and spruce planks, honeycomb blocks as the wax; the Awakened tier in deepslate tiles, dark oak,
gold and glowing honey. Usage: python3 hive_altar_art.py VANILLA_TEXTURES OUT_DIR"""
import json, math, os, sys
import numpy as np
from PIL import Image, ImageDraw

V, OUT = sys.argv[1], sys.argv[2]
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "..", "..", "industry_art", "zview"))
import zview as Z  # noqa: E402
ROOT = os.path.join(HERE, "..", "..", "..")
MB = os.path.join(OUT, "models"); os.makedirs(MB, exist_ok=True)
MBTEX = os.path.join(ROOT, "mysticalbees-mod/res/assets/mysticalbees/textures")

def face(tex, uv): return {"texture": "#" + tex, "uv": uv}
def el(f, t, tex, top=None, uv=None, top_uv=None):
    (x0, y0, z0), (x1, y1, z1) = f, t; top = top or tex
    if uv:   # one texture region on every side (a candle's wax, as vanilla's candle model maps it)
        return {"from": list(f), "to": list(t), "faces": {k: face(top if k in ("up", "down") else tex, top_uv if k in ("up", "down") else uv)
                                                          for k in ("north", "south", "east", "west", "up", "down")}}
    fs = {"north": face(tex, [16 - x1, 16 - y1, 16 - x0, 16 - y0]), "south": face(tex, [x0, 16 - y1, x1, 16 - y0]),
          "east": face(tex, [16 - z1, 16 - y1, 16 - z0, 16 - y0]), "west": face(tex, [z0, 16 - y1, z1, 16 - y0]),
          "up": face(top, [x0, z0, x1, z1]), "down": face(top, [x0, 16 - z1, x1, 16 - z0])}
    return {"from": list(f), "to": list(t), "faces": fs}
def model(name, els, tex): json.dump({"textures": tex, "elements": els}, open(os.path.join(MB, name + ".json"), "w"), indent=1)

TIERS = {
    "hive": {"base": "minecraft:block/stone_bricks", "cap": "minecraft:block/polished_andesite", "post": "minecraft:block/chiseled_stone_bricks",
             "wood": "minecraft:block/stripped_spruce_log", "plank": "minecraft:block/spruce_planks", "wax": "minecraft:block/honeycomb_block",
             "inlay": "minecraft:block/honeycomb_block"},
    "awakened": {"base": "minecraft:block/deepslate_tiles", "cap": "minecraft:block/polished_deepslate", "post": "minecraft:block/chiseled_deepslate",
                 "wood": "minecraft:block/stripped_dark_oak_log", "plank": "minecraft:block/dark_oak_planks", "wax": "minecraft:block/gold_block",
                 "inlay": "mysticalbees:block/shrine_honey_glass"},
}

for tier in TIERS:
    aw = tier == "awakened"
    # the altar, 24 pixels tall and shaped like Pastel's: a wide foot, a stepped waist of wood between carved stone posts,
    # a flared top with wax dripping from under its rim, a sunken honeycomb inlay and a wax candle on each corner
    altar = [el([0, 0, 0], [16, 2, 16], "base", "cap"), el([1, 2, 1], [15, 3, 15], "cap"), el([2, 3, 2], [14, 4, 14], "post", "cap"),
             el([4, 4, 4], [12, 12, 12], "wood", "plank"), el([3.5, 7, 3.5], [12.5, 8, 12.5], "wax"),
             el([2, 12, 2], [14, 13, 14], "cap"), el([0.5, 13, 0.5], [15.5, 15, 15.5], "plank"), el([1, 15, 1], [15, 16, 15], "cap"),
             el([4, 16, 4], [12, 16.25, 12], "inlay")]
    for (x, z) in ((2.5, 2.5), (11.5, 2.5), (2.5, 11.5), (11.5, 11.5)): altar.append(el([x, 4, z], [x + 2, 12, z + 2], "post", "cap"))
    for (x, z) in ((0, 0), (13, 0), (0, 13), (13, 13)):      # raised stone corner caps, each with a candle
        altar.append(el([x, 15, z], [x + 3, 17, z + 3], "post", "cap"))
        top = 21 if aw else 20
        altar.append(el([x + 0.5, 17, z + 0.5], [x + 2.5, top, z + 2.5], "candle", uv=[0, 8, 2, 8 + top - 17], top_uv=[0, 6, 2, 8]))
        altar.append(el([x + 1.25, top, z + 1.25], [x + 1.75, top + 1, z + 1.75], "candle", uv=[0, 5, 1, 6], top_uv=[0, 5, 1, 6]))   # the wick
    for (x, z, h) in ((4, 0.4, 2), (9, 0.4, 3), (12, 0.4, 1.5), (3, 15.1, 2.5), (8, 15.1, 1.5), (11, 15.1, 2),
                      (0.4, 5, 3), (0.4, 10, 1.5), (15.1, 4, 2), (15.1, 9, 3)):   # wax dripping from under the rim
        x0, z0 = x, z
        altar.append(el([x0, 13 - h, z0], [x0 + (1 if x0 not in (0.4, 15.1) else 0.5), 13, z0 + (1 if z0 not in (0.4, 15.1) else 0.5)], "wax"))
    if aw:   # the Awakened tier's crown: gold prongs over the inlay holding a glowing honey crystal
        for (x, z) in ((5, 5), (10, 5), (5, 10), (10, 10)): altar.append(el([x, 16, z], [x + 1, 19, z + 1], "wax"))
        altar += [el([6, 18.5, 6], [10, 19.5, 10], "wax"), el([6.5, 19.5, 6.5], [9.5, 23, 9.5], "inlay"), el([7, 23, 7], [9, 24.5, 9], "inlay")]
    altar = [e for e in altar if e["from"] != e["to"] and not (e["from"][0] == e["to"][0])]
    tex = dict(TIERS[tier], candle="minecraft:block/" + ("yellow_candle" if not aw else "white_candle"), )
    model(f"{tier}_altar", altar, tex)
    # the pedestal, 20 pixels tall: a stepped foot, a slim wooden shaft in wax rings, a flared stone dish dripping wax
    ped = [el([2, 0, 2], [14, 2, 14], "base", "cap"), el([3, 2, 3], [13, 3, 13], "cap"), el([4.5, 3, 4.5], [11.5, 5, 11.5], "post", "cap"),
           el([6, 5, 6], [10, 14, 10], "wood", "plank"), el([5.5, 7, 5.5], [10.5, 8, 10.5], "wax"), el([5.5, 11, 5.5], [10.5, 12, 10.5], "wax"),
           el([4.5, 14, 4.5], [11.5, 15, 11.5], "cap"), el([2.5, 15, 2.5], [13.5, 17, 13.5], "plank"), el([3, 17, 3], [13, 18, 13], "cap"),
           el([5, 18, 5], [11, 18.25, 11], "inlay")]
    for (x, z, h) in ((4, 2.1, 1.5), (9, 2.1, 2.5), (3, 13.4, 2), (10, 13.4, 1.5), (2.1, 6, 2), (13.4, 8, 2.5)):
        x, z = (x, 2.5) if z == 2.1 else (x, 13) if z == 13.4 else (2.5, z) if x == 2.1 else (13, z)
        ped.append(el([x, 15 - h, z], [x + (1 if z in (2.5, 13) else 0.5), 15, z + (0.5 if z in (2.5, 13) else 1)], "wax"))
    model(f"{tier}_pedestal", ped, tex)
model("floor", [el([0, 0, 0], [16, 16, 16], "s", "t")], {"s": "minecraft:block/stone_bricks", "t": "minecraft:block/stone_bricks"})
model("grass", [{"from": [0, 15.9, 0], "to": [16, 16, 16], "faces": {"up": {"texture": "#g", "uv": [0, 0, 16, 16]}}}], {"g": "minecraft:block/moss_block"})
model("ma_pedestal", [el([4, 0, 4], [12, 2, 12], "s"), el([5, 2, 5], [11, 11, 11], "s"), el([3, 11, 3], [13, 13, 13], "s")], {"s": "minecraft:block/smooth_stone"})

PEDS = [(3, 0), (0, 3), (-3, 0), (0, -3), (2, 2), (2, -2), (-2, 2), (-2, -2)]
def scene(tier, size=(820, 600), scale=7.2, items=True):
    S = Z.Scene({"mysticalbees": MBTEX, "minecraft": V}, scale=scale, size=size, centre=(8, 6, 8), yaw=24, pitch=32)
    def put(name, bx, by, bz): S.model(os.path.join(MB, name + ".json"), MB, move=Z.shift(bx * 16, by * 16, bz * 16))
    for x in range(-4, 5):
        for z in range(-4, 5): put("grass", x, -1, z)
    put(f"{tier}_altar", 0, 0, 0)
    for (x, z) in PEDS: put(f"{tier}_pedestal", x, 0, z)
    return S

def closeup(tier):
    out = []
    for name in (f"{tier}_altar", f"{tier}_pedestal"):
        S = Z.Scene({"mysticalbees": MBTEX, "minecraft": V}, scale=12, size=(300, 320), centre=(8, 11, 8), yaw=30, pitch=26)
        S.model(os.path.join(MB, name + ".json"), MB); out.append(S.image((46, 50, 58)))
    return out

if __name__ == "__main__":
    W = 1640; sheet = Image.new("RGB", (W, 600 + 330 + 40), (32, 35, 42)); d = ImageDraw.Draw(sheet)
    for i, tier in enumerate(TIERS):
        sheet.paste(scene(tier).image((150, 182, 220)), (i * 820, 30))
        for j, im in enumerate(closeup(tier)): sheet.paste(im, (i * 820 + 60 + j * 360, 640))
        d.text((i * 820 + 12, 8), ("Hive Altar with its 8 Hive Pedestals" if tier == "hive" else "Awakened Hive Altar with its 8 pedestals"), fill=(235, 235, 235))
    sheet.save(os.path.join(OUT, "hive_altar_look.png")); print("ok")

def hex_texture():
    """The hex cell the upgrade etches over the ground: a soft honey-gold hexagon outline with a faint fill, 32 by 32."""
    W = 32; im = Image.new("RGBA", (W, W), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    pts = [(W / 2 + (W / 2 - 1) * math.cos(math.radians(60 * k)), W / 2 + (W / 2 - 1) * math.sin(math.radians(60 * k))) for k in range(6)]
    d.polygon(pts, fill=(255, 190, 60, 46))
    inner = [(W / 2 + (W / 2 - 3) * math.cos(math.radians(60 * k)), W / 2 + (W / 2 - 3) * math.sin(math.radians(60 * k))) for k in range(6)]
    d.line(pts + [pts[0]], fill=(255, 214, 96, 255), width=2); d.line(inner + [inner[0]], fill=(255, 170, 40, 120), width=1)
    return im

def write_mod():
    """The approved Hive Altar, Hive Pedestal and their Awakened tier (owner, 27 Dec: "Looks right") into the mod, with the
    hex cell texture."""
    res = os.path.join(ROOT, "mysticalbees-mod/res/assets/mysticalbees")
    for src, name in (("hive_altar", "hive_altar"), ("hive_pedestal", "hive_pedestal"),
                      ("awakened_altar", "awakened_hive_altar"), ("awakened_pedestal", "awakened_hive_pedestal")):
        m = json.load(open(os.path.join(MB, src + ".json")))
        m["textures"]["particle"] = m["textures"]["wood"]
        out = {"parent": "minecraft:block/block", "render_type": "minecraft:cutout"}; out.update(m)
        json.dump(out, open(os.path.join(res, "models/block", name + ".json"), "w"), indent=1)
        json.dump({"variants": {f"forming={v}": {"model": f"mysticalbees:block/{name}"} for v in ("false", "true")}},
                  open(os.path.join(res, "blockstates", name + ".json"), "w"), indent=2)
        json.dump({"parent": f"mysticalbees:block/{name}"}, open(os.path.join(res, "models/item", name + ".json"), "w"), indent=1)
    hex_texture().save(os.path.join(res, "textures/block/hive_altar_hex.png"))

if "--write" in sys.argv: write_mod(); print("written")

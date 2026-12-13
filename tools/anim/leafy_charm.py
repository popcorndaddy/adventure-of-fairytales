"""Leafy wears his Sorting Charm: a leather cord from his neck to a gold-framed pendant with the charm's green gem.
Bones (children of body): charm_cord_l, charm_cord_r (the cord), charm (where the pendant hangs from; animations move
it, e.g. when he puts it on), charm_swing (the pendant itself, which his model code swings and keeps hanging down).
Adds the charm's colours as single-texel swatches at the free corner (x250-255, rows 33-39) of all his tier textures.
Re-runnable.   python3 tools/anim/leafy_charm.py [--write]   -> /tmp/leafy_charm.png"""
import json, sys, glob
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parent))
import anim

GEO = anim.RES / "geo/leafy_traveler.geo.json"
COL = {"gold_dark": (110, 70, 14), "gold": (168, 116, 26), "gold_light": (227, 179, 60), "gold_shine": (255, 236, 150),
       "gem_dark": (30, 78, 26), "gem": (47, 107, 34), "gem_light": (94, 168, 58), "gem_shine": (198, 240, 138),
       "cord": (98, 52, 28), "cord_light": (146, 86, 52)}
SW = {}
for i, k in enumerate(COL):
    SW[k] = (250 + (i % 3) * 2, 33 + (i // 3) * 2)          # one texel each, a texel apart so nothing bleeds
BONES = ("charm_cord_l", "charm_cord_r", "charm", "charm_swing")


def c(x0, y0, z0, x1, y1, z1, col):
    u, v = SW[col]; f = {"uv": [u, v], "uv_size": [1, 1]}
    return {"origin": [round(x0, 3), round(y0, 3), round(z0, 3)], "size": [round(x1 - x0, 3), round(y1 - y0, 3), round(z1 - z0, 3)],
            "uv": {k: dict(f) for k in ("north", "south", "east", "west", "up", "down")}}


def build():
    data = json.load(open(GEO)); g = data["minecraft:geometry"][0]
    g["bones"] = [b for b in g["bones"] if b["name"] not in BONES]
    # the cord: from his neck, at the top of each strap, down to the pendant's bail (front of the chest is z -2.7)
    for side, sx in (("l", -1), ("r", 1)):
        g["bones"].append({"name": f"charm_cord_{side}", "parent": "body", "pivot": [sx * 1.75, 12.85, -2.9],
                           "rotation": [0, 0, sx * 44],
                           "cubes": [c(sx * 1.75 - 0.2, 10.5, -3.0, sx * 1.75 + 0.2, 12.85, -2.75, "cord_light")]})
    # where the pendant hangs from: its bail, just below where the cord meets
    g["bones"].append({"name": "charm", "parent": "body", "pivot": [0, 11.25, -2.95], "cubes": []})
    P = []
    P += [c(-0.25, 10.95, -3.05, 0.25, 11.45, -2.8, "gold_light")]                  # bail
    P += [c(-1.0, 8.65, -3.05, 1.0, 11.0, -2.75, "gold")]                           # frame
    P += [c(-1.0, 10.75, -3.1, 1.0, 11.0, -2.8, "gold_light"),                       # lit top edge
          c(-1.0, 8.65, -3.1, 1.0, 8.9, -2.8, "gold_dark"),                          # shaded bottom edge
          c(0.75, 8.65, -3.1, 1.0, 11.0, -2.8, "gold_dark")]                         # shaded right edge
    P += [c(-0.65, 9.05, -3.2, 0.65, 10.6, -3.05, "gem"),                            # the gem, raised from the frame
          c(-0.65, 9.05, -3.22, 0.65, 9.35, -3.05, "gem_dark"),
          c(0.35, 9.05, -3.22, 0.65, 10.6, -3.05, "gem_dark"),
          c(-0.65, 10.0, -3.24, 0.05, 10.6, -3.05, "gem_light"),
          c(-0.5, 10.2, -3.27, -0.15, 10.5, -3.05, "gem_shine"),
          c(-0.85, 10.8, -3.14, -0.6, 10.95, -3.08, "gold_shine")]                   # a glint on the frame
    g["bones"].append({"name": "charm_swing", "parent": "charm", "pivot": [0, 11.25, -2.95], "cubes": P})
    return data


def paint_swatches(write):
    from PIL import Image
    for f in sorted(glob.glob(str(anim.RES / "textures/entity/leafy_traveler*.png"))):
        im = Image.open(f).convert("RGBA")
        for k, (x, y) in SW.items(): im.putpixel((x, y), COL[k] + (255,))
        if write: im.save(f)
        else: im.save("/tmp/" + Path(f).name)


def preview(data, out="/tmp/leafy_charm.png"):
    import geo_render
    from PIL import Image, ImageDraw
    tmp = Path("/tmp/leafy_charm.geo.json"); json.dump(data, open(tmp, "w"))
    tex = Path("/tmp/leafy_traveler.png")
    hide = anim.face_hide("leafy_traveler", "") + ["scared_face", "pack_peek"]
    shots = [(0, 0, 26, (0, 10)), (35, -10, 26, (0, 10)), (90, 0, 26, (0, 10)), (20, -15, 80, (0, 10.2))]
    sheet = Image.new("RGBA", (380 * len(shots), 500), (236, 232, 222, 255))
    for i, (yw, pt, sc, cen) in enumerate(shots):
        im = geo_render.render(tmp, tex, size=(380, 500), yaw=yw, pitch=pt, scale=sc, center=cen, hide=hide)
        sheet.alpha_composite(im, (i * 380, 0))
    sheet.save(out); return out


if __name__ == "__main__":
    w = "--write" in sys.argv
    paint_swatches(w)
    data = build()
    if w:
        json.dump(data, open(GEO, "w"), indent=1); print("written")
        from shutil import copy; copy(anim.RES / "textures/entity/leafy_traveler.png", "/tmp/leafy_traveler.png")
    print(preview(data))

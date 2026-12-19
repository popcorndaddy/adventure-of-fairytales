"""Mystical Bees: the shared bee model and the Meadow Bee's texture, drawn by hand as pixel grids (one character per
texel), then packed into a 64x64 texture with per-face UVs and rendered beside vanilla's bee for review.

    python3 tools/quality/meadow_bee_art.py            # writes the geo, the texture and the previews

Model (one for every species, told apart by colour; bible decision 2): a small head, a fuzzy thorax and a round
striped abdomen, so it reads as a bee from any side; curled antennae; one pair of wings; six legs, the back pair with a
pollen basket that species without one leave transparent. Units are model pixels; -z is the front.

Each face grid is read as seen from outside the bee with the texture's top toward +y (for up: toward the front; for
down: toward the back). Side grids are written front-to-back and flipped for the face whose texture runs the other way.
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools/creature_book"))
import geo_render  # noqa: E402

RES = ROOT / "mysticalbees-mod/res/assets/mysticalbees"
GEO = RES / "geo/mystical_bee.geo.json"
TEX = RES / "textures/entity/bee/meadow_bee.png"
PREVIEW = Path("/mnt/project-files/aof-previews/mystical-bees")

# ---------------------------------------------------------------- palette (hue-shifted ramps, darkest = outline)
PAL = {
    # honey-gold abdomen
    "H": "#f7da6b", "L": "#ebbe45", "M": "#d59a2b", "S": "#a86a1e", "D": "#74441a",
    # brown stripes
    "b": "#7a4a22", "n": "#5a3417", "k": "#3f2311",
    # pollen-dusted fuzz on the thorax
    "w": "#fff2be", "f": "#f2d98c", "s": "#d9b35f", "d": "#a9823f",
    # head
    "h": "#8f5f2e", "m": "#704524", "x": "#4e2f17",
    # eyes: deep navy, teal, white glint
    "e": "#1d1b2b", "i": "#23495a", "g": "#e9f7ff",
    # pollen basket
    "P": "#f5a623", "p": "#e08a12", "q": "#b5650d",
    # wings (see-through in game)
    "W": "#e6f4ffa0", "v": "#bfd7e8d2",
    ".": None,
}


def rgba(c):
    if c is None: return (0, 0, 0, 0)
    c = c.lstrip("#")
    a = int(c[6:8], 16) if len(c) == 8 else 255
    return (int(c[0:2], 16), int(c[2:4], 16), int(c[4:6], 16), a)


def g(*rows):
    return [list(r.replace(" ", "")) for r in rows]


def flip(grid):
    return [list(reversed(r)) for r in grid]


def fill(w, h, ch):
    return [[ch] * w for _ in range(h)]


# ---------------------------------------------------------------- the faces, by hand
# Abdomen 7 wide x 7 tall x 6 long. Side: columns front -> back, rows top -> bottom.
AB_SIDE = g("H H b H b H",
            "L L n L n L",
            "L M n M n L",
            "M M n M n M",
            "M M n M n S",
            "S S k S k S",
            "D D k D k D")
AB_UP = g("L H H H H H L",     # front row first
          "L H H H H H L",
          "n b b b b b n",
          "L H H H H H L",
          "n b b b b b n",
          "M L L L L L M")
AB_DOWN = g("D S S S S S D",   # back row first
            "k k k k k k k",
            "D S S S S S D",
            "k k k k k k k",
            "D S M M M S D",
            "D S M M M S D")
AB_FRONT = g("L L L L L L L",
             "L M M M M M L",
             "L M M M M M L",
             "M M M M M M M",
             "M M M M M M S",
             "S M M M M S S",
             "D D D D D D D")
AB_BACK = g("L L L L L L L",
            "L n n n n n L",
            "M n M M M n M",
            "M n M M M n M",
            "M n M M M n S",
            "S n n n n n S",
            "D D D D D D D")
# Tail 5 x 5 x 1: the rounded end of the abdomen
TAIL_BACK = g("n L L L n",
              "L M M M L",
              "L M M M L",
              "S M M M S",
              "D S S S D")
TAIL_SIDE = g("L", "M", "M", "S", "D")
TAIL_UP = g("L H H H L")
TAIL_DOWN = g("D S S S D")
# Stinger 1 x 1 x 2
ST_SIDE = g("k x")          # front -> back
ST_UPDN = g("k", "x")       # up: front row first
ST_END = g("x")

# Thorax 6 wide x 6 tall x 3 long: soft fuzz, lit from above
TH_SIDE = g("f w w",
            "w f w",
            "f f f",
            "f s f",
            "s f s",
            "d s d")
TH_UP = g("f w w w w f",
          "w f w w f w",
          "f w f f w f")
TH_DOWN = g("d s d d s d",
            "s d s s d s",
            "d s s s s d")
TH_FRONT = g("f w w w w f",
             "w f f f f w",
             "f f f f f f",
             "f s f f s f",
             "s f s s f s",
             "d d d d d d")

# Head 5 wide x 5 tall x 3 long: big friendly eyes
HD_FRONT = g("h h h h h",
             "e g h g e",
             "i e m e i",
             "m f f f m",
             "x m s m x")
HD_SIDE = g("e h h",       # front column first: the eye wraps round the side
            "i m m",
            "m m m",
            "m m x",
            "x x x")
HD_UP = g("h h h h h",
          "h h h h h",
          "m h h h m")
HD_DOWN = g("x x x x x",
            "x m m m x",
            "x x x x x")
HD_BACK = fill(5, 5, "m")

# Antenna: stalk 1 x 3 x 1, curled tip 1 x 1 x 2 pointing forward
AN_STALK = g("x", "x", "m")
AN_TIP_SIDE = g("m x")     # front -> back
AN_TIP_UPDN = g("m", "x")
AN_TIP_END = g("m")

# Legs 1 x 3 x 1; pollen basket 1 x 2 x 2 on the outside of each back leg
LEG = g("n", "k", "k")
BASKET_SIDE = g("P p", "p q")
BASKET_EDGE = g("p", "q")
BASKET_UPDN = g("p p")

# Wing 7 across x 5 front-to-back, flat
WING = g(". v v v v v .",
         "v W W W W W v",
         "v W v W W W v",
         "v W W v W W v",
         ". v v v v v .")


def box(n, s, e, w, u, d):
    return {"north": n, "south": s, "east": e, "west": w, "up": u, "down": d}


def side_faces(side_front_to_back):
    """East's texture runs back -> front, west's front -> back (geo_render's face corners)."""
    return flip(side_front_to_back), side_front_to_back


# ---------------------------------------------------------------- the model
def cube(origin, size, faces):
    return {"origin": origin, "size": size, "faces": faces}


def model():
    ab_e, ab_w = side_faces(AB_SIDE)
    th_e, th_w = side_faces(TH_SIDE)
    hd_e, hd_w = side_faces(HD_SIDE)
    st_e, st_w = side_faces(ST_SIDE)
    tl_e, tl_w = side_faces(TAIL_SIDE)
    an_e, an_w = side_faces(AN_TIP_SIDE)
    bk_e, bk_w = side_faces(BASKET_SIDE)
    leg = lambda: box(LEG, LEG, LEG, LEG, g("n"), g("k"))
    bones = [
        {"name": "root", "pivot": [0, 0, 0]},
        {"name": "body", "parent": "root", "pivot": [0, 5.5, 0], "cubes": [
            cube([-3.5, 2, 0], [7, 7, 6], box(AB_FRONT, AB_BACK, ab_e, ab_w, AB_UP, AB_DOWN)),
            cube([-2.5, 3, 6], [5, 5, 1], box(fill(5, 5, "M"), TAIL_BACK, tl_e, tl_w, TAIL_UP, TAIL_DOWN)),
        ]},
        {"name": "stinger", "parent": "body", "pivot": [0, 4.5, 7], "cubes": [
            cube([-0.5, 4, 7], [1, 1, 2], box(ST_END, ST_END, st_e, st_w, ST_UPDN, flip(ST_UPDN)[::-1])),
        ]},
        {"name": "thorax", "parent": "body", "pivot": [0, 5.5, -1.5], "cubes": [
            cube([-3, 2.5, -3], [6, 6, 3], box(TH_FRONT, fill(6, 6, "f"), th_e, th_w, TH_UP, TH_DOWN)),
        ]},
        {"name": "head", "parent": "thorax", "pivot": [0, 5.5, -3], "cubes": [
            cube([-2.5, 3, -6], [5, 5, 3], box(HD_FRONT, HD_BACK, hd_e, hd_w, HD_UP, HD_DOWN)),
        ]},
    ]
    for side, sx in (("left", 1), ("right", -1)):
        x0 = 1 if sx > 0 else -2           # stalk column
        bones.append({"name": f"antenna_{side}", "parent": "head", "pivot": [x0 + 0.5, 8, -4.5], "cubes": [
            cube([x0, 8, -5], [1, 3, 1], box(AN_STALK, AN_STALK, AN_STALK, AN_STALK, g("x"), g("m"))),
            cube([x0, 10, -7], [1, 1, 2], box(AN_TIP_END, AN_TIP_END, an_e, an_w, AN_TIP_UPDN, AN_TIP_UPDN[::-1])),
        ]})
        wx = 0.5 if sx > 0 else -7.5
        bones.append({"name": f"wing_{side}", "parent": "thorax", "pivot": [sx * 0.5, 8.5, -2], "cubes": [
            cube([wx, 8.5, -2], [7, 0, 5], box(None, None, None, None, WING if sx > 0 else flip(WING),
                                                (WING if sx > 0 else flip(WING))[::-1])),
        ]})
        lx = 1.5 if sx > 0 else -2.5
        for i, (z, parent) in enumerate(((-2.5, "thorax"), (-1, "thorax"), (1.5, "body"))):
            pos = ("front", "middle", "back")[i]
            cubes = [cube([lx, -0.5 + 2.5 - 2.5, z], [1, 3, 1], leg())]
            cubes[0]["origin"] = [lx, 0, z]
            if pos == "back":
                bx = lx + sx * 1
                cubes.append(cube([bx if sx > 0 else bx, 0, z - 0.5], [1, 2, 2],
                                  box(BASKET_EDGE, BASKET_EDGE, bk_e if sx < 0 else fill(2, 2, "p"),
                                      bk_w if sx > 0 else fill(2, 2, "p"), BASKET_UPDN, BASKET_UPDN)))
            bones.append({"name": f"leg_{pos}_{side}", "parent": parent, "pivot": [lx + 0.5, 3, z + 0.5],
                          "cubes": cubes})
    return bones


# ---------------------------------------------------------------- pack faces into a 64 x 64 texture
def pack(bones, size=64):
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    x = y = row_h = 0
    seen = {}
    for b in bones:
        for c in b.get("cubes", []):
            uv = {}
            for face, grid in c["faces"].items():
                if grid is None:
                    continue
                key = json.dumps(grid)
                if key in seen:
                    uv[face] = seen[key]; continue
                h, w = len(grid), len(grid[0])
                if x + w > size: x, y, row_h = 0, y + row_h + 1, 0
                for r, line in enumerate(grid):
                    for col, ch in enumerate(line):
                        img.putpixel((x + col, y + r), rgba(PAL[ch]))
                seen[key] = uv[face] = {"uv": [x, y], "uv_size": [w, h]}
                x += w + 1; row_h = max(row_h, h)
            c["uv"] = uv
            del c["faces"]
    assert y + row_h <= size, "texture overflow"
    return img


def write():
    bones = model()
    tex = pack(bones)
    geo = {"format_version": "1.12.0", "minecraft:geometry": [{
        "description": {"identifier": "geometry.mystical_bee", "texture_width": 64, "texture_height": 64,
                        "visible_bounds_width": 2, "visible_bounds_height": 1.5, "visible_bounds_offset": [0, 0.5, 0]},
        "bones": bones}]}
    GEO.parent.mkdir(parents=True, exist_ok=True); TEX.parent.mkdir(parents=True, exist_ok=True)
    json.dump(geo, open(GEO, "w"), indent=1)
    tex.save(TEX)
    return GEO, TEX


# ---------------------------------------------------------------- vanilla's bee, for comparison
def vanilla_geo(path):
    def boxuv(u, v, w, h, d):
        return {"up": {"uv": [u + d, v], "uv_size": [w, d]}, "down": {"uv": [u + d + w, v], "uv_size": [w, d]},
                "east": {"uv": [u, v + d], "uv_size": [d, h]}, "north": {"uv": [u + d, v + d], "uv_size": [w, h]},
                "west": {"uv": [u + d + w, v + d], "uv_size": [d, h]}, "south": {"uv": [u + 2 * d + w, v + d], "uv_size": [w, h]}}
    bones = [{"name": "body", "pivot": [0, 5, 0], "cubes": [
        {"origin": [-3.5, 2, -5], "size": [7, 7, 10], "uv": boxuv(0, 0, 7, 7, 10)},
        {"origin": [1.5, 9, -5], "size": [1, 2, 3], "uv": boxuv(2, 0, 1, 2, 3)},
        {"origin": [-2.5, 9, -5], "size": [1, 2, 3], "uv": boxuv(2, 3, 1, 2, 3)},
        {"origin": [0, 1 + 4, 5], "size": [0, 1, 2], "uv": boxuv(26, 7, 0, 1, 2)}]},
        {"name": "wings", "pivot": [0, 9, 0], "cubes": [
            {"origin": [-9, 9, -3], "size": [9, 0, 6], "uv": boxuv(0, 18, 9, 0, 6)},
            {"origin": [0, 9, -3], "size": [9, 0, 6], "uv": boxuv(0, 18, 9, 0, 6)}]},
        {"name": "legs", "pivot": [0, 2, 0], "cubes": [
            {"origin": [-3.5, 0, -2 + dz], "size": [7, 2, 0], "uv": boxuv(26, 1 + 2 * i, 7, 2, 0)}
            for i, dz in enumerate((0, 2, 4))]}]
    json.dump({"format_version": "1.12.0", "minecraft:geometry": [{
        "description": {"identifier": "geometry.vanilla_bee", "texture_width": 64, "texture_height": 64}, "bones": bones}]},
        open(path, "w"))


def previews(geo, tex, out_dir=PREVIEW, tag="v1"):
    out_dir.mkdir(parents=True, exist_ok=True)
    vgeo = Path("/tmp/vanilla_bee.geo.json"); vanilla_geo(vgeo)
    vtex = Path("/home/user/ref/mcassets/assets/minecraft/textures/entity/bee/bee.png")
    gray = (139, 139, 139, 255)
    angles = [(28, -14), (90, -5), (180, -14), (-28, -60)]
    # big sheet: our bee from four sides, vanilla's from the first, 12 screen pixels per model pixel
    S = 12
    tiles = [geo_render.render(geo, tex, size=(260, 220), yaw=a, pitch=p, scale=S, center=(0, 6)) for a, p in angles]
    vt = geo_render.render(vgeo, vtex, size=(260, 220), yaw=28, pitch=-14, scale=S, center=(0, 6)) if vtex.exists() else None
    W = 260 * (len(tiles) + 1) + 20 * len(tiles); sheet = Image.new("RGBA", (W, 260), gray)
    xx = 0
    for t in tiles + ([vt] if vt else []):
        im = t if isinstance(t, Image.Image) else Image.fromarray(t)
        sheet.alpha_composite(im.convert("RGBA"), (xx, 20)); xx += 280
    sheet.save(out_dir / f"meadow_bee_{tag}.png")
    # true size: about how big a bee is on screen a few blocks away (2 screen pixels per model pixel), beside vanilla
    small = Image.new("RGBA", (200, 70), gray)
    a = geo_render.render(geo, tex, size=(90, 60), yaw=28, pitch=-14, scale=2.2, center=(0, 6))
    small.alpha_composite((a if isinstance(a, Image.Image) else Image.fromarray(a)).convert("RGBA"), (5, 5))
    if vt is not None:
        b = geo_render.render(vgeo, vtex, size=(90, 60), yaw=28, pitch=-14, scale=2.2, center=(0, 6))
        small.alpha_composite((b if isinstance(b, Image.Image) else Image.fromarray(b)).convert("RGBA"), (105, 5))
    small.resize((800, 280), Image.NEAREST).save(out_dir / f"meadow_bee_{tag}_true_size.png")
    tex_big = Image.open(tex).resize((512, 512), Image.NEAREST)
    bg = Image.new("RGBA", tex_big.size, gray); bg.alpha_composite(tex_big); bg.save(out_dir / f"meadow_bee_{tag}_texture.png")
    return out_dir / f"meadow_bee_{tag}.png"


if __name__ == "__main__":
    geo, tex = write()
    print(previews(geo, tex))

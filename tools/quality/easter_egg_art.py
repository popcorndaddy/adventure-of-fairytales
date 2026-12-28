"""Accessories for the rare easter egg bees (owner, 20 Dec): Thor (Thunder Bee), Jack Frost (Frost Bee) and the May
Queen (Bloom Bee). Each accessory is a few small boxes drawn over Productive Bees' own bee model by an extra layer, so
the bee underneath stays Productive Bees' own; this script draws their textures as hand-placed pixel grids and
previews them on the bee.

Thor is "a generic Norse look, nothing from films or comics": a winged steel helmet with a gold ridge, a red cape and
a tiny hammer carried under the front legs.

    python3 tools/quality/easter_egg_art.py           # preview sheet
    python3 tools/quality/easter_egg_art.py --write   # writes the accessory textures, after approval

Model space is the bee's bone frame: the body box runs x -3.5..3.5, y -4..3 (top is y -4), z -5..5 (front is z -5).
Each accessory texture is 64x64 and holds only accessory pixels, at v 26 and below (the bee's own layout ends at 24).
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import meadow_bee_art as m  # noqa: E402

TEX = m.ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/entity/bee"

PAL = {
    # steel (light to edge), gold trim
    "S": "#e3e8ee", "s": "#b4bcc7", "t": "#8a93a0", "M": "#5c6470", "G": "#f2c94c", "g": "#b8860f",
    # helmet wings
    "w": "#ffffff", "W": "#d9e0e8", "x": "#a9b4c2",
    # cape
    "R": "#d63c33", "r": "#a52b26", "q": "#701c1b",
    # hammer handle and grip
    "b": "#8a5a32", "B": "#6b4423", "l": "#3a2414",
    # Jack Frost's scarf stripes, lit and in shadow
    "i": "#f4f8ff", "%": "#c9d3e6",
    # May Queen's crown: leaves, pink, white and yellow flowers
    "L": "#7cc261", "k": "#4f8f3f", "F": "#f48fb1", "P": "#fffaf2", "Y": "#ffd84d",
    ".": None,
}


def g(*rows):
    return [list(r) for r in rows]


# Each accessory: (x, y, z, w, h, d, u, v, faces). Faces are grids keyed north/south/east/west/up/down; side, top and
# bottom grids run front to back like meadow_bee_art's grids.
THOR = [
    # helmet: a steel cap over the front of the body, gold ridge down the middle
    (-4, -5, -5.5, 8, 2, 4, 0, 26, {
        "up": g("sSSGGSSs", "sSSGgSSs", "sSsGgsSs", "tssGgsst"),
        "north": g("MsSGGSsM", "MttggttM"),
        "south": g("tssggsst", "MMMMMMMM"),
        "east": g("sSst", "tttM"), "west": g("sSst", "tttM"),
        "down": g("MMMMMMMM", "MMMMMMMM", "MMMMMMMM", "MMMMMMMM")}),
    # helmet wings: flat, on each side, sweeping back and up
    (4.01, -8, -5, 0, 4, 4, 24, 26, {"east": g("...w", "..wW", ".wWx", "wWx."), "west": g("...w", "..wW", ".wWx", "wWx.")}),
    (-4.01, -8, -5, 0, 4, 4, 32, 26, {"east": g("...w", "..wW", ".wWx", "wWx."), "west": g("...w", "..wW", ".wWx", "wWx.")}),
    # cape: lies along the back from the helmet, then hangs down over the tail
    (-3, -4.05, -1.5, 6, 0, 6, 0, 34, {
        "up": g("gGGGGg", "RRRRRR", "RrRRrR", "RRRRRR", "rRRrRR", "RRRRRR"),
        "down": g("gGGGGg", "RRRRRR", "RrRRrR", "RRRRRR", "rRRrRR", "RRRRRR")}),
    (-3, -4, 5.05, 6, 5, 0, 26, 34, {
        "south": g("RRRRRR", "RrRRRR", "RRRrRR", "rRRRRr", "q.rq.q"),
        "north": g("RRRRRR", "RRRRrR", "RRrRRR", "rRRRRr", "q.qr.q")}),
    # hammer: held out to his right like a person holds one (owner, 20 Dec: "maybe put it horizontal, like hes holding
    # it like a person would slightly ... its a funny easter egg"): the handle runs sideways from the front legs, the
    # steel head stands upright at its end
    (2.5, 3.5, -2.5, 4, 1, 1, 40, 34, {"north": g("lBbb"), "south": g("lBbb"), "up": g("lBbb"), "down": g("lBbb"),
                                       "east": g("b"), "west": g("l")}),
    (6.5, 2, -3.5, 2, 3, 3, 40, 26, {"north": g("SS", "st", "tM"), "south": g("Ss", "tt", "MM"),
                                     "east": g("SSs", "sts", "tMM"), "west": g("sSS", "sts", "MMt"),
                                     "up": g("SS", "SS", "ss"), "down": g("tt", "tM", "MM")}),
]
JACK = [
    # a red knit scarf (red so it stands out on the Frost Bee's ice blue). Owner, 22 Dec, on a first scarf drawn as one
    # block with a flat end: "it doesn't read as a scarf ... there is no distinction between its fold over". So it is
    # built in layers: the wrap round the neck with white knit stripes running across it, a knot on its right side
    # with a darker fold line, and two ends hanging from the knot, the front one lit and the back one in shadow,
    # standing apart from each other and from the body, each ending in a fringe.
    (-4, -4.5, -3, 8, 8, 2, 0, 26, {
        "up": g("RiRRRiRR", "rirrrirr"), "down": g("rirrrirr", "qrqqqrqq"),
        "north": g(*["RRRRRRRR"] * 7, "rrrrrrrr"), "south": g(*["rrrrrrrr"] * 7, "qqqqqqqq"),
        "east": g("RR", "ii", "RR", "RR", "RR", "ii", "RR", "rq"),
        "west": g("RR", "ii", "RR", "RR", "RR", "ii", "RR", "rq")}),
    # the knot, standing out from the wrap on the right
    (4, -2, -3.5, 2, 2, 3, 20, 26, {"north": g("Rr", "rq"), "south": g("rq", "qq"), "up": g("RR", "Rr", "rr"),
                                     "down": g("qq", "qq", "qq"), "east": g("RqR", "rqr"), "west": g("RqR", "rqr")}),
    # the front end, lit, hanging from the knot, white stripes across it and a fringe
    (4.5, 0, -4, 1, 6, 2, 30, 26, {"north": g("R", "i", "R", "R", "i", "r"), "south": g("r", "%", "r", "r", "%", "q"),
                                    "east": g("RR", "ii", "RR", "RR", "ii", "R."), "west": g("rr", "%%", "rr", "rr", "%%", "r."),
                                    "up": g("R", "R"), "down": g("q", "q")}),
    # the back end, a little shorter, further out and behind, in shadow
    (5.5, 0, -1.5, 1, 5, 2, 36, 26, {"north": g("r", "%", "r", "r", "q"), "south": g("r", "%", "r", "r", "q"),
                                      "east": g("rr", "%%", "rr", "rr", ".q"), "west": g("rr", "%%", "rr", "rr", ".q"),
                                      "up": g("r", "r"), "down": g("q", "q")}),
]
QUEEN = [
    # a band of leaves and flowers round the front of the body
    (-4, -5, -5.5, 8, 1, 4, 0, 26, {
        "up": g("LFkPLYkL", "k......k", "L......F", "kLYkLPkL"),
        "north": g("LFkPLYkL"), "south": g("kLPkFkLk"),
        "east": g("LYkF"), "west": g("FkYL"), "down": g("kkkkkkkk", "........", "........", "kkkkkkkk")}),
    # three blossoms standing up from it
    (-3, -6, -5, 1, 1, 1, 26, 26, {f: g("F") for f in ("north", "south", "east", "west", "up", "down")}),
    (-0.5, -6.3, -5.5, 1, 1, 1, 30, 26, {f: g("P") for f in ("north", "south", "east", "west", "up", "down")}),
    (2, -6, -5, 1, 1, 1, 34, 26, {f: g("Y") for f in ("north", "south", "east", "west", "up", "down")}),
]
# Thor's hammer crackles now and then (owner, 20 Dec: "the little hammer is cute , can it have a little effect on it like
# lightning"): these frames are drawn over the hammer, full-bright, for a few ticks at a time, with a vanilla electric
# spark particle beside it. Only the hammer's boxes, same places as in THOR.
SPARK = {"a": "#cfeeff", "A": "#8fcfff", "z": "#ffffff"}
PAL.update(SPARK)
_HANDLE = (2.5, 3.5, -2.5, 4, 1, 1, 40, 34)
_HEAD = (6.5, 2, -3.5, 2, 3, 3, 40, 26)
THOR_SPARKS = [
    [(*_HANDLE, {"north": g(".a.A"), "up": g("..a."), "south": g("A.a.")}),
     (*_HEAD, {"north": g("za", ".A", "a."), "south": g(".z", "A.", ".a"), "east": g("a.z", ".A.", "z.a"),
               "west": g("z.a", ".A.", "a.z"), "up": g("a.", ".z", "A."), "down": g(".a", "A.", ".a")})],
    [(*_HANDLE, {"north": g("A.a."), "up": g(".a.A"), "south": g(".a.A")}),
     (*_HEAD, {"north": g(".A", "za", ".z"), "south": g("a.", ".z", "A."), "east": g(".A.", "z.a", ".z."),
               "west": g(".z.", "a.z", ".A."), "up": g(".a", "z.", ".A"), "down": g("A.", ".a", "z.")})],
]

EGGS = {"thor": ("thunder", "Thor", THOR), "jack_frost": ("frost", "Jack Frost", JACK),
        "may_queen": ("bloom", "May Queen", QUEEN)}


def mcbox(u, v, w, h, d):
    f4, f5, f6, f8 = u, u + d, u + d + w, u + d + w + d
    return {"down": (f5, v), "up": (f6, v), "west": (f4, v + d), "north": (f5, v + d), "east": (f6, v + d),
            "south": (f8, v + d)}


def paste(img, grid, xy):
    for r, row in enumerate(grid):
        for c, ch in enumerate(row):
            if PAL[ch] is not None:
                img.putpixel((xy[0] + c, xy[1] + r), m.rgba(PAL[ch]))


def texture(parts):
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    for x, y, z, w, h, d, u, v, faces in parts:
        at = mcbox(u, v, w, h, d)
        for face, grid in faces.items():
            if face == "west": grid = m.flip(grid)
            if face in ("up",): grid = m.vflip(grid)
            if face == "down": grid = m.vflip(grid)
            paste(img, grid, at[face])
    return img


def geo(parts):
    base = json.load(open(m.bee_geo()))
    bone = base["minecraft:geometry"][0]["bones"][0]

    def uv(u, v, w, h, d):
        f5, f6, f8 = u + d, u + d + w, u + d + w + d
        faces = {"down": (f5, v, w, d), "up": (f6, v + d, w, -d), "west": (f5, v + d, -d, h),
                 "north": (f5, v + d, w, h), "east": (f8, v + d, -d, h), "south": (f8, v + d, w, h)}
        return {k: {"uv": [a, b], "uv_size": [c, e]} for k, (a, b, c, e) in faces.items()}

    for x, y, z, w, h, d, u, v, _ in parts:
        X0, Y0, Z0 = x, 19 + y, z
        bone["cubes"].append({"origin": [-(X0 + w), 24 - Y0 - h, Z0], "size": [w, h, d], "uv": uv(u, v, w, h, d)})
    p = Path("/tmp/egg_geo.json")
    json.dump(base, open(p, "w"))
    return p


def combined(bee_tex: Path, acc: Image.Image, out: Path):
    im = Image.open(bee_tex).convert("RGBA")
    im.alpha_composite(acc)
    im.save(out)
    return out


def preview(tag="v1"):
    W, H = 300, 230
    sheet = Image.new("RGBA", (W * 3, H * 2 + 150), (139, 139, 139, 255))
    d = ImageDraw.Draw(sheet)
    for i, (egg, (bee, name, parts)) in enumerate(EGGS.items()):
        acc = texture(parts)
        tex = combined(TEX / bee / "bee.png", acc, Path(f"/tmp/egg_{egg}.png"))
        gp = geo(parts)
        x = i * W
        d.text((x + 8, 4), f"{name} (rare {bee.title()} Bee)", fill=(255, 255, 255, 255))
        for j, (yaw, pitch) in enumerate(((28, -14), (215, -18))):
            sheet.alpha_composite(m.geo_render.render(gp, tex, size=(W, H - 20), yaw=yaw, pitch=pitch, scale=14,
                                                      center=(0, 6)), (x, 18 + j * H))
        small = m.geo_render.render(gp, tex, size=(60, 50), yaw=28, pitch=-14, scale=2.2, center=(0, 6))
        sheet.alpha_composite(small.resize((180, 150), Image.NEAREST), (x + 60, 2 * H + 2))
    d.text((8, 2 * H + 132), "Bottom row: a few blocks away in game, shown 3x", fill=(255, 255, 255, 255))
    out = m.PREVIEW / f"easter_eggs_{tag}.png"
    sheet.save(out)
    return out


def spark_gif(tag="v1"):
    """Thor from the front: still, then the hammer crackles (frame 1, frame 2, frame 1), like in game."""
    bee, _, parts = EGGS["thor"]
    gp = geo(parts)
    base = texture(parts)
    states = [None, 0, 1, 0, None]
    times = [30, 2, 3, 2, 20]
    frames = []
    for st, t in zip(states, times):
        acc = base.copy()
        if st is not None:
            acc.alpha_composite(texture(THOR_SPARKS[st]))
        tex = combined(TEX / bee / "bee.png", acc, Path(f"/tmp/thor_spark_{st}.png"))
        im = m.geo_render.render(gp, tex, size=(360, 300), yaw=28, pitch=-14, scale=15, center=(0, 3))
        bg = Image.new("RGBA", im.size, (139, 139, 139, 255)); bg.alpha_composite(im)
        frames += [bg.convert("RGB").convert("P", palette=Image.ADAPTIVE, colors=128)] * t
    out = m.PREVIEW / f"thor_hammer_{tag}.gif"
    frames[0].save(out, save_all=True, append_images=frames[1:], duration=50, loop=0)
    return out


JAVA = m.ROOT / "mysticalbees-mod/src/com/aof/mysticalbees/client/EggParts.java"


def write_java():
    """The accessory boxes for the client's EggLayer, from the same lists the textures are drawn from, so the two
    never drift apart."""
    def rows(parts):
        return ",\n".join("            {%sF}" % "F, ".join(repr(float(v)) for v in p[:8]) for p in parts)
    import batch2_egg_art as b2   # the batch 2 look-alikes (owner, 22 Dec), kept in the same class
    import batch3_egg_art as b3   # and batch 3's (owner, 22 Dec)
    import batch6_egg_art as b6   # and phase 6's Mummy (owner, 23 Dec)
    sys.path.insert(0, str(HERE / "rework_b3"))
    import set_bee_art as r3      # and the rework's Green Knight and Banshee (owner, 27 Dec: "they look good")
    eggs = ([(egg, parts) for egg, (_, _, parts) in EGGS.items()] + [(egg, v[2]) for egg, v in b2.EGGS.items()]
            + [(egg, v[2]) for egg, v in b3.EGGS.items()] + [(egg, v[2]) for egg, v in b6.EGGS.items()]
            + [(egg, v[2]) for egg, v in r3.EGGS.items()])
    body = "\n".join(f"    static final float[][] {egg.upper()} = {{\n{rows(parts)}\n    }};" for egg, parts in eggs)
    JAVA.write_text(f"""package com.aof.mysticalbees.client;

/**
 * Written by tools/quality/easter_egg_art.py (don't edit by hand): the accessory boxes of the rare look-alike bees, each
 * x, y, z, width, height, depth (in the bee body's frame, as Productive Bees' boxes are) and the texture's u, v.
 */
final class EggParts {{
{body}

    private EggParts() {{}}
}}
""")


if __name__ == "__main__":
    print(preview())
    print(spark_gif())
    if "--write" in sys.argv:
        for egg, (bee, _, parts) in EGGS.items():
            texture(parts).save(TEX / bee / f"{egg}.png")
        for i, frame in enumerate(THOR_SPARKS):
            texture(frame).save(TEX / "thunder" / f"thor_spark_{i}.png")
        write_java()

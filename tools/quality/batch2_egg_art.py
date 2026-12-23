"""Rare look-alikes for the batch 2 bees (owner, 22 Dec: "i like them all"): Prometheus (Cinder Bee), Phoenix (Ember
Bee), the Headless Horseman (Grave Bee) and Little Warden (Echo Bee). Built like Thor in easter_egg_art.py: a few small
boxes over Productive Bees' own bee model, each texture 64x64 holding only accessory pixels at v 26 and below.

Each look-alike also has glow frames, drawn full-bright over the accessory like Thor's hammer sparks: Prometheus's torch
flame flickers, Phoenix's feathers burn, the Horseman's carved face is lit from inside, and Little Warden's heart pulses.

    python3 tools/quality/batch2_egg_art.py           # preview sheet and glow animation
    python3 tools/quality/batch2_egg_art.py --write   # writes the textures, after approval

Model space as in easter_egg_art.py: body x -3.5..3.5, y -4..3 (top is y -4), z -5..5 (front is z -5).
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import easter_egg_art as e  # noqa: E402
import meadow_bee_art as m  # noqa: E402

g = e.g
e.PAL.update({
    # torch, from vanilla's torch: wood, char, flame
    "T": "#9f7f50", "t": "#6d5736", "c": "#423522", "Y": "#ffd800", "O": "#ff8f00", "Z": "#ffff97",
    # Prometheus's circlet: gold
    "N": "#f2c94c", "n": "#b8860f",
    # Phoenix's flame feathers, white-hot tips to deep crimson roots
    "1": "#fff6c8", "2": "#ffd24a", "3": "#ff9426", "4": "#e5481e", "5": "#a8201a", "6": "#6e1410",
    # the Horseman's pumpkin, from vanilla's pumpkin and jack o'lantern; cloak
    "p": "#e3901d", "P": "#c47614", "h": "#a05a0b", "H": "#7e3d0e", "j": "#e3a64b",
    "u": "#feffa1", "U": "#ffe156", "V": "#ffc264", "v": "#4f7a2a", "K": "#2f4a1a",
    "m": "#3a3242", "M": "#2b2530", "o": "#1f1b24",
    # warden cyan, from vanilla's warden
    "Q": "#29dfeb", "q": "#009295", "y": "#05625d",
    "X": "#d8fffd",
})

PROMETHEUS = [
    # the torch, held upright out to his right at the front legs, the way a person holds one up
    (4.5, -1, -4, 1, 5, 1, 0, 26, {"north": g("c", "T", "t", "T", "t"), "south": g("c", "t", "t", "t", "c"),
                                   "east": g("c", "T", "t", "T", "t"), "west": g("c", "t", "T", "t", "c"),
                                   "down": g("c")}),
    (4.5, -3, -4, 1, 2, 1, 4, 26, {"north": g("Z", "O"), "south": g("Y", "O"), "east": g("Y", "O"),
                                   "west": g("Z", "Y"), "up": g("Z")}),
    # a thin gold circlet round the front of the head, with a flame-coloured stone at the front
    (-4, -4.25, -5.5, 8, 1, 4, 10, 26, {
        "north": g("nNNOONNn"), "south": g("nnnnnnnn"), "east": g("nNNn"), "west": g("nNNn"),
        "up": g("NNNNNNNN", "N......N", "N......N", "nnnnnnnn"), "down": g("nnnnnnnn", "n......n", "n......n", "nnnnnnnn")}),
]
PROMETHEUS_GLOW = [
    [(4.5, -3, -4, 1, 2, 1, 4, 26, {"north": g("Z", "O"), "south": g("Y", "O"), "east": g("Y", "O"),
                                    "west": g("Z", "Y"), "up": g("Z")})],
    [(4.5, -3, -4, 1, 2, 1, 4, 26, {"north": g("Y", "Z"), "south": g("Z", "Y"), "east": g("Z", "O"),
                                    "west": g("Y", "O"), "up": g("Y")})],
]

_TAIL = (0, -7, 5, 0, 9, 7, 0, 26)
_FAN = (-5, -1, 5, 10, 0, 6, 16, 26)
_CREST = (0, -8, -4, 0, 4, 3, 50, 26)
# a full plume from the root at the body, sweeping up and back, with a drooping lower edge
TAIL = g("......1", "....121", "...2332", "..43432", "5544321", "6554432", ".655432", "...5432", ".....21")
# and a second, fanned out flat to each side like a swallow's tail
FAN = g("...5665...", "..455554..", ".43444434.", ".32333323.", "321....123", "21......12")
CREST = g("..1", ".21", "321", "543")
_MANTLE = (-4, -4.5, 0.5, 8, 4, 5, 16, 33)
# a mantle of flame feathers over the back half of the body, dark at the roots and burning bright at the tips
MANTLE = {"up": g("56655665", "45544554", "34433443", "23322332", "12211221"),
          "east": g("54321", "54321", "5.4.2", "....1"),
          "west": g("54321", "54321", "5.4.2", "....1"),
          "south": g("21122112", "21122112", "2.1.21.2", "1....1.1")}
PHOENIX = [
    # a plume of flame feathers out of the back: one sweeping up and back, one fanned flat
    (*_TAIL, {"east": TAIL, "west": TAIL}),
    (*_FAN, {"up": FAN, "down": FAN}),
    (*_MANTLE, MANTLE),
    # and a crest on the head
    (*_CREST, {"east": CREST, "west": CREST}),
]


def _tips(grid, keep):
    return [[ch if ch in keep else "." for ch in row] for row in grid]


PHOENIX_GLOW = [
    [(*_TAIL, {"east": _tips(TAIL, "123"), "west": _tips(TAIL, "123")}),
     (*_FAN, {"up": _tips(FAN, "123"), "down": _tips(FAN, "123")}),
     (*_CREST, {"east": _tips(CREST, "123"), "west": _tips(CREST, "123")}),
     (*_MANTLE, {f: _tips(gr, "12") for f, gr in MANTLE.items()})],
    [(*_TAIL, {"east": _tips(TAIL, "12"), "west": _tips(TAIL, "12")}),
     (*_FAN, {"up": _tips(FAN, "12"), "down": _tips(FAN, "12")}),
     (*_CREST, {"east": _tips(CREST, "12"), "west": _tips(CREST, "12")}),
     (*_MANTLE, {f: _tips(gr, "1") for f, gr in MANTLE.items()})],
]

_PUMPKIN = (-4, -4.5, -5.5, 8, 8, 4, 0, 26)
FACE = g("pjppppjp",
         "pppppppp",
         "pUpppUpp",
         "uVUppuVU",
         "pppppppp",
         "pUVUuVUp",
         "hpVuVuph",
         "HhhPPhhH")
HORSEMAN = [
    # a carved pumpkin where his head would be
    (*_PUMPKIN, {"north": FACE,
                 "south": g("pPhppPhp", "pPhppPhp", "pPhppPhp", "pPhppPhp", "pPhppPhp", "pPhppPhp", "hPhhpPhh",
                            "HhHHhHhH"),
                 "east": g("jpPh", "ppPh", "ppPh", "ppPh", "ppPh", "ppPh", "hpPH", "HhHH"),
                 "west": g("hPpj", "hPpp", "hPpp", "hPpp", "hPpp", "hPpp", "HPph", "HHhH"),
                 "up": g("jpPppPpj", "pPhKvhPp", "pPhhhhPp", "hPppppPh"),
                 "down": g("HhhhhhhH", "hHhhhhHh", "hHhhhhHh", "HhhhhhhH")}),
    # its stem
    (-0.5, -5.5, -4, 1, 1, 1, 26, 26, {f: g("v") for f in ("north", "south", "east", "west")} | {"up": g("K")}),
    # a ragged cloak along the back and hanging over the tail
    (-3, -4.05, -1.5, 6, 0, 6, 0, 40, {
        "up": g("mMMMMm", "MmMMmM", "MMmMMM", "mMMMmM", "MmMMMm", "MMMmMM"),
        "down": g("oooooo", "oooooo", "oooooo", "oooooo", "oooooo", "oooooo")}),
    (-3, -4, 5.05, 6, 5, 0, 30, 30, {
        "south": g("MmMMmM", "MMMmMM", "mMMMMm", "M.mM.M", "o..o.o"),
        "north": g("oooooo", "oooooo", "oooooo", "o.oo.o", "o..o.o")}),
]
HORSEMAN_GLOW = [
    [(*_PUMPKIN, {"north": _tips(FACE, "uUV")})],
    [(*_PUMPKIN, {"north": [[{"V": "U", "U": "u", "u": "u"}.get(ch, ".") for ch in row] for row in FACE]})],
]

# a warden's tendril: a thick stem out from the side of the head, rising and curling back in at the tip
EAR = g("...QQ.", "..q..Q", "..q.qQ", "yyqqQ.", "yy....")
_EAR_R = (3.5, -7, -4, 6, 5, 0, 0, 26)
_EAR_L = (-9.5, -7, -4, 6, 5, 0, 12, 26)
_HEART = (-1.5, -4.5, -0.5, 3, 1, 3, 24, 26)
LITTLE_WARDEN = [
    # warden's curled sculk tendrils, one each side of the head
    (*_EAR_R, {"north": m.flip(EAR), "south": EAR}),
    (*_EAR_L, {"north": EAR, "south": m.flip(EAR)}),
    # his heart, glowing through dark sculk ribs on his back
    (*_HEART, {"up": g("yqy", "qQq", "yqy"), "north": g("yqy"), "south": g("yqy"), "east": g("yqy"),
               "west": g("yqy")}),
]
_EARS_LIT = [(*_EAR_R, {"north": m.flip(_tips(EAR, "Qq")), "south": _tips(EAR, "Qq")}),
             (*_EAR_L, {"north": _tips(EAR, "Qq"), "south": m.flip(_tips(EAR, "Qq"))})]
# the ears glow steadily, as a warden's do; the heart beats
LITTLE_WARDEN_GLOW = [
    [*_EARS_LIT, (*_HEART, {"up": g("...", ".Q.", "...")})],
    [*_EARS_LIT, (*_HEART, {"up": g(".Q.", "QXQ", ".Q."), "north": g(".Q."), "south": g(".Q."), "east": g(".Q."),
                "west": g(".Q.")})],
]

EGGS = {"prometheus": ("cinder", "Prometheus", PROMETHEUS, PROMETHEUS_GLOW),
        "phoenix": ("ember", "Phoenix", PHOENIX, PHOENIX_GLOW),
        "headless_horseman": ("grave", "Headless Horseman", HORSEMAN, HORSEMAN_GLOW),
        "little_warden": ("echo", "Little Warden", LITTLE_WARDEN, LITTLE_WARDEN_GLOW)}


def _bright(acc: Image.Image, glow: Image.Image) -> Image.Image:
    out = acc.copy()
    out.alpha_composite(glow)
    return out


def preview(tag="v1"):
    W, H = 300, 230
    sheet = Image.new("RGBA", (W * 4, H * 3 + 150), (139, 139, 139, 255))
    d = ImageDraw.Draw(sheet)
    for i, (egg, (bee, name, parts, glow)) in enumerate(EGGS.items()):
        acc = _bright(e.texture(parts), e.texture(glow[1]))
        tex = e.combined(e.TEX / bee / "bee.png", acc, Path(f"/tmp/egg2_{egg}.png"))
        gp = e.geo(parts)
        x = i * W
        d.text((x + 8, 4), f"{name} (rare {bee.title()} Bee)", fill=(255, 255, 255, 255))
        for j, (yaw, pitch) in enumerate(((28, -14), (215, -18), (100, -8))):
            sheet.alpha_composite(m.geo_render.render(gp, tex, size=(W, H - 20), yaw=yaw, pitch=pitch, scale=13,
                                                      center=(0, 6)), (x, 18 + j * H))
        small = m.geo_render.render(gp, tex, size=(60, 50), yaw=28, pitch=-14, scale=2.2, center=(0, 6))
        sheet.alpha_composite(small.resize((180, 150), Image.NEAREST), (x + 60, 3 * H + 2))
    d.text((8, 3 * H + 132), "Bottom row: a few blocks away in game, shown 3x", fill=(255, 255, 255, 255))
    out = m.PREVIEW / f"batch2_easter_eggs_{tag}.png"
    sheet.save(out)
    return out


def _dusk(img: Image.Image) -> Image.Image:
    px = img.load()
    out = img.copy()
    po = out.load()
    for y in range(img.height):
        for x in range(img.width):
            r, gg, b, a = px[x, y]
            po[x, y] = (int(r * 0.45), int(gg * 0.45), int(b * 0.55), a)
    return out


def glow_gif(tag="v1"):
    """All four from the front at dusk: the bee and its accessories darkened as the evening light would, the glowing
    parts at full brightness as they are drawn in game, flickering between their two glow frames."""
    W, H = 300, 260
    looks = []
    for egg, (bee, _, parts, glow) in EGGS.items():
        body = Image.open(e.TEX / bee / "bee.png").convert("RGBA")
        body.alpha_composite(e.texture(parts))
        dark = _dusk(body)
        looks.append((parts, egg, [_bright(dark, e.texture(gl)) for gl in glow]))
    frames = []
    for state, t in ((0, 5), (1, 3), (0, 4), (1, 2), (0, 3)):
        sheet = Image.new("RGBA", (W * 4, H), (40, 44, 62, 255))
        for i, (parts, egg, texs) in enumerate(looks):
            gp = e.geo(parts)   # one shared file, so made just before each render
            path = Path(f"/tmp/egg2g_{egg}_{state}.png")
            texs[state].save(path)
            sheet.alpha_composite(m.geo_render.render(gp, path, size=(W, H), yaw=28, pitch=-14, scale=13,
                                                      center=(0, 4)), (i * W, 0))
        frames += [sheet.convert("RGB").convert("P", palette=Image.ADAPTIVE, colors=192)] * t
    out = m.PREVIEW / f"batch2_easter_eggs_glow_{tag}.gif"
    frames[0].save(out, save_all=True, append_images=frames[1:], duration=60, loop=0)
    return out


if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v1")
    print(preview(tag))
    print(glow_gif(tag))
    if "--write" in sys.argv:
        for egg, (bee, _, parts, glow) in EGGS.items():
            e.texture(parts).save(e.TEX / bee / f"{egg}.png")
            for k, frame in enumerate(glow):
                e.texture(frame).save(e.TEX / bee / f"{egg}_glow_{k}.png")
        e.write_java()

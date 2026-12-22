"""Soulforged (necromancy set, phase 5) art, drawn by hand as 32px pixel grids to sit beside the Stormforged icons.
Purple plate with bone trim and a pale soul-blue glow (the ghost bees' colour). Owner, 22 Dec: "definitely needs to be
a purple outfit".

Tones: o outline (the darkest purple, not black), 1-6 purple plate (dark to light), a-e bone (dark to light),
g-j soul glow (dark to light), s shadow inside the hood.

    python3 tools/quality/batch5_soulforged_art.py    # preview sheets in /tmp/b5
"""
from __future__ import annotations

from PIL import Image

PAL = {
    "o": (20, 9, 28), "s": (12, 6, 18),
    "1": (34, 17, 48), "2": (54, 27, 76), "3": (78, 42, 108), "4": (106, 63, 143), "5": (141, 98, 180), "6": (182, 154, 214),
    "a": (92, 80, 64), "b": (143, 130, 106), "c": (194, 183, 156), "d": (230, 223, 200), "e": (251, 247, 234),
    "g": (47, 138, 152), "h": (108, 194, 205), "i": (184, 236, 239), "j": (240, 254, 255),
}
DARKER = {"6": "5", "5": "4", "4": "3", "3": "2", "2": "1", "1": "1", "e": "d", "d": "c", "c": "b", "b": "a"}


def mirror(left: list[str], shade: bool = True) -> list[str]:
    """Each 16-wide row becomes 32 wide: the right half is the left reversed, one tone darker (light from the left)."""
    out = []
    for r in left:
        assert len(r) == 16, (r, len(r))
        right = "".join(DARKER.get(c, c) if shade else c for c in reversed(r))
        out.append(r + right)
    return out


def draw(rows: list[str]) -> Image.Image:
    im = Image.new("RGBA", (len(rows[0]), len(rows)), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        assert len(r) == len(rows[0]), (y, r)
        for x, c in enumerate(r):
            if c != ".":
                im.putpixel((x, y), PAL[c] + (255,))
    return im


# Helmet: a purple plated helm with swept bone horns, a bone skull faceplate with soul-lit eyes, and a soul gem on the brow
HELMET = mirror([
    "................",
    "................",
    "................",
    ".o..............",
    ".odo............",
    ".ocdo......ooooo",
    "..ocdo...oo45566",
    "..obcdo.o4455665",
    "...obcdo44555655",
    "....obbo45555555",
    ".....oo445555444",
    ".....o4455444ohi",
    ".....o455433oooo",
    ".....o45433odddd",
    ".....o4543ohoddd",
    ".....o4543oihodd",
    ".....o4543ooihoc",
    ".....o4543ocogob",
    ".....o4543occcbo",
    ".....o4432ocbcbo",
    "......o432oadado",
    "......o432oaoaoa",
    "......o3321ooooo",
    ".......o21o.....",
    "........oo......",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
])

# Chestplate: bone skull pauldrons over a purple breastplate with bone ribs, a soul gem at the collar, a bone-trimmed belt
CHESTPLATE = mirror(['................', '................', '................', '................', '..oooooo........', '.obcdddeo...oooo', 'obcdeddcbo.o4556', 'obcddccbbo.o4566', 'oabcccbbaoo455oo', '.oaabbaao4555ohi', '..ooooo455544ogh', '....o45554433ooo', '....o455544333od', '....o45543333ccd', '....o4554333ccbd', '....o455433ccb3d', '....o45543cb3ccd', '....o4554cb3ccbd', '....o455433ccb3d', '....o45543cb3ccd', '....o4554cb3ccbd', '....o45433ccb32d', '....o4433cb3322o', '....o3oooooooooo', '....o32222222222', '....oabbccddccdd', '....oaaaabbbbbcc', '.....ooooooooooo', '................', '................', '................', '................'])

# Leggings: purple greaves with a bone-trimmed belt and soul-gem buckle, bone knee guards
LEGGINGS = mirror(['................', '................', '................', '................', '....oooooooooooo', '....o45555555555', '....obccddccbohi', '....oaaaaaaaaogh', '....o45544433o..', '....o45544433o..', '....o45544333o..', '....o45543332o..', '....oacddccba3o.', '....oabccbaa32o.', '....o4abbaa432o.', '....o455433322o.', '....o455433322o.', '....o455433322o.', '....o455433322o.', '....o345433222o.', '....o34433222o..', '....oo3322222o..', '.....oooooooo...', '................', '................', '................', '................', '................', '................', '................', '................', '................'])

# Boots: purple sabatons with bone toe caps and a bone cuff
BOOTS = mirror(['................', '................', '................', '................', '................', '................', '................', '................', '................', '...oooooo.......', '...oacddcao.....', '...oaabbaao.....', '...o455443o.....', '...o455443o.....', '...o4553432o....', '..o45553332o....', '.o455543322o....', 'o4555433222o....', 'obcddcc3221o....', 'oabccbba2111o...', '.ooooooooooo....', '................', '................', '................', '................', '................', '................', '................', '................', '................', '................', '................'])

ITEMS = {"soulforged_helmet": HELMET, "soulforged_chestplate": CHESTPLATE, "soulforged_leggings": LEGGINGS,
         "soulforged_boots": BOOTS}


def canvas(segs: dict[int, list[tuple[int, str]]], size: int = 32) -> list[str]:
    """Rows built from hand-placed runs: {y: [(x, "pixels"), ...]}; later runs draw over earlier ones."""
    rows = [["."] * size for _ in range(size)]
    for y, runs in segs.items():
        for x, t in runs:
            for i, c in enumerate(t):
                if c != " ":
                    rows[y][x + i] = c
    return ["".join(r) for r in rows]


def diagonal(segs, x0, y0, length, tones):
    """A 2-wide 1:1 diagonal shaft running down-left from (x0, y0); tones = (upper-left pixel, lower-right pixel)."""
    for i in range(length):
        segs.setdefault(y0 + i, []).append((x0 - i, tones[0] + tones[1]))


# Soul Scythe: a curved purple blade with a soul-lit cutting edge, a dark haft with a bone grip, a soul gem pommel
def _scythe():
    rows = [list(r) for r in [
        "................................",
        "................................",
        "................................",
        "..........oooooooooooo..........",
        ".......ooo666655554444oo........",
        ".....oo6665544444443333oo.......",
        "....o665iiiiiiiiiih33332o.......",
        "....o64oooooooooooooh3332o......",
        "....o6io............oh332o......",
        ".....oio............oh232o......",
        "......o.............ooo21o......",
    ] + ["." * 32] * 21]
    for y in range(11, 27):              # the haft: a 2-wide 1:1 diagonal with an outline on both sides
        x = 23 - (y - 11)
        for dx, c in ((-1, "o"), (0, "2"), (1, "1"), (2, "o")):
            rows[y][x + dx] = c
    for y in range(18, 22):              # bone grip wrap
        x = 23 - (y - 11)
        rows[y][x], rows[y][x + 1] = ("d", "b") if y % 2 == 0 else ("c", "a")
    for y, x, t in ((26, 3, "oooo"), (27, 3, "oiho"), (28, 3, "ohgo"), (29, 3, "oooo")):
        for i, c in enumerate(t):
            rows[y][x + i] = c
    return ["".join(r) for r in rows]


SOUL_SCYTHE = _scythe()
ITEMS["soul_scythe"] = SOUL_SCYTHE


# Gravecaller Staff: a dark haft wound with bone, topped by a small skull cradling a rising soul flame
def _staff():
    rows = [list(r) for r in [
        "................................",
        "........................j.......",
        ".......................jij......",
        "......................jiihj.....",
        ".....................jihhhij....",
        ".....................ihhghhi....",
        "......................hggggh....",
        ".....................oohgghoo...",
        "....................odddhhdddo..",
        "...................oddccddcccbo.",
        "...................odcoocdcoocbo"[:32],
        "...................occohcccohcbo"[:32],
        "....................ocooccdoocbo"[:32],
        "....................obcccccccbo.",
        ".....................obadadabo..",
        "......................oo21ooo...",
    ] + ["." * 32] * 16]
    for y in range(16, 29):              # the haft
        x = 22 - (y - 16)
        for dx, c in ((-1, "o"), (0, "3"), (1, "1"), (2, "o")):
            rows[y][x + dx] = c
    for y in (19, 20, 23, 24):           # bone bands
        x = 22 - (y - 16)
        rows[y][x], rows[y][x + 1] = "d", "b"
    rows[29][8], rows[29][9] = "o", "o"
    return ["".join(r) for r in rows]


GRAVECALLER_STAFF = _staff()


# Wailing Bow: bone limbs with purple wraps and soul-lit tips, a pale soul string
def _bow():
    rows = [["."] * 32 for _ in range(32)]
    arc = [(24, 3), (23, 3), (22, 3), (21, 3), (20, 4), (19, 4), (18, 4), (17, 5), (16, 5), (15, 6), (14, 6), (13, 7),
           (12, 8), (11, 8), (10, 9), (9, 10), (8, 11), (8, 12), (7, 13), (6, 14), (6, 15), (5, 16), (5, 17), (4, 18),
           (4, 19), (4, 20), (3, 21), (3, 22), (3, 23), (3, 24)]
    for x, y in arc:                     # outline round the limb first, then the limb itself
        for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1), (-1, -1), (1, 1)):
            if rows[y + dy][x + dx] == ".":
                rows[y + dy][x + dx] = "o"
    for i, (x, y) in enumerate(arc):
        rows[y][x] = "d" if i % 7 < 4 else "c"
        if 11 <= i <= 17:
            rows[y][x] = "4" if i % 2 else "5"   # purple grip wrap in the middle
    for x, y in (arc[0], arc[1], arc[-1], arc[-2]):
        rows[y][x] = "i"
    for i in range(20):                  # the string, a straight 1:1 diagonal
        x, y = 24 - i, 4 + i
        if rows[y][x] in ".o":
            rows[y][x] = "h"
    return ["".join(r) for r in rows]


WAILING_BOW = _bow()

# Bone Ward: a heater shield of purple plate with a bone rim and a bone skull boss with soul eyes
BONE_WARD = mirror([
    "................", "................", "................",
    "...ooooooooooooo",
    "...obcccddddddde",
    "...obo4455555556",
    "...obo4455555556",
    "...obo44555oooo5",
    "...obo4455oddddd",
    "...obo445odccccd",
    "...obo445ocohhoc",
    "...obo445ocoghoc",
    "...obo445occcbcc",
    "...obo4445ocbcbo",
    "...obo4445oadado",
    "....obo4445ooooo",
    "....obo44455555o"[:16],
    ".....obo4445555o"[:16],
    "......obo4445555",
    ".......obo444555",
    "........obo44455",
    ".........obo4445",
    "..........obo444",
    "...........obo44",
    "............oboo",
    ".............obb",
    "..............oo",
    "................", "................", "................", "................", "................",
])

# Soulforged Ingot: the approved ingot shape in purple, with a soul-blue seam across its top face
_INGOT_RAMP = {"1": "o", "2": "1", "3": "2", "4": "3", "5": "4", "6": "5", "7": "5", "8": "6"}
SOULFORGED_INGOT = [
    "................",
    "................",
    "..........33....",
    ".......333675...",
    "....3336777765..",
    ".33367777777765.",
    "3877777777778883",
    "3677777778885561",
    "3677778885554451",
    "3668885554444441",
    "355855444444411.",
    ".357444444111...",
    "..36444111......",
    "...3111.........",
    "................",
    "................",
]
SOULFORGED_INGOT = ["".join(_INGOT_RAMP.get(c, c) for c in r) for r in SOULFORGED_INGOT]
for _x, _y, _c in ((5, 6, "h"), (6, 6, "i"), (7, 5, "j"), (8, 5, "i"), (9, 5, "h")):
    _r = list(SOULFORGED_INGOT[_y]); _r[_x] = _c; SOULFORGED_INGOT[_y] = "".join(_r)

ITEMS.update({"gravecaller_staff": GRAVECALLER_STAFF, "wailing_bow": WAILING_BOW, "bone_ward": BONE_WARD})


# Gravecaller Staff: a dark haft wound with bone, topped by a small skull cradling a rising soul flame
def _staff():
    rows = [list(r) for r in [
        "................................",
        "........................j.......",
        ".......................jij......",
        "......................jiihj.....",
        ".....................jihhhij....",
        ".....................ihhghhi....",
        "......................hggggh....",
        ".....................oohgghoo...",
        "....................odddhhdddo..",
        "...................oddccddcccbo.",
        "...................odcoocdcoocbo"[:32],
        "...................occohcccohcbo"[:32],
        "....................ocooccdoocbo"[:32],
        "....................obcccccccbo.",
        ".....................obadadabo..",
        "......................oo21ooo...",
    ] + ["." * 32] * 16]
    for y in range(16, 29):              # the haft
        x = 22 - (y - 16)
        for dx, c in ((-1, "o"), (0, "3"), (1, "1"), (2, "o")):
            rows[y][x + dx] = c
    for y in (19, 20, 23, 24):           # bone bands
        x = 22 - (y - 16)
        rows[y][x], rows[y][x + 1] = "d", "b"
    rows[29][8], rows[29][9] = "o", "o"
    return ["".join(r) for r in rows]


GRAVECALLER_STAFF = _staff()


# Wailing Bow: bone limbs with purple wraps and soul-lit tips, a pale soul string
def _bow():
    rows = [["."] * 32 for _ in range(32)]
    arc = [(24, 3), (23, 3), (22, 3), (21, 3), (20, 4), (19, 4), (18, 4), (17, 5), (16, 5), (15, 6), (14, 6), (13, 7),
           (12, 8), (11, 8), (10, 9), (9, 10), (8, 11), (8, 12), (7, 13), (6, 14), (6, 15), (5, 16), (5, 17), (4, 18),
           (4, 19), (4, 20), (3, 21), (3, 22), (3, 23), (3, 24)]
    for x, y in arc:                     # outline round the limb first, then the limb itself
        for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1), (-1, -1), (1, 1)):
            if rows[y + dy][x + dx] == ".":
                rows[y + dy][x + dx] = "o"
    for i, (x, y) in enumerate(arc):
        rows[y][x] = "d" if i % 7 < 4 else "c"
        if 11 <= i <= 17:
            rows[y][x] = "4" if i % 2 else "5"   # purple grip wrap in the middle
    for x, y in (arc[0], arc[1], arc[-1], arc[-2]):
        rows[y][x] = "i"
    for i in range(20):                  # the string, a straight 1:1 diagonal
        x, y = 24 - i, 4 + i
        if rows[y][x] in ".o":
            rows[y][x] = "h"
    return ["".join(r) for r in rows]


WAILING_BOW = _bow()

# Bone Ward: a heater shield of purple plate with a bone rim and a bone skull boss with soul eyes
BONE_WARD = mirror([
    "................", "................", "................",
    "...ooooooooooooo",
    "...obcccddddddde",
    "...obo4455555556",
    "...obo4455555556",
    "...obo44555oooo5",
    "...obo4455oddddd",
    "...obo445odccccd",
    "...obo445ocohhoc",
    "...obo445ocoghoc",
    "...obo445occcbcc",
    "...obo4445ocbcbo",
    "...obo4445oadado",
    "....obo4445ooooo",
    "....obo44455555o"[:16],
    ".....obo4445555o"[:16],
    "......obo4445555",
    ".......obo444555",
    "........obo44455",
    ".........obo4445",
    "..........obo444",
    "...........obo44",
    "............oboo",
    ".............obb",
    "..............oo",
    "................", "................", "................", "................", "................",
])

# Soulforged Ingot: the approved ingot shape in purple, with a soul-blue seam across its top face
_INGOT_RAMP = {"1": "o", "2": "1", "3": "2", "4": "3", "5": "4", "6": "5", "7": "5", "8": "6"}
SOULFORGED_INGOT = [
    "................",
    "................",
    "..........33....",
    ".......333675...",
    "....3336777765..",
    ".33367777777765.",
    "3877777777778883",
    "3677777778885561",
    "3677778885554451",
    "3668885554444441",
    "355855444444411.",
    ".357444444111...",
    "..36444111......",
    "...3111.........",
    "................",
    "................",
]
SOULFORGED_INGOT = ["".join(_INGOT_RAMP.get(c, c) for c in r) for r in SOULFORGED_INGOT]
for _x, _y, _c in ((5, 6, "h"), (6, 6, "i"), (7, 5, "j"), (8, 5, "i"), (9, 5, "h")):
    _r = list(SOULFORGED_INGOT[_y]); _r[_x] = _c; SOULFORGED_INGOT[_y] = "".join(_r)

ITEMS.update({"gravecaller_staff": GRAVECALLER_STAFF, "wailing_bow": WAILING_BOW, "bone_ward": BONE_WARD})


def labelled(path):
    """The owner's preview: each piece large with its name, then every piece at true size beside Stormforged's."""
    from PIL import ImageDraw, ImageFont
    font = ImageFont.load_default(size=20)
    names = [("Helmet", HELMET), ("Chestplate", CHESTPLATE), ("Leggings", LEGGINGS), ("Boots", BOOTS),
             ("Soul Scythe", SOUL_SCYTHE), ("Gravecaller Staff", GRAVECALLER_STAFF), ("Wailing Bow", WAILING_BOW),
             ("Bone Ward", BONE_WARD), ("Soulforged Ingot", SOULFORGED_INGOT)]
    s, cell = 8, 32 * 8 + 30
    im = Image.new("RGBA", (5 * cell + 20, 2 * (cell + 40) + 200), (139, 139, 139, 255))
    d = ImageDraw.Draw(im)
    for i, (n, rows) in enumerate(names):
        x, y = 20 + (i % 5) * cell, 10 + (i // 5) * (cell + 40)
        d.text((x, y), n, fill="white", font=font)
        sc = s if len(rows) == 32 else s * 2
        b = draw(rows).resize((len(rows[0]) * sc, len(rows) * sc), Image.NEAREST)
        im.paste(b, (x, y + 30), b)
    y = 2 * (cell + 40) + 20
    d.text((20, y), "Actual size (2x), Stormforged above, Soulforged below", fill="white", font=font)
    from pathlib import Path
    tex = Path(__file__).resolve().parents[2] / "mysticalbees-mod/res/assets/mysticalbees/textures/item"
    storm = [Image.open(tex / f"stormforged_{n}.png").convert("RGBA").crop((0, 0, 32, 32))
             for n in ("helmet", "chestplate", "leggings", "boots", "sword", "axe", "bow")]
    for i, t in enumerate(storm):
        b = t.resize((64, 64), Image.NEAREST); im.paste(b, (20 + i * 72, y + 30), b)
    for i, (n, rows) in enumerate(names[:8]):
        b = draw(rows).resize((64, 64), Image.NEAREST); im.paste(b, (20 + i * 72, y + 100), b)
    im.save(path)


if __name__ == "__main__":
    s = 10
    sheet = Image.new("RGBA", (len(ITEMS) * 34 * s, 34 * s), (139, 139, 139, 255))
    for i, (n, rows) in enumerate(ITEMS.items()):
        b = draw(rows).resize((32 * s, 32 * s), Image.NEAREST)
        sheet.paste(b, (i * 34 * s + s, s), b)
    sheet.save("/tmp/b5/soul_v1.png")
    labelled("/tmp/b5/soulforged_v1.png")

"""Batch 3 of the Mystical Bees rework (plan section D): the two new set bees and their rare look-alikes.

- Grove Bee (the Verdant set, made in the shrine from a Bloom Bee). Owner, 27 Dec: earthy, "not flowery". Moss-green
  body, bark-brown stripes, a collar of pale lichen, amber eyes; bark ridges and moss tufts down its back.
- Wraith Bee (the Soulforged set, made from a Grave Bee). Owner: the Soulforged set "definitely needs to be a purple
  outfit", and the Wraith ritual should feel haunted. A pale, ghostly grey body with deep purple stripes, a ragged
  shroud for a collar, and a hooded face: a dark cowl with two soul-blue eyes in it.
- Green Knight (rare Grove Bee): the green giant of the old Arthurian poem. A holly crown with red berries, a mossy
  green beard, and a small green-steel axe held out to one side like Thor's hammer.
- Banshee (rare Wraith Bee): the wailing spirit of Irish folklore. A long silver-grey veil of hair over its head that
  streams out behind it, and an open, wailing mouth.

All four use the same drawing and model as every one of our bees (species_bee_art.py, easter_egg_art.py).

    python3 tools/quality/rework_b3/set_bee_art.py           # preview sheet (scratch textures)
    python3 tools/quality/rework_b3/set_bee_art.py --write   # writes the textures, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
import easter_egg_art as e  # noqa: E402
import meadow_bee_art as m  # noqa: E402
import species_bee_art as s  # noqa: E402

s.SPECIES["grove"] = {
    "H": "#9fb35e", "L": "#839a46", "M": "#6a8136", "S": "#51662a", "D": "#38481d",
    "b": "#74502f", "n": "#5c3f25", "k": "#47301c", "X": "#311f12",
    "w": "#d2d9a6", "f": "#b7c288", "s": "#98a46a", "d": "#77834e",
    "e": "#1f1509", "i": "#e3a43a",
    "o": "#b7cc6a", "O": "#8fa84a",            # moss tufts on the back
}
s.SPECIES["wraith"] = {
    "H": "#cfc6e2", "L": "#b2a8ca", "M": "#958aaf", "S": "#766c91", "D": "#574f72",
    "b": "#8a5cc4", "n": "#6b42a6", "k": "#523187", "X": "#3a2066",
    "w": "#e6e0ef", "f": "#d0c8df", "s": "#b0a7c4", "d": "#8b82a3",
    "e": "#0f0a1a", "i": "#8ff2ff", "c": "#140d22", "q": "#8ff2ff", "Q": "#d8fbff",
    "v": "#e3ddef", "V": "#bdb3d4",            # smoky wings
}
s.NAMES.update({"grove": "Grove Bee", "wraith": "Wraith Bee"})
s.GRIDS["grove"] = {
    # bark ridges running down the back, with moss tufts growing over them
    "TOP": m.g("L H H H H H L",
               "L H o H H H L",
               "f w w f w w f",
               "w f w w f w w",
               "L H H O H o L",
               "n b o b b b n",
               "L H H H O H L",
               "n b b b o b n",
               "k n O n n n k",
               "k k k k k k k"),
    # east side: a patch of lichen on the flank
    "SIDE": m.g("L L w w H n H n k k",
                "L L w f L n o n k k",
                "M L f w L n O n k k",
                "M M w f o n M n n k",
                "M M f f M n M n n k",
                "S S f s S k S k k X",
                "D D s d D k D k X X"),
}
s.GRIDS["wraith"] = {
    # a deep cowl over the face, two soul-blue eyes glowing in its shadow
    "FACE": m.g("D D D D D D D",
                "D c c c c c D",
                "c c c c c c c",
                "c Q q c q Q c",
                "c c c c c c c",
                "D c c c c c D",
                "w D c c c D w"),
    "FACE_ANGRY": m.g("D D D D D D D",
                      "D c c c c c D",
                      "c q c c c q c",
                      "c Q q c q Q c",
                      "c c c c c c c",
                      "D c c c c c D",
                      "w D c c c D w"),
    # the shroud's ragged hem along the bottom of each side
    "SIDE": m.g("D D w w H n H n k k",
                "D L w f L n L n k k",
                "M L f w L n M n k k",
                "M M w f M n M n n k",
                "M M f f M n M n n k",
                "S S f s S k S k k X",
                "D d s . d k . k X ."),
}

# ---------------------------------------------------------------- the look-alikes' accessories
LOCAL = {
    # holly leaves, lit and in shadow, and berries
    "h": "#3f7a32", "H": "#2a5824", "j": "#1c3d19", "B": "#d2342c", "b": "#8e1f1b",
    # the beard: moss green, darker underneath
    "m": "#4f8a2c", "M": "#3a6a20", "n": "#264815", "N": "#6fa83e",
    # green steel, light to edge
    "S": "#a9cf9a", "s": "#79a56c", "t": "#567f4c", "T": "#3a5a34",
    # the axe's haft
    "w": "#8a5a32", "W": "#6b4423", "l": "#3a2414",
    # the Banshee's veil of hair, light to shadow, and the wailing mouth
    "1": "#e2e6ed", "2": "#c4cad6", "3": "#9fa7b8", "4": "#777f94", "o": "#0b0712", "O": "#3b2a55",
    "p": "#dcdfe8", "P": "#b4b9c9", "q": "#8ff2ff",
}
_KEY = {k: chr(0xE200 + i) for i, k in enumerate(LOCAL)}
e.PAL.update({_KEY[k]: v for k, v in LOCAL.items()})


def local(parts):
    def row(r):
        return "".join(_KEY.get(c, c) if c != "." else c for c in r)
    return [(*p[:8], {f: [row(r) for r in g] for f, g in p[8].items()}) for p in parts]


def one(ch):
    return {f: [ch] for f in ("north", "south", "east", "west", "up", "down")}


GREEN_KNIGHT = local([
    # a crown of holly round the top of the head, berries among the leaves
    (-4, -5, -5.5, 8, 1, 4, 0, 26, {
        "up": ["hHBhjhHh", "j......j", "H......h", "hjHhBjHh"],
        "north": ["hHBhjBHh"], "south": ["jhHjhHjh"], "east": ["hBjh"], "west": ["hjBh"],
        "down": ["jjjjjjjj", "........", "........", "jjjjjjjj"]}),
    # three sprigs standing up from it: two leaves and a cluster of berries in the middle
    (-3, -6, -5, 1, 1, 1, 26, 26, one("h")),
    (-0.5, -6.2, -5.5, 1, 1, 1, 30, 26, one("B")),
    (2, -6, -5, 1, 1, 1, 34, 26, one("H")),
    # a short, full beard under the face, darker where it hangs underneath
    (-3, 1, -5.8, 6, 4, 1, 40, 26, {
        "north": ["NmNmmN", "mMmNmM", "MmMmMm", ".nMnM."], "south": ["MMMMMM", "MnMnMn", "nMnMnM", ".nnnn."],
        "east": ["m", "M", "M", "n"], "west": ["m", "M", "M", "n"], "up": ["mmmmmm"], "down": ["nnnnnn"]}),
    # the axe: its haft held out to the right from the front legs, the green-steel blade standing upright at its end
    (2.5, 3.5, -2.5, 5, 1, 1, 0, 34, {"north": ["lWwww"], "south": ["lWwww"], "up": ["lWwww"], "down": ["lWWWW"],
                                      "east": ["w"], "west": ["l"]}),
    (7.5, 1.5, -4, 1, 4, 3, 16, 34, {
        "east": [".SS", "SSs", "Sst", ".tT"], "west": ["SS.", "sSS", "tsS", "Tt."],
        "north": ["s", "s", "t", "T"], "south": ["S", "s", "t", "T"], "up": ["S", "s", "s"], "down": ["T", "T", "T"]}),
])

def strands(w, h, seed, ragged=True):
    """Long hair falling in strands: light and mid tones in narrow runs, darker toward the ends, ragged at the
    bottom where some strands are longer than others."""
    rows = []
    for y in range(h):
        r = ""
        for x in range(w):
            long = ((x * 7 + seed) % 4) + h - 3 if ragged else h - 1   # the row this strand ends on
            if y > long: r += "."; continue
            t = y / max(1, long)
            c = "1" if (x + seed) % 3 == 0 else "2"
            if t > .5: c = "3" if c == "2" else "2"
            if t > .85: c = "4" if c == "3" else "3"
            r += c
        rows.append(r)
    return rows


BANSHEE = local([
    # a pale, gaunt face uncovered under the veil: hollow eyes with a soul-blue light in them and a wide, wailing mouth
    (-3.5, -3, -5.3, 7, 6, 0, 40, 38, {"north": ["3232323", "PoqpqoP", "PppoppP", "PpoOopP", "PpoOopP", "PppoppP"]}),
    # a ragged veil over the head, falling past each side of the face
    (-4.1, -4.65, -5.5, 8, 0, 5, 0, 26, {"up": strands(8, 5, 1, False)[::-1], "down": strands(8, 5, 1, False)[::-1]}),
    (4.15, -4.6, -5.5, 0, 8, 5, 0, 38, {"east": strands(5, 8, 2), "west": strands(5, 8, 2)}),
    (-4.15, -4.6, -5.5, 0, 8, 5, 10, 38, {"east": strands(5, 8, 4), "west": strands(5, 8, 4)}),
    # its long tail streaming back over the body and out behind it as she flies
    (-1.5, -4.62, -0.5, 3, 0, 7, 28, 26, {"up": strands(3, 7, 3, False)[::-1], "down": strands(3, 7, 3, False)[::-1]}),
    (-1.5, -4.6, 6.5, 3, 7, 0, 20, 38, {"south": strands(3, 7, 5), "north": strands(3, 7, 5)}),
])

# ---------------------------------------------------------------- the set bees' essences (like Storm, Ember and Frost
# Essence: the Storm Essence orb redrawn in each set's colours, with motes drifting off it)
ESSENCE_PALS = {
    # Verdant Essence (Grove Bee): a deep moss-green orb, pale spores drifting off it
    "verdant_essence": {"0": "#1f3a12", "1": "#335c1d", "2": "#4f8a2c", "3": "#76b23e", "4": "#a9d763", "5": "#e4f6b0",
                        "a": "#e9f2a0", "A": "#9fcf55"},
    # Soul Essence (Wraith Bee): a dusk-purple orb, soul-blue wisps drifting off it
    "soul_essence": {"0": "#1e1236", "1": "#3a2366", "2": "#5c3a99", "3": "#8a5cc4", "4": "#b99ae6", "5": "#e6dcff",
                     "a": "#d8fbff", "A": "#8ff2ff"},
}


def essence(name):
    import batch1_items_art as b1
    from pix import draw
    pal = ESSENCE_PALS[name]
    clean = [r.replace("a", ".").replace("A", ".") for r in b1.STORM_ESSENCE]

    def motes(rows, pts):
        rows = [list(r) for r in rows]
        for (x, y), c in pts.items():
            rows[y][x] = c
        return ["".join(r) for r in rows]

    bright = dict(pal); bright.update({"2": pal["3"], "3": pal["4"]})
    return [draw(clean, pal), draw(motes(clean, {(11, 3): "A"}), pal),
            draw(motes(clean, {(11, 2): "a", (4, 3): "A"}), bright), draw(motes(clean, {(12, 1): "a", (4, 2): "a"}), pal)], \
        [(0, 16), (1, 4), (2, 4), (3, 4), (0, 10)]


EGGS = {"green_knight": ("grove", "Green Knight", GREEN_KNIGHT), "banshee": ("wraith", "Banshee", BANSHEE)}


def preview(tag="v1"):
    for sp in ("grove", "wraith"):
        s.write_species(sp, s.SCRATCH)
    geo = m.bee_geo()
    W, H = 250, 210
    compare = [("grove", "Grove Bee (new)"), ("wraith", "Wraith Bee (new)"), ("bloom", "Bloom Bee (its base)"),
               ("grave", "Grave Bee (its base)"), ("thunder", "Thunder Bee (a set bee)"), ("ghost", "Ghost Bee (from the Ghost Comb)")]
    sheet = Image.new("RGBA", (W * 6, 30 + H * 2 + 120 + 330), (139, 139, 139, 255))
    d = ImageDraw.Draw(sheet)
    for ci, (sp, label) in enumerate(compare):
        folder = s.SCRATCH / sp if sp in ("grove", "wraith") else s.MOD_TEX / sp
        tex = s.MOD_TEX.parent / "ghost_bee.png" if sp == "ghost" else folder / "bee.png"
        x = ci * W
        d.text((x + 8, 6), label, fill=(255, 255, 255, 255))
        for ri, (yaw, pitch) in enumerate(((28, -14), (200, -14))):
            sheet.alpha_composite(s.tile(geo, tex, size=(W - 10, H - 10), yaw=yaw, pitch=pitch, scale=12),
                                  (x, 24 + ri * H))
        if sp in ("grove", "wraith"):
            for k, nm in enumerate(("bee_angry.png", "bee_nectar.png")):
                sheet.alpha_composite(s.tile(geo, folder / nm, size=(110, 90), scale=6), (x + k * 115, 24 + 2 * H))
        small = s.tile(geo, tex, size=(60, 44), scale=2.2)
        sheet.alpha_composite(small.resize((150, 110), Image.NEAREST), (x + 40, 24 + 2 * H + 92))
    y = 24 + 2 * H + 120 + 90
    d.text((8, 24 + 2 * H + 96), "angry / with nectar", fill=(255, 255, 255, 255))
    d.text((8, y - 12), "Rare look-alikes", fill=(255, 255, 255, 255))
    for i, (egg, (bee, name, parts)) in enumerate(EGGS.items()):
        tex = e.combined(s.SCRATCH / bee / "bee.png", e.texture(parts), Path(f"/tmp/egg_b3_{egg}.png"))
        gp = e.geo(parts)
        for j, (yaw, pitch) in enumerate(((28, -14), (215, -18))):
            sheet.alpha_composite(m.geo_render.render(gp, tex, size=(W, 210), yaw=yaw, pitch=pitch, scale=12, center=(0, 5)),
                                  (i * 3 * W + j * W, y))
        sm = m.geo_render.render(gp, tex, size=(60, 50), yaw=28, pitch=-14, scale=2.2, center=(0, 5))
        sheet.alpha_composite(sm.resize((150, 125), Image.NEAREST), (i * 3 * W + 2 * W + 40, y + 40))
        d.text((i * 3 * W + 8, y + 4), f"{name} (rare {s.NAMES[bee]})", fill=(255, 255, 255, 255))
    # the two essences beside our others, at 8x
    items = m.ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/item"
    row = [("Verdant Essence (new)", essence("verdant_essence")[0][0]), ("Soul Essence (new)", essence("soul_essence")[0][0])]
    for n in ("storm_essence", "ember_essence", "frost_essence"):
        row.append((n.replace("_", " ").title(), Image.open(items / f"{n}.png").convert("RGBA").crop((0, 0, 16, 16))))
    big = Image.new("RGBA", (W * 6, 200), (139, 139, 139, 255)); dd = ImageDraw.Draw(big)
    for i, (label, im) in enumerate(row):
        big.alpha_composite(im.resize((128, 128), Image.NEAREST), (i * W + 40, 40)); dd.text((i * W + 8, 10), label, fill=(255, 255, 255, 255))
    full = Image.new("RGBA", (sheet.width, sheet.height + 200)); full.alpha_composite(sheet); full.alpha_composite(big, (0, sheet.height))
    sheet = full
    out = Path("/tmp/set_bees") / f"set_bees_{tag}.png"
    out.parent.mkdir(exist_ok=True)
    sheet.save(out)
    return out


if __name__ == "__main__":
    print(preview(next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v1")))
    if "--write" in sys.argv:
        for sp in ("grove", "wraith"):
            s.write_species(sp, s.MOD_TEX)
        for egg, (bee, _, parts) in EGGS.items():
            e.texture(parts).save(e.TEX / bee / f"{egg}.png")
        import batch1_effects_art as fx
        items = m.ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/item"
        for n in ESSENCE_PALS:
            frames, timing = essence(n)
            fx.write_anim(items, n, frames, timing)

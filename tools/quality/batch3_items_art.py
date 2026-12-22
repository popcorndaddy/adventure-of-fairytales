"""Items for Mystical Bees batch 3 (Moon and Frost Bees, the rare combinations), drawn to match the batch 3 bees.

Same rules as batches 1 and 2 (owner, 20 Dec): combs are Productive Bees' comb tinted in code; pollens are our pollen
shape recoloured; Frost Essence shares Storm Essence's orb so the essences read as one family. The Calm Hive upgrade
sits on Productive Bees' own upgrade badge, like its Productivity and Time upgrades. Ectoplasm and the Muffling Charm are
new, drawn by hand. The Rime Bee keeps batch 1's Frost comb and pollen (renamed); the storm-fed field reuses our
existing Charged Pollen.

    python3 tools/quality/batch3_items_art.py           # preview sheet
    python3 tools/quality/batch3_items_art.py --write   # also writes the textures into the mod, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch1_items_art as b1  # noqa: E402
import meadow_bee_colours as mc  # noqa: E402
from pix import draw  # noqa: E402

PB_UPGRADES = Path("/home/user/ref/pb/src/main/resources/assets/productivebees/textures/item/upgrades")

# comb tint (base, flecks), matched to each bee's body and stripes, or to the combination (Ghost: bone and soul fire)
COMBS = {"moon": ("#e1d9f1", "#7b4cbf"), "frost": ("#74ccf4", "#ffffff"), "ghost": ("#d6cdb4", "#6fe9f2"),
         "hush": ("#2a2833", "#d7dbe6")}

# pollen colours: edge, dark, mid, light, fleck, highlight
POLLENS = {
    "moon_pollen": ["#2a1648", "#4f2a87", "#7b4cbf", "#b99be6", "#f2c94c", "#f3effb"],    # Moon Bee
    "mist_pollen": ["#4a4f57", "#7f8792", "#b8bec6", "#e9ecef", "#ffc98f", "#ffffff"],    # steam garden: grey steam, a warm fleck
    "hush_pollen": ["#0d0c12", "#25222f", "#46415a", "#7c7690", "#d7dbe6", "#f2f4fa"],    # silent grove
}

FROST_ESSENCE_PAL = {"0": "#123a63", "1": "#1f5f9a", "2": "#3f97d6", "3": "#7fcdf5", "4": "#c4ecfc", "5": "#ffffff",
                     "a": "#e9fbff", "A": "#9fe3ff"}

# a ghostly drop of goo with a wisp rising off it, in ghost green (kept apart from the cyan Frost Essence)
ECTOPLASM_PAL = {"o": "#1d4a3a", "d": "#2c7a5a", "m": "#4fbf8c", "l": "#97eebc", "h": "#dcffe8", "w": "#ffffff"}
ECTOPLASM = [
    "................",
    "........h.......",
    ".......lh.......",
    "........l.......",
    "......ooooo.....",
    "....oommmlloo...",
    "...odmmllhhlo...",
    "..odmmlhhwhllo..",
    "..odmmlllhllmo..",
    "..odmmmllllmmo..",
    "..oddmmmmmmmdo..",
    "...oddmmmmmddo..",
    "...o.oddddddo...",
    "...d..oo.o.o....",
    "...o.......d....",
    "................"]

# The Muffling Charm. The first try (a sleeping face) read as a smile (owner, 22 Dec); of a wrapped bell and fading
# rings, the owner chose the rings ("Fading rings").
CHARM_PAL = {"c": "#7a6a5a", "C": "#4f4338", "D": "#0b171d", "R": "#1f3b48", "M": "#2a6f70", "s": "#e2e6ef",
             "S": "#a9b0c2"}
# B: a sculk disc with a sound fading out in rings, bright at its source and gone by the edge
CHARM_RINGS = [
    "................",
    ".......cc.......",
    "......c..C......",
    "......c..C......",
    ".......CC.......",
    ".....DDDDDD.....",
    "....DRRRRMRD....",
    "...DRRSRRRMRD...",
    "...DRSRRMRRMD...",
    "...DsSRRMRRMD...",
    "...DRSRRMRRMD...",
    "...DRRSRRRMRD...",
    "....DRRRRMRD....",
    ".....DDDDDD.....",
    "................",
    "................"]

# the Calm Hive upgrade's mark on Productive Bees' badge: a soft cloud of mist (8 by 8, at the badge's middle)
CALM_PAL = {"a": "#5aa3b3", "A": "#a9dde6", "w": "#e9f8fb"}
CALM_MARK = [
    "........",
    "...aa...",
    "..aAAa..",
    ".aAwwAa.",
    "aAAAAAAa",
    ".aaaaaa.",
    "..aAa...",
    "...a....."[:8]]


def calm_upgrade():
    base = Image.open(PB_UPGRADES / "base.png").convert("RGBA").crop((0, 0, 16, 16))
    base.alpha_composite(draw(CALM_MARK, CALM_PAL), (4, 4))
    return base


def build():
    out = {}
    for sp, (base, hi) in COMBS.items():
        out[f"{sp}_comb"] = mc.comb({"comb": base, "comb_hi": hi})
    for name, cols in POLLENS.items():
        out[name] = b1.recolour(b1.ITEMS / "bloom_pollen.png", b1.POLLEN_OLD, cols)
    out["frost_essence"] = draw(b1.STORM_ESSENCE, FROST_ESSENCE_PAL)
    out["ectoplasm"] = draw(ECTOPLASM, ECTOPLASM_PAL)
    out["calm_hive_upgrade"] = calm_upgrade()
    out["muffling_charm"] = draw(CHARM_RINGS, CHARM_PAL)
    return out


def sheet(imgs, tag="v1"):
    refs = [("Rime comb (batch 1 Frost)", None), ("Rime pollen (batch 1 Frost)", b1.ITEMS / "frost_pollen.png"),
            ("our Charged Pollen", b1.ITEMS / "charged_pollen.png"), ("our Storm Essence", b1.ITEMS / "storm_essence.png"),
            ("PB Productivity upgrade", PB_UPGRADES / "productivity.png"), ("our Soul Wax", b1.ITEMS / "soul_wax.png")]
    rime = mc.comb({"comb": b1.COMBS["frost"][0], "comb_hi": b1.COMBS["frost"][1]})
    entries = list(imgs.items())
    for n, p in refs:
        if p is None:
            entries.append((n, rime))
        elif p.exists():
            entries.append((n, Image.open(p).convert("RGBA").crop((0, 0, 16, 16))))
    W, cols = 160, 7
    rows = (len(entries) + cols - 1) // cols
    sh = Image.new("RGBA", (W * cols, 200 * rows + 24), (139, 139, 139, 255))
    d = ImageDraw.Draw(sh)
    for i, (name, im) in enumerate(entries):
        x, y = (i % cols) * W, (i // cols) * 200
        d.text((x + 6, y + 4), name.replace("_", " "), fill=(255, 255, 255, 255))
        sh.alpha_composite(im.resize((96, 96), Image.NEAREST), (x + 6, y + 20))
        slot = Image.new("RGBA", (36, 36), (139, 139, 139, 255))
        ImageDraw.Draw(slot).rectangle((0, 0, 35, 35), outline=(55, 55, 55, 255))
        slot.alpha_composite(im.resize((32, 32), Image.NEAREST), (2, 2))
        sh.alpha_composite(slot, (x + 6, y + 124))
        sh.alpha_composite(im, (x + 56, y + 134))
    d.text((6, 200 * rows + 6), "Each: 6x, in a slot at 2x GUI scale, true size. The last six are existing items and "
           "Productive Bees' upgrade, for comparison.", fill=(255, 255, 255, 255))
    p = b1.PREVIEW / f"batch3_items_{tag}.png"
    sh.save(p)
    return p


def write(imgs):
    for name, im in imgs.items():
        if not name.endswith("_comb"):
            im.save(b1.ITEMS / f"{name}.png")


# Ectoplasm (owner, 22 Dec: "should have like little 'souls' flying through it every now and then"): now and then a
# small pale soul rises through the goo and out of its wisp
# two souls, a little apart; each is a 2 by 2 wisp, white over soul-fire cyan, so it shows against the pale goo
SOUL_PATHS = [[(5, 10), (6, 9), (6, 8), (7, 7), (7, 6), (8, 5), (8, 3), (8, 1)],
              [None, None, None, (9, 10), (9, 9), (10, 8), (9, 7), (9, 6), (8, 5), (8, 3), (8, 1)]]


def ectoplasm_frames():
    import batch1_effects_art as fx
    base = draw(ECTOPLASM, ECTOPLASM_PAL)
    steps = max(len(p) for p in SOUL_PATHS)
    frames = [base]
    for i in range(steps):
        f = base
        for path in SOUL_PATHS:
            pt = path[i] if i < len(path) else None
            if pt is None:
                continue
            x, y = pt
            f = fx.dots(f, [(x, y), (x + 1, y)], "#ffffff", only_clear=False)
            f = fx.dots(f, [(x, y + 1), (x + 1, y + 1)], "#4fd8e6", only_clear=False)
        frames.append(f)
    timing = [(0, 50)] + [(i + 1, 2) for i in range(steps)] + [(0, 30)]
    return frames, timing


def ectoplasm_gif(tag="v1"):
    import batch1_effects_art as fx
    frames, timing = ectoplasm_frames()
    seq = fx.frames_from(timing, frames)
    pics = []
    for f in seq:
        bg = Image.new("RGBA", (16, 16), (139, 139, 139, 255))
        bg.alpha_composite(f)
        pics.append(bg.resize((160, 160), Image.NEAREST).convert("P", palette=Image.ADAPTIVE))
    p = b1.PREVIEW / f"batch3_ectoplasm_{tag}.gif"
    pics[0].save(p, save_all=True, append_images=pics[1:], duration=50, loop=0, disposal=2)
    return p


if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v1")
    imgs = build()
    print(sheet(imgs, tag))
    print(ectoplasm_gif(tag))
    if "--write" in sys.argv:
        write(imgs)


# ---------------------------------------------------------------- subtle effects, as batches 1 and 2 have
def _fx():
    import batch1_effects_art as fx
    return fx


def moon_pollen_fx():
    """The gold flecks glint in turn, with a small cross of light."""
    fx = _fx()
    base = build()["moon_pollen"]
    f1 = fx.dots(base, [(2, 1)], "#fff6c8", only_clear=False)
    f1 = fx.dots(f1, [(2, 0), (1, 1), (3, 1)], "#f2c94c")
    f2 = fx.dots(base, [(14, 7)], "#fff6c8", only_clear=False)
    f2 = fx.dots(f2, [(14, 6), (13, 7), (15, 7), (14, 8)], "#f2c94c")
    return [base, f1, f2], [(0, 40), (1, 4), (0, 30), (2, 4), (0, 10)]


def mist_pollen_fx():
    """A wisp of steam lifts off the top and fades."""
    fx = _fx()
    base = build()["mist_pollen"]
    f1 = fx.dots(base, [(11, 0)], "#e9ecef")
    f2 = fx.dots(base, [(12, 0)], "#b8bec6")
    f3 = fx.dots(fx.dots(base, [(10, 0)], "#e9ecef"), [(3, 2)], "#b8bec6")
    return [base, f1, f2, f3], [(0, 24), (1, 4), (2, 4), (0, 16), (3, 4), (0, 8)]


def hush_pollen_fx():
    """A slow, faint pulse, the way sculk breathes."""
    fx = _fx()
    base = build()["hush_pollen"]
    e, dk, md, lt, fl, hi = [fx.rgb(c) for c in POLLENS["hush_pollen"]]
    return [base, fx.remap(base, {md: "#5d5776", lt: "#a39dbb"})], None


def frost_essence_fx():
    """Frost motes drift off the orb, like the Storm and Ember Essences' sparks."""
    clean = [r.replace("a", ".").replace("A", ".") for r in b1.STORM_ESSENCE]

    def motes(rows, pts):
        rows = [list(r) for r in rows]
        for (x, y), c in pts.items():
            rows[y][x] = c
        return ["".join(r) for r in rows]

    pal = FROST_ESSENCE_PAL
    bright = dict(pal); bright.update({"2": pal["3"], "3": pal["4"]})
    return [draw(clean, pal), draw(motes(clean, {(11, 3): "A"}), pal),
            draw(motes(clean, {(11, 2): "a", (4, 3): "A"}), bright), draw(motes(clean, {(12, 1): "a", (4, 2): "a"}), pal)], \
        [(0, 16), (1, 4), (2, 4), (3, 4), (0, 10)]


def charm_fx():
    """A sound fading out: the rings light up from the source outward, then go quiet."""
    up = lambda rows, ch, to: [r.replace(ch, to) for r in rows]
    pal = dict(CHARM_PAL); pal.update({"L": "#e2e6ef", "K": "#7fc2c0"})
    f0 = draw(CHARM_RINGS, pal)
    f1 = draw(up(CHARM_RINGS, "S", "L"), pal)
    f2 = draw(up(up(CHARM_RINGS, "M", "K"), "S", "S"), pal)
    return [f0, f1, f2], [(0, 40), (1, 3), (2, 3), (0, 20)]


def anims():
    return {"moon_pollen": (*moon_pollen_fx(), None), "mist_pollen": (*mist_pollen_fx(), None),
            "hush_pollen": (*hush_pollen_fx(), None), "frost_essence": (*frost_essence_fx(), None),
            "ectoplasm": (*ectoplasm_frames(), None), "muffling_charm": (*charm_fx(), None)}


def anim_sheet_gif(tag="v1"):
    fx = _fx()
    a = anims()
    seqs = {n: fx.frames_from(t, f) for n, (f, t, _) in a.items()}
    n_frames = max(len(sq) for sq in seqs.values())
    W = 150
    pics = []
    for i in range(n_frames):
        sh = Image.new("RGBA", (W * len(a), 170), (139, 139, 139, 255))
        d = ImageDraw.Draw(sh)
        for j, name in enumerate(a):
            sq = seqs[name]
            bg = Image.new("RGBA", (16, 16), (139, 139, 139, 255))
            bg.alpha_composite(sq[i % len(sq)])
            sh.alpha_composite(bg.resize((128, 128), Image.NEAREST), (j * W + 11, 26))
            d.text((j * W + 8, 6), name.replace("_", " "), fill=(255, 255, 255, 255))
        pics.append(sh.convert("P", palette=Image.ADAPTIVE))
    p = b1.PREVIEW / f"batch3_effects_{tag}.gif"
    pics[0].save(p, save_all=True, append_images=pics[1:], duration=50, loop=0, disposal=2)
    return p


def write_anims():
    fx = _fx()
    for name, (frames, timing, _) in anims().items():
        fx.write_anim(b1.ITEMS, name, frames, timing)


if __name__ == "__main__" and "--effects" in sys.argv:
    print(anim_sheet_gif(tag))
if __name__ == "__main__" and "--write" in sys.argv:
    write_anims()

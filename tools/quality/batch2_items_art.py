"""Items for Mystical Bees batch 2 (Cinder, Ember, Grave, Echo), drawn to match the batch 2 bees.

Same rules as batch 1 (owner, 20 Dec): combs are Productive Bees' comb tinted in code; pollens are our pollen shape
recoloured; essences share Storm Essence's orb so the family reads as one; waxes share Glow Wax's lump (the owner's
reference). Ember Honey is a new bottle, drawn by hand in vanilla's bottle shapes (cork, thin neck, round body,
pale glass edge), filled with ember-orange honey.

    python3 tools/quality/batch2_items_art.py           # preview sheet
    python3 tools/quality/batch2_items_art.py --write   # also writes the textures into the mod, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch1_items_art as b1  # noqa: E402
import batch1_effects_art as fx  # noqa: E402
import meadow_bee_colours as mc  # noqa: E402
from pix import draw  # noqa: E402

# comb tint (base, flecks), matched to each bee's body and stripes
COMBS = {"cinder": ("#a89a91", "#f47c2c"), "ember": ("#ffb53d", "#9e1a16"), "grave": ("#8a6f5c", "#6fe9f2"),
         "echo": ("#1f3b48", "#4fe3d6")}

# pollen colours: edge, dark, mid, light, fleck, highlight
POLLENS = {
    "ember_pollen": ["#5a1808", "#9e2e10", "#e0581c", "#ffa040", "#ffe07a", "#fff2c0"],   # Cinder Bee
    "echo_pollen": ["#04181c", "#0b3a40", "#127a78", "#27c2b8", "#a9fff5", "#e0fffb"],    # Echo Bee
}

EMBER_ESSENCE_PAL = {"0": "#5a1205", "1": "#9e2a0c", "2": "#e0561a", "3": "#ff8f2e", "4": "#ffc85a", "5": "#fff1b8",
                     "a": "#ffd36b", "A": "#ff7a1e"}

# Soul Wax: Glow Wax's lump in bone-grey wax, with soul-fire glints
SOUL_WAX_PAL = {"0": "#3b342c", "1": "#5e554a", "2": "#8a7f70", "3": "#b3a895", "4": "#d6ccb8", "5": "#ece4d2",
                "6": "#fffaf0", "q": "#6fe9f2"}
SOUL_GLINTS = [(6, 7, "q"), (10, 9, "q"), (8, 11, "q")]

EMBER_HONEY_PAL = {"c": "#c98a52", "C": "#8f5a2e", "g": "#d7ecf7", "G": "#a9cbe3", "E": "#6d93b8",
                   "w": "#ffffff", "h": "#ffe08a", "a": "#ffb03a", "o": "#f07a1e", "r": "#c4421a", "R": "#8a2410"}
EMBER_HONEY = [
    "................",
    "................",
    ".......ccC......",
    "......cccCC.....",
    "......EGgGE.....",
    ".......EgE......",
    ".......EgE......",
    "......EgaoE.....",
    ".....EghaaoE....",
    "....EgwhaaorE...",
    "....EghaaoorE...",
    "....EGaaoorrE...",
    "....EGaoorrRE...",
    ".....EGorrRE....",
    "......EEEEE.....",
    "................"]


def soul_wax():
    grid = [list(r) for r in fx.WAX_A]
    for x, y, ch in SOUL_GLINTS:
        if grid[y][x] not in ".0":
            grid[y][x] = ch
    return draw(["".join(r) for r in grid], SOUL_WAX_PAL)


def build():
    out = {}
    for sp, (base, hi) in COMBS.items():
        out[f"{sp}_comb"] = mc.comb({"comb": base, "comb_hi": hi})
    for name, cols in POLLENS.items():
        out[name] = b1.recolour(b1.ITEMS / "bloom_pollen.png", b1.POLLEN_OLD, cols)
    out["ember_essence"] = draw(b1.STORM_ESSENCE, EMBER_ESSENCE_PAL)
    out["ember_honey"] = draw(EMBER_HONEY, EMBER_HONEY_PAL)
    out["soul_wax"] = soul_wax()
    return out


def sheet(imgs):
    from PIL import ImageDraw
    refs = [("our Storm Essence", b1.ITEMS / "storm_essence.png"), ("our Glow Wax", b1.ITEMS / "glow_wax.png"),
            ("our Bloom Pollen", b1.ITEMS / "bloom_pollen.png"), ("vanilla honeycomb", b1.VANILLA / "item/honeycomb.png")]
    entries = list(imgs.items()) + [(n, Image.open(p).convert("RGBA").crop((0, 0, 16, 16))) for n, p in refs if p.exists()]
    W, cols = 150, 7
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
    d.text((6, 200 * rows + 6), "Each: 6x, in a slot at 2x GUI scale, true size. Combs are Productive Bees' comb with our tint; "
           "the last row is our approved items and vanilla for comparison.", fill=(255, 255, 255, 255))
    p = b1.PREVIEW / "batch2_items_v1.png"
    sh.save(p)
    return p


def write(imgs):
    for name, im in imgs.items():
        if not name.endswith("_comb"):
            im.save(b1.ITEMS / f"{name}.png")


if __name__ == "__main__":
    imgs = build()
    print(sheet(imgs))
    if "--write" in sys.argv:
        write(imgs)


# ---------------------------------------------------------------- subtle effects (owner, 20 Dec: storm items flicker,
# "anything else that makes sense should get their own subtle effects as well")
def ember_pollen():
    base = build()["ember_pollen"]
    e, dk, md, lt, fl, hi = [fx.rgb(c) for c in POLLENS["ember_pollen"]]
    glow = {dk: "#e0581c", md: "#ffa040", lt: "#ffe07a"}
    f1 = fx.remap(base, glow, (8, 1, 13, 7))                    # one ball flares
    f2 = fx.dots(fx.remap(base, {md: "#f47a2a", lt: "#ffc860"}, (8, 1, 13, 7)), [(11, 0)], "#ffd36b")   # a spark lifts off
    f3 = fx.dots(base, [(12, 0)], "#ff8a3a")
    return [base, f1, f2, f3], [(0, 30), (1, 3), (2, 3), (3, 3), (0, 20)]


def ember_essence():
    pal = EMBER_ESSENCE_PAL
    clean = [r.replace("a", ".").replace("A", ".") for r in b1.STORM_ESSENCE]

    def sparks(rows, pts):
        rows = [list(r) for r in rows]
        for (x, y), c in pts.items():
            rows[y][x] = c
        return ["".join(r) for r in rows]

    bright = dict(pal); bright.update({"1": pal["2"], "2": pal["3"], "3": pal["4"], "4": pal["5"]})
    f0 = draw(clean, pal)
    f1 = draw(sparks(clean, {(11, 3): "A"}), pal)               # embers drift up off the orb
    f2 = draw(sparks(clean, {(11, 2): "a", (4, 3): "A"}), bright)
    f3 = draw(sparks(clean, {(12, 1): "a", (4, 2): "a"}), pal)
    return [f0, f1, f2, f3], [(0, 14), (1, 4), (2, 4), (3, 4), (0, 10)]


def echo_pollen():
    base = build()["echo_pollen"]
    e, dk, md, lt, fl, hi = [fx.rgb(c) for c in POLLENS["echo_pollen"]]
    lit = fx.remap(base, {dk: "#127a78", md: "#27c2b8", lt: "#7ff5ea"})
    return [base, lit], None                                     # a slow sculk pulse


def soul_wax_glow():
    base = soul_wax()
    lit = fx.dots(base, [(x, y) for x, y, _ in SOUL_GLINTS], "#c9fbff", only_clear=False)
    return [base, lit], None


def ember_comb_glow():
    return fx.comb_overlay([[(6, 6), (10, 9)], [(6, 6), (10, 9), (8, 4)], [(8, 4)]],
                           ["#ffd36b", "#ffe9a0", "#ffd36b"], [(0, 28), (1, 5), (2, 6), (3, 5), (0, 12)])


def anims():
    combs = build()
    return {"ember_pollen": (*ember_pollen(), None), "ember_essence": (*ember_essence(), None),
            "echo_pollen": (*echo_pollen(), None), "soul_wax": (*soul_wax_glow(), None),
            "ember_comb_glow": (*ember_comb_glow(), combs["ember_comb"])}


def anim_sheet_gif():
    """All the effects side by side as one looping GIF, 8x, on Minecraft gray."""
    from PIL import ImageDraw
    a = anims()
    seqs = {n: fx.frames_from(t, f) for n, (f, t, _) in a.items()}
    n_frames = max(len(s) for s in seqs.values())
    W = 150
    pics = []
    for i in range(n_frames):
        sh = Image.new("RGBA", (W * len(a), 170), (139, 139, 139, 255))
        d = ImageDraw.Draw(sh)
        for j, (name, (_, _, under)) in enumerate(a.items()):
            seq = seqs[name]
            bg = Image.new("RGBA", (16, 16), (139, 139, 139, 255))
            if under is not None: bg.alpha_composite(under)
            bg.alpha_composite(seq[i % len(seq)])
            sh.alpha_composite(bg.resize((128, 128), Image.NEAREST), (j * W + 11, 26))
            d.text((j * W + 8, 6), name.replace("_", " "), fill=(255, 255, 255, 255))
        pics.append(sh.convert("P", palette=Image.ADAPTIVE))
    p = b1.PREVIEW / "batch2_effects_v1.gif"
    pics[0].save(p, save_all=True, append_images=pics[1:], duration=50, loop=0, disposal=2)
    return p


def write_anims():
    """The approved effects (owner, 22 Dec: "Add them"): animated strips with .mcmeta, over the static textures."""
    for name, (frames, timing, _) in anims().items():
        fx.write_anim(b1.ITEMS, name, frames, timing)


if __name__ == "__main__" and "--effects" in sys.argv:
    print(anim_sheet_gif())
if __name__ == "__main__" and "--write" in sys.argv:
    write_anims()

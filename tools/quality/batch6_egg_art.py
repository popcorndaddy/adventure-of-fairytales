"""The Ancient Bee's rare look-alike (owner, 23 Dec: "it should more resemble a mummy, but maybe that can be its secret
variant since it has to be revived"): the Mummy.

The terracotta Ancient Bee wrapped in old linen bandages: one shell a size bigger than the body, so the wrapping reads
as bulk, its strips running on a slant with the clay showing through the gaps, one glowing amber eye peeking out
between two strips, and a loose end of bandage trailing behind it. Studied from vanilla's husk (desert-faded cloth and
skin) and the bee's own face; nothing copied. Built like the other look-alikes in easter_egg_art.py: boxes over
Productive Bees' own bee model, the texture holding only accessory pixels at v 26 and below.

    python3 tools/quality/batch6_egg_art.py           # preview sheet
    python3 tools/quality/batch6_egg_art.py --write   # writes the texture and EggParts.java, after approval

Model space as in easter_egg_art.py: body x -3.5..3.5, y -4..3 (top is y -4), z -5..5 (front is z -5).
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch6_ancient_art  # noqa: E402,F401  (adds the terracotta look to species_bee_art)
import easter_egg_art as e  # noqa: E402
import meadow_bee_art as m  # noqa: E402
import species_bee_art as s  # noqa: E402

LOCAL = {
    # linen bandages, lit to edge (pale and dusty, from vanilla's husk cloth)
    "1": "#f2e8cf", "2": "#e2d4b1", "3": "#cbb990", "4": "#a8966c", "5": "#7e6d4c",
    # the terracotta body showing through the gaps
    "t": "#a95b43", "T": "#874432",
    # the eye: dark hollow and its amber glow
    "e": "#2b1812", "i": "#ffcf5a",
}


def linen(w, h, off=0, eye=None, gaps=()):
    """Wraps of bandage two pixels wide, each lit along its top and shaded where the next one overlaps it, stepping
    down one pixel every four across so they run on a slight slant; the clay shows through in a few gaps."""
    def px(x, y):
        if eye and (x, y) in eye: return eye[(x, y)]
        if (x, y) in gaps: return "T" if y >= h - 2 else "t"
        row = (y + (x + off) // 4) % 3   # 0: lit top of a wrap, 1: its middle, 2: the shadow under the wrap above
        c = "1" if row == 0 else "2" if row == 1 else "4"
        if y >= h - 2 and c != "4": c = "3"   # the underside is darker
        if x in (0, w - 1) and c == "1": c = "2"
        return c
    return ["".join(px(x, y) for x in range(w)) for y in range(h)]


EYE = {(5, 3): "e", (6, 3): "e", (5, 4): "i", (6, 4): "e"}   # one eye peeking out; the other is wrapped
SHELL = (-4, -4.5, -5.5, 8, 8, 11, 0, 26, {
    "north": linen(8, 8, 1, EYE, {(1, 6)}), "south": linen(8, 8, 3, gaps={(5, 2)}),
    "east": linen(11, 8, 0, gaps={(3, 4), (8, 1)}), "west": linen(11, 8, 2, gaps={(6, 5)}),
    "up": linen(8, 11, 1, gaps={(2, 7)}), "down": linen(8, 11, 3)})
FLAP = (1.5, 1, 5.55, 2, 5, 0, 40, 26, {"south": linen(2, 5, 1), "north": linen(2, 5, 1)})   # the loose end behind it

_KEY = {k: chr(0xE100 + i) for i, k in enumerate(LOCAL)}
e.PAL.update({_KEY[k]: v for k, v in LOCAL.items()})


def local(parts):
    def row(r):
        return "".join(_KEY.get(c, c) if c != "." else c for c in r)
    return [(*p[:8], {f: [row(r) for r in g] for f, g in p[8].items()}) for p in parts]


MUMMY = local([SHELL, FLAP])
EGGS = {"mummy": ("ancient", "Mummy", MUMMY)}


def preview(tag="v1"):
    s.write_species("ancient_b", s.SCRATCH)
    base = s.SCRATCH / "ancient_b" / "bee.png"
    tex = e.combined(base, e.texture(MUMMY), Path("/tmp/egg6_mummy.png"))
    gp = e.geo(MUMMY)
    W, H = 280, 230
    sheet = Image.new("RGBA", (W * 4, H + 20), (139, 139, 139, 255))
    d = ImageDraw.Draw(sheet)
    for j, (label, yaw, pitch) in enumerate((("front", 28, -14), ("back", 215, -18), ("side", 100, -8))):
        d.text((j * W + 8, 6), f"Mummy (rare Ancient Bee), {label}", fill=(255, 255, 255, 255))
        sheet.alpha_composite(m.geo_render.render(gp, tex, size=(W, H - 24), yaw=yaw, pitch=pitch, scale=13,
                                                  center=(0, 5)), (j * W, 22))
    small = m.geo_render.render(gp, tex, size=(60, 50), yaw=28, pitch=-14, scale=2.2, center=(0, 5))
    sheet.alpha_composite(small.resize((180, 150), Image.NEAREST), (3 * W + 50, 30))
    d.text((3 * W + 8, H), "right: a few blocks away, shown 3x", fill=(255, 255, 255, 255))
    out = m.PREVIEW / f"mummy_bee_{tag}.png"
    sheet.save(out)
    return out


if __name__ == "__main__":
    print(preview(next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v1")))
    if "--write" in sys.argv:
        for egg, (bee, _, parts) in EGGS.items():
            e.texture(parts).save(e.TEX / bee / f"{egg}.png")

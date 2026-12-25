"""Rare look-alikes for batch 3 (owner, 22 Dec, of Moon Rabbit, Sleepyhead and Snow Queen: "Sleepyhead"; then "jack
frost should be for the frost bee, you can make the rime bee like the snow queen"; a Snow Queen made into a Frost Bee
becomes Jack Frost: "Yes, becomes Jack Frost").

Sleepyhead (Moon Bee): a soft nightcap, deep night blue with little gold stars, a white fur band, its point curling
over to one side with the pom-pom hanging by its cheek, and its eyes closed. In game it gives off a small Zz now and
then while it rests.
Snow Queen (Rime Bee): a crown of ice spikes, tallest in the middle, and a white frost cape with a fur collar and pale
blue snowflakes, hanging over its tail. Jack Frost (easter_egg_art.py) moves to the Frost Bee unchanged. Built like
the other look-alikes in easter_egg_art.py: a few small boxes over Productive Bees' own bee model, the texture holding
only accessory pixels at v 26 and below. Studied from vanilla's wool and the bee's own face; nothing copied.

    python3 tools/quality/batch3_egg_art.py           # preview sheet
    python3 tools/quality/batch3_egg_art.py --write   # writes the texture, after approval

Model space as in easter_egg_art.py: body x -3.5..3.5, y -4..3 (top is y -4), z -5..5 (front is z -5).
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch3_bee_art as bb  # noqa: E402
import easter_egg_art as e  # noqa: E402
import meadow_bee_art as m  # noqa: E402

# Batch 3's own colours. easter_egg_art keeps one shared palette for every look-alike, so these letters are moved to
# private characters (local()) before they reach it, and never change another look-alike's colours.
LOCAL = {
    # the cap: night blue, lit to shaded, and its gold stars (the Moon Bee's crescent gold)
    "1": "#575cb8", "2": "#4a4fa8", "3": "#3a3d8a", "4": "#2b2d6a", "*": "#f2c94c",
    # white fur band and pom-pom
    "f": "#f6f4fb", "F": "#dcd8ec", "G": "#b9b4d4",
    # closed eyes: lids in the Moon Bee's own body colours, a soft dark lash line
    "l": "#e1d9f1", "L": "#c9bde3", "k": "#3b2a5c",
}


def fill(w, h, fn):
    return ["".join(fn(x, y) for x in range(w)) for y in range(h)]


def cap(w, h, stars=()):
    return fill(w, h, lambda x, y: "*" if (x, y) in stars else "1" if y == 0 else "4" if x == w - 1 else
                "3" if y == h - 1 else "2")


def fur(w, h):
    """Soft white fur: lit, a little shade in places, darker along the bottom and the right edge."""
    return fill(w, h, lambda x, y: "G" if (y == h - 1 and h > 1) or (x == w - 1 and w > 2) else
                "F" if (x + 2 * y) % 3 == 2 else "f")


def faces(w, h, d, side, top=None):
    return {"north": side(w, h), "south": side(w, h), "east": side(d, h), "west": side(d, h),
            "up": (top or side)(w, d), "down": (top or side)(w, d)}


LIDS = ["       ", "       ", "ll   ll", "LL   LL", "kk   kk", "       ", "       "]

SLEEPYHEAD = [
    (-3.5, -5, -5.5, 7, 1, 5, 0, 26, faces(7, 1, 5, fur)),                                    # fur band
    (-3, -7, -5, 6, 2, 4, 24, 26, {**faces(6, 2, 4, cap), "north": cap(6, 2, {(1, 1)}),
                                     "west": cap(4, 2, {(2, 0)})}),                            # the cap
    (-1, -9, -4.5, 4, 2, 3, 44, 26, {**faces(4, 2, 3, cap), "north": cap(4, 2, {(2, 1)})}),   # narrowing, leaning over
    (1.5, -10, -4, 3, 1, 2, 0, 33, faces(3, 1, 2, cap)),                                      # its point
    (3.5, -10, -4, 2, 4, 2, 10, 33, faces(2, 4, 2, cap)),                                     # curling down the side
    (3.5, -6, -4, 2, 2, 2, 18, 33, faces(2, 2, 2, fur)),                                      # pom-pom by its cheek
    (-3.5, -4, -5.1, 7, 7, 0, 30, 33, {"north": [r.replace(" ", ".") for r in LIDS]}),        # eyes closed
]

LOCAL.update({
    # ice crown, from vanilla's packed and blue ice: bright tip to deep edge
    "6": "#f4fbff", "7": "#bfe9fb", "8": "#7fcbeb", "9": "#4fa6cf",
    # the cape: frost white, its shade, pale blue snowflakes
    "c": "#eef6fc", "C": "#cfe2f1", "+": "#8fcbea",
})


def ice(w, h):
    return fill(w, h, lambda x, y: "6" if y == 0 else "9" if y == h - 1 or x == w - 1 else "7" if (x + y) % 2 else "8")


def spike(h):
    """An ice spike: bright at the tip, deeper toward the band."""
    side = ["6" if y == 0 else "7" if y < h - 1 else "8" for y in range(h)] if h > 1 else ["7"]
    return {**{f: side for f in ("north", "south", "east", "west")}, "up": ["6"], "down": ["9"]}


def cape(w, h, flakes=(), hem=False):
    """Frost white with pale blue snowflakes; the hanging part has an ice-blue hem."""
    return fill(w, h, lambda x, y: "+" if (x, y) in flakes else "8" if hem and y == h - 1 else
                "C" if x in (0, w - 1) or y == h - 1 else "c")


SNOW_QUEEN_RAW = [
    (-3.5, -5, -5.5, 7, 1, 4, 0, 26, faces(7, 1, 4, ice)),                     # crown band
    (-0.5, -8, -5.5, 1, 3, 1, 22, 26, spike(3)),                                # middle spike, tallest
    (-2.5, -7, -5.5, 1, 2, 1, 26, 26, spike(2)), (1.5, -7, -5.5, 1, 2, 1, 30, 26, spike(2)),
    (-3.5, -6, -5.5, 1, 1, 1, 34, 26, spike(1)), (2.5, -6, -5.5, 1, 1, 1, 38, 26, spike(1)),
    (-3.5, -5, -2, 7, 1, 2, 36, 34, faces(7, 1, 2, fur)),                        # fur collar
    (-3, -4.05, -0.5, 6, 0, 5, 0, 34, {"up": cape(6, 5, {(1, 1), (4, 3)}), "down": cape(6, 5)}),
    (-3, -4, 5.05, 6, 5, 0, 24, 34, {"south": cape(6, 5, {(1, 1), (4, 2), (2, 3)}, True), "north": cape(6, 5, hem=True)}),
]
_KEY = {k: chr(0xE000 + i) for i, k in enumerate(LOCAL)}
e.PAL.update({_KEY[k]: v for k, v in LOCAL.items()})


def local(parts):
    """The same boxes with this file's palette letters moved to their private characters ('.' stays clear)."""
    def row(r):
        return "".join(_KEY.get(c, c) if c != "." else c for c in (r if isinstance(r, str) else "".join(r)))
    return [(*p[:8], {f: [row(r) for r in g] for f, g in p[8].items()}) for p in parts]


SLEEPYHEAD = local(SLEEPYHEAD)
SNOW_QUEEN = local(SNOW_QUEEN_RAW)
# texture folder in the mod (the bee's name), the name, the boxes
EGGS = {"sleepyhead": ("moon", "Sleepyhead", SLEEPYHEAD), "snow_queen": ("rime", "Snow Queen", SNOW_QUEEN)}
# for the preview: the bee look each is drawn on, by its species art key
SHOWN = [("sleepyhead", "Sleepyhead (rare Moon Bee)", "moon", SLEEPYHEAD),
         ("snow_queen", "Snow Queen (rare Rime Bee)", "rime", SNOW_QUEEN),
         ("jack_frost", "Jack Frost (rare Frost Bee)", "frost", e.JACK)]


def bee_tex(key):
    bb.s.write_species(key, bb.s.SCRATCH)
    return bb.s.SCRATCH / key / "bee.png"


def preview(tag="v3"):
    W, H = 280, 230
    sheet = Image.new("RGBA", (W * 4, H * 3 + 20), (139, 139, 139, 255))
    d = ImageDraw.Draw(sheet)
    for r, (egg, name, bee, parts) in enumerate(SHOWN):
        tex = e.combined(bee_tex(bee), e.texture(parts), Path(f"/tmp/egg3_{egg}.png"))
        gp = e.geo(parts)   # one shared file, so made just before each render
        y = r * H
        for j, (label, yaw, pitch) in enumerate((("front", 28, -14), ("back", 215, -18), ("side", 100, -8))):
            d.text((j * W + 8, y + 6), f"{name}, {label}", fill=(255, 255, 255, 255))
            sheet.alpha_composite(m.geo_render.render(gp, tex, size=(W, H - 24), yaw=yaw, pitch=pitch, scale=13,
                                                      center=(0, 5)), (j * W, y + 22))
        small = m.geo_render.render(gp, tex, size=(60, 50), yaw=28, pitch=-14, scale=2.2, center=(0, 5))
        sheet.alpha_composite(small.resize((180, 150), Image.NEAREST), (3 * W + 50, y + 30))
    d.text((3 * W + 8, 3 * H), "right: a few blocks away, shown 3x", fill=(255, 255, 255, 255))
    out = m.PREVIEW / f"batch3_easter_eggs_{tag}.png"
    sheet.save(out)
    return out


if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v3")
    print(preview(tag))
    if "--write" in sys.argv:
        for egg, (bee, _, parts) in EGGS.items():
            e.texture(parts).save(e.TEX / bee / f"{egg}.png")

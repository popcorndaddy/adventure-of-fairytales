"""The Moonpetal, batch 3's flower, hand-drawn as a 16x16 cross-model plant (studied from vanilla's oxeye daisy, azure
bluet, allium and lily of the valley; nothing copied).

Owner, 20 Dec: "the moonpetal high up with a glow on it". Wild only high on mountains. By day it is a closed bud; at
night it opens into a pale moon-white bloom with a gold heart and glows faintly. Its leaves curl up like crescents.
Colours from the Moon Bee the owner chose (22 Dec, look C): moonbeam lilac and white, deep amethyst, moon gold.

    python3 tools/quality/batch3_flowers_art.py           # preview sheet and night glow
    python3 tools/quality/batch3_flowers_art.py --write   # also writes the textures into the mod, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch1_items_art as b1  # noqa: E402
from pix import draw  # noqa: E402

VAN = Path("/tmp/mca/assets/minecraft/textures/block")   # vanilla 1.20.1 references, never copied into the repo

PAL = {"g": "#3f5f58", "G": "#5f877a", "l": "#4d6e66", "L": "#86ad9f",
       "p": "#a697c8", "P": "#d4cbe9", "w": "#f0ebfa", "W": "#ffffff", "y": "#e0b23e", "Y": "#fff0a8",
       "b": "#7b4cbf", "B": "#a98ad8", "v": "#d9ccf2"}

LEAVES = [
    "..Ll...g..lL....",
    ".lLl...g...lLl..",
    ".lL....g....Ll..",
    "..ll..gG...ll...",
    ".......g........"]
# a five-pointed star of a bloom, white at the tips and moonbeam lilac toward a small gold heart (kept apart from the
# round white oxeye daisy)
OPEN = [
    "................",
    ".......W........",
    "......wWw.......",
    "......PwP.......",
    ".Ww...pPp...wW..",
    "..WwP.pYp.PwW...",
    "...PwPYyYPwP....",
    "....pPyYyPp.....",
    "....PwpYpwP.....",
    "...WwP.G.PwW....",
    "..Ww...g...wW..."] + LEAVES
CLOSED = [
    "................",
    "................",
    ".......bb.......",
    "......bBBb......",
    "......bBvb......",
    ".....bBBvBb.....",
    ".....bBvvBb.....",
    ".....bBBvBb.....",
    "......bBBb......",
    "......gbbg......",
    ".......Gg......."] + LEAVES


def build():
    return {"moonpetal_open (night)": draw(OPEN, PAL), "moonpetal_closed (day)": draw(CLOSED, PAL)}


def in_world(plant, ground, sky):
    im = Image.new("RGBA", (16, 32), sky)
    im.alpha_composite(plant, (0, 0))
    im.alpha_composite(Image.open(VAN / f"{ground}.png").convert("RGBA").crop((0, 0, 16, 16)), (0, 16))
    return im


def night(img, k=0.28):
    """The plant as it reads at night: everything dark except what glows (the open bloom's pale petals and heart,
    in the plant's own top 16 rows; the ground below is always dark)."""
    out = img.copy()
    px = out.load()
    glow = {draw([c], PAL).getpixel((0, 0))[:3] for c in "PwWYy"}
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if a and (y >= 16 or (r, g, b) not in glow):
                px[x, y] = (int(r * k), int(g * k), int(b * k * 1.3), a)
    return out


def sheet(imgs, tag="v1"):
    refs = ["oxeye_daisy", "azure_bluet", "allium", "lily_of_the_valley"]
    entries = list(imgs.items()) + [(f"vanilla {r.replace('_', ' ')}", Image.open(VAN / f"{r}.png").convert("RGBA").crop((0, 0, 16, 16)))
                                    for r in refs if (VAN / f"{r}.png").exists()]
    W = 160
    sh = Image.new("RGBA", (W * len(entries), 400), (139, 139, 139, 255))
    d = ImageDraw.Draw(sh)
    for i, (name, im) in enumerate(entries):
        x = i * W
        d.text((x + 6, 4), name.replace("_", " "), fill=(255, 255, 255, 255))
        sh.alpha_composite(im.resize((96, 96), Image.NEAREST), (x + 6, 20))
        sh.alpha_composite(im, (x + 110, 60))
    d.text((6, 124), "Planted high up (side view, 6x): by day on stone and snow, at night on stone and calcite",
           fill=(255, 255, 255, 255))
    o, c = imgs["moonpetal_open (night)"], imgs["moonpetal_closed (day)"]
    scenes = [(c, "stone", (150, 190, 230, 255), "day, on stone"), (c, "snow", (150, 190, 230, 255), "day, on snow"),
              (o, "stone", (12, 14, 34, 255), "night, on stone"), (o, "calcite", (12, 14, 34, 255), "night, on calcite")]
    for i, (plant, ground, sky, label) in enumerate(scenes):
        scene = in_world(plant, ground, sky)
        if sky[0] < 50:
            ground_dark = night(scene)
            scene = ground_dark
        sh.alpha_composite(scene.resize((96, 192), Image.NEAREST), (i * W + 6, 140))
        d.text((i * W + 6, 336), label, fill=(255, 255, 255, 255))
    p = b1.PREVIEW / f"batch3_moonpetal_{tag}.png"
    sh.save(p)
    return p


def glow_frames():
    """The open bloom's slow shimmer at night: the petals brighten a little and the heart warms, then settle."""
    import batch1_effects_art as fx
    bright = dict(PAL); bright.update({"P": "#e6ddf6", "w": "#fbf8ff", "y": "#f2c94c", "Y": "#fff7c8"})
    return [draw(OPEN, PAL), draw(OPEN, bright)], None, fx


def glow_gif(tag="v1"):
    frames, timing, fx = glow_frames()
    seq = fx.frames_from(timing, frames)
    pics = []
    for f in seq:
        scene = night(in_world(f, "stone", (12, 14, 34, 255)))
        pics.append(scene.resize((128, 256), Image.NEAREST).convert("P", palette=Image.ADAPTIVE))
    p = b1.PREVIEW / f"batch3_moonpetal_glow_{tag}.gif"
    pics[0].save(p, save_all=True, append_images=pics[1:], duration=60, loop=0)
    return p


if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v1")
    imgs = build()
    print(sheet(imgs, tag))
    print(glow_gif(tag))
    if "--write" in sys.argv:
        frames, timing, fx = glow_frames()
        fx.write_anim(b1.BLOCKS, "moonpetal", frames, timing)
        imgs["moonpetal_closed (day)"].save(b1.BLOCKS / "moonpetal_closed.png")

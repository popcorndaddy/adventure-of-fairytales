"""The wild swarm (batch 3, owner approved the deeper form, 22 Dec): a clump of bees hanging from a tree's leaves.

Drawn as a hanging cross-model plant (like vanilla's hanging roots and spore blossom), made of many tiny bees packed
together: each a dot of the species' body colour (tinted in game, so one texture serves every species) with a dark
stripe, and a wing glint here and there. It shifts a little as the bees crawl over each other, and in game real bee
particles buzz round it. Studied from photos of honey bee swarms on branches; nothing copied.

    python3 tools/quality/batch3_swarm_art.py           # preview sheet and crawl animation
    python3 tools/quality/batch3_swarm_art.py --write   # also writes the textures, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch1_items_art as b1  # noqa: E402

VAN = Path("/tmp/mca/assets/minecraft/textures/block")

# the clump: a twig at the top, the swarm widening into a rounded drop; '#' is bees, 't' twig
SHAPE = [
    "......tt........",
    ".......t........",
    "......###.......",
    ".....#####......",
    "....#######.....",
    "...#########....",
    "...##########...",
    "..###########...",
    "..############..",
    "..############..",
    "..############..",
    "...##########...",
    "...#########....",
    "....#######.....",
    ".....#####......",
    ".......##......."]

# grey body (multiplied by the species colour in game), its own dark stripe and outline, a pale wing glint
BODY, BODY_DK, STRIPE, WING, TWIG = (236, 236, 236), (170, 170, 170), (46, 38, 34), (235, 245, 255), (94, 70, 38)


LIGHT = (255, 255, 255)
# hand-placed: little bees packed together, each a body-stripe-body dash, lit at the top left and shaded underneath
# (L light, B body, D shaded body, s stripe, w wing glint); one row per line of SHAPE's bees
ROWS = {2: "LBL", 3: "LBsBL", 4: "BsBLBsB", 5: "LBsBwBsBD", 6: "BsBDBsBwBD", 7: "LBsBLBsBDsB", 8: "BsBDBwBsBLBD",
        9: "DBsBDBsBDBsD", 10: "BsBDsBDBsBDD", 11: "DsBDBsDBsD", 12: "DDsBDsBDD", 13: "DsDDsDD", 14: "DDsDD", 15: "DD"}
COL = {"L": LIGHT, "B": BODY, "D": BODY_DK, "s": STRIPE, "w": WING}


def frame(shift):
    """The bees crawl: every other row slides one way and the rest the other, a pixel per frame."""
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    for y, row in enumerate(SHAPE):
        xs = [x for x, ch in enumerate(row) if ch == "#"]
        for x, ch in enumerate(row):
            if ch == "t":
                px[x, y] = TWIG + (255,)
        if not xs:
            continue
        bees = ROWS[y]
        n = len(bees)
        step = shift if y % 2 else -shift
        for i, x in enumerate(xs):
            px[x, y] = COL[bees[(i + step) % n]] + (255,)
    return im


FRAMES = [frame(s) for s in (0, 1, 2)]


def tinted(im, hexcol):
    r, g, b = int(hexcol[1:3], 16), int(hexcol[3:5], 16), int(hexcol[5:7], 16)
    out = im.copy()
    px = out.load()
    for y in range(16):
        for x in range(16):
            p = px[x, y]
            if p[3] and p[:3] in (BODY, BODY_DK, LIGHT):
                px[x, y] = (p[0] * r // 255, p[1] * g // 255, p[2] * b // 255, 255)
    return out


SPECIES = {"Meadow": "#f2d677", "Moon": "#e1d9f1", "Rime": "#d1eafb", "Bloom": "#f7b0c4", "Gale": "#c4cad2"}


def scene(swarm):
    """Under a block of oak leaves (leaves tinted forest green), side view."""
    im = Image.new("RGBA", (16, 32), (150, 190, 230, 255))
    leaves = Image.open(VAN / "oak_leaves.png").convert("RGBA").crop((0, 0, 16, 16))
    px = leaves.load()
    for y in range(16):
        for x in range(16):
            p = px[x, y]
            if p[3]:
                px[x, y] = (p[0] * 89 // 255, p[1] * 160 // 255, p[2] * 64 // 255, 255)
    im.alpha_composite(leaves, (0, 0))
    im.alpha_composite(swarm, (0, 16))
    return im


def sheet(tag="v1"):
    W = 150
    sh = Image.new("RGBA", (W * len(SPECIES), 300), (139, 139, 139, 255))
    d = ImageDraw.Draw(sh)
    for i, (name, col) in enumerate(SPECIES.items()):
        sw = tinted(FRAMES[0], col)
        d.text((i * W + 6, 4), f"{name} Bee swarm", fill=(255, 255, 255, 255))
        sh.alpha_composite(scene(sw).resize((96, 192), Image.NEAREST), (i * W + 6, 20))
        sh.alpha_composite(sw, (i * W + 110, 160))
    d.text((6, 220), "Hanging under oak leaves, 6x, and true size. One texture tinted per species in game.",
           fill=(255, 255, 255, 255))
    p = b1.PREVIEW / f"batch3_swarm_{tag}.png"
    sh.save(p)
    return p


def gif(tag="v1"):
    pics = []
    for k in [0, 1, 2, 1] * 3:
        row = Image.new("RGBA", (16 * 3 + 8, 32), (150, 190, 230, 255))
        for i, col in enumerate(("#f2d677", "#e1d9f1", "#d1eafb")):
            row.alpha_composite(scene(tinted(FRAMES[k], col)), (i * 20, 0))
        pics.append(row.resize((row.width * 5, row.height * 5), Image.NEAREST).convert("P", palette=Image.ADAPTIVE))
    p = b1.PREVIEW / f"batch3_swarm_crawl_{tag}.gif"
    pics[0].save(p, save_all=True, append_images=pics[1:], duration=250, loop=0)
    return p


if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v1")
    print(sheet(tag))
    print(gif(tag))
    if "--write" in sys.argv:
        import batch1_effects_art as fx
        fx.write_anim(b1.BLOCKS, "wild_swarm", FRAMES, [(0, 5), (1, 5), (2, 5), (1, 5)])

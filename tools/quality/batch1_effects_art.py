"""Subtle animations for the batch 1 items, and new Glow Wax designs.

Owner, 20 Dec: "storm pollen and anything storm related needs subtle glowing/ flickering lightning effects, and
anything else that makes sense should get their own subtle effects as well. im no a fan of the way the wax looks,
maybe a different design."

Every animation is a vertical frame strip plus a .mcmeta, in the same style as the mod's existing Charged Pollen and
Storm Charge: the item sits still most of the time and flickers for a few ticks.

    python3 tools/quality/batch1_effects_art.py           # preview GIFs and a frame sheet
    python3 tools/quality/batch1_effects_art.py --write   # writes strips and .mcmeta into the mod, after approval
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch1_items_art as items  # noqa: E402
from pix import draw, hexc  # noqa: E402

PREVIEW = items.PREVIEW
OUT_ITEMS, OUT_BLOCKS = items.ITEMS, items.BLOCKS


def rgb(h):
    return hexc(h)[:3]


def remap(img, mapping, box=None):
    """Swap colours (rgb tuple -> hex) inside an optional box (x0, y0, x1, y1, inclusive)."""
    out = img.copy()
    px = out.load()
    for y in range(16):
        for x in range(16):
            if box and not (box[0] <= x <= box[2] and box[1] <= y <= box[3]):
                continue
            p = px[x, y]
            if p[3] and p[:3] in mapping:
                px[x, y] = hexc(mapping[p[:3]])
    return out


def dots(img, pts, colour, only_clear=True):
    out = img.copy()
    px = out.load()
    for x, y in pts:
        if not only_clear or px[x, y][3] == 0:
            px[x, y] = hexc(colour)
    return out


# ---------------------------------------------------------------- Storm Pollen: a ball lights up, a spark jumps off it
def storm_pollen():
    base = items.build()["storm_pollen"]
    e, dk, md, lt, fl, hi = [rgb(c) for c in items.POLLENS["storm_pollen"]]
    flash = {dk: "#b3bccb", md: "#e6f4ff", lt: "#ffffff"}
    spark, spark2 = "#cfeeff", "#8fcfff"
    f1 = dots(remap(base, flash, (8, 1, 13, 7)), [(14, 2), (15, 1), (14, 4)], spark)
    f2 = dots(remap(base, {md: "#cfd8e6", lt: "#f4f8ff"}, (8, 1, 13, 7)), [(15, 1)], spark2)
    f4 = dots(remap(remap(base, flash, (4, 8, 9, 14)), {fl: "#ffffff"}), [(3, 14), (2, 15), (10, 15)], spark)
    f5 = dots(remap(base, {md: "#cfd8e6", lt: "#f4f8ff"}, (4, 8, 9, 14)), [(2, 15)], spark2)
    frames = [base, f1, f2, f4, f5]
    timing = [(0, 34), (1, 2), (2, 3), (0, 22), (3, 2), (4, 3)]
    return frames, timing


# ---------------------------------------------------------------- Storm Essence: the orb pulses and its arcs move
def storm_essence():
    pal = items.STORM_ESSENCE_PAL
    grid = items.STORM_ESSENCE
    clean = [r.replace("a", ".").replace("A", ".") for r in grid]

    def with_arcs(rows, arcs):
        rows = [list(r) for r in rows]
        for (x, y), c in arcs.items():
            rows[y][x] = c
        return ["".join(r) for r in rows]

    bright = dict(pal); bright.update({"1": pal["2"], "2": pal["3"], "3": pal["4"], "4": pal["5"]})
    a1 = draw(grid, pal)
    a2 = draw(with_arcs(clean, {(13, 4): "a", (14, 3): "A", (14, 2): "a", (2, 11): "a", (1, 12): "A"}), pal)
    a3 = draw(with_arcs(clean, {(13, 4): "a", (14, 3): "A", (14, 2): "a", (2, 11): "a", (1, 12): "A"}), bright)
    a4 = draw(with_arcs(clean, {(3, 4): "a", (2, 3): "A", (12, 11): "a", (13, 12): "A", (13, 13): "a"}), pal)
    frames = [a1, a2, a3, a4]
    timing = [(0, 16), (1, 3), (2, 2), (1, 2), (0, 14), (3, 4), (0, 10)]
    return frames, timing


# ---------------------------------------------------------------- comb overlays: drawn above Productive Bees' tinted comb
def comb_overlay(points_sets, colours, timing):
    blank = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    frames = [blank]
    for pts, col in zip(points_sets, colours):
        frames.append(dots(blank, pts, col, only_clear=False))
    return frames, timing


def thunder_comb_spark():
    return comb_overlay(
        [[(6, 5), (7, 6), (6, 7)], [(7, 6)], [(10, 9), (9, 10), (10, 11), (9, 12)], [(9, 10), (10, 11)]],
        ["#fffbe0", "#ffe46a", "#fffbe0", "#ffe46a"],
        [(0, 40), (1, 2), (2, 2), (0, 26), (3, 2), (4, 3)])


def glow_comb_shimmer():
    return comb_overlay(
        [[(5, 6), (9, 9)], [(5, 6), (9, 9), (7, 4), (11, 7)], [(7, 4), (11, 7)]],
        ["#fff6c2", "#fff6c2", "#fff6c2"],
        [(0, 30), (1, 6), (2, 8), (3, 6), (0, 10)])


# ---------------------------------------------------------------- Frost Pollen and Verdant Pollen: a soft twinkle
def twinkle(name, centre, star, ball_box):
    base = items.build()[name]
    e, dk, md, lt, fl, hi = [rgb(c) for c in items.POLLENS[name]]
    x, y = centre
    f1 = dots(remap(base, {lt: "#ffffff"}, ball_box), [(x, y)], star, only_clear=False)
    f2 = dots(f1, [(x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)], star)
    return [base, f1, f2], [(0, 46), (1, 2), (2, 4), (1, 2), (0, 20)]


def frost_pollen():
    return twinkle("frost_pollen", (14, 7), "#ffffff", (1, 3, 6, 7))


def verdant_pollen():
    return twinkle("verdant_pollen", (2, 1), "#ffe6ef", (8, 1, 13, 7))


# ---------------------------------------------------------------- Frost Bloom: its frosted tips glint in turn
def frost_bloom():
    rows = items.FROST_BLOOM
    tips = [(7, 3), (3, 5), (11, 5), (3, 9), (11, 9)]

    def glint(on):
        g = [list(r) for r in rows]
        for i, (x, y) in enumerate(tips):
            g[y][x] = "w" if i in on else "d"
        return ["".join(r) for r in g]

    pal = items.FROST_BLOOM_PAL
    frames = [draw(glint({0, 1, 2, 3, 4}), pal), draw(glint({0, 3}), pal), draw(glint({1, 4}), pal),
              draw(glint({2}), pal)]
    return frames, [(0, 40), (1, 6), (2, 6), (3, 6)]


# ---------------------------------------------------------------- Glow Wax: new shapes, each with a slow soft glow
# Owner picked design A on 20 Dec, then sent a reference lump of wax ("i want something similar to this"): a squat,
# rounded chunk with soft creases on top and melt streaks down its front. Drawn fresh in the Glow Bee's aqua.
WAX_PAL = {"0": "#1d554d", "1": "#2c7a6c", "2": "#40a893", "3": "#66d4bd", "4": "#8eecd5", "5": "#bdf9ea",
           "6": "#f0fffb"}
WAX_A = [
    "................",
    "................",
    "................",
    ".....0000000....",
    "...00345543000..",
    "..034655523430..",
    ".00355522255330.",
    ".03555555115530.",
    ".02355553555320.",
    ".01235211355210.",
    "..0145321352210.",
    "..0014311221110.",
    "...00411111100..",
    "....001110000...",
    ".....000........",
    "................"]


def wax(grid):
    pal = WAX_PAL
    glow = dict(pal); glow.update({"1": pal["2"], "2": pal["3"], "3": pal["4"], "4": pal["5"]})
    return [draw(grid, pal), draw(grid, glow)], None   # None: interpolated slow pulse


# ---------------------------------------------------------------- output
def frames_from(timing, frames):
    if timing is None:
        seq = [frames[0]] * 10 + [Image.blend(frames[0], frames[1], t / 10) for t in range(1, 10)] + \
              [frames[1]] * 4 + [Image.blend(frames[1], frames[0], t / 10) for t in range(1, 10)]
        return seq
    seq = []
    for idx, ticks in timing:
        seq += [frames[idx]] * ticks
    return seq


def gif(name, frames, timing, under=None):
    seq = frames_from(timing, frames)
    pics = []
    for f in seq:
        bg = Image.new("RGBA", (16, 16), (139, 139, 139, 255))
        if under is not None:
            bg.alpha_composite(under)
        bg.alpha_composite(f)
        pics.append(bg.resize((128, 128), Image.NEAREST).convert("P", palette=Image.ADAPTIVE))
    p = PREVIEW / f"anim_{name}.gif"
    pics[0].save(p, save_all=True, append_images=pics[1:], duration=50, loop=0, disposal=2)
    return p


def write_anim(folder: Path, name, frames, timing):
    strip = Image.new("RGBA", (16, 16 * len(frames)))
    for i, f in enumerate(frames):
        strip.paste(f, (0, 16 * i))
    strip.save(folder / f"{name}.png")
    meta = {"animation": {"interpolate": True, "frametime": 20}} if timing is None else \
        {"animation": {"frames": [{"index": i, "time": t} for i, t in timing]}}
    (folder / f"{name}.png.mcmeta").write_text(json.dumps(meta))


def all_anims():
    tinted = items.build()
    return {
        "storm_pollen": (*storm_pollen(), None, OUT_ITEMS),
        "storm_essence": (*storm_essence(), None, OUT_ITEMS),
        "thunder_comb_spark": (*thunder_comb_spark(), tinted["thunder_comb"], OUT_ITEMS),
        "glow_comb_shimmer": (*glow_comb_shimmer(), tinted["glow_comb"], OUT_ITEMS),
        "frost_pollen": (*frost_pollen(), None, OUT_ITEMS),
        "verdant_pollen": (*verdant_pollen(), None, OUT_ITEMS),
        "frost_bloom": (*frost_bloom(), None, OUT_BLOCKS),
        "glow_wax": (*wax(WAX_A), None, OUT_ITEMS),
    }


def frame_sheet(anims):
    W = 210
    sh = Image.new("RGBA", (W * 5, 150 * ((len(anims) + 4) // 5)), (139, 139, 139, 255))
    d = ImageDraw.Draw(sh)
    for i, (name, (frames, timing, under, _)) in enumerate(anims.items()):
        x, y = (i % 5) * W, (i // 5) * 150
        d.text((x + 6, y + 4), name.replace("_", " "), fill=(255, 255, 255, 255))
        for j, f in enumerate(frames[:5]):
            bg = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
            if under is not None: bg.alpha_composite(under)
            bg.alpha_composite(f)
            sh.alpha_composite(bg.resize((48, 48), Image.NEAREST), (x + 6 + (j % 4) * 50, y + 22 + (j // 4) * 50))
        if timing is not None:
            d.text((x + 6, y + 124), f"{sum(t for _, t in timing) / 20:.1f}s loop", fill=(230, 230, 230, 255))
        else:
            d.text((x + 6, y + 124), "slow pulse", fill=(230, 230, 230, 255))
    p = PREVIEW / "batch1_effects_frames_v1.png"
    sh.save(p)
    return p


if __name__ == "__main__":
    anims = all_anims()
    for name, (frames, timing, under, _) in anims.items():
        print(gif(name, frames, timing, under))
    print(frame_sheet(anims))
    if "--write" in sys.argv:
        for name, (frames, timing, _, folder) in anims.items():
            if folder is not None:
                write_anim(folder, name, frames, timing)

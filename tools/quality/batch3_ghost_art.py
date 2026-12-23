"""Batch 3, the necromancy path's first spell: Raise Swarm (Iron's Spells, blood school) calls up ghost bees that sting
your enemies for a while. Two looks for the ghost bee, drawn on the same bee model and drawing as every bee
(species_bee_art.py) and shown see-through as they would be in game, and the spell's 16x16 icon in Iron's blood-school
style (dark red ground with darker blood flecks, as raise_dead.png, blood_needles.png and heartstop.png).

    python3 tools/quality/batch3_ghost_art.py            # preview sheet
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import meadow_bee_art as m  # noqa: E402
import species_bee_art as s  # noqa: E402

SCRATCH = Path("/tmp/ghostart")

LOOKS = {
    # A: a plain bee made of pale soul light, soul-cyan stripes, glowing eyes
    "ghost_a": {"H": "#effdff", "L": "#d4f6f8", "M": "#b2e8ee", "S": "#8ed2db", "D": "#63aebb",
                "b": "#6fe9f2", "n": "#4fd3df", "k": "#37b4c3", "X": "#238a9b",
                "w": "#ffffff", "f": "#f2feff", "s": "#d8f7fa", "d": "#ace6ec",
                "e": "#2fd0dc", "i": "#f2ffff", "l": "#8ed2db", "P": "#bffcff"},
    # B: the Grave Bee's own drawing (ribs over the hollow, the spine down its back) as a spectre of soul light
    "ghost_b": {"H": "#d9f7f8", "L": "#b8ecef", "M": "#93dbe2", "S": "#6cc2cd", "D": "#4697a6",
                "b": "#b8ecef", "n": "#93dbe2", "k": "#6cc2cd", "X": "#4697a6",
                "w": "#ffffff", "f": "#eefdfe", "s": "#cdf3f6", "d": "#9edfe6",
                "e": "#2fd0dc", "i": "#f2ffff", "l": "#8ed2db", "P": "#bffcff", "o": "#ffffff", "O": "#e2fbfc", "c": "#2f8f9e", "q": "#bffcff"},
}
NAMES = {"ghost_a": "A: soul light", "ghost_b": "B: soul light, Grave Bee bones"}
for key, pal in LOOKS.items():
    s.SPECIES[key] = pal
    s.NAMES[key] = NAMES[key]
s.GRIDS["ghost_b"] = s.GRIDS["grave"]

# ---------------------------------------------------------------- the spell icon (16x16, opaque like Iron's)
ICON_PAL = {".": "#190101", ",": "#230202", ";": "#3a0303", "r": "#5e0a0a", "R": "#8a1616",
            "o": "#1f6f7c", "g": "#bdf3f4", "G": "#effdff", "s": "#45c9d6", "e": "#0a2b31", "w": "#f6ffff",
            "c": "#6fe9f2", "C": "#2b8f9c", "x": "#123f46"}
# three ghost bees rising out of a pool of soul light, trailing wisps; a blood-dark frame as on Iron's blood icons
ICON = ["r;.,..;.,.;r.;r.",
        ";,.;......w.w.;;",
        ".,;....xoGgsge.,",
        ",..;....oggsgo.;",
        ".ww.;....oo.o.;,",
        "oGse.;..C....;.;",
        ".oo..,C.....;..,",
        ";....,C....;....",
        ";;...C.,...ww...",
        ",.;.C..,..oGse..",
        "...;C...,..oo.;,",
        ".,..;C..C...,.;,",
        ";..xCcCxCcx..;.,",
        ",.xcGcwccGcx.;;.",
        "r.xcccccccccx,;R",
        "rR;.xxxxxxxx;;Rr"]


def icon():
    img = Image.new("RGB", (16, 16))
    for y, row in enumerate(ICON):
        assert len(row) == 16, (y, row)
        for x, ch in enumerate(row):
            img.putpixel((x, y), m.rgba(ICON_PAL[ch])[:3])
    return img


def see_through(img, alpha=0.7):
    """In game the ghost bee is drawn translucent at this alpha and full-bright (it glows at night)."""
    out = img.copy()
    out.putalpha(out.getchannel("A").point(lambda v: int(v * alpha)))
    return out


def sheet(tag="v1"):
    geo = m.bee_geo()
    W, H = 280, 230
    sh = Image.new("RGBA", (W * 4, H * 2 + 40), (139, 139, 139, 255))
    d = ImageDraw.Draw(sh)
    night = (24, 28, 44, 255)
    for ci, key in enumerate(LOOKS):
        s.write_species(key, SCRATCH)
        tex = SCRATCH / key / "bee.png"
        for ri, (bg, label) in enumerate(((None, "by day"), (night, "at night"))):
            x, y = ci * W * 2, 20 + ri * H
            for k, (yaw, pitch) in enumerate(((28, -14), (200, -14))):
                if bg:
                    sh.alpha_composite(Image.new("RGBA", (W, H), bg), (x + k * W, y))
                bee = see_through(s.tile(geo, tex, size=(W - 10, H - 10), yaw=yaw, pitch=pitch, scale=13))
                sh.alpha_composite(bee, (x + k * W, y))
            d.text((x + 8, y + 4), f"{NAMES[key]}, {label}", fill=(255, 255, 255, 255))
    out = m.PREVIEW / f"batch3_ghost_bee_{tag}.png"
    sh.save(out)
    # the icon at true size, 4x and 8x, beside Iron's own blood icons for comparison
    ref = HERE.parents[2] / "ref/iss/src/main/resources/assets/irons_spellbooks/textures/gui/spell_icons"
    names = ["raise_dead", "blood_needles", "heartstop", "summon_vex"]
    ic = Image.new("RGBA", (180 + len(names) * 140, 180), (139, 139, 139, 255))
    di = ImageDraw.Draw(ic)
    mine = icon().convert("RGBA")
    ic.alpha_composite(mine.resize((128, 128), Image.NEAREST), (10, 24))
    ic.alpha_composite(mine, (146, 24)); ic.alpha_composite(mine.resize((32, 32), Image.NEAREST), (140, 50))
    di.text((10, 6), "Raise Swarm (8x, 1x, 2x)", fill=(255, 255, 255, 255))
    for i, n in enumerate(names):
        r = Image.open(ref / f"{n}.png").convert("RGBA").resize((128, 128), Image.NEAREST)
        ic.alpha_composite(r, (180 + i * 140, 24)); di.text((180 + i * 140, 6), f"Iron's {n}", fill=(255, 255, 255, 255))
    out2 = m.PREVIEW / f"batch3_raise_swarm_icon_{tag}.png"
    ic.save(out2)
    return out, out2


def write_game():
    """After approval (owner, 22 Dec: "let's do option B"): the ghost bee's texture, with the see-through baked into
    its alpha (GhostBeeRenderer draws it translucent and full-bright), and the spell icon where Iron's looks for it."""
    mod = HERE.parents[1] / "mysticalbees-mod/res/assets/mysticalbees/textures"
    s.write_species("ghost_b", SCRATCH)
    img = Image.open(SCRATCH / "ghost_b" / "bee.png").convert("RGBA")
    see_through(img).save(mod / "entity/ghost_bee.png")
    (mod / "gui/spell_icons").mkdir(parents=True, exist_ok=True)
    icon().save(mod / "gui/spell_icons/raise_swarm.png")


if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v1")
    if "--write" in sys.argv:
        write_game()
        print("wrote the ghost bee texture and the Raise Swarm icon")
    else:
        print(*sheet(tag))

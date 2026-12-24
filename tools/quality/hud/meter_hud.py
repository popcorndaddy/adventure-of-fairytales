"""Charge and Souls meter on the HUD (owner's test list, 24 Dec: "There's no way to tell how much charge you have for the
mystical bees weapons it's invisible"). The 2 px line in the hotbar gap was too thin to see. Two clearer places, each an
icon and a bar drawn in vanilla's HUD style (dark rim, lit top row), mocked over vanilla's 1.20.1 hotbar, hearts and
food at GUI scale 3:

B. Above the food row (drawn over the toughness row and the mana bar that already sit there in this pack).
C. Up the side of the set weapon's hotbar slot, like a standing durability bar (picked by the owner, 24 Dec; built in MeterHud).

    python3 tools/quality/hud/meter_hud.py      # preview
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from pix import draw  # noqa: E402

W, H, S = 427, 240, 3
WIDGETS, ICONS = Image.open("/tmp/widgets.png").convert("RGBA"), Image.open("/tmp/icons.png").convert("RGBA")
PREVIEW = Path("/mnt/project-files/aof-previews/mystical-bees")
ROOT_TEX = Path(__file__).resolve().parents[3] / "mysticalbees-mod/res/assets/mysticalbees/textures/item"

# 9x9 icons: a Storm lightning bolt and a Souls skull, edged in their own darkest shade
BOLT_PAL = {"o": "#14303e", "d": "#2f8fc4", "m": "#5fcbff", "l": "#d6f4ff"}
BOLT = ["....oooo.", "...olmmo.", "...olmo..", "..olmooo.", "..olllmo.", ".oooomo..", "...omo...", "..omo....", "..oo....."]
SKULL_PAL = {"o": "#201230", "d": "#7f9fb3", "m": "#b8f4f6", "l": "#e9ffff", "e": "#3a2a5a"}
SKULL = [".ooooooo.", "olllllmmo", "olmmmmmdo", "oleemeedo", "oleemeedo", "ommmlmmdo", ".odmmmdo.", ".omomomo.", "..ooooo.."]


def bar(g, x, y, w, frac, storm, h=5):
    rim, fill, lit, empty = ((0xFF14303E, 0xFF5FCBFF, 0xFFD6F4FF, 0xFF0B1A22) if storm else
                             (0xFF201230, 0xFFB8F4F6, 0xFFE9FFFF, 0xFF120A1C))
    c = lambda v: ((v >> 16) & 255, (v >> 8) & 255, v & 255, 255)
    g.rectangle([x - 1, y - 1, x + w, y + h], fill=c(rim))
    g.rectangle([x, y, x + w - 1, y + h - 1], fill=c(empty))
    f = round(w * frac)
    if f > 0:
        g.rectangle([x, y, x + f - 1, y + h - 1], fill=c(fill))
        g.rectangle([x, y, x + f - 1, y], fill=c(lit))


WEAPON = {}


def crowd(im, g, hx):
    """What already sits above the food row in this pack: Overflowing Bars' toughness row and Iron's mana bar."""
    right = hx + 182
    for i in range(10):
        im.alpha_composite(ICONS.crop((34, 9, 43, 18)), (right - 9 - i * 8, H - 49))
    g.rectangle([right - 82, H - 60, right - 1, H - 56], fill=(20, 24, 60, 255))
    g.rectangle([right - 81, H - 59, right - 20, H - 57], fill=(70, 120, 255, 255))


def screen(option, storm, frac):
    im = Image.new("RGBA", (W, H), (96, 128, 88, 255))
    g = ImageDraw.Draw(im)
    for y in range(0, H, 16):   # a grass field to stand in for the world
        for x in range(0, W, 16):
            g.rectangle([x, y, x + 15, y + 15], fill=(92 + (x * 7 + y * 3) % 20, 128 + (x + y) % 18, 84, 255))
    hx = W // 2 - 91
    im.alpha_composite(WIDGETS.crop((0, 0, 182, 22)), (hx, H - 22))
    im.alpha_composite(WIDGETS.crop((0, 22, 24, 46)), (hx - 1, H - 23))
    im.alpha_composite(ICONS.crop((0, 64, 182, 69)), (hx, H - 29))
    im.alpha_composite(ICONS.crop((0, 69, 120, 74)), (hx, H - 29))
    for i in range(10):
        im.alpha_composite(ICONS.crop((16, 0, 25, 9)), (hx + i * 8, H - 39)); im.alpha_composite(ICONS.crop((52, 0, 61, 9)), (hx + i * 8, H - 39))
        im.alpha_composite(ICONS.crop((16, 27, 25, 36)), (hx + 182 - 9 - i * 8, H - 39)); im.alpha_composite(ICONS.crop((52, 27, 61, 36)), (hx + 182 - 9 - i * 8, H - 39))
    im.alpha_composite(ICONS.crop((0, 0, 15, 15)), (W // 2 - 7, H // 2 - 7))   # crosshair
    crowd(im, g, hx)
    icon = draw(BOLT, BOLT_PAL) if storm else draw(SKULL, SKULL_PAL)
    if option == "C":
        # vertical, inside the left edge of the selected hotbar slot (slot 0 here, holding the weapon)
        sx = hx + 1
        rim, fill, lit, empty = ((20, 48, 62), (95, 203, 255), (214, 244, 255), (11, 26, 34)) if storm else \
                                ((32, 18, 48), (184, 244, 246), (233, 255, 255), (18, 10, 28))
        top, hgt = H - 21, 18
        g.rectangle([sx, top - 1, sx + 3, top + hgt], fill=rim + (255,))
        g.rectangle([sx + 1, top, sx + 2, top + hgt - 1], fill=empty + (255,))
        f = round(hgt * frac)
        if f:
            g.rectangle([sx + 1, top + hgt - f, sx + 2, top + hgt - 1], fill=fill + (255,))
            g.rectangle([sx + 1, top + hgt - f, sx + 1, top + hgt - 1], fill=lit + (255,))
        im.alpha_composite(WEAPON[storm], (hx + 3, H - 19))
    else:
        right = hx + 182
        im.alpha_composite(icon, (right - 91, H - 70))
        bar(g, right - 80, H - 68, 80, frac, storm)
    return im.resize((W * S, H * S), Image.NEAREST)


if __name__ == "__main__":
    # weapon in the slot: the Soul Scythe's own icon; the spear draws as 3D in the slot, so a stand-in shape there
    sc = Image.open(ROOT_TEX / "soul_scythe.png").convert("RGBA")
    WEAPON[False] = sc.crop((0, 0, sc.width, sc.width)).resize((16, 16), Image.NEAREST)
    WEAPON[True] = Image.open("/tmp/trident.png").convert("RGBA")
    tiles = [(o, st, fr) for o in ("B", "C") for st, fr in ((True, 0.6), (False, 1.0))]
    sheet = Image.new("RGBA", (W * S * 2 + 30, (H * S + 40) * 2), (40, 40, 40, 255))
    d = ImageDraw.Draw(sheet)
    for i, (o, st, fr) in enumerate(tiles):
        x, y = (i % 2) * (W * S + 30), (i // 2) * (H * S + 40)
        d.text((x + 8, y + 8), f"{o}: {'above the food row, over the toughness row and mana bar' if o == 'B' else 'up the side of the held weapon slot'}, "
               f"{'Charge 60%' if st else 'Souls full'} (GUI scale 3)", fill=(255, 255, 255, 255))
        sheet.alpha_composite(screen(o, st, fr), (x, y + 30))
    out = PREVIEW / "meter_hud_v2.png"
    sheet.save(out)
    print(out)

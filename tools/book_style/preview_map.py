"""Previews of the Map of Elderwyn as it would sit in the Adventure Book: the map across the spread, a hovered place,
and the spread of plain text that follows it.

    BOOK_ART=<repo> python3 tools/book_style/preview_map.py <outdir>
"""
from __future__ import annotations

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import mockup as AM  # noqa: E402
import elderwyn_map as EM  # noqa: E402

NAMES = {"p01": "The Ferrous Wroughtnaut", "p05": "The Dead King", "p09": "The Sandworm"}
TEXT = [
    "The road joins the 17 story bosses in the order the story takes them, from the camp at the bottom left "
    "to the dragon at the top right.",
    "When you beat a boss, its place is painted in, a red flag goes up and the road to it turns red.",
    "Point at a place to see its boss. Click it to open that boss's page.",
    "The map shows the order, not where these places are in your world. Every world is different.",
]


def map_screen(s, beaten, hover=None):
    bx, by = AM.open_book(s, "adventure_book", active="bosses")
    s.gui.alpha_composite(EM.build(beaten), (bx + EM.ORIGIN[0], by + EM.ORIGIN[1]))
    if hover:
        x0, y0, img = EM.place_box(hover)
        n = int(hover[1:])
        state = "beaten" if hover in beaten else "not beaten yet"
        tx, ty = bx + EM.ORIGIN[0] + x0 + img.width + 4, by + EM.ORIGIN[1] + y0 - 2
        s.after.append(lambda: AM.M._tooltip(s, tx, ty, [(NAMES[hover], "i0"), (f"Story boss {n} of 17, {state}", "i2"),
                                                            ("Click to open its page", "i2")]))
    AM.arrows(s, bx, by)


def text_screen(s):
    bx, by = AM.open_book(s, "adventure_book", active="bosses")
    L, R = AM.M._boxes(bx, by)
    y = AM.M._header(s.gui, L, "Map of Elderwyn")
    AM.flow(s, [L, R], y, TEXT, "body")
    AM.M._folio(s, L, 3); AM.M._folio(s, R, 4)
    AM.arrows(s, bx, by)


if __name__ == "__main__":
    out = Path(sys.argv[1]); out.mkdir(parents=True, exist_ok=True)
    cb = AM._cb()
    AM.CB = cb
    shots = {
        "map_in_book_partway": lambda s: map_screen(s, EM.ORDER[1:7], hover="p05"),
        "map_in_book_unbeaten_hover": lambda s: map_screen(s, EM.ORDER[1:7], hover="p09"),
        "map_in_book_all": lambda s: map_screen(s, EM.ORDER[1:]),
        "map_text_page": text_screen,
    }
    for name, fn in shots.items():
        with AM.theme("adventure_book"):
            s = cb.Screen((1920, 1080), 4, readable=True)
            fn(s)
            s.overlay()
            s.finish().save(out / f"{name}.png")
        print(out / f"{name}.png")

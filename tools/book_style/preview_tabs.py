"""Preview of two ways to lay out the Adventure Book's side tabs, as a contents screen.

A: the 17 chapters as they are, spread evenly so the last tab sits inside the book.
B: 13 chapters (some merged), spread evenly with a gap between tabs.
Usage: BOOK_ART=$PWD python3 tools/book_style/preview_tabs.py <outdir>
"""
import sys
from pathlib import Path
from PIL import Image

sys.path.insert(0, str(Path(__file__).parent))
import mockup  # noqa: E402
import tab_icons as T  # noqa: E402
from book_art import mockup2 as M, pixel  # noqa: E402

TOP, SPAN = 10, 164     # tabs live between by+10 and by+174, inside the cover


def rows(n):
    step = min(24, (SPAN - 18) // max(1, n - 1))
    first = TOP + (SPAN - (18 + (n - 1) * step)) // 2
    return [first + i * step for i in range(n)]


def open_book(s, book, active=None, hover=None, hover_button=False):
    cb = mockup._cb()
    bx, by = M.book_origin(s)
    tab = M.art("tab")
    items = list(T.icons(book).items())
    nr = (len(items) + 1) // 2
    sides = [(True, items[:nr]), (False, items[nr:])]
    for right, part in sides:
        for (key, icon), y in zip(part, rows(len(part))):
            y += by
            out = 16 + (5 if key in (active, hover) else 0)
            if right:
                x = bx + pixel.BOOK_W - 1 + out - tab.width
                s.gui.alpha_composite(tab, (x, y))
                s.gui.alpha_composite(icon, (x + tab.width - 9 - icon.width // 2, y + 9 - icon.height // 2))
            else:
                x = bx + 1 - out
                s.gui.alpha_composite(tab.transpose(Image.FLIP_LEFT_RIGHT), (x, y))
                s.gui.alpha_composite(icon, (x + 9 - (icon.width + 1) // 2, y + 9 - icon.height // 2))
    s.gui.alpha_composite(pixel.book(), (bx, by))
    cb.font_button(s, bx, by, hover_button)
    return bx, by


MERGED = [
    ("notes", "Apollo's Notes", T.LETTER), ("chronicle", "Chronicle of Elderwyn", T.CROWN),
    ("world", "How the World Works", T.SUN), ("travel", "Travel and Storage", T.PACK),
    ("food", "Food and Fishing", T.FISH), ("crafting", "Crafting and Machines", T.COG),
    ("bees", "Bees", T.BEE), ("villages", "Villages and Exploring", T.BELL),
    ("gear", "Gear and Trinkets", T.SWORD), ("magic", "Magic", T.POTION),
    ("creatures", "Creatures and Dragons", T.DRAGON), ("realms", "Other Realms and the End", T.PORTAL),
    ("bosses", "Bosses", T.SKULL),
]

if __name__ == "__main__":
    out = Path(sys.argv[1]); out.mkdir(parents=True, exist_ok=True)
    mockup.open_book = open_book
    mockup.SCREENS["tabs_a"] = ("adventure_book", lambda s, b: mockup.screen_contents(s, b, "dragons"))
    mockup.render("tabs_a").save(out / "tabs_a_17_chapters.png")
    T.BOOKS["adventure_book"] = {k: icon for k, _, icon in MERGED}
    mockup.CATS["adventure_book"] = {k: name for k, name, _ in MERGED}
    mockup.SPLIT = 7
    mockup.SCREENS["tabs_b"] = ("adventure_book", lambda s, b: mockup.screen_contents(s, b, "creatures"))
    mockup.render("tabs_b").save(out / "tabs_b_13_chapters.png")
    print("ok")

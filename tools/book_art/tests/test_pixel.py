import numpy as np
from PIL import Image
from tools.book_art import pixel, handfont, layout
from pathlib import Path

SIZES = {"book.png": (256, 184), "cover_closed.png": (132, 176), "tab.png": (24, 18), "seal.png": (13, 13),
         "arrow_next.png": (11, 7), "arrow_prev.png": (11, 7), "underline.png": (96, 4), "stamp_crown.png": (40, 26)}

def test_sizes(tmp_path):
    pixel.build(tmp_path)
    for n, s in SIZES.items():
        assert Image.open(tmp_path / n).size == s, n

def test_only_palette_colours(tmp_path):
    """Hand-picked palette only: no generated noise or gradients."""
    pixel.build(tmp_path)
    allowed = {tuple(c) for c in pixel.PALETTE.values()}
    for n in SIZES:
        a = np.asarray(Image.open(tmp_path / n).convert("RGBA")).reshape(-1, 4)
        used = {tuple(p[:3]) for p in a if p[3] == 255}
        assert used <= allowed, (n, used - allowed)
        assert set(a[:, 3]) <= {0, 255}, n   # no soft alpha

def test_handfont_covers_letters():
    root = Path(__file__).resolve().parents[3] / "overrides/patchouli_books/adventure_book"
    book = layout.load_book(root)
    chars = set()
    for eid, e in book.entries.items():
        if eid.split("/")[0] in ("notes", "chronicle"):
            for p in e["pages"]:
                chars |= set("".join(r.text for r in layout.parse(p.get("text", ""))))
    chars -= {"\n"}
    missing = {c for c in chars if c not in handfont.GLYPHS}
    assert not missing, sorted(missing)

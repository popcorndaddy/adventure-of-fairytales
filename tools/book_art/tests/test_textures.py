import hashlib
from PIL import Image
from tools.book_art import textures

SIZES = {"cover.png": (632, 408), "cover_closed.png": (340, 420), "spread.png": (584, 360),
         "ribbon.png": (40, 24), "seal.png": (36, 36), "dropcap.png": (44, 44),
         "divider.png": (180, 12), "arrow_next.png": (36, 20), "arrow_prev.png": (36, 20)}

def _build(tmp_path):
    textures.build(tmp_path, seed=1347)
    return tmp_path

def test_sizes(tmp_path):
    out = _build(tmp_path)
    for name, size in SIZES.items():
        assert Image.open(out / name).size == size, name

def test_deterministic(tmp_path):
    a = _build(tmp_path / "a"); b = _build(tmp_path / "b")
    for name in SIZES:
        assert hashlib.sha256((a / name).read_bytes()).digest() == hashlib.sha256((b / name).read_bytes()).digest(), name

def _lum(c):
    def ch(v):
        v /= 255
        return v / 12.92 if v <= 0.03928 else ((v + 0.055) / 1.055) ** 2.4
    r, g, b = c[:3]
    return 0.2126 * ch(r) + 0.7152 * ch(g) + 0.0722 * ch(b)

def test_text_contrast_on_parchment(tmp_path):
    out = _build(tmp_path)
    im = Image.open(out / "spread.png").convert("RGB")
    px = []
    for (x0, y0, x1, y1) in textures.TEXT_BOXES:
        px += [tuple(v) for v in __import__('numpy').asarray(im.crop((x0, y0, x1, y1))).reshape(-1, 3)]
    px.sort(key=_lum)
    dark = px[len(px) // 20]
    ink = _lum(textures.PALETTE["ink"])
    assert (_lum(dark) + 0.05) / (ink + 0.05) >= 4.5

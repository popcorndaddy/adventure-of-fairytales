"""Pixel sprites written out by hand as letter grids, one texel per GUI pixel (see docs/art/style-guide.md)."""
from PIL import Image


def draw(spec):
    """spec = (grid, {letter: (r, g, b)}). Letters missing from the colour map are left clear."""
    grid, cols = spec
    rows = grid.strip("\n").split("\n")
    img = Image.new("RGBA", (max(map(len, rows)), len(rows)), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in cols:
                img.putpixel((x, y), tuple(cols[ch]) + (255,))
    return img


def sheet(icons, zoom=8, bg=(139, 139, 139)):
    """All icons side by side at true size and zoomed, on vanilla slot grey, for checking by eye."""
    pad = 4
    w = sum(i.width + pad for i in icons.values()) + pad
    h = max(i.height for i in icons.values()) + 2 * pad
    small = Image.new("RGBA", (w, h), bg + (255,))
    x = pad
    for i in icons.values():
        small.alpha_composite(i, (x, pad))
        x += i.width + pad
    return small.resize((w * zoom, h * zoom), Image.NEAREST)

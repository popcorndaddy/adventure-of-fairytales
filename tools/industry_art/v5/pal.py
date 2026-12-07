"""v5 palette: 8-step hue-shifted ramps (1 = darkest, used for outlines; 8 = brightest), per docs/art/style-guide.md."""
from PIL import Image
RAMPS = {
    "iron":  [(53, 53, 58), (82, 82, 88), (108, 108, 114), (134, 134, 138), (160, 160, 162), (192, 192, 192), (222, 222, 220), (250, 250, 246)],
    "moon":  [(26, 28, 66), (40, 48, 98), (64, 80, 136), (104, 124, 176), (152, 172, 214), (198, 214, 240), (232, 240, 252), (255, 255, 255)],   # moonlit: midnight shadows, white highlights
    "ebrass":[(94, 34, 22), (134, 52, 28), (172, 78, 36), (206, 110, 48), (232, 148, 66), (248, 188, 96), (255, 222, 148), (255, 246, 214)],
    "brass": [(92, 46, 26), (130, 74, 34), (170, 110, 44), (206, 150, 60), (234, 188, 84), (250, 218, 122), (255, 238, 178), (255, 252, 232)],
    "ember": [(104, 22, 12), (156, 36, 14), (204, 62, 18), (236, 100, 26), (252, 146, 40), (255, 192, 70), (255, 230, 138), (255, 252, 220)],
    "char":  [(32, 28, 34), (46, 42, 48), (60, 55, 60), (76, 70, 74), (94, 87, 90), (116, 108, 108), (140, 132, 130), (166, 158, 154)],
    "basalt":[(36, 30, 32), (52, 44, 46), (68, 58, 58), (86, 74, 72), (106, 92, 88), (128, 112, 104), (150, 134, 124), (174, 158, 146)],
    "wood":  [(62, 38, 24), (86, 56, 32), (112, 76, 42), (140, 98, 56), (168, 124, 74), (196, 152, 98), (222, 184, 130), (242, 214, 170)],
    "amethyst": [(58, 30, 86), (86, 48, 124), (118, 72, 162), (150, 100, 198), (178, 132, 222), (204, 168, 240), (228, 208, 252), (250, 242, 255)],
    "leaf":  [(26, 64, 40), (36, 92, 44), (52, 122, 48), (78, 152, 54), (110, 180, 66), (150, 206, 88), (194, 230, 130), (232, 250, 190)],
}
def C(r, t): return RAMPS[r][t - 1] + (255,)

def sprite(rows, a, b=None, c=None, outline=True):
    """Digits 1-8 = ramp a, letters a-h = ramp b, letters p-w = ramp c, '.' clear.
    outline=True adds a selective outline in ramp a's darkest shades (lighter on the top and left edges)."""
    rows = [r.strip() for r in rows.strip("\n").split("\n")]
    assert len(rows) == 16, len(rows)
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows):
        assert len(row) == 16, (y, len(row), row)
        for x, ch in enumerate(row):
            if ch in "12345678": im.putpixel((x, y), C(a, int(ch)))
            elif ch in "abcdefgh": im.putpixel((x, y), C(b, "abcdefgh".index(ch) + 1))
            elif ch in "pqrstuvw": im.putpixel((x, y), C(c, "pqrstuvw".index(ch) + 1))
    return add_outline(im, a) if outline else im

def add_outline(im, ramp):
    """Selective outline: ramp shade 1 below/right of the shape, shade 2 above/left of it (the lit side)."""
    px = im.load(); out = im.copy(); o = out.load()
    for y in range(16):
        for x in range(16):
            if px[x, y][3]: continue
            nb = [(dx, dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= x + dx < 16 and 0 <= y + dy < 16 and px[x + dx, y + dy][3]]
            if not nb: continue
            lit = any(d in ((1, 0), (0, 1)) for d in nb) and not any(d in ((-1, 0), (0, -1)) for d in nb)
            o[x, y] = C(ramp, 2 if lit else 1)
    return out

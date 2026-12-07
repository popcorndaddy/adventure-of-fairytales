"""Shared palette and helpers for the v4 Storage & Industry art (style: weathered dark iron, brass trim, heavy outline)."""
from PIL import Image

RAMPS = {  # 1 = darkest ... 5 = highlight
    "iron":   [(50, 46, 48), (76, 70, 70), (106, 98, 96), (140, 132, 126), (180, 172, 162)],
    "brass":  [(88, 54, 20), (138, 90, 30), (188, 132, 46), (226, 178, 78), (250, 224, 140)],
    "ebrass": [(94, 38, 22), (148, 64, 30), (198, 102, 46), (234, 148, 76), (252, 204, 140)],
    "moon":   [(56, 66, 90), (94, 110, 138), (142, 160, 188), (194, 210, 232), (242, 249, 255)],
    "ember":  [(98, 22, 10), (174, 46, 14), (230, 96, 22), (255, 164, 46), (255, 232, 140)],
    "basalt": [(30, 27, 29), (46, 41, 43), (64, 58, 58), (86, 78, 76), (112, 102, 98)],
    "wood":   [(58, 36, 20), (86, 56, 30), (118, 80, 44), (150, 106, 62), (182, 136, 86)],
    "leaf":   [(24, 70, 30), (40, 110, 40), (70, 160, 56), (120, 204, 84), (190, 240, 140)],
    "char":   [(28, 26, 28), (44, 41, 43), (62, 58, 58), (84, 80, 78), (110, 104, 100)],
}
FIXED = {"k": (24, 18, 16), "r": (104, 54, 30), "R": (146, 80, 42), "W": (255, 255, 236)}

def sprite(rows, a="iron", b="brass", c="ember", w=16):
    """Digits 1-5 use ramp a, letters a-e ramp b, letters v-z ramp c (v darkest), k/r/R/W fixed, '.' clear."""
    rows = [r for r in rows.strip("\n").split("\n")]
    rows = [r.strip() for r in rows]
    assert len(rows) == w, (len(rows), rows)
    im = Image.new("RGBA", (w, w))
    for y, row in enumerate(rows):
        assert len(row) == w, (y, len(row), row)
        for x, ch in enumerate(row):
            col = None
            if ch in "12345": col = RAMPS[a][int(ch) - 1]
            elif ch in "abcde": col = RAMPS[b]["abcde".index(ch)]
            elif ch in "vwxyz": col = RAMPS[c]["vwxyz".index(ch)]
            elif ch in FIXED: col = FIXED[ch]
            if col: im.putpixel((x, y), col + (255,))
    return im

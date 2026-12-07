"""Machine faces for the Hearth Smelter and Mechanical Press, hand-composed with an explicit palette."""
from pathlib import Path
from PIL import Image, ImageDraw

P = {
    # iron frame
    "1": (46, 48, 54), "2": (84, 88, 96), "3": (132, 138, 146), "4": (184, 190, 198),
    # brass trim
    "b": (150, 106, 44), "B": (214, 170, 84), "Y": (246, 214, 128),
    # fire-brick body
    "q": (70, 34, 28), "r": (120, 58, 42), "R": (156, 82, 58),
    # fire
    "k": (20, 16, 14), "f": (120, 40, 16), "F": (220, 100, 30), "G": (255, 190, 70), "W": (255, 240, 180),
    # wood and leaf (for the press base)
    "w": (112, 76, 42), "l": (152, 108, 62), "g": (70, 140, 60),
}

def face(rows: str) -> Image.Image:
    rows = rows.strip("\n").split("\n")
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), [len(r) for r in rows]
    im = Image.new("RGBA", (16, 16))
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c != ".": im.putpixel((x, y), P[c] + (255,))
    return im

SMELTER_SIDE = """
1222222222222221
2344444444444432
23rRrqrRrqrRrq32
23qqqqqqqqqqqq32
23RrqrRrqrRrqr32
23qqqqqqqqqqqq32
2422222222222242
23rRrqrRrqrRrq32
23qqqqqqqqqqqq32
23RrqrRrqrRrqr32
23qqqqqqqqqqqq32
2422222222222242
23rRrqrRrqrRrq32
23qqqqqqqqqqqq32
2343333333333432
1222222222222221"""
SMELTER_FRONT_OFF = """
1222222222222221
2344444444444432
23rRrqrRrqrRrq32
23qqqqqqqqqqqq32
23RrbBBBBBBbqr32
23qqbkkkkkkbqq32
23rRbk1k1k1bRq32
23qqbkkkkkkbqq32
23RrbBBBBBBbqr32
23qqqqqqqqqqqq32
2422222222222242
23rRr2BYB2rRrq32
23qqq2bBb2qqqq32
23qqqqqqqqqqqq32
2343333333333432
1222222222222221"""
SMELTER_FRONT_ON = SMELTER_FRONT_OFF.replace("bkkkkkkb", "bFGWGFfb", 1).replace("bk1k1k1b", "bG1W1G1b").replace("bkkkkkkb", "bfFGGFfb")
SMELTER_TOP = """
1222222222222221
2344444444444432
2432222222222342
242kkkkkkkkkk242
242k1k1k1k1kk242
242kkkkkkkkkk242
242k1k1k1k1kk242
242kkkkkkkkkk242
242k1k1k1k1kk242
242kkkkkkkkkk242
242k1k1k1k1kk242
242kkkkkkkkkk242
2432222222222342
2344444444444432
2343333333333432
1222222222222221"""
PRESS_SIDE = """
1222222222222221
2344444444444432
23...........32.
23..bbbbbbb..32.
23..bBBBBBb..32.
23...........32.
2422222222222242
23wllwwllwwlw32.
23wwwwbBbwwww32.
23llwbBYBbwll32.
23wwwwbBbwwww32.
23wllwwllwwlw32.
2422222222222242
23wwwwwwwwwww32.
2343333333333432
1222222222222221"""
PRESS_FRONT = """
1222222222222221
2344444444444432
23...........32.
23..bbbbbbb..32.
23..bBBBBBb..32.
23...........32.
2422222222222242
23wl1111111lw32.
23ww1kkkkk1ww32.
23ll1kBBBk1ll32.
23ww1kkkkk1ww32.
23wl1111111lw32.
2422222222222242
23wwwgwwwgwww32.
2343333333333432
1222222222222221"""
PRESS_TOP = """
1222222222222221
2344444444444432
2432222222222342
242bbbbbbbbbb242
242bBBBBBBBBb242
242bBYYYYYYBb242
242bBY2222YBb242
242bBY2442YBb242
242bBY2442YBb242
242bBY2222YBb242
242bBYYYYYYBb242
242bBBBBBBBBb242
242bbbbbbbbbb242
2432222222222342
2343333333333432
1222222222222221"""

def fix(rows):  # pad rows that end at column 15 with the frame colour
    return "\n".join((r + "2")[:16] if len(r) == 15 else r.replace(".", ".") for r in rows.strip("\n").split("\n"))

def build(out: Path):
    out.mkdir(parents=True, exist_ok=True)
    faces = {
        "hearth_smelter_side": SMELTER_SIDE, "hearth_smelter_front": SMELTER_FRONT_OFF,
        "hearth_smelter_front_on": SMELTER_FRONT_ON, "hearth_smelter_top": SMELTER_TOP,
        "mechanical_press_side": PRESS_SIDE, "mechanical_press_front": PRESS_FRONT, "mechanical_press_top": PRESS_TOP,
    }
    T = {}
    for n, rows in faces.items():
        rows = "\n".join(r.replace("32.", "322")[:16] for r in rows.strip("\n").split("\n"))
        T[n] = face(rows)
        T[n].save(out / f"{n}.png")
    return T

def iso(top, left, right, k=10):
    S = 16
    canvas = Image.new("RGBA", (2 * S * k + 20, 2 * S * k + 20), (0, 0, 0, 0)); dr = ImageDraw.Draw(canvas)
    def shade(im, f): return Image.eval(im.convert("RGB"), lambda v: int(v * f)).convert("RGBA"), im.split()[3]
    def put(face, coef, f=1.0):
        rgb = Image.eval(face.convert("RGB"), lambda v: int(v * f))
        a = face.split()[3]
        for v in range(S):
            for u in range(S):
                if a.getpixel((u, v)) == 0: continue
                dr.polygon([coef(u, v), coef(u + 1, v), coef(u + 1, v + 1), coef(u, v + 1)], fill=rgb.getpixel((u, v)))
    ox, oy = 10 + S * k, 10; hw = k; hh = k / 2
    put(top, lambda u, v: (ox + (u - v) * hw, oy + (u + v) * hh))
    put(left, lambda u, v: (ox - S * hw + u * hw, oy + S * hh + u * hh + v * k), 0.85)
    put(right, lambda u, v: (ox + u * hw, oy + 2 * S * hh - u * hh + v * k), 0.66)
    return canvas

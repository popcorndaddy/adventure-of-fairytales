"""v5 machine textures: Create-style clean bevelled panels with structured grain (no random speckle), v5 ramps."""
from PIL import Image
from pal import C

def panel(ramp="iron", rivets=True, variant=0, lift=0):
    """1 px dark seam, 1 px lit bevel top/left, shaded bottom/right, a face with horizontal brushed grain."""
    import pal
    C = lambda r, t: pal.C(r, max(1, min(8, t + lift)))
    im = Image.new("RGBA", (16, 16))
    grain = [2, 2, 3, 2, 2, 2, 1, 2, 2, 3, 2, 2, 2, 1] if variant == 0 else [2, 2, 2, 3, 2, 1, 2, 2, 2, 2, 3, 2, 1, 2]
    for y in range(16):
        for x in range(16):
            t = grain[(y - 1) % 14]
            if (x + 3 * y + variant * 5) % 13 == 0 and t == 2: t = 3        # short highlight streaks along the grain
            if (x * 7 + y * 3 + variant) % 17 == 0 and t == 2: t = 1
            im.putpixel((x, y), C(ramp, t))
    for i in range(16):
        im.putpixel((i, 0), C(ramp, 1)); im.putpixel((0, i), C(ramp, 1))
        im.putpixel((i, 15), C(ramp, 1)); im.putpixel((15, i), C(ramp, 1))
    for i in range(1, 15):
        im.putpixel((i, 1), C(ramp, 4)); im.putpixel((1, i), C(ramp, 3))
        im.putpixel((i, 14), C(ramp, 1)); im.putpixel((14, i), C(ramp, 1))
    im.putpixel((1, 1), C(ramp, 6)); im.putpixel((14, 1), C(ramp, 3)); im.putpixel((1, 14), C(ramp, 3))
    if rivets:
        for (x, y) in [(3, 3), (11, 3), (3, 11), (11, 11)]:
            im.putpixel((x, y), C(ramp, 6)); im.putpixel((x + 1, y), C(ramp, 4)); im.putpixel((x, y + 1), C(ramp, 4)); im.putpixel((x + 1, y + 1), C(ramp, 1))
    return im

def band():
    """Brass strap: lit top edge, rounded body, shadowed lower edge, three iron rivets."""
    im = Image.new("RGBA", (16, 16))
    rows = [7, 6, 6, 5, 5, 5, 5, 4, 4, 4, 4, 4, 3, 3, 2, 1]
    for y in range(16):
        for x in range(16): im.putpixel((x, y), C("brass", rows[y]))
    for x in (2, 7, 12):
        im.putpixel((x, 6), C("iron", 7)); im.putpixel((x + 1, 6), C("iron", 5)); im.putpixel((x, 7), C("iron", 5)); im.putpixel((x + 1, 7), C("iron", 2))
    return im

def soot():
    im = panel("char", rivets=False, variant=1); return im

def fire_port(im, x0, y0, w, h, lit):
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            edge = x in (x0, x0 + w - 1) or y in (y0, y0 + h - 1)
            if edge: im.putpixel((x, y), C("brass", 6 if (y == y0 or x == x0) else 3))
            elif lit:
                d = (y - y0) / (h - 1)
                im.putpixel((x, y), C("ember", 8 if d > 0.75 else 6 if d > 0.5 else 5 if d > 0.25 else 4))
            else: im.putpixel((x, y), C("char", 2 if (y - y0) % 2 else 1))
    for x in range(x0 + 2, x0 + w - 1, 2):
        for y in range(y0 + 1, y0 + h - 1): im.putpixel((x, y), C("iron", 2) if not lit else C("ember", 2))
    for p in [(x0, y0), (x0 + w - 1, y0), (x0, y0 + h - 1), (x0 + w - 1, y0 + h - 1)]: im.putpixel(p, C("brass", 2))

def smelter_front(lit):
    im = panel(variant=1, rivets=True)
    fire_port(im, 4, 3, 8, 5, lit); fire_port(im, 4, 9, 8, 5, lit)
    return im

def textures():
    import items
    return {"panel": panel(variant=0), "panel2": panel(variant=1), "panel_plain": panel(rivets=False, variant=0),
            "band": band(), "brass": panel("brass", rivets=False, variant=1, lift=2), "dark": soot(),
            "front_off": smelter_front(False), "front_on": smelter_front(True),
            "gear": items.gear("brass")}

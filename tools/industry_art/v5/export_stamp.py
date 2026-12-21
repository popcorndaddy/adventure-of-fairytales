"""Exports the approved stamp and ink art into Buddies. Tinted parts (stamp pad, ink, the stamp mark) are exported in
grey: the game multiplies in the dye."""
import sys
sys.path.insert(0, ".")
from PIL import Image
import pal, stamp_items

BUD = "/home/claude/adventure-of-fairytales/buddies-mod/res/assets/aof_buddies/textures"
GREY = [(64, 64, 64), (92, 92, 92), (120, 120, 120), (150, 150, 150), (180, 180, 180), (208, 208, 208), (232, 232, 232), (250, 250, 250)]

def split(im, in_second):
    """Two layers from one sprite: pixels where in_second(x, y) go to the second, the rest to the first."""
    a, b = Image.new("RGBA", (16, 16)), Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            p = im.getpixel((x, y))
            if p[3]: (b if in_second(x, y) else a).putpixel((x, y), p)
    return a, b

def run():
    out = {}
    # stamp and ink (Buddies): grey pad and grey ink, tinted by the ink colour
    pal.RAMPS["ink"] = GREY
    st = stamp_items.sprite(stamp_items.STAMP, "wood", None, "ink")
    out[f"{BUD}/item/stamp.png"], out[f"{BUD}/item/stamp_pad.png"] = split(st, lambda x, y: y >= 11)
    jar = stamp_items.sprite(stamp_items.INKPOT, "wood", None, "ink")
    out[f"{BUD}/item/ink.png"], out[f"{BUD}/item/ink_fill.png"] = split(jar, lambda x, y: y >= 4)
    mark = Image.new("RGBA", (5, 5))
    for j, r in enumerate(stamp_items.STAMP_MARK):
        for i, ch in enumerate(r):
            if ch != ".": mark.putpixel((i, j), GREY[int(ch) + 3] + (235,))     # ink takes a touch of what's under it
    out[f"{BUD}/misc/stamp_mark.png"] = mark
    import os
    for path, im in out.items():
        os.makedirs(os.path.dirname(path), exist_ok=True); im.save(path)
    return out

if __name__ == "__main__":
    for p in run(): print(p.split("textures/")[1])

"""Exports the approved crate-tier, fork, reach, stamp and ink art into the two mods (Task 8 of the crate-tiers plan).
Tinted parts (fork prong tips, stamp pad, ink, the stamp mark) are exported in grey: the game multiplies in the dye."""
import sys
sys.path.insert(0, ".")
from PIL import Image
import pal, crate_tiers, crate_items

IND = "/home/claude/adventure-of-fairytales/industry-mod/res/assets/aof_industry/textures"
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
    # crate tiers (the Moonsilver lid's gem sockets are drawn dark: the renderer lays the channel colours on them)
    crate_tiers.EXTRA.update({"q": pal.RAMPS["moon"][0], "Q": pal.RAMPS["moon"][1], "u": pal.RAMPS["moon"][0], "U": pal.RAMPS["moon"][1]})
    for tier in ("iron", "emberbrass", "moonsilver"):
        for face in ("front", "side", "top"):
            out[f"{IND}/block/{tier}_sorting_crate_{face}.png"] = crate_tiers.texture(tier, face)
    out[f"{IND}/item/reach_upgrade.png"] = crate_items.reach()
    # fork: body with silver tips; tips again in grey on two layers the game tints per prong
    crate_items.DYES["grey"] = (GREY[3], GREY[5], GREY[7])
    body = crate_items.fork("grey", "grey")
    tips = lambda side: (lambda x, y: y <= 3 and (x in (4, 5) if side == "a" else x in (10, 11)))
    out[f"{IND}/item/moonsilver_tuning_fork.png"] = body
    out[f"{IND}/item/moonsilver_tuning_fork_prong_a.png"] = split(body, tips("a"))[1]
    out[f"{IND}/item/moonsilver_tuning_fork_prong_b.png"] = split(body, tips("b"))[1]
    import machine_tiers                                       # smelter/press tier trims (preview sent; release waits for approval)
    for n, im in machine_tiers.textures().items(): out[f"{IND}/block/{n}.png"] = im
    out[f"{IND}/misc/white.png"] = Image.new("RGBA", (16, 16), (255, 255, 255, 255))
    # stamp and ink (Buddies): grey pad and grey ink, tinted by the ink colour
    pal.RAMPS["ink"] = GREY
    st = crate_items.sprite(crate_items.STAMP, "wood", None, "ink")
    out[f"{BUD}/item/stamp.png"], out[f"{BUD}/item/stamp_pad.png"] = split(st, lambda x, y: y >= 11)
    jar = crate_items.sprite(crate_items.INKPOT, "wood", None, "ink")
    out[f"{BUD}/item/ink.png"], out[f"{BUD}/item/ink_fill.png"] = split(jar, lambda x, y: y >= 4)
    mark = Image.new("RGBA", (5, 5))
    for j, r in enumerate(crate_items.STAMP_MARK):
        for i, ch in enumerate(r):
            if ch != ".": mark.putpixel((i, j), GREY[int(ch) + 3] + (235,))     # ink takes a touch of what's under it
    out[f"{BUD}/misc/stamp_mark.png"] = mark
    import os
    for path, im in out.items():
        os.makedirs(os.path.dirname(path), exist_ok=True); im.save(path)
    return out

if __name__ == "__main__":
    for p in run(): print(p.split("textures/")[1])

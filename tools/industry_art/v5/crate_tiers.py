"""Sorting Crate tiers: the approved crate as a role grid, re-materialed per tier, plus hand-placed tier features.
Roles: A-D iron frame (mid, rivet, dark, darkest), E/H interior dark, F/G/I Leafy's green lights, J-M oak planks, N-P brass trim."""
from PIL import Image
from pal import RAMPS
BASE = {
 "front": ["DCCCCCCCCCCCCCCD","CABAAAAAAAAAABAC","CAMLNPPPPPPPNLAC","CAKNOEEEEEEONKAC","CAJNPEHHHHEPNJAC","CAKNPPPPPPPPNKAC",
           "CBCCCCCCCCCCCCBC","CAKLKDDDDDDDKLAC","CAKKKDIDGDFDKKAC","CAJJJDDDDDDDJJAC","CAKLMKKKCKKLMKAC","CBCCCCCCCCCCCCBC",
           "CAJJJJJJJJJJJJAC","CAKLLMKKKLLLMKAC","CABAAAAAAAAAABAC","DCCCCCCCCCCCCCCD"],
 "side":  ["DCCCCCCCCCCCCCCD","CABAAAAAAAAAABAC","CAMMLLKKNPKLMKAC","CAKKKKKKNPKKKKAC","CAJJJJJJNPJJJJAC","CBCCCCCCCCCCCCBC",
           "CAKLLLKKNPKLMKAC","CAKKKKKKNPKDKKAC","CAJJJJJNPPNBAJAC","CAKKLLLNOPNADKAC","CAKKKKKKNPKDKKAC","CBCCCCCCCCCCCCBC",
           "CAJJJJJNPPNJJJAC","CAKLMKNPPPPNKKAC","CABAAAAAAAAAABAC","DCCCCCCCCCCCCCCD"],
 "top":   ["DCCCCCCCCCCCCCCD","CABAAAAAAAAAABAC","CAPPPPPPPPPPPPAC","CAPONNNNNNNNOPAC","CAPNDDDDDDDDNPAC","CAPNDEGEEDEDNPAC",
           "CAPNDIEEGEEDNPAC","CAPNDDDDDDDDNPAC","CAPNDEEDEGIDNPAC","CAPNDEGEEEEDNPAC","CAPNDDDDDDDDNPAC","CAPONNNNNNNNOPAC",
           "CAPPPPPPPPPPPPAC","CANNNNNNNNNNNNAC","CABAAAAAAAAAABAC","DCCCCCCCCCCCCCCD"],
}
BASE_COL = {"A": (132, 138, 146), "B": (184, 190, 198), "C": (84, 88, 96), "D": (46, 48, 54), "E": (20, 18, 18), "F": (40, 80, 36),
            "G": (70, 140, 60), "H": (46, 40, 34), "I": (150, 230, 110), "J": (96, 62, 34), "K": (140, 98, 56), "L": (172, 124, 74),
            "M": (200, 156, 98), "N": (150, 106, 44), "O": (246, 214, 128), "P": (214, 170, 84)}
R = RAMPS
TIERS = {
    "wooden": {},
    # trim becomes iron; the frame goes heavier and darker
    "iron": {"N": R["iron"][2], "P": R["iron"][4], "O": R["iron"][6], "A": (112, 118, 126), "C": (66, 70, 78), "D": (34, 36, 42)},
    "emberbrass": {"N": R["ebrass"][2], "P": R["ebrass"][4], "O": R["ebrass"][6], "A": (120, 116, 118), "C": (74, 68, 70), "D": (40, 34, 36)},
    "moonsilver": {"N": R["moon"][2], "P": R["moon"][4], "O": R["moon"][7], "A": (128, 138, 162), "C": (70, 78, 104), "D": (34, 38, 60), "B": (214, 224, 246)},
}

def iron_straps(g, face):
    """Iron-bound: riveted iron straps across the planks."""
    if face == "front":
        for x in range(2, 14): g[12][x] = "s"; g[13][x] = "S"
        for x in (3, 7, 12): g[12][x] = "r"
    if face == "side":
        for y in (3, 4): 
            for x in range(2, 14): g[y][x] = "s" if y == 3 else "S"
        for x in range(2, 14): g[12][x] = "s"; g[13][x] = "S"
        for x in (3, 12): g[3][x] = "r"; g[12][x] = "r"
    for y, x in ((2, 2), (2, 13), (13, 2), (13, 13)):          # corner brackets
        g[y][x] = "r"

def ember_lock(g, face):
    """Emberbrass: a glowing lock plate on the front; a funnel mouth on top (it gathers)."""
    if face == "front":
        lock = ["NPN", "PeP", "NyN"]
        for j, row in enumerate(lock):
            for i, ch in enumerate(row): g[9 + j][7 + i] = ch
        g[8][8] = "N"
    if face == "top":
        ring = {4: "NNNNNNNN", 5: "NDDDDDDN", 6: "NDEEEEDN", 7: "NDEyyEDN", 8: "NDEyyEDN", 9: "NDEEEEDN", 10: "NDDDDDDN"}
        for y, row in ring.items():
            for i, ch in enumerate(row): g[y][4 + i] = ch
        for y, x in ((4, 4), (4, 11), (10, 4), (10, 11)): g[y][x] = "O"

def moon_inlay(g, face):
    """Moonsilver: a crescent on top (the attunement), star inlay set into the planks that twinkles."""
    if face == "top":
        sky = ["...ww...",      # a round moon on a near-black sky: lit crescent on the left, the dark side faintly lit
               "..wwdd..",
               ".wmdddd.",
               ".wmdddd.",
               ".wmdddd.",
               ".wmdddd.",
               "..wwdd..",
               "...ww..."]
        for j, row in enumerate(sky):
            for i, ch in enumerate(row): g[4 + j][4 + i] = "E" if ch == "." else ch
        for (y, x), ch in (((3, 11), "q"), ((10, 3), "u")):  # two channel gems (the fork's two dye colours; example red + blue)
            g[y][x] = g[y][x + 1] = g[y + 1][x] = g[y + 1][x + 1] = ch
            g[y][x] = ch.upper()
    if face == "front":
        for y, x in ((10, 4), (13, 10), (12, 5)): g[y][x] = "t"
    if face == "side":
        for y, x in ((3, 4), (7, 12), (13, 4)): g[y][x] = "t"

EXTRA = {
    "s": (122, 128, 138), "S": (78, 82, 92), "r": (200, 206, 214),                       # iron strap, its shadow, rivet
    "e": R["ember"][7], "y": R["ember"][5],                                               # ember glow core
    "q": (176, 46, 38), "Q": (232, 104, 84), "u": (52, 72, 172), "U": (112, 140, 232),                        # channel gems (dye colours)
    "w": R["moon"][7], "m": R["moon"][5], "t": R["moon"][6], "d": R["moon"][2],                              # moonsilver crescent, edge, inlay
}

def texture(tier, face):
    g = [list(r) for r in BASE[face]]
    if tier == "iron": iron_straps(g, face)
    if tier == "emberbrass": iron_straps(g, face) if False else None; ember_lock(g, face)
    if tier == "moonsilver": moon_inlay(g, face)
    pal = dict(BASE_COL); pal.update(TIERS[tier]); pal.update(EXTRA)
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(g):
        for x, ch in enumerate(row): im.putpixel((x, y), pal[ch] + (255,))
    return im

if __name__ == "__main__":
    import sys, importlib
    from PIL import ImageDraw, ImageFont
    sys.argv = [sys.argv[0]]
    import machines as M
    F = ImageFont.truetype("/home/claude/adventure-of-fairytales/tools/industry_art/fonts/Tiny5.ttf", 16)
    names = {"wooden": "Wooden (today)", "iron": "Iron-bound: depot", "emberbrass": "Emberbrass: gatherer", "moonsilver": "Moonsilver: attuned pair"}
    shots = []
    for t in TIERS:
        tx = {f: texture(t, f) for f in ("front", "side", "top")}
        shots.append((t, M.render([(0, 0, 0, 16, 16, 16, tx["top"], tx["front"], tx["side"])]), tx))
    W = 440
    out = Image.new("RGBA", (W * 4, 760), (46, 46, 52, 255)); d = ImageDraw.Draw(out)
    for i, (t, shot, tx) in enumerate(shots):
        out.alpha_composite(shot.crop((0, 120, 440, 520)), (i * W, 0))
        for j, f in enumerate(("front", "side", "top")):
            out.alpha_composite(tx[f].resize((128, 128), Image.NEAREST), (i * W + 12 + j * 140, 420))
        d.text((i * W + 14, 560), names[t], font=F, fill=(236, 214, 150))
    # a depot: four Iron-bound crates touching, beside a single Moonsilver
    tx = {f: texture("iron", f) for f in ("front", "side", "top")}
    parts = [(x * 16, 0, 0, x * 16 + 16, 16, 16, tx["top"], tx["front"], tx["side"]) for x in range(3)]
    depot = M.render(parts, size=(900, 520), ox=300, oy=380)
    out.alpha_composite(depot.crop((0, 140, 900, 340)).resize((900, 200)), (0, 590)) if False else None
    out.save("/tmp/crate_tiers.png")
    print("ok")

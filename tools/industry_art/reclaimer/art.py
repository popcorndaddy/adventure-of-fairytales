"""The Reclaimer's hand-drawn 32x32 atlas, second pass (owner, 21 Dec 20:27: the first looked flat). Studied against vanilla's
anvil, grindstone and lectern: every face is drawn to its own size with a bevel (a lighter top and left edge, a darker bottom
and right edge, never black), parts contrast with each other (stone plinth, iron anvil, brass trim, pale grindstone), the
anvil's striking face is polished lighter with lengthwise wear and a few dents. Assembler palette plus two polished-iron
highlights and three grindstone greys from vanilla's grindstone.   python3 art.py <assets/aof_industry>"""
import sys, os, importlib.util
from PIL import Image
H = os.path.dirname(os.path.abspath(__file__))
sp = importlib.util.spec_from_file_location('md', H + '/../assembler_medieval/textures.py'); MD = importlib.util.module_from_spec(sp); sp.loader.exec_module(MD)
PAL = dict(MD.PAL); PAL.update({'f': '858090', 'F': 'A39EAC', 'W': 'C2C2BE', 'X': 'A0A09C', 'Y': '7E7E7A'})
R = {
    'plinth_top': (0, 0, ["EEEEEEEEEEEEED", "EDDDDDDBDDDDDC", "EDDCDDDBDDDDDC", "EDDDDDDBDDCDDC", "EDDDDDDBDDDDDC", "EDCDDDDBDDDDDC",
                          "EDDDDDDBDDDDDC", "EBBBBBBBBBBBBC", "EDDDDDDBDDDDDC", "EDDDDCDBDDDDDC", "EDDDDDDBDDDCDC", "EDDDDDDBDDDDDC",
                          "EDDCDDDBDDDDDC", "DCCCCCCCCCCCCC"]),
    'top_face': (14, 0, ["eeeeeeeeeeee", "effffffffffd", "effffffffffd", "efffffeffffd", "eFFFFFFFFFFd", "eFFFFFFFFFFd", "effffffffffd", "effefffffffd", "effffffffffd", "effffffffefd", "effffffffffd", "dddddddddddd"]),   # polished: a calm lighter band down its length, two dents
    'neck': (26, 0, ["cccccb", "eddddc", "edddcc", "eddddc"]),
    'neck_front': (26, 4, ["ccccc", "epqpc", "eqsqc", "epqpc"]),
    'hammer_side': (26, 8, ["edc", "fdc", "edc", "dcc"]),
    'hammer_end': (29, 8, ["FFf", "Ffe", "fee"]),
    'brass': (29, 11, ["JJI", "JIH", "JIH", "IHH"]),
    'plinth_side': (0, 14, ["EEEEDEEEEEEDEE", "DDCDDDDDCDDDDD", "CCCBCCCCCCBCCC"]),
    'top_side': (14, 12, ["FFfFFFFFFfFF", "eeeeeefeeeee", "deeddeeeedde", "cccccbcccccc"]),
    'foot_side': (0, 17, ["JJIJJJJIJJ", "dcddcdddcd"]),
    'foot_top': (0, 19, ["eeeeeeeeee"] + ["eddddddddc"] * 8 + ["dccccccccc"]),
    'wheel_face': (10, 17, ["YWWWWY", "WXXXXW", "WXHHXW", "WXHHXW", "WXXXXW", "YWWWWY"]),
    'wheel_edge': (16, 16, ["WX", "XX", "XW", "WX", "XX", "XY"]),
    'handle': (18, 16, ["NMNNMNMN"]),
    'wrap': (18, 17, ["OoO"]),
}
def rgb(c): return tuple(int(PAL[c][i:i + 2], 16) for i in (0, 2, 4))
def build():
    im = Image.new("RGBA", (32, 32))
    for n, (x0, y0, rows) in R.items():
        assert all(len(r) == len(rows[0]) for r in rows), n
        for y, r in enumerate(rows):
            for x, c in enumerate(r):
                assert im.getpixel((x0 + x, y0 + y))[3] == 0, (n, x, y)
                im.putpixel((x0 + x, y0 + y), rgb(c) + (255,))
    return im
def region(n): x0, y0, rows = R[n]; return x0, y0, len(rows[0]), len(rows)
def uvs(name, face, lo, hi):
    """The face takes its region from the top-left, one pixel per unit; a face bigger than its region is never stretched past it."""
    d = [hi[i] - lo[i] for i in range(3)]
    w, h = {'north': (d[0], d[1]), 'south': (d[0], d[1]), 'east': (d[2], d[1]), 'west': (d[2], d[1]), 'up': (d[0], d[2]), 'down': (d[0], d[2])}[face]
    x0, y0, rw, rh = region(name); w, h = min(rw, w), min(rh, h)
    return [x0 / 2, y0 / 2, (x0 + w) / 2, (y0 + h) / 2]
if __name__ == "__main__": build().save(f"{sys.argv[1]}/textures/block/reclaimer.png")

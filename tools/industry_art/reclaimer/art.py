"""The Reclaimer's hand-drawn 32x32 atlas, third pass (22 Dec: anvil made long and narrow like vanilla's, gold corner
blocks replaced by dark iron straps, the glowing window replaced by a small engraved rune; earlier: second pass (owner, 21 Dec 20:27: the first looked flat). Studied against vanilla's
anvil, grindstone and lectern: every face is drawn to its own size with a bevel (a lighter top and left edge, a darker bottom
and right edge, never black), parts contrast with each other (stone plinth, iron anvil, brass trim), the
anvil's striking face is polished lighter with lengthwise wear and a few dents. Assembler palette plus two polished-iron
highlights.   python3 art.py <assets/aof_industry>"""
import sys, os, importlib.util
from PIL import Image
H = os.path.dirname(os.path.abspath(__file__))
sp = importlib.util.spec_from_file_location('md', H + '/../assembler_medieval/textures.py'); MD = importlib.util.module_from_spec(sp); sp.loader.exec_module(MD)
PAL = dict(MD.PAL); PAL.update({'f': '858090', 'F': 'A39EAC'})
R = {
    # dark stone plinth: a chiselled border, a lighter top-left edge, a darker bottom-right edge (never black)
    'plinth_top': (0, 0, ["EEEEEEEEEEEEED", "EDDDDDDDDDDDDC", "EDCCCCCCCCCCDC", "EDCDDDDDDDDCDC", "EDCDDDDCDDDCDC", "EDCDDDDDDDDCDC",
                          "EDCDCDDDDDDCDC", "EDCDDDDDDDDCDC", "EDCDDDDDDCDCDC", "EDCDDDDDDDDCDC", "EDCDDCDDDDDCDC", "EDCDDDDDDDDCDC",
                          "EDCCCCCCCCCCDC", "DCCCCCCCCCCCCC"]),
    # the anvil's striking face, long and narrow like vanilla's: polished, a calm lighter band down its length, two dents,
    # the hardy hole (square) and the pritchel hole (round) near the heel
    'top_face': (14, 0, ["eeeeeeeeeeee", "efffffffffFd", "effffeffffFd", "eFFFFFFFbcFd", "eFFFFFFccbFd", "eFFFFFFFFFFd", "efffffffeffd",
                         "effffffffffd", "dddddddddddd"]),
    'neck': (14, 24, ["ccccccb", "edddddc", "eddcddc", "edddddc"]),
    'neck_front': (21, 24, ["ccccccb", "edddddc", "edpqpdc", "edddddc"]),    # a thin engraved rune line: the magic that lifts the hammer
    'hammer_side': (26, 8, ["edc", "fdc", "edc", "dcc"]),
    'hammer_end': (29, 8, ["FFf", "Ffe", "fee"]),
    'brass': (29, 11, ["JJI", "JIH", "JIH", "IHH"]),
    'top_side': (14, 9, ["FFfFFFFFFfFF", "eeeeeeefeeee", "deeddeeeedde", "dddcddddcddd", "cccccbcccccc"]),
    'plinth_side': (0, 14, ["EEEDEEEEEDEEEE", "DDCDDDDDCDDDDD", "CCBCCCCBCCCCBC"]),
    'handle': (18, 16, ["NMNNMNMN"]),
    'wrap': (18, 17, ["OoO"]),
    'foot_side': (0, 17, ["HIHHIHHHIHHH", "dcddcdddcdcd"]),                 # a thin brass rim over dark iron
    'foot_top': (0, 19, ["eeeeeeeeeeee"] + ["eddddddddddc"] * 8 + ["dccccccccccc"]),
    'top_end': (14, 18, ["FFfFFFFFF", "eeeefeeee", "deeddeede", "dddcddddd", "ccccbcccc"]),
    'strap': (23, 18, ["dcb", "cIb", "cbb", "bba"]),                       # dark iron corner straps, one brass rivet
    'underside': (14, 23, ["bbcbbbbcbbb"]),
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

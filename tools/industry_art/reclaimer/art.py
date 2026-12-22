"""The Reclaimer's hand-drawn 32x32 atlas (owner approved the look and motion, 21 Dec 20:23). Assembler palette
(assembler_medieval/textures.py) plus three grindstone greys studied from vanilla's grindstone. Iron follows vanilla's anvil:
soft value bands, worn lighter on the striking face, edges a darker shade of iron, never black.
python3 art.py <assets/aof_industry> writes textures/block/reclaimer.png"""
import sys, os, importlib.util
from PIL import Image
H = os.path.dirname(os.path.abspath(__file__))
sp = importlib.util.spec_from_file_location('md', H + '/../assembler_medieval/textures.py'); MD = importlib.util.module_from_spec(sp); sp.loader.exec_module(MD)
st = importlib.util.spec_from_file_location('st', H + '/../sorting_station/station.py'); ST = importlib.util.module_from_spec(st); st.loader.exec_module(ST)
PAL = dict(MD.PAL); PAL.update({'W': 'BABAB6', 'X': '9C9C98', 'Y': '7E7E7A'})
R = {
    'stone': (0, 0, ST.R['stone'][2]),                       # the Sorting Station's dressed stone: the same workshop
    'anvil': (16, 0, ["eedeeeedeeeeedee", "ddcdddddcddddcdd", "ccbccccccbcccccc"]),
    'anvil_top': (16, 3, ["dddddddddddddddd", "deeeeeeedeeeeeed", "deeedeeeeeeeeeed", "deeeeeeeeeedeeed", "deeeeeeeeeeeeeed",
                          "dedeeeeeeeeeeeed", "deeeeeeeeeeeeded", "deeeeedeeeeeeeed", "deeeeeeeeeeeeeed", "deeeeeeeedeeeeed",
                          "deeeeeeeeeeeeeed", "cddddddddddddddc"]),
    'head': (16, 15, ["edde", "dccd", "dcdd", "dccd", "ddcd", "cddc"]),
    'rune': (20, 15, ["AqqpqrqqA", "prsrtrsrp", "AqqpqrqqA"]),
    'brass': (0, 16, ["JJJI", "JIIH", "JIIH", "IHHH"]),
    'copper': (4, 16, ["URRS", "RRRS", "RRSS", "SSST"]),
    'grind': (8, 16, ["WWXW", "WXXX", "XXYX", "XYYY"]),
    'wood': (0, 20, ["NMNNMNNMNNMN", "LMLLMLLLMLLM"]),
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
    """One pixel per model unit, never stretched; a face takes the patch of its region it needs."""
    d = [hi[i] - lo[i] for i in range(3)]
    w, h = {'north': (d[0], d[1]), 'south': (d[0], d[1]), 'east': (d[2], d[1]), 'west': (d[2], d[1]), 'up': (d[0], d[2]), 'down': (d[0], d[2])}[face]
    x0, y0, rw, rh = region(name); w, h = max(1, min(rw, round(w))), max(1, min(rh, round(h)))
    ox = int(abs(lo[0]) + abs(lo[2])) % (rw - w + 1); oy = int(abs(lo[1])) % (rh - h + 1)
    return [(x0 + ox) / 2, (y0 + oy) / 2, (x0 + ox + w) / 2, (y0 + oy + h) / 2]
if __name__ == "__main__": build().save(f"{sys.argv[1]}/textures/block/reclaimer.png")

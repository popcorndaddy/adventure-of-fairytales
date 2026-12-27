"""Chapter 9 art: the Resonance pocket's blocks and crystals, hand-placed pixel grids (owner approved the plan 22 Dec 04:52).
Studied first: vanilla amethyst (block, budding block, three buds and the cluster), calcite, smooth basalt, deepslate, tuff.
Resonance has to read apart from amethyst (uniform purple-pink), diamond (cyan) and our Moonsilver (pale blue-silver), so it is
an aurora: deep indigo at the root running up through periwinkle to pale cyan and near-white tips, and its shell is a cool
layered slate with a lit vein. Edges use each material's darkest shade, never black.
    python3 art.py <assets/aof_industry>      (writes textures/block/*.png and models/block/*.json)"""
import json, os, sys
from PIL import Image

PAL = {  # resonant slate: cool, layered
    'a': '1C1F2B', 'b': '262A38', 'c': '313646', 'd': '3D4356', 'e': '4B5268', 'f': '5C6479',
    # Resonance: indigo root to cyan tip
    'g': '262A55', 'h': '34407A', 'i': '4A5BA8', 'j': '6B7FD6', 'k': '8FB4EC', 'l': '9FE6F2', 'm': 'D2F7FA', 'n': 'F4FFFF',
    # a drained crystal: cold smoky grey-blue, the light gone out of it
    'p': '2A2D3A', 'q': '3A3F52', 'r': '4D5468', 's': '626A80', 't': '7B8399', 'u': '979FB2'}
# As the Extractor draws a crystal down it dims (each tone a step darker), and once it is empty it goes dark for good
# (owner, 22 Dec: a geode only gives so much; drained geodes stay dead). It fades in six steps, not two (owner, 25 Dec: "the
# crystals should slowly fade the less resonance it has in it, right now it's on or off"), each step the same drop in brightness.
DIM = dict(zip('ghijklmn', 'gghhijjk'))
DARK = dict(zip('ghijklmn', 'abpqrstu'))
FADE = 6
def recolour(rows, m): return [''.join(m.get(c, c) for c in r) for r in rows]
def faded(rows, k):
    """Step k of FADE: 0 full, FADE the dark recolour. The colours travel full, dim, dark (each pixel mixed between the
    hand-placed recolours), paced so the crystal's brightness drops by the same amount every step. Mixing evenly in time made
    it go dim in three steps and then hardly change (owner, 26 Dec: still "on or off")."""
    full, dim, dark = grid_img(rows), grid_img(recolour(rows, DIM)), grid_img(recolour(rows, DARK))
    def mix(u):   # u 0..2 along full -> dim -> dark
        a, b, t = (full, dim, u) if u <= 1 else (dim, dark, u - 1)
        out = Image.new('RGBA', a.size)
        for y in range(a.size[1]):
            for x in range(a.size[0]):
                p, q = a.getpixel((x, y)), b.getpixel((x, y))
                out.putpixel((x, y), tuple(round(p[i] + (q[i] - p[i]) * t) for i in range(4)))
        return out
    def lum(im):
        px = [p for p in im.getdata() if p[3] > 0]
        return sum(0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2] for p in px) / max(1, len(px))
    if k <= 0: return full
    if k >= FADE: return dark
    want = lum(full) + (lum(dark) - lum(full)) * k / FADE
    lo, hi = 0.0, 2.0
    for _ in range(30):   # brightness falls steadily along the path, so halve the interval down to the wanted step
        mid = (lo + hi) / 2
        if lum(mix(mid)) > want: lo = mid
        else: hi = mid
    return mix((lo + hi) / 2)
def drain_suffix(k): return '' if k == 0 else '_dark' if k == FADE else f'_drain{k}'

SLATE = ["cdddcccddcddcccd", "eddeedddeeddedde", "dddddcddddcdddcd", "ccdcccdccccdcccc", "bbcbbbbbcbbbbcbb", "deeeddeedeeedded",
         "ddddfdddddddddfd", "dcddddcdddcdddcd", "cccdcccccdcccdcc", "bbbbbcbbbbbbcbbb", "eedeeddeeedeedee", "ddddddfdddddddfd",
         "dcdddcddddcddddd", "ccccdcccccccdccc", "bbcbbbbbbcbbbbbb", "deedeeddeeedeeed"]
# a lit vein of Resonance through the slate, placed by hand: (x, y, tone) of its core, with a short branch; a dim edge on its
# left and a darker rim on its right
VEIN = [(13, 1, 'j'), (12, 2, 'k'), (12, 3, 'l'), (11, 4, 'l'), (10, 5, 'k'), (10, 6, 'l'), (9, 7, 'm'), (8, 8, 'l'), (8, 9, 'k'),
        (7, 10, 'k'), (6, 11, 'l'), (5, 12, 'k'), (4, 13, 'j'), (11, 7, 'j'), (12, 8, 'k'), (13, 9, 'j')]
# the crystal: rounded facets, each lit on its upper left and shaded on its lower right, set in darker joints
BLOCK = ["jlkjjjiihgijjjjh", "jjjjjiihhgijkjih", "jjjkiihhgiijjjih", "ijjiihhgiiijjiih", "iiiihhggijjjiihg", "ghhhhggijjkjiihg",
         "hgggggijjkljiihg", "hhhhgijjkkjjiihg", "iihhgijkkjjiihhg", "jiihgijjjjiihhgg", "jjihggiiiiihhggh", "jjjhgghhhhhhggii",
         "kjjihggggggggiij", "jkjiihhhgghiijjj", "ijjjiihhhghijjkj", "iijjjiihhghijjjj"]   # big broken facets, lit top-left, dark joints (22 Dec, redrawn: the scale pattern read as fish scales)
# Budding Resonance: the same crystal, split from a dark heart by four lit cracks and broken rings, like a sound spreading out:
# our mark, unlike budding amethyst's dark cross
SING_MARKS = {(7, 7): 'g', (8, 7): 'g', (7, 8): 'g', (8, 8): 'g', (6, 6): 'h', (9, 6): 'h', (6, 9): 'h', (9, 9): 'h',
              (5, 5): 'l', (4, 4): 'l', (3, 3): 'k', (10, 5): 'l', (11, 4): 'l', (12, 3): 'k', (5, 10): 'l', (4, 11): 'l', (3, 12): 'k',
              (10, 10): 'l', (11, 11): 'm', (12, 12): 'k', (6, 5): 'g', (11, 5): 'g', (6, 11): 'g', (11, 12): 'g',
              (7, 3): 'l', (8, 3): 'm', (7, 12): 'l', (8, 12): 'k', (3, 7): 'l', (3, 8): 'k', (12, 7): 'm', (12, 8): 'l'}
CLUSTER = [".......n........", ".......nm.......", "......nmlk......", "......nmlk......", "..n...mlkj......", "..nm..mlkj...n..",
           ".nmlk.mlkj..nm..", ".nmlk.lkji.nmlk.", ".mlkj.lkji.nmlk.", ".mlkj.lkji.mlkj.", ".lkji.kjih.mlkj.", ".lkji.kjih.lkji.",
           ".kjihjkjihilkji.", "..jihhjjihhkjih.", "..hhgiihhgghihh.", "...gghhggghgg..."]   # chunky prisms: lit, light, mid, shade columns
BLOOM = ["................"] * 6 + [".......n........", ".......nm.......", "......nmlk......", "......mlkj......", "...nm.mlkj.nm...", "..nmlkmlkjnmlk..",
                                 "..mlkjlkjimlkj..", "..lkjilkjilkji..", "...jihkjihjih...", "....hggihhgg...."]
SLIVER = ["................"] * 10 + [".......n........", ".......nm.......", "......nmlk......", "....nmmlkjnm....", "....lkjihgkj....", ".....hhggg......"]
# the Echo Bloom's faces: main prism (x0-3, full height, root to tip), its tip (x4-6 y0-3), the leaning side prisms (x7-9 y0-11),
# the tops (x10-13 y0-3); the rest is the root colour
ECHO_MAIN = ["nmlk", "nmlk", "nmlj", "mmlj", "mlkj", "mlkj", "lkkj", "lkji", "lkji", "kjji", "kjii", "kjih", "jiih", "jihh", "ihhg", "hhgg"]  # facet columns: lit, light, mid, shade
ECHO_TIP = ["nnm", "nmm", "nml", "mml"]
ECHO_SIDE = ["nml", "nmk", "mlk", "mlk", "lkj", "lkj", "kji", "kji", "jih", "jih", "ihg", "hhg"]
ECHO_TOP = ["nmmn", "mnnm", "mnnm", "nmmn"]
def echo_rows():
    rows = [['h'] * 16 for _ in range(16)]
    for y, r in enumerate(ECHO_MAIN): rows[y][0:4] = r
    for y, r in enumerate(ECHO_TIP): rows[y][4:7] = r
    for y, r in enumerate(ECHO_SIDE): rows[y][7:10] = r
    for y, r in enumerate(ECHO_TOP): rows[y][10:14] = r
    return [''.join(r) for r in rows]

def grid_img(rows, size=16):
    im = Image.new('RGBA', (size, size))
    for y, r in enumerate(rows):
        assert len(r) == size, (y, r, len(r))
        for x, c in enumerate(r):
            if c != '.': im.putpixel((x, y), tuple(int(PAL[c][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    return im

def slate():
    rows = [list(r) for r in SLATE]
    for x, y, t in VEIN:
        rows[y][x] = t
        if rows[y][x - 1] in 'abcdef': rows[y][x - 1] = 'i'
        if x + 1 < 16 and rows[y][x + 1] in 'abcdef': rows[y][x + 1] = 'g'
    return grid_img([''.join(r) for r in rows])

def singing():
    rows = [list(r) for r in BLOCK]
    for (x, y), t in SING_MARKS.items(): rows[y][x] = t
    return grid_img([''.join(r) for r in rows])

def models(M):
    """Block models: cube blocks; the three crystal stages as crossed planes (like vanilla's buds, growing on whichever face
    they're on, turned by the blockstate); the Echo Bloom as a lit prism with four leaning side prisms."""
    os.makedirs(M, exist_ok=True)
    for n in ('resonant_slate', 'resonance_block', 'budding_resonance'):
        faces = {f: {"uv": [0, 0, 16, 16], "texture": "#all", "cullface": f} for f in ("north", "south", "east", "west", "up", "down")}
        json.dump({"parent": "minecraft:block/block", "textures": {"all": f"aof_industry:block/{n}", "particle": f"aof_industry:block/{n}"},
                   "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": faces}]}, open(f"{M}/{n}.json", "w"))
    for n in ('resonance_sliver', 'resonance_bloom', 'resonance_cluster'):
        t = f"aof_industry:block/{n}"
        plane = lambda lo, hi, f1, f2: {"from": lo, "to": hi, "rotation": {"origin": [8, 8, 8], "axis": "y", "angle": 45, "rescale": True},
                                        "shade": False, "faces": {f1: {"uv": [0, 0, 16, 16], "texture": "#c"}, f2: {"uv": [0, 0, 16, 16], "texture": "#c"}}}
        json.dump({"ambientocclusion": False, "textures": {"particle": t, "c": t}, "render_type": "minecraft:cutout",
                   "elements": [plane([0.8, 0, 8], [15.2, 16, 8], "north", "south"), plane([8, 0, 0.8], [8, 16, 15.2], "west", "east")]},
                  open(f"{M}/{n}.json", "w"))
        for k in range(1, FADE + 1):                                            # each fade step: the same planes, its own colours
            tk = t + drain_suffix(k)
            json.dump({"parent": t, "textures": {"particle": tk, "c": tk}}, open(f"{M}/{n}{drain_suffix(k)}.json", "w"))
    t = "aof_industry:block/echo_bloom"; F = lambda uv: {k: {"uv": uv, "texture": "#e"} for k in ("north", "south", "east", "west")}
    def el(lo, hi, side_uv, rot, top_uv=(10, 0, 14, 4)):
        f = F(list(side_uv)); f["up"] = {"uv": list(top_uv), "texture": "#e"}; f["down"] = {"uv": [0, 15, 4, 16], "texture": "#e"}
        return {"from": lo, "to": hi, "rotation": rot, "faces": f, "forge_data": {"block_light": 15, "sky_light": 15}}
    els = [el([6, 0, 6], [10, 16, 10], (0, 0, 4, 16), {"origin": [8, 8, 8], "axis": "y", "angle": 45}),
           el([6.75, 16, 6.75], [9.25, 20, 9.25], (4, 0, 6.5, 4), {"origin": [8, 18, 8], "axis": "y", "angle": 45}),
           el([2.5, 0, 7], [5, 11, 9.5], (7, 0, 9.5, 11), {"origin": [5, 0, 8], "axis": "z", "angle": 22.5}),
           el([11, 0, 6.5], [13.5, 12, 9], (7, 0, 9.5, 11), {"origin": [11, 0, 8], "axis": "z", "angle": -22.5}),
           el([7, 0, 2.5], [9.5, 10, 5], (7, 0, 9.5, 11), {"origin": [8, 0, 5], "axis": "x", "angle": -22.5}),
           el([6.5, 0, 11], [9, 11, 13.5], (7, 0, 9.5, 11), {"origin": [8, 0, 11], "axis": "x", "angle": 22.5})]
    json.dump({"textures": {"particle": t, "e": t}, "render_type": "minecraft:cutout", "elements": els}, open(f"{M}/echo_bloom.json", "w"))

if __name__ == '__main__':
    A = sys.argv[1]; T = A + '/textures/block/'
    slate().save(T + 'resonant_slate.png'); grid_img(BLOCK).save(T + 'resonance_block.png'); singing().save(T + 'budding_resonance.png')
    for n, g in (('resonance_cluster', CLUSTER), ('resonance_bloom', BLOOM), ('resonance_sliver', SLIVER)):
        for k in range(FADE + 1): faded(g, k).save(T + n + drain_suffix(k) + '.png')
    grid_img(echo_rows()).save(T + 'echo_bloom.png')
    models(A + '/models/block')
    print('ok')

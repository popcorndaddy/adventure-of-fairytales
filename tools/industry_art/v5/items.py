"""v5 items, drawn per docs/art/style-guide.md: material-coloured selective outlines, 8-step hue-shifted ramps, vanilla proportions."""
import math
from PIL import Image
from pal import RAMPS, C, sprite, add_outline

def para(g, o, u, v, fn):
    det = u[0] * v[1] - u[1] * v[0]
    for y in range(16):
        for x in range(16):
            px, py = x + 0.5 - o[0], y + 0.5 - o[1]
            s = (px * v[1] - py * v[0]) / det; r = (u[0] * py - u[1] * px) / det
            if 0 <= s < 1 and 0 <= r < 1:
                t = fn(s, r)
                if t: g[(x, y)] = t

def grid_image(g, ramp):
    im = Image.new("RGBA", (16, 16))
    for (x, y), t in g.items():
        im.putpixel((x, y), C(*t) if isinstance(t, tuple) else C(ramp, t))
    return im

def ingot(ramp, mark=None):
    """A 3/4 bar like vanilla ingots: lit top with a bright ridge, mid front, darker end and foot."""
    g = {}
    L, length, width, h = (1.0, 7.0), (9, -4.5), (5, 2.5), 4      # 91% silhouette match with vanilla ingots
    N = (L[0] + width[0], L[1] + width[1])
    para(g, L, width, (0, h), lambda s, r: 3)                                   # end: dark
    para(g, N, length, (0, h), lambda s, r: 3 if r > 0.75 else 4)               # front: mid, darker foot
    para(g, L, length, width, lambda s, r: 7 if r > 0.7 else 6)                 # top: light, bright front ridge
    for p in [(4, 6), (5, 6), (6, 5)]: g[p] = 8            # glint near the lit end
    if mark == "crescent":                                   # Moonsilver's stamp: a small crescent pressed into the top
        for p in [(9, 4), (8, 5), (8, 6), (9, 7)]: g[p] = 4
        for p in [(10, 4), (9, 5), (9, 6), (10, 7)]: g[p] = 7
    if mark == "vein":                                       # Emberbrass: a glowing crack, white-hot core in a deep red edge
        crack = [(3, 8), (4, 7), (5, 7), (6, 6), (7, 6), (8, 6), (9, 5), (10, 5), (11, 4)]
        for i, p in enumerate(crack):
            if p in g: g[p] = ("ember", 7 if i in (3, 4) else 6)
        for (x, y) in crack:
            q = (x, y + 1)
            if q in g and isinstance(g[q], int) and q not in crack: g[q] = ("ember", 2)
    return add_outline(grid_image(g, ramp), ramp)

def sheet(ramp):
    """A thin pressed sheet, one pixel thick, with a lit leading edge."""
    g = {}
    L, length, width = (1.0, 8.0), (8, -4), (6, 3)
    N = (L[0] + width[0], L[1] + width[1])
    para(g, L, width, (0, 1), lambda s, r: 4)
    para(g, N, length, (0, 1), lambda s, r: 3)
    para(g, L, length, width, lambda s, r: 7 if r > 0.8 else 5 if (s > 0.7 and r < 0.5) else 6)
    for p in [(3, 8), (4, 8), (5, 7)]: g[p] = 8
    return add_outline(grid_image(g, ramp), ramp)

V4_GEAR = """
................
......kkkk......
...kk.k55k.kk...
..k54kk44kk43k..
..k4444444433k..
...k44kkkk33k...
.kkk44k11k32kkk.
k5444k1..1k3332k
k4433k1..1k3221k
.kkk33k11k22kkk.
...k33kkkk22k...
..k3333222221k..
..k32kk22kk21k..
...kk.k21k.kk...
......kkkk......
................"""
def gear(ramp):
    m = {"k": ".", ".": ".", "1": "2", "2": "3", "3": "4", "4": "6", "5": "7"}
    rows = "\n".join("".join(m[c] for c in r) for r in V4_GEAR.strip("\n").split("\n"))
    return sprite(rows, ramp)

def spring(ramp, loops=4):
    """A slim coil: one-pixel wire, front turns bright, back turns dark, gaps between the turns."""
    g = {}; n = 900; pts = []
    for i in range(n):
        t = i / n * loops * 2 * math.pi
        pts.append((7.5 + 3.4 * math.cos(t), 13.0 - (i / n) * 10.5 + 1.0 * math.sin(t), math.sin(t), math.cos(t)))
    for front in (False, True):
        for x, y, sn, cs in pts:
            if (sn > 0) != front: continue
            X, Y = int(x), int(y)
            if front: g[(X, Y)] = 8 if cs < -0.4 else 7 if cs < 0.2 else 6 if cs < 0.7 else 5
            elif (X, Y) not in g: g[(X, Y)] = 3
    return add_outline(grid_image(g, ramp), ramp)

RAW_EMBER = """
................
................
.....566........
....5776665.....
...57665s543....
...6654sts43....
..6654stus4366..
..5654ss43375653
..5543443325t543
..4433432225u432
...43322.3443322
....222...33322.
..........2222..
................
................
................"""
RAW_MOON = """
................
................
....678.........
...6788765......
..67876654......
..6787665443.67.
..66766544336776
..5665544325766.
...55443323665..
...4443322a5443.
....3332..bba32.
.....222...a222.
...........222..
................
................
................"""
DUST = """
................
................
................
................
.......76.......
......7656......
.....75p654.....
....7654565q....
....65qr5456....
...7656545p65...
...65p456556q...
..565465r45554..
..4545544q4443..
...3443344333...
................
................"""
CHARGE = """
................
................
......ffgf......
.....effffd.....
.....dcccbc.....
......6553......
......5ts3......
......5ut3......
......5vt3......
......5us3......
......5ts3......
......5443......
.....dccccb.....
.....cbbbba.....
................
................"""
SPOOL = """
................
................
...45666665.....
...34455543.....
....dfgfgd......
....dgfgfd......
....dfgfgdf.....
....dgfgfd.f....
....dfgfgd.e....
....dgfgfd......
...45666665.....
...34455543.....
................
................
................
................"""

DIE_MASKS = {
    "plate":    [".....", ".....", "#####", ".....", "....."],
    "gear":     ["..#..", ".###.", "##.##", ".###.", "..#.."],
    "wire":     [".....", ".###.", ".###.", ".###.", "....."],
    "crushing": ["+.+.+", ".+.+.", "+.+.+", ".+.+.", "+.+.+"],
}
def die(kind):
    """A small iron stamping block, front-on, brass corner caps, the shape it makes cut into the face."""
    g = {}
    for y in range(3, 13):
        for x in range(3, 13):
            t = 5
            if y == 3 or x == 3: t = 7
            elif y == 12 or x == 12: t = 3
            elif y == 4 or x == 4: t = 6
            elif y == 11 or x == 11: t = 4
            g[(x, y)] = t
    for (x, y) in [(3, 3), (11, 3), (3, 11), (11, 11)]:
        g[(x, y)] = ("brass", 7); g[(x + 1, y)] = ("brass", 5); g[(x, y + 1)] = ("brass", 5); g[(x + 1, y + 1)] = ("brass", 3)
    m = DIE_MASKS[kind]
    for j, row in enumerate(m):
        for i, ch in enumerate(row):
            p = (5 + i, 5 + j)
            if ch == "#":
                up = m[j - 1][i] if j else "."
                g[p] = 1 if up != "#" else 2
                below = m[j + 1][i] if j < 4 else "."
                if below != "#": g[(5 + i, 6 + j)] = 7
            if ch == "+":
                g[p] = 8
                if (6 + i, 6 + j) in g and g[(6 + i, 6 + j)] == 5: g[(6 + i, 6 + j)] = 3
    return add_outline(grid_image(g, "iron"), "iron")

def octa(dx, dy, R, cut): return max(abs(dx), abs(dy)) <= R and abs(dx) + abs(dy) <= cut
ICONS = {
    "speed": ("moon", ["..8..", ".878.", "87.78", "..8..", ".878.", "87.78"]),
    "parallel": ("ebrass", ["7.7.7", "7.7.7", "6.6.6", "6.6.6", "5.5.5", "4.4.4"]),
    "efficiency": ("leaf", ["...87", "..876", ".8765", ".765.", "75...", "4...."]),
    "output": ("ember", ["..6..", "..76.", "88876", "77765", "..65.", "..5.."]),
}
def upgrade(kind):
    """A brass octagonal badge (13 px) with a dark recessed face and the upgrade's icon."""
    g = {}
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            if not octa(dx, dy, 5.6, 8.6): continue
            if octa(dx, dy, 3.6, 5.6):
                g[(x, y)] = ("iron", 2 if (dx < -2.6 or dy < -2.6 or dx + dy < -4.6) else 3)
            else:
                lit = -(dx + dy)
                g[(x, y)] = 7 if lit > 4 else 6 if lit > 0 else 5 if lit > -4 else 3
                if octa(dx, dy, 4.6, 7.0): g[(x, y)] = 3 if lit > 0 else 6         # inner bevel, reversed
    if kind != "frame":
        ramp, rows = ICONS[kind]
        for j, row in enumerate(rows):
            for i, ch in enumerate(row):
                if ch in "12345678": g[(5 + i, 5 + j)] = (ramp, int(ch))
    return add_outline(grid_image(g, "brass"), "brass")

def all_items():
    return {
        "raw_emberstone": sprite(RAW_EMBER, "basalt", None, "ember"),
        "raw_moonsilver": sprite(RAW_MOON, "moon", "char"),
        "ember_dust": sprite(DUST, "char", None, "ember"),
        "ember_charge": sprite(CHARGE, "iron", "brass", "ember"),
        "emberbrass_ingot": ingot("ebrass", "vein"), "moonsilver_ingot": ingot("moon", "crescent"),
        "iron_plate": sheet("iron"), "emberbrass_plate": sheet("ebrass"), "moonsilver_plate": sheet("moon"),
        "emberbrass_gear": gear("ebrass"), "moonsilver_spring": spring("moon"), "moonsilver_wire": sprite(SPOOL, "wood", "moon"),
        "crushing_die": die("crushing"), "plate_die": die("plate"), "gear_die": die("gear"), "wire_die": die("wire"),
        "upgrade_frame": upgrade("frame"), "speed_upgrade": upgrade("speed"), "parallel_upgrade": upgrade("parallel"),
        "efficiency_upgrade": upgrade("efficiency"), "output_upgrade": upgrade("output"),
    }

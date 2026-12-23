"""Stormforged redesign as 3D models (Colten, 22 Dec: hammer from his 3D hammer references, a longer spear blade that
joins the shaft, and the rod as an upright staff like the staffs he sent). Hand-painted 128x128 texture, Minecraft
JSON export, previews through staff3d's renderer."""
import json, math, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
import staff3d
from storm3 import SP

TEX = Image.new('RGBA', (128, 128), (0, 0, 0, 0))
GLOWSET = {SP[k] for k in 'ghij'}
_cur = [0, 0, 0]     # simple shelf packer: x, y, row height
def region(w, h):
    x, y, rh = _cur
    if x + w > 128: x, y, rh = 0, y + rh, 0
    _cur[:] = [x + w, y, max(rh, h)]
    return x, y
def paint(rows, at=None):
    w, h = len(rows[0]), len(rows)
    x0, y0 = at or region(w, h)
    px = TEX.load()
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c != '.': px[x0 + x, y0 + y] = SP[c] + (255,)
    return (x0, y0, x0 + w, y0 + h)
def panel(w, h, light, mid, dark, rim_l='9', rim_d='2', top='mid'):
    """a bevelled metal plate: bright top and left edge, dark bottom and right edge, body shading top to bottom"""
    rows = []
    for y in range(h):
        r = ''
        for x in range(w):
            if y == 0 or x == 0: c = rim_l
            elif y == h - 1 or x == w - 1: c = rim_d
            else: c = light if y < h * 0.35 else mid if y < h * 0.75 else dark
            r += c
        rows.append(r)
    return rows
def stamp(rows, pat, x0, y0):
    rows = [list(r) for r in rows]
    for y, r in enumerate(pat):
        for x, c in enumerate(r):
            if c != '.': rows[y0 + y][x0 + x] = c
    return [''.join(r) for r in rows]

def cube(f, t, faces):
    return {'from': list(f), 'to': list(t), 'faces': faces}
def six(side, top=None, front=None, back=None, bottom=None, ends=None):
    top = top or side; bottom = bottom or top
    return {'north': back or front or side, 'south': front or side, 'east': ends or side, 'west': ends or side,
            'up': top, 'down': bottom}

# =================================================================== Thunderstrike Hammer
H = []
head_front = panel(22, 14, '5', '4', '3', '7', '2')
head_front = stamp(head_front, ['gggggg..........gggggg'.replace('.', '.')], 0, 4)
head_front = stamp(head_front, ['.hh..............hh...'], 0, 9)
for y in (2, 11):
    head_front = stamp(head_front, ['.8......8.....8......8'[:22]], 0, y)
R_HF = paint(head_front)
R_HT = paint(panel(22, 14, '6', '5', '4', '8', '3'))
R_HB = paint(panel(22, 14, '3', '2', '2', '4', '1'))
R_HE = paint(panel(14, 14, '5', '4', '3', '7', '2'))
cap_side = panel(16, 16, '9', '8', '7', 'w', '4')
cap_side = stamp(cap_side, ['oooooooooooo'] + ['o3333333333o'] * 10 + ['oooooooooooo'], 2, 2)
cap_side = stamp(cap_side, ['8888888', '8766667', '8 6hi67'.replace(' ', '7'), '876ij67', '8766667', '7777776'], 5, 5)
R_CS = paint(cap_side)
R_CF = paint(panel(4, 16, '9', '8', '7', 'w', '4'))
R_CT = paint(panel(4, 16, 'w', '9', '8', 'w', '6'))
band = panel(6, 16, '8', '7', '6', '9', '3')
band = stamp(band, ['...hi.', '..ij..', '.hjh..', '..ih..', '.ij...', '.h....'], 0, 5)
R_BF = paint(band)
R_BS = paint(panel(15, 16, '8', '7', '6', '9', '3'))
R_BT = paint(panel(6, 15, '9', '8', '7', 'w', '4'))
R_FIN = paint(['oiio', 'ohho', 'oggo', 'o55o', 'o44o'])
R_FINS = paint(['9876', '8765', '7654', '6543', '5432', '4321', '3321', '3221'])
R_COL = paint(panel(6, 6, '8', '7', '6', '9', '3'))
grip = []
for y in range(46):
    if y < 4: grip.append('9876')
    elif y % 4 in (0, 1): grip.append('mlkk')
    else: grip.append('lkkk' if y % 2 else 'mlkk')
R_GRIP = paint(grip)
R_RING = paint(panel(6, 3, '9', '8', '7', 'w', '4'))
R_POM = paint(stamp(panel(7, 6, '8', '7', '6', '9', '3'), ['.hi.', '.ih.'], 1, 2))
R_GEM = paint(['hiih', 'ijji', 'hiih', 'ghhg'])
H.append(cube((2.5, 15, 4.5), (13.5, 22, 11.5), six(R_HE, R_HT, R_HF, R_HF, R_HB, R_HE)))
H.append(cube((1, 14.5, 4), (3, 22.5, 12), six(R_CS, R_CT, R_CF, R_CF, R_CT, R_CS)))
H.append(cube((13, 14.5, 4), (15, 22.5, 12), six(R_CS, R_CT, R_CF, R_CF, R_CT, R_CS)))
H.append(cube((6.5, 14.6, 4.3), (9.5, 22.4, 11.7), six(R_BS, R_BT, R_BF, R_BF, R_BT, R_BS)))
H.append(cube((7.25, 22.4, 6), (8.75, 24.6, 10), six(R_FINS, R_FIN, R_FIN, R_FIN, R_FIN, R_FINS)))
H.append(cube((6.5, 12, 6.5), (9.5, 14.6, 9.5), six(R_COL)))
H.append(cube((7, -11, 7), (9, 12, 9), six(R_GRIP, R_COL)))
for y in (3, -5):
    H.append(cube((6.6, y, 6.6), (9.4, y + 1.5, 9.4), six(R_RING, R_COL)))
H.append(cube((6.25, -14, 6.25), (9.75, -11, 9.75), six(R_POM, R_COL)))
H.append(cube((7, -15.2, 7), (9, -14, 9), six(R_GEM)))

# =================================================================== Tempest Spear
S = []
shaft = []
for y in range(60):
    shaft.append('kml' if y % 10 in (0, 1) else '876' if y % 10 < 5 else '765')
R_SH = paint(shaft)
R_SHE = paint(['98', '87'])
R_GU = paint(stamp(panel(6, 6, '9', '8', '7', 'w', '4'), ['.hh.', '.ih.'], 1, 2))
R_PR = paint(['98', '87', 'hi', 'ih', '76', '65'])
R_PRE = paint(['hi', 'ih'])
blade_face = []
widths = [2, 4, 5, 6, 7, 8, 8, 9, 9, 9, 9, 9, 8, 8, 8, 7, 7, 6, 6, 5, 5, 4, 4, 3, 3, 2, 2, 2, 1, 1, 1, 1]
for i in range(32):        # top of the texture = tip of the blade
    w = widths[31 - i] if i < 32 else 1
    pad = (9 - w) // 2
    core = 'i' if 2 < i < 28 else 'j'
    row = '.' * pad
    for x in range(w):
        if w > 2 and x == 0: row += 'w'
        elif w > 2 and x == w - 1: row += '6'
        elif x == w // 2: row += core
        elif x < w // 2: row += '9'
        else: row += '7'
    row = row.ljust(9, '.')
    blade_face.append(row[:9])
R_BL = paint(blade_face)
R_BLE = paint(['w9', '98', '87'] * 4)
# =================================================================== Stormcaller Staff
T = []
st_shaft = []
for y in range(48):
    if y < 2: st_shaft.append('w98')
    elif 14 <= y <= 15 or 42 <= y <= 43: st_shaft.append('987')
    elif 24 <= y <= 39: st_shaft.append('lkk' if y % 3 == 0 else 'mlk')
    else: st_shaft.append('765' if y % 7 else '654')
R_TS = paint(st_shaft)
R_TC = paint(stamp(panel(6, 6, '9', '8', '7', 'w', '4'), ['oooo', 'ohio', 'oiho'], 1, 1))
R_ARM = paint(['98', '87', '87', '76', 'hi', '76', '87', '76', '65', '76', '65', '54'])
R_ARE = paint(['98', '76'])
R_TIP = paint(['jw', 'iw', 'h9', 'h8', '98', '87'])
R_ORB = paint(['o2ho3o2o', '23hi3442', 'h3ij3h43', '2h3ih342', '23434h32', 'o2h3h3io', '22343i32', 'o2322ho2'])
R_SPARK = paint(['.h.', 'hjh', '.h.'])
T.append(cube((7.25, -9, 7.25), (8.75, 15, 8.75), six(R_TS, R_SHE)))
T.append(cube((7, -10.5, 7), (9, -9, 9), six(R_COL)))
T.append(cube((6.5, 15, 6.5), (9.5, 18, 9.5), six(R_TC, R_COL)))
ARM = [((1.5, 18, 7.5), (3.0, 19, 8.5)), ((2.5, 19, 7.5), (3.8, 20.5, 8.5)), ((3.3, 20, 7.5), (4.3, 26, 8.5)),
       ((2.5, 26, 7.5), (3.8, 27, 8.5)), ((1.8, 27, 7.5), (2.8, 28.5, 8.5))]
for side in (1, -1):
    for ang in (45, -45):
        for f, t in ARM:
            x0, x1 = (8 + f[0], 8 + t[0]) if side == 1 else (8 - t[0], 8 - f[0])
            e = cube((x0, f[1], f[2]), (x1, t[1], t[2]), six(R_ARM, R_ARE)); e['rot'] = ang; T.append(e)
T.append(cube((7.5, 27.5, 7.5), (8.5, 31.5, 8.5), six(R_TIP, R_ARE)))
ORB = [cube((6.4, 20.6, 6.4), (9.6, 23.8, 9.6), six(R_ORB))]

def spear_elements():
    E = []
    E.append(cube((7.3, -16, 7.3), (8.7, 14, 8.7), six(R_SH, R_SHE)))
    E.append(cube((6.5, 13, 6.5), (9.5, 16, 9.5), six(R_GU, R_COL)))
    # lightning-bolt side prongs, zig-zagging out and up from the guard (overlapping so they read as one piece)
    for sd in (1, -1):
        for (a, b, y0, y1, reg) in ((1.4, 3.4, 14, 15, R_PR), (2.4, 3.4, 14, 16.5, R_PR), (2.4, 4.4, 15.5, 16.5, R_PR),
                                    (3.4, 4.4, 15.5, 18, R_PR), (3.4, 5.4, 17, 18, R_PR), (4.4, 5.4, 17, 19.5, R_PRE)):
            x0, x1 = (8 + a, 8 + b) if sd == 1 else (8 - b, 8 - a)
            E.append(cube((x0, y0, 7.5), (x1, y1, 8.5), six(reg, R_PRE)))
    # the blade: stacked slabs from the guard up to the point, so its edges follow the leaf shape
    for i in range(16):
        wpx = widths[i * 2]
        half = max(wpx, 1) / 4.0
        row = blade_face[31 - i * 2]
        reg = paint([row.strip('.') or 'j', (blade_face[30 - i * 2].strip('.') or 'j')[:len(row.strip('.') or 'j')].ljust(len(row.strip('.') or 'j'), '9')])
        E.append(cube((8 - half, 16 + i, 7.6), (8 + half, 17 + i, 8.4),
                      {'south': reg, 'north': reg, 'east': R_BLE, 'west': R_BLE, 'up': R_SHE, 'down': R_SHE}))
    return E
SPEAR = spear_elements()

def spin(angle, bob=0.0, cx=8, cz=8):
    c, s = math.cos(angle), math.sin(angle)
    def f(p):
        x, y, z = p[0] - cx, p[1], p[2] - cz
        return (cx + x * c + z * s, y + bob, cz - x * s + z * c)
    return f

def render(elems, yaw, pitch, size, scale, centre, sprites=()):
    return staff3d.render(elems, yaw, pitch, size=size, scale=scale, centre=centre, sprites=sprites,
                          tex_img=TEX, glowset=GLOWSET)

def staff_scene(t):
    sparks = [((8 + 2.6 * math.cos(t * 2 + k * 2.1), 22.2 + 1.2 * math.sin(t * 3 + k), 8 + 2.6 * math.sin(t * 2 + k * 2.1)), R_SPARK, 1.0) for k in range(3)]
    return [(e, None) for e in T] + [(e, spin(t * 0.8, 0.3 * math.sin(t * 2))) for e in ORB], sparks

if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/b5'
    TEX.save(out + '/stormforged_weapons_tex.png')
    W = Image.new('RGBA', (4 * 330, 3 * 440), (139, 139, 139, 255))
    rows = [('hammer', [(e, None) for e in H], (), 4.5, 19.0), ('spear', [(e, None) for e in SPEAR], (), 8.0, 24.0)]
    for r, (name, el, sp, cy, hy) in enumerate(rows):
        for i, (yaw, pitch) in enumerate(((0.5, 0.3), (2.0, 0.2))):
            W.paste(render(el, yaw, pitch, 440, 9.5, (8, cy, 8)).crop((55, 0, 385, 440)), (i * 330, r * 440))
        for i, (yaw, pitch) in enumerate(((0.5, 0.3), (2.0, 0.2))):
            W.paste(render(el, yaw, pitch, 330, 22, (8, hy, 8)), ((2 + i) * 330, r * 440 + 50))
    el, sp = staff_scene(0.4)
    for i, (yaw, pitch) in enumerate(((0.5, 0.3), (2.0, 0.2))):
        W.paste(render(el, yaw, pitch, 440, 9.5, (8, 10, 8), sp).crop((55, 0, 385, 440)), (i * 330, 880))
        W.paste(render(el, yaw, pitch, 330, 22, (8, 23, 8), sp), ((2 + i) * 330, 930))
    W.save(out + '/storm3d_views.png')
    for nm, el in (('thunderstrike_hammer', H), ('tempest_spear', SPEAR), ('stormcaller_staff_body', T), ('stormcaller_staff_orb', ORB)):
        json.dump(staff3d.mc(el, 'mysticalbees:item/stormforged_weapons', 128), open(out + '/' + nm + '.json', 'w'), indent=1)

def turntable(out, n=24):
    frames = []
    for f in range(n):
        t = 2 * math.pi * f / n
        fr = Image.new('RGBA', (3 * 260, 380), (139, 139, 139, 255))
        fr.paste(render([(e, None) for e in H], 0.5 + t, 0.25, 380, 8.0, (8, 4.5, 8)).crop((60, 0, 320, 380)), (0, 0))
        fr.paste(render([(e, None) for e in SPEAR], 0.5 + t, 0.25, 380, 7.5, (8, 8, 8)).crop((60, 0, 320, 380)), (260, 0))
        el, sp = staff_scene(t * 2)
        fr.paste(render(el, 0.5 + t, 0.25, 380, 8.5, (8, 10, 8), sp).crop((60, 0, 320, 380)), (520, 0))
        frames.append(fr.convert('P', palette=Image.ADAPTIVE))
    frames[0].save(out + '/storm3d_turn.gif', save_all=True, append_images=frames[1:], duration=100, loop=0)
if __name__ == '__main__' and '--gif' in sys.argv:
    turntable(sys.argv[1])

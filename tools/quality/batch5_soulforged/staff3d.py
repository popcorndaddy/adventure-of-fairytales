"""Gravecaller Staff 3D model: elements, hand-painted 64x64 texture, Minecraft JSON export and a preview renderer."""
import json, math, sys
sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__)))
from sf import PAL
from PIL import Image

TEX = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
def paint(x0, y0, rows):
    px = TEX.load()
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.': px[x0 + x, y0 + y] = PAL[ch] + (255,)
    return (x0, y0, x0 + len(rows[0]), y0 + len(rows))

# ---- texture regions (hand painted) ----
# shaft: 3 px wide, 64 tall (one face; reused on all four). lit edge, mid, shadow.
shaft = []
for y in range(48):
    if y in (0, 1): row = 'cdb'                    # top seam under the collar
    elif 14 <= y <= 15: row = 'dcb'               # upper bone band
    elif 24 <= y <= 41: row = '524' if y % 3 == 0 else '635'   # grip wraps
    elif 42 <= y <= 43: row = 'dcb'               # lower bone band
    else: row = '643' if y % 7 else '543'         # wood-like grain in the dark purple
    shaft.append(row)
R_SHAFT = paint(0, 0, shaft)
R_SHAFT_END = paint(3, 0, ['654', '543', '432'])
R_FERRULE = paint(6, 0, ['dddc', 'dccb', 'cbba', 'baao'])
R_FERRULE_END = paint(6, 4, ['cbba', 'b11a', 'b11a', 'aaao'])
R_COLLAR = paint(10, 0, ['dddddc', '655443', '5hiih3', '5ghhg3', '544332', 'cbbbba'])
R_COLLAR_TOP = paint(16, 0, ['dddddc', 'd6554b', 'd5443b', 'd5432b', 'd4322b', 'cbbbba'])
R_ARM = paint(22, 0, ['65', '64', '54', '64', '54', 'dc', 'cb', '64', '54', '64', '54', '43'])
R_ARM_END = paint(24, 0, ['65', '43'])
R_TIP = paint(26, 0, ['ed', 'dc', 'cb'])
R_TIP_END = paint(28, 0, ['ed', 'dc'])
R_CHAIN = paint(30, 0, ['b', 'a', 'b', 'a', 'b', 'a'])
R_BEAD = paint(31, 0, ['ij', 'hi'])
# skull 4x4x4 units -> 8x8 px faces
R_SKULL_FRONT = paint(40, 0, [
 '.dddddc.', 'deeeeedc', 'eoooeoob', 'eohoeoh b'.replace(' ', '')[:8], 'eoooeoob', 'dddoodcb', 'cdcddcba', '.cbbbba.'])
R_SKULL_SIDE = paint(48, 0, [
 '.dddddc.', 'deeeeddc', 'eeedddcb', 'eeddcccb', 'ddddccbb', 'dcccbbba', 'ccbbbba.', '.bbbaa..'])
R_SKULL_BACK = paint(56, 0, [
 '.dddddc.', 'deeeddcb', 'eeddddcb', 'edddccbb', 'ddcccbba', 'dccbbbba', 'cbbbbaa.', '.bbaa...'])
R_SKULL_TOP = paint(40, 8, [
 'cddddddc', 'deeeeeed', 'deeeeeed', 'deeeeedd', 'deeeeddd', 'ddeedddc', 'dddddddc', 'cddddccb'])
R_SKULL_BOTTOM = paint(48, 8, ['bbbbbbbb', 'baaaaaab', 'ba1111ab', 'ba1111ab', 'ba1111ab', 'ba1111ab', 'baaaaaab', 'bbbbbbbb'])
R_JAW_FRONT = paint(56, 8, ['dodod', 'cdcdc', 'bbbba'])
R_JAW_SIDE = paint(56, 11, ['ddcc', 'cccb', 'bbba'])
R_JAW_TOP = paint(40, 16, ['ccccc', 'cbbbc', 'cbbbc', 'ccccb'])
R_SOUL = paint(46, 16, ['.g.', 'ghg', 'hjh', 'gig', '.g.'])

def cube(f, t, side, top=None, bottom=None, front=None, group='body'):
    top = top or side; bottom = bottom or top
    faces = {'north': side, 'south': front or side, 'east': side, 'west': side, 'up': top, 'down': bottom}
    return {'from': list(f), 'to': list(t), 'faces': faces, 'group': group}

E = []
# handle (a little longer than Iron's staffs, per Colten): y -9 .. 17
E.append(cube((7.25, -7, 7.25), (8.75, 17, 8.75), R_SHAFT, R_SHAFT_END))
E.append(cube((7, -9, 7), (9, -7, 9), R_FERRULE, R_FERRULE_END))
E.append(cube((6.5, 17, 6.5), (9.5, 20, 9.5), R_COLLAR, R_COLLAR_TOP))
# four curved arms, each built flat along +x or -x and turned 45 degrees about the shaft
ARM = [((1.5, 20, 7.5), (3.0, 21, 8.5), 'arm'), ((2.5, 21, 7.5), (4.0, 22, 8.5), 'arm'),
       ((3.5, 22, 7.5), (4.5, 28, 8.5), 'arm'), ((2.5, 28, 7.5), (4.0, 29, 8.5), 'arm'),
       ((1.8, 29, 7.6), (3.0, 30.5, 8.4), 'tip')]
for side in (1, -1):
    for ang in (45, -45):
        for (f, t, kind) in ARM:
            x0, x1 = (8 + f[0], 8 + t[0]) if side == 1 else (8 - t[0], 8 - f[0])
            reg, end = (R_ARM, R_ARM_END) if kind == 'arm' else (R_TIP, R_TIP_END)
            e = cube((x0, f[1], f[2]), (x1, t[1], t[2]), reg, end); e['rot'] = ang; E.append(e)
# a bone charm hanging from one arm on a chain
for f, t, reg in (((12.55, 21.5, 7.75), (13.05, 24.5, 8.25), R_CHAIN), ((12.3, 20.5, 7.5), (13.3, 21.5, 8.5), R_BEAD)):
    e = cube(f, t, reg, reg); e['rot'] = -45; E.append(e)
# skull (drawn spinning by the item renderer; group 'skull')
SK = []
SK.append(cube((6.5, 24.5, 6.5), (9.5, 27.5, 9.5), R_SKULL_SIDE, R_SKULL_TOP, R_SKULL_BOTTOM, R_SKULL_FRONT, 'skull'))
SK[-1]['faces']['north'] = R_SKULL_BACK
SK.append(cube((6.9, 23.4, 7.1), (9.1, 24.5, 9.35), R_JAW_SIDE, R_JAW_TOP, R_JAW_TOP, R_JAW_FRONT, 'skull'))

# ---- Minecraft JSON ----
def uv(reg, k=4):
    x0, y0, x1, y1 = reg
    return [x0 / k, y0 / k, x1 / k, y1 / k]
def mc(elements, tex, size=64):
    out = []
    for e in elements:
        el = {'from': e['from'], 'to': e['to'],
              'faces': {k: {'uv': uv(v, size // 16), 'texture': '#0'} for k, v in e['faces'].items()}}
        if e.get('rot'): el['rotation'] = {'angle': e['rot'], 'axis': 'y', 'origin': [8, 8, 8]}
        out.append(el)
    return {'credit': 'Mystical Bees, hand-built', 'texture_size': [size, size],
            'textures': {'0': tex, 'particle': tex}, 'elements': out}

# ---- preview renderer (orthographic, z-buffer, Minecraft-style face shading) ----
SHADE = {'up': 1.0, 'down': 0.5, 'north': 0.8, 'south': 0.8, 'east': 0.6, 'west': 0.6}
def face_quads(e):
    (x0, y0, z0), (x1, y1, z1) = e['from'], e['to']
    # (origin corner, u-axis end, v-axis end) in Minecraft uv orientation
    return {
        'north': ((x1, y1, z0), (x0, y1, z0), (x1, y0, z0)),
        'south': ((x0, y1, z1), (x1, y1, z1), (x0, y0, z1)),
        'west': ((x0, y1, z0), (x0, y1, z1), (x0, y0, z0)),
        'east': ((x1, y1, z1), (x1, y1, z0), (x1, y0, z1)),
        'up': ((x0, y1, z0), (x1, y1, z0), (x0, y1, z1)),
        'down': ((x0, y0, z1), (x1, y0, z1), (x0, y0, z0)),
    }
GLOWSET = {(3,150,154),(42,201,207),(116,241,245),(214,254,255)}
def render(elems_with_rot, yaw, pitch, size=420, scale=9.0, centre=(8, 8, 8), bg=(139, 139, 139, 255), sprites=(), tex_img=None, glowset=None):
    img = Image.new('RGBA', (size, size), bg); px = img.load()
    zb = [[-1e9] * size for _ in range(size)]
    tex = (tex_img or TEX).load(); glowset = glowset or GLOWSET
    cy, sy, cp, sp = math.cos(yaw), math.sin(yaw), math.cos(pitch), math.sin(pitch)
    def view(p):
        x, y, z = p[0] - centre[0], p[1] - centre[1], p[2] - centre[2]
        x, z = x * cy + z * sy, -x * sy + z * cy
        y, z = y * cp - z * sp, y * sp + z * cp
        return (size / 2 + x * scale, size / 2 - y * scale, z)
    for e, rot in elems_with_rot:
        for name, (o, ue, ve) in face_quads(e).items():
            if e.get('rot'):
                ra = math.radians(e['rot']); rc, rs = math.cos(ra), math.sin(ra)
                o, ue, ve = [(8 + (p[0]-8) * rc + (p[2]-8) * rs, p[1], 8 - (p[0]-8) * rs + (p[2]-8) * rc) for p in (o, ue, ve)]
            if rot:
                o, ue, ve = [rot(p) for p in (o, ue, ve)]
            O, U, V = view(o), view(ue), view(ve)
            ux, uy, uz = U[0] - O[0], U[1] - O[1], U[2] - O[2]
            vx, vy, vz = V[0] - O[0], V[1] - O[1], V[2] - O[2]
            det = ux * vy - uy * vx
            if abs(det) < 1e-6 or det < 0: continue   # back-facing or edge-on
            reg = e['faces'][name]; rx0, ry0, rx1, ry1 = reg
            xs = [O[0], U[0], V[0], U[0] + vx]; ys = [O[1], U[1], V[1], U[1] + vy]
            for yy in range(max(0, int(min(ys))), min(size, int(max(ys)) + 1)):
                for xx in range(max(0, int(min(xs))), min(size, int(max(xs)) + 1)):
                    dx, dy = xx + .5 - O[0], yy + .5 - O[1]
                    a = (dx * vy - dy * vx) / det; b = (ux * dy - uy * dx) / det
                    if not (0 <= a < 1 and 0 <= b < 1): continue
                    z = O[2] + a * uz + b * vz
                    if z <= zb[yy][xx]: continue
                    tx = rx0 + min(int(a * (rx1 - rx0)), rx1 - rx0 - 1)
                    ty = ry0 + min(int(b * (ry1 - ry0)), ry1 - ry0 - 1)
                    c = tex[tx, ty]
                    if c[3] < 128: continue
                    s = 1.0 if c[:3] in glowset else SHADE[name]
                    zb[yy][xx] = z; px[xx, yy] = (int(c[0] * s), int(c[1] * s), int(c[2] * s), 255)
    for (p, reg, h) in sprites:
        X, Y, Z = view(p); rx0, ry0, rx1, ry1 = reg; w = (rx1 - rx0) * h / (ry1 - ry0)
        for yy in range(int(Y - h * scale / 2), int(Y + h * scale / 2)):
            for xx in range(int(X - w * scale / 2), int(X + w * scale / 2)):
                if not (0 <= xx < size and 0 <= yy < size): continue
                a = (xx - (X - w * scale / 2)) / (w * scale); b = (yy - (Y - h * scale / 2)) / (h * scale)
                c = tex[rx0 + min(int(a * (rx1 - rx0)), rx1 - rx0 - 1), ry0 + min(int(b * (ry1 - ry0)), ry1 - ry0 - 1)]
                if c[3] > 128 and Z > zb[yy][xx]: zb[yy][xx] = Z; px[xx, yy] = c
    return img

def skull_rot(angle, bob):
    c, s = math.cos(angle), math.sin(angle)
    def f(p):
        x, y, z = p[0] - 8, p[1], p[2] - 8
        return (8 + x * c + z * s, y + bob, 8 - x * s + z * c)
    return f

def flames(t):
    out = []
    for k in range(2):
        th = t + k * math.pi
        x, z, y = 8 + 2.9 * math.cos(th), 8 + 2.9 * math.sin(th), 25.5 + 0.8 * math.sin(2 * th)
        out.append(((x, y, z), R_SOUL, 1.6))
    return out

def scene(t):
    rot = skull_rot(t, 0.35 * math.sin(t * 2))
    return [(e, None) for e in E] + [(e, rot) for e in SK], flames(t * 1.6)

if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/m3'
    TEX.save(out + '/gravecaller_staff_tex.png')
    still = Image.new('RGBA', (3 * 420, 500), (139, 139, 139, 255))
    for i, (yaw, pitch) in enumerate(((0.6, 0.35), (2.2, 0.25), (math.pi / 2 + 0.3, 0.6))):
        still.paste(render(*scene(0.4)[:1], yaw, pitch, size=500, scale=11.5, centre=(8, 11, 8), sprites=scene(0.4)[1]).crop((40, 0, 460, 500)), (i * 420, 0))
    still.save(out + '/staff3d_views.png')
    frames = []
    for f in range(36):
        t = 2 * math.pi * f / 36
        el, sp = scene(t); im = render(el, 0.6 + t / 3, 0.3, size=360, scale=8.5, centre=(8, 11, 8), sprites=sp)
        frames.append(im.convert('P', palette=Image.ADAPTIVE))
    frames[0].save(out + '/staff3d_turn.gif', save_all=True, append_images=frames[1:], duration=80, loop=0)
    json.dump(mc(E, 'mysticalbees:item/gravecaller_staff_model'), open(out + '/gravecaller_staff_body.json', 'w'), indent=1)
    json.dump(mc(SK, 'mysticalbees:item/gravecaller_staff_model'), open(out + '/gravecaller_staff_skull.json', 'w'), indent=1)

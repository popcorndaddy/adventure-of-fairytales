"""Reclaimer look and motion preview, third pass (22 Dec, owner: "re do the animations and clean up the designs"). One block:
a dark stone plinth with iron corner straps, an iron foot with a thin brass rim, a narrow neck with a small engraved rune, and
a long, narrow anvil top like vanilla's (horn to the west, hardy hole near the heel). The hammer's motion comes from the game's
own ReclaimMotion.java (beats in its javadoc), so the preview moves exactly as the game will.
    python3 anim.py <assets/aof_industry> <vanilla textures> <out.gif>      preview
    python3 anim.py <assets/aof_industry> --model                           writes the shipped texture and block model
"""
import sys, os, math, json, importlib.util
from PIL import Image
H = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, H + '/../zview'); from zview import Scene, rot_z
sp = importlib.util.spec_from_file_location('art', H + '/art.py'); ART = importlib.util.module_from_spec(sp); sp.loader.exec_module(ART)
A = sys.argv[1]; V = sys.argv[2] if len(sys.argv) > 2 else ''; OUT = sys.argv[3] if len(sys.argv) > 3 else ''
import subprocess, tempfile
ROOT = os.path.abspath(H + '/../../..')
def java_poses(ticks):
    o = tempfile.mkdtemp()
    subprocess.run(['javac', '-nowarn', '-d', o, ROOT + '/industry-mod/src/com/aof/industry/reclaim/ReclaimMotion.java', H + '/PoseDump.java'], check=True, capture_output=True)
    r = subprocess.run(['java', '-cp', o, 'PoseDump'], input='\n'.join(map(str, ticks)), capture_output=True, text=True, check=True)
    lines = r.stdout.strip().splitlines()
    return list(map(float, lines[0].split())), [tuple(map(float, l.split())) for l in lines[1:]]
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
TMP = '/tmp/rc_tex'; os.makedirs(TMP + '/textures', exist_ok=True)
ORB = ["..gG..", ".gYYg.", "gYWYYg", "GYYYYG", ".gYYg.", "..GG.."]           # raw experience, drawn like vanilla's orb
OC = {'g': (122, 196, 34), 'G': (72, 140, 20), 'Y': (196, 240, 60), 'W': (250, 255, 200)}
im = Image.new('RGBA', (6, 6))
for y, r in enumerate(ORB):
    for x, c in enumerate(r):
        if c != '.': im.putpixel((x, y), OC[c] + (255,))
im.save(TMP + '/textures/orb.png')

def el(lo, hi, t, rot=None):
    e = {"from": list(lo), "to": list(hi), "faces": {}}
    for f in FACES:
        n = t.get(f) if isinstance(t, dict) else t
        if n is None: continue
        if ':' in n: e["faces"][f] = {"texture": "#" + n.replace(':', '_').replace('/', '_'), "uv": [0, 0, 16, 16]}
        else: e["faces"][f] = {"texture": "#a", "uv": ART.uvs(n, f, lo, hi)}
    if rot: e["rotation"] = rot
    return e
def sides(n, up=None, down=None, north=None):
    d = {f: n for f in ('north', 'south', 'east', 'west')}
    if up: d['up'] = up
    if down: d['down'] = down
    if north: d['north'] = north
    return d
def clamp(x): return max(0.0, min(1.0, x))
def seg(f, a, b): return clamp((f - a) / (b - a))
def ein(t): return t * t * t
def eout(t): return 1 - (1 - t) ** 3
def eio(t): return t * t * (3 - 2 * t)
def lerp(a, b, t): return a + (b - a) * t

def straps():
    """Dark iron straps over the plinth's corners, a little proud of the stone."""
    out = []
    for cx, sx in ((1, 1), (15, -1)):
        for cz, sz in ((1, 1), (15, -1)):
            xo = (cx - 0.3, cx) if sx > 0 else (cx, cx + 0.3); zo = (cz - 0.3, cz) if sz > 0 else (cz, cz + 0.3)
            xr = (cx - 0.3, cx + 2.4) if sx > 0 else (cx - 2.4, cx + 0.3); zr = (cz - 0.3, cz + 2.4) if sz > 0 else (cz - 2.4, cz + 0.3)
            out += [el((xr[0], 0, zo[0]), (xr[1], 3.2, zo[1]), 'strap'), el((xo[0], 0, zr[0]), (xo[1], 3.2, zr[1]), 'strap')]
    return out
BODY = [el((1, 0, 1), (15, 3, 15), sides('plinth_side', 'plinth_top', 'plinth_top')),                 # stone plinth
        *straps(),
        el((2, 3, 3), (14, 5, 13), sides('foot_side', 'foot_top')),                                    # iron foot, brass-rimmed
        el((4.5, 5, 6), (11.5, 9, 10), {'north': 'neck_front', 'south': 'neck_front', 'east': 'neck', 'west': 'neck'}),   # the waist: long and thin like vanilla's
        el((3.5, 8.3, 4.2), (14.5, 9, 11.8), sides('underside', 'underside', 'underside')),            # the step under the top
        el((3, 9, 3.5), (15, 13.5, 12.5), {'north': 'top_side', 'south': 'top_side', 'east': 'top_end', 'west': 'top_end', 'up': 'top_face', 'down': 'underside'}),
        el((1, 10.2, 5), (3, 13.3, 11), {'north': 'top_side', 'south': 'top_side', 'west': 'top_end', 'up': 'top_face', 'down': 'underside'}),   # horn,
        el((0, 11, 6.3), (1, 12.9, 9.7), {'north': 'top_side', 'south': 'top_side', 'west': 'top_end', 'up': 'top_face', 'down': 'underside'})] # tapering
CONST, _ALL = java_poses(list(range(0, 121)))
ALL = dict(enumerate(_ALL))
TOP, IX, IZ, PX, ARM, HEAD, W, TAP1, TAP2, BREAK, END = CONST
POSES = {}
def hammer_pose(f):
    """grip (x, y, z), swing, roll at tick f, from the game's ReclaimMotion."""
    return ALL[min(120, max(0, int(f)))][:5]
def tilt(roll):
    """ReclaimMotion.tilt: lying on its side, the handle tips down onto the anvil."""
    return -5.9 * clamp((abs(roll) - 60) / 30)
def hammer(f):
    gx, gy, gz, sw, roll = hammer_pose(f)
    rot = {"origin": [gx, gy, gz], "axis": "x", "angle": roll} if abs(roll) > 0.01 else {"origin": [gx, gy, gz], "axis": "z", "angle": sw}
    hx = gx - ARM
    return [el((hx - W, gy - HEAD, gz - W), (hx + W, gy + HEAD, gz + W), sides('hammer_side', 'hammer_end', 'hammer_end'), rot),
            el((hx - W - .15, gy - HEAD - .01, gz - W - .15), (hx + W + .15, gy - HEAD + .5, gz + W + .15), 'brass', rot),
            el((hx - W - .15, gy + HEAD - .5, gz - W - .15), (hx + W + .15, gy + HEAD + .01, gz + W + .15), 'brass', rot),
            el((hx + W, gy - .5, gz - .5), (gx - 1.5, gy + .5, gz + .5), 'handle', rot),
            el((gx - 1.5, gy - .55, gz - .55), (gx + .5, gy + .55, gz + .55), 'wrap', rot)]

def voxels(name, cx, cy, cz, px, flat=True, turn=0):
    """An item as Minecraft draws a dropped one: its picture, one pixel thick."""
    img = Image.open(f"{V}/item/{name}.png").convert('RGBA'); out = []
    for v in range(16):
        for u in range(16):
            if img.getpixel((u, v))[3] < 128: continue
            x0 = cx + (u - 8) * px
            if flat: lo, hi = (x0, cy, cz + (v - 8) * px), (x0 + px, cy + px, cz + (v - 7) * px)
            else: lo, hi = (x0, cy + (7 - v) * px, cz), (x0 + px, cy + (8 - v) * px, cz + px)
            e = {"from": list(lo), "to": list(hi), "faces": {f: {"texture": "#minecraft_item_" + name, "uv": [u, v, u + 1, v + 1]} for f in FACES}}
            if turn: e["rotation"] = {"origin": [cx, cy, cz], "axis": "y", "angle": turn}
            out.append(e)
    return out
ITEM = 'iron_pickaxe'; TURN = 15
DROPS = [('iron_ingot', -9, -9), ('iron_ingot', 11, -8), ('stick', 2, -11)]          # land in front of the block, clear of it
ORBS = [(-4, -10, 1.6), (8, -10.5, 1.3), (3, -13, 1.8), (-8, -8, 1.2)]
def ballistic(t, dx, dz, up, land):
    if t < 0.75:
        u = t / 0.75; return dx * u, TOP + 2 + up * 4 * u * (1 - u) - (TOP + 2 - land) * u * u, dz * u
    u = (t - 0.75) / 0.25; return dx * (1 + 0.12 * u), land + 1.6 * 4 * u * (1 - u), dz * (1 + 0.12 * u)

def elements(f):
    """Tick f: the body, the hammer, the item (jumping at each tap, shaking after the second), its shards, then the parts and
    experience popping out in front."""
    els = BODY + hammer(f); B = BREAK
    if f < B:
        jump, shake = ALL[int(f)][5:7]
        els += voxels(ITEM, IX + shake, TOP + jump, IZ, PX, turn=TURN)
    elif f < B + 10:
        t = (f - B) / 10.0
        for i, (sx, sz) in enumerate([(-2, -1.5), (1.8, -1), (-1, 2), (2, 1.6), (0, 0), (-2.4, 0.6)]):
            x, y, z = IX + sx * (1 + 3 * t), TOP + 1 + 5 * t - 9 * t * t, IZ + sz * (1 + 3 * t); k = 1.0 * (1 - 0.5 * t)
            u0, v0 = (i % 3) * 5, (i // 3) * 6
            e = el((x - k, y - k, z), (x + k, y + k, z + .01), {'north': 'minecraft:item/' + ITEM, 'south': 'minecraft:item/' + ITEM})
            for fc in e["faces"].values(): fc["uv"] = [u0, v0 + 3, u0 + 5, v0 + 8]
            els.append(e)
    if f >= B + 1:
        for i, (n, dx, dz) in enumerate(DROPS):
            if f - B - 1 - 2 * i < 0: continue
            t = clamp((f - B - 1 - 2 * i) / 14); x, y, z = ballistic(t, dx, dz, 6, 0.0)
            els += voxels(n, IX + x, y, IZ + z, 0.3, flat=t >= 1)
        for i, (dx, dz, k) in enumerate(ORBS):
            if f - B - 1 - i < 0: continue
            t = clamp((f - B - 1 - i) / 13); x, y, z = ballistic(t, dx, dz, 8, 1.5)
            y += 0.6 * math.sin(f / 3 + i) * clamp((f - B - 14) / 4); kk = k * (0.85 + 0.15 * math.sin(f * 0.9 + i))
            els.append(el((IX + x - kk, y - kk, IZ + z), (IX + x + kk, y + kk, IZ + z + .01), {'north': 'tmp:orb'}))
    for c, n in ((TAP1, 3), (TAP2, 5), (BREAK, 8)):
        if c <= f < c + 5:
            t = (f - c) / 5
            for i in range(n):
                a = i * 2 * math.pi / n + c; r = 2 + 5 * eout(t)
                x, y = IX + r * math.cos(a), TOP + 1 + 3 * math.sin(a) ** 2 * (1 - t) + 2 * t; k = 0.8 * (1 - t)
                els.append(el((x - k, y - k, IZ - 3.5), (x + k, y + k, IZ - 3.49), {'north': 'aof_industry:block/assembler_spark'}))
    return els
def textures(els):
    tex = {"a": "aof_industry:block/reclaimer"}
    for e in els:
        for fc in e["faces"].values():
            k = fc["texture"][1:]
            if k == 'a' or k in tex: continue
            if k.startswith('minecraft_'): tex[k] = 'minecraft:' + k[len('minecraft_'):].replace('item_', 'item/', 1)
            elif k.startswith('tmp_'): tex[k] = 'tmp:' + k[4:]
            else: tex[k] = 'aof_industry:' + k[len('aof_industry_'):].replace('block_', 'block/', 1)
    return tex
def frame(f, yaw=30, pitch=22, size=(520, 480)):
    els = elements(f); hm = hammer(f); els = [e for e in els if e not in hm]
    json.dump({"textures": textures(els), "elements": els}, open('/tmp/rc_frame.json', 'w'))
    json.dump({"textures": textures(hm), "elements": hm}, open('/tmp/rc_hammer.json', 'w'))
    s = Scene({'aof_industry': A + '/textures', 'minecraft': V, 'tmp': TMP + '/textures'}, 12, size, (8, 11, 6), yaw, pitch)
    s.model('/tmp/rc_frame.json', A + '/models')
    gx, gy, gz, sw, roll = hammer_pose(f)
    s.model('/tmp/rc_hammer.json', A + '/models', move=rot_z(tilt(roll), gx, gy) if abs(roll) > 0.01 else None)
    return s.image().convert('RGB')
if __name__ == '__main__':
    if V == '--model':                                       # the shipped texture and block model
        ART.build().save(f"{A}/textures/block/reclaimer.png")
        json.dump({"textures": {"a": "aof_industry:block/reclaimer", "particle": "aof_industry:block/reclaimer"}, "elements": BODY},
                  open(f"{A}/models/block/reclaimer.json", 'w'), indent=1)
        print('wrote reclaimer.png and models/block/reclaimer.json'); sys.exit()
    ticks = list(range(-6, int(END) + 8))
    frames = [frame(max(0, f)) for f in ticks]
    pal = frames[ticks.index(int(BREAK) + 3)].quantize(colors=255, method=Image.Quantize.MEDIANCUT)
    q = [fr.quantize(palette=pal, dither=Image.Dither.NONE) for fr in frames]
    q[0].save(OUT, save_all=True, append_images=q[1:], duration=50, loop=0, disposal=1)

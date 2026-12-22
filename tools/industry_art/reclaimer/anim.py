"""Reclaimer look and motion preview, second pass (owner, 21 Dec 20:27: the block looked flat; the hammer must lie fully on the
anvil). One block shaped like a real anvil (vanilla's tiers: plinth, foot, narrow neck, wide top with horn and heel), a
grindstone on its side under the overhang, brass trim. The hammer is small enough to lie whole on the back of the anvil top,
on its side, with the item on the front half. Beat sheet (frames at 15 fps; animation directive):
  0-12   at rest: the hammer lies on its side on the anvil, the item lies on the front half
  12-14  it lifts clear (ease out), 14-18 it rolls upright, 18-26 it floats over the item and winds up (head up and over)
  26-30  tap 1 (ease in), bounce to 33;  33-38 a higher wind-up; 38-41 tap 2, harder; bounce to 44
  44-52  the big wind-up, held 52-55; 55-58 the last blow: the item breaks into shards of itself
  58-70  the pieces and raw experience pop out in arcs and land in front of the block; the hammer bounces and rises
  70-79  it rolls back onto its side and lies down where it was;  79-90 at rest
python3 anim.py <assets/aof_industry> <vanilla textures> <out.gif>"""
import sys, os, math, json, importlib.util
from PIL import Image
H = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, H + '/../zview'); from zview import Scene
sp = importlib.util.spec_from_file_location('art', H + '/art.py'); ART = importlib.util.module_from_spec(sp); sp.loader.exec_module(ART)
A, V, OUT = sys.argv[1:4]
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

BODY = [el((1, 0, 1), (15, 3, 15), sides('plinth_side', 'plinth_top', 'plinth_top')),                 # stone plinth
        *[el((cx - 1.2, 0, cz - 1.2), (cx + 1.2, 3.4, cz + 1.2), 'brass') for cx, cz in ((1.8, 1.8), (14.2, 1.8), (1.8, 14.2), (14.2, 14.2))],
        el((3, 3, 3), (13, 5, 13), sides('foot_side', 'foot_top')),                                    # iron foot, brass-rimmed
        el((5.5, 5, 5), (10.5, 9, 11), sides('neck', north='neck_front')),                            # the narrow neck, a rune in front
        el((2, 9, 2), (14, 13, 14), sides('top_side', 'top_face', 'top_side')),                        # the anvil's top
        el((0, 10, 5), (2, 12.6, 11), 'top_side'), el((-1.6, 11, 6.5), (0, 12.4, 9.5), 'top_side'),    # horn, tapering
        el((14, 10.2, 4.5), (15.4, 13, 11.5), 'top_side'),                                             # heel
        el((13.2, 3.9, 5.2), (14.8, 8.5, 10.8), sides('wheel_edge') | {'east': 'wheel_face', 'west': 'wheel_face', 'up': 'wheel_edge', 'down': 'wheel_edge'}),
        el((13.2, 3.4, 5.7), (14.8, 9.0, 10.3), sides('wheel_edge') | {'east': 'wheel_face', 'west': 'wheel_face', 'up': 'wheel_edge', 'down': 'wheel_edge'}),
        el((10.5, 5.8, 7.6), (15.4, 6.6, 8.4), 'brass'), el((15.4, 5.5, 7.3), (16, 6.9, 8.7), 'brass')]   # axle and its cap

TOP = 13.0; IX, IZ = 6.0, 5.6; PX = 0.36; ARM = 7.0; HEAD = 2.0; W = 1.2
def hammer_pose(f):
    """grip (x, y, z), swing about z (0: handle level, head down; negative raises the head up and over toward the grip),
    roll about x (90: on its side). One turn at a time."""
    lying = (12.6, TOP + W, 11.6, 0, 90); raised = (12.6, TOP + HEAD + 1.5, 11.6, 0, 90); up = (12.6, TOP + HEAD + 1.5, 11.6, 0, 0)
    def at(lift, sw): return (IX + ARM, TOP + PX + HEAD + lift, IZ, sw, 0)
    keys = [(0, lying), (12, lying), (14, raised), (18, up), (26, at(0, -85)), (30, at(0, 0)), (33, at(0, -22)),
            (38, at(0, -95)), (41, at(0, 0)), (44, at(0, -18)), (52, at(1.5, -125)), (55, at(1.5, -125)), (58, at(0, 0)),
            (61, at(0, -30)), (70, up), (74, raised), (79, lying), (90, lying)]
    eases = {14: eout, 30: ein, 33: eout, 41: ein, 44: eout, 58: ein, 61: eout}
    for (a, pa), (b, pb) in zip(keys, keys[1:]):
        if a <= f <= b:
            t = eases.get(b, eio)(seg(f, a, b))
            return tuple(lerp(x, y, t) for x, y in zip(pa, pb))
    return lying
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
    els = BODY + hammer(f)
    if f < 58:
        jump = 0
        for c, k in ((30, 0.7), (41, 1.1)):
            if c <= f < c + 4: jump = k * math.sin(math.pi * (f - c) / 4)
        shake = 0.3 * math.sin(f * 3.1) if 41 <= f < 47 else 0
        els += voxels(ITEM, IX + shake, TOP + jump, IZ, PX, turn=TURN)
    elif f < 68:
        t = (f - 58) / 10.0
        for i, (sx, sz) in enumerate([(-2, -1.5), (1.8, -1), (-1, 2), (2, 1.6), (0, 0), (-2.4, 0.6)]):
            x, y, z = IX + sx * (1 + 3 * t), TOP + 1 + 5 * t - 9 * t * t, IZ + sz * (1 + 3 * t); k = 1.0 * (1 - 0.5 * t)
            u0, v0 = (i % 3) * 5, (i // 3) * 6
            e = el((x - k, y - k, z), (x + k, y + k, z + .01), {'north': 'minecraft:item/' + ITEM, 'south': 'minecraft:item/' + ITEM})
            for fc in e["faces"].values(): fc["uv"] = [u0, v0 + 3, u0 + 5, v0 + 8]
            els.append(e)
    if f >= 59:
        for i, (n, dx, dz) in enumerate(DROPS):
            if f - 59 - 2 * i < 0: continue
            t = clamp((f - 59 - 2 * i) / 12); x, y, z = ballistic(t, dx, dz, 6, 0.0)
            els += voxels(n, IX + x, y, IZ + z, 0.3, flat=t >= 1)
        for i, (dx, dz, k) in enumerate(ORBS):
            if f - 59 - i < 0: continue
            t = clamp((f - 59 - i) / 11); x, y, z = ballistic(t, dx, dz, 8, 1.5)
            y += 0.6 * math.sin(f / 3 + i) * clamp((f - 70) / 4); kk = k * (0.85 + 0.15 * math.sin(f * 0.9 + i))
            els.append(el((IX + x - kk, y - kk, IZ + z), (IX + x + kk, y + kk, IZ + z + .01), {'north': 'tmp:orb'}))
    for c, n in ((30, 3), (41, 5), (58, 8)):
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
    els = elements(f)
    json.dump({"textures": textures(els), "elements": els}, open('/tmp/rc_frame.json', 'w'))
    s = Scene({'aof_industry': A + '/textures', 'minecraft': V, 'tmp': TMP + '/textures'}, 12, size, (8, 11, 6), yaw, pitch)
    s.model('/tmp/rc_frame.json', A + '/models')
    return s.image().convert('RGB')
if __name__ == '__main__':
    frames = [frame(f) for f in range(90)]
    pal = frames[62].quantize(colors=255, method=Image.Quantize.MEDIANCUT)
    q = [fr.quantize(palette=pal, dither=Image.Dither.NONE) for fr in frames]
    q[0].save(OUT, save_all=True, append_images=q[1:], duration=67, loop=0, disposal=1)

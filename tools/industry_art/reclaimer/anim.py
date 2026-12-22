"""Reclaimer look and motion preview (owner, 21 Dec 19:07): one block, an anvil with a grindstone at its side. The item lies on
the anvil; a hammer lifts by itself and taps it a couple of times; it breaks and what's left pops out, with raw experience orbs.
Beat sheet (frames at 15 fps), following docs/animation-directive.md:
  0-10   idle: the hammer hovers behind the anvil, bobbing slowly, head down, a faint violet glow
  10-20  it drifts over the item and lifts (anticipation: rises, tips back)
  20-23  tap 1 (eased in, fast); contact at 23: the item jumps a little, a few sparks; the hammer recoils (follow-through)
  23-30  it lifts again, a little higher
  30-33  tap 2, harder; contact at 33: more sparks, the item shakes
  33-44  the big wind-up: it rises high and tips well back, holds for a beat
  44-46  the last blow, fastest; contact at 46: the item shatters into shards of itself
  46-60  the pieces and orbs pop out in arcs and land around the block, bouncing once; the hammer bounces up and floats back
  60-80  settle: the hammer returns to its idle place and bob; orbs drift and wink
python3 anim.py <assets/aof_industry> <vanilla textures> <out.gif>"""
import sys, os, math, json, importlib.util
from PIL import Image, ImageDraw, ImageFilter
import numpy as np
H = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, H + '/../zview'); from zview import Scene
sp = importlib.util.spec_from_file_location('art', H + '/art.py'); ART = importlib.util.module_from_spec(sp); sp.loader.exec_module(ART)
A, V, OUT = sys.argv[1:4]
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
TMP = '/tmp/rc_tex'; os.makedirs(TMP + '/textures', exist_ok=True)
ORB = ["..gG..", ".gYYg.", "gYWYYg", "GYYYYG", ".gYYg.", "..GG.."]           # a raw experience orb, drawn like vanilla's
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
def clamp(x): return max(0.0, min(1.0, x))
def seg(f, a, b): return clamp((f - a) / (b - a))
def ein(t): return t * t * t
def eout(t): return 1 - (1 - t) ** 3
def eio(t): return t * t * (3 - 2 * t)
def lerp(a, b, t): return a + (b - a) * t

BODY = [el((0, 0, 0), (16, 2, 16), 'stone'),                                                    # plinth
        el((-0.1, 1.6, -0.1), (16.1, 2.2, 0.9), 'brass'), el((-0.1, 1.6, 15.1), (16.1, 2.2, 16.1), 'brass'),   # a thin brass rim round the plinth's edge
        el((-0.1, 1.6, 0.9), (0.9, 2.2, 15.1), 'brass'), el((15.1, 1.6, 0.9), (16.1, 2.2, 15.1), 'brass'),
        *[el((cx - 1.1, 0, cz - 1.1), (cx + 1.1, 2.4, cz + 1.1), 'brass') for cx, cz in ((1, 1), (15, 1), (1, 15), (15, 15))],   # small brass corner caps
        el((2.5, 2.4, 3), (13.5, 9, 13), 'stone'),                                               # waist
        el((3.5, 4, 2.8), (12.5, 6.5, 3), {'north': 'rune'}),                                    # a rune line on the front
        el((2, 9, 2), (14, 10, 14), 'brass'),                                                    # brass collar under the anvil
        el((0.5, 10, 2), (15.5, 13, 14), {'north': 'anvil', 'south': 'anvil', 'east': 'anvil', 'west': 'anvil', 'up': 'anvil_top', 'down': 'anvil'}),   # the anvil
                el((-1.2, 10.5, 6), (0.5, 12.5, 10), 'anvil'),                                            # the horn
        el((13.6, 3.6, 7.3), (16.6, 5.4, 8.7), 'brass')]                                          # the grindstone's brass axle
for k in range(12):                                                                             # the grindstone: stone wheel, brass rim
    a = k * 2 * math.pi / 12
    BODY.append(el((14.4, 4.5 + 2.6 * math.sin(a) - 1, 8 + 2.6 * math.cos(a) - 1), (15.8, 4.5 + 2.6 * math.sin(a) + 1, 8 + 2.6 * math.cos(a) + 1), 'grind'))
    BODY.append(el((14.6, 4.5 + 3.5 * math.sin(a) - .7, 8 + 3.5 * math.cos(a) - .7), (15.6, 4.5 + 3.5 * math.sin(a) + .7, 8 + 3.5 * math.cos(a) + .7), 'brass'))
BODY.append(el((14.3, 3.3, 6.8), (15.9, 5.7, 9.2), 'copper')); BODY.append(el((13.9, 4.3, 7.8), (14.4, 4.7, 8.2), 'grind'))                                    # copper hub

TOP = 13.0
def voxels(name, cx, cy, cz, px=0.45, flat=True, tilt=0, turn=0):
    """An item drawn as Minecraft draws a held or dropped item: its picture, one pixel thick. flat: lying on its back."""
    img = Image.open(f"{V}/item/{name}.png").convert('RGBA'); out = []
    for v in range(16):
        for u in range(16):
            if img.getpixel((u, v))[3] < 128: continue
            x0 = cx + (u - 8) * px
            if flat: lo, hi = (x0, cy, cz + (v - 8) * px), (x0 + px, cy + px, cz + (v - 7) * px)
            else: lo, hi = (x0, cy + (7 - v) * px, cz), (x0 + px, cy + (8 - v) * px, cz + px)
            e = {"from": list(lo), "to": list(hi), "faces": {f: {"texture": "#minecraft_item_" + name, "uv": [u, v, u + 1, v + 1]} for f in FACES}}
            if tilt: e["rotation"] = {"origin": [cx, cy, cz], "axis": "x", "angle": tilt}
            if turn: e["rotation"] = {"origin": [cx, cy, cz], "axis": "y", "angle": turn}
            out.append(e)
    return out
ITEM_Z = 6.6; ARM = 10.5; PX = 0.4; HEAD = 3.0          # the item's centre; grip to head centre; half the head's height
LIE = 1.6                                         # half the head's width: lying on its side, the handle is this high
def hammer_pose(f):
    """The grip (x, y, z), the swing (0 = handle level, head down; negative raises the head up and over) and the roll about
    the handle (90 = lying on its side). Roll only changes while the swing is 0, so one turn happens at a time."""
    lying = (8, TOP + LIE, 12.2 + ARM, 0, 90)
    up = (8, TOP + HEAD + 1.5, 12.2 + ARM, 0, 0)
    def at(lift, ang): return (8, TOP + PX + HEAD + lift, ITEM_Z + ARM, ang, 0)
    raised = (8, TOP + HEAD + 1.5, 12.2 + ARM, 0, 90)
    keys = [(0, lying), (12, lying), (14, raised), (18, up),                       # it wakes: lifts clear, then rolls upright
            (26, at(0, -85)),                                                       # floats over and winds up
            (30, at(0, 0)), (33, at(0, -22)),                                       # tap 1, bounce
            (38, at(0, -95)), (41, at(0, 0)), (44, at(0, -18)),                     # tap 2, harder, bounce
            (52, at(1.5, -125)), (55, at(1.5, -125)),                               # the big wind-up, a held beat
            (58, at(0, 0)), (61, at(0, -30)),                                       # the last blow: it breaks
            (70, up), (74, raised), (79, lying), (90, lying)]                       # floats back, rolls, lies down
    eases = {14: eout, 18: eio, 26: eio, 74: eio, 79: eio, 30: ein, 33: eout, 38: eio, 41: ein, 44: eout, 52: eio, 55: eio, 58: ein, 61: eout, 70: eio, 78: eio, 90: eio}
    for (a, pa), (b, pb) in zip(keys, keys[1:]):
        if a <= f <= b:
            t = eases.get(b, eio)(seg(f, a, b))
            return tuple(lerp(x, y, t) for x, y in zip(pa, pb))
    return lying
def hammer(f):
    x, y, z, ang, roll = hammer_pose(f)
    rot = {"origin": [x, y, z], "axis": "z", "angle": roll} if abs(roll) > 0.01 else {"origin": [x, y, z], "axis": "x", "angle": -ang}
    hz = z - ARM
    return [el((x - 1.6, y - HEAD, hz - 1.6), (x + 1.6, y + HEAD, hz + 1.6), 'head', rot),
            el((x - 1.8, y - HEAD - 0.01, hz - 1.8), (x + 1.8, y - HEAD + 0.7, hz + 1.8), 'brass', rot),
            el((x - 1.8, y + HEAD - 0.7, hz - 1.8), (x + 1.8, y + HEAD + 0.01, hz + 1.8), 'brass', rot),
            el((x - 0.6, y - 0.6, hz + 1.6), (x + 0.6, y + 0.6, z + 1), 'wood', rot)]

ITEM = 'iron_pickaxe'
SHARDS = [(-2, 0, -1.5, 'a'), (1.8, 0, -1, 'b'), (-1, 0, 2, 'c'), (2, 0, 1.6, 'd'), (0, 0, 0, 'e'), (-2.4, 0, 0.6, 'f')]
DROPS = [('iron_ingot', -11, -4), ('iron_ingot', 10.5, -5), ('stick', -1, -11)]      # they land clear of the block, in front
ORBS = [(-6, -9, 1.6), (6, -9.5, 1.3), (2, -12, 1.8), (-10, -8, 1.2)]
def ballistic(t, dx, dz, up, land):
    """Pop out in an arc and bounce once: t in 0..1 over the flight."""
    if t < 0.75:
        u = t / 0.75; return dx * u, TOP + 2 + up * 4 * u * (1 - u) - (TOP + 2 - land) * u * u, dz * u
    u = (t - 0.75) / 0.25; return dx * (1 + 0.12 * u), land + 1.6 * 4 * u * (1 - u), dz * (1 + 0.12 * u)

def frame(f):
    els = BODY + hammer(f)
    tex = {"a": "aof_industry:block/reclaimer", "minecraft_item_" + ITEM: "minecraft:item/" + ITEM, "tmp_orb": "tmp:orb",
           "minecraft_item_iron_ingot": "minecraft:item/iron_ingot", "minecraft_item_stick": "minecraft:item/stick", "aof_industry_block_assembler_spark": "aof_industry:block/assembler_spark"}
    if f < 58:                                                                                  # the item, lying on the anvil
        jump = 0
        for c, k in ((30, 0.7), (41, 1.1)):
            if c <= f < c + 4: jump = k * math.sin(math.pi * (f - c) / 4)
        shake = 0.3 * math.sin(f * 3.1) if 41 <= f < 47 else 0
        els += voxels(ITEM, 8 + shake, TOP + jump, ITEM_Z, PX, turn=22.5)             # lying on the anvil, turned a little
    else:                                                                                       # shards of it, flying and falling
        t = (f - 58) / 10.0
        if t < 1:
            for i, (sx, _, sz, _) in enumerate(SHARDS):
                x, y, z = 8 + sx * (1 + 3 * t), TOP + 1 + 5 * t - 9 * t * t, ITEM_Z + sz * (1 + 3 * t)
                k = 1.1 * (1 - 0.5 * t)
                u0, v0 = (i % 3) * 5, (i // 3) * 6
                e = el((x - k, y - k, z), (x + k, y + k, z + .01), {'north': 'minecraft:item/' + ITEM, 'south': 'minecraft:item/' + ITEM})
                for fc in e["faces"].values(): fc["uv"] = [u0, v0 + 3, u0 + 5, v0 + 8]
                els.append(e)
    if f >= 59:                                                                                 # what's left pops out
        for i, (n, dx, dz) in enumerate(DROPS):
            t = clamp((f - 59 - 2 * i) / 12)
            if f - 59 - 2 * i < 0: continue
            x, y, z = ballistic(t, dx, dz, 6, 0.2)
            els += voxels(n, 8 + x, y, ITEM_Z + z, 0.3, flat=t >= 1)
        for i, (dx, dz, k) in enumerate(ORBS):
            t = clamp((f - 59 - i) / 11)
            if f - 59 - i < 0: continue
            x, y, z = ballistic(t, dx, dz, 8, 2.5)
            y += 0.6 * math.sin(f / 3 + i) * clamp((f - 70) / 4)
            kk = k * (0.85 + 0.15 * math.sin(f * 0.9 + i))
            els.append(el((8 + x - kk, y - kk, ITEM_Z + z), (8 + x + kk, y + kk, ITEM_Z + z + .01), {'north': 'tmp:orb'}))
    for c, n in ((30, 3), (41, 5), (58, 8)):                                                    # sparks at each blow
        if c <= f < c + 5:
            t = (f - c) / 5
            for i in range(n):
                a = i * 2 * math.pi / n + c
                r = 2 + 6 * eout(t); x, y = 8 + r * math.cos(a), TOP + 1 + 3 * math.sin(a) ** 2 * (1 - t) + 2 * t
                k = 0.9 * (1 - t)
                els.append(el((x - k, y - k, ITEM_Z - 3), (x + k, y + k, ITEM_Z - 2.99), {'north': 'aof_industry:block/assembler_spark'}))
    for e in els:
        for fc in e["faces"].values():
            tx = fc["texture"][1:]
            if tx != 'a': fc["texture"] = "#" + tx.replace(':', '_').replace('/', '_')
    tex2 = {"a": "aof_industry:block/reclaimer"}
    for e in els:
        for fc in e["faces"].values():
            k = fc["texture"][1:]
            if k == 'a': continue
            ns, path = k.split('_', 1) if not k.startswith('aof_industry') else ('aof_industry', k[len('aof_industry_'):])
            if ns == 'minecraft': tex2[k] = 'minecraft:' + path.replace('item_', 'item/', 1)
            elif ns == 'tmp': tex2[k] = 'tmp:' + path
            else: tex2[k] = 'aof_industry:' + path.replace('block_', 'block/', 1)
    json.dump({"textures": tex2, "elements": els}, open('/tmp/rc_frame.json', 'w'))
    s = Scene({'aof_industry': A + '/textures', 'minecraft': V, 'tmp': TMP + '/textures'}, 12, (520, 480), (8, 13, 9), 30, 22)
    s.model('/tmp/rc_frame.json', A + '/models')
    out = s.image().convert('RGB')
    return out

if __name__ == '__main__':
    frames = [frame(f) for f in range(90)]
    pal = frames[50].quantize(colors=255, method=Image.Quantize.MEDIANCUT)
    q = [fr.quantize(palette=pal, dither=Image.Dither.NONE) for fr in frames]
    q[0].save(OUT, save_all=True, append_images=q[1:], duration=67, loop=0, disposal=1)
    sheet = Image.new('RGB', (4 * 260, 2 * 240))
    for i, f in enumerate([5, 26, 30, 38, 53, 58, 64, 80]): sheet.paste(frames[f].resize((260, 240)), ((i % 4) * 260, (i // 4) * 240))
    sheet.save(OUT.replace('.gif', '_sheet.png'))

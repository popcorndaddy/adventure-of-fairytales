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
sp = importlib.util.spec_from_file_location('md', H + '/../assembler_medieval/textures.py'); MD = importlib.util.module_from_spec(sp); sp.loader.exec_module(MD)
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
        else: e["faces"][f] = {"texture": "#a", "uv": list(MD.uv(n))}
    if rot: e["rotation"] = rot
    return e
def clamp(x): return max(0.0, min(1.0, x))
def seg(f, a, b): return clamp((f - a) / (b - a))
def ein(t): return t * t * t
def eout(t): return 1 - (1 - t) ** 3
def eio(t): return t * t * (3 - 2 * t)
def lerp(a, b, t): return a + (b - a) * t

BODY = [el((0, 0, 0), (16, 2, 16), 'stone'), el((2.5, 2, 3), (13.5, 9, 13), 'stone'),            # plinth and waist
        el((3.5, 4, 2.8), (12.5, 6.5, 3), {'north': 'rune'}),                                    # a rune line on the front
        el((1, 9, 3), (15, 10, 13), 'iron'), el((0.5, 10, 4), (15.5, 13, 12), 'iron'),             # the anvil block
        el((0.5, 12.9, 4), (15.5, 13, 12), {'up': 'altar_top'}),
        el((-1.2, 10.5, 6), (0.5, 12.5, 10), 'iron'),                                            # the horn
        el((13.6, 3, 7.5), (15.6, 6, 8.5), 'iron')]                                               # the grindstone's axle
for k in range(10):                                                                             # the grindstone wheel at the side
    a = k * 2 * math.pi / 10
    BODY.append(el((14.2, 4.5 + 3 * math.sin(a) - 1, 8 + 3 * math.cos(a) - 1), (15.8, 4.5 + 3 * math.sin(a) + 1, 8 + 3 * math.cos(a) + 1), 'stone'))

TOP = 13.02
def hammer_pose(f):
    """Where the hammer's head is (x, y, z) and how far it tips back (degrees), by beat."""
    idle = (8, 21 + 0.6 * math.sin(f / 6), 14.5, 10)
    over = lambda h, tip: (8, TOP + 1.5 + h, 8, tip)
    keys = [(0, idle), (10, idle), (20, over(6, -35)), (23, over(0, 5)), (26, over(2.5, -8)), (30, over(7, -40)),
            (33, over(0, 8)), (36, over(4, -15)), (44, over(11, -70)), (46, over(0, 12)), (50, over(3.5, -10)),
            (62, (8, 21, 14.5, 10)), (80, idle)]
    eases = {20: eio, 23: ein, 26: eout, 30: eio, 33: ein, 36: eout, 44: eio, 46: ein, 50: eout, 62: eio, 80: eio, 10: eio}
    for (a, pa), (b, pb) in zip(keys, keys[1:]):
        if a <= f <= b:
            t = (eases.get(b, eio))(seg(f, a, b))
            if f >= 40 and f < 44: t = eio(seg(f, a, b))
            return tuple(lerp(x, y, t) for x, y in zip(pa, pb))
    return idle
def hammer(f):
    x, y, z, tip = hammer_pose(f)
    rot = {"origin": [x, y, z], "axis": "x", "angle": max(-45, min(45, tip))}
    return [el((x - 3.5, y - 1.5, z - 1.5), (x + 3.5, y + 1.5, z + 1.5), 'iron', rot),             # head
            el((x - 3.8, y - 1.6, z - 1.6), (x - 3.4, y + 1.6, z + 1.6), 'brass', rot),            # brass rings at both faces
            el((x + 3.4, y - 1.6, z - 1.6), (x + 3.8, y + 1.6, z + 1.6), 'brass', rot),
            el((x - 0.6, y - 0.6, z + 1.5), (x + 0.6, y + 0.6, z + 10), 'wood', rot)]               # handle, toward the back

ITEM = 'iron_pickaxe'
SHARDS = [(-2, 0, -1.5, 'a'), (1.8, 0, -1, 'b'), (-1, 0, 2, 'c'), (2, 0, 1.6, 'd'), (0, 0, 0, 'e'), (-2.4, 0, 0.6, 'f')]
DROPS = [('iron_ingot', -7.5, -6), ('iron_ingot', 6.5, -7), ('stick', -2, -10.5)]
ORBS = [(-4, -4, 1.6), (5, -3, 1.3), (1, -6, 1.8), (-6, 2, 1.2)]
def ballistic(t, dx, dz, up, land):
    """Pop out in an arc and bounce once: t in 0..1 over the flight."""
    if t < 0.75:
        u = t / 0.75; return dx * u, TOP + 2 + up * 4 * u * (1 - u) - (TOP + 2 - land) * u * u, dz * u
    u = (t - 0.75) / 0.25; return dx * (1 + 0.12 * u), land + 1.6 * 4 * u * (1 - u), dz * (1 + 0.12 * u)

def frame(f):
    els = BODY + hammer(f)
    tex = {"a": "aof_industry:block/assembler_medieval", "minecraft_item_" + ITEM: "minecraft:item/" + ITEM, "tmp_orb": "tmp:orb",
           "minecraft_item_iron_ingot": "minecraft:item/iron_ingot", "minecraft_item_stick": "minecraft:item/stick", "aof_industry_block_assembler_spark": "aof_industry:block/assembler_spark"}
    if f < 46:                                                                                  # the item, lying on the anvil
        jump = 0
        for c, k in ((23, 0.8), (33, 1.3), (46, 0)):
            if c <= f < c + 4: jump = k * math.sin(math.pi * (f - c) / 4)
        shake = 0.35 * math.sin(f * 3.1) if 33 <= f < 46 else 0
        els.append(el((8 - 3.6 + shake, TOP + jump, 8 - 3.6), (8 + 3.6 + shake, TOP + jump + 0.01, 8 + 3.6), {'up': 'minecraft:item/' + ITEM}))
    else:                                                                                       # shards of it, flying and falling
        t = (f - 46) / 10.0
        if t < 1:
            for i, (sx, _, sz, _) in enumerate(SHARDS):
                x, y, z = 8 + sx * (1 + 3 * t), TOP + 2 + 5 * t - 9 * t * t, 8 + sz * (1 + 3 * t)
                k = 1.1 * (1 - 0.5 * t)
                u0, v0 = (i % 3) * 5, (i // 3) * 6
                e = el((x - k, y - k, z), (x + k, y + k, z + .01), {'north': 'minecraft:item/' + ITEM, 'south': 'minecraft:item/' + ITEM})
                for fc in e["faces"].values(): fc["uv"] = [u0, v0 + 3, u0 + 5, v0 + 8]
                els.append(e)
    if f >= 47:                                                                                 # what's left pops out
        for i, (n, dx, dz) in enumerate(DROPS):
            t = clamp((f - 47 - 2 * i) / 12)
            if f - 47 - 2 * i < 0: continue
            x, y, z = ballistic(t, dx, dz, 6, 1.5)
            els.append(el((8 + x - 2, y, 8 + z - 2), (8 + x + 2, y + 4, 8 + z - 1.99), {'north': 'minecraft:item/' + n, 'south': 'minecraft:item/' + n}))
        for i, (dx, dz, k) in enumerate(ORBS):
            t = clamp((f - 47 - i) / 11)
            if f - 47 - i < 0: continue
            x, y, z = ballistic(t, dx, dz, 8, 2.5)
            y += 0.6 * math.sin(f / 3 + i) * clamp((f - 58) / 4)
            kk = k * (0.85 + 0.15 * math.sin(f * 0.9 + i))
            els.append(el((8 + x - kk, y - kk, 8 + z), (8 + x + kk, y + kk, 8 + z + .01), {'north': 'tmp:orb'}))
    for c, n in ((23, 3), (33, 5), (46, 8)):                                                    # sparks at each blow
        if c <= f < c + 5:
            t = (f - c) / 5
            for i in range(n):
                a = i * 2 * math.pi / n + c
                r = 2 + 6 * eout(t); x, y = 8 + r * math.cos(a), TOP + 1 + 3 * math.sin(a) ** 2 * (1 - t) + 2 * t
                k = 0.9 * (1 - t)
                els.append(el((x - k, y - k, 4), (x + k, y + k, 4.01), {'north': 'aof_industry:block/assembler_spark'}))
    for e in els:
        for fc in e["faces"].values():
            tx = fc["texture"][1:]
            if tx != 'a': fc["texture"] = "#" + tx.replace(':', '_').replace('/', '_')
    tex2 = {"a": "aof_industry:block/assembler_medieval"}
    for e in els:
        for fc in e["faces"].values():
            k = fc["texture"][1:]
            if k == 'a': continue
            ns, path = k.split('_', 1) if not k.startswith('aof_industry') else ('aof_industry', k[len('aof_industry_'):])
            if ns == 'minecraft': tex2[k] = 'minecraft:' + path.replace('item_', 'item/', 1)
            elif ns == 'tmp': tex2[k] = 'tmp:' + path
            else: tex2[k] = 'aof_industry:' + path.replace('block_', 'block/', 1)
    json.dump({"textures": tex2, "elements": els}, open('/tmp/rc_frame.json', 'w'))
    s = Scene({'aof_industry': A + '/textures', 'minecraft': V, 'tmp': TMP + '/textures'}, 12, (520, 480), (8, 12, 8), 30, 22)
    s.model('/tmp/rc_frame.json', A + '/models')
    out = s.image().convert('RGB')
    # the hammer's soft violet glow: it moves by magic
    x, y, z, _ = hammer_pose(f)
    return out

if __name__ == '__main__':
    frames = [frame(f) for f in range(80)]
    pal = frames[50].quantize(colors=255, method=Image.Quantize.MEDIANCUT)
    q = [fr.quantize(palette=pal, dither=Image.Dither.NONE) for fr in frames]
    q[0].save(OUT, save_all=True, append_images=q[1:], duration=67, loop=0, disposal=1)
    sheet = Image.new('RGB', (4 * 260, 2 * 240))
    for i, f in enumerate([5, 19, 23, 32, 43, 46, 52, 70]): sheet.paste(frames[f].resize((260, 240)), ((i % 4) * 260, (i // 4) * 240))
    sheet.save(OUT.replace('.gif', '_sheet.png'))

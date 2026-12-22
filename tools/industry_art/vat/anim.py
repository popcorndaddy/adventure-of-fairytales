"""Mixing Vat preview (owner, 21 Dec 20:50: a witch's cauldron). One block: a round-bellied cast-iron pot on four stubby legs
over two crossed campfire logs and flames; a wooden paddle stirs. Shown dyeing wool pink: pink brew, pink smoke.
Beat sheet (frames at 15 fps, a 2-second loop): the paddle circles the pot once (eased: it drags slower through the far side and
quickens toward you), leaning into the stir; bubbles swell and pop at the surface out of step with it; pink puffs rise, drift and
grow, fading as they go.   python3 anim.py <assets/aof_industry> <vanilla textures> <out.gif>"""
import sys, os, math, json, importlib.util
from PIL import Image
H = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, H + '/../zview'); from zview import Scene
sp = importlib.util.spec_from_file_location('art', H + '/art.py'); ART = importlib.util.module_from_spec(sp); sp.loader.exec_module(ART)
A, V, OUT = sys.argv[1:4]
T = '/tmp/vat_tex/textures'; os.makedirs(T, exist_ok=True)
w = Image.open(V + '/block/water_still.png').convert('RGBA').crop((0, 0, 16, 16)); px = w.load()
for y in range(16):
    for x in range(16):
        r, g, b, a = px[x, y]; v = (r + g + b) / 765; px[x, y] = (int(235 * v + 20), int(110 * v + 15), int(165 * v + 25), 255)
w.save(T + '/brew.png')
for name, base in (('puff', (238, 150, 196)), ('bubble', (250, 196, 222))):
    im = Image.new('RGBA', (8, 8))
    for y in range(8):
        for x in range(8):
            r = math.hypot(x - 3.5, y - 3.5)
            if r < 3.6: im.putpixel((x, y), tuple(min(255, c + (18 if r < 2.2 else 0)) for c in base) + (255,))
    im.save(T + f'/{name}.png')
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
def el(lo, hi, t, rot=None, uv=None):
    e = {"from": list(lo), "to": list(hi), "faces": {}}
    for f in FACES:
        n = t.get(f) if isinstance(t, dict) else t
        if n is None: continue
        if ':' in n: e["faces"][f] = {"texture": "#" + n.split(':')[1].replace('/', '_'), "uv": uv or [0, 0, 16, 16]}
        else: e["faces"][f] = {"texture": "#a", "uv": ART.uvs(n, f, lo, hi)}
    if rot: e["rotation"] = rot
    return e
def sides(n, up=None, down=None): d = {f: n for f in ('north', 'south', 'east', 'west')}; d.update({k: v for k, v in (('up', up), ('down', down)) if v}); return d
def ring(x0, z0, x1, z1, y0, y1, t, top=None, inner=None, th=1):
    """A square ring of walls (open middle)."""
    o = {'north': t, 'south': t, 'east': t, 'west': t}
    if top: o['up'] = top
    return [el((x0, y0, z0), (x1, y1, z0 + th), dict(o, south=inner)), el((x0, y0, z1 - th), (x1, y1, z1), dict(o, north=inner)),
            el((x0, y0, z0 + th), (x0 + th, y1, z1 - th), dict(o, east=inner)), el((x1 - th, y0, z0 + th), (x1, y1, z1 - th), dict(o, west=inner))]
LOG = {'north': 'tmpv:log_end', 'south': 'tmpv:log_end'}
BODY = []
# the fire: vanilla's campfire logs (two along z below, two along x above, shortened), embers and flames between
for x0 in (1, 11): BODY.append({"from": [x0, 0, 1], "to": [x0 + 4, 3, 15], "faces": {"north": {"texture": "#log", "uv": [0, 4, 4, 7]}, "south": {"texture": "#log", "uv": [0, 4, 4, 7]},
                               "east": {"texture": "#log", "uv": [0, 1, 14, 4]}, "west": {"texture": "#log", "uv": [14, 0, 0, 3]}, "up": {"texture": "#log", "uv": [0, 0, 14, 4]}}})
for z0 in (1, 11): BODY.append({"from": [1, 2.5, z0], "to": [15, 5.5, z0 + 4], "faces": {"north": {"texture": "#log", "uv": [0, 0, 14, 3]}, "south": {"texture": "#log", "uv": [0, 0, 14, 3]},
                               "east": {"texture": "#log", "uv": [0, 4, 4, 7]}, "west": {"texture": "#log", "uv": [0, 4, 4, 7]}, "up": {"texture": "#log", "uv": [0, 0, 14, 4]}, "down": {"texture": "#log", "uv": [0, 4, 14, 8]}}})
BODY.append({"from": [5, 0, 5], "to": [11, 0.8, 11], "faces": {"up": {"texture": "#loglit", "uv": [0, 8, 16, 14]}}})
BODY += [{"from": [1.6, 0.5, 8], "to": [14.4, 9, 8], "faces": {"north": {"texture": "#fire"}, "south": {"texture": "#fire"}}},
         {"from": [8, 0.5, 1.6], "to": [8, 9, 14.4], "faces": {"east": {"texture": "#fire"}, "west": {"texture": "#fire"}}}]
# the pot: stubby legs, a rounded belly in tiers with chamfered corners, a shoulder, and a lipped rim; open at the top
for cx, cz in ((3.2, 3.2), (12.8, 3.2), (3.2, 12.8), (12.8, 12.8)): BODY.append(el((cx - 1, 5.5, cz - 1), (cx + 1, 8, cz + 1), 'leg'))
BODY += [el((4, 6.5, 4), (12, 7.5, 12), sides('bottom', down='bottom')),
         el((2.5, 7.5, 2.5), (13.5, 9.5, 13.5), sides('tier', down='tier')),
         el((1.5, 9.5, 3), (14.5, 13.5, 13), sides('belly')), el((3, 9.5, 1.5), (13, 13.5, 14.5), sides('belly'))]
for cx, cz in ((2.7, 2.7), (13.3, 2.7), (2.7, 13.3), (13.3, 13.3)):
    BODY.append(el((cx - 1.4, 9.5, cz - .6), (cx + 1.4, 13.5, cz + .6), sides('belly_c'), rot={"origin": [cx, 9.5, cz], "axis": "y", "angle": 45}))
BODY += ring(2.5, 2.5, 13.5, 13.5, 13.5, 14.3, 'shoulder', top='shoulder', inner='inner', th=1.2)
BODY += ring(2, 2, 14, 14, 14.3, 16, 'rim', top='rim_top', inner='inner', th=1.2)
BODY += [el((0.4, 11.5, 7), (1.5, 13.5, 9), 'handle'), el((14.5, 11.5, 7), (15.6, 13.5, 9), 'handle')]     # side handles

SURF = 14.6                                     # the brew's surface, inside the rim
def paddle(f):
    """The paddle circles the pot once a loop, eased (slow through the far side), leaning into the stir; its blade stays in
    the brew, its handle rests against the rim's inside."""
    t = (f % 30) / 30.0; phase = t - 0.08 * math.sin(2 * math.pi * t)                # eased: drags, then quickens
    a = 2 * math.pi * phase; r = 2.4
    bx, bz = 8 + r * math.cos(a), 8 + r * math.sin(a)
    lean = 22 + 4 * math.sin(2 * math.pi * t * 2)
    yaw = -math.degrees(a)
    rot = {"origin": [bx, 12.5, bz], "axis": "z", "angle": lean}
    return [el((bx - .5, 12.5, bz - .5), (bx + .5, 24, bz + .5), 'paddle', rot),
            el((bx - 1.5, 11.5, bz - .5), (bx + 1.5, 15, bz + .5), 'blade', rot)], (bx, bz, a)
def frame(f):
    els = list(BODY)
    els.append({"from": [3.2, SURF, 3.2], "to": [12.8, SURF + .01, 12.8], "faces": {"up": {"texture": "#brew", "uv": [0, 0, 16, 16]}}})
    p, (bx, bz, a) = paddle(f); els += p
    for i, (x, z, ph) in enumerate(((5.5, 9.5, 0), (10, 6, 11), (7, 5.5, 19), (10.5, 10.5, 6))):   # bubbles, out of step
        t = ((f + ph) % 30) / 30.0
        if t < 0.7:
            k = 0.3 + 0.9 * (t / 0.7)
            els.append({"from": [x - k, SURF + .02, z - k], "to": [x + k, SURF + .02 + k * 0.8, z + k], "faces": {"up": {"texture": "#bubble", "uv": [0, 0, 16, 16]}, "north": {"texture": "#bubble", "uv": [0, 0, 16, 16]}}})
    for i in range(4):                                                                              # pink puffs rising
        t = ((f / 30.0) + i / 4.0) % 1
        y = SURF + 1 + 14 * t; k = 0.8 + 1.6 * t
        x = 8 + 2.5 * math.sin(i * 1.9 + t * 3) ; z = 7 + 2 * math.cos(i * 2.3)
        if t < 0.9: els.append({"from": [x - k, y - k, z], "to": [x + k, y + k, z + .01], "faces": {"north": {"texture": "#puff", "uv": [0, 0, 16, 16]}}})
    tex = {"a": "aof_industry:block/mixing_vat", "log": "minecraft:block/campfire_log", "loglit": "minecraft:block/campfire_log_lit",
           "fire": "minecraft:block/campfire_fire", "brew": "tmp:brew", "puff": "tmp:puff", "bubble": "tmp:bubble"}
    json.dump({"textures": tex, "elements": els}, open('/tmp/vat_frame.json', 'w'))
    s = Scene({'aof_industry': A + '/textures', 'minecraft': V, 'tmp': T}, 20, (520, 560), (8, 12, 8), 30, 26)
    s.model('/tmp/vat_frame.json', A + '/models')
    return s.image().convert('RGB')
if __name__ == '__main__':
    frames = [frame(f) for f in range(30)]
    pal = frames[0].quantize(colors=255, method=Image.Quantize.MEDIANCUT)
    q = [fr.quantize(palette=pal, dither=Image.Dither.NONE) for fr in frames]
    q[0].save(OUT, save_all=True, append_images=q[1:], duration=67, loop=0, disposal=1)

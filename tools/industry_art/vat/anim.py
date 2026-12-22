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
T = '/tmp/vat_tex/textures'
def prep(V):
    """Preview-only textures: the brew (vanilla water tinted pink), smoke puffs and bubbles."""
    os.makedirs(T, exist_ok=True)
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
def pot(dy, legs=True):
    """The pot, shifted down by dy; standing on four stubby legs, or (legs=False) hanging by a bail from a chain above. On a
    campfire it sits down onto the logs (owner, 21 Dec 20:57): ON_FIRE, nine pixels lower, its own legs on the logs."""
    m = lambda lo, hi: ((lo[0], lo[1] + dy, lo[2]), (hi[0], hi[1] + dy, hi[2]))
    e = []
    if legs:
        for cx, cz in ((3.2, 3.2), (12.8, 3.2), (3.2, 12.8), (12.8, 12.8)):
            e.append(el(*m((cx - 1, 5.5, cz - 1), (cx + 1, 8, cz + 1)), 'leg'))
    e += [el(*m((4, 6.5, 4), (12, 7.5, 12)), sides('bottom', down='bottom')),
          el(*m((2.5, 7.5, 2.5), (13.5, 9.5, 13.5)), sides('tier', down='tier')),
          el(*m((1.5, 9.5, 3), (14.5, 13.5, 13)), sides('belly')), el(*m((3, 9.5, 1.5), (13, 13.5, 14.5)), sides('belly'))]
    for cx, cz in ((2.7, 2.7), (13.3, 2.7), (2.7, 13.3), (13.3, 13.3)):
        e.append(el(*m((cx - 1.4, 9.5, cz - .6), (cx + 1.4, 13.5, cz + .6)), sides('belly_c'), rot={"origin": [cx, 9.5 + dy, cz], "axis": "y", "angle": 45}))
    e += ring(2.5, 2.5, 13.5, 13.5, 13.5 + dy, 14.3 + dy, 'shoulder', top='shoulder', inner='inner', th=1.2)
    e += ring(2, 2, 14, 14, 14.3 + dy, 16 + dy, 'rim', top='rim_top', inner='inner', th=1.2)
    e += [el(*m((0.4, 11.5, 7), (1.5, 13.5, 9)), 'handle'), el(*m((14.5, 11.5, 7), (15.6, 13.5, 9)), 'handle')]
    if not legs:                                       # the bail: from each handle up to a hook under the chain
        # Minecraft only turns model parts in steps of 22.5 degrees, so the bail rises at 45 degrees: the pot hangs a little
        # lower (HANG) so the two arms meet under the hook.
        hy = 12.5 + dy; L = 7 * math.sqrt(2); ang = 45
        e += [el((1, hy - .4, 7.6), (1 + L, hy + .4, 8.4), 'leg', rot={"origin": [1, hy, 8], "axis": "z", "angle": ang}),
              el((15 - L, hy - .4, 7.6), (15, hy + .4, 8.4), 'leg', rot={"origin": [15, hy, 8], "axis": "z", "angle": -ang}),
              el((7.2, 15.2, 7.2), (8.8, 16, 8.8), 'handle')]
    return e
STAND, HANG = -5.5, -4.0                                # how far the pot sits down in its block, standing and hanging
ON_FIRE = STAND - 9                                     # sitting on a campfire's logs (the campfire is 7 pixels tall)
# The campfire's own flame reaches a pixel into the block above, which on a campfire is inside the pot: there the pot is filled
# up to just over that (FIRE_FLOOR), so the flame never shows inside it, and the brew sits near the brim.
FIRE_FLOOR = 1.3
def fire_floor(): return [el((2.4, ON_FIRE + 13.5, 2.4), (13.4, FIRE_FLOOR, 13.4), {'up': 'floor'})]
BODY = pot(STAND)
def licks(dy, f):
    """On a campfire the flames spread up round the pot's belly (owner, 21 Dec 20:57; "slightly less", 20:59): one small tongue
    of fire on each side, a whole flame shape hugging the belly, flickering gently, out of step with the others."""
    out = []; y0 = 6.2 + dy; k = 0
    for face, plane, fixed in (('north', 'x', 1.0), ('south', 'x', 15.0), ('west', 'z', 1.0), ('east', 'z', 15.0)):
        for c in (8.0,):                                                 # centred on each side (owner 21:00)
            h = 3.4 + 0.45 * math.sin(f * 0.7 + k * 1.9); w = 1.9; k += 1
            if plane == 'x': lo, hi = (c - w, y0, fixed), (c + w, y0 + h, fixed + .01)
            else: lo, hi = (fixed, y0, c - w), (fixed + .01, y0 + h, c + w)
            opp = {'north': 'south', 'south': 'north', 'west': 'east', 'east': 'west'}[face]
            out.append({"from": list(lo), "to": list(hi), "faces": {face: {"texture": "#fire", "uv": [0, 0, 16, 16]}, opp: {"texture": "#fire", "uv": [0, 0, 16, 16]}}})
    return out
SURF = 14.6 + STAND                             # the brew's surface, inside the rim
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
def shifted(els, dy):
    out = []
    for e in els:
        e = json.loads(json.dumps(e)); e['from'][1] += dy; e['to'][1] += dy
        if 'rotation' in e: e['rotation']['origin'][1] += dy
        out.append(e)
    return out
def frame(f):
    els = list(BODY)
    els.append({"from": [3.2, SURF, 3.2], "to": [12.8, SURF + .01, 12.8], "faces": {"up": {"texture": "#brew", "uv": [0, 0, 16, 16]}}})
    p, (bx, bz, a) = paddle(f); els += shifted(p, STAND)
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
    tex = {"a": "aof_industry:block/mixing_vat", "brew": "tmp:brew", "puff": "tmp:puff", "bubble": "tmp:bubble"}
    json.dump({"textures": tex, "elements": els}, open('/tmp/vat_frame.json', 'w'))
    A, V = sys.argv[1:3]
    s = Scene({'aof_industry': A + '/textures', 'minecraft': V, 'tmp': T}, 20, (520, 560), (8, 12, 8), 30, 26)
    s.model('/tmp/vat_frame.json', A + '/models')
    return s.image().convert('RGB')
if __name__ == '__main__':
    A, V, OUT = sys.argv[1:4]; prep(V)
    frames = [frame(f) for f in range(30)]
    pal = frames[0].quantize(colors=255, method=Image.Quantize.MEDIANCUT)
    q = [fr.quantize(palette=pal, dither=Image.Dither.NONE) for fr in frames]
    q[0].save(OUT, save_all=True, append_images=q[1:], duration=67, loop=0, disposal=1)

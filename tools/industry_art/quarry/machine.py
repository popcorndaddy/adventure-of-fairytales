"""The Arcane Quarry's blocks, drawn fresh as machines (owner, 23 Dec: "use these as a reference, same idea goes with the pillars.
more machine than magic"). The owner's reference: a chunky grey stone machine in a dark iron frame, a recessed grated top with a
ring handle, a front with two dark slots and an indicator lamp, a lit blue vent band, a glowing fire window over a chute, and a ring
handle on the side. Our own shapes and pixels, painted face by face on quarry_machine.png:
  quarry_controller(_lit)  the block you right-click: frame and stone body, the front panel (slots and lamp, vent band, core
                           window, chute), grated top with a ring handle, handles on the sides. Idle: red lamp, dim vent, embers.
                           Running: green lamp, lit vent, the core window glowing.
  quarry_pillar(_lit)      one at each corner of the area: a framed stone base, a framed column with a vent band, a framed head with a
                           lamp on each side, and an emitter on top where the light leaves for the other pillars
    python3 machine.py <assets/aof_industry>"""
import json, math, os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../assembler_medieval')
import body

PAL = {'g1': '5A5A5D', 'g2': '7E7E82', 'g3': '97979B', 'g4': 'A9A9AD', 'g5': 'BDBDC1', 'g6': 'D2D2D5',     # machine stone, light
       'f1': '1F2022', 'f2': '36373B', 'f3': '4B4C51', 'f4': '6F7177', 'f5': 'A4A7B0',                  # the iron frame, dark
       'p1': '505055', 'p2': '6E6E73', 'p3': '7A7A7F',                                                 # the front plate
       'k1': '121214', 'k2': '1E1E21', 'k3': '303034',                                                 # dark recesses
       'L1': '1C4E1C', 'L2': '3CB23C', 'L3': 'A6F5A0', 'R1': '501818', 'R2': 'B8332B', 'R3': 'F2A090',  # lamps
       'b0': '0A1830', 'b1': '0E3A78', 'b2': '1E6FD0', 'b3': '4AA8FF', 'b4': 'C0E8FF', 'd1': '141E2C', 'd2': '1E3048',   # vent
       'e0': '2A1608', 'e1': '7A3206', 'e2': 'D8700E', 'e3': 'FFB21C', 'e4': 'FFE27A', 'e5': 'FFFBE2'}   # the core window

class Painter(body.Painter):
    def m_gstone(self, r, i, j, W, H, key):
        u, v = self.world(r, i, j); n = self.h('gs', round(u), round(v), r['face'])
        if n < .10: return 'g2'
        if n > .93: return 'g5'
        m = self.h('gm', round(u) // 2, round(v) // 2, r['face'])
        return 'g3' if m < .45 else 'g4'
    def m_frame(self, r, i, j, W, H, key):
        if j == 0 or (i == 0 and W > 1): return 'f5' if j == 0 and i == 0 else 'f4'
        if j == H - 1 or (i == W - 1 and W > 1): return 'f1' if j == H - 1 else 'f2'
        if W >= 5 and H >= 5 and (i in (1, W - 2)) and (j in (1, H - 2)): return 'f5'          # rivets in the corners of big plates
        return 'f2' if self.h('fr', i, j, key) < .12 else 'f3'
    def m_plate(self, r, i, j, W, H, key):
        if j == 0: return 'p1'
        return 'p2' if self.h('pl', i, j, key) < .5 else 'p3'
    def m_top(self, r, i, j, W, H, key):
        u, v = self.world(r, i, j)
        if 3 <= u <= 13 and 3 <= v <= 13:                                          # a dark recessed square in the middle
            if v < 4 or u < 4: return 'k3'
            return 'k2' if self.h('tp', i, j) < .7 else 'k3'
        return self.m_gstone(r, i, j, W, H, key)
    def m_grate(self, r, i, j, W, H, key):
        if i in (0, W - 1) or j in (0, H - 1): return 'f2'
        return 'f3' if j % 2 == 1 else 'k1'
    def m_dark(self, r, i, j, W, H, key): return 'k2' if j else 'k3'
    def m_eye(self, r, i, j, W, H, key):
        if j == 0: return 'k3'
        return 'k2' if (i, j) == (1, 1) else 'k1'
    def _lamp(self, i, j, W, H, a, b, c):
        if (i, j) == (W // 2 - 1, H // 2 - 1) or (i, j) == (W // 2, H // 2 - 1): return c
        return a if i in (0, W - 1) or j in (0, H - 1) else b
    def m_lamp_g(self, r, i, j, W, H, key): return self._lamp(i, j, W, H, 'L1', 'L2', 'L3')
    def m_lamp_r(self, r, i, j, W, H, key): return self._lamp(i, j, W, H, 'R1', 'R2', 'R3')
    def m_vent(self, r, i, j, W, H, key):
        if i % 3 == 2: return 'b0'
        return 'b4' if j == 0 else ('b3' if j == 1 else ('b1' if j == H - 1 else 'b2'))
    def m_vent_off(self, r, i, j, W, H, key):
        if i % 3 == 2: return 'k1'
        return 'd2' if j <= 1 else 'd1'
    def m_core(self, r, i, j, W, H, key):
        if i % 3 == 2: return 'f2'                                                              # the grill bars
        up = (H - 1 - j) / max(1, H - 1); n = self.h('fl', i, j, key)
        if up < .3: return 'e5' if n < .5 else 'e4'
        if up < .6: return 'e4' if n < .3 else 'e3'
        return 'e2' if n < .6 else 'e1'
    def m_core_off(self, r, i, j, W, H, key):
        if i % 3 == 2: return 'f2'
        up = (H - 1 - j) / max(1, H - 1)
        return ('e1' if self.h('em', i, j, key) < .35 else 'e0') if up < .35 else 'k1'
    def m_chute(self, r, i, j, W, H, key):
        if r['face'] == 'up': return 'g5' if j % 2 == 0 else 'g2'
        return 'g4' if j % 2 == 0 else 'g2'
    def m_lens(self, r, i, j, W, H, key):
        if i in (0, W - 1) or j in (0, H - 1): return 'b1'
        return 'b4' if (i + j) % 3 == 0 else 'b3'
    def m_lens_off(self, r, i, j, W, H, key):
        return 'd1' if i in (0, W - 1) or j in (0, H - 1) else 'd2'

P = Painter(PAL); PARTS = {}
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
GLOWS = {'lamp_g', 'vent', 'core', 'lens'}
def box(part, lo, hi, mat, faces=None):
    PARTS.setdefault(part, []).append(dict(lo=list(lo), hi=list(hi), mat=mat, faces=faces or {}))

def frame(part, x0, y0, z0, x1, y1, z1, t):
    """Iron bars of thickness t along the twelve edges of the box (x0..x1, y0..y1, z0..z1)."""
    for x in (x0, x1 - t):
        for z in (z0, z1 - t): box(part, (x, y0, z), (x + t, y1, z + t), 'frame')
    for y in (y0, y1 - t):
        for z in (z0, z1 - t): box(part, (x0 + t, y, z), (x1 - t, y + t, z + t), 'frame')
        for x in (x0, x1 - t): box(part, (x, y, z0 + t), (x + t, y + t, z1 - t), 'frame')

def panel(part, x0, y0, x1, y1, z, holes):
    """A front plate (x0..x1, y0..y1) standing proud of the body at depth z..z+.5, with windows cut through it: the windows sit
    a quarter pixel back, so they read as set into the plate."""
    ys = sorted({y0, y1} | {h[1] for h in holes} | {h[3] for h in holes})
    for ya, yb in zip(ys, ys[1:]):
        inside = sorted((h[0], h[2]) for h in holes if h[1] <= ya and h[3] >= yb)
        x = x0
        for ha, hb in inside + [(x1, x1)]:
            if ha > x: box(part, (x, ya, z), (ha, yb, z + .5), 'plate')
            x = max(x, hb)

def controller(part, lit):
    box(part, (1, 1, 1), (15, 15, 15), 'gstone', faces={'up': 'top'})
    frame(part, 0, 0, 0, 16, 16, 16, 2)
    for lo, hi in (((6, 15, 6), (10, 16, 7)), ((6, 15, 9), (10, 16, 10)), ((6, 15, 7), (7, 16, 9)), ((9, 15, 7), (10, 16, 9))):
        box(part, lo, hi, 'frame')                                                  # the ring handle on top
    holes = [(4, 10.5, 6.5, 12.5), (7, 10.5, 9, 12.5), (9.5, 10.5, 12, 12.5), (3.5, 7, 12.5, 9.5), (4.5, 2.5, 11.5, 5.5)]
    panel(part, 2.5, 1.5, 13.5, 13.5, .5, holes)
    box(part, (4, 10.5, .75), (6.5, 12.5, 1), 'eye'); box(part, (9.5, 10.5, .75), (12, 12.5, 1), 'eye')
    box(part, (7, 10.5, .75), (9, 12.5, 1), 'lamp_g' if lit else 'lamp_r')
    box(part, (3.5, 7, .75), (12.5, 9.5, 1), 'vent' if lit else 'vent_off')
    box(part, (4.5, 2.5, .75), (11.5, 5.5, 1), 'core' if lit else 'core_off')
    box(part, (4.5, 1.5, -1), (11.5, 2.5, .5), 'chute')                            # the chute lip under the window
    for x0, x1 in ((15.5, 17), (-1, .5)):                                           # ring handles on both sides
        for lo, hi in (((x0, 10, 6), (x1, 11, 10)), ((x0, 5, 6), (x1, 6, 10)), ((x0, 6, 6), (x1, 10, 7)), ((x0, 6, 9), (x1, 10, 10))):
            box(part, lo, hi, 'frame')

def pillar(part, lit):
    box(part, (1.5, 0, 1.5), (14.5, 5, 14.5), 'gstone'); frame(part, 1, 0, 1, 15, 5, 15, 1.5)         # base
    box(part, (4.5, 5, 4.5), (11.5, 17, 11.5), 'gstone'); frame(part, 4, 5, 4, 12, 17, 12, 1.5)        # column
    for z0, z1 in ((3.75, 4), (12, 12.25)): box(part, (5.5, 10, z0), (10.5, 12, z1), 'vent' if lit else 'vent_off')
    for x0, x1 in ((3.75, 4), (12, 12.25)): box(part, (x0, 10, 5.5), (x1, 12, 10.5), 'vent' if lit else 'vent_off')
    box(part, (2.5, 17, 2.5), (13.5, 22, 13.5), 'gstone'); frame(part, 2, 17, 2, 14, 22, 14, 1.5)      # head
    for lo, hi in (((6.5, 18.5, 1.75), (9.5, 20.5, 2)), ((6.5, 18.5, 14), (9.5, 20.5, 14.25)), ((1.75, 18.5, 6.5), (2, 20.5, 9.5)), ((14, 18.5, 6.5), (14.25, 20.5, 9.5))):
        box(part, lo, hi, 'lamp_g' if lit else 'lamp_r')
    box(part, (5, 22, 5), (11, 23, 11), 'frame'); box(part, (6, 23, 6), (10, 24, 10), 'dark')          # emitter collar
    box(part, (6.5, 24, 6.5), (9.5, 25, 9.5), 'lens' if lit else 'lens_off')

for lit in (False, True):
    controller('quarry_controller' + ('_lit' if lit else ''), lit); pillar('quarry_pillar' + ('_lit' if lit else ''), lit)

def element(part, i, e):
    out = {"from": [round(v, 3) for v in e['lo']], "to": [round(v, 3) for v in e['hi']], "faces": {}}
    for f in FACES:
        P.face((part, i, f), e['faces'].get(f, e['mat']), f, e['lo'], e['hi'])
        out["faces"][f] = {"texture": "#a", "uv": P.uv((part, i, f)) if hasattr(P, 'pos') else None}
    if e['mat'] in GLOWS: out["forge_data"] = {"block_light": 15, "sky_light": 15}
    return out

if __name__ == "__main__":
    A = sys.argv[1]; MB = A + '/models/block'; os.makedirs(MB, exist_ok=True); os.makedirs(A + '/textures/block', exist_ok=True)
    for part, els in PARTS.items():
        for i, e in enumerate(els): element(part, i, e)
    P.pack(); P.image().save(A + '/textures/block/quarry_machine.png')
    T = {"a": "aof_industry:block/quarry_machine", "particle": "aof_industry:block/quarry_machine"}
    for part, els in PARTS.items():
        json.dump({"parent": "minecraft:block/block", "textures": T, "elements": [element(part, i, e) for i, e in enumerate(els)]}, open(f"{MB}/{part}.json", "w"))
    print("atlas", P.size, {k: len(v) for k, v in PARTS.items()})

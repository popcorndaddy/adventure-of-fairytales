"""The Arcane Quarry's blocks, drawn fresh in the magic style (owner, 23 Dec: "MAGIC MOD ... NOT SIFI"; the walkthrough asked for a
redraw). Same family as the Rune Table and the Rune Core: deep green-black dressed stone, brass bands, Runesteel and violet light.
Painted face by face by the rune painter (runes/models.py through core/models.py) on quarry_machine.png.
  quarry_controller(_lit)  a carved stone lectern: a stepped plinth, a block carved with a pickaxe glyph on the front, Runesteel
                           posts at the corners, and a sloped Runesteel reading slate rimmed in brass with the scrying circle you set
                           the dig on; a small focus crystal floats on a brass prong at the back. Lit: the glyph and circle glow.
  quarry_pillar(_lit)      a carved obelisk for each corner: a dressed base, a carved shaft bound in brass that narrows to a stepped
                           point, and a floating crystal the light leaves from. Lit: the shaft's glyph glows.
    python3 arcane.py <assets/aof_industry>"""
import json, math, os, sys, importlib.util
H = os.path.dirname(os.path.abspath(__file__))
sp = importlib.util.spec_from_file_location('coremodels', H + '/../core/models.py'); CM = importlib.util.module_from_spec(sp); sp.loader.exec_module(CM)

PICK = ["..#####..",
        ".#..#..#.",
        "#...#...#",
        "....#....",
        "....#....",
        "....#...."]

class Painter(CM.Painter):
    def _pick(self, i, j, W, H, on):
        gx, gy = (W - 9) // 2, 1 + (H - 2 - 6) // 2
        if 0 <= i - gx < 9 and 0 <= j - gy < 6 and PICK[j - gy][i - gx] == '#': return on
        return None
    def m_pickface(self, r, i, j, W, H, key):
        if i in (0, W - 1) or j in (0, H - 1): return 's5' if (j == 0 or i == 0) else 's1'
        return self._pick(i, j, W, H, 'v1') or ('s4' if self.h('pc', i, j, key) < .1 else 's3')
    def m_pickface_lit(self, r, i, j, W, H, key):
        if i in (0, W - 1) or j in (0, H - 1): return 's5' if (j == 0 or i == 0) else 's1'
        g = self._pick(i, j, W, H, 'v3')
        if g: return 'v4' if (i + j) % 3 == 0 else 'v3'
        return 's3'
    def _slate(self, i, j, W, H, lit):
        if i == 0 or j == 0: return 'b5' if 'b5' in self.pal else 'r4'
        if i == W - 1 or j == H - 1: return 'b2' if 'b2' in self.pal else 'r1'
        cx, cy = (W - 1) / 2, (H - 1) / 2; d = math.hypot(i - cx, j - cy); R = min(W, H) / 2 - 1.6
        ring = abs(d - R) < .55; cross = False; dot = d < .8
        if (i in (1, W - 2)) and (j in (1, H - 2)): return 'v3' if lit else 'v1'     # the four pillars' corners
        if ring or dot: return ('v4' if dot else 'v3') if lit else 'v1'
        if cross: return 'v2' if lit else 's2'
        return 'r3' if (i + j) < (W + H) / 2 else 'r2'
    def m_slate(self, r, i, j, W, H, key):
        if r['face'] != 'up': return self.m_brass(r, i, j, W, H, key) if hasattr(self, 'm_brass') else 'r2'
        return self._slate(i, j, W, H, False)
    def m_slate_lit(self, r, i, j, W, H, key):
        if r['face'] != 'up': return self.m_brass(r, i, j, W, H, key) if hasattr(self, 'm_brass') else 'r2'
        return self._slate(i, j, W, H, True)

P = Painter(CM.PAL); PARTS = {}
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
def box(part, lo, hi, mat, rot=None, glow=False, faces=None):
    PARTS.setdefault(part, []).append(dict(lo=list(lo), hi=list(hi), mat=mat, rot=rot, glow=glow, faces=faces or {}))

def crystal(part, cx, cy, cz, s):
    """The long octahedron the Core's crystals use, centred at (cx, cy, cz), turned 45 degrees."""
    for (w, y0, y1) in ((2.0, -9, -7), (4.0, -7, -4.5), (5.6, -4.5, 2.5), (4.0, 2.5, 5.5), (2.0, 5.5, 8.5)):
        box(part, (cx - w * s / 2, cy + y0 * s, cz - w * s / 2), (cx + w * s / 2, cy + y1 * s, cz + w * s / 2), 'crys', glow=True,
            rot={"origin": [cx, cy, cz], "axis": "y", "angle": 45})

def controller(c, lit):
    L = '_lit' if lit else ''
    box(c, (0.5, 0, 0.5), (15.5, 2, 15.5), 'rstone')                                           # plinth
    box(c, (1.5, 2, 1.5), (14.5, 3, 14.5), 'brass')
    box(c, (2.5, 3, 2.5), (13.5, 11, 13.5), 'carved' + L, glow=lit,
        faces={'north': 'pickface' + L, 'up': 'rstone', 'down': 'rstone'})                    # the carved block, pickaxe glyph in front
    for x, z in ((1.5, 1.5), (12.5, 1.5), (1.5, 12.5), (12.5, 12.5)):
        box(c, (x, 3, z), (x + 2, 11, z + 2), 'rsteel')                                         # Runesteel corner posts
        box(c, (x - .2, 10, z - .2), (x + 2.2, 11, z + 2.2), 'brass')
    box(c, (1.5, 11, 1.5), (14.5, 12.5, 14.5), 'rstone')                                       # the cap stone
    box(c, (2.5, 12.5, 2.5), (13.5, 13, 13.5), 'brass')                                         # the brass rim
    box(c, (3.5, 13, 3.5), (12.5, 13.25, 12.5), 'slate' + L, glow=lit)                           # the scrying slate set in it
    box(c, (12.6, 12.5, 12.6), (13.4, 16.5, 13.4), 'brass')                                    # the prong at the back
    box(c, (12, 16.5, 12), (14, 17, 14), 'brass')
    crystal(c, 13, 19.6, 13, .34)

def pillar(p, lit):
    """A slim obelisk that narrows as it rises, so it never reads as one of the Core's pylons."""
    L = '_lit' if lit else ''
    box(p, (2.5, 0, 2.5), (13.5, 2.5, 13.5), 'rstone')
    box(p, (3.5, 2.5, 3.5), (12.5, 3.5, 12.5), 'brass')
    box(p, (5, 3.5, 5), (11, 12, 11), 'carved' + L, glow=lit, faces={'up': 'rstone', 'down': 'rstone'})
    box(p, (4.6, 10.6, 4.6), (11.4, 11.6, 11.4), 'brass')
    box(p, (5.8, 12, 5.8), (10.2, 19, 10.2), 'rstone')                                          # the narrower upper shaft
    box(p, (5.4, 16, 5.4), (10.6, 16.8, 10.6), 'brass')
    box(p, (6.6, 19, 6.6), (9.4, 20.5, 9.4), 'rstone')                                          # the stepped point
    box(p, (7.3, 20.5, 7.3), (8.7, 21.3, 8.7), 'brass')
    crystal(p, 8, 25, 8, .4)

for lit in (False, True):
    controller('quarry_controller' + ('_lit' if lit else ''), lit); pillar('quarry_pillar' + ('_lit' if lit else ''), lit)

def element(part, i, e):
    out = {"from": [round(v, 3) for v in e['lo']], "to": [round(v, 3) for v in e['hi']], "faces": {}}
    for f in FACES:
        P.face((part, i, f), e['faces'].get(f, e['mat']), f, e['lo'], e['hi'])
        out["faces"][f] = {"texture": "#a", "uv": P.uv((part, i, f)) if hasattr(P, 'pos') else None}
    if e['rot']: out["rotation"] = e['rot']
    if e['glow']: out["forge_data"] = {"block_light": 15, "sky_light": 15}
    return out

if __name__ == "__main__":
    A = sys.argv[1]; MB = A + '/models/block'; os.makedirs(MB, exist_ok=True); os.makedirs(A + '/textures/block', exist_ok=True)
    for part, els in PARTS.items():
        for i, e in enumerate(els): element(part, i, e)
    P.pack(); P.image().save(A + '/textures/block/quarry_machine.png')
    T = {"a": "aof_industry:block/quarry_machine", "particle": "aof_industry:block/quarry_machine"}
    for part, els in PARTS.items():
        json.dump({"parent": "minecraft:block/block", "textures": T, "elements": [element(part, i, e) for i, e in enumerate(els)]},
                  open(f"{MB}/{part}.json", "w"))
    print("atlas", P.size, {k: len(v) for k, v in PARTS.items()})

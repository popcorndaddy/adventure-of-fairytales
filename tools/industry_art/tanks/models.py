"""The three tanks (owner, 23 Dec: "multiple sized tanks", early game, any liquid, experience too), painted face by face by the
Rune Core's painter (core/models.py) on tanks.png. Studied first: Create's fluid tank (a metal frame with big glass sides), Thermal's
and Mekanism's tanks (a tier reads from the frame's metal), vanilla copper and iron blocks for the metals' shading.
  copper_tank        copper frame, riveted corner posts, clear glass sides; the liquid inside is drawn by the renderer
  emberbrass_tank    the same in Emberbrass, with a brass hoop round its middle
  moonsilver_tank    the same in Moonsilver, two hoops, and a violet stud at each top corner
Each has a ring-mouthed port on top, where a backpack's pump pours in and experience orbs soak through.
    python3 models.py <assets/aof_industry>"""
import json, math, os, sys, importlib.util
H = os.path.dirname(os.path.abspath(__file__))
sp = importlib.util.spec_from_file_location('coremodels', H + '/../core/models.py'); CM = importlib.util.module_from_spec(sp); sp.loader.exec_module(CM)

PAL = dict(CM.PAL)
PAL.update({'k1': '5A2A18', 'k2': '8E4428', 'k3': 'C0623A', 'k4': 'E68A5C', 'k5': 'FCB08A',      # copper: edge, shade, body, light, shine
            'm1': '3C4658', 'm2': '6A7890', 'm3': '9AAAC2', 'm4': 'C8D4E6', 'm5': 'EEF3FA',      # Moonsilver
            'q1': 'DCEAF0', 'q2': 'FFFFFF', 'q3': '9CB4BE'})                                     # glass: clear, streak, edge
CM.ALPHA.update({'q1': 40, 'q2': 150, 'q3': 170})

class Painter(CM.Painter):
    def metal(self, r, i, j, W, H, key, k):
        """A metal part: a lit top and left edge, a dark lower and right edge, a soft brushed grain, and rivets on wide faces."""
        n = self.h(k, i, j, key)
        if j == 0 or (i == 0 and W > 2): return k + ('5' if n < .25 else '4')
        if (j == H - 1 and H > 1) or (i == W - 1 and W > 2): return k + ('1' if n < .5 else '2')
        if W >= 10 and H <= 2 and i % 5 == 2: return k + '5'                     # rivets along a cap's side
        if W <= 2 and H >= 10 and j % 5 == 2: return k + '5'                     # and down a post
        if r['face'] in ('up', 'down') and W > 6 and H > 6:                       # a plate: a bevel one in from its edge, then flat
            if i == 1 or j == 1: return k + '4'
            if i == W - 2 or j == H - 2: return k + '2'
        return k + ('4' if n < .04 else '2' if n > .96 else '3')
    def m_copper(self, r, i, j, W, H, key): return self.metal(r, i, j, W, H, key, 'k')
    def m_moon(self, r, i, j, W, H, key): return self.metal(r, i, j, W, H, key, 'm')
    def m_clear(self, r, i, j, W, H, key):
        """Clear glass: nearly invisible, a pale edge, and two light streaks running down from the top-left."""
        if i in (0, W - 1) or j in (0, H - 1): return 'q3'
        if (i - j) in (2, 3) or (i - j) == 6: return 'q2'
        return 'q1'
P = Painter(PAL)
PARTS = {}
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
T = {"a": "aof_industry:block/tanks", "particle": "aof_industry:block/tanks"}
def box(part, lo, hi, mat, glow=False, faces=None):
    PARTS.setdefault(part, []).append(dict(lo=list(lo), hi=list(hi), mat=mat, rot=None, glow=glow, faces=faces or {}))

def tank(name, metal, hoops, studs):
    box(name, (0, 0, 0), (16, 2, 16), metal)                                         # base cap
    box(name, (0, 14, 0), (16, 16, 16), metal)                                       # top cap
    for x, z in ((0, 0), (14, 0), (0, 14), (14, 14)): box(name, (x, 2, z), (x + 2, 14, z + 2), metal)   # corner posts
    box(name, (1, 2, 1), (15, 14, 15), 'clear', faces={'up': 'clear', 'down': 'clear'})                  # the glass
    box(name, (5, 16, 5), (11, 16.5, 11), 'brass')                                   # the port's ring
    box(name, (6, 16.5, 6), (10, 17, 10), metal)
    for y in hoops: box(name, (-.3, y, -.3), (16.3, y + 1, 16.3), 'brass', faces={'up': 'brass', 'down': 'brass'})
    if studs:
        for x, z in ((0.5, 0.5), (14.5, 0.5), (0.5, 14.5), (14.5, 14.5)): box(name, (x, 16, z), (x + 1, 16.6, z + 1), 'crys', glow=True)
tank('copper_tank', 'copper', (), False)
tank('emberbrass_tank', 'brass', (7.5,), False)
tank('moonsilver_tank', 'moon', (5, 10), True)

def element(part, i, e):
    out = {"from": [round(v, 3) for v in e['lo']], "to": [round(v, 3) for v in e['hi']], "faces": {}}
    for f in FACES:
        P.face((part, i, f), e['faces'].get(f, e['mat']), f, e['lo'], e['hi'])
        out["faces"][f] = {"texture": "#a", "uv": P.uv((part, i, f)) if hasattr(P, 'pos') else None}
    if e['glow']: out["forge_data"] = {"block_light": 15, "sky_light": 15}
    return out

if __name__ == "__main__":
    A = sys.argv[1]; MB = A + '/models/block'; os.makedirs(MB, exist_ok=True); os.makedirs(A + '/textures/block', exist_ok=True)
    for part, els in PARTS.items():
        for i, e in enumerate(els): element(part, i, e)
    P.pack(); P.image().save(A + '/textures/block/tanks.png')
    for part, els in PARTS.items():
        json.dump({"parent": "minecraft:block/block", "textures": T, "render_type": "minecraft:translucent",
                   "elements": [element(part, i, e) for i, e in enumerate(els)]}, open(f"{MB}/{part}.json", "w"))
    print("atlas", P.size, {k: len(v) for k, v in PARTS.items()})

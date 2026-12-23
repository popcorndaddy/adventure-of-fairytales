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
    def plate(self, r, i, j, W, H, key, k, accent):
        """A thin plate seen from above: the metal, with a square inset two in from the edge in the accent colour."""
        if i in (0, W - 1) or j in (0, H - 1): return k + '2'
        if W >= 7 and (i in (2, W - 3) and 2 <= j <= H - 3 or j in (2, H - 3) and 2 <= i <= W - 3): return accent
        if i == 1 or j == 1: return k + '4'
        return k + '3'
    def m_plate_copper(self, r, i, j, W, H, key): return self.plate(r, i, j, W, H, key, 'k', 'I')
    def m_plate_brass(self, r, i, j, W, H, key): return self.plate(r, i, j, W, H, key, 'k', 'k4') if False else self.plate_b(r, i, j, W, H, key)
    def plate_b(self, r, i, j, W, H, key):
        if i in (0, W - 1) or j in (0, H - 1): return 'H'
        if i in (2, W - 3) and 2 <= j <= H - 3 or j in (2, H - 3) and 2 <= i <= W - 3: return 'k3'
        return 'I'
    def m_plate_moon(self, r, i, j, W, H, key): return self.plate(r, i, j, W, H, key, 'm', 'v3')
    def m_clear(self, r, i, j, W, H, key):
        """Clear glass: nearly invisible, a pale edge, and two light streaks running down from the top-left."""
        if i in (0, W - 1) or j in (0, H - 1): return 'q3'
        if (i - j) in (2, 3) and j < H * .6: return 'q2'
        return 'q1'
P = Painter(PAL)
PARTS = {}
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
T = {"a": "aof_industry:block/tanks", "particle": "aof_industry:block/tanks"}
def box(part, lo, hi, mat, glow=False, faces=None):
    PARTS.setdefault(part, []).append(dict(lo=list(lo), hi=list(hi), mat=mat, rot=None, glow=glow, faces=faces or {}))

def tank(name, metal, accent, studs, w):
    """Slim (owner, 23 Dec: "not so fat looking", "they take up the width of an entire block, they dont need to"): narrower than a
    block, a size step per tier (Copper 8 px wide, Emberbrass 10, Moonsilver 12), full height so they stack into columns. A 1 px
    frame on every edge, thin top and bottom plates with an inset square in the accent colour, gauge ticks beside two posts, and
    glass everywhere else."""
    lo, hi = 8 - w / 2, 8 + w / 2
    for y0, y1 in ((0, 1.5), (14.5, 16)):                                            # top and bottom plates
        box(name, (lo, y0, lo), (hi, y1, hi), metal, faces={'up': 'plate_' + metal, 'down': 'plate_' + metal})
    for x, z in ((lo, lo), (hi - 1, lo), (lo, hi - 1), (hi - 1, hi - 1)): box(name, (x, 1.5, z), (x + 1, 14.5, z + 1), metal)   # corner posts
    box(name, (lo + .4, 1.5, lo + .4), (hi - .4, 14.5, hi - .4), 'clear', faces={'up': 'clear', 'down': 'clear'})                  # the glass
    for y in (4, 7, 10):                                                               # gauge ticks beside the two front posts
        box(name, (lo + 1, y, lo + .39), (lo + 2, y + .5, lo + .4), accent); box(name, (hi - .4, y, lo + 1), (hi - .39, y + .5, lo + 2), accent)
    if studs:
        for x, z in ((lo, lo), (hi - 1, lo), (lo, hi - 1), (hi - 1, hi - 1)): box(name, (x, 16, z), (x + 1, 16.5, z + 1), 'crys', glow=True)
tank('copper_tank', 'copper', 'brass', False, 8)
tank('emberbrass_tank', 'brass', 'copper', False, 10)
tank('moonsilver_tank', 'moon', 'crys', True, 12)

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

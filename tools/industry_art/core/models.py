"""Chapter 12's Rune Core multiblock and the Wisp Lantern, painted face by face by the rune painter (runes/models.py) on
rune_core.png. The spec's look (v2 §5): a 5x5 engraved base of Runesteel-banded stone, four brass pylons at the corners each holding
a floating crystal, and the Core crystal floating over three nested rings of glyphs. Our own shapes and glyphs only.
  core_flagstone   the floor block: dark dressed stone slabs with a Runesteel band round the top edge
  rune_core        the centre block: a stepped plinth, a carved drum with the glyph, a brass crown that holds the crystal's light
  core_pylon       a corner block: a carved post bound in brass, four brass prongs on top that the pylon crystal floats in
  core_crystal     the Core's crystal (drawn by the renderer, floating and turning); core_crystal_small for the pylons
  core_ring_<n>    the three glyph rings (inner, middle, outer), 16 tiles each, drawn by the renderer at their own tilts and speeds
  wisp_lantern     a brass lantern with a Runesteel cap and violet glass; the wisp inside is drawn by the renderer
  wisp_lantern_hanging   the same on a chain
  wisp             the wisp: a small bright mote and its glow
    python3 models.py <assets/aof_industry>"""
import json, math, os, sys, importlib.util
H = os.path.dirname(os.path.abspath(__file__))
sp = importlib.util.spec_from_file_location('runemodels', H + '/../runes/models.py'); RM = importlib.util.module_from_spec(sp); sp.loader.exec_module(RM)

PAL = dict(RM.PAL)
PAL.update({'c1': '2A1A4A', 'c2': '4B2F86', 'c3': '7A52C8', 'c4': 'B08CF0', 'c5': 'E9DCFF', 'c6': 'FFFFFF',   # crystal facets
            'g1': '6C4FA4', 'g2': '9A7FD0',                                                                    # violet glass (translucent)
            'w1': 'C8A8FF', 'w2': 'F4ECFF',                                                                    # the wisp
            # pylon gems by grade (owner, 22 Dec: gem and beam colour by grade): Rough violet, Cut sky blue, Polished gold, Radiant white
            'Ra1': '3A2560', 'Ra2': '5E3F98', 'Ra3': '8A63CF', 'Ra4': 'B597EE', 'Ra5': 'DCCBFF', 'Ra6': 'F4EEFF',
            'Cu1': '173A5E', 'Cu2': '2A6496', 'Cu3': '4C95CF', 'Cu4': '86C4F2', 'Cu5': 'C6E7FF', 'Cu6': 'FFFFFF',
            'Po1': '6E4A16', 'Po2': 'A97C28', 'Po3': 'DDB045', 'Po4': 'F6D872', 'Po5': 'FFE9A6', 'Po6': 'FFFBEA',
            'Rd1': '8E9EC4', 'Rd2': 'BCCCE8', 'Rd3': 'DDE8F8', 'Rd4': 'F1F6FF', 'Rd5': 'F6FAFF', 'Rd6': 'FFFFFF'})
ALPHA = {'g1': 150, 'g2': 120}

class Painter(RM.Painter):
    def image(self):
        from PIL import Image
        im = Image.new("RGBA", (self.size, self.size))
        for k in self.order:
            r = self.req[k]; x0, y0 = self.pos[k]; W, Hh = max(1, math.ceil(r['w'])), max(1, math.ceil(r['h']))
            for j in range(Hh):
                for i in range(W):
                    c = getattr(self, 'm_' + r['mat'])(r, i, j, W, Hh, k)
                    im.putpixel((x0 + i, y0 + j), tuple(int(self.pal[c][n:n + 2], 16) for n in (0, 2, 4)) + (ALPHA.get(c, 255),))
        return im

    def m_flag(self, r, i, j, W, H, key):
        """Floor slabs: on top, a Runesteel band round the block's edge (so a floor of them reads as banded stone) and two big
        slabs inside; on the sides, dressed stone under a band."""
        if r['face'] == 'up':
            if i == 0 or j == 0: return 'r3'
            if i == W - 1 or j == H - 1: return 'r1'
            if i == 1 or j == 1: return 'r2'
            if i == W - 2 or j == H - 2: return 's1'
            if j == 8 and 1 < i < W - 2: return 's1'                                  # the joint between the two slabs
            if j == 9: return 's5' if self.h('fj', i, key) < .7 else 's4'
            n = self.h('fl', i, j, key)
            return 's5' if n < .05 else 's2' if n > .94 else ('s4' if (j < 8) == (self.h('sl', key) < .5) else 's3')
        if j == 0: return 'r3'
        if j == 1: return 'r1'
        return self.m_rstone(r, i, j, W, H, key)

    def m_crys(self, r, i, j, W, H, key):
        """Crystal: a lit facet on the upper-left, a deep one on the lower-right, a bright glint, a pale edge."""
        f = r['face']; t = (i + .5) / W; v = (j + .5) / H
        if f == 'up': return 'c5' if (i + j) % 3 else 'c4'
        if f == 'down': return 'c2'
        lit = {'north': 1.0, 'west': .85, 'east': .6, 'south': .7}[f]
        d = t * .6 + v * .4                                                           # 0 top-left .. 1 bottom-right
        if i == 0 and H > 2: return 'c5'
        if W > 1 and abs(t - .3) < .17 and v < .45 and lit > .8: return 'c6' if j % 3 == 1 else 'c5'   # glint
        x = d / lit
        return 'c4' if x < .35 else 'c3' if x < .75 else 'c2' if x < 1.1 else 'c1'

    def m_gem_ro(self, r, i, j, W, H, key): return self.gem(r, i, j, W, H, key, 'Ra', rough=True)
    def m_gem_cu(self, r, i, j, W, H, key): return self.gem(r, i, j, W, H, key, 'Cu')
    def m_gem_po(self, r, i, j, W, H, key): return self.gem(r, i, j, W, H, key, 'Po')
    def m_gem_rd(self, r, i, j, W, H, key):
        c = self.gem(r, i, j, W, H, key, 'Rd')
        # Radiant: a thin rainbow fleck along the facet edges, like light split in a prism
        if r['face'] in ('north', 'east', 'south', 'west') and (i + j * 2) % 7 == 3 and c in ('Rd3', 'Rd4'): return ('Ra4', 'Cu4', 'Po4')[(i + j) % 3]
        return c
    def gem(self, r, i, j, W, H, key, k, rough=False):
        """A pylon gem facet in its grade's colours: lit upper-left, deep lower-right, a glint; a Rough gem's facets are mottled
        and its glint dull, so the upgrades read as the same stone cut finer."""
        f = r['face']; t = (i + .5) / W; v = (j + .5) / H
        if f == 'up': return k + ('5' if (i + j) % 3 else '4')
        if f == 'down': return k + '2'
        lit = {'north': 1.0, 'west': .85, 'east': .6, 'south': .7}[f]
        d = t * .6 + v * .4
        if rough and self.h('gr', i, j, key) < .18: d += .3
        if i == 0 and H > 2 and not rough: return k + '5'
        if not rough and W > 1 and abs(t - .3) < .17 and v < .45 and lit > .8: return k + ('6' if j % 3 == 1 else '5')
        x = d / lit
        return k + ('4' if x < .35 else '3' if x < .75 else '2' if x < 1.1 else '1')

    def m_glass(self, r, i, j, W, H, key):
        if i in (0, W - 1) or j in (0, H - 1): return 'J' if (i == 0 or j == 0) else 'H'   # a brass frame round each pane
        return 'g2' if (i + j) % 4 == 0 and j < H / 2 else 'g1'

    def m_wisp(self, r, i, j, W, H, key):
        return 'w2' if (0 < i < W - 1 and 0 < j < H - 1) or W <= 2 else 'w1'

    def m_rcap(self, r, i, j, W, H, key):
        """The lantern's Runesteel cap: a lit top edge and a dark lip; on top, a small violet stud in the middle."""
        if r['face'] == 'up':
            if abs(i - (W - 1) / 2) < 1 and abs(j - (H - 1) / 2) < 1 and W >= 5: return 'v3'
            if i == 0 or j == 0: return 'r4'
            if i == W - 1 or j == H - 1: return 'r1'
            return 'r3' if self.h('rc', i, j, key) < .8 else 'r2'
        if r['face'] == 'down': return 'r1'
        if j == 0: return 'r4'
        if j == H - 1: return 'r1'
        return 'r2' if i % 3 else 'r3'

P = Painter(PAL)
PARTS = {}
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
T = {"a": "aof_industry:block/rune_core", "particle": "aof_industry:block/rune_core"}
def box(part, lo, hi, mat, rot=None, glow=False, faces=None):
    PARTS.setdefault(part, []).append(dict(lo=list(lo), hi=list(hi), mat=mat, rot=rot, glow=glow, faces=faces or {}))

# -- floor --------------------------------------------------------------------------------------------------------------------
box('core_flagstone', (0, 0, 0), (16, 16, 16), 'flag', faces={'down': 'rstone'})
# -- the centre block (rune_core asleep, rune_core_lit awake: its glyphs glow) and a corner pylon (the same) ---------------------
def centre(c, lit):
    carved = 'carved_lit' if lit else 'carved'
    box(c, (0.5, 0, 0.5), (15.5, 2.5, 15.5), 'rstone')
    box(c, (1.5, 2.5, 1.5), (14.5, 3.5, 14.5), 'brass')
    box(c, (2.5, 3.5, 2.5), (13.5, 11, 13.5), carved, glow=lit, faces={'up': 'rstone', 'down': 'rstone'})
    for x, z in ((1.5, 1.5), (12.5, 1.5), (1.5, 12.5), (12.5, 12.5)): box(c, (x, 3.5, z), (x + 2, 11, z + 2), 'rstone')   # buttresses
    for x, z in ((1.2, 1.2), (12.8, 1.2), (1.2, 12.8), (12.8, 12.8)): box(c, (x, 6, z), (x + 2, 7, z + 2), 'brass')       # their bands
    box(c, (1.5, 11, 1.5), (14.5, 13, 14.5), 'rstone')
    box(c, (2.5, 13, 2.5), (13.5, 14, 13.5), 'brass')
    box(c, (4.5, 14, 4.5), (11.5, 14.5, 11.5), 'rsteel')
    for k in range(8):                                                       # eight brass prongs curling up and in
        a = math.radians(k * 45 + 22.5); x, z = 8 + 5.2 * math.cos(a), 8 + 5.2 * math.sin(a); x2, z2 = 8 + 4.2 * math.cos(a), 8 + 4.2 * math.sin(a)
        box(c, (x - .5, 14, z - .5), (x + .5, 16.5, z + .5), 'brass')
        box(c, (x2 - .5, 16.5, z2 - .5), (x2 + .5, 18, z2 + .5), 'brass')
centre('rune_core', False); centre('rune_core_lit', True)
def pylon(p, lit):
    box(p, (2, 0, 2), (14, 3, 14), 'rstone')
    box(p, (4, 3, 4), (12, 12, 12), 'carved_lit' if lit else 'carved', glow=lit, faces={'up': 'rstone', 'down': 'rstone'})
    for y in (4.5, 9.5): box(p, (3.6, y, 3.6), (12.4, y + 1.2, 12.4), 'brass')
    box(p, (3, 12, 3), (13, 13.5, 13), 'rstone')
    box(p, (5, 13.5, 5), (11, 14, 11), 'brass')
    for x, z, dx, dz in ((3.5, 3.5, 1, 1), (11.5, 3.5, -1, 1), (3.5, 11.5, 1, -1), (11.5, 11.5, -1, -1)):
        box(p, (x, 13.5, z), (x + 1, 17, z + 1), 'brass')
        box(p, (x + dx * .6, 17, z + dz * .6), (x + 1 + dx * .6, 18.5, z + 1 + dz * .6), 'brass')
pylon('core_pylon', False); pylon('core_pylon_lit', True)
# -- crystals (a long octahedron from stepped boxes, turned 45 degrees) --------------------------------------------------------
def crystal(part, s):
    for (w, y0, y1) in ((2.0, -9, -7), (4.0, -7, -4.5), (5.6, -4.5, 2.5), (4.0, 2.5, 5.5), (2.0, 5.5, 8.5)):
        box(part, (8 - w * s / 2, 8 + y0 * s, 8 - w * s / 2), (8 + w * s / 2, 8 + y1 * s, 8 + w * s / 2), 'crys', glow=True,
            rot={"origin": [8, 8, 8], "axis": "y", "angle": 45})
crystal('core_crystal', 1.25)
crystal('core_crystal_small', 0.62)
crystal('core_shard', 0.36)
# -- the pylon gems: a Rough gem is a raw lump of three uneven pieces; Cut, Polished and Radiant are the long octahedron, cut finer
for (lo, hi) in (((5.8, 4.6, 5.8), (10.0, 10.2, 10.0)), ((7.0, 10.2, 6.4), (9.8, 12.4, 9.0)), ((4.3, 5.2, 7.2), (5.8, 8.6, 9.8)),
                 ((10.0, 4.8, 6.4), (11.3, 7.4, 8.8)), ((6.2, 3.6, 6.6), (9.0, 4.6, 9.4))):
    box('core_gem_rough', lo, hi, 'gem_ro', glow=True, rot={"origin": [8, 8, 8], "axis": "y", "angle": 22.5})
def gemcut(part, mat, s, tiers):
    for (w, y0, y1) in tiers:
        box(part, (8 - w * s / 2, 8 + y0 * s, 8 - w * s / 2), (8 + w * s / 2, 8 + y1 * s, 8 + w * s / 2), mat, glow=True,
            rot={"origin": [8, 8, 8], "axis": "y", "angle": 45})
OCTA = ((2.0, -9, -7), (4.0, -7, -4.5), (5.6, -4.5, 2.5), (4.0, 2.5, 5.5), (2.0, 5.5, 8.5))
gemcut('core_gem_cut', 'gem_cu', 0.62, OCTA)
gemcut('core_gem_polished', 'gem_po', 0.66, ((1.2, -10, -8.5),) + OCTA + ((1.2, 8.5, 10),))                # finer: longer points
gemcut('core_gem_radiant', 'gem_rd', 0.72, ((1.2, -10, -8.5),) + OCTA + ((1.2, 8.5, 10),))
# a long obelisk crystal (option C): a tall hexagonal-ish column with pointed ends
for (w, y0, y1) in ((1.6, -26, -22), (3.4, -22, -18), (5.2, -18, 16), (3.4, 16, 21), (1.6, 21, 25)):
    box('core_obelisk', (8 - w / 2, 8 + y0, 8 - w / 2), (8 + w / 2, 8 + y1, 8 + w / 2), 'crys', glow=True, rot={"origin": [8, 8, 8], "axis": "y", "angle": 45})
# a rune tablet (option C): a carved stone plate lit on both faces, Runesteel edges
box('core_tablet', (5, 3.5, 7.5), (11, 12.5, 8.5), 'carved_lit', glow=True, faces={'up': 'rsteel', 'down': 'rsteel', 'east': 'rsteel', 'west': 'rsteel'})
# a petal segment (option B): a brass strip with a lit rune channel on its inner face, hinged at its bottom (y 8)
# a petal segment (option B): a broad brass leaf-plate with a lit rune channel down its inner face, hinged at its bottom (y 8);
# three make a petal, the last one narrower so the petal tapers
box('core_petal', (5, 8, 7.4), (11, 15, 8.2), 'brass')
box('core_petal', (7.2, 8.6, 8.2), (8.8, 14.4, 8.5), 'carved_lit', glow=True)
box('core_petal_tip', (6, 8, 7.4), (10, 13, 8.2), 'brass')
box('core_petal_tip', (7.4, 8.6, 8.2), (8.6, 12, 8.5), 'carved_lit', glow=True)
# -- the three glyph rings: 16 tiles each, tangent to the circle; radii 11, 17 and 23 px from the centre -------------------------
def ring(part, R, lit, Wd=2.0, Ht=1.4):
    """16 tiles round a circle, each as long as the chord between its neighbours (plus a hair, so they meet), 2 px across and
    1 thick; every other tile is a glyph stone, the rest Runesteel links, so the ring reads as one band with a rhythm."""
    L = 2 * R * math.sin(math.radians(11.25)) + 0.4
    for k in range(16):
        th = k * 22.5
        cx, cz = 8 + R * math.cos(math.radians(th)), 8 + R * math.sin(math.radians(th))
        d = ((th + 90 + 90) % 180) - 90                                           # the tangent's direction, folded to -90..90
        if abs(d) <= 45: a, b, ang = L / 2, Wd / 2, -d                                 # a tile along x, turned (Minecraft: +angle turns x toward -z)
        else: a, b, ang = Wd / 2, L / 2, -(d - 90 if d > 0 else d + 90)                # a tile along z, turned
        phi = -ang
        mat = ('carved_lit' if lit else 'carved') if k % 2 == 0 else 'rsteel'
        box(part, (cx - a, 8 - Ht / 2, cz - b), (cx + a, 8 + Ht / 2, cz + b), mat, glow=lit and k % 2 == 0,
            rot={"origin": [round(cx, 3), 8, round(cz, 3)], "axis": "y", "angle": -phi} if phi else None)
for n, (R, Wd) in enumerate(((12, 2.0), (18, 2.4), (24, 3.0))):
    ring(f'core_ring_{n}', R, False, Wd); ring(f'core_ring_{n}_lit', R, True, Wd)
# -- the Wisp Lantern ---------------------------------------------------------------------------------------------------------
def lantern(part, y):
    box(part, (4.5, y, 4.5), (11.5, y + 1, 11.5), 'rsteel')                    # base plate
    box(part, (5, y + 1, 5), (11, y + 8, 11), 'glass', faces={'up': 'brass', 'down': 'brass'})
    for x, z in ((4.5, 4.5), (10.5, 4.5), (4.5, 10.5), (10.5, 10.5)): box(part, (x, y + 1, z), (x + 1, y + 8, z + 1), 'brass')   # posts
    box(part, (4.5, y + 8, 4.5), (11.5, y + 9, 11.5), 'rcap')                  # cap, stepped
    box(part, (5.5, y + 9, 5.5), (10.5, y + 10, 10.5), 'rcap')
    box(part, (7, y + 10, 7), (9, y + 10.5, 9), 'brass')                       # finial ring the handle or chain hooks on
box('wisp', (7, 7, 7), (9, 9, 9), 'wisp', glow=True)
box('wisp', (7.5, 6.5, 7.5), (8.5, 9.5, 8.5), 'wisp', glow=True)
box('wisp', (6.5, 7.5, 7.5), (9.5, 8.5, 8.5), 'wisp', glow=True)
box('wisp', (7.5, 7.5, 6.5), (8.5, 8.5, 9.5), 'wisp', glow=True)
lantern('wisp_lantern', 0)
lantern('wisp_lantern_hanging', 2)
box('wisp_lantern', (6, 10, 7.75), (6.5, 12.5, 8.25), 'brass')               # the standing lantern's handle: a thin brass arch over the cap
box('wisp_lantern', (9.5, 10, 7.75), (10, 12.5, 8.25), 'brass')
box('wisp_lantern', (6, 12.5, 7.75), (10, 13, 8.25), 'brass')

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
    P.pack(); P.image().save(A + '/textures/block/rune_core.png')
    CHAIN = [{"from": [6.5, 12.5, 8], "to": [9.5, 16, 8], "rotation": {"origin": [8, 8, 8], "axis": "y", "angle": 45}, "shade": False,
              "faces": {"north": {"uv": [0, 0, 3, 3.5], "texture": "#chain"}, "south": {"uv": [0, 0, 3, 3.5], "texture": "#chain"}}},
             {"from": [8, 12.5, 6.5], "to": [8, 16, 9.5], "rotation": {"origin": [8, 8, 8], "axis": "y", "angle": 45}, "shade": False,
              "faces": {"west": {"uv": [3, 0, 6, 3.5], "texture": "#chain"}, "east": {"uv": [3, 0, 6, 3.5], "texture": "#chain"}}}]
    SKIP = {'core_obelisk', 'core_tablet', 'core_petal', 'core_petal_tip', 'core_crystal_small'} if '--game' in sys.argv else set()
    for part, els in PARTS.items():
        if part in SKIP: continue
        extra = CHAIN if part == 'wisp_lantern_hanging' else []
        json.dump({"parent": "minecraft:block/block", "textures": dict(T, **({"chain": "minecraft:block/chain"} if extra else {})), "render_type": "minecraft:translucent" if 'lantern' in part else "minecraft:cutout",
                   "elements": [element(part, i, e) for i, e in enumerate(els)] + extra}, open(f"{MB}/{part}.json", "w"))
    print("atlas", P.size, {k: len(v) for k, v in PARTS.items()})

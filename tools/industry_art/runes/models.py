"""The Rune Table and the Rune Pedestal, painted face by face by the shared workshop painter on rune_table.png. The spec's colours
for the rune side: deep green-black engraved stone, brass, violet light, Runesteel.
  table     a stepped plinth of dark engraved stone, a carved column with a glyph on each side, a wide top slab with a brass rim and a
            Runesteel plate in the middle where the centre item lies
  ring      the stone ring of eight glyph tiles that rests on the slab and lifts and turns in the ceremony (drawn by the renderer)
  ring_lit  the same ring with its glyphs lit
  pedestal  a carved stone post with a glyph, a capstone with a brass ring; the ingredient floats above it
    python3 models.py <assets/aof_industry>"""
import json, math, os, sys, importlib.util
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../assembler_medieval')
sp = importlib.util.spec_from_file_location('wpal', H + '/../assembler_medieval/textures.py'); WP = importlib.util.module_from_spec(sp); sp.loader.exec_module(WP)
import body

PAL = dict(WP.PAL)
PAL.update({'s1': '141A19', 's2': '1C2422', 's3': '25302D', 's4': '2F3C38', 's5': '3D4C47',      # deep green-black stone
            'v1': '3E2C66', 'v2': '6A4AA8', 'v3': '9A72E0', 'v4': 'E2D0FF',                     # violet: carved, dim, lit, core
            'r1': '1E2524', 'r2': '3A4644', 'r3': '5E6E6B', 'r4': '9AB0AA'})                    # Runesteel

GLYPH = ["..#..", ".#.#.", "#.#.#", ".#.#.", "..#.."]       # the rune carved on the column, pedestals and ring tiles (ours)

class Painter(body.Painter):
    def image(self):
        from PIL import Image
        im = Image.new("RGBA", (self.size, self.size))
        for k in self.order:
            r = self.req[k]; x0, y0 = self.pos[k]; W, Hh = max(1, math.ceil(r['w'])), max(1, math.ceil(r['h']))
            for j in range(Hh):
                for i in range(W):
                    c = getattr(self, 'm_' + r['mat'])(r, i, j, W, Hh, k)
                    im.putpixel((x0 + i, y0 + j), tuple(int(self.pal[c][n:n + 2], 16) for n in (0, 2, 4)) + (255,))
        return im

    def m_rstone(self, r, i, j, W, H, key):
        """Dressed dark stone: courses 4 high, a lit top edge and a dark lower one on each block, fine pale veins."""
        u, v = self.world(r, i, j); top = r['face'] in ('up', 'down')
        a, b = (u, v) if not top else (u, v)
        course = math.floor(b / 4); cu = (a + (course % 2) * 3) % 6; cv = b % 4
        n = self.h('rs', u, v, key)
        if not top:
            if cv < 1 or cu < 1: return 's1'
            if cv >= 3: return 's5' if n < .6 else 's4'
        else:
            if (u % 8) < 1 or (v % 8) < 1: return 's1'
        if n < .05: return 's5'
        if n > .93: return 's2'
        return 's3' if self.h('blk', course, math.floor((a + (course % 2) * 3) / 6)) < .5 else 's4'

    def _glyph(self, i, j, W, H, on, off):
        if W < 5 or H < 5:                                                          # too small for the rune: a cut line along it
            mid_i, mid_j = (W - 1) / 2, (H - 1) / 2
            along = W >= H
            if (along and abs(j - mid_j) < .6 and 0 < i < W - 1) or (not along and abs(i - mid_i) < .6 and 0 < j < H - 1): return on
            return off
        gx, gy = (W - 5) // 2, (H - 5) // 2
        if 0 <= i - gx < 5 and 0 <= j - gy < 5 and GLYPH[j - gy][i - gx] == '#': return on
        return off

    def m_carved(self, r, i, j, W, H, key):
        """Smooth dark stone with the glyph cut into it (dim violet), a raised frame."""
        if (i in (0, W - 1) or j in (0, H - 1)) and min(W, H) >= 3: return 's5' if (j == 0 or i == 0) else 's1'
        g = self._glyph(i, j, W, H, 'v1', None)
        return g or ('s4' if self.h('c', i, j, key) < .1 else 's3')

    def m_carved_lit(self, r, i, j, W, H, key):
        if (i in (0, W - 1) or j in (0, H - 1)) and min(W, H) >= 3: return 's5' if (j == 0 or i == 0) else 's1'
        g = self._glyph(i, j, W, H, 'v3', None)
        if g: return 'v4' if (i + j) % 3 == 0 else 'v3'
        return 's3'

    def m_rsteel(self, r, i, j, W, H, key):
        """The Runesteel plate: a lit bevel, an engraved ring, a dim violet centre mark."""
        if j == 0 or i == 0: return 'r4'
        if j == H - 1 or i == W - 1: return 'r1'
        if abs(i - (W - 1) / 2) < 1 and abs(j - (H - 1) / 2) < 1: return 'v3'     # the violet mark the centre item lies on
        return 'r3' if (i + j) < (W + H) / 2 else 'r2'

P = Painter(PAL)
PARTS = {}
FACES = ('north', 'south', 'east', 'west', 'up', 'down')
T = {"a": "aof_industry:block/rune_table", "particle": "aof_industry:block/rune_table"}
def box(part, lo, hi, mat, rot=None, glow=False, faces=None):
    PARTS.setdefault(part, []).append(dict(lo=list(lo), hi=list(hi), mat=mat, rot=rot, glow=glow, faces=faces or {}))

# -- the table ------------------------------------------------------------------------------------------------------------------
box('table', (0.5, 0, 0.5), (15.5, 2, 15.5), 'rstone')
box('table', (2, 2, 2), (14, 3.5, 14), 'rstone')
box('table', (3.5, 3.5, 3.5), (12.5, 9.5, 12.5), 'carved', faces={'up': 'rstone', 'down': 'rstone'})
box('table', (2, 9.5, 2), (14, 10.5, 14), 'rstone')
box('table', (0.5, 10.5, 0.5), (15.5, 13, 15.5), 'rstone')
for lo, hi in (((0.2, 12.2, 0.2), (15.8, 12.8, 1)), ((0.2, 12.2, 15), (15.8, 12.8, 15.8)), ((0.2, 12.2, 1), (1, 12.8, 15)), ((15, 12.2, 1), (15.8, 12.8, 15))):
    box('table', lo, hi, 'brass')                                               # brass rim round the slab
for x, z in ((0.8, 0.8), (14.2, 0.8), (0.8, 14.2), (14.2, 14.2)): box('table', (x, 2, z), (x + 1, 2.6, z + 1), 'brass')   # bolts
box('table', (5, 13, 5), (11, 13.4, 11), 'rsteel')                              # the plate the centre item lies on
# -- the ring of glyph tiles (eight: four square on, four turned 45 degrees) ------------------------------------------------------
for part, mat in (('ring', 'carved'), ('ring_lit', 'carved_lit')):
    for lo, hi in (((6.5, 13, 1.5), (9.5, 14, 3.5)), ((6.5, 13, 12.5), (9.5, 14, 14.5)), ((1.5, 13, 6.5), (3.5, 14, 9.5)), ((12.5, 13, 6.5), (14.5, 14, 9.5))):
        box(part, lo, hi, mat, glow=part == 'ring_lit')
        box(part, lo, hi, mat, glow=part == 'ring_lit', rot={"origin": [8, 13.5, 8], "axis": "y", "angle": 45})
# -- the pedestal --------------------------------------------------------------------------------------------------------------
box('pedestal', (3, 0, 3), (13, 2, 13), 'rstone')
box('pedestal', (4.5, 2, 4.5), (11.5, 3, 11.5), 'rstone')
box('pedestal', (5.5, 3, 5.5), (10.5, 10, 10.5), 'carved', faces={'up': 'rstone', 'down': 'rstone'})
box('pedestal', (4, 10, 4), (12, 12, 12), 'rstone')
box('pedestal', (4.5, 12, 4.5), (11.5, 12.6, 11.5), 'brass')
box('pedestal', (6, 12.6, 6), (10, 13, 10), 'rsteel')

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
    P.pack(); P.image().save(A + '/textures/block/rune_table.png')
    for part, els in PARTS.items():
        name = 'rune_pedestal' if part == 'pedestal' else f'rune_table{"" if part == "table" else "_" + part}'
        json.dump({"parent": "minecraft:block/block", "textures": T, "render_type": "minecraft:cutout",
                   "elements": [element(part, i, e) for i, e in enumerate(els)]}, open(f"{MB}/{name}.json", "w"))
    print("atlas", P.size, {k: len(v) for k, v in PARTS.items()})

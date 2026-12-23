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
        """Dressed dark stone, studied from vanilla's deepslate bricks and tiles (owner, 23 Dec: more depth and texture): bricks 8
        long and 4 high in offset courses (slabs 8 x 8 on top), a dark mortar line, a lit top and left edge, a shadowed right end,
        mottled faces in two-pixel clusters, now and then a chip or a crack."""
        u, v = self.world(r, i, j); top = r['face'] in ('up', 'down')
        if top:
            row = math.floor(v / 8); off = (row % 2) * 4; cu = (u + off) % 8; cv = v % 8
            brick = (row, math.floor((u + off) / 8)); hi_edge = cu < 2 or cv < 2; lo_edge = cu >= 7 or cv >= 7
            if cu < 1 or cv < 1: return 's1'
        else:
            course = math.floor(v / 4); off = (course % 2) * 4; cu = (u + off) % 8; cv = v % 4
            brick = (course, math.floor((u + off) / 8)); hi_edge = cv >= 3 or cu < 2; lo_edge = cu >= 7 or cv < 2 and cu >= 6
            if cv < 1 or cu < 1: return 's1'
        n = self.h('rs', math.floor(u), math.floor(v), key); m = self.h('rm', math.floor(u / 2), math.floor(v), brick)
        if self.h('chip', brick) < .35 and self.h('cp', math.floor(u), math.floor(v), brick) < .07: return 's1'   # a chip or crack
        base = 's3' if self.h('blk', brick) < .5 else 's4'
        if hi_edge: return 's5' if n < .7 else 's4'
        if lo_edge: return 's2'
        if m < .22: return 's2' if base == 's3' else 's3'
        if m > .84: return 's4' if base == 's3' else 's5'
        return base

    def _engrave(self, i, j, W, H, cut, lit, key):
        """A smooth dressed slab with a two-pixel bevel and fine mottling, and a mark cut into it: the cut is dark (violet when
        lit), with a pale lip just below and right of each stroke where the light catches the edge."""
        if min(W, H) >= 3 and (i in (0, W - 1) or j in (0, H - 1)): return 's5' if (j == 0 or i == 0) else 's1'
        if cut(i, j): return ('v4' if (i + j) % 3 == 0 else 'v3') if lit else 'v1'
        if cut(i - 1, j) or cut(i, j - 1): return 'v1' if lit else 's4'
        if min(W, H) >= 7 and (i in (1, W - 2) or j in (1, H - 2)): return 's4' if (j == 1 or i == 1) else 's2'
        n = self.h('cv', i // 2, j, key); m = self.h('cs', i, j, key)        # grain in two-pixel streaks, like polished deepslate
        if m < .05: return 's5' if self.h('sp', i, j, key) < .5 else 's1'    # specks and pits
        return 's2' if n < .24 else ('s3' if n < .62 else ('s4' if n < .93 else 's5'))

    def _rune(self, W, H):
        if W < 5 or H < 5:
            mid_i, mid_j = (W - 1) / 2, (H - 1) / 2; along = W >= H
            return lambda i, j: (along and abs(j - mid_j) < .6 and 1 < i < W - 2) or (not along and abs(i - mid_i) < .6 and 1 < j < H - 2)
        gx, gy = (W - 5) // 2, (H - 5) // 2
        return lambda i, j: 0 <= i - gx < 5 and 0 <= j - gy < 5 and GLYPH[j - gy][i - gx] == '#'

    def _glyph(self, i, j, W, H, on, off):
        return on if self._rune(W, H)(i, j) else off

    def m_carved(self, r, i, j, W, H, key):
        """Smooth dark stone with the glyph cut into it (dim violet), a raised bevelled frame."""
        return self._engrave(i, j, W, H, self._rune(W, H), False, key)

    def m_carved_lit(self, r, i, j, W, H, key):
        return self._engrave(i, j, W, H, self._rune(W, H), True, key)

    def m_rsteel(self, r, i, j, W, H, key):
        """Runesteel: a lit bevel and a dark one, a soft sheen running across in diagonal bands, fine dark flecks; on a plate big
        enough, the dim violet mark the centre item lies on."""
        if j == 0 or i == 0: return 'r4'
        if j == H - 1 or i == W - 1: return 'r1'
        if W >= 4 and H >= 4 and abs(i - (W - 1) / 2) < 1 and abs(j - (H - 1) / 2) < 1 and r['face'] == 'up': return 'v3'
        if self.h('rf', i, j, key) < .08: return 'r1'
        band = ((i + j) // 2) % 4
        return 'r4' if band == 0 and self.h('rb', i, j, key) < .5 else ('r3' if band in (0, 1) else 'r2')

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

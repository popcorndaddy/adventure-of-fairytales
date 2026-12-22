"""The Assembler's body texture (owner, 22 Dec: the workshop colours looked "flat and un detailed ... like an unfinished block";
"everything should have that same effort"). Every visible face of the still models gets its own patch of assembler_body.png,
painted at one pixel per model pixel (vanilla's density), so nothing is stretched and the detail lines up across faces:
  stone  dressed dark stone in courses (world-aligned, so the courses run on round the corners), a lit top edge and a shadowed
         lower edge on every block, darker joints, chips and speckle; flagstones on top faces
  wood   dark oak planks along the long side, grain streaks, butt joints and iron nail heads
  iron   black-iron plates with a lit top/left bevel, a shadowed bottom/right one, rivets and a little rust low down
  drum   the boiler: riveted black-iron plates with brass seams, soot under the cap, wrapped round the 16 staves
  band   the boiler's iron hoops, riveted
Colours are the workshop set (owner's pick, colour option A) from textures.py's PAL. Joints use a darker shade of the material,
never black (owner's rule on outlines)."""
import math

class Painter:
    def __init__(self, pal):
        self.pal = pal; self.req = {}; self.order = []

    # -- requests ------------------------------------------------------------------------------------------------------------
    def face(self, key, mat, face, lo, hi, u_range=None, v_range=None):
        """Ask for a patch for one face. lo/hi are the element's world corners (model pixels, before any shift). u_range/v_range
        override the painted world span (used by the drum's staves, which all share one wrapped picture)."""
        if key in self.req: return
        axes = {'north': (0, 1), 'south': (0, 1), 'east': (2, 1), 'west': (2, 1), 'up': (0, 2), 'down': (0, 2)}[face]
        w = hi[axes[0]] - lo[axes[0]]; h = hi[axes[1]] - lo[axes[1]]
        self.req[key] = dict(mat=mat, face=face, lo=lo, hi=hi, w=w, h=h, ur=u_range, vr=v_range)
        self.order.append(key)

    def shared(self, key, mat, w, h):
        """A patch shared by many faces (the drum, the hoops, the undersides)."""
        if key not in self.req:
            self.req[key] = dict(mat=mat, face='shared', lo=None, hi=None, w=w, h=h, ur=None, vr=None); self.order.append(key)

    # -- packing -------------------------------------------------------------------------------------------------------------
    def pack(self):
        items = sorted(self.order, key=lambda k: (-math.ceil(self.req[k]['h']), -math.ceil(self.req[k]['w']), repr(k)))
        for size in (64, 128, 256):
            x = y = row = 0; ok = True; pos = {}
            for k in items:
                W, H = max(1, math.ceil(self.req[k]['w'])), max(1, math.ceil(self.req[k]['h']))
                if x + W > size: x, y, row = 0, y + row + 1, 0
                if y + H > size or W > size: ok = False; break
                pos[k] = (x, y); x += W + 1; row = max(row, H)
            if ok: self.size = size; self.pos = pos; return size
        raise ValueError("atlas too big")

    def uv(self, key, sub=None):
        """The face's uv in Minecraft's 0..16 units; sub = (u0, v0, u1, v1) in patch pixels picks part of a shared patch."""
        x, y = self.pos[key]; r = self.req[key]; k = 16 / self.size
        u0, v0, u1, v1 = sub if sub else (0, 0, r['w'], r['h'])
        return [round((x + u0) * k, 4), round((y + v0) * k, 4), round((x + u1) * k, 4), round((y + v1) * k, 4)]

    # -- painting ------------------------------------------------------------------------------------------------------------
    def image(self):
        from PIL import Image
        im = Image.new("RGBA", (self.size, self.size))
        for k in self.order:
            r = self.req[k]; x0, y0 = self.pos[k]; W, H = max(1, math.ceil(r['w'])), max(1, math.ceil(r['h']))
            for j in range(H):
                for i in range(W):
                    c = getattr(self, 'm_' + r['mat'])(r, i, j, W, H, k)
                    im.putpixel((x0 + i, y0 + j), tuple(int(self.pal[c][n:n + 2], 16) for n in (0, 2, 4)) + (255,))
        return im

    @staticmethod
    def h(*a):
        """A steady 0..1 hash, so the picture is the same every run."""
        n = 2166136261
        for v in a:
            for ch in repr(v).encode(): n = ((n ^ ch) * 16777619) & 0xFFFFFFFF
        n ^= n >> 13; n = (n * 1274126177) & 0xFFFFFFFF; n ^= n >> 16
        return n / 0xFFFFFFFF

    def world(self, r, i, j):
        """World coordinates (u, v) of a patch pixel's centre: u runs along the face, v is world height (side faces) or
        world z (top and bottom faces)."""
        f, lo, hi = r['face'], r['lo'], r['hi']
        if f in ('north', 'south'): u = lo[0] + i + .5; v = hi[1] - j - .5
        elif f in ('east', 'west'): u = lo[2] + i + .5; v = hi[1] - j - .5
        else: u = lo[0] + i + .5; v = lo[2] + j + .5
        return u, v

    def m_stone(self, r, i, j, W, H, key):
        u, v = self.world(r, i, j); top = r['face'] in ('up', 'down')
        if top:   # flagstones 8 x 8, every other row shifted half a stone
            row = math.floor(v / 8); cu = (u + (row % 2) * 4) % 8; cv = v % 8; brick = (row, math.floor((u + (row % 2) * 4) / 8))
            bottom, left, topr, right = cv >= 7, cu < 1, cv < 1, cu >= 7
        else:     # courses 4 high, stones 8 long, bonded
            course = math.floor(v / 4); cu = (u + (course % 2) * 4 + (3 if r['face'] in ('east', 'west') else 0)) % 8
            cv = v % 4; brick = (course, math.floor((u + (course % 2) * 4) / 8), r['face'] in ('east', 'west'))
            bottom, topr, left, right = cv < 1, cv >= 3, cu < 1, cu >= 7
        n = self.h('s', u, v, key)
        if bottom or left: return 'A' if (bottom and left) or n < .55 else 'B'      # the joints: the darkest shade of the stone
        tone = 'D' if self.h('b', brick) < .55 else 'C'
        if self.h('chip', brick) < .18 and n < .25: return 'B'                     # a chipped stone
        if topr: return 'E' if n < .7 else 'D'                                     # lit top edge
        if right: return 'C' if tone == 'D' else 'B'                               # shadowed side
        if n < .06: return 'E' if tone == 'D' else 'D'                             # speckle
        if n > .95: return 'C' if tone == 'D' else 'B'
        if not top and j == H - 1 and H > 2: return 'B'                            # grounded lower edge
        return tone

    def m_wood(self, r, i, j, W, H, key):
        u, v = self.world(r, i, j); f = r['face']
        along_x = (r['hi'][0] - r['lo'][0]) >= (r['hi'][2] - r['lo'][2])
        if f in ('up', 'down'):
            a, b = (u, v) if along_x else (v, u)                                   # a along the planks, b across them
            plank = math.floor(b / 4); pb = b % 4; joint = (a + plank * 7) % 16
            if pb < 1: return 'K'                                                  # gap between planks
            if joint < 1: return 'K'                                               # butt joint
            if (1 <= joint < 2 or 14 <= joint < 15) and 1.5 <= pb < 2.5: return 'd' if self.h('n', plank, math.floor((a + plank * 7) / 16)) < .8 else 'M'
        else:
            a = u; b = v; plank = 0
            if j == H - 1 and H > 1: return 'K'
            if j == 0: return 'N' if self.h('t', a, key) < .7 else 'M'             # worn, lit top edge
        streak = self.h('g', plank, math.floor(b * 2), math.floor(a / (3 + 3 * self.h('l', plank, math.floor(b * 2)))))
        if streak < .18: return 'L'
        if streak > .9: return 'N'
        return 'M'

    def m_iron(self, r, i, j, W, H, key):
        n = self.h('i', i, j, key)
        if min(W, H) >= 5 or (min(W, H) >= 2 and max(W, H) >= 12):
            rivet = lambda x, y: x == i and y == j
            if min(W, H) >= 5:
                spots = [(1, 1), (W - 2, 1), (1, H - 2), (W - 2, H - 2)]
                if W >= 8: spots += [(x, 1) for x in range(5, W - 3, 4)] + [(x, H - 2) for x in range(5, W - 3, 4)]
                if H >= 8: spots += [(1, y) for y in range(5, H - 3, 4)] + [(W - 2, y) for y in range(5, H - 3, 4)]
            elif H > W: spots = [(W // 2, y) for y in range(2, H - 1, 5)]           # a strap: one row of rivets down its middle
            else: spots = [(x, H // 2) for x in range(2, W - 1, 5)]
            if any(rivet(*p) for p in spots): return 'e'
            if any(rivet(p[0] + 1, p[1] + 1) for p in spots) and n < .8: return 'b'   # the rivet's shadow
        if j == 0 or (i == 0 and W > 1): return 'e' if n < .85 or W < 3 else 'd'     # lit bevel
        if (j == H - 1 and H > 1) or (i == W - 1 and W > 2): return 'b'              # shadowed bevel
        if H >= 4 and j >= H - 3 and n < .07: return 'o'                            # rust low down
        line = i if H >= W else j                                                   # faint streaks along the plate's length
        s = self.h('st', line, key)
        if n < .04: return 'e'
        return 'd' if s < .3 else 'c'

    def m_under(self, r, i, j, W, H, key):
        return 'A' if self.h('u', i, j) < .5 else 'B'

    def m_drum(self, r, i, j, W, H, key):
        """The boiler, unrolled: W = the full way round, H = its height. Four plates round and two courses, brass seams, rivets
        either side of every seam, soot under the cap."""
        seam_x = [x for x in range(0, W, W // 4)]; seam_y = H // 2
        if j == seam_y or j == seam_y + 1: return 'w' if j == seam_y else 'v'
        if any(i == x for x in seam_x): return 'v'
        if any(i == (x - 1) % W for x in seam_x): return 'T'
        if j in (seam_y - 1, seam_y + 2) and i % 3 == 1: return 'U'                 # rivets either side of the brass seam
        if any(i == x + 1 for x in seam_x) and j % 4 == 2: return 'U'              # and down the plate joints
        if j < 2: return 'T'                                                        # soot under the cap
        px = i - max(x for x in seam_x if x <= i)
        if px in (3, 4): return 'R'                                                 # a sheen down each plate
        if j == H - 1: return 'T'
        return 'S'

    def m_band(self, r, i, j, W, H, key):
        if j == 0: return 'e'
        if j == H - 1 and H > 1: return 'b'
        return 'e' if i % 5 == 2 else ('b' if i % 5 == 3 else 'd')

    # -- more workshop materials (22 Dec, for the Transfer Arm and the blocks after it) --------------------------------------
    def m_brass(self, r, i, j, W, H, key):
        n = self.h('br', i, j, key)
        if j == 0 or (i == 0 and W > 2): return 'J' if n < .8 else 'I'               # polished edge
        if (j == H - 1 and H > 1) or (i == W - 1 and W > 2): return 'H'
        return 'J' if n < .08 else ('H' if n > .9 else 'I')

    def m_steel(self, r, i, j, W, H, key):
        along = i if W >= H else j                                                    # polished along its length
        if (j == 0 and H > 1) or (i == 0 and W > 1 and H > W): return 'Z'
        if (j == H - 1 and H > 1) or (i == W - 1 and W > 1 and H > W): return 'X'
        return 'Z' if self.h('sl', along // 3, key) < .2 else 'Y'

    def m_gauge(self, r, i, j, W, H, key):
        """A pressure gauge: brass rim, cream dial, a red needle."""
        if i in (0, W - 1) or j in (0, H - 1): return 'J' if j < H / 2 else 'H'   # brass rim
        if i == W - 2 and j == 1: return 'W'                                          # the needle's tip, up to the right
        if (i, j) == (W // 2, H // 2) or (W > 4 and (i, j) == (W // 2 + 1, H // 2 - 1)): return 'W'
        return 'V'

    def m_lens(self, r, i, j, W, H, key):
        """A violet glass eye in an iron rim (glows)."""
        if i in (0, W - 1) or j in (0, H - 1): return 'c'
        if i == 1 and j == 1: return 't'
        return 'r' if j < H / 2 else 'q'

    def m_tdrum(self, r, i, j, W, H, key):
        """The arm's turntable, unrolled: iron plates, a brass band round the top, rivets low down."""
        if j == 0: return 'J' if i % 4 else 'I'
        if j == H - 2 and i % 3 == 1: return 'e'
        if j == H - 1: return 'b'
        if i % (W // 4) == 0: return 'b'
        return 'd' if (i % (W // 4)) in (2, 3) else 'c'

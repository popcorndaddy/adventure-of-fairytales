"""The Beekeeper's Veil, 32x32 (redrawn from scratch, owner 28 Dec: the first one "looks low effort").

What a real beekeeper's veil is, and how each part is drawn here, seen from the front and a little above:
- a woven straw hat: a domed crown and a wide round brim. The straw is coiled braid, so the crown and the brim are drawn
  as rings of short stitches that follow their curve, in the colours of vanilla's wheat item (its own six shades).
  Light comes from the top left, as on vanilla items: the brim's top is lit, its front lip shows a thin shaded edge, the
  crown's right side falls into shade.
- a white cloth band round the crown's foot (vanilla white wool's shades), knotted on the left with two short tails.
- the veil: black netting hung from the brim all round, a tube that narrows a little to the shoulders. The front panel is
  a fine net, each thread a pixel, the holes see-through to the dark inside of the tube. Where the tube turns away at the
  sides the threads crowd together and darken. At the bottom a white cloth hem with a drawstring gathers it.
Edges are each material's own darkest shade, never black outlines.
    python3 veil_art.py <vanilla tex dir> [--write]   (preview: /tmp/dr/veil_preview.png)"""
import math, sys
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[3]
OUT = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/item/beekeepers_veil.png"
N = 32

def ramp(tex, name):
    im = Image.open(Path(tex) / name).convert("RGBA")
    return sorted({p[:3] for p in im.getdata() if p[3]}, key=sum)

def make(tex):
    straw = ramp(tex, "item/wheat.png")                 # 6 shades, darkest first
    wool = ramp(tex, "block/white_wool.png")
    cloth = [wool[2], wool[len(wool) // 3], wool[2 * len(wool) // 3], wool[-2]]
    out = Image.new("RGBA", (N, N)); px = out.load()
    put = lambda x, y, c, a=255: px.__setitem__((x, y), tuple(c) + (a,)) if 0 <= x < N and 0 <= y < N else None

    # ---- the veil: a tube hung from the brim's edge (y 15), 26 wide, narrowing to 20 at the hem
    cx = 15.5
    for y in range(15, 28):
        t = (y - 15) / 12
        half = 13.0 - 3.0 * t * t
        for x in range(N):
            u = (x - cx) / half                         # -1 at the left edge of the tube, 1 at the right
            if abs(u) > 1: continue
            side = abs(u) ** 2.5                        # the tube turning away from us
            # a diamond net, as veils are knotted: threads run both diagonals, three pixels apart
            thread = (x + y) % 3 == 0 or (x - y) % 3 == 0
            light = 58 + (8 if u < -0.15 else 0) - int(22 * side)
            if thread:
                put(x, y, (light, light - 1, light + 3))
            else:
                # through a hole: the dim inside of the tube, darker and denser where the net turns away
                a = 120 + int(110 * side)
                put(x, y, (24, 23, 27), a)
    # the hem: white cloth gathered by a drawstring, with a small bow at the front
    for x in range(N):
        u = (x - cx) / 10.0
        if abs(u) > 1: continue
        top = cloth[3] if u < -0.35 else cloth[2] if u < 0.45 else cloth[1]
        put(x, 28, top)
        put(x, 29, cloth[max(0, cloth.index(top) - 1)])
        if x % 3 == 1 and abs(u) < 0.95: put(x, 29, cloth[0])     # the gathers pulled by the string
    for x, y, c in ((14, 30, 1), (17, 30, 1), (15, 30, 2), (16, 30, 2), (13, 31, 0), (18, 31, 0)):
        put(x, y, cloth[c])

    # ---- the brim: a wide ellipse seen from a little above, coils as rings round it
    bx, by, ra, rb = 15.5, 13.5, 15.0, 3.4
    for y in range(9, 18):
        for x in range(N):
            d = math.sqrt(((x - bx) / ra) ** 2 + ((y - by) / rb) ** 2)
            if d > 1: continue
            ang = math.atan2((y - by) / rb, (x - bx) / ra)
            lit = 0.5 - 0.5 * math.cos(ang + 0.75)      # the far left of the brim catches the light
            k = 2.3 + 2.4 * lit
            if int(d * 5) != int(min(0.999, d + 0.09) * 5): k -= 0.9   # the seam between two coils of braid
            if (int((ang + math.pi) * 9) + int(d * 5)) % 2: k += 0.35   # the braid's stitches along a coil
            if d > 0.84 and y >= by: k = 1.2            # the front lip, edge-on, in shade
            put(x, y, straw[max(0, min(5, int(round(k))))])
    for x in range(N):                                   # under the lip, the brim's shadow on the net
        for y in range(15, 19):
            if px[x, y][3] and px[x, y][:3] in [tuple(c) for c in straw] and y + 1 < N and px[x, y + 1][3] and px[x, y + 1][:3] not in [tuple(c) for c in straw]:
                if px[x, y + 1][:3] not in [tuple(c) for c in cloth]: put(x, y + 1, (30, 29, 33))

    # ---- the crown: a round dome standing on the middle of the brim. Its foot is a smaller ellipse in the brim's plane,
    # so the band and the crown's bottom edge curve down toward us, and the brim's far half shows behind the crown
    kx, ka, top = 15.5, 7.5, 4.0
    foot_b = rb * ka / ra                                 # the foot ellipse's half height, in the brim's perspective
    def foot(x):                                          # the near edge of the crown's foot at column x
        dx = (x - kx) / ka
        return by + foot_b * math.sqrt(max(0.0, 1 - dx * dx))
    for x in range(N):
        dx = (x - kx) / ka
        if abs(dx) > 1: continue
        f = foot(x)
        h = (f - top) * math.sqrt(1 - dx * dx) ** 0.55   # the dome's outline: round shoulders
        for y in range(N):
            if y > f or y < f - h: continue
            dy = (y - (f - h)) / max(1.0, h)              # 0 at the top of the dome, 1 at its foot
            nz = math.sqrt(max(0.0, 1 - dx * dx))
            lit = max(0.0, 0.62 - 0.55 * dx - 0.35 * dy) * (0.55 + 0.45 * nz)
            k = 1.0 + 5.0 * lit
            row = int(y - (f - h))
            if row % 2 == 1: k -= 0.6                     # the seam between two coils, round the dome
            elif (x + row // 2) % 3 == 0: k += 0.35       # stitches along a coil
            if abs(dx) > 0.86 or y < f - h + 0.6: k = min(k, 2.2) if abs(dx) <= 0.86 else min(k, 1.4)
            put(x, y, straw[max(0, min(5, int(round(k))))])
        # the band: white cloth round the crown's foot, two pixels, lit on the left
        c = 3 if dx < -0.35 else 2 if dx < 0.45 else 1
        fy = int(round(f))
        if abs(dx) <= 0.95:
            put(x, fy - 2, cloth[c]); put(x, fy - 1, cloth[max(0, c - 1)])
            put(x, fy, straw[1])                          # the crown's shadow on the brim, just under the band
    # the band's knot and two short tails, hanging over the brim on the left
    k0 = int(round(foot(9)))
    for x, y, c in ((8, k0 - 3, 3), (7, k0 - 2, 3), (7, k0 - 1, 2), (6, k0, 2), (7, k0, 1), (6, k0 + 1, 1), (5, k0 + 1, 0)):
        put(x, y, cloth[c])
    return out

if __name__ == "__main__":
    v = make(sys.argv[1])
    big = v.resize((256, 256), Image.NEAREST)
    s = Image.new("RGBA", (470, 280), (139, 139, 139, 255))
    s.paste(big, (8, 12), big)
    for i, scale in enumerate((1, 2)):       # in game, a 32x32 item draws at 16 GUI pixels, 32 on a large GUI
        t = v.resize((16 * scale, 16 * scale), Image.BOX)
        s.paste(t, (290 + i * 60, 40), t)
    w = Image.open(Path(sys.argv[1]) / "item/leather_helmet.png").convert("RGBA").resize((32, 32), Image.NEAREST)
    s.paste(w, (290, 120), w)                # vanilla's helmet beside it, at the same size, for weight and outline
    t = v.resize((32, 32), Image.BOX); s.paste(t, (340, 120), t)
    Path("/tmp/dr").mkdir(exist_ok=True); s.save("/tmp/dr/veil_preview.png")
    if "--write" in sys.argv: v.save(OUT); print("wrote", OUT.name)

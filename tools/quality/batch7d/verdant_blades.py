"""The Thornfang Dagger and the Verdant Sickle at 32x32 (owner, 26 Dec: a larger texture is fine when it gets the item
right). Original designs in the style of the owner's references: each part is drawn as a shape, then shaded the way
vanilla shades its items, with light from the top left and outlines in a darker shade of the part's own material.

- Thornfang Dagger: a curved bright-green blade with small thorns along its spine and a pale sharp edge, a crossguard of
  two gold leaves (each with its vein) round a ring set with a green gem, a bark grip wound with a vine, and a gold
  pommel with a small gem.
- Verdant Sickle: a thick green crescent that runs out from a gold collar (with a gem and a small prong), sweeps up and
  hooks back to a point, its sharp inside edge pale and a bevel line along its back; the same vine-wound bark grip.
"""
import math
from PIL import Image, ImageDraw
RAMP = {
 'blade': [(18,52,22),(30,88,32),(48,130,44),(76,176,62),(118,214,86),(176,242,126),(232,255,204)],
 'gold':  [(70,44,16),(112,80,30),(152,112,40),(196,152,56),(228,192,86),(250,228,142)],
 'bark':  [(40,24,14),(62,38,22),(88,56,32),(116,78,44),(146,104,60)],
 'vine':  [(30,78,28),(50,118,42),(78,160,60)],
 'gem':   [(30,96,34),(70,176,64),(116,218,84),(180,246,124),(238,255,204)],
}
SS = 8
def mask(draw_fn):
    im = Image.new('L', (32*SS, 32*SS), 0); d = ImageDraw.Draw(im); draw_fn(d, SS)
    small = im.resize((32, 32), Image.BOX)
    return {(x, y) for y in range(32) for x in range(32) if small.getpixel((x, y)) >= 128}
def poly(pts): return lambda d, k: d.polygon([(x*k, y*k) for x, y in pts], fill=255)
def disc(cx, cy, r): return lambda d, k: d.ellipse([(cx-r)*k, (cy-r)*k, (cx+r)*k, (cy+r)*k], fill=255)
def thick(p, q, w):
    dx, dy = q[0]-p[0], q[1]-p[1]; L = math.hypot(dx, dy); nx, ny = -dy/L*w/2, dx/L*w/2
    return poly([(p[0]+nx, p[1]+ny), (q[0]+nx, q[1]+ny), (q[0]-nx, q[1]-ny), (p[0]-nx, p[1]-ny)])
SPINE = [(12.4, 17.6), (16.0, 14.4), (19.4, 11.8), (22.0, 8.4), (24.0, 4.8), (25.4, 1.6), (26.2, 0.2)]
EDGE  = [(26.2, 0.2), (27.6, 2.6), (27.8, 6.2), (26.4, 10.0), (23.8, 13.8), (20.6, 17.4), (17.0, 20.4)]
THORNS = [((17.6, 13.7), (15.8, 12.4), (18.4, 12.6)), ((20.6, 10.2), (19.2, 8.4), (21.6, 9.0)), ((23.0, 6.6), (22.0, 4.6), (24.0, 5.4))]
GEM = (12.6, 19.8)
def dagger():
    blade = mask(poly(SPINE + EDGE))
    thorns = set().union(*[mask(poly(list(t))) for t in THORNS])
    ring = mask(disc(*GEM, 3.3)); gem = mask(disc(*GEM, 2.1))
    leaf1 = mask(poly([(11.4, 16.8), (10.4, 14.6), (8.8, 13.2), (6.6, 12.8), (6.8, 15.0), (7.8, 17.0), (9.4, 18.6), (10.6, 19.2)]))
    leaf2 = mask(poly([(15.6, 22.2), (17.6, 23.0), (19.2, 24.6), (19.6, 26.8), (17.4, 26.6), (15.6, 25.6), (14.0, 24.2), (13.2, 23.0)]))
    grip = mask(thick((11.0, 22.0), (4.8, 28.0), 3.4))
    pommel = mask(disc(3.4, 29.2, 2.5)); pgem = mask(disc(3.2, 29.4, 1.1))
    layers = [('bark', grip), ('gold', pommel), ('gem', pgem), ('blade', blade | thorns), ('gold', leaf1 | leaf2 | ring), ('gem', gem)]
    own = {}
    for k, m in layers:
        for c in m: own[c] = k
    im = Image.new('RGBA', (32, 32), (0, 0, 0, 0)); p = im.load()
    same = lambda x, y, k: own.get((x, y)) == k
    for (x, y), k in own.items():
        ul = not same(x-1, y, k) or not same(x, y-1, k)
        dr = not same(x+1, y, k) or not same(x, y+1, k)
        ul2 = not same(x-2, y, k) or not same(x, y-2, k) or not same(x-1, y-1, k)
        if k == 'blade' and False: pass
        if k == 'blade':
            # across the blade: distance from the spine line, so the sharp edge carries the pale streak
            sx, sy = x + .5, y + .5
            de = min(math.hypot(sx - ex, sy - ey) for ex, ey in EDGE)
            i = 1 if dr else 2 if ul else 6 if de < 1.5 else 5 if de < 2.3 else 4 if de < 3.1 else 3 if de < 4.0 else 2
            if (x, y) in thorns and (x, y) not in blade: i = 2 if not ul else 1
            c = RAMP['blade'][i]
        elif k == 'gem':
            gx, gy = (GEM if (x, y) in gem else (3.2, 29.4))
            hl = (x + .5 - gx) + (y + .5 - gy) < -0.6
            c = RAMP['gem'][4 if hl and ul2 is False and ul else 3 if hl else 2 if not dr else 1]
        elif k == 'gold':
            bg_ul = (x-1, y) not in own or (x, y-1) not in own
            bg_dr = (x+1, y) not in own or (x, y+1) not in own
            vein = any(abs((x+.5-a)*(by-ay)-(y+.5-ay)*(bx-a))/math.hypot(bx-a, by-ay) < 0.55 and min(a,bx)-.5 <= x+.5 <= max(a,bx)+.5
                       for (a, ay), (bx, by) in (((10.2, 17.8), (7.2, 13.6)), ((14.4, 23.4), (18.8, 26.2))))
            i = 0 if bg_dr else 2 if bg_ul else 1 if dr else 5 if ul else 4 if ul2 else 3
            if vein and not bg_dr and not bg_ul and (x, y) not in ring: i = 2
            c = RAMP['gold'][i]
        else:
            # bark grip wound with a vine
            u = (x - y)
            vine = (x + y) % 4 == 0
            c = RAMP['vine'][0 if dr else 2 if ul else 1] if vine else RAMP['bark'][0 if dr else 4 if ul else 2]
        p[x, y] = c + (255,)
    return im
# The sickle's blade is a true arc: every point of it sits on one circle, so the crescent curves evenly. It starts at the
# collar (lower left), runs under and round the right side and over the top to a point, thinning smoothly as it goes.
ARC_C, ARC_R = (19.0, 11.2), 9.8
ARC_FROM, ARC_TO = 152.0, -104.0          # degrees, y down: from the collar, clockwise on screen to the point
def arc_at(px, py):
    """(q, f) for a point inside the blade: q 0 at the sharp inside edge to 1 at the back, f 0 at the collar to 1 at the tip."""
    dx, dy = px - ARC_C[0], py - ARC_C[1]
    d = math.hypot(dx, dy); a = math.degrees(math.atan2(dy, dx))
    k = (ARC_FROM - a) % 360                   # how far round from the collar end
    span = ARC_FROM - ARC_TO
    if k > span: return None
    f = k / span
    t = 1.0 + 5.4 * (1 - f) ** 0.85           # thickness, thinning evenly to the point
    q = (d - (ARC_R - t / 2)) / t
    return (q, f) if 0 <= q <= 1 else None
def arc_mask():
    return {(x, y) for y in range(32) for x in range(32)
            if sum(1 for sx in range(4) for sy in range(4) if arc_at(x + (sx + .5) / 4, y + (sy + .5) / 4)) >= 8}
COLLAR = (10.2, 16.4)
def sickle():
    blade = arc_mask()
    ring = mask(disc(*COLLAR, 3.0)); gem = mask(disc(*COLLAR, 1.6))
    prong = mask(poly([(8.6, 14.2), (7.8, 11.2), (10.4, 13.6)]))
    grip = mask(thick((8.8, 18.2), (3.4, 25.8), 3.6))
    cap = mask(disc(2.6, 27.6, 2.3))
    own = {}
    for k, m in (('bark', grip), ('gold', cap), ('blade', blade), ('gold', ring | prong), ('gem', gem)):
        for c in m: own[c] = k
    im = Image.new('RGBA', (32, 32), (0, 0, 0, 0)); p = im.load()
    same = lambda x, y, k: own.get((x, y)) == k
    for (x, y), k in own.items():
        ul = not same(x-1, y, k) or not same(x, y-1, k)
        dr = not same(x+1, y, k) or not same(x, y+1, k)
        ul2 = not same(x-2, y, k) or not same(x, y-2, k) or not same(x-1, y-1, k)
        bg_ul = (x-1, y) not in own or (x, y-1) not in own
        bg_dr = (x+1, y) not in own or (x, y+1) not in own
        if k == 'blade':
            r = arc_at(x + .5, y + .5) or ((0.0 if (x+.5-ARC_C[0])**2 + (y+.5-ARC_C[1])**2 < ARC_R**2 else 1.0), 1.0)
            f = r[0]                                 # 0 at the sharp inner edge, 1 at the back
            i = 6 if f < 0.18 else 5 if f < 0.34 else 4 if f < 0.56 else 2 if f < 0.66 else 3   # a bevel line runs along the back
            if (bg_dr or bg_ul) and f > 0.5: i = 1 if bg_dr else 2
            if (bg_dr or bg_ul) and f <= 0.5 and i < 5: i = 5
            c = RAMP['blade'][i]
        elif k == 'gem':
            hl = (x + .5 - COLLAR[0]) + (y + .5 - COLLAR[1]) < -0.4
            c = RAMP['gem'][3 if hl else 1 if dr else 2]
        elif k == 'gold':
            c = RAMP['gold'][0 if bg_dr else 2 if bg_ul else 1 if dr else 5 if ul else 4 if ul2 else 3]
        else:
            vine = (x + y) % 4 == 0
            c = RAMP['vine'][0 if dr else 2 if ul else 1] if vine else RAMP['bark'][0 if dr else 4 if ul else 2]
        p[x, y] = c + (255,)
    return im

def tidy(im):
    """Remove lone pixels that stick out of an edge (a pixel with at most one filled neighbour)."""
    p = im.load()
    for _ in range(2):
        drop = [(x, y) for y in range(32) for x in range(32) if p[x, y][3] and sum(1 for dx, dy in ((1,0),(-1,0),(0,1),(0,-1)) if 0 <= x+dx < 32 and 0 <= y+dy < 32 and p[x+dx, y+dy][3]) <= 1]
        for c in drop: p[c] = (0, 0, 0, 0)
    return im

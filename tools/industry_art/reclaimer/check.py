"""Checks the Reclaimer preview's geometry before anyone sees it (owner, 21 Dec 20:19 and 20:27): the item lies on the anvil
top, inside it; the resting hammer lies on its side wholly on the anvil top, clear of the item; every blow lands the head's
flat face on the item; the hammer never sinks into the anvil; what pops out lands clear of the block.   python3 check.py"""
import sys, math, os
H = os.path.dirname(os.path.abspath(__file__))
sys.argv = ['x', '/dev/null', '/tmp/vanilla/tex', '/tmp/x.gif']
src = open(H + '/anim.py').read().split("if __name__ == '__main__':")[0]
g = {'__file__': H + '/anim.py'}; exec(src, g)
TOP, PX, IX, IZ, ARM, HEAD, W = (g[k] for k in ('TOP', 'PX', 'IX', 'IZ', 'ARM', 'HEAD', 'W'))
X0, X1, Z0, Z1 = 3, 15, 3.5, 12.5                               # the anvil top (ReclaimMotion.X0..Z1)
bad = []
def ok(c, what):
    if not c: bad.append(what)
vs = g['voxels'](g['ITEM'], IX, TOP, IZ, PX, turn=g['TURN']); a = math.radians(g['TURN']); xs, zs = [], []
for e in vs:
    for x in (e['from'][0], e['to'][0]):
        for z in (e['from'][2], e['to'][2]):
            dx, dz = x - IX, z - IZ; xs.append(IX + dx * math.cos(a) + dz * math.sin(a)); zs.append(IZ - dx * math.sin(a) + dz * math.cos(a))
ok(min(xs) >= X0 and max(xs) <= X1 and min(zs) >= Z0 and max(zs) <= Z1, f"item off the anvil top: x {min(xs):.1f}..{max(xs):.1f} z {min(zs):.1f}..{max(zs):.1f}")
def hammer_box(f):
    """Every corner of head and handle, as drawn (zview turns standard: about z, x' = x cos - y sin; about x, y' = y cos - z sin)."""
    gx, gy, gz, sw, roll = g['hammer_pose'](f); pts = []
    hx = gx - ARM
    boxes = [((hx - W, gy - HEAD, gz - W), (hx + W, gy + HEAD, gz + W)), ((hx + W, gy - .5, gz - .5), (gx + .5, gy + .5, gz + .5))]
    for lo, hi in boxes:
        for x in (lo[0], hi[0]):
            for y in (lo[1], hi[1]):
                for z in (lo[2], hi[2]):
                    dx, dy, dz = x - gx, y - gy, z - gz
                    if abs(roll) > 0.01:
                        r = math.radians(roll); ty, tz = dy * math.cos(r) - dz * math.sin(r), dy * math.sin(r) + dz * math.cos(r)
                        k = math.radians(g['tilt'](roll))
                        pts.append((gx + dx * math.cos(k) - ty * math.sin(k), gy + dx * math.sin(k) + ty * math.cos(k), gz + tz))
                    else:
                        s = math.radians(sw); pts.append((gx + dx * math.cos(s) - dy * math.sin(s), gy + dx * math.sin(s) + dy * math.cos(s), z))
    return pts
rest = hammer_box(0)
ok(abs(min(p[1] for p in rest) - TOP) < 0.05, f"resting hammer not lying on the anvil (bottom {min(p[1] for p in rest):.2f})")
ok(all(X0 <= p[0] <= X1 and Z0 <= p[2] <= Z1 for p in rest), "resting hammer not wholly on the anvil top: x %.1f..%.1f z %.1f..%.1f" % (min(p[0] for p in rest), max(p[0] for p in rest), min(p[2] for p in rest), max(p[2] for p in rest)))
ok(min(p[2] for p in rest) > max(zs), "resting hammer overlaps the item")
for c in (g['TAP1'], g['TAP2'], g['BREAK']):
    head = hammer_box(c)[:8]
    lo = min(p[1] for p in head); hx0, hx1 = min(p[0] for p in head), max(p[0] for p in head)
    ok(abs(lo - (TOP + PX)) < 0.06, f"blow at {c} misses the item's top: face at {lo:.2f}")
    ok(hx0 < IX < hx1, f"blow at {c} not over the item")
    ok(abs(max(p[1] for p in head) - min(p[1] for p in head) - 2 * HEAD) < 0.1, f"blow at {c}: head not upright (face not flat on it)")
for f in range(0, int(g['END']) + 1):
    for x, y, z in hammer_box(f):
        if X0 <= x <= X1 and Z0 <= z <= Z1: ok(y >= TOP - 0.06, f"hammer into the anvil at frame {f:.1f} (y {y:.2f})")
for n, dx, dz in g['DROPS']: x, z = IX + dx, IZ + dz; ok(not (-1 <= x <= 17 and -1 <= z <= 17), f"{n} lands on the block at {x:.0f},{z:.0f}")
for dx, dz, k in g['ORBS']: x, z = IX + dx, IZ + dz; ok(not (-1 <= x <= 17 and -1 <= z <= 17), f"orb lands on the block at {x:.0f},{z:.0f}")
bad = list(dict.fromkeys(bad))
print("all checks passed" if not bad else "\n".join(bad[:12])); sys.exit(1 if bad else 0)

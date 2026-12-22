"""Checks the Reclaimer preview's geometry before anyone sees it (owner, 21 Dec 20:19: "check your work"): the item lies on
the anvil and inside its top; the resting hammer stands on the anvil, clear of the item; every blow lands the flat face on
the item; the hammer never sinks into the anvil; what pops out lands clear of the block.   python3 check.py"""
import sys, math, importlib.util, os
H = os.path.dirname(os.path.abspath(__file__))
sys.argv = ['x', '/dev/null', '/home/claude/refstudy/minecraft-assets/assets/minecraft/textures', '/tmp/x.gif']
src = open(H + '/anim.py').read().split("if __name__ == '__main__':")[0]
g = {'__file__': H + '/anim.py'}; exec(src, g)
TOP, PX, ITEM_Z, ARM, HEAD = g['TOP'], g['PX'], g['ITEM_Z'], g['ARM'], g['HEAD']
bad = []
def ok(c, what):
    if not c: bad.append(what)
# the item, as drawn (voxels turned 22.5 degrees about its centre)
vs = g['voxels'](g['ITEM'], 8, TOP, ITEM_Z, PX, turn=22.5)
a = math.radians(22.5); xs, zs = [], []
for e in vs:
    for x in (e['from'][0], e['to'][0]):
        for z in (e['from'][2], e['to'][2]):
            dx, dz = x - 8, z - ITEM_Z
            xs.append(8 + dx * math.cos(a) + dz * math.sin(a)); zs.append(ITEM_Z - dx * math.sin(a) + dz * math.cos(a))
ok(min(xs) >= 0.5 and max(xs) <= 15.5 and min(zs) >= 2 and max(zs) <= 14, f"item off the anvil top: x {min(xs):.1f}..{max(xs):.1f} z {min(zs):.1f}..{max(zs):.1f}")
ok(all(abs(e['from'][1] - TOP) < 1e-6 for e in vs), "item not lying on the anvil")
def head(f):
    x, y, z, ang, roll = g["hammer_pose"](f); t = -math.radians(ang)     # as drawn: a negative swing lifts the head
    if abs(roll) > 0.01:                                                  # rolling on the handle: the head swings out sideways
        r = math.radians(roll); pts = []
        for dx in (-1.6, 1.6):
            for dy in (-HEAD, HEAD):
                for dz in (-ARM - 1.6, -ARM + 1.6): pts.append((y + dx * math.sin(r) + dy * math.cos(r), z + dz))
        return pts
    pts = []
    for dy in (-HEAD, HEAD):
        for dz in (-ARM - 1.6, -ARM + 1.6):                       # head corners relative to the grip, before turning
            # negative angle raises the head up and over toward the grip
            ry = dy * math.cos(t) - dz * math.sin(t); rz = dy * math.sin(t) + dz * math.cos(t)
            pts.append((y + ry, z + rz))
    return pts
rest = head(0); ys = [p[0] for p in rest]; zz = [p[1] for p in rest]
ok(abs(min(ys) - TOP) < 0.05, f"resting hammer not lying on the anvil (bottom {min(ys):.2f})")
ok(g["hammer_pose"](0)[4] == 90, "resting hammer should lie on its side")
ok(min(zz) > max(zs) and max(zz) <= 14.5, f"resting hammer overlaps the item or hangs off: head z {min(zz):.1f}..{max(zz):.1f}, item to {max(zs):.1f}")
for c in (30, 41, 58):
    p = head(c); lo = min(q[0] for q in p); z0, z1 = min(q[1] for q in p), max(q[1] for q in p)
    ok(abs(lo - (TOP + PX)) < 0.06, f"blow at {c} misses the item's top: face at {lo:.2f}")
    ok(z0 < ITEM_Z < z1, f"blow at {c} not over the item")
for f10 in range(0, 900):
    f = f10 / 10; p = head(f)
    for y, z in p:
        if 2 <= z <= 14: ok(y >= TOP - 0.06, f"hammer into the anvil at frame {f:.1f} (y {y:.2f})")
for i, (n, dx, dz) in enumerate(g['DROPS']):
    x, z = 8 + dx, ITEM_Z + dz; ok(not (-1 <= x <= 17 and -1 <= z <= 17), f"{n} lands on the block at {x:.0f},{z:.0f}")
for dx, dz, k in g['ORBS']:
    x, z = 8 + dx, ITEM_Z + dz; ok(not (-1 <= x <= 17 and -1 <= z <= 17), f"orb lands on the block at {x:.0f},{z:.0f}")
bad = list(dict.fromkeys(bad))
print("all checks passed" if not bad else "\n".join(bad[:15]))
sys.exit(1 if bad else 0)

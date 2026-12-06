"""The Drowned Cathedral, broken.

The old cathedral plan is rebuilt in bleached limestone, white quartz and verdigris copper, then broken the way the
sea broke it: the crossing has fallen in, the nave has slid nose-down into a crack in the seabed and leans to one
side, and the choir and apse tip the other way. Sand has drifted in through the west door and banked up the nave;
the spire lies on the sand; coral and kelp have taken the roofs."""
import math, numpy as np
from blocks import ID
from townhouse import V
import cathedral, deepkit as dk, fixups
from hilltown import Town

PAD = 10


def build(seed=13):
    src = cathedral.generate(seed)
    g0 = src.g; X0, Y0, Z0 = g0.shape
    r = src.rnd
    GY0, CZ, N0, N1, T0, T1, AW = 8, 32, 14, 78, 54, 66, 11
    # strip the old seabed and its plants: only the building rotates
    strip = {ID[k] for k in ('sand', 'gravel', 'kelp', 'kelp_top', 'seagrass', 'pickle', 'f_tube', 'f_brain', 'f_horn', 'lichen', 'c_tube', 'c_brain', 'c_horn', 'c_fire')}
    body = (g0 > 0) & ~np.isin(g0, list(strip))
    # ---- new palette: bleached stone, white quartz, green copper roofs
    pale = [V('minecraft:calcite')] * 5 + [V('minecraft:polished_diorite')] * 2 + [V('minecraft:diorite'), 'sb', 'sb', V('minecraft:mossy_stone_bricks')]
    pale = [ID[p] for p in pale]
    copper = [ID[k] for k in ('cu_o', 'cu_o', 'cu_ob', 'cu_w', V('minecraft:oxidized_cut_copper'))]
    floor = [ID[V('minecraft:polished_diorite')], ID[V('minecraft:smooth_quartz')]]
    g = g0.copy(); g[~body] = 0
    xs, ys, zs = np.nonzero(body)
    for k in range(len(xs)):
        x, y, z = xs[k], ys[k], zs[k]; v = g[x, y, z]
        if v == ID['ds_b']: g[x, y, z] = pale[(x * 7 + y * 13 + z * 3 + r.randrange(4)) % len(pale)]
        elif v == ID['ds_cb']: g[x, y, z] = ID[V('minecraft:cracked_stone_bricks')]
        elif v == ID['ds_t']:
            if y > GY0 + 13: g[x, y, z] = copper[(x + z + r.randrange(3)) % len(copper)]
            elif y <= GY0: g[x, y, z] = floor[(x + z) % 2]
            else: g[x, y, z] = ID['calcite']
        elif v == ID['ds_p']: g[x, y, z] = ID['qz_p'] if y > GY0 else floor[(x + z) % 2]
        elif v == ID['ds_c']: g[x, y, z] = ID['qz_c']
    # ---- pad the grid so the broken halves can sink and tilt
    X, Y, Z = X0 + 8, Y0 + PAD, Z0
    G = np.zeros((X, Y, Z), np.uint16); G[4:4 + X0, PAD:PAD + Y0, :] = g
    GY = GY0 + PAD; nx0, nx1, tx0, tx1 = N0 + 4, N1 + 4, T0 + 4, T1 + 4
    out = np.zeros_like(G)
    xx = np.arange(X)[:, None, None] * np.ones((1, Y, Z), int)
    nave = xx < tx0 - 1
    choir = xx > tx1 + 1
    cross = ~nave & ~choir
    # the nave: nose down 8 degrees round the crossing, then leaning 5 degrees toward the north
    tmp = np.zeros_like(G)
    dk.rotate_part(G, nave, (tx0 - 1, GY, CZ), 'z', 11, tmp)
    dk.rotate_part(tmp, tmp > 0, (tx0 - 1, GY, CZ), 'x', -5, out)
    # the choir and apse: tipped 6 degrees the other way and settled 2 blocks
    tmp = np.zeros_like(G)
    dk.rotate_part(G, choir, (tx1 + 1, GY, CZ), 'x', 6, tmp)
    tmp2 = np.zeros_like(G); tmp2[:, :-2, :] = tmp[:, 2:, :]
    m = tmp2 > 0; out[m] = tmp2[m]
    # the crossing: the crypt and the floor stay, everything above has come down in a heap
    keep = cross & ((np.arange(Y)[None, :, None] <= GY + 2) * np.ones((X, 1, 1), bool))
    out[keep & (G > 0)] = G[keep & (G > 0)]
    fallen = G[cross & (np.arange(Y)[None, :, None] > GY + 2)]
    fallen = fallen[fallen > 0]
    w = Town(X, Y, Z, seed); w.g = out; w.GY = GY
    for _ in range(int(len(fallen) * .45)):
        x = r.gauss((tx0 + tx1) / 2, 6); z = r.gauss(CZ, 8)
        x, z = int(min(X - 1, max(0, x))), int(min(Z - 1, max(0, z)))
        y = GY + 1
        while y < Y - 1 and out[x, y, z]: y += 1
        if y < GY + 9: out[x, y, z] = fallen[r.randrange(len(fallen))]
    # ---- the seabed: a crack under the crossing, a hollow where the nave went down, sand banked against the walls
    def sink(x):
        if x < tx0 - 1: return int(round((tx0 - 1 - x) * math.tan(math.radians(11)) * .9))
        return 0
    ph = [r.uniform(0, 6.28) for _ in range(4)]
    for x in range(X):
        for z in range(Z):
            h = GY - 1 + int(round(1.2 * dk.noise2(x, z, ph))) - sink(x)
            crack = abs(x - (tx0 + tx1) / 2 - 3 * math.sin(z * .2)) < 2.5 - abs(z - CZ) * .05
            if crack: h = PAD - 6
            for y in range(0, h + 1):
                if out[x, y, z] == 0: out[x, y, z] = ID['sand'] if y >= h - 1 else ID['gravel']
    # sand drifts in through the west door: banks up the nave toward the west end and heaps against the outside walls
    solid = (out > 0)
    for x in range(X):
        for z in range(Z):
            col = out[x, :, z]
            if x < tx0 - 1:
                drift = int(max(0, 5 - (x - nx0) * .12 + 1.2 * math.sin(z * .4 + x * .1)))
                ys_ = np.nonzero(col)[0]
                if not len(ys_): continue
                # find the floor inside: the lowest air run above solid
                for y in range(1, Y - 1):
                    if col[y] == 0 and col[y - 1] != 0:
                        for k in range(drift):
                            if y + k < Y and out[x, y + k, z] == 0: out[x, y + k, z] = ID['sand']
                        break
    # ---- the spire: the old needle broke off and lies across the sand north of the nave (already in the plan);
    # add a ring of broken bell and statue pieces by the west door
    w.chests = []
    w.spawns = []
    # chests and spawners: find them in the result and give them back their tables
    for (x, y, z) in zip(*np.nonzero(out == ID['chest'])):
        w.chests.append((int(x), int(y), int(z), 'altar' if x > tx1 else 'crypt'))
    for (x, y, z) in zip(*np.nonzero(out == ID['spawner'])):
        w.spawns.append((int(x), int(y), int(z), 'minecraft:drowned'))
    def floor_at(x, z, ylo=2):
        """the lowest spot inside where something can sit: open water over something solid"""
        for y in range(ylo, Y - 2):
            v = out[x, y - 1, z]
            if out[x, y, z] == 0 and out[x, y + 1, z] == 0 and v not in (0, ID['airx']) and fixups.solid(out, x, y - 1, z): return y
        return None
    def place(x, z, table, search=3):
        for d in range(search + 1):
            for (a, b) in ((0, 0), (d, 0), (-d, 0), (0, d), (0, -d), (d, d), (-d, -d)):
                y = floor_at(x + a, z + b)
                if y: out[x + a, y, z + b] = ID['chest']; w.chests.append((x + a, y, z + b, table)); return (x + a, y, z + b)
    place(nx0 + 4, CZ + 4, 'reliquary')                           # a reliquary half-buried in the drift by the west door
    place(tx1 + 8, CZ - 8, 'vestry'); place(tx1 + 8, CZ + 8, 'vestry')   # the vestries either side of the choir
    place(nx0 - 4, CZ - AW + 2, 'belfry')                         # under the broken bell tower
    for (x, z) in ((nx0 + 14, CZ - 5), (nx0 + 30, CZ + 5)):       # fallen candle stands and urns down the nave
        y = floor_at(x, z)
        if y: out[x, y, z] = ID['pot_deco']
    # the drowned of the cathedral: Father Aldous still at his altar, and his congregation
    ay = floor_at(nx1 + 3, CZ)
    if ay: w.spawns.append((nx1 + 3, ay, CZ, 'drowned_priest'))
    for (x, z) in ((nx0 + 10, CZ - 3), (nx0 + 22, CZ + 3), (tx1 + 5, CZ)):
        y = floor_at(x, z)
        if y: w.spawns.append((x, y, z, 'minecraft:drowned'))
    # ---- the sea takes it back
    w.meta = {}
    dk.overgrow(w, density=.07, kelp_p=.025, pickle_p=.02, encrust=.018)
    w.sea = True; w.fixes = fixups.all_fixes(w)
    for _ in range(4): w.spawns.append((r.randint(10, X - 10), GY + 10, r.randint(5, Z - 5), 'glow_squid'))
    w.spawns.append((tx1 + 10, GY + 4, CZ, 'axolotl'))
    return w


if __name__ == '__main__':
    import sys, rq
    w = build(); g = w.g
    print(g.shape, len(w.chests), w.chests, len(w.spawns))
    np.save('/home/claude/structures/drowned.npy', g)
    if 'see' in sys.argv:
        X, Y, Z = g.shape
        rq.see(g, '/tmp/drowned.jpg', True, views=[((X / 2, 24, -62), (X / 2, 20, Z / 2)), ((X + 30, 40, Z + 40), (X / 2, 18, Z / 2)), ((-25, 30, Z / 2 - 6), (X / 2, 18, Z / 2))])

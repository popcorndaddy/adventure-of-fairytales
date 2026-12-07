"""Passes every structure gets before export: corpses become Realm RPG skeletons, loose floating bits are removed, and
every covered spot a mob could spawn in the dark gets a light."""
import numpy as np
from scipy import ndimage
from blocks import ID, BYID

def _names(*ns): return [ID[n] for n in ns if n in ID]
SKELS = {'land': ['skel_slain', 'skel_pierced', 'skel_explorer', 'skel_dusty', 'skel_headless', 'skel_shot', 'skel_duelist'],
         'mossy': ['skel_mossy', 'skel_vines', 'skel_webbed', 'skel_slain'],
         'sea': ['skel_swimmer', 'skel_mossy'], 'snow': ['skel_winter'], 'sand': ['skel_quicksand', 'skel_dusty'], 'dragon': ['skel_dburnt', 'skel_burnt', 'skel_slain']}

def corpses(g, meta, style, rnd):
    """Armor-stand remains and loose skull decorations become proper skeletons."""
    kept = []
    for s in meta['spawns']:
        if s[3] in ('remains_stand', 'skel_stand'):
            x, y, z = map(int, s[:3])
            if 0 <= x < g.shape[0] and 0 <= y < g.shape[1] and 0 <= z < g.shape[2] and g[x, y, z] in (0, ID['airx']):
                g[x, y, z] = ID[rnd.choice(SKELS[style])]
            continue
        kept.append(s)
    meta['spawns'] = kept
    sk = np.argwhere(g == ID['skull'])
    for (x, y, z) in sk:
        if rnd.random() < .7: g[x, y, z] = ID[rnd.choice(SKELS[style])]

def opaque_mask(g):
    from export import FULL_NON
    see = set(_names(*FULL_NON)) | set(_names('airx', 'water', 'glass', 'glass_lb', 'window', 'sg_blue', 'sg_purple', 'sg_cyan', 'sg_red', 'sg_magenta', 'sg_pink', 'sg_white', 'leaf_oak', 'leaf_az', 'leaf_fl', 'leaf_jg', 'cherry_leaf', 'bars'))
    see.add(0)
    return ~np.isin(g, list(see))

def cleanup(g, keep_min=40):
    """Remove small pieces not attached to anything (26-connected), so nothing hangs in the air."""
    solid = (g > 0) & (g != ID['airx']) & (g != ID['water'])
    lab, n = ndimage.label(solid, structure=np.ones((3, 3, 3)))
    if n == 0: return 0
    sizes = ndimage.sum(solid, lab, range(1, n + 1))
    grounded = set(np.unique(lab[:, :2, :])) - {0}
    removed = 0
    for i, sz in enumerate(sizes, 1):
        if i not in grounded and sz < keep_min:
            m = lab == i; removed += int(m.sum()); g[m] = 0
    return removed

def light(g, mode='land', radius=12, rounds=14):
    """Light every covered, standable spot. mode 'land': hanging lanterns (or floor lanterns), 'sea': sea lanterns set into the floor."""
    op = opaque_mask(g)
    empty = np.isin(g, [0, ID['airx']] + ([ID['water']] if mode == 'sea' else []))
    cover = np.zeros(g.shape, bool); cover[:, :-1, :] = np.flip(np.logical_or.accumulate(np.flip(op[:, 1:, :], 1), 1), 1)
    floor = np.zeros(g.shape, bool); floor[:, 1:, :] = op[:, :-1, :]
    head = np.zeros(g.shape, bool); head[:, :-1, :] = empty[:, 1:, :]
    spawnable = empty & head & floor & cover
    if mode != 'sea': spawnable &= g != ID['water']
    glow = np.array([BYID[i][3] if i in BYID else False for i in range(max(BYID) + 1)])
    src = glow[g]
    passable = ~op
    def spread(s):
        return ndimage.binary_dilation(s, iterations=radius, mask=passable | s)
    lit = spread(src); added = 0
    for _ in range(rounds):
        todo = spawnable & ~lit
        if not todo.any(): break
        pts = np.argwhere(todo)
        bins = {}
        for (x, y, z) in pts:
            k = (x // 9, y // 5, z // 9)
            if k not in bins: bins[k] = (x, y, z)
        new = np.zeros(g.shape, bool)
        for (x, y, z) in bins.values():
            if mode == 'sea':
                g[x, y - 1, z] = ID['sea_lantern']; new[x, y - 1, z] = True
            else:
                yy = y
                while yy + 1 < g.shape[1] and not op[x, yy + 1, z] and yy - y < 6: yy += 1
                if yy + 1 < g.shape[1] and op[x, yy + 1, z] and yy - y >= 2: g[x, yy, z] = ID['lantern']; new[x, yy, z] = True     # hanging from the ceiling
                else:                                   # on the floor: against a wall, never in a doorway, walk or one-wide passage
                    X, Y, Z = g.shape; spot = None
                    for (a, b) in sorted(((a, b) for a in range(-2, 3) for b in range(-2, 3)), key=lambda t: abs(t[0]) + abs(t[1])):
                        px, pz = x + a, z + b
                        if not (1 <= px < X - 1 and 1 <= pz < Z - 1) or not spawnable[px, y, pz]: continue
                        ex, wz_ = op[px + 1, y, pz] or not empty[px + 1, y, pz], op[px - 1, y, pz] or not empty[px - 1, y, pz]
                        nz, sz = op[px, y, pz + 1] or not empty[px, y, pz + 1], op[px, y, pz - 1] or not empty[px, y, pz - 1]
                        if (ex and wz_) or (nz and sz): continue                           # a passage
                        if not (op[px + 1, y, pz] or op[px - 1, y, pz] or op[px, y, pz + 1] or op[px, y, pz - 1]): continue
                        if any(not op[px + c, y + 1, pz + d] and op[px + c, y + 2, pz + d] and empty[px + c, y, pz + d] and op[px + c, y - 1, pz + d]
                               and ((op[px + c + 1, y, pz + d] and op[px + c - 1, y, pz + d]) or (op[px + c, y, pz + d + 1] and op[px + c, y, pz + d - 1]))
                               for c, d in ((1, 0), (-1, 0), (0, 1), (0, -1))): continue   # right in front of a doorway
                        spot = (px, pz); break
                    if spot: g[spot[0], y, spot[1]] = ID['lantern']; new[spot[0], y, spot[1]] = True
                    else: new[x, y, z] = True           # leave it dim rather than block the way
            added += 1
        lit |= spread(new)
    return added

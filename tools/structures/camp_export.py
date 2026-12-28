import json, numpy as np
import export as ex
OUT = '/home/claude/aof_buddies/res/data/aof_buddies/structures/camps/'
animals = {'horse_brown', 'horse_white', 'horse_black', 'cow', 'sheep'}
jobs = [('knight', 1, 'knight_camp_1', 'knight_camp', None, ['orders']), ('knight', 2, 'knight_camp_2', 'knight_camp', {'horse_brown', 'sheep'}, ['orders']),
        ('knight', 1, 'knight_camp_3', 'knight_camp', set(), ['orders']), ('abandoned', 1, 'abandoned_camp', 'abandoned_camp', None, ['last_entry']),
        ('deserter', 1, 'deserter_camp', 'deserter_camp', None, ['ledger'])]
for (k, src, name, prefix, keep, books) in jobs:
    import camps as _c
    _w = _c.generate(k, seed=src); g = _w.g; meta = {'chests': _w.chests, 'spawns': [list(s) for s in _w.spawns]}
    first = True
    for s_ in meta['spawns']:
        if s_[3] == 'knight': s_[3] = 'aof_buddies:errant_knight' if first else 'aof_buddies:sworn_knight'; first = False
        elif s_[3] == 'deserter': s_[3] = 'aof_buddies:deserter'
    if keep is not None: meta['spawns'] = [s for s in meta['spawns'] if s[3] not in animals or s[3] in keep]
    top = int(np.nonzero(g.any(axis=(0, 2)))[0].max()) + 1
    print(name, ex.export(g[:, :top, :], meta, OUT + name + '.nbt', prefix=prefix, ground=4, books=books, light='land', corpse='land'), [s[3] for s in meta['spawns']])

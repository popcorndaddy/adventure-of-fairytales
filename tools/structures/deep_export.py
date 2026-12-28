"""Export the rebuilt sea ruins and camps: Pearlhollow (tide_village), the broken Drowned Cathedral, Vel'Mara on its
trench (great_city), and the five camps."""
import numpy as np, os, sys
import export as ex
OUT = '/home/claude/aof_buddies/res/data/aof_buddies/structures/'

def go(w, path, prefix, ground, books, fill='minecraft:air', light='land', corpse='land'):
    g = w.g; t = int(np.nonzero(g.any(axis=(0, 2)))[0].max()) + 1
    ex.META = dict(getattr(w, 'meta', {}))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    print(os.path.basename(path), ex.export(g[:, :t, :], {'chests': w.chests, 'spawns': [list(s) for s in w.spawns]}, path, prefix=prefix, ground=ground,
                                            books=books, fill=fill, light=light, corpse=corpse), g[:, :t, :].shape)

which = sys.argv[1:] or ['reef', 'drowned', 'velmara', 'camps']
if 'reef' in which:
    import reef; w = reef.build(); go(w, OUT + 'velmara/tide_village.nbt', 'pearlhollow', w.GY, ['charter'], fill='minecraft:water', light='sea', corpse='sea')
if 'drowned' in which:
    import drowned; w = drowned.build(); go(w, OUT + 'velmara/drowned_cathedral.nbt', 'drowned_cathedral', w.GY, ['vigil'], fill='minecraft:water', light='sea', corpse='sea')
if 'velmara' in which:
    import velmara; w = velmara.build(); go(w, OUT + 'velmara/great_city.nbt', 'velmara', w.GY, ['annals'], fill='minecraft:water', light='sea', corpse='sea')
if 'camps' in which:
    import camps2
    jobs = [('tourney', 'knight_camp_1', 'tourney_camp', ['tourney']), ('fort', 'knight_camp_2', 'road_fort', ['orders']),
            ('stream', 'knight_camp_3', 'stream_camp', ['orders']), ('siege', 'abandoned_camp', 'siege_camp', ['last_entry']),
            ('hideout', 'deserter_camp', 'deserter_hideout', ['ledger'])]
    for (k, name, prefix, books) in jobs:
        w = camps2.ALL[k]()
        first = True
        w.spawns = [list(s) for s in w.spawns]
        for s in w.spawns:
            if s[3] == 'knight': s[3] = 'aof_buddies:errant_knight' if first else 'aof_buddies:sworn_knight'; first = False
            elif s[3] == 'deserter': s[3] = 'aof_buddies:deserter'
        w.spawns = [tuple(s) for s in w.spawns]
        go(w, OUT + 'camps/' + name + '.nbt', prefix, w.GY, books, corpse='mossy' if k == 'siege' else 'land')

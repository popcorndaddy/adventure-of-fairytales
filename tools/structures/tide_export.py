import json, numpy as np, os
import export as ex, tide
OUT = '/home/claude/aof_buddies/res/data/aof_buddies/structures/velmara/'; os.makedirs(OUT, exist_ok=True)
w = tide.generate(); g = w.g; t = int(np.nonzero(g.any(axis=(0, 2)))[0].max()) + 1
print(ex.export(g[:, :t, :], {'chests': w.chests, 'spawns': w.spawns}, OUT + 'tide_village.nbt', prefix='tide', ground=3, books=['charter'], fill='minecraft:water', light='sea', corpse='sea'), g[:, :t, :].shape)

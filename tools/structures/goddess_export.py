import numpy as np, json, os
import export as ex, goddess2
OUT = '/home/claude/aof_buddies/res/data/aof_buddies/structures/'
w = goddess2.generate(); g = w.g; t = int(np.nonzero(g.any(axis=(0, 2)))[0].max()) + 1
print(ex.export(g[:, :t, :], {'chests': w.chests, 'spawns': w.spawns}, OUT + 'butterfly_goddess.nbt', prefix='goddess', ground=4, light='land'), g[:, :t, :].shape)

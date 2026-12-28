import numpy as np, os
import export as ex, city
OUT = '/home/claude/aof_buddies/res/data/aof_buddies/structures/velmara/'
w = city.generate(); g = w.g; t = int(np.nonzero(g.any(axis=(0, 2)))[0].max()) + 1
print(ex.export(g[:, :t, :], {'chests': w.chests, 'spawns': w.spawns}, OUT + 'great_city.nbt', prefix='velmara', ground=6, books=['annals'], fill='minecraft:water', light='sea', corpse='sea'), g[:, :t, :].shape)

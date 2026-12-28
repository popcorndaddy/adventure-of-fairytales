import json, numpy as np, os
import export as ex, cathedral
OUT = '/home/claude/aof_buddies/res/data/aof_buddies/structures/velmara/'
w = cathedral.generate(); g = w.g; t = int(np.nonzero(g.any(axis=(0, 2)))[0].max()) + 1
print(ex.export(g[:, :t, :], {'chests': w.chests, 'spawns': w.spawns}, OUT + 'drowned_cathedral.nbt', prefix='cathedral', ground=8, books=['vigil'], fill='minecraft:water', light='sea', corpse='sea'), g[:, :t, :].shape)

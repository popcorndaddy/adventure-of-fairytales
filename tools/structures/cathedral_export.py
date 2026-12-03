import json, numpy as np, os
import export as ex, cathedral
ex.BOOKS['vigil'] = ex.lore_book('The Last Vigil', [
    "The water came up the steps during evening prayer. We barred the doors. It did not matter. It came through the windows.",
    "Father Aldous would not leave the altar. He said the bells would call the city back up. They ring still. I can hear them from the crypt.",
    "The dead below do not rest. They walk the crypt in the dark water, guarding what the Bishop hid. Leave it be, whoever you are."])
OUT = '/home/claude/aof_buddies/res/data/aof_buddies/structures/velmara/'
w = cathedral.generate(); g = w.g; t = int(np.nonzero(g.any(axis=(0, 2)))[0].max()) + 1
print(ex.export(g[:, :t, :], {'chests': w.chests, 'spawns': w.spawns}, OUT + 'drowned_cathedral.nbt', prefix='cathedral', ground=8, books=['vigil'], fill='minecraft:water', light='sea', corpse='sea'), g[:, :t, :].shape)

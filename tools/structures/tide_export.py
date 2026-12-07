import json, numpy as np, os
import export as ex, tide
ex.BOOKS['charter'] = ex.lore_book('The Tide Charter', [
    "When the Crown broke, the sea took the low cities. Those who stayed built domes and learned to live beneath the water. This is the Charter of the Tide.",
    "Keep the conduit lit, for it lets the swimmers breathe. Close every door behind you, for the sea is patient. Share the catch.",
    "Below us, past the trench, lies Vel'Mara, the drowned capital. Its bells still ring at low tide. We do not go there."])
OUT = '/home/claude/aof_buddies/res/data/aof_buddies/structures/velmara/'; os.makedirs(OUT, exist_ok=True)
w = tide.generate(); g = w.g; t = int(np.nonzero(g.any(axis=(0, 2)))[0].max()) + 1
print(ex.export(g[:, :t, :], {'chests': w.chests, 'spawns': w.spawns}, OUT + 'tide_village.nbt', prefix='tide', ground=3, books=['charter'], fill='minecraft:water', light='sea', corpse='sea'), g[:, :t, :].shape)

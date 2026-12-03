import numpy as np, os
import export as ex, city
ex.BOOKS['annals'] = ex.lore_book("The Annals of Vel'Mara", [
    "Vel'Mara was the first city and the last to fall. Its people raised domes of glass before the sea rose, and bound the tides with the conduits.",
    "When the Crown broke, the great conduits failed one by one. The outer quarters drowned in a single night. The King sealed the palace and waited.",
    "He is waiting still, they say, on the gold throne under the glass. The guardians at the gates were carved in his likeness. They do not sleep either."])
OUT = '/home/claude/aof_buddies/res/data/aof_buddies/structures/velmara/'
w = city.generate(); g = w.g; t = int(np.nonzero(g.any(axis=(0, 2)))[0].max()) + 1
print(ex.export(g[:, :t, :], {'chests': w.chests, 'spawns': w.spawns}, OUT + 'great_city.nbt', prefix='velmara', ground=6, books=['annals'], fill='minecraft:water', light='sea', corpse='sea'), g[:, :t, :].shape)

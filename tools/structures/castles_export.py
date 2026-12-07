import numpy as np, json, os, sys, math
from scipy.ndimage import binary_dilation
import export as ex, hilltown as citadel, populate
from blocks import ID
OUT = '/home/claude/aof_buddies/res/data/aof_buddies/structures/castles/'; os.makedirs(OUT, exist_ok=True)
ex.BOOKS['chronicle'] = ex.lore_book('Castle Chronicle', [
    "The garrison keeps the road and the King's peace, such as it is. The walls were raised in the old days, when the Crown still meant something.",
    "Travellers are welcome at the gate. Knights in the yard will pay for honest work, and some will ride with you if your coin is good.",
    "Mind the deserters in the hills. They wear the King's colours still, but they answer to no one now."])
TERR = {ID[k] for k in ('dirt', 'grass', 'path', 'rock', 'rock2', 'tuff2', 'cobble2', 'stone', 'tall_grass', 'flower_y', 'flower_r', 'fern', 'flower_w', 'flower_p') if k in ID}
tables = set()
for name in (sys.argv[1:] or citadel.ALL):
    w = citadel.ALL[name](); g = w.g
    X, Y, Z = g.shape; cx, cz, R = w.hillinfo
    body = np.isin(g, list(TERR), invert=True) & (g > 0) & (g != ID['airx'])
    foot = binary_dilation(body.any(axis=1), iterations=4)
    xx, zz = np.meshgrid(np.arange(X), np.arange(Z), indexing='ij')
    foot |= np.hypot(xx - cx, zz - cz) < R * .98
    for x in range(X):
        for z in range(Z):
            if not foot[x, z]: g[x, :, z] = 0
    g[g == ID['airx']] = 0 if name == 'kingsreach' and False else g[g == ID['airx']]
    t = int(np.nonzero(g.any(axis=(0, 2)))[0].max()) + 1
    ex.META = dict(w.meta)
    print(name, ex.export(g[:, :t, :], {'chests': w.chests, 'spawns': w.spawns}, OUT + name + '.nbt', prefix='castle', ground=0, books=['chronicle'], light='land', corpse='mossy' if name == 'thornwatch' else 'land'), (X, t, Z))
    tables |= {c[3] for c in w.chests}
print(sorted(tables))

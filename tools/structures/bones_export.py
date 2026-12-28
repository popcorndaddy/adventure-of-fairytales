import json, numpy as np, math
from scipy.ndimage import binary_dilation
import export as ex
from blocks import ID
import bones, titan, sys
OUT = '/home/claude/aof_buddies/res/data/aof_buddies/structures/bones/'
import os; os.makedirs(OUT, exist_ok=True)
KIND = sys.argv[1] if len(sys.argv) > 1 else 'dragon'
w = (bones if KIND == 'dragon' else titan).generate(); g0 = w.g.copy(); meta = {'chests': w.chests, 'spawns': w.spawns}
CX, CZ, RX, RZ = (46, 42, 40, 34) if KIND == 'dragon' else (56, 50, 48, 40)
X, Y, Z = g0.shape; GY = 6
TERR = {ID[k] for k in ('dirt', 'grass', 'podzol', 'cdirt', 'moss', 'gravel', 'tall_grass', 'fern', 'flower_y', 'flower_p', 'dead_bush')}
# keep terrain only in the hollow and around the bones; elsewhere the world's own ground shows
body = np.isin(g0, list(TERR), invert=True) & (g0 > 0)
foot = binary_dilation(body.any(axis=1), iterations=5)
xx, zz = np.meshgrid(np.arange(X), np.arange(Z), indexing='ij')
foot |= np.hypot((xx - CX) / RX, (zz - CZ) / RZ) < .9
for x in range(X):
    for z in range(Z):
        if not foot[x, z]:
            col = g0[x, :, z]; col[np.isin(col, list(TERR))] = 0
def swap(g, table):
    g = g.copy()
    for a, b in table.items():
        m = g == ID[a]
        if callable(b): 
            for p in zip(*np.nonzero(m)):
                c = b(); g[p] = ID[c] if c else 0
        else: g[m] = ID[b] if b else 0
    return g
import random; R = random.Random(5)
variants = {
  f'{KIND}_meadow': g0,
  f'{KIND}_desert': swap(g0, {'grass': lambda: R.choice(['sand'] * 4 + ['cdirt']), 'podzol': 'sand', 'moss': 'sand', 'dirt': 'sand', 'tall_grass': lambda: 'dead_bush' if R.random() < .15 else None,
                              'fern': None, 'flower_y': None, 'flower_p': None, 'shroom_brown': None, 'vine': None, 'roof_moss': None, 'bone': lambda: 'bone' if R.random() < .8 else 'calcite'}),
  f'{KIND}_snowy': swap(g0, {'grass': 'snow_block', 'podzol': 'snow_block', 'moss': lambda: R.choice(['snow_block', 'packed_ice']), 'tall_grass': lambda: 'snow' if R.random() < .3 else None,
                             'fern': None, 'flower_y': None, 'flower_p': None, 'shroom_brown': None, 'dead_bush': None, 'vine': None, 'roof_moss': 'snow'}),
}
for name, g in variants.items():
    # snow settles on top of exposed bones too
    if name == f'{KIND}_snowy':
        bonesm = np.isin(g, [ID['bone'], ID['bone_x'], ID['bone_z'], ID['calcite'], ID['hide'], ID['hide2'], ID['snow_block']])
        top = bonesm[:, :-1, :] & (g[:, 1:, :] == 0)
        xs, ys, zs = np.nonzero(top)
        for k in range(len(xs)):
            if R.random() < .6: g[xs[k], ys[k] + 1, zs[k]] = ID['snow']
    t = int(np.nonzero(g.any(axis=(0, 2)))[0].max()) + 1
    print(name, ex.export(g[:, :t, :], meta, OUT + name + '.nbt', prefix='bones', ground=GY, books=['hunter' if KIND == 'dragon' else 'pilgrim'], light='land', corpse={'meadow': 'dragon' if KIND == 'dragon' else 'land', 'desert': 'sand', 'snowy': 'snow'}[name.split('_')[1]]), (X, t, Z))

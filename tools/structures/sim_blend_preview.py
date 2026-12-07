import sys, numpy as np, math
sys.path.insert(0, '/tmp'); sys.path.insert(0, '/home/claude/structures')
import tnbt, persp
from blocks import ID, BYID
from scipy.ndimage import label
SOIL={'grass_block','dirt','coarse_dirt','rooted_dirt','podzol','mycelium','sand','red_sand','gravel','snow_block','mud','moss_block','clay'}
PLANT={'grass','short_grass','tall_grass','fern','large_fern','poppy','dandelion','allium','azure_bluet','oxeye_daisy','cornflower','lily_of_the_valley','red_tulip','orange_tulip','white_tulip','pink_tulip','blue_orchid','sweet_berry_bush','dead_bush','pink_petals','moss_carpet','snow','sunflower','lilac','rose_bush','peony','brown_mushroom','red_mushroom','torchflower','wither_rose','azalea','flowering_azalea'}
MC2ID = {}
for i, v in BYID.items(): MC2ID.setdefault(v[1].split('[')[0], i)
def gid(mc):
    if mc in MC2ID: return MC2ID[mc]
    n = mc.split(':')[1]
    for k in ('planks','log','wood','stairs','slab','fence','door'):
        if k in n: return ID.get('planks', 1)
    if 'leaves' in n: return ID.get('leaves', 1)
    if 'carpet' in n: return ID.get('carpet', 1)
    if 'glass' in n or 'bars' in n: return ID.get('window', 1)
    if 'lantern' in n or 'chandelier' in n: return ID.get('lantern', 1)
    if 'bone' in n or 'quartz' in n or 'calcite' in n or 'diorite' in n: return ID.get('bone', ID.get('stone', 1))
    return ID.get('stone_b', ID.get('stone', 1))
f, out, kg, terr = sys.argv[1], sys.argv[2], int(sys.argv[3]), sys.argv[4]
r = tnbt.load(f); pal = [c['Name'][1] for c in r['palette'][1][1]]; X, Y, Z = r['size'][1][1]
B = [(tuple(b['pos'][1][1]), pal[b['state'][1]]) for b in r['blocks'][1][1]]
short = lambda m: m.split(':')[1]
obj = np.zeros((X, Z), bool); touch = np.zeros((X, Z), bool)
for (x, y, z), m in B:
    n = short(m)
    if n in ('air', 'cave_air') or n in PLANT or (n in SOIL and y <= kg) or (n == 'dirt_path' and y <= kg): continue
    obj[x, z] = True
    if y <= kg + 1: touch[x, z] = True
from scipy.ndimage import binary_dilation, distance_transform_cdt
lab, nobj = label(binary_dilation(obj, iterations=1), structure=np.ones((3, 3))); lab = np.where(obj, lab - 1, -1)
R = 10; P = R + 4
W, D = X + 2 * P, Z + 2 * P
xx, zz = np.meshgrid(np.arange(W), np.arange(D), indexing='ij')
if terr == 'badlands':   # a peak with steep sides, like the screenshot
    H = 70 + 26 * np.exp(-(((xx - W * .42) / 38) ** 2 + ((zz - D * .45) / 30) ** 2)) + 6 * np.sin(xx / 9) + 4 * np.cos(zz / 7)
else:                    # rolling hills
    H = 70 + 9 * np.sin(xx / 17) + 7 * np.cos(zz / 13) + 5 * np.sin((xx + zz) / 9)
H = H.astype(int)
Ht = H[P:P + X, P:P + Z]
base = []
for k in range(nobj):
    m = touch & (lab == k)
    v = np.sort(Ht[m]) if m.any() else np.sort(Ht[obj & (lab == k)]) if (obj & (lab == k)).any() else np.array([int(np.median(Ht))])
    base.append(int(v[min(len(v) - 1, int(len(v) * .4))]))
# distance to touching columns over padded grid
tp = np.zeros((W, D), bool); tp[P:P + X, P:P + Z] = touch
dist = distance_transform_cdt(~tp, metric='chessboard')
from scipy.ndimage import distance_transform_edt
_, (ix, iz) = distance_transform_edt(~tp, return_indices=True)
labp = -np.ones((W, D), int); labp[P:P + X, P:P + Z] = lab
nearobj = labp[ix, iz]
top = Y + int(H.max()) + 10
G = np.zeros((W, top, D), np.uint16)
GR, DI, SA = ID.get('grass'), ID.get('dirt'), ID.get('sand', ID.get('dirt'))
newH = H.copy()
for x in range(W):
    for z in range(D):
        h = H[x, z]; d = dist[x, z]; k = nearobj[x, z]
        if d <= R and k >= 0:
            b = base[k]; lo, hi = b - d, b + d
            if h < lo: h = lo
            elif h > hi: h = hi
        newH[x, z] = h
        G[x, :h - 1, z] = DI; G[x, h - 1, z] = GR
for (x, y, z), m in B:
    n = short(m)
    if n in SOIL and y <= kg: continue
    k = lab[x, z]
    if k >= 0: wy = base[k] - 1 + (y - kg)
    else:
        if n in ('air', 'cave_air'): continue
        wy = newH[x + P, z + P] - 1 + (y - kg)
    if 0 <= wy < top: G[x + P, wy, z + P] = 0 if n in ('air', 'cave_air') else gid(m)
cx, cz = W / 2, D / 2; cy = float(np.median(H)) + 10
for i, (ax, az, el) in enumerate(((1.0, .7, .55), (-.8, 1.0, .35))):
    dd = max(W, D) * .62
    img = persp.render(G, (cx + ax * dd, cy + el * dd, cz + az * dd), (cx, cy - 6, cz), W=1100, H=620, fogd=900, fog=(170,170,190), sky=((120,160,220),(200,220,240)))
    img.save(out.replace('.png', f'_{i}.png'))
print('objects', nobj, 'bases', sorted(set(base))[:12], 'terrain', int(H.min()), int(H.max()))

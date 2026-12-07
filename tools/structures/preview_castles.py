import numpy as np, json, sys
from blocks import ID
from persp import render
from PIL import Image
names = sys.argv[1].split(',') if len(sys.argv) > 1 else ['hollowmere', 'thornwatch', 'highspire', 'ironhold', 'grimfang', 'kingsreach']
W, H = 960, 560; ims = []
for n in names:
    g = np.load(f'castle_{n}.npy'); meta = json.load(open(f'castle_{n}_meta.json'))
    g[g == ID['airx']] = 0
    if n == 'kingsreach': pass
    for (x, y, z, t) in meta['spawns']:
        if 'knight' in t or 'deserter' in t or 'villager' in t:
            for dy in (0, 1):
                if 0 <= x < g.shape[0] and y + dy < g.shape[1] and 0 <= z < g.shape[2] and g[int(x), int(y) + dy, int(z)] == 0: g[int(x), int(y) + dy, int(z)] = ID['w_blue' if 'knight' in t else 'w_black' if 'deserter' in t else 'w_green']
    X, Y, Z = g.shape
    sky = ((110, 160, 220), (235, 215, 185)) if n != 'grimfang' else ((90, 80, 100), (210, 140, 100))
    ims.append(render(g, cam=(X * 1.12, Y * .75 + X * .32, Z * 1.22), look=(X * .48, Y * .2, Z * .45), W=W, H=H, fov=55, sky=sky, fog=(215, 210, 200), fogd=X * 3))
cols = 2; rows = (len(ims) + 1) // 2
S = Image.new('RGB', (W * cols + 10, H * rows + 10 * (rows - 1)), (20, 20, 24))
for i, im in enumerate(ims): S.paste(im, ((i % 2) * (W + 10), (i // 2) * (H + 10)))
S.save(sys.argv[2] if len(sys.argv) > 2 else '/tmp/castles.jpg', quality=85); print('ok')

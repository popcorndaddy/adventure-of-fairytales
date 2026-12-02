import numpy as np, json, sys
from blocks import ID
from persp import render
from PIL import Image
name = sys.argv[1]; shots = json.loads(sys.argv[2])
g = np.load(f'{name}.npy'); meta = json.load(open(f'{name}_meta.json'))
for (x, y, z, t) in meta['spawns']:
    if 'stand' in t and 0 <= x < g.shape[0] and 0 <= z < g.shape[2]:
        for dy in (0, 1): g[int(x), int(y) + dy, int(z)] = ID['stand']
out = []
for cam, look in shots:
    out.append(render(g, cam=cam, look=look, W=1280, H=720, fov=60, sky=((120, 150, 205), (240, 205, 160)), fog=(215, 200, 185), fogd=300))
S = Image.new('RGB', (1280, 730 * len(out)), (18, 18, 24))
for i, im in enumerate(out): S.paste(im, (0, i * 730))
S.save(f'/tmp/{name}_preview.jpg', quality=86); print('ok')

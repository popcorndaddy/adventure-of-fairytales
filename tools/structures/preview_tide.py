import numpy as np, json, sys
from blocks import ID
from persp import render
from PIL import Image
g = np.load(sys.argv[2] if len(sys.argv) > 2 else 'tide.npy')
SEA = dict(sky=((8, 30, 60), (30, 100, 130)), fog=(25, 85, 115), fogd=int(sys.argv[4]) if len(sys.argv) > 4 else 110)
out = []
for cam, look, glass in json.loads(sys.argv[1]):
    gg = g.copy()
    if not glass:
        for k in ('glass', 'glass_lb'): gg[gg == ID[k]] = 0
    out.append(render(gg, cam=cam, look=look, W=1280, H=720, fov=62, **SEA))
S = Image.new('RGB', (1280, 730 * len(out)))
for i, im in enumerate(out): S.paste(im, (0, i * 730))
S.save(sys.argv[3] if len(sys.argv) > 3 else '/tmp/tide_preview.jpg', quality=86); print('ok')

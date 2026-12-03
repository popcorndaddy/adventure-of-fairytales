import numpy as np, sculpt, sys
from blocks import ID
from persp import render
from PIL import Image
S, solid, info = sculpt.goddess(); names = sculpt.shade(solid, info['eyes'])
g = np.zeros(solid.shape, np.uint16)
for n in ('sqz', 'calcite', 'pdio', 'andp', 'lgc'): g[names == n] = ID[n]
g[:, 0, :] = ID['grass']
sky = dict(sky=((90, 140, 210), (220, 220, 230)), fog=(220, 225, 230), fogd=500)
shots = [((30, 40, 110), (30, 36, 26)), ((86, 46, 92), (32, 34, 24)), ((30, 60, 44), (30, 58, 26))]
ims = [render(g, cam=c, look=l, W=860, H=1100, fov=55 if i < 2 else 40, **sky) for i, (c, l) in enumerate(shots)]
out = Image.new('RGB', (860 * 3 + 20, 1100))
for i, im in enumerate(ims): out.paste(im, (i * 870, 0))
out.save('/tmp/sculpt.jpg', quality=86)

import numpy as np, json, random
from blocks import ID
from persp import render
from PIL import Image
P = 30; out = []
for k, shot in [('knight', ((-2, 20, 50), (24, 3, 20))), ('abandoned', ((50, 17, 48), (22, 3, 20))), ('deserter', ((48, 22, -6), (22, 3, 26)))]:
    g = np.load(f'camp_{k}.npy'); meta = json.load(open(f'camp_{k}_meta.json'))
    for (x, y, z, t) in meta['spawns']:                 # stand-ins for armor stands and people
        if 'stand' in t or t in ('knight', 'deserter'):
            for dy in (0, 1): g[int(x), int(y) + dy, int(z)] = ID['stand'] if 'stand' in t else ID['w_gray' if t == 'deserter' else 'w_blue']
    big = np.zeros((g.shape[0] + 2 * P, g.shape[1], g.shape[2] + 2 * P), np.uint8)
    big[:, :4, :] = ID['dirt']; big[:, 4, :] = ID['grass']; rnd = random.Random(2)
    for (tx, tz) in [(8, 10), (100, 14), (6, 90), (98, 96), (50, 2), (2, 50), (104, 52)]:
        h = rnd.randint(9, 14)
        for y in range(5, h): big[tx, y, tz] = ID['log_sp']
        for dx in range(-4, 5):
            for dy in range(-3, 5):
                for dz in range(-4, 5):
                    if dx * dx + dy * dy * 1.5 + dz * dz < 18 + rnd.random() * 6:
                        x, y, z = tx + dx, h + dy, tz + dz
                        if 0 <= x < big.shape[0] and 0 <= z < big.shape[2] and big[x, y, z] == 0: big[x, y, z] = ID['leaf_oak']
    sub = big[P:P + g.shape[0], :, P:P + g.shape[2]]; m = g > 0; sub[m] = g[m]
    cam = tuple(np.add(shot[0], (P, 0, P))); look = tuple(np.add(shot[1], (P, 0, P)))
    sky = ((110, 160, 220), (225, 215, 190)) if k != 'deserter' else ((70, 80, 110), (200, 140, 110))
    im = render(big, cam=cam, look=look, W=1280, H=720, fov=55, sky=sky, fog=(200, 205, 210), fogd=600)
    im.save(f'/tmp/camp_{k}.png'); out.append(im)
S = Image.new('RGB', (1280, 720 * 3 + 20), (18, 18, 24))
for i, im in enumerate(out): S.paste(im, (0, i * 730))
S.save('/tmp/camps_v1.jpg', quality=86); print('ok')

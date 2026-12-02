import numpy as np, random, json, sys
from blocks import ID
from persp import render
g = np.load('feywood2.npy'); P = 40
big = np.zeros((g.shape[0] + 2 * P, g.shape[1], g.shape[2] + 2 * P), np.uint8); rnd = random.Random(5)
big[:, :7, :] = ID['dirt']; big[:, 7, :] = ID['grass']
for x in range(big.shape[0]):
    for z in range(big.shape[2]):
        if rnd.random() < 0.012: big[x, 8, z] = ID[rnd.choice(['fern', 'fern', 'flower_p', 'flower_y'])]
sub = big[P:P + g.shape[0], :, P:P + g.shape[2]]; m = g > 0; sub[m] = g[m]
for (tx, tz) in [(15, 30), (20, 200), (210, 40), (200, 210), (110, 225), (225, 120), (8, 120), (120, 6)]:
    h = rnd.randint(14, 22)
    for y in range(8, h): big[tx, y, tz] = ID['log_sp']
    for dx in range(-5, 6):
        for dy in range(-4, 5):
            for dz in range(-5, 6):
                if dx * dx + dy * dy * 1.6 + dz * dz < 24 + rnd.random() * 8:
                    x, y, z = tx + dx, h + dy, tz + dz
                    if 0 <= x < big.shape[0] and 0 <= z < big.shape[2] and big[x, y, z] == 0: big[x, y, z] = ID['leaf_oak']
C = 78 + P
shots = {
  'approach': dict(cam=(C - 40, 11, C + 92), look=(C, 46, C), fov=64),
  'bridge':   dict(cam=(C - 30, 34, C + 40), look=(C + 6, 36, C - 4), fov=72),
  'top':      dict(cam=(C + 18, 101, C + 22), look=(C - 10, 92, C - 12), fov=75),
  'hollow':   dict(cam=(C - 2.2, 12.6, C + 3.5), look=(C + 2, 11.5, C - 2), fov=85),
  'aerial':   dict(cam=(C + 120, 110, C + 110), look=(C, 40, C), fov=48),
}
want = sys.argv[1:] or list(shots)
for k in want:
    render(big, W=1280, H=760, fog=(170, 120, 160), fogd=520, **shots[k]).save(f'/tmp/fv_{k}.png')
print('ok')

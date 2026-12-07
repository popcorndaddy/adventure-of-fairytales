import numpy as np, random
from blocks import ID
from persp import render
g = np.load('feywood.npy')
P = 60
big = np.zeros((g.shape[0] + 2 * P, g.shape[1], g.shape[2] + 2 * P), np.uint8)
rnd = random.Random(5)
# preview-only meadow around the structure
for x in range(big.shape[0]):
    for z in range(big.shape[2]):
        big[x, :5, z] = ID['dirt']; big[x, 5, z] = ID['grass']
        if rnd.random() < 0.015: big[x, 6, z] = ID[rnd.choice(['fern', 'fern', 'flower_p', 'flower_y'])]
sub = big[P:P + g.shape[0], :, P:P + g.shape[2]]
m = g > 0
sub[m] = g[m]
# a few background trees for depth
for (tx, tz) in [(20, 40), (30, 150), (170, 60), (150, 170), (60, 180), (185, 120), (10, 110)]:
    for y in range(6, 18): big[tx, y, tz] = ID['log_sp']
    for dx in range(-4, 5):
        for dy in range(-3, 4):
            for dz in range(-4, 5):
                if dx * dx + dy * dy * 1.6 + dz * dz < 18 + rnd.random() * 6:
                    x, y, z = tx + dx, 18 + dy, tz + dz
                    if 0 <= x < big.shape[0] and 0 <= z < big.shape[2] and big[x, y, z] == 0: big[x, y, z] = ID['leaf_oak']
np.save('/tmp/fey_big.npy', big)
shots = {
    'hero': dict(cam=(P - 8, 12, P + 92), look=(P + 34, 34, P + 34), fov=60),
    'aerial': dict(cam=(P + 100, 70, P + 100), look=(P + 34, 30, P + 36), fov=55),
    'bridge': dict(cam=(P + 62, 14, P + 58), look=(P + 38, 22, P + 34), fov=68),
}
for k, v in shots.items():
    render(big, W=1280, H=800, fog=(170, 120, 160), fogd=420, **v).save(f'/tmp/fey_{k}.png')
print('ok')

"""The Rift Blade's and the rift's starfield (27 Dec: the End portal shader shows see-through or as a missing texture
under shader packs, so they use these instead): a seamless deep-space nebula and a separate seamless star layer that
the renderers scroll at different speeds for depth. python3 sky.py <out dir>"""
import os, sys
import numpy as np
from PIL import Image

N = 256
def tile_noise(rng, octaves=((1, 1.0), (2, .7), (3, .45), (5, .22), (9, .1))):
    y, x = np.mgrid[0:N, 0:N] / N * 2 * np.pi; f = np.zeros((N, N))
    for k, a in octaves:                                  # sums of whole-period waves tile seamlessly
        for _ in range(3):
            kx, ky = rng.integers(-k, k + 1, 2); ph = rng.uniform(0, 6.283)
            f += a * np.sin(kx * x + ky * y + ph)
    f -= f.min(); return f / f.max()

def nebula(rng):
    a, b = tile_noise(rng), tile_noise(rng)
    deep = np.array([8, 6, 22.]); violet = np.array([70, 30, 120.]); blue = np.array([24, 40, 110.]); pink = np.array([150, 60, 170.])
    t = a[..., None]; img = deep * (1 - t) + violet * t
    img = img * (1 - b[..., None] * .55) + blue * b[..., None] * .55
    hot = np.clip((a * b - .45) / .4, 0, 1)[..., None] ** 2           # a few brighter wisps
    img = img * (1 - hot) + pink * hot
    return np.dstack([np.clip(img, 0, 255), np.full((N, N), 255)]).astype(np.uint8)

def stars(rng):
    img = np.zeros((N, N, 4), np.uint8)
    for _ in range(240):
        x, y = rng.integers(0, N, 2); big = rng.random() < .15
        c = (255, 255, 255) if rng.random() < .6 else ((210, 200, 255) if rng.random() < .5 else (255, 225, 245))
        img[y, x] = c + (255,)
        if big:
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)): img[(y + dy) % N, (x + dx) % N] = tuple(int(v * .7) for v in c) + (255,)
    return img

if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True); rng = np.random.default_rng(27)
    Image.fromarray(nebula(rng)).save(os.path.join(out, 'rift_sky.png'))
    Image.fromarray(stars(rng)).save(os.path.join(out, 'rift_stars.png'))

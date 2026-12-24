"""The glow every magic light in Storage and Industry is drawn with (halos, beams, trails; client/Glow adds it to what's behind
it, tinted by each caller). Owner, 24 Dec: brighter and easier to see, also in daylight. 32x32 white: full at the inner ring,
a little softer right in the middle so an item inside it keeps its colours, fading smoothly to the edge.
    python3 glow.py <textures/block folder>"""
import sys
import numpy as np
from PIL import Image

def glow():
    y, x = np.mgrid[0:32, 0:32]; r = np.hypot(x - 15.5, y - 15.5) / 16
    heart = 0.7 + 0.3 * np.clip(r / 0.25, 0, 1)                                          # a little softer in the middle
    a = np.clip(1 - r, 0, 1) ** 1.5 * 255 * heart / 0.81
    im = np.zeros((32, 32, 4), np.uint8); im[..., :3] = 255; im[..., 3] = np.clip(np.where(a > 4, a, 0), 0, 255).astype(np.uint8)
    return im

if __name__ == '__main__': Image.fromarray(glow(), 'RGBA').save(sys.argv[1] + '/magic_glow.png')

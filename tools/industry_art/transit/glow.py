"""The faint violet glow round an item floating between the Assembler and its machines (owner, 22 Dec). 32x32: soft at the edge,
clear in the middle so the item itself isn't tinted.   python3 glow.py <textures/block folder>"""
import sys
import numpy as np
from PIL import Image

def glow():
    y, x = np.mgrid[0:32, 0:32]; r = np.hypot(x - 15.5, y - 15.5) / 16
    ring = np.clip((r - 0.12) / 0.3, 0, 1); ring = ring * ring * (3 - 2 * ring)          # clear in the middle
    a = np.clip(1 - r, 0, 1) ** 1.6 * 150 * (0.25 + 0.75 * ring)
    im = np.zeros((32, 32, 4), np.uint8); im[..., 0], im[..., 1], im[..., 2] = 180, 120, 255; im[..., 3] = np.where(a > 9, a, 0).astype(np.uint8)
    return im

if __name__ == '__main__': Image.fromarray(glow(), 'RGBA').save(sys.argv[1] + '/assembler_glow.png')

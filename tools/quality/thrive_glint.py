"""Thrive Glint: the particle a Thriving crop gives off now and then (Mystical Bees phase 1).
4 frames of 8x8, played over the particle's life: a violet bud opens into an eight-point twinkle
(tall arms, short arms, small diagonal glints), then breaks into a small diamond ring and fades.
Purple so it can't be read as vanilla's green plant particles (bone meal, happy villager); the plus-and-
diagonal shape and the ring keep it apart from the witch's X-shaped spell sparks and portal specks.
Studied against vanilla glint, glow, spell, generic and enchanted_hit at true size.
Run: python3 tools/quality/thrive_glint.py <out_dir>   (writes thrive_glint_0..3.png)"""
import sys, os
sys.path.insert(0, '/home/user/work/scripts')
from pix import draw

# hue-shifted violet ramp: blue-leaning deep shadow -> pink-leaning pale core
PAL = {'d': '#3e2774', 'o': '#6a3db8', 'g': '#9a66e8', 'y': '#caa4ff', 'p': '#f6ecff'}

F0 = ["........",
      "........",
      "...o....",
      "..oyo...",
      "...o....",
      "........",
      "........",
      "........"]
F1 = ["........",
      "...o....",
      "..dgd...",
      ".ogpgo..",
      "..dgd...",
      "...o....",
      "........",
      "........"]
F2 = ["...g....",
      ".d.y.d..",
      "..oyo...",
      ".gypyg..",
      "..oyo...",
      ".d.y.d..",
      "...g....",
      "........"]
F3 = ["........",
      "...o....",
      "..d.d...",
      ".o.g.o..",
      "..d.d...",
      "...o....",
      "........",
      "........"]
FRAMES = [F0, F1, F2, F3]

if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else '.'
    os.makedirs(out, exist_ok=True)
    for i, f in enumerate(FRAMES):
        draw(f, PAL).save(os.path.join(out, f'thrive_glint_{i}.png'))
    print('wrote', len(FRAMES), 'frames to', out)

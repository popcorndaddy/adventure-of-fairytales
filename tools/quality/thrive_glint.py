"""Thrive Glint: the particle a Thriving crop gives off now and then (Mystical Bees phase 1).
4 frames of 8x8, played over the particle's life: a pollen speck blooms into a warm honey-gold
four-point sparkle, holds, then thins out. Studied against vanilla glow / glint / spark at true size:
same 7 px reach and bright-centre, darker-tips logic, but honey hues and offset pollen specks of its own.
Run: python3 tools/quality/thrive_glint.py <out_dir>   (writes thrive_glint_0..3.png)"""
import sys, os
sys.path.insert(0, '/home/user/work/scripts')
from pix import draw

# hue-shifted honey ramp: warm saturated shadow -> pale yellow-white core
PAL = {'d': '#a8560e', 'o': '#d98318', 'g': '#f2b02c', 'y': '#ffd664', 'p': '#fff8de'}

F0 = ["........",
      "........",
      "...o....",
      "..oyo...",
      "...o....",
      "........",
      "........",
      "........"]
F1 = ["......o.",
      "...o....",
      "..ogo...",
      ".ogpgo..",
      "..ogo...",
      "...o....",
      "........",
      "........"]
F2 = ["...d....",
      "...o..o.",
      "..ogo...",
      "dgypygd.",
      "..ogo...",
      "...o....",
      ".o.d....",
      "........"]
F3 = ["........",
      "...d....",
      "...o..d.",
      ".dogod..",
      "...o....",
      "...d....",
      ".d......",
      "........"]
FRAMES = [F0, F1, F2, F3]

if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else '.'
    os.makedirs(out, exist_ok=True)
    for i, f in enumerate(FRAMES):
        draw(f, PAL).save(os.path.join(out, f'thrive_glint_{i}.png'))
    print('wrote', len(FRAMES), 'frames to', out)

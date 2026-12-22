"""The Rune Core's awakening (Armillary, owner's pick 22 Dec), planned beat by beat under docs/animation-directive.md and rendered
as a clip. Ticks from the hammer strike (20 a second, about 6 seconds in all):
   0-4    the strike: the Core's crown flashes, a spark jumps up (anticipation: the whole thing has been still until now)
   2-24   the floor circle lights from the centre outward, fast then slowing, like ink running along the grooves
  18-32   the light reaches the corners: each pylon's glyphs light, and its crystal lifts out of the prongs, overshooting a little
          and settling, one pylon a few ticks after the other (never all at once)
  28-46   beams reach out from the pylon crystals toward the centre, accelerating, and meet above the crown
  40-70   the three rings lift off the floor, the inner one first, the outer one last; each tilts into its own angle as it rises
          (they ease out of the floor and ease into place: no ring arrives at full speed)
  48-72   the great crystal rises out of the crown, spinning up as it goes, a little past its height and back
  72-80   the meeting: a flash swells round the crystal and a wave of light runs out across the floor to the edge
  80-120  settling: the rings ease into their idle turning speeds, the glow settles from its peak, the shards begin to circle
    python3 awaken.py <assets dir written by models.py> <out dir>"""
import math, os, sys
import numpy as np
from PIL import Image
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H)
import importlib.util
sp = importlib.util.spec_from_file_location('opt', H + '/options.py'); O = importlib.util.module_from_spec(sp); sp.loader.exec_module(O)
Z = O.Z
from preview import floor_tex

def seg(t, a, b): return O.clamp((t - a) / (b - a))
def ease_out(k): k = O.clamp(k); return 1 - (1 - k) ** 3

LIT, DIM = floor_tex(True), floor_tex(False)
yy, xx = np.mgrid[0:80, 0:80]; RAD = np.hypot(xx - 39.5, yy - 39.5)

def frame(t, size=(560, 600), scale=4.6):
    sh = O.Shot(True, size=size, scale=scale, centre=(40, 50, 40))
    for bx in range(5):
        for bz in range(5): sh.model('core_flagstone', Z.shift(bx * 16, 0, bz * 16))
    reach = 58 * ease_out(seg(t, 2, 24))                                            # the light running out along the grooves
    tex = np.where((RAD <= reach)[..., None], LIT, DIM)
    wave = seg(t, 72, 84)
    if 0 < wave < 1:                                                                 # the wave at the meeting: a bright band running out
        band = np.abs(RAD - wave * 60) < 3
        tex = tex.copy(); tex[band & (tex[..., 3] > 0)] = (240, 230, 255, 255)
    sh.S.face(((0, 16.03, 0), (80, 16.03, 0), (0, 16.03, 80)), tex, (0, 0, 16, 16), 0, 1.0)
    sh.model('rune_core_lit' if t >= 2 else 'rune_core', Z.shift(32, 16, 32))
    C_rest = np.array([40, 16 + 16 + 8, 40]); C_up = np.array([40, 16 + 16 + 30, 40])
    tops = []
    for i, (bx, bz) in enumerate(((0, 0), (4, 0), (0, 4), (4, 4))):
        start = 18 + i * 3                                                           # one after another
        on = t >= start
        sh.model('core_pylon_lit' if on else 'core_pylon', Z.shift(bx * 16, 16, bz * 16))
        k = O.back_out(seg(t, start, start + 12), 1.6)
        y = 16 + 12 + (22 - 12) * k + (1.0 * math.sin(t * 0.09 + i * 1.7) * seg(t, start + 12, start + 30))
        c = (bx * 16 + 8, y, bz * 16 + 8)
        sh.model('core_crystal_small', O.place(O.q_axis((0, 1, 0), 45 + t * 2.5 * seg(t, start, start + 20)), c))
        if on: sh.halo(c, 5 * seg(t, start, start + 6))
        tops.append((np.array(c), start))
    # the rings rise from the floor and tilt into place, inner first
    lift_ring = [O.smoother(seg(t, 40 + 6 * n, 62 + 6 * n)) for n in range(3)]
    crys_k = O.back_out(seg(t, 48, 70), 1.3)
    C = C_rest + (C_up - C_rest) * crys_k + np.array([0, 1.2 * math.sin(t * 0.06) * seg(t, 72, 100), 0])
    spin_up = seg(t, 72, 110)                                                       # rings ease into their idle speeds
    for n, (ax, tilt, spd, ph) in enumerate((((1, 0, 0), 64, 2.2, 0), ((0, 0, 1), -48, -1.4, 30), ((1, 0, 0), 12, 0.6, 60))):
        k = lift_ring[n]
        turn = ph + spd * max(0.0, t - 60) * O.smoother(spin_up) * 0.6 + spd * 0.3 * max(0.0, t - 40 - 6 * n) * (1 - spin_up) * .5
        flat = O.q_axis((0, 1, 0), turn)
        idle = O.q_mul(O.q_axis(ax, tilt), O.q_axis((0, 1, 0), turn))
        floor_c = np.array([40, 16 + 0.8 + n * 0.4, 40])
        pos = floor_c + (C - floor_c) * k
        sh.model(f'core_ring_{n}_lit' if t >= 30 + 4 * n else f'core_ring_{n}', O.place(O.slerp(flat, idle, O.smoother(seg(t, 46 + 6 * n, 68 + 6 * n))), pos))
    sh.model('core_crystal', O.place(O.q_axis((0, 1, 0), 45 + 300 * O.smoother(seg(t, 48, 100)) + max(0, t - 100) * 1.5), C))
    glow = seg(t, 48, 72) * (1 + 0.8 * math.sin(math.pi * seg(t, 72, 82)))
    sh.halo(C, 8 + 12 * glow, peak=int(120 + 120 * min(1, glow)))
    if t < 6: sh.halo((40, 16 + 16 + 2, 40), 10 * math.sin(math.pi * t / 6), peak=230)   # the strike's spark
    for c, start in tops:                                                            # beams: from each pylon toward the centre, accelerating
        k = O.clamp((t - (28 + (start - 18))) / 14); k = k * k
        if k > 0: sh.beam(c, c + (C - c) * k, .9)
    if t >= 80:
        for j in range(4):
            ang = (t - 80) * 3.2 * O.smoother(seg(t, 80, 100)) + j * 90; r = 8.5
            p = C + np.array([r * math.cos(math.radians(ang)), 3 * math.sin(math.radians(ang * 2 + j * 40)), r * math.sin(math.radians(ang))])
            sh.model('core_shard', O.place(O.q_axis((0, 1, 0), -ang), p)); sh.halo(p, 3 * seg(t, 80, 88))
    return sh.finish()

if __name__ == '__main__':
    A, OUT = sys.argv[1], sys.argv[2]; os.makedirs(OUT, exist_ok=True)
    frames = [frame(t) for t in range(0, 124, 2)]
    frames[0].save(f'{OUT}/ch12_core_awakening.gif', save_all=True, append_images=frames[1:] + [frames[-1]] * 10, duration=60, loop=0)
    picks = (0, 12, 24, 36, 48, 60, 76, 110)
    strip = Image.new('RGB', (280 * 4, 300 * 2), (20, 20, 30))
    for i, t in enumerate(picks):
        im = frame(t).resize((280, 300)); strip.paste(im, ((i % 4) * 280, (i // 4) * 300))
        from PIL import ImageDraw; ImageDraw.Draw(strip).text(((i % 4) * 280 + 8, (i // 4) * 300 + 6), f"tick {t}", fill=(230, 230, 240))
    strip.save(f'{OUT}/ch12_core_awakening_frames.png'); print('ok')

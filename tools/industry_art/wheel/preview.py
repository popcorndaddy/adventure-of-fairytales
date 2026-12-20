"""Previews of the Water Wheel: python3 preview.py <assets folder> <vanilla textures folder> <out folder>"""
import os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview')
from zview import *
A, V, OUT = sys.argv[1:4]
R = {'aof_industry': A + '/textures', 'minecraft': V}; M = A + '/models'
def scene(scale, size, centre=(8, 8, 8), yaw=35, pitch=22): return Scene(R, scale, size, centre, yaw, pitch)
def draw(s, angle, at=(0, 0, 0)):
    s.model(M + '/block/water_wheel.json', M, shift(*at)); s.model(M + '/block/water_wheel_wheel.json', M, chain(rot_z(angle), shift(*at)))
if __name__ == '__main__':
    W = Image.new('RGB', (1500, 1180), (139, 139, 139))
    for i, (yaw, pitch, ang) in enumerate(((0.01, 0.01, 0), (35, 22, 0), (62, 12, 20))):
        s = scene(21, (500, 560), yaw=yaw, pitch=pitch); draw(s, ang); W.paste(s.image(), (i * 500, 0))
    # on the press, at close range, and at play distance
    s = scene(13, (900, 600), (8, 8, 14), 38, 24)
    s.model(M + '/block/mechanical_press.json', M, shift(0, 0, 16)); s.model(M + '/block/mechanical_press_head.json', M, shift(0, 0, 16))
    draw(s, 12); s.model(M + '/block/sorting_crate.json', M, shift(-19, 0, 16)); W.paste(s.image(), (0, 570))
    s = scene(5, (500, 260), (2, 8, 14), 38, 24)
    s.model(M + '/block/mechanical_press.json', M, shift(0, 0, 16)); draw(s, 12); s.model(M + '/block/sorting_crate.json', M, shift(-19, 0, 16)); W.paste(s.image(), (950, 600))
    for j, k in enumerate((16, 32, 64, 128)):
        s = Scene(R, 20, (420, 420), (8, 8, 8), 30, 20); s.W, s.H = 420, 420; draw(s, 0)
        W.paste(s.image().resize((k, k), Image.LANCZOS if k < 100 else 0), (960 + sum((16, 32, 64, 128)[:j]) + 14 * j, 900))
    W.save(OUT + '/water_wheel_look.png')
    # (written to /tmp, not the repo: it shows vanilla stone and water)
    # the motion: the stream arrives, the wheel takes it up, runs, the stream stops and the wheel rocks to rest
    import json, math
    from PIL import ImageDraw
    def nxt(v, a, t):                                   # anim/WheelMotion.next
        s = math.sin(math.radians(a * 8)); pull = -.16 * s
        n = v + (t * 4.5 - v) * .07 + pull if t else v * (1 - .045) + pull
        return 0 if not t and abs(n) < .02 and abs(s) < .12 else n
    water = Image.open(V + '/block/water_still.png').convert('RGBA'); fr = water.height // 16
    def wtex(i, run):
        t = np.asarray(water.crop((0, 16 * (i // 2 % fr), 16, 16 * (i // 2 % fr) + 16)), np.float32).copy()
        t[..., :3] *= np.array([63, 118, 228]) / 255 * 1.15; t[..., 3] = 255
        return np.roll(t, (i // 2) % 16 if run else 0, axis=1)
    def cube(s, tex, lo, hi):
        for f in ('up', 'north', 'east'): s.face(corners(f, lo, hi), tex, default_uv(f, [v % 16 for v in lo], [(v - 1e-6) % 16 + 1e-6 for v in hi]), 0, SHADE[f])
    base = scene(13, (520, 520), (8, 5, 12), 35, 24); stone = base.tex('minecraft:block/stone')
    bg = scene(13, (520, 520), (8, 5, 12), 35, 24)
    for x in (-16, 0, 16): cube(bg, stone, (x, -16, 16), (x + 16, 0, 32))
    bg.model(M + '/block/mechanical_press.json', M, shift(0, 0, 16)); bg.model(M + '/block/mechanical_press_head.json', M, shift(0, 0, 16))
    frames = []; v = a = 0.0; t = 0
    for i in range(270):
        run = 10 <= i < 170; v = nxt(v, a, 1 if run else 0); a += v
        if i % 2: continue
        s = scene(13, (520, 520), (8, 5, 12), 35, 24); s.img = bg.img.copy(); s.z = bg.z.copy(); s.cache = bg.cache
        top = -2 if run else -5
        for x in (-16, 0, 16): cube(s, wtex(i, run), (x, -16, 0), (x + 16, top, 16))
        draw(s, a); frames.append(s.image().quantize(128))
    frames[0].save('/tmp/water_wheel_turn.gif', save_all=True, append_images=frames[1:], duration=100, loop=0)
    sheet = Image.new('RGB', (520 * 4, 520))
    for j, k in enumerate((4, 12, 60, 100)): sheet.paste(frames[k].convert('RGB'), (520 * j, 0))
    sheet.save('/tmp/wheel_frames.png')

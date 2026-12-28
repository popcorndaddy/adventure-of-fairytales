"""Preview of the Frost Chakram's throw, sampled from the mod's own ChakramMotion (run.sh): a GIF at 20 ticks a second with
two frames between ticks (as the game draws between ticks), a contact sheet every 2 ticks, and the curves of distance,
speed and spin rate, checked for jumps. Also the Glacier Staff's ice wall rising, standing and cracking.

    python3 tools/anim/chakram/chakram_preview.py
"""
import math, subprocess, sys
from pathlib import Path
from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[2]
sys.path.insert(0, str(ROOT / 'tools/quality/batch5_soulforged'))
sys.path.insert(0, str(ROOT / 'tools/quality/batch7c'))
import staff3d                      # noqa: E402
import frost_art                    # noqa: E402
OUT = Path('/mnt/project-files/aof-previews/mystical-bees')
BANK = 12.0

rows = [l.split() for l in subprocess.run([str(HERE / 'run.sh')], capture_output=True, text=True).stdout.splitlines() if l and l[0].isdigit()]
S = [(int(t), m, float(d), float(v), float(s)) for t, m, d, v, s in rows]
S = [(0, 'release', 0.0, 2.0, 0.0)] + S

# one atlas: the chakram at 0,0; flat colours for the player and the ground
atlas = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
ch = frost_art.chakram(); atlas.paste(ch, (0, 0))
def swatch(x, y, c):
    for yy in range(y, y + 4):
        for xx in range(x, x + 4): atlas.putpixel((xx, yy), c + (255,))
    return (x, y, x + 4, y + 4)
SKIN, SHIRT, PANTS, EDGE = swatch(16, 0, (196, 150, 120)), swatch(20, 0, (60, 120, 170)), swatch(24, 0, (60, 60, 120)), swatch(28, 0, (110, 128, 152))
GROUND = swatch(32, 0, (120, 150, 100))

def box(f, t, reg):
    return {'from': list(f), 'to': list(t), 'faces': {k: reg for k in ('north', 'south', 'east', 'west', 'up', 'down')}}

# the thrower, facing +x, at the origin (units: 1 block = 16)
PLAYER = [box((-2, 0, -4), (2, 12, 4), PANTS), box((-2, 12, -4), (2, 24, 4), SHIRT), box((-4, 24, -4), (4, 32, 4), SKIN),
          box((-2, 22, 4), (10, 26, 8), SHIRT)]                     # the right arm, out after the throw
FLOOR = [box((-24, -1, -10), (220, 0, 10), GROUND)]

CLEAR = (44, 0, 48, 4)   # empty atlas pixels: the slab's square sides are not drawn (the game extrudes only the ring's own pixels)

def chakram_el():
    e = box((0, 7.5, 0), (16, 8.5, 16), CLEAR)
    e['faces']['up'] = (0, 0, 16, 16); e['faces']['down'] = (0, 0, 16, 16)
    return e

def chakram_rot(x_blocks, spin_deg, scale=0.85):
    """Local model (centred at 8,8,8) -> world: spin about up, bank about the flight axis, then out along +x at chest height."""
    sa, ca = math.sin(math.radians(spin_deg)), math.cos(math.radians(spin_deg))
    sb, cb = math.sin(math.radians(BANK)), math.cos(math.radians(BANK))
    def f(p):
        x, y, z = (p[0] - 8) * scale, (p[1] - 8) * scale, (p[2] - 8) * scale
        x, z = x * ca - z * sa, x * sa + z * ca               # spin
        y, z = y * cb - z * sb, y * sb + z * cb               # bank (about x, the flight axis)
        return (x + 6 + x_blocks * 16, y + 22, z)
    return f

def lerp(a, b, u): return a + (b - a) * u

def frame(d, spin, size=(900, 360)):
    els = [(e, None) for e in FLOOR + PLAYER] + [(chakram_el(), chakram_rot(d, spin))]
    im = staff3d.render(els, 0.55, 0.32, size=size[0], scale=3.4, centre=(96, 12, 0), tex_img=atlas, glowset=set())
    return im.crop((0, (size[0] - size[1]) // 2, size[0], (size[0] + size[1]) // 2))

def samples(sub=3):
    out = []
    for i in range(len(S) - 1):
        a, b = S[i], S[i + 1]
        if b[1] == 'caught':
            out.append((a[0], a[2], a[4], a[1])); break
        for k in range(sub):
            u = k / sub
            out.append((a[0] + u, lerp(a[2], b[2], u), lerp(a[4], b[4], u), b[1]))
    return out

def gif():
    fr = []
    for t, d, s, m in samples():
        im = frame(d, s)
        close = staff3d.render([(chakram_el(), chakram_rot(0, s, 1.0))], 0.55, 0.45, size=220, scale=9, centre=(6, 22, 0), tex_img=atlas, glowset=set())
        im.paste(close, (im.size[0] - 230, 10)); ImageDraw.Draw(im).text((im.size[0] - 225, 12), 'close up: spin and bank', fill=(20, 20, 20))
        ImageDraw.Draw(im).text((10, 10), f'tick {t:.1f}  {m}  {d:.1f} blocks', fill=(20, 20, 20)); fr.append(im.convert('P', palette=Image.ADAPTIVE))
    fr += [fr[-1]] * 12
    fr[0].save(OUT / 'frost_chakram_throw_v1.gif', save_all=True, append_images=fr[1:], duration=1000 // 60, loop=0)

def contact():
    picks = [r for r in S if r[0] % 2 == 0 or r[1] == 'caught']
    w, h = 450, 180
    cols = 3
    sheet = Image.new('RGBA', (w * cols, h * math.ceil(len(picks) / cols) + 260), (139, 139, 139, 255))
    d = ImageDraw.Draw(sheet)
    for i, (t, m, dist, v, s) in enumerate(picks):
        im = frame(dist if m != 'caught' else 0.4, s).resize((w, h))
        sheet.paste(im, ((i % cols) * w, (i // cols) * h))
        d.text(((i % cols) * w + 8, (i // cols) * h + 6), f'tick {t} {m}: {dist:.2f} blocks, {v:.2f} b/t, spin {s:.0f} deg', fill=(15, 15, 15))
    # curves: distance (blue), speed x5 (orange), spin rate (green), with a jump check
    y0 = h * math.ceil(len(picks) / cols) + 20
    d.rectangle((40, y0, 40 + 26 * 40, y0 + 220), outline=(60, 60, 60))
    def pts(vals, k): return [(40 + i * 40, y0 + 220 - val * k) for i, val in enumerate(vals)]
    dist = [r[2] for r in S]; spd = [r[3] if r[1] != 'caught' else 0 for r in S]
    rate = [0] + [S[i][4] - S[i - 1][4] for i in range(1, len(S))]
    d.line(pts(dist, 16), fill=(40, 80, 200), width=2); d.line(pts(spd, 80), fill=(220, 120, 20), width=2); d.line(pts(rate, 2.5), fill=(30, 140, 60), width=2)
    jumps = [S[i][0] for i in range(1, len(S)) if S[i][1] != 'caught' and abs(S[i][2] - S[i - 1][2]) > 2.0 + 1e-6]
    d.text((50, y0 + 4), f'distance (blue), speed x5 (orange), spin degrees a tick (green); jumps over its speed: {jumps or "none"}', fill=(15, 15, 15))
    sheet.save(OUT / 'frost_chakram_throw_sheet_v1.png')

def wall():
    """The ice wall at its key ages: rising (0 to 5 ticks), standing, the three crack stages, and the frame before it shatters."""
    sys.path.insert(0, str(ROOT / 'mysticalbees-mod'))
    tex = [Image.open(f'/home/user/ref/mcassets/assets/minecraft/textures/block/frosted_ice_{k}.png').convert('RGBA') for k in range(4)]
    at = Image.new('RGBA', (64, 16)); [at.paste(t, (16 * k, 0)) for k, t in enumerate(tex)]
    def cracks(age):   # FrostRules.wallCracks
        left = 120 - age
        return 0 if left >= 40 else min(3, 1 + (39 - left) // 13)
    def rise(age): u = max(0, min(1, age / 5)); return 1 - (1 - u) ** 3
    ages = [0.5, 1, 2, 3, 5, 40, 81, 94, 107, 119]
    sheet = Image.new('RGBA', (5 * 300, 2 * 260), (139, 139, 139, 255)); d = ImageDraw.Draw(sheet)
    for i, age in enumerate(ages):
        k = cracks(int(age)); hgt = 32 * rise(age)
        els = []
        for x in range(3):
            for y in range(2):
                sink = (1 - rise(age)) * 32          # pushed up out of the ground; the part below it is hidden
                y0, y1 = y * 16 - sink, (y + 1) * 16 - sink
                if y1 <= 0: continue
                vis = max(1, round(y1 - max(0, y0)))     # only the top of the block's texture shows above ground
                reg = (16 * k, 0, 16 * k + 16, vis)
                y0 = max(0, y0)
                els.append(({'from': [x * 16, y0, 1.6], 'to': [x * 16 + 16, y1, 14.4], 'faces': {f: reg for f in ('north', 'south', 'east', 'west', 'up', 'down')}}, None))
        els += [({'from': [-16, -1, -16], 'to': [64, 0, 32], 'faces': {f: (0, 0, 1, 1) for f in ('north', 'south', 'east', 'west', 'up', 'down')}}, None)]
        im = staff3d.render(els, 0.6, 0.35, size=300, scale=4.2, centre=(24, 14, 8), tex_img=at, glowset=set())
        sheet.paste(im.crop((0, 20, 300, 280)), ((i % 5) * 300, (i // 5) * 260))
        d.text(((i % 5) * 300 + 8, (i // 5) * 260 + 6), f'age {age} ticks: {"rising" if age < 5 else "cracked " + str(k) if k else "standing"}', fill=(15, 15, 15))
    sheet.save(OUT / 'glacier_wall_v1.png')

if __name__ == '__main__':
    OUT.mkdir(parents=True, exist_ok=True)
    contact(); gif(); wall()
    print('frames', len(S), 'round trip', S[-1][0], 'ticks')

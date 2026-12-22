"""Sorting Station preview: two items sorted, one to each side. Beat sheet (15 fps; item-local frames):
  0-7    anticipation: the top orb lifts and brightens, sparks gather under it
  7-11   the item blooms out of the light under the orb (scale 0 -> 1.15 -> 1), a small spark burst
  11-30  it sinks slowly down the column, turning (fast at first, settling), sparks spiral round it; the orb dims
  30-36  it hangs and bobs; the rune strip on the side it's going to lights up, the rings brighten
  36-42  it leans toward that side, drifts to the glass and folds into the light (scale 1 -> 0), sparks scatter
  41-45  that side's port flashes
  43-52  the item pops out of the port with a small overshoot and slides out onto the belt, settling
  45-62  recovery: strip, rings and port fade back to their idle glow
Idle: the top orb bobs slowly, a few motes drift up the column, every rune breathes faintly.
python3 anim.py <assets/aof_industry> <vanilla textures> <out.gif>"""
import sys, os, math, json, importlib.util
import numpy as np
from PIL import Image, ImageFilter, ImageDraw
H = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, H + '/../zview'); from zview import Scene
sp = importlib.util.spec_from_file_location('st', H + '/station.py'); ST = importlib.util.module_from_spec(sp); sp.loader.exec_module(ST)
A, V, OUT = sys.argv[1:4]
FPS = 15
def clamp(x): return max(0.0, min(1.0, x))
def seg(f, a, b): return clamp((f - a) / (b - a))
def ein(t): return t * t
def eout(t): return 1 - (1 - t) ** 2
def eio(t): return t * t * (3 - 2 * t)
def back(t, k=1.7): t -= 1; return 1 + t * t * ((k + 1) * t + k)     # ease out with overshoot

ITEMS = [(0, 'iron_ingot', -1), (46, 'wheat_seeds', +1)]                  # (start frame, item, side: -1 left, +1 right)
TOTAL = 46 + 62 + 6

def item_state(f, side):
    """Where the item is, how big, how it's turned, and what it lights; None when it isn't drawn."""
    g = {}
    g['orb_t'] = 1.4 * eout(seg(f, 0, 7)) * (1 - eio(seg(f, 11, 24)))
    g['ring'] = 0.9 * eout(seg(f, 30, 36)) * (1 - eio(seg(f, 45, 60)))
    k = 'l' if side < 0 else 'r'
    g['rune_' + k] = 1.8 * eout(seg(f, 30, 36)) * (1 - eio(seg(f, 46, 62)))
    g['orb_' + k] = 1.2 * eout(seg(f, 32, 38)) * (1 - eio(seg(f, 46, 62)))
    g['port_' + k] = 2.0 * eout(seg(f, 41, 44)) * (1 - eio(seg(f, 44, 58)))
    pos = None; spin = 0; sc = 0
    if 7 <= f < 42:
        y = 26.5 - 15.5 * eio(seg(f, 11, 30)) + 0.5 * math.sin(max(0, f - 30) / 3.0) * seg(f, 30, 33)
        x = 16 + side * 4.2 * ein(seg(f, 36, 42))
        sc = back(seg(f, 7, 11)) * (1 - ein(seg(f, 37, 42)))
        spin = 540 * eout(seg(f, 7, 30)) + 25 * side * eio(seg(f, 33, 38))   # settles, then leans toward its side
        pos = (x, y, 8)
    elif 43 <= f < 62:
        t = seg(f, 43, 52)
        x = 16 + side * (16.5 + 6.5 * eout(t)); y = 8 - 3.5 * eio(t) + 0.7 * math.sin(math.pi * seg(f, 52, 56.5))   # a small hop as it lands (SortMotion)
        sc = back(seg(f, 43, 47), 2.2) * (1 - eio(seg(f, 56, 62)))
        pos = (x, y, 8)
    return pos, sc, spin, g

def sparks(f, pos, sc, side):
    out = []
    if pos is None: return out
    lf = f
    if 7 <= lf < 36:              # spiral round the sinking item
        for i in range(3):
            a = lf * 0.55 + i * 2.094; r = 3.4 + 0.6 * math.sin(lf * 0.3 + i)
            out.append(((pos[0] + r * math.cos(a), pos[1] + 0.9 * math.sin(a * 1.5) , pos[2] + r * math.sin(a)), 0.9 * min(1, sc + 0.2)))
    if 7 <= lf < 12:              # the bloom
        t = seg(lf, 7, 12)
        for i in range(5):
            a = i * 1.2566 + 0.4
            out.append(((pos[0] + 4 * eout(t) * math.cos(a), pos[1] + 4 * eout(t) * math.sin(a), 6.5), 1.1 * (1 - t)))
    if 37 <= lf < 44:             # scatter as it folds into the light
        t = seg(lf, 37, 44)
        for i in range(5):
            a = i * 1.2566 + 1.0
            out.append(((16 + side * 4.5 + 3.5 * eout(t) * math.cos(a) * 0.5, pos[1] + 3.5 * eout(t) * math.sin(a), 6.0), 1.1 * (1 - t)))
    return out

def frame(F):
    glow = {n: 0.25 + 0.15 * math.sin(F / 9.0 + j) for j, n in enumerate(['rune_l', 'rune_r', 'port_l', 'port_r', 'ring', 'orb_l', 'orb_r', 'orb_t'])}
    lift = 0.6 * math.sin(F * 2 * math.pi / 38)
    extra, spk = [], []
    for start, name, side in ITEMS:
        f = F - start
        if f < 0 or f > 62: continue
        pos, sc, spin, g = item_state(f, side)
        for k, v in g.items(): glow[k] = max(glow[k], 0.25 + v)
        lift += 0.9 * eout(seg(f, 0, 7)) * (1 - eio(seg(f, 11, 26)))
        if pos and sc > 0.02:
            k = 3.4 * sc
            extra.append({"from": [pos[0] - k, pos[1] - k, pos[2]], "to": [pos[0] + k, pos[1] + k, pos[2] + 0.01],
                          "rotation": {"origin": list(pos), "axis": "y", "angle": spin},
                          "faces": {"north": {"texture": "#" + name, "uv": [0, 0, 16, 16]}, "south": {"texture": "#" + name, "uv": [16, 0, 0, 16]}}})
        spk += sparks(f, pos, sc, side)
    for i in range(4):            # idle motes drifting up the column
        t = ((F / 40.0) + i / 4) % 1
        spk.append(((12.5 + 7 * ((i * 0.37) % 1), 5 + 21 * t, 4 + 8 * ((i * 0.61) % 1)), 0.55 * math.sin(math.pi * t)))
    for (x, y, z), k in [(p, 1.4 * k) for p, k in spk]:
        if k > 0.05:
            extra.append({"from": [x - k, y - k, z], "to": [x + k, y + k, z + 0.01], "faces": {"north": {"texture": "#spark", "uv": [0, 0, 16, 16]}}})
    model = {"textures": {"s": "aof_industry:block/sorting_station", "spark": "aof_industry:block/assembler_spark",
                          "iron_ingot": "minecraft:item/iron_ingot", "wheat_seeds": "minecraft:item/wheat_seeds"},
             "elements": ST.body(lift) + extra + ST.glass()}
    json.dump(model, open('/tmp/ss_frame.json', 'w'))
    s = Scene({'aof_industry': A + '/textures', 'minecraft': V}, 11, (640, 560), (16, 16, 8), 30, 18)
    s.cache['aof_industry:block/sorting_station'] = np.asarray(ST.build(glow), np.float32)
    s.model('/tmp/ss_frame.json', A + '/models')
    im = s.image().convert('RGB')
    # a soft bloom round the brightest violet, so the glow reads as light
    a = np.asarray(im).astype(np.int16)
    m = ((a[..., 2] > 200) & (a[..., 0] > 150) & (a[..., 1] < 225)).astype(np.uint8) * 255
    halo = Image.fromarray(m).filter(ImageFilter.GaussianBlur(7))
    h = np.asarray(halo, np.float32)[..., None] / 255 * 0.55
    out = np.clip(a + h * np.array([150, 90, 255]), 0, 255).astype(np.uint8)
    return Image.fromarray(out)

if __name__ == '__main__' and len(sys.argv) > 4:      # stills only: anim.py ... out.png 20,33
    for F in map(int, sys.argv[4].split(',')): frame(F).save(OUT.replace('.png', f'_{F}.png'))
elif __name__ == '__main__':
    frames = [frame(F) for F in range(TOTAL)]
    pal = frames[0].quantize(colors=255, method=Image.Quantize.MEDIANCUT)
    q = [fr.quantize(palette=pal, dither=Image.Dither.NONE) for fr in frames]
    q[0].save(OUT, save_all=True, append_images=q[1:], duration=round(1000 / FPS), loop=0, disposal=1)
    sheet = Image.new('RGB', (4 * 320, 2 * 280))
    for i, F in enumerate([5, 10, 20, 33, 40, 44, 50, 96]):
        sheet.paste(frames[F].resize((320, 280)), ((i % 4) * 320, (i // 4) * 280))
    sheet.save(OUT.replace('.gif', '_sheet.png'))

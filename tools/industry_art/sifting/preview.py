"""python3 preview.py <assets> <vanilla textures> <out folder> [gif]"""
import math, os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview'); sys.path.insert(0, H + '/../crucible')
from zview import *
A, V, OUT = sys.argv[1:4]; M = A + '/models/block/'; R = {'aof_industry': A + '/textures', 'minecraft': V}; REF = 'aof_industry:block/sifting'
IRON = (.86, .68, .57)
def turnz(deg, cx, cy):
    c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg))
    return lambda p: (cx + (p[0] - 8) * c - (p[1] - 8) * s, cy + (p[0] - 8) * s + (p[1] - 8) * c, p[2])
def tip(deg, y=10, z=8):
    a = math.radians(deg); c, s = math.cos(a), math.sin(a)
    return lambda p: (p[0], y + (p[1] - y) * c + (p[2] - z) * s, z + (p[2] - z) * c - (p[1] - y) * s)
def put(s, name, move, rgb=None):
    if rgb is None: return s.model(M + name + '.json', A + '/models', move)
    keep = s.tex(REF); t = keep.copy(); t[..., :3] *= np.array(rgb); s.cache[REF] = t; s.model(M + name + '.json', A + '/models', move); s.cache[REF] = keep
def crusher(s, o, t=0, lit=True, ore=True):
    put(s, 'crusher' + ('_on' if lit else ''), o); a = t * 4
    put(s, 'crusher_drum', chain(turnz(-a, 4.75, 9), o)); put(s, 'crusher_drum', chain(turnz(a + 22.5, 11.25, 9), o))
    if ore: put(s, 'crusher_ore', o, IRON); put(s, 'tray_crushed', o, IRON)
def table(s, o, i=0):
    put(s, 'sifting_table', o)
    if i is not None: put(s, f'sifting_bed_{i}', o)
def sifter(s, o, t=0, lit=True):
    put(s, 'sifter' + ('_on' if lit else ''), o); put(s, 'sifter_sieve', chain(tip(9 + 2.5 * math.sin(t)), o)); put(s, 'tray_crushed', o, IRON)
if __name__ == '__main__':
    W = Image.new('RGB', (1620, 1130), (139, 139, 139)); s0 = shift(0, 0, 0)
    for i, f in enumerate((crusher, lambda s, o: table(s, o, 2), sifter)):
        s = Scene(R, 21, (540, 560), (8, 8, 8), 35, 27); f(s, s0); W.paste(s.image(), (540 * i, 0))
    for i in range(4): s = Scene(R, 12, (270, 300), (8, 9, 8), 25, 48); table(s, s0, i); W.paste(s.image(), (270 * i, 570))
    for i, n in enumerate(('iron', 'gold', 'copper', 'moonsilver')):
        p = f'{V}/item/raw_{n}.png' if n != 'moonsilver' else f'{A}/textures/item/raw_moonsilver.png'
        for j, q in enumerate((p, f'{A}/textures/item/crushed_{n}.png')):
            im = Image.open(q).convert('RGBA').crop((0, 0, 16, 16)); b = im.resize((112, 112), 0); W.paste(b, (1100 + i * 125, 590 + j * 125), b); m = im.resize((32, 32), 0); W.paste(m, (1140 + i * 125, 850 + j * 40), m)
    W = W.crop((0, 0, 1620, 940))
    s = Scene(R, 26, (540, 560), (8, 8, 8), 12, 12); crusher(s, s0); c = s.image()
    W.save(OUT + '/ch6_look.png')
    c.save(OUT + '/ch6_front.png')
    if len(sys.argv) > 4:
        fr = []
        for i in range(48):
            F = Image.new('RGB', (1260, 440), (139, 139, 139))
            for k, f in enumerate((lambda s: crusher(s, s0, i * 45 / 48 * 2 / 4), lambda s: table(s, s0, min(3, i // 11)), lambda s: sifter(s, s0, i * math.pi / 4))):
                s = Scene(R, 16.5, (420, 440), (8, 8, 8), 24, 22); f(s); F.paste(s.image(), (420 * k, 0))
            fr.append(F.quantize(160))
        fr[0].save(OUT + '/ch6_moving.gif', save_all=True, append_images=fr[1:], duration=70, loop=0)

"""The crucible's look and its pour:  python3 preview.py <assets> <vanilla textures> <out folder>"""
import math, os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview'); sys.path.insert(0, H + '/../pipe')
from zview import *
A, V, OUT = sys.argv[1:4]; M = A + '/models/block/'; R = {'aof_industry': A + '/textures', 'minecraft': V}
def tip(deg):
    a = math.radians(deg); c, s = math.cos(a), math.sin(a)
    return lambda p: (p[0], 14 + (p[1] - 14) * c + (p[2] - 8) * s, 8 + (p[2] - 8) * c - (p[1] - 14) * s)
ease = lambda t: t * t * (3 - 2 * t)
def angle(t):
    """Leans back as the weight shifts, tips over, sways while it pours, swings home past level and settles."""
    if t < 6: return -4 * math.sin(math.pi / 2 * t / 6)
    if t < 24: return -4 + 46 * ease((t - 6) / 18)
    if t < 48: return 42 + 1.2 * math.sin((t - 24) * .45)
    if t < 62: return 42 + 1.2 * math.sin(24 * .45) - 47 * ease((t - 48) / 14)
    return -4 * math.exp(-(t - 62) / 5) * math.cos((t - 62) * .55)
def mix(a, b, t): return tuple(a[i] + (b[i] - a[i]) * t for i in range(3))
HOT, WARM, STEEL = (1.0, .66, .2), (.86, .26, .08), (.47, .53, .6)
def tinted(s, name, rgb, move):
    ref = 'aof_industry:block/alloy_crucible'; keep = s.tex(ref); t = keep.copy(); t[..., :3] *= np.array(rgb); s.cache[ref] = t
    s.model(M + name + '.json', A + '/models', move); s.cache[ref] = keep
def draw(s, t, at=(0, 0, 0), lit=True):
    o = shift(*at); a = angle(t) if t is not None else 0
    s.model(M + ('alloy_crucible_on' if lit else 'alloy_crucible') + '.json', A + '/models', o); s.model(M + 'alloy_crucible_pot.json', A + '/models', chain(tip(a), o))
    if t is None:
        if lit: tinted(s, 'alloy_crucible_melt', HOT, o)
        return
    left = 1 - max(0, min(1, (t - 19) / 27))
    if left > .05: tinted(s, 'alloy_crucible_melt', HOT, chain(shift(0, -3 * (1 - left), 0), tip(a), o))
    if 19 <= t < 47:                                                     # from the lip down into the mould
        x, y, z = tip(a)((8, 15, 2)); y = y - .4; low = max(7.2, y - (t - 18) * 1.6) if t < 24 else 7.2
        thin = 1 if t < 43 else .5
        tinted(s, 'alloy_crucible_stream', HOT, chain(lambda p: (8 + (p[0] - 8) * thin, low + p[1] / 4 * (y - low), z - .5 + p[2]), o))
    full = max(0, min(1, (t - 21) / 25))
    if full > 0:
        cool = max(0, min(1, (t - 52) / 50)); col = mix(HOT, WARM, min(1, cool * 2)) if cool < .5 else mix(WARM, STEEL, cool * 2 - 1)
        tinted(s, 'alloy_crucible_cast', col, chain(shift(0, -1.4 * (1 - full), 0), o))
if __name__ == '__main__':
    W = Image.new('RGB', (1500, 1020), (139, 139, 139))
    for i, (t, lit, yaw) in enumerate(((None, False, 35), (None, True, 35), (34, True, 35))):
        s = Scene(R, 20, (500, 520), (8, 8, 8), yaw, 26); draw(s, t, lit=lit); W.paste(s.image(), (500 * i, 0))
    s = Scene(R, 11, (900, 480), (-6, 8, 8), 30, 24); draw(s, None, (0, 0, 0))
    for n, x in (('hearth_smelter', -18), ('sorting_crate', -36)): s.model(f'{M}{n}.json', A + '/models', shift(x, 0, 0))
    W.paste(s.image(), (0, 530))
    for i, n in enumerate(('steel_ingot', 'steel_plate', 'steel_gear', 'iron', 'emberbrass_ingot', 'moonsilver_ingot')):
        p = V + '/item/iron_ingot.png' if n == 'iron' else f'{A}/textures/item/{n}.png'; im = Image.open(p).convert('RGBA').crop((0, 0, 16, 16))
        big = im.resize((128, 128), 0); W.paste(big, (930 + (i % 3) * 180, 560 + (i // 3) * 190), big); sm = im.resize((32, 32), 0); W.paste(sm, (930 + (i % 3) * 180 + 135, 650 + (i // 3) * 190), sm)
    W.save(OUT + '/crucible_look.png')
    if len(sys.argv) > 4:
        fr = []
        for i in range(0, 130, 2):
            s = Scene(R, 24, (560, 560), (8, 8, 8), 38, 26); draw(s, i if i < 124 else None); fr.append(s.image().quantize(160))
        fr[0].save(OUT + '/crucible_pour.gif', save_all=True, append_images=fr[1:], duration=100, loop=0)

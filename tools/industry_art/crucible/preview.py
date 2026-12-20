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
def draw(s, t, at=(0, 0, 0), lit=True, pot=1., hop=None):
    """t: ticks into a pour, or None at rest. pot: how full it is before this ingot (4 ingots a batch). hop: ticks since the ingot popped out."""
    o = shift(*at); a = angle(t) if t is not None else 0
    s.model(M + ('alloy_crucible_on' if lit else 'alloy_crucible') + '.json', A + '/models', o); s.model(M + 'alloy_crucible_pot.json', A + '/models', chain(tip(a), o))
    if t is None:
        if lit: tinted(s, 'alloy_crucible_melt', HOT, chain(lambda p: (p[0], 11.1 + 2.9 * pot, p[2]), o))
        return
    left = pot - .25 * max(0, min(1, (t - 19) / 27))                            # how much is still in the pot
    if left > 0:                                                         # its surface stays level while the pot turns round it
        th = math.radians(max(0, a)); up = max(0, min(1, a / 42)); rest = 11.1 + 2.9 * left; front = rest + (15.25 - rest) * up; k = 1 + (.25 + .75 * left - 1) * up
        tinted(s, 'alloy_crucible_melt', HOT, chain(lambda p: (p[0], front - math.tan(th) * (p[2] - 6) * k, 6 + (p[2] - 6) * k), tip(a), o))
    if 18 <= t < 48:
        run = min(1, (t - 18) / 3); thin = 1 if t < 43 else max(.35, 1 - (t - 43) / 7)
        tinted(s, 'alloy_crucible_flow', HOT, chain(lambda p: (8 + (p[0] - 8) * thin, p[1], 6 - (6 - p[2]) * run), tip(a), o))     # out along the spout
        if t >= 21:                                                      # and off its front edge, into the mould
            x, y, z = tip(a)((8, 15.5, 2)); y += .4; low = max(7.1, y - .45 * (t - 20) ** 2); top = y if t < 46 else y - (t - 45) * 1.3
            tinted(s, 'alloy_crucible_stream', HOT, chain(lambda p: (8 + (p[0] - 8) * thin, low + p[1] / 4 * (top - low), z - .7 + p[2] * .9), o))
    full = max(0, min(1, (t - 24) / 24))
    if full > 0:
        cool = max(0, min(1, (t - 52) / 38)); col = mix(HOT, WARM, min(1, cool * 2)) if cool < .5 else mix(WARM, STEEL, cool * 2 - 1)
        up, out = (0, 0) if hop is None else (max(0, 1.5 * hop - .075 * hop * hop), -.45 * hop)
        tinted(s, 'alloy_crucible_cast', col, chain(shift(0, -1.4 * (1 - full) + up, out), o))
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
        for pot in (1., .75):                                            # one ingot, popped out, then the next
            for i in range(0, 118, 2):
                s = Scene(R, 24, (560, 560), (8, 8, 8), 38, 26); draw(s, min(i, 98), pot=pot, hop=i - 98 if 98 < i < 112 else None) if i < 112 else draw(s, None, pot=pot - .25)
                fr.append(s.image().quantize(160))
        fr[0].save(OUT + '/crucible_pour.gif', save_all=True, append_images=fr[1:], duration=100, loop=0)

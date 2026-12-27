"""Checks that no two dragon types' key items are too close in colour (Ice and Fire's three and our four).
Each item is described by three tones (its darker, middle and brighter coloured pixels), so two-tone metals aren't
averaged into a third colour; distance is the mean CIE Lab delta E between matching tones. Under 13 is too close
(dark materials read apart by hue at smaller distances; always look at the sheets too)."""
import sys, numpy as np
from PIL import Image
from forge_concepts import TYPES, recolour, shared_mask
T = sys.argv[1] if len(sys.argv) > 1 else '/tmp/iaf/assets/iceandfire/textures'
def lab(rgb):
    c = rgb / 255; c = np.where(c > .04045, ((c + .055) / 1.055) ** 2.4, c / 12.92)
    M = np.array([[.4124, .3576, .1805], [.2126, .7152, .0722], [.0193, .1192, .9505]]); xyz = c @ M.T / np.array([.9505, 1, 1.089])
    f = np.where(xyz > .008856, np.cbrt(xyz), 7.787 * xyz + 16 / 116); return np.array([116 * f[1] - 16, 500 * (f[0] - f[1]), 200 * (f[1] - f[2])])
def tones(px):
    L = px @ np.array([.3, .59, .11]); o = np.argsort(L); n = len(o)
    return np.array([lab(px[o[int(n * a):max(int(n * a) + 1, int(n * b))]].mean(0)) for a, b in ((0, .35), (.35, .7), (.7, 1))])
ITEMS = {'dragonsteel': ('item/dragonsteel_{}_ingot.png', 'metal'), 'forge bricks': ('block/dragonforge_{}_brick.png', 'stone'),
         'forge core': ('block/dragonforge_{}_core.png', 'stone'), 'blood': ('item/{}_dragon_blood.png', 'blood'), 'heart': ('item/{}_dragon_heart.png', 'blood')}
bad = 0
for item, (pat, key) in ITEMS.items():
    cols = {}
    for t in ('fire', 'ice', 'lightning'):
        a = np.asarray(Image.open(f'{T}/' + pat.format(t)).convert('RGBA')).astype(float); a = a[:a.shape[1]]
        m = (a[..., 3] > 8) & ~shared_mask(f'{T}/' + pat, t); cols['Ice and Fire ' + t] = tones(a[m][:, :3])
    for n, ty in TYPES.items():
        st = ty[key] + ([tuple(int(c + (255 - c) * .35) for c in ty['blood'][2])] if key == 'blood' else [])
        im = np.asarray(recolour(f'{T}/' + pat.format(ty['base']), st, ty['fire'] if item == 'forge core' else None, keep=shared_mask(f'{T}/' + pat, ty['base']))).astype(float)
        m = (im[..., 3] > 8) & ~shared_mask(f'{T}/' + pat, ty['base']); cols[n] = tones(im[m][:, :3])
    names = list(cols); pairs = sorted((np.linalg.norm(cols[a] - cols[b], axis=1).mean(), a, b) for i, a in enumerate(names) for b in names[i + 1:])
    close = [p for p in pairs if p[0] < 13]; bad += len(close)
    print(f'{item:13s}', 'TOO CLOSE: ' + '; '.join(f'{a} vs {b}: {d:.0f}' for d, a, b in close) if close else f'OK (closest: {pairs[0][1]} vs {pairs[0][2]}, {pairs[0][0]:.0f})')
sys.exit(1 if bad else 0)

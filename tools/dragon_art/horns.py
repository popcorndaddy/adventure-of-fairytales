"""Solid horn textures for the dragon model extras (owner, 26 Dec 22:06: the swept-back horns' undersides showed empty).

Ice and Fire paints only part of its horn texture area, and nothing at all on young dragons, so extras that borrowed
those pixels had holes. Each extra horn part now gets its own place in a small texture, painted on every face. Its
colours come from the real horns of each dragon colour (and our rare skins), so the extras match the base horns.

python3 tools/dragon_art/horns.py <iceandfire textures/models dir>
Writes buddies-mod/res/assets/aof_buddies/textures/dragon/extras/horn/<folder>_<colour>.png and updates the parts'
uv and texture in dragon_extras/<folder>.json (the first run takes the old uv as where to sample the horn colours).
"""
import json, os, re, sys, colorsys, random
from PIL import Image

ROOT = os.path.join(os.path.dirname(__file__), '..', '..', 'buddies-mod', 'res', 'assets', 'aof_buddies')
W, H = 32, 32

def lum(c): return .3 * c[0] + .59 * c[1] + .11 * c[2]

def palette(tex, regions):
    """Four horn tones (dark, mid, light, tip) from the opaque horn pixels of a stage-5 texture."""
    im = Image.open(tex).convert('RGBA'); sx, sy = im.width / 256, im.height / 128
    px = []
    for (u, v, w, h) in regions:
        c = im.crop((int(u * sx), int(v * sy), int((u + w) * sx), int((v + h) * sy)))
        px += [p[:3] for p in c.get_flattened_data() if p[3] > 200]
    if not px: return None
    px.sort(key=lum)
    q = lambda f: px[min(len(px) - 1, int(f * len(px)))]
    tones = [q(.12), q(.45), q(.75), q(.95)]
    # nudge the top tones slightly warmer and the dark one slightly cooler, like a hand-shaded material
    def shift(c, dh, dl):
        h, l, s = colorsys.rgb_to_hls(*[x / 255 for x in c]); r = colorsys.hls_to_rgb((h + dh) % 1, max(0, min(1, l + dl)), s)
        return tuple(int(x * 255) for x in r)
    return [shift(tones[0], .01, -.04), tones[1], shift(tones[2], -.008, .02), shift(tones[3], -.012, .05)]

def faces(dims):
    """Box UV faces as (x, y, w, h, kind, along): along = which face axis runs down the horn's length (z)."""
    w, h, d = dims
    return [(d, 0, w, d, 'top', 'v'), (d + w, 0, w, d, 'bottom', 'v'),
            (0, d, d, h, 'side', 'u'), (d, d, w, h, 'end0', None), (d + w, d, d, h, 'side', 'u'), (2 * d + w, d, w, h, 'end1', None)]

def pack(parts):
    """Shelf-pack every part's box UV area into W x H."""
    x = y = row = 0; out = {}
    for p in sorted(parts, key=lambda p: -(p['dims'][1] + p['dims'][2])):
        w, h, d = p['dims']; bw, bh = 2 * (w + d), d + h
        if x + bw > W: x, y, row = 0, y + row, 0
        out[p['name']] = [x, y]; x += bw; row = max(row, bh)
    assert y + row <= H, 'horn atlas too small'
    return out

def paint(img, part, uv, tones, seed):
    rnd = random.Random(seed)
    w, h, d = part['dims']; u0, v0 = uv
    for (fx, fy, fw, fh, kind, along) in faces(part['dims']):
        for j in range(fh):
            for i in range(fw):
                if along == 'v': t = (j + .5) / fh           # top/bottom faces: v runs along the length
                elif along == 'u': t = (i + .5) / fw if kind == 'side' and fx == 0 else 1 - (i + .5) / fw
                else: t = 1.0 if kind == 'end1' else 0.0     # the far end is the tip
                if part.get('tipward') is False: t = 1 - t
                k = 1 + t * 1.9 + (rnd.random() - .5) * .5   # base mid tone, toward the light tip
                if kind == 'bottom': k -= .9                 # undersides a shade darker, like vanilla horn and bone
                edge = (along == 'v' and (i == 0 or i == fw - 1) and fw > 1) or (along == 'u' and (j == fh - 1) and fh > 1)
                if edge: k -= .6
                k = max(0, min(3, k)); a = int(k); f = k - a; b = min(3, a + 1)
                c = tuple(int(tones[a][n] * (1 - f) + tones[b][n] * f) for n in range(3))
                img.putpixel((u0 + fx + i, v0 + fy + j), c + (255,))

def main(models):
    for folder in ('firedragon', 'lightningdragon', 'icedragon'):
        jp = os.path.join(ROOT, 'dragon_extras', folder + '.json'); spec = json.load(open(jp))
        parts = [p for p in spec['parts'] if p.get('tex', 'dragon') in ('dragon', 'horn') and 0 not in p['dims']]
        if not parts: continue
        regions = [p.get('sampleUv', p['uv']) for p in parts]
        regions = [(r[0], r[1], 2 * (p['dims'][0] + p['dims'][2]), p['dims'][2] + p['dims'][1]) for r, p in zip(regions, parts)]
        uvs = pack(parts)
        bases = sorted({re.sub(r'_\d+$', '', f[:-4]) for f in os.listdir(os.path.join(models, folder)) if re.search(r'_5\.png$', f)})
        ours = os.path.join(ROOT, 'textures', 'dragon', folder)
        skins = sorted({re.sub(r'_\d+$', '', f[:-4]) for f in os.listdir(ours) if re.search(r'_5\.png$', f)}) if os.path.isdir(ours) else []
        made = 0
        for base, tex in [(b, os.path.join(models, folder, b + '_5.png')) for b in bases] + [(s, os.path.join(ours, s + '_5.png')) for s in skins]:
            tones = palette(tex, regions)
            if not tones: continue
            img = Image.new('RGBA', (W, H), (0, 0, 0, 0))
            for p in parts: paint(img, p, uvs[p['name']], tones, hash((folder, p['name'])) & 0xffff)
            os.makedirs(os.path.join(ROOT, 'textures', 'dragon', 'extras', 'horn'), exist_ok=True)
            img.save(os.path.join(ROOT, 'textures', 'dragon', 'extras', 'horn', f'{folder}_{base}.png')); made += 1
        for p in parts:
            p.setdefault('sampleUv', p['uv']); p['uv'] = uvs[p['name']]; p['tex'] = 'horn'
        spec.setdefault('textures', {})['horn'] = {'path': 'aof_buddies:textures/dragon/extras/horn/' + folder + '_{colour}.png', 'size': [W, H]}
        json.dump(spec, open(jp, 'w'), indent=1)
        print(folder, len(parts), 'parts,', made, 'colours')

if __name__ == '__main__': main(sys.argv[1])

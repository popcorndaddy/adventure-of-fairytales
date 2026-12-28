"""Preview a built chapter the way the questbook draws it: our background tile, the glow, the connection lines, our
coloured quest shapes with each quest's real icon, the banner and the section labels. For previews only.

Usage: python3 preview.py <chapter key> <kubejs assets dir> <out.png> --roots <dirs with assets/...>... [--font json]"""
import sys, os, math, argparse, importlib.util
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import item_render as R

ap = argparse.ArgumentParser(); ap.add_argument('key'); ap.add_argument('assets'); ap.add_argument('out')
ap.add_argument('--roots', nargs='+', required=True); ap.add_argument('--font'); A = ap.parse_args()

spec = importlib.util.spec_from_file_location('c', os.path.join(HERE, 'chapters', A.key + '.py'))
m = importlib.util.module_from_spec(spec); spec.loader.exec_module(m); ch = m.CHAPTER
if A.font: ch.finish(A.font, A.assets)

W, H = 1920, 1080
xs = [q.x for q in ch.quests]; ys = [q.y for q in ch.quests]
# fit the tree (plus room for the banner on top) to the screen, as you would zoom in game
U = min(W * 0.8 / (max(xs) - min(xs) + 4), H * 0.78 / (max(ys) - min(ys) + 5.5))
ox = W / 2 - (min(xs) + max(xs)) / 2 * U
oy = H / 2 - (min(ys) + max(ys)) / 2 * U + 1.4 * U
def P(x, y): return (ox + x * U, oy + y * U)

img = Image.new('RGBA', (W, H))
tile = Image.open(os.path.join(A.assets, 'aof/textures/quests/background.png')).convert('RGBA').resize((128, 128), Image.NEAREST)
for x in range(0, W, 128):
    for y in range(0, H, 128): img.paste(tile, (x, y))

def image_at(path, x, y, w, h, smooth=False):
    ns, _, p = path.partition(':')
    f = os.path.join(A.assets, ns, p)
    if not os.path.exists(f): return
    im = Image.open(f).convert('RGBA').resize((max(1, round(w * U)), max(1, round(h * U))), Image.LANCZOS if smooth else Image.NEAREST)
    cx, cy = P(x, y); img.alpha_composite(im, (round(cx - im.width / 2), round(cy - im.height / 2)))

for im in sorted(ch.images, key=lambda i: i.get('order', 0)):
    if im.get('order', 0) < 0: image_at(im['image'], im['x'], im['y'], im['w'], im['h'], smooth=True)

# connection lines (FTB's not-done colour from our theme), drawn under the quests
dr = ImageDraw.Draw(img)
pos = {q.key: q for q in ch.quests}
for q in ch.quests:
    for dkey in q.deps:
        dq = pos.get(dkey.split('/')[-1])
        if not dq: continue
        a, b = P(dq.x, dq.y), P(q.x, q.y)
        dr.line([a, b], fill=(200, 160, 112, 200), width=max(3, round(U * 0.17)))

for q in ch.quests:
    col = ch.colour_of(q)
    d = os.path.join(A.assets, 'ftbquests/textures/shapes', f'aof_{col}_{q.shape}')
    s = round(U * q.size)
    cx, cy = P(q.x, q.y)
    for part in ('background', 'outline'):
        t = Image.open(os.path.join(d, part + '.png')).convert('RGBA').resize((s, s), Image.LANCZOS)
        img.alpha_composite(t, (round(cx - s / 2), round(cy - s / 2)))
    ic = R.icon(q.icon, round(s * 0.62), A.roots) if q.icon else None
    if ic is not None: img.alpha_composite(ic, (round(cx - ic.width / 2), round(cy - ic.height / 2)))

for im in ch.images:
    if im.get('order', 0) >= 0: image_at(im['image'], im['x'], im['y'], im['w'], im['h'])
img.convert('RGB').save(A.out)

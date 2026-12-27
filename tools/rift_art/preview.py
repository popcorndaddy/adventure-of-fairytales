"""Draws the rift from RiftMotion's own samples (tools/bench/javatest/run_rift.sh <file>), for the owner's review:
a contact sheet of the open and close beats and a GIF. Look only: the game draws it with the End-portal void inside
and glowing edges; this approximates that on a plain backdrop."""
import sys, math, random
from PIL import Image, ImageDraw, ImageFilter

S = 120          # pixels per block
W, H = 220, 300
def frame(pts, glow, scale=1.0):
    big = Image.new('RGBA', (W * 2, H * 2), (0, 0, 0, 0))
    poly = [(W + x * S * 2, H * 2 - 40 - y * S * 2) for x, y in pts]
    if len(poly) < 3: return Image.new('RGBA', (W, H), (0, 0, 0, 0))
    halo = Image.new('RGBA', big.size, (0, 0, 0, 0)); d = ImageDraw.Draw(halo)
    d.line(poly + [poly[0]], fill=(170, 70, 255, int(min(255, 200 * glow))), width=40)
    halo = halo.filter(ImageFilter.GaussianBlur(26))
    inner = Image.new('RGBA', big.size, (0, 0, 0, 0)); d = ImageDraw.Draw(inner)
    d.polygon(poly, fill=(22, 10, 40, 255))
    stars = Image.new('RGBA', big.size, (0, 0, 0, 0)); ds = ImageDraw.Draw(stars); r = random.Random(4)
    for _ in range(120):
        x, y = r.randrange(big.size[0]), r.randrange(big.size[1]); c = r.choice([(120, 200, 190), (170, 120, 230), (230, 220, 255)])
        ds.rectangle([x, y, x + 2, y + 2], fill=c + (255,))
    mask = inner.split()[3]
    stars.putalpha(Image.eval(mask, lambda v: v))
    edge = Image.new('RGBA', big.size, (0, 0, 0, 0)); de = ImageDraw.Draw(edge)
    rim = Image.new('RGBA', big.size, (0, 0, 0, 0)); dr = ImageDraw.Draw(rim)
    dr.line(poly + [poly[0]], fill=(225, 95, 255, 255), width=max(4, int(16 * min(1.3, glow))))
    rim = rim.filter(ImageFilter.GaussianBlur(4))
    de.line(poly + [poly[0]], fill=(255, 235, 255, 255), width=max(2, int(5 * min(1.3, glow))))
    edge2 = rim
    out = Image.new('RGBA', big.size, (0, 0, 0, 0))
    for layer in (halo, inner, stars, edge2, edge): out.alpha_composite(layer)
    return out.resize((W, H), Image.LANCZOS)

def main(samples, out_png, out_gif):
    rows = []
    for line in open(samples):
        kind, t, g, pts = line.split(' ', 3)
        v = [float(x) for x in pts.strip().strip(',').split(',')]
        rows.append((kind, float(t), float(g), list(zip(v[0::2], v[1::2]))))
    bg = (58, 74, 60, 255)                                 # a dusky grass-green backdrop, like standing in a field at dusk
    pick = [r for r in rows if r[0] == 'open' and int(r[1]) % 3 == 0][:14] + [r for r in rows if r[0] == 'close' and int(r[1]) % 2 == 0]
    cols = 7; sheet = Image.new('RGBA', (cols * W, ((len(pick) + cols - 1) // cols) * (H + 24)), bg); d = ImageDraw.Draw(sheet)
    for i, (k, t, g, p) in enumerate(pick):
        x, y = (i % cols) * W, (i // cols) * (H + 24)
        sheet.alpha_composite(frame(p, g), (x, y + 24))
        d.text((x + 8, y + 6), f"{'opening' if k == 'open' else 'closing'} tick {int(t)}", fill=(235, 235, 235))
    sheet.convert('RGB').save(out_png)
    frames = []
    for k, t, g, p in rows + [r for r in rows if r[0] == 'open' and r[1] >= 30] * 1:
        f = Image.new('RGBA', (W, H), bg); f.alpha_composite(frame(p, g)); frames.append(f.convert('P', palette=Image.ADAPTIVE))
    frames = [Image.new('RGBA', (W, H), bg).convert('P', palette=Image.ADAPTIVE)] * 6 + frames
    frames[0].save(out_gif, save_all=True, append_images=frames[1:], duration=50, loop=0)

if __name__ == '__main__':
    main(*sys.argv[1:4])

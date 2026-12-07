import sys, glob, os, colorsys
from PIL import Image
def stats(p):
    im = Image.open(p).convert("RGBA")
    if im.height > im.width: im = im.crop((0, 0, im.width, im.width))
    w, h = im.size; px = im.load()
    op = [(x, y) for y in range(h) for x in range(w) if px[x, y][3] > 0]
    if not op: return None
    cols = {px[x, y][:3] for x, y in op}
    edge = [(x, y) for x, y in op if any(not (0 <= x + dx < w and 0 <= y + dy < h) or px[x + dx, y + dy][3] == 0 for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))]
    lum = lambda c: 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2]
    el = [lum(px[p][:3]) for p in edge]; il = [lum(px[p][:3]) for p in op if p not in set(edge)]
    sat = lambda c: colorsys.rgb_to_hsv(*[v / 255 for v in c])[1]
    es = [sat(px[p][:3]) for p in edge]
    bb = im.getbbox()
    black = sum(1 for p in edge if lum(px[p][:3]) < 30) / max(1, len(edge))
    return dict(n=len(cols), cover=len(op), bbox=(bb[2] - bb[0], bb[3] - bb[1]), edge_lum=sum(el) / len(el), fill_lum=sum(il) / max(1, len(il)), edge_sat=sum(es) / len(es), black_edge=black)
if __name__ == "__main__":
    for p in sys.argv[1:]:
        s = stats(p)
        if s: print(f"{os.path.basename(p)[:-4]:26s} colors={s['n']:2d} px={s['cover']:3d} bbox={s['bbox']} edgeL={s['edge_lum']:5.1f} fillL={s['fill_lum']:5.1f} edgeSat={s['edge_sat']:.2f} blackEdge={s['black_edge']:.2f}")

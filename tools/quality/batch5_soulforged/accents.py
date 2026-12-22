"""Soulforged raised 3D pieces on the worn armour (horns, spine, shoulder spikes, kneecaps, toe caps),
with their 64x32 texture. The same table writes the Java model and draws the preview."""
from PIL import Image
from sf import PAL

TEX = Image.new('RGBA', (64, 32), (0, 0, 0, 0)); GLOW = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
def fill(img, x0, y0, w, h, tone, edge=None):
    p = img.load()
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            c = tone
            if edge and (y == y0 + h - 1 or x == x0 + w - 1) and w > 1 and h > 1: c = edge
            p[x, y] = PAL[c] + (255,)
def paint_box(u, v, w, h, d, side, top, front=None, bottom=None, edge=None):
    fill(TEX, u + d, v, w, d, top); fill(TEX, u + d + w, v, w, d, bottom or side)
    fill(TEX, u, v + d, d, h, side, edge); fill(TEX, u + d, v + d, w, h, front or side, edge)
    fill(TEX, u + d + w, v + d, d, h, side, edge); fill(TEX, u + 2 * d + w, v + d, w, h, side, edge)

# texture regions: (u, v) -> painted box of size (w, h, d)
paint_box(0, 0, 2, 2, 2, 'c', 'd', 'd', 'b', 'b')      # horn base / middle (bone)
paint_box(8, 0, 1, 2, 1, 'c', 'e', 'd', 'b')           # horn tip pieces
paint_box(12, 0, 1, 1, 1, 'd', 'e', 'e', 'c')          # horn point
paint_box(16, 0, 2, 1, 1, 'h', 'i', 'j', 'g')          # brow gem (glow)
paint_box(22, 0, 2, 1, 1, 'c', 'd', 'd', 'b')          # vertebra
paint_box(28, 0, 1, 6, 1, 'c', 'd', 'd', 'b')          # sternum ridge
paint_box(0, 6, 6, 2, 7, '4', '6', '5', '2', '3')      # pauldron (purple plate)
fill(TEX, 7, 6, 6, 1, 'd'); fill(TEX, 7, 13, 6, 1, 'c')  # bone trim along the pauldron top and front
paint_box(32, 0, 1, 2, 1, 'c', 'e', 'd', 'b')          # shoulder spike
paint_box(36, 0, 3, 3, 1, 'c', 'd', 'd', 'b', 'b')     # kneecap
p = TEX.load(); p[38, 2] = PAL['h'] + (255,)           # soul eye in the kneecap
paint_box(26, 8, 5, 2, 2, 'c', 'd', 'd', 'b', 'b')     # toe cap
paint_box(44, 0, 1, 3, 1, 'c', 'd', 'd', 'b')          # heel spike
paint_box(48, 0, 2, 3, 2, 'c', 'd', 'd', 'b', 'b')     # horn rise
paint_box(56, 0, 2, 3, 1, 'c', 'e', 'd', 'b', 'c')     # horn curl
gp, tp = GLOW.load(), TEX.load()
for y in range(32):
    for x in range(64):
        c = tp[x, y]
        if c[3] and c[:3] in (PAL['g'], PAL['h'], PAL['i'], PAL['j']): gp[x, y] = c

# parts: name -> list of (texOffs, (x, y, z), (w, h, d), mirror) in Minecraft model space (y down, front -z)
H = []
for s in (1, -1):
    m = s == -1
    X = lambda x, w: x if s == 1 else -x - w
    H += [((0, 0), (X(-6.8, 2), -6, -1), (2, 2, 2), m), ((48, 0), (X(-8.3, 2), -8.5, -1), (2, 3, 2), m),
          ((56, 0), (X(-8, 2), -11.2, -0.5), (2, 3, 1), m), ((8, 0), (X(-6.4, 1), -12.4, -0.5), (1, 2, 1), m),
          ((12, 0), (X(-5.4, 1), -12.6, -0.5), (1, 1, 1), m)]
H.append(((16, 0), (-1, -6.2, -4.75), (2, 1, 1), False))
PARTS = {
    'head': H,
    'body': [((22, 0), (-1, 1 + 2.5 * i, 2.4), (2, 1, 1), False) for i in range(4)] +
            [((28, 0), (-0.5, 1.2, -3.45), (1, 6, 1), False)],
    'right_arm': [((0, 6), (-4.6, -3.6, -3.6), (6, 2, 7), False)] +
                 [((32, 0), (-3, -5.4 if i == 1 else -4.9, -2.5 + 2 * i), (1, 2, 1), False) for i in range(3)],
    'left_arm': [((0, 6), (-1.4, -3.6, -3.6), (6, 2, 7), True)] +
                [((32, 0), (2, -5.4 if i == 1 else -4.9, -2.5 + 2 * i), (1, 2, 1), True) for i in range(3)],
    'right_knee': [((36, 0), (-1.5, 4.0, -3.4), (3, 3, 1), False)],
    'left_knee': [((36, 0), (-1.5, 4.0, -3.4), (3, 3, 1), True)],
    'right_boot': [((26, 8), (-2.6, 10.0, -3.8), (5, 2, 2), False), ((44, 0), (-0.5, 7.6, 2.4), (1, 3, 1), False)],
    'left_boot': [((26, 8), (-2.4, 10.0, -3.8), (5, 2, 2), True), ((44, 0), (-0.5, 7.6, 2.4), (1, 3, 1), True)],
}
PIVOT = {'head': (0, 0), 'body': (0, 0), 'right_arm': (-5, 2), 'left_arm': (5, 2),
         'right_knee': (-1.9, 12), 'left_knee': (1.9, 12), 'right_boot': (-1.9, 12), 'left_boot': (1.9, 12)}
SLOT = {'head': 'helmet', 'body': 'chestplate', 'right_arm': 'chestplate', 'left_arm': 'chestplate',
        'right_knee': 'leggings', 'left_knee': 'leggings', 'right_boot': 'boots', 'left_boot': 'boots'}

def draw(sc, slots=('helmet', 'chestplate', 'leggings', 'boots')):
    from armor3d import box_faces
    for part, boxes in PARTS.items():
        if SLOT[part] not in slots: continue
        px, py = PIVOT[part]
        for (u, v), (x, y, z), (w, h, d), m in boxes:
            lo = (x + px, 24 - (py + y + h), -(z + d)); hi = (x + px + w, 24 - (py + y), -z)
            f = box_faces(u, v, w, h, d, 1, m)
            # model space looks along -z; the preview faces +z, so front/back and the side faces swap
            f['south'], f['north'] = f['north'], f['south']
            sc.box(lo, hi, f, TEX); sc.box(lo, hi, f, GLOW, glow=True)

def java():
    def fmt(v): return ('%.2f' % v).rstrip('0').rstrip('.') + 'f'
    out = []
    for part, boxes in PARTS.items():
        chain = 'CubeListBuilder.create()'
        for (u, v), (x, y, z), (w, h, d), m in boxes:
            chain += ('.mirror(%s)' % ('true' if m else 'false')) + '.texOffs(%d, %d).addBox(%s, %s, %s, %d, %d, %d, z)' % (u, v, fmt(x), fmt(y), fmt(z), w, h, d)
        out.append('        r.addOrReplaceChild("%s", %s, PartPose.ZERO);' % (part, chain))
    return '\n'.join(out)

if __name__ == '__main__':
    import sys
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/b5'
    TEX.save(out + '/soulforged_accents.png'); GLOW.save(out + '/soulforged_accents_glow.png')
    print(java())

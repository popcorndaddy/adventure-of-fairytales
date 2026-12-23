"""Soulforged worn armour layers, built on the Stormforged layers: steel becomes purple, silver trims become bone,
lightning becomes soul fire; then the helmet visor and chest get their own soul motifs."""
from PIL import Image
from sf import PAL
from conv import ch
A = '/home/user/aof/mysticalbees-mod/res/assets/mysticalbees/textures/models/armor/'
GLOW = set('ghij')

def convert(name):
    im = Image.open(A + name).convert('RGBA'); px = im.load()
    out = Image.new('RGBA', im.size, (0, 0, 0, 0)); po = out.load()
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            p = px[x, y]
            if p[3] < 128: continue
            po[x, y] = PAL[ch(p[:3])] + (255,)
    return out

def stamp(img, x0, y0, rows):
    p = img.load()
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c != '.': p[x0 + x, y0 + y] = PAL[c] + (255,)

def glow_of(img):
    g = Image.new('RGBA', img.size, (0, 0, 0, 0)); pg = g.load(); p = img.load()
    inv = {v: k for k, v in PAL.items()}
    for y in range(img.size[1]):
        for x in range(img.size[0]):
            c = p[x, y]
            if c[3] and inv.get(c[:3]) in GLOW: pg[x, y] = c
    return g

CHEST = {
    'gem': ["...cd......dc...", "...bcdd..ddcb...", "....bcdoodcb....", "....bohiihob....", "....ohijjiho....",
            "....bohiihob....", ".....bohhob.....", "......bggb......", ".......bb......."],
    'skull': [".....oooooo.....", "....odeeeedo....", "...odeeeeeedo...", "...oeohddhoeo...", "...odhiddihdo...",
              "...oddeooeddo...", "....odcddcdo....", "....obobbobo....", ".....oooooo....."],
}

def build(chest='skull'):
    l1 = convert('stormforged_layer_1.png'); l2 = convert('stormforged_layer_2.png')
    inv = {v: k for k, v in PAL.items()}
    p1 = l1.load()
    def clear_glow(x0, y0, x1, y1, to):
        for y in range(y0, y1):
            for x in range(x0, x1):
                c = p1[x, y]
                if c[3] and inv.get(c[:3]) in GLOW: p1[x, y] = PAL[to] + (255,)
    clear_glow(16, 16, 32, 32, '1')      # Stormforged's cheek lightning
    clear_glow(40, 40, 56, 64, '3')      # Stormforged's chest lightning
    # helmet front (head front face at 16..32, 16..32): mirror the left half so the mask is symmetrical,
    # then two soul eyes centred either side of the middle, both looking straight ahead
    for y in range(16, 32):
        for x in range(16, 24):
            p1[47 - x, y] = p1[x, y]
    stamp(l1, 18, 21, [
        "oooo....oooo",
        "o1io....oi1o",
        "ohjo....ojho",
        "o1go....og1o",
        "oooo....oooo",
    ])
    # take the forearm glow off so it doesn't read as part of the chest
    for y in range(40, 64):
        for x in range(80, 112):
            c = p1[x, y]
            k = inv.get(c[:3]) if c[3] else None
            if k in ('g', 'h', 'i', 'j'): p1[x, y] = PAL['3'] + (255,)
    stamp(l1, 40, 42, CHEST[chest])
    return l1, l2

if __name__ == '__main__':
    import sys, math
    from armor3d import Scene, skin_body, wear
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/b5'
    l1, l2 = build()
    l1.save(out + '/soulforged_layer_1.png'); l2.save(out + '/soulforged_layer_2.png')
    g1, g2 = glow_of(l1), glow_of(l2); g1.save(out + '/soulforged_glow_1.png'); g2.save(out + '/soulforged_glow_2.png')
    o = Image.new('RGBA', (1200, 420), (139, 139, 139, 255))
    for i, yaw in enumerate((0.0, 0.7, math.pi)):
        sc = Scene(400, 11, yaw, 0.12, (0, 16, 0)); skin_body(sc); wear(sc, l1, l2, g1, g2); o.paste(sc.img, (i * 400, 10))
    o.save(out + '/soul_worn.png')

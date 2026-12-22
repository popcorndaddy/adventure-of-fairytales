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

def build():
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
    # helmet front (128x64 texture: head front face at 16..32, 16..32): soul eyes in the visor
    stamp(l1, 18, 22, [
        "..oooo....oooo..",
        ".o1hio....oih1o.",
        ".o1gjo....ojg1o.",
        "..oogo....ogoo..",
    ])
    # chest front (body front face at 40..56, 40..64): bone ribcage with soul light between the ribs
    # chest front (body front face at 40..56, 40..64): bone ribcage with soul light between the ribs
    stamp(l1, 40, 42, ['..bcccddddcccb..', '.b1gghcddchgg1b.', '.bccccddddccccb.', '..1gghcddchgg1..', '..bcccddddcccb..', '...1ghcddchg1...', '...bccddddccb...', '......cddc......', '......bccb......'])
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

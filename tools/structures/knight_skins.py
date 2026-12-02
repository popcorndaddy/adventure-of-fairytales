"""64x64 player-format skins for knights: faces with hair and beards, a padded gambeson with a coloured tabard."""
from PIL import Image
import random
def box(img, u, v, w, h, d, fn):
    """Fill one cuboid's six faces of a player-format UV box at (u,v) with fn(face, x, y)->rgba."""
    faces = {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h),
             'left': (u + d + w, v + d, d, h), 'back': (u + d + w + d, v + d, w, h)}
    for f, (x0, y0, fw, fh) in faces.items():
        for y in range(fh):
            for x in range(fw): img.putpixel((x0 + x, y0 + y), fn(f, x, y, fw, fh))
def jit(c, r, a=10): return tuple(max(0, min(255, v + r.randint(-a, a))) for v in c) + (255,)
def skin(seed, tabard, trim, skin_c, hair, beard, deserter=False):
    r = random.Random(seed); img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    gamb = (118, 100, 78) if not deserter else (62, 56, 50)
    def head(f, x, y, w, h):
        if f == 'top': return jit(hair, r, 8)
        if f == 'bottom': return jit(skin_c, r, 4)
        if f == 'front':
            if y <= 1: return jit(hair, r, 8)
            if y == 3 and x in (1, 6): return (240, 240, 240, 255)
            if y == 3 and x in (2, 5): return (60, 80, 120, 255) if not deserter else (60, 40, 30, 255)
            if y == 2 and 1 <= x <= 2 or y == 2 and 5 <= x <= 6: return jit(tuple(int(c * .6) for c in hair), r, 4)   # brows
            if beard and y >= 5: return jit(beard, r, 8) if not (y == 5 and 3 <= x <= 4) else (150, 90, 80, 255)
            if y == 6 and 3 <= x <= 4: return (140, 80, 70, 255)
            if y == 4 and 3 <= x <= 4: return jit(tuple(int(c * .85) for c in skin_c), r, 3)
            return jit(skin_c, r, 4)
        if f == 'back': return jit(hair, r, 8)
        return jit(hair if y < 4 else (beard if beard and y >= 5 else skin_c), r, 6)
    box(img, 0, 0, 8, 8, 8, head)
    def body(f, x, y, w, h):
        if f in ('front', 'back') and 1 <= x <= w - 2 and y >= 1:
            if f == 'front' and x in (3, 4) and 3 <= y <= 8 or f == 'front' and y == 5 and 2 <= x <= 5: return jit(trim, r, 6)   # emblem: a cross
            if y == 7 and f != 'front' or y == 7 and not (2 <= x <= 5): return (70, 50, 30, 255)            # belt
            return jit(tabard, r, 8)
        if y == 7: return (70, 50, 30, 255)
        return jit(gamb, r, 10) if (x + y) % 3 else jit(tuple(int(c * .85) for c in gamb), r, 6)       # quilting
    box(img, 16, 16, 8, 12, 4, body)
    def arm(f, x, y, w, h):
        if y >= 10 and f != 'top': return jit((90, 64, 40), r, 6)                                          # gloves
        return jit(gamb, r, 10) if (x + y) % 3 else jit(tuple(int(c * .85) for c in gamb), r, 6)
    box(img, 40, 16, 4, 12, 4, arm); box(img, 32, 48, 4, 12, 4, arm)
    def leg(f, x, y, w, h):
        if y >= 8: return jit((54, 40, 28), r, 6)                                                         # boots
        return jit((92, 70, 50) if not deserter else (50, 44, 40), r, 8)
    box(img, 0, 16, 4, 12, 4, leg); box(img, 16, 48, 4, 12, 4, leg)
    return img
out = '/home/claude/aof_buddies/res/assets/aof_buddies/textures/entity/knight/'
SK = [(224, 172, 140), (196, 140, 104), (150, 100, 70), (238, 196, 160)]
knights = [((150, 32, 30), (232, 220, 190), SK[0], (90, 60, 30), (90, 60, 30)),
           ((40, 60, 140), (220, 190, 80), SK[1], (40, 30, 24), None),
           ((60, 100, 40), (232, 220, 190), SK[2], (20, 18, 16), (20, 18, 16)),
           ((220, 210, 190), (150, 32, 30), SK[3], (180, 130, 60), (160, 110, 50))]
for i, (t, tr, s, h, b) in enumerate(knights): skin(i, t, tr, s, h, b).save(out + f'knight_{i}.png')
skin(9, (30, 28, 32), (120, 30, 30), SK[1], (50, 40, 30), (50, 40, 30), True).save(out + 'deserter_0.png')
skin(10, (60, 20, 20), (30, 28, 32), SK[0], (110, 90, 70), None, True).save(out + 'deserter_1.png')
sheet = Image.new('RGBA', (6 * 66 * 4, 64 * 4), (30, 30, 36, 255))
for i, n in enumerate(['knight_0', 'knight_1', 'knight_2', 'knight_3', 'deserter_0', 'deserter_1']):
    sheet.paste(Image.open(out + n + '.png').resize((256, 256), Image.NEAREST), (i * 264, 0), Image.open(out + n + '.png').resize((256, 256), Image.NEAREST))
sheet.save('/tmp/knight_skins.png')

"""Soulforged bow pulling frames, Bone Ward shield texture (vanilla shield layout) and the icons' slow glow pulse."""
from PIL import Image
from sf import PAL, img
import conv
INV = {v: k for k, v in PAL.items()}
T = '/home/user/aof/mysticalbees-mod/res/assets/mysticalbees/textures/item/'

def bow_frame(name):
    rows = conv.grid(name)
    out = []
    for y, r in enumerate(rows):
        r = list(r)
        for x, c in enumerate(r):
            if c in 'bcd' and 29 <= x + y <= 32 and x >= 8 and y >= 6: r[x] = 'g' if (x + y) % 2 else 'h'
        out.append(''.join(r))
    return out

def bow_pull(i):
    """The pulled string sits further back; recolour Stormforged's pulling frame and turn its string to soul light."""
    im = Image.open(conv.src('stormforged_bow_pulling_%d.png' % i)).convert('RGBA').crop((0, 0, 32, 32)); px = im.load()
    rows = []
    for y in range(32):
        r = ''
        for x in range(32):
            p = px[x, y]
            if not p[3]: r += '.'; continue
            c = conv.ch(p[:3])
            # Stormforged's string is pale silver-white; ours is soul light
            if (p[0] > 200 and p[1] > 200 and p[2] > 200) or c in 'ij': c = 'g' if (x + y) % 2 else 'h'
            r += c
        rows.append(r)
    return rows

SHIELD_FACE = [
"bccccccccccb", "c2333333332a", "c3d344443d2a", "c3343334432a", "c3343334432a", "c3343334432a",
"c33bccccb32a", "c3bdeeeedb2a", "c3dihddihd2a", "c3cddoodcb2a", "c3bodododo2a", "c33obbbbo32a",
"c3343g34432a", "c3343334432a", "c3343334432a", "c3343334432a", "c3343334432a", "c3343334432a",
"c3d344443d2a", "c2333333332a", "c2333333332a", "baaaaaaaaaab"]

def shield_texture():
    """64x64 on the vanilla shield layout: plate 12x22x1 at (0,0), handle 2x6x6 at (26,0)."""
    storm = Image.open(T + 'stormforged_shield_model.png').convert('RGBA').crop((0, 0, 64, 64)); sp = storm.load()
    out = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); op = out.load()
    for y in range(64):
        for x in range(64):
            p = sp[x, y]
            if p[3]: op[x, y] = PAL[conv.ch(p[:3])] + (255,)
    face = img(SHIELD_FACE); out.paste(face, (1, 1), face)          # front
    back = img([r.replace('h', '3').replace('i', '3').replace('d', 'c').replace('e', 'd') for r in
                ["bccccccccccb"] + ["c2333333332a"] * 20 + ["baaaaaaaaaab"]])
    out.paste(back, (14, 1), back)                                    # back of the plate
    return out

def pulse(rows, n=6):
    """Frames for a slow glow pulse: soul-light pixels brighten one step and settle back."""
    up = {'g': 'h', 'h': 'i', 'i': 'j', 'j': 'j'}
    seq = [0, 1, 2, 2, 1, 0][:n]
    frames = []
    for s in seq:
        f = []
        for r in rows:
            r2 = r
            for _ in range(s): r2 = ''.join(up.get(c, c) if c in 'ghij' else c for c in r2)
            f.append(r2)
        frames.append(f)
    return frames

"""Preview video of the welcome title card: the same layout and timing as WelcomeCard.java, drawn with Pillow over
a background picture, with the fanfare as the soundtrack. For previews only; the game draws the real card.

Usage: python3 welcome_card_preview.py <textures dir> <vanilla ascii.png> <background.png> <fanfare.ogg> <out.mp4>
(ascii.png is Minecraft's own font sheet, read from the game jar, never committed.)"""
import sys, math, subprocess, random
from PIL import Image

TEX, ASCII, BG, AUDIO, OUT = sys.argv[1:6]
GUI = 4; W, H = 480, 270; FPS = 30
LENGTH, HIT, OUTT = 7.0, 2.2, 5.6

font = Image.open(ASCII).convert('RGBA')
def glyph(ch):
    c = ord(ch); gx, gy = (c % 16) * 8, (c // 16) * 8
    g = font.crop((gx, gy, gx + 8, gy + 8))
    if ch == ' ': return g, 4
    cols = [x for x in range(8) if any(g.getpixel((x, y))[3] for y in range(8))]
    return g, (max(cols) + 2 if cols else 4)
def width(text): return sum(glyph(c)[1] for c in text)

def clamp(v): return max(0.0, min(1.0, v))
def smooth(v): v = clamp(v); return v * v * (3 - 2 * v)
def ein(t, a, b): return smooth((t - a) / (b - a))
def vis(t, a, b): return ein(t, a, b) * (1 - ein(t, OUTT, LENGTH))
def hexc(h): return ((h >> 16) & 255, (h >> 8) & 255, h & 255)

crown = Image.open(f'{TEX}/crown.png'); divider = Image.open(f'{TEX}/divider.png'); vig = Image.open(f'{TEX}/vignette.png')
logo = Image.open(f'{TEX}/logo.png').convert('RGBA')
LOGO = None
VIG = vig.resize((W * GUI, H * GUI), Image.NEAREST)
bg = Image.open(BG).convert('RGBA').resize((W * GUI, H * GUI))

def text_layer(text, scale, rgb, alpha, italic=False, clip=None):
    """The text drawn at `scale` GUI px per font px, as an image at screen resolution; clip = (y0, y1) in font px."""
    s = scale * GUI
    w = width(text)
    im = Image.new('RGBA', (int(w * s) + 8, int(8 * s) + 2), (0, 0, 0, 0))
    x = 0
    col = hexc(rgb) + (round(255 * clamp(alpha)),)
    for ch in text:
        g, adv = glyph(ch)
        solid = Image.new('RGBA', (8, 8), col)
        mask = g.getchannel('A')
        if clip: mask = mask.crop((0, 0, 8, 8)); m2 = Image.new('L', (8, 8), 0); m2.paste(mask.crop((0, clip[0], 8, clip[1])), (0, clip[0])); mask = m2
        piece = Image.new('RGBA', (8, 8), (0, 0, 0, 0)); piece.paste(solid, (0, 0), mask)
        piece = piece.resize((max(1, round(8 * s)), max(1, round(8 * s))), Image.NEAREST)
        if italic:
            piece = piece.transform(piece.size, Image.AFFINE, (1, .25, -2 * s * .25, 0, 1, 0), Image.NEAREST)
        im.alpha_composite(piece, (round(x * s), 0))
        x += adv
    return im

def frame(t):
    global LOGO
    if LOGO is None:
        lw = min(300, W - 60); LOGO = logo.resize((lw * GUI, round(lw * logo.height / logo.width) * GUI), Image.LANCZOS)
    f = bg.copy()
    v = ein(t, 0, 1.2) * (1 - ein(t, OUTT + .2, LENGTH))
    vv = VIG.copy()
    a = vv.getchannel('A').point(lambda p: round(p * v)); vv.putalpha(a); f.alpha_composite(vv)
    lw = min(300, W - 60); lh = round(lw * logo.height / logo.width); o = 2 if W >= 400 else 1
    block = crown.height + 8 + 9 + 4 + lh + 6 + divider.height * o + 6 + 9
    cx = W // 2; top = (H - block) // 2 - 6
    rise = round((1 - ein(t, .2, 2.2)) * 6)
    def put(img, x, y, alpha=1.0):
        if alpha <= .02: return
        img = img.copy(); img.putalpha(img.getchannel('A').point(lambda p: round(p * alpha))); f.alpha_composite(img, (round(x * GUI), round(y * GUI)))
    put(crown.resize((crown.width * GUI, crown.height * GUI), Image.NEAREST), cx - crown.width // 2, top + rise, vis(t, .4, 1.6))
    aw = vis(t, .8, 1.8); wy = top + crown.height + 8
    if aw > .02:
        sh = text_layer('Welcome to', 1.5, 0x2A1A08, aw * .8); tx = text_layer('Welcome to', 1.5, 0xEBDDBA, aw)
        x0 = cx - width('Welcome to') * 1.5 / 2; y0 = wy + rise
        f.alpha_composite(sh, (round((x0 + 1.5) * GUI), round((y0 + 1.5) * GUI))); f.alpha_composite(tx, (round(x0 * GUI), round(y0 * GUI)))
    lx, ly = cx - lw // 2, wy + 13 + rise
    L = LOGO
    put(L, lx, ly, vis(t, 1.4, HIT))
    sw = (t - HIT) / .9
    if 0 < sw < 1:
        band = 40; bx = lx - band + round((lw + 2 * band) * smooth(sw)); sa = math.sin(math.pi * sw) * .55
        x_a, x_b = max(0, (bx - lx) * GUI), min(L.width, (bx + band - lx) * GUI)
        if x_b > x_a:
            import numpy as np
            region = (round((lx * GUI) + x_a), round(ly * GUI))
            base = np.asarray(f.crop((region[0], region[1], region[0] + int(x_b - x_a), region[1] + L.height))).astype(float)
            add = np.asarray(L.crop((int(x_a), 0, int(x_b), L.height))).astype(float)
            k = add[..., 3:4] / 255 * sa
            base[..., :3] = np.minimum(255, base[..., :3] + add[..., :3] * np.array([1, .95, .8]) * k)
            f.paste(Image.fromarray(base.astype('uint8')), region)
    ad = 1 - ein(t, OUTT, LENGTH); op = ein(t, HIT - .2, HIT + .5)
    dw, dh = divider.width * o, divider.height * o; dy = ly + lh + 6
    half = round(dw / 2 * op)
    if half > 0:
        d = divider.resize((dw * GUI, dh * GUI), Image.NEAREST)
        d = d.crop(((dw // 2 - half) * GUI, 0, (dw // 2 + half) * GUI, dh * GUI))
        put(d, cx - half, dy, ad)
    tw, s = lw, 1; cy = ly + lh // 2
    # subtitle
    sa = vis(t, 2.6, 3.3)
    if sa > .02:
        sub = 'an old book, a lost road, a crown'
        x0 = cx - width(sub) / 2; y0 = dy + dh + 6
        f.alpha_composite(text_layer(sub, 1, 0x1C1030, sa * .8, True), (round((x0 + 1) * GUI), round((y0 + 1) * GUI)))
        f.alpha_composite(text_layer(sub, 1, 0xDCCDF2, sa, True), (round(x0 * GUI), round(y0 * GUI)))
    # motes
    r = random.Random(7)
    for i in range(46):
        born = r.random() * HIT if i < 14 else HIT - .3 + r.random() * 3
        life = 1.6 + r.random() * 1.6; x0 = (r.random() - .5) * (lw + 120); y0 = (r.random() - .3) * 90
        drift = 14 + r.random() * 18; ph = r.random() * 6.28; big = r.random() < .22
        age = (t - born) / life
        if not 0 <= age <= 1: continue
        a = math.sin(math.pi * age) * (.55 + .45 * math.sin(t * 7 + ph)) * (1 - ein(t, OUTT, LENGTH))
        x = cx + round(x0 + math.sin(t * 1.3 + ph) * 3); y = cy + round(y0 - drift * age)
        dot = Image.new('RGBA', (GUI, GUI), hexc(0xFFF1B8 if big else 0xF2C96A) + (round(255 * clamp(a)),)); f.alpha_composite(dot, (x * GUI, y * GUI))
        if big:
            arm = Image.new('RGBA', (GUI, GUI), hexc(0xF2C96A) + (round(127 * clamp(a)),))
            for ax, ay in ((-1, 0), (1, 0), (0, -1), (0, 1)): f.alpha_composite(arm, ((x + ax) * GUI, (y + ay) * GUI))
    return f.convert('RGB')

if __name__ == '__main__':
    n = int(7.4 * FPS)
    p = subprocess.Popen(['ffmpeg', '-v', 'error', '-y', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', f'{W*GUI}x{H*GUI}', '-r', str(FPS), '-i', '-',
                          '-i', AUDIO, '-vf', 'scale=1280:720:flags=area', '-c:v', 'libx264', '-preset', 'veryfast', '-crf', '20', '-pix_fmt', 'yuv420p',
                          '-c:a', 'aac', '-b:a', '192k', '-shortest', OUT], stdin=subprocess.PIPE)
    for i in range(n):
        p.stdin.write(frame(i / FPS).tobytes())
    p.stdin.close(); p.wait()
    if len(sys.argv) > 6:
        for ts in sys.argv[6].split(','): frame(float(ts)).save(OUT.rsplit('.', 1)[0] + f'_{ts}.png')

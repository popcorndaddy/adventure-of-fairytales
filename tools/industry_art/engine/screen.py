"""The fuel panel and the Ember Engine's screen, drawn the way client/MachineScreen does:
    python3 screen.py <assets/aof_industry> <Minecraft's font/ascii.png> <out.png>      (the picture holds Minecraft's font: don't commit it)"""
import sys
from PIL import Image, ImageDraw
A, F, OUT = sys.argv[1:4]; T = Image.open(A + '/textures/gui/machine.png').convert('RGBA'); FONT = Image.open(F).convert('RGBA'); U = FONT.width // 128
def width(s): return sum(4 if c == ' ' else glyph(c)[1] + 1 for c in s)
def glyph(c):
    o = ord(c); g = FONT.crop((o % 16 * 8 * U, o // 16 * 8 * U, (o % 16 + 1) * 8 * U, (o // 16 + 1) * 8 * U)).resize((8, 8), 0); a = g.getchannel('A'); b = a.getbbox(); return g, (b[2] if b else 3)
def text(im, s, x, y, rgb):
    for c in s:
        if c != ' ': g, w = glyph(c); im.paste(Image.new('RGBA', (8, 8), tuple(rgb >> k & 255 for k in (16, 8, 0)) + (255,)), (x, y), g.getchannel('A')); x += w + 1
        else: x += 4
def panel(d, x, y, w, h):
    f = lambda a, b, c, e, col: d.rectangle((a, b, c - 1, e - 1), fill=col); E, P, L, S = '#000', '#c6c6c6', '#fff', '#555'
    f(x+1, y, x+w-1, y+h, E); f(x, y+1, x+w, y+h-1, E); f(x+1, y+1, x+w-1, y+h-1, P); f(x+1, y+1, x+w-3, y+3, L); f(x+1, y+1, x+3, y+h-3, L); f(x+3, y+h-3, x+w-1, y+h-1, S); f(x+w-3, y+3, x+w-1, y+h-1, S)
def screen(title, slots, flame, rows, share, state, colour, label=None, item=None, tab=0, arrow=None, big=None):
    im = Image.new('RGBA', (330, 176), (58, 60, 66, 255)); d = ImageDraw.Draw(im); X, Y = 62, 5; W, H, PY = 80, 82, 22
    b = lambda u, v, w, h, x, y: im.alpha_composite(T.crop((u, v, u + w, v + h)), (X + x, Y + y))
    panel(d, X + 172, Y + PY, W, H)
    if tab: panel(d, X - 54, Y + 22, 58, 16 + tab * 18 + 7)
    b(0, 0, 176, 166, 0, 0); d.rectangle((X + 173, Y + PY + 2, X + 175, Y + PY + H - 4), fill='#c6c6c6')
    if tab: d.rectangle((X, Y + 24, X + 2, Y + 22 + 16 + tab * 18 + 3), fill='#c6c6c6'); text(im, 'Upgrades', X - 47, Y + 28, 0x404040); [b(176, 0, 18, 18, -36, 38 + i * 18) for i in range(tab)]
    x, y, w = X + 180, Y + PY + 18, W - 15
    d.rectangle((x, y, x + w - 1, y + 6), fill='#373737'); d.rectangle((x + 1, y + 1, x + w - 1, y + 6), fill='#fff'); d.rectangle((x + 1, y + 1, x + w - 2, y + 5), fill='#8b8b8b'); n = round((w - 2) * share)
    if n: d.rectangle((x + 1, y + 1, x + n, y + 5), fill='#d9701e'); d.rectangle((x + 1, y + 1, x + n, y + 1), fill='#f6b04a'); d.rectangle((x + 1, y + 5, x + n, y + 5), fill='#9a3f12')
    text(im, 'Fuel', x, Y + PY + 7, 0x404040)
    for i, (k, v) in enumerate(zip(('Left', 'Using', 'Each', 'Makes'), rows)): text(im, k, x, Y + PY + 29 + 10 * i, 0x707070); text(im, v, X + 165 + W - width(v), Y + PY + 29 + 10 * i, 0x404040)
    text(im, state, x, Y + PY + 70, colour)
    for sx, sy in slots: b(176, 0, 18, 18, sx - 1, sy - 1)
    if big: b(194, 0, 26, 26, big[0] - 5, big[1] - 5)
    if flame: fx, fy, h = flame; b(176, 26, 14, 14, fx, fy); b(190, 40 - h, 14, h, fx, fy + 14 - h)
    if arrow: ax, ay, n = arrow; b(176, 40, 20, 11, ax, ay); b(196, 40, n, 11, ax, ay)
    text(im, title, X + 8, Y + 6, 0x404040); text(im, 'Inventory', X + 8, Y + 72, 0x404040)
    if label: text(im, label[0], X + (176 - width(label[0])) // 2, Y + label[1], 0x404040)
    for n, (sx, sy), c in item or []:
        im.alpha_composite(Image.open(f'{A}/textures/item/{n}.png').convert('RGBA').crop((0, 0, 16, 16)), (X + sx, Y + sy))
        if c > 1: s = str(c); text(im, s, X + sx + 18 - width(s), Y + sy + 10, 0x3F3F3F); text(im, s, X + sx + 17 - width(s), Y + sy + 9, 0xFFFFFF)
    return im
if __name__ == '__main__':
    a = screen('Ember Engine', [(80, 40)], (81, 22, 9), ('294k', '20/s', '67', '4,397'), .19, 'Burning', 0xA04A10, ('Fuel', 61), [('ember_charge', (80, 40), 12)])
    b = screen('Crusher', [(49, 17), (49, 53)], (50, 36, 0), ('0', '0/s', '50', '0'), 0, 'Out of fuel', 0xA02020, tab=3, arrow=(76, 36, 0), big=(109, 35), item=[('raw_emberstone', (49, 17), 5)])
    W = Image.new('RGBA', (330, 352)); W.paste(a, (0, 0)); W.paste(b, (0, 176)); W.resize((990, 1056), 0).convert('RGB').save(OUT)

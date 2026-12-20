"""The fuel gauge and the Ember Engine's screen, drawn the way client/MachineScreen does:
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
def screen(title, slots, share, flame=None, label=None, item=(), tab=0, arrow=None, big=(), tip=None):
    im = Image.new('RGBA', (300, 176), (58, 60, 66, 255)); d = ImageDraw.Draw(im); X, Y = 62, 5
    b = lambda u, v, w, h, x, y: im.alpha_composite(T.crop((u, v, u + w, v + h)), (X + x, Y + y)); f = lambda x0, y0, x1, y1, c: d.rectangle((X + x0, Y + y0, X + x1 - 1, Y + y1 - 1), fill=c)
    if tab: panel(d, X - 54, Y + 22, 58, 16 + tab * 18 + 7)
    b(0, 0, 176, 166, 0, 0)
    if tab: f(0, 24, 3, 22 + 16 + tab * 18 + 4, '#c6c6c6'); text(im, 'Upgrades', X - 47, Y + 28, 0x404040); [b(176, 0, 18, 18, -36, 38 + i * 18) for i in range(tab)]
    x, y, w, h = 154, 16, 16, 53; r, q = x + w, y + h                                              # MachineScreen.gauge
    f(x, y, r, q, '#fff'); f(x, y, r - 1, q - 1, '#2b2b2b'); f(r - 1, y, r, y + 1, '#8b8b8b'); f(x, q - 1, x + 1, q, '#8b8b8b'); f(x + 1, y + 1, r - 1, q - 1, '#7a7a7a')
    n = round((h - 2) * share); t = q - 1 - n
    if n: f(x + 1, t, r - 1, q - 1, '#d9701e'); f(x + 1, t, x + 3, q - 1, '#e98a30'); f(r - 4, t, r - 1, q - 1, '#b4521a'); f(x + 1, t, r - 1, t + 1, '#f9c35c')
    for i in range(1, 10): at = y + int(i * (h - 1) / 10 + .5); f(x + 1, at, r - 1 if i == 5 else x + 7, at + 1, '#2b2b2b')
    for sx, sy in slots: b(176, 0, 18, 18, sx - 1, sy - 1)
    for bx, by in big: b(194, 0, 26, 26, bx - 5, by - 5)
    if flame: fx, fy, n = flame; b(176, 26, 14, 14, fx, fy); b(190, 40 - n, 14, n, fx, fy + 14 - n)
    if arrow: ax, ay, n = arrow; b(176, 40, 20, 11, ax, ay); b(196, 40, n, 11, ax, ay)
    text(im, title, X + 8, Y + 6, 0x404040); text(im, 'Inventory', X + 8, Y + 72, 0x404040)
    if label: text(im, label[0], X + (176 - width(label[0])) // 2, Y + label[1], 0x404040)
    for n, (sx, sy), c in item:
        im.alpha_composite(Image.open(f'{A}/textures/item/{n}.png').convert('RGBA').crop((0, 0, 16, 16)), (X + sx, Y + sy))
        if c > 1: s = str(c); text(im, s, X + sx + 18 - width(s), Y + sy + 10, 0x3F3F3F); text(im, s, X + sx + 17 - width(s), Y + sy + 9, 0xFFFFFF)
    if tip:
        (tx, ty), rows = tip; tx += X; ty += Y; tw = max(width(s) for s, _ in rows); th = 10 * len(rows) + 2
        d.rectangle((tx - 4, ty - 3, tx + tw + 3, ty + th + 2), fill='#16091a'); d.rectangle((tx - 3, ty - 4, tx + tw + 2, ty + th + 3), fill='#16091a'); d.rectangle((tx - 3, ty - 3, tx + tw + 2, ty + th + 2), outline='#2c0a5c')
        for i, (s, c) in enumerate(rows): yy = ty + 10 * i + (2 if i else 0); text(im, s, tx + 1, yy + 1, c >> 2 & 0x3F3F3F); text(im, s, tx, yy, c)
    return im
if __name__ == '__main__':
    g = 0xA0A0A0
    a = screen('Ember Engine', [(80, 40)], .58, (81, 22, 9), ('Fuel', 61), [('ember_charge', (80, 40), 37)])
    c = screen('Ember Engine', [(80, 40)], .58, (81, 22, 9), ('Fuel', 61), [('ember_charge', (80, 40), 37)], tip=((20, 26), [('Fuel left: 904k', 0xFFFFFF), ('Uses 20 a second', g), ('Each item takes 67', g), ('Enough for 13,486 more', g), ('Burning', 0xF6B04A)]))
    s = screen('Sifter', [(49, 17), (49, 53)], .27, (50, 36, 5), tab=3, arrow=(75, 38, 12), big=[(103, 35), (130, 35)], item=[('crushed_moonsilver', (49, 17), 5), ('sifted_moonsilver', (103, 35), 3), ('moonsilver_nugget', (130, 35), 4)])
    m = screen('Moonsilver Hearth Smelter', [(8, 35)] + [(28 + 18 * i, y) for i in range(7) for y in (15, 53)], .8, (9, 18, 11), tab=3)
    W = Image.new('RGBA', (600, 352))
    for i, p in enumerate((a, c, s, m)): W.paste(p, (300 * (i % 2), 176 * (i // 2)))
    W.resize((1800, 1056), 0).convert('RGB').save(OUT)

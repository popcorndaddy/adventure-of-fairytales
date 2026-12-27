"""Mock-up of the "Choose Your Path" screen (ranks, both abilities, mastery), drawn with the game's own font sheet at
GUI scale 3 on a 1920x1080 screen, for previews before building the screen. The player in the middle is a stand-in
(the game draws your own skin). Text comes from PlayerClass.java.

Usage: python3 class_screen_mock.py <vanilla ascii.png> <background.png> <out dir> [path ids...] [--rebirth] [--rank N]"""
import re, os, sys
from PIL import Image, ImageDraw, ImageFilter

ROOT = os.path.join(os.path.dirname(__file__), '..')
SRC = open(os.path.join(ROOT, 'buddies-mod/src/com/aof/buddies/classes/PlayerClass.java'), encoding='utf-8').read()
TEX = os.path.join(ROOT, 'buddies-mod/res/assets/aof_buddies/textures')
W, H, S = 640, 360, 3

def strs(s): return re.findall(r'"((?:[^"\\]|\\.)*)"', s)
CL = []
starts = list(re.finditer(r'\n    ([A-Z]+)\("', SRC))
for i, m in enumerate(starts):
    end = starts[i + 1].start() if i + 1 < len(starts) else SRC.index(';\n', m.start())
    body = SRC[m.end() - 1:end]
    col = int(re.search(r'0x([0-9A-F]{6})', body).group(1), 16)
    lists = re.findall(r'List\.of\(((?:"[^"]*"\s*,?\s*)*)\)', body)
    ups = strs(lists[0]); downs = strs(lists[1]) if len(lists) > 1 else []
    last = list(re.finditer(r'List\.of\(((?:"[^"]*"\s*,?\s*)*)\)', body))[-1]
    rest = body[last.end():]
    st = strs(body[:body.index('List.of(')])
    rs = strs(rest)
    nums = [int(n) for n in re.findall(r'",\s*(\d+),', rest)]
    CL.append(dict(id=st[0], title=st[1], role=st[2], motto=st[3], blurb=st[4], color=col, ups=ups, downs=downs,
                   a1=rs[0], t1=rs[1], a2=rs[2], t2=rs[3], m=rs[4], mt=rs[5], r3=rs[6], r5=rs[7], deeds=rs[8], cd1=nums[0], cd2=nums[1]))

PANEL_H = {}
AT = [0, 300, 1000, 2500, 5000]; NUM = ['I', 'II', 'III', 'IV', 'V']

class Font:
    def __init__(s, path):
        s.sheet = Image.open(path).convert('RGBA'); s.cache = {}
    def glyph(s, ch):
        if ch in s.cache: return s.cache[ch]
        c = ord(ch) if ord(ch) < 256 else ord('?')
        g = s.sheet.crop(((c % 16) * 8, (c // 16) * 8, (c % 16) * 8 + 8, (c // 16) * 8 + 8))
        cols = [x for x in range(8) if any(g.getpixel((x, y))[3] for y in range(8))]
        adv = 4 if ch == ' ' else (max(cols) + 2 if cols else 4)
        s.cache[ch] = (g.getchannel('A'), adv); return s.cache[ch]
    def width(s, t, scale=1): return sum(s.glyph(c)[1] for c in t) * scale

class G:
    def __init__(s, bg, font): s.im = bg.copy(); s.f = font
    def fill(s, x0, y0, x1, y1, argb):
        a = (argb >> 24) & 255
        lay = Image.new('RGBA', (int((x1 - x0) * S), int((y1 - y0) * S)), ((argb >> 16) & 255, (argb >> 8) & 255, argb & 255, a))
        s.im.alpha_composite(lay, (int(x0 * S), int(y0 * S)))
    def frame(s, x, y, w, h, c):
        s.fill(x, y, x + w, y + 1, c); s.fill(x, y + h - 1, x + w, y + h, c); s.fill(x, y, x + 1, y + h, c); s.fill(x + w - 1, y, x + w, y + h, c)
    def text(s, t, x, y, rgb, scale=1.0, shadow=True, alpha=255):
        if shadow: s.text(t, x + scale, y + scale, ((rgb >> 2) & 0x3F3F3F), scale, False, alpha)
        px = round(scale * S); cx = x
        for ch in t:
            m, adv = s.f.glyph(ch)
            m = m.resize((8 * px, 8 * px), Image.NEAREST)
            col = Image.new('RGBA', m.size, ((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, alpha))
            col.putalpha(Image.eval(m, lambda v: v * alpha // 255))
            s.im.alpha_composite(col, (int(cx * S), int(y * S)))
            cx += adv * scale
    def wrap(s, t, width, scale=1.0):
        out, line = [], ''
        for w in t.split(' '):
            tt = (line + ' ' + w).strip()
            if s.f.width(tt, scale) > width and line: out.append(line); line = w
            else: line = tt
        if line: out.append(line)
        return out
    def para(s, t, x, y, width, rgb, scale=1.0, lh=10):
        for ln in s.wrap(t, width, scale): s.text(ln, x, y, rgb, scale); y += lh * scale
        return y
    def blit(s, img, x, y, w, h, alpha=1.0):
        im = img.resize((int(w * S), int(h * S)), Image.NEAREST)
        if alpha < 1: im.putalpha(Image.eval(im.getchannel('A'), lambda v: int(v * alpha)))
        s.im.alpha_composite(im, (int(x * S), int(y * S)))

def steve():
    im = Image.new('RGBA', (16, 32)); d = ImageDraw.Draw(im)
    skin = (196, 138, 104); hair = (64, 40, 24); shirt = (0, 168, 168); pants = (52, 58, 140); shoe = (80, 80, 80)
    d.rectangle([4, 0, 11, 7], fill=skin); d.rectangle([4, 0, 11, 1], fill=hair); d.rectangle([4, 2, 4, 3], fill=hair); d.rectangle([11, 2, 11, 3], fill=hair)
    d.point([(5, 4), (10, 4)], fill=(255, 255, 255)); d.point([(6, 4), (9, 4)], fill=(80, 60, 160)); d.rectangle([6, 6, 9, 6], fill=(120, 70, 50))
    d.rectangle([4, 8, 11, 19], fill=shirt); d.rectangle([0, 8, 3, 19], fill=shirt); d.rectangle([12, 8, 15, 19], fill=shirt)
    d.rectangle([0, 14, 3, 19], fill=skin); d.rectangle([12, 14, 15, 19], fill=skin)
    d.rectangle([4, 20, 11, 31], fill=pants); d.rectangle([4, 30, 11, 31], fill=shoe)
    return im

GOLD, GOLD_DIM, INK, TEXT, MUTED, FAINT = 0xD8B56A, 0x6B5A3C, 0xF1E3BF, 0xCFC6B4, 0xA39C8C, 0x7F7969
def dim(c, k): return (int(((c >> 16) & 255) * k) << 16) | (int(((c >> 8) & 255) * k) << 8) | int((c & 255) * k)

def render(font, bg, sel, rank, xp, rebirth, current):
    g = G(bg, font)
    c = CL[sel]; col = c['color']
    # header: the pack's gold rule, as on the welcome card
    head = 'CHANGE YOUR FATE' if rebirth else 'CHOOSE YOUR PATH'
    g.text(head, W / 2 - font.width(head, 1.25) / 2, 9, GOLD, 1.25)
    div = Image.open(f'{TEX}/gui/welcome/divider.png')
    g.blit(div, W / 2 - div.width / 2, 23, div.width, div.height)
    if rebirth:
        eff = Image.open(f'{TEX}/item/effigy_of_fate.png')
        g.blit(eff, W / 2 - 124, 3, 24, 24); g.blit(eff.transpose(Image.FLIP_LEFT_RIGHT), W / 2 + 100, 3, 24, 24)
    # ---- the paths, left
    x, y, w, h = 12, 40, 122, 37
    for i, k in enumerate(CL):
        on = i == sel
        g.fill(x, y, x + w, y + h - 3, 0xC00E1018 if not on else 0xD0171A24)
        g.frame(x, y, w, h - 3, 0xFF000000 | (k['color'] if on else 0x2A2A2E))
        if on: g.fill(x, y + 2, x + 2, y + h - 5, 0xFF000000 | k['color'])
        g.blit(Image.open(f'{TEX}/item/emblem_{k["id"]}.png'), x + 6, y + 9, 16, 16, 1.0 if on else .7)
        g.text(k['title'], x + 28, y + 6, INK if on else 0xE0D6BE)
        g.text(k['role'], x + 28, y + 18, MUTED, .75, False)
        r = 1 if k['id'] != c['id'] else rank
        rk = NUM[r - 1]
        g.text(rk, x + w - 6 - font.width(rk), y + 6, k['color'])
        if current == i: g.text('current', x + w - 10 - font.width(rk) - font.width('current', .65), y + 7, FAINT, .65, False)
        y += h
    # ---- the player, middle, with the path's emblem behind
    cx = 232
    emb = Image.open(f'{TEX}/item/emblem_{c["id"]}.png')
    g.blit(emb, cx - 56, 48, 112, 112, .45)
    g.blit(steve(), cx - 24, 72, 48, 96)
    g.text('(your own character)', cx - font.width('(your own character)', .6) / 2, 172, FAINT, .6, False)
    # ability preview box under the player
    bx, by, bw, bh = cx - 88, 186, 176, 99
    g.fill(bx, by, bx + bw, by + bh, 0xE60E1018); g.frame(bx, by, bw, bh, 0xFF3A3122)
    clipf = os.path.join(ROOT, f'buddies-mod/res/assets/aof_buddies/clips/{c["id"]}/030.jpg')
    if os.path.exists(clipf):
        g.blit(Image.open(clipf).convert('RGBA'), bx + 2, by + 2, bw - 4, bh - 4)
    else:
        g.text('ability preview', bx + bw / 2 - font.width('ability preview', .75) / 2, by + bh / 2 - 4, FAINT, .75, False)
    g.text(c['a1'], bx + 4, by + bh + 4, col, .75)
    # ---- the path's panel, right
    px, py, pw = 342, 40, 286
    ph = PANEL_H.get(c['id'], 288)
    g.fill(px, py, px + pw, py + ph, 0xE60E1018); g.frame(px, py, pw, ph, 0xFF3A3122)
    ix = px + 10; yy = py + 9
    g.fill(ix, yy, ix + 24, yy + 24, 0x30000000 | col); g.blit(emb, ix + 4, yy + 4, 16, 16)
    g.text(c['title'], ix + 30, yy + 1, col, 1.5)
    g.text(c['motto'], ix + 30, yy + 16, 0xB7AB92, .72, False)
    yy += 30
    yy = g.para(c['blurb'], ix, yy, pw - 20, TEXT, .75, 10) + 5
    # rank strip
    nxt = AT[rank] if rank < 5 else AT[4]
    label = f'Rank {NUM[rank - 1]}'
    g.text(label, ix, yy, INK)
    bar_x = ix + font.width(label) + 8; bar_w = pw - 20 - (bar_x - ix) - 46
    g.fill(bar_x, yy + 1, bar_x + bar_w, yy + 7, 0xFF22232B)
    frac = 1 if rank == 5 else (xp - AT[rank - 1]) / (nxt - AT[rank - 1])
    g.fill(bar_x, yy + 1, bar_x + bar_w * frac, yy + 7, 0xFF000000 | col)
    g.frame(bar_x - 1, yy, bar_w + 2, 8, 0xFF3A3A40)
    g.text(f'{xp}/{nxt}' if rank < 5 else 'MAX', bar_x + bar_w + 5, yy + 1, MUTED, .75, False)
    yy += 11
    yy = g.para(c['deeds'], ix, yy, pw - 20, FAINT, .7, 10) + 5
    # strengths and drawbacks in two columns
    colw = (pw - 26) / 2
    y1 = y2 = yy
    for u in c['ups'] or ['No bonuses']:
        g.fill(ix, y1, ix + 6, y1 + 6, 0xFF22412A); g.text('+', ix + 1, y1 - 1, 0x8FE09F, .75, False)
        y1 = g.para(u, ix + 9, y1, colw - 10, 0xD9E6CF, .72, 10) + 1
    for d in c['downs'] or ['No drawbacks']:
        g.fill(ix + colw + 6, y2, ix + colw + 12, y2 + 6, 0xFF4A2522); g.text('-', ix + colw + 7, y2 - 1, 0xFF9B8E, .75, False)
        y2 = g.para(d, ix + colw + 15, y2, colw - 10, 0xEBD2CC, .72, 10) + 1
    yy = max(y1, y2) + 4
    # the three ability cards
    def card(name, key, need, text, cd, locked, y):
        hcard = 13 + len(g.wrap(text, pw - 30, .72)) * 7.2 + 4
        g.fill(ix, y, ix + pw - 20, y + hcard, 0x60000000 | (0x1A1C26 if locked else dim(col, .22)))
        g.frame(ix, y, pw - 20, hcard, 0xFF000000 | (0x2A2A2E if locked else dim(col, .7)))
        nc = FAINT if locked else col
        g.text(name, ix + 5, y + 3, nc, .85)
        right = (f'Rank {need}' if locked else key) + (f'  {cd}' if cd and not locked else '')
        g.text(right, ix + pw - 25 - font.width(right, .65), y + 4, FAINT if locked else MUTED, .65, False)
        g.para(text, ix + 5, y + 13, pw - 30, 0x7A7468 if locked else TEXT, .72, 10)
        return y + hcard + 3
    def secs(n): return f'{n}s' if n < 60 else (f'{n // 60} min' if n % 60 == 0 else f'{n // 60}m {n % 60}s')
    yy = card(c['a1'], 'Y', 'I', c['t1'], secs(c['cd1']), False, yy)
    yy = card(c['a2'], 'Sneak + Y', 'II', c['t2'], secs(c['cd2']), rank < 2, yy)
    yy = card(c['m'] + ' (mastery)', 'passive', 'IV', c['mt'], None, rank < 4, yy)
    yy = g.para('Rank III: ' + c['r3'], ix, yy + 2, pw - 20, MUTED if rank >= 3 else 0x6A655A, .68, 10)
    yy = g.para('Rank V: ' + c['r5'], ix, yy + 1, pw - 20, MUTED if rank >= 5 else 0x6A655A, .68, 10)
    PANEL_H[c['id']] = int(yy - py + 8)
    # the button
    btn = f"Walk the {c['title']}'s Path" if current != sel else 'Your Path'
    bw2 = pw; by2 = py + ph + 6
    g.fill(px, by2, px + bw2, by2 + 18, 0xFF000000 | (col if current != sel else 0x22232B))
    g.text(btn, px + bw2 / 2 - font.width(btn) / 2, by2 + 5, 0x15110A if current != sel else MUTED, 1, False)
    note = 'Changing your path uses your Effigy of Fate.' if rebirth else 'Your progress on each path is kept if you change paths later.'
    g.text(note, px + pw / 2 - font.width(note, .6) / 2, by2 + 21, FAINT, .6, False)
    return g.im.convert('RGB')

if __name__ == '__main__':
    asc, bgp, out = sys.argv[1:4]
    args = sys.argv[4:]
    rebirth = '--rebirth' in args
    rank = int(args[args.index('--rank') + 1]) if '--rank' in args else 2
    ids = [a for a in args if not a.startswith('--') and not a.isdigit()] or [k['id'] for k in CL]
    font = Font(asc)
    bg = Image.open(bgp).convert('RGBA').resize((W * S, H * S)).filter(ImageFilter.GaussianBlur(4))
    bg.alpha_composite(Image.new('RGBA', bg.size, (10, 10, 14, 150)))
    os.makedirs(out, exist_ok=True)
    xp = {1: 120, 2: 640, 3: 1700, 4: 3400, 5: 5000}[rank]
    for i, k in enumerate(CL):
        if k['id'] in ids:
            render(font, bg, i, rank, xp, rebirth, 0 if rebirth else None)   # measures the panel
            render(font, bg, i, rank, xp, rebirth, 0 if rebirth else None).save(os.path.join(out, f'class_{k["id"]}.png'))

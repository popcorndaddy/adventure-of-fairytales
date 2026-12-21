"""Mock-up: crafting from the crate search (several Assemblers: the least busy one takes it) (owner, 20 Dec 19:46: "while im searching through all my inventory i can also auto
craft from inside it"). Things the crates hold come first; then things a touching Assembler can make, marked with a small violet
rune instead of a count (the way Refined Storage and AE2 list craftable items). Clicking one opens a small Make panel with the
same Have / Need / Missing plan as the Assembler's screen.
python3 craft_from_search.py <vanilla textures> <out dir>   (holds Minecraft's font and textures: don't commit the pictures)"""
import os, sys
from PIL import Image, ImageDraw
sys.path.insert(0, os.path.dirname(__file__))
import crate_ui as C
V, OUT = sys.argv[1:3]
A = os.path.join(C.ROOT, 'industry-mod/res/assets/aof_industry/textures')
def icon(n):
    for p in (f'{V}/item/{n}.png', f'{A}/item/{n}.png', f'{V}/block/{n}.png'):
        if os.path.exists(p): return Image.open(p).convert('RGBA').crop((0, 0, 16, 16))
    raise FileNotFoundError(n)
def put(img, x, y, n, count=None, craft=False):
    ic = icon(n); img.alpha_composite(ic, (x + 1, y + 1))
    if count: s = str(count); C.text(img, x + 18 - C.text_w(s), y + 10, s, (255, 255, 255), True)
    if craft:                                                            # the violet rune: a 4x4 mark in the corner
        d = ImageDraw.Draw(img); pal = {'p': (58, 31, 94), 'q': (106, 58, 168), 'r': (154, 106, 224), 's': (216, 184, 255)}
        for yy, row in enumerate([".q..", "qrsq", ".sq.", ".q.."]):
            for xx, ch in enumerate(row):
                if ch != '.': d.point((x + 13 + xx, y + 12 + yy), fill=pal[ch])
cols, rows = 9, 4
W = 7 + cols * 18 + 7; H = 17 + 16 + rows * 18 + 8
img = Image.new('RGBA', (W + 140, H + 110), (60, 60, 60, 255)); d = ImageDraw.Draw(img)
C.panel(d, 0, 0, W, H); C.text(img, 8, 6, 'Iron-bound Sorting Crate')
C.search(d, img, 8, 17, 72, ''); C.text(img, 12, 19, 'iron', (255, 255, 255))
gy = 33
have = [('iron_ingot', 64), ('raw_iron', 23), ('iron_nugget', 9), ('iron_plate', 6)]
craft = ['iron_bars', 'iron_block', 'iron_door', 'bucket', 'iron_trapdoor', 'iron_pickaxe', 'iron_sword', 'iron_chestplate', 'iron_helmet', 'shears', 'cauldron', 'minecart']
for i in range(cols * rows): C.slot(d, 7 + (i % cols) * 18, gy + (i // cols) * 18)
for i, (n, k) in enumerate(have): put(img, 7 + i * 18, gy, n, k)
for j, n in enumerate(craft):
    i = len(have) + j; put(img, 7 + (i % cols) * 18, gy + (i // cols) * 18, n, craft=True)
# the hovered craftable and its tooltip
hx, hy = 7 + 4 * 18, gy; d.rectangle((hx + 1, hy + 1, hx + 16, hy + 16), fill=None, outline=(255, 255, 255))
tx, ty = hx + 14, hy - 4; lines = [('Iron Bars', (255, 255, 255)), ('An Assembler can make this', (200, 160, 255)), ('Click to make', (170, 170, 170))]
tw = max(C.text_w(s) for s, _ in lines) + 8
d.rectangle((tx, ty, tx + tw, ty + 34), fill=(16, 0, 16)); d.rectangle((tx + 1, ty + 1, tx + tw - 1, ty + 33), outline=(80, 0, 255))
for k, (s, c) in enumerate(lines): C.text(img, tx + 4, ty + 4 + k * 10, s, c, True)
img.resize((img.width * 3, img.height * 3), Image.NEAREST).save(OUT + '/craft_from_search_1.png')

# the Make panel, over the crate screen
P = Image.new('RGBA', (220, 150), (60, 60, 60, 255)); d = ImageDraw.Draw(P)
C.panel(d, 0, 0, 220, 150); C.text(P, 8, 6, 'Make Iron Bars')
C.slot(d, 7, 18); put(P, 7, 18, 'iron_bars', 16)
def btn(x, y, w, s, live=True):
    d.rectangle((x, y, x + w - 1, y + 19), fill=(0, 0, 0)); d.rectangle((x + 1, y + 1, x + w - 2, y + 18), fill=(143, 143, 143) if live else (111, 111, 111))
    if live: d.rectangle((x + 1, y + 1, x + w - 2, y + 1), fill=(200, 200, 200)); d.rectangle((x + 1, y + 18, x + w - 2, y + 18), fill=(85, 85, 85))
    C.text(P, x + (w - C.text_w(s)) // 2, y + 6, s, (255, 255, 255) if live else (160, 160, 160), live)
btn(32, 17, 16, '-'); d.rectangle((50, 19, 77, 34), fill=(0, 0, 0)); C.text(P, 64 - C.text_w('16') // 2, 23, '16', (255, 255, 255)); btn(80, 17, 16, '+')
cells = [('Have', 6, 'iron_ingot'), ('Need', 0, None)][:1]
gx, gy2, cw, ch = 7, 44, 68, 22
d.rectangle((gx, gy2, gx + 3 * cw + 1, gy2 + 2 * ch + 1), fill=(139, 139, 139))
for i, (k, n, ic) in enumerate([('Have', 6, 'iron_ingot')]):
    cx, cy = gx + 1 + (i % 3) * cw, gy2 + 1 + (i // 3) * ch; d.rectangle((cx, cy, cx + cw - 2, cy + ch - 2), fill=(181, 181, 181))
    s = f'{k}: {n}'; C.text(P, cx + cw - 22 - C.text_w(s), cy + 7, s); P.alpha_composite(icon(ic), (cx + cw - 20, cy + 3))
for i in range(1, 6):
    cx, cy = gx + 1 + (i % 3) * cw, gy2 + 1 + (i // 3) * ch; d.rectangle((cx, cy, cx + cw - 2, cy + ch - 2), fill=(160, 160, 160))
btn(220 - 7 - 60, 150 - 27, 60, 'Start'); btn(220 - 7 - 60 - 4 - 56, 150 - 27, 56, 'Back')
P.resize((P.width * 3, P.height * 3), Image.NEAREST).save(OUT + '/craft_from_search_2.png')

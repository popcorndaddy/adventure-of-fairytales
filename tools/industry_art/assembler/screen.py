"""Mock-up of the Assembler's screen (spec: redesign v2, "The Assembler"), drawn in vanilla's screen style.
python3 screen.py <assets/aof_industry> <vanilla textures> <Minecraft font ascii.png> <out.png>   (holds Minecraft's font and textures: don't commit the picture)"""
import sys
from PIL import Image, ImageDraw
A, V, F, OUT = sys.argv[1:5]
FONT = Image.open(F).convert('RGBA'); U = FONT.width // 128
def glyph(c):
    o = ord(c); g = FONT.crop((o % 16 * 8 * U, o // 16 * 8 * U, (o % 16 + 1) * 8 * U, (o // 16 + 1) * 8 * U)).resize((8, 8), 0); b = g.getchannel('A').getbbox(); return g, (b[2] if b else 3)
def width(s): return sum(4 if c == ' ' else glyph(c)[1] + 1 for c in s) - 1
def text(im, s, x, y, rgb=0x404040, shadow=False):
    if shadow: text(im, s, x + 1, y + 1, (rgb & 0xfcfcfc) >> 2)
    for c in s:
        if c == ' ': x += 4; continue
        g, w = glyph(c); im.paste(Image.new('RGBA', (8, 8), tuple(rgb >> k & 255 for k in (16, 8, 0)) + (255,)), (x, y), g.getchannel('A')); x += w + 1
def rect(d, x, y, w, h, c): d.rectangle((x, y, x + w - 1, y + h - 1), fill=c)
def panel(d, x, y, w, h):
    rect(d, x + 1, y, w - 2, h, '#000'); rect(d, x, y + 1, w, h - 2, '#000'); rect(d, x + 1, y + 1, w - 2, h - 2, '#c6c6c6')
    rect(d, x + 1, y + 1, w - 4, 2, '#fff'); rect(d, x + 1, y + 1, 2, h - 4, '#fff'); rect(d, x + 3, y + h - 3, w - 4, 2, '#555'); rect(d, x + w - 3, y + 3, 2, h - 4, '#555')
def inset(d, x, y, w, h, fill='#8b8b8b'):
    rect(d, x, y, w, h, fill); rect(d, x, y, w - 1, 1, '#373737'); rect(d, x, y, 1, h - 1, '#373737'); rect(d, x + 1, y + h - 1, w - 1, 1, '#fff'); rect(d, x + w - 1, y + 1, 1, h - 1, '#fff')
def slot(d, x, y, s=18): inset(d, x, y, s, s)
def button(im, d, x, y, w, label, on=False, red=False):
    rect(d, x, y, w, 20, '#000'); rect(d, x + 1, y + 1, w - 2, 18, '#8f8f8f' if not on else '#a9b4ff'); rect(d, x + 1, y + 1, w - 2, 1, '#c8c8c8' if not on else '#d6dcff')
    rect(d, x + 1, y + 18, w - 2, 1, '#555'); text(im, label, x + (w - width(label)) // 2, y + 6, 0xffffff if not red else 0xff6060, True)
def icon(name):
    for root, sub in ((A, 'item'), (V, 'item'), (A, 'block'), (V, 'block')):
        try: return Image.open(f'{root}/textures/{sub}/{name}.png' if root == A else f'{V}/{sub}/{name}.png').convert('RGBA').crop((0, 0, 16, 16))
        except FileNotFoundError: pass
    raise FileNotFoundError(name)
def cube(top, side):
    """A block's inventory icon: top and two sides, shaded like the game."""
    t, s = icon(top), icon(side); out = Image.new('RGBA', (16, 16)); px = out.load()
    for y in range(16):
        for x in range(16):
            # left face, right face, top (diamond)
            dx, dy = x - 7.5, y
            if dy < 8 - abs(dx) / 2 + 0 and dy >= abs(dx) / 2 - 0.5 + 0:
                u = int(((dx / 2 + (dy - 4)) + 4) * 2) % 16; v = int(((-dx / 2 + (dy - 4)) + 4) * 2) % 16; c = t.getpixel((u, v)); px[x, y] = c
            elif dx < 0 and dy >= abs(dx) / 2 + 3.5 and dy < 16 - abs(dx) / 2 + 0:
                u = int((dx + 8) * 2) % 16; v = int((dy - 4 + dx / 2) * 1.6) % 16; c = s.getpixel((u, v)); px[x, y] = tuple(int(k * .8) for k in c[:3]) + (c[3],)
            elif dx >= 0 and dy >= abs(dx) / 2 + 3.5 and dy < 16 - abs(dx) / 2 + 0:
                u = int(dx * 2) % 16; v = int((dy - 4 - dx / 2) * 1.6) % 16; c = s.getpixel((u, v)); px[x, y] = tuple(int(k * .6) for k in c[:3]) + (c[3],)
    return out
def put(im, ic, x, y, n=None, ghost=False, red=False):
    if ghost: ic = Image.blend(Image.new('RGBA', (16, 16), (139, 139, 139, 0)), ic, 0.55); ic.putalpha(Image.eval(ic.getchannel('A'), lambda a: a * 150 // 255))
    im.alpha_composite(ic, (x, y))
    if n is not None: s = str(n); text(im, s, x + 17 - width(s), y + 9, 0xff5555 if red else 0xffffff, True)

W, H = 256, 234
im = Image.new('RGBA', (W + 40, H + 40), (60, 60, 60, 255)); d = ImageDraw.Draw(im); X, Y = 20, 20
panel(d, X, Y, W, H); text(im, 'Assembler', X + 8, Y + 6)
I = {k: icon(k) for k in ('iron_plate', 'emberbrass_plate', 'emberbrass_gear', 'steel_gear', 'steel_plate', 'iron_ingot', 'redstone', 'stick', 'moonsilver_plate')}
ARM = Image.open(sys.argv[5]).convert('RGBA').resize((16, 16), Image.LANCZOS) if len(sys.argv) > 5 else icon('iron_plate')
PIST = cube('piston_top', 'piston_side')
# saved recipes: up to 20
text(im, 'Saved', X + 8, Y + 20); saved = [ARM, I['steel_gear'], I['emberbrass_gear'], I['steel_plate'], cube('chest', 'chest') if False else I['moonsilver_plate'], PIST]
for i in range(20):
    sx, sy = X + 7 + (i % 4) * 18, Y + 30 + (i // 4) * 18; slot(d, sx, sy)
    if i < len(saved): put(im, saved[i], sx + 1, sy + 1)
d.rectangle((X + 7, Y + 30, X + 7 + 17, Y + 30 + 17), outline='#ffffff')                       # the one picked
text(im, '6/20', X + 7 + 72 - width('6/20'), Y + 20, 0x707070)
# the recipe: ghost 3x3 grid, arrow, result
gx, gy = X + 88, Y + 30; text(im, 'Transfer Arm', gx, Y + 20)
grid = [None, 'emberbrass_plate', 'emberbrass_gear', None, 'emberbrass_plate', None, 'iron_plate', 'PISTON', 'iron_plate']
for i, g in enumerate(grid):
    sx, sy = gx + (i % 3) * 18, gy + (i // 3) * 18; slot(d, sx, sy)
    if g: put(im, PIST if g == 'PISTON' else I[g], sx + 1, sy + 1, ghost=True)
ax = gx + 58; [d.line((ax + i, gy + 23 + abs(i - 8) * 0, ax + i, gy + 31), fill='#8b8b8b') for i in range(0)]
for i in range(16): rect(d, ax + i, gy + 25, 1, 4, '#8b8b8b')
for i in range(6): rect(d, ax + 16 + i, gy + 21 + i, 1, 12 - 2 * i, '#8b8b8b')
inset(d, ax + 26, gy + 15, 26, 26); put(im, ARM, ax + 31, gy + 20, 4)
# how many, save or make once
qx, qy = gx, gy + 58; text(im, 'Make', qx, qy + 6); button(im, d, qx + 26, qy, 16, '-'); inset(d, qx + 44, qy + 2, 28, 16, '#000'); text(im, '4', qx + 44 + 14 - width('4') // 2, qy + 6, 0xffffff); button(im, d, qx + 74, qy, 16, '+')
button(im, d, qx + 96, qy, 56, 'Save', on=True); button(im, d, qx + 96, qy + 22, 56, 'Make once')
# linked machines
text(im, 'Machines', X + 8, Y + 126)
press = cube('machine_brass_emberbrass', 'machine_brass_emberbrass') if False else icon('mechanical_press') if False else None
for i, m in enumerate(('Press', 'Crucible', 'Smelter')):
    sx = X + 7 + i * 18; slot(d, sx, Y + 136)
for i, n in enumerate(('mechanical_press', 'alloy_crucible', 'hearth_smelter')):
    try: put(im, Image.open(f'/tmp/mach_{n}.png').convert('RGBA').resize((16, 16), Image.LANCZOS), X + 8 + i * 18, Y + 137)
    except FileNotFoundError: pass
text(im, '3 linked', X + 64, Y + 141, 0x707070)
# the plan
px, py = X + 7, Y + 158; inset(d, px, py, W - 14, 50, '#8b8b8b'); rect(d, px + 1, py + 1, W - 16, 48, '#a8a8a8')
text(im, 'Have', px + 4, py + 4); put(im, I['iron_plate'], px + 36, py + 1, 8); put(im, I['emberbrass_plate'], px + 54, py + 1, 8); put(im, PIST, px + 72, py + 1, 2)
text(im, 'Makes first', px + 4, py + 20); put(im, I['emberbrass_gear'], px + 64, py + 17, 4); text(im, 'Press', px + 84, py + 21, 0x505050); put(im, PIST, px + 120, py + 17, 2); text(im, 'crafting', px + 140, py + 21, 0x505050)
text(im, 'Missing', px + 4, py + 36, 0xb02020); put(im, I['redstone'], px + 64, py + 33, 2, red=True); text(im, '2 Redstone Dust', px + 84, py + 37, 0xb02020)
button(im, d, X + W - 7 - 70, Y + H - 26, 70, 'Start', red=False); rect(d, X + W - 7 - 69, Y + H - 25, 68, 18, '#6f6f6f'); text(im, 'Start', X + W - 7 - 35 - width('Start') // 2, Y + H - 20, 0xa0a0a0); text(im, 'Waiting for 2 Redstone Dust', X + 8, Y + H - 19, 0x707070)
im.crop((0, 0, W + 40, H + 40)).resize(((W + 40) * 3, (H + 40) * 3), Image.NEAREST).save(OUT)

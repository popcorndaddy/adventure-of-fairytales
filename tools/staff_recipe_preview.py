"""Crafting-grid previews of the Traveler's Staff recipe options, drawn like the vanilla crafting table at GUI scale 4.
Textures: vanilla 1.20.1 (reference only, kept out of the repo) and our staff icon."""
from PIL import Image, ImageDraw, ImageFont
import sys, os

REF = sys.argv[1]
OUT = sys.argv[2]
S = 4  # GUI scale

def tex(name):
    return Image.open(os.path.join(REF, name + '.png')).convert('RGBA')

def up(img, s=S):
    return img.resize((img.width * s, img.height * s), Image.NEAREST)

def tint(img, rgb):
    out = img.copy(); px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = px[x, y]
            px[x, y] = (r * rgb[0] // 255, g * rgb[1] // 255, b * rgb[2] // 255, a)
    return out

def block_icon(face, size=16 * S):
    """Inventory-style isometric cube of one texture (top lit, left mid, right dark)."""
    t = face.load(); n = face.width
    out = Image.new('RGBA', (size, size)); o = out.load()
    s = size / 64.0
    T, L, R, C = (32 * s, 3 * s), (4 * s, 17 * s), (60 * s, 17 * s), (32 * s, 31 * s)
    BL, BR, B = (4 * s, 47 * s), (60 * s, 47 * s), (32 * s, 61 * s)
    def solve(p, origin, ea, eb):
        # p = origin + u*ea + v*eb
        px_, py_ = p[0] - origin[0], p[1] - origin[1]
        det = ea[0] * eb[1] - ea[1] * eb[0]
        u = (px_ * eb[1] - py_ * eb[0]) / det
        v = (ea[0] * py_ - ea[1] * px_) / det
        return u, v
    faces = [  # origin, edge u, edge v, shade
        (L, (T[0] - L[0], T[1] - L[1]), (C[0] - L[0], C[1] - L[1]), 1.0),        # top: L->T is u, L->C is v
        (L, (C[0] - L[0], C[1] - L[1]), (BL[0] - L[0], BL[1] - L[1]), 0.8),      # left (front-left)
        (C, (R[0] - C[0], R[1] - C[1]), (B[0] - C[0], B[1] - C[1]), 0.6),        # right (front-right)
    ]
    for y in range(size):
        for x in range(size):
            p = (x + 0.5, y + 0.5)
            for origin, ea, eb, sh in faces:
                u, v = solve(p, origin, ea, eb)
                if 0 <= u < 1 and 0 <= v < 1:
                    r, g, b, a = t[min(n - 1, int(u * n)), min(n - 1, int(v * n))]
                    if a:
                        o[x, y] = (int(r * sh), int(g * sh), int(b * sh), 255)
                    break
    return out

FOLIAGE = (0x48, 0xB5, 0x18)  # vanilla default foliage tint for oak leaves in the inventory
ICONS = {
    'L': block_icon(tint(tex('oak_leaves'), FOLIAGE)),
    'S': up(tex('stick')),
    'B': up(tex('sweet_berries')),
    'G': up(tex('glow_berries')),
    'E': up(tex('emerald')),
    'N': up(tex('gold_nugget')),
}
STAFF = up(tex('traveler_staff'))

gui = tex('crafting_table')
panel = Image.new('RGBA', (176, 84))
panel.paste(gui.crop((0, 0, 176, 78)), (0, 0))
panel.paste(gui.crop((0, 162, 176, 166)), (0, 80))
panel.paste(gui.crop((0, 78, 176, 80)), (0, 78))
# Clear the gap rows between 78 and 80 with the panel's fill colour
fill = gui.getpixel((10, 70))
for x in range(4, 172):
    for y in range(74, 80):
        panel.putpixel((x, y), fill)
PANEL = up(panel)

def grid(pattern):
    img = PANEL.copy()
    for r, row in enumerate(pattern):
        for c, ch in enumerate(row):
            if ch != ' ':
                ic = ICONS[ch]
                img.alpha_composite(ic, ((30 + c * 18) * S, (17 + r * 18) * S))
    img.alpha_composite(STAFF, (124 * S, 35 * S))
    return img

OPTIONS = [
    ('A', 'Forest only', ['LBL', ' S ', ' S '],
     ['2 leaves, 1 sweet berries, 2 sticks.',
      'Everything comes from the forests where',
      'Leafy lives, so you can make it the day',
      'you meet him. Cheapest of the three.']),
    ('B', 'Emerald and gold', ['LEL', 'NSN', ' S '],
     ['2 leaves, 1 emerald, 2 gold nuggets, 2 sticks.',
      'Matches the staff\'s look piece by piece: the',
      'green gem in the fork and the gold band.',
      'Needs one emerald (villager trade or mining).']),
    ('C', 'Glow berries and gold', ['LGL', 'NSN', ' S '],
     ['2 leaves, 1 glow berries, 2 gold nuggets, 2 sticks.',
      'Glow berries stand in for the gem, which',
      'glows in your hand. No emerald needed,',
      'but glow berries grow in lush caves.']),
]

title_f = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 30)
body_f = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 22)
pad = 40
cw, ch = PANEL.width, PANEL.height
W = pad + len(OPTIONS) * (cw + pad)
H = pad + 50 + ch + 30 + 4 * 30 + pad
sheet = Image.new('RGBA', (W, H), (236, 232, 222, 255))
d = ImageDraw.Draw(sheet)
for i, (key, name, pat, lines) in enumerate(OPTIONS):
    x = pad + i * (cw + pad)
    d.text((x, pad), f'{key}. {name}', font=title_f, fill=(40, 34, 28))
    sheet.alpha_composite(grid(pat), (x, pad + 50))
    y = pad + 50 + ch + 24
    for ln in lines:
        d.text((x, y), ln, font=body_f, fill=(60, 52, 44)); y += 30
sheet.convert('RGB').save(OUT)
for key, name, pat, _ in OPTIONS:
    grid(pat).convert('RGB').save(os.path.join(os.path.dirname(OUT), f'staff_recipe_{key}.png'))
print('saved', OUT, sheet.size)

"""Preview of a quest chapter as FTB Quests would draw it: the grey grid, branching connection lines, round quests,
hexagon milestones, a gear for the chapter's hub, section labels and a chapter banner. For layout previews only.

Usage: python3 chapter_mock.py <vanilla textures dir> <ascii.png> <out.png>"""
import sys, math, os
import cairocffi as cairo
from PIL import Image

TEX, ASCII, OUT = sys.argv[1:4]
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
OURS = os.path.join(ROOT, 'buddies-mod/res/assets/aof_buddies/textures/item')
W, H, U = 1920, 1080, 46          # screen size and pixels per quest unit
CX, CY = W // 2, H // 2 + 150

def item_icon(name):
    for p in (f'{TEX}/item/{name}.png', f'{OURS}/{name}.png'):
        if os.path.exists(p): return Image.open(p).convert('RGBA')
    return block_icon(name)

def block_icon(name):
    """A block as an item slot shows it: an isometric cube, each texel drawn as its own little face."""
    def t(n):
        p = f'{TEX}/block/{name}_{n}.png'
        return Image.open(p).convert('RGBA').crop((0, 0, 16, 16)) if os.path.exists(p) else None
    front = t('front') or Image.open(f'{TEX}/block/{name}.png').convert('RGBA').crop((0, 0, 16, 16))
    side = t('side') or front
    top = t('top') or side
    S = 64
    surf = cairo.ImageSurface(cairo.FORMAT_ARGB32, S, S); g = cairo.Context(surf); g.set_antialias(cairo.ANTIALIAS_NONE)
    faces = [  # (texture, corner origin, u axis, v axis, shade)
        (top, (S / 2, 2), (S / 2 / 16, S / 4 / 16), (-S / 2 / 16, S / 4 / 16), 1.0),
        (side, (2, S / 4 + 2), (S / 2 / 16 - 2 / 16, S / 4 / 16), (0, S / 2 / 16), 0.62),
        (front, (S / 2, S / 2 + 2), (S / 2 / 16 - 2 / 16, -S / 4 / 16), (0, S / 2 / 16), 0.8),
    ]
    for tex, (ox, oy), (ux, uy), (vx, vy), shade in faces:
        for v in range(16):
            for u in range(16):
                r, gg, b, a = tex.getpixel((u, v))
                if a < 10: continue
                g.set_source_rgba(r / 255 * shade, gg / 255 * shade, b / 255 * shade, 1)
                x, y = ox + u * ux + v * vx, oy + u * uy + v * vy
                g.move_to(x, y); g.line_to(x + ux, y + uy); g.line_to(x + ux + vx, y + uy + vy); g.line_to(x + vx, y + vy); g.close_path()
                g.fill_preserve(); g.set_line_width(0.6); g.stroke()
    surf.flush()
    return Image.frombuffer('RGBA', (S, S), bytes(surf.get_data()), 'raw', 'BGRA', 0, 1).copy()

# ---- the chapter: (key, title, icon, x, y, shape, size, deps)
Q = [
    ('hub', 'Welcome to Fairytale', 'writable_book', 0, 0, 'gear', 2.0, []),
    # shelter (west): a sub-hub with spokes
    ('craft', 'A Place to Start', 'crafting_table', -4.4, 0, 'circle', 1.35, ['hub']),
    ('furnace', 'Fire and Iron', 'furnace', -6.4, -1.5, 'circle', 1, ['craft']),
    ('chest', 'Somewhere to Keep It', 'chest_minecart', -6.9, 0.2, 'circle', 1, ['craft']),
    ('bed', 'Sleep Tight', 'campfire', -6.2, 1.9, 'circle', 1, ['craft']),
    ('torch', 'Light the Dark', 'lantern', -8.6, -1.7, 'circle', 1, ['furnace']),
    # food (east)
    ('seeds', 'Seeds and Soil', 'wheat_seeds', 4.4, 0, 'circle', 1.35, ['hub']),
    ('bread', 'Daily Bread', 'bread', 6.4, -1.5, 'circle', 1, ['seeds']),
    ('cook', 'A Warm Meal', 'cooked_beef', 6.9, 0.2, 'circle', 1, ['seeds']),
    ('bucket', 'Water Close By', 'bucket', 6.2, 1.9, 'circle', 1, ['seeds']),
    ('feast', 'A Full Larder', 'bowl', 8.6, -1.7, 'circle', 1, ['bread']),
    # tools and iron (north-west, leading up to the chapter's goal)
    ('wpick', 'First Tools', 'wooden_pickaxe', -2.4, -2.8, 'circle', 1.1, ['hub']),
    ('spick', 'Stone Age', 'stone_pickaxe', -4.0, -4.3, 'circle', 1, ['wpick']),
    ('raw', 'Veins of Iron', 'raw_iron', -2.2, -5.4, 'circle', 1, ['spick']),
    ('iron', 'The Iron Age', 'iron_ingot', 0, -6.3, 'hexagon', 1.7, ['raw', 'boat']),
    # exploring (north-east)
    ('map', 'Where Am I?', 'map', 2.4, -2.8, 'circle', 1.1, ['hub']),
    ('compass', 'True North', 'compass_16', 4.2, -3.9, 'circle', 1, ['map']),
    ('boat', 'Across the Water', 'oak_boat', 2.2, -5.0, 'circle', 1, ['map']),
    # your path (south)
    ('path', 'Choose Your Path', 'emblem_knight', 0, 3.4, 'hexagon', 1.5, ['hub']),
    ('ability', 'Signature Ability', 'emblem_ranger', -2.3, 4.6, 'circle', 1, ['path']),
    ('rank', 'Rank II', 'emblem_mage', 2.3, 4.6, 'circle', 1, ['path']),
    ('effigy', 'A Change of Fate', 'effigy_of_fate', 0, 6.0, 'circle', 1, ['path']),
]
LABELS = [('SHELTER', -7.0, -3.0), ('FOOD AND FARMING', 7.0, 3.4), ('TOOLS AND IRON', -6.2, -5.6),
          ('EXPLORING', 5.6, -5.6), ('YOUR PATH', -5.0, 4.0), ('THE GOAL', 0, -7.9)]
SECTION = {'craft': 'shelter', 'furnace': 'shelter', 'chest': 'shelter', 'bed': 'shelter', 'torch': 'shelter',
           'seeds': 'food', 'bread': 'food', 'cook': 'food', 'bucket': 'food', 'feast': 'food',
           'wpick': 'tools', 'spick': 'tools', 'raw': 'tools', 'iron': 'goal', 'map': 'explore', 'compass': 'explore', 'boat': 'explore',
           'path': 'path', 'ability': 'path', 'rank': 'path', 'effigy': 'path', 'hub': 'goal'}
COLOR = {'shelter': (0.86, 0.55, 0.30), 'food': (0.55, 0.78, 0.40), 'tools': (0.62, 0.72, 0.86), 'explore': (0.42, 0.76, 0.78),
         'path': (0.68, 0.53, 0.92), 'goal': (0.90, 0.72, 0.36)}
LABEL_COLOR = {'SHELTER': 'shelter', 'FOOD AND FARMING': 'food', 'TOOLS AND IRON': 'tools', 'EXPLORING': 'explore', 'YOUR PATH': 'path', 'THE GOAL': 'goal'}
POS = {k: (CX + x * U, CY + y * U) for k, _, _, x, y, *_ in Q}

surf = cairo.ImageSurface(cairo.FORMAT_ARGB32, W, H)
c = cairo.Context(surf)
# background: FTB's grey with a faint grid
g0 = cairo.LinearGradient(0, 0, 0, H); g0.add_color_stop_rgb(0, 0.10, 0.12, 0.20); g0.add_color_stop_rgb(1, 0.16, 0.13, 0.20)
c.set_source(g0); c.paint()
glow = cairo.RadialGradient(CX, CY, 40, CX, CY, 700); glow.add_color_stop_rgba(0, 0.95, 0.70, 0.40, 0.16); glow.add_color_stop_rgba(1, 0.95, 0.70, 0.40, 0)
c.set_source(glow); c.paint()
vig = cairo.RadialGradient(CX, H / 2, 300, CX, H / 2, 1150); vig.add_color_stop_rgba(0, 0, 0, 0, 0); vig.add_color_stop_rgba(1, 0, 0, 0, 0.55)
c.set_source(vig); c.paint()
c.set_line_width(1)
for x in range(0, W, 16):
    c.set_source_rgba(0.8, 0.85, 1, 0.03); c.move_to(x + .5, 0); c.line_to(x + .5, H); c.stroke()
for y in range(0, H, 16):
    c.set_source_rgba(0.8, 0.85, 1, 0.03); c.move_to(0, y + .5); c.line_to(W, y + .5); c.stroke()

# connection lines, with chevrons pointing the way
def line(a, b, col=(0.72, 0.58, 0.40)):
    (x0, y0), (x1, y1) = a, b
    c.set_line_cap(cairo.LINE_CAP_ROUND)
    c.set_source_rgba(0.12, 0.10, 0.10, 0.6); c.set_line_width(9); c.move_to(x0, y0); c.line_to(x1, y1); c.stroke()
    c.set_source_rgb(*col); c.set_line_width(6); c.move_to(x0, y0); c.line_to(x1, y1); c.stroke()
    L = math.hypot(x1 - x0, y1 - y0); ux, uy = (x1 - x0) / L, (y1 - y0) / L
    c.set_source_rgba(col[0] * .55, col[1] * .55, col[2] * .55, 0.9); c.set_line_width(1.6)
    for d in range(14, int(L) - 10, 9):
        px, py = x0 + ux * d, y0 + uy * d
        c.move_to(px - ux * 3 - uy * 3, py - uy * 3 + ux * 3); c.line_to(px, py); c.line_to(px - ux * 3 + uy * 3, py - uy * 3 - ux * 3); c.stroke()
for k, _, _, _, _, _, _, deps in Q:
    for d in deps:
        cc = COLOR[SECTION[k]]
        line(POS[d], POS[k], tuple(0.45 + v * 0.45 for v in cc))

def shape_path(kind, x, y, r):
    if kind == 'circle': c.arc(x, y, r, 0, 2 * math.pi); return
    if kind == 'hexagon':
        for i in range(6):
            a = math.pi / 6 + i * math.pi / 3
            (c.move_to if i == 0 else c.line_to)(x + r * math.cos(a), y + r * math.sin(a))
        c.close_path(); return
    if kind == 'gear':
        teeth = 8
        for i in range(teeth * 4):
            a = i * 2 * math.pi / (teeth * 4)
            rr = r if (i % 4) in (0, 1) else r * 0.84
            (c.move_to if i == 0 else c.line_to)(x + rr * math.cos(a), y + rr * math.sin(a))
        c.close_path()

def node(kind, x, y, size, col):
    r = U * 0.72 * size
    shape_path(kind, x, y + 3, r); c.set_source_rgba(0, 0, 0, 0.35); c.fill()
    shape_path(kind, x, y, r)
    g = cairo.RadialGradient(x - r * .3, y - r * .35, r * .1, x, y, r)
    g.add_color_stop_rgb(0, 0.24 + col[0] * .16, 0.24 + col[1] * .16, 0.28 + col[2] * .16); g.add_color_stop_rgb(1, 0.11, 0.12, 0.16)
    c.set_source(g); c.fill_preserve()
    c.set_source_rgb(*col); c.set_line_width(3 if kind == 'circle' else 4); c.stroke()
    shape_path(kind, x, y, r - 4); c.set_source_rgba(col[0], col[1], col[2], 0.22); c.set_line_width(2); c.stroke()
    if kind == 'gear':
        shape_path('circle', x, y, r * 0.66); c.set_source_rgb(0.15, 0.15, 0.20); c.fill_preserve()
        c.set_source_rgba(*col, 0.6); c.set_line_width(2); c.stroke()

for k, title, icon, x, y, kind, size, deps in Q:
    node(kind, *POS[k], size, COLOR[SECTION[k]])
surf.flush()
canvas = Image.frombuffer('RGBA', (W, H), bytes(surf.get_data()), 'raw', 'BGRA', 0, 1).copy()

for k, title, icon, x, y, kind, size, deps in Q:
    ic = item_icon(icon)
    s = int(U * 0.95 * size) // 16 * 16 or 16
    ic = ic.resize((s, s), Image.NEAREST if ic.width <= 32 else Image.LANCZOS)
    px, py = POS[k]
    canvas.alpha_composite(ic, (int(px - s / 2), int(py - s / 2)))

# ---- text in the game's font
font = Image.open(ASCII).convert('RGBA')
def gw(ch):
    cc = ord(ch); g = font.crop(((cc % 16) * 8, (cc // 16) * 8, (cc % 16) * 8 + 8, (cc // 16) * 8 + 8))
    cols = [x for x in range(8) if any(g.getpixel((x, y))[3] for y in range(8))]
    return g, (4 if ch == ' ' else (max(cols) + 2 if cols else 4))
def text(t, x, y, scale, rgb, spacing=0, centre=True, shadow=True):
    w = sum(gw(ch)[1] + spacing for ch in t) * scale
    x0 = x - w / 2 if centre else x
    for pass_, col, off in ((0, (rgb[0] // 4, rgb[1] // 4, rgb[2] // 4), scale), (1, rgb, 0)):
        if pass_ == 0 and not shadow: continue
        cx = x0
        for ch in t:
            g, a = gw(ch)
            m = g.getchannel('A').resize((8 * scale, 8 * scale), Image.NEAREST)
            lay = Image.new('RGBA', m.size, col + (255,)); lay.putalpha(m)
            canvas.alpha_composite(lay, (int(cx + off), int(y + off)))
            cx += (a + spacing) * scale
for t, x, y in LABELS:
    col = tuple(int(255 * min(1, v * 0.55 + 0.45)) for v in COLOR[LABEL_COLOR[t]])
    text(t, CX + x * U, CY + y * U - 12, 3, col, spacing=1)

# the chapter banner (tools/quests/banners.py), shown 3x
BAN = os.path.join(os.path.dirname(OUT), 'banners', 'banner_first_days.png')
if os.path.exists(BAN):
    b = Image.open(BAN).convert('RGBA'); b = b.resize((b.width * 5 // 2, b.height * 5 // 2), Image.NEAREST)
    canvas.alpha_composite(b, (CX - b.width // 2, -6))
canvas.convert('RGB').save(OUT)

"""Mock-ups of the redesigned crate and machine screens (owner, 13 Dec: "the same interface as a sophisticated
backpack does getting bigger (as needed) and no more scroll wheel, also it needs the sorting mechanics").
Drawn in vanilla's own panel and slot style at GUI pixel size, then scaled x3. Our own item art; vanilla font.
Usage: python3 crate_ui.py <outdir>"""
import os, sys
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(__file__), '..', '..')
ITEMS = os.path.join(ROOT, 'industry-mod/res/assets/aof_industry/textures/item/')
FONT = Image.open('/tmp/mcfont/ascii.png').convert('RGBA')
S = 3
PANEL, LIGHT, SHADOW, EDGE = (198, 198, 198), (255, 255, 255), (85, 85, 85), (0, 0, 0)
SLOT, SLOT_D, SLOT_L = (139, 139, 139), (55, 55, 55), (255, 255, 255)
LABEL = (64, 64, 64)

# ---- font (vanilla ascii.png: 16x16 grid of 8x8 glyphs; width = rightmost lit column + 1) ----
def glyph(ch):
    c = ord(ch); gx, gy = (c % 16) * 8, (c // 16) * 8
    g = FONT.crop((gx, gy, gx + 8, gy + 8))
    w = 0
    for x in range(8):
        if any(g.getpixel((x, y))[3] for y in range(8)): w = x + 1
    return g, (4 if ch == ' ' else w)

def text(img, x, y, s, col=LABEL, shadow=False):
    for ch in s:
        g, w = glyph(ch)
        if shadow:
            sh = Image.new('RGBA', g.size, (62, 62, 62, 0)); sh.putalpha(g.getchannel('A'))
            img.paste(Image.new('RGBA', g.size, (62, 62, 62, 255)), (x + 1, y + 1), g)
        img.paste(Image.new('RGBA', g.size, col + (255,)), (x, y), g)
        x += w + 1
    return x

def text_w(s): return sum(glyph(c)[1] + 1 for c in s) - 1

# ---- vanilla-style pieces ----
def panel(d, x, y, w, h):
    d.rectangle([x + 1, y, x + w - 2, y + h - 1], fill=EDGE); d.rectangle([x, y + 1, x + w - 1, y + h - 2], fill=EDGE)
    d.rectangle([x + 1, y + 1, x + w - 2, y + h - 2], fill=PANEL)
    d.rectangle([x + 1, y + 1, x + w - 4, y + 2], fill=LIGHT); d.rectangle([x + 1, y + 1, x + 2, y + h - 4], fill=LIGHT)
    d.rectangle([x + 3, y + h - 3, x + w - 2, y + h - 2], fill=SHADOW); d.rectangle([x + w - 3, y + 3, x + w - 2, y + h - 2], fill=SHADOW)
    for px, py in ((x + w - 3, y + 2), (x + 2, y + h - 3)): d.point((px, py), fill=PANEL)

def slot(d, x, y, tint=None):
    d.rectangle([x, y, x + 17, y + 17], fill=SLOT_L); d.rectangle([x, y, x + 16, y + 16], fill=SLOT_D)
    d.rectangle([x + 1, y + 1, x + 16, y + 16], fill=tint or SLOT)
    d.point((x + 17, y), fill=SLOT); d.point((x, y + 17), fill=SLOT)

def item(img, x, y, name, n=1):
    t = Image.open(ITEMS + name + '.png').convert('RGBA').crop((0, 0, 16, 16))
    img.alpha_composite(t, (x + 1, y + 1))
    if n > 1:
        s = str(n); text(img, x + 18 - text_w(s), y + 10, s, (255, 255, 255), shadow=True)

def button(img, d, x, y, w, h, icon, pressed=False):
    """A vanilla-style raised button with a hand-placed 12x12 symbol: white with a 1 px drop shadow."""
    d.rectangle([x, y, x + w - 1, y + h - 1], fill=EDGE)
    d.rectangle([x + 1, y + 1, x + w - 2, y + h - 2], fill=(150, 150, 150) if pressed else (111, 111, 111))
    d.line([x + 1, y + 1, x + w - 2, y + 1], fill=(170, 170, 170)); d.line([x + 1, y + 1, x + 1, y + h - 2], fill=(170, 170, 170))
    d.line([x + 1, y + h - 2, x + w - 2, y + h - 2], fill=(76, 76, 76)); d.line([x + w - 2, y + 2, x + w - 2, y + h - 2], fill=(76, 76, 76))
    g = ICONS[icon]
    ix, iy = x + (w - 12) // 2, y + (h - 12) // 2 + (12 - len(g)) // 2
    for pass_, col, off in ((0, (56, 56, 56), 1), (1, (232, 232, 232), 0)):
        for r, row in enumerate(g):
            for c, ch in enumerate(row):
                if ch == '#': d.point((ix + c + off, iy + r + off), fill=col)

# hand-placed 12-wide symbols ('#' = lit pixel); each row is exactly 12 characters
ICONS = {
    'sort': ["............",
             "###......#..",
             "###......#..",
             ".........#..",
             ".........#..",
             "#####....#..",
             "#####....#..",
             ".........#..",
             ".......#####",
             "#######.###.",
             "#######..#..",
             "............"],
    'by_name': [".###.....#..",
                "#...#....#..",
                "#####....#..",
                "#...#....#..",
                "#...#....#..",
                ".........#..",
                ".........#..",
                "#####..#####",
                "...#....###.",
                "..#......#..",
                ".#..........",
                "#####......."],
    'by_mod': ["...#####....",
               "..#.....#...",
               ".#..###..#..",
               ".#.#..#..#..",
               ".#.#..#..#..",
               ".#.#..#..#..",
               ".#..##.##...",
               ".#..........",
               "..#.....#...",
               "...#####...."],
    'by_count': ["..........##",
                 "..........##",
                 "......##..##",
                 "......##..##",
                 "..##..##..##",
                 "..##..##..##",
                 "..##..##..##",
                 "..##..##..##",
                 "############"],
    'by_tags': ["...#########",
                "..#........#",
                ".#..##.....#",
                "#...##.....#",
                ".#.........#",
                "..#........#",
                "...#########"],
    'to_inv': ["......#.....",
               ".....###....",
               "....#####...",
               "......#.....",
               "......#.....",
               "..#...#...#.",
               "..#.......#.",
               "..#########."],
    'to_crate': ["......#.....",
                 "......#.....",
                 "......#.....",
                 "....#####...",
                 ".....###....",
                 "..#...#...#.",
                 "..#.......#.",
                 "..#########."],
}
for k, g in ICONS.items():
    assert all(len(r) == 12 for r in g), k

def search(d, img, x, y, w, hint='Search'):
    d.rectangle([x, y, x + w - 1, y + 11], fill=(160, 160, 160)); d.rectangle([x + 1, y + 1, x + w - 2, y + 10], fill=EDGE)
    text(img, x + 4, y + 2, hint, (110, 110, 110))

def inventory(img, d, x, y):
    for r in range(3):
        for c in range(9): slot(d, x + c * 18, y + r * 18)
    for c in range(9): slot(d, x + c * 18, y + 58)
    for c, (n, k) in enumerate([('emberbrass_ingot', 12), ('ember_charge', 40), (None, 0), ('plate_die', 1)]):
        if n: item(img, x + c * 18, y + 58, n, k)

def crate(title, inbox, cols, fill, note):
    """inbox slots in rows of `cols`, then the 9-slot unsure row, then the player's inventory; no scroll bar."""
    rows = -(-inbox // cols)
    W = 7 + cols * 18 + 7
    H = 17 + 16 + rows * 18 + 4 + 18 + 18 + 76 + 7
    img = Image.new('RGBA', (W + TAB_W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    ox = TAB_W - 4                                  # room for the upgrade tab on the left
    panel(d, ox, 0, W, H)
    text(img, ox + 8, 6, title)
    # the controls row: search on the left, sort + mode + transfers on the right
    search(d, img, ox + 8, 17, 72)
    bx = ox + W - 8 - 3 * 17 + 1
    for i, ic in enumerate(['sort', 'by_name', 'to_inv']): button(img, d, bx + i * 17, 15, 16, 16, ic)
    gy = 17 + 16
    for i in range(inbox): slot(d, ox + 7 + (i % cols) * 18, gy + (i // cols) * 18)
    for i, (n, k) in enumerate(fill):
        if n: item(img, ox + 7 + (i % cols) * 18, gy + (i // cols) * 18, n, k)
    uy = gy + rows * 18 + 4
    ux = ox + (W - 9 * 18) // 2
    for c in range(9): slot(d, ux + c * 18, uy, tint=(132, 150, 132))
    item(img, ux, uy, 'raw_moonsilver', 3)
    ly = uy + 18 + 5
    text(img, ox + 8, ly + 2, 'Inventory')
    button(img, d, ox + W - 8 - 16, ly - 2, 16, 16, 'to_crate')
    inventory(img, d, ox + (W - 9 * 18) // 2, ly + 15)
    # the upgrade tab, Sophisticated-style, on the left
    upgrade_tab(img, d, {54: 1, 81: 2, 108: 3, 135: 4}.get(inbox + 9, 1), ['speed_upgrade'])
    return img, note

TAB_W = 7 + 44 + 7          # the upgrade tab: wide enough for its "Upgrades" header

def upgrade_tab(img, d, slots, items):
    th = 16 + slots * 18 + 7
    panel(d, 0, 22, TAB_W, th)
    d.rectangle([TAB_W - 4, 24, TAB_W - 1, 22 + th - 4], fill=PANEL)      # joins the tab to the main panel
    text(img, 7, 28, 'Upgrades')
    sx = (TAB_W - 4 - 18) // 2 + 1
    for t in range(slots): slot(d, sx, 39 + t * 18)
    for t, n in enumerate(items): item(img, sx, 39 + t * 18, n)

def press():
    W, H = 176, 166
    img = Image.new('RGBA', (W + TAB_W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(img); ox = TAB_W - 4
    panel(d, ox, 0, W, H)
    text(img, ox + 8, 6, 'Mechanical Press')
    for i in range(3): slot(d, ox + 25 + i * 18, 16)
    item(img, ox + 25, 16, 'emberbrass_ingot', 2)
    slot(d, ox + 43, 35); item(img, ox + 43, 35, 'gear_die')
    slot(d, ox + 43, 53); item(img, ox + 43, 53, 'ember_charge', 6)
    for i, wdt in enumerate([1, 3, 3, 5, 5, 7, 7, 5]):                       # the flame, as on the current screen
        d.line([ox + 70 - wdt // 2, 57 + i, ox + 70 + wdt // 2, 57 + i], fill=(255, 160 - i * 10, 40))
    d.rectangle([ox + 92, 42, ox + 110, 44], fill=(130, 130, 130)); d.polygon([(ox + 110, 38), (ox + 117, 43), (ox + 110, 48)], fill=(130, 130, 130))
    d.rectangle([ox + 92, 42, ox + 103, 44], fill=(255, 255, 255))
    slot(d, ox + 124, 34); item(img, ox + 124, 34, 'emberbrass_gear', 3)
    text(img, ox + 8, 73, 'Inventory')
    inventory(img, d, ox + 7, 83)
    upgrade_tab(img, d, 3, ['speed_upgrade', 'efficiency_upgrade'])
    return img

def label(img, title, lines):
    big = img.resize((img.width * S, img.height * S), Image.NEAREST)
    pad = 24; tw = max(big.width, 760)
    out = Image.new('RGBA', (tw + 2 * pad, big.height + 120), (32, 28, 24, 255))
    out.alpha_composite(big, (pad, 96))
    t = Image.new('RGBA', (400, 30), (0, 0, 0, 0)); text(t, 0, 0, title, (240, 225, 200)); text(t, 0, 12, lines, (190, 175, 150))
    out.alpha_composite(t.resize((t.width * 2, t.height * 2), Image.NEAREST), (pad, 20))
    return out

if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    haul = [('emberbrass_ingot', 37), ('raw_emberstone', 21), ('ember_dust', 64), ('ember_dust', 18), ('iron_plate', 9),
            ('moonsilver_ingot', 6), ('emberbrass_plate', 14), ('moonsilver_wire', 32), ('emberbrass_gear', 4), ('ember_charge', 22),
            ('raw_moonsilver', 11), ('moonsilver_spring', 3), (None, 0), ('iron_plate', 64)]
    img, _ = crate('Sorting Crate', 45, 9, haul, '')
    label(img, 'Wooden crate: 54 slots, 9 wide', 'grows to fit, no scroll bar').save(os.path.join(out, '1_wooden_crate.png'))
    img, _ = crate('Moonsilver Sorting Crate', 126, 12, haul * 3, '')
    label(img, 'Moonsilver crate: 135 slots, 12 wide', 'wider instead of scrolling').save(os.path.join(out, '2_moonsilver_crate.png'))
    label(press(), 'Mechanical Press, same style', 'upgrade tab on the left').save(os.path.join(out, '3_press.png'))
    rows = [('sort', 'Sort the crate (the unsure row is never moved)'),
            ('by_name', 'Sort by Name (click to change)'),
            ('by_mod', 'Sort by Mod'),
            ('by_count', 'Sort by Count'),
            ('by_tags', 'Sort by Tags'),
            ('to_inv', 'Take out: items matching your inventory (Shift: all)'),
            ('to_crate', 'Put in: items matching the crate (Shift: all but hotbar)')]
    leg = Image.new('RGBA', (330, 20 * len(rows) + 6), (0, 0, 0, 0)); ld = ImageDraw.Draw(leg)
    for i, (ic, t) in enumerate(rows):
        button(leg, ld, 2, 3 + i * 20, 16, 16, ic); text(leg, 24, 7 + i * 20, t, (235, 225, 205))
    big = leg.resize((leg.width * S, leg.height * S), Image.NEAREST)
    o = Image.new('RGBA', (big.width + 48, big.height + 40), (32, 28, 24, 255)); o.alpha_composite(big, (24, 20))
    o.save(os.path.join(out, '4_buttons.png'))
    print('ok')

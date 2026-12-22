"""Mock-up of the Rune Core's screen (Ch 12-13): the Storage tab (every container in range as one inventory, like AE2 with no
drives) and the Craft tab (pick an Assembler recipe; the Core finds the parts, makes what's missing on your machines, and brings it
all to an Assembler). Vanilla's grey panel and slots, our Gui colours. Drawn at GUI pixels, shown at 3x.
    python3 screen.py <out dir>"""
import os, sys
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
ROOT = Path(__file__).resolve().parents[3]
OURS = ROOT / 'industry-mod/res/assets/aof_industry/textures'
VAN = Path('/tmp/vanilla/tex')
FONT = ImageFont.truetype(str(Path(__file__).resolve().parents[1] / 'fonts/Tiny5.ttf'), 8)
PANEL, EDGE, LIGHT, SHADOW = (198, 198, 198), (0, 0, 0), (255, 255, 255), (85, 85, 85)
SLOT, SLOT_D, SLOT_L, TEXT = (139, 139, 139), (55, 55, 55), (255, 255, 255), (64, 64, 64)
VIOLET, GREEN, RED, AMBER = (122, 82, 200), (60, 130, 60), (170, 60, 60), (150, 110, 40)

def icon(name):
    for p in (OURS / 'item' / f'{name}.png', VAN / 'item' / f'{name}.png', VAN / 'block' / f'{name}.png', OURS / 'block' / f'{name}.png'):
        if p.exists():
            im = Image.open(p).convert('RGBA'); return im.crop((0, 0, 16, 16))
    raise FileNotFoundError(name)

def panel(d, x, y, w, h):
    d.rectangle((x + 1, y, x + w - 2, y + h - 1), fill=EDGE); d.rectangle((x, y + 1, x + w - 1, y + h - 2), fill=EDGE)
    d.rectangle((x + 1, y + 1, x + w - 2, y + h - 2), fill=PANEL)
    d.rectangle((x + 1, y + 1, x + w - 4, y + 2), fill=LIGHT); d.rectangle((x + 1, y + 1, x + 2, y + h - 4), fill=LIGHT)
    d.rectangle((x + 3, y + h - 3, x + w - 2, y + h - 2), fill=SHADOW); d.rectangle((x + w - 3, y + 3, x + w - 2, y + h - 2), fill=SHADOW)

def slot(d, x, y, fill=SLOT):
    d.rectangle((x, y, x + 17, y + 17), fill=SLOT_L); d.rectangle((x, y, x + 16, y + 16), fill=SLOT_D); d.rectangle((x + 1, y + 1, x + 16, y + 16), fill=fill)

def text(d, x, y, s, col=TEXT): d.fontmode = '1'; d.text((x, y - 2), s, font=FONT, fill=col)
def count(im, d, x, y, n):
    s = n if isinstance(n, str) else (f'{n / 1000:.1f}k'.replace('.0k', 'k') if n >= 1000 else str(n))
    w = d.textlength(s, font=FONT); d.fontmode = '1'
    d.text((x + 17 - w + 1, y + 9), s, font=FONT, fill=(60, 60, 60)); d.text((x + 17 - w, y + 8), s, font=FONT, fill=(255, 255, 255))

def button(d, x, y, w, h, label, on=False, col=None):
    d.rectangle((x, y, x + w - 1, y + h - 1), fill=EDGE)
    d.rectangle((x + 1, y + 1, x + w - 2, y + h - 2), fill=(170, 150, 220) if on else (172, 172, 172))
    d.line([(x + 1, y + 1), (x + w - 2, y + 1)], fill=(230, 220, 255) if on else (220, 220, 220))
    d.line([(x + 1, y + h - 2), (x + w - 2, y + h - 2)], fill=(90, 70, 140) if on else (95, 95, 95))
    tw = d.textlength(label, font=FONT); text(d, x + (w - tw) / 2, y + (h - 6) / 2 + 1, label, col or ((40, 20, 70) if on else TEXT))

def tabs(d, x, y, active):
    for i, (name, ic) in enumerate((('Storage', 'iron_ingot'), ('Craft', 'emberbrass_gear'), ('Orders', 'book'))):
        tx = x + 4 + i * 62; on = i == active
        d.rectangle((tx, y - (16 if on else 14), tx + 58, y + (1 if on else -1)), fill=EDGE)
        d.rectangle((tx + 1, y - (15 if on else 13), tx + 57, y + (1 if on else -2)), fill=PANEL if on else (160, 160, 160))
        d.line([(tx + 1, y - (15 if on else 13)), (tx + 57, y - (15 if on else 13))], fill=LIGHT)
        text(d, tx + 6, y - (9 if on else 8), name)

def inventory(im, d, x, y, items):
    text(d, x, y - 9, 'Inventory')
    for r in range(4):
        for c in range(9):
            sx, sy = x + c * 18, y + r * 18 + (4 if r == 3 else 0); slot(d, sx, sy)
            k = r * 9 + c
            if k in items: im.alpha_composite(icon(items[k][0]), (sx + 1, sy + 1)); count(im, d, sx, sy, items[k][1]) if items[k][1] > 1 else None

def storage():
    W, H = 256, 254; im = Image.new('RGBA', (W, H + 18), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    tabs(d, 0, 18, 0); panel(d, 0, 18, W, H); y0 = 18
    text(d, 8, y0 + 7, 'Rune Core'); text(d, 120, y0 + 7, '412 kinds in 37 containers', (110, 110, 110))
    d.rectangle((8, y0 + 17, 158, y0 + 28), fill=EDGE); d.rectangle((9, y0 + 18, 157, y0 + 27), fill=(20, 20, 20)); text(d, 12, y0 + 22, 'Search...', (150, 150, 150))
    button(d, 162, y0 + 16, 28, 13, 'Most'); button(d, 192, y0 + 16, 28, 13, 'A-Z'); button(d, 222, y0 + 16, 26, 13, 'Mod')
    items = [('cobblestone', 12400), ('iron_ingot', 1834), ('raw_iron', 642), ('coal', 1210), ('oak_log', 896), ('oak_planks', 2304),
             ('copper_ingot', 512), ('gold_ingot', 233), ('redstone', 1650), ('emberbrass_ingot', 388), ('moonsilver_ingot', 142),
             ('iron_plate', 256), ('emberbrass_gear', 64), ('emberbrass_plate', 96), ('moonsilver_wire', 75), ('diamond', 47),
             ('emerald', 31), ('lapis_lazuli', 420), ('quartz', 380), ('amethyst_shard', 211), ('string', 330), ('bone', 268),
             ('gunpowder', 145), ('ender_pearl', 22), ('flint', 90), ('leather', 74), ('feather', 115), ('bread', 64), ('apple', 41),
             ('wheat_seeds', 512), ('crushed_iron', 128), ('crushed_copper', 96), ('ember_dust', 210), ('raw_gold', 88), ('stick', 600),
             ('glass_bottle', 30), ('experience_bottle', 16), ('blaze_powder', 40), ('echo_shard', 6), ('prismarine_crystals', 54),
             ('runesteel_ingot', 24), ('blank_sigil', 4), ('kindling_sigil', 1), ('bucket', 9), ('honey_bottle', 12), ('book', 37),
             ('netherite_ingot', 3), ('heart_of_the_sea', 1), ('nether_star', 1), ('spyglass', 1), ('iron_pickaxe', 2), ('iron_sword', 1),
             ('golden_apple', 3), ('slime_ball', 58), ('glowstone_dust', 177), ('sugar', 96), ('paper', 240), ('clay_ball', 128), ('brick', 320),
             ('nether_brick', 64), ('magma_cream', 18), ('ghast_tear', 5), ('glow_ink_sac', 27), ('ink_sac', 63), ('iron_nugget', 290)]
    COLS, ROWS, gx, gy = 13, 5, 8, y0 + 34
    for r in range(ROWS):
        for c in range(COLS):
            sx, sy = gx + c * 18, gy + r * 18; slot(d, sx, sy); k = r * COLS + c
            if k < len(items): im.alpha_composite(icon(items[k][0]), (sx + 1, sy + 1)); count(im, d, sx, sy, items[k][1])
    d.rectangle((243, gy, 249, gy + ROWS * 18 - 1), fill=SLOT_D); d.rectangle((244, gy + 1, 248, gy + 30), fill=(198, 198, 198))   # scroll bar
    text(d, 8, gy + ROWS * 18 + 6, 'Put things away here: they float to where that kind is kept.', (110, 110, 110))
    inventory(im, d, 47, y0 + 168, {0: ('iron_pickaxe', 1), 1: ('iron_sword', 1), 2: ('bread', 23), 27: ('raw_iron', 40), 28: ('coal', 18)})
    return im

def craft():
    W, H = 256, 254; im = Image.new('RGBA', (W, H + 18), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    tabs(d, 0, 18, 1); panel(d, 0, 18, W, H); y0 = 18
    text(d, 8, y0 + 7, 'Craft'); text(d, 92, y0 + 7, '3 Assemblers and 6 machines in range', (110, 110, 110))
    d.rectangle((8, y0 + 17, 80, y0 + 28), fill=EDGE); d.rectangle((9, y0 + 18, 79, y0 + 27), fill=(20, 20, 20)); text(d, 12, y0 + 22, 'gear', (230, 230, 230))
    recipes = ['emberbrass_gear', 'iron_plate', 'moonsilver_wire', 'moonsilver_spring', 'emberbrass_plate', 'moonsilver_spool', 'drive_belt',
               'item_filter', 'parts_pouch', 'artificers_hammer', 'gear_shape', 'output_upgrade', 'efficiency_upgrade', 'inspectors_spectacles', 'blank_sigil', 'runesteel_ingot']
    for i, r in enumerate(recipes):
        sx, sy = 8 + (i % 4) * 18, y0 + 34 + (i // 4) * 18; slot(d, sx, sy, (175, 160, 220) if i == 0 else SLOT); im.alpha_composite(icon(r), (sx + 1, sy + 1))
    x = 88; y = y0 + 34
    d.rectangle((x, y - 2, 248, y + 104), fill=(185, 185, 185))
    slot(d, x + 4, y + 2); im.alpha_composite(icon('emberbrass_gear'), (x + 5, y + 3)); count(im, d, x + 4, y + 2, 16)
    text(d, x + 26, y + 6, 'Emberbrass Gear x16'); text(d, x + 26, y + 14, 'at an Assembler', (110, 110, 110))
    rows = [('emberbrass_plate', 'Emberbrass Plate', 'need 64, have 96', GREEN),
            ('emberbrass_ingot', 'Emberbrass Ingot', 'need 16, have 388', GREEN),
            ('iron_plate', 'Iron Plate', 'need 32, have 8', RED)]
    for i, (ic, name, s, col) in enumerate(rows):
        ry = y + 22 + i * 18; slot(d, x + 4, ry); im.alpha_composite(icon(ic), (x + 5, ry + 1))
        text(d, x + 26, ry + 4, name); text(d, x + 26, ry + 12, s, col)
    ry = y + 78; d.rectangle((x + 2, ry - 2, 246, ry + 22), fill=(200, 190, 230))
    im.alpha_composite(icon('iron_ingot'), (x + 4, ry + 1)); text(d, x + 22, ry + 4, 'Make 24 Iron Plate first:', (60, 40, 100))
    text(d, x + 22, ry + 12, '24 Iron Ingot to your Press, then on', (60, 40, 100))
    for i, n in enumerate(('1', '16', '64')): button(d, x + 2 + i * 24, y + 110, 22, 14, n, on=i == 1)
    button(d, 180, y + 108, 68, 18, 'Craft', on=True)
    text(d, 8, y + 112, 'All parts in range', GREEN)
    inventory(im, d, 47, y0 + 168, {0: ('iron_pickaxe', 1), 1: ('iron_sword', 1), 2: ('bread', 23), 27: ('raw_iron', 40), 28: ('coal', 18)})
    return im

if __name__ == '__main__':
    OUT = sys.argv[1]; os.makedirs(OUT, exist_ok=True)
    a, b = storage(), craft(); k = 3
    sheet = Image.new('RGBA', ((a.width * 2 + 24) * k, (a.height + 4) * k), (40, 40, 46, 255))
    sheet.alpha_composite(a.resize((a.width * k, a.height * k), Image.NEAREST), (0, 4 * k))
    sheet.alpha_composite(b.resize((b.width * k, b.height * k), Image.NEAREST), ((a.width + 24) * k, 4 * k))
    sheet.convert('RGB').save(f'{OUT}/ch12_core_screen.png'); print('ok')

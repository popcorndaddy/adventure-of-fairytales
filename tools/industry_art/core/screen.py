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
    """Two tabs on top of the panel: Storage and Craft (owner, 22 Dec: no Orders tab)."""
    for i, name in enumerate(('Storage', 'Craft')):
        tx = x + 4 + i * 62; on = i == active
        d.rectangle((tx, y - (16 if on else 14), tx + 58, y + (1 if on else -1)), fill=EDGE)
        d.rectangle((tx + 1, y - (15 if on else 13), tx + 57, y + (1 if on else -2)), fill=PANEL if on else (160, 160, 160))
        d.line([(tx + 1, y - (15 if on else 13)), (tx + 57, y - (15 if on else 13))], fill=LIGHT)
        text(d, tx + 6, y - (9 if on else 8), name)

def inventory(im, d, x, y, items, label=True):
    if label: text(d, x, y - 9, 'Inventory')
    for r in range(4):
        for c in range(9):
            sx, sy = x + c * 18, y + r * 18 + (4 if r == 3 else 0); slot(d, sx, sy)
            k = r * 9 + c
            if k in items:
                im.alpha_composite(icon(items[k][0]), (sx + 1, sy + 1))
                if items[k][1] > 1: count(im, d, sx, sy, items[k][1])

TINY = {'C': ['111', '100', '100', '100', '111'], 'r': ['000', '101', '110', '100', '100'], 'a': ['000', '011', '101', '101', '011'],
        'f': ['011', '010', '111', '010', '010'], 't': ['010', '111', '010', '010', '011']}
def tiny(d, x, y, s):
    """AE2-style small label in a slot's corner (the game draws it with its font at half size)."""
    for col, dy in (((60, 60, 60), 1), ((255, 255, 255), 0)):
        cx = x + dy
        for ch in s:
            for j, row in enumerate(TINY[ch]):
                for i, b in enumerate(row):
                    if b == '1': d.point((cx + i, y + j + dy), fill=col)
            cx += 3 if ch not in 'C' else 4
def side_button(im, d, x, y, kind, size_on=None):
    """AE2's buttons down the left edge: sort by, sort direction, what to show, and the screen's size (three choices)."""
    d.rectangle((x, y, x + 19, y + 19), fill=EDGE); d.rectangle((x + 1, y + 1, x + 18, y + 18), fill=(172, 172, 172))
    d.line([(x + 1, y + 1), (x + 18, y + 1)], fill=LIGHT); d.line([(x + 1, y + 1), (x + 1, y + 18)], fill=LIGHT)
    d.line([(x + 2, y + 18), (x + 18, y + 18)], fill=SHADOW); d.line([(x + 18, y + 2), (x + 18, y + 18)], fill=SHADOW)
    if kind == 'sort': text(d, x + 4, y + 7, 'AZ')
    elif kind == 'dir':
        for i in range(5): d.line([(x + 10 - i, y + 5 + i), (x + 10 + i, y + 5 + i)], fill=(50, 50, 50))
        d.rectangle((x + 9, y + 9, x + 11, y + 15), fill=(50, 50, 50))
    elif kind == 'view':
        im.alpha_composite(icon('amethyst_shard').resize((12, 12), Image.NEAREST), (x + 4, y + 4))
    elif kind == 'size':                                                            # three bars, the chosen height filled
        for i in range(3):
            bx = x + 4 + i * 4; h = 4 + i * 4
            d.rectangle((bx, y + 15 - h, bx + 2, y + 15), fill=VIOLET if i == size_on else (90, 90, 90))

def storage(rows=6, size_on=1, crafting=True, craftable=False):
    """The Storage tab, like AE2's crafting terminal: the title and search in the header, nine columns, the side buttons, a 3x3
    crafting grid, then the inventory. Three sizes change how many rows of storage show."""
    W = 195; H = rows * 18 + (196 if crafting else 116)
    im = Image.new('RGBA', (W + 26, H + 18), (0, 0, 0, 0)); d = ImageDraw.Draw(im); x0, y0 = 24, 18
    tabs(d, x0, y0, 0); panel(d, x0, y0, W, H)
    text(d, x0 + 7, y0 + 8, 'Rune Core')
    d.rectangle((x0 + 70, y0 + 4, x0 + W - 8, y0 + 14), fill=(100, 100, 100)); d.rectangle((x0 + 71, y0 + 5, x0 + W - 9, y0 + 13), fill=(30, 30, 30))
    text(d, x0 + 73, y0 + 9, '_', (230, 230, 230))
    for i, k in enumerate(('sort', 'dir', 'view', 'size')): side_button(im, d, 0, y0 + 4 + i * 22, k, size_on)
    items = ITEMS + (CRAFTABLE if craftable else [])
    gx, gy = x0 + 8, y0 + 18
    for r in range(rows):
        for c in range(9):
            sx, sy = gx + c * 18, gy + r * 18; slot(d, sx, sy); k = r * 9 + c
            if k < len(items):
                im.alpha_composite(icon(items[k][0]), (sx + 1, sy + 1))
                if items[k][1] == 0:                                                 # not stored, but the Core can make it
                    tiny(d, sx + 1, sy + 11, 'Craft')
                else: count(im, d, sx, sy, items[k][1])
    sb = gx + 9 * 18 + 4
    d.rectangle((sb, gy, sb + 11, gy + rows * 18 - 1), fill=SLOT_D); d.rectangle((sb + 1, gy + 1, sb + 11, gy + rows * 18 - 1), fill=SLOT)
    d.rectangle((sb + 1, gy + 1, sb + 10, gy + 15), fill=(198, 198, 198)); d.line([(sb + 1, gy + 1), (sb + 10, gy + 1)], fill=LIGHT)
    cy = gy + rows * 18 + 4
    if not crafting:
        inventory(im, d, x0 + 8, cy + 12, INV); return im
    text(d, x0 + 7, cy + 4, 'Crafting')
    for r in range(3):
        for c in range(3): slot(d, x0 + 30 + c * 18, cy + 12 + r * 18)
    ax, ay = x0 + 30 + 3 * 18 + 8, cy + 12 + 22
    d.rectangle((ax, ay + 3, ax + 14, ay + 6), fill=SLOT)
    for i in range(6): d.line([(ax + 14 + i, ay - 1 + i), (ax + 14 + i, ay + 10 - i)], fill=SLOT)
    d.rectangle((ax + 26, ay - 8, ax + 51, ay + 17), fill=SLOT_D); d.rectangle((ax + 27, ay - 7, ax + 51, ay + 17), fill=SLOT)
    inventory(im, d, x0 + 8, cy + 80 + 12, INV)
    return im

_ICONS = {}
def block_icon(name):
    """A machine's inventory icon, rendered from its real item model the way the game shows a block in a slot."""
    if name not in _ICONS:
        sys.path.insert(0, str(ROOT / 'tools/industry_art/zview')); import zview as Z
        A = ROOT / 'industry-mod/res/assets/aof_industry'
        S = Z.Scene({'aof_industry': str(A / 'textures'), 'minecraft': '/tmp/vanilla/tex'}, scale=4, size=(64, 64), centre=(8, 8, 8), yaw=45, pitch=30)
        S.c = S.c; S.model(str(A / 'models/item' / f'{name}.json'), str(A / 'models'))
        im = S.image((0, 0, 0)).convert('RGBA'); px = im.load()
        mask = Image.fromarray((S.img[..., 3] > 0).astype('uint8') * 255)
        im.putalpha(mask); bb = im.getbbox() or (0, 0, 64, 64); im = im.crop(bb)
        k = 15 / max(im.size); im = im.resize((max(1, round(im.width * k)), max(1, round(im.height * k))), Image.LANCZOS)
        out = Image.new('RGBA', (16, 16)); out.alpha_composite(im, ((16 - im.width) // 2, (16 - im.height) // 2)); _ICONS[name] = out
    return _ICONS[name]

def craft():
    """The Craft tab: the Assembler's own screen (saved recipes, the recipe grid and result, how many from 1 to 100 with up and down
    arrows, the machines it will use, the plan of what you have, need and are missing), made from the Core; the result goes into
    the Core."""
    W, H = 256, 296; im = Image.new('RGBA', (W, H + 18), (0, 0, 0, 0)); d = ImageDraw.Draw(im); y0 = 18
    tabs(d, 0, y0, 1); panel(d, 0, y0, W, H)
    text(d, 8, y0 + 8, 'Craft'); text(d, 8, y0 + 22, 'Saved'); text(d, 61, y0 + 22, '16/20', (112, 112, 112))
    saved = ['emberbrass_gear', 'iron_plate', 'moonsilver_wire', 'moonsilver_spring', 'emberbrass_plate', 'moonsilver_spool', 'drive_belt',
             'item_filter', 'parts_pouch', 'artificers_hammer', 'gear_shape', 'output_upgrade', 'efficiency_upgrade', 'inspectors_spectacles', 'blank_sigil', 'runesteel_ingot']
    for i in range(20):
        sx, sy = 7 + (i % 4) * 18, y0 + 30 + (i // 4) * 18; slot(d, sx, sy)
        if i < len(saved):
            im.alpha_composite(icon(saved[i]), (sx + 1, sy + 1))
            if i == 0: d.rectangle((sx, sy, sx + 17, sy + 17), outline=(255, 255, 255))
    GX, GY = 88, y0 + 30
    text(d, GX, y0 + 22, 'Emberbrass Gear')
    grid = [None, 'emberbrass_plate', None, 'emberbrass_plate', 'iron_plate', 'emberbrass_plate', None, 'emberbrass_plate', None]
    for i in range(9):
        sx, sy = GX + (i % 3) * 18, GY + (i // 3) * 18; slot(d, sx, sy)
        if grid[i]:
            g = icon(grid[i]).copy(); g.putalpha(g.getchannel('A').point(lambda a: a * 6 // 10)); im.alpha_composite(g, (sx + 1, sy + 1))
    ax, ay = GX + 58, GY
    d.rectangle((ax, ay + 25, ax + 15, ay + 28), fill=SLOT)
    for i in range(6): d.line([(ax + 16 + i, ay + 21 + i), (ax + 16 + i, ay + 32 - i)], fill=SLOT)
    d.rectangle((ax + 26, ay + 15, ax + 51, ay + 40), fill=SLOT_D); d.rectangle((ax + 27, ay + 16, ax + 51, ay + 40), fill=SLOT)
    im.alpha_composite(icon('emberbrass_gear'), (ax + 31, ay + 20))
    qx, qy = GX, GY + 58
    text(d, qx, qy + 7, 'Make')
    d.rectangle((qx + 26, qy + 1, qx + 55, qy + 18), fill=EDGE); d.rectangle((qx + 27, qy + 2, qx + 54, qy + 17), fill=(20, 20, 20))
    text(d, qx + 35, qy + 9, '16', (255, 255, 255))
    for k, yy in ((0, qy), (1, qy + 10)):                                          # up and down arrows, 1 to 100
        bx = qx + 57; d.rectangle((bx, yy, bx + 11, yy + 9), fill=EDGE); d.rectangle((bx + 1, yy + 1, bx + 10, yy + 8), fill=(172, 172, 172))
        for i in range(3):
            d.line([(bx + 5 - i, yy + (3 + i if k == 0 else 6 - i)), (bx + 6 + i, yy + (3 + i if k == 0 else 6 - i))], fill=(50, 50, 50))
    button(d, qx + 96, qy, 56, 20, 'Saved', on=True)
    MY = y0 + 150; text(d, 8, MY - 10, 'Machines'); text(d, 176, MY - 10, '10 in range', (112, 112, 112))
    mach = [('mechanical_press', 2), ('hearth_smelter', 3), ('alloy_crucible', 1), ('assembler', 3)]
    for i in range(10):
        sx = 7 + i * 20; slot(d, sx, MY)
    for i, (m, n) in enumerate((('iron_plate', 2), ('iron_ingot', 3), ('emberbrass_ingot', 1), ('emberbrass_gear', 3))):
        pass
    for i, (m, n) in enumerate((('mechanical_press', 2), ('hearth_smelter', 3), ('alloy_crucible', 1), ('mixing_vat', 1), ('assembler', 3))):
        im.alpha_composite(block_icon(m), (7 + i * 20 + 1, MY + 1)); count(im, d, 7 + i * 20, MY, n)
    PY = y0 + 182; text(d, 8, PY - 9, 'Plan')
    CW, CH = 77, 22; d.rectangle((7, PY, 7 + 3 * CW + 8, PY + 4 * CH + 2), fill=SLOT)
    plan = [('emberbrass_plate', 'have 64', 'HAVE'), ('emberbrass_ingot', 'have 16', 'HAVE'), ('iron_plate', 'have 8', 'HAVE'),
            ('iron_plate', 'make 8', 'NEED'), ('iron_ingot', 'have 8', 'HAVE'), ('emberbrass_plate', 'make 0', None)]
    plan = [('emberbrass_plate', 'have 48', 'HAVE'), ('emberbrass_plate', 'press 16', 'NEED'), ('emberbrass_ingot', 'have 16', 'HAVE'),
            ('iron_plate', 'have 8', 'HAVE'), ('iron_plate', 'press 8', 'NEED'), ('iron_ingot', 'have 8', 'HAVE')]
    col = {'HAVE': (181, 181, 181), 'NEED': (201, 185, 143), 'MISSING': (211, 154, 154)}
    for i in range(12):
        cx, cy = 8 + (i % 3) * CW, PY + 1 + (i // 3) * CH
        if i < len(plan):
            ic, label, kind = plan[i]; d.rectangle((cx, cy, cx + CW - 2, cy + CH - 2), fill=col[kind])
            tw = d.textlength(label, font=FONT); text(d, cx + CW - 22 - tw, cy + 9, label, (160, 24, 24) if kind == 'MISSING' else TEXT)
            im.alpha_composite(icon(ic), (cx + CW - 20, cy + 3))
        else: d.rectangle((cx, cy, cx + CW - 2, cy + CH - 2), fill=(160, 160, 160))
    by = y0 + H - 26
    button(d, W - 7 - 70, by, 70, 20, 'Start', on=True)
    text(d, 8, by + 8, 'Ready: the press makes 24 plates first', GREEN)
    return im

ITEMS = [('cobblestone', 12400), ('iron_ingot', 1834), ('raw_iron', 642), ('coal', 1210), ('oak_log', 896), ('oak_planks', 2304),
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
CRAFTABLE = [(n, 0) for n in ('emberbrass_gear', 'iron_plate', 'moonsilver_wire', 'moonsilver_spring', 'emberbrass_plate', 'moonsilver_spool',
              'drive_belt', 'item_filter', 'parts_pouch', 'artificers_hammer', 'gear_shape', 'output_upgrade', 'efficiency_upgrade',
              'inspectors_spectacles', 'blank_sigil', 'runesteel_ingot', 'kindling_sigil', 'reach_sigil', 'wisdom_sigil', 'moonsilver_plate',
              'emberbrass_hammer', 'moonsilver_hammer', 'artificers_wrench', 'artificers_journal')]
INV = {0: ('iron_pickaxe', 1), 1: ('iron_sword', 1), 2: ('bread', 23), 27: ('raw_iron', 40), 28: ('coal', 18)}

if __name__ == '__main__':
    OUT = sys.argv[1]; os.makedirs(OUT, exist_ok=True)
    small, medium, tall = storage(5, 0, crafting=False), storage(7, 1, crafting=True), storage(10, 2, crafting=False, craftable=True)
    b = craft(); k = 2
    ims = (small, medium, tall)
    sizes = Image.new('RGBA', ((sum(i.width for i in ims) + 40) * k, (max(i.height for i in ims) + 16) * k), (40, 40, 46, 255)); x = 0
    for im, name in zip(ims, ('Small', 'Medium (with crafting)', 'Tall')):
        sizes.alpha_composite(im.resize((im.width * k, im.height * k), Image.NEAREST), (x, 10 * k)); x += (im.width + 20) * k
    sizes.convert('RGB').save(f'{OUT}/ch12_core_screen_sizes.png')
    b.resize((b.width * 3, b.height * 3), Image.NEAREST).convert('RGB').save(f'{OUT}/ch12_core_screen_craft.png'); print('ok')

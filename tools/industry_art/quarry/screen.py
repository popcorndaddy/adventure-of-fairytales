"""Mock-up of the Quarry Controller's screens (owner, 23 Dec: "it needs more control over the size of it. the filter section is weird
and i dont like it, there has to be a different way"; agreed plan: width, length and depth each with up and down arrows, the outline
showing where the four pillars go; no filter item, a Filter button with tick boxes for common blocks and slots for anything else).
Vanilla's grey panel and slots. Drawn at GUI pixels, shown at 3x.
    python3 screen.py <out dir>"""
import os, sys, importlib.util
from PIL import Image, ImageDraw
H = os.path.dirname(os.path.abspath(__file__))
sp = importlib.util.spec_from_file_location('corescreen', H + '/../core/screen.py'); S = importlib.util.module_from_spec(sp); sp.loader.exec_module(S)

def arrows(d, x, y):
    for k, yy in ((0, y), (1, y + 9)):
        d.rectangle((x, yy, x + 10, yy + 8), fill=S.EDGE); d.rectangle((x + 1, yy + 1, x + 9, yy + 7), fill=(172, 172, 172))
        for i in range(3):
            d.line([(x + 5 - i, yy + (2 + i if k == 0 else 6 - i)), (x + 5 + i, yy + (2 + i if k == 0 else 6 - i))], fill=(50, 50, 50))

def number(d, x, y, label, value):
    S.text(d, x, y - 8, label)
    d.rectangle((x, y, x + 25, y + 17), fill=S.EDGE); d.rectangle((x + 1, y + 1, x + 24, y + 16), fill=(20, 20, 20))
    w = d.textlength(value, font=S.FONT); S.text(d, x + 13 - w / 2, y + 9, value, (255, 255, 255))
    arrows(d, x + 26, y)

def tick(d, x, y, on):
    d.rectangle((x, y, x + 9, y + 9), fill=S.EDGE); d.rectangle((x + 1, y + 1, x + 8, y + 8), fill=(230, 230, 230))
    if on:
        for a, b in (((2, 5), (4, 7)), ((4, 7), (7, 2))): d.line([(x + a[0], y + a[1]), (x + b[0], y + b[1])], fill=(40, 120, 40), width=2)

def main(running):
    W, Hh = 176, 240; im = Image.new('RGBA', (W, Hh), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    S.panel(d, 0, 0, W, Hh); S.text(d, 8, 8, 'Quarry Controller')
    # size: width, length and depth, each with up and down arrows; To bedrock instead of a depth
    number(d, 8, 26, 'Width', '7'); number(d, 50, 26, 'Length', '6'); number(d, 92, 26, 'Depth', '8')
    S.button(d, 132, 25, 36, 20, 'Bedrock', on=False)
    # pickaxe and upgrades
    S.text(d, 8, 58, 'Pickaxe'); S.slot(d, 8, 66); im.alpha_composite(S.icon('diamond_pickaxe'), (9, 67))
    S.text(d, 40, 58, 'Upgrades')
    for i, u in enumerate((('speed_upgrade', 2), ('efficiency_upgrade', 1), None, None)):
        x = 40 + i * 18; S.slot(d, x, 66)
        if u:
            im.alpha_composite(S.icon(u[0]), (x + 1, 67))
            if u[1] > 1: S.count(im, d, x, 66, u[1])
    S.button(d, 120, 65, 48, 20, 'Filter', on=False)
    # show the area, start or stop
    S.button(d, 8, 92, 78, 20, 'Show area', on=True)
    S.button(d, 90, 92, 78, 20, 'Stop' if running else 'Start', on=not running)
    d.rectangle((7, 117, W - 8, 141), fill=S.SLOT_D); d.rectangle((8, 118, W - 8, 141), fill=(170, 170, 170))
    if running:
        S.text(d, 12, 123, 'Digging layer 3 of 8', S.GREEN); S.text(d, 12, 133, 'Items go to the Rune Core', S.TEXT)
    else:
        S.text(d, 12, 123, 'Ready: 7 x 6, 8 deep', S.GREEN); S.text(d, 12, 133, 'Pillars placed: 4 of 4', S.TEXT)
    S.inventory(im, d, 8, 158, S.INV)
    return im

def filt():
    """The Filter button's screen: tick what to throw away; anything else goes in the slots."""
    W, Hh = 176, 240; im = Image.new('RGBA', (W, Hh), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    S.panel(d, 0, 0, W, Hh); S.text(d, 8, 8, 'Filter: throw these away')
    rows = (('stone', 'Stone', True), ('cobbled_deepslate', 'Deepslate', True), ('dirt', 'Dirt', True), ('gravel', 'Gravel', False),
            ('andesite', 'Andesite, diorite, granite', True), ('tuff', 'Tuff', True), ('netherrack', 'Netherrack', False), ('sand', 'Sand', False))
    for k, (ic, name, on) in enumerate(rows):
        x, y = 8 + (k % 2) * 82, 22 + (k // 2) * 20
        tick(d, x, y + 4, on); S.slot(d, x + 13, y)
        im.alpha_composite(S.icon(ic), (x + 14, y + 1)); S.text(d, x + 34, y + 9, name.split(',')[0])
    S.text(d, 8, 112, 'Anything else: drop it here')
    for i in range(9): S.slot(d, 7 + i * 18, 120)
    im.alpha_composite(S.icon('flint'), (8, 121)); im.alpha_composite(S.icon('cobblestone'), (26, 121))
    S.button(d, 120, 4, 48, 14, 'Back', on=False)
    S.inventory(im, d, 8, 158, S.INV)
    return im

if __name__ == '__main__':
    OUT = sys.argv[1]; os.makedirs(OUT, exist_ok=True); k = 3
    ims = (main(False), filt())
    sheet = Image.new('RGBA', ((176 * 2 + 30) * k, (240 + 20) * k), (40, 40, 46, 255))
    for n, im in enumerate(ims): sheet.alpha_composite(im.resize((176 * k, 240 * k), Image.NEAREST), (n * (176 + 30) * k, 10 * k))
    sheet.convert('RGB').save(f'{OUT}/ch14_quarry_controller_screen.png'); print('ok')

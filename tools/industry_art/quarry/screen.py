"""Mock-up of the Quarry Controller's screen (owner, 23 Dec: "a separate quarry controller block that has an actual UI that you can
right click and determine all of that stuff. make it simpler and easy"; "the depth and outlines should show before it even starts").
One small vanilla-grey panel: the pickaxe slot, four upgrade slots, the filter slot, the depth with up and down arrows (or all the
way to bedrock), Show area, Start or Stop, and one plain line saying what it's doing. Drawn at GUI pixels, shown at 3x.
    python3 screen.py <out dir>"""
import os, sys, importlib.util
from PIL import Image, ImageDraw
H = os.path.dirname(os.path.abspath(__file__))
sp = importlib.util.spec_from_file_location('corescreen', H + '/../core/screen.py'); S = importlib.util.module_from_spec(sp); sp.loader.exec_module(S)
d_ = None

def arrows(d, x, y):
    for k, yy in ((0, y), (1, y + 10)):
        d.rectangle((x, yy, x + 11, yy + 9), fill=S.EDGE); d.rectangle((x + 1, yy + 1, x + 10, yy + 8), fill=(172, 172, 172))
        for i in range(3):
            d.line([(x + 5 - i, yy + (3 + i if k == 0 else 6 - i)), (x + 6 + i, yy + (3 + i if k == 0 else 6 - i))], fill=(50, 50, 50))

def screen(running):
    W, Hh = 176, 228; im = Image.new('RGBA', (W, Hh), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    S.panel(d, 0, 0, W, Hh)
    S.text(d, 8, 8, 'Quarry Controller')
    # the pickaxe, the upgrades, the filter
    S.text(d, 8, 22, 'Pickaxe'); S.slot(d, 8, 30); im.alpha_composite(S.icon('diamond_pickaxe'), (9, 31))
    S.text(d, 46, 22, 'Upgrades')
    ups = [('speed_upgrade', 2), ('efficiency_upgrade', 1), None, None]
    for i, u in enumerate(ups):
        x = 46 + i * 18; S.slot(d, x, 30)
        if u: im.alpha_composite(S.icon(u[0]), (x + 1, 31)); S.count(im, d, x, 30, u[1]) if u[1] > 1 else None
    S.text(d, 142, 22, 'Filter'); S.slot(d, 142, 30); im.alpha_composite(S.icon('item_filter'), (143, 31))
    # depth
    S.text(d, 8, 60, 'Depth')
    d.rectangle((38, 54, 71, 71), fill=S.EDGE); d.rectangle((39, 55, 70, 70), fill=(20, 20, 20))
    S.text(d, 50, 63, '8', (255, 255, 255))
    arrows(d, 73, 53)
    S.button(d, 90, 53, 70, 20, 'To bedrock', on=False)
    # show area and start or stop
    S.button(d, 8, 78, 74, 20, 'Show area', on=True)
    S.button(d, 88, 78, 72, 20, 'Stop' if running else 'Start', on=not running)
    # what it's doing
    d.rectangle((7, 103, W - 8, 128), fill=S.SLOT_D); d.rectangle((8, 104, W - 8, 128), fill=(170, 170, 170))
    if running:
        S.text(d, 12, 109, 'Digging layer 3 of 8', S.GREEN); S.text(d, 12, 118, '7 x 6, items go to the Rune Core', S.TEXT)
    else:
        S.text(d, 12, 109, 'Ready: 7 x 6, 8 deep', S.GREEN); S.text(d, 12, 118, 'The area is showing in the world', S.TEXT)
    S.inventory(im, d, 8, 146, S.INV)
    return im

if __name__ == '__main__':
    OUT = sys.argv[1]; os.makedirs(OUT, exist_ok=True); k = 3
    a, b = screen(False), screen(True)
    sheet = Image.new('RGBA', ((a.width * 2 + 30) * k, (a.height + 20) * k), (40, 40, 46, 255))
    sheet.alpha_composite(a.resize((a.width * k, a.height * k), Image.NEAREST), (0, 10 * k))
    sheet.alpha_composite(b.resize((b.width * k, b.height * k), Image.NEAREST), ((a.width + 30) * k, 10 * k))
    sheet.convert('RGB').save(f'{OUT}/ch14_quarry_controller_screen.png'); print('ok')

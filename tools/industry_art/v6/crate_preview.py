"""Preview of the Sorting Crate's lid and latch: open with nothing above, and the rattle under a backpack stand-in.
Angles come from the real motion code (anim/LidMotion, anim/LatchMotion) via a dump: t lid latch rattle latch_blocked."""
import sys
from PIL import Image, ImageDraw
import blockview as bv
from crate_lid import faces

def crate_parts(tx, lid, latch):
    lidrot = (lid, (13, 0))
    return [
        ((0, 0, 0), (16, 13, 16), {'front': (tx['front'], (0, 3, 16, 16)), 'side': (tx['side'], (0, 3, 16, 16)),
                                    'up': (tx['inside'], (0, 0, 16, 16))}, None),
        ((0, 13, 0), (16, 16, 16), {'front': (tx['front'], (0, 0, 16, 3)), 'side': (tx['side'], (0, 0, 16, 3)),
                                     'up': (tx['top'], (0, 0, 16, 16)), 'down': (tx['under'], (0, 0, 16, 16))}, lidrot),
        ((7, 11, 16), (9, 16, 16.5), {'front': (tx['latch'], (0, 0, 2, 5)), 'side': (tx['latch'], (2, 0, 3, 5)),
                                       'up': (tx['latch'], (0, 0, 2, 1)), 'down': (tx['latch'], (0, 4, 2, 5))},
         [(latch, (16, 16)), lidrot]),
    ]

def stand_in():
    t = Image.new('RGBA', (16, 16), (92, 108, 70, 255)); d = ImageDraw.Draw(t)
    d.rectangle((0, 0, 15, 15), outline=(62, 74, 48, 255)); d.rectangle((4, 5, 11, 10), outline=(70, 56, 40, 255))
    return [((3, 16, 4), (13, 29, 12), {'front': (t, (0, 0, 16, 16)), 'side': (t, (0, 0, 16, 16)), 'up': (t, (0, 0, 16, 16))}, None)]

def frame(tx, lid, latch, covered, s=9):
    return bv.render(crate_parts(tx, lid, latch) + (stand_in() if covered else []), s=s, size=int(40 * s))

if __name__ == '__main__':
    curves = [tuple(map(float, l.split())) for l in open(sys.argv[1])]
    out = sys.argv[2]; tx = faces('wooden'); bg = (139, 139, 139, 255)
    gif = []
    for t, lid, la, rat, lb in curves[:26 * 4:2]:          # every half tick, 26 ticks
        a = frame(tx, lid, la, False); b = frame(tx, rat, lb, True)
        c = Image.new('RGBA', (a.width * 2, a.height), bg); c.alpha_composite(a, (0, 0)); c.alpha_composite(b, (a.width, 0))
        ImageDraw.Draw(c).text((6, 4), f"tick {t:.1f}   left: nothing above   right: backpack stand-in", fill=(20, 20, 20, 255))
        gif.append(c.convert('RGB'))
    gif[0].save(out + '.gif', save_all=True, append_images=gif[1:] + [gif[-1]] * 12, duration=25, loop=0)  # half-tick = 25 ms
    # contact sheet of the covered motion, every half tick through tick 9, at the key moments
    picks = [c for c in curves if c[0] in (0, .5, 1, 1.5, 2, 3, 4, 5, 6, 6.5, 7, 7.5, 8, 8.5)]
    sw = frame(tx, 0, 0, True, s=7).width
    sheet = Image.new('RGBA', (sw * 7, sw * 2 + 0), bg)
    for i, (t, _, _, rat, lb) in enumerate(picks):
        f = frame(tx, rat, lb, True, s=7); x, y = (i % 7) * sw, (i // 7) * sw
        sheet.alpha_composite(f, (x, y)); ImageDraw.Draw(sheet).text((x + 4, y + 4), f"t={t}  lid {rat:.1f}°  latch {lb:.0f}°", fill=(20, 20, 20, 255))
    sheet.convert('RGB').save(out + '_sheet.png')
    print('ok')

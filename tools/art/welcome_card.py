"""Textures for the first-join "Welcome to Fairytale" title card (drawn by hand as pixel grids).

  crown.png   - the broken King's Crown from the story, mended in gold, a violet gem in the band
  divider.png - the gold filigree rule under the title
  vignette.png - darkens the edges of the screen behind the card

The card itself (vignette, title lettering in the game's own font, light sweep, motes) is drawn by
buddies-mod/src/com/aof/buddies/client/WelcomeCard.java. Outlines are the darkest gold, never black.
Usage: python3 welcome_card.py <out dir>"""
import sys, os
from PIL import Image

PAL = {
    'o': (0x5E, 0x3E, 0x16), 'd': (0x96, 0x66, 0x22), 'm': (0xC9, 0x95, 0x35), 'l': (0xEE, 0xC6, 0x5C),
    'h': (0xFF, 0xEE, 0xA8), 'p': (0x45, 0x20, 0x6E), 'q': (0x86, 0x4C, 0xC2), 'r': (0xC9, 0xA2, 0xF0),
    'w': (0xFF, 0xFF, 0xF4),
}

CROWN_HALF = """
................oo
...............ohw
...............olm
................od
...ooo.........olm
..ohlmo.......olhl
..olmdo.......olhl
...odo.......olhll
...olo.......olhll
...oldo.....olhlll
...olmdo....olhlll
...olllmo..olhllll
...olhllmoolhlllll
...olhlllmmlhlllll
...olhllllllllllll
...ooooooooooooooo
...ohhhhllllllllll
...ohlqrlmmmmmmolq
...olmqqpmmmmmmoqr
...olllpplllllllop
...odddddddddddddd
...ooooooooooooooo
"""

# the right half of the divider (the left is mirrored); the centre column is the gem
DIVIDER_HALF = """
oo..........................................................
lmo.....ooo.........................................................
rqmoooooolho........................................................
qhllllllllllllllllllllllllmmmmmmmmmmmmmmmmmddddddddddddo...oo..o....
rqmoooooolmo........................................................
lmo.....ooo.........................................................
oo..................................................................
"""

def grid(text):
    rows = [r for r in text.strip('\n').split('\n')]
    w = max(len(r) for r in rows)
    im = Image.new('RGBA', (w, len(rows)), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c in PAL: im.putpixel((x, y), PAL[c] + (255,))
    return im

def crown():
    """Mirrored from the left half; the last column of the half is the centre."""
    half = grid(CROWN_HALF)
    w, h = half.size
    im = Image.new('RGBA', (w * 2 - 1, h), (0, 0, 0, 0))
    im.paste(half, (0, 0), half)
    right = half.transpose(Image.FLIP_LEFT_RIGHT)
    im.paste(right, (w - 1, 0), right)
    # light falls from the upper left: darken the right half's highlights one step
    shade = {PAL['h']: PAL['l'], PAL['l']: PAL['m'], PAL['m']: PAL['d']}
    for y in range(h):
        for x in range(w + 1, w * 2 - 1):
            c = im.getpixel((x, y))
            if c[3] and c[:3] in shade: im.putpixel((x, y), shade[c[:3]] + (255,))
    return im

def divider():
    half = grid(DIVIDER_HALF)
    w, h = half.size
    # gem in the middle: a small diamond
    gem = grid("""
..o..
.oro.
orqpo
.oqo.
..o..
""")
    im = Image.new('RGBA', (w * 2 + 1, h), (0, 0, 0, 0))
    im.paste(half, (w + 1, 0), half)
    left = half.transpose(Image.FLIP_LEFT_RIGHT)
    im.paste(left, (0, 0), left)
    im.paste(gem, (w - 2, 1), gem)
    return im

def vignette(w=256, h=144):
    """Stretched over the whole screen: a faint dim in the middle, deep at the edges."""
    import math
    im = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            dx, dy = (x + .5) / w * 2 - 1, (y + .5) / h * 2 - 1
            r = min(1.0, math.hypot(dx * .9, dy * 1.05) / 1.25)
            k = r * r * (3 - 2 * r)
            im.putpixel((x, y), (10, 6, 16, round(255 * (.22 + .58 * k))))
    return im

if __name__ == '__main__':
    out = sys.argv[1]
    os.makedirs(out, exist_ok=True)
    crown().save(os.path.join(out, 'crown.png'))
    divider().save(os.path.join(out, 'divider.png'))
    vignette().save(os.path.join(out, 'vignette.png'))
    print('crown', crown().size, 'divider', divider().size)

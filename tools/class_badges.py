"""The tiny path badge shown before a player's name (chat, name tag, Tab): a 7x8 shield in the path's colour, matching
its emblem. Drawn by hand; written as one glyph sheet for a bitmap font (aof_buddies:badges, characters U+E000..E006
in PlayerClass order). Usage: python3 class_badges.py <res/assets/aof_buddies dir> [preview.png]"""
import sys, os, json
from PIL import Image

ORDER = ['human', 'knight', 'ranger', 'mage', 'farmer', 'miner', 'rogue']
COL = {'human': 0xC9BFA8, 'knight': 0xD8B56A, 'ranger': 0x8FC07A, 'mage': 0xA983E6, 'farmer': 0xD7A14A, 'miner': 0xD07A4E, 'rogue': 0x6FA3C9}
# o rim shadow, G gold rim, f field, w symbol (light), s symbol (shade)
# 7x8: a gold rim (G), the field (f) in the path colour, and a 5x4 symbol (w light, s shade) drawn to read at 1x
def shield(rows):
    rows = [x.replace('.', 'f') for x in rows]
    r = [f"G{rows[0]}G", f"G{rows[1]}G", f"G{rows[2]}G", f"G{rows[3]}G", f".G{rows[4]}G.", "..GfG..", "...o..."]
    return ["GGGGGGG"] + r
SYM = {
    'human':  shield(["..w..", ".wws.", "wwwss", ".wss.", ".s."]),
    'knight': shield(["..w..", "..w..", ".www.", "..s..", ".w."]),
    'ranger': shield(["..www", "...sw", "..w.w", ".w...", "s.."]),
    'mage':   shield(["..w..", "..w..", "wwwws", "..s..", ".s."]),
    'farmer': shield(["..w..", ".wws.", "..w..", ".wws.", ".s."]),
    'miner':  shield([".www.", "w..ws", "..s.s", ".s...", "s.."]),
    'rogue':  shield([".ww..", "w....", "w..w.", "w....", ".ww"]),
}
def rgb(h): return ((h >> 16) & 255, (h >> 8) & 255, h & 255)
def mix(a, b, t): return tuple(int(a[i] * (1 - t) + b[i] * t) for i in range(3))

def sheet():
    im = Image.new('RGBA', (8 * len(ORDER), 8), (0, 0, 0, 0))
    for i, n in enumerate(ORDER):
        c = rgb(COL[n])
        pal = {'G': (236, 196, 92), 'o': (150, 104, 38), 'f': mix(c, (10, 10, 16), 0.45), 'w': mix(c, (255, 250, 235), 0.8), 's': mix(c, (255, 250, 235), 0.35)}
        for y, row in enumerate(SYM[n]):
            for x, ch in enumerate(row):
                if ch in pal: im.putpixel((i * 8 + x, y), pal[ch] + (255,))
    return im

if __name__ == '__main__':
    assets = sys.argv[1]
    for d in ("textures/font", "font"): os.makedirs(os.path.join(assets, d), exist_ok=True)
    sheet().save(os.path.join(assets, 'textures/font/badges.png'))
    font = {"providers": [{"type": "bitmap", "file": "aof_buddies:font/badges.png", "ascent": 7, "height": 8,
                           "chars": ["".join(chr(0xE000 + i) for i in range(len(ORDER)))]}]}
    with open(os.path.join(assets, 'font/badges.json'), 'w', encoding='utf-8') as f:
        json.dump(font, f, ensure_ascii=True, indent=2); f.write('\n')
    if len(sys.argv) > 2: sheet().resize((8 * len(ORDER) * 16, 128), Image.NEAREST).save(sys.argv[2])

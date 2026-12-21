"""The Sorting Crate, redesigned as an import bus (owner, 21 Dec): oak boards with iron corner brackets, a brass-rimmed outlet on
each side where items leave for pipes and belts, and an iron grate on top where a backpack empties in. Hand-drawn 16x16 grids.
python3 crate.py <textures/block folder>"""
import sys
from PIL import Image
PAL = {'1': '3E2A18', '2': '5C3F24', '3': '74522F', '4': '8E673C',          # oak: edge, dark, mid, light
       'a': '18171A', 'b': '27252A', 'c': '38353B', 'd': '4E4A52', 'e': '6A6570',   # iron, darkest to lightest
       'H': '9A7A2E', 'I': 'C79F48', 'J': 'E8C873'}                          # brass
SIDE = ["cde1111111111edc",
        "de333332222333ed",
        "e44443333334442e",
        "1333333444433331",
        "1222233333322221",
        "1111111111111111",
        "13333HJJJJH33331",
        "14444IaaaaH44441",
        "13333IabbaH33331",
        "12222HHHHHH22221",
        "1111111111111111",
        "1333344443333331",
        "1444433332222441",
        "e44443333334442e",
        "de333332222333ed",
        "cde1111111111edc"]
TOP = ["cde1111111111edc",
       "de333332222333ed",
       "e33cccccccccc33e",
       "133caadaadaac331",
       "144caadaadaac441",
       "133cddeddeddc331",
       "122caadaadaac221",
       "133caadaadaac331",
       "144cddeddeddc441",
       "133caadaadaac331",
       "122caadaadaac221",
       "133cddddddddc331",
       "e33cccccccccc33e",
       "de333332222333ed",
       "e44443333334442e",
       "cde1111111111edc"]
BOTTOM = ["1111111111111111", "1444433332222441", "1333344443333331", "1222233333322221", "1111111111111111",
          "1333333444433331", "1444433332222441", "1333344443333331", "1111111111111111", "1222233333322221",
          "1333333444433331", "1444433332222441", "1111111111111111", "1333344443333331", "1222233333322221",
          "1111111111111111"]
def draw(g):
    assert len(g) == 16 and all(len(r) == 16 for r in g), [len(r) for r in g]
    im = Image.new('RGBA', (16, 16))
    for y, r in enumerate(g):
        for x, ch in enumerate(r): im.putpixel((x, y), tuple(int(PAL[ch][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    return im
if __name__ == '__main__':
    for n, g in (('side', SIDE), ('top', TOP), ('bottom', BOTTOM)): draw(g).save(f'{sys.argv[1]}/sorting_crate_{n}.png')

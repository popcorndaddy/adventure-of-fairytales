"""The Assembler, "medieval magic" (owner, 20 Dec 20:14: purples and dark greens, still metal and rustic; "your version").
My version: an old sorcerer's workshop. Dark carved stone with moss in the joints, black iron gone a little rusty, verdigris
copper, green alchemical glass, amethyst, and a quiet violet glow cut into the stone. Glow is kept small so it catches the eye.
Hand-drawn 32x32 atlas.   python3 textures.py <textures/block folder>"""
import sys
from PIL import Image
PAL = {  # dark stone (cool, a little green), moss
    'A': '1E2024', 'B': '2B2E33', 'C': '3A3E44', 'D': '4B4F56', 'E': '5E636A', 'm': '2F4A2A', 'n': '466B37',
    # black iron and rust
    'a': '18171A', 'b': '27252A', 'c': '38353B', 'd': '4E4A52', 'e': '6A6570', 'o': '6B3B22', 'O': '8E5530',
    # verdigris copper
    'R': 'C4774A', 'S': '9A5634', 'T': '6A3A24', 'U': 'E09A6A',
    'v': '2E5E4E', 'w': '4A8A6E', 'x': '7CB89A', 'k': '8A5A34',
    # alchemist's green (glows)
    'K': '2A1C12', 'L': '3A2818', 'M': '4E3622', 'N': '664830', 'H': '9A7A2E', 'I': 'D4AE4E', 'J': 'F0D27A',
    'g': '163A22', 'h': '24603A', 'i': '3E9A58', 'j': '8BE6A0',
    # amethyst and violet (glows)
    'p': '3A1F5E', 'q': '6A3AA8', 'r': '9A6AE0', 's': 'D8B8FF', 't': 'F6EEFF'}
R = {
    'stone': (0, 0, ["BCCDCCBCBCCDCCCB", "CDDEDDCDCDDDEDDC", "CDDDDDCDCDDDDDDC", "BCCDDCBmBCCDCCCB", "AmBBBAnmABBBBBnA", "CCDCCBCCCCDCCBCD",
                     "DDEDDCDDDDEDDCDD", "DDDDDCDDDDDDDCDD", "CCDDCBCCCDDCBCCD", "BnBBAmBBBBBBAmBB", "CCCDCCCCDCCCBCCD", "CDDEDDCDCDDEDDCD",
                     "CDDDDDCDCDDDDDCD", "BCCDCCBCBCCDCCBC", "ABmBBAABAnBBAABA", "CCCDCCCCDCCCCDCC"]),
    'rune': (16, 0, ["BCCDCCCB", "CDpqqpDC", "CDDqrDDC", "BCpsqpCB", "CDDqrDDC", "CDpqrpDC", "CDDDqDDC", "BCCpqpCB", "CDDDrDDC", "CDpqsqDC",
                     "CDDrqDDC", "BCCDqCCB", "CDDpqpDC", "CDDDrDDC", "BnBmBBnB", "CCCDCCCC"]),
    'iron': (24, 0, ["deeeeeed", "cdddoddc", "cddOdddc", "bccccccb"]),
    'chain': (24, 4, [".dc.", "d..c", "d..c", ".cb.", ".dc.", "d..c", "d..c", ".cb."]),
    # worn copper, darker and duller (22 Dec cleanup: it read as a new wooden barrel), verdigris in the seams
    'copper': (0, 16, ["SSRSSSSRSSSvSSRS", "SSSSTSSSSTSwSSSS"]),
    'flask': (0, 18, ["ghhiihhgghhiihhg", "gghhihggghhhihgg", "ggghhggggghhgggg", "gggghggggggghggg", "ggghhggggghhgggg", "gghhihggghhhihgg"]),   # a darker sight-glass, one bright line
    'amethyst': (16, 16, ["..ss..", ".srrq.", "strrqq", "srrqqp", "rrqqpp", "rqqppp", ".qqpp.", "..pp.."]),
    'flame': (22, 16, [".s..", ".rs.", "srr.", "rqrs", "rqqr", ".pq."]),
    # aged dark wood planks with iron nail heads, and a brass band
    'wood': (16, 24, ["MMMNMMMMLMMMNMMM", "LMMMMLLMMMMMLMMM", "MMcMMMMMMMMMMcMM", "KKKKKKKKKKKKKKKK", "MNMMMMLMMMNMMMML", "MMMLMMMMNMMMLMMM",
                      "LMMMMMMcMMMMMMMM", "KKKKKKKKKKKKKKKK"]),
    'brass': (22, 22, ["IJIIIJIIIJ", "HHHHHHHHHH"]),
    'altar_top': (0, 24, ["DEEEEEEEEEEEEEED", "EDDDDpqqqqpDDDDE", "EDDDqrDDDDrqDDDE", "EDDDpqqqqqqpDDDE", "EDDDDDDDDDDDDDDE", "DCCCCCCCCCCCCCCD"]),
}
def build():
    im = Image.new("RGBA", (32, 32))
    for n, (x0, y0, rows) in R.items():
        assert all(len(r) == len(rows[0]) for r in rows), (n, [len(r) for r in rows])
        for y, r in enumerate(rows):
            for x, c in enumerate(r):
                if c != '.':
                    assert im.getpixel((x0 + x, y0 + y))[3] == 0, (n, x, y)
                    im.putpixel((x0 + x, y0 + y), tuple(int(PAL[c][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    return im
def uv(n): x0, y0, rows = R[n]; return (x0 / 2, y0 / 2, (x0 + len(rows[0])) / 2, (y0 + len(rows)) / 2)
def glass():
    """The Assembler's glass (22 Dec cleanup: vanilla's pale frame looked cheap against the dark stone): clear, with a slim black-iron
    frame and a few glints, 16x16 like vanilla's."""
    im = Image.new("RGBA", (16, 16))
    c = lambda k: tuple(int(PAL[k][i:i + 2], 16) for i in (0, 2, 4)) + (255,)
    for i in range(16):
        for p in ((i, 0), (i, 15), (0, i), (15, i)): im.putpixel(p, c('c'))
    for p in ((0, 0), (15, 0), (0, 15), (15, 15)): im.putpixel(p, c('d'))
    for x, y in ((3, 5), (4, 4), (5, 3), (11, 12), (12, 11)): im.putpixel((x, y), (232, 240, 242, 255))
    return im
if __name__ == "__main__": build().save(f"{sys.argv[1]}/assembler_medieval.png"); glass().save(f"{sys.argv[1]}/assembler_glass.png")

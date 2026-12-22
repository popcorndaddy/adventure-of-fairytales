"""The Assembler, "medieval magic" (owner, 20 Dec 20:14: purples and dark greens, still metal and rustic; "your version").
My version: an old sorcerer's workshop. Dark carved stone with moss in the joints, black iron gone a little rusty, verdigris
copper, green alchemical glass, amethyst, and a quiet violet glow cut into the stone. Glow is kept small so it catches the eye.
Hand-drawn 32x32 atlas.   python3 textures.py <textures/block folder>"""
import sys
from PIL import Image
PAL = {  # the workshop set (owner's pick, 22 Dec, colour option A): matches the Reclaimer and the Sorting Station
    # dressed dark stone, no moss ('m'/'n' are kept as joint shades)
    'A': '1E2024', 'B': '2B2E33', 'C': '3A3E44', 'D': '4B4F56', 'E': '5E636A', 'm': '2B2E33', 'n': '3A3E44',
    # black iron and rust
    'a': '18171A', 'b': '27252A', 'c': '38353B', 'd': '4E4A52', 'e': '6A6570', 'o': '6B3B22', 'O': '8E5530',
    # the boiler: black iron ('R'-'U', light to dark is U R S T) with brass in the seams ('v', 'w')
    'R': '6A6570', 'S': '4E4A52', 'T': '38353B', 'U': '857F8A',
    'v': '9A7A2E', 'w': 'D4AE4E', 'x': '7CB89A', 'k': '8A5A34',
    # dark oak, and brass
    'K': '1E140C', 'L': '2A1C12', 'M': '3A2818', 'N': '4E3622', 'H': '9A7A2E', 'I': 'D4AE4E', 'J': 'F0D27A',
    # violet sight-glass (glows)
    'g': '2A1646', 'h': '3E2468', 'i': '7A4AC0', 'j': 'C8A8F0',
    # amethyst and violet (glows)
    'p': '3A1F5E', 'q': '6A3AA8', 'r': '9A6AE0', 's': 'D8B8FF', 't': 'F6EEFF',
    # polished steel, a gauge's dial and needle (used by the other workshop blocks through body.py)
    'X': '7E8088', 'Y': 'A4A6AE', 'Z': 'CACCD2', 'V': 'E8DCC0', 'W': 'A8301E'}
R = {
    'stone': (0, 0, ["BCCDCCBCBCCDCCCB", "CDDEDDCDCDDDEDDC", "CDDDDDCDCDDDDDDC", "BCCDDCBmBCCDCCCB", "AmBBBAnmABBBBBnA", "CCDCCBCCCCDCCBCD",
                     "DDEDDCDDDDEDDCDD", "DDDDDCDDDDDDDCDD", "CCDDCBCCCDDCBCCD", "BnBBAmBBBBBBAmBB", "CCCDCCCCDCCCBCCD", "CDDEDDCDCDDEDDCD",
                     "CDDDDDCDCDDDDDCD", "BCCDCCBCBCCDCCBC", "ABmBBAABAnBBAABA", "CCCDCCCCDCCCCDCC"]),
    'rune': (16, 0, ["BCCDCCCB", "CDpqqpDC", "CDDqrDDC", "BCpsqpCB", "CDDqrDDC", "CDpqrpDC", "CDDDqDDC", "BCCpqpCB", "CDDDrDDC", "CDpqsqDC",
                     "CDDrqDDC", "BCCDqCCB", "CDDpqpDC", "CDDDrDDC", "BnBmBBnB", "CCCDCCCC"]),
    'iron': (24, 0, ["deeeeeed", "cdddoddc", "cddOdddc", "bccccccb"]),
    'chain': (24, 4, [".dc.", "d..c", "d..c", ".cb.", ".dc.", "d..c", "d..c", ".cb."]),
    # the boiler's plates and seams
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

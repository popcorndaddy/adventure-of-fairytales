"""The magical Assembler's atlas (32x32), hand-drawn (owner, 20 Dec 20:11: leaving the steampunk behind, "beautiful, colourful,
bright, clean magical stuff that just glows"). Pale marble with soft veins, gold filigree, moonsilver trim, a glowing violet-to-
pink essence, a prismatic crystal, a gold ring set with glowing runes, and the floor's rune disc on marble.
Studied first: Botania's livingrock and gold, Astral Sorcery's marble and starlight, Pastel's gem colours, Ars Nouveau's glow.
python3 textures.py <textures/block folder>"""
import sys
from PIL import Image
PAL = {  # marble
    '1': 'F4F1EA', '2': 'E6E1D6', '3': 'D2CCBF', '4': 'B9B2A4',
    # gold
    'G': 'B08A2E', 'g': 'E6B84A', 'Y': 'FFE08A',
    # moonsilver
    'a': 'F8FBFF', 'b': 'D8E0F5', 'c': 'B7C4E5', 'd': '8E9ECD',
    # essence (violet to pink, bright: it glows)
    'p': 'FBE6FF', 'q': 'E8B0FF', 'r': 'C982F2', 's': 'A05AE0', 't': '7A3AC0',
    # prismatic crystal
    'w': 'FFFFFF', 'x': 'FFC8F0', 'y': 'C8A0FF', 'z': '8AD8FF', 'v': '7A5AD8'}
R = {
    'marble': (0, 0, ["1112111111211111", "1111311111111121", "1111131111111111", "2111113411111111", "1111111341112111", "1121111114111111",
                      "1111111113411111", "1111211111341111", "1111111111134111", "1111111211113111", "1211111111111311", "1111111111111131",
                      "1111112111111113", "1111111111211111", "1121111111111211", "1111111211111111"]),
    'filigree': (16, 0, ["GggggggggggggggG", "gYgGgYgGgYgGgYgG", "gGgYgGgYgGgYgGgY", "GGGGGGGGGGGGGGGG"]),
    'trim': (16, 4, ["aaaaaaaaaaaaaaaa", "bbbbbcbbbbbcbbbb", "dddddddddddddddd"]),
    'runes': (16, 7, ["GgqgGgqgGgqgGgqg", "gGrgGgsgGgrgGgsg"]),
    'essence': (16, 9, ["rsrqqrssrrqqrssr", "srqpqrsrsrqpqrsr", "rqpppqrssqpppqrs", "qpppqqrsrqqppqrs", "rqppqrsttsrqqrst", "srqqrsttttsrrsts",
                        "tsrrsttsstsrrstt"]),
    'crystal': (16, 16, ["..ww..", ".wxxy.", "wxxyyz", "wxyyzz", "xxyzzv", "xyyzvv", ".yzvv.", "..vv.."]),
    'disc': (0, 16, ["....GggggggG....", "..GgY1111112gG..", ".Gg1111qq1111gG.", ".g11q1111111q1g.", "Gg11111rr11111gG", "g11q11r11r11q11g",
                     "g1111r1pp1r1111g", "g1q11r1pp1r11q1g", "g1q11r1pp1r11q1g", "g1111r1pp1r1111g", "g11q11r11r11q11g", "Gg11111rr11111gG",
                     ".g11q1111111q1g.", ".Gg1111qq1111gG.", "..Gg21111112gG..", "....GggggggG...."]),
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
if __name__ == "__main__": build().save(f"{sys.argv[1]}/assembler_arcane.png")

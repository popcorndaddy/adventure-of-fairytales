"""The Assembler's frame atlas (32x32), hand-drawn: chamber side walls (bronze, a riveted porthole of teal glass, louvre vents),
the chamber's back (dark iron with a faint glowing rune strip and a copper steam line across), and the ridge beam (bronze with
the dark track the claw's carriage runs in).   python3 frame_textures.py <textures/block folder>"""
import sys
from PIL import Image
PAL = {'a': '1C1B1E', 'b': '2A292D', 'c': '3A383D', 'd': '4C4A50', 'e': '646168', 'f': '85818A',
       'g': '33230F', 'h': '4F3618', 'i': '6C4E22', 'j': '8C6A30', 'k': 'AC8640', 'l': 'C9A458',
       'p': '6A3A24', 'q': '9A5634', 'r': 'C4774A', 'w': '3A1F5E', 'x': '6A3AA8', 'y': '9A6AE0', 'z': 'D8B8FF'}
R = {
    'beam_side': (0, 0, ["j" + "lllf" * 7 + "llj", "jk" + "kkkj" * 7 + "kj", "jk" + "jkkk" * 7 + "kj", "h" + "iiih" * 7 + "iih"]),
    'beam_top': (0, 4, ["j" + "k" * 30 + "j", "j" + "kkkkkkkh" * 3 + "kkkkkkj", "h" + "j" * 30 + "h"]),
    'wall': (0, 8, ["hjjjjjjjjjjjjjjh", "jlkkkkkkkkkkkklj", "jkfkkkkkkkkkkfkj", "jkkkkkiiiikkkkkj", "jkkkkibbbbikkkkj", "jkkkkibxybikkkkj",
                    "jkkkkibbybikkkkj", "jkkkkibyzbikkkkj", "jkkkkibxybikkkkj", "jkkkkibbybikkkkj", "jkkkkibyxbikkkkj", "jkkkkibxbbikkkkj",
                    "jkkkkibbbbikkkkj", "jkkkkkiiiikkkkkj", "jkfkkkkkkkkkkfkj", "jhhhhhhhhhhhhhhj", "jkkkkkkkkkkkkkkj", "jkiiiiiiiiiiiikj",
                    "jkbbbbbbbbbbbbkj", "jkiiiiiiiiiiiikj", "jkbbbbbbbbbbbbkj", "jkiiiiiiiiiiiikj", "jkfkkkkkkkkkkfkj", "hiiiiiiiiiiiiiih"]),

    'back': (16, 8, ["cddddddddddddddc", "dbbbbbbbbbbbbbbd", "dbccccccccccccbd", "dbcbbbbbybbbbcbd", "dbcbbbbxybbbbcbd", "dbcbbbbbxbbbbcbd",
                     "dbcbbbbyxbbbbcbd", "dbcbbbbbybbbbcbd", "dbcbbbbxbbbbbcbd", "dbccccccccccccbd", "dqrrrrrrrrrrrrqd", "dpqqqqqqqqqqqqpd",
                     "dbccccccccccccbd", "dbcbbbbybbbbbcbd", "dbcbbbbyxbbbbcbd", "dbcbbbbbybbbbcbd", "dbcbbbbxybbbbcbd", "dbcbbbbbxbbbbcbd",
                     "dbcbbbbybbbbbcbd", "dbccccccccccccbd", "dbbbbbbbbbbbbbbd", "dbfbbbbbbbbbbfbd", "dbbbbbbbbbbbbbbd", "cddddddddddddddc"]),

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
if __name__ == "__main__": build().save(f"{sys.argv[1]}/assembler_frame.png")

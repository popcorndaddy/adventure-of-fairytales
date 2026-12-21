"""The Assembler's own atlas (32x32), hand-drawn: where steam machinery meets the magic side (owner, 20 Dec 19:51: "get creative,
make it feel unique"). A rune plate (bronze rim, dark iron face, teal runes that glow), a focusing crystal, and armillary bands with
runes set in them. Same iron and bronze palette as the Transfer Arm so they sit together.   python3 textures.py <textures/block folder>"""
import sys
from PIL import Image
PAL = {'a': '1C1B1E', 'b': '2A292D', 'c': '3A383D', 'd': '4C4A50', 'e': '646168', 'f': '85818A',
       'g': '33230F', 'h': '4F3618', 'i': '6C4E22', 'j': '8C6A30', 'k': 'AC8640', 'l': 'C9A458',
       'p': '6A3A24', 'q': '9A5634', 'r': 'C4774A', 's': 'E09A6A', 'm': '3F7A66', 'n': '5E9C80',
       'w': '3A1F5E', 'x': '6A3AA8', 'y': '9A6AE0', 'z': 'D8B8FF', 'u': 'F6EEFF'}
R = {
    'plate': (0, 0, ["....cddddddc....", "..cdkkkkkkkkdc..", ".cdkjbbbbbbjkdc.", ".dkjbbxzzxbbjkd.", "cdjbbzbbbbzbbjdc", "dkbbzbbyybbzbbkd",
                     "dkbxbbyzzybbxbkd", "dkbzbyzbbzybzbkd", "dkbzbyzbbzybzbkd", "dkbxbbyzzybbxbkd", "dkbbzbbyybbzbbkd", "cdjbbzbbbbzbbjdc",
                     ".dkjbbxzzxbbjkd.", ".cdkjbbbbbbjkdc.", "..cdkkkkkkkkdc..", "....cddddddc...."]),
    'crystal': (16, 0, ["..zz..", ".zuzy.", "zuzyyx", "zzyyxx", "yzyyxw", "yyyxxw", ".yxxw.", "..xw.."]),
    'band': (16, 8, ["kjkzkjkkjkzkjkkj", "ihiyihiihiyihiih"]),
    'rim': (16, 10, ["lkkkkkkkkkkkkkkl", "jiiiiiiiiiiiiiij"]),
    # weathered copper boiler plate: staves every 5 px, rivet rows, verdigris running down from the seams
    'copper': (0, 16, ["prrsrprrsrprrsrp", "qrrrrqrrrrqrrrrq", "qrsrrqrsrrqrsrrq", "qrrrrqrrrnqrrrrq", "qrrrnqrrrnqrrrrq", "qrrrnqrrnmqrnrrq",
                       "qrrrmqrrrmqrnrrq", "pqqqpqqqqpqqmqqp", "prrsrprrsrprrsrp", "qrrrrqrrrrqrrrrq", "qrsrrqrsrrqrsrrq", "qrrrrqrrrrqrrrrq",
                       "qrrnrqrrrrqrrrrq", "qrrnrqrrrrqrnrrq", "qrrmrqrrrrqrmrrq", "pqqqpqqqqpqqqqqp"]),
}
def build():
    im = Image.new("RGBA", (32, 32))
    for n, (x0, y0, rows) in R.items():
        assert all(len(r) == len(rows[0]) for r in rows), n
        for y, r in enumerate(rows):
            for x, c in enumerate(r):
                if c != '.': im.putpixel((x0 + x, y0 + y), tuple(int(PAL[c][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    return im
def uv(n): x0, y0, rows = R[n]; return (x0 / 2, y0 / 2, (x0 + len(rows[0])) / 2, (y0 + len(rows)) / 2)
if __name__ == "__main__": build().save(f"{sys.argv[1]}/assembler.png")

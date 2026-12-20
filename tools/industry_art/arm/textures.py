"""The Transfer Arm's 32x32 texture atlas, hand-drawn region by region (owner, 20 Dec: steampunk, darker, not plain).
Studied first: Create's Mechanical Arm (a UV-mapped atlas where every face is designed: bevelled edges lit top-left and
shaded bottom-right, inset dark strips, pins and bolts), vanilla 1.20 copper (corner rivets, verdigris creeping in),
anvil and blackstone (cool near-black iron), the blast furnace front (iron frame round a grille).
So: cool blackened iron for the frame and joints, aged bronze plates with bright bevels, verdigris and a weathered copper
pipe, a pressure gauge on the turret, a glass lens on the claw, steel piston rod. Edges are each material's darkest shade.
python3 textures.py <textures/block folder>"""
import sys
from PIL import Image

PAL = {  # iron (cool, dark)
    'a': '1C1B1E', 'b': '2A292D', 'c': '3A383D', 'd': '4C4A50', 'e': '646168', 'f': '85818A',
    # aged bronze
    'g': '33230F', 'h': '4F3618', 'i': '6C4E22', 'j': '8C6A30', 'k': 'AC8640', 'l': 'C9A458',
    # verdigris, weathered copper
    'm': '3F7A66', 'n': '5E9C80', 'p': '6A3A24', 'q': '9A5634', 'r': 'C4774A',
    # steel rod, gauge, lens
    's': '9A9CA4', 't': 'C8CAD0', 'u': 'E8EAEE', 'v': 'E8DCC0', 'w': 'B02A20', 'y': '3FB8A0', 'z': '9AF0DC'}

R = {  # name: (x, y, rows)
    'beam_side': (0, 0, ["jllllkllllkllllj", "jkbaabkbaabkbaai", "jkbaabkbaabkbaai", "jjkkkjjkkkjjkkki", "hiiiiiiiiiiiiiig"]),
    'beam_top': (0, 5, ["jkkkkkkkkkkkkkki", "jkhkkkkhkkkkhkki", "ijjjjjjjjjjjjjjh"]),
    'fore_side': (0, 8, ["lkeffffffffffekl", "kjdcdddcdddcddjk", "kjcbcccbcccbccjk", "ihbbbbbbbbbbbbhi"]),
    'fore_top': (0, 12, ["kjeeeeeeeeeeeejk", "jjddddddddddddjj", "ihccccccccccccih"]),
    'pipe': (0, 15, ["rqrrnqrrrqmnrqrr", "qpqqmpqqqpqmqpqq"]),
    'rod': (0, 17, ["ututtsututtsutut"]),
    'cylinder': (0, 18, ["lkjkkjkl", "jihiihij"]),
    'gear': (16, 0, [".i.ii.i.", "ijjkkjji", ".jkhhkj.", "ikhgghki", "ikhgghki", ".jkhhkj.", "ijjkkjji", ".i.ii.i."]),
    'gauge': (24, 0, ["hjkkjh", "jvvvvj", "kvvwvk", "kvwbvk", "jvvvvj", "hjkkjh"]),
    'knuckle': (16, 8, ["cdeedc", "dekjed", "eklkje", "ekjije", "dejied", "cddddc"]),
    'band': (24, 6, ["effeed", "cdddcb"]),
    'turret_side': (16, 14, ["edffffde", "jkljjlkj", "dcdccdcd", "bcbbbbcb"]),
    'turret_top': (24, 8, ["dddeeddd", "dcjkkjcd", "djhiihjd", "ekiaaike", "ekiaaike", "djhiihjd", "dcjkkjcd", "cddddddc"]),
    'base_top': (0, 20, ["kdeeeeeeeedk", "dcccijjiccce", "ecjkkiikkjcd", "eikhbbbbhkid", "ejkbccccbkjd", "eikbccccbkid",
                         "eikbccccbkid", "ejkbccccbkjd", "eikhbbbbhkid", "dcjkkiikkjcd", "dcccijjiccce", "kddddddddddk"]),
    'base_side': (12, 20, ["effeffeffeff", "cbbcbkbcbbcb"]),
    'jaw': (12, 22, ["lkkkkj", "ibibih"]),
    'lens': (12, 24, ["deeeed", "dcyycd", "dyzzyd", "dcyycd", "cbbbbc"]),
    'cheek': (24, 16, ["llllkj", "lkfkji", "lkjjji", "lkjjfi", "kjjjih", "jiiihg"]),
}

def build():
    im = Image.new("RGBA", (32, 32))
    for name, (x0, y0, rows) in R.items():
        w = len(rows[0]); assert all(len(r) == w for r in rows), name
        for y, r in enumerate(rows):
            for x, c in enumerate(r):
                if c != '.':
                    assert im.getpixel((x0 + x, y0 + y))[3] == 0, f"{name} overlaps at {x0 + x},{y0 + y}"
                    im.putpixel((x0 + x, y0 + y), tuple(int(PAL[c][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    return im

def uv(name):
    """The region as Minecraft model uv (0-16 across the 32px atlas)."""
    x0, y0, rows = R[name]; return (x0 / 2, y0 / 2, (x0 + len(rows[0])) / 2, (y0 + len(rows)) / 2)

if __name__ == "__main__":
    build().save(f"{sys.argv[1]}/transfer_arm.png")

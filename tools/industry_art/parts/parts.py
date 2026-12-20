"""Moonsilver wire, its spool and spring, and the press's shape plates, as items, placed pixel by pixel:
    python3 parts.py <assets/aof_industry folder>
One set (owner, 20 Dec): the ingot's own seven tones, light from the top left, and each shape plate's cut-out is the outline
of the part it makes."""
import json, sys
from PIL import Image
TONES = {'1': '404880', '2': '525e98', '3': '6475ad', '4': '8e9ecd', '5': 'b7c4e5', '6': 'd8e0f5', '7': 'f7faff',       # moonsilver, from the ingot
         'a': '3a2614', 'b': '62422a', 'c': '886037', 'd': 'ac8048', 'e': 'cea466',                                       # the spool's oak
         'A': '2c2f38', 'B': '484d58', 'C': '686e7a', 'D': '8c929c', 'E': 'b2b8c0', 'F': 'd6dade', 'G': '1c1e25'}         # steel
WIRE = [
 "................",
 "................",
 ".....111111.....",
 "...1177665511...",
 "..177644445551..",
 ".17641111114451.",
 ".1741......1451.",
 ".17641111114451.",
 ".14776666555431.",
 ".13144555443131.",
 ".17611111111541.",
 ".14776666555431.",
 "..1344555443151.",
 "...11111111.141.",
 "............131.",
 "............1...",
]
SPOOL = [
 "................",
 "....aaaaaaaa....",
 "..aaeeeedddcaa..",
 ".aeeeedbbdddcca.",
 ".acddddddccccba.",
 "..aabbccccbbaa..",
 "...1776655431...",
 "...1655444321...",
 "...1776655431...",
 "...1655444321111",
 "...1776655434651",
 "..aaeeeddddcaa1.",
 ".aeeeddddddccca.",
 ".acddddddccccba.",
 "..aabbbbbbbbaa..",
 "....aaaaaaaa....",
]
SPRING = [                                                             # his sketch, 20 Dec: an open coil on the slant
 "................",
 "................",
 "........14......",
 "........117.....",
 ".........176....",
 ".....14...161.2.",
 ".....117...6522.",
 "......176...3...",
 "..14...161.43...",
 "..117...6522....",
 "...176...3......",
 "....161.43......",
 ".....6522.......",
 "......3.........",
 ".....43.........",
 "................",
]
GEAR = ["....##....", ".##.##.##.", ".########.", "..######..", "####..####", "####..####", "..######..", ".########.", ".##.##.##.", "....##...."]
COIL = ["..######..", ".#......#.", "#..####..#", "#.#....#.#", "#.#....#.#", "#.#....#.#", "#..####..#", ".#......#.", "..######.#", ".........#"]
def plate(cut):
    """A steel plate seen from in front: lit rim, a faintly worn face, the shape cut right through."""
    g = [['.'] * 16 for _ in range(16)]
    face = ["DDDDEDDDDDCD", "DEDDDDDDDCDD", "DDDDDDDDDDDD", "DDDDDDCDDDDD", "DDEDDDDDDDDD", "DDDDDDDDDEDD", "DDDDDDDDDDDC", "DCDDDDDDDDDD", "DDDDDDDDDDDD", "DDDDEDDDDDCD", "DDDDDDDDDDDD", "CDDDDDCDDDDD"]
    for y in range(1, 15):
        for x in range(1, 15):
            if (x in (1, 14)) and (y in (1, 14)): continue
            edge = x in (1, 14) or y in (1, 14)
            g[y][x] = ('F' if x == 1 and 2 < y < 8 or y == 1 and 2 < x < 9 else 'E' if x == 1 or y == 1 else 'A' if y == 14 else 'B') if edge else face[y - 2][x - 2]
    for y in range(10):
        for x in range(10):
            if cut[y][x] != '#': continue
            up = y and cut[y - 1][x] == '#'; left = x and cut[y][x - 1] == '#'
            g[y + 3][x + 3] = 'A' if up and left else 'G'                                        # the near walls are in shadow
            if y == 9 or cut[y + 1][x] != '#':
                if g[y + 4][x + 3] in 'DCE': g[y + 4][x + 3] = 'E'                              # light catches the far lip
    return [''.join(r) for r in g]
def draw(rows):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    assert len(rows) == 16, len(rows)
    for y, r in enumerate(rows):
        assert len(r) == 16, (y, len(r), r)
        for x, c in enumerate(r):
            if c != '.': h = TONES[c]; im.putpixel((x, y), tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    return im
if __name__ == '__main__':
    A = sys.argv[1]
    for n, rows in (('moonsilver_wire', WIRE), ('moonsilver_spool', SPOOL), ('moonsilver_spring', SPRING), ('gear_shape', plate(GEAR)), ('wire_shape', plate(COIL))):
        draw(rows).save(f'{A}/textures/item/{n}.png'); json.dump({'parent': 'minecraft:item/generated', 'textures': {'layer0': f'aof_industry:item/{n}'}}, open(f'{A}/models/item/{n}.json', 'w'), indent=2)

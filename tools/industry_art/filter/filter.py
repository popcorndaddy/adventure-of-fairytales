"""The Item Filter's texture, drawn by hand as a pixel grid in the conveyor frame's worn-iron palette, with an Emberbrass clip.
python3 filter.py <out png>
Layout: plate face 14x7 (x0-13, y0-6) whose dark panel holds the item icons, pipe grate 11x9 (x0-10, y7-15),
plate edge (x11-13, y7-15), arch post (x14-15) with its Emberbrass clip at the top."""
import sys
from PIL import Image
P = {'2': '55524E', '3': '6E6A64', '4': '8A857D', '5': 'A9A39A', '6': 'C2BDB2', 'k': '44413E', 'm': '4C4946',
     'g': '6A3418', 'h': '944C22', 'i': 'C06A30', 'j': 'E08A48'}
PLATE = ["56555455545565", "4kkkkkkkkkkkk3", "5kmmmmmmmmmmk3", "6kmmmmmmmmmmk6", "5kmmmmmmmmmmk3", "4kkkkkkkkkkkk3", "23333433343332"]   # rivets each side (22 Dec)
GRATE = ["22333433322", "3.4.4.4.4.3", "34545454543", "3.4.4.4.4.3", "34545454543", "3.4.4.4.4.3", "34545454543", "3.4.4.4.4.3", "22333433322"]
EDGE = ["345", "454", "345", "454", "345", "454", "345", "454", "234"]
POST = ["ji", "ih", "hg", "54", "43", "43", "64", "43", "43", "43", "43", "64", "43", "43", "43", "32"]   # lit on one side, two rivets (22 Dec)
ROWS = [PLATE[y] + POST[y] for y in range(7)] + [GRATE[y] + EDGE[y] + POST[y + 7] for y in range(9)]
assert all(len(r) == 16 for r in ROWS) and len(ROWS) == 16, [len(r) for r in ROWS]
im = Image.new("RGBA", (16, 16))
for y, r in enumerate(ROWS):
    for x, c in enumerate(r):
        if c != '.': im.putpixel((x, y), tuple(int(P[c][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
im.save(sys.argv[1])

# the item icon: the gate seen from the front, two items on its plate
ICON = ["................", "..ji........ji..", "..hg........hg..", "..545554555455..", "..433333333334..", "..3kkkkkkkkkk3..",
        "..4km66mmjimk4..", "..3km56mmihmk3..", "..4kmmmmmmmmk4..", "..3kkkkkkkkkk3..", "..233343334332..", "..45........45..",
        "..34........34..", "..45........45..", "..34........34..", ".2332......2332."]
assert all(len(r) == 16 for r in ICON) and len(ICON) == 16
if len(sys.argv) > 2:
    im = Image.new("RGBA", (16, 16))
    for y, r in enumerate(ICON):
        for x, c in enumerate(r):
            if c != '.': im.putpixel((x, y), tuple(int(P[c][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    im.save(sys.argv[2])

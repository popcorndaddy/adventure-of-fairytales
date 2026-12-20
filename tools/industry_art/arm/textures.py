"""The Transfer Arm's textures, hand-drawn pixel grids (owner, 20 Dec: "more steampunk and darker toned, it looks a little new").
Tarnished bronze plating with verdigris round the rivets, blackened iron with worn edges and a little rust, and a dark bronze gear.
Outlines and seams are the material's own darkest shade, never black.   python3 textures.py <textures/block folder>"""
import sys
from PIL import Image

BRONZE = {'1': '2A1E0E', '2': '3E2C14', '3': '5E4420', '4': '7C5E2E', '5': 'A07C3E', '6': 'CBA45C', 'p': '4E7A68', 'q': '3E5C4C'}
IRON = {'1': '1E1C1B', '2': '2E2B29', '3': '403C38', '4': '57514B', '5': '75695F', 'r': '7A4528', 's': '5A3220'}
PLATE = [
    "2222222222222222",
    "2655555555555562",
    "25p4444444444p52",
    "2444443444444442",
    "2444444444434442",
    "2444344444444442",
    "2333333333333332",
    "2222222222222222",
    "2655555555555562",
    "25p4444444444p52",
    "2444444434444442",
    "2443444444444442",
    "2444444444443442",
    "2444444344444442",
    "2333333333333332",
    "2222222222222222",
]
BLACKENED = [
    "2333433343334332",
    "3444544454445443",
    "3435433343343543",
    "3443344434434443",
    "2334333433343332",
    "3443443344344343",
    "345r433433r43543",
    "344s344344s44343",
    "2333433343334332",
    "3444544454445443",
    "3433433r43343343",
    "3443344s34434443",
    "2334333433343332",
    "3443443344344343",
    "3454433433443543",
    "2222322232223222",
]
GEAR = [
    "................",
    "......3333......",
    "...33.3553.33...",
    "...3543443453...",
    "....34444443....",
    ".33344111144333.",
    ".35444122144453.",
    ".34441211214443.",
    ".34441211214443.",
    ".35444122144453.",
    ".33344111144333.",
    "....34444443....",
    "...3543443453...",
    "...33.3553.33...",
    "......3333......",
    "................",
]
def draw(rows, pal, path):
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), [len(r) for r in rows]
    im = Image.new("RGBA", (16, 16))
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c != '.': im.putpixel((x, y), tuple(int(pal[c][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    im.save(path)
if __name__ == "__main__":
    d = sys.argv[1]
    draw(PLATE, BRONZE, f"{d}/transfer_arm_bronze.png"); draw(BLACKENED, IRON, f"{d}/transfer_arm_iron.png"); draw(GEAR, BRONZE, f"{d}/transfer_arm_gear.png")

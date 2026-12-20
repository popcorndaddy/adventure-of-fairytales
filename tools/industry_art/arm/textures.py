"""The Transfer Arm's textures, hand-drawn pixel grids (owner, 20 Dec: "more steampunk and darker toned, it looks a little new").
Tarnished bronze plating with verdigris round the rivets, blackened iron with worn edges and a little rust, and a dark bronze gear.
Outlines and seams are the material's own darkest shade, never black.   python3 textures.py <textures/block folder>"""
import sys
from PIL import Image

BRONZE = {'1': '2A1E0E', '2': '3E2C14', '3': '5E4420', '4': '7C5E2E', '5': 'A07C3E', '6': 'CBA45C', 'p': '4E7A68', 'q': '3E5C4C'}
IRON = {'1': '1E1C1B', '2': '2E2B29', '3': '403C38', '4': '57514B', '5': '75695F', 'r': '7A4528', 's': '5A3220'}
PLATE = [
    "2222222122222222",
    "2636363253636362",
    "2p5p5p5235p5p5p2",
    "2453454234543452",
    "2544534235434542",
    "2435443245534432",
    "2454354234453542",
    "2343443223443432",
    "2545534234554452",
    "2453445235443542",
    "2534453244534352",
    "2445354235453442",
    "2354443234434532",
    "2p5p5p5235p5p5p2",
    "2636363253636362",
    "2222222122222222",
]
BLACKENED = [
    "1222322232223221",
    "2454445444544452",
    "2535433343343532",
    "2443344r34434442",
    "234433s343343432",
    "2443453344354342",
    "3343343223343433",
    "2222322212223222",
    "2454435444534452",
    "2433433r43343342",
    "2443343s34435442",
    "2345433433343432",
    "2443443344344342",
    "2535433343343532",
    "2344344334434432",
    "1222322232223221",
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

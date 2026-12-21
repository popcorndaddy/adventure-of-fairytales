"""The Storage Bridge (owner, 20 Dec 20:39: the Sophisticated Storage route): carries an Assembler's storage connection across a gap.
Its own look, not Sophisticated's connector: dark aged boards from the Assembler's palette, black-iron straps running out to all
four edges (it joins in every direction), rivets at their ends, and a small violet rivet in the hub that ties it to the Assembler.
Hand-drawn 16x16.   python3 bridge.py <textures/block folder>"""
import sys, importlib.util, os
H = os.path.dirname(os.path.abspath(__file__))
sp = importlib.util.spec_from_file_location('md', H + '/../assembler_medieval/textures.py'); MD = importlib.util.module_from_spec(sp); sp.loader.exec_module(MD)
from PIL import Image
GRID = [
    "KLLLLLcedbLLLLLK",
    "LMMNMMcbdbMMNMML",
    "LMNMMMcedbMLMMML",
    "KKKKKKcedbKKKKKK",
    "LMMMLMcedbMNMMML",
    "LNMMMbbbbbbMMMML",
    "cccccbeeddbccccc",
    "ebeeebeqrdbeeeee",
    "dddddbdrqbbdddbd",
    "bbbbbbddbbbbbbbb",
    "LMMNMbbbbbbMLMML",
    "LMNMMMcedbMMMNML",
    "KKKKKKcedbKKKKKK",
    "LMMLMMcedbMNMMML",
    "LMMMNMcebbMMLMML",
    "KLLLLLcedbLLLLLK",
]
def build():
    assert len(GRID) == 16 and all(len(r) == 16 for r in GRID), [len(r) for r in GRID]
    im = Image.new('RGBA', (16, 16))
    for y, r in enumerate(GRID):
        for x, ch in enumerate(r): im.putpixel((x, y), tuple(int(MD.PAL[ch][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    return im
if __name__ == '__main__': build().save(sys.argv[1] + '/storage_bridge.png')

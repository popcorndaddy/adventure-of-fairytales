"""The conveyor's textures, placed by hand:  python3 conveyor.py <assets/aof_industry folder>

Charcoal belt, weathered iron frame, Emberbrass straps (Colten picked it from four sets, 20 Dec). The leather is an animated texture: one pixel a
tick, the speed items ride at. client/ConveyorModel bends both textures along conveyor/BeltMesh."""
import json, sys
from PIL import Image
T = {'0': '1f2025', '1': '26272c', '2': '2f3036', '3': '393a41', '4': '45464d',                                          # charcoal leather
     'a': '3e3c3a', 'b': '55524e', 'c': '6e6a64', 'd': '8a857d', 'e': 'a9a39a', 'f': 'c2bdb2',                            # weathered iron, warm as the Item Pipe's
     'm': '6a3418', 'n': '944c22', 'o': 'c06a30', 'p': 'e08a48', 'q': 'f0ac70'}                                           # Emberbrass
# across the belt (14 rows used, the edges under the rails), 8 pixels along: it repeats every slat
LEATHER = ["11111111", "11111111", "12212111", "22232212", "23222322", "22322223", "32223222", "22232232", "23222223", "22322322", "32222232", "22323222", "22212221", "11121211", "11111111", "11111111"]
FRAME = [
 "edeedepoeeddeede",  # rail, the edge
 "dcddcdondcddcddc",
 "deddcdpoddcddedd",  # outer side, lit to dark
 "cddccdonccddccdc",
 "ccbccbnmcbccbccb",
 "bbabbbmmabbabbba",
 "ccbcccnncbccbccb",  # inner lip
 "deedponopeededdc",  # roller, its Emberbrass boss in the middle
 "cddconmnocddccdb",
 "bbabnmmmnbabbaab",
 "bbefeeffeefeefbb",  # a slat, seen from above and in front
 "aacdccddccdccdaa",
 "eeddeeddedeedded",  # plain iron for feet, walls and the wedge
 "dcddccdddccddcdd",
 "ccbccccbccccbccb",
 "bababbbabbabbbab"]
rgb = lambda h: tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
if __name__ == '__main__':
    A = sys.argv[1]; B = A + '/textures/block/conveyor_'
    f = Image.new('RGBA', (16, 16)); b = Image.new('RGBA', (16, 128)); i = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(FRAME):
        assert len(r) == 16, (y, r)
        for x, c in enumerate(r): f.putpixel((x, y), rgb(T[c]))
    for n in range(8):
        for y, r in enumerate(LEATHER):
            for x in range(16): b.putpixel((x, n * 16 + y), rgb(T[r[(x - n) % 8]]))
    f.save(B + 'frame.png'); b.save(B + 'belt.png'); json.dump({'animation': {'frametime': 1}}, open(B + 'belt.png.mcmeta', 'w'))

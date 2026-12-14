"""Hand-drawn 32x32 hybrid flowers in Mystical Agriculture's crop style (leaf fan + blossom bud).
Each pixel is a tone character: '.' empty, 1-6 blossom ramp (1 darkest outline, 6 highlight),
a-f leaf ramp (a darkest outline, f highlight), r/s accent colours per flower.
Usage: python3 hybrid_flowers.py OUT_DIR [--preview PREVIEW_PNG]"""
import sys, os
from PIL import Image

LEAF = {'a': (10, 52, 24), 'b': (22, 86, 34), 'c': (38, 118, 44), 'd': (66, 150, 52), 'e': (110, 182, 66), 'f': (164, 212, 96)}

# shared leaf fan and stem, rows 13-31 (lit from the top left: left leaves carry the highlights)
BASE = {
13: "...............bc...............",
14: "...............bc...............",
15: "...............bc...............",
16: "...............bc...............",
17: "....a..........bc..........a....",
18: "....aa.........bc.........aa....",
19: "....aea........bc........aca....",
20: "....aeda.......bc.......acba....",
21: ".....aedca.....bc.....acdba.....",
22: ".....aeddca....bc....acddba.....",
23: "......aeddcba..bc..abcddba......",
24: ".a....aaeedcbaabcaabcdeba....a..",
25: ".aa.....aaeddcbbcbcddaa.....aa..",
26: ".aea......aaedcbcbcdaa.....aca..",
27: "..aeda......aadcbcda......acba..",
28: "..afedcaa....abcbcba...aacddba..",
29: "...afeeddcbaaabcbcbaabcddeecba..",
30: "....aaaeeeddccbbcbbccddeeaaaa...",
31: ".......aaaaaaaaaaaaaaaaaaaa.....",
}

# Blossoms are written as {row: [(x, pixels), ...]}. A "left" part can be mirrored to the right side,
# one tone darker, because the light comes from the top left.
SHADE = {'6': '5', '5': '4', '4': '3', '3': '2', '2': '2', '1': '1'}

def mirror(parts):
    out = {}
    for y, segs in parts.items():
        out[y] = [(31 - (x + len(t) - 1), ''.join(SHADE.get(c, c) for c in reversed(t))) for x, t in segs]
    return out

def merge(*layers):
    out = {}
    for layer in layers:
        for y, segs in layer.items():
            out.setdefault(y, []).extend(segs)
    return out

# honeybloom: plump bud with one petal seam, Mystical Agriculture-style sepals, and a drop of honey
HONEY_BUD = {2: [(15, "11")], 3: [(14, "1561")], 4: [(13, "156431")], 5: [(12, "15665321")], 6: [(12, "15664321")],
    7: [(11, "1566543221")], 8: [(11, "1566543221")], 9: [(11, "1565543221")], 10: [(12, "15554321")],
    11: [(10, "e"), (13, "155321"), (19, "3"), (21, "c")], 12: [(9, "fedd"), (13, "1111"), (19, "5"), (21, "dcb")],
    13: [(10, "e"), (19, "4"), (22, "b")], 14: [(19, "2")]}

STORM_CORE = {2: [(15, "12")], 3: [(15, "152")], 4: [(14, "1542")], 5: [(14, "15432")], 6: [(14, "16432")],
    7: [(13, "156432")], 8: [(13, "165432")], 9: [(12, "15654321")], 10: [(12, "16654321")], 11: [(12, "16654421")],
    12: [(13, "155442")], 13: [(14, "1111")]}
STORM_BLADE = {4: [(4, "1")], 5: [(5, "1")], 6: [(5, "41")], 7: [(6, "451")], 8: [(7, "451")], 9: [(6, "1452")],
    10: [(7, "1552")], 11: [(8, "15541")], 12: [(10, "115")]}

WARD_BUD = {2: [(15, "11")], 3: [(14, "1561")], 4: [(13, "156431")], 5: [(13, "156421")], 6: [(12, "15654321")],
    7: [(12, "15654321")], 8: [(12, "15654321")], 9: [(12, "15543221")], 10: [(13, "155321")], 11: [(13, "155421")]}
WARD_PETAL = {6: [(10, "1")], 7: [(9, "161")], 8: [(9, "1561")], 9: [(9, "15651")], 10: [(9, "155651")],
    11: [(10, "115551")], 12: [(12, "11555")], 13: [(14, "11")]}

CROWN_CENTRE = {2: [(15, "11")], 3: [(14, "1651")], 4: [(14, "1542")], 5: [(14, "1542")], 6: [(13, "156432")],
    7: [(13, "156432")], 8: [(12, "15654321")], 9: [(12, "156sr321")], 10: [(12, "155rr321")], 11: [(12, "15544321")],
    12: [(13, "115511")], 13: [(14, "1111")]}
CROWN_LEFT = {3: [(9, "1")], 4: [(9, "161")], 5: [(10, "1551")], 6: [(10, "15541")], 7: [(11, "1554")],
    8: [(4, "11"), (11, "1")], 9: [(4, "16651"), (10, "15")], 10: [(5, "1655551")], 11: [(7, "11555")], 12: [(10, "111")]}

GOLD = {'1': (104, 62, 8), '2': (160, 106, 16), '3': (212, 158, 34), '4': (244, 202, 72), '5': (255, 234, 140), '6': (255, 252, 222)}

FLOWERS = {
    "honeybloom": ({'1': (112, 54, 10), '2': (170, 92, 16), '3': (214, 136, 26), '4': (240, 176, 44), '5': (252, 210, 92), '6': (255, 240, 176)},
                   HONEY_BUD),
    "stormbloom": ({'1': (16, 34, 96), '2': (30, 70, 156), '3': (50, 118, 210), '4': (92, 172, 246), '5': (168, 224, 255), '6': (246, 254, 255)},
                   merge(STORM_BLADE, mirror(STORM_BLADE), STORM_CORE)),
    "wardlace": ({'1': (46, 20, 84), '2': (82, 40, 132), '3': (118, 72, 182), '4': (156, 112, 222), '5': (200, 164, 246), '6': (238, 222, 255)},
                 merge(WARD_BUD, WARD_PETAL, mirror(WARD_PETAL))),
    "crownflower": (dict(GOLD, r=(176, 24, 48), s=(255, 128, 128)),
                    merge(CROWN_LEFT, mirror(CROWN_LEFT), CROWN_CENTRE)),
}

def draw(name):
    ramp, parts = FLOWERS[name]
    pal = dict(LEAF); pal.update(ramp)
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    for y, row in BASE.items():
        assert len(row) == 32, ("base", y)
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((x, y), pal[ch] + (255,))
    for y, segs in parts.items():
        for x0, t in segs:
            for i, ch in enumerate(t):
                if ch != '.':
                    im.putpixel((x0 + i, y), pal[ch] + (255,))
    return im

if __name__ == "__main__":
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    for n in FLOWERS:
        draw(n).save(os.path.join(out, n + "_flower.png"))

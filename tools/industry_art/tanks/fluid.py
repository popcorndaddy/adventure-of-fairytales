"""Liquid experience (Ch 14 tanks, owner 23 Dec): its still texture, hand-placed, four frames that drift slowly (an .mcmeta
animation). Studied first: vanilla water and lava still textures (soft rolling bands, no hard edges) and the experience orb's
green-to-yellow glow. Tone letters: a darkest .. e brightest, s a sparkle.
    python3 fluid.py <assets/aof_industry>      (writes textures/block/liquid_experience_still.png, _flow.png and their .mcmeta)"""
import os, sys, json
from PIL import Image
PAL = {'a': '2E6B12', 'b': '4E9E1C', 'c': '7ACC28', 'd': 'B6F03A', 'e': 'E8FF7A', 's': 'FFFFD2'}
BASE = [
"bbccbbabbccddcbb",
"bccdccbbcddedccb",
"ccddcbbbcdeedcbb",
"cddcbbabbcddcbba",
"cdcbbaabbbccbbab",
"ccbbabbccbbbbabb",
"cbbabbcddcbbabbc",
"bbabbcdeedcbbbcc",
"babbcddsddcbbccd",
"abbccdeedcbbccdd",
"bbccddcccbbccddc",
"bccdcbbbbbccddcb",
"ccdcbbabbccdcbbb",
"cdcbbabbccdcbbab",
"ccbbabbccdcbbabb",
"cbbabbcccbbbabbc"]
def frame(shift, spark):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            ch = BASE[(y + shift) % 16][(x + shift // 2) % 16]
            if (x, y) in spark: ch = 's'
            im.putpixel((x, y), tuple(int(PAL[ch][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    return im
SPARKS = [{(3, 2), (11, 9)}, {(12, 4), (5, 12)}, {(8, 1), (2, 9), (14, 13)}, {(6, 6), (13, 11)}]
if __name__ == "__main__":
    out = sys.argv[1] + '/textures/block'; os.makedirs(out, exist_ok=True)
    sheet = Image.new('RGBA', (16, 64))
    for k in range(4): sheet.paste(frame(k * 4, SPARKS[k]), (0, k * 16))
    for n in ('liquid_experience_still', 'liquid_experience_flow'):        # the flowing liquid uses the same drifting frames
        sheet.save(f'{out}/{n}.png')
        json.dump({"animation": {"frametime": 6, "interpolate": True}}, open(f'{out}/{n}.png.mcmeta', 'w'))

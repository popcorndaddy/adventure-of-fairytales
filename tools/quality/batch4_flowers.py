"""Phase 4 hybrid flowers (Cinderbloom, Rimebloom, Mossbloom, Duskshade), 32x32 in the same Mystical Agriculture
crop style as hybrid_flowers.py: the shared leaf fan and stem from there, with a new blossom drawn by hand above it.
Blossoms are written as 16-wide rows placed at x 8..23; '.' leaves the base showing.
Tones: 1-6 blossom ramp (1 darkest edge, 6 highlight), a-f leaf ramp, r/s/t/u accents per flower."""
from __future__ import annotations
import hybrid_flowers as hf

def win(rows, x0=8):
    out = {}
    for y, r in enumerate(rows):
        assert len(r) == 16, (y, r, len(r))
        segs = [(x0 + i, c) for i, c in enumerate(r) if c != '.']
        if segs:
            out[y] = segs
    return out

# Cinderbloom (Fire + Nether): a three-tongued flame bud in a cup of netherrack-dark sepals; white-hot at the base,
# deep red at the tips, with two loose embers.
CINDER = [
    "...........u....",
    "....t...1.......",
    ".......131..t...",
    "..1....1431.....",
    "..12..134421.1..",
    "...13134543221..",
    "...13345543221..",
    "...13456654321..",
    "...13456665321..",
    "....145665421...",
    "....s1355421r...",
    ".....ssrrrr.....",
    ".......sr.......",
]
CINDER_PAL = {'1': (92, 20, 12), '2': (156, 38, 16), '3': (212, 76, 22), '4': (242, 130, 36), '5': (255, 196, 76),
              '6': (255, 246, 188), 'r': (58, 30, 30), 's': (110, 50, 40), 't': (255, 150, 48), 'u': (255, 228, 150)}

# Rimebloom (Water + Ice): a tulip of ice shards, palest at its base, with two small icicles under the cup
# (owner picked option A, 22 Dec).
RIME = [
    ".......11.......",
    "......1r41......",
    "..1...1r41...1..",
    "..11.1r6421.21..",
    "..1r41r65421321.",
    "..1r52556532321.",
    "..1455254243321.",
    "..145556554431..",
    "...1556r55431...",
    "....15565431....",
    ".....144321.....",
    ".....s1221s.....",
    ".....r.11.r.....",
]
RIME_PAL = {'1': (26, 62, 110), '2': (48, 110, 170), '3': (90, 166, 216), '4': (150, 214, 242), '5': (206, 242, 252),
            '6': (250, 255, 255), 'r': (255, 255, 255), 's': (176, 228, 250)}

# Mossbloom (Nature + Wood): an open cream anemone with a round cushion of moss for its heart (option A, 22 Dec).
MOSS = [
    "................",
    "................",
    "................",
    ".....11..11.....",
    "....1551.1541...",
    "..1115541544311.",
    "..15554mnnm44431",
    ".1555mnopnm43331",
    ".1454mnonnm33321",
    "..1442mnnm33221.",
    "...14432234321..",
    "....11443321....",
    "......1bc1......",
]
MOSS_PAL = {'1': (82, 92, 52), '2': (150, 160, 110), '3': (200, 206, 160), '4': (232, 236, 200), '5': (250, 252, 232),
            '6': (255, 255, 255), 'm': (48, 78, 22), 'n': (96, 138, 36), 'o': (156, 196, 62), 'p': (206, 230, 110)}

# Duskshade (Soulium + Zombie): a dark violet cup with a soul-blue flame rising out of it (option A, 22 Dec).
DUSK = [
    "........s.......",
    ".......srt......",
    "...t...srrt.....",
    "...r..tsrrt..s..",
    "...tr.rswrrt.r..",
    "..1.trswwsrt.1..",
    "..11.1swws1..11.",
    "..1451rssr1341..",
    "..14541tt13331..",
    "...1455654321...",
    "...1455544321...",
    "....13443321....",
    "......1221......",
]
DUSK_PAL = {'1': (34, 18, 50), '2': (64, 36, 92), '3': (98, 60, 136), '4': (138, 96, 178), '5': (182, 148, 216),
            '6': (222, 204, 240), 'r': (64, 214, 226), 's': (190, 252, 255), 't': (30, 112, 132), 'w': (240, 255, 255)}

NEW = {
    "cinderbloom": (CINDER_PAL, win(CINDER)),
    "rimebloom": (RIME_PAL, win(RIME)),
    "mossbloom": (MOSS_PAL, win(MOSS)),
    "duskshade": (DUSK_PAL, win(DUSK)),
}
hf.FLOWERS.update(NEW)

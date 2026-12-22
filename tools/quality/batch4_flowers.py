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

# Rimebloom (Water + Ice): a tall ice crystal with two smaller ones leaning out from it, a ridge of light down the
# middle, and a tiny frost sparkle.
RIME = [
    "............s...",
    ".......11..srs..",
    "......1641..s...",
    ".....146321.....",
    ".....146321.....",
    "..11.146321.....",
    ".1641146321..11.",
    ".1462146321.1431",
    ".1462146321.1331",
    ".1452145321.1321",
    ".1432145321.1321",
    "..1111431111111.",
    ".......11.......",
]
RIME_PAL = {'1': (26, 62, 110), '2': (48, 110, 170), '3': (90, 166, 216), '4': (150, 214, 242), '5': (206, 242, 252),
            '6': (250, 255, 255), 'r': (255, 255, 255), 's': (176, 228, 250)}

# Mossbloom (Nature + Wood): a fiddlehead, a young fern frond still curled tight, in fresh moss green with brown
# bark-like scales on the outside of the curl.
MOSS = [
    "................",
    ".....r1111......",
    "....1455421.....",
    "...14r1..321....",
    "...152.11.42r...",
    "..r153.151.42...",
    "...142..1.142...",
    "...r1431.1421...",
    ".....1221.42....",
    ".........132r...",
    "........132.....",
    ".......132......",
    ".......bc.......",
]
MOSS_PAL = {'1': (40, 58, 16), '2': (72, 100, 24), '3': (110, 144, 34), '4': (152, 184, 50), '5': (198, 218, 88),
            '6': (236, 246, 162), 'r': (124, 80, 40), 's': (168, 116, 64)}

# Duskshade (Soulium + Zombie): a dusk-violet bell hanging from an arched stem, glowing soul-blue inside its mouth,
# with a small closed bud on the other side.
DUSK = [
    "................",
    "................",
    "........bbc.....",
    ".......bc.11....",
    "...bb..bc1531...",
    "..11.b.bc156421.",
    ".1531.bbc155421.",
    ".1541..bc145321.",
    ".1421..b14543221",
    "..1t1..b13433221",
    "...r...12trsrt21",
    ".......bc..r....",
    ".......bc..s....",
]
DUSK_PAL = {'1': (32, 18, 46), '2': (60, 36, 86), '3': (92, 60, 126), '4': (130, 94, 164), '5': (172, 142, 200),
            '6': (216, 198, 234), 'r': (64, 214, 226), 's': (184, 250, 252), 't': (34, 118, 138)}

NEW = {
    "cinderbloom": (CINDER_PAL, win(CINDER)),
    "rimebloom": (RIME_PAL, win(RIME)),
    "mossbloom": (MOSS_PAL, win(MOSS)),
    "duskshade": (DUSK_PAL, win(DUSK)),
}
hf.FLOWERS.update(NEW)

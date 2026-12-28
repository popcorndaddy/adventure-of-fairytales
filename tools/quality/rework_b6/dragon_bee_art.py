"""Batch 6 of the Mystical Bees rework (plan section J): the seven Dragon Bees.

Owner, 27 Dec: Dragon Bees stay "mostly true to the base design with little horns and stuff to make them feel a little
unique", and look like "little dragons/bee hybrids". So each is Productive Bees' own bee (species_bee_art.py) in its
dragon's scale colours, with a scaled back, two small swept-back horns on the head and three spines down the back
(drawn as accessories, like the look-alikes' in easter_egg_art.py).

- Fire (from the Ember Bee): crimson scales, bronze bands, bone-bronze horns, molten eyes.
- Ice (from the Frost Bee): sapphire scales, silver-white bands, pale crystal horns.
- Lightning (from the Thunder Bee): amethyst scales, copper bands, copper horns, electric eyes.
- Dune (from the Ancient Bee): sandstone scales, red-sand bands, saffron ram-like horns.
- Astral (from the Moon Bee): midnight scales flecked with stars, nebula bands, moonlit horns with glowing tips.
- Thorn (from the Grove Bee): deep fern scales, lichen bands, dark bark thorns for horns.
- Umbral (from the Echo Bee): void-black scales, slate bands, obsidian horns with gloam-lavender tips.

    python3 tools/quality/rework_b6/dragon_bee_art.py             # preview sheet (scratch textures)
    python3 tools/quality/rework_b6/dragon_bee_art.py --write     # writes the textures, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
import easter_egg_art as e  # noqa: E402
import meadow_bee_art as m  # noqa: E402
import species_bee_art as s  # noqa: E402

# body (H light .. D dark), bands (b .. X), collar fuzz (w f s d), eyes (e pupil, i shine)
DRAGONS = {
    "fire_dragon": ({"H": "#d8564a", "L": "#b83a31", "M": "#962a24", "S": "#721d1a", "D": "#4c1211",
                     "b": "#d9a256", "n": "#b9823d", "k": "#94622b", "X": "#66411b",
                     "w": "#f0d7a8", "f": "#dcbc86", "s": "#c09a63", "d": "#977445",
                     "e": "#1c0605", "i": "#ffd55a"},
                    ("#e8d2a6", "#c4a674", "#8e7146"), "Fire Dragon Bee", "Ember Bee"),
    "ice_dragon": ({"H": "#6f9fe0", "L": "#4f80c8", "M": "#3a64a8", "S": "#2a4a82", "D": "#1b3159",
                    "b": "#f4f8ff", "n": "#d4e0f0", "k": "#aebfd6", "X": "#8396b2",
                    "w": "#ffffff", "f": "#eef4fb", "s": "#cfdcea", "d": "#a4b5c8",
                    "e": "#0b1526", "i": "#bff2ff"},
                   ("#f2fbff", "#bfe2f2", "#86b6cf"), "Ice Dragon Bee", "Frost Bee"),
    "lightning_dragon": ({"H": "#9a6fd0", "L": "#7d52b6", "M": "#643f99", "S": "#4b2e76", "D": "#311d50",
                          "b": "#e0965a", "n": "#c4763d", "k": "#9f5a2b", "X": "#703c1b",
                          "w": "#e6dcf3", "f": "#cfc0e4", "s": "#b2a0cc", "d": "#8c79a9",
                          "e": "#140a22", "i": "#c8f4ff"},
                         ("#f0b27a", "#c97f45", "#8f5428"), "Lightning Dragon Bee", "Thunder Bee"),
    "dune_dragon": ({"H": "#e8cf97", "L": "#d8b878", "M": "#c29c5c", "S": "#a07c44", "D": "#7a5c30",
                     "b": "#c0603a", "n": "#a24b2c", "k": "#7f3a22", "X": "#5a2817",
                     "w": "#f6ead0", "f": "#e8d6b0", "s": "#d2ba8a", "d": "#ae9564",
                     "e": "#24150a", "i": "#ffd66a"},
                    ("#f0c45a", "#d29a34", "#9a6c1f"), "Dune Dragon Bee", "Ancient Bee"),
    "astral_dragon": ({"H": "#2e3f86", "L": "#22316e", "M": "#192556", "S": "#111a40", "D": "#0b102b",
                       "b": "#8a68d8", "n": "#6e4fbe", "k": "#553a9c", "X": "#3d2874",
                       "w": "#ece4c8", "f": "#d8ceac", "s": "#bcb08c", "d": "#958a68",
                       "e": "#05071a", "i": "#f2ecc8", "y": "#fff6d6"},
                      ("#f4ecca", "#c9bf98", "#8f8766"), "Astral Dragon Bee", "Moon Bee"),
    "thorn_dragon": ({"H": "#5c8f38", "L": "#46752a", "M": "#355d20", "S": "#264618", "D": "#182e10",
                      "b": "#c9cf6a", "n": "#a9b14c", "k": "#878f36", "X": "#626a24",
                      "w": "#d8d3a4", "f": "#c0bb88", "s": "#a29d6c", "d": "#7e7a50",
                      "e": "#0e1408", "i": "#d8f07a"},
                     ("#8a6a3e", "#6a4f2c", "#47341c"), "Thorn Dragon Bee", "Grove Bee"),
    "umbral_dragon": ({"H": "#3a3846", "L": "#2b2a36", "M": "#201f29", "S": "#16151d", "D": "#0d0c12",
                       "b": "#6e6c80", "n": "#575566", "k": "#43414f", "X": "#302f3a",
                       "w": "#8c84a8", "f": "#746d8f", "s": "#5c5674", "d": "#45405a",
                       "e": "#050408", "i": "#c8bcf2"},
                      ("#2c2a34", "#1c1b22", "#0e0d12"), "Umbral Dragon Bee", "Echo Bee"),
}
GLOW_TIPS = {"astral_dragon": "#fff6d6", "umbral_dragon": "#c8bcf2", "ice_dragon": "#f2fbff"}

# a scaled back: rows of overlapping scales, lit edge (H) over a shaded centre (M), between the two band rows
SCALED_TOP = m.g("L H L H L H L",
                 "M L M L M L M",
                 "f w w f w w f",
                 "w f w w f w w",
                 "H L H L H L H",
                 "n b b b b b n",
                 "L M L M L M L",
                 "n b b b b b n",
                 "k n n n n n k",
                 "k k k k k k k")
STARRY_TOP = m.g("L H y H L y L",
                 "M L M L M L M",
                 "f w w f w w f",
                 "w f w w f w w",
                 "H y H L H L y",
                 "n b b b b b n",
                 "L M y M L M L",
                 "n b b b b b n",
                 "k n n n n n k",
                 "k k k k k k k")


def install(sp):
    pal, *_ = DRAGONS[sp]
    s.SPECIES[sp] = pal
    s.NAMES[sp] = DRAGONS[sp][2]
    s.GRIDS[sp] = {"TOP": STARRY_TOP if sp == "astral_dragon" else SCALED_TOP}


# ---- horns and spines: shaded little boxes (light up/front, mid sides, dark under/back)
def shaded(w, h, d, light, mid, dark, tip=None):
    def face(cols, rows, c):
        return [[c] * cols for _ in range(rows)]
    up = face(w, d, light)
    north = face(w, h, light); south = face(w, h, dark)
    east = face(d, h, mid); west = face(d, h, mid)
    down = face(w, d, dark)
    if tip:   # the top row of every side lit by the glowing tip
        for f in (north, south, east, west):
            f[0] = [tip] * len(f[0])
        up = face(w, d, tip)
    return {"up": up, "north": north, "south": south, "east": east, "west": west, "down": down}


def parts(sp):
    _, (light, mid, dark), *_ = DRAGONS[sp]
    tip = GLOW_TIPS.get(sp)
    keys = {"1": light, "2": mid, "3": dark}
    if tip: keys["4"] = tip
    for k, v in keys.items():
        e.PAL[chr(0xE300 + ord(k))] = v
    L, M_, D = (chr(0xE300 + ord(c)) for c in "123")
    T = chr(0xE300 + ord("4")) if tip else None
    out = []
    u = 0
    for side, x in (("left", -3.5), ("right", 2.5)):
        # the horn's root set half into the outer edge of the head (the body's top is at y -4, its sides at x -3.5 and 3.5), two long, with the tip
        # standing on its back half, so the horn is one piece sweeping back; shorter than the antennae
        out.append((x, -4.5, -4.0, 1, 1, 2, u, 28, shaded(1, 1, 2, L, M_, D))); u += 6
        out.append((x, -5.5, -3.0, 1, 1, 1, u, 28, shaded(1, 1, 1, L, M_, D, T))); u += 4
    for i, z in enumerate((-0.5, 1.5, 3.5)):
        h = 1
        out.append((-0.5, -4.5, z, 1, h, 1, u, 28, shaded(1, h, 1, L, M_, D))); u += 4
    return out


def preview(tag="v1"):
    for sp in DRAGONS:
        install(sp)
        s.write_species(sp, s.SCRATCH)
    W, H = 260, 220
    n = len(DRAGONS)
    sheet = Image.new("RGBA", (W * n, 40 + H * 2 + 160), (139, 139, 139, 255))
    d = ImageDraw.Draw(sheet)
    for i, sp in enumerate(DRAGONS):
        _, _, name, base = DRAGONS[sp]
        tex = e.combined(s.SCRATCH / sp / "bee.png", e.texture(parts(sp)), Path(f"/tmp/dragon_bee_{sp}.png"))
        gp = e.geo(parts(sp))
        x = i * W
        d.text((x + 8, 6), name, fill=(255, 255, 255, 255))
        d.text((x + 8, 20), f"from the {base}", fill=(225, 225, 225, 255))
        for j, (yaw, pitch) in enumerate(((28, -14), (215, -20))):
            sheet.alpha_composite(m.geo_render.render(gp, tex, size=(W, H - 10), yaw=yaw, pitch=pitch, scale=12, center=(0, 5)),
                                  (x, 36 + j * H))
        small = m.geo_render.render(gp, tex, size=(60, 50), yaw=28, pitch=-14, scale=2.2, center=(0, 5))
        sheet.alpha_composite(small.resize((150, 125), Image.NEAREST), (x + 55, 36 + 2 * H + 10))
    d.text((8, 36 + 2 * H + 140), "Bottom row: a few blocks away in game, shown 2.5x", fill=(255, 255, 255, 255))
    out = Path("/tmp/dragon_bees") / f"dragon_bees_{tag}.png"
    out.parent.mkdir(exist_ok=True)
    sheet.save(out)
    return out


if __name__ == "__main__":
    print(preview(next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v1")))
    if "--write" in sys.argv:
        for sp in DRAGONS:
            install(sp)
            s.write_species(sp, s.MOD_TEX)
            e.texture(parts(sp)).save(e.TEX / sp / "dragon_parts.png")


# ---- the seven Dragon Essences: the Storm Essence orb (like every set essence) in each dragon's colours, with motes
# of its breath drifting off it. "0".."5" orb dark to light, "a" "A" the two motes.
ESSENCE_PALS = {
    "fire_dragon_essence": {"0": "#3a0b08", "1": "#6e1a14", "2": "#a62b1f", "3": "#d9502e", "4": "#f6914a", "5": "#ffd98a", "a": "#ffe7a0", "A": "#ff9a3c"},
    "ice_dragon_essence": {"0": "#0e2040", "1": "#1f3f72", "2": "#3a64a8", "3": "#6f9fe0", "4": "#b6d6f6", "5": "#f2fbff", "a": "#ffffff", "A": "#bff2ff"},
    "lightning_dragon_essence": {"0": "#1e1036", "1": "#3b2266", "2": "#643f99", "3": "#9a6fd0", "4": "#cdb1f2", "5": "#f4ecff", "a": "#c8f4ff", "A": "#f0b27a"},
    "dune_dragon_essence": {"0": "#4a3018", "1": "#7a5c30", "2": "#a07c44", "3": "#d2b070", "4": "#ecd6a0", "5": "#fff4d6", "a": "#f0c45a", "A": "#c0603a"},
    "astral_dragon_essence": {"0": "#05081c", "1": "#111a40", "2": "#22316e", "3": "#4458a8", "4": "#8a8fe0", "5": "#e8e4ff", "a": "#fff6d6", "A": "#b49cf0"},
    "thorn_dragon_essence": {"0": "#101e0a", "1": "#20381a", "2": "#355d20", "3": "#5c8f38", "4": "#a2c868", "5": "#e6f2b4", "a": "#d8f07a", "A": "#8a6a3e"},
    "umbral_dragon_essence": {"0": "#050408", "1": "#121118", "2": "#24222e", "3": "#3e3b50", "4": "#6e6a8c", "5": "#c8bcf2", "a": "#e2dcff", "A": "#8c84a8"},
}


def dragon_eye(frame, pal):
    """A dragon's eye in the orb, so it never reads as a set essence: a narrow slit pupil down the middle (darkest
    orb shade), wider at its middle."""
    f = frame.copy()
    px = f.load()
    dark = tuple(int(pal["0"][i:i + 2], 16) for i in (1, 3, 5)) + (255,)
    for y in range(5, 11):
        px[7, y] = dark
    for y in (7, 8):   # wider at its middle, like a cat's or a dragon's slit
        px[8, y] = dark
    return f


def essences(write=False):
    sys.path.insert(0, str(HERE.parent / "rework_b3"))
    import set_bee_art as sb
    sb.ESSENCE_PALS.update(ESSENCE_PALS)
    out = {}
    for n in ESSENCE_PALS:
        frames, timing = sb.essence(n)
        frames = [dragon_eye(f, ESSENCE_PALS[n]) for f in frames]
        out[n] = frames
        if write:
            import batch1_effects_art as fx
            fx.write_anim(m.ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/item", n, frames, timing)
    return out


if __name__ == "__main__" and "--essences" in sys.argv:
    got = essences("--write" in sys.argv)
    W = 160
    sheet = Image.new("RGBA", (W * len(got), 190), (139, 139, 139, 255)); dd = ImageDraw.Draw(sheet)
    for i, (n, frames) in enumerate(got.items()):
        sheet.alpha_composite(frames[0].resize((128, 128), Image.NEAREST), (i * W + 16, 40))
        dd.text((i * W + 8, 10), n.replace("_", " ").title(), fill=(255, 255, 255, 255))
    sheet.save("/tmp/dragon_bees/essences.png")
    print("/tmp/dragon_bees/essences.png")

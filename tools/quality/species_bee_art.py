"""Textures for the batch 1 bees (Bloom, Glow, Frost, Gale, Thunder) on Productive Bees' own bee model.

Each bee reuses the hand-drawn Meadow Bee grids that the owner approved on 20 Dec, so all our bees share one
drawing and one model, and gets its own hue-shifted palette and a small mark of its own. The owner asked that
every bee be clearly distinct in colour from vanilla's yellow-and-brown bee and from each other.

    python3 tools/quality/species_bee_art.py           # preview sheet only (textures go to a scratch folder)
    python3 tools/quality/species_bee_art.py --write   # also writes the textures into the mod, after approval

Palette roles are the same letters as meadow_bee_art.py: H L M S D body (light to dark, D is the edge),
b n k X stripes and rear, w f s d fuzz collar, e i g eyes, r angry brows, l legs, P pollen baskets, v V wings,
y nectar flecks.
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import meadow_bee_art as m  # noqa: E402

ROOT = m.ROOT
MOD_TEX = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/entity/bee"
SCRATCH = Path("/tmp/mb_bee_tex")

SHARED = {"e": None, "g": "#f4fbff", "r": "#8f2f24", "l": "#3a2414", "P": "#f5a623",
          "v": "#f4f8ff", "V": "#d8e6f2", "y": "#fff36b", ".": None}

SPECIES = {
    # rose-pink body, leaf-green stripes, petal-cream collar
    "bloom": {"H": "#ffd9e3", "L": "#f7b0c4", "M": "#e588a2", "S": "#c2637f", "D": "#8c4059",
              "b": "#78b860", "n": "#569649", "k": "#3c7436", "X": "#274f27",
              "w": "#fffaf2", "f": "#fbe7eb", "s": "#e9c4cd", "d": "#c69ca8",
              "e": "#2a1c24", "i": "#3f8a45"},
    # deep cave-teal body; pale aqua stripes and a glowing tail like a firefly; glow-berry collar
    "glow": {"H": "#62b2a7", "L": "#439388", "M": "#2f766b", "S": "#215850", "D": "#163c37",
             "b": "#e2fff8", "n": "#a6f7e4", "k": "#74e6cd", "X": "#49c9ae",
             "w": "#fff2c6", "f": "#ffd98c", "s": "#f0b962", "d": "#c98c3e",
             "e": "#0e1f22", "i": "#8ff5e2", "v": "#a8f5e3", "V": "#e6fff9"},
    # ice-blue body, deep navy stripes, snow-white collar
    "frost": {"H": "#f0f9ff", "L": "#d1eafb", "M": "#aad3f1", "S": "#7ca9d1", "D": "#4f78a6",
              "b": "#4b80c5", "n": "#3461a0", "k": "#25487b", "X": "#183056",
              "w": "#ffffff", "f": "#f1f8ff", "s": "#d6e7f5", "d": "#a9c2d8",
              "e": "#142035", "i": "#62caf2"},
    # silver-gray body, soft frosted-white stripes (owner, 20 Dec: "a silver grey body with soft white stripes almost
    # frosted white", chosen over three other looks)
    "gale": {"H": "#dfe3e8", "L": "#c4cad2", "M": "#a6aeb9", "S": "#848d99", "D": "#5c6470",
             "b": "#ffffff", "n": "#f1f5f9", "k": "#dbe3ea", "X": "#b9c4ce",
             "w": "#ffffff", "f": "#eef2f6", "s": "#d2d9e1", "d": "#aab4bf",
             "e": "#1a1e25", "i": "#7fa6c9"},
    # storm-charcoal body, electric-yellow stripes and a charged tail, rain-cloud collar
    "thunder": {"H": "#717a8d", "L": "#565e70", "M": "#424958", "S": "#2f3440", "D": "#1e222b",
                "b": "#fff47e", "n": "#ffd93f", "k": "#e9b31d", "X": "#b8870f",
                "w": "#e2e8f3", "f": "#c5cfdf", "s": "#a0acc1", "d": "#78849b",
                "e": "#0f1218", "i": "#ffe94a"},
    # night-sky indigo body, moonsilver stripes and fuzz (owner, 21 Dec: option A "night sky", over a silver body that
    # looked too close to the Frost Bee); the stripes use Storage and Industry's Moonsilver ingot ramp
    "moonsilver": {"H": "#6e76b8", "L": "#5a62a8", "M": "#464d8c", "S": "#343a6e", "D": "#22264d",
                   "b": "#f7faff", "n": "#d8e0f5", "k": "#b7c4e5", "X": "#8e9ecd",
                   "w": "#f7faff", "f": "#e6ecf9", "s": "#c9d3ee", "d": "#a3b0d6",
                   "e": "#0d0e1f", "i": "#d8e0f5"},
    # batch 2 (proposal, 22 Dec, not yet approved): ash-grey body with ember-orange stripes
    "cinder": {"H": "#a89a91", "L": "#8e7f77", "M": "#74655e", "S": "#5a4c46", "D": "#3e322d",
               "b": "#ffb15a", "n": "#f47c2c", "k": "#d4521b", "X": "#9e3412",
               "w": "#d9cfc8", "f": "#bfb3ab", "s": "#9c8f88", "d": "#776a64",
               "e": "#1c1412", "i": "#ff8a3a"},
    # molten gold-orange body, crimson stripes, warm cream fuzz
    "ember": {"H": "#ffd77a", "L": "#ffb53d", "M": "#f08a1e", "S": "#c9601a", "D": "#8f3a12",
              "b": "#c4261c", "n": "#9e1a16", "k": "#761210", "X": "#4f0b0a",
              "w": "#fff0c4", "f": "#ffdf9a", "s": "#f6b968", "d": "#d48a3c",
              "e": "#2a0a06", "i": "#fff07a"},
    # undead (owner, 22 Dec: "should look more undead ... maybe like a rib cage showing or part of his skull", and not
    # like Productive Bees' green Zombie Bee or grey Skeletal Bee): soul-sand brown flesh, a bare skull on one half of
    # the face with a soul-fire socket, ribs showing through one side; o O bone, c hollow, q soul fire
    "grave": {"H": "#8a6f5c", "L": "#6e5646", "M": "#574235", "S": "#413128", "D": "#2c201a",
              "b": "#6e5646", "n": "#574235", "k": "#413128", "X": "#2c201a",
              "w": "#9c8d80", "f": "#85766a", "s": "#6d5f55", "d": "#554940",
              "e": "#0d1416", "i": "#6fe9f2", "o": "#f2ecdc", "O": "#d6cdb4", "c": "#1a1310", "q": "#6fe9f2"},
    # deep-dark sculk body, dark sculk-teal stripes; the bright sculk cyan only in the eyes
    "echo": {"H": "#2b4d5c", "L": "#1f3b48", "M": "#162d38", "S": "#0f2029", "D": "#08141b",
             "b": "#2a8f8c", "n": "#1a6b6c", "k": "#114f52", "X": "#0a3639",
             "w": "#6f8f99", "f": "#57767f", "s": "#415c65", "d": "#2d444c",
             "e": "#030a0d", "i": "#4fe3d6"},
}

NAMES = {"bloom": "Bloom Bee", "glow": "Glow Bee", "frost": "Frost Bee", "gale": "Gale Bee", "thunder": "Thunder Bee",
         "moonsilver": "Moonsilver Bee",
         "cinder": "Cinder Bee", "ember": "Ember Bee", "grave": "Grave Bee", "echo": "Echo Bee"}


def palette(sp):
    pal = dict(SHARED)
    pal.update(SPECIES[sp])
    return pal


# Species that change the drawing itself, not only its colours: grid name -> rows (same letters as the palette)
GRIDS = {
    "grave": {
        "FACE": m.g("H H H H O O O",
                    "L L L O O o O",
                    "e g L O O c c",
                    "e i M O O q c",
                    "e e M O O c c",
                    "S M M O c O c",
                    "D S S d O d O"),
        "FACE_ANGRY": m.g("H H H H O O O",
                          "r r L O O o O",
                          "e r L O O c c",
                          "e i M O O q c",
                          "e e M O O c c",
                          "S M M O c O c",
                          "D S S d O d O"),
        # east side, front -> back: torn flesh with three ribs over the hollow
        "SIDE": m.g("L L w w H H H H L k",
                    "L L w f O c O c O k",
                    "M L f w o c o c o k",
                    "M M w f O c O c O k",
                    "M M f f O c O c O k",
                    "S S f s S c S c S X",
                    "D D s d D D D D X X"),
        # west side, front -> back: whole flesh with a darker rotted patch
        "SIDE_WEST": m.g("L L w w H H L H k k",
                         "L L w f L S S L k k",
                         "M L f w S D S M k k",
                         "M M w f M S M M n k",
                         "M M f f M M M M n k",
                         "S S f s S S S S k X",
                         "D D s d D D D D X X"),
        # top: the spine's knuckles showing down the middle of the back
        "TOP": m.g("L H H H H H L",
                   "L H H H H H L",
                   "f w w f w w f",
                   "w f w w f w w",
                   "L H H o H H L",
                   "S H H O H H S",
                   "L H H o H H L",
                   "S H H O H H S",
                   "k n n O n n k",
                   "k k k k k k k"),
    },
}


def write_species(sp, out_root):
    m.PAL = palette(sp)
    m.OUT = out_root / sp
    saved = {k: getattr(m, k) for k in ("FACE", "FACE_ANGRY", "SIDE", "SIDE_WEST", "TOP")}
    for k, grid in GRIDS.get(sp, {}).items():
        setattr(m, k, grid)
    try:
        return m.write()
    finally:
        for k, grid in saved.items():
            setattr(m, k, grid)


# The Glow Bee's soft glow: these parts are drawn again at night by a full-bright layer, dimmed so it only glows a little
GLOW_PARTS = {"glow": "bnkXiv"}
GLOW_STRENGTH = 0.55


def glow_layer(sp):
    pal = palette(sp)
    keep = GLOW_PARTS[sp]
    dim = {}
    for ch, c in pal.items():
        if ch in keep and c:
            r, g_, b = m.rgba(c)[:3]
            dim[ch] = "#%02x%02x%02x" % tuple(int(v * GLOW_STRENGTH) for v in (r, g_, b))
        else:
            dim[ch] = None
    m.PAL = dim
    img = m.texture()
    m.PAL = pal
    return img


def night(tex_path, glow_img, out):
    """Approximate a dark night: the bee's own texture at low light, plus the glow layer added on top."""
    base = Image.open(tex_path).convert("RGBA")
    px, gp = base.load(), glow_img.load()
    for y in range(base.height):
        for x in range(base.width):
            r, g_, b, a = px[x, y]
            if not a: continue
            gr, gg, gb, ga = gp[x, y]
            dark = (r * 0.16 + 4, g_ * 0.17 + 5, b * 0.24 + 10)
            if ga:
                dark = (dark[0] + gr, dark[1] + gg, dark[2] + gb)
            px[x, y] = tuple(min(255, int(v)) for v in dark) + (a,)
    base.save(out)
    return out


def tile(geo, tex, size=(240, 200), yaw=28, pitch=-14, scale=13):
    return m.geo_render.render(geo, tex, size=size, yaw=yaw, pitch=pitch, scale=scale, center=(0, 5))


def preview(out_root, tag="v1", order=None):
    geo = m.bee_geo()
    gray = (139, 139, 139, 255)
    order = order or ["bloom", "glow", "frost", "gale", "thunder", "moonsilver"]
    cols = len(order) + 2
    W, H = 230, 210
    sheet = Image.new("RGBA", (W * cols, H * 3 + 270), gray)
    d = ImageDraw.Draw(sheet)
    meadow = m.ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/entity/bee/meadow/bee.png"
    columns = [(NAMES[s], out_root / s) for s in order] + [("Meadow Bee (approved)", meadow.parent)]
    if m.VANILLA.exists():
        columns.append(("vanilla bee", None))
    rows = [("front", 28, -14), ("side", 90, 0), ("back", 200, -14)]
    for ci, (label, folder) in enumerate(columns):
        tex = m.VANILLA if folder is None else folder / "bee.png"
        x = ci * W
        d.text((x + 8, 4), label, fill=(255, 255, 255, 255))
        for ri, (_, yaw, pitch) in enumerate(rows):
            sheet.alpha_composite(tile(geo, tex, size=(W - 10, H - 20), yaw=yaw, pitch=pitch, scale=12),
                                  (x, 18 + ri * H))
    y = 18 + 3 * H
    d.text((8, y + 2), "Angry and carrying nectar (top), and a few blocks away in game, shown 3x (bottom)",
           fill=(255, 255, 255, 255))
    for ci, (label, folder) in enumerate(columns):
        if folder is None:
            continue
        x = ci * W
        a = tile(geo, folder / "bee_angry.png", size=(110, 90), scale=6)
        n = tile(geo, folder / "bee_nectar.png", size=(110, 90), scale=6)
        sheet.alpha_composite(a, (x, y + 16)); sheet.alpha_composite(n, (x + 110, y + 16))
    y += 110
    for ci, (label, folder) in enumerate(columns):
        tex = m.VANILLA if folder is None else folder / "bee.png"
        im = tile(geo, tex, size=(60, 44), scale=2.2)
        sheet.alpha_composite(im.resize((180, 132), Image.NEAREST), (ci * W + 20, y))
    m.PREVIEW.mkdir(parents=True, exist_ok=True)
    out = m.PREVIEW / f"batch1_bees_{tag}.png"
    sheet.save(out)
    return out


def glow_preview(out_root, tag="v1"):
    geo = m.bee_geo()
    folder = out_root / "glow"
    layer = glow_layer("glow")
    layer.save(folder / "bee_glow.png")
    dark = night(folder / "bee.png", layer, Path("/tmp/glow_night.png"))
    plain = night(folder / "bee.png", Image.new("RGBA", (64, 64)), Path("/tmp/glow_night_plain.png"))
    W, H = 300, 260
    sheet = Image.new("RGBA", (W * 3, H + 30), (139, 139, 139, 255))
    d = ImageDraw.Draw(sheet)
    night_bg = Image.new("RGBA", (W, H), (18, 22, 38, 255))
    sheet.alpha_composite(night_bg, (W, 30)); sheet.alpha_composite(night_bg, (2 * W, 30))
    for i, (label, tex) in enumerate([("Daylight: aqua trim on the wings", folder / "bee.png"),
                                      ("Night, with the soft glow", dark),
                                      ("Night, without it (to compare)", plain)]):
        d.text((i * W + 8, 8), label, fill=(255, 255, 255, 255))
        sheet.alpha_composite(tile(geo, tex, size=(W, H), scale=15), (i * W, 30))
    out = m.PREVIEW / f"glow_bee_glow_{tag}.png"
    sheet.save(out)
    return out


if __name__ == "__main__":
    root = MOD_TEX if "--write" in sys.argv else SCRATCH
    for s in SPECIES:
        write_species(s, root)
    if "--batch2" in sys.argv:
        print(preview(root, "batch2_v3", ["grave", "cinder", "ember", "echo", "gale", "glow", "thunder"]))
        sys.exit()
    print(preview(root, "v3"))
    print(glow_preview(root))

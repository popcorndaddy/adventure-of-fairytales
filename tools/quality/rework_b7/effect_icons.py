"""Effect icons for the tonics' extras (Mystical Bees rework batch 7), each a vanilla mob_effect icon recoloured (owner:
"take that texture and recolour it"), chosen for what the effect does:

- Gale (Storm: Paragliders stamina lasts longer): Slow Falling's feather, in storm blues.
- Kindling (Ember: your hits set mobs alight): Strength's sword, its blade ember-hot.
- Shared Bloom (Mossbloom: Regeneration for players and pets near you): Health Boost's two hearts, rose with moss-green edges.
- Echo Sense (Echo: caves show through the rock): Conduit Power's eye in its ring, in sculk teal.
- Steadfast (Grove: no knockback): Resistance's shield, in oak bark with a moss rim.
- Haunting (Wraith: hostile mobs glow): Glowing's framed face, in wraith violet.
- Lucid (Echo Pollen Porridge: no Darkness): Night Vision's eye, in sculk teal.
- a Dragonward per dragon (its breath can't hurt you): Fire Resistance's shield and flame, the shield in the dragon's
  scales and the flame in its breath.

    python3 effect_icons.py MOB_EFFECT_DIR            # preview
    python3 effect_icons.py MOB_EFFECT_DIR --write    # into the mod
"""
import sys
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw

SRC = Path(sys.argv[1])
ROOT = Path(__file__).resolve().parents[3]
OUT = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/mob_effect"

def H(h): return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))

def lum(a): return a[..., 0] * .299 + a[..., 1] * .587 + a[..., 2] * .114

def remap(img, ramp, mask=None):
    """Every pixel (or those in mask) to the ramp, darkest to lightest, by its brightness."""
    a = np.asarray(img.convert("RGBA"), np.float32).copy()
    sel = (a[..., 3] > 0) if mask is None else (mask & (a[..., 3] > 0))
    L = lum(a); lo, hi = L[sel].min(), L[sel].max()
    t = np.clip((L - lo) / max(1, hi - lo), 0, .999); idx = (t * len(ramp)).astype(int)
    r = np.array([H(c) for c in ramp], np.float32)
    a[..., :3][sel] = r[idx[sel]]
    return Image.fromarray(a.astype(np.uint8))

def hue_mask(img, test):
    a = np.asarray(img.convert("RGBA"), np.float32)
    return test(a[..., 0], a[..., 1], a[..., 2])

src = lambda n: Image.open(SRC / f"{n}.png").convert("RGBA")
STORM = ["#16355a", "#2a5f8f", "#4f93c6", "#86c4ec", "#c4e8fb", "#f2fbff"]
EMBER_BLADE = ["#5a1608", "#9c2c0c", "#e0601c", "#f7a030", "#ffd46a", "#fff4c0"]
MOSS = ["#1d3b12", "#3a6a22", "#b2335c", "#e05a86", "#f59cbc", "#ffe0ec"]   # moss-green edges round rose hearts
SCULK = ["#041d22", "#0a3a42", "#0f5d68", "#2aa7ad", "#7cf2ec", "#d8fffb"]
BARK = ["#2a1c0e", "#4a3220", "#6e4c2e", "#8f6a42", "#b08a58", "#d2b07a"]
WRAITH = ["#1c1030", "#3a2462", "#6a4aa8", "#9a7ce0", "#cdb8ff", "#f2ecff"]
DRAGON = {   # shield (the dragon's scales), flame (its breath)
    "fire": (["#3a0c0a", "#721d1a", "#962a24", "#b83a31", "#d8564a", "#f08a7a"], ["#7a1610", "#c8321e", "#f07a2a", "#ffb347", "#ffe08a", "#fff6d0"]),
    "ice": (["#0e1d36", "#1b3159", "#2a4a82", "#3a64a8", "#4f80c8", "#8fb8ee"], ["#2a4a82", "#4f80c8", "#9ec8ef", "#cfe8fb", "#f2fbff", "#ffffff"]),
    "lightning": (["#1e1032", "#311d50", "#4b2e76", "#643f99", "#7d52b6", "#a888dc"], ["#3b2266", "#643f99", "#b088ee", "#d4b8ff", "#f4ecff", "#ffffff"]),
    "dune": (["#4a3418", "#7a5c30", "#a07c44", "#c29c5c", "#d8b878", "#efdcae"], ["#6a3018", "#a24b2c", "#c0603a", "#d29a34", "#f0c45a", "#fff1c8"]),
    "astral": (["#05081a", "#0b102b", "#111a40", "#192556", "#22316e", "#3e5296"], ["#2e1f5e", "#553a9c", "#8a68d8", "#b49cf0", "#e8e0ff", "#ffffff"]),
    "thorn": (["#0e1d0a", "#182e10", "#264618", "#355d20", "#46752a", "#6c9a48"], ["#47341c", "#6a4f2c", "#626a24", "#a9b14c", "#c9cf6a", "#e6f2b4"]),
    "umbral": (["#050408", "#0d0c12", "#16151d", "#201f29", "#2b2a36", "#4a4860"], ["#201f29", "#43414f", "#6e6c80", "#8c84a8", "#c8bcf2", "#f0ecff"]),
}

def icons():
    out = {}
    out["gale"] = remap(src("slow_falling"), STORM)
    s = src("strength")
    blade = hue_mask(s, lambda r, g, b: (abs(r - g) < 30) & (abs(g - b) < 30) & (r > 90))   # the grey steel
    out["kindling"] = remap(s, EMBER_BLADE, blade)
    out["shared_bloom"] = remap(src("health_boost"), MOSS)
    out["echo_sense"] = remap(src("conduit_power"), SCULK)
    out["steadfast"] = remap(src("resistance"), BARK)
    out["haunting"] = remap(src("glowing"), WRAITH)
    out["lucid"] = remap(src("night_vision"), SCULK)   # Echo Pollen Porridge: Night Vision's eye in sculk teal
    fr = src("fire_resistance")
    flame = hue_mask(fr, lambda r, g, b: (r > g + 40) & (r > 150))   # the orange flame, not the grey-red shield
    for k, (shield, breath) in DRAGON.items():
        im = remap(fr, shield, ~flame)
        out[f"{k}_dragonward"] = remap(im, breath, flame)
    return out

if __name__ == "__main__":
    ic = icons()
    if "--write" in sys.argv:
        OUT.mkdir(parents=True, exist_ok=True)
        for n, im in ic.items(): im.save(OUT / f"{n}.png")
        print("written", len(ic))
    S = 5; names = list(ic)
    sheet = Image.new("RGBA", (len(names) * (18 * S + 16) + 16, 18 * S + 46), (60, 60, 60, 255)); d = ImageDraw.Draw(sheet)
    for i, n in enumerate(names):
        x = 16 + i * (18 * S + 16)
        sheet.alpha_composite(ic[n].resize((18 * S, 18 * S), Image.NEAREST), (x, 30)); d.text((x, 8), n.replace("_dragonward", " ward")[:13], fill=(255, 255, 255, 255))
    sheet.save("/tmp/dr/effects_b7.png"); print("/tmp/dr/effects_b7.png")

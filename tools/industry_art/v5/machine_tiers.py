"""Tier trims for the Hearth Smelter and Mechanical Press: the brass trim and bands recoloured, ramp step for ramp step,
into the tier's metal (iron, emberbrass, moonsilver), so each tier reads at a glance like the crates do."""
import sys; sys.path.insert(0, ".")
from PIL import Image
import machines
from pal import RAMPS

TIER_RAMP = {"iron": "iron", "emberbrass": "ebrass", "moonsilver": "moon"}

def recolour(im, ramp):
    src = {c: i for i, c in enumerate(RAMPS["brass"])}
    o = im.copy(); px = o.load()
    for y in range(o.height):
        for x in range(o.width):
            r, g, b, a = px[x, y]
            if a and (r, g, b) in src: px[x, y] = RAMPS[ramp][src[(r, g, b)]] + (a,)
    return o

def textures():
    base = {"brass": machines.TEX["brass"], "band": machines.TEX["band"]}
    out = {}
    for tier, ramp in TIER_RAMP.items():
        out[f"machine_brass_{tier}"] = recolour(base["brass"], ramp)
        out[f"machine_brass_band_{tier}"] = recolour(base["band"], ramp)
    return out

def preview(path):
    base = {k: machines.TEX[k] for k in ("brass", "band")}
    shots = []
    for tier in [None] + list(TIER_RAMP):
        if tier:
            machines.TEX["brass"] = recolour(base["brass"], TIER_RAMP[tier]); machines.TEX["band"] = recolour(base["band"], TIER_RAMP[tier])
        shots.append((machines.render(machines.smelter(True)), machines.render(machines.press(9, "raw", None) if False else machines.press(0, "flat", None))))
        machines.TEX.update(base)
    w, h = shots[0][0].width, shots[0][0].height
    out = Image.new("RGBA", (w * 4, h * 2), (44, 44, 52, 255))
    for i, (s, p) in enumerate(shots):
        out.alpha_composite(s, (i * w, 0)); out.alpha_composite(p, (i * w, h))
    out.save(path)

if __name__ == "__main__":
    preview("/tmp/machine_tiers.png")

"""Preview of the Hive Altar's upgrade, drawn from the game's own script (HiveAltarForming, through
tools/bench/javatest/forming_dump.sh), with the approved Hive Altar models (hive_altar_art.py). Mystical Agriculture's
altar and pedestals are stand-ins in its colours (smooth stone, a red runner, gold), since its textures are not in this
cloud copy. Usage: python3 upgrade_preview.py VANILLA_TEXTURES OUT_DIR"""
import json, math, os, subprocess, sys
import numpy as np
from PIL import Image, ImageDraw

V, OUT = sys.argv[1], sys.argv[2]
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.join(HERE, "..", "..", "..")
sys.argv = [sys.argv[0], V, OUT]
import hive_altar_art as A   # noqa: E402  (writes the approved models into OUT/models)
Z = A.Z
MB = A.MB
ITEMTEX = os.path.join(ROOT, "mysticalbees-mod/res/assets/mysticalbees/textures/item")

A.model("ma_altar", [A.el([0, 0, 0], [16, 4, 16], "s"), A.el([2, 4, 2], [14, 10, 14], "s"), A.el([1, 10, 1], [15, 12, 15], "g"),
                     A.el([3, 12, 0.5], [13, 12.5, 15.5], "r")], {"s": "minecraft:block/smooth_stone", "g": "minecraft:block/gold_block", "r": "minecraft:block/red_wool"})
A.model("ma_pedestal", [A.el([3, 0, 3], [13, 2, 13], "s"), A.el([5, 2, 5], [11, 11, 11], "s"), A.el([4, 11, 4], [12, 12, 12], "g"),
                        A.el([3, 12, 3], [13, 13, 13], "s")], {"s": "minecraft:block/smooth_stone", "g": "minecraft:block/gold_block"})

def frames():
    out = subprocess.run(["sh", os.path.join(ROOT, "tools/bench/javatest/forming_dump.sh")], capture_output=True, text=True, check=True).stdout
    return [json.loads(l) for l in out.splitlines() if l.startswith("{")]

ICON = {}
def icon(name):
    if name not in ICON:
        f = {"wax": os.path.join(ITEMTEX, "ancient_wax.png"), "core": os.path.join(ITEMTEX, "hive_altar_core.png"),
             "comb": os.path.join(V, "block", "honeycomb_block.png")}.get(name)
        if f: ICON[name] = Image.open(f).convert("RGBA").crop((0, 0, 16, 16))
        else:   # Imperium Essence stand-in: an orange essence drop
            im = Image.new("RGBA", (16, 16)); d = ImageDraw.Draw(im); d.ellipse([3, 4, 13, 14], fill=(236, 140, 40, 255)); d.ellipse([5, 6, 8, 9], fill=(255, 214, 140, 255))
            ICON[name] = im
    return ICON[name]

ITEMS = ["imp", "wax", "imp", "comb", "imp", "wax", "imp", "comb"]   # round the ring: Imperium on the four sides, wax and comb between

def render(fr, ground_only=False):
    S = Z.Scene({"minecraft": V, "mysticalbees": A.MBTEX}, scale=6.4, size=(860, 640), centre=(8, 14, 8), yaw=24, pitch=32)
    def put(name, bx, by, bz, h=1.0):
        mv = Z.chain(lambda p, h=h: (p[0], p[1] * h, p[2]), Z.shift(bx * 16, by * 16, bz * 16))
        S.model(os.path.join(MB, name + ".json"), MB, move=mv)
    for x in range(-4, 5):
        for z in range(-4, 5): put("grass", x, -1, z)
    if ground_only: return S
    hive, h = fr["altar"]; put("hive_altar" if hive else "ma_altar", 0, 0, 0, h)
    for i, (dx, dz) in enumerate(A.PEDS_RING):
        hv, hh = fr["peds"][i]; put("hive_pedestal" if hv else "ma_pedestal", dx, 0, dz, hh)
    return S

def draw(fr):
    S = render(fr); G = render(fr, True)
    full, ground = S.image((150, 182, 220)).convert("RGBA"), G.image((150, 182, 220)).convert("RGBA")
    objects = np.any(np.abs(np.asarray(full, np.int16) - np.asarray(ground, np.int16)) > 2, axis=-1)
    P = lambda x, y, z: S.proj((x * 16, y * 16, z * 16))
    floor = Image.new("RGBA", full.size, (0, 0, 0, 0)); fd = ImageDraw.Draw(floor)
    for (x, z, s, a) in fr["hexes"]:                       # the glowing hex lines on the ground, under the blocks
        pts = [P(x + s * math.cos(math.radians(60 * k)), 0.01, z + s * math.sin(math.radians(60 * k)))[:2] for k in range(7)]
        fd.polygon(pts[:6], fill=(255, 190, 60, int(60 * a))); fd.line(pts, fill=(255, 206, 80, int(240 * a)), width=2)
    ground.alpha_composite(floor)
    im = Image.fromarray(np.where(objects[..., None], np.asarray(full), np.asarray(ground)).astype(np.uint8))
    over = Image.new("RGBA", im.size, (0, 0, 0, 0)); d = ImageDraw.Draw(over)
    for i, (dx, dz) in enumerate(A.PEDS_RING):              # the items, floating over the dishes
        lift, sc = fr["items"][i]
        if sc <= 0.02: continue
        top = 1.15 if not fr["peds"][i][0] else 1.2
        x, y, _ = P(dx + .5, top + 0.15 + lift, dz + .5); w = int(30 * sc)
        if w >= 2: over.alpha_composite(icon(ITEMS[i]).resize((w, w), Image.NEAREST), (int(x - w / 2), int(y - w / 2)))
    for (x, y, z, s) in fr["motes"]:                       # pollen streaming into the Core
        px, py, _ = P(x, y, z); r = max(1, s * 30); d.ellipse([px - r, py - r, px + r, py + r], fill=(255, 214, 80, 230))
    cy, yaw, cs, glow = fr["core"]
    if cs > 0.02:                                          # the Core, with its glow
        x, y, _ = P(.5, cy, .5); r = 18 + 22 * glow
        d.ellipse([x - r, y - r, x + r, y + r], fill=(255, 210, 90, int(60 + 80 * glow)))
        w = int(34 * cs * abs(math.cos(math.radians(yaw))) + 4)
        over.alpha_composite(icon("core").resize((max(2, w), int(34 * cs) or 1), Image.NEAREST), (int(x - w / 2), int(y - 17 * cs)))
    for (x, y, z, yw, s) in sorted(fr["bees"], key=lambda b: -(b[0] + b[2])):   # the bees: a body in yellow and brown, wings
        px, py, _ = P(x, y, z); w, hh = 10 * s, 7 * s
        d.ellipse([px - w, py - hh, px + w, py + hh], fill=(236, 186, 40, 255)); d.rectangle([px - w * .2, py - hh, px + w * .2, py + hh], fill=(70, 44, 20, 255))
        d.ellipse([px - w * .6, py - hh * 2.2, px + w * .2, py - hh * .6], fill=(230, 240, 255, 170))
    pr, pa = fr["pulse"]
    if pa > 0:                                             # the one pulse, rushing out over the ground
        pts = [P(.5 + pr * math.cos(math.radians(a)), 0.05, .5 + pr * math.sin(math.radians(a)))[:2] for a in range(0, 361, 6)]
        d.line(pts, fill=(255, 232, 150, int(255 * pa)), width=5)
    im.alpha_composite(over)
    t = fr["t"]
    beat = ("anticipation" if t < 20 else "the items dissolve into pollen, the bees gather" if t < 70 else "the hex lines etch out" if t < 100
            else "the pedestals reshape in turn" if t < 130 else "the Core sinks in, the pulse" if t < 140 else "the bees settle and go into the hive")
    ImageDraw.Draw(im).text((10, 8), f"Hive Altar upgrade   tick {int(t):3d}   {beat}", fill=(20, 20, 20, 255))
    return im

A.PEDS_RING = [(3, 0), (2, 2), (0, 3), (-2, 2), (-3, 0), (-2, -2), (0, -3), (2, -2)]
if __name__ == "__main__":
    frs = frames(); gif, sheet = [], []
    for fr in frs:
        t = int(round(fr["t"]))
        if t % 2: continue
        im = draw(fr); gif.append(im.convert("RGB").resize((570, 424), Image.LANCZOS).quantize(128, method=Image.MEDIANCUT, dither=Image.Dither.NONE))
        if t % 10 == 0: sheet.append(im)
    gif[0].save(os.path.join(OUT, "upgrade.gif"), save_all=True, append_images=gif[1:], duration=100, loop=0, optimize=True)
    cols, w, h = 4, 430, 320
    cs = Image.new("RGB", (cols * w, math.ceil(len(sheet) / cols) * h), (18, 20, 30))
    for i, fr in enumerate(sheet): cs.paste(fr.convert("RGB").resize((w, h), Image.LANCZOS), ((i % cols) * w, (i // cols) * h))
    cs.save(os.path.join(OUT, "upgrade_sheet.png")); print("ok")

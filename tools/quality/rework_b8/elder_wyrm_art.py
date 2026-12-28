"""The Elder Wyrm (rework batch 8, owner 27 Dec): a rare Dragon Bee of any kind wearing a tiny gold crown, set
between its two horns. One crown for all seven Dragon Bees (textures/entity/bee/elder_wyrm_crown.png): a band in
vanilla gold block's own colours, lit from above like the horns, with five points (the front middle one taller) and a
ruby on the front of the band.

The crown sits on the head's top (y -4 is the body's top in Productive Bees' frame), x -2 to 2 so it clears the horns
(at x -3.5 and 2.5), z -4.5 to -1.5 over the head's front half where the horns are.

    python3 elder_wyrm_art.py <vanilla tex dir>            # preview: /tmp/dr/elder_wyrm.png
    python3 elder_wyrm_art.py <vanilla tex dir> --write    # writes the crown texture
"""
import sys
from pathlib import Path
from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent)); sys.path.insert(0, str(HERE.parent / "rework_b6"))
import easter_egg_art as e  # noqa: E402
import meadow_bee_art as m  # noqa: E402
import species_bee_art as s  # noqa: E402
import dragon_bee_art as dg  # noqa: E402

ROOT = HERE.parents[2]
OUT = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/entity/bee/elder_wyrm_crown.png"
V = 40   # below the Dragon Bee parts (v 28), so the preview can lay both on one sheet

def gold(tex):
    cs = sorted({p[:3] for p in Image.open(Path(tex) / "block/gold_block.png").convert("RGBA").getdata() if p[3]}, key=sum)
    hx = lambda c: "#%02x%02x%02x" % c
    return hx(cs[-2]), hx(cs[len(cs) // 2]), hx(cs[len(cs) // 6])

def parts(tex):
    light, mid, dark = gold(tex)
    keys = {"5": light, "6": mid, "7": dark, "8": "#c0313f", "9": "#ef7a7a"}
    for k, v in keys.items(): e.PAL[chr(0xE300 + ord(k))] = v
    L, M, D, R, r = (chr(0xE300 + ord(c)) for c in "56789")
    band = dg.shaded(4, 1, 3, L, M, D)
    band["north"] = [[M, r, R, M]]                 # the ruby, catching the light on its left
    out = [(-2.0, -5.0, -4.5, 4, 1, 3, 0, V, band)]
    u = 14
    for x, y, z in ((-2.0, -6.0, -4.5), (-0.5, -6.3, -4.5), (1.0, -6.0, -4.5), (-2.0, -6.0, -2.5), (1.0, -6.0, -2.5)):
        out.append((x, y, z, 1, 1, 1, u, V, dg.shaded(1, 1, 1, L, M, D))); u += 4
    return out

def java(ps):
    rows = ",\n".join("            {%sF, %sF, %sF, %s.0F, %s.0F, %s.0F, %s.0F, %s.0F}" % (x, y, z, w, h, d, u, v)
                      for x, y, z, w, h, d, u, v, _ in ps)
    return "    static final float[][] ELDER_WYRM = {\n" + rows + "\n    };"

if __name__ == "__main__":
    tex = sys.argv[1]
    ps = parts(tex)
    crown = e.texture(ps)
    W, H = 260, 210
    picks = ("fire_dragon", "astral_dragon", "thorn_dragon")
    sheet = Image.new("RGBA", (W * len(picks), 30 + H * 2 + 140), (139, 139, 139, 255)); d = ImageDraw.Draw(sheet)
    for i, sp in enumerate(picks):
        dg.install(sp); s.write_species(sp, s.SCRATCH)
        acc = e.texture(dg.parts(sp)); acc.alpha_composite(crown)
        t = e.combined(s.SCRATCH / sp / "bee.png", acc, Path(f"/tmp/elder_{sp}.png"))
        gp = e.geo(dg.parts(sp) + ps)
        d.text((i * W + 8, 8), dg.DRAGONS[sp][2] + ", Elder Wyrm", fill=(255, 255, 255, 255))
        for j, (yaw, pitch) in enumerate(((28, -14), (200, -28))):
            sheet.alpha_composite(m.geo_render.render(gp, t, size=(W, H - 10), yaw=yaw, pitch=pitch, scale=12, center=(0, 5)), (i * W, 26 + j * H))
        small = m.geo_render.render(gp, t, size=(60, 50), yaw=28, pitch=-14, scale=2.2, center=(0, 5))
        sheet.alpha_composite(small.resize((150, 125), Image.NEAREST), (i * W + 55, 26 + 2 * H + 6))
    Path("/tmp/dr").mkdir(exist_ok=True); sheet.save("/tmp/dr/elder_wyrm.png")
    print(java(ps))
    if "--write" in sys.argv:
        OUT.parent.mkdir(parents=True, exist_ok=True); crown.save(OUT); print("wrote", OUT.name)

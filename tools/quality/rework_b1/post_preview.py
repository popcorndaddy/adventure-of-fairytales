"""Preview of the three-armed Garden Post (rework batch 1) with a charm on each hook.
    python3 tools/quality/rework_b1/post_preview.py MOD_ITEM_TEXTURES OUT.png
"""
import importlib.util, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location("gp", os.path.join(HERE, "..", "garden_post.py"))
gp = importlib.util.module_from_spec(spec); spec.loader.exec_module(gp)

CY = 2 + 4.5 / 16   # the charm's top edge, just over the hook
HOOKS = {"growth": ((0.5, CY, 0.5 / 16), (1, 0, 0)),          # front arm (north in the model): charm faces along z
         "thriving": ((15.5 / 16, CY, 0.5), (0, 0, 1)),       # east arm
         "harvest": ((0.5 / 16, CY, 0.5), (0, 0, -1))}        # west arm

def charm_quad(img, centre, axis, size=0.625):
    c, u = np.array(centre), np.array(axis, float)
    pts = [c - u * size / 2, c + u * size / 2, c - u * size / 2 - np.array([0, size, 0])]
    face = "south" if axis[0] else "east"
    return [(pts, [0, 0, 16, 16], face, np.asarray(img.convert("RGBA")))]

def view(M, charms, yaw, pitch):
    tex = np.asarray(gp.post_texture())
    q = gp.model_quads(gp.MODELS["bottom"], tex, 0) + gp.model_quads(gp.MODELS["middle"], tex, 1) + gp.model_quads(gp.MODELS["top"], tex, 2)
    for slot, name in charms.items():
        centre, axis = HOOKS[slot]
        q += charm_quad(Image.open(os.path.join(M, name + ".png")), centre, axis)
    return gp.render(q, tex, yaw=yaw, pitch=pitch, scale=9, size=(340, 560), oy=520)

if __name__ == "__main__":
    M, out = sys.argv[1], sys.argv[2]
    try: font = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 18)
    except Exception: font = ImageFont.load_default()
    sets = [{"growth": "honeycomb_wreath", "thriving": "bloom_bundle", "harvest": "imperium_charm"},
            {"growth": "orchard_charm", "thriving": "greater_bloom_bundle", "harvest": "rich_soil_charm"}]
    views = [view(M, sets[0], 150, 20), view(M, sets[0], 205, 25), view(M, sets[1], 120, 18), view(M, {"growth": "season_charm"}, 160, 20)]
    big = Image.new("RGBA", (16 + 356 * len(views), 640), (48, 48, 52, 255)); d = ImageDraw.Draw(big)
    d.text((16, 10), "Garden Post with three hooks: growth on the front arm, Thriving and harvest on the side arms", fill=(235, 235, 235), font=font)
    labels = ["Wreath, Bundle, Imperium Charm", "from the other side", "Orchard, Greater Bundle, Rich Soil", "one charm on its own"]
    for i, im in enumerate(views):
        x = 16 + i * 356
        d.rectangle([x, 44, x + 339, 44 + 559], fill=(139, 139, 139)); big.alpha_composite(im, (x, 44))
        d.text((x, 610), labels[i], fill=(220, 220, 220), font=font)
    big.save(out)

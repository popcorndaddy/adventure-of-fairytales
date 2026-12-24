"""3D look at the Nectar Still model (still_art.py) with industry_art/v6/blockview.py: honey in the glass head and
a brewing (green) one, beside vanilla's brewing stand and cauldron for size."""
import json, sys
from pathlib import Path
from PIL import Image, ImageDraw
ROOT = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(ROOT / "tools/industry_art/v6"))
import blockview as bv

def parts(model, texdir, liquid):
    K = 4   # textures upscaled so half-pixel parts still crop
    texs = {k: Image.open(f"{texdir}/{Path(v).name}.png").convert("RGBA").resize((64, 64), Image.NEAREST) for k, v in model["textures"].items() if k != "particle"}
    out = []
    for e in model["elements"]:
        (x0, y0, z0), (x1, y1, z1) = e["from"], e["to"]
        f = {}
        for face, key in (("front", "north"), ("side", "east"), ("up", "up"), ("down", "down")):
            if key not in e["faces"]: continue
            t = texs[e["faces"][key]["texture"][1:]]
            uv = {"north": (16 - x1, 16 - y1, 16 - x0, 16 - y0), "east": (16 - z1, 16 - y1, 16 - z0, 16 - y0),
                  "up": (x0, z0, x1, z1), "down": (x0, z0, x1, z1)}[key]
            f[face] = (t, tuple(int(round(u)) if abs(u - round(u)) < 1e-6 else u for u in uv))
        out.append(((x0, y0, 16 - z1), (x1, y1, 16 - z0), {k: (t, tuple(int(round(u * K)) for u in uv)) for k, (t, uv) in f.items()}, None))
    if liquid:
        col = Image.new("RGBA", (64, 64), liquid + (220,))
        top = 10.2 + 4.4 * 0.7
        out.insert(0, ((4.5, 10.2, 4.5), (11.5, top, 11.5), {k: (col, (0, 0, 28, 16)) for k in ("front", "side", "up")}, None))
    return out

if __name__ == "__main__":
    model = json.loads(Path("/tmp/still_tex/model.json").read_text())
    views = [bv.render(parts(model, "/tmp/still_tex", c), s=14) for c in ((232, 163, 58), (124, 194, 67))]
    sheet = Image.new("RGBA", (views[0].width * 2 + 20, views[0].height + 30), (110, 140, 100, 255))
    d = ImageDraw.Draw(sheet)
    for i, v in enumerate(views):
        sheet.alpha_composite(v, (i * (v.width + 20), 30))
    d.text((10, 8), "Nectar Still: honey in, and brewing a Growth tonic (the liquid glows and rolls in game)", fill=(255, 255, 255, 255))
    sheet.save("/tmp/still_view.png"); print("/tmp/still_view.png")

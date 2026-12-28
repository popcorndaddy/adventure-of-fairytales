"""Preview of the six filler bees as Productive Bees draws a configurable bee: its default bee (bee.png: eyes, legs,
stinger, wings) with primary.png tinted the body colour and abdomen.png tinted the stripe colour.
    python3 filler_preview.py <dir with Productive Bees' base/default bee.png, primary.png, abdomen.png> <out.png>"""
import sys
from pathlib import Path
from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent)); sys.path.insert(0, str(HERE))
import easter_egg_art as e  # noqa: E402
import meadow_bee_art as m  # noqa: E402
import filler_bees as fb  # noqa: E402

def tint(img, hexc):
    r, g, b = (int(hexc[i:i + 2], 16) for i in (1, 3, 5))
    px = img.convert("RGBA"); out = Image.new("RGBA", px.size)
    for y in range(px.height):
        for x in range(px.width):
            pr, pg, pb, a = px.getpixel((x, y))
            if a: out.putpixel((x, y), (pr * r // 255, pg * g // 255, pb * b // 255, a))
    return out

base = Path(sys.argv[1])
W, H = 230, 200
sheet = Image.new("RGBA", (W * 6, H + 30), (139, 139, 139, 255)); d = ImageDraw.Draw(sheet)
gp = e.geo([])
for i, (name, spec) in enumerate(fb.FILLERS.items()):
    body, stripes, _ = spec[1]
    t = Image.open(base / "bee.png").convert("RGBA")
    t.alpha_composite(tint(Image.open(base / "primary.png"), body))
    t.alpha_composite(tint(Image.open(base / "abdomen.png"), stripes))
    tp = Path(f"/tmp/filler_{name}.png"); t.save(tp)
    sheet.alpha_composite(m.geo_render.render(gp, tp, size=(W, H - 10), yaw=28, pitch=-14, scale=11, center=(0, 5)), (i * W, 26))
    d.text((i * W + 8, 8), spec[5], fill=(255, 255, 255, 255))
sheet.save(sys.argv[2])

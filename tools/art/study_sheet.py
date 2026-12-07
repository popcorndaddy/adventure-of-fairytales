import sys, os
from PIL import Image, ImageDraw, ImageFont
F = ImageFont.load_default()
def sheet(paths, out, z=6, cols=8):
    cell = 16 * z + 16
    rows = (len(paths) + cols - 1) // cols
    im = Image.new("RGBA", (cols * cell, rows * (cell + 14)), (139, 139, 139, 255))
    d = ImageDraw.Draw(im)
    for i, p in enumerate(paths):
        if not os.path.exists(p): print("missing", p); continue
        t = Image.open(p).convert("RGBA")
        if t.height > t.width: t = t.crop((0, 0, t.width, t.width))
        t = t.resize((16 * z, 16 * z), Image.NEAREST)
        x, y = (i % cols) * cell + 8, (i // cols) * (cell + 14) + 4
        im.alpha_composite(t, (x, y))
        d.text((x, y + 16 * z + 1), os.path.basename(p)[:-4][:18], fill=(0, 0, 0), font=F)
    im.save(out)

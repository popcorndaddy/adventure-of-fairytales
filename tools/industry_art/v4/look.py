"""Contact sheet: each sprite at 1x (true size, on grass-ish and dark bg) and zoomed 8x on a checker."""
from PIL import Image, ImageDraw, ImageFont
def sheet(items, path, z=8, cols=6):
    cell = 16 * z + 40
    rows = (len(items) + cols - 1) // cols
    out = Image.new("RGBA", (cols * cell, rows * (cell + 24)), (46, 46, 52, 255))
    d = ImageDraw.Draw(out)
    for i, (name, im) in enumerate(items):
        x, y = (i % cols) * cell, (i // cols) * (cell + 24)
        chk = Image.new("RGBA", (16 * z, 16 * z), (139, 139, 139, 255))
        cd = ImageDraw.Draw(chk)
        for a in range(16):
            for b in range(16):
                if (a + b) % 2: cd.rectangle([a * z, b * z, a * z + z - 1, b * z + z - 1], fill=(198, 198, 198, 255))
        chk.alpha_composite(im.resize((16 * z, 16 * z), Image.NEAREST))
        out.alpha_composite(chk, (x + 20, y + 4))
        one = Image.new("RGBA", (36, 36), (139, 139, 139, 255)); one.alpha_composite(im.resize((32, 32), Image.NEAREST), (2, 2))
        out.alpha_composite(one, (x + 20, y + 16 * z + 8 - 36 - 2)) if False else None
        d.text((x + 20, y + 16 * z + 8), name, fill=(230, 230, 230, 255))
    out.save(path)

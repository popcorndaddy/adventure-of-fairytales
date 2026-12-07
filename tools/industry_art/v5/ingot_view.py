import importlib, ingot_grid; importlib.reload(ingot_grid)
from PIL import Image
from pal import C
def draw(grid, ramp, marks=()):
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(grid):
        for x, ch in enumerate(row):
            if ch in "12345678": im.putpixel((x, y), C(ramp, int(ch)))
    for x, y, r, t in marks: im.putpixel((x, y), C(r or ramp, t))
    return im
if __name__ == "__main__":
    V = "/home/claude/refstudy/vanilla/assets/minecraft/textures/item/"
    ims = [draw(ingot_grid.INGOT, "iron"), Image.open(V + "iron_ingot.png").convert("RGBA"), draw(ingot_grid.INGOT, "moon"), draw(ingot_grid.INGOT, "ebrass", ingot_grid.SEAM), Image.open(V + "gold_ingot.png").convert("RGBA")]
    out = Image.new("RGBA", (len(ims) * 110, 150), (139, 139, 139, 255))
    for i, im in enumerate(ims):
        out.alpha_composite(im.resize((96, 96), Image.NEAREST), (i * 110 + 7, 4)); out.alpha_composite(im, (i * 110 + 7, 112)); out.alpha_composite(im.resize((32, 32), Image.NEAREST), (i * 110 + 30, 108))
    out.save("/tmp/ingot_view.png")

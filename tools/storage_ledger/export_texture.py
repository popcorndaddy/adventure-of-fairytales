"""Builds textures/gui/storage_ledger.png from the Book of Creatures sheet: the same open book recoloured to the
ledger's brown leather, the same tab, underline and arrows, and the three tab icons (chest, lessons book, room shape)
exactly as in the approved mock-ups (dev/storage_ledger).

    python3 tools/storage_ledger/export_texture.py
"""
from pathlib import Path
from PIL import Image, ImageDraw

REPO = Path(__file__).resolve().parents[2]
GUI = REPO / "buddies-mod/res/assets/aof_buddies/textures/gui"
src = Image.open(GUI / "book_of_creatures.png").convert("RGBA")
out = Image.new("RGBA", (512, 256), (0, 0, 0, 0))


def brown(im):
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a and g > r and g > b:
                l = (r + g + b) / 3
                px[x, y] = (int(l * 1.45), int(l * 1.0), int(l * 0.68), a)
    return im


out.alpha_composite(brown(src.crop((0, 0, 256, 184))), (0, 0))       # BOOK 0,0,256,184
out.alpha_composite(src.crop((256, 0, 280, 18)), (256, 0))            # TAB 256,0,24,18
out.alpha_composite(src.crop((256, 20, 352, 24)), (256, 20))          # UNDERLINE
out.alpha_composite(src.crop((322, 0, 346, 7)), (322, 0))             # ARROW_PREV/NEXT 322,0 / 334,0
d = ImageDraw.Draw(out)
# ICON_CHESTS 282,0 10x10 ; ICON_LESSONS 294,0 9x10 ; ICON_SHAPE 305,0 10x10 (glyphs as in the mock-ups)
x, y = 282, 0
d.rectangle((x, y + 2, x + 9, y + 9), fill=(140, 92, 44), outline=(70, 44, 22)); d.line((x, y + 5, x + 9, y + 5), fill=(70, 44, 22))
d.rectangle((x + 4, y + 4, x + 5, y + 6), fill=(214, 190, 120))
x = 294
d.rectangle((x, y + 1, x + 8, y + 9), fill=(150, 40, 34), outline=(80, 20, 18)); d.line((x + 2, y + 1, x + 2, y + 9), fill=(80, 20, 18))
d.line((x + 4, y + 4, x + 7, y + 4), fill=(230, 200, 160)); d.line((x + 4, y + 6, x + 7, y + 6), fill=(230, 200, 160))
x, c = 305, (60, 150, 220, 255)
for a, b2 in [((0, 2), (6, 2)), ((6, 2), (6, 5)), ((6, 5), (9, 5)), ((9, 5), (9, 9)), ((0, 9), (9, 9)), ((0, 2), (0, 9))]:
    d.line((x + a[0], y + a[1], x + b2[0], y + b2[1]), fill=c)
# ICON_CHEST_GREY 348,0 (loose chests)
x = 348
d.rectangle((x, y + 2, x + 9, y + 9), fill=(150, 140, 120), outline=(70, 60, 50)); d.line((x, y + 5, x + 9, y + 5), fill=(70, 60, 50))
d.rectangle((x + 4, y + 4, x + 5, y + 6), fill=(214, 200, 170))
out.save(GUI / "storage_ledger.png")
print(GUI / "storage_ledger.png")

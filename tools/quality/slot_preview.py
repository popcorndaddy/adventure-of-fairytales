import sys
from PIL import Image, ImageDraw, ImageFont
# usage: slots.py out.png guiscale label1=file,file,... label2=...
out, gs = sys.argv[1], int(sys.argv[2])
rows = []
for arg in sys.argv[3:]:
    lab, files = arg.split('=', 1); rows.append((lab, files.split(',')))
slot = 18 * gs; pad = 4
font = ImageFont.load_default()
W = 140 + max(len(f) for _, f in rows) * slot + pad * 2
H = len(rows) * (slot + 10) + 10
img = Image.new('RGB', (W, H), (198, 198, 198)); d = ImageDraw.Draw(img)
for r, (lab, files) in enumerate(rows):
    y = 10 + r * (slot + 10)
    d.text((6, y + slot // 2 - 6), lab, fill=(40, 40, 40), font=font)
    for i, f in enumerate(files):
        x = 140 + i * slot
        # vanilla slot: dark top-left edge, white bottom-right, #8b8b8b fill
        d.rectangle([x, y, x + slot - 1, y + slot - 1], fill=(139, 139, 139))
        d.rectangle([x, y, x + slot - 1, y + gs - 1], fill=(55, 55, 55)); d.rectangle([x, y, x + gs - 1, y + slot - 1], fill=(55, 55, 55))
        d.rectangle([x, y + slot - gs, x + slot - 1, y + slot - 1], fill=(255, 255, 255)); d.rectangle([x + slot - gs, y, x + slot - 1, y + slot - 1], fill=(255, 255, 255))
        im = Image.open(f).convert('RGBA'); w, h = im.size
        if h > w: im = im.crop((0, 0, w, w))
        im = im.resize((16 * gs, 16 * gs), Image.NEAREST)
        img.paste(im, (x + gs, y + gs), im)
img.save(out); print(out, img.size)

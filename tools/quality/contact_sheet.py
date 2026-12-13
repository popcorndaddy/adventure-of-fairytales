import sys, os
from PIL import Image, ImageDraw, ImageFont
# usage: sheet.py out.png scale cols file1 file2 ...
out, scale, cols = sys.argv[1], int(sys.argv[2]), int(sys.argv[3])
files = sys.argv[4:]
font = ImageFont.load_default()
tiles = []
for f in files:
    im = Image.open(f).convert('RGBA')
    w, h = im.size
    if h > w and h % w == 0: im = im.crop((0, 0, w, w))  # animated strip: first frame
    tiles.append((os.path.basename(f).replace('.png',''), im))
cw = max(t[1].size[0] for t in tiles) * scale + 16
ch = max(t[1].size[1] for t in tiles) * scale + 30
rows = (len(tiles) + cols - 1) // cols
sheet = Image.new('RGBA', (cols * cw, rows * ch), (198, 198, 198, 255))
d = ImageDraw.Draw(sheet)
for i, (name, im) in enumerate(tiles):
    x, y = (i % cols) * cw, (i // cols) * ch
    d.rectangle([x+4, y+4, x+4+im.size[0]*scale+7, y+4+im.size[1]*scale+7], fill=(139,139,139,255), outline=(55,55,55,255))
    big = im.resize((im.size[0]*scale, im.size[1]*scale), Image.NEAREST)
    sheet.alpha_composite(big, (x+8, y+8))
    d.text((x+6, y+ch-18), name[:int(cw/6)], fill=(20,20,20,255), font=font)
sheet.convert('RGB').save(out)
print(out, sheet.size)

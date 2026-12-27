"""Preview sheet: dragons rendered side by side with labels, on a dusk backdrop (so glow layers read)."""
import sys
from PIL import Image, ImageDraw
from tbl_render import render

def crop(im, pad=12):
    bb = im.getbbox()
    return im.crop((max(0, bb[0] - pad), max(0, bb[1] - pad), min(im.width, bb[2] + pad), min(im.height, bb[3] + pad))) if bb else im

def sheet(model, items, out, yaw=215, pitch=16, cols=2, cell=(620, 300), bg=(54, 62, 78)):
    rows = (len(items) + cols - 1) // cols
    S = Image.new('RGB', (cols * cell[0], rows * (cell[1] + 28)), bg); d = ImageDraw.Draw(S)
    for i, (label, tex, glow) in enumerate(items):
        im = crop(render(model, tex, yaw, pitch, size=(1200, 820), glow_path=glow))
        im.thumbnail((cell[0] - 16, cell[1] - 8))
        x, y = (i % cols) * cell[0], (i // cols) * (cell[1] + 28)
        S.paste(im, (x + (cell[0] - im.width) // 2, y + 28 + (cell[1] - im.height) // 2), im)
        d.text((x + 10, y + 8), label, fill=(240, 240, 240))
    S.save(out)

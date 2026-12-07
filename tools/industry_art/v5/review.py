"""Before/after review in inventory slots with vanilla/Create references (local only: contains reference pixels)."""
from PIL import Image, ImageDraw, ImageFont
import items, ores
V = "/home/claude/refstudy/vanilla/assets/minecraft/textures/"; CR = "/home/claude/refstudy/mods/create-1.20.1-6.0.8/assets/create/textures/item/"
OLD = "/tmp/v4items/"
F = ImageFont.truetype("/home/claude/adventure-of-fairytales/tools/industry_art/fonts/Tiny5.ttf", 16)
FB = ImageFont.truetype("/home/claude/adventure-of-fairytales/tools/industry_art/fonts/Tiny5.ttf", 24)
new = items.all_items()
order = list(new.keys())
def slot(out, x, y, im):
    d = ImageDraw.Draw(out)
    d.rectangle([x, y, x + 53, y + 53], fill=(139, 139, 139)); d.line([x, y, x + 52, y], fill=(55, 55, 55), width=3); d.line([x, y, x, y + 52], fill=(55, 55, 55), width=3)
    d.line([x + 2, y + 53, x + 53, y + 53], fill=(255, 255, 255), width=3); d.line([x + 53, y + 2, x + 53, y + 53], fill=(255, 255, 255), width=3)
    if im: out.alpha_composite(im.resize((48, 48), Image.NEAREST), (x + 3, y + 3))
refs = [V + "item/" + n for n in ("iron_ingot.png", "gold_ingot.png", "raw_iron.png", "raw_gold.png", "gunpowder.png", "glowstone_dust.png")] + [CR + n for n in ("brass_ingot.png", "iron_sheet.png", "brass_sheet.png", "precision_mechanism.png", "electron_tube.png")]
W = 60 * 21 + 200
out = Image.new("RGBA", (W, 520), (198, 198, 198, 255)); d = ImageDraw.Draw(out)
d.text((20, 14), "Before (v4): black outlines, items filling the whole square", font=FB, fill=(64, 64, 64))
for i, k in enumerate(order): slot(out, 20 + i * 60, 50, Image.open(OLD + k + ".png").convert("RGBA"))
d.text((20, 124), "After (v5): outlines in each material's own dark shade, vanilla proportions, hue-shifted shading", font=FB, fill=(64, 64, 64))
for i, k in enumerate(order): slot(out, 20 + i * 60, 160, new[k])
d.text((20, 234), "Reference: vanilla and Create items for comparison (not ours)", font=FB, fill=(64, 64, 64))
for i, p in enumerate(refs): slot(out, 20 + i * 60, 270, Image.open(p).convert("RGBA").crop((0, 0, 16, 16)))
d.text((20, 344), "Ores on real stone and deepslate, next to vanilla gold, redstone and iron ore", font=FB, fill=(64, 64, 64))
tiles = [ores.on(V + "block/stone.png", ores.overlay(ores.EMBER, "ember")), ores.on(V + "block/deepslate.png", ores.overlay(ores.EMBER, "ember")), ores.on(V + "block/stone.png", ores.overlay(ores.MOON, "moon")),
         Image.open(V + "block/gold_ore.png").convert("RGBA"), Image.open(V + "block/deepslate_redstone_ore.png").convert("RGBA"), Image.open(V + "block/iron_ore.png").convert("RGBA")]
for i, t in enumerate(tiles):
    wall = Image.new("RGBA", (48, 48)); [wall.alpha_composite(t, (a * 16, b * 16)) for a in range(3) for b in range(3)]
    out.alpha_composite(wall.resize((144, 144), Image.NEAREST), (20 + i * 160 + (40 if i >= 3 else 0), 375))
out.save("/tmp/v5_review.png")

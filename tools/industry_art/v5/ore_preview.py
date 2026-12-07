"""Local preview on real vanilla stone/deepslate (study copy, never committed), next to vanilla ores."""
from PIL import Image, ImageDraw, ImageFont
import ores
V = "/home/claude/refstudy/vanilla/assets/minecraft/textures/block/"
F = ImageFont.truetype("/home/claude/adventure-of-fairytales/tools/industry_art/fonts/Tiny5.ttf", 16)
tiles = [("Emberstone Ore", ores.on(V + "stone.png", ores.overlay(ores.EMBER, "ember"))),
         ("Deepslate Emberstone", ores.on(V + "deepslate.png", ores.overlay(ores.EMBER, "ember"))),
         ("Moonsilver Ore", ores.on(V + "stone.png", ores.overlay(ores.MOON, "moon"))),
         ("vanilla: Gold Ore", Image.open(V + "gold_ore.png").convert("RGBA")),
         ("vanilla: Deepslate Redstone", Image.open(V + "deepslate_redstone_ore.png").convert("RGBA")),
         ("vanilla: Iron Ore", Image.open(V + "iron_ore.png").convert("RGBA"))]
out = Image.new("RGBA", (len(tiles) * 300, 330), (40, 40, 46, 255)); d = ImageDraw.Draw(out)
for i, (n, t) in enumerate(tiles):
    out.alpha_composite(t.resize((128, 128), Image.NEAREST), (i * 300 + 10, 10))
    wall = Image.new("RGBA", (48, 48)); [wall.alpha_composite(t, (a * 16, b * 16)) for a in range(3) for b in range(3)]
    out.alpha_composite(wall.resize((144, 144), Image.NEAREST), (i * 300 + 146, 10))
    d.text((i * 300 + 10, 170), n, font=F, fill=(230, 230, 230))
out = out.crop((0, 0, out.width, 200)); out.save("/tmp/v5_ores.png")

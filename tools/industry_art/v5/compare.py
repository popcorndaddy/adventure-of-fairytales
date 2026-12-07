"""Side-by-side review: each of our items next to the closest vanilla/Create reference, at 6x and 1x, on Minecraft gray. Local only."""
import sys
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, "."); import importlib, items; importlib.reload(items)
V = "/home/claude/refstudy/vanilla/assets/minecraft/textures/item/"; CR = "/home/claude/refstudy/mods/create-1.20.1-6.0.8/assets/create/textures/item/"
REF = {"raw_emberstone": V + "raw_iron.png", "raw_moonsilver": V + "raw_gold.png", "ember_dust": V + "gunpowder.png", "ember_charge": CR + "electron_tube.png",
 "emberbrass_ingot": CR + "brass_ingot.png", "moonsilver_ingot": V + "iron_ingot.png", "iron_plate": CR + "iron_sheet.png", "emberbrass_plate": CR + "brass_sheet.png",
 "moonsilver_plate": CR + "iron_sheet.png", "emberbrass_gear": CR + "precision_mechanism.png", "moonsilver_spring": V + "chain.png", "moonsilver_wire": V + "string.png",
 "crushing_die": CR + "andesite_alloy.png", "plate_die": CR + "andesite_alloy.png", "gear_die": CR + "andesite_alloy.png", "wire_die": CR + "andesite_alloy.png",
 "upgrade_frame": V + "clock_00.png", "speed_upgrade": V + "compass_00.png", "parallel_upgrade": V + "clock_00.png", "efficiency_upgrade": V + "compass_00.png", "output_upgrade": V + "clock_00.png"}
F = ImageFont.truetype("/home/claude/adventure-of-fairytales/tools/industry_art/fonts/Tiny5.ttf", 16)
its = items.all_items()
Z = 6; cw = 16 * Z * 2 + 60; ch = 16 * Z + 40; cols = 4
out = Image.new("RGBA", (cols * cw, ((len(its) + cols - 1) // cols) * ch), (139, 139, 139, 255)); d = ImageDraw.Draw(out)
for i, (k, im) in enumerate(its.items()):
    x, y = (i % cols) * cw + 10, (i // cols) * ch + 6
    out.alpha_composite(im.resize((16 * Z, 16 * Z), Image.NEAREST), (x, y))
    r = Image.open(REF[k]).convert("RGBA").crop((0, 0, 16, 16))
    out.alpha_composite(r.resize((16 * Z, 16 * Z), Image.NEAREST), (x + 16 * Z + 8, y))
    out.alpha_composite(im, (x + 2 * 16 * Z + 16, y)); out.alpha_composite(r, (x + 2 * 16 * Z + 16, y + 20))
    d.text((x, y + 16 * Z + 4), k, font=F, fill=(40, 40, 40))
out.save("/tmp/v5_compare.png")

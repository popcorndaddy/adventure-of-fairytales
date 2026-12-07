from PIL import Image, ImageDraw, ImageFont
import export, ores
F = ImageFont.truetype("/home/claude/adventure-of-fairytales/tools/industry_art/fonts/Tiny5.ttf", 16)
FB = ImageFont.truetype("/home/claude/adventure-of-fairytales/tools/industry_art/fonts/Tiny5.ttf", 24)
NAMES = {"raw_emberstone": "Raw Emberstone", "raw_moonsilver": "Raw Moonsilver", "ember_dust": "Ember Dust", "ember_charge": "Ember Charge",
 "emberbrass_ingot": "Emberbrass Ingot", "moonsilver_ingot": "Moonsilver Ingot", "iron_plate": "Iron Plate", "emberbrass_plate": "Emberbrass Plate",
 "moonsilver_plate": "Moonsilver Plate", "emberbrass_gear": "Emberbrass Gear", "moonsilver_spring": "Moonsilver Spring", "moonsilver_wire": "Moonsilver Wire",
 "crushing_die": "Crushing Die", "plate_die": "Plate Die", "gear_die": "Gear Die", "wire_die": "Wire Die", "upgrade_frame": "Upgrade Frame",
 "speed_upgrade": "Speed Upgrade", "parallel_upgrade": "Parallel Upgrade", "efficiency_upgrade": "Efficiency Upgrade", "output_upgrade": "Auto-output Upgrade"}
W = 1760
out = Image.new("RGBA", (W, 1500), (46, 46, 52, 255)); d = ImageDraw.Draw(out)
def title(y, t): d.text((40, y), t, font=FB, fill=(236, 214, 150))
# items in vanilla-style slots, 4x (64 px)
title(24, "Items  (16 x 16, shown 4x in inventory slots, plus true size)")
cols, cw, chh = 7, 240, 130
for i, (k, im) in enumerate(export.ITEMS.items()):
    x, y = 40 + (i % cols) * cw, 70 + (i // cols) * chh
    d.rectangle([x, y, x + 75, y + 75], fill=(198, 198, 198)); d.rectangle([x + 4, y + 4, x + 71, y + 71], fill=(139, 139, 139))
    d.line([x + 4, y + 4, x + 71, y + 4], fill=(55, 55, 55), width=3); d.line([x + 4, y + 4, x + 4, y + 71], fill=(55, 55, 55), width=3)
    d.line([x + 4, y + 71, x + 71, y + 71], fill=(255, 255, 255), width=3); d.line([x + 71, y + 4, x + 71, y + 71], fill=(255, 255, 255), width=3)
    out.alpha_composite(im.resize((64, 64), Image.NEAREST), (x + 6, y + 6))
    d.rectangle([x + 88, y + 26, x + 88 + 21, y + 26 + 21], fill=(139, 139, 139)); out.alpha_composite(im, (x + 91, y + 29))
    d.text((x, y + 84), NAMES[k], font=F, fill=(230, 230, 230))
# ores at 8x on stand-in stone
y0 = 70 + 3 * chh + 30
title(y0, "Ores  (drawn as overlays on Minecraft's own stone; the stone here is a stand-in)")
for i, (n, im) in enumerate([("Emberstone Ore", ores.ore(ores.EMBER, "ember")), ("Deepslate Emberstone Ore", ores.ore(ores.EMBER, "ember", True)), ("Moonsilver Ore", ores.ore(ores.MOON, "moon"))]):
    x = 40 + i * 320
    out.alpha_composite(im.resize((128, 128), Image.NEAREST), (x, y0 + 46))
    grid = Image.new("RGBA", (48, 48)); [grid.alpha_composite(im, (a * 16, b * 16)) for a in range(3) for b in range(3)]
    out.alpha_composite(grid.resize((96, 96), Image.NEAREST), (x + 140, y0 + 78))
    d.text((x, y0 + 182), n, font=F, fill=(230, 230, 230))
# machines
y1 = y0 + 230
title(y1, "Machines  (each fits inside one block)")
m = Image.open("/tmp/v4_machines.png").convert("RGBA").crop((0, 150, 1760, 540))
out.alpha_composite(m, (0, y1 + 30))
labels = ["Hearth Smelter (idle)", "Hearth Smelter (burning)", "Mechanical Press (ore on the bed)", "Mechanical Press (pressed to dust)"]
for i, t in enumerate(labels): d.text((60 + i * 440, y1 + 30 + 395), t, font=F, fill=(230, 230, 230))
out = out.crop((0, 0, W, y1 + 30 + 430))
out.save("/home/claude/adventure-of-fairytales/dev/storage_industry_v4.png")
print(out.size)

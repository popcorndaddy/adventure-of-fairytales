"""Writes the v5 textures into industry-mod and builds a repo-safe preview (no reference pixels)."""
import os, glob
from PIL import Image, ImageDraw, ImageFont
import machines, items, ores
ROOT = "/home/claude/adventure-of-fairytales/industry-mod/res/assets/aof_industry/textures"
its = items.all_items()
blocks = {"emberstone_ore_overlay": ores.overlay(ores.EMBER, "ember"), "moonsilver_ore_overlay": ores.overlay(ores.MOON, "moon"),
          "machine_panel": machines.TEX["panel"], "machine_panel_alt": machines.TEX["panel2"], "machine_panel_plain": machines.TEX["panel_plain"],
          "machine_brass_band": machines.TEX["band"], "machine_brass": machines.TEX["brass"], "machine_soot": machines.TEX["dark"],
          "machine_gear": machines.TEX["gear"], "hearth_smelter_front": machines.TEX["front_off"], "hearth_smelter_front_on": machines.TEX["front_on"]}
for f in glob.glob(ROOT + "/item/*.png*") + glob.glob(ROOT + "/block/*.png*"):
    if "sorting_crate" not in f: os.remove(f)          # the crate keeps its approved art
for n, im in its.items(): im.save(f"{ROOT}/item/{n}.png")
for n, im in blocks.items(): im.save(f"{ROOT}/block/{n}.png")
import export_crates; export_crates.run()          # crate tiers, fork, reach (and the Buddies stamp and ink)
F = ImageFont.truetype("/home/claude/adventure-of-fairytales/tools/industry_art/fonts/Tiny5.ttf", 16)
m = Image.open("/tmp/v5_machines.png").convert("RGBA").crop((0, 150, 1760, 540)); g = Image.open("/tmp/v5_gui.png").convert("RGBA")
out = Image.new("RGBA", (max(g.width, 1760), 120 + m.height + g.height), (198, 198, 198, 255)); d = ImageDraw.Draw(out)
for i, (k, im) in enumerate(its.items()):
    x = 20 + i * 62
    d.rectangle([x, 20, x + 53, 73], fill=(139, 139, 139)); out.alpha_composite(im.resize((48, 48), Image.NEAREST), (x + 3, 23))
out.alpha_composite(m, (0, 100)); out.alpha_composite(g, (0, 100 + m.height))
out.save("/home/claude/adventure-of-fairytales/dev/storage_industry_v5.png")
print(len(its), "items,", len(blocks), "block textures")

# Animated signatures (frame strips + .mcmeta) replace the still versions of these five textures
import signature, anim
ANIM = dict(signature.ANIM)
ANIM["block/hearth_smelter_front_on"] = anim.pulse(machines.TEX["front_on"], "ember", steps=(0, 1, 0, -1, 1, 2, 0, -1), time=2)   # fire-port flicker
for key, (fr, meta) in ANIM.items():
    anim.save(fr, meta, f"{ROOT}/{key}.png")
print("animated:", ", ".join(ANIM))

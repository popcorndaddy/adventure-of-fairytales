"""Writes every v4 texture into industry-mod and builds the review sheet."""
import os, glob
from PIL import Image, ImageDraw, ImageFont
import items, shapes, ores, machines
from pal import sprite
from shapes import ingot, plate, spring, die, upgrade
ROOT = "/home/claude/adventure-of-fairytales/industry-mod/res/assets/aof_industry/textures"
S = items.S
ITEMS = {
    "raw_emberstone": sprite(*S["raw_emberstone"]), "raw_moonsilver": sprite(*S["raw_moonsilver"]),
    "ember_dust": sprite(*S["ember_dust"]), "ember_charge": sprite(*S["ember_charge"]),
    "emberbrass_ingot": ingot("ebrass"), "moonsilver_ingot": ingot("moon"),
    "iron_plate": plate("iron"), "emberbrass_plate": plate("ebrass"), "moonsilver_plate": plate("moon"),
    "emberbrass_gear": sprite(S["gear"][0], "ebrass"), "moonsilver_spring": spring("moon"), "moonsilver_wire": sprite(*S["moonsilver_wire"]),
    "crushing_die": die("crushing"), "plate_die": die("plate"), "gear_die": die("gear"), "wire_die": die("wire"),
    "upgrade_frame": upgrade("frame"), "speed_upgrade": upgrade("speed"), "parallel_upgrade": upgrade("parallel"),
    "efficiency_upgrade": upgrade("efficiency"), "output_upgrade": upgrade("output"),
}
BLOCKS = {
    "emberstone_ore_overlay": ores.overlay(ores.EMBER, "ember"), "moonsilver_ore_overlay": ores.overlay(ores.MOON, "moon"),
    "machine_panel": machines.TEX["panel"], "machine_panel_alt": machines.TEX["panel2"], "machine_panel_plain": machines.TEX["panel_plain"],
    "machine_brass_band": machines.TEX["band"], "machine_brass": machines.TEX["brass"], "machine_soot": machines.TEX["dark"],
    "machine_gear": machines.TEX["gear"], "hearth_smelter_front": machines.TEX["front_off"], "hearth_smelter_front_on": machines.TEX["front_on"],
}
if __name__ == "__main__":
    for f in glob.glob(ROOT + "/item/*.png") + glob.glob(ROOT + "/block/*.png"): os.remove(f)   # v1 art, kept in git history
    for n, im in ITEMS.items(): im.save(f"{ROOT}/item/{n}.png")
    for n, im in BLOCKS.items(): im.save(f"{ROOT}/block/{n}.png")
    print(len(ITEMS), "items,", len(BLOCKS), "block textures")

import importlib, machines, ores, items; importlib.reload(machines)
from machines import *
from pal import sprite
raw = sprite(*items.S["raw_emberstone"])
rawtex = Image.new("RGBA", (16, 16), C("basalt", 2)); rawtex.alpha_composite(ores.overlay(ores.EMBER, "ember"))
dusttex = Image.new("RGBA", (16, 16), C("char", 2)); dusttex.alpha_composite(sprite(*items.S["ember_dust"]))
shots = [render(smelter(False)), render(smelter(True)), render(press(9, "raw", rawtex)), render(press(6, "flat", dusttex))]
row = Image.new("RGBA", (sum(s.width for s in shots), shots[0].height))
x = 0
for s in shots: row.alpha_composite(s, (x, 0)); x += s.width
row.save("/tmp/v4_machines.png")
tx = Image.new("RGBA", (9 * 104, 104), (46, 46, 52, 255))
for i, k in enumerate(["panel", "panel2", "band", "front_off", "front_on", "gear", "brass", "dark", "panel_plain"]):
    tx.alpha_composite(TEX[k].resize((96, 96), Image.NEAREST), (4 + i * 104, 4))
tx.save("/tmp/v4_tex.png")

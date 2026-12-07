"""Reuses the approved v4 machine shapes and renderer, with v5 textures; preview outline in the materials' dark tone."""
import sys, importlib
import os, importlib.util
_v4 = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "v4")
sys.path.insert(0, _v4)
for _n in ("pal", "shapes", "items", "ores"): sys.modules.pop(_n, None)
_spec = importlib.util.spec_from_file_location("machines_v4", os.path.join(_v4, "machines.py"))
m4 = importlib.util.module_from_spec(_spec); _spec.loader.exec_module(m4)
sys.path.remove(_v4)
for _n in ("pal", "shapes", "items", "ores"): sys.modules.pop(_n, None)     # v4 helpers out; v5 ones in
sys.path.insert(0, ".")
import machtex
from PIL import Image
T = machtex.textures()
m4.TEX.update(T); m4.FIT.clear(); m4.FIT.add(id(m4.TEX["gear"]))
m4.FIXED = dict(m4.FIXED); m4.FIXED["k"] = (40, 36, 40)
render, smelter, press, proj, ROT, TEX, C = m4.render, m4.smelter, m4.press, m4.proj, m4.ROT, m4.TEX, machtex.C
if __name__ == "__main__":
    import items, ores
    from pal import sprite
    raw = Image.new("RGBA", (16, 16), C("basalt", 4)); raw.alpha_composite(ores.overlay(ores.EMBER, "ember"))
    dust = Image.new("RGBA", (16, 16), C("char", 3)); dust.alpha_composite(items.sprite(items.DUST, "char", None, "ember", outline=False))
    shots = [render(smelter(False)), render(smelter(True)), render(press(9, "raw", raw)), render(press(6, "flat", dust))]
    row = Image.new("RGBA", (sum(s.width for s in shots), shots[0].height)); x = 0
    for s in shots: row.alpha_composite(s, (x, 0)); x += s.width
    row.save("/tmp/v5_machines.png")

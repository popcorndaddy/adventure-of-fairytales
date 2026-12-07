"""Writes the real GUI textures (machine.png, upgrade_panel.png) from the approved v5 mock-up drawing code."""
from PIL import Image, ImageDraw
import gui
OUT = "/home/claude/adventure-of-fairytales/industry-mod/res/assets/aof_industry/textures/gui/"
import os; os.makedirs(OUT, exist_ok=True)
GRAY = gui.GRAY
m = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
gui.frame(m, 0, 0, 175, 165)
for r in range(3):
    for c in range(9): gui.slot(m, 7 + c * 18, 83 + r * 18)
for c in range(9): gui.slot(m, 7 + c * 18, 141)
d = ImageDraw.Draw(m)
d.rectangle([176, 0, 255, 70], fill=GRAY)                      # sprite area on the panel gray, so partial blits blend
gui.slot(m, 176, 0)
gui.slot(m, 194, 0, big=True)
gui.flame(m, 176, 26, 0)
gui.flame(m, 190, 26, 14)
gui.arrow(m, 176, 40, 0)
gui.arrow(m, 196, 40, 1.0)
gui.arrow(m, 216, 26, 0, down=True)
gui.arrow(m, 227, 26, 1.0, down=True)
m.save(OUT + "machine.png")
p = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
gui.frame(p, 0, 0, 75, 117)
p.save(OUT + "upgrade_panel.png")
big = m.resize((512, 512), Image.NEAREST); big.save("/tmp/gui_tex_check.png")
print("ok")

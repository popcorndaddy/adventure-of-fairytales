import importlib, machines, ores, items, random, math, time
from machines import *
from pal import sprite
rawtex = Image.new("RGBA", (16, 16), C("basalt", 2)); rawtex.alpha_composite(ores.overlay(ores.EMBER, "ember"))
dusttex = Image.new("RGBA", (16, 16), C("char", 2)); dusttex.alpha_composite(sprite(*items.S["ember_dust"]))
base_gear = TEX["gear"]
def flicker(seed):
    random.seed(seed)
    im = smelter_front(True); px = im.load()
    for y in range(16):
        for x in range(16):
            c = px[x, y]
            if c[:3] in [RAMPS["ember"][i] for i in (2, 3, 4)] and random.random() < 0.35:
                i = [RAMPS["ember"][j] for j in range(5)].index(c[:3])
                px[x, y] = RAMPS["ember"][max(2, min(4, i + random.choice((-1, 1))))] + (255,)
    return im
frames = []
N = 16
t0 = time.time()
for f in range(N):
    ph = f / N
    # press: hold up, quick stamp down, short dwell, ease back up
    if ph < 0.35: head, it = 9, "raw"
    elif ph < 0.5: head, it = 9 - 3 * (ph - 0.35) / 0.15, "raw"
    elif ph < 0.65: head, it = 6, "flat"
    else: head, it = 6 + 3 * (ph - 0.65) / 0.35, "flat"
    head = round(head * 2) / 2
    if it == "raw" and head < 7: it = "flat"
    ROT["gear"] = ph * math.pi / 2          # a quarter turn per cycle = 2 teeth
    TEX["front_on"] = flicker(f)
    a = render(smelter(True)); b = render(press(head, it, rawtex if it == "raw" else dusttex))
    d = ImageDraw.Draw(a)                                   # smoke puffs from the chimney (particles in game)
    cx, cy = proj(11, 16, 4, 220, 370)
    for k in range(3):
        q = (ph + k / 3) % 1
        sz = int(14 + 20 * q); x = cx + int(10 * math.sin(q * 5 + k)) ; y = cy - 20 - int(150 * q)
        g_ = int(150 - 60 * q)
        d.rectangle([x - sz // 2 - 2, y - sz // 2 - 2, x + sz // 2 + 2, y + sz // 2 + 2], fill=(24, 18, 16))
        d.rectangle([x - sz // 2, y - sz // 2, x + sz // 2, y + sz // 2], fill=(g_, g_, g_ + 4))
        d.rectangle([x - sz // 2, y - sz // 2, x, y], fill=(g_ + 25, g_ + 25, g_ + 28))
    fr = Image.new("RGBA", (a.width * 2, a.height)); fr.alpha_composite(a); fr.alpha_composite(b, (a.width, 0))
    frames.append(fr.convert("RGB").crop((0, 90, fr.width, fr.height)))
frames[0].save("/tmp/v4_anim.gif", save_all=True, append_images=frames[1:], duration=90, loop=0)
print("done", time.time() - t0)

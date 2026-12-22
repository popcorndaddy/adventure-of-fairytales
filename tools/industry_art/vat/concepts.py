"""Mixing Vat concepts (owner, 21 Dec 20:46): multi-purpose and fun, smoke matching what's inside. Two sizes, drawn with
vanilla's own textures as stand-ins (barrel staves, cut copper, campfire, stone bricks) so the shapes can be judged; final
art is hand-drawn after a pick. Both shown dyeing wool pink: pink liquid, pink smoke.
python3 concepts.py <assets/aof_industry> <vanilla textures> <out.png>"""
import sys, os, json, math
from PIL import Image, ImageDraw, ImageFilter
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview'); from zview import Scene
A, V, OUT = sys.argv[1:4]
T = '/tmp/vat_tex/textures'; os.makedirs(T, exist_ok=True)
w = Image.open(V + '/block/water_still.png').convert('RGBA').crop((0, 0, 16, 16))           # the still water, tinted pink
px = w.load()
for y in range(16):
    for x in range(16):
        r, g, b, a = px[x, y]; v = (r + g + b) / 765
        px[x, y] = (int(240 * v + 15), int(120 * v + 10), int(170 * v + 20), 255)
w.save(T + '/pink.png')
sm = Image.new('RGBA', (8, 8))                                                               # a soft pink puff
d = ImageDraw.Draw(sm)
for (x, y, c) in [(3, 1, (250, 190, 215)), (2, 2, (240, 160, 200)), (5, 2, (240, 160, 200)), (1, 3, (235, 150, 195)), (6, 4, (235, 150, 195))]: pass
for y in range(8):
    for x in range(8):
        r = math.hypot(x - 3.5, y - 3.5)
        if r < 3.6: sm.putpixel((x, y), (245, 160 + int(10 * (3.6 - r)), 205, 255) if r < 2.6 else (232, 140, 190, 255))
sm.save(T + '/puff.png')
def box(lo, hi, f): return {"from": list(lo), "to": list(hi), "faces": f}
def all6(t, uv=None, skip=()):
    return {k: ({"texture": "#" + t, "uv": uv} if uv else {"texture": "#" + t}) for k in ('north', 'south', 'east', 'west', 'up', 'down') if k not in skip}
def cross(cx, cz, y0, y1, k, t):          # two crossed planes, like vanilla fire
    return [box((cx - k, y0, cz), (cx + k, y1, cz + .01), {"north": {"texture": "#" + t}, "south": {"texture": "#" + t}}),
            {"from": [cx - k, y0, cz], "to": [cx + k, y1, cz + .01], "rotation": {"origin": [cx, y0, cz], "axis": "y", "angle": 90},
             "faces": {"north": {"texture": "#" + t}, "south": {"texture": "#" + t}}}]
def puffs(cx, top, cz, n, spread):
    out = []
    for i in range(n):
        a = i * 2.4; r = spread * (0.3 + 0.7 * ((i * 0.37) % 1)); y = top + 2 + i * 2.2; k = 0.9 + 0.3 * i
        out.append(box((cx + r * math.cos(a) - k, y - k, cz + r * math.sin(a)), (cx + r * math.cos(a) + k, y + k, cz + r * math.sin(a) + .01), {"north": {"texture": "#puff", "uv": [0, 0, 16, 16]}}))
    return out
def vat_walls(x0, z0, x1, z1, y0, y1, t, ch=2):
    """A round-ish vat: four walls plus chamfered corner posts, open on top."""
    e = [box((x0 + ch, y0, z0), (x1 - ch, y1, z0 + 1), all6(t)), box((x0 + ch, y0, z1 - 1), (x1 - ch, y1, z1), all6(t)),
         box((x0, y0, z0 + ch), (x0 + 1, y1, z1 - ch), all6(t)), box((x1 - 1, y0, z0 + ch), (x1, y1, z1 - ch), all6(t))]
    for cx, cz in ((x0 + ch / 2 + .3, z0 + ch / 2 + .3), (x1 - ch / 2 - .3, z0 + ch / 2 + .3), (x0 + ch / 2 + .3, z1 - ch / 2 - .3), (x1 - ch / 2 - .3, z1 - ch / 2 - .3)):
        e.append({"from": [cx - ch / 2 - .2, y0, cz - .6], "to": [cx + ch / 2 + .2, y1, cz + .6], "rotation": {"origin": [cx, y0, cz], "axis": "y", "angle": 45}, "faces": all6(t)})
    e.append(box((x0 + 1, y0, z0 + 1), (x1 - 1, y0 + 1, z1 - 1), all6(t)))                     # floor
    return e
TEX = {"barrel": "minecraft:block/barrel_side", "copper": "minecraft:block/cut_copper", "ecopper": "minecraft:block/exposed_cut_copper",
       "logs": "minecraft:block/campfire_log", "fire": "minecraft:block/campfire_fire", "stone": "minecraft:block/stone_bricks",
       "spruce": "minecraft:block/stripped_spruce_log", "chain": "minecraft:block/chain", "pink": "tmp:pink", "puff": "tmp:puff",
       "wool": "minecraft:block/pink_wool", "smooth": "minecraft:block/smooth_stone"}
# A: one block. A copper-banded wooden vat on a little campfire; a wooden paddle leans in and stirs.
A_ = [box((1, 0, 2), (15, 3, 5), all6("logs")), box((1, 0, 11), (15, 3, 14), all6("logs")),                       # two logs
      *cross(8, 3, 0, 5, 4, "fire"), *cross(8, 8, 0, 5, 4, "fire"),
      *vat_walls(1.5, 1.5, 14.5, 14.5, 5, 15, "barrel"),
      box((1.2, 6, 3.2), (14.8, 7.2, 12.8), all6("copper", skip=("up", "down"))), box((3.2, 6, 1.2), (12.8, 7.2, 14.8), all6("copper", skip=("up", "down"))),
      box((1.2, 12.5, 3.2), (14.8, 13.7, 12.8), all6("copper", skip=("up", "down"))), box((3.2, 12.5, 1.2), (12.8, 13.7, 14.8), all6("copper", skip=("up", "down"))),
      box((2.5, 13.2, 2.5), (13.5, 13.3, 13.5), {"up": {"texture": "#pink"}}),
      {"from": [9.5, 10, 7.5], "to": [10.5, 22, 8.5], "rotation": {"origin": [10, 10, 8], "axis": "z", "angle": -22.5}, "faces": all6("spruce")},
      *puffs(8, 14, 8, 4, 3)]
# B: a 2 x 2 multiblock. A big riveted copper cauldron set in a stone hearth with fire at its mouths; a spruce gantry holds a
# brass-and-copper gear that turns a paddle through the brew.
B_ = [box((0, 0, 0), (32, 5, 32), all6("stone")),
      box((6, 1, -0.1), (12, 4, 0), {"north": {"texture": "#fire"}}), box((20, 1, -0.1), (26, 4, 0), {"north": {"texture": "#fire"}}),
      *vat_walls(2, 2, 30, 30, 5, 21, "copper", ch=4),
      box((1.6, 8, 5.5), (30.4, 9.5, 26.5), all6("ecopper", skip=("up", "down"))), box((5.5, 8, 1.6), (26.5, 9.5, 30.4), all6("ecopper", skip=("up", "down"))),
      box((1.6, 18, 5.5), (30.4, 19.5, 26.5), all6("ecopper", skip=("up", "down"))), box((5.5, 18, 1.6), (26.5, 19.5, 30.4), all6("ecopper", skip=("up", "down"))),
      box((3, 19, 3), (29, 19.1, 29), {"up": {"texture": "#pink"}}),
      box((0, 5, 14), (2.5, 32, 18), all6("spruce")), box((29.5, 5, 14), (32, 32, 18), all6("spruce")), box((0, 29, 14.5), (32, 32, 17.5), all6("spruce")),
      box((10, 24, 15), (22, 28, 17), all6("copper")), box((14, 22, 15), (18, 30, 17), all6("copper")),            # the gear, edge on
      *[box((9 + 3 * i, 23 if i % 2 == 0 else 22.5, 14.8), (10 + 3 * i, 23.8 if i % 2 == 0 else 23.3, 17.2), all6("ecopper")) for i in range(5)],
      box((15.3, 13, 15.3), (16.7, 24, 16.7), all6("spruce")),                                                  # shaft into the brew
      box((10, 19.4, 15.4), (22, 20.6, 16.6), all6("spruce")),                                                  # paddle at the surface
      *puffs(10, 19, 10, 3, 3), *puffs(22, 19, 20, 3, 3)]
def render(parts, title, scale, centre, size):
    json.dump({"textures": TEX, "elements": parts}, open('/tmp/vat.json', 'w'))
    s = Scene({'aof_industry': A + '/textures', 'minecraft': V, 'tmp': T}, scale, size, centre, 30, 24)
    s.model('/tmp/vat.json', A + '/models'); im = s.image().convert('RGB'); ImageDraw.Draw(im).text((10, 8), title, fill=(20, 20, 20)); return im
ims = [render(A_, 'A  One block: Copper-banded Vat', 18, (8, 10, 8), (480, 520)), render(B_, 'B  2 x 2 multiblock: the Great Vat', 10, (16, 16, 16), (560, 520))]
sheet = Image.new('RGB', (1040, 520), (139, 139, 139)); sheet.paste(ims[0], (0, 0)); sheet.paste(ims[1], (480, 0)); sheet.save(OUT)

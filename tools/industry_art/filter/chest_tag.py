"""Concepts for an Item Filter clipped onto a chest (owner, 21 Dec 15:55: "filters also clip onto chests"). Two ways to hang the
filter's own tag (the plate it already uses on pipe ends), with three items set. Preview only; the vanilla chest is drawn from the
game's texture, which stays outside the repo.   python3 chest_tag.py <assets/aof_industry> <vanilla textures> <out.png>"""
import sys, os, json
from PIL import Image, ImageDraw
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/../zview'); from zview import Scene
A, V, OUT = sys.argv[1:4]
q = lambda *px: [p / 4 for p in px]          # chest texture pixels (64 x 64) to model uv
def box(lo, hi, f): return {"from": lo, "to": hi, "faces": f}
CHEST = [box([1, 0, 1], [15, 10, 15], {"north": {"texture": "#c", "uv": q(14, 33, 28, 43)}, "south": {"texture": "#c", "uv": q(42, 33, 56, 43)},
                                         "west": {"texture": "#c", "uv": q(0, 33, 14, 43)}, "east": {"texture": "#c", "uv": q(28, 33, 42, 43)},
                                         "down": {"texture": "#c", "uv": q(28, 19, 42, 33)}}),
         box([1, 9, 1], [15, 14, 15], {"north": {"texture": "#c", "uv": q(14, 14, 28, 19)}, "south": {"texture": "#c", "uv": q(42, 14, 56, 19)},
                                         "west": {"texture": "#c", "uv": q(0, 14, 14, 19)}, "east": {"texture": "#c", "uv": q(28, 14, 42, 19)},
                                         "up": {"texture": "#c", "uv": q(14, 0, 28, 14)}}),
         box([7, 7, 0], [9, 11, 1], {"north": {"texture": "#c", "uv": q(1, 1, 3, 5)}, "east": {"texture": "#c", "uv": q(0, 1, 1, 5)},
                                     "west": {"texture": "#c", "uv": q(3, 1, 4, 5)}, "up": {"texture": "#c", "uv": q(1, 0, 3, 1)}, "down": {"texture": "#c", "uv": q(3, 0, 5, 1)}})]
def icons(xs, y, z, k, names):
    return [box([x - k, y - k, z - 0.01], [x + k, y + k, z], {"north": {"texture": "#" + n, "uv": [0, 0, 16, 16]}}) for x, n in zip(xs, names)]
N = ['iron_ingot', 'iron_sword', 'diamond_chestplate']
# A: the tag hangs from the latch on a short clip, the way it hangs on a pipe end
TAG_A = [box([7.5, 6, -0.2], [8.5, 7.2, 0.6], {"north": {"texture": "#f", "uv": [14, 0, 16, 2]}, "east": {"texture": "#f", "uv": [14, 0, 16, 2]}, "west": {"texture": "#f", "uv": [14, 0, 16, 2]}}),
         box([3.5, 1.5, -0.6], [12.5, 6, 0.0], {"north": {"texture": "#f", "uv": [1, 1, 13, 6]}, "east": {"texture": "#f", "uv": [11, 8, 12, 12]},
                                                   "west": {"texture": "#f", "uv": [11, 8, 12, 12]}, "up": {"texture": "#f", "uv": [11, 7, 14, 8]}})] + icons([5.4, 8, 10.6], 3.75, -0.6, 1.2, N)
# B: a label plate fixed across the lid's front, like a drawer label, leaving the latch free
TAG_B = [box([2, 9.6, -0.5], [6.5, 13.4, 1], {"north": {"texture": "#f", "uv": [1, 1, 13, 6]}, "up": {"texture": "#f", "uv": [11, 7, 14, 8]}, "east": {"texture": "#f", "uv": [11, 8, 12, 12]}, "west": {"texture": "#f", "uv": [11, 8, 12, 12]}}),
         box([9.5, 9.6, -0.5], [14, 13.4, 1], {"north": {"texture": "#f", "uv": [1, 1, 13, 6]}, "up": {"texture": "#f", "uv": [11, 7, 14, 8]}, "east": {"texture": "#f", "uv": [11, 8, 12, 12]}, "west": {"texture": "#f", "uv": [11, 8, 12, 12]}})] \
        + icons([4.25, 11.75], 11.5, -0.5, 1.4, N[:2])
def render(extra, title):
    tex = {"c": "minecraft:entity/chest/normal", "f": "aof_industry:block/item_filter"}; tex.update({n: "minecraft:item/" + n for n in N})
    json.dump({"textures": tex, "elements": CHEST + extra}, open('/tmp/chest_tag.json', 'w'))
    s = Scene({'aof_industry': A + '/textures', 'minecraft': V}, 22, (420, 420), (8, 7, 8), 28, 16)
    s.model('/tmp/chest_tag.json', A + '/models'); im = s.image().convert('RGB')
    ImageDraw.Draw(im).text((10, 8), title, fill=(20, 20, 20)); return im
def built(a, b):   # as built (ChestFilterRenderer): plates just under the lid so they stay put when it opens; two items at a time
    pl = lambda x0, x1: box([x0, 5.2, -1.2], [x1, 9, 0.3], {"north": {"texture": "#f", "uv": [1, 1, 13, 6]}, "up": {"texture": "#f", "uv": [11, 7, 14, 8]}, "east": {"texture": "#f", "uv": [11, 8, 12, 12]}, "west": {"texture": "#f", "uv": [11, 8, 12, 12]}})
    return [pl(2, 6.5), pl(9.5, 14)] + icons([11.75, 4.25], 7.1, -1.25, 1.4, [a, b])
if len(sys.argv) > 4:
    N += ['gold_ingot', 'diamond', 'oak_log']
    ims = [render(built('iron_ingot', 'iron_sword'), 'Built: items 1 and 2'), render(built('diamond_chestplate', 'gold_ingot'), '2 seconds later: items 3 and 4')]
else:
    ims = [render(TAG_A, 'A  Tag hanging from the latch'), render(TAG_B, 'B  Label plates on the lid')]
sheet = Image.new('RGB', (840, 470), (139, 139, 139)); sheet.paste(ims[0], (0, 0)); sheet.paste(ims[1], (420, 0))
d = ImageDraw.Draw(sheet)
if len(sys.argv) > 4: d.rectangle((250, 424, 590, 462), fill=(139, 139, 139))
d.rectangle((250, 424, 590, 462), fill=(16, 0, 16)); d.rectangle((251, 425, 589, 461), outline=(60, 0, 140))
d.text((258, 428), "Filter takes:", fill=(255, 170, 0)); d.text((258, 443), " Ingots (any)   Swords (any)   Chestplates (any)", fill=(170, 170, 170))
sheet.save(OUT)

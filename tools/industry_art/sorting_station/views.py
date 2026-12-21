"""Front and back stills of the Sorting Station (owner 17:05-17:06: exports on all three open sides of each pillar, a backpack
sign in the front glass).  python3 views.py <assets/aof_industry> <vanilla textures> <out.png>"""
import sys, os, json, importlib.util
import numpy as np
from PIL import Image, ImageDraw
H = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, H + '/../zview'); from zview import Scene
sp = importlib.util.spec_from_file_location('st', H + '/station.py'); ST = importlib.util.module_from_spec(sp); sp.loader.exec_module(ST)
A, V, OUT = sys.argv[1:4]
json.dump({"textures": {"s": "aof_industry:block/sorting_station"}, "elements": ST.body() + ST.glass()}, open('/tmp/ss_v.json', 'w'))
ims = []
for yaw, label, g in [(30, 'Front', {'pack': 0.6}), (210, 'Back', {})]:
    s = Scene({'aof_industry': A + '/textures', 'minecraft': V}, 11, (560, 520), (16, 16, 8), yaw, 18)
    s.cache['aof_industry:block/sorting_station'] = np.asarray(ST.build(dict({'rune_l': .3, 'rune_r': .3, 'port_l': .3, 'port_r': .3, 'orb_t': .3, 'orb_l': .3, 'orb_r': .3, 'ring': .3}, **g)), np.float32)
    s.model('/tmp/ss_v.json', A + '/models')
    im = s.image().convert('RGB'); ImageDraw.Draw(im).text((10, 8), label, fill=(20, 20, 20)); ims.append(im)
z = ims[0].crop((225, 270, 385, 430)).resize((320, 320), Image.NEAREST)
sheet = Image.new('RGB', (560 * 2 + 320, 520), (139, 139, 139)); sheet.paste(ims[0], (0, 0)); sheet.paste(ims[1], (560, 0)); sheet.paste(z, (1120, 100))
ImageDraw.Draw(sheet).text((1130, 80), 'Backpack sign, close up', fill=(20, 20, 20))
sheet.save(OUT)

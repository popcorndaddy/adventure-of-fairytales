import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
R='/tmp/refz/assets'; ROOT['create']=f'{R}/create/textures'
names=[('harvester','Harvester (approved)'),('tree_feller2','Tree Feller'),('rancher2','Rancher'),('sprinkler2','Sprinkler'),('weather_ward2','Weather Ward (off)'),('weather_ward2_lit','Weather Ward (on)')]
W=Image.new('RGB',(1560,860),(139,139,139)); d=ImageDraw.Draw(W)
for i,(n,lab) in enumerate(names):
    for j,yaw in enumerate((40,-140)):
        s=Scene(ROOT,scale=12,size=(255,330),centre=(8,12,8),yaw=yaw,pitch=28); s.model(f'{V2}/block/{n}.json',V2)
        W.paste(ao_image(s),(5+i*258,22+j*330))
    d.text((12+i*258,6),lab,fill=(0,0,0))
d.text((12,684),'Top row: front. Middle row: back (shaft bearing on the three turning machines; the Sprinkler runs on the water pushed through it).',fill=(0,0,0))
x=12
for n in ['harvester','tree_feller2','rancher2','sprinkler2','weather_ward2_lit']:
    s=Scene(ROOT,scale=4,size=(104,130),centre=(8,10,8),yaw=40,pitch=28); s.model(f'{V2}/block/{n}.json',V2); W.paste(ao_image(s),(x,700)); x+=106
for p in ('block/mechanical_saw/item','block/mechanical_harvester/item','block/spout/item'):
    s=Scene(ROOT,scale=4,size=(104,130),centre=(8,10,8),yaw=40,pitch=28); s.model(f'{R}/create/models/{p}.json',f'{R}/create/models'); W.paste(ao_image(s),(x,700)); x+=106
d.text((12,834),'At play distance, beside Create\'s mechanical saw, mechanical harvester and spout.',fill=(0,0,0))
W.save('/tmp/b7b.png'); print('ok')

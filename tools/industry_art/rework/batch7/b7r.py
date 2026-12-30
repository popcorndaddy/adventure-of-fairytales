import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
names=[('harvester','Harvester'),('tree_feller','Tree Feller'),('rancher','Rancher'),('sprinkler','Sprinkler'),('weather_ward','Weather Ward (off)'),('weather_ward_lit','Weather Ward (on)')]
W=Image.new('RGB',(1560,880),(139,139,139)); d=ImageDraw.Draw(W)
for i,(n,lab) in enumerate(names):
    for j,yaw in enumerate((40,-140)):
        s=Scene(ROOT,scale=13,size=(250,330),centre=(8,10,8),yaw=yaw,pitch=28); s.model(f'{V2}/block/{n}.json',V2)
        W.paste(ao_image(s),(10+i*258,20+j*330))
    d.text((14+i*258,6),lab,fill=(0,0,0))
d.text((14,684),'Top row: front (the side that works its area). Middle row: back, with the shaft bearing on the three turning machines (the Sprinkler runs on water alone).',fill=(0,0,0))
x=14
for n in ['harvester','tree_feller','rancher','sprinkler','weather_ward_lit']+['../../refm/block/iron_block','../../refm/block/spruce_planks']:
    s=Scene(ROOT,scale=4,size=(100,120),centre=(8,8,8),yaw=40,pitch=28)
    p=f'{V2}/block/{n}.json' if '/' not in n else f'/home/user/b1/refm/block/{n.split("/")[-1]}.json'
    s.model(p,V2); W.paste(ao_image(s),(x,700)); x+=104
d.text((14,826),'At play distance, beside vanilla iron block and spruce planks.',fill=(0,0,0))
W.save('/tmp/b7.png'); print('ok')

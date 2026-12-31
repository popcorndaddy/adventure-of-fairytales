import sys,json; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; ROOT['minecraft']='/home/user/refs/mca/assets/minecraft/textures'; V2='/home/user/b1/v2/models'
W=Image.new('RGB',(1240,360),(139,139,139)); d=ImageDraw.Draw(W)
for k,(n,yaw) in enumerate((('telescope2_broken',35),('telescope2_broken',-55),('telescope2',35),('telescope2',150))):
    s=Scene(ROOT,scale=13,size=(310,330),centre=(8,9,7),yaw=yaw,pitch=20); s.model(f'{V2}/block/{n}.json',V2); W.paste(ao_image(s),(k*310,24))
d.text((10,6),'Telescope v2, from vanilla\'s spyglass. Left two: the broken one in the End workshop (lens gone, one shard left). Right two: whole, for the crafted Telescope.',fill=(0,0,0))
W.save('/tmp/tele2.png'); print('ok')

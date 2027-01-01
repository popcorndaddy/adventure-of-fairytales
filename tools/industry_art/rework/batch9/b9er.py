import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
W=Image.new('RGB',(1640,560),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),'Snow Globes, rebuilt like your reference builds: a round ball of glass pixels (only the outside faces, so it stays clear inside) on a wide round wooden base with a brass band.',fill=(0,0,0))
for i,(n,t) in enumerate([('taiga','Snowy taiga'),('desert','Desert'),('nether','Nether'),('end','End')]):
    s=Scene(ROOT,scale=22,size=(405,420),centre=(8,7.8,8),yaw=35,pitch=20); s.model(f'{V2}/block/snow_globe_{n}.json',V2); W.paste(ao_image(s),(5+i*408,22))
    d.text((20+i*408,446),t,fill=(0,0,0))
d.text((10,470),'At normal play distance:',fill=(0,0,0))
for i,n in enumerate(['taiga','desert','nether','end']):
    s=Scene(ROOT,scale=4,size=(80,80),centre=(8,8,8),yaw=35,pitch=25); s.model(f'{V2}/block/snow_globe_{n}.json',V2); W.paste(ao_image(s),(180+i*85,476))
W.save('/mnt/project-files/aof-previews/industry/rework/batch9_snow_globes.png'); print(W.size)

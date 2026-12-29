import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
ims=[]
for yaw,sc in ((45,18),(-135,18),(45,7)):
    s=Scene(ROOT,scale=sc,size=(480,500) if sc>10 else (240,240),centre=(8,10,8),yaw=yaw,pitch=28); s.model(f'{V2}/block/emberforge.json',V2); ims.append(ao_image(s))
s=Scene(ROOT,scale=18,size=(480,500),centre=(8,10,8),yaw=45,pitch=28); s.model(f'{MR}/block/ember_boiler_on.json',MR); old=ao_image(s)
W=Image.new('RGB',(1720,540),(139,139,139)); d=ImageDraw.Draw(W)
W.paste(ims[0],(0,30)); W.paste(ims[1],(480,30)); W.paste(ims[2],(960,160)); W.paste(old.resize((240,250),Image.NEAREST),(1220,160))
d.text((10,8),'Emberforge redraw (front, back with the Flywheel bearing, play distance) | right: current art',fill=(0,0,0))
W.save('/mnt/project-files/aof-previews/industry/rework/batch1_emberforge_v2.png')

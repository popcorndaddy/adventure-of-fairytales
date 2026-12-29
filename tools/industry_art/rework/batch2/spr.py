import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
r=rot_y(90); W=Image.new('RGB',(1520,470),(139,139,139)); d=ImageDraw.Draw(W); x=0
for n in ('sawmill','pump'):
    for yaw,sh,sc,sz in ((45,False,16,(400,420)),(-35,True,13,(400,420))):
        s=Scene(ROOT,scale=sc,size=sz,centre=(4 if sh else 8,9,8),yaw=yaw,pitch=28)
        if sh: s.model(f'{V2}/block/iron_shaft.json',V2,move=shift(-16,0,0)); s.model(f'{V2}/block/{n}.json',V2,move=lambda p:r(p))
        else: s.model(f'{V2}/block/{n}.json',V2)
        W.paste(ao_image(s),(x,30)); x+=380
d.text((10,8),'Sawmill (front, and with a shaft into the back)          Pump (front, and with a shaft into the back)',fill=(0,0,0))
W.save('sp_test.png')

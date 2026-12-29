import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
r=rot_y(90); up=rot_z(90,8,8); ims=[]
def press(s): s.model(f'{V2}/block/press.json',V2,move=lambda p:r(p))
s=Scene(ROOT,scale=15,size=(520,460),centre=(4,8,8),yaw=-35,pitch=28); s.model(f'{V2}/block/iron_shaft.json',V2,move=shift(-16,0,0)); press(s); ims.append(ao_image(s))
s=Scene(ROOT,scale=13,size=(520,470),centre=(8,15,8),yaw=-35,pitch=28); press(s); s.model(f'{V2}/block/press_top_bearing.json',V2,move=lambda p:r(p))
s.model(f'{V2}/block/iron_shaft.json',V2,move=lambda p:shift(0,16.5,0)(up(p))); ims.append(ao_image(s))
s=Scene(ROOT,scale=7,size=(240,240),centre=(8,8,8),yaw=45,pitch=28); press(s); ims.append(ao_image(s))
s=Scene(ROOT,scale=7,size=(240,240),centre=(8,8,8),yaw=45,pitch=28); s.model(f'{MR}/block/mechanical_press.json',MR,move=lambda p:r(p)); old=ao_image(s)
W=Image.new('RGB',(1560,500),(139,139,139)); d=ImageDraw.Draw(W)
W.paste(ims[0],(0,30)); W.paste(ims[1],(520,30)); W.paste(ims[2],(1060,60)); W.paste(old,(1300,60))
d.text((10,8),'Mechanical Press redraw: shaft into the back | shaft down into the top | play distance | current art',fill=(0,0,0))
W.save('pr_test.png')

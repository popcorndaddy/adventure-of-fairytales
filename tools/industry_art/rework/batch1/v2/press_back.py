import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
r=rot_y(90); ims=[]
for yaw,shaft in ((-35,True),(-75,True),(-75,False)):
    s=Scene(ROOT,scale=13,size=(460,400),centre=(4 if shaft else 8,8,8),yaw=yaw,pitch=28)
    if shaft: s.model(f'{V2}/block/iron_shaft.json',V2,move=shift(-16,0,0))
    s.model(f'{V2}/block/press_back.json',V2,move=lambda p:r(p))
    ims.append(ao_image(s))
W=Image.new('RGB',(1380,430),(139,139,139)); [W.paste(im,(i*460,25)) for i,im in enumerate(ims)]
ImageDraw.Draw(W).text((10,6),'Press: the shaft now goes into an iron bearing on the back housing, at the same height as the drive. Only the back takes a shaft.',fill=(0,0,0))
W.save('/mnt/project-files/aof-previews/industry/rework/batch1_press_back_v3.png')

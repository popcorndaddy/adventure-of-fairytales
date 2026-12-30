import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/ctrl.py').read())
from base import *
from PIL import ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
W=Image.new('RGB',(1400,520),(139,139,139)); d=ImageDraw.Draw(W); k=(0,0,0)
d.text((10,6),'Bin Controller: pigeonhole sorting cabinet. Brass intake in the middle, iron tray on top for a placed backpack, pipe ports on the sides',fill=k)
for i,(w,yaw) in enumerate((('spruce',-30),('spruce',40),('oak',-30))):
    nm=controller(w); s=Scene(ROOT,scale=17,size=(380,420),centre=(8,9,8),yaw=yaw,pitch=24); s.model(f'{V2}/block/{nm}.json',V2); W.paste(ao_image(s),(i*385,30))
s=Scene(ROOT,scale=6,size=(500,260),centre=(24,8,8),yaw=-25,pitch=15)
for i,(nm) in enumerate((model2(4,'spruce','iron',['minecraft:item/redstone','minecraft:item/coal','minecraft:item/bone','minecraft:item/string']),controller('spruce'),model2(2,'spruce','iron',['minecraft:block/cobblestone','minecraft:item/wheat']))):
    s.model(f'{V2}/block/{nm}.json',V2,move=shift(i*16,0,0))
W.paste(ao_image(s),(1100-180,260)) if False else None
W.save('/mnt/project-files/aof-previews/industry/rework/batch3_controller_v1.png')

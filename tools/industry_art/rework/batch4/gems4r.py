import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/gems4.py').read())
import json
json.dump({'textures':{'a':'minecraft:block/sculk','b':'minecraft:block/deepslate'},'elements':[{'from':[0,0,0],'to':[16,16,16],'faces':{'up':{'texture':'#a','uv':[0,0,16,16]},**{f:{'texture':'#b','uv':[0,0,16,16]} for f in ('north','south','east','west','down')}}}]},open(f'{O}/models/block/ds_cube.json','w'))
from base import *
from PIL import ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
W=Image.new('RGB',(1600,760),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),'Heart Crystal (block) and the Resonant Heart it drops; the four Core gems; Core Link and its every-dimension upgrade; sigils.',fill=(0,0,0))
s=Scene(ROOT,scale=11,size=(330,420),centre=(8,10,8),yaw=-30,pitch=20); s.model(f'{V2}/block/heart_crystal.json',V2)
s.model('/home/user/refs/mca/assets/minecraft/models/block/sculk.json' if False else f'{V2}/block/ds_cube.json',V2,move=shift(0,-16,0)); W.paste(ao_image(s),(10,40))
its=[('resonant_heart','Resonant Heart'),('gem_rough','Rough Gem'),('gem_cut','Cut Gem'),('gem_polished','Polished Gem'),('gem_radiant','Radiant Gem'),
     ('core_link','Core Link'),('core_link_void','Core Link (every dimension)'),('blank_sigil','Blank Sigil'),('kindling_sigil','Kindling Sigil')]
for k,(n,lab) in enumerate(its):
    im=Image.open(f'{TX}/{n}.png').convert('RGBA'); x=380+(k%5)*240; y=50+(k//5)*350
    d.rectangle((x-6,y-6,x+134,y+134),fill=(198,198,198)); big=im.resize((128,128),Image.NEAREST); W.paste(big,(x,y),big)
    sx,sy=x+40,y+160; d.rectangle((sx-1,sy-1,sx+34,sy+34),fill=(55,55,55)); d.rectangle((sx,sy,sx+34,sy+34),fill=(139,139,139))
    sm=im.resize((32,32),Image.NEAREST); W.paste(sm,(sx+1,sy+1),sm); d.text((x,y+205),lab,fill=(0,0,0))
W.save('/tmp/gems4.png'); print('ok')

import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/gems5.py').read())
from base import *
from PIL import ImageDraw
import json
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
json.dump({'textures':{'a':'minecraft:block/sculk','b':'minecraft:block/deepslate'},'elements':[{'from':[0,0,0],'to':[16,16,16],'faces':{'up':{'texture':'#a','uv':[0,0,16,16]},**{f:{'texture':'#b','uv':[0,0,16,16]} for f in ('north','south','east','west','down')}}}]},open(f'{O}/models/block/ds_cube.json','w'))
W=Image.new('RGB',(1600,560),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),'Fixes: a full, spiky Heart Crystal (two angles); one gem shape growing Rough to Radiant; the Core Link as a round crystal ball.',fill=(0,0,0))
for k,yaw in enumerate((-30,50)):
    s=Scene(ROOT,scale=11,size=(300,440),centre=(8,6,8),yaw=yaw,pitch=18); s.model(f'{V2}/block/heart_crystal2.json',V2); s.model(f'{V2}/block/ds_cube.json',V2,move=shift(0,-16,0)); W.paste(ao_image(s),(10+k*300,40))
its=[('gem_rough','Rough Gem'),('gem_cut','Cut Gem'),('gem_polished','Polished Gem'),('gem_radiant','Radiant Gem'),('core_link','Core Link'),('core_link_void','Core Link (every dimension)')]
for k,(n,lab) in enumerate(its):
    im=Image.open(f'{TX}/{n}.png').convert('RGBA'); x=640+(k%4)*235; y=50+(k//4)*260
    d.rectangle((x-6,y-6,x+134,y+134),fill=(198,198,198)); big=im.resize((128,128),Image.NEAREST); W.paste(big,(x,y),big)
    sx,sy=x+150,y+50; d.rectangle((sx-1,sy-1,sx+34,sy+34),fill=(55,55,55)); d.rectangle((sx,sy,sx+34,sy+34),fill=(139,139,139))
    sm=im.resize((32,32),Image.NEAREST); W.paste(sm,(sx+1,sy+1),sm); d.text((x,y+140),lab,fill=(0,0,0))
W.save('/tmp/gems5.png'); print('ok')

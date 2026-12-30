import sys, math; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/vlink2.py').read())
from base import *
from PIL import ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'; M=lambda n:f'{V2}/block/{n}.json'
def rot_x(deg,cy=8,cz=8):
    a=math.radians(deg); c,s_=math.cos(a),math.sin(a)
    return lambda p:(p[0],cy+(p[1]-cy)*c-(p[2]-cz)*s_,cz+(p[1]-cy)*s_+(p[2]-cz)*c)
json.dump({'textures':{'s':'minecraft:block/barrel_side','t':'minecraft:block/barrel_top'},'elements':[{'from':[0,0,0],'to':[16,16,16],'faces':{**{f:{'texture':'#s','uv':[0,0,16,16]} for f in ('north','south','east','west')},'up':{'texture':'#t','uv':[0,0,16,16]},'down':{'texture':'#t','uv':[0,0,16,16]}}}]},open(f'{O}/models/block/barrelc.json','w'))
W=Image.new('RGB',(1500,520),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),'Void Link v2: a small part that clips onto a pipe or any block face. A dyed ring round the lens shows which two are paired (lime pair, magenta pair).',fill=(0,0,0))
s=Scene(ROOT,scale=26,size=(520,440),centre=(8,2,8),yaw=-30,pitch=30); s.model(M('vlink2_lime_concrete'),V2); W.paste(ao_image(s),(0,40))
d.text((40,480),'Close up',fill=(0,0,0))
s=Scene(ROOT,scale=9,size=(460,440),centre=(16,10,8),yaw=-30,pitch=24)
s.model(M('fluid_pipe'),V2); s.model(M('vlink2_lime_concrete'),V2,move=shift(0,11,0))
s.model(M('barrelc'),V2,move=shift(20,0,0)); s.model(M('vlink2_magenta_concrete'),V2,move=chain(rot_x(-90),shift(20,0,-16)))
W.paste(ao_image(s),(520,40)); d.text((560,480),'On top of a Fluid Pipe, and on the side of a barrel',fill=(0,0,0))
ic=Image.open(f'{TX}/void_link_item.png').convert('RGBA')
d.rectangle((1100,120,1240,260),fill=(198,198,198)); b=ic.resize((128,128),Image.NEAREST); W.paste(b,(1106,126),b); d.text((1100,270),'Item',fill=(0,0,0))
W.save('/tmp/vlink2.png'); print('ok')

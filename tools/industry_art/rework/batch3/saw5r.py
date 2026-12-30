import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/saw5.py').read())
from base import *
from PIL import ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
W=Image.new('RGB',(1500,620),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),'Sawdust and Particle Board: the item, the placed block beside vanilla oak planks and sand, and the two recipes.',fill=(0,0,0))
im=Image.open(f'{TX}/sawdust.png').convert('RGBA'); d.rectangle((24,44,164,184),fill=(198,198,198)); b=im.resize((128,128),Image.NEAREST); W.paste(b,(30,50),b); d.text((30,190),'Sawdust',fill=(0,0,0))
s=Scene(ROOT,scale=10,size=(600,300),centre=(24,8,8),yaw=-25,pitch=24)
json.dump({'textures':{'a':'minecraft:block/oak_planks'},'elements':[{'from':[0,0,0],'to':[16,16,16],'faces':{f:{'texture':'#a','uv':[0,0,16,16]} for f in ('north','south','east','west','up','down')}}]},open(f'{O}/models/block/oakp.json','w'))
json.dump({'textures':{'a':'minecraft:block/sand'},'elements':[{'from':[0,0,0],'to':[16,16,16],'faces':{f:{'texture':'#a','uv':[0,0,16,16]} for f in ('north','south','east','west','up','down')}}]},open(f'{O}/models/block/sandc.json','w'))
s.model(f'{V2}/block/oakp.json',V2); s.model(f'{V2}/block/particle_board.json',V2,move=shift(18,0,0)); s.model(f'{V2}/block/sandc.json',V2,move=shift(36,0,0))
W.paste(ao_image(s),(220,30)); d.text((300,330),'sand                    Particle Board              oak planks',fill=(0,0,0))
def slot(x,y,img=None,n=None):
    d.rectangle((x,y,x+52,y+52),fill=(55,55,55)); d.rectangle((x+2,y+2,x+52,y+52),fill=(255,255,255)); d.rectangle((x+2,y+2,x+50,y+50),fill=(139,139,139))
    if img: t=img.resize((48,48),Image.NEAREST); W.paste(t,(x+3,y+3),t)
    if n: d.text((x+36,y+36),str(n),fill=(255,255,255))
pb_icon=s.img if False else None
from PIL import Image as I
pbi=I.open(f'{TX}/particle_board.png').convert('RGBA'); oak=I.open(V+'block/oak_planks.png').convert('RGBA')
for k,(src,res,n) in enumerate(((im,pbi,2),(pbi,oak,2))):
    x0=40+k*720; y0=380
    for i in range(3):
        for j in range(3): slot(x0+i*56,y0+j*56,src if (i<2 and j<2) else None)
    d.polygon([(x0+190,y0+70),(x0+240,y0+70),(x0+240,y0+58),(x0+262,y0+84),(x0+240,y0+110),(x0+240,y0+98),(x0+190,y0+98)],fill=(198,198,198))
    slot(x0+290,y0+56,res,n)
    d.text((x0,y0+180),['4 Sawdust make 2 Particle Board','4 Particle Board make 2 oak planks'][k],fill=(0,0,0))
W.save('/mnt/project-files/aof-previews/industry/rework/sawdust_particle_board_v1.png'); print('ok')

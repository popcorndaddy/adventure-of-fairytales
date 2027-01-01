from base import *
from PIL import Image, ImageDraw
B='/home/user/b1/models'
def blk(s,path,root,dx,dy=0,dz=0,textures=None):
    s.model(path,root,move=shift(dx,dy,dz),textures=textures)
# 1: Emberforge -> flywheel -> shafts -> gearbox -> iron shaft -> press
s=Scene(ROOT,scale=7,size=(1100,520),centre=(48,8,8),yaw=35,pitch=28)
blk(s,f'{MR}/block/ember_boiler_on.json',MR,0)
blk(s,f'{B}/block/flywheel.json',B,16)
blk(s,f'{B}/block/wood_shaft.json',B,32); blk(s,f'{B}/block/wood_shaft.json',B,48)
blk(s,f'{B}/block/gearbox.json',B,64)
blk(s,f'{B}/block/iron_shaft.json',B,80)
blk(s,f'{MR}/block/mechanical_press.json',MR,96)
s.image().save('chain.png')
# 2: close-ups
ims=[]
for n,dx in [('flywheel',0),('gearbox',0),('wood_shaft',0),('iron_shaft',0)]:
    s=Scene(ROOT,scale=(13 if n=='gearbox' else 20),size=(360,360)); blk(s,f'{B}/block/{n}.json',B,0); ims.append(s.image())
W=Image.new('RGB',(1440,360)); [W.paste(im,(i*360,0)) for i,im in enumerate(ims)]; W.save('parts.png')
# 3: pipe tiers + fluid pipe
ims=[]
for n in ['copper','emberbrass','moonsilver','cinderite','voidstone']:
    s=Scene(ROOT,scale=16,size=(300,300))
    t={'aof_industry:block/item_pipe':f'b1:item_pipe_{n}'}
    for m in ['item_pipe_core','item_pipe_arm','item_pipe_glass']: blk(s,f'{MR}/block/{m}.json',MR,0,textures=t)
    ims.append(s.image())
s=Scene(ROOT,scale=16,size=(300,300)); blk(s,f'{B}/block/fluid_pipe.json',B,0); ims.append(s.image())
W=Image.new('RGB',(1800,330),(139,139,139)); d=ImageDraw.Draw(W)
for i,(im,l) in enumerate(zip(ims,['Copper','Emberbrass','Moonsilver','Cinderite','Voidstone','Fluid Pipe (water)'])):
    W.paste(im,(i*300,0)); d.text((i*300+110,305),l,fill=(0,0,0))
W.save('pipes.png')
print('render ok')

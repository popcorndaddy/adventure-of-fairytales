import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'; B1='/home/user/b1/models'
def blk(s,path,root,dx,dy=0,dz=0,textures=None): s.model(path,root,move=shift(dx,dy,dz),textures=textures)
s=Scene(ROOT,scale=10,size=(1760,540),centre=(56,8,8),yaw=-35,pitch=28)
blk(s,f'{MR}/block/ember_boiler_on.json',MR,0)
blk(s,f'{V2}/block/flywheel.json',V2,16)
blk(s,f'{V2}/block/wood_shaft.json',V2,32); blk(s,f'{V2}/block/wood_shaft.json',V2,48)
blk(s,f'{V2}/block/gearbox.json',V2,64)
blk(s,f'{V2}/block/iron_shaft.json',V2,80)
blk(s,f'{MR}/block/mechanical_press.json',MR,96)
chain=ao_image(s)
def one(path,root,scale=20,size=(360,360),**k):
    s=Scene(ROOT,scale=scale,size=size,**k); s.model(path,root); return ao_image(s)
names=['flywheel','gearbox','wood_shaft','iron_shaft','fluid_pipe']
parts=[one(f'{V2}/block/{n}.json',V2,scale=(14 if n=='gearbox' else 19),yaw=(62 if n=='flywheel' else 45)) for n in names]
before=[one(f'{B1}/block/{n}.json',B1,scale=(14 if n=='gearbox' else 19),size=(360,360),yaw=(62 if n=='flywheel' else 45)) for n in names]
pipes=[]
for n in ['copper','emberbrass','moonsilver','cinderite','voidstone']:
    s=Scene(ROOT,scale=16,size=(300,300)); t={'aof_industry:block/item_pipe':f'b1:item_pipe_{n}'}
    for m in ['item_pipe_core','item_pipe_arm','item_pipe_glass']: blk(s,f'{MR}/block/{m}.json',MR,0,textures=t)
    pipes.append(ao_image(s))
W=Image.new('RGB',(1800,1900),(139,139,139)); d=ImageDraw.Draw(W); k=(0,0,0)
d.text((20,10),'Batch 1 detail pass (v2): the turning line, from the Emberforge (right) through the Flywheel, wooden shafts, Gearbox and iron shaft to the Press (left)  (rendered with the game\'s face shading plus smooth-lighting corner shadows)',fill=k)
W.paste(chain,(20,30))
d.text((20,565),'v2, close up',fill=k); [W.paste(im,(i*360,585)) for i,im in enumerate(parts)]
for i,l in enumerate(['Flywheel','Gearbox','Wooden Shaft','Iron Shaft','Fluid Pipe (water)']): d.text((i*360+130,945),l,fill=k)
d.text((20,975),'v1 (first look), for comparison',fill=k); [W.paste(im.resize((240,240),Image.NEAREST),(i*360+60,995)) for i,im in enumerate(before)]
d.text((20,1255),'Item Pipe tiers with the new shading: Copper, Emberbrass, Moonsilver, Cinderite, Voidstone',fill=k)
[W.paste(im,(i*300+150,1275)) for i,im in enumerate(pipes)]
# vanilla references at the same scale
refs=[]
VM='/home/user/b1/refm/block'
for n in ['stripped_spruce_log','spruce_planks','iron_block','cut_copper','copper_block']:
    try: refs.append(one(f'{VM}/{n}.json','/home/user/b1/refm',scale=10,size=(260,260)))
    except Exception as e: print('ref',n,e)
d.text((20,1590),'Vanilla references at play distance',fill=k); [W.paste(im,(i*300+150,1610)) for i,im in enumerate(refs)]
W.save('/mnt/project-files/aof-previews/industry/rework/batch1_power_and_pipes_v2.png'); print('saved')

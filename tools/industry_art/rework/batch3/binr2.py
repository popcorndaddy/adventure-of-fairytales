import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/bins2.py').read())
from base import *
from PIL import ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
IT={1:['minecraft:item/iron_ingot'],2:['minecraft:block/cobblestone','minecraft:item/wheat'],4:['minecraft:item/redstone','minecraft:item/coal','minecraft:item/bone','minecraft:item/string']}
W=Image.new('RGB',(1500,860),(139,139,139)); d=ImageDraw.Draw(W); k=(0,0,0)
d.text((10,6),'Storage Bins v2 (cabinets with drawers): 1, 2 and 4 compartments (any wood; oak, spruce and dark oak shown), items shown in each bin, brass count label on the lip',fill=k)
x=0
for n in (1,2,4):
    for w in ('oak','spruce','dark_oak'):
        nm=model2(n,w,None,IT[n]); s=Scene(ROOT,scale=9.5,size=(165,190),centre=(8,8,8),yaw=-30,pitch=22); s.model(f'{V2}/block/{nm}.json',V2)
        W.paste(ao_image(s),(x,30)); x+=166
d.text((10,230),'Upgrade trims on a spruce 4-bin: plain, iron, emberbrass, moonsilver, runesteel, voidstone',fill=k)
for i,tr in enumerate([None,'iron','emberbrass','moonsilver','runesteel','voidstone']):
    nm=model2(4,'spruce',tr,IT[4]); s=Scene(ROOT,scale=13,size=(245,260),centre=(8,8,8),yaw=-30,pitch=22); s.model(f'{V2}/block/{nm}.json',V2)
    W.paste(ao_image(s),(i*248,250)); d.text((i*248+90,510),(tr or 'plain').title(),fill=k)
d.text((10,535),'A wall of mixed bins at play distance',fill=k)
s=Scene(ROOT,scale=6,size=(900,300),centre=(24,16,8),yaw=-25,pitch=15)
wall=[(1,'spruce',None),(2,'spruce','iron'),(4,'spruce','emberbrass'),(4,'oak',None),(2,'dark_oak','moonsilver'),(1,'oak','iron')]
for i,(n,w,tr) in enumerate(wall):
    nm=model2(n,w,tr,IT[n]); s.model(f'{V2}/block/{nm}.json',V2,move=shift((i%3)*16,(i//3)*16,0))
W.paste(ao_image(s),(300,555))
W.save('/mnt/project-files/aof-previews/industry/rework/batch3_bins_v2.png')
# the drawer sliding out a little when used: closed, halfway, out
from PIL import ImageDraw
A=Image.open('/mnt/project-files/aof-previews/industry/rework/batch3_bins_v2.png'); d=ImageDraw.Draw(A)
for j,o in enumerate((None,0)):
    nm=model2(4,'spruce','emberbrass',IT[4],out=o); s=Scene(ROOT,scale=10,size=(220,240),centre=(8,8,6),yaw=-35,pitch=22); s.model(f'{V2}/block/{nm}.json',V2)
    A.paste(ao_image(s),(1000+j*230,560))
d.text((1000,810),'Use: the drawer slides out a little, then back (closed / out)',fill=(0,0,0))
A.save('/mnt/project-files/aof-previews/industry/rework/batch3_bins_v2.png')

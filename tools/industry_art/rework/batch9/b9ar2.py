"""Batch 9 fixes (owner 31 Dec 15:17): more detail on plating, checker plate and pillar, rivets that stand out,
a slightly lower railing, and the Metal Cutter as a two-block bench."""
import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from zview import shift
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
MET=['iron','copper','gold','emberbrass','moonsilver','steel','runesteel']
P=['plating','riveted','check','pillar']
def cube(n,sc=4,yaw=40,size=(120,118),centre=(8,8,8)):
    s=Scene(ROOT,scale=sc,size=size,centre=centre,yaw=yaw,pitch=28); s.model(f'{V2}/block/{n}.json',V2); return ao_image(s)
W=Image.new('RGB',(1600,1120),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),'Plating, riveted, checker plate and pillar, redrawn with more detail (the other blocks were approved):',fill=(0,0,0))
for j,p in enumerate(P): d.text((110+j*125+30,22),{'check':'checker plate'}.get(p,p),fill=(0,0,0))
for i,m in enumerate(MET):
    d.text((10,40+i*112+50),m.capitalize(),fill=(0,0,0))
    for j,p in enumerate(P): W.paste(cube(f'mc_{m}_{p}',size=(120,112)),(110+j*125,36+i*112))
x0=640; d.text((x0,22),'Close up at 6x (iron, copper, emberbrass, runesteel):',fill=(0,0,0))
for i,m in enumerate(['iron','copper','emberbrass','runesteel']):
    for j,p in enumerate(P+['pillar_top']):
        im=Image.open(f'/home/user/b1/v2/tex/mc_{m}_{p}.png').convert('RGBA').resize((96,96),Image.NEAREST); W.paste(im,(x0+j*102,40+i*102),im)
y=470; d.text((x0,y),'Railing, now a little lower (13.5 of 16), on a catwalk:',fill=(0,0,0))
for k,yaw in enumerate((35,-145)):
    sc=Scene(ROOT,scale=3,size=(250,170),centre=(16,12,16),yaw=yaw,pitch=28)
    for x in (0,16,32): sc.model(f'{V2}/block/catwalk_iron.json',V2,move=shift(x,16,0)); sc.model(f'{V2}/block/railing_iron.json',V2,move=shift(x,18,0))
    sc.model(f'{V2}/block/catwalk_stairs_iron.json',V2,move=shift(16,0,16))
    for x in (0,32): sc.model(f'{V2}/block/mc_iron_riveted.json',V2,move=shift(x,0,0))
    W.paste(ao_image(sc),(x0+k*260,y+16))
y=830; d.text((10,y),'Metal Cutter, a two-block bench: a steel saw blade rising through a slot in the top, a crank wheel on the front that raises it,',fill=(0,0,0))
d.text((10,y+14),'a bench vise on the left half, braced legs and a shelf of offcuts. Placed like a bed: it takes two blocks side by side.',fill=(0,0,0))
for k,yaw in enumerate((30,-150,75)):
    s=Scene(ROOT,scale=7,size=(330,250),centre=(16,9,8),yaw=yaw,pitch=26); s.model(f'{V2}/block/metal_cutter.json',V2); W.paste(ao_image(s),(10+k*335,y+34))
W=W.crop((0,0,1600,y+290)); W.save('/mnt/project-files/aof-previews/industry/rework/batch9_fixes.png'); print(W.size)

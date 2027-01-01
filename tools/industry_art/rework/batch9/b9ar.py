import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
MET=['iron','copper','gold','emberbrass','moonsilver','steel','runesteel']
def cube(n,sc=5,yaw=40,size=(130,150)):
    s=Scene(ROOT,scale=sc,size=size,centre=(8,8,8),yaw=yaw,pitch=28); s.model(f'{V2}/block/{n}.json',V2); return ao_image(s)
W=Image.new('RGB',(1600,1660),(139,139,139)); d=ImageDraw.Draw(W)
y=6; d.text((10,y),'Metal Cutter blocks: the six patterns (plating, riveted, cut, checker plate, tiles, pillar), drawn once by hand and given each metal\'s own colours.',fill=(0,0,0)); y+=16
for j,p in enumerate(['plating','riveted','cut','check','tiles','pillar']):
    d.text((150+j*130+20,y),{'check':'checker plate'}.get(p,p),fill=(0,0,0))
y+=14
for i,m in enumerate(MET):
    d.text((10,y+i*118+50),m.capitalize(),fill=(0,0,0))
    for j,p in enumerate(['plating','riveted','cut','check','tiles','pillar']):
        W.paste(cube(f'mc_{m}_{p}',sc=4,size=(120,118)),(140+j*130,y+i*118))
# a close look at the textures themselves, 6x, on Minecraft grey
x0=950; d.text((x0,22),'Close up (iron, emberbrass, runesteel with its rune mark):',fill=(0,0,0))
for i,m in enumerate(['iron','emberbrass','runesteel']):
    for j,p in enumerate(['plating','riveted','cut','check','tiles','pillar']):
        im=Image.open(f'/home/user/b1/v2/tex/mc_{m}_{p}.png').convert('RGBA').resize((96,96),Image.NEAREST)
        W.paste(im,(x0+j*104,40+i*104),im)
d.text((x0,360),'Create\'s brass, zinc and Tinkers\' and Twilight Forest\'s metals get the same six,',fill=(0,0,0))
d.text((x0,374),'each in colours taken from its own block, by tag, so any mod\'s metal works.',fill=(0,0,0))
y=y+7*118+10
d.text((10,y),'Grates (walkable, see-through):',fill=(0,0,0)); y+=14
for i,m in enumerate(['iron','copper','gold','emberbrass','moonsilver','steel']): W.paste(cube(f'mc_{m}_grate',sc=4,size=(120,120)),(10+i*125,y))
d.text((780,y-14),'Catwalk, railing and catwalk stairs, built together (iron), plus the copper set:',fill=(0,0,0))
from zview import shift
for k,yaw in enumerate((35,-145)):
    sc=Scene(ROOT,scale=3,size=(250,180),centre=(16,12,16),yaw=yaw,pitch=28)
    for x in (0,16,32):
        sc.model(f'{V2}/block/catwalk_iron.json',V2,move=shift(x,16,0)); sc.model(f'{V2}/block/railing_iron.json',V2,move=shift(x,18,0))
    sc.model(f'{V2}/block/catwalk_stairs_iron.json',V2,move=shift(16,0,16))
    for x in (0,32): sc.model(f'{V2}/block/mc_iron_riveted.json',V2,move=shift(x,0,0))
    W.paste(ao_image(sc),(780+k*255,y+2))
for i,n in enumerate(['catwalk_copper','railing_copper','catwalk_stairs_copper']):
    W.paste(cube(n,sc=3,size=(95,120),yaw=130 if 'stairs' in n else 40),(1295+i*100,y))
y+=190
d.text((10,y),'Resonant Slate (from vanilla deepslate, with resonance veins; the chiseled one carries a tuning-fork mark):',fill=(0,0,0)); y+=14
for i,n in enumerate(['raw','cobbled','polished','bricks','tiles','chiseled']): W.paste(cube(f'rslate_{n}',sc=4,size=(120,120)),(10+i*125,y))
d.text((780,y-14),'Framed glass:',fill=(0,0,0))
for i,m in enumerate(['iron','copper','gold','emberbrass','moonsilver','steel']): W.paste(cube(f'mc_{m}_glass',sc=4,size=(120,120)),(780+i*125,y))
y+=130
d.text((10,y),'Lamps, off and on:',fill=(0,0,0)); y+=14
for i,m in enumerate(['iron','copper','emberbrass','moonsilver']):
    W.paste(cube(f'mc_{m}_lamp',sc=4,size=(120,120)),(10+i*250,y)); W.paste(cube(f'mc_{m}_lamp_on',sc=4,size=(120,120)),(130+i*250,y))
d.text((1020,y-14),'Metal Cutter (from vanilla\'s stonecutter):',fill=(0,0,0))
W.paste(cube('metal_cutter',sc=6,size=(170,150)),(1020,y)); W.paste(cube('metal_cutter',sc=6,size=(170,150),yaw=-140),(1200,y))
W=W.crop((0,0,1600,y+160)); W.save('/mnt/project-files/aof-previews/industry/rework/batch9_building_blocks.png'); print(W.size)

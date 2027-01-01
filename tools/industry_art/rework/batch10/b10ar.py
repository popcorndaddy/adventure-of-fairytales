import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
MODS=['brass (Create)','zinc (Create)','cobalt (Tinkers\')','manyullyn (Tinkers\')','ironwood (Twilight)','knightmetal (Twilight)',
      'zanite (Aether)','gravitite (Aether)','silver (Ice and Fire)','dragonsteel (Ice and Fire)']
P=['plating','riveted','cut','check','tiles','pillar']
W=Image.new('RGB',(1640,1500),(139,139,139)); d=ImageDraw.Draw(W)
def lab(x,y,t): d.text((x,y),t,fill=(0,0,0))
def cube(n,sc=3,size=(84,84)):
    s=Scene(ROOT,scale=sc,size=size,centre=(8,8,8),yaw=40,pitch=28); s.model(f'{V2}/block/{n}.json',V2); return ao_image(s)
lab(10,6,'Other mods\' metals in the Metal Cutter: the same six approved patterns, each in its metal\'s colours (Create\'s from its own blocks; the rest close matches until checked against the jars).')
for j,p in enumerate(P): lab(200+j*88,22,{'check':'checker'}.get(p,p))
for i,m in enumerate(MODS):
    key=m.split(' ')[0]; y=36+i*86; lab(10,y+36,m)
    for j,p in enumerate(P): W.paste(cube(f'mm_{key}_{p}'),(190+j*88,y))
x0=760; lab(x0,22,'Items, at 8x and true size:')
for i,(n,t) in enumerate([('gear_fragment','Gear Fragment'),('lost_blueprint','Lost Blueprint'),('old_cylinder','Old Cylinder'),('tea_herbal','Herbal Tea')]):
    im=Image.open(f'/home/user/b1/v2/tex/{n}.png').convert('RGBA'); big=im.resize((128,128),Image.NEAREST); x=x0+i*215
    W.paste(big,(x,40),big); sm=im.resize((16,16),Image.NEAREST) if im.size[0]!=16 else im; W.paste(sm,(x+136,150),sm); lab(x,172,t)
lab(x0,196,'Gear Fragment: the Emberbrass gear snapped across, the break left bright, a little tarnish and verdigris.')
lab(x0,210,'Lost Blueprint: a blue sheet with a gear drawn on it and its corner curling over. Old Cylinder: a tarnished, cracked cylinder.')
y=900; lab(10,y,'Snow Globes of the pack\'s other worlds (each only when that mod is installed):')
for i,(n,t) in enumerate([('twilight','Twilight Forest'),('aether','The Aether'),('alexs_caves','Alex\'s Caves (Magnetic Caves)'),('bumblezone','The Bumblezone'),('otherside','Deeper and Darker (Otherside)')]):
    s=Scene(ROOT,scale=16,size=(320,320),centre=(8,7.8,8),yaw=35,pitch=20); s.model(f'{V2}/block/snow_globe_{n}.json',V2); W.paste(ao_image(s),(5+i*326,y+16)); lab(15+i*326,y+340,t)
W=W.crop((0,0,1640,y+360)); W.save('/mnt/project-files/aof-previews/industry/rework/batch10_pieces.png'); print(W.size)

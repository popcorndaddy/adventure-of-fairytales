import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; ROOT['b2']='/home/user/b2/tex'; V2='/home/user/b1/v2/models'
W=Image.new('RGB',(1500,600),(139,139,139)); d=ImageDraw.Draw(W); k=(0,0,0)
d.text((10,6),'Ember Smelter redraw, five tiers by trim metal (lit), the copper tier unlit, and the current art',fill=k)
r=rot_y(180)
for i,t in enumerate(['copper','iron','emberbrass','moonsilver','cinderite']):
    s=Scene(ROOT,scale=12,size=(290,320),centre=(8,9,8),yaw=35,pitch=28); s.model(f'{V2}/block/smelter_{t}_on.json',V2)
    W.paste(ao_image(s),(i*295,25)); d.text((i*295+110,335),t.title(),fill=k)
s=Scene(ROOT,scale=8,size=(200,210),centre=(8,9,8),yaw=35,pitch=28); s.model(f'{V2}/block/smelter_copper.json',V2); W.paste(ao_image(s),(20,360)); d.text((60,565),'copper, unlit',fill=k)
s=Scene(ROOT,scale=8,size=(200,210),centre=(8,9,8),yaw=35,pitch=28); s.model(f'{MR}/block/hearth_smelter_on.json',MR); W.paste(ao_image(s),(240,360)); d.text((270,565),'current art',fill=k)
d.text((500,370),'Molten Steel and Molten Runesteel (from vanilla lava, still and flowing; first frames, 3x3)',fill=k)
for j,n in enumerate(['molten_steel','molten_runesteel']):
    for q,kind in enumerate(('still','flow')):
        im=Image.open(f'/home/user/b2/tex/{n}_{kind}.png').convert('RGB'); w=im.width; f0=im.crop((0,0,w,w)).resize((16,16),Image.NEAREST)
        t=Image.new('RGB',(48,48)); [t.paste(f0,(a*16,b*16)) for a in range(3) for b in range(3)]
        W.paste(t.resize((144,144),Image.NEAREST),(500+(j*2+q)*240,395)); d.text((500+(j*2+q)*240,545),f'{n.replace("_"," ")} ({kind})',fill=k)
W.save('/mnt/project-files/aof-previews/industry/rework/batch2_smelter_molten_v1.png')

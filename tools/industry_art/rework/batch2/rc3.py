import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['b2']='/home/user/b2/tex'; M='/home/user/b2/models'
V='/home/user/refs/mca/assets/minecraft/textures/'
W=Image.new('RGB',(1300,480),(139,139,139)); d=ImageDraw.Draw(W); k=(0,0,0)
d.text((10,6),'Cinderite ore v3 (between the first and second designs) and two fuel-shaped Blazing Charges to pick from',fill=k)
for i,n in enumerate(['cinderite_ore','basalt_cinderite_ore']):
    s=Scene(ROOT,scale=5.5,size=(220,220),centre=(24,24,24),yaw=45,pitch=30)
    for a in range(3):
        for b in range(3):
            for c in range(3): s.model(f'{M}/block/{n}.json',M,move=shift(a*16,b*16,c*16))
    W.paste(ao_image(s),(20+i*240,30)); d.text((40+i*240,252),n.replace('_',' ').title(),fill=k)
    W.paste(Image.open(f'/home/user/b2/tex/{n}.png').convert('RGB').resize((128,128),Image.NEAREST),(66+i*240,270))
g=Image.open(V+'block/gilded_blackstone.png').convert('RGB'); W.paste(g.resize((96,96),Image.NEAREST),(500,290)); d.text((500,392),'gilded blackstone',fill=k)
for j,(n,l) in enumerate((('blazing_charge_a','A: Cinder Briquette'),('blazing_charge_b','B: Cinder Lump'))):
    st=Image.open(f'/home/user/b2/tex/{n}.png').convert('RGBA'); im=st.crop((0,0,16,16)); big=im.resize((160,160),Image.NEAREST)
    x=680+j*300; W.paste(big,(x,40),big); W.paste(im,(x+170,40),im); W.paste(st.crop((0,16,16,32)).resize((80,80),Image.NEAREST),(x+170,80),st.crop((0,16,16,32)).resize((80,80),Image.NEAREST))
    d.text((x,210),l,fill=k)
for j,(p,l) in enumerate(((V+'item/brick.png','from vanilla brick'),(V+'item/coal.png','from vanilla coal'))):
    im=Image.open(p).convert('RGBA'); big=im.resize((64,64),Image.NEAREST); W.paste(big,(680+j*300,240),big); d.text((680+j*300,310),l,fill=k)
W.save('/mnt/project-files/aof-previews/industry/rework/batch2_cinderite_v3.png')

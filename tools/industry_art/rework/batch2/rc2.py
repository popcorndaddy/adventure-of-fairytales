import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['b2']='/home/user/b2/tex'; M='/home/user/b2/models'
V='/home/user/refs/mca/assets/minecraft/textures/'; A='/home/user/audit/industry-mod/res/assets/aof_industry/textures/'
W=Image.new('RGB',(1240,470),(139,139,139)); d=ImageDraw.Draw(W); k=(0,0,0)
d.text((10,6),'Cinderite ores v2 (veins from vanilla gilded blackstone) and the new Blazing Charge (from vanilla fire charge, cracks pulse)',fill=k)
for i,n in enumerate(['cinderite_ore','basalt_cinderite_ore']):
    s=Scene(ROOT,scale=5.5,size=(220,220),centre=(24,24,24),yaw=45,pitch=30)
    for a in range(3):
        for b in range(3):
            for c in range(3): s.model(f'{M}/block/{n}.json',M,move=shift(a*16,b*16,c*16))
    W.paste(ao_image(s),(20+i*240,30)); d.text((40+i*240,252),n.replace('_',' ').title(),fill=k)
    W.paste(Image.open(f'/home/user/b2/tex/{n}.png').convert('RGB').resize((128,128),Image.NEAREST),(66+i*240,270))
g=Image.open(V+'block/gilded_blackstone.png').convert('RGB'); W.paste(g.resize((128,128),Image.NEAREST),(500,270)); d.text((500,252),'vanilla gilded blackstone',fill=k)
st=Image.open('/home/user/b2/tex/blazing_charge.png').convert('RGBA')
for f in range(2):
    im=st.crop((0,16*f,16,16*f+16)); big=im.resize((160,160),Image.NEAREST); W.paste(big,(700+f*180,40),big); W.paste(im,(700+f*180,215),im)
    d.text((700+f*180,240),f'Blazing Charge, frame {f+1}',fill=k)
for j,(p,l) in enumerate(((V+'item/fire_charge.png','vanilla fire charge'),(A+'item/ember_charge.png','Ember Charge'))):
    im=Image.open(p).convert('RGBA').crop((0,0,16,16)); big=im.resize((96,96),Image.NEAREST); W.paste(big,(700+j*180,290),big); d.text((700+j*180,392),l,fill=k)
W.save('/mnt/project-files/aof-previews/industry/rework/batch2_cinderite_v2.png')

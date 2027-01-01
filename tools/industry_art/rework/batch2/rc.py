import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['b2']='/home/user/b2/tex'; M='/home/user/b2/models'
V='/home/user/refs/mca/assets/minecraft/textures/'; A='/home/user/audit/industry-mod/res/assets/aof_industry/textures/'
W=Image.new('RGB',(1500,700),(139,139,139)); d=ImageDraw.Draw(W); k=(0,0,0)
d.text((10,6),'Batch 2, group 2: Cinderite. Ores on blackstone and basalt (3x3 wall), beside vanilla Nether gold ore',fill=k)
for i,n in enumerate(['cinderite_ore','basalt_cinderite_ore']):
    s=Scene(ROOT,scale=5.5,size=(220,220),centre=(24,24,24),yaw=45,pitch=30)
    for a in range(3):
        for b in range(3):
            for c in range(3): s.model(f'{M}/block/{n}.json',M,move=shift(a*16,b*16,c*16))
    W.paste(ao_image(s),(20+i*240,30)); d.text((40+i*240,252),n.replace('_',' ').title(),fill=k)
    W.paste(Image.open(f'/home/user/b2/tex/{n}.png').convert('RGB').resize((128,128),Image.NEAREST),(66+i*240,270))
ng=Image.open(V+'block/nether_gold_ore.png').convert('RGB'); W.paste(ng.resize((128,128),Image.NEAREST),(546,270)); d.text((546,252),'vanilla nether gold ore',fill=k)
items=[('cinderite_ingot','emberbrass_ingot'),('raw_cinderite','raw_iron'),('crushed_cinderite','crushed_iron'),('sifted_cinderite','sifted_iron'),('cinderite_plate','iron_plate'),('blazing_charge','ember_charge')]
d.text((10,420),'Items at 8x and true size, with the piece each was made from',fill=k)
for i,(n,src) in enumerate(items):
    x=20+i*245
    im=Image.open(f'/home/user/b2/tex/{n}.png').convert('RGBA').crop((0,0,16,16)); big=im.resize((128,128),Image.NEAREST); W.paste(big,(x,440),big); W.paste(im,(x+140,440),im)
    sp=(V+'item/'+src+'.png') if src=='raw_iron' else (A+'item/'+src+'.png')
    s2=Image.open(sp).convert('RGBA').crop((0,0,16,16)); sb=s2.resize((64,64),Image.NEAREST); W.paste(sb,(x+140,480),sb)
    d.text((x,580),n.replace('_',' '),fill=k); d.text((x+140,550),('same grid as ' if 'ingot' in src else 'from ')+src.replace('_',' '),fill=(40,40,40))
W.save('/mnt/project-files/aof-previews/industry/rework/batch2_cinderite_v1.png')

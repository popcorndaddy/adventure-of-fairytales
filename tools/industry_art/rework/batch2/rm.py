import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['b2']='/home/user/b2/tex'; M='/home/user/b2/models'
VB='/home/user/refs/mca/assets/minecraft/textures/'
blocks=['emberbrass_block','moonsilver_block','steel_block','runesteel_block','cinderite_block','raw_emberstone_block','raw_moonsilver_block','raw_cinderite_block']
W=Image.new('RGB',(1640,820),(139,139,139)); d=ImageDraw.Draw(W); k=(0,0,0)
d.text((10,6),'Batch 2, group 1: metal blocks and raw blocks (recoloured from vanilla gold, iron, netherite and raw iron blocks), shown 3x3 and close',fill=k)
for i,n in enumerate(blocks):
    s=Scene(ROOT,scale=5.5,size=(200,200),centre=(24,24,24),yaw=45,pitch=30)
    for a in range(3):
        for b in range(3):
            for c in range(3): s.model(f'{M}/block/{n}.json',M,move=shift(a*16,b*16,c*16))
    W.paste(ao_image(s),(i*204,30)); d.text((i*204+20,232),n.replace('_',' ').title(),fill=k)
    W.paste(Image.open(f'/home/user/b2/tex/{n}.png').convert('RGB').resize((128,128),Image.NEAREST),(i*204+36,250))
d.text((10,400),'Nuggets on inventory gray, true size and 8x, beside each ingot (current art) and vanilla',fill=k)
items=[('emberbrass_nugget','aof:emberbrass_ingot'),('steel_nugget','aof:steel_ingot'),('runesteel_nugget','aof:runesteel_ingot'),('cinderite_nugget',None),
       ('v:iron_nugget',None),('v:gold_nugget',None)]
I='/home/user/audit/industry-mod/res/assets/aof_industry/textures/item/'
for i,(n,ing) in enumerate(items):
    p=VB+'item/'+n[2:]+'.png' if n.startswith('v:') else f'/home/user/b2/tex/{n}.png'
    im=Image.open(p).convert('RGBA').crop((0,0,16,16))
    x=20+i*270
    W.paste(im.resize((128,128),Image.NEAREST),(x,430),im.resize((128,128),Image.NEAREST))
    W.paste(im,(x+50,370+200),im)
    if ing:
        g=Image.open(I+ing[4:]+'.png').convert('RGBA').crop((0,0,16,16)); W.paste(g.resize((64,64),Image.NEAREST),(x+140,470),g.resize((64,64),Image.NEAREST))
    d.text((x,595),n.replace('v:','vanilla ').replace('_',' '),fill=k)
W.save('/home/user/b2/metals_test.png')

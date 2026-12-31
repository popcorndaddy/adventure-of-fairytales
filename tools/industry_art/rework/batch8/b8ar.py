import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'; IT='/home/user/audit/industry-mod/res/assets/aof_industry/textures/item/'
VI='/home/user/refs/mca/assets/minecraft/textures/item/'
W=Image.new('RGB',(1500,760),(139,139,139)); d=ImageDraw.Draw(W)
items=[('v2','clockwork_shape','Clockwork Shape'),('v2','chain_shape','Chain Shape'),('v2','lens_shape','Lens Shape'),
       ('v2','clockwork','Clockwork'),('v2','cinderite_chain','Cinderite Chain'),('v2','void_lens','Void Lens'),('v2','workshop_notes','Workshop Notes')]
for i,(ns,n,lab) in enumerate(items):
    im=Image.open(f'/home/user/b1/v2/tex/{n}.png').convert('RGBA').resize((128,128),Image.NEAREST)
    bg=Image.new('RGBA',(128,128),(139,139,139,255)); bg.alpha_composite(im); W.paste(bg.convert('RGB'),(14+i*150,24))
    d.text((14+i*150,156),lab,fill=(0,0,0))
d.text((14,6),'Rare shapes and what they make (8x). The shapes start from the mod\'s own Gear Shape; the top lip shows the workshop\'s metal.',fill=(0,0,0))
# true size in slots beside the mod's own shapes and vanilla
row=[f'{IT}gear_shape.png',f'{IT}wire_shape.png']+[f'/home/user/b1/v2/tex/{n}.png' for _,n,_ in items]+[VI+'chain.png',VI+'paper.png',f'{IT}emberbrass_gear.png']
for i,p in enumerate(row):
    x=14+i*38; d.rectangle((x,190,x+35,225),fill=(139,139,139),outline=(55,55,55))
    im=Image.open(p).convert('RGBA').resize((32,32),Image.NEAREST); bg=Image.new('RGBA',(32,32),(139,139,139,255)); bg.alpha_composite(im); W.paste(bg.convert('RGB'),(x+2,192))
d.text((14,232),'In slots at game size: Gear and Wire Shapes, the seven new items, then vanilla chain and paper and the Emberbrass Gear.',fill=(0,0,0))
for j,(n,lab) in enumerate((('toolsmith_villager','Vanilla toolsmith'),('artificer_villager','Artificer'))):
    for k,yaw in enumerate((20,-160)):
        s=Scene(ROOT,scale=9,size=(220,340),centre=(8,16,8),yaw=yaw,pitch=12); s.model(f'{V2}/block/{n}.json',V2)
        W.paste(ao_image(s),(14+(j*2+k)*230,270))
    d.text((14+j*460,262),lab+' (front and back)',fill=(0,0,0))
sk=Image.open('/home/user/b1/v2/tex/artificer.png').convert('RGBA').resize((256,256),Image.NEAREST); bg=Image.new('RGBA',(256,256),(120,120,120,255)); bg.alpha_composite(sk)
W.paste(bg.convert('RGB'),(960,270)); d.text((960,530),'Artificer profession layer (4x)',fill=(0,0,0))
W.save('/tmp/b8a.png'); print('ok')

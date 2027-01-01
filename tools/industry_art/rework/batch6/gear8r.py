import sys, math; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/gear8.py').read())
from PIL import ImageDraw
W=Image.new('RGB',(1560,640),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),'Gear v3, each from a full vanilla item (8x, true size, and the vanilla item it started from).',fill=(0,0,0))
its=[('builders_wand',"Builder's Wand",'brush'),('grapple','Grapple','lead'),('void_grapple','Voidstone Grapple','lead'),('tool_belt','Tool Belt','lead'),('parts_pouch','Parts Pouch','bundle_filled')]
for k,(n,lab,ref) in enumerate(its):
    im=Image.open(f'{TX}/{n}.png').convert('RGBA'); x=30+(k%3)*250; y=40+(k//3)*290
    d.rectangle((x-6,y-6,x+134,y+134),fill=(198,198,198)); b=im.resize((128,128),Image.NEAREST); W.paste(b,(x,y),b)
    for j,src in enumerate((im,Image.open(VI+ref+'.png').convert('RGBA').crop((0,0,16,16)))):
        sx,sy=x+150,y+10+j*60; d.rectangle((sx-1,sy-1,sx+34,sy+34),fill=(55,55,55)); d.rectangle((sx,sy,sx+34,sy+34),fill=(139,139,139))
        sm=src.resize((32,32),Image.NEAREST); W.paste(sm,(sx+1,sy+1),sm)
    d.text((x+192,y+20),'ours',fill=(0,0,0)); d.text((x+192,y+80),'vanilla',fill=(0,0,0)); d.text((x,y+142),lab,fill=(0,0,0))
# the wheel over a world view: faint backdrop, round mostly-see-through slots, no text
V_=('/home/user/refs/mca/assets/minecraft/textures/block/')
bg=Image.new('RGBA',(560,560)); g=Image.open(V_+'grass_block_side.png').convert('RGBA').resize((80,80),Image.NEAREST); st_=Image.open(V_+'stone.png').convert('RGBA').resize((80,80),Image.NEAREST)
for i in range(7):
    for j in range(7): bg.paste(g if j<3 else st_,(i*80,j*80))
ov=Image.new('RGBA',(560,560),(0,0,0,0)); o=ImageDraw.Draw(ov); cx=cy=280; R=180
o.ellipse((cx-R-55,cy-R-55,cx+R+55,cy+R+55),fill=(10,10,16,45))
names=['torch','bread','iron_sword','water_bucket','iron_pickaxe','iron_shovel']
for k,n in enumerate(names):
    a=math.radians(-90+k*60); x,y=int(cx+R*math.cos(a)),int(cy+R*math.sin(a)); sel=(k==4)
    o.ellipse((x-46,y-46,x+46,y+46),fill=(255,255,255,70) if sel else (20,20,28,70),outline=(255,255,255,220) if sel else (230,230,240,110),width=3)
bg=Image.alpha_composite(bg,ov)
for k,n in enumerate(names):
    a=math.radians(-90+k*60); x,y=int(cx+R*math.cos(a)),int(cy+R*math.sin(a))
    src=V_+'torch.png' if n=='torch' else VI+n+'.png'; im=Image.open(src).convert('RGBA').resize((64,64),Image.NEAREST); bg.alpha_composite(im,(x-32,y-32))
W.paste(bg.convert('RGB'),(990,50))
W.save('/tmp/gear8.png'); print('ok')

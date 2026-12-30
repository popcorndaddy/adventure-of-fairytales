import sys, math; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/gear6.py').read())
from PIL import ImageDraw
W=Image.new('RGB',(1500,620),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),"Batch 6, gear made at the anvil (8x and true size). Right: the Tool Belt's wheel, opened with a key.",fill=(0,0,0))
its=[('builders_wand',"Builder's Wand"),('grapple','Grapple'),('void_grapple','Voidstone Grapple'),('tool_belt','Tool Belt'),('parts_pouch','Parts Pouch')]
for k,(n,lab) in enumerate(its):
    im=Image.open(f'{TX}/{n}.png').convert('RGBA'); x=30+(k%3)*230; y=40+(k//3)*280
    d.rectangle((x-6,y-6,x+134,y+134),fill=(198,198,198)); b=im.resize((128,128),Image.NEAREST); W.paste(b,(x,y),b)
    sx,sy=x+40,y+150; d.rectangle((sx-1,sy-1,sx+34,sy+34),fill=(55,55,55)); d.rectangle((sx,sy,sx+34,sy+34),fill=(139,139,139))
    sm=im.resize((32,32),Image.NEAREST); W.paste(sm,(sx+1,sy+1),sm); d.text((x,y+195),lab,fill=(0,0,0))
cx,cy,R=1120,320,170
d.ellipse((cx-R-30,cy-R-30,cx+R+30,cy+R+30),fill=(40,40,48))
names=['torch','bread','iron_sword','water_bucket','iron_pickaxe','iron_shovel']
for k,n in enumerate(names):
    a=math.radians(-90+k*60); x,y=int(cx+R*math.cos(a)),int(cy+R*math.sin(a))
    sel=(k==4)
    d.rectangle((x-40,y-40,x+40,y+40),fill=(198,198,198) if sel else (139,139,139),outline=(255,255,255) if sel else (55,55,55),width=4)
    src=V+('block/torch.png' if n=='torch' else f'item/{n}.png'); im=Image.open(src).convert('RGBA').resize((64,64),Image.NEAREST); W.paste(im,(x-32,y-32),im)
d.text((cx-70,cy-6),'Tool Belt: move to pick',fill=(230,230,230))
W.save('/tmp/gear6.png'); print('ok')

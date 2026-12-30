import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/void5.py').read())
from base import *
from PIL import ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'; M=lambda n:f'{V2}/block/{n}.json'
W=Image.new('RGB',(1600,900),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),'Batch 5, Voidstone: ore in end stone (every face), shard and Void Pouch; two Void Link pairs told apart by their dyed gems; the Void-bound Ember Smelter.',fill=(0,0,0))
s=Scene(ROOT,scale=11,size=(520,360),centre=(16,8,8),yaw=-30,pitch=26)
for (x,n) in ((0,'endc'),(16,'voidstone_ore')): s.model(M(n),V2,move=shift(x,0,0))
W.paste(ao_image(s),(10,30))
for k,(n,lab) in enumerate((('voidstone_shard','Voidstone Shard'),('void_pouch','Void Pouch'))):
    im=Image.open(f'{TX}/{n}.png').convert('RGBA'); x=560+k*200; y=60
    d.rectangle((x-6,y-6,x+134,y+134),fill=(198,198,198)); b=im.resize((128,128),Image.NEAREST); W.paste(b,(x,y),b)
    sx,sy=x+40,y+150; d.rectangle((sx-1,sy-1,sx+34,sy+34),fill=(55,55,55)); d.rectangle((sx,sy,sx+34,sy+34),fill=(139,139,139))
    sm=im.resize((32,32),Image.NEAREST); W.paste(sm,(sx+1,sy+1),sm); d.text((x,y+195),lab,fill=(0,0,0))
s=Scene(ROOT,scale=8,size=(640,380),centre=(40,8,8),yaw=-25,pitch=24)
for k,g in enumerate(('lime_concrete','lime_concrete','magenta_concrete','magenta_concrete')): s.model(M('void_link_'+g),V2,move=shift(k*22,0,0))
W.paste(ao_image(s),(950,30)); d.text((990,400),'Void Links: a lime pair and a magenta pair (dye the gems to tell pairs apart)',fill=(0,0,0))
for k,(n,yaw) in enumerate((('smelter3_voidstone_on',35),('smelter3_cinderite_on',35))):
    s=Scene(ROOT,scale=13,size=(380,420),centre=(8,11,8),yaw=yaw,pitch=24); s.model(M(n),V2); W.paste(ao_image(s),(40+k*400,450))
d.text((60,870),'Ember Smelter, Void-bound (new top tier)',fill=(0,0,0)); d.text((460,870),'Cinderite, the tier below, for comparison',fill=(0,0,0))
W.save('/tmp/void5.png'); print('ok')

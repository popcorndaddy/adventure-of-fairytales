import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/gear10.py').read())
from PIL import ImageDraw
W=Image.new('RGB',(1300,330),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),'Grapple as two items: the gun (empty, then loaded when Grapple Rope is in your inventory) and the rope. Iron and Voidstone guns.',fill=(0,0,0))
its=[('grapple_gun','Grapple Gun'),('grapple_gun_loaded','Grapple Gun, loaded'),('grapple_rope','Grapple Rope'),('void_grapple_gun','Voidstone Grapple Gun'),('void_grapple_gun_loaded','Voidstone, loaded')]
for k,(n,lab) in enumerate(its):
    im=Image.open(f'{TX}/{n}.png').convert('RGBA'); x=30+k*250; y=40
    d.rectangle((x-6,y-6,x+134,y+134),fill=(198,198,198)); b=im.resize((128,128),Image.NEAREST); W.paste(b,(x,y),b)
    sx,sy=x+150,y+50; d.rectangle((sx-1,sy-1,sx+34,sy+34),fill=(55,55,55)); d.rectangle((sx,sy,sx+34,sy+34),fill=(139,139,139))
    sm=im.resize((32,32),Image.NEAREST); W.paste(sm,(sx+1,sy+1),sm); d.text((x,y+145),lab,fill=(0,0,0))
W.save('/tmp/gear10.png'); print('ok')

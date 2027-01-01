import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/grap16.py').read())
from PIL import ImageDraw
W=Image.new('RGB',(1500,380),(139,139,139)); d=ImageDraw.Draw(W)
its=[('grapple_gun','Grapple Gun (empty)'),('grapple_gun_loaded','Grapple Gun (loaded)'),('grapple_rope','Grapple Rope'),('void_grapple_gun','Voidstone (empty)'),('void_grapple_gun_loaded','Voidstone (loaded)')]
for k,(n,lab) in enumerate(its):
    im=Image.open(f'{TX}/{n}.png').convert('RGBA'); x=20+k*295; y=20
    d.rectangle((x-6,y-6,x+166,y+166),fill=(198,198,198)); b=im.resize((160,160),Image.NEAREST); W.paste(b,(x,y),b); d.text((x,y+172),lab,fill=(0,0,0))
# true size in a row of slots beside vanilla
row=[('ours',f'{TX}/grapple_gun.png'),('ours',f'{TX}/grapple_gun_loaded.png'),('ours',f'{TX}/grapple_rope.png'),('vanilla',VI+'crossbow_standby.png'),('vanilla',VI+'crossbow_arrow.png'),('vanilla',VI+'lead.png'),('vanilla',VI+'string.png'),('vanilla',VI+'iron_pickaxe.png'),('ours',f'{TX}/void_grapple_gun_loaded.png')]
for k,(lab,p) in enumerate(row):
    x=40+k*40; y=250
    d.rectangle((x-1,y-1,x+34,y+34),fill=(55,55,55)); d.rectangle((x,y,x+34,y+34),fill=(139,139,139))
    im=Image.open(p).convert('RGBA').crop((0,0,16,16)).resize((32,32),Image.NEAREST); W.paste(im,(x+1,y+1),im)
d.text((40,295),'In slots at game size: our empty gun, loaded gun and rope; then vanilla crossbow, loaded crossbow, lead, string, iron pickaxe; then the Voidstone gun.',fill=(0,0,0))
W.save('/tmp/grap16.png'); print('ok')

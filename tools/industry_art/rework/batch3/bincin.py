import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/bins2.py').read())
trim_sheet('bin_trim_cinderite',['0e0607','160a0c','2e1416','45201f','8a3a22','c85a2c','f0803a','ffc890'])
from base import *
from PIL import ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
W=Image.new('RGB',(1100,420),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),'Bin capacity trims in order: Moonsilver x8, Cinderite x16 (new, replaces Runesteel), Voidstone x32.',fill=(0,0,0))
for k,t in enumerate(('moonsilver','cinderite','voidstone')):
    s=Scene(ROOT,scale=14,size=(350,360),centre=(8,8,8),yaw=-30,pitch=22)
    s.model(f'{V2}/block/'+model2(2,'spruce',t,['minecraft:item/iron_ingot','minecraft:item/gold_ingot'])+'.json',V2); W.paste(ao_image(s),(10+k*360,40))
W.save('/mnt/project-files/aof-previews/industry/rework/batch3_bin_cinderite_trim.png'); print('ok')

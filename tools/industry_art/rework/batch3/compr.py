import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/comp.py').read())
from base import *
from PIL import ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
A=Image.open('/home/user/b1/upg_test.png').convert('RGB')
W=Image.new('RGB',(1500,860),(139,139,139)); W.paste(A,(0,0)); d=ImageDraw.Draw(W)
d.text((10,410),'Compacting Bin: three drawers (block, ingot, nugget) and a screw press on top. Spruce and oak, and beside the bins',fill=(0,0,0))
its=['minecraft:block/iron_block','minecraft:item/iron_ingot','minecraft:item/iron_nugget']
for i,(w,yaw) in enumerate((('spruce',-30),('oak',35))):
    nm=compacting(w,its); s=Scene(ROOT,scale=15,size=(380,420),centre=(8,11,8),yaw=yaw,pitch=24); s.model(f'{V2}/block/{nm}.json',V2); W.paste(ao_image(s),(i*390,430))
s=Scene(ROOT,scale=7,size=(600,330),centre=(24,10,8),yaw=-25,pitch=18)
s.model(f'{V2}/block/'+model2(4,'spruce','iron',['minecraft:item/redstone','minecraft:item/coal','minecraft:item/bone','minecraft:item/string'])+'.json',V2)
s.model(f'{V2}/block/compacting_spruce.json',V2,move=shift(16,0,0))
s.model(f'{V2}/block/'+ledger_desk('spruce')+'.json',V2,move=shift(32,0,0)) if 'ledger_desk' in globals() else None
W.paste(ao_image(s),(820,470))
W.save('/mnt/project-files/aof-previews/industry/rework/batch3_upgrades_compacting_v1.png')

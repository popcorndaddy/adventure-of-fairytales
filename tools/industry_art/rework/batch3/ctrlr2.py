import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/ctrl2.py').read())
from base import *
from PIL import ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
W=Image.new('RGB',(1400,470),(139,139,139)); d=ImageDraw.Draw(W); k=(0,0,0)
d.text((10,6),'Bin Controller v2: a ledger desk that records where every item lives. Front, back with the backpack rack, oak',fill=k)
for i,(w,yaw) in enumerate((('spruce',-30),('spruce',150),('oak',-30))):
    nm=ledger_desk(w); s=Scene(ROOT,scale=17,size=(440,420),centre=(8,8,8),yaw=yaw,pitch=28); s.model(f'{V2}/block/{nm}.json',V2); W.paste(ao_image(s),(i*450,30))
W.save('/mnt/project-files/aof-previews/industry/rework/batch3_controller_v2.png')

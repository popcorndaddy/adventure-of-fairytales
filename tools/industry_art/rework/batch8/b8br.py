import sys,json; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; ROOT['minecraft']='/home/user/refs/mca/assets/minecraft/textures'; V2='/home/user/b1/v2/models'
import os
os.makedirs('/home/user/b1/entx/entity/chest',exist_ok=True)
import shutil; shutil.copy('/home/user/refs/ent/chest/normal.png','/home/user/refs/mca/assets/minecraft/textures/entity_chest_normal.png') if False else None
W=Image.new('RGB',(1560,1000),(139,139,139)); d=ImageDraw.Draw(W)
def cut(n,ymax):
    m=json.load(open(f'{V2}/block/{n}.json')); m['elements']=[e for e in m['elements'] if e['from'][1]<ymax*16]; json.dump(m,open(f'{V2}/block/_cut.json','w'))
for i,(n,lab,c,ym) in enumerate((('workshop_overworld','Overworld: Abandoned Workshop',(72,72,56),4),('workshop_nether','Nether: Collapsed Foundry',(72,64,72),4),('workshop_end','End: Void Observatory',(72,70,72),6))):
    s=Scene(ROOT,scale=2.7,size=(520,480),centre=c,yaw=35,pitch=30); s.model(f'{V2}/block/{n}.json',V2); W.paste(ao_image(s),(i*520,20))
    cut(n,ym); s=Scene(ROOT,scale=2.7,size=(520,480),centre=c,yaw=35,pitch=42); s.model(f'{V2}/block/_cut.json',V2); W.paste(ao_image(s),(i*520,505))
    d.text((10+i*520,6),lab,fill=(0,0,0)); d.text((10+i*520,492),lab+', with the roof lifted off to show inside',fill=(0,0,0))
W.save('/tmp/b8b.png'); print('ok')

import sys,json; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; ROOT['minecraft']='/home/user/refs/mca/assets/minecraft/textures'; V2='/home/user/b1/v2/models'
W=Image.new('RGB',(1680,1060),(139,139,139)); d=ImageDraw.Draw(W)
def cut(n,ymax):
    m=json.load(open(f'{V2}/block/{n}.json')); m['elements']=[e for e in m['elements'] if e['from'][1]<ymax*16]; json.dump(m,open(f'{V2}/block/_cut.json','w'))
for i,(n,lab,c,ym) in enumerate((('workshop_overworld2','Overworld: Abandoned Workshop',(104,60,40),4),('workshop_nether2','Nether: Collapsed Foundry',(88,60,56),4.9),('workshop_end2','End: Void Observatory',(64,70,64),6))):
    s=Scene(ROOT,scale=1.9 if i==0 else 2.2,size=(560,510),centre=c,yaw=35,pitch=30); s.model(f'{V2}/block/{n}.json',V2); W.paste(ao_image(s),(i*560,20))
    cut(n,ym); s=Scene(ROOT,scale=1.9 if i==0 else 2.2,size=(560,510),centre=c,yaw=35,pitch=45); s.model(f'{V2}/block/_cut.json',V2); W.paste(ao_image(s),(i*560,540))
    d.text((10+i*560,6),lab,fill=(0,0,0)); d.text((10+i*560,527),lab+', roof lifted off',fill=(0,0,0))
W.save('/tmp/b8d.png'); print('ok')

import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
W=Image.new('RGB',(1500,620),(139,139,139)); d=ImageDraw.Draw(W); k=(0,0,0)
d.text((10,6),'Ember Smelter v3 (round crucible kiln, pours into a mould): the five tiers lit, close up; then unlit, from behind, and at play distance',fill=k)
for i,t in enumerate(['copper','iron','emberbrass','moonsilver','cinderite']):
    s=Scene(ROOT,scale=11,size=(290,340),centre=(8,11,8),yaw=35,pitch=24); s.model(f'{V2}/block/smelter3_{t}_on.json',V2)
    W.paste(ao_image(s),(i*295,25)); d.text((i*295+110,355),t.title(),fill=k)
for j,(n,yaw,sc) in enumerate((('smelter3_iron',35,8),('smelter3_iron_on',-140,8),('smelter3_iron_on',35,4))):
    s=Scene(ROOT,scale=sc,size=(240,240),centre=(8,11,8),yaw=yaw,pitch=24); s.model(f'{V2}/block/{n}.json',V2); W.paste(ao_image(s),(40+j*260,375))
W.save('/mnt/project-files/aof-previews/industry/rework/batch2_smelter_v3.png')

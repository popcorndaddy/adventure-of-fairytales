import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/rq4.py').read())
from base import *
from PIL import ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
M=lambda n:f'{V2}/block/{n}.json'
W=Image.new('RGB',(1600,980),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),'Rune Table with its four Rune Pedestals, during a ritual (glyphs lit). Items float on the pedestals in game.',fill=(0,0,0))
s=Scene(ROOT,scale=6.5,size=(760,460),centre=(40,8,40),yaw=-35,pitch=30)
s.model(M('rtable_lit'),V2,move=shift(32,0,32))
for (i,j) in ((0,0),(4,0),(0,4),(4,4)): s.model(M('rpedestal'),V2,move=shift(i*16,0,j*16))
W.paste(ao_image(s),(10,30))
s=Scene(ROOT,scale=15,size=(380,420),centre=(8,7,8),yaw=-30,pitch=24); s.model(M('rtable'),V2); W.paste(ao_image(s),(780,30))
s=Scene(ROOT,scale=15,size=(380,420),centre=(8,8,8),yaw=-30,pitch=18); s.model(M('qctrl_lit'),V2); W.paste(ao_image(s),(1190,30))
d.text((790,452),'Rune Table, at rest',fill=(0,0,0)); d.text((1200,452),'Quarry Controller (working)',fill=(0,0,0))
d.text((10,500),'Quarry Pillars by tier: Steel, Moonsilver, Cinderite, Voidstone (running, glyph lit). The weakest pillar sets the tier.',fill=(0,0,0))
for k,t in enumerate(('steel','moonsilver','cinderite','voidstone')):
    s=Scene(ROOT,scale=17,size=(380,440),centre=(8,12,8),yaw=-30,pitch=18); s.model(M(f'qpillar_{t}_lit'),V2); s.model(M('qp_crys'),V2,move=shift(0,13,0))
    W.paste(ao_image(s),(10+k*395,520)); d.text((20+k*395,955),t.capitalize(),fill=(0,0,0))
W.save('/tmp/rq4.png'); print('ok')

import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/core4.py').read())
from base import *
from PIL import ImageDraw
import math
def rot_x(deg,cy=8,cz=8):
    a=math.radians(deg); c,s_=math.cos(a),math.sin(a)
    return lambda p:(p[0],cy+(p[1]-cy)*c-(p[2]-cz)*s_,cz+(p[1]-cy)*s_+(p[2]-cz)*c)
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
W=Image.new('RGB',(1600,900),(139,139,139)); d=ImageDraw.Draw(W)
def struct(lit,s,t=0):
    M=lambda n:f'{V2}/block/{n}.json'
    for i in range(5):
        for j in range(5): s.model(M('core4_flag'),V2,move=shift(i*16,-16,j*16))
    s.model(M('core4_centre'+('_lit' if lit else '')),V2,move=shift(32,0,32))
    for (i,j),g in zip(((0,0),(4,0),(0,4),(4,4)),('ro','cu','po','rd')):
        s.model(M('core4_pylon'+('_lit' if lit else '')),V2,move=shift(i*16,0,j*16))
        s.model(M('core4_gem_'+g),V2,move=shift(i*16,(13 if lit else 8.5),j*16))
    if lit:
        s.model(M('core4_crystal'),V2,move=shift(32,22,32))
        for n,(ax,ang) in enumerate((('x',28),('z',-35),('x',-55))):
            s.model(M(f'core4_ring{n}_lit'),V2,move=chain(rot_x(ang) if ax=='x' else rot_z(ang),shift(32,22,32)))
    else:
        s.model(M('core4_crystal'),V2,move=shift(32,12.5,32))
        for n in range(3): s.model(M(f'core4_ring{n}'),V2,move=shift(32,-7.3,32))
for k,lit in enumerate((False,True)):
    s=Scene(ROOT,scale=6.5,size=(790,620),centre=(40,4,40),yaw=-35,pitch=28); struct(lit,s); W.paste(ao_image(s),(k*800,20))
d.text((10,6),'Rune Core redrawn: asleep (left), awake (right). Same Armillary shapes, new stone, brass, Runesteel and crystal. Pylons hold Rough, Cut, Polished and Radiant gems.',fill=(0,0,0))
for k,(n,yaw) in enumerate((('core4_centre_lit',-30),('core4_pylon',-30),('core4_flag',-30))):
    s=Scene(ROOT,scale=13,size=(380,300),centre=(8,8,8),yaw=yaw,pitch=22); s.model(f'{V2}/block/{n}.json',V2); W.paste(ao_image(s),(30+k*400,620))
W.save('/tmp/core4.png'); print('ok')

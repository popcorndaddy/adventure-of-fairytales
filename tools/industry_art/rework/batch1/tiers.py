from PIL import Image
import numpy as np, colorsys
src=Image.open('/home/user/audit/industry-mod/res/assets/aof_industry/textures/block/item_pipe.png').convert('RGBA')
a=np.array(src).astype(int)
grays=['161414','222021','242121','343131','383331','484442','504945','5e5955','6a625c','76706a','887f76','928b83']
R={'copper':'5a2c1e 7c3d29 9a5038 b26247 c87456 e3826c f0a48c',
'emberbrass':'4e1c0c 763216 923c16 b8581e d87a2c ec9e40 f7c268',
'moonsilver':'2a3050 404880 52609a 6475ad 8e9ecd b7c4e5 d8e0f5',
'cinderite':'1e0e10 2e1416 45201f 5e2a26 7a3528 a5452a d8692e',
'voidstone':'0e0c18 1a1730 27234a 3a3668 54528f 7c7fb8 a8eee6'}
def hx(h): return [int(h[i:i+2],16) for i in (0,2,4)]
for n,ramp in R.items():
    ramp=[hx(h) for h in ramp.split()]
    b=a.copy()
    for i,g in enumerate(grays):
        c=hx(g); m=(a[...,0]==c[0])&(a[...,1]==c[1])&(a[...,2]==c[2])
        b[m,:3]=ramp[round(i*(len(ramp)-1)/(len(grays)-1))]
    Image.fromarray(b.astype(np.uint8)).save(f'tex/item_pipe_{n}.png')
print('tiers ok')

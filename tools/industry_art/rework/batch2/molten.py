"""Molten Steel and Runesteel: vanilla lava (still and flowing, every frame) recoloured by tone rank. Preview only."""
from PIL import Image
import json
exec(open('/home/user/b2/metals.py').read().split("out={}")[0])
RAMPS={'molten_steel':'7a4a2a a86a34 d8923e f0b452 ffd078 ffe6a8 fff6dc ffffff',
       'molten_runesteel':'151a19 252d2c 3e4a48 52615e 5e3e9e 8a64d0 b898f4 e2d0ff'}
for n,r in RAMPS.items():
    ramp=[hx(c) for c in r.split()]
    for kind in ('still','flow'):
        im=Image.open(V+f'block/lava_{kind}.png').convert('RGBA')
        cs=sorted(set(c[:3] for c in im.getdata()),key=lum); lo,hi=lum(cs[0]),lum(cs[-1])
        def col(c):
            t=(lum(c)-lo)/(hi-lo)*7; i=min(6,int(t)); f=t-i; a,b=ramp[i],ramp[i+1]
            return tuple(round(a[j]+(b[j]-a[j])*f) for j in range(3))
        m={c:col(c) for c in cs}
        out=Image.new('RGBA',im.size)
        for y in range(im.height):
            for x in range(im.width): out.putpixel((x,y),m[im.getpixel((x,y))[:3]]+(255,))
        out.save(f'tex/{n}_{kind}.png')
        json.dump(json.load(open(V+f'block/lava_{kind}.png.mcmeta')),open(f'tex/{n}_{kind}.png.mcmeta','w'))
print('molten ok')

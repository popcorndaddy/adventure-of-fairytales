"""Cinderite ores from vanilla gilded blackstone, and a new Blazing Charge from vanilla's fire charge. Preview only."""
import json
from PIL import Image
exec(open('/home/user/b2/metals.py').read().split("out={}")[0])
op=lambda p:Image.open(p).convert('RGBA').crop((0,0,16,16))
gb,bs=op(V+'block/gilded_blackstone.png'),op(V+'block/blackstone.png')
EM=[hx(c) for c in '3a1210 5e2016 8a2e18 b8401c e0602a f58c3c ffbe6a fff0c0'.split()]
mask={}
for y in range(16):
    for x in range(16):
        a,b=gb.getpixel((x,y)),bs.getpixel((x,y))
        if sum(abs(a[i]-b[i]) for i in range(3))>40: mask[(x,y)]=lum(a[:3])
ls=sorted(set(mask.values()))
tone=lambda v:EM[round(ls.index(v)*(len(EM)-1)/max(1,len(ls)-1))]
def ore(base):
    o=base.copy()
    for (x,y),v in mask.items(): o.putpixel((x,y),tone(v)+(255,))
    # a soft darker socket round each vein so it sits in the stone
    for (x,y) in list(mask):
        for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)):
            p=(x+dx,y+dy)
            if 0<=p[0]<16 and 0<=p[1]<16 and p not in mask:
                r,g,b,a=o.getpixel(p); o.putpixel(p,(int(r*.72),int(g*.66),int(b*.66),a))
    return o
ore(bs).save('tex/cinderite_ore.png'); ore(op(V+'block/blackstone_top.png')).save('tex/cinderite_ore_top.png'); ore(op(V+'block/basalt_top.png')).save('tex/basalt_cinderite_ore_top.png'); ore(op(V+'block/basalt_side.png')).save('tex/basalt_cinderite_ore.png')
# Blazing Charge: vanilla fire charge reshaded as a crimson Cinderite crust with white-hot cracks; two frames, the cracks pulse
fc=op(V+'item/fire_charge.png'); cs=sorted(set(c[:3] for c in fc.getdata() if c[3]),key=lum)
cut=lum(cs[int(len(cs)*0.68)])
warm=lambda c: lum(c)>=cut      # only the fire charge's brightest bits become glowing cracks
CR=R['cinderite']
frames=[]
for f,hot in enumerate((EM[4:],EM[3:7])):
    im=Image.new('RGBA',(16,16))
    darks=[c for c in cs if not warm(c)]; glows=[c for c in cs if warm(c)]
    for y in range(16):
        for x in range(16):
            c=fc.getpixel((x,y))
            if not c[3]: continue
            if warm(c[:3]): t=hot[round(glows.index(c[:3])*(len(hot)-1)/max(1,len(glows)-1))]
            else: t=CR[1+round(darks.index(c[:3])*4/max(1,len(darks)-1))]
            im.putpixel((x,y),t+(255,))
    # an emberbrass band round the middle ties it to the Ember Charge: lit top row, shaded lower row, one soft rivet
    BR=R['emberbrass']
    xs=[x for x in range(16) if im.getpixel((x,8))[3]]
    for x in xs:
        im.putpixel((x,7),BR[6 if x not in (xs[0],xs[-1]) else 4]+(255,)); im.putpixel((x,8),BR[3 if x not in (xs[0],xs[-1]) else 1]+(255,))
    m=xs[len(xs)//2]; im.putpixel((m,7),BR[7]+(255,)); im.putpixel((m,8),BR[2]+(255,))
    frames.append(im)
strip=Image.new('RGBA',(16,32)); strip.paste(frames[0],(0,0)); strip.paste(frames[1],(0,16)); strip.save('tex/blazing_charge.png')
json.dump({"animation":{"frametime":12,"interpolate":True}},open('tex/blazing_charge.png.mcmeta','w'))
for n in ('cinderite_ore','basalt_cinderite_ore'):
    json.dump({"textures":{"a":"b2:"+n,"t":"b2:"+n+"_top"},"elements":[{"from":[0,0,0],"to":[16,16,16],
      "faces":{f:{"texture":"#t" if f in('up','down') else "#a"} for f in ('north','south','east','west','up','down')}}]},open(f'models/block/{n}.json','w'))
print('ok')

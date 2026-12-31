"""Ember Dust (owner, 31 Dec 17:28: "should look more like gunpowder shaped"): vanilla's gunpowder, recoloured tone for
tone to ember colours, two frames where a few grains glow and fade (keeps the item's slow animation)."""
from PIL import Image
V='/home/user/refs/mca/assets/minecraft/textures/item/gunpowder.png'; O='/home/user/b1/v2/tex'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
EMBR=['3a1208','5a1c0a','7e2a0e','a43c12','c85618','e07624','f4a040','ffd27a']
g=Image.open(V).convert('RGBA'); cols=sorted(set(p for p in g.getdata() if p[3]>0),key=lambda c:sum(c[:3])); n=len(cols)
lut={c:hx(EMBR[min(6,int(i*7/n))]) for i,c in enumerate(cols)}
base=Image.new('RGBA',(16,16),(0,0,0,0))
for y in range(16):
    for x in range(16):
        p=g.getpixel((x,y))
        if p[3]: base.putpixel((x,y),lut[p])
lit=[(x,y) for y in range(16) for x in range(16) if base.getpixel((x,y))[3] and base.getpixel((x,y))[:3]==hx(EMBR[6])[:3]]
f1=base.copy(); f2=base.copy()
for i,(x,y) in enumerate(lit):
    (f1 if i%2==0 else f2).putpixel((x,y),hx(EMBR[7]))          # grains that glow, alternating between frames
strip=Image.new('RGBA',(16,32)); strip.paste(f1,(0,0)); strip.paste(f2,(0,16)); strip.save(f'{O}/ember_dust.png')
open(f'{O}/ember_dust.png.mcmeta','w').write('{"animation": {"frametime": 16, "interpolate": true}}')
old=Image.open('/home/user/audit/industry-mod/res/assets/aof_industry/textures/item/ember_dust.png').convert('RGBA').crop((0,0,16,16))
from PIL import ImageDraw
W=Image.new('RGB',(620,230),(139,139,139)); d=ImageDraw.Draw(W)
for i,(im,t) in enumerate([(old,'old'),(f1,'new, frame 1'),(f2,'new, frame 2'),(g,'vanilla gunpowder')]):
    b=im.resize((128,128),Image.NEAREST); W.paste(b,(10+i*150,10),b); W.paste(im,(60+i*150,150),im); d.text((10+i*150,180),t,fill=(0,0,0))
W.save('/mnt/project-files/aof-previews/industry/rework/batch11_ember_dust.png'); print(len(lit),'glow grains')

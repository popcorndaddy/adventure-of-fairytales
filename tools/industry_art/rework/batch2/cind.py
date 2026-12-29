"""Batch 2: Cinderite items and ores. Ingot from the approved hand grid; the rest recoloured from vanilla or our approved art."""
import sys, json
sys.path.insert(0,'/home/user/adventure-of-fairytales/tools/industry_art/v5')
from ingot_grid import INGOT
from PIL import Image
exec(open('/home/user/b2/metals.py').read().split("out={}")[0])
V='/home/user/refs/mca/assets/minecraft/textures/'; A='/home/user/audit/industry-mod/res/assets/aof_industry/textures/'
C=R['cinderite']
def rankmap(im,ramp,lo=0):
    cs=sorted(set(c[:3] for c in im.getdata() if c[3]),key=lum); n=len(cs)
    m={c:ramp[lo+round(i*(len(ramp)-1-lo)/max(1,n-1))] for i,c in enumerate(cs)}
    out=Image.new('RGBA',im.size)
    for y in range(im.height):
        for x in range(im.width):
            c=im.getpixel((x,y))
            if c[3]: out.putpixel((x,y),m[c[:3]]+(c[3],))
    return out
op=lambda p:Image.open(p).convert('RGBA')
out={}
# ingot: approved grid, tones 1-8 onto the Cinderite ramp, with glowing cinders set into the top face as its mark
ing=Image.new('RGBA',(16,16))
for y,r in enumerate(INGOT):
    for x,c in enumerate(r):
        if c!='.': ing.putpixel((x,y),C[int(c)-1]+(255,))
for (x,y),c in {(6,5):'ffb070',(7,5):'f0803a',(9,6):'ffd090',(10,6):'f0803a',(5,7):'f0803a',(12,6):'f0803a'}.items(): ing.putpixel((x,y),hx(c)+(255,))
out['cinderite_ingot']=ing
out['raw_cinderite']=rankmap(op(V+'item/raw_iron.png'),C)
out['crushed_cinderite']=rankmap(op(A+'item/crushed_iron.png'),C)
out['sifted_cinderite']=rankmap(op(A+'item/sifted_iron.png'),C)
out['cinderite_plate']=rankmap(op(A+'item/iron_plate.png'),C)
HOT=[hx(c) for c in '2e1416 5e2a26 a5452a d8692e f09a3c ffc860 fff0b8 ffffff'.split()]
ch=op(A+'item/ember_charge.png'); out['blazing_charge']=rankmap(ch,HOT)
# ore overlay: our approved Emberstone clusters, mirrored so the two ores differ, recoloured onto Cinderite with an ember-hot core
ov=op(A+'block/emberstone_ore_overlay.png').crop((0,0,16,16)).transpose(Image.FLIP_LEFT_RIGHT)
OV=[hx(c) for c in '1e0e10 45201f 7a3528 a5452a d8692e f09a3c'.split()]
o=Image.new('RGBA',(16,16))
for y in range(16):
    for x in range(16):
        r,g,b,a=ov.getpixel((x,y))
        if a>200: o.putpixel((x,y),OV[min(5,2+round(lum((r,g,b))/255*3.5))]+(255,))
        elif a: o.putpixel((x,y),(0,0,0,a))
o.save('tex/cinderite_ore_overlay.png')
for base,name in (('blackstone','cinderite_ore'),('basalt_side','basalt_cinderite_ore')):
    b=op(V+'block/'+base+'.png').crop((0,0,16,16)); b.alpha_composite(o); out[name]=b
for k,im in out.items(): im.save(f'tex/{k}.png')
for name,top in (('cinderite_ore','blackstone_top'),('basalt_cinderite_ore','basalt_top')):
    json.dump({"textures":{"a":"b2:"+name,"t":"minecraft:block/"+top},"elements":[{"from":[0,0,0],"to":[16,16,16],
      "faces":{f:{"texture":"#t" if f in('up','down') else "#a"} for f in ('north','south','east','west','up','down')}}]},open(f'models/block/{name}.json','w'))
print('cinderite ok')

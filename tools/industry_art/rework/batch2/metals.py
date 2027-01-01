"""Batch 2: metal blocks, nuggets and raw blocks, recoloured from vanilla by tone rank onto each metal's own ramp."""
from PIL import Image
import json
V='/home/user/refs/mca/assets/minecraft/textures/'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))
lum=lambda c:0.3*c[0]+0.59*c[1]+0.11*c[2]
R={
 'emberbrass':'5a2410 763216 923c16 b8581e d87a2c ec9e40 f7c268 ffe6a8',
 'moonsilver':'363d70 404880 525e98 6475ad 8e9ecd b7c4e5 d8e0f5 f7faff',
 'steel':     '1a1e27 222732 404a59 546071 6a7788 8391a1 a0aebc d8e3eb',
 'runesteel': '151a19 1b2120 252d2c 303a38 3e4a48 52615e 6a7c78 9cb2ab',
 'cinderite': '160a0c 1e0e10 2e1416 45201f 5e2a26 7a3528 a5452a d8692e',
 'emberstone':'1a1518 241d21 342b2f 3e3436 5a4d4d 70615f 887771 a08f85',
}
R={k:[hx(c) for c in v.split()] for k,v in R.items()}
def remap(src,ramp,lo=0,hi=None):
    im=Image.open(V+src+'.png').convert('RGBA').crop((0,0,16,16)); hi=len(ramp)-1 if hi is None else hi
    cs=sorted(set(c[:3] for c in im.getdata() if c[3]),key=lum); n=len(cs)
    m={c:ramp[lo+round(i*(hi-lo)/max(1,n-1))] for i,c in enumerate(cs)}
    out=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            c=im.getpixel((x,y))
            if c[3]: out.putpixel((x,y),m[c[:3]]+(c[3],))
    return out
out={}
out['emberbrass_block']=remap('block/gold_block',R['emberbrass'],1)
out['moonsilver_block']=remap('block/iron_block',R['moonsilver'],2)
out['steel_block']=remap('block/iron_block',R['steel'],1)
out['runesteel_block']=remap('block/gold_block',R['runesteel'])
out['cinderite_block']=remap('block/netherite_block',R['cinderite'])
# rune glints on Runesteel: the plate seams of the gold block pattern glow faintly violet, like the ingot
rb=out['runesteel_block']
# one engraved rune in the middle plate, glowing faintly like the ingot's runes (a lit lower-right edge, dark cut above)
rune=["..2..",".212.","21.12",".212.","..2.."]
for y,r in enumerate(rune):
    for x,c in enumerate(r):
        if c!='.': rb.putpixel((6+x,6+y),{'1':(0x9a,0x72,0xe0,255),'2':(0x5e,0x3e,0x9e,255)}[c])
out['emberbrass_nugget']=remap('item/gold_nugget',R['emberbrass'],1)
for k in ('steel','runesteel','cinderite'): out[k+'_nugget']=remap('item/iron_nugget',R[k])
out['raw_moonsilver_block']=remap('block/raw_iron_block',R['moonsilver'])
out['raw_cinderite_block']=remap('block/raw_iron_block',R['cinderite'])
re=remap('block/raw_iron_block',R['emberstone'])
for x,y,c in [(2,3,'e45c1a'),(3,3,'ffb03a'),(9,1,'e45c1a'),(12,6,'ffb03a'),(13,6,'e45c1a'),(5,9,'e45c1a'),(10,12,'ffb03a'),(10,13,'e45c1a'),(1,13,'e45c1a')]:
    re.putpixel((x,y),hx(c)+(255,))
out['raw_emberstone_block']=re
for k,im in out.items(): im.save(f'tex/{k}.png')
for k in out:
    if 'nugget' in k: continue
    json.dump({"textures":{"a":"b2:"+k},"elements":[{"from":[0,0,0],"to":[16,16,16],"faces":{f:{"texture":"#a"} for f in ('north','south','east','west','up','down')}}]},open(f'models/block/{k}.json','w'))
print(len(out),'done')

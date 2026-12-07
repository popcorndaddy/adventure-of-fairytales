from PIL import Image
import json
O=(7,8,13); D1=(37,40,54); D2=(49,53,68); M1=(61,71,88); M2=(83,88,105); M3=(105,108,125); L1=(126,131,146); L2=(150,158,172); L3=(180,186,197)
C1=(41,142,166); C2=(51,208,233); HOT=(120,236,255); WHITE=(225,250,255)
IT='/home/claude/mb_mod/res/assets/mysticalbees/textures/'
def lum(c): return 0.299*c[0]+0.587*c[1]+0.114*c[2]
def ramp(vals, pal):
    vals=sorted(set(vals),key=lum); m={}
    for i,v in enumerate(vals): m[v]=pal[round(i*(len(pal)-1)/max(1,len(vals)-1))]
    return m
def recolor(im, metal_pal, wood_pal):
    im=im.convert('RGBA'); px=[im.getpixel((x,y)) for y in range(im.height) for x in range(im.width)]
    cols={p[:3] for p in px if p[3]}
    wood=[c for c in cols if c[0]>c[2]+15]; metal=[c for c in cols if c not in wood and lum(c)>30]
    m={**ramp(wood,wood_pal),**ramp(metal,metal_pal)}
    out=im.copy()
    for y in range(im.height):
        for x in range(im.width):
            p=im.getpixel((x,y))
            if not p[3]: continue
            out.putpixel((x,y),(m.get(p[:3],O))+(255,))
    return out
def animate(im,pts,n=6):
    fr=[]
    for f in range(n):
        a=im.copy()
        for (x,y,c) in pts:
            ph=((x-y)*0.35-f*1.2)%6.0
            a.putpixel((x,y),(WHITE if ph<0.5 else HOT if ph<1.4 else c)+(255,))
        fr.append(a)
    return fr
def strip(frames,path,t=3):
    w,h=frames[0].size; s=Image.new('RGBA',(w,h*len(frames)))
    for i,f in enumerate(frames): s.paste(f,(0,i*h))
    s.save(path); json.dump({"animation":{"frametime":t}},open(path+'.mcmeta','w'))
METAL=[O,D2,M2,L1,L2,L3]; GRIP=[O,D1,D2,M2]
out={}
# tools: vanilla 16px shape at 2x, steel head, dark steel grip, a pulsing cyan core along the head
for name,src,core in (('axe','iron_axe.png',(193,193,193)),('shovel','iron_shovel.png',(193,193,193))):
    v=Image.open(src).convert('RGBA')
    base=recolor(v,METAL,GRIP).resize((32,32),Image.NEAREST)
    pts=[]
    if name=='axe':
        # a single cyan line through the head, edge-parallel, like the sword's fuller
        for i,(x,y) in enumerate([(17,8),(17,9),(18,10),(19,11),(20,12),(21,13),(22,14),(23,15)]):
            c=C2 if i%2==0 else C1; pts.append((x,y,c)); base.putpixel((x,y),c+(255,))
        core=None
    for y in range(16):
        for x in range(16):
            p=v.getpixel((x,y))
            if p[3] and p[:3]==core:
                # one cyan diagonal through each core pixel, like the sword's fuller
                for (dx,dy,c) in ((1,0,C2),(0,1,C1)):
                    pts.append((2*x+dx,2*y+dy,c)); base.putpixel((2*x+dx,2*y+dy),c+(255,))
    out[name]=base
    strip(animate(base,pts),IT+f'item/stormforged_{name}.png')
# shield: vanilla shield texture, dark steel face, bright steel rim, cyan bolt on the front
s=Image.open('shield_base_nopattern.png').convert('RGBA')
sh=recolor(s,[O,M2,M3,L1,L2,L3],[O,D1,D2,M1])
bolt=["....##","...##.","..##..",".#####","...##.","..##..",".##...","##....","#....."]
pts=[]
ox,oy=3,7   # face-local placement (front face starts at 1,1; 12x22)
for j,r in enumerate(bolt):
    for i,ch in enumerate(r):
        if ch=='#':
            x,y=1+ox+i,1+oy+j; c=C2 if (i+j)%2==0 else C1
            sh.putpixel((x,y),c+(255,)); pts.append((x,y,c))
strip(animate(sh,pts),IT+'item/stormforged_shield_model.png')
out['shield']=sh
pv=Image.new('RGBA',(3*136+264,272),(139,139,139,255))
for i,k in enumerate(('axe','shovel')):
    c=out[k].resize((128,128),Image.NEAREST); pv.paste(c,(i*136+4,4),c)
    vv=Image.open('iron_'+k+'.png').convert('RGBA').resize((128,128),Image.NEAREST); pv.paste(vv,(i*136+4,140),vv)
c=out['shield'].crop((0,0,28,24)).resize((224,192),Image.NEAREST); pv.paste(c,(2*136+8,4),c)
pv.save('preview.png')

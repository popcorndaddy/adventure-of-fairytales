"""Grapple Gun and Grapple Rope redrawn from scratch at 32x32 (owner's reference): a three-pronged claw on a short bolt, a
ribbed iron barrel with a brass muzzle ring, a wooden stock and pistol grip with a brass trigger; loaded, a red-and-white rope
spool sits on the barrel. The rope is a thick twisted coil with its hook end. Parts are laid out along the 45 degree line,
so every edge steps one pixel a row."""
import sys, math
sys.path.insert(0,'/home/user/b1')
from PIL import Image
hx=lambda h:tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
IRON=['1d1a1f','2a292f','383a41','4a4d55','60636c','7b7f88','a0a4aa','c9cbc6']
VOID=['0e0c18','1a1730','27234a','3a3668','54528f','7c7fb8','a8b4e6','a8eee6']
BR=['3a260a','553a10','755318','987322','b78f2e','cfab40','e2c460','f3dd8a']
WD=['24160b','3a2412','52341a','6b4522','855729','9c6a33','b5803f','c99a55']
RED=['4a0c0c','6e1414','962020','b83030','d24a42','e87064','f4a092','fff0e8']
WHT=['6e6a62','8a867c','a6a296','bdb9ac','d0ccbf','e0dccf','eeebe0','fbf9f2']
ROPE=['3b2a17','5a4024','7a5a34','987444','b08e58','c6a86e','dcc28a','efdcae']
def uv(x,y): return ((x+y-35)/2,(x-y)/2)
def shade(v,half,light_top=True):         # tone across a round part: lit upper-right edge, dark lower-left
    t=(v+half)/(2*half) if half else .5
    return [1,2,3,3,4,5,6,6,5][min(8,int(t*8.99))] if light_top else 4
def gun(metal,loaded):
    im=Image.new('RGBA',(32,32),(0,0,0,0)); mat={}
    for y in range(32):
        for x in range(32):
            u,v=uv(x,y); px=None
            if -6<=u<=6 and abs(v)<=2.5:                                # barrel
                i=shade(v,2.5)
                if round(u)%3==0 and -5<u<5: i=max(1,i-2)               # ribs
                px=(metal,i)
            if -7<=u<-5.5 and abs(v)<=3: px=(BR,shade(v,3))             # brass muzzle ring
            if 6<u<=7.5 and abs(v)<=2.5: px=(metal,max(1,shade(v,2.5)-1))   # rear cap
            if -10<=u<-7 and abs(v)<=1: px=(metal,shade(v,1)+1)          # bolt
            if 7.5<u<=11.5 and abs(v)<=2 and not (u>10.5 and abs(v)>1.5): px=(WD,shade(v,2)-(1 if round(u*2)%5==0 else 0))   # stock
            if 3<=u<=6 and -9<=v<-2.5 and not (v<-8 and u>5): px=(WD,[2,3,4,5][min(3,int(u-3))])                          # grip
            if 0<=u<=2.5 and -5<=v<-2.5 and not (u>0.5 and u<2 and v<-3): px=(BR,5 if u<1 else 3)                        # trigger guard
            if 1<=u<=1.5 and -4.5<=v<-2.5: px=(BR,6)                                                                     # trigger
            if loaded and -3<=u<=3 and 2.5<v<=5:                                                                       # rope spool
                band=(round(u*2)+round(v*2))%4<2
                px=(RED if band else WHT,[3,5,6,4,3][min(4,int((v-2.5)*2))])
            if px: mat[(x,y)]=px
    # the claw, placed pixel by pixel: a centre prong along the line and two flukes that spread out and turn back
    centre=[(1,1),(2,2),(3,3),(4,4),(5,5),(6,6),(7,7),(8,8)]
    fl_a=[(9,8),(10,7),(11,6),(12,5),(13,4),(14,4),(15,5),(15,6)]
    fl_b=[(y,x) for (x,y) in fl_a]
    for (x,y) in centre: mat[(x,y)]=(metal,6); mat[(x+1,y)]=(metal,4)
    for (x,y) in fl_a: mat[(x,y)]=(metal,6); mat[(x,y+1)]=(metal,4) if (x,y+1) not in mat else mat[(x,y+1)]
    for (x,y) in fl_b: mat[(x,y)]=(metal,5); mat[(x+1,y)]=(metal,3) if (x+1,y) not in mat else mat[(x+1,y)]
    mat[(9,9)]=(metal,5); mat[(10,10)]=(metal,4)
    clawpx={p for p in centre+fl_a+fl_b}|{(x+1,y) for (x,y) in centre}|{(x,y+1) for (x,y) in fl_a}|{(x+1,y) for (x,y) in fl_b}
    for (x,y) in list(clawpx):
        for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)):
            q=(x+dx,y+dy)
            if 0<=q[0]<32 and 0<=q[1]<32 and q not in mat: mat[q]=(metal,1)
    for (x,y),(R,i) in mat.items(): im.putpixel((x,y),hx(R[max(0,min(7,i))]))
    for (x,y),(R,i) in list(mat.items()):                                  # outline: the part's own darkest shade
        if (x,y) in clawpx or i==1: continue
        if any((x+dx,y+dy) not in mat for dx,dy in ((1,0),(-1,0),(0,1),(0,-1))):
            im.putpixel((x,y),hx(R[1] if (x+1,y) not in mat or (x,y+1) not in mat else R[2]))
    for (x,y) in ((1,1),(14,4),(15,15)): 
        if (x,y) in mat: im.putpixel((x,y),hx(metal[7]))                   # glints on the claw and the barrel's lit edge
    return im
def rope():
    im=Image.new('RGBA',(32,32),(0,0,0,0)); mat={}
    cx,cy=14.5,13.5
    for y in range(32):
        for x in range(32):
            dx,dy=(x-cx),(y-cy)/0.78; r=math.hypot(dx,dy)
            for R0 in (12.5,9,5.5):                          # three turns of a flat coil, a dark gap between each
                if R0-2.4<r<=R0:
                    a=math.atan2(dy,dx); tw=int(a*12/math.pi+r)%3
                    i=[3,5,4][tw]+(1 if r>R0-1.2 else -1)+(1 if dy<0 else 0)
                    R=RED if int((a+3.2)*16/math.pi)%11==0 else ROPE
                    mat[(x,y)]=(R,i)
    for k in range(8):
        for w in (0,1): mat[(22+k//2+w,21+k)]=(ROPE,4+w-(k%2))
    hook=["..PP..","...LP.","....LP","P...LP","LP.LP.",".LLP.."]
    for j,r in enumerate(hook):
        for i,c in enumerate(r):
            if c!='.' and 26+j<32: mat[(24+i,26+j)]=(IRON,{'P':6,'L':3}[c])
    for (x,y),(R,i) in mat.items(): im.putpixel((x,y),hx(R[max(0,min(7,i))]))
    for (x,y),(R,i) in list(mat.items()):
        if any((x+dx,y+dy) not in mat for dx,dy in ((1,0),(-1,0),(0,1),(0,-1))): im.putpixel((x,y),hx(R[1]))
    return im
O='/home/user/b1/v2/tex'
for nm,M in (('grapple_gun',IRON),('void_grapple_gun',VOID)):
    gun(M,False).save(f'{O}/{nm}.png'); gun(M,True).save(f'{O}/{nm}_loaded.png')
rope().save(f'{O}/grapple_rope.png')
from PIL import ImageDraw
W=Image.new('RGB',(1340,330),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),'Grapple Gun and Grapple Rope, redrawn at 32x32 (4x, and in a slot). Empty and loaded, iron and Voidstone.',fill=(0,0,0))
for k,(n,lab) in enumerate((('grapple_gun','Grapple Gun'),('grapple_gun_loaded','Loaded'),('grapple_rope','Grapple Rope'),('void_grapple_gun','Voidstone Grapple Gun'),('void_grapple_gun_loaded','Voidstone, loaded'))):
    im=Image.open(f'{O}/{n}.png'); x=20+k*265; y=40
    d.rectangle((x-6,y-6,x+134,y+134),fill=(198,198,198)); b=im.resize((128,128),Image.NEAREST); W.paste(b,(x,y),b)
    sx,sy=x+150,y+50; d.rectangle((sx-1,sy-1,sx+34,sy+34),fill=(55,55,55)); d.rectangle((sx,sy,sx+34,sy+34),fill=(139,139,139))
    W.paste(im,(sx+1,sy+1),im); d.text((x,y+145),lab,fill=(0,0,0))
W.save('/tmp/grap32.png'); print('ok')

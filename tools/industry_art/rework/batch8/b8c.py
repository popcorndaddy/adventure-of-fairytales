"""Batch 8 redo, items: Emberbrass and Steel Gears redrawn clean, a Clockwork that clearly reads as clockwork (a ratchet wheel
with its mainspring), a Void Lens that reads as a lens (a framed round glass with a gleam), Workshop Notes on vanilla's own
paper (ink lines and a wax seal), and each rare shape cut from its item's own outline so the two match. Preview only."""
import math, sys
sys.path.insert(0,'/home/user/b1')
from PIL import Image
O='/home/user/b1/v2'; IT='/home/user/audit/industry-mod/res/assets/aof_industry/textures/item/'; VI='/home/user/refs/mca/assets/minecraft/textures/item/'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
EMB =['3e160c','5e2216','86341c','ac4e24','ce6e30','e8904a','f8bc60','ffde94']
STL =['1c2028','262c36','3a4250','546070','6a7788','8a98aa','b0bccb','d8e3eb']
MOON=['2c3260','3d4577','525b90','6b76a8','8893bf','a6b1d4','c4cde6','dfe8ff']
VOID=['0e0c18','1a1630','2a2450','3d3670','5a50a0','7a72c8','a8a0ea','d0ccf6']
GLASS=['1a3040','24485a','306478','4a8496','6aa6b6','92c8d4','c4e8ee','f4ffff']
WAX=['3a0a0c','5a1014','801a1e','a82a2a','c84a40','e07060']

def bevel(mask,ramp,hole=None,rim=None):
    """Shade a hand-shaped mask as one beveled metal part, lit from the top left: bright edges up-left, dark down-right."""
    im=Image.new('RGBA',(16,16),(0,0,0,0)); M=lambda x,y:0<=x<16 and 0<=y<16 and mask[y][x]=='#'
    for y in range(16):
        for x in range(16):
            if not M(x,y): continue
            ul=not M(x-1,y) or not M(x,y-1); dr=not M(x+1,y) or not M(x,y+1)
            out_ul=(not M(x-1,y)) + (not M(x,y-1)); out_dr=(not M(x+1,y)) + (not M(x,y+1))
            if out_dr and not out_ul: t=1 if out_dr==2 else 2
            elif out_ul and not out_dr: t=7 if out_ul==2 else 6
            elif out_ul and out_dr: t=3
            else:
                near_ul=not M(x-2,y) or not M(x,y-2); near_dr=not M(x+2,y) or not M(x,y+2)
                t=5 if near_ul and not near_dr else 3 if near_dr and not near_ul else 4
            im.putpixel((x,y),hx(ramp[t]))
    return im
def disc(cx,cy,r): return lambda x,y:(x+0.5-cx)**2+(y+0.5-cy)**2<=r*r

# ---- Gear: 8 square teeth on a round body, a raised rim and a bored hub ----
def gear_mask():
    m=[['.']*16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            if disc(8,8,5.8)(x,y): m[y][x]='#'
    teeth=[(x,y) for x in range(6,10) for y in (0,1,2,13,14,15)]+[(x,y) for y in range(6,10) for x in (0,1,2,13,14,15)]
    for cx,cy in ((3,3),(12,3),(3,12),(12,12)): teeth+=[(cx+dx,cy+dy) for dx in (-1,0) for dy in (-1,0)]+[(cx,cy)] if False else [(cx+dx,cy+dy) for dx in ((-1,0) if cx<8 else (0,1)) for dy in ((-1,0) if cy<8 else (0,1))]
    for x,y in teeth: m[y][x]='#'
    for x,y in ((7,7),(8,7),(7,8),(8,8)): m[y][x]='.'
    return [''.join(r) for r in m]
gm=gear_mask()
for name,R in (('emberbrass_gear',EMB),('steel_gear',STL)):
    im=bevel(gm,R)
    for y in range(16):
        for x in range(16):
            r=math.hypot(x+0.5-8,y+0.5-8)
            if im.getpixel((x,y))[3] and 2.9<r<3.7: im.putpixel((x,y),hx(R[3] if x+y>15 else R[5]))   # a raised ring round the hub
    for (x,y) in ((7,6),(8,6),(6,7),(6,8)): im.putpixel((x,y),hx(R[2]))                                # shadow round the bore
    for (x,y) in ((9,7),(9,8),(7,9),(8,9)): im.putpixel((x,y),hx(R[6]))
    im.save(f'{O}/tex/{name}2.png')

# ---- Clockwork: a ratchet wheel with saw teeth all round, its blued mainspring coiled inside, and the pawl ----
def ratchet_mask():
    m=[['.']*16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            r=math.hypot(x+0.5-8,y+0.5-8); a=math.degrees(math.atan2(y+0.5-8,x+0.5-8))%30
            edge=5.3+1.6*(a/30)                                                     # each tooth ramps up then drops: saw teeth
            if r<=edge: m[y][x]='#'
    return [''.join(r) for r in m]
rm=ratchet_mask(); cw=bevel(rm,EMB)
for x,y in ((x,y) for y in range(3,13) for x in range(3,13)):
    if math.hypot(x+0.5-8,y+0.5-8)<4.1: cw.putpixel((x,y),hx(EMB[1]))                # the dark well the spring sits in
pts=[]
for k in range(0,400,5):                                                             # the mainspring: one turn, widening outward
    a=math.radians(k-90); r=1.6+2.0*k/400
    p=(int(8+r*math.cos(a)),int(8+r*math.sin(a)))
    if p not in pts: pts.append(p)
for (x,y) in pts: cw.putpixel((x,y),hx(MOON[6] if x+y<15 else MOON[5] if x+y<17 else MOON[3]))
cw.putpixel((7,7),hx(MOON[2])); cw.putpixel((8,8),hx(EMB[6])); cw.putpixel((7,8),hx(EMB[4])); cw.putpixel((8,7),hx(EMB[5]))   # the brass arbor                                                       # the arbor
cw.save(f'{O}/tex/clockwork2.png')

# ---- Void Lens: a round glass in a riveted Voidstone frame, a gleam across it, a small mounting tab ----
vl=Image.new('RGBA',(16,16),(0,0,0,0)); fr=disc(8,7.5,6.2); gl=disc(8,7.5,4.6)
for y in range(16):
    for x in range(16):
        if fr(x,y) and not gl(x,y):
            t=6 if (x+y)<13 else 5 if (x+y)<16 else 3 if (x+y)<19 else 2
            vl.putpixel((x,y),hx(VOID[t]))
        elif gl(x,y):
            d=(x-y)                                                                  # glass darkens toward the bottom right
            t=5 if x+y<12 else 4 if x+y<15 else 3 if x+y<18 else 2
            vl.putpixel((x,y),hx(GLASS[t]))
for (x,y) in ((5,6),(6,5),(7,4),(5,7),(6,6)): vl.putpixel((x,y),hx(GLASS[7]))        # the gleam
for (x,y) in ((9,9),(10,8)): vl.putpixel((x,y),hx(GLASS[6]))
for (x,y) in ((8,1),(2,7),(13,7),(8,13)): vl.putpixel((x,y),hx(VOID[7]))             # rivets on the frame
for (x,y,t) in ((7,14,4),(8,14,4),(9,14,3),(7,15,3),(8,15,3),(9,15,2)): vl.putpixel((x,y),hx(VOID[t]))   # the tab it mounts by
vl.save(f'{O}/tex/void_lens2.png')

# ---- Workshop Notes: vanilla paper as it is, with ink lines and a red wax seal pressed with a gear ----
pp=Image.open(VI+'paper.png').convert('RGBA')
ink=hx('4a4038'); ink2=hx('7a6e60')
for y,(x0,x1) in ((4,(4,11)),(6,(4,12)),(8,(4,9)),(10,(4,11))):
    for x in range(x0,x1):
        if pp.getpixel((x,y))[3]: pp.putpixel((x,y),ink if (x+y)%5 else ink2)
seal=["..32..",".3443.","345543","345542",".3443.","..22.."]
for j,r in enumerate(seal):
    for i,c in enumerate(r):
        if c!='.': pp.putpixel((9+i,9+j),hx(WAX[int(c)]))
pp.putpixel((11,11),hx(WAX[5])); pp.putpixel((12,11),hx(WAX[2]))
pp.save(f'{O}/tex/workshop_notes2.png')

# ---- the rare shapes: the Gear Shape plate, with the hole cut to the exact outline of the item it presses ----
gs=Image.open(IT+'gear_shape.png').convert('RGBA')
P={v:gs.getpixel(p) for v,p in (('plate',(3,2)),('A',(7,3)),('B',(8,4)),('L',(4,6)))}
def shape(name,item,box,lipramp,inner=None,mask=None):
    im=gs.copy(); src=Image.open(f'{O}/tex/{item}.png').convert('RGBA')
    for y in range(3,13):
        for x in range(3,13): im.putpixel((x,y),P['plate'])
    if mask:
        src=Image.new('RGBA',(16,16),(0,0,0,0))
        for y,r in enumerate(mask):
            for x,c in enumerate(r):
                if c=='#': im.putpixel((3+x,3+y),P['B'])
    if not mask:
      bx=src.getbbox(); sw,sh=bx[2]-bx[0],bx[3]-bx[1]; s=min(10/sw,10/sh)
    for y in (range(10) if not mask else []):
        for x in range(10):
            sx=bx[0]+int((x+0.5-5)/s+sw/2); sy=bx[1]+int((y+0.5-5)/s+sh/2)
            if 0<=sx<16 and 0<=sy<16 and src.getpixel((sx,sy))[3]:
                im.putpixel((3+x,3+y),P['B'])
    for y in range(3,13):                                                            # the cut's top and left walls in shadow, its bottom and right lips lit
        for x in range(3,13):
            c=im.getpixel((x,y))
            if c==P['B']:
                if im.getpixel((x-1,y))==P['plate'] or im.getpixel((x,y-1))==P['plate']: im.putpixel((x,y),P['A'])
            elif c==P['plate'] and (im.getpixel((x-1,y)) in (P['A'],P['B']) or im.getpixel((x,y-1)) in (P['A'],P['B'])): im.putpixel((x,y),P['L'])
    if inner:
        for (x,y) in inner: im.putpixel((x,y),P['L'])
    for x in range(3,9): im.putpixel((x,1),hx(lipramp[6]))
    for y in range(3,8): im.putpixel((1,y),hx(lipramp[6]))
    im.putpixel((2,1),hx(lipramp[7])); im.putpixel((1,2),hx(lipramp[5]))
    im.save(f'{O}/tex/{name}2.png')
CIN=['0e0607','160a0c','2e1416','45201f','8a3a22','c85a2c','f0803a','ffc890']
spiral_cut=[(8,8),(9,8),(9,7),(8,6),(7,6),(6,7),(6,8),(6,9),(7,10),(8,10),(9,10)]
shape('clockwork_shape','clockwork2',None,EMB,inner=[(7,7),(8,7),(7,8),(8,8)])
shape('chain_shape','cinderite_chain',None,CIN,mask=[       # a short chain lying on the slant: two open rings joined by a link seen edge-on
    ".###......",
    "#...#.....",
    "#...#.....",
    "#...#.....",
    ".####.....",
    "....##....",
    ".....####.",
    ".....#...#",
    ".....#...#",
    "......###."])
shape('lens_shape','void_lens2',None,VOID,mask=[         # the lens: an even round glass with its mounting tab
    "...####...",
    "..######..",
    ".########.",
    ".########.",
    ".########.",
    ".########.",
    "..######..",
    "...####...",
    "....##....",
    "....##...."])
print('b8c ok')

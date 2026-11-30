from gen import *   # palette, recolor, animate, strip (re-running gen also rewrites the axe/spade/shield, unchanged)
v=Image.open('iron_sword.png').convert('RGBA')
GUARD=[O,D1,D2,M2]
base=recolor(v,METAL,GRIP).resize((32,32),Image.NEAREST)
def px(x,y,c): base.putpixel((x,y),c+(255,))
pts=[]
# crossguard and pommel pixels in dark steel (the vanilla guard is iron grey; ours is darker so the blade reads brighter)
guard={(x,y) for x in range(0,10) for y in range(6,14)}
for (x,y) in guard:
    p=v.getpixel((x,y))
    if p[3] and p[:3] in ((68,68,68),(107,107,107),(150,150,150)):
        c={(68,68,68):M1,(107,107,107):M3,(150,150,150):L1}[p[:3]]
        for dx in (0,1):
            for dy in (0,1): px(2*x+dx,2*y+dy,c)
# fuller: one cyan line down the middle of the blade, on the vanilla 'd' pixels
fuller=[]
for y in range(16):
    for x in range(16):
        if v.getpixel((x,y))[:3]==(190,190,190) and v.getpixel((x,y))[3]: fuller.append((x,y))
for (x,y) in fuller:
    for (dx,dy,c) in ((1,0,C2),(0,1,C1)):
        px(2*x+dx,2*y+dy,c); pts.append((2*x+dx,2*y+dy,c))
# a cold glint on the very tip
px(27,1,WHITE); px(28,1,L3)
# guard tips: little cyan studs
for (x,y) in ((5,15),(13,19)):
    px(x,y,C1); pts.append((x,y,C1))
# pommel gem (vanilla pommel pixel at 1,14)
for (x,y,c) in ((2,28,C2),(3,28,C1),(2,29,C1),(3,29,C2)):
    px(x,y,c); pts.append((x,y,c))
px(2,28,WHITE)
strip(animate(base,pts),IT+'item/stormforged_sword.png')
pv=Image.new('RGBA',(2*136+8,140),(139,139,139,255))
c=base.resize((128,128),Image.NEAREST); pv.paste(c,(4,4),c)
vv=v.resize((128,128),Image.NEAREST); pv.paste(vv,(140,4),vv)
pv.save('sword_preview.png')

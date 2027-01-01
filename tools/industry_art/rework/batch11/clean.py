"""Batch 11 part 1, cleaner (owner, 31 Dec 16:43: "the designs themselves are great. They just look extremely
pixelated ... they should look cleaner"). Same designs at 32x32: each part is a clean shape with smooth edges, shaded
like a vanilla tool (a lit edge, a flat body, a shadow edge), and an outline in the darkest tone of its own material."""
from PIL import Image, ImageDraw
import math
O='/home/user/b1/v2/tex'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
IRON=['18171c','2c2b33','44454e','5c5e68','767983','959aa2','bcc0c6','eef1f4']
VOID=['0e0a16','1e1530','2e2246','40305e','554078','6e5894','9480b8','d0c2ee']
EMB=['4a1808','7a2a10','983a14','b8581e','d87a2c','ec9e40','ffb03a','ffe6a8']
WOOD=['24160b','3a2412','52341a','6b4522','855729','9c6a33','b5803f','c99a55']
RED=['3a0a0a','6a1410','96261c','b83a28','d45a40','ec8466']
TAN=['3c2410','5e3c1c','7e5428','9c6c36','b88848','d0a464','e4c088','f2dab0']
MOON=['1c2248','2c3462','3d4577','525b90','6b76a8','8893bf','b4c0e2','eef4ff']
LEA=['1e0e08','2e160c','421f10','5a2c16','74391c','8c4824','a45c30','bc7442']
STL=['2a2f38','3c434e','545c68','6e7784','8a939e','a8b0b8','c6ccd2','e6eaee']
N=32
class Pic:
    def __init__(s): s.layers=[]                       # (mask image L, colour image RGBA, outline colour)
    def part(s,ramp):
        m=Image.new('L',(N,N),0); c=Image.new('RGBA',(N,N),(0,0,0,0)); s.layers.append((m,c,ramp)); return ImageDraw.Draw(m),ImageDraw.Draw(c)
    def flat(s):
        out=Image.new('RGBA',(N,N),(0,0,0,0))
        for m,c,ramp in s.layers:
            for y in range(N):
                for x in range(N):
                    if m.getpixel((x,y)):
                        edge=any(not(0<=x+dx<N and 0<=y+dy<N) or not m.getpixel((x+dx,y+dy)) for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))
                        out.putpixel((x,y),hx(ramp[1]) if edge else c.getpixel((x,y)))
        return out
def band(d,dc,p0,p1,w,ramp,tones=(6,4,3,2)):
    """A straight bar from p0 to p1, w wide: the lit edge on its upper side, then body, then shadow (vanilla tool shading)."""
    (x0,y0),(x1,y1)=p0,p1; L=math.hypot(x1-x0,y1-y0); ux,uy=(x1-x0)/L,(y1-y0)/L; nx,ny=uy,-ux     # normal pointing up-right
    poly=[(x0+nx*w/2,y0+ny*w/2),(x1+nx*w/2,y1+ny*w/2),(x1-nx*w/2,y1-ny*w/2),(x0-nx*w/2,y0-ny*w/2)]
    d.polygon(poly,fill=255)
    k=len(tones)
    for i,t in enumerate(tones):
        a=w/2-i*w/k; b=w/2-(i+1)*w/k
        dc.polygon([(x0+nx*a,y0+ny*a),(x1+nx*a,y1+ny*a),(x1+nx*b,y1+ny*b),(x0+nx*b,y0+ny*b)],fill=hx(ramp[t]))

def gun(metal,loaded,name):
    p=Pic()
    # grip (behind), angled down from the rear of the barrel
    d,dc=p.part(WOOD); band(d,dc,(21.5,23),(16.5,30.5),5.6,WOOD,(6,5,4,3))
    d,dc=p.part(EMB); d.line([(15.5,20.5),(15.5,24),(18.5,26)],fill=255,width=2); dc.line([(15.5,20.5),(15.5,24),(18.5,26)],fill=hx(EMB[5]),width=2)   # trigger guard
    # barrel: a thick bar from muzzle to breech
    d,dc=p.part(metal); band(d,dc,(10,10),(26,26),5.0,metal,(7,5,4,3,2))
    for t in (0.38,0.7):                                            # brass bands round the barrel
        cx,cy=10+16*t,10+16*t
        d,dc=p.part(EMB); band(d,dc,(cx-0.8,cy-0.8),(cx+0.8,cy+0.8),6.2,EMB,(7,6,4,3))
    d,dc=p.part(EMB); band(d,dc,(8.6,8.6),(10.6,10.6),6.6,EMB,(7,6,4,3))                                        # muzzle ring
    if loaded:
        d,dc=p.part(metal)
        band(d,dc,(9,9),(4.5,4.5),4.4,metal,(6,5,3))                                                               # shank
        for pts in ([(4.5,4.5),(10,1.8),(15.5,2.2),(17,6.5)],[(4.5,4.5),(1.8,10),(2.2,15.5),(6.5,17)]):         # top and left teeth, hooked
            d.line(pts,fill=255,width=4,joint='curve'); dc.line(pts,fill=hx(metal[5]),width=4,joint='curve')
            dc.line(pts[:3],fill=hx(metal[7]),width=1)
        for pts in ([(4.5,4.5),(1.2,1.2)],):                                                                     # front spike
            d.line(pts,fill=255,width=4); dc.line(pts,fill=hx(metal[6]),width=4)
        d,dc=p.part(RED); band(d,dc,(6.2,10.2),(10.2,6.2),2.4,RED,(5,4,3))                                       # rope lashed behind the claw
    else:
        d,dc=p.part(metal); d.ellipse([4.5,4.5,10.5,10.5],fill=255); dc.ellipse([4.5,4.5,10.5,10.5],fill=hx(metal[5])); dc.ellipse([6,6,9,9],fill=hx(metal[0]))   # open muzzle
    im=p.flat(); im.save(f'{O}/{name}.png'); return im
gun(IRON,False,'grapple_gun'); gun(IRON,True,'grapple_gun_loaded'); gun(VOID,False,'void_grapple_gun'); gun(VOID,True,'void_grapple_gun_loaded')

# Grapple Rope: a neat coil, three turns, a red strand, the loose end trailing off
p=Pic(); d,dc=p.part(TAN)
for r,t in ((13,5),(9.5,4),(6,3)):
    d.ellipse([16-r,16-r*0.78,16+r,16+r*0.78],outline=255,width=4); dc.ellipse([16-r,16-r*0.78,16+r,16+r*0.78],outline=hx(TAN[t]),width=4)
for r in (13,9.5,6):
    for a in range(0,360,30):
        x=16+r*math.cos(math.radians(a)); y=16+r*0.78*math.sin(math.radians(a))
        dc.line([(x-1,y-1),(x+1,y+1)],fill=hx(TAN[7]),width=1)                         # the twist of the strands
    dc.arc([16-r,16-r*0.78,16+r,16+r*0.78],200,260,fill=hx(TAN[6]),width=1)
d.line([(27,22),(30,28),(29,31)],fill=255,width=3); dc.line([(27,22),(30,28),(29,31)],fill=hx(TAN[5]),width=3)   # loose end
d2,dc2=p.part(RED)
for r in (13,9.5,6): d2.arc([16-r+1.5,16-r*0.78+1.2,16+r-1.5,16+r*0.78-1.2],20,160,fill=255,width=1); dc2.arc([16-r+1.5,16-r*0.78+1.2,16+r-1.5,16+r*0.78-1.2],20,160,fill=hx(RED[3]),width=1)
p.flat().save(f'{O}/grapple_rope.png')

# Builder's Wand: a clean wooden stick, brass collar, faceted leaf crystal
p=Pic(); d,dc=p.part(WOOD); band(d,dc,(4,28),(17,15),3.4,WOOD,(6,5,3))
d,dc=p.part(EMB); band(d,dc,(15.5,16.5),(18,14),4.6,EMB,(7,5,3))
d,dc=p.part(MOON)
leaf=[(17,15),(16.8,10.5),(20.5,5),(28.5,3.5),(27,11.5),(21.5,15.2)]
d.polygon(leaf,fill=255); dc.polygon(leaf,fill=hx(MOON[4]))
dc.polygon([(17.5,14.5),(20.5,5.5),(28,4)],fill=hx(MOON[6]))                    # lit facet
dc.polygon([(17.5,14.5),(28,4),(26.5,11)],fill=hx(MOON[3]))                     # shaded facet
dc.line([(18,14),(27.5,4.5)],fill=hx(MOON[7]),width=1)                          # the ridge
p.flat().save(f'{O}/builders_wand.png')

# Tool Belt: an arched leather belt with a front band, steel studs, a brass buckle
p=Pic(); d,dc=p.part(LEA)
d.arc([3,4,29,30],180,360,fill=255,width=5); dc.arc([3,4,29,30],180,360,fill=hx(LEA[5]),width=5)        # the back of the belt, arched
dc.arc([3,4,29,30],200,340,fill=hx(LEA[6]),width=1)
for x0 in (3,24):
    d.rectangle([x0,16,x0+5,28],fill=255); dc.rectangle([x0,16,x0+5,28],fill=hx(LEA[4])); dc.line([(x0+1,16),(x0+1,27)],fill=hx(LEA[6]))   # the sides hanging down
d.rectangle([3,17,29,23],fill=255); dc.rectangle([3,17,29,23],fill=hx(LEA[5])); dc.line([(4,18),(28,18)],fill=hx(LEA[7])); dc.line([(4,22),(28,22)],fill=hx(LEA[3]))  # front band
d2,dc2=p.part(STL)
for x in (6,11,21,26): d2.rectangle([x-1,19,x,20],fill=255); dc2.rectangle([x-1,19,x,20],fill=hx(STL[6])); dc2.point((x-1,19),fill=hx(STL[7]))
d3,dc3=p.part(EMB); d3.rectangle([13,16,19,24],fill=255); dc3.rectangle([13,16,19,24],fill=hx(EMB[5])); dc3.rectangle([15,18,17,22],fill=hx(EMB[2])); dc3.line([(14,17),(18,17)],fill=hx(EMB[7]))
for x in (5,26): d3.rectangle([x,28,x+1,29],fill=255); dc3.rectangle([x,28,x+1,29],fill=hx(EMB[5]))
p.flat().save(f'{O}/tool_belt.png')
print('clean ok')

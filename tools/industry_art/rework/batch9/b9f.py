"""Music Box redesign (owner, 31 Dec 16:04: "pretty lacking"). 32x32: an open walnut box, red velvet inside the lid with a
brass plate, the pinned brass cylinder and steel comb showing inside, a brass note on the front panel, brass corners and
feet, a wooden-knobbed crank on the side. Music Cylinders redrawn as pinned brass cylinders with a coloured paper band.
Every pixel placed by hand with explicit coordinates. Preview only."""
import sys
sys.path.insert(0,'/home/user/b1')
from PIL import Image
O='/home/user/b1/v2'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
WAL=['1e1009','2e190d','422514','583319','70421f','885228','a0652f','b97b3b']     # walnut, warm hue shift
EMB=['5a1e0c','7a2a10','983a14','b8581e','d87a2c','ec9e40','ffb03a','ffe6a8']     # Emberbrass
VEL=['2a0408','44080e','620e16','80161e','9c2026','b8302e','d04a3e','e47056']     # velvet
STL=['2a2f38','3c434e','545c68','6e7784','8a939e','a8b0b8','c6ccd2','e6eaee']     # steel comb
class C:
    def __init__(s,n): s.im=Image.new('RGBA',(n,n),(0,0,0,0)); s.n=n
    def p(s,x,y,r,t): s.im.putpixel((x,y),hx(r[t]))
    def f(s,x0,y0,x1,y1,r,t):
        for y in range(y0,y1+1):
            for x in range(x0,x1+1): s.p(x,y,r,t)
    def h(s,x0,x1,y,r,t): s.f(x0,y,x1,y,r,t)
    def v(s,x,y0,y1,r,t): s.f(x,y0,x,y1,r,t)

c=C(32)
# ---- the lid, open and leaning back: walnut frame, velvet panel, brass plate ----
c.f(6,2,25,12,WAL,3); c.h(6,25,2,WAL,6); c.h(7,24,3,WAL,5); c.v(6,3,12,WAL,5); c.v(25,3,12,WAL,1); c.v(24,4,12,WAL,2)
c.h(6,25,1,WAL,1)                                                             # outline above the lid
c.f(8,4,23,11,VEL,3); c.h(8,23,4,VEL,1); c.h(8,23,5,VEL,2); c.v(8,5,11,VEL,2); c.v(23,5,11,VEL,4)
for y,t in ((9,4),(10,4),(11,5)): c.h(9,22,y,VEL,t)                          # velvet catches more light lower down
for x,y in ((11,7),(18,9),(14,10),(20,6)): c.p(x,y,VEL,5)                     # pile sheen
c.f(13,6,18,8,EMB,4); c.h(13,18,6,EMB,6); c.v(13,6,8,EMB,5); c.h(13,18,8,EMB,2); c.v(18,6,8,EMB,2)
c.p(15,7,EMB,1); c.p(16,7,EMB,1)                                              # engraved mark on the plate
for x in (9,22): c.p(x,12,EMB,5)                                              # hinges
# ---- inside the box: back rim, the pinned cylinder, the comb ----
c.h(4,26,12,WAL,1); c.h(4,26,13,WAL,5)
c.f(5,14,25,18,WAL,0)                                                         # dark inside of the box
c.h(8,20,14,EMB,7); c.h(8,20,15,EMB,5); c.h(8,20,16,EMB,3)                   # brass cylinder: bright top, round shading
for x in (9,12,15,18): c.p(x,15,EMB,7); c.p(x,16,EMB,6)                       # pins in neat rows
for x in (10,13,16,19): c.p(x,14,EMB,4)
c.v(7,14,16,STL,2); c.v(21,14,16,STL,2); c.p(7,15,STL,5); c.p(21,15,STL,5)  # steel bearings
for x in range(8,21): c.p(x,17,STL,6 if x%2==0 else 2)                       # steel comb teeth under it
c.f(22,14,24,17,EMB,4); c.p(23,15,EMB,1); c.p(23,16,EMB,1); c.p(22,14,EMB,6); c.p(24,17,EMB,2)   # spring barrel
# ---- front panel ----
Y=1
c.h(3,24,17+Y,WAL,7); c.f(3,18+Y,24,27+Y,WAL,4); c.v(3,18+Y,27+Y,WAL,6); c.h(3,24,27+Y,WAL,2); c.v(24,18+Y,27+Y,WAL,3)
c.h(6,21,20+Y,WAL,2); c.v(6,20+Y,25+Y,WAL,2); c.h(6,21,25+Y,WAL,6); c.v(21,20+Y,25+Y,WAL,6)
c.f(7,21+Y,20,24+Y,WAL,3)
for x0,x1,y,t in ((8,12,22+Y,4),(15,19,24+Y,2),(4,5,19+Y,5),(10,16,27+Y,3)): c.h(x0,x1,y,WAL,t)     # grain
c.v(15,21+Y,24+Y,EMB,5); c.p(15,21+Y,EMB,7); c.p(16,21+Y,EMB,6); c.p(17,22+Y,EMB,5); c.p(17,23+Y,EMB,3)   # brass note: stem and flag
c.f(13,23+Y,14,24+Y,EMB,4); c.p(13,23+Y,EMB,6); c.p(14,24+Y,EMB,2); c.p(15,24+Y,EMB,3)
for x0,y0 in ((3,17+Y),(22,17+Y),(3,25+Y),(22,25+Y)):
    c.f(x0,y0,x0+2,y0+2,EMB,4); c.p(x0,y0,EMB,6); c.p(x0+2,y0+2,EMB,2); c.p(x0+1,y0+1,EMB,5)
c.f(12,18+Y,15,19+Y,EMB,4); c.p(12,18+Y,EMB,6); c.p(13,19+Y,EMB,0); c.p(14,19+Y,EMB,1)   # brass keyhole plate under the rim
# ---- right side, in shadow ----
c.f(25,14,28,27+Y,WAL,2); c.v(25,14,27+Y,WAL,3); c.h(25,28,14,WAL,4); c.v(28,15,27+Y,WAL,1)
c.h(25,27,21+Y,WAL,3); c.f(26,25+Y,28,27+Y,EMB,2); c.p(26,25+Y,EMB,4)
# ---- crank on the side ----
c.h(29,30,21+Y,EMB,5); c.v(31,17+Y,21+Y,EMB,4); c.p(31,17+Y,EMB,6)
c.f(29,15+Y,30,17+Y,WAL,6); c.p(29,15+Y,WAL,7); c.p(30,17+Y,WAL,3)
# ---- base moulding and brass feet ----
c.h(2,29,28+Y,WAL,1)
for x in (4,21,26): c.f(x,29+Y,x+1,30+Y,EMB,3); c.p(x,29+Y,EMB,5)
c.im.save(f'{O}/tex/music_box.png')

# ---- Music Cylinders: a pinned brass cylinder with a coloured paper band and a little note on it ----
def ramp_from(base):
    b=hx(base); d=(42,20,24); l=(255,246,220); out=[]
    for t in (0.55,0.38,0.22,0.08): out.append('%02x%02x%02x'%tuple(int(b[i]*(1-t)+d[i]*t) for i in range(3)))
    for t in (0.12,0.3,0.5,0.72): out.append('%02x%02x%02x'%tuple(int(b[i]*(1-t)+l[i]*t) for i in range(3)))
    return out
SHADE={5:6,6:7,7:5,8:4,9:3,10:2}
def cylinder(name,base):
    q=ramp_from(base); c=C(16)
    for y,t in SHADE.items():
        c.h(3,12,y,EMB,t); c.h(7,8,y,q,min(7,t+1))                            # brass body, paper band
    c.h(4,11,4,EMB,2); c.h(4,11,11,EMB,0)                                      # soft darker edges of the brass itself
    for x in (4,10): c.p(x,6,EMB,7); c.p(x,7,EMB,6)                            # pins in two neat rows, each with its shadow
    for x in (5,11): c.p(x,8,EMB,7); c.p(x,9,EMB,4)
    c.p(7,7,q,1); c.p(7,8,q,1); c.p(8,6,q,2); c.p(6,8,q,0)                     # a small note printed on the band
    for y,t in ((5,3),(6,4),(7,3),(8,2),(9,2),(10,1)): c.p(2,y,EMB,t)         # rounded left end cap
    for y,t in ((6,2),(7,1),(8,1),(9,1)): c.p(1,y,EMB,t)
    c.p(0,7,STL,5); c.p(0,8,STL,3)                                             # spindle
    for y,t in ((5,4),(6,6),(7,4),(8,5),(9,3),(10,2)): c.p(13,y,EMB,t)        # gear rim on the right end
    for y in (5,7,9): c.p(14,y,EMB,3)
    c.p(15,7,STL,5); c.p(15,8,STL,3)
    c.im.save(f'{O}/tex/cylinder_{name}.png')
for nm,base in (('cog','b02e26'),('starlit','3c44aa'),('rivet','5e7c16'),('ember','f9801d'),('tinker','8932b8'),('drift','3ab3da')):
    cylinder(nm,base)
print('music box ok')

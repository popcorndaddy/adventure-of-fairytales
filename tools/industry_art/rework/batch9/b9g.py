"""Music Box v3 (owner, 31 Dec 16:10: "a little too detailed ... when one is in there it's closed and when it's empty it
opens") at 16x16 in two states, and Music Cylinders with a coloured music note instead of the band. Preview only."""
import sys
sys.path.insert(0,'/home/user/b1')
from PIL import Image
O='/home/user/b1/v2'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
WAL=['1e1009','2e190d','422514','583319','70421f','885228','a0652f','b97b3b']
EMB=['5a1e0c','7a2a10','983a14','b8581e','d87a2c','ec9e40','ffb03a','ffe6a8']
VEL=['2a0408','44080e','620e16','80161e','9c2026','b8302e','d04a3e','e47056']
STL=['2a2f38','3c434e','545c68','6e7784','8a939e','a8b0b8','c6ccd2','e6eaee']
KEYS={'0':WAL,'A':EMB,'a':VEL,'q':STL}
def sprite(name,rows):
    im=Image.new('RGBA',(16,16),(0,0,0,0)); assert len(rows)==16,name
    for y,r in enumerate(rows):
        assert len(r)==16,(name,y,r)
        for x,ch in enumerate(r):
            if ch=='.': continue
            for st,rp in KEYS.items():
                o=ord(ch)-ord(st)
                if 0<=o<8 and ch.isdigit()==st.isdigit() and ch.isupper()==st.isupper(): im.putpixel((x,y),hx(rp[o])); break
            else: raise ValueError((name,ch))
    im.save(f'{O}/tex/{name}.png')
FRONT=["..365555GF5543.F",
       "..365555G55543E.",
       "..36555FG55543G.",
       "..354444444432..",
       "..222222222221..",
       "...F........F..."]
CLOSED=["................"]*3+[
       "..344444444443..",
       "..466667766654..",
       "..455555555543..",
       "..1EFFFFFFFFE1..",
       "..366666666654.."]+FRONT+["................"]*2
OPEN=["................",
      "..344444444443..",
      "..4cddddddddc4..",
      "..4bcccccccbb4..",
      "..4bbbbbbbbbb4..",
      "..345555555543..",
      "..300000000003..",
      "..3vsvsvsvsvs3..",
      "..366666666654.."]+FRONT+["................"]
sprite('music_box',CLOSED); sprite('music_box_open',OPEN)
def ramp_from(base):
    b=hx(base); d=(42,20,24); l=(255,246,220); out=[]
    for t in (0.55,0.38,0.22,0.08): out.append('%02x%02x%02x'%tuple(int(b[i]*(1-t)+d[i]*t) for i in range(3)))
    for t in (0.12,0.3,0.5,0.72): out.append('%02x%02x%02x'%tuple(int(b[i]*(1-t)+l[i]*t) for i in range(3)))
    return out
SHADE={5:6,6:7,7:5,8:4,9:3,10:2}
def cylinder(name,base):
    q=ramp_from(base); im=Image.new('RGBA',(16,16),(0,0,0,0)); p=lambda x,y,r,t: im.putpixel((x,y),hx(r[t]))
    for y,t in SHADE.items():
        for x in range(3,13): p(x,y,EMB,t)
    for x in range(4,12): p(x,4,EMB,2); p(x,11,EMB,0)
    for x,y in ((4,6),(11,6),(5,9),(10,8)): p(x,y,EMB,7)                          # pins
    for x,y in ((4,7),(11,7),(5,10),(10,9)): p(x,y,EMB,3)
    for y in (5,6,7,8): p(8,y,q,2 if y==5 else 1)                                  # the coloured note: stem
    p(9,5,q,2); p(9,6,q,1)                                                         # flag
    p(6,8,q,3); p(7,8,q,2); p(6,9,q,1); p(7,9,q,0)                                 # head
    for y,t in ((5,3),(6,4),(7,3),(8,2),(9,2),(10,1)): p(2,y,EMB,t)
    for y,t in ((6,2),(7,1),(8,1),(9,1)): p(1,y,EMB,t)
    p(0,7,STL,5); p(0,8,STL,3)
    for y,t in ((5,4),(6,6),(7,4),(8,5),(9,3),(10,2)): p(13,y,EMB,t)
    for y in (5,7,9): p(14,y,EMB,3)
    p(15,7,STL,5); p(15,8,STL,3)
    im.save(f'{O}/tex/cylinder_{name}.png')
for nm,base in (('cog','b02e26'),('starlit','3c44aa'),('rivet','5e7c16'),('ember','5a1a40'),('tinker','8932b8'),('drift','3ab3da')): cylinder(nm,base)
from PIL import ImageDraw
W=Image.new('RGB',(1000,330),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),'Music Box: closed with a Music Cylinder inside, open when empty',fill=(0,0,0))
for i,n in enumerate(['music_box','music_box_open']):
    im=Image.open(f'{O}/tex/{n}.png'); b=im.resize((128,128),Image.NEAREST); W.paste(b,(10+i*170,26),b); W.paste(im,(144+i*170,140),im)
    d.text((10+i*170,160),['with a cylinder','empty'][i],fill=(0,0,0))
d.text((380,6),'Music Cylinders: a coloured note for each song',fill=(0,0,0))
for i,n in enumerate(['cog','starlit','rivet','ember','tinker','drift']):
    c=Image.open(f'{O}/tex/cylinder_{n}.png'); bb=c.resize((112,112),Image.NEAREST); x=380+(i%3)*200; y=26+(i//3)*150
    W.paste(bb,(x,y),bb); W.paste(c,(x+118,y+90),c); d.text((x,y+116),n,fill=(0,0,0))
W.save('/mnt/project-files/aof-previews/industry/rework/batch9_music_box.png'); print('ok')

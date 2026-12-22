from w2 import *
import math
CAGE_L=[
"...........oo...",
"..........odco..",
".........o6do...",
"........o64o....",
".......o64o.....",
"......o64o......",
"......ocbo......",
"......o64o......",
"......o64o......",
".......o64o.....",
"........o64o....",
".........o64o...",
"..........o64ooo",
"...........obcdd",
"............o3bc",
"............obcd",
"..............o5",
"..............o5",
"..............o5",
"..............oc",
"..............o5",
"..............o5",
"..............o3",
"..............o5",
"..............o3",
"..............o5",
"..............o3",
"..............o5",
"..............oc",
"..............o5",
"..............oc",
"...............o",
]
def base():
    g=[list(r) for r in mirror(CAGE_L)]
    # bone charm hanging from the left band
    for y,c in ((7,'a'),(8,'b'),(9,'o')):
        g[y][5]=c
    for (x,y,c) in ((4,9,'o'),(6,9,'o'),(4,10,'o'),(5,10,'h'),(6,10,'o'),(5,11,'o')):
        g[y][x]=c
    return g
FRONT=["..oooo..",".oeeedo.","odeeeddo","oihdciho","odcoocbo",".obcbco.","..oaoao."]
QUART=["..oooo..",".oeeedo.","oeeeddco","odeihdio","odcdcooo",".obbcbo.","..oaoao."]
PROF =["..oooo..",".oeeeco.","oeeeddco","odeeeiho","odccdco.",".obbbcbo","..ooaoao"]
BACK =["..oooo..",".oeeedo.","odeeeddo","odeeddco","odddccbo",".obccbo.","..oooo.."]
flip=lambda s:[r[::-1] for r in s]
SKULLS=[FRONT,QUART,PROF,BACK,flip(PROF),flip(QUART)]
def frame(f,n=12):
    g=base()
    th0=2*math.pi*f/n
    wisps=[]
    for k in range(2):
        pts=[]
        for t in (0,-0.4):
            th=th0+k*math.pi+t
            x=15.5+7.4*math.cos(th); y=7.5+2.6*math.sin(th)-0.6*math.cos(th)
            pts.append((int(round(x)),int(round(y)),math.sin(th)))
        wisps.append(pts)
    def draw_w(front):
        for pts in wisps:
            if (pts[0][2]>0)!=front: continue
            for i,(x,y,_) in reversed(list(enumerate(pts))):
                ch=('i','g')[i] if front else ('h','g')[i]
                if 0<=x<32 and 0<=y<32: g[y][x]=ch
    draw_w(False)
    sk=SKULLS[(f//2)%6]
    bob=1 if f%6 in (3,4,5) else 0
    for y,r in enumerate(sk):
        for x,ch in enumerate(r):
            if ch!='.': g[3+y+bob][12+x]=ch
    draw_w(True)
    return [''.join(r) for r in g]
FRAMES=[frame(f) for f in range(12)]
PIECES['staff3']=FRAMES[0]
def save(dir='/tmp/b5'):
    from PIL import Image
    strip=Image.new('RGBA',(32,32*12))
    ims=[img(fr) for fr in FRAMES]
    for i,im in enumerate(ims): strip.paste(im,(0,32*i))
    strip.save(dir+'/staff_strip.png')
    big=[]
    for im in ims:
        b=Image.new('RGBA',(320,320),(139,139,139,255)); s=im.resize((320,320),Image.NEAREST); b.paste(s,(0,0),s); big.append(b.convert('P',palette=Image.ADAPTIVE))
    big[0].save(dir+'/staff.gif',save_all=True,append_images=big[1:],duration=200,loop=0)
if __name__=='__main__':
    save()
    from PIL import Image
    out=Image.new('RGBA',(3*330,2*330),(139,139,139,255))
    for i in range(6):
        s=img(FRAMES[i*2]).resize((320,320),Image.NEAREST); out.paste(s,((i%3)*330+5,(i//3)*330+5),s)
    out.save('/tmp/b5/staff_frames.png')

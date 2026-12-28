import cv2,numpy as np,math,sys,subprocess
from player import *
cv2.setNumThreads(1)
L=24.; FPS=30; N=int(L*FPS); W_,H_=1920,1080; TAU=2*math.pi
rs=np.random.RandomState(11)
def poly(pts,b=0):
    m=np.zeros((H_,W_),np.uint8); cv2.fillPoly(m,[np.array(pts,np.int32)],255); m=m.astype(np.float32)/255
    return cv2.GaussianBlur(m,(0,0),b) if b else m
def sm(x): x=min(max(x,0),1); return x*x*x*(x*(6*x-15)+10)
def track(keys,t):
    """eased pose track: settles into and out of every key"""
    if t<=keys[0][0]: return np.array(keys[0][1],float)
    for (a,va),(b,vb) in zip(keys,keys[1:]):
        if t<b: return np.array(va,float)+(np.array(vb,float)-np.array(va,float))*sm((t-a)/(b-a))
    return np.array(keys[-1][1],float)
def loopnoise(seed,t,rate):
    """smooth 0-centred flicker that repeats every L seconds"""
    r=np.random.RandomState(seed); v=0
    for k in range(4):
        f=max(1,int(rate*L*(.45+.55*k*r.uniform(.8,1.2)))); v+=math.sin(TAU*(f*t/L+r.rand()))*(1/(1+k))
    return v/2.08
# ------------------------------------------------------------------ base picture and masks
P=cv2.imread('plate2.png')[...,::-1].copy(); land=cv2.imread('land.png',0)>127
lum=P.mean(2); yy,xx=np.mgrid[0:H_,0:W_].astype(np.float32)
for bx in ((1010,470,1245,585),(1555,440,1765,545)):
    r=np.zeros_like(land); r[bx[1]:bx[3],bx[0]:bx[2]]=1; land&=~(r&(lum>104))
land&=~((xx-1806)**2+(yy-117)**2<98**2)|((yy>185)&(xx>1800)&(lum<42))
landf=cv2.GaussianBlur(land.astype(np.float32),(0,0),.8)
far=poly([(1000,200),(1780,200),(1780,760),(1000,760)])*landf      # castle and cliff: hide the dragon only while it's far
tree=landf*((xx>1745)&(yy>170)|(xx<700)).astype(np.float32)
sky=(1-landf)*np.clip((600-yy)/60,0,1); skyd=cv2.GaussianBlur(cv2.erode((sky>.5).astype(np.uint8),np.ones((25,25),np.uint8)).astype(np.float32),(0,0),9)
moonm=np.clip((np.hypot(xx-1806,yy-117)-104)/40,0,1); skyd*=moonm
# swaying plants: weight and stiffness (rooted at the bottom, or at the top for hanging leaves)
sway=poly([(0,770),(250,770),(260,1080),(0,1080)],14)*4.0+poly([(0,1000),(1920,1000),(1920,1080),(0,1080)],16)*3.2
sway+=poly([(1300,900),(1640,900),(1640,1080),(1300,1080)],18)*3+poly([(1720,800),(1920,760),(1920,1080),(1680,1080)],16)*3.4
sway+=poly([(1128,800),(1300,800),(1300,900),(1128,915)],10)*3+poly([(215,480),(395,480),(395,720),(330,680),(215,600)],12)*2.4+poly([(405,640),(560,640),(720,800),(720,855),(405,850)],12)*2
sway+=poly([(300,0),(730,0),(700,70),(620,230),(300,200)],16)*2.6+poly([(1790,200),(1920,190),(1920,760),(1840,700),(1770,400)],14)*2.4
sway=np.minimum(sway,4.4); sway*=1-poly([(225,235),(355,235),(355,370),(225,370)],8)
bph=(np.floor(xx/54)*1.7+np.floor(yy/64)*2.3)                       # neighbouring clumps move out of step
bph=cv2.GaussianBlur(bph.astype(np.float32),(0,0),14)
lake=poly([(1112,745),(1580,745),(1560,800),(1500,835),(1290,835),(1190,820),(1130,775)],3)*(1-poly([(1140,740),(1190,740),(1190,840),(1140,840)],3))
falls=poly([(1406,575),(1500,573),(1503,722),(1406,724)],3)+poly([(1284,632),(1309,630),(1305,724),(1280,724)],2.5)
falls*=np.clip((P[...,2].astype(np.float32)-70)/60,0,1)
fn=np.random.RandomState(5).rand(256,96).astype(np.float32); fn=cv2.GaussianBlur(np.tile(fn,(3,1)),(0,0),sigmaX=.7,sigmaY=7)[256:512]; fn=(fn-fn.mean())/fn.std()
warm=np.clip((P[...,0].astype(np.float32)-P[...,2].astype(np.float32)-70)/90,0,1)
# castle windows, each with its own candle
wm=((P[...,0]>190)&(P[...,1]>120)&(P[...,2]<150)&land).astype(np.uint8); wm[:,:1170]=0; wm[:,1640:]=0; wm[:400]*=1; wm[640:]=0
wn,wl,ws,_=cv2.connectedComponentsWithStats(wm); wseed=rs.randint(0,9999,wn)
wl=cv2.dilate(wl.astype(np.float32),np.ones((3,3))).astype(int)
def glow(x,y,r,pw=2.): d=np.hypot(xx-x,yy-y)/r; return np.clip(1-d,0,1)**pw
LAN=[(298,300,230,41),(275,770,210,42),(1682,706,190,43)]
lang=[(glow(x,y,r)*(.35+.65*np.clip(P.max(2)/170.,0,1)),glow(x,y,46,1.2)*warm,s) for x,y,r,s in LAN]
FX,FY=940.,868.
fireg=np.clip(1-np.hypot((xx-FX)/760,(yy-835)/430),0,1)**1.7*np.clip(warm*1.15+.12,0,1); fireair=glow(FX,770,420,2.2)
logs=((lum<112)&(yy>800)).astype(np.float32)*poly([(815,905),(828,868),(890,822),(920,822),(1045,872),(1060,925),(815,925)]); logs=cv2.GaussianBlur(logs,(0,0),.9)
stars=[]
EXC=np.clip(P.astype(np.float32)-cv2.medianBlur(P,21).astype(np.float32),0,None)
g=cv2.morphologyEx(P.max(2),cv2.MORPH_TOPHAT,np.ones((9,9),np.uint8)); sn,sl,ss,sc=cv2.connectedComponentsWithStats(((g>60)&~land&(yy<330)&(moonm>.9)).astype(np.uint8))
SMK=np.zeros((H_,W_),np.float32)
for i in range(1,sn): x,y=map(int,sc[i]); cv2.circle(SMK,(x,y),min(6+ss[i,4]//4,14)-1,1,-1); stars.append((int(sc[i][0]),int(sc[i][1]),min(6+ss[i,4]//4,14),rs.randint(3,9),rs.rand()))
EXC*=SMK[...,None]; PN=np.clip(P-EXC,0,255).astype(np.uint8)          # the painting without its stars, so clouds can drift under them
# ------------------------------------------------------------------ logo, relit for the night
def make_logo():
    c=cv2.imread('logo_src.png')[...,::-1].astype(np.float32)/255; a=cv2.GaussianBlur(cv2.imread('logo_mask2.png',0).astype(np.float32)/255,(0,0),.6)
    h,w=a.shape; Y,X=np.mgrid[0:h,0:w].astype(np.float32); al=c**2.2
    grey=al.mean(2,keepdims=True); al=grey+(al-grey)*1.05
    m=(a>.5).astype(np.float32); v=cv2.GaussianBlur(c.mean(2),(0,0),1.2)
    # light coming from the moon, upper right: the letters' own relief gives the slopes
    gx=cv2.Sobel(v,cv2.CV_32F,1,0,ksize=3); gy=cv2.Sobel(v,cv2.CV_32F,0,1,ksize=3); rel=np.clip((-gx*.6+gy*.8)*1.1,-.25,.5)
    edge=np.clip(m-np.roll(np.roll(m,2,0),-2,1),0,1); edge=cv2.GaussianBlur(edge,(0,0),.7)*(v>.05)
    amb=np.array([.30,.26,.62]); moon=np.array([.62,.62,1.25]); top=np.clip(1.15-Y/h*.75,.3,1)[...,None]
    out=al*(amb*.75+moon*(.62+rel[...,None])*top)
    lan=[(60,205),(530,234),(902,204)]; pools=[]
    for x,y in lan: pools.append(np.clip(1-np.hypot((X-x)/170,(Y-y)/120),0,1)**2.1)
    up=np.clip((Y-150)/130,0,1)*np.clip(1-np.abs(X-490)/470,0,1)*np.clip(-gy*2.2+.25,0,1.2)    # the campfire from below
    em=np.zeros((h,w),np.float32)
    for x,y in lan: em=np.maximum(em,(np.hypot((X-x)/15,(Y-y)/22)<1)*np.clip((c[...,0]-.72)/.2,0,1)*np.clip((c[...,0]-c[...,2]-.12)/.2,0,1))
    em=cv2.GaussianBlur(em,(0,0),.8)
    fl=((c[...,0]>c[...,1]+.2)&(c[...,2]>c[...,1]+.12)).astype(np.float32); out*=1+fl[...,None]*np.array([.5,.1,.9])
    out+=edge[...,None]*np.array([.20,.21,.46])
    layers=[out,al*np.array([1.9,.92,.30])*pools[0][...,None],al*np.array([1.9,.92,.30])*pools[1][...,None],al*np.array([1.9,.92,.30])*pools[2][...,None],al*np.array([1.15,.36,.10])*up[...,None],em[...,None]*np.array([1.5,.80,.28])]
    s=.835; nw,nh=int(w*s),int(h*s); r=lambda q:cv2.resize(q.astype(np.float32),(nw,nh),interpolation=cv2.INTER_AREA)
    A=r(a)[...,None]; return [r(q*a[...,None])/np.maximum(A,.02) for q in layers],A,[(x*s,y*s) for x,y in lan]
LG,LA,LLAN=make_logo(); lh,lw=LA.shape[:2]; LX,LY=956-lw//2,16
full=np.zeros((H_,W_),np.float32); full[LY:LY+lh,LX:LX+lw]=LA[...,0]
halo=np.clip(cv2.GaussianBlur(full,(0,0),26)*.75+cv2.GaussianBlur(full,(0,0),7)*.35,0,.72)[...,None]
haze=cv2.GaussianBlur(cv2.warpAffine(full,np.float32([[1,0,0],[0,1,10]]),(W_,H_)),(0,0),46)[...,None]*np.array([.30,.17,.52],np.float32)*.16
# ------------------------------------------------------------------ the dragon's flight
DR=Dragon(); DR.tex[...,:3]=np.minimum(DR.tex[...,:3]*2.1+np.array([.0035,.002,.008]),1)
#      t   screen x,y   distance
CP=[(0,1420,318,1700),(3,1600,345,1650),(5.6,1745,250,1500),(7.6,1800,172,1150),(9.4,1712,152,790),(11.2,1560,190,580),(12.9,1365,290,590),(14.6,1180,392,720),(16.6,1062,436,980),(18.6,1090,425,1300),(21.2,1240,360,1550)]
DF=1995.
def cpos(k): _,x,y,d=CP[k%len(CP)]; return V((x-960)*d/DF,(560-y)*d/DF,-d)
def dpos(t):
    t%=L; k=[c[0] for c in CP]+[L]; i=max(j for j in range(len(CP)) if k[j]<=t); n=len(CP)
    T=lambda j:k[j] if 0<=j<n else (k[j-n]+L if j>=n else k[j+n]-L)
    p0,p1,p2,p3=cpos(i-1),cpos(i),cpos(i+1),cpos(i+2); t0,t1,t2,t3=T(i-1),T(i),T(i+1),T(i+2)
    m1=(p2-p0)/(t2-t0)*(t2-t1); m2=(p3-p1)/(t3-t1)*(t2-t1); u=(t-t1)/(t2-t1)
    return (2*u**3-3*u*u+1)*p1+(u**3-2*u*u+u)*m1+(-2*u**3+3*u*u)*p2+(u**3-u*u)*m2
def smoothp(t): 
    o=[-.45,-.3,-.15,0,.15,.3,.45]; w=[.4,.8,1.1,1.2,1.1,.8,.4]; return sum(a*dpos(t+b) for a,b in zip(w,o))/sum(w)
# wing beats: harder when climbing, long glides on the way past; the count comes out whole so the loop joins
gk=[(0,.7),(2.2,.15),(5,.1),(8.6,.0),(10.2,.55),(11.2,.95),(13.0,.95),(14.2,.1),(18,.05),(20.4,.6),(L,.7)]
gl=np.array([float(track(gk,i/FPS)) for i in range(N)]); rate=.62*(1-gl*.8); cyc=np.cumsum(rate)/FPS; cyc*=round(cyc[-1])/cyc[-1]; cyc-=cyc[0]
TILT=[(0,.35),(5.6,.35),(8,.55),(10.5,.72),(12.2,.80),(14.2,.78),(16.5,.45),(19,.35),(L,.35)]
KBV=-.62
def dragon(i):
    t=i/FPS; p=smoothp(t); v=(smoothp(t+.12)-smoothp(t-.12))/.24; a=(smoothp(t+.35)-2*p+smoothp(t-.35))/.1225
    kp=float(track([(0,0),(10.6,0),(12,1),(15,1),(17,0),(L,0)],t)); f=unit(v*V(1,1-.95*kp,1)); side=unit(np.cross(f,V(0,1,0))); bank=np.clip(np.dot(a,side)/max(np.linalg.norm(v),60)*.8,-.62,.62)
    kb=float(track([(0,0),(10.2,0),(11.5,1),(12.3,1),(13.6,0),(L,0)],t)); bank=bank*(1-kb)+KBV*kb
    up=unit(np.cross(side,f)); up=up*math.cos(bank)+side*math.sin(bank); side=np.cross(f,up)
    th=float(track(TILT,t)); c_,s_=math.cos(th),math.sin(th); Q=np.array([[1,0,0],[0,c_,-s_],[0,s_,c_]]); f,side,up=Q@f,Q@side,Q@up   # nose down as it dives toward us: the wings open up to the eye
    ph=cyc[i]; g=gl[i]; lag=lambda k:math.sin(TAU*(ph-k)); turn=bank*30
    ex={'Neck1':(lag(.1)*3*(1-g)-4,-turn*.35,0),'Neck2':(lag(.16)*3*(1-g),-turn*.35,0),'Neck3':(-lag(.1)*3*(1-g)+3,-turn*.3,0),'Head':(4,-turn*.2,0)}
    ex['armL1']=(0,0,24*g);ex['armR1']=(0,0,-24*g)
    for k in range(1,6): ex[f'Tail{k}']=(lag(.12*k)*3.6*(1-g*.6)+1.5,turn*.42+math.sin(TAU*(3*t/L*2-.13*k))*4.5,0)
    q=DR.quads(ph,g,ex); q=q-np.array([0,-11,6]); q[...,1]+=(-math.cos(TAU*(ph-.08)))*2.2*(1-g)
    M=np.stack([np.cross(up,-f),up,-f],1); q=q@M.T+p
    d=-p[2]; s=DF/d; cx,cy=960+p[0]*s,560-p[1]*s; r=int(105*s)+8; x0,y0=int(cx)-r,int(cy)-r; SS=3
    haz=np.clip((d-560)/1500,0,1); gi=(t/L*4%1)*16; g0=DR.glow[int(gi)%16]; g1=DR.glow[(int(gi)+1)%16]; w=gi%1; G=g0*(1-w)+g1*w
    G=G.copy(); G[...,:3]*=2.6*(1-.85*haz); e=DR.eyes[...,3:]; G=np.where(e>.1,np.concatenate([np.full_like(e,2.6),np.full_like(e,.5),np.full_like(e,3.2),np.ones_like(e)],2),G)
    li=[(.55,.55,-.62,3.2,3.0,6.6,0,0),(.45,.8,.45,2.2,2.0,4.4,0,0),(-.1,-.75,-.3,2.4,.85,.9,0,0)]
    o,z=raster(q,DR.uv,np.zeros(len(q)),DR.tex,np.ascontiguousarray(G.astype(np.float32)),li,[.75*(1-.6*haz),.7*(1-.6*haz),1.7*(1-.6*haz),.8*(1-.6*haz),.42*(1-.6*haz),.75*(1-.6*haz)],2*r*SS,2*r*SS,DF*SS,(960-x0)*SS,(560-y0)*SS,0.,rim=(.05,.045,.13))
    o[...,:3]*=o[...,3:]; o=cv2.resize(o,(2*r,2*r),interpolation=cv2.INTER_AREA); return o,x0,y0,d,haz
# ------------------------------------------------------------------ the campfire
CELL=9; GW,GH=26,40
RAMP=np.array([(150,30,8),(214,62,12),(250,112,20),(255,160,38),(255,206,82),(255,240,160)],np.float32)
nz=[np.random.RandomState(60+k).rand(48,GW//(3-k)+4).astype(np.float32) for k in range(3)]
def fbm(X,Yv,k): 
    n=nz[k]; h,w=n.shape; x=X%w;y=Yv%h; x0=np.floor(x).astype(int);y0=np.floor(y).astype(int); a=x-x0;b=y-y0;a=a*a*(3-2*a);b=b*b*(3-2*b)
    g=lambda j,i:n[j%h,i%w]; return (g(y0,x0)*(1-a)+g(y0,x0+1)*a)*(1-b)+(g(y0+1,x0)*(1-a)+g(y0+1,x0+1)*a)*b
FL=[(3.55,1.),(4.35,.8),(14.42,.75)]                                # when a poke or the pebble stirs the fire
def flare(t): return sum(a*sm((t-s)/.12)*math.exp(-max(t-s,0)/.55) for s,a in FL if t>s)
TON=[(-6.0,.60,4.6,2,.1),(-1.2,1.0,6.4,3,.55),(4.6,.78,5.2,2,.8),(8.6,.42,3.4,3,.3)]       # tongues: place, height, width, sway beat, phase
def flame(t):
    t=math.floor(t*20)/20; fl=flare(t); Y,X=np.mgrid[0:GH,0:GW].astype(np.float32); up=(GH-1-Y); u=(X-(GW-1)/2); h=np.full((GH,GW),-9.,np.float32)
    n=.60*fbm(X/3.2,up/5.2-48*t*7/L,0)+.40*fbm(X/2,up/3.4-48*t*11/L+9,1)
    for k,(cx,ht,w,bt,ph) in enumerate(TON):
        H=(22+7*fl)*ht*(1+.20*loopnoise(20+k,t,1.5)); b=up/H; sw=(1.5*math.sin(TAU*(bt*3*t/L+ph))+.9*loopnoise(30+k,t,.9))*np.clip(b,0,1.3)**1.4
        c=u-cx*(1-.35*b)-sw-.9*np.sin(b*6-TAU*t*(15+3*k)/L+k)*b; wid=w*(1+.12*fl)*np.clip(1.05-b,0,1)**.62+.01
        h=np.maximum(h,(1-np.abs(c)/wid)*.95-b*.50+.34)
    h+=(n-.5)*(.9+1.3*np.clip(up/22,0,1.4)); bed=np.clip(1-np.abs(u)/11.5,0,1)**.5*np.clip(1-up/6,0,1)*.75; h=np.maximum(h,bed+(n-.5)*.8)-np.clip((up-15-8*fl)/8,0,9)*.55
    lv=np.digitize(h,[.12,.24,.38,.56,.76,.98]); a=(lv>0).astype(np.float32); col=RAMP[np.clip(lv-1,0,5)]
    al=np.where(lv==1,.62,np.where(lv==2,.86,1.))*a
    return col,al,fl
SM=[(rs.rand(),rs.uniform(-34,34),rs.uniform(18,44),rs.randint(2,5),rs.rand()) for _ in range(17)]
EMB=[(rs.rand(),rs.uniform(-70,70),rs.uniform(170,430),rs.uniform(10,46),rs.randint(2,6),rs.rand(),rs.uniform(2,4.4),rs.randint(4,9)) for _ in range(34)]
FFL=[(rs.uniform(200,1750),rs.uniform(430,1010),rs.randint(1,3),rs.randint(1,4),rs.rand(),rs.rand(),rs.uniform(30,80),rs.randint(3,7)) for _ in range(17)]
def spark(t):
    out=[]
    for s,a in FL:
        r=np.random.RandomState(int(s*100))
        for k in range(int(26*a)+6):
            life=r.uniform(.7,1.9); an=r.uniform(-.95,.95); sp=r.uniform(120,330)*a**.4; dt=t-s-r.uniform(0,.12)
            if 0<dt<life: q=dt/life; out.append((FX-18+math.sin(an)*sp*dt*(1-.35*q)+8*math.sin(dt*9+k),832-math.cos(an)*sp*dt*(1-.42*q)+30*dt*dt,(1-q)**.8,r.uniform(2.6,5)))
    return out
def dot(img,x,y,r,col,a,gl=0):
    """a small square light with a soft glow, like the ones in the picture"""
    if gl:
        R=int(gl); X0,Y0=int(x)-R,int(y)-R; x0,y0,x1,y1=max(X0,0),max(Y0,0),min(X0+2*R,W_),min(Y0+2*R,H_)
        if x1>x0 and y1>y0:
            d=np.hypot(xx[y0:y1,x0:x1]-x,yy[y0:y1,x0:x1]-y)/R; img[y0:y1,x0:x1]+=(np.clip(1-d,0,1)**2.6*a*.55)[...,None]*np.array(col,np.float32)
    x0,y0,x1,y1=x-r,y-r,x+r,y+r; X0,Y0,X1,Y1=int(math.floor(x0)),int(math.floor(y0)),int(math.ceil(x1)),int(math.ceil(y1))
    if X0<0 or Y0<0 or X1>=W_ or Y1>=H_: return
    cxv=np.clip(np.minimum(np.arange(X0,X1)+1,x1)-np.maximum(np.arange(X0,X1),x0),0,1);cyv=np.clip(np.minimum(np.arange(Y0,Y1)+1,y1)-np.maximum(np.arange(Y0,Y1),y0),0,1)
    m=(cyv[:,None]*cxv[None]*a)[...,None]; img[Y0:Y1,X0:X1]=img[Y0:Y1,X0:X1]*(1-m)+np.array(col,np.float32)*m
from acting import figure
def frame(i,parts=False):
    t=i/FPS; fl=flare(t); ff=1+.10*loopnoise(7,t,1.7)+.06*loopnoise(8,t,4.1)+.34*fl
    # plants, leaves, lake: one warp of the painting
    wind=.65+.35*math.sin(TAU*2*t/L+.6)
    dx=sway*(np.sin(TAU*5*t/L+bph)*wind+.35*np.sin(TAU*11*t/L+bph*2.1)); dy=sway*.22*np.sin(TAU*5*t/L+bph+1.1)
    dx=dx+lake*(2.6*np.sin(yy*.55+TAU*14*t/L)+1.5*np.sin(yy*1.3-TAU*9*t/L)*np.sin(xx*.05+TAU*5*t/L))
    b=cv2.remap(PN,(xx+dx).astype(np.float32),(yy+dy).astype(np.float32),cv2.INTER_LINEAR,borderMode=cv2.BORDER_REFLECT).astype(np.float32)
    # clouds drift: two copies half a cycle apart, faded so neither ever jumps
    PER=L/2; ph=(t%PER)/PER; ph2=((t+PER/2)%PER)/PER; w1=.5-.5*math.cos(TAU*ph)
    roi=(slice(0,620),slice(420,1920)); xr,yr=xx[roi],yy[roi]
    c1=cv2.remap(PN,xr+(ph-.5)*26,yr+(ph-.5)*-3,cv2.INTER_LINEAR); c2=cv2.remap(PN,xr+(ph2-.5)*26,yr+(ph2-.5)*-3,cv2.INTER_LINEAR)
    k=skyd[roi][...,None]; b[roi]=b[roi]*(1-k)+(c1.astype(np.float32)*w1+c2.astype(np.float32)*(1-w1))*k
    for x,y,r,n,p0 in stars:
        g=.74+.46*math.sin(TAU*(n*t/L+p0)); b[y-r:y+r,x-r:x+r]+=EXC[y-r:y+r,x-r:x+r]*g
    # waterfalls
    fy=slice(565,730);fx=slice(1275,1510); yi=((yy[fy,fx]*1.0-t*256*14/L)%256); xi=(xx[fy,fx]%96)
    n=cv2.remap(np.vstack([fn,fn[:2]]),xi.astype(np.float32),yi.astype(np.float32),cv2.INTER_LINEAR); b[fy,fx]*=1+(falls[fy,fx]*.20*n)[...,None]
    # candle-lit windows
    gv=np.ones(wn,np.float32)
    for j in range(1,wn): gv[j]=1+.13*loopnoise(wseed[j],t,.7)
    gv[0]=1; r=(slice(300,640),slice(1170,1640)); b[r]*=gv[wl[r]][...,None]
    for (g,core,s) in lang:
        q=loopnoise(s,t,1.3)*.6+loopnoise(s+50,t,3.3)*.4; b+=b*(g*.24*q+core*.10*q)[...,None]; b+=(g*(5+7*q))[...,None]*np.array([1.,.52,.16],np.float32)
    # the dragon
    o,x0,y0,d,hz=dragon(i); h=o.shape[0]; X0,Y0=max(x0,0),max(y0,0); X1,Y1=min(x0+h,W_),min(y0+h,H_)
    if X1>X0 and Y1>Y0:
        o=o[Y0-y0:Y1-y0,X0-x0:X1-x0]; a=o[...,3:]; c=np.clip(o[...,:3]/np.maximum(a,1e-3),0,None); c=(np.clip(c/(1+c*.3),0,1)**(1/2.2))*255
        bb=b[Y0:Y1,X0:X1]; air=cv2.blur(bb,(61,61)); c=c*(1-.22*hz)+air*.8*.22*hz
        cov=tree[Y0:Y1,X0:X1]+(far[Y0:Y1,X0:X1] if d>1000 else 0); a=a*(1-np.clip(cov,0,1))[...,None]; b[Y0:Y1,X0:X1]=bb*(1-a)+c*a
    # logo
    b=b*(1-halo*np.array([1.,1.,.92],np.float32))+haze*255*.6
    lq=[1+.16*loopnoise(90+k,t,1.4)+.07*loopnoise(95+k,t,3.6) for k in range(3)]
    lin=LG[0]+LG[1]*lq[0]+LG[2]*lq[1]+LG[3]*lq[2]+LG[4]*ff*ff+LG[5]*(sum(lq)/3)
    lin=lin*np.array([.84,.86,.90]); lc=np.clip(lin/(1+lin*.22),0,1)**(1/2.2)*255; rr=(slice(LY,LY+lh),slice(LX,LX+lw)); b[rr]=b[rr]*(1-LA)+lc*LA
    for k,(x,y) in enumerate(LLAN):
        x+=LX;y+=LY;R=74;s=(slice(int(y)-R if y>R else 0,int(y)+R),slice(int(x)-R,int(x)+R)); b[s]+=(np.clip(1-np.hypot(xx[s]-x,yy[s]-y)/R,0,1)**2.4*52*lq[k])[...,None]*np.array([1.,.55,.18],np.float32)
    # firelight on the camp, then flames, logs and smoke
    b+=b*(fireg*(ff-1)*1.15)[...,None]; b+=(fireair*(26*ff-14))[...,None]*np.array([1.,.40,.10],np.float32)
    for p0,ox,wob,n,q0 in SM:
        k=(n*t/L+p0)%1; sx=round((FX+ox*(.35+k)+wob*math.sin(TAU*(k*1.3+q0))*k+16*k)/11)*11; sy=round((700-255*k)/11)*11; sz=int(2+3*math.sin(math.pi*min(k*1.25,1)))*11
        a=.17*math.sin(math.pi*k)**1.2; col=np.array([196,128,104],np.float32)*(1-k)+np.array([112,84,128],np.float32)*k
        b[sy-sz//2:sy+sz//2,sx-sz//2:sx+sz//2]=b[sy-sz//2:sy+sz//2,sx-sz//2:sx+sz//2]*(1-a)+col*a
    base=b[800:930,800:1070].copy(); col,al,_=flame(t); fw,fh=GW*CELL,GH*CELL; fx0=int(FX-fw/2);fy0=int(FY-fh)+14
    C=cv2.resize(col,(fw,fh),interpolation=cv2.INTER_NEAREST);A=cv2.resize(al,(fw,fh),interpolation=cv2.INTER_NEAREST)
    blo=cv2.GaussianBlur(cv2.copyMakeBorder(C*A[...,None],70,40,70,70,cv2.BORDER_CONSTANT),(0,0),20); s=(slice(fy0-70,fy0+fh+40),slice(fx0-70,fx0+fw+70)); b[s]+=blo*.50
    s=(slice(fy0,fy0+fh),slice(fx0,fx0+fw)); b[s]=b[s]*(1-A[...,None])+C*A[...,None]
    lg=logs[800:930,800:1070,None]; b[800:930,800:1070]=b[800:930,800:1070]*(1-lg)+np.clip(base*(1.05+.35*fl),0,255)*lg
    for p0,ox,ht,wob,n,q0,sz,tw in EMB:
        k=(n*t/L+p0)%1; dot(b,FX+ox*(.3+k*1.2)+wob*math.sin(TAU*(k*1.6+q0))*k,815-ht*k*1.25,sz*(1-.5*k)/2+.5,(255,150-60*k,50-30*k),(1-k)**.7*(.75+.25*math.sin(TAU*(tw*3*t/L+q0))),11)
    # the player
    bg_only=b.copy() if parts else None
    b=figure(b,t,ff)
    for x,y,a,r in spark(t): dot(b,x,y,r*.5+.4,(255,190*a+50,70*a),min(a*1.2,1),13)
    for x,y,n1,n2,p1,p2,amp,bl in FFL:
        g=max(0,math.sin(TAU*(bl*t/L+p1)))**1.5
        if g<.12: continue
        dot(b,x+amp*math.sin(TAU*(n1*t/L+p1))+.4*amp*math.sin(TAU*(n2*2*t/L+p2)),y+.45*amp*math.sin(TAU*(n2*t/L+p2)),2.3,(255,214,96),g,20)
    o=np.clip(b,0,255).astype(np.uint8); return (o,np.clip(bg_only,0,255).astype(np.uint8)) if parts else o
if __name__=='__main__':
    m=sys.argv[1]
    if m=='still':
        for t in sys.argv[2:]: cv2.imwrite(f'st_{t}.png',frame(int(float(t)*FPS))[...,::-1])
    elif m=='run':
        k,n,out=int(sys.argv[2]),int(sys.argv[3]),sys.argv[4]; a,b=N*k//n,N*(k+1)//n
        p=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','rawvideo','-pix_fmt','rgb24','-s','1920x1080','-r',str(FPS),'-i','-','-threads','1','-c:v','libx264','-preset','veryfast','-crf','12','-pix_fmt','yuv420p',out],stdin=subprocess.PIPE)
        for i in range(a,b): p.stdin.write(frame(i).tobytes())
        p.stdin.close(); p.wait()

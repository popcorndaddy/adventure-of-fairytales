from eng import *
V=lambda *a:np.array(a,float)
def unit(v): return v/(np.linalg.norm(v)+1e-9)
# local model axes: r = the player's right, u = up, f = forward. World: X right, Y up, Z toward the viewer.
def Rr(a): # lean: up -> forward
    c,s=math.cos(a),math.sin(a); return np.array([[1,0,0],[0,c,-s],[0,s,c]])   # acts on (r,u,f)
def Ru(a): # turn: forward -> right
    c,s=math.cos(a),math.sin(a); return np.array([[c,0,s],[0,1,0],[-s,0,c]])
def Rf(a): # tilt: up -> right
    c,s=math.cos(a),math.sin(a); return np.array([[c,s,0],[-s,c,0],[0,0,1]])
def root(yaw):  # yaw 0 faces +X; positive turns away from the viewer
    f=V(math.cos(yaw),0,-math.sin(yaw)); u=V(0,1,0); r=np.cross(f,u); return np.stack([r,u,f],1)
class Mesh:
    def __init__(s): s.q=[];s.uv=[];s.lay=[]
    def quad(s,c,uv,lay): s.q.append(c);s.uv.append(uv);s.lay.append(lay)
    def sides(s,A,B,uv,w,d,v0,v1,lay):
        """A, B: top and bottom rings (right-back, right-front, left-front, left-back); v0,v1: rows of the side strip"""
        U,VV=uv; rb,rf,lf,lb=0,1,2,3; h=v1-v0; y=VV+d+v0
        s.quad([A[rb],A[rf],B[rf],B[rb]],(U,y,d,h),lay); s.quad([A[rf],A[lf],B[lf],B[rf]],(U+d,y,w,h),lay)
        s.quad([A[lf],A[lb],B[lb],B[lf]],(U+d+w,y,d,h),lay); s.quad([A[lb],A[rb],B[rb],B[lb]],(U+2*d+w,y,w,h),lay)
    def cap(s,R,uv,w,d,top,lay):
        U,VV=uv; rb,rf,lf,lb=R
        s.quad([rb,lb,lf,rf],(U+d+(0 if top else w),VV,w,d),lay)
def ring(M,o,w,d,grow=0,stretch=1):
    a,b=w/2+grow,(d/2+grow)*stretch
    return np.array([o+M@V(a,0,-b),o+M@V(a,0,b),o+M@V(-a,0,b),o+M@V(-a,0,-b)])
def halfway(A,B):
    r=A[:,0]; u=unit(A[:,1]+B[:,1]); return frame(-u,r)
def limb(m,uv,w,h,d,M0,o,up,split,M1,Mm,st,lay=0,g=0):
    """a limb hanging from pivot o (top is `up` above it), bent at `split` below the pivot; the corner is cut like a real
    elbow by two rings one texel either side of the joint"""
    j=o-M0@V(0,split,0); L=h-up-split; s=int(up+split); a=halfway(M0,Mm); b2=halfway(Mm,M1)
    c=np.clip(np.dot(M0[:,1],M1[:,1]),-1,1); k=1/math.cos(math.acos(c)/4); e=1.0+.5*max(0,-c)
    t=ring(M0,o+M0@V(0,up+g,0),w,d,g); p=ring(a,j+M0@V(0,e,0),w,d,g,k); q=ring(b2,j-M1@V(0,e,0),w,d,g,k); b=ring(M1,j-M1@V(0,L+g,0),w,d,g)
    m.sides(t,p,uv,w,d,0,s-1,lay|4); m.sides(p,q,uv,w,d,s-1,s+1,lay|6); m.sides(q,b,uv,w,d,s+1,h,lay|2); m.cap(t,uv,w,d,True,lay); m.cap(b,uv,w,d,False,lay)
    return j-M1@V(0,L,0)
def ik(S,T,l1,l2,pole):
    """elbow/knee position and the two frames (down axis along the bone, bend axis shared)"""
    d=T-S; n=np.linalg.norm(d); n=min(max(n,abs(l1-l2)+.05),l1+l2-.02); d=unit(d)
    a=(l1*l1-l2*l2+n*n)/(2*n); h=math.sqrt(max(l1*l1-a*a,0)); p=unit(pole-d*np.dot(pole,d)); E=S+d*a+p*h; W=S+d*n
    return E,W,p
def frame(down,r): # columns r,u,f with -u = down
    u=-unit(down); r=unit(r-u*np.dot(r,u)); f=np.cross(u,r); return np.stack([r,u,f],1)
def bone(S,T,l1,l2,pole,sgn):
    E,W,p=ik(S,T,l1,l2,pole); a,b=unit(E-S),unit(W-E)
    rr=np.cross(a,p)*sgn; rr=unit(rr); M0=frame(a,rr);M1=frame(b,rr); mid=frame(unit(a+b),rr); c=np.clip(np.dot(a,b),-1,1); st=1/max(math.cos(math.acos(c)/2),.45)
    return M0,M1,mid,st,E,W
SK=load_tex('skin.png'); ATL=np.zeros((80,64,4),np.float32); ATL[:64]=SK; ATL[:64,:,:3]=ATL[:64,:,:3]*.62/(ATL[:64,:,:3].max(2,keepdims=True)*.45+.55)
rng=np.random.RandomState(4)
wood=np.array([[.36,.21,.10],[.30,.17,.08],[.43,.27,.13],[.25,.14,.07]])**2.2*1.4
for y in range(16):
    for x in range(8): ATL[64+y,x,:3]=wood[(x+y//2+rng.randint(0,2))%4]
    ATL[64+y,:8,3]=1
ATL[:64,:,:3]=np.maximum(ATL[:64,:,:3],np.array([.034,.032,.040])*(1+.22*np.random.RandomState(2).uniform(-1,1,(64,64,1)))); ATL=np.ascontiguousarray(ATL); GL=np.zeros_like(ATL)
GL[79,:8]=(3.0,.75,.12,1); GL[78,:8]=(1.4,.28,.05,1); GL[77,:8]=(.35,.05,.01,1)
for x in (42,45): GL[11,x]=(1.1,.02,.02,.55)     # the skin's red eyes keep a faint light of their own
SLIM=True
def build(p):
    """p: pose dict. returns quads, uv, layers and useful points"""
    m=Mesh(); R=root(p['yaw']); hip=p['hip']+V(0,p.get('bob',0),0)
    Tl=R@Ru(p.get('twist',0)*.4)@Rf(p.get('tilt',0)*.5)@Rr(p['lean']); Th=R@Ru(p.get('twist',0))@Rf(p.get('tilt',0))@Rr(p['lean']+p['hunch'])
    # torso in two halves so the back curves
    j=hip+Tl@V(0,6,0); Tm=R@Ru(p.get('twist',0)*.7)@Rf(p.get('tilt',0)*.75)@Rr(p['lean']+p['hunch']/2); br=p.get('breath',0); neck=j+Th@V(0,6+br*.18,0)
    for uv,g,l in (((16,16),0,0),((16,32),.25,1)):
        b=ring(Tl,hip-Tl@V(0,g,0),8,4,g); mm=ring(Tm,j,8,4,g,1/math.cos(p['hunch']/2)*(1+br*.02)); t=ring(Th,neck+Th@V(0,g,0),8,4,g+br*.06)
        m.sides(t,mm,uv,8,4,0,6,l|4); m.sides(mm,b,uv,8,4,6,12,l|2); m.cap(t,uv,8,4,True,l); m.cap(b,uv,8,4,False,l)
    # head
    Hd=R@Ru(p['hturn'])@Rf(p.get('htilt',0))@Rr(p['hpitch'])
    for uv,g,l in (((0,0),0,0),((32,0),.5,1)):
        t=ring(Hd,neck+Hd@V(0,8+g,0),8,8,g);b=ring(Hd,neck-Hd@V(0,g,0),8,8,g); m.sides(t,b,uv,8,8,0,8,l); m.cap(t,uv,8,8,True,l); m.cap(b,uv,8,8,False,l)
    aw=3 if SLIM else 4; pts={'neck':neck,'head':neck+Hd@V(0,4,0),'chin':neck+Hd@V(0,.2,3.2),'Hd':Hd}
    for side,sx,uvs in (('R',1,((40,16),(40,32))),('L',-1,((32,48),(48,48)))):
        S=neck+Th@V(sx*(4+aw/2),-2.2+p.get('shrug',0),0); T=p['hand'+side]
        if callable(T): T=T(pts)
        M0,M1,mid,st,E,W=bone(S,T,4,5,R@p['pole'+side],1)
        # bend axis must point to the player's right so the skin isn't turned inside out
        if np.dot(M0[:,0],R[:,0])<0:
            fl=np.diag([-1,1,-1]); M0,M1,mid=M0@fl,M1@fl,mid@fl
        for uv,g,l in ((uvs[0],0,0),(uvs[1],.25,1)): e=limb(m,uv,aw,12,4,M0,S,2,4,M1,mid,st,l,g)
        pts['h'+side]=W; pts['m'+side]=M1; pts['e'+side]=E
    for side,sx,uvs in (('R',1,((0,16),(0,32))),('L',-1,((16,48),(0,48)))):
        S=hip+R@V(sx*2,1.6,1.0); T=p['foot'+side]
        M0,M1,mid,st,E,W=bone(S,T,6,5.9,R@V(sx*p.get('splay',.12),.55,1),1)
        if np.dot(M0[:,0],R[:,0])<0:
            fl=np.diag([-1,1,-1]); M0,M1,mid=M0@fl,M1@fl,mid@fl
        for uv,g,l in ((uvs[0],0,0),(uvs[1],.25,1)): limb(m,uv,4,12,4,M0,S,0,6,M1,mid,st,l,g)
        pts['f'+side]=W
    if p.get('stick') is not None:
        tip=p['stick']; h=p.get('grip',pts['hR']); d=unit(tip-h); tail=h-d*2.6; M=frame(d,V(0,0,1)); g=0
        t=ring(M,tail,1,1);b=ring(M,tip,1,1); m.sides(t,b,(0,63),1,1,0,16,0); m.cap(t,(0,64),1,1,True,0); m.cap(b,(0,78),1,1,False,0)
    return np.array(m.q),np.array(m.uv,float),np.array(m.lay),pts

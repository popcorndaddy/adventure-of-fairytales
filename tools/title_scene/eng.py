import os,ctypes,numpy as np,json,zipfile,math,cv2
lib=ctypes.CDLL('./r.so'); fp=ctypes.POINTER(ctypes.c_float)
def _f(a): return a.ctypes.data_as(fp)
def raster(P,uv,layer,tex,glow,lights,amb,W,H,F,cx,cy,D,rim=(0,0,0),buf=None):
    P=np.ascontiguousarray(P,np.float32); uv=np.ascontiguousarray(uv,np.float32); layer=np.ascontiguousarray(layer,np.int32)
    L=np.ascontiguousarray(np.array(lights,np.float32).reshape(-1,8)); A=np.array(amb,np.float32); R=np.array(rim,np.float32)
    out=np.zeros((H,W,4),np.float32); zb=np.full((H,W),1e9,np.float32)
    lib.draw(len(P),_f(P),_f(uv),layer.ctypes.data_as(ctypes.POINTER(ctypes.c_int)),_f(tex),_f(glow) if glow is not None else None,tex.shape[1],tex.shape[0],len(L),_f(L),_f(A),W,H,ctypes.c_float(F),ctypes.c_float(cx),ctypes.c_float(cy),ctypes.c_float(D),_f(out),_f(zb),_f(R))
    return out,zb
def rx(a): c,s=math.cos(a),math.sin(a); return np.array([[1,0,0],[0,c,-s],[0,s,c]])
def ry(a): c,s=math.cos(a),math.sin(a); return np.array([[c,0,s],[0,1,0],[-s,0,c]])
def rz(a): c,s=math.cos(a),math.sin(a); return np.array([[c,-s,0],[s,c,0],[0,0,1]])
REPO=os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../buddies-mod/res/assets/aof_buddies/')
def load_tex(p,lin=True):
    a=cv2.imread(p,-1); a=cv2.cvtColor(a,cv2.COLOR_BGRA2RGBA).astype(np.float32)/255
    if lin: a[...,:3]=a[...,:3]**2.2
    return np.ascontiguousarray(a)
class Dragon:
    def __init__(s,kind='lightningdragon',tex='textures/dragon/astraldragon/constellation_1',extras='dragon_extras/astraldragon.json'):
        J=lambda f:json.loads(zipfile.ZipFile(f'tbl/{kind}_{f}.tbl').read('model.json'))
        base=J('flight1'); s.nodes=[]; idx={}
        def w(cs,p):
            for c in cs:
                i=len(s.nodes); idx[c['name']]=i; s.nodes.append((c,p)); w(c.get('children',[]),i)
        w(base['cubes'],-1)
        s.tex=load_tex(REPO+tex+'.png'); s.k=s.tex.shape[1]/base['textureWidth']
        s.glow=[load_tex(REPO+tex+f'_glow_{i}.png') for i in range(16)]; s.eyes=load_tex(REPO+tex+'_eyes.png')
        rest=np.array([c['rotation'] for c,_ in s.nodes],float); pos=np.array([c['position'] for c,_ in s.nodes],float)
        def pose(f):
            r,q=rest.copy(),pos.copy()
            def g(cs):
                for c in cs:
                    if c['name'] in idx: r[idx[c['name']]]=c['rotation']; q[idx[c['name']]]=c['position']
                    g(c.get('children',[]))
            g(J(f)['cubes']); return r,q
        s.fl=[pose(f'flight{i}') for i in range(1,7)]; s.gl=pose('flying'); s.idx=idx
        q=[];uv=[];nd=[]
        for i,(c,_) in enumerate(s.nodes):
            if c.get('hidden'): continue
            w_,h,d=c['dimensions']
            if w_==h==d==0: continue
            ox,oy,oz=c['offset'];u,v=c['txOffset'];x0,y0,z0,x1,y1,z1=ox,oy,oz,ox+w_,oy+h,oz+d; m=c.get('txMirror',False)
            F=[([(x0,y0,z0),(x1,y0,z0),(x1,y0,z1),(x0,y0,z1)],(u+d,v,w_,d)),([(x0,y1,z1),(x1,y1,z1),(x1,y1,z0),(x0,y1,z0)],(u+d+w_,v,w_,d)),([(x0,y0,z1),(x0,y0,z0),(x0,y1,z0),(x0,y1,z1)],(u,v+d,d,h)),([(x0,y0,z0),(x1,y0,z0),(x1,y1,z0),(x0,y1,z0)],(u+d,v+d,w_,h)),([(x1,y0,z0),(x1,y0,z1),(x1,y1,z1),(x1,y1,z0)],(u+d+w_,v+d,d,h)),([(x1,y0,z1),(x0,y0,z1),(x0,y1,z1),(x1,y1,z1)],(u+2*d+w_,v+d,w_,h))]
            for cs,t in F:
                if t[2]<=0 or t[3]<=0: continue
                t=[a*s.k for a in t]; t[2]*=-1 if m else 1
                q.append(cs);uv.append(t);nd.append(i)
        # glowing star points on horns and spine
        s.q=np.array(q,float);s.uv=np.array(uv);s.nd=np.array(nd)
    def quads(s,phase,glide,extra={}):
        x=phase%1*6;i=int(x)%6;t=x-int(x);a,b=s.fl[i],s.fl[(i+1)%6]; pr,nx=s.fl[(i-1)%6],s.fl[(i+2)%6]
        def cr(p,q,r,z,t): return .5*(2*q+(r-p)*t+(2*p-5*q+4*r-z)*t*t+(3*q-p-3*r+z)*t**3)
        r=cr(pr[0],a[0],b[0],nx[0],t); p=cr(pr[1],a[1],b[1],nx[1],t)
        r=r*(1-glide)+s.gl[0]*glide; p=p*(1-glide)+s.gl[1]*glide
        r=np.radians(r)
        for n,(X,Y,Z) in extra.items():
            if n in s.idx: r[s.idx[n]]+=np.radians([X,Y,Z])
        M=[None]*len(s.nodes);T=[None]*len(s.nodes)
        for i,(c,par) in enumerate(s.nodes):
            R=rz(r[i,2])@ry(r[i,1])@rx(r[i,0])
            if par<0: M[i]=R;T[i]=p[i]
            else: M[i]=M[par]@R;T[i]=M[par]@p[i]+T[par]
        M=np.array(M);T=np.array(T)
        w=np.einsum('nij,nkj->nki',M[s.nd],s.q)+T[s.nd][:,None]
        return w*np.array([-1,-1,1])   # y up, faces -z

import gzip,struct
# typed NBT: values are (tag, payload); compounds are dict name->(tag,payload); lists are (9,(elemtag,[payloads]))
def _r(b,i,t):
    f={1:'>b',2:'>h',3:'>i',4:'>q',5:'>f',6:'>d'}
    if t in f: s=struct.calcsize(f[t]); return struct.unpack(f[t],b[i:i+s])[0],i+s
    if t==7: n=struct.unpack('>i',b[i:i+4])[0]; return b[i+4:i+4+n],i+4+n
    if t==8: n=struct.unpack('>H',b[i:i+2])[0]; return b[i+2:i+2+n].decode('utf8'),i+2+n
    if t==9:
        et=b[i]; n=struct.unpack('>i',b[i+1:i+5])[0]; i+=5; L=[]
        for _ in range(n): v,i=_r(b,i,et); L.append(v)
        return (et,L),i
    if t==10:
        d={}
        while True:
            tt=b[i]; i+=1
            if tt==0: return d,i
            n=struct.unpack('>H',b[i:i+2])[0]; k=b[i+2:i+2+n].decode(); i+=2+n
            v,i=_r(b,i,tt); d[k]=(tt,v)
    if t==11: n=struct.unpack('>i',b[i:i+4])[0]; return list(struct.unpack('>%di'%n,b[i+4:i+4+4*n])),i+4+4*n
    if t==12: n=struct.unpack('>i',b[i:i+4])[0]; return list(struct.unpack('>%dq'%n,b[i+4:i+4+8*n])),i+4+8*n
def _w(t,v,o):
    f={1:'>b',2:'>h',3:'>i',4:'>q',5:'>f',6:'>d'}
    if t in f: o.append(struct.pack(f[t],v))
    elif t==7: o.append(struct.pack('>i',len(v))+v)
    elif t==8: e=v.encode('utf8'); o.append(struct.pack('>H',len(e))+e)
    elif t==9:
        et,L=v; o.append(struct.pack('>bi',et if L else (et or 0),len(L)))
        for x in L: _w(et,x,o)
    elif t==10:
        for k,(tt,x) in v.items():
            e=k.encode(); o.append(struct.pack('>bH',tt,len(e))+e); _w(tt,x,o)
        o.append(b'\0')
    elif t==11: o.append(struct.pack('>i%di'%len(v),len(v),*v))
    elif t==12: o.append(struct.pack('>i%dq'%len(v),len(v),*v))
def load(p):
    b=gzip.open(p).read(); n=struct.unpack('>H',b[1:3])[0]; return rd(b)
def rd(b):
    n=struct.unpack('>H',b[1:3])[0]; return _r(b,3+n,10)[0]
def save(p,root):
    o=[b'\x0a\x00\x00']; _w(10,root,o); gzip.open(p,'wb').write(b''.join(o))

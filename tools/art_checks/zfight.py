"""Finds faces that flicker in game (z-fighting): two faces of a block model that point the same way, lie on the same
plane and overlap. Run on model files or folders: python3 tools/art_checks/zfight.py <path> [...]. Rotated elements are
compared only with elements that have the same rotation.
With --fix, the later element's face (later elements are the details laid over the frame) is moved out by 0.1 px, a
tenth of a texture pixel: too small to see, enough to stop the flicker out to render distance. The file is rewritten."""
import json, os, sys
AX={'north':(2,-1),'south':(2,1),'west':(0,-1),'east':(0,1),'down':(1,-1),'up':(1,1)}
def plane(e,f):
    a,s=AX[f]; return a, (e['to'][a] if s>0 else e['from'][a])
def rect(e,a):
    o=[i for i in range(3) if i!=a]; return [(min(e['from'][i],e['to'][i]),max(e['from'][i],e['to'][i])) for i in o]
def inside(e,a,v,r,els):
    """True when the overlap area is buried inside a third solid element (then nobody sees it)."""
    for g in els:
        if g is e or g.get('rotation'): continue
        lo,hi=min(g['from'][a],g['to'][a]),max(g['from'][a],g['to'][a])
        if not (lo<v<hi): continue
        gr=rect(g,a)
        if all(gr[k][0]<=r[k][0] and r[k][1]<=gr[k][1] for k in range(2)): return True
    return False
def conflicts(els):
    out=[]
    for i,e in enumerate(els):
        for j in range(i+1,len(els)):
            g=els[j]
            if json.dumps(e.get('rotation'))!=json.dumps(g.get('rotation')): continue
            for f in e.get('faces',{}):
                if f not in g.get('faces',{}): continue
                a,v=plane(e,f); a2,v2=plane(g,f)
                if abs(v-v2)>1e-4: continue
                r1,r2=rect(e,a),rect(g,a)
                ov=[(max(r1[k][0],r2[k][0]),min(r1[k][1],r2[k][1])) for k in range(2)]
                if all(ov[k][1]-ov[k][0]>1e-4 for k in range(2)) and not inside(e,a,v,ov,els) and not inside(g,a,v,ov,els):
                    out.append((i,j,f,v,ov))
    return out
def check(path):
    return [f'{os.path.basename(path)}: elements {i} and {j} share the {f} face plane at {v} over {ov}' for i,j,f,v,ov in conflicts(json.load(open(path)).get('elements',[]))]
def fix(path):
    d=json.load(open(path)); els=d.get('elements',[]); moved=0
    for _ in range(8):
        c=conflicts(els)
        if not c: break
        done=set()
        for i,j,f,v,ov in c:
            if (j,f) in done: continue
            a,sg=AX[f]; e=els[j]; k='to' if (sg>0)==(e['to'][a]>=e['from'][a]) else 'from'
            e[k][a]=round(e[k][a]+0.1*sg,4); done.add((j,f)); moved+=1
    json.dump(d,open(path,'w')); return moved
if __name__=='__main__':
    files=[]; dofix='--fix' in sys.argv
    for p in [a for a in sys.argv[1:] if a!='--fix']:
        if os.path.isdir(p): files+= [os.path.join(r,n) for r,_,ns in os.walk(p) for n in ns if n.endswith('.json')]
        else: files.append(p)
    if dofix: print(sum(fix(f) for f in files),'faces moved out by 0.1 px')
    bad=[x for f in sorted(files) for x in check(f)]
    print('\n'.join(bad) if bad else 'no flickering faces'); print(f'{len(files)} models checked, {len(bad)} problems')
    sys.exit(1 if bad else 0)

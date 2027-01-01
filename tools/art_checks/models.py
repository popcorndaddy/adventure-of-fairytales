#!/usr/bin/env python3
"""Every model in a mod: does its parent exist, do its textures exist, and does every face name a texture the model has? A miss is a
purple and black block in game. VANILLA is the unpacked assets/minecraft. python3 models.py <mod res/assets/<id>>"""
import glob, json, os, sys
A=sys.argv[1].rstrip('/')+'/'; MOD=os.path.basename(A[:-1]); V=os.environ.get('VANILLA','/home/claude/testbench/mcassets/assets/minecraft').rstrip('/')+'/'
def load(i):
    ns,p=i.split(':') if ':' in i else ('minecraft',i); f=(A if ns==MOD else V)+'models/'+p+'.json'
    return json.load(open(f,encoding='utf8')) if os.path.exists(f) else None
bad=0; n=0
for f in sorted(glob.glob(A+'models/**/*.json',recursive=True)):
    d=json.load(open(f,encoding='utf8')); n+=1; T={}; E=None; c=d
    while c:
        for k,v in c.get('textures',{}).items(): T.setdefault(k,v)
        E=E or c.get('elements'); p=c.get('parent')
        if not p or 'builtin' in p or p.startswith('forge:'): break
        c=load(p)
        if c is None: print('no such parent:',f[len(A):],p); bad+=1
    for v in d.get('textures',{}).values():
        ns,p=v.split(':') if ':' in v else ('minecraft',v)
        if not v.startswith('#') and ns in (MOD,'minecraft') and not os.path.exists((A if ns==MOD else V)+'textures/'+p+'.png'): print('no such texture:',f[len(A):],v); bad+=1
    for t in {x['texture'] for e in d.get('elements',[]) for x in e['faces'].values()}:
        if not t.startswith('#') or (t[1:] not in T and 'item/' not in f and 'template' not in f): print('face texture not in the model:',f[len(A):],t); bad+=1
print(f'{n} models checked, {bad} problems'); sys.exit(bool(bad))

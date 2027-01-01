"""Shared helpers for the Storage and Industry full pass (board row 237): puts the approved art (tools/industry_art/rework, drawn into
ART) and the approved recipes into industry-mod/res. Each batch has its own script; run them in order with all.sh."""
import json, os, shutil, sys
from pathlib import Path
R=Path(__file__).resolve().parents[3]; RES=R/'industry-mod/res'; A=RES/'assets/aof_industry'; D=RES/'data/aof_industry'
ART=Path(os.environ.get('AOF_ART','/home/user/b1')); ART2=Path(os.environ.get('AOF_ART2','/home/user/b2'))
ID='aof_industry:'
def dump(p,o):
    p=Path(p); p.parent.mkdir(parents=True,exist_ok=True); p.write_text(json.dumps(o,indent=1,ensure_ascii=False)+'\n',encoding='utf8')
def load(p): return json.loads(Path(p).read_text(encoding='utf8'))
def texsrc(n):
    """Where a drawn texture is: 'v2:x', 'b2:x' or 'b1:x'."""
    ns,x=n.split(':',1); return {'v2':ART/'v2/tex','b2':ART2/'tex','b1':ART/'tex'}[ns]/(x+'.png')
def tex(src,dst,kind='block'):
    """Copy a drawn texture (and its animation) into the mod; returns its id."""
    p=texsrc(src); q=A/'textures'/kind/(dst+'.png'); q.parent.mkdir(parents=True,exist_ok=True); shutil.copyfile(p,q)
    m=Path(str(p)+'.mcmeta')
    if m.exists(): shutil.copyfile(m,str(q)+'.mcmeta')
    return ID+kind+'/'+dst
def model(src,dst,names={},swap={},kind='block',edit=None,cutout=False,prefix='',root=None,parent='minecraft:block/block'):
    """Copy a drawn model, renaming its textures ({drawn name: our name}; the rest keep theirs with prefix)."""
    d=load((root or ART/'v2/models/block')/(src+'.json')); t={}
    for k,v in d['textures'].items():
        v=swap.get(v,v)
        if v.split(':')[0] in('v2','b2','b1'):
            x=v.split(':',1)[1]; v=tex(v,names.get(x,prefix+x))
        t[k]=v
    for e in d['elements']:                                    # a few were drawn with the texture named on the face itself
        for f in e['faces'].values():
            if not f['texture'].startswith('#'):
                v=f['texture']; x=v.split(':',1)[1]; k=x.split('/')[-1]; t[k]=v if v.startswith('minecraft:') else tex(v,names.get(x,prefix+x)); f['texture']='#'+k
    d['textures']=t; d={'parent':parent,**d} if parent else d
    if cutout: d['render_type']='minecraft:cutout'
    if edit: d=edit(d) or d
    dump(A/'models'/kind/(dst+'.json'),d); return ID+kind+'/'+dst
def flat(name,t=None): dump(A/f'models/item/{name}.json',{'parent':'minecraft:item/generated','textures':{'layer0':t or ID+'item/'+name}})
def held(name,t=None): dump(A/f'models/item/{name}.json',{'parent':'minecraft:item/handheld','textures':{'layer0':t or ID+'item/'+name}})
def item(name,src): tex(src,name,'item'); flat(name)
def blockitem(name,m=None): dump(A/f'models/item/{name}.json',{'parent':m or ID+'block/'+name})
def state(name,o): dump(A/f'blockstates/{name}.json',o)
def simple(name,m=None): state(name,{'variants':{'':{'model':m or ID+'block/'+name}}}); blockitem(name,m)
YR={'north':0,'east':90,'south':180,'west':270}
def rot(m,y=0,x=0,**k): return {'model':m,**({'x':x} if x else {}),**({'y':y} if y else {}),**k}
def facing(name,on=None,extra=('',)):
    """Horizontal facing, with lit when there's an 'on' model."""
    m=ID+'block/'+name; v={}
    for d,y in YR.items():
        if on: v[f'facing={d},lit=false']=rot(m,y); v[f'facing={d},lit=true']=rot(on,y)
        else: v[f'facing={d}']=rot(m,y)
    state(name,{'variants':v}); blockitem(name)
def drops(name,what=None):
    dump(D/f'loot_tables/blocks/{name}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':what or ID+name}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
def ore_drops(name,raw,lo=1,hi=1):
    fn=[{'function':'minecraft:apply_bonus','enchantment':'minecraft:fortune','formula':'minecraft:ore_drops'},{'function':'minecraft:explosion_decay'}]
    if hi>1: fn.insert(0,{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':lo,'max':hi},'add':False})
    silk={'condition':'minecraft:match_tool','predicate':{'enchantments':[{'enchantment':'minecraft:silk_touch','levels':{'min':1}}]}}
    dump(D/f'loot_tables/blocks/{name}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:alternatives','children':[
        {'type':'minecraft:item','name':ID+name,'conditions':[silk]},{'type':'minecraft:item','name':raw,'functions':fn}]}]}]})
def ing(x):
    if isinstance(x,list): return [ing(i) for i in x]
    if isinstance(x,dict): return x
    return {'tag':x[1:]} if x.startswith('#') else {'item':x if ':' in x else ID+x}
def full(x): return x if ':' in x else ID+x
def shaped(name,pat,key,res=None,n=1,type_='minecraft:crafting_shaped',cond=None,sub=''):
    pat=[p.replace('.',' ') for p in pat]; r={'item':full(res or name)}
    if n>1: r['count']=n
    o={'type':type_,'category':'misc','pattern':pat,'key':{k:ing(v) for k,v in key.items()},'result':r}
    if cond: o={'type':type_,'conditions':cond,**{k:v for k,v in o.items() if k!='type'}}
    dump(D/f'recipes/{sub}{name}.json',o)
def shapeless(name,ings,res=None,n=1,cond=None,sub=''):
    r={'item':full(res or name)}
    if n>1: r['count']=n
    o={'type':'minecraft:crafting_shapeless',**({'conditions':cond} if cond else {}),'category':'misc','ingredients':[ing(i) for i in ings],'result':r}
    dump(D/f'recipes/{sub}{name}.json',o)
def smelt(name,src,res,xp=0.7,time=200,kinds=('smelting','blasting')):
    for k in kinds: dump(D/f'recipes/{name}_from_{k}.json',{'type':'minecraft:'+k,'category':'misc','ingredient':ing(src),'result':full(res),'experience':xp,'cookingtime':time if k!='blasting' else time//2})
def cut(name,src,n=1,sub='cutting/'): dump(D/f'recipes/{sub}{name}.json',{'type':'minecraft:stonecutting','ingredient':ing(src),'result':full(name),'count':n})
def machine(kind,name,o,cond=None): dump(D/f'recipes/{kind}/{name}.json',{'type':ID+kind,**({'conditions':cond} if cond else {}),**o})
def tag(path,*vals,replace=False):
    """path like 'forge/items/ingots/steel' -> data/forge/tags/items/ingots/steel.json; adds what isn't there."""
    ns,rest=path.split('/',1); p=RES/'data'/ns/'tags'/(rest+'.json'); d=load(p) if p.exists() else {'replace':False,'values':[]}
    for v in vals:
        v=v if (v if isinstance(v,str) else v['id']).startswith('#') or not isinstance(v,str) or ':' in v else ID+v
        if v not in d['values']: d['values'].append(v)
    dump(p,d)
def untag(path,*vals):
    ns,rest=path.split('/',1); p=RES/'data'/ns/'tags'/(rest+'.json')
    if p.exists(): d=load(p); d['values']=[v for v in d['values'] if v not in [full(x) for x in vals]]; dump(p,d)
def pick(*n): tag('minecraft/blocks/mineable/pickaxe',*n)
def axe(*n): tag('minecraft/blocks/mineable/axe',*n)
_L=A/'lang/en_us.json'
def lang(**k): langs({a.replace('__','.'):b for a,b in k.items()})
def langs(d):
    o=load(_L); o.update(d); _L.write_text(json.dumps(o,indent=2,ensure_ascii=False)+'\n',encoding='utf8')
def unlang(*keys):
    o=load(_L)
    for k in keys: o.pop(k,None)
    _L.write_text(json.dumps(o,indent=2,ensure_ascii=False)+'\n',encoding='utf8')
def name(i,text,kind='block'): langs({f'{kind}.aof_industry.{i}':text})
def rm(*paths):
    for p in paths:
        for q in RES.glob(p): shutil.rmtree(q) if q.is_dir() else q.unlink()
def old(*ids):
    """Cut ids: one plain model, no recipe; what they drop is in cut/CutBlock."""
    dump(A/'models/block/cut_part.json',{'parent':'minecraft:block/cube_all','textures':{'all':'minecraft:block/barrel_side'}})
    for i in ids:
        rm(f'data/aof_industry/recipes/{i}.json',f'data/aof_industry/loot_tables/blocks/{i}.json',f'assets/aof_industry/models/block/{i}*.json',f'assets/aof_industry/textures/block/{i}*.png')
        untag('minecraft/blocks/mineable/pickaxe',i); untag('minecraft/blocks/mineable/axe',i)
def rotate_y(d,q):
    """Turn a model's boxes a quarter turn at a time (north to east) about the middle."""
    order=['north','east','south','west']
    for e in d['elements']:
        for _ in range(q):
            f,t=e['from'],e['to']; e['from'],e['to']=[16-t[2],f[1],f[0]],[16-f[2],t[1],t[0]]
            r=e.get('rotation')
            if r:
                o=r['origin']; r['origin']=[16-o[2],o[1],o[0]]
                if r['axis']=='x': r['axis']='z'
                elif r['axis']=='z': r['axis']='x'; r['angle']=-r['angle']
            fs=e['faces']; n={}
            for k,v in fs.items():
                if k in order: n[order[(order.index(k)+1)%4]]=v
                else: v=dict(v); v['rotation']=(v.get('rotation',0)+(90 if k=='up' else 270))%360; v.pop('rotation') if not v['rotation'] else None; n[k]=v
            e['faces']=n
    return d

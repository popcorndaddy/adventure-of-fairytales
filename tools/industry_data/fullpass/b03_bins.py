"""Batch 3: Storage Bins, their upgrades, the Compactor and the Bin Controller."""
from lib import *
import contextlib, io
from PIL import Image
G={'__name__':'art'}
with contextlib.redirect_stdout(io.StringIO()): exec((ART/'bins2.py').read_text(),G); 
O2=ART/'v2/models/block'
def put(nm,els,T,out):
    used={v['texture'][1:] for e in els for v in e['faces'].values()}|{'particle'}
    t={}
    for k,v in T.items():
        if k in used: t[k]=tex(v,v[3:]) if v.startswith('v2:') else v
    dump(A/f'models/block/{out}.json',{'parent':'minecraft:block/block','textures':t,'elements':els})
MAP={1:[0],2:[0,1],4:[1,0,3,2]}; WOODS=[('oak','Oak'),('spruce','Spruce'),('dark_oak','Dark Oak')]; TRIMS=['iron','emberbrass','moonsilver','cinderite','voidstone']
def states(n,drawers,trimset):
    mp=[]
    for d,y in YR.items():
        mp.append({'when':{'facing':d},'apply':rot(ID+f'block/{n}_body',y)})
        for i in range(drawers): mp.append({'when':{'facing':d,'open':'|'.join(str(k) for k in range(5) if k!=i+1)},'apply':rot(ID+f'block/{n}_drawer{i}',y)})
        for t in TRIMS: mp.append({'when':{'facing':d,'trim':t},'apply':rot(ID+f'block/{trimset}_{t}',y)})
    state(n,{'multipart':mp})
for w,W in WOODS:
    for n in (1,2,4):
        d=load(O2/(G['model2'](n,w,None,None)+'.json')); E=d['elements']; k=7+{1:0,2:1,4:3}[n]; body,rest=E[:k],E[k:]; assert len(rest)==5*n,(n,len(E))
        b=f'{w}_bin_{n}'; put(b,body,d['textures'],b+'_body')
        for i in range(n): put(b,rest[MAP[n][i]*5:MAP[n][i]*5+5],d['textures'],f'{b}_drawer{i}')
        put(b,E,d['textures'],b); blockitem(b); states(b,n,f'bin_trim_{n}'); axe(b); name(b,f'{W} Bin ({n} drawer{"s" if n>1 else ""})')
        P={'oak':{'type':'forge:difference','base':{'tag':'minecraft:planks'},'subtracted':[{'item':'minecraft:spruce_planks'},{'item':'minecraft:dark_oak_planks'}]}}.get(w,{'item':f'minecraft:{w}_planks'})
        shaped(b,{1:['PPP','PCP','PPP'],2:['PCP','PPP','PCP'],4:['CPC','PPP','CPC']}[n],{'P':P,'C':'#forge:chests/wooden'})
        tag('aof_industry/items/bins',b); tag('aof_industry/blocks/bins',b)
        if w=='oak':
            for t in TRIMS: dd=load(O2/(G['model2'](n,w,t,None)+'.json')); put(b,dd['elements'][len(E):],dd['textures'],f'bin_trim_{n}_{t}')
tag('aof_industry/blocks/assembler_storage','#aof_industry:bins','compactor')
# ---- the Compactor: the screw press over one wide drawer
with contextlib.redirect_stdout(io.StringIO()): exec((ART/'comp.py').read_text(),G)
d=load(O2/(G['compacting']('spruce',['x','x','x'])+'.json')); E=d['elements']; F=G['F']; box=G['box']
rows=[e for e in E if e['from'][2]<=0 and e['to'][2]<=1 and e['from'][1]>=1.5 and e['to'][1]<=10.5 and e['from'][0]>=2 and e['to'][0]<=14]
body=[e for e in E if e not in rows]
x0,y0,x1,y1=2,1.5,14,10.5; cx,hy=8,y1-1.6
dr=[box([x0+.25,y0+.25,0],[x1-.25,y1-.25,.75],{'north':F('#d',(0,0,14,10)),'up':F('#d',(0,0,12,.75)),'down':F('#d',(0,13,12,13.75)),'east':F('#d',(13,0,13.75,9)),'west':F('#d',(0,0,.75,9))}),
 box([cx-1.5,hy,-.6],[cx+1.5,hy+.6,0],{'north':F('#h',(0,0,4,1)),'up':F('#h',(0,0,4,.6)),'down':F('#h',(0,1,4,1.6)),'east':F('#h',(0,2,1,3)),'west':F('#h',(0,2,1,3))}),
 box([cx-1.5,y0+.6,-.15],[cx+1.5,y0+1.4,0],{'north':F('#l',(0,0,5,3)),'up':F('#l',(0,0,5,1))})]
T={k:v for k,v in d['textures'].items() if not k[0:1]=='t' or k=='t'}; T['d']='v2:drawer_spruce'
put('compactor',body,T,'compactor_body'); put('compactor',dr,T,'compactor_drawer0'); put('compactor',body+dr,T,'compactor'); blockitem('compactor'); states('compactor',1,'bin_trim_1'); axe('compactor'); name('compactor','Compactor')
shaped('compactor',['.P.','IBI','.I.'],{'P':'minecraft:piston','I':'#forge:ingots/iron','B':'#aof_industry:bins'})
# ---- the controller
with contextlib.redirect_stdout(io.StringIO()): exec((ART/'ctrl2.py').read_text(),G)
model(G['ledger_desk']('spruce'),'bin_controller'); facing('bin_controller'); axe('bin_controller'); drops('bin_controller'); name('bin_controller','Bin Controller')
shaped('bin_controller',['.C.','IBI','.H.'],{'C':'minecraft:comparator','I':'#forge:ingots/iron','B':'#aof_industry:bins','H':'minecraft:hopper'})
# ---- upgrades: each metal's frame, recoloured from the drawn set (Cinderite takes the place of Runesteel)
RAMP={'cinderite':'1e0e10 2e1416 45201f 5e2a26 7a3528 a5452a d8692e f0a050'}
for t in TRIMS:
    i=t+'_capacity_upgrade'
    if t=='cinderite':
        im=Image.open(texsrc('v2:upg_capacity_iron')).convert('RGBA'); cols=sorted({p[:3] for p in im.getdata() if p[3]},key=sum); r=[tuple(int(h[k:k+2],16) for k in(0,2,4)) for h in RAMP[t].split()]
        im.putdata([r[round(cols.index(p[:3])*(len(r)-1)/(len(cols)-1))]+(p[3],) if p[3] else p for p in im.getdata()]); im.save(A/f'textures/item/{i}.png'); flat(i)
    else: item(i,'v2:upg_capacity_'+t)
    name(i,t.capitalize()+' Capacity Upgrade','item'); shaped(i,['.M.','MFM','.M.'],{'M':'#forge:gems/voidstone' if t=='voidstone' else f'#forge:ingots/{t}','F':'upgrade_frame'})
item('void_upgrade','v2:upg_void_iron'); name('void_upgrade','Void Upgrade','item'); shaped('void_upgrade',['.E.','EFE','.E.'],{'E':'#forge:ender_pearls','F':'upgrade_frame'})
old('sorting_station'); simple('sorting_station',ID+'block/cut_part')
rm('assets/aof_industry/patchouli_books/artificers_journal/en_us/entries/logistics/sorting_station.json')
L=load(A/'lang/en_us.json'); unlang(*[k for k in L if 'sorting_station' in k and not k.startswith('block.')],*[k for k in L if 'storage_bridge' in k and not k.startswith('block.')])
langs({'tooltip.aof_industry.capacity_upgrade':'A Bin holds %s times as much','tooltip.aof_industry.void_upgrade':"A Bin deletes what doesn't fit once it's full",'message.aof_industry.bin.has_upgrade':'This Bin already has an upgrade as good',
 'message.aof_industry.bin.too_full':"There's too much in this Bin to take its upgrade off",'message.aof_industry.bin.locked':'This drawer is kept for %s','message.aof_industry.bin.unlocked':'This drawer is no longer kept for %s',
 'message.aof_industry.bin_controller.full':"These items don't have a location yet, and there's no room left for them here",'gui.aof_industry.bin_controller.waiting':"These items don't have a location yet"})

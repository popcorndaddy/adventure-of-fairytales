"""Batch 1: power and connections."""
from lib import *
from PIL import Image
# ---- shafts, gearbox, flywheel
for src,dst,nm in (('wood_shaft','wooden_shaft','Wooden Shaft'),('iron_shaft','iron_shaft','Iron Shaft'),('flywheel','flywheel','Flywheel'),('gearbox','gearbox','Gearbox')):
    model(src,dst,{'wood_shaft':'wooden_shaft'}); m=ID+'block/'+dst; name(dst,nm); drops(dst)
    state(dst,{'variants':{'axis=x':rot(m),'axis=y':rot(m,x=90),'axis=z':rot(m,y=90)} if dst!='gearbox' else {'':rot(m)}}); blockitem(dst)
axe('wooden_shaft','gearbox'); pick('iron_shaft','flywheel')
shaped('wooden_shaft',['L','L'],{'L':['#aof_industry:stripped_logs']},n=8)
tag('aof_industry/items/stripped_logs','#forge:stripped_logs',*[f'minecraft:stripped_{w}_log' for w in 'oak spruce birch jungle acacia dark_oak mangrove cherry'.split()],'minecraft:stripped_crimson_stem','minecraft:stripped_warped_stem','minecraft:stripped_bamboo_block')
t=load(RES/'data/aof_industry/tags/items/stripped_logs.json'); t['values']=[{'id':v,'required':False} if v=='#forge:stripped_logs' else v for v in t['values']]; dump(RES/'data/aof_industry/tags/items/stripped_logs.json',t)
shaped('iron_shaft',['I','I'],{'I':'#forge:ingots/iron'},n=8)
shaped('gearbox',['PSP','SGS','PSP'],{'P':'#minecraft:planks','S':'wooden_shaft','G':'#forge:gears/emberbrass'})
shaped('flywheel',['.I.','IGI','.I.'],{'I':'#forge:ingots/iron','G':'#forge:gears/steel'})
# ---- pipes by metal. The Item Pipe's sheet is recoloured (rework/batch1/tiers.py); the Fluid Pipe is cut into a middle and an arm
METALS=[('copper','Copper','#forge:ingots/copper'),('emberbrass','Emberbrass','#forge:ingots/emberbrass'),('moonsilver','Moonsilver','#forge:ingots/moonsilver'),('cinderite','Cinderite','#forge:ingots/cinderite'),('voidstone','Voidstone','#forge:gems/voidstone')]
PARTS=['arm','core','glass','import','output','shut']
base_state=load(A/'blockstates/item_pipe.json')
fp=load(ART/'v2/models/block/fluid_pipe.json')['elements']
core=[dict(e) for e in fp if e['from'][0]==6]; core[0]={'from':[5,5,5],'to':[11,11,11],'faces':{f:{'texture':'#t','uv':core[0]['faces']['north']['uv']} for f in ('north','south','east','west','up','down')}}
def arm(out): 
    d=rotate_y({'elements':json.loads(json.dumps([e for e in fp if e['to'][0]<=6]))},1)
    for e in d['elements']:
        if e['to'][2]==6: e['from'][2],e['to'][2]=4,5      # the ring moves off the middle
    if out: d['elements'].append({'from':[3,3,1],'to':[13,13,2.5],'faces':{f:{'texture':'#o','uv':[0,0,10,1.5] if f in('up','down','east','west') else [0,2,10,12]} for f in ('north','south','east','west','up','down')}})
    return d['elements']
CU=['5e2a1c','7a3a28','904931','a75a40','b26247','c87456','e3826c','f2b49a']
RAMP={'emberbrass':'4e1c0c 763216 923c16 b8581e d87a2c ec9e40 f7c268','moonsilver':'2a3050 404880 52609a 6475ad 8e9ecd b7c4e5 d8e0f5','cinderite':'1e0e10 2e1416 45201f 5e2a26 7a3528 a5452a d8692e','voidstone':'0e0c18 1a1730 27234a 3a3668 54528f 7c7fb8 a8eee6'}
hx=lambda h:tuple(int(h[i:i+2],16) for i in (0,2,4))
im=Image.new('RGBA',(16,16)); px=im.load()
for y in range(16):
    for x in range(16): px[x,y]=hx(['f7b25a','e8922e','cc7420','a85a18'][0 if y in(0,2) else 3 if y in(1,11) else 1 if (x+y)%5 else 2])+(255,)
im.save(A/'textures/block/fluid_pipe_output.png')
for i,(m,N,ingot) in enumerate(METALS):
    it='item_pipe' if i==0 else m+'_item_pipe'; tex('b1:item_pipe_'+m,it)
    if i:
        for p in PARTS:
            d=load(A/f'models/block/item_pipe_{p}.json'); d['textures']={k:(ID+'block/'+it if v==ID+'block/item_pipe' else v) for k,v in d['textures'].items()}; dump(A/f'models/block/{it}_{p}.json',d)
        state(it,json.loads(json.dumps(base_state).replace('block/item_pipe_','block/'+it+'_')))
        d=load(A/'models/item/item_pipe.json'); dump(A/f'models/item/{it}.json',json.loads(json.dumps(d).replace('block/item_pipe','block/'+it)))
        drops(it)
    name(it,N+' Item Pipe')
    ft=m+'_fluid_pipe'; im=Image.open(ART/'v2/tex/fluid_pipe.png').convert('RGBA')
    if i:
        r=[hx(h) for h in RAMP[m].split()]; mp={hx(c):r[round(k*6/7)] for k,c in enumerate(CU)}
        im.putdata([(mp[p[:3]]+(p[3],)) if p[:3] in mp else p for p in im.getdata()])
    im.save(A/f'textures/block/{ft}.png'); T={'t':ID+'block/'+ft,'particle':ID+'block/'+ft,'o':ID+'block/fluid_pipe_output'}
    dump(A/f'models/block/{ft}_core.json',{'parent':'minecraft:block/block','textures':T,'elements':core})
    dump(A/f'models/block/{ft}_arm.json',{'parent':'minecraft:block/block','textures':T,'elements':arm(False)})
    dump(A/f'models/block/{ft}_output.json',{'parent':'minecraft:block/block','textures':T,'elements':arm(True)})
    dump(A/f'models/item/{ft}.json',{'parent':'minecraft:block/block','textures':T,'elements':fp})
    mp=[{'apply':{'model':ID+f'block/{ft}_core'}}]
    for d,r in (('north',{}),('east',{'y':90}),('south',{'y':180}),('west',{'y':270}),('up',{'x':270}),('down',{'x':90})):
        mp+=[{'when':{d:'pipe|import'},'apply':{'model':ID+f'block/{ft}_arm',**r}},{'when':{d:'output'},'apply':{'model':ID+f'block/{ft}_output',**r}}]
    state(ft,{'multipart':mp}); drops(ft); name(ft,N+' Fluid Pipe'); pick(it,ft)
    if i:
        pv='item_pipe' if i==1 else METALS[i-1][0]+'_item_pipe'
        shaped(it,['PPP','PMP','PPP'],{'P':pv,'M':ingot},n=8); shaped(ft,['PPP','PMP','PPP'],{'P':METALS[i-1][0]+'_fluid_pipe','M':ingot},n=8)
shaped('item_pipe',['CGC'],{'C':'#forge:ingots/copper','G':'#forge:glass/colorless'},n=8)
shaped('copper_fluid_pipe',['CBC'],{'C':'#forge:ingots/copper','B':'minecraft:bucket'},n=8)
# ---- the Emberforge and the Press redrawn; renamed blocks keep their ids
model('emberforge','ember_boiler_on',prefix=''); 
def cold(d):
    d['textures']={k:v for k,v in d['textures'].items()}
model('emberforge','ember_boiler')
facing('ember_boiler',ID+'block/ember_boiler_on')
name('ember_boiler','Emberforge'); name('hearth_smelter','Ember Smelter'); name('iron_hearth_smelter','Iron-bound Ember Smelter'); name('emberbrass_hearth_smelter','Emberbrass Ember Smelter'); name('moonsilver_hearth_smelter','Moonsilver Ember Smelter'); name('brass_heat_pipe','Heat Pipe')
shaped('ember_boiler',['.B.','IFI','BDB'],{'B':'minecraft:bricks','I':'#forge:plates/iron','F':'minecraft:furnace','D':'ember_dust'})
shaped('hearth_smelter',['.B.','BFB','BBB'],{'B':'minecraft:bricks','F':'minecraft:furnace'})
for n in ('crusher','sifter'):
    p=D/f'recipes/{n}.json'; d=load(p); d['key']['B']={'item':'minecraft:stone_bricks'}; dump(p,d)
p=D/'recipes/conveyor.json'; d=load(p); d['result']['count']=6; dump(p,d)
# ---- cut
old('ember_engine','storage_bridge')
for i in ('ember_engine','storage_bridge'): simple(i,ID+'block/cut_part')
rm('data/aof_industry/tags/blocks/assembler_bridge.json','assets/aof_industry/patchouli_books/artificers_journal/en_us/entries/power/ember_engine.json')
unlang('message.aof_industry.belt.engine','jei.aof_industry.info.ember_engine','jei.aof_industry.info.storage_bridge')
langs({'message.aof_industry.belt.shaft_full':'This shaft already has a belt. Use another shaft in the line','message.aof_industry.belt.shaft_way':'A belt runs across a shaft, not along it',
 'message.aof_industry.belt.two_machines':'One end has to be a shaft, Gearbox, Flywheel, Water Wheel or Belt Post','message.aof_industry.belt.pulling':'Drive Belts: %s. Right-click a machine, shaft, Water Wheel or Belt Post to connect',
 'message.aof_industry.fluid_pipe.import':'Import: fills the %s','message.aof_industry.fluid_pipe.output':'Output: drains the %s','message.aof_industry.fluid_pipe.off':'Off: not connected to the %s',
 'tooltip.aof_industry.power.engine':'Each item takes %s fuel from an Emberforge with a Flywheel'})
# ---- the Press: body, ram and screw, with the trim in each tier's metal
def recolour(src,dst,ramp,pal=None):
    """Recolours one drawn sheet onto another metal's ramp by brightness rank."""
    im=Image.open(texsrc(src)).convert('RGBA'); cols=sorted({p[:3] for p in im.getdata() if p[3]},key=sum); r=[hx(h) for h in ramp.split()]
    lut={c:r[round(i*(len(r)-1)/max(1,len(cols)-1))] for i,c in enumerate(cols)}; im.putdata([lut[p[:3]]+(p[3],) if p[3] else p for p in im.getdata()]); im.save(A/f'textures/block/{dst}.png'); return ID+'block/'+dst
TRIM={'':None,'iron_':'2a292f 383a41 4a4d55 60636c 7b7f88 a0a4aa c9cbc6','emberbrass_':RAMP['emberbrass'],'moonsilver_':RAMP['moonsilver'],'cinderite_':RAMP['cinderite'],'void_':RAMP['voidstone']}
P=load(ART/'v2/models/block/press.json'); head=[e for e in P['elements'] if e['from'] in ([4,10,4],[7,11.5,7])]; body=[e for e in P['elements'] if e not in head]
ren={'v2:pr_brass':'press_trim','v2:pr_a':'press_iron','v2:pr_arm':'press_arm','v2:pr_bed':'press_bed','v2:ef_bearing':'bearing'}
T={k:(tex(v,ren[v]) if v in ren else v) for k,v in P['textures'].items()}
for e in head:
    if e['from']==[7,11.5,7]: e['to'][1]=16.5
for t,ramp in TRIM.items():
    n=t+'mechanical_press'; tt=dict(T)
    tt['br']=recolour('v2:pr_brass',f'press_trim_{t.strip("_")}' if t else 'press_trim',ramp or '5e2a1c 7a3a28 904931 a75a40 b26247 c87456 e3826c f2b49a')
    top={'from':[5,16,5],'to':[11,16.5,11],'faces':load(ART/'v2/models/block/press_top_bearing.json')['elements'][0]['faces']}
    dump(A/f'models/block/{n}.json',{'parent':'minecraft:block/block','textures':tt,'elements':body+[top]})
    m=ID+'block/'+n; state(n,{'variants':{f'facing={d},lit={l}':rot(m,y) for d,y in YR.items() for l in('false','true')}})
    dump(A/f'models/item/{n}.json',{'parent':'minecraft:block/block','textures':tt,'elements':body+head+[top]}); drops(n); pick(n)
dump(A/'models/block/mechanical_press_head.json',{'parent':'minecraft:block/block','textures':{'a':T['a'],'particle':T['a']},'elements':head})
for p in A.glob('models/block/*.json'):
    s=p.read_text()
    if 'aof_industry:block/ember_engine' in s: p.write_text(s.replace('aof_industry:block/ember_engine','aof_industry:block/press_parts'))
# ---- the cold Emberforge: the embers behind the grate go dark
im=Image.open(texsrc('v2:ef_iron')).convert('RGBA'); px=im.load()
for x,y in ((1,8),(2,8),(4,8),(1,9),(2,9),(4,9)): px[x,y]=(0x2a,0x26,0x28,255)
im.save(A/'textures/block/ef_iron_cold.png')
d=load(A/'models/block/ember_boiler.json'); d['textures']={k:(ID+'block/ef_iron_cold' if v==ID+'block/ef_iron' else v) for k,v in d['textures'].items()}; dump(A/'models/block/ember_boiler.json',d)

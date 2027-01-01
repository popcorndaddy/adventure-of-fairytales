"""Batch 2: metals, Cinderite and Voidstone ore, the two new machine tiers, the Sawmill and the Pump."""
from lib import *
import importlib; b1=importlib.import_module('b01_power'); recolour,RAMP=b1.recolour,b1.RAMP
M=[('emberbrass','Emberbrass'),('moonsilver','Moonsilver'),('steel','Steel'),('runesteel','Runesteel'),('cinderite','Cinderite')]
for m,N in M:
    b=m+'_block'; tex('b2:'+b,b); dump(A/f'models/block/{b}.json',{'parent':'minecraft:block/cube_all','textures':{'all':ID+'block/'+b}}); simple(b); drops(b); pick(b); tag('minecraft/blocks/needs_iron_tool',b)
    name(b,'Block of '+N); tag('forge/blocks/storage_blocks/'+m,b); tag('forge/items/storage_blocks/'+m,b); tag('forge/blocks/storage_blocks','#forge:storage_blocks/'+m); tag('forge/items/storage_blocks','#forge:storage_blocks/'+m); tag('minecraft/blocks/beacon_base_blocks',b)
    shaped(b,['III']*3,{'I':f'#forge:ingots/{m}'}); shapeless(m+'_ingot_from_block',[b],m+'_ingot',9)
    if m!='moonsilver':
        n=m+'_nugget'; item(n,'b2:'+n); name(n,N+' Nugget','item'); tag('forge/items/nuggets/'+m,n); tag('forge/items/nuggets','#forge:nuggets/'+m)
        shapeless(n,[f'#forge:ingots/{m}'],n,9); shaped(m+'_ingot_from_nuggets',['NNN']*3,{'N':f'#forge:nuggets/{m}'},m+'_ingot')
tag('forge/items/ingots/runesteel','runesteel_ingot'); tag('forge/items/ingots/cinderite','cinderite_ingot'); tag('forge/items/ingots','#forge:ingots/runesteel','#forge:ingots/cinderite')
for m,N in (('emberstone','Emberstone'),('moonsilver','Moonsilver'),('cinderite','Cinderite')):
    b=f'raw_{m}_block'; tex('b2:'+b,b); dump(A/f'models/block/{b}.json',{'parent':'minecraft:block/cube_all','textures':{'all':ID+'block/'+b}}); simple(b); drops(b); pick(b); tag('minecraft/blocks/needs_iron_tool',b)
    name(b,'Block of Raw '+N); shaped(b,['RRR']*3,{'R':f'raw_{m}'}); shapeless(f'raw_{m}_from_block',[b],f'raw_{m}',9); tag('forge/blocks/storage_blocks/raw_'+m,b); tag('forge/items/storage_blocks/raw_'+m,b)
# ---- Cinderite
for i,N in (('raw_cinderite','Raw Cinderite'),('cinderite_ingot','Cinderite Ingot'),('cinderite_plate','Cinderite Plate'),('crushed_cinderite','Crushed Cinderite'),('sifted_cinderite','Sifted Cinderite')): item(i,'b2:'+i); name(i,N,'item')
tag('forge/items/raw_materials/cinderite','raw_cinderite'); tag('forge/items/raw_materials','#forge:raw_materials/cinderite'); tag('forge/items/plates/cinderite','cinderite_plate'); tag('forge/items/plates','#forge:plates/cinderite')
tag('aof_industry/items/crushed_ores/cinderite','crushed_cinderite'); tag('aof_industry/items/crushed_ores','#aof_industry:crushed_ores/cinderite')
for o in ('cinderite_ore','basalt_cinderite_ore'):
    tex('b2:'+o,o); tex('b2:'+o+'_top',o+'_top'); dump(A/f'models/block/{o}.json',{'parent':'minecraft:block/cube_column','textures':{'end':ID+f'block/{o}_top','side':ID+'block/'+o}}); simple(o); ore_drops(o,ID+'raw_cinderite'); pick(o); tag('minecraft/blocks/needs_iron_tool',o)
    tag('forge/blocks/ores/cinderite',o); tag('forge/items/ores/cinderite',o)
tag('forge/blocks/ores','#forge:ores/cinderite','#forge:ores/voidstone'); tag('forge/items/ores','#forge:ores/cinderite','#forge:ores/voidstone')
name('cinderite_ore','Blackstone Cinderite Ore'); name('basalt_cinderite_ore','Basalt Cinderite Ore')
smelt('cinderite_ingot','raw_cinderite','cinderite_ingot',1.0); smelt('cinderite_ingot_crushed','crushed_cinderite','cinderite_ingot',1.0); smelt('cinderite_ingot_sifted','sifted_cinderite','cinderite_ingot',1.0)
for k,src in (('crushing','moonsilver'),('sifting','moonsilver')):
    dump(D/f'recipes/{k}/cinderite.json',json.loads((D/f'recipes/{k}/{src}.json').read_text().replace('moonsilver','cinderite')))
dump(D/'recipes/pressing/cinderite_plate.json',json.loads((D/'recipes/pressing/moonsilver_plate.json').read_text().replace('moonsilver','cinderite')))
# ---- Voidstone
model('voidstone_ore','voidstone_ore'); simple('voidstone_ore'); ore_drops('voidstone_ore',ID+'voidstone_shard',1,2); pick('voidstone_ore'); tag('minecraft/blocks/needs_diamond_tool','voidstone_ore') if False else tag('minecraft/blocks/needs_iron_tool','voidstone_ore')
name('voidstone_ore','Voidstone Ore'); item('voidstone_shard','v2:voidstone_shard'); name('voidstone_shard','Voidstone Shard','item')
tag('forge/blocks/ores/voidstone','voidstone_ore'); tag('forge/items/ores/voidstone','voidstone_ore'); tag('forge/items/gems/voidstone','voidstone_shard'); tag('forge/items/gems','#forge:gems/voidstone')
# ---- where they are. basalt deltas and every blackstone patch; the End's outer islands
W=D/'worldgen'
def ore(n,size,targets,count,lo,hi,biomes,discard=0.0):
    dump(W/f'configured_feature/{n}.json',{'type':'minecraft:ore','config':{'size':size,'discard_chance_on_air_exposure':discard,'targets':[{'target':{'predicate_type':'minecraft:block_match','block':b},'state':{'Name':ID+o}} for b,o in targets]}})
    dump(W/f'placed_feature/{n}.json',{'feature':ID+n,'placement':[{'type':'minecraft:count','count':count},{'type':'minecraft:in_square'},{'type':'minecraft:height_range','height':{'type':'minecraft:uniform','min_inclusive':{'absolute':lo},'max_inclusive':{'absolute':hi}}},{'type':'minecraft:biome'}]})
    dump(D/f'forge/biome_modifier/add_{n}.json',{'type':'forge:add_features','biomes':biomes,'features':ID+n,'step':'underground_ores'})
ore('cinderite_ore',6,[('minecraft:blackstone','cinderite_ore'),('minecraft:basalt','basalt_cinderite_ore')],28,5,120,'#minecraft:is_nether')
ore('voidstone_ore',5,[('minecraft:end_stone','voidstone_ore')],7,8,80,'#minecraft:is_end')
# ---- fuel, sawdust, particle board
item('blazing_charge','b2:blazing_charge_final'); name('blazing_charge','Blazing Charge','item'); shapeless('blazing_charge',['ember_charge','crushed_cinderite'],n=2)
item('sawdust','v2:sawdust'); name('sawdust','Sawdust','item'); tag('forge/items/dusts/wood','sawdust'); tag('forge/items/dusts','#forge:dusts/wood')
tex('v2:particle_board','particle_board'); model('particle_board','particle_board'); simple('particle_board'); drops('particle_board'); axe('particle_board'); name('particle_board','Particle Board')
shaped('particle_board',['SS','SS'],{'S':'sawdust'},n=2); shaped('planks_from_particle_board',['PP','PP'],{'P':'particle_board'},'minecraft:oak_planks',2)
# ---- machine tiers: Cinderite and Void-bound
for src,t,N in (('copper','hearth_smelter','Ember Smelter'),('iron','iron_hearth_smelter','Iron-bound Ember Smelter'),('emberbrass','emberbrass_hearth_smelter','Emberbrass Ember Smelter'),('moonsilver','moonsilver_hearth_smelter','Moonsilver Ember Smelter'),('cinderite','cinderite_hearth_smelter','Cinderite Ember Smelter'),('voidstone','void_hearth_smelter','Void-bound Ember Smelter')):
    ren={'sm3_parts':'smelter_parts','sm3_soot_brick':'smelter_brick','sm_trim_'+src:'smelter_trim_'+src,'ef_iron':'ef_iron'}
    model(f'smelter3_{src}',t,ren); model(f'smelter3_{src}_on',t+'_on',ren); facing(t,ID+f'block/{t}_on'); name(t,N); drops(t); pick(t)
name('cinderite_mechanical_press','Cinderite Mechanical Press'); name('void_mechanical_press','Void-bound Mechanical Press')
TU=ID+'tier_upgrade'
for mc,mid in (('hearth_smelter','minecraft:blaze_rod'),('mechanical_press','#forge:gears/emberbrass')):
    shaped('cinderite_'+mc,['PGP','DCD','PFP'],{'P':'#forge:plates/cinderite','G':'#forge:gears/emberbrass','D':'crushed_cinderite','C':'moonsilver_'+mc,'F':mid},type_=TU)
    shaped('void_'+mc,['PSP','SCS','PSP'],{'P':'#forge:plates/cinderite','S':'#forge:gems/voidstone','C':'cinderite_'+mc},type_=TU)
from PIL import Image
def tank(n,N,ramp,prev,ingot):
    im=Image.open(A/'textures/block/tanks.png').convert('RGBA'); r=[b1.hx(h) for h in ramp.split()]
    cols=sorted({p[:3] for p in im.getdata() if p[3]>200},key=sum); lut={c:r[round(i*(len(r)-1)/max(1,len(cols)-1))] for i,c in enumerate(cols)}
    im.putdata([lut[p[:3]]+(p[3],) if p[3]>200 else p for p in im.getdata()]); im.save(A/f'textures/block/{n}s.png')
    d=load(A/'models/block/moonsilver_tank.json'); d['textures'].update(a=ID+f'block/{n}s',particle=ID+f'block/{n}s'); dump(A/f'models/block/{n}.json',d)
    dump(A/f'models/item/{n}.json',{**load(A/'models/item/moonsilver_tank.json'),'parent':ID+'block/'+n}); state(n,{'variants':{'':{'model':ID+'block/'+n}}}); name(n,N); pick(n)
    dump(D/f'loot_tables/blocks/{n}.json',json.loads((D/'loot_tables/blocks/moonsilver_tank.json').read_text().replace('moonsilver_tank',n)))
    shaped(n,['.C.','CTC','.C.'],{'C':ingot,'T':prev},type_=TU)
tank('cinderite_tank','Cinderite Tank',RAMP['cinderite'],'moonsilver_tank','#forge:ingots/cinderite'); tank('void_tank','Void-bound Tank',RAMP['voidstone'],'cinderite_tank','#forge:gems/voidstone')
# ---- Sawmill and Pump
for n,N in (('sawmill','Sawmill'),('pump','Pump')): model(n,n,prefix='' ); facing(n,ID+'block/'+n); name(n,N); drops(n); pick(n)
axe('sawmill')
shaped('sawmill',['.S.','PGP','P.P'],{'S':'minecraft:stonecutter','P':'#minecraft:planks','G':'#forge:gears/emberbrass'})
shaped('pump',['.F.','GBG','.F.'],{'F':'copper_fluid_pipe','G':'#forge:gears/emberbrass','B':'minecraft:bucket'})
# ---- molten Steel and Runesteel (Tinkers)
for m,N in (('steel','Steel'),('runesteel','Runesteel')):
    for a,b in (('still','still'),('flow','flowing')):
        q=A/f'textures/fluid/molten/{m}/{b}.png'; q.parent.mkdir(parents=True,exist_ok=True); shutil.copyfile(ART2/f'tex/molten_{m}_{a}.png',q); shutil.copyfile(ART2/f'tex/molten_{m}_{a}.png.mcmeta',str(q)+'.mcmeta')
    shutil.copyfile(A/'textures/fluid/molten/emberbrass/camera.png',A/f'textures/fluid/molten/{m}/camera.png')
    for f in list(A.glob('blockstates/molten_emberbrass.json'))+list(A.glob('models/*/molten_emberbrass*.json')): dump(str(f).replace('emberbrass',m),json.loads(f.read_text().replace('emberbrass',m)))
    for f in A.glob('textures/item/molten_emberbrass_bucket.png'): shutil.copyfile(f,str(f).replace('emberbrass',m))
    for ns in ('forge','tconstruct'):
        for f in (RES/f'data/{ns}').rglob('molten_emberbrass*.json'): dump(str(f).replace('emberbrass',m),json.loads(f.read_text().replace('emberbrass',m)))
    L=load(A/'lang/en_us.json'); langs({k.replace('emberbrass',m):v.replace('Emberbrass',N) for k,v in L.items() if 'molten_emberbrass' in k})

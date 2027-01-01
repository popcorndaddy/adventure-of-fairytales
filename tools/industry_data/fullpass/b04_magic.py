"""Batch 4: the Rune Core, gems, Heart Crystal, Core Link, Rune Table, pedestals, the Quarry's four pillar tiers, and pockets."""
from lib import *
def tidy(d):
    used={f['texture'][1:] for e in d['elements'] for f in e['faces'].values()}|{'particle'}
    d['textures']={k:v for k,v in d['textures'].items() if k in used}
    return d
SRC=ART/'v2/models/block'
N={'flag_side':'core_flag_side','rstone':'rune_stone','flag_top':'core_flag_top','carved':'rune_carved','carved_lit':'rune_carved_lit','cbrass':'rune_brass','crsteel':'rune_steel','ccrys':'rune_crystal',
   'rtable_top':'rune_table_top','rtable_top_lit':'rune_table_top_lit','qctrl':'quarry_dial','qctrl_lit':'quarry_dial_lit','ringband':'core_ring_band','ringband_lit':'core_ring_band_lit','hcrys2':'heart_crystal',
   'gem_ro':'core_gem_rough','gem_cu':'core_gem_cut','gem_po':'core_gem_polished','gem_rd':'core_gem_radiant',**{f'tband_{t}':f'quarry_band_{t}' for t in ('steel','moonsilver','cinderite','voidstone')}}
def put(src,dst,edit=None):
    d=tidy(load(SRC/(src+'.json')))
    for k,v in d['textures'].items(): d['textures'][k]=tex(v,N[v[3:]]) if v.startswith('v2:') else v
    if edit: edit(d)
    dump(A/f'models/block/{dst}.json',{'parent':'minecraft:block/block',**d})
def glow(*keys):
    """The lit glyph panels shine in the dark."""
    def f(d):
        for e in d['elements']:
            if any(v['texture'][1:] in keys for v in e['faces'].values()): e['forge_data']={'block_light':15,'sky_light':15}
    return f
rm('assets/aof_industry/models/block/core_ring_*.json','assets/aof_industry/models/block/rune_table_ring*.json','assets/aof_industry/models/block/wisp_lantern*.json','assets/aof_industry/models/block/quarry_wisp.json',
   'assets/aof_industry/textures/block/quarry_machine.png','assets/aof_industry/textures/block/rune_core.png','assets/aof_industry/textures/block/rune_table.png','assets/aof_industry/textures/block/echo_bloom.png',
   'assets/aof_industry/textures/item/scrying_orb*.png','assets/aof_industry/models/item/scrying_orb_dimensional.json','data/aof_industry/recipes/rune_ritual/scrying_orb_attuned.json','data/aof_industry/recipes/pickaxe_upgrade.json')
put('core4_centre','rune_core'); put('core4_centre_lit','rune_core_lit',glow('cl')); put('core4_pylon','core_pylon'); put('core4_pylon_lit','core_pylon_lit',glow('cl'))
put('core4_flag','core_flagstone'); put('core4_crystal','core_crystal'); put('core4_crystal_small','core_shard')
for a,b in (('ro','rough'),('cu','cut'),('po','polished'),('rd','radiant')): put('core4_gem_'+a,'core_gem_'+b); tex('v2:gem_'+b,b+'_gem','item'); flat(b+'_gem')
for n in range(3):
    for h in (0,1):
        put(f'ring2_{n}_{h}',f'core_ring_{n}_{h}'); put(f'ring2_{n}_{h}_lit',f'core_ring_{n}_{h}_lit')
put('rtable','rune_table'); put('rpedestal','rune_pedestal'); put('qctrl','quarry_controller'); put('qctrl_lit','quarry_controller_lit',glow('qcl')); put('qp_crys','quarry_gem')
for i in ('rune_core','core_pylon','core_flagstone','rune_table','rune_pedestal','quarry_controller'): blockitem(i)
# the Core's item shows its great crystal, like the placed one
d=load(A/'models/block/rune_core.json'); c=load(A/'models/block/core_shard.json'); d['textures']['x']=c['textures']['x']
for e in c['elements']:
    e=json.loads(json.dumps(e)); e['from'][1]+=13; e['to'][1]+=13; e['rotation']['origin'][1]+=13; d['elements'].append(e)
dump(A/'models/item/rune_core.json',d)
# ---- Heart Crystal and the Resonant Heart
put('heart_crystal2','echo_bloom'); blockitem('echo_bloom'); name('echo_bloom','Heart Crystal'); drops('echo_bloom')
tex('v2:resonant_heart','resonant_heart','item')
shaped('resonant_heart',['S.S','SHS','.S.'],{'S':'resonance_shard','H':'echo_bloom'})
def ritual(n,centre,peds,res,out=None): dump(D/f'recipes/rune_ritual/{n}.json',{'type':ID+'rune_ritual','centre':ing(centre),'pedestals':[ing(p) for p in peds],'resonance':res,'result':{'item':full(out or n)}})
ritual('rune_core','resonant_heart',['runesteel_ingot','minecraft:ender_eye','runesteel_ingot','resonance_block'],10000)
# ---- Core Link
for a,b in (('core_link','scrying_orb'),('core_link_void','scrying_orb_void')): tex('v2:'+a,b,'item'); flat(b)
d=load(A/'models/item/scrying_orb.json'); d['overrides']=[{'predicate':{'aof_industry:attuned':1},'model':ID+'item/scrying_orb_void'}]; dump(A/'models/item/scrying_orb.json',d)
ritual('core_link_void','scrying_orb',['voidstone_shard','voidstone_shard','minecraft:ender_eye','runesteel_ingot'],12000,'scrying_orb')
for s in ('blank_sigil','kindling_sigil'): tex('v2:'+s,s,'item'); flat(s)
# ---- the Quarry's pillars
T=[('steel','Steel','steel'),('moonsilver','Moonsilver','moonsilver'),('cinderite','Cinderite','cinderite'),('voidstone','Voidstone','voidstone')]
SIDE={'up':{},'down':{'x':180},'north':{'x':90},'east':{'x':90,'y':90},'south':{'x':90,'y':180},'west':{'x':90,'y':270}}
for i,(t,W,_) in enumerate(T):
    b='quarry_pillar' if t=='steel' else t+'_quarry_pillar'
    put('qpillar_'+t,b); put(f'qpillar_{t}_lit',b+'_lit',glow('cl')); blockitem(b); name(b,W+' Quarry Pillar'); drops(b); pick(b)
    state(b,{'variants':{f'facing={f},lit={l}':{'model':ID+'block/'+b+('_lit' if l=='true' else ''),**r} for f,r in SIDE.items() for l in ('false','true')}})
    tag('aof_industry/items/quarry_pillars',b)
shaped('quarry_pillar',['.B.','.G.','.B.'],{'B':'#forge:storage_blocks/steel','G':'steel_gear'})
for prev,t,m in (('quarry_pillar','moonsilver','#forge:storage_blocks/moonsilver'),('moonsilver_quarry_pillar','cinderite','#forge:storage_blocks/cinderite'),('cinderite_quarry_pillar','voidstone','voidstone_shard')):
    k={'B':m,'P':prev}; shaped(t+'_quarry_pillar',['.B.','.P.','.B.'] if t!='voidstone' else ['BBB','BPB','BBB'],k)
old('wisp_lantern'); state('wisp_lantern',{'variants':{'':{'model':ID+'block/cut_part'}}}); blockitem('wisp_lantern',ID+'block/cut_part')
# ---- bonus pockets
W=D/'worldgen'; base=load(W/'configured_feature/resonance_pocket.json')
def pocket(n,grow,biomes,height,step,bad=1):
    c=json.loads(json.dumps(base)); c['type']=ID+n; g=c['config']
    for k in ('filling','inner_layer','middle_layer','outer_layer'): g['layers'][k]=round(g['layers'][k]*grow,2)
    g['use_alternate_layer0_chance']=0.2; g['invalid_blocks_threshold']=bad
    dump(W/f'configured_feature/{n}.json',c)
    dump(W/f'placed_feature/{n}.json',{'feature':ID+n,'placement':[{'type':'minecraft:in_square'},{'type':'minecraft:height_range','height':{'type':'minecraft:uniform',**height}},{'type':'minecraft:biome'}]})
    dump(D/f'tags/worldgen/biome/has_{n}.json',{'replace':False,'values':biomes})
    dump(D/f'forge/biome_modifier/add_{n}.json',{'type':'forge:add_features','biomes':f'#aof_industry:has_{n}','features':[ID+n],'step':step})
maybe=lambda *b:[{'id':x,'required':False} for x in b]
pocket('deep_dark_resonance_pocket',1.35,['minecraft:deep_dark'],{'min_inclusive':{'above_bottom':8},'max_inclusive':{'absolute':0}},'local_modifications',2)
pocket('otherside_resonance_pocket',1.5,maybe('deeperdarker:deeplands','deeperdarker:echoing_forest','deeperdarker:blooming_caverns','deeperdarker:overcast_columns'),{'min_inclusive':{'above_bottom':10},'max_inclusive':{'below_top':24}},'local_modifications',3)
pocket('caves_resonance_pocket',1.15,maybe('alexscaves:magnetic_caves','alexscaves:primordial_caves','alexscaves:toxic_caves','alexscaves:abyssal_chasm','alexscaves:forlorn_hollows','alexscaves:candy_cavity'),{'min_inclusive':{'absolute':-55},'max_inclusive':{'absolute':20}},'local_modifications',3)
# ---- words
langs({'item.aof_industry.scrying_orb':'Core Link','item.aof_industry.scrying_orb.unlinked':'Sneak-right-click a Rune Core to link it',
 'item.aof_industry.scrying_orb.other_world':'Your Rune Core is in another dimension: this Core Link needs its Voidstone upgrade to reach it','item.aof_industry.scrying_orb.lost':"Its Rune Core isn't there any more",
 'item.aof_industry.scrying_orb.none':'You have no Core Link on you','item.aof_industry.scrying_orb.tip_attuned':'Voidstone upgrade: works from every dimension','item.aof_industry.scrying_orb.tip_use':"Right-click to open your Rune Core's screen",
 'key.aof_industry.scrying_orb':'Open the Core Link','screen.aof_industry.quarry.status.too_big':'These pillars reach %1$s x %1$s: set a smaller area or use better pillars',
 'jei.aof_industry.info.resonant_heart':'Every Rune Core ritual needs one. Made from a Heart Crystal, which grows in some Resonance pockets.',
 'jei.aof_industry.info.scrying_orb':"Opens a linked Rune Core's screen from anywhere in the same dimension. Sneak-right-click a Core to link it. With its Voidstone upgrade, made on the Rune Table, it reaches every dimension."})
p=_L=A/'lang/en_us.json'; o=load(p)
for k in [k for k in o if k in('jei.aof_industry.info.wisp_lantern','jei.aof_industry.info.pickaxe_upgrade')]: o.pop(k)
for k,t,W2,a,pk,c,sp in (('quarry_pillar','',"Steel",16,3,'2',''),('moonsilver_quarry_pillar','','Moonsilver',32,6,'1.5',' They work 25% faster.'),('cinderite_quarry_pillar','','Cinderite',48,9,'1',' They work half again as fast.'),('voidstone_quarry_pillar','','Voidstone',96,12,'0.5',' They work twice as fast.')):
    o['jei.aof_industry.info.'+k]=f"Marks a corner of an Arcane Quarry. Place it where the Quarry Controller's outline shows. {W2} pillars let it dig up to {a} x {a} with {pk} pickaxes, at {c} Resonance a block.{sp} The weakest of the four sets the tier."
p.write_text(json.dumps(o,indent=2,ensure_ascii=False)+'\n',encoding='utf8')

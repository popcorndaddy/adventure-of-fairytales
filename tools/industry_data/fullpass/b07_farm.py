"""Batch 7: Harvester, Tree Feller, Rancher, Sprinkler and Weather Ward."""
from lib import *
SRC=ART/'v2/models/block'
N={'ef_iron':'forge_iron','ef_bearing':'bearing','fluid_pipe':'fluid_pipe_flange','hv_parts':'harvester_parts','hv_parts2':'harvester_parts2','hv_top':'harvester_top','ww_moon':'ward_moonsilver','ww_post':'ward_post','ww_post_lit':'ward_post_lit','ww_crys_dim':'ward_crystal',
   'ccrys':'rune_crystal','flag_side':'core_flag_side','flag_top':'core_flag_top','tf2_blade':'tree_feller_blade','tf2_front':'tree_feller_front','tf2_side':'tree_feller_side','rn2_parts':'rancher_parts','sk2_parts':'sprinkler_parts','ww2_dome':'ward_canopy'}
def part(src,out,pick=None,parent='minecraft:block/block',edit=None):
    d=load(SRC/(src+'.json')); E=[e for i,e in enumerate(d['elements']) if pick is None or i in pick]
    used={f['texture'][1:] for e in E for f in e['faces'].values()}; T={k:v for k,v in d['textures'].items() if k in used}
    first=next(iter(T.values())); T['particle']=d['textures'].get('particle',first)
    for k,v in T.items():
        if v.startswith('v2:'): T[k]=tex(v,N.get(v[3:],v[3:]))
    if edit: edit(E)
    dump(A/f'models/block/{out}.json',{'parent':parent,'render_type':'minecraft:cutout','textures':T,'elements':E})
def split(src,out,moving,name_):
    d=load(SRC/(src+'.json')); n=len(d['elements']); part(src,out,[i for i in range(n) if i not in moving]); part(src,name_,moving)
    part(src,out+'_item'); blockitem(out,ID+'block/'+out+'_item')
split('harvester','harvester',list(range(6,35)),'harvester_reel')
split('tree_feller2','tree_feller',[3],'tree_feller_blade')
split('rancher2','rancher',[16],'rancher_shears')
split('sprinkler2','sprinkler',list(range(11,16)),'sprinkler_head')
for n in ('harvester','tree_feller','rancher'):
    facing(n,ID+'block/'+n); blockitem(n,ID+f'block/{n}_item'); drops(n); pick(n)
state('sprinkler',{'variants':{'':{'model':ID+'block/sprinkler'}}}); drops('sprinkler'); pick('sprinkler')
def shine(E):
    for e in E[-5:]: e['forge_data']={'block_light':15,'sky_light':15}
part('weather_ward2','weather_ward'); part('weather_ward2_lit','weather_ward_lit',edit=shine)
state('weather_ward',{'variants':{'lit=false':{'model':ID+'block/weather_ward'},'lit=true':{'model':ID+'block/weather_ward_lit'}}}); blockitem('weather_ward'); pick('weather_ward')
for i,n in (('harvester','Harvester'),('tree_feller','Tree Feller'),('rancher','Rancher'),('sprinkler','Sprinkler'),('weather_ward','Weather Ward')): name(i,n)
P='#forge:plates/iron'; G='#forge:gears/emberbrass'
shaped('harvester',['HHH','PGP','PSP'],{'H':'minecraft:iron_hoe','P':P,'G':G,'S':'wooden_shaft'})
shaped('tree_feller',['PXP','PGP','PSP'],{'X':'minecraft:iron_axe','P':P,'G':G,'S':'wooden_shaft'})
shaped('rancher',['S.B','PHP','PGP'],{'S':'#forge:shears','B':'minecraft:bucket','H':'minecraft:hay_block','P':'minecraft:spruce_planks','G':G})
shaped('sprinkler',['.E.','IBI','.F.'],{'E':'#forge:ingots/emberbrass','I':P,'B':'minecraft:bucket','F':'copper_fluid_pipe'})
def ritual(n,centre,peds,res,out,tag_=None): dump(D/f'recipes/rune_ritual/{n}.json',{'type':ID+'rune_ritual','conditions':[{'type':'forge:mod_loaded','modid':'aof_weather'}],'centre':ing(centre),'pedestals':[ing(p) for p in peds],'resonance':res,'result':{'item':full(out),**({'nbt':tag_} if tag_ else {})}})
ritual('weather_ward','resonance_block',['#forge:ingots/moonsilver','#forge:ingots/moonsilver','minecraft:lightning_rod','runesteel_ingot'],8000,'weather_ward')
ritual('weather_ward_2','weather_ward',['#forge:storage_blocks/moonsilver','runesteel_ingot','runesteel_ingot','polished_gem'],16000,'weather_ward','{Tier:2}')
ritual('weather_ward_3','weather_ward',['voidstone_shard','voidstone_shard','runesteel_ingot','radiant_gem'],32000,'weather_ward','{Tier:3}')
dump(D/'tags/entity_types/milkable.json',{'replace':False,'values':[]})
langs({'block.aof_industry.weather_ward.covers':'Covers %s x %s chunks','block.aof_industry.weather_ward.on':'Weather Ward on','block.aof_industry.weather_ward.off':'Weather Ward off',
 'jei.aof_industry.info.harvester':'A turning machine. Picks and replants grown crops in a 9x9 area in front of it.',
 'jei.aof_industry.info.tree_feller':'A turning machine. Cuts and replants a tree in a 10x10 area in front of it, about one every 30 seconds.',
 'jei.aof_industry.info.rancher':"A turning machine. Shears, milks and collects eggs and drops in a 15x15 area around it. Give it buckets for milk. Doesn't breed.",
 'jei.aof_industry.info.sprinkler':'Waters a 9x9 area so crops grow faster. Runs on water from a tank or a Pump; needs no shaft. A redstone signal stops it.',
 'jei.aof_industry.info.weather_ward':'Keeps rain, storms and seasonal snow out of its chunk. Runs on Resonance. Right-click to switch it on or off. Raised on the Rune Table, it covers 3x3 and then 5x5 chunks. Never loads chunks.'})

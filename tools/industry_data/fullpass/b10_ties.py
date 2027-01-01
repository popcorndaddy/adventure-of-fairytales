"""Batch 10: ties to other mods inside ours, each only when that mod is there. Every name was read from the pack's jars and item list."""
from lib import *
import importlib; d9=importlib.import_module('b09a_decor')
L=lambda m:[{'type':'forge:mod_loaded','modid':m}]
METALS=[('brass','Brass','create','#forge:storage_blocks/brass','#forge:ingots/brass'),('zinc','Zinc','create','#forge:storage_blocks/zinc','#forge:ingots/zinc'),('cobalt','Cobalt','tconstruct','#forge:storage_blocks/cobalt','#forge:ingots/cobalt'),('manyullyn','Manyullyn','tconstruct','#forge:storage_blocks/manyullyn','#forge:ingots/manyullyn'),
 ('ironwood','Ironwood','twilightforest','#forge:storage_blocks/ironwood','#forge:ingots/ironwood'),('knightmetal','Knightmetal','twilightforest','twilightforest:knightmetal_block','#forge:ingots/knightmetal'),('zanite','Zanite','aether','aether:zanite_block','aether:zanite_gemstone'),('gravitite','Gravitite','aether','aether:enchanted_gravitite','#aof_industry:metal_decor/gravitite'),
 ('silver','Silver','iceandfire','#forge:storage_blocks/silver','#forge:ingots/silver'),('dragonsteel','Dragonsteel','iceandfire','#aof_industry:dragonsteel_blocks','#aof_industry:dragonsteel_ingots')]
def main():
    for k in ('block','ingot'): tag(f'aof_industry/items/dragonsteel_{k}s',*[{'id':f'iceandfire:dragonsteel_{x}_{k}','required':False} for x in ('fire','ice','lightning','astral','dune','thorn','umbral')])
    for m,N,mod,block,ingot in METALS: d9.patterns(m,N,'mm_'+m,block,ingot,cond=L(mod))
    rm('data/aof_industry/recipes/metal_cutting/*gravitite*_from_ingot.json')               # gravitite has no ingot
    # ---- brushing finds
    item('gear_fragment','v2:gear_fragment'); name('gear_fragment','Gear Fragment','item'); item('lost_blueprint','v2:lost_blueprint'); name('lost_blueprint','Lost Blueprint','item')
    for b,a,N in (('old_gearwork','old_gearwork','Old Gearwork'),('meshed_old_gearwork','old_gearwork_meshed','Meshed Old Gearwork')): tex('v2:'+a,b); d9.cube(b,b); simple(b); d9.done(b,N); d9.cuts(b,'gear_fragment',2,b); tag('aof_industry/items/old_gearwork',b); d9.cuts(b,'#aof_industry:old_gearwork',1,b+'_from_old_gearwork')
    V=['minecraft:archaeology/'+x for x in ('desert_well','desert_pyramid','trail_ruins_common','trail_ruins_rare','ocean_ruin_cold','ocean_ruin_warm')]
    BA=['betterarcheology:archeology/'+x for x in ('desert_sand','fossiliferous_dirt_chicken','fossiliferous_dirt_creeper','fossiliferous_dirt_guardian','fossiliferous_dirt_jungle','fossiliferous_dirt_sheep','fossiliferous_dirt_villager','fossiliferous_dirt_wolf','mesa_red_sand','plains_gravel','sussand_underwater','taiga_dirt')]
    dump(D/'loot_modifiers/brushing_finds.json',{'type':ID+'brushing_finds','conditions':[],'tables':V+BA})
    g=RES/'data/forge/loot_modifiers/global_loot_modifiers.json'; o=load(g); [o['entries'].append(x) for x in [ID+'brushing_finds'] if x not in o['entries']]; dump(g,o)
    e=lambda i,w,n=None:{'type':'minecraft:item','name':i if ':' in i else ID+i,'weight':w,**({'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':1,'max':n}}]} if n else {})}
    dump(D/'loot_tables/archaeology/workshop.json',{'type':'minecraft:archaeology','pools':[{'rolls':1,'entries':[e('gear_fragment',6,3),e('emberbrass_gear',3),e('old_cylinder',2),e('lost_blueprint',1),e('minecraft:clock',1),e('emberbrass_nugget',4,6)]}]})
    langs({'item.aof_industry.lost_blueprint.found':'Folded inside: %s','jei.aof_industry.info.gear_fragment':'Found by brushing suspicious sand and gravel in ruins and at the abandoned workshops. The Metal Cutter turns it into Old Gearwork.','jei.aof_industry.info.lost_blueprint':'Found by brushing suspicious sand and gravel in ruins and at the abandoned workshops. Use it to take out the rare press shape inside.'})
    # ---- traders and bounties
    tr=lambda offer,n,cost,uses,xp:{'type':'goblintraders:basic','experience':xp,'max_trades':uses,'offer_item':{'count':n,'item':ID+offer},'payment_item':{'count':cost,'item':'minecraft:emerald'},'price_multiplier':0.0}
    G=RES/'data/goblintraders/trades/goblin_trader'; C=[{'type':'forge:mod_loaded','modid':'goblintraders'}]
    dump(G/'uncommon.json',{'replace':False,'trades':[tr('emberbrass_gear',2,3,12,4),tr('steel_plate',3,3,12,4)]}); dump(G/'rare.json',{'replace':False,'trades':[tr('music_cylinder_'+s,1,6,2,12) for s in ('tinker','brass','spindle')]})
    b=lambda i,lo,hi,w:{'type':'item','content':ID+i,'amount':{'min':lo,'max':hi},'unitWorth':w}
    P=RES/'data/bountiful/bounty_pools/aof_industry'
    dump(P/'toolsmith_objs.json',{'content':{'aof_industry_obj_emberbrass_gear':b('emberbrass_gear',1,6,1800),'aof_industry_obj_iron_plate':b('iron_plate',4,24,950),'aof_industry_obj_steel_ingot':b('steel_ingot',2,16,1600)}})
    dump(P/'toolsmith_rews.json',{'content':{'aof_industry_rew_steel_gear':b('steel_gear',1,4,3200),'aof_industry_rew_ember_charge':b('ember_charge',4,16,200)}})
    dump(P/'inventor_rews.json',{'content':{'aof_industry_rew_emberbrass_plate':b('emberbrass_plate',2,8,900),'aof_industry_rew_cylinder':b('music_cylinder_sprocket',1,1,6000)}})
    tag('irons_spellbooks/items/ender_focus',{'id':ID+'runesteel_ingot','required':False})
if __name__=='__main__': main()

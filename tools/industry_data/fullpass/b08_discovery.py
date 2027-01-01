"""Batch 8: the abandoned workshops (buildings: tools/industry_art/blueprints/workshops.py), their rare press shapes, blueprints and
notes, the Artificer villager, the redrawn gears and the End's broken telescope."""
from lib import *
W=('overworld','nether','end')
for i,n,src in (('clockwork_shape','Clockwork Shape','clockwork_shape2'),('chain_shape','Chain Shape','chain_shape2'),('lens_shape','Lens Shape','lens_shape2'),('workshop_notes','Workshop Notes','workshop_notes2')): item(i,'v2:'+src); name(i,n,'item')
item('emberbrass_gear','v2:emberbrass_gear2'); item('steel_gear','v2:steel_gear2')
tag('aof_industry/items/shapes','clockwork_shape','chain_shape','lens_shape')
def press(n,what,count,shape,made=1): machine('pressing',n,{'inputs':[{'ingredient':ing(what),'count':count}],'result':{'item':ID+n,**({'count':made} if made>1 else {})},'time':100,'shape':{'item':ID+shape}})
press('clockwork','emberbrass_ingot',2,'clockwork_shape'); press('cinderite_chain','cinderite_ingot',1,'chain_shape',2); press('void_lens','voidstone_shard',2,'lens_shape')
# the broken telescope: points north as drawn
model('telescope2_broken','broken_telescope',{'telescope2_broken':'broken_telescope'}); facing('broken_telescope'); drops('broken_telescope'); pick('broken_telescope'); name('broken_telescope','Broken Telescope')
# ---- the villager
for z in ('villager','zombie_villager'): tex('v2:artificer','artificer',f'entity/{z}/profession')
tag('minecraft/point_of_interest_type/acquirable_job_site','artificer'); tag('minecraft/point_of_interest_type/village','artificer')
langs({'entity.minecraft.villager.aof_industry.artificer':'Artificer'})
# ---- worldgen: which biomes, how the land is shaped round them, and the spread (its distance is in the config)
BIO={'overworld':['minecraft:plains','minecraft:sunflower_plains','minecraft:meadow','#minecraft:is_forest','#minecraft:is_taiga'],'nether':['minecraft:basalt_deltas','minecraft:nether_wastes'],'end':['minecraft:end_highlands','minecraft:end_midlands']}
for k,salt in zip(W,(271828183,314159265,161803398)):
    dump(D/f'tags/worldgen/biome/has_workshop_{k}.json',{'replace':False,'values':BIO[k]})
    dump(D/f'worldgen/structure/workshop_{k}.json',{'type':ID+'workshop','workshop':k,'biomes':f'#{ID}has_workshop_{k}','step':'underground_decoration' if k=='nether' else 'surface_structures','spawn_overrides':{},'terrain_adaptation':'beard_thin'})
    dump(D/f'worldgen/structure_set/workshop_{k}.json',{'structures':[{'structure':ID+'workshop_'+k,'weight':1}],'placement':{'type':ID+'workshop','workshop':k,'salt':salt}})
# ---- chests: the shape and the blueprint are always there, the rest is luck
def e(n,lo=1,hi=None,w=1): return {'type':'minecraft:item','name':n if ':' in n else ID+n,'weight':w,**({'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':lo,'max':hi}}]} if hi else {})}
def pool(rolls,*en): return {'rolls':{'type':'minecraft:uniform','min':rolls[0],'max':rolls[1]},'entries':list(en)}
def table(n,*pools): dump(D/f'loot_tables/chests/{n}.json',{'type':'minecraft:chest','pools':list(pools)})
def plan(b): return {'rolls':1,'entries':[{'type':'minecraft:item','name':ID+'blueprint','functions':[{'function':'minecraft:set_nbt','tag':'{Recipe:"aof_industry:blueprints/%s"}'%b}]}]}
one=lambda i:{'rolls':1,'entries':[e(i)]}
table('workshop_overworld',one('clockwork_shape'),plan('clock_tower'),pool((3,5),e('emberbrass_ingot',2,5,5),e('emberbrass_gear',1,3,4),e('iron_plate',2,6,4),e('copper_plate' if (A/'textures/item/copper_plate.png').exists() else 'minecraft:copper_ingot',2,6,4),e('minecraft:clock',w=2),e('minecraft:lantern',1,2,2),e('blank_blueprint',1,2,2)))
table('workshop_overworld_store',pool((3,6),e('minecraft:coal',3,8,5),e('ember_charge',2,6,5),e('minecraft:iron_ingot',1,4,4),e('minecraft:copper_ingot',3,8,4),e('minecraft:bread',1,3,3),e('minecraft:string',1,4,3),e('sawdust',4,12,3),e('minecraft:leather',1,3,2)))
table('workshop_nether',one('chain_shape'),plan('nether_outpost'),pool((3,5),e('cinderite_ingot',1,3,5),e('raw_cinderite',2,5,4),e('steel_ingot',2,5,4),e('steel_gear',1,3,3),e('blazing_charge',2,5,4),e('minecraft:magma_cream',1,3,2),e('minecraft:gold_ingot',2,6,3)))
table('workshop_nether_store',pool((3,6),e('crushed_cinderite',2,6,4),e('minecraft:chain',1,4,4),e('minecraft:nether_brick',4,12,3),e('minecraft:blaze_powder',1,4,2),e('minecraft:gold_nugget',4,16,3),e('steel_nugget',4,12,3),e('minecraft:fire_charge',1,3,2)))
table('workshop_end',one('lens_shape'),plan('end_watch'),pool((3,5),e('voidstone_shard',2,5,5),e('resonance_shard',2,6,4),e('minecraft:spyglass',w=3),e('minecraft:ender_pearl',1,4,3),e('steel_ingot',3,7,3),e('moonsilver_ingot',2,5,3),e('minecraft:diamond',1,2,1)))
table('workshop_end_store',pool((3,6),e('minecraft:chorus_fruit',2,8,4),e('minecraft:end_rod',2,6,3),e('minecraft:glass',2,8,3),e('minecraft:popped_chorus_fruit',2,6,3),e('minecraft:paper',2,6,3),e('minecraft:amethyst_shard',2,5,3)))
# ---- finding each one's notes: the Journal opens its page with these
for k in W: dump(D/f'advancements/notes/{k}.json',{'criteria':{'found':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':[ID+'workshop_notes'],'nbt':'{Workshop:"%s"}'%k}]}}}})
NOTES={'overworld':("Tamsin's notes","""This was the first workshop. Orrin, Ives and I put up the walls in one summer and had the forge lit before the first frost.

I make clockwork here. Cut the shape once and the press does the rest, the same every time. Before that I filed each wheel by hand.""","""Orrin has gone to the Nether. He says no forge up here gets hot enough for the red ore, and he has found a place among the black stone.

Ives wants to see the stars from the other side. I told him to wait until someone has dealt with the dragon.""","""I'm leaving to help Orrin. The forge is cold and the door is open.

Take the shape in the chest if you need it. I drew up my clock tower too, and never had time to build it. Somebody should."""),
'nether':("Orrin's notes","""The forge runs hot enough at last. Cinderite pours like honey here and sets in a breath.

I cast chain with it. A rope burns and iron stretches. This does neither, and it reaches half as far again as Tamsin's rope.""","""The ground moved in the night. The corner tower is down and the chimney leans. Tamsin got here in time to help me carry out the tools.

We saved the chain shape, and the plans for an outpost that would have stood up to it.""","""Tamsin is going home by way of the plains, to see whether our old workshop still has a roof.

I'm going after Ives. His last letter came from the outer islands, past the End's main one. He is building something to look through."""),
'end':("Ives's notes","""No clouds here, no moon and no morning. I thought it would be the best sky anywhere. There is nothing in it at all.

So I turned the telescope round and looked at the stone instead. Voidstone has something behind it.""","""Ground thin enough, a voidstone lens shows you the other side of wherever its pair is. Put two together and things go through.

I sent Tamsin a spoon. She wrote back from the forests at home that it had landed in her soup.""","""The telescope's lens went into the last pair. I don't need it now.

Orrin came and we left together, by the short way. The lens shape is in the chest, with plans for a proper watchtower. Mind the edge.""")}
for k,(by,*pages) in NOTES.items(): langs({f'notes.aof_industry.{k}.by':by,**{f'notes.aof_industry.{k}.{i+1}':p for i,p in enumerate(pages)}})
langs({'blueprint.aof_industry.clock_tower':'Clock Tower','blueprint.aof_industry.nether_outpost':'Nether Outpost','blueprint.aof_industry.end_watch':'End Watch',
 'jei.aof_industry.info.rare_shapes':'Found in the chest of an abandoned workshop: the Clockwork Shape in the Overworld (plains, forests, taiga and meadows), the Chain Shape in the Nether (basalt deltas and nether wastes) and the Lens Shape in the End (outer islands).',
 'jei.aof_industry.info.workshop_notes':'Lies on the lectern of an abandoned workshop. Right-click the lectern to take it. Each one you find adds a page to the Artificer\'s Journal.'})

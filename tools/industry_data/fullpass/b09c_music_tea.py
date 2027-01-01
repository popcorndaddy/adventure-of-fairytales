"""Batch 9, part 3: the Music Box and its cylinders (songs: tools/industry_art/rework/batch9/songs.py, cog.py, starlit.py, rendered into
$AOF_MUSIC), the Kettle, Teacups and teas."""
from lib import *
import importlib, subprocess; b9=importlib.import_module('b09b_pieces')
MUSIC=Path(os.environ.get('AOF_MUSIC','/home/user/b1/music/out3')); SND=A/'sounds'
SONGS=['cog','starlit','rivet','tinker','ember','spindle','lantern','brass','drift','sprocket','kettle','cinder']
TEA={'leaf':'Leaf','blossom':'Blossom','berry':'Berry','glowberry':'Glowberry','kelp':'Kelp','cactus':'Cactus','fern':'Fern','mushroom':'Mushroom','azalea':'Azalea','honey':'Honey','spore':'Spore','grain':'Grain','crimson':'Crimson','warped':'Warped','chorus':'Chorus','torchflower':'Torchflower','golden':'Golden','herbal':'Herbal'}
def main():
    (SND/'music').mkdir(parents=True,exist_ok=True); sj=load(A/'sounds.json')
    for s in SONGS:
        q=SND/'music'/(s+'.ogg')
        if (MUSIC/(s+'.wav')).exists() and (not q.exists() or q.stat().st_mtime<(MUSIC/(s+'.wav')).stat().st_mtime): subprocess.run(['ffmpeg','-y','-loglevel','error','-i',MUSIC/(s+'.wav'),'-c:a','libvorbis','-q:a','2.5','-ac','1',q],check=True)
        sj['music.'+s]={'sounds':[{'name':f'{ID}music/{s}','stream':True}]}
        i='old_cylinder' if s=='cinder' else 'music_cylinder_'+s; item(i,'v2:'+('old_cylinder' if s=='cinder' else 'cylinder_'+s)); name(i,'Old Cylinder' if s=='cinder' else 'Music Cylinder','item'); langs({'music.aof_industry.'+s:s})
        if s!='cinder': tag('aof_industry/items/music_cylinders',i)
    sj['kettle.whistle']={'subtitle':'subtitles.aof_industry.kettle.whistle','sounds':[ID+'kettle_whistle']}; dump(A/'sounds.json',sj); langs({'subtitles.aof_industry.kettle.whistle':'Kettle whistles'})
    if (MUSIC/'kettle_whistle.wav').exists(): subprocess.run(['ffmpeg','-y','-loglevel','error','-i',MUSIC/'kettle_whistle.wav','-c:a','libvorbis','-q:a','4','-ac','1',SND/'kettle_whistle.ogg'],check=True)
    tex('v2:music_box','music_box','item'); tex('v2:music_box_open','music_box_open','item'); flat('music_box_closed',ID+'item/music_box')
    dump(A/'models/item/music_box.json',{'parent':'minecraft:item/generated','textures':{'layer0':ID+'item/music_box_open'},'overrides':[{'predicate':{'aof_industry:loaded':1},'model':ID+'item/music_box_closed'}]})
    name('music_box','Music Box','item'); shaped('music_box',['.G.','PNP'],{'G':'#forge:nuggets/gold','P':'minecraft:dark_oak_planks','N':'minecraft:note_block'})
    langs({'item.aof_industry.music_box.empty':'Empty','item.aof_industry.music_box.stopped':'Stopped: %s','item.aof_industry.music_box.playing':'Playing: %s',
      'jei.aof_industry.info.music_box':'Plays while it\'s in your hand or hotbar. Hold a Music Cylinder over it in your inventory and right-click to put it in; right-click the box with nothing to take it out. In your hand, right-click stops and starts it.',
      'jei.aof_industry.info.music_cylinder':'A song for the Music Box. Found in chests, in the abandoned workshops, and sometimes sold by wandering traders.','jei.aof_industry.info.old_cylinder':'A song for the Music Box. Found by brushing ruins.'})
    T=['simple_dungeon','abandoned_mineshaft','woodland_mansion','stronghold_library','stronghold_corridor','shipwreck_treasure','desert_pyramid','jungle_temple','nether_bridge','bastion_other','end_city_treasure','ancient_city','ruined_portal','pillager_outpost','igloo_chest','buried_treasure']
    dump(D/'loot_modifiers/music_cylinders.json',{'type':ID+'chest_finds','conditions':[],'tables':['minecraft:chests/'+t for t in T],'items':ID+'music_cylinders'})
    g=RES/'data/forge/loot_modifiers/global_loot_modifiers.json'; o=load(g); [o['entries'].append(x) for x in [ID+'music_cylinders'] if x not in o['entries']]; dump(g,o)
    for k in ('overworld','nether','end'):                                       # and each workshop has one
        f=D/f'loot_tables/chests/workshop_{k}.json'; t=load(f); t['pools']=[p for p in t['pools'] if 'tag' not in json.dumps(p) or 'Recipe' in json.dumps(p)]+[{'rolls':1,'entries':[{'type':'minecraft:tag','name':ID+'music_cylinders','expand':True}]}]; dump(f,t)
    # ---- Kettle
    K={'mc_steel_plating':'steel_plating'}
    b9.piece('kettle','kettle',names=K); b9.piece('kettle_on_campfire','kettle_low',names=K)
    state('kettle',{'variants':{f'facing={s},low={l},ready={r}':rot(ID+'block/kettle'+('_low' if l=='true' else ''),y) for s,y in YR.items() for l in ('true','false') for r in ('true','false')}}); blockitem('kettle'); drops('kettle'); pick('kettle'); name('kettle','Kettle')
    shaped('kettle',['.I.','C.C','CCC'],{'I':'#forge:ingots/iron','C':'#forge:ingots/copper'})
    tag('aof_industry/blocks/kettle_heat','minecraft:campfire','minecraft:soul_campfire','minecraft:fire','minecraft:soul_fire','minecraft:magma_block','minecraft:lava',{'id':'#farmersdelight:heat_sources','required':False},{'id':'farmersdelight:stove','required':False})
    item('unfired_teacup','v2:teacup_unfired'); item('teacup','v2:teacup'); name('unfired_teacup','Unfired Teacup','item'); name('teacup','Teacup','item'); shaped('unfired_teacup',['C.C','.C.'],{'C':'minecraft:clay_ball'},n=2)
    smelt('teacup','unfired_teacup','teacup',.1,kinds=('smelting',))
    for k,N in TEA.items(): item(k+'_tea','v2:tea_'+k); name(k+'_tea',N+' Tea','item'); tag('aof_industry/items/teas',k+'_tea')
    # plants by tag, so any mod's fit; 'order' settles a plant that's in two (a torchflower is a small flower too)
    TG={'tea_leaves':['#minecraft:leaves'],'tea_berries':['minecraft:sweet_berries',{'id':'#forge:berries','required':False}],'tea_kelp':['minecraft:kelp','minecraft:dried_kelp','minecraft:seagrass'],'tea_ferns':['minecraft:fern','minecraft:large_fern'],'tea_mushrooms':['#forge:mushrooms'],
        'tea_azaleas':['minecraft:azalea','minecraft:flowering_azalea','minecraft:azalea_leaves','minecraft:flowering_azalea_leaves'],'tea_grain':['minecraft:wheat',{'id':'#forge:grain','required':False},{'id':'#forge:crops/wheat','required':False},{'id':'#forge:crops/rice','required':False}],
        'tea_crimson':['minecraft:crimson_fungus','minecraft:crimson_roots'],'tea_warped':['minecraft:warped_fungus','minecraft:warped_roots','minecraft:nether_sprouts'],'tea_flowers':['#minecraft:small_flowers','minecraft:pink_petals','minecraft:cherry_leaves'],
        'tea_herbs':[{'id':'hexerei:'+h,'required':False} for h in ('dried_sage','dried_mugwort_leaves','dried_mugwort_flowers','dried_yellow_dock_leaves','dried_yellow_dock_flowers','dried_mandrake_flowers','dried_belladonna_flowers')]}
    for t,v in TG.items(): tag('aof_industry/items/'+t,*v)
    R={'leaf':(['#aof_industry:tea_leaves'],0),'blossom':(['#aof_industry:tea_flowers'],1),'berry':(['#aof_industry:tea_berries'],0),'glowberry':(['minecraft:glow_berries'],5),'kelp':(['#aof_industry:tea_kelp'],0),'cactus':(['minecraft:cactus'],0),'fern':(['#aof_industry:tea_ferns'],0),'mushroom':(['#aof_industry:tea_mushrooms'],0),
       'azalea':(['#aof_industry:tea_azaleas'],5),'honey':(['#aof_industry:tea_flowers','minecraft:honey_bottle'],0),'spore':(['minecraft:spore_blossom'],5),'grain':(['#aof_industry:tea_grain'],0),'crimson':(['#aof_industry:tea_crimson'],5),'warped':(['#aof_industry:tea_warped'],5),'chorus':(['minecraft:chorus_fruit'],0),
       'torchflower':(['minecraft:torchflower'],5),'golden':(['minecraft:glistering_melon_slice'],0)}
    for k,(i,o) in R.items(): dump(D/f'recipes/tea/{k}.json',{'type':ID+'tea','ingredients':[ing(x) for x in i],'result':{'item':f'{ID}{k}_tea'},**({'order':o} if o else {})})
    dump(D/'recipes/tea/herbal.json',{'type':ID+'tea','conditions':[{'type':'forge:mod_loaded','modid':'hexerei'}],'ingredients':[ing('#aof_industry:tea_herbs')],'result':{'item':ID+'herbal_tea'},'order':9})
    M='block.aof_industry.kettle.'
    langs({M+'dry':'Fill it with a Water Bucket first',M+'plant':'Cups of water: %s. Add a plant to make tea',M+'cold':'It needs heat: a campfire or stove under it, or a hot Heat Pipe',M+'more':'That needs something more with it',M+'brewing':'Ready in %s s',M+'ready':'%s, cups left: %s. Pour it into a Teacup',
      'item.aof_industry.tea.cures':'Cures %s','item.aof_industry.tea.milk':'With milk: clears bad effects','item.aof_industry.tea.sugar':'With sugar: lasts longer','jei.aof_industry.tea':'Kettle','jei.aof_industry.tea.seconds':'%s seconds over heat',
      'jei.aof_industry.info.kettle':'Makes 4 cups of tea. Fill it with a Water Bucket, heat it on a campfire, a Farmer\'s Delight stove or with a Heat Pipe, and add a plant. It whistles when it\'s ready: pour it into Teacups. Sugar makes the effect last longer, and milk clears bad effects. Sneak and right-click with an empty hand to tip it out.',
      'jei.aof_industry.info.teacup':'Holds one cup of tea from a Kettle. You keep the cup.'})
if __name__=='__main__': main()

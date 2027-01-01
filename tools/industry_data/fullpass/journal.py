"""The Artificer's Journal: turns the approved text (docs/superpowers/specs/2026-12-31-industry-journal-text.md, 13 tabs) into the book's
files, adding each entry's item, its recipe pages and its holograms. A number in {braces} is read from the config when the book opens
(client/JournalClient); the page also keeps the default, for Patchouli's own book screen. Change the wording in that document, then run
this again."""
import re, shutil
from lib import *
DOC=Path(__file__).resolve().parents[3]/'docs/superpowers/specs/2026-12-31-industry-journal-text.md'
B=A/'patchouli_books/artificers_journal/en_us'; L=load(A/'lang/en_us.json'); I=ID
TABS=[('basics','artificers_hammer','Your first tools, and the gear you carry.'),('fire','ember_boiler','Heat, and the machines that run on it.'),('turning','iron_shaft','Turning machines, and what carries turning to them.'),('ores','raw_emberstone','Ores, alloys and machine tiers.'),('logistics','oak_bin_4','Pipes, Bins, the Assembler and Blueprints.'),
 ('world','harvester','Machines that gather, pump and farm.'),('resonance','resonance_shard','The crystal energy behind the magic side.'),('runes','rune_table','Rituals, sigils and Runesteel.'),('core','rune_core','One inventory for everything you own.'),('quarry','quarry_controller','Digging on a large scale.'),('void','voidstone_shard','Voidstone, and what it joins together.'),
 ('decor','sky_lantern','Building blocks, and pieces for your home.'),('discoveries','workshop_notes','What the old artificers left behind.')]
# entry: id, item, recipes to show
E={'Introduction':('introduction','artificers_anvil',[]),"Artificer's Anvil":('anvil','artificers_anvil',['artificers_anvil']),'Hammers':('hammers','artificers_hammer',['artificers_hammer','emberbrass_hammer','moonsilver_hammer']),"Artificer's Wrench":('wrench','artificers_wrench',['artificers_wrench']),
'Parts Pouch':('parts_pouch','parts_pouch',['parts_pouch']),"Builder's Wand":('builders_wand','builders_wand',[]),'Grapple Gun':('grapple_gun','grapple_gun',['grapple_rope']),'Tool Belt':('tool_belt','tool_belt',[]),
'Emberstone and Ember Dust':('emberstone','emberstone_ore',[]),'Ember Charge and Blazing Charge':('ember_charge','ember_charge',['ember_charge','blazing_charge']),'Emberforge':('emberforge','ember_boiler',['ember_boiler']),'Heat Pipes':('heat_pipes','brass_heat_pipe',['brass_heat_pipe']),'Ember Smelter':('ember_smelter','hearth_smelter',['hearth_smelter','emberbrass_hearth_smelter']),
'Alloy Crucible':('alloy_crucible','alloy_crucible',['alloy_crucible']),'Mixing Vat':('mixing_vat','mixing_vat',['mixing_vat']),'What turning is':('turning','iron_shaft',[]),'Hand Crank':('hand_crank','hand_crank',['hand_crank']),'Water Wheel':('water_wheel','water_wheel',['water_wheel']),
'Shafts and the Gearbox':('shafts','gearbox',['wooden_shaft','iron_shaft','gearbox']),'Drive Belts and Belt Posts':('drive_belts','drive_belt',['drive_belt','belt_post']),'Flywheel':('flywheel','flywheel',['flywheel']),'Mechanical Press':('mechanical_press','mechanical_press',['mechanical_press']),'Shapes':('shapes','gear_shape',['gear_shape','wire_shape']),
'Ores':('ores','raw_moonsilver',[]),'Crusher':('crusher','crusher',['crusher']),'Sifting Table':('sifting_table','sifting_table',['sifting_table']),'Sifter':('sifter','sifter',['sifter']),'Alloys':('alloys','emberbrass_ingot',[]),'Machine Tiers':('tiers','moonsilver_hearth_smelter',['moonsilver_hearth_smelter','cinderite_hearth_smelter']),'Tanks':('tanks','copper_tank',['copper_tank','emberbrass_tank']),
'Item Pipes':('item_pipes','item_pipe',['item_pipe']),'Fluid Pipes':('fluid_pipes','copper_fluid_pipe',['copper_fluid_pipe']),'Conveyor Belt':('conveyor','conveyor',['conveyor']),'Item Filter':('item_filter','item_filter',['item_filter']),'Bins':('bins','oak_bin_1',['oak_bin_1','oak_bin_2','oak_bin_4']),
'Bin Upgrades':('bin_upgrades','iron_capacity_upgrade',['iron_capacity_upgrade','void_upgrade']),'Compactor':('compactor','compactor',['compactor']),'Bin Controller':('bin_controller','bin_controller',['bin_controller']),'Assembler':('assembler','assembler',['assembler']),'Blueprints':('blueprints','blueprint_table',['blueprint_table','blueprint_quill']),
'Sawmill':('sawmill','sawmill',['sawmill']),'Pump':('pump','pump',['pump']),'Harvester':('harvester','harvester',['harvester']),'Tree Feller':('tree_feller','tree_feller',['tree_feller']),'Rancher':('rancher','rancher',['rancher']),'Sprinkler':('sprinkler','sprinkler',['sprinkler']),'Reclaimer':('reclaimer','reclaimer',['reclaimer']),
'Resonance Pockets':('pockets','resonance_cluster',[]),'Resonance Extractor':('extractor','resonance_extractor',['resonance_extractor']),'Resonance Attuner':('attuner','resonance_attuner',['resonance_attuner']),'Storing Resonance':('storing_resonance','moonsilver_tank',[]),'Resonance Compass':('compass','resonance_compass',['resonance_compass']),
"Inspector's Spectacles":('spectacles','inspectors_spectacles',['inspectors_spectacles']),'Heart Crystal and the Resonant Heart':('resonant_heart','resonant_heart',['resonant_heart']),
'Rune Table':('rune_table','rune_table',['rune_table','rune_pedestal']),'Blank Sigil':('blank_sigil','blank_sigil',['rune_ritual/blank_sigil']),'Sigils':('sigils','kindling_sigil',['rune_ritual/'+x+'_sigil' for x in ('kindling','gathering','mending','plenty','wisdom')]),'Runesteel':('runesteel','runesteel_ingot',['rune_ritual/runesteel_ingot']),'Weather Ward':('weather_ward','weather_ward',['rune_ritual/weather_ward']),
'Building the Rune Core':('rune_core','rune_core',['rune_ritual/rune_core','core_flagstone','core_pylon']),'Gems and Reach':('gems','radiant_gem',['rune_ritual/'+x+'_gem' for x in ('rough','cut','polished','radiant')]),'All Your Storage in One Place':('storage','bin_controller',[]),'Crafting from the Core':('crafting','assembler',[]),'Machines in Range':('machines','hearth_smelter',[]),
'Building with the Core':('building','blueprint',[]),'Core Link':('core_link','scrying_orb',['scrying_orb','rune_ritual/core_link_void']),'Quarry Controller':('quarry','quarry_controller',['quarry_controller']),'Quarry Pillars':('pillars','quarry_pillar',['quarry_pillar','moonsilver_quarry_pillar','cinderite_quarry_pillar','voidstone_quarry_pillar']),'Liquids':('liquids','minecraft:water_bucket',[]),'Ignore List':('ignore_list','minecraft:cobblestone',[]),
'Voidstone':('voidstone','voidstone_ore',[]),'Void Link':('void_link','void_link',['rune_ritual/void_link']),'Void Pouch':('void_pouch','void_pouch',['rune_ritual/void_pouch']),
'Metal Cutter':('metal_cutter','metal_cutter',['metal_cutter']),'Resonant Slate':('resonant_slate','resonant_slate_bricks',['resonant_slate']),'Framed Glass and Lamps':('glass_and_lamps','emberbrass_lamp',['emberbrass_framed_glass','emberbrass_lamp']),'Telescope':('telescope','telescope',['telescope']),'Wall Clock':('wall_clock','wall_clock',['wall_clock']),'Tool Rack':('tool_rack','tool_rack',['tool_rack']),'Rain Barrel':('rain_barrel','rain_barrel',['rain_barrel']),
'Music Box and Music Cylinders':('music_box','music_box',['music_box']),'Sky Lanterns':('sky_lanterns','sky_lantern',['small_sky_lantern','sky_lantern','large_sky_lantern']),'Snow Globes':('snow_globes','snow_globe_taiga',['snow_globe_taiga']),'Kettle and Teas':('kettle','kettle',['kettle','unfired_teacup']),'Mailbox and Letters':('mailbox','mailbox',['mailbox','letter']),'Pin Board':('pin_board','pin_board',['pin_board','sticker_base']),
'Abandoned Workshops':('workshops','clockwork',[]),'Rare Shapes and Lost Blueprints':('rare_shapes','clockwork_shape',[]),'The Artificer':('artificer','minecraft:emerald',[]),'Brushing Finds':('brushing','gear_fragment',[]),"The Old Artificers' Notes":('notes','workshop_notes',[])}
NUM={'anvil_strikes':'6','ember_min':'-48','ember_max':'16','rope_reach':'32','heat_pipe_reach':'16','forge_machines':'6','pipe_speeds':'16, 32, 64, 128 and 256','fluid_pipe_speeds':'1, 2, 4, 8 and 16','pump_reach':'8','lava_per_source':'10'}
b=lambda n,**s:(n if ':' in n else ID+n)+(f"[{','.join(f'{k}={v}' for k,v in s.items())}]" if s else '')
# layers from the top down; each string is a row going east, its letters going south; 0 is the middle
HOLO={'a first fire line':([['0ppps']],{'0':b('ember_boiler'),'p':b('brass_heat_pipe'),'s':b('hearth_smelter')}),
'a water wheel line':([['   ','P  ','   '],[' 0 ','S  ',' W ']][::1],None),
'a bin wall':([['bbb'],['bbb'],['0p ']],None),
'a farm corner':(None,None),'the ritual':([['p   p','     ','  0  ','     ','p   p']],{'0':b('rune_table'),'p':b('rune_pedestal')}),
'the Rune Core':([['P   P','     ','  0  ','     ','P   P'],['FFFFF']*5],{'P':b('core_pylon'),'F':b('core_flagstone'),'0':b('rune_core')}),
'a Steel Quarry':(None,None),'a linked pair':(None,None),'the Metal Cutter':([['0'],['m']],{'0':b('metal_cutter',facing='west'),'m':b('metal_cutter',facing='west',other='true')})}
def grid(w,h,d,cells,mid):
    """A pattern from (x east, y up, z south) cells; the one at 'mid' is the middle."""
    names='abcdefghijklmnopqrstuvwxyz'; key={}; out=[[[' ']*d for _ in range(w)] for _ in range(h)]
    for (x,y,z),s in cells.items():
        k='0' if (x,y,z)==mid else next((c for c,v in key.items() if v==s and c!='0'),None) or names[len(key)]; key[k]=s; out[h-1-y][x][z]=k
    return [[''.join(r) for r in l] for l in out],key
def holos():
    H=dict(HOLO); S='minecraft:smooth_stone'; W='minecraft:water[level=0]'
    c={(x,0,z):S for x in range(6) for z in range(3)}; c.update({(x,0,1):W for x in (0,1)}); c.update({(0,1,1):b('water_wheel',facing='east'),(3,1,1):b('belt_post'),(5,1,1):b('mechanical_press',facing='north')}); H['a water wheel line']=grid(6,2,3,c,(3,1,1))
    c={(x,y,0):b('oak_bin_'+('4' if y else '1'),facing='south') for x in range(3) for y in (0,1)}; c.update({(3,0,0):b('item_pipe'),(4,0,0):b('bin_controller',facing='south')}); H['a bin wall']=grid(5,2,1,c,(3,0,0))
    c={(x,0,z):'minecraft:grass_block' for x in range(7) for z in range(4)}; c.update({(x,0,z):W for x in (0,1) for z in (2,3)}); c.update({(2,1,2):b('pump',facing='west'),(3,1,2):b('copper_fluid_pipe'),(4,1,2):b('sprinkler'),(6,1,0):b('harvester',facing='south'),(5,1,0):b('iron_shaft',axis='x'),(4,1,0):b('hand_crank')}); H['a farm corner']=grid(7,2,4,c,(3,1,2))
    c={(x,0,z):b('quarry_pillar') for x in (0,17) for z in (0,17)}; c[(8,0,19)]=b('quarry_controller',facing='south'); H['a Steel Quarry']=grid(18,1,20,c,(8,0,19))
    c={(0,0,0):'minecraft:chest[facing=south]',(0,1,0):b('void_link',facing='up',color='light_blue'),(4,0,0):b('item_pipe'),(4,1,0):b('void_link',facing='up',color='light_blue'),(5,0,0):'minecraft:barrel[facing=south]'}; H['a linked pair']=grid(6,2,1,c,(0,0,0))
    return H
FIX=[("Fill buckets and bottles from its copper tap.","Right-click it with an empty hand to turn the tap on or off: it fills a cauldron, tank or Kettle in front of it, or one block below that. You can also fill buckets and bottles straight from the barrel."),("With Serene Seasons, it slows in winter when the water freezes.","If the water under it freezes, it stops."),("Each tier adds lanes and speed and is crafted around the\none before it","Each tier adds lanes or speed, and is crafted around the\none before it"),("bricks, tiles, pillars, stairs, slabs and walls","bricks, tiles, chiseled blocks, stairs, slabs and walls"),("snowy fields, deserts, the Nether, the End, and other\nmods' worlds","forests, deserts, the Nether, the End, and other\nmods' worlds"),
 ("Bramble carries the post to the player it's addressed to, and the Mailbox raises its\nflag when post arrives.","It goes to the Mailbox of the player it's addressed to, and that Mailbox raises\nits flag. If they have no Mailbox, Bramble brings them the letter himself."),("There are 17 teas","There are 17 teas, and an eighteenth with Hexerei, all"),
 ("old gear decor here","Old Gearwork here"),("(old gear decor in the Metal Cutter)","(Old Gearwork in the Metal Cutter)"),("Brushing ruins with Better Archeology can turn up","Brushing suspicious sand and gravel in ruins, Better Archeology's too, can turn up")]
def fmt(t): return re.sub(r'\*\*(.+?)\*\*',r'$(item)\1$()',re.sub(r'\*([^*]+)\*',r'\1',t) if '**' not in t else t)
def text(t,**k):
    """A page's words, with any numbers' defaults in place, and the braces kept for the config to fill."""
    t=fmt(t); o={**k}; n=re.findall(r'\{(\w+)\}',t); o['text']=re.sub(r'\{(\w+)\}',lambda m:NUM[m[1]],t)
    if n: o['live']=t
    return o
def recipes(rs):
    out=[]; craft=[]; iid=lambda i:('#'+i['tag']) if 'tag' in i else i['item']
    for r in rs:
        d=load(D/f'recipes/{r}.json')
        if d['type']==ID+'rune_ritual':
            p=[('tag:'+x['tag'] if 'tag' in x else x['item']) for x in d['pedestals']]; p+=['minecraft:air']*(4-len(p)); res=d['result']; c=d['centre']; cost=d.get('resonance',d.get('cost',0))
            out.append({'type':ID+'ritual','centre':'tag:'+c['tag'] if 'tag' in c else c['item'],**{f'p{i+1}':p[i] for i in range(4)},'result':res['item'],'title':L.get('item.aof_industry.'+res['item'].split(':')[1]) or L.get('block.aof_industry.'+res['item'].split(':')[1]),'text':f'Costs {cost:,} Resonance.' if cost else ''})
        elif 'crafting' in d['type'] or d['type']=='minecraft:smelting': craft.append(ID+r)
        else: craft.append(ID+r)
    for i in range(0,len(craft),2): out.append({'type':'patchouli:crafting','recipe':craft[i],**({'recipe2':craft[i+1]} if i+1<len(craft) else {})})
    return out
def main():
    src=DOC.read_text(encoding='utf8'); src=src[src.index('## 1. '):src.index('## Details filled in')]
    for a,c in FIX: assert a in src or c in src,a; src=src.replace(a,c)
    for p in ('entries','categories'): shutil.rmtree(B/p,ignore_errors=True)
    H=holos(); seen=set(); tabs=re.split(r'^## \d+\. (.+)$',src,flags=re.M)[1:]
    for n,(N,body) in enumerate(zip(tabs[::2],tabs[1::2])):
        cid,icon,desc=TABS[n]; dump(B/f'categories/{cid}.json',{'name':N.strip(),'description':desc,'icon':ID+icon,'sortnum':n})
        es=re.split(r'^### (.+)$',body,flags=re.M)[1:]
        for s,(T,t) in enumerate(zip(es[::2],es[1::2])):
            T=T.strip(); eid,it,rs=E[T]; seen.add(T); it=it if ':' in it else ID+it; ps=[re.sub(r'\s*\n\s*',' ',x.strip()) for x in re.split(r'\n\s*\n',t) if x.strip()]; pages=[]
            if eid=='notes': ps=['Each artificer left notes on the lectern in their workshop. Find them, and their pages are added here.']
            for i,x in enumerate(ps):
                h=re.match(r'\*\*Hologram: (.+?)\.\*\* (.*)',x)
                if h: pat,key=H[h[1]]; pages.append({'type':'patchouli:multiblock','name':h[1][0].upper()+h[1][1:],'multiblock':{'pattern':pat,'mapping':key},'text':h[2]}); continue
                q=re.match(r'\*\*([^*:]+)\.\*\* (.*)',x)
                if q and i: pages.append(text(q[2],type='patchouli:text',title=q[1]))
                elif i==0: pages.append(text(x,type='patchouli:spotlight',item=it,**({'link_recipe':True} if rs else {})))
                else: pages.append(text(x,type='patchouli:text'))
            dump(B/f'entries/{cid}/{eid}.json',{'name':T,'icon':it,'category':ID+cid,'sortnum':s,'pages':pages+recipes(rs)})
    assert seen==set(E),set(E)-seen
    for i,k in enumerate(('overworld','nether','end')):                          # the notes themselves: hidden until you've found them
        pg=[{'type':'patchouli:text','title':L[f'notes.aof_industry.{k}.by'] if j==1 else '','text':L[f'notes.aof_industry.{k}.{j}'].replace('\n\n','$(br2)')} for j in (1,2,3)]
        for p in pg:
            if not p['title']: p.pop('title')
        dump(B/f'entries/discoveries/notes_{k}.json',{'name':L[f'notes.aof_industry.{k}.by'],'icon':ID+'workshop_notes','category':ID+'discoveries','sortnum':20+i,'advancement':ID+f'notes/{k}','pages':pg})
if __name__=='__main__': main()

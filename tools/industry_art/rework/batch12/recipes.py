"""Batch 12: recipes for everything new in the full pass, each shaped like the item it makes (owner's rule), with vanilla
and other mods' items where they make sense, decor cheap and mostly vanilla. Writes the recipe document and a picture
sheet of every grid. Proposal for the owner."""
import os
from PIL import Image, ImageDraw
V='/home/user/refs/mca/assets/minecraft/textures/'; T='/home/user/b1/v2/tex/'; A='/home/user/audit/industry-mod/res/assets/aof_industry/textures/'
ICON={'stick':V+'item/stick','iron':V+'item/iron_ingot','copper':V+'item/copper_ingot','gold':V+'item/gold_ingot','inug':V+'item/iron_nugget',
 'gnug':V+'item/gold_nugget','leather':V+'item/leather','string':V+'item/string','reddye':V+'item/red_dye','paper':V+'item/paper','ink':V+'item/ink_sac',
 'clock':V+'item/clock_00','spyglass':V+'item/spyglass','bucket':V+'item/bucket','shears':V+'item/shears','hoe':V+'item/iron_hoe','axe':V+'item/iron_axe',
 'pearl':V+'item/ender_pearl','clay':V+'item/clay_ball','snowball':V+'item/snowball','comparator':V+'item/comparator','hopper':V+'item/hopper',
 'slog':V+'block/stripped_oak_log','planks':V+'block/oak_planks','spruce':V+'block/spruce_planks','doak':V+'block/dark_oak_planks','glass':V+'block/glass',
 'torch':V+'block/torch','note':V+'block/note_block','barrel':V+'block/barrel_side','hay':V+'block/hay_block_side','piston':V+'block/piston_side',
 'cutter':V+'block/stonecutter_saw','obsidian':V+'block/obsidian','lamp':V+'block/redstone_lamp','deepslate':V+'block/deepslate','ironblock':V+'block/iron_block',
 'fence':V+'block/spruce_planks','lantern':V+'item/lantern','sstone':V+'block/smooth_stone','redstone':V+'item/redstone','blaze':V+'item/blaze_rod','glowstone':V+'item/glowstone_dust',
 'egear':T+'emberbrass_gear2','sgear':T+'steel_gear2','clockwork':T+'clockwork2','chain':T+'cinderite_chain','lens':T+'void_lens2','vshard':T+'voidstone_shard',
 'pouch':A+'item/parts_pouch','heartc':A+'block/echo_bloom','rshard':A+'item/resonance_shard','frame':A+'item/upgrade_frame','eingot':A+'item/emberbrass_ingot',
 'mingot':A+'item/moonsilver_ingot','sting':A+'item/steel_ingot','splate':A+'item/steel_plate','iplate':A+'item/iron_plate','eplate':A+'item/emberbrass_plate',
 'sawdust':T+'sawdust','pboard':T+'particle_board','shaft':T+'wood_shaft','fpipe':T+'fluid_pipe','bin':T+'bin_label','gun':T+'grapple_gun',
 'teacup_u':T+'teacup_unfired','metal':V+'item/iron_ingot','mblock':V+'block/iron_block','place':V+'block/snow',
 'bricks':V+'block/bricks','furnace':V+'block/furnace_front','sbricks':V+'block/stone_bricks','edust':A+'item/ember_dust','echarge':A+'item/ember_charge',
 'smelter':A+'block/hearth_smelter_front','press':A+'block/moonsilver_mechanical_press','dshard':V+'item/echo_shard',
 'leatherb':V+'item/leather','cauldron':V+'item/cauldron','pcopper':T+'mc_steel_plating'}
NAME={'stick':'Stick','iron':'Iron Ingot','copper':'Copper Ingot','gold':'Gold Ingot','inug':'Iron Nugget','gnug':'Gold Nugget','leather':'Leather',
 'string':'String','reddye':'Red Dye','paper':'Paper','ink':'Ink Sac','clock':'Clock','spyglass':'Spyglass','bucket':'Bucket','shears':'Shears',
 'hoe':'Iron Hoe','axe':'Iron Axe','pearl':'Ender Pearl','clay':'Clay Ball','snowball':'Snowball','comparator':'Redstone Comparator','hopper':'Hopper',
 'slog':'Stripped Log (any)','planks':'Planks (any)','spruce':'Spruce Planks','doak':'Dark Oak Planks','glass':'Glass','torch':'Torch','note':'Note Block',
 'barrel':'Barrel','hay':'Hay Bale','piston':'Piston','cutter':'Stonecutter','obsidian':'Obsidian','lamp':'Redstone Lamp','deepslate':'Cobbled Deepslate',
 'ironblock':'Iron Block','fence':'Spruce Fence','glowstone':'Glowstone Dust','egear':'Emberbrass Gear','sgear':'Steel Gear','clockwork':'Clockwork',
 'chain':'Cinderite Chain','lens':'Void Lens','vshard':'Voidstone Shard','pouch':'Parts Pouch','heartc':'Heart Crystal','rshard':'Resonance Shard',
 'frame':'Upgrade Frame','eingot':'Emberbrass Ingot','mingot':'Moonsilver Ingot','sting':'Steel Ingot','splate':'Steel Plate','iplate':'Iron Plate',
 'eplate':'Emberbrass Plate','sawdust':'Sawdust','pboard':'Particle Board','shaft':'Wooden Shaft','fpipe':'Copper Fluid Pipe','bin':'Bin (1 drawer)',
 'gun':'Grapple Gun','teacup_u':'Unfired Teacup','chest':'Chest','metal':'the metal\'s ingot','mblock':'the metal\'s block','place':'an item from that place','lantern':'Lantern','sstone':'Smooth Stone','redstone':'Redstone Dust','blaze':'Blaze Rod','bricks':'Bricks','furnace':'Furnace','sbricks':'Stone Bricks','edust':'Ember Dust',
 'echarge':'Ember Charge','cing':'Cinderite Ingot','cplate':'Cinderite Plate','cdust':'Crushed Cinderite','smelter':'previous tier','press':'previous tier',
 'tank':'previous tank','fiery':'Fiery Ingot (Twilight Forest)','guard':'Ender Guardian drop (Cataclysm)','dshard':'Echo Shard','cauldron':'Cauldron',
 'oldpipe':'the old pipe','vpipe':'Voidstone Item Pipe'}
# (group, result, count, rows, key letters -> item, note)
R=[
 ('Power','Wooden Shaft',8,['L','L'],{'L':'slog'},'Two stripped logs stacked, like a turned pole.'),
 ('Power','Iron Shaft',8,['I','I'],{'I':'iron'},''),
 ('Power','Gearbox',1,['PSP','SGS','PSP'],{'P':'planks','S':'shaft','G':'egear'},'A wooden box with a gear in the middle and a shaft on each side.'),
 ('Power','Flywheel',1,[' I ','IGI',' I '],{'I':'iron','G':'sgear'},'A wheel round a gear.'),
 ('Pipes','Copper Item Pipe',8,['CGC'],{'C':'copper','G':'glass'},'Makes 8 (owner, 31 Dec).'),
 ('Pipes','Copper Fluid Pipe',8,['CBC'],{'C':'copper','B':'bucket'},'Copper sealed with a bucket, making 8 (owner, 31 Dec).'),
 ('Storage','Bin (1 drawer)',1,['PPP','PCP','PPP'],{'P':'planks','C':'chest'},'Like other drawer mods: planks round a chest.'),
 ('Storage','Bin (2 drawers)',1,['PCP','PPP','PCP'],{'P':'planks','C':'chest'},'Two chests, one per drawer.'),
 ('Storage','Bin (4 drawers)',1,['CPC','PPP','CPC'],{'P':'planks','C':'chest'},'Four chests, one per drawer.'),
 ('Storage','Capacity Upgrade',1,[' M ','MFM',' M '],{'M':'metal','F':'frame'},'Iron x2, Emberbrass x4, Moonsilver x8, Cinderite x16, Voidstone x32 (shards).'),
 ('Storage','Void Upgrade',1,[' E ','EFE',' E '],{'E':'pearl','F':'frame'},'For a bin: once the bin is full, extra items of its kind are deleted instead of backing up a farm. Ender Pearls (owner, 31 Dec).'),
 ('Storage','Bin Controller',1,[' C ','IBI',' H '],{'C':'comparator','I':'iron','B':'bin','H':'hopper'},'A bin that reads counts (comparator) and takes items in (hopper).'),
 ('Storage','Compactor',1,[' P ','IBI',' I '],{'P':'piston','I':'iron','B':'bin'},'A bin with a piston pressing down.'),
 ('Machines','Sawmill',1,[' S ','PGP','P P'],{'S':'cutter','P':'planks','G':'egear'},'A bench with a saw on top and a gear to drive it.'),
 ('Machines','Pump',1,[' F ','GBG',' F '],{'F':'fpipe','G':'egear','B':'bucket'},'Pipe in, pipe out, a bucket between two gears.'),
 ('Machines','Harvester',1,['HHH','PGP','PSP'],{'H':'hoe','P':'iplate','G':'egear','S':'shaft'},'Three hoes make the reel.'),
 ('Machines','Tree Feller',1,['PXP','PGP','PSP'],{'X':'axe','P':'iplate','G':'egear','S':'shaft'},''),
 ('Machines','Rancher',1,['S B','PHP','PGP'],{'S':'shears','B':'bucket','H':'hay','P':'spruce','G':'egear'},'Shears and a bucket over a hay feeder.'),
 ('Machines','Sprinkler',1,[' E ','IBI',' F '],{'E':'eingot','I':'iplate','B':'bucket','F':'fpipe'},'A brass head on a tank, fed by a pipe.'),
 ('Machines','Steel Quarry Pillar',1,[' B ',' G ',' B '],{'B':'mblock','G':'sgear'},'Moonsilver, Cinderite and Voidstone pillars put their blocks round the pillar below them, so no pillar is wasted.'),
 ('Wood','Particle Board',2,['SS','SS'],{'S':'sawdust'},'Owner approved; 4 Particle Board make 2 planks.'),
 ('Wood','Pin Board',2,['PPP','PNP'],{'P':'pboard','N':'inug'},'Boards with an iron pin.'),
 ('Gear (anvil)',"Builder's Wand",1,['  M',' S ','S  '],{'M':'mingot','S':'stick'},'Made at the anvil: one Moonsilver Ingot on two sticks (owner).'),
 ('Gear (anvil)','Grapple Gun',1,['II ','IC ','  S'],{'I':'iron','C':'clockwork','S':'stick'},'Barrel, the clockwork reel, the grip. Voidstone gun: the gun inside 4 Voidstone Shards.'),
 ('Gear (anvil)','Grapple Rope',2,['SSS','SDS','SSS'],{'S':'string','D':'reddye'},'A coil of string with a red strand. Chain Line: 8 Cinderite Chain round a Grapple Rope.'),
 ('Gear (anvil)','Tool Belt',1,['LLL','L L','LIL'],{'L':'leather','I':'iron'},'Shaped like the belt, an iron buckle at the front. No Clockwork.'),
 ('Magic','Resonant Heart',1,['S S','SHS',' S '],{'S':'rshard','H':'heartc'},'Shaped like a heart.'),
 ('Decor','Metal Cutter',1,[' I ','SSS','I I'],{'I':'iron','S':'sstone'},'An iron blade over a stone bench on iron legs, no stonecutter. Grates, catwalks, railings and stairs come from metal blocks in the Metal Cutter.'),
 ('Decor','Framed Glass',8,['GGG','GMG','GGG'],{'G':'glass','M':'metal'},'Any of our or vanilla\'s metals.'),
 ('Decor','Lamp',2,[' N ','RGR',' N '],{'N':'inug','R':'redstone','G':'glowstone'},'Nuggets of the frame\'s metal, redstone and glowstone dust: cheaper than a Redstone Lamp, so it never loses to it.'),
 ('Decor','Resonant Slate',8,['DDD','DSD','DDD'],{'D':'deepslate','S':'rshard'},'Then every variant in the stonecutter.'),
 ('Decor','Telescope',1,['GYG',' S ','S S'],{'G':'gold','Y':'spyglass','S':'stick'},'A spyglass on a tripod.'),
 ('Decor','Wall Clock',1,[' P ','PCP',' P '],{'P':'doak','C':'clock'},'A clock in a wooden frame. No Clockwork, so decor never waits on a workshop find.'),
 ('Decor','Tool Rack',1,['PPP','N N'],{'P':'spruce','N':'inug'},'A board and two pegs.'),
 ('Decor','Rain Barrel',1,['B','C'],{'B':'barrel','C':'copper'},'A barrel with a copper tap.'),
 ('Decor','Music Box',1,[' G ','PNP'],{'G':'gnug','P':'doak','N':'note'},'A small wooden box round a note block, with a gold wind-up key on top. Music Cylinders are found, like music discs.'),
 ('Decor','Sky Lantern (small)',1,[' P ','PLP'],{'P':'paper','L':'lantern'},'Paper round a lantern. Medium: PPP over PLP. Large: PPP, P P, PLP. Dye any one in a crafting grid.'),
 ('Decor','Snow Globe',1,[' G ','GXG','WWW'],{'G':'glass','X':'place','W':'doak'},'Glass over an item from that place: snow, sand, netherrack, end stone, and so on.'),
 ('Decor','Kettle',1,[' I ','C C','CCC'],{'I':'iron','C':'copper'},'A copper pot with an iron handle.'),
 ('Decor','Unfired Teacup',2,['C C',' C '],{'C':'clay'},'Owner approved; fired in a furnace into Teacups.'),
 ('Decor','Mailbox',1,['PIP','P P',' F '],{'P':'spruce','I':'iron','F':'fence'},'A box with an iron door on a post.'),
 ('Fire','Emberforge',1,[' B ','IFI','BDB'],{'B':'bricks','I':'iplate','F':'furnace','D':'edust'},'Changed: chimney on top, iron hoops, the firebox. Was a copper-block boiler, which it no longer is.'),
 ('Fire','Ember Smelter',1,[' B ','BFB','BBB'],{'B':'bricks','F':'furnace'},'Changed: a round brick kiln round a furnace, like its new model. Distinct from the Alloy Crucible (cauldron inside).'),
 ('Fire','Blazing Charge',2,['CD'],{'C':'echarge','D':'cdust'},'Shapeless, like the Ember Charge.'),
 ('Tiers','Cinderite Ember Smelter',1,['PGP','DCD','PFP'],{'P':'cplate','G':'egear','D':'cdust','C':'smelter','F':'blaze'},'A Blaze Rod in place of the boss-made Fiery Ingot (owner, 31 Dec); Press: the same with a second gear in place of it.'),
 ('Tiers','Void-bound Ember Smelter',1,['PSP','SCS','PSP'],{'P':'cplate','S':'vshard','C':'smelter'},'No boss drop. The pack adds Gravitite on top. Void-bound Press the same.'),
 ('Tiers','Cinderite Tank',1,[' C ','CTC',' C '],{'C':'cing','T':'tank'},'Like the existing tank upgrades; Void-bound Tank uses Voidstone Shards.'),
 ('Tiers','Item Pipe upgrade',8,['PPP','PMP','PPP'],{'P':'oldpipe','M':'metal'},'Owner approved: 8 pipes round 1 metal; or right-click a placed pipe with the metal. Fluid Pipes the same.'),
 ('Decor','Letter',2,['PIR'],{'P':'paper','I':'ink','R':'reddye'},'Shapeless: paper, ink and red dye for the seal.'),
]
os.makedirs('/home/user/b1/b12',exist_ok=True)
cache={}
def icon(k):
    if k in cache: return cache[k]
    p=ICON.get(k)
    if k=='chest':
        e=Image.open(V+'entity/chest/normal.png').convert('RGBA'); c=Image.new('RGBA',(16,16))
        c.paste(e.crop((14,14,28,19)),(1,1)); c.paste(e.crop((14,33,28,43)),(1,6)); c.paste(e.crop((1,1,3,5)),(7,4))
        im=c.resize((32,32),Image.NEAREST); cache[k]=im; return im
    if p and os.path.exists(p+'.png'):
        im=Image.open(p+'.png').convert('RGBA'); im=im.crop((0,0,im.size[0],im.size[0])).resize((32,32),Image.NEAREST)
    else:
        im=Image.new('RGBA',(32,32),(222,206,170,255)); d=ImageDraw.Draw(im); w=[x for x in NAME.get(k,k).replace('(',' ').split() if x[0].isalpha() and x not in ('the','of','an','from')][:3]
        for i,x in enumerate(w): d.text((2,2+i*10),x[:5],fill=(60,40,20))
    cache[k]=im; return im
CW,CH=300,150; cols=5
W=Image.new('RGB',(CW*cols+10,((len(R)+cols-1)//cols)*CH+30),(198,198,198)); d=ImageDraw.Draw(W)
d.text((10,6),'Batch 12 recipes (proposal): every new item\'s crafting grid, shaped like what it makes.',fill=(0,0,0))
for i,(g,res,n,rows,key,note) in enumerate(R):
    x0=10+(i%cols)*CW; y0=26+(i//cols)*CH
    d.text((x0,y0),f'{res}' + (f' x{n}' if n>1 else ''),fill=(0,0,0))
    for r in range(3):
        for c in range(3):
            bx,by=x0+c*36,y0+16+r*36
            d.rectangle([bx,by,bx+34,by+34],fill=(139,139,139),outline=(55,55,55))
            ch=rows[r][c] if r<len(rows) and c<len(rows[r]) else ' '
            if ch!=' ': im=icon(key[ch]); W.paste(im,(bx+1,by+1),im)
    for j,(ch,k) in enumerate(key.items()): d.text((x0+118,y0+18+j*13),f'{ch}: {NAME.get(k,k)}',fill=(0,0,0))
W.save('/mnt/project-files/aof-previews/industry/rework/batch12_recipes.png')
md=['# Storage and Industry: recipes for the full pass (31 Dec 2026)','','> **Status:** PROPOSED to the owner. Every new item\'s grid, shaped like the item (owner\'s rule), using vanilla and other',
    '> mods where logical; decor cheap and mostly vanilla. Picture: aof-previews/industry/rework/batch12_recipes.png.','']
grp=None
for g,res,n,rows,key,note in R:
    if g!=grp: md+=['',f'## {g}','']; grp=g
    md.append(f'**{res}**' + (f' x{n}' if n>1 else '') + ': `' + ' / '.join(r.replace(' ','.') for r in rows) + '`, ' + ', '.join(f'{c} {NAME.get(k,k)}' for c,k in key.items()) + ('. ' + note if note else '.'))
    md.append('')
md+=['## Recipes the mod already has','',
 '- **Changed:** Conveyor Belt makes 6 (was 12, owner). Crusher and Sifter use Stone Bricks in place of Bricks, since they',
 '  no longer take heat. Emberforge and Ember Smelter as above, to match their new models.',
 '- **Deleted with their blocks:** Ember Engine, Sorting Station, Storage Bridge, Pickaxe Upgrade, Wisp Lantern.',
 '- **Kept as they are** (already shaped like their item): Alloy Crucible, Artificer\'s Anvil, Hammer, Wrench and Journal, Assembler,',
 '  Belt Post, Blueprints and Quill, Blueprint Table, Heat Pipe, Drive Belt, Ember Charge, tier upgrades for iron, Emberbrass',
 '  and Moonsilver, tanks, Gear and Wire Shapes, Hand Crank, Item Filter, Item Pipe, Mechanical Press, Mixing Vat, metal',
 '  nuggets and ingots, Moonsilver Spool, Parts Pouch, Quarry Controller and Pillar, Reclaimer, Resonance machines, Rune Pedestal',
 '  and Table, Core Link (was the Scrying Orb), Speed and Efficiency Upgrades, Upgrade Frame, Water Wheel.',
 '- **Pack ties** (Andesite Alloy, Seared Bricks, Ironwood, Brass, Cobalt, Source Gem, Gravitite and the rest of the cross-mod',
 '  map) are added by the pack\'s KubeJS on top of these, so the mod still works on its own.','']
md+=['## Made in machines (approved earlier)','','- Clockwork, Cinderite Chain and Void Lens: the Mechanical Press with the Clockwork, Chain and Lens Shapes.',
     '- Void Link pair, Void Pouch, Weather Ward, Core Link\'s Voidstone upgrade, top bin upgrades: the Rune Table.',
     '- Teacup: smelt an Unfired Teacup. Teas: the Kettle. Gear Fragments: decor in the Metal Cutter.',
     '- Music Cylinders and Old Cylinders: found only (workshops, loot, traders, brushing), like music discs.']
open('/home/user/adventure-of-fairytales/docs/superpowers/specs/2026-12-31-industry-recipes.md','w').write('\n'.join(md)+'\n')
print(len(R),'recipes')
CHG=['Copper Item Pipe','Copper Fluid Pipe','Void Upgrade','Tool Belt','Music Box','Mailbox','Sky Lantern (small)','Metal Cutter',"Builder's Wand",'Lamp','Wall Clock','Void-bound Ember Smelter']
RC=[r for r in R if r[1] in CHG]
W2=Image.new('RGB',(CW*4+10,((len(RC)+3)//4)*CH+30),(198,198,198)); d2=ImageDraw.Draw(W2)
d2.text((10,6),'Batch 12 recipes: the corrected ones.',fill=(0,0,0))
for i,(g,res,n,rows,key,note) in enumerate(RC):
    x0=10+(i%4)*CW; y0=26+(i//4)*CH
    d2.text((x0,y0),res+(f' x{n}' if n>1 else ''),fill=(0,0,0))
    for r in range(3):
        for c in range(3):
            bx,by=x0+c*36,y0+16+r*36
            d2.rectangle([bx,by,bx+34,by+34],fill=(139,139,139),outline=(55,55,55))
            ch=rows[r][c] if r<len(rows) and c<len(rows[r]) else ' '
            if ch!=' ': im=icon(key[ch]); W2.paste(im,(bx+1,by+1),im)
    for j,(ch,k) in enumerate(key.items()): d2.text((x0+118,y0+18+j*13),f'{ch}: {NAME.get(k,k)}',fill=(0,0,0))
W2.save('/mnt/project-files/aof-previews/industry/rework/batch12_recipes_fixes.png')
print(len(RC),'fixed')

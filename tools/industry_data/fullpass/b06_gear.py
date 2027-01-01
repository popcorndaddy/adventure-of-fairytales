"""Batch 6: gear made on the Artificer's Anvil (Builder's Wand, Grapple Guns, Tool Belt), ropes, and what the anvil takes."""
from lib import *
from PIL import Image
import colorsys
for i,n in (('builders_wand',"Builder's Wand"),('grapple_rope','Grapple Rope'),('tool_belt','Tool Belt')): item(i,'v2:'+i); name(i,n,'item')
held('builders_wand')
for g,n in (('grapple_gun','Grapple Gun'),('void_grapple_gun','Voidstone Grapple Gun')):
    tex('v2:'+g,g,'item'); tex('v2:'+g+'_loaded',g+'_loaded','item'); name(g,n,'item')
    # held like the crossbow it's modelled on: muzzle (top left in the icon) pointing ahead
    disp={'thirdperson_righthand':{'rotation':[0,90,-45],'translation':[0,2.5,1.5],'scale':[.85,.85,.85]},'thirdperson_lefthand':{'rotation':[0,-90,45],'translation':[0,2.5,1.5],'scale':[.85,.85,.85]},
          'firstperson_righthand':{'rotation':[0,90,-35],'translation':[1.1,3.6,.6],'scale':[.68,.68,.68]},'firstperson_lefthand':{'rotation':[0,-90,35],'translation':[1.1,3.6,.6],'scale':[.68,.68,.68]}}
    for s in ('','_loaded'): dump(A/f'models/item/{g}{s}.json',{'parent':'minecraft:item/generated','textures':{'layer0':ID+f'item/{g}{s}'},'display':disp,**({'overrides':[{'predicate':{'aof_industry:loaded':1},'model':ID+f'item/{g}_loaded'}]} if not s else {})})
# the Chain Line: the same coil in Cinderite Chain's colours
im=Image.open(texsrc('v2:grapple_rope')).convert('RGBA'); ramp=['160a0c','2e1416','45201f','5a2c26','6e3a2e','8a4a36','a86040','d08050']; em=['8a3a22','c85a2c','f0803a','ffc890']; px=im.load()
h=lambda x:tuple(int(x[i:i+2],16) for i in (0,2,4))
lum=[.3*r+.59*g+.11*b for r,g,b,a in im.getdata() if a]; lo,hi=min(lum),max(lum)
for y in range(im.height):
    for x in range(im.width):
        r,g,b,a=px[x,y]
        if not a: continue
        k=(.3*r+.59*g+.11*b-lo)/(hi-lo); red=r>110 and r>1.9*g
        px[x,y]=(*h(em[min(3,int(k*6))] if red else ramp[min(7,int(k*7.99))]),a)
im.save(A/'textures/item/chain_line.png'); flat('chain_line'); name('chain_line','Chain Line','item')
# the claw in flight: a spike ahead, four arms with hooked teeth, a brass collar the rope ties to
def bx(a,b,t):
    w,hh,d=(b[i]-a[i] for i in range(3)); u=lambda p,q:[2,3,2+max(1,min(14,p)),3+max(1,min(5,q))]
    return {'from':a,'to':b,'faces':{f:{'texture':t,'uv':u(*{'north':(w,hh),'south':(w,hh),'east':(d,hh),'west':(d,hh),'up':(w,d),'down':(w,d)}[f])} for f in ('north','south','east','west','up','down')}}
E=[bx([7.3,7.3,7.5],[8.7,8.7,13],'#m'),bx([7.6,7.6,13],[8.4,8.4,15.4],'#m'),bx([6.9,6.9,6],[9.1,9.1,7.5],'#b')]
for ax,s in ((0,1),(0,-1),(1,1),(1,-1)):
    def side(a,b,z0,z1,t):
        lo=[7.4,7.4,z0]; hi=[8.6,8.6,z1]; p,q=sorted((8+s*a,8+s*b)); lo[ax],hi[ax]=p,q; return bx(lo,hi,t)
    E+=[side(.7,3.9,11.2,12.3,'#m'),side(3.0,4.2,8.6,11.2,'#m'),side(3.7,4.9,7.4,8.9,'#m')]
for n,t in (('grapple_claw','steel'),('void_grapple_claw','voidstone')): dump(A/f'models/block/{n}.json',{'parent':'minecraft:block/block','textures':{'m':ID+f'block/quarry_band_{t}','b':ID+'block/rune_brass','particle':ID+f'block/quarry_band_{t}'},'elements':E})
# ---- recipes: the anvil's, and the ropes at the crafting table
def forge(n,pat,key): shaped(n,pat,key,type_=ID+'gear_forging',sub='gear_forging/')
forge('builders_wand',['..M','.S.','S..'],{'M':'#forge:ingots/moonsilver','S':'#forge:rods/wooden'})
forge('grapple_gun',['II.','IC.','..S'],{'I':'#forge:ingots/iron','C':'clockwork','S':'#forge:rods/wooden'})
forge('void_grapple_gun',['.V.','VGV','.V.'],{'V':'voidstone_shard','G':'grapple_gun'})
forge('tool_belt',['LLL','L.L','LIL'],{'L':'#forge:leather','I':'#forge:ingots/iron'})
shaped('grapple_rope',['SSS','SDS','SSS'],{'S':'#forge:string','D':'#forge:dyes/red'},n=2)
shaped('chain_line',['CCC','CRC','CCC'],{'C':'cinderite_chain','R':'grapple_rope'})
tag('aof_industry/items/parts','clockwork','cinderite_chain','void_lens','voidstone_shard')
dump(RES/'data/curios/tags/items/belt.json',{'replace':False,'values':[ID+'tool_belt']}); dump(D/'curios/slots/belt.json',{}); dump(D/'curios/entities/tool_belt.json',{'entities':['player'],'slots':['belt']})
dump(D/'tags/entity_types/grapple_never.json',{'replace':False,'values':['minecraft:wither','minecraft:ender_dragon','minecraft:warden','minecraft:elder_guardian','minecraft:shulker',{'id':'#forge:bosses','required':False}]})
langs({'item.aof_industry.builders_wand.size':'Size: %s x %s','item.aof_industry.builders_wand.tip':'Sneak and scroll to change the size','item.aof_industry.builders_wand.none':'You have no %s',
 'item.aof_industry.grapple_gun.tip':'Fires a Grapple Rope from your inventory and pulls you in','item.aof_industry.grapple_gun.void':'Also pulls mobs and items to you','item.aof_industry.grapple_gun.no_rope':'You need a Grapple Rope',
 'item.aof_industry.tool_belt.tip':'Holds 6 items. Worn or carried, its key opens a wheel of them','item.aof_industry.tool_belt.none':"You aren't wearing a Tool Belt",'key.aof_industry.tool_belt':'Open Tool Belt',
 'enchantment.aof_industry.reach':'Reach','enchantment.aof_industry.swift_reel':'Swift Reel','enchantment.aof_industry.reach.desc':'The Grapple Gun shoots 8 blocks further a level, up to the length of the rope','enchantment.aof_industry.swift_reel.desc':'The Grapple Gun pulls faster',
 'entity.aof_industry.grapple_hook':'Grapple','jei.aof_industry.gear_forging':'Anvil',
 'jei.aof_industry.info.builders_wand':'Places a square of blocks (3x3 to 9x9) from your inventory, Bins or a Rune Core. Sneak and scroll to change the size.',
 'jei.aof_industry.info.grapple_gun':'Fires Grapple Rope from your inventory and pulls you in. The Voidstone one pulls mobs and items too. If the line is cut, the rope stays where it was hooked.',
 'jei.aof_industry.info.grapple_rope':'The line a Grapple Gun fires. It comes back to you when you let go. The Chain Line is longer.',
 'jei.aof_industry.info.tool_belt':'Holds 6 items of any kind. Wear it in a belt slot or carry it: its key opens a wheel, and the item you pick swaps with the one in your hand.'})

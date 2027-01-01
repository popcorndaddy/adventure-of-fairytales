"""Batch 5: Void Links, the Void Pouch, and the parts the three rare shapes make (the shapes come in batch 8)."""
from lib import *
from PIL import Image
DYES=['white','orange','magenta','light_blue','yellow','lime','pink','gray','light_gray','cyan','purple','blue','brown','green','red','black']
d=load(ART/'v2/models/block/vlink2_lime_concrete.json'); t=tex('v2:void_link2','void_link')
dump(A/'models/block/void_link.json',{'parent':'minecraft:block/block','textures':{'v':t,'particle':t,'g':'minecraft:block/lime_concrete'},'elements':d['elements']})
for c in DYES: dump(A/f'models/block/void_link_{c}.json',{'parent':ID+'block/void_link','textures':{'g':f'minecraft:block/{c}_concrete'}})
SIDE={'up':{},'down':{'x':180},'north':{'x':90},'east':{'x':90,'y':90},'south':{'x':90,'y':180},'west':{'x':90,'y':270}}
state('void_link',{'variants':{f'color={c},facing={f}':{'model':ID+'block/void_link_'+c,**r} for c in DYES for f,r in SIDE.items()}})
# the icon: the pairing ring is its own layer, tinted with the pair's dye
im=Image.open(texsrc('v2:void_link_item')).convert('RGBA'); ring=Image.new('RGBA',im.size)
for x in range(4,12):
    for y in range(4,12):
        if x in (4,11) or y in (4,11): v=255 if x+y<15 else 190; ring.putpixel((x,y),(v,v,v,255)); im.putpixel((x,y),(0,0,0,0))
im.save(A/'textures/item/void_link.png'); ring.save(A/'textures/item/void_link_ring.png')
dump(A/'models/item/void_link.json',{'parent':'minecraft:item/generated','textures':{'layer0':ID+'item/void_link','layer1':ID+'item/void_link_ring'}})
name('void_link','Void Link')
item('void_pouch','v2:void_pouch'); name('void_pouch','Void Pouch','item')
for i,a,n in (('clockwork','clockwork2','Clockwork'),('cinderite_chain','cinderite_chain','Cinderite Chain'),('void_lens','void_lens2','Void Lens')): item(i,'v2:'+a); name(i,n,'item')
def ritual(n,centre,peds,res,out=None,k=1): dump(D/f'recipes/rune_ritual/{n}.json',{'type':ID+'rune_ritual','centre':ing(centre),'pedestals':[ing(p) for p in peds],'resonance':res,'result':{'item':full(out or n),**({'count':k} if k>1 else {})}})
ritual('void_link','void_lens',['voidstone_shard','voidstone_shard','minecraft:ender_pearl','runesteel_ingot'],8000,k=2)
ritual('void_pouch','parts_pouch',['voidstone_shard','voidstone_shard','minecraft:ender_pearl'],6000)
ritual('core_link_void','scrying_orb',['void_lens','voidstone_shard','minecraft:ender_eye','runesteel_ingot'],12000,'scrying_orb')
ritual('radiant_gem','polished_gem',['minecraft:echo_shard','resonance_block','voidstone_shard','resonance_block'],16000)
pick('void_link')
langs({'item.aof_industry.void_link.tip':'Clips onto a block or a pipe. What goes into one comes out of the other, in any dimension','item.aof_industry.void_link.pair':'Pair: %s ring',
 'message.aof_industry.void_link.alone':'Place the other Void Link of this pair','message.aof_industry.void_link.both':'Both Void Links of this pair are already placed',
 'message.aof_industry.void_link.linked':'%s is linked to %s, %s, %s','message.aof_industry.void_link.takes':'Taking from %s, sending to %s, %s, %s',
 'tooltip.aof_industry.pouch.void':'Holds parts, and picks up parts you walk over',
 'jei.aof_industry.info.void_pouch':'A Parts Pouch that also picks up parts you walk over.',
 'jei.aof_industry.info.void_link':"Made as a pair: what goes into one comes out of the other, items, liquids, heat and turning, across dimensions. Clips onto any block face or any pipe. Right-click one with an empty hand to make it take from the block it's on. A dye changes the pair's ring."})

import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/pin.py').read())
from base import *
from PIL import ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
W=Image.new('RGB',(1500,900),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,8),'Compactor: optional, joins the bin network, stores items packed, always gives ingots back. Spruce and oak, then beside the bins.',fill=(0,0,0))
for i,(w,yaw) in enumerate((('spruce',-30),('oak',35))):
    nm=compactor(w); s=Scene(ROOT,scale=15,size=(360,400),centre=(8,9,8),yaw=yaw,pitch=24); s.model(f'{V2}/block/{nm}.json',V2); W.paste(ao_image(s),(i*370,25))
s=Scene(ROOT,scale=7,size=(700,330),centre=(24,10,8),yaw=-25,pitch=18)
s.model(f'{V2}/block/'+model2(4,'spruce','iron',['minecraft:item/redstone','minecraft:item/coal','minecraft:item/bone','minecraft:item/string'])+'.json',V2)
s.model(f'{V2}/block/compactor_spruce.json',V2,move=shift(16,0,0))
s.model(f'{V2}/block/'+model2(2,'spruce','iron',['minecraft:item/iron_ingot','minecraft:item/gold_ingot'])+'.json',V2,move=shift(32,0,0))
W.paste(ao_image(s),(760,60))
d.text((10,440),'Pin Board: two boards joined on a wall. Picture stickers (Nether Star, Totem), shape stickers, Sticky Notes, a pinned sword and compass.',fill=(0,0,0))
s=Scene(ROOT,scale=22,size=(780,420),centre=(16,8,15),yaw=-12,pitch=6); s.model(f'{V2}/block/'+pinboard()+'.json',V2)
B=ao_image(s); W.paste(B,(0,460))
# the tooltip that shows when you look at a Sticky Note (vanilla tooltip colours)
tx,ty=560,520; lines=['Sticky Note','Mine entrance: 3 left','of the big oak, go down.']
tw=max(d.textlength(t) for t in lines)+16; th=14*len(lines)+10
d.rectangle((tx,ty,tx+tw,ty+th),fill=(16,0,16)); d.rectangle((tx+1,ty+1,tx+tw-1,ty+th-1),outline=(80,0,255)); d.rectangle((tx+2,ty+2,tx+tw-2,ty+th-2),outline=(40,0,127))
for k,t in enumerate(lines): d.text((tx+8,ty+6+14*k),t,fill=(255,255,85) if k==0 else (255,255,255))
d.line((tx-4,ty+th//2,365,632),fill=(60,60,60))
# item icons at 8x on inventory grey
d.text((800,440),'Items (8x): Sticker Base, Sticky Note, Nether Star sticker, star and heart stickers, Particle Board',fill=(0,0,0))
icons=[('sticker_base',None),('sticky_note_item',None),('st_nether_star',None),('st_star_cut',None),('st_heart_cut',None),('particle_board',None)]
for k,(n,_) in enumerate(icons):
    im=Image.open(f'{TX}/{n}.png').convert('RGBA')
    if n.startswith('st_star') or n.startswith('st_heart'): im=im.crop((0,0,9,9))
    sz=128 if im.size[0]<=16 else 144; im=im.resize((im.size[0]*8,im.size[1]*8),Image.NEAREST)
    x,y=800+(k%3)*230,470+(k//3)*200; d.rectangle((x-6,y-6,x+150,y+150),fill=(198,198,198)); W.paste(im,(x,y),im)
W.save('/mnt/project-files/aof-previews/industry/rework/batch3_compactor_pinboard_v1.png'); print('ok')

"""Compactor (replaces the Compacting Bin) and the Pin Board with stickers and Sticky Notes. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/bins2.py').read())
from PIL import Image
TX=f'{O}/tex'
def rampify(src,ramp,out):
    im=Image.open(src).convert('RGBA'); px=[c for c in im.getdata() if c[3]]
    cs=sorted(set(c[:3] for c in px),key=sum); n=len(cs)
    m={c:hx(ramp[min(7,round(i*7/max(1,n-1)))]) for i,c in enumerate(cs)}
    o=Image.new('RGBA',im.size,(0,0,0,0))
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            c=im.getpixel((x,y))
            if c[3]: o.putpixel((x,y),m[c[:3]])
    o.save(f'{TX}/{out}.png'); return o
def die_cut(src,out,pad=1):
    """A die-cut sticker: the picture with a cream border one pixel round its shape and a soft grey edge low right."""
    im=src if isinstance(src,Image.Image) else Image.open(src).convert('RGBA')
    W=im.size[0]+2*pad; o=Image.new('RGBA',(W,W),(0,0,0,0)); a=[[0]*W for _ in range(W)]
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            if im.getpixel((x,y))[3]: a[y+pad][x+pad]=1
    for y in range(W):
        for x in range(W):
            if any(0<=y+dy<W and 0<=x+dx<W and a[y+dy][x+dx] for dy in (-1,0,1) for dx in (-1,0,1)):
                low=not any(0<=y+1<W and 0<=x+1<W and a[yy][xx] for yy,xx in ((y+1,x),(y,x+1)) if yy<W and xx<W) and (y+1>=W or not a[y+1][x])
                o.putpixel((x,y),hx('c9c3b4') if (y+1<W and not any(a[y+1][max(0,x-1):x+2]) and any(a[y-1][max(0,x-1):x+2] if y>0 else [0])) else hx('f4f0e4'))
    o.paste(im,(pad,pad),im); o.save(f'{TX}/{out}.png'); return o
# ---- particle board: pressed sawdust and chips, hand-written tone grid (1 dark .. 7 light) ----
PB=['5a4026','76553a','91704c','a8875d','bb9b6e','cbae82','dcc298','ecd8b2']
S=Sheet('particle_board'); S.put(0,0,[
 "4544 5634 4545 4454","5435 4445 5344 5545","4456 5433 4456 4434","3445 4544 5442 3445",
 "4554 4365 4545 4456","5443 4454 4335 4544","4426 5445 5446 5343","5545 4433 4454 4455",
 "4344 5545 6544 3454","4565 4434 4453 4544","5443 2445 5445 4365","4455 4544 3445 5444",
 "5446 4354 4564 4435","4534 4445 4434 5544","4445 5634 4545 4454","5344 4445 5445 3445"],PB); S.save()
NOTE=['8a6a14','b08a1e','c9a22c','dcb93e','e8cc55','f2db6e','f8e78c','fff8cc']
S=Sheet('sticky_note'); S.put(0,0,[
 "3333 3333","5666 6665","6722 1276","6777 7776","6721 2276","6777 7776","6722 7765","5666 6543"],NOTE); S.put(8,0,[
 "3333 3333","5666 6665","6721 2276","6777 7776","6722 1276","6777 7776","6727 7765","5666 6543"],NOTE); S.save()
STAR=['6a4208','8f5a0c','b07612','d0961c','e8b430','f6cf4c','fde27a','fff3b8']
star=Sheet('st_star'); star.put(0,0,["...6...",'...5...',"6655644",".55444.","..443..",".43.32.","42...21"],STAR); star.save()
HEART=['4a0d12','6e1219','921a22','b4232c','cf3a3e','e45a58','f08a84','fbc2bc']
heart=Sheet('st_heart'); heart.put(0,0,[".66.54.","6775443","6754433","5544332",".44332.","..332..","...2..."],HEART); heart.save()
for n in ('st_star','st_heart'): die_cut(Image.open(f'{TX}/{n}.png').crop((0,0,7,7)),n+'_cut')
die_cut(V+'item/nether_star.png','st_nether_star'); die_cut(V+'item/totem_of_undying.png','st_totem')
# items: Sticker Base and Sticky Note start from vanilla paper, recoloured; picture sticker is the die-cut look
rampify(V+'item/paper.png',['8c8777','a6a190','bdb8a6','d1ccba','e0dccb','ece8da','f5f2e8','fffdf6'],'sticker_base')
rampify(V+'item/paper.png',NOTE,'sticky_note_item')
sb=Image.open(f'{TX}/sticker_base.png')
for (x,y,c) in ((12,3,'c9c3b4'),(13,4,'c9c3b4'),(12,4,'7fbf5a'),(4,11,'7fbf5a')): sb.putpixel((x,y),hx(c))   # peeled corner, slime dots
sb.save(f'{TX}/sticker_base.png')
# ---- Compactor: a wooden screw press in the bins' cabinet frame ----
def compactor(w):
    T={'p':f'minecraft:block/{w}_planks','lg':f'minecraft:block/stripped_{w}_log','bk':f'minecraft:block/{w}_log','bt':f'minecraft:block/{w}_log_top',
       'l':'v2:bin_label','i':'v2:ef_iron','a':'v2:pr_a','br':'v2:pr_brass','ib':'minecraft:block/iron_block','particle':f'minecraft:block/{w}_planks'}
    E=[box([0.5,1.5,0.5],[15.5,6,15.5],{f:F('#p',(0.5,10,15.5,14.5)) for f in ('north','south','east','west')})]
    for x,z in ((0,0),(14,0),(0,14),(14,14)):
        E.append(box([x,0,z],[x+2,16,z+2],{f:F('#bk',(0,0,2,16)) for f in ('north','south','east','west')}|{'up':F('#bt',(0,0,2,2)),'down':F('#bt',(0,0,2,2))}))
    E.append(box([0,0,0],[16,1.5,16],{f:F('#bk',(0,14.5,16,16)) for f in ('north','south','east','west')}))
    E.append(box([0,6,0],[16,7,16],{f:F('#lg',(0,0,16,1)) for f in ('north','south','east','west','down')}|{'up':F('#lg')}))
    E.append(box([6.5,2.6,0.2],[9.5,4.4,0.5],{'north':F('#l',(0,0,5,3))}))            # brass label on the base
    for z0,z1 in ((0,1.5),(14.5,16),(6.25,9.75)):                                       # top beams; the middle one holds the nut
        E.append(box([2,14.5,z0],[14,16,z1],{f:F('#lg',(0,0,12,1.5)) for f in ('north','south','up','down')}|{f:F('#lg',(0,0,z1-z0,1.5)) for f in ('east','west')}))
    E.append(box([5.5,13.75,5.5],[10.5,14.5,10.5],{f:F('#br',(0,0,5,0.75)) for f in ('north','south','east','west')}|{'down':F('#br',(0,0,5,5))}))  # brass nut
    E.append(box([7.25,10.25,7.25],[8.75,13.75,8.75],{f:F('#a',(11,0,12.5,3.5)) for f in ('north','south','east','west')}))                    # threaded screw
    E.append(box([3,12,7.5],[13,12.75,8.5],{f:F('#i',(0,2,10,2.75)) for f in ('north','south','up','down')}|{f:F('#i',(0,2,1,2.75)) for f in ('east','west')}))  # turning bar
    for x in (2.5,12.5): E.append(box([x,11.75,7.25],[x+1,13,8.75],{f:F('#br',(0,0,1,1.25)) for f in ('north','south','east','west','up','down')}))
    E.append(box([4,9.5,4],[12,10.25,12],{f:F('#br',(0,0,8,0.75)) for f in ('north','south','east','west')}|{'up':F('#br',(0,0,8,8)),'down':F('#br',(0,0,8,8))}))  # press plate
    E.append(box([5,7.75,5],[11,9.5,11],{f:F('#ib',(5,6,11,7.75)) for f in ('north','south','east','west')}|{'up':F('#ib',(5,5,11,11))}))  # packed bale under the plate
    E.append(box([3,7,3],[13,7.75,13],{f:F('#i',(0,0,10,0.75)) for f in ('north','south','east','west')}|{'up':F('#i',(3,3,13,13))}))      # iron bed
    for x in (2,13): E.append(box([x,7,7],[x+1,14.5,9],{f:F('#i',(10,2,11,7.5)) for f in ('north','south','east','west')}))               # iron side straps
    json.dump({"textures":T,"elements":E},open(f'{O}/models/block/compactor_{w}.json','w')); return f'compactor_{w}'
# ---- Pin Board: two boards joined on a wall, stickers, a note and pinned items ----
def pinboard():
    T={'f':'minecraft:block/stripped_spruce_log','pb':'v2:particle_board','n':'v2:sticky_note','s1':'v2:st_star_cut','s2':'v2:st_heart_cut',
       'ns':'v2:st_nether_star','tt':'v2:st_totem','sw':'minecraft:item/diamond_sword','cp':'minecraft:item/compass_16','pin':'v2:pr_brass','particle':'v2:particle_board'}
    E=[box([1.5,1.5,15],[30.5,14.5,16],{'north':F('#pb',(0,0,16,13))})]
    E[0]['faces']['north']=F('#pb',(0,1.5,16,14.5))
    E.append(box([16,1.5,15],[30.5,14.5,15.01],{'north':F('#pb',(1,1.5,15.5,14.5))}))
    for (x0,y0,x1,y1) in ((0,0,32,1.5),(0,14.5,32,16)):
        E.append(box([x0,y0,14],[x1,y1,16],{f:F('#f',(0,0,16,1.5)) for f in ('north','up','down')}|{f:F('#f',(0,0,2,1.5)) for f in ('east','west')}))
    for x0 in (0,30.5):
        E.append(box([x0,1.5,14],[x0+1.5,14.5,16],{'north':F('#f',(0,1.5,1.5,14.5),90),'east':F('#f',(0,0,2,13)),'west':F('#f',(0,0,2,13))}))
    def flat(t,x,y,s,z=14.9,rot=0):
        e=box([x,y,z],[x+s,y+s,z],{'north':F(t,(0,0,16,16))})
        if rot: e['rotation']={"origin":[x+s/2,y+s/2,z],"axis":"z","angle":rot}
        E.append(e)
    flat('#ns',3,8,5.5,rot=-12); flat('#tt',9.5,3,5); flat('#s1',3,2.5,3); flat('#s2',26.5,10.5,2.8,rot=15)
    E.append(box([17,6,14.85],[22,11,14.85],{'north':F('#n',(0,0,8,8))})); E[-1]['rotation']={"origin":[19.5,8.5,14.85],"axis":"z","angle":-8}
    E.append(box([23,2.5,14.85],[27,6.5,14.85],{'north':F('#n',(8,0,16,8))}))
    flat('#sw',9.5,8.5,5,z=14.7); flat('#cp',24,7,3.5,z=14.75)
    for (x,y) in ((12,11.2),(19.5,10.3),(25.75,8.75)):
        E.append(box([x-0.4,y-0.4,14.2],[x+0.4,y+0.4,14.9],{f:F('#pin',(1,0,2,1)) for f in ('north','east','west','up','down')}))
    json.dump({"textures":T,"elements":E},open(f'{O}/models/block/pinboard.json','w')); return 'pinboard'
print('pin ok')

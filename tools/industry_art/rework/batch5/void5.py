"""Batch 5 (Voidstone): ore on end stone (every face), shard, the Void Link pair, the Void Pouch, the Void-bound Ember
Smelter. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
VS="'ffc890']}"
SMSRC=open('/home/user/b1/sm.py').read().replace(VS,"'ffc890'],'voidstone':['0e0c18','1a1730','27234a','3a3668','54528f','7c7fb8','a8b4e6','a8eee6']}",1)
SM2=open('/home/user/b1/sm2.py').read().replace("exec(open('/home/user/b1/sm.py').read()","exec(SMSRC")
exec(open('/home/user/b1/sm3.py').read().replace("exec(open('/home/user/b1/sm2.py').read()","exec(SM2").replace("for t in TIERS: model3(t,False); model3(t,True)","model3('voidstone',False); model3('voidstone',True)"))
exec(open('/home/user/b1/gems4.py').read().replace("print('gems4 ok')",""))
# ---- ore: hand-drawn crystal clusters on end stone, a soft darker socket round each ----
ORE=["................","...6............","..57.......6....",".463......576...",".342.....4653...","..2......342....","................",
     "......5.6.......",".....4675.......","....36542.......",".....342........","...........6....",".6........577...","475......4652...",
     "342.......32....","................"]
base=Image.open(V+'block/end_stone.png').convert('RGBA'); o=base.copy(); pts=set()
for y,r in enumerate(ORE):
    for x,c in enumerate(r):
        if c!='.': o.putpixel((x,y),hx(VOID[min(7,int(c)+1)])); pts.add((x,y))
for (x,y) in list(pts):
    for dx,dy in ((1,0),(0,1),(1,1),(-1,0)):
        q=(x+dx,y+dy)
        if 0<=q[0]<16 and 0<=q[1]<16 and q not in pts:
            r_,g_,b_,a_=o.getpixel(q); o.putpixel(q,(int(r_*.74),int(g_*.70),int(b_*.78),a_))
for (x,y) in ((3,1),(11,2),(8,7),(11,11),(1,12)): o.putpixel((x,y),hx('a8eee6'))         # teal glints on the tips
o.save(f'{TX}/voidstone_ore.png')
rampify(V+'item/amethyst_shard.png',VOID,'voidstone_shard')
sh=Image.open(f'{TX}/voidstone_shard.png')
for (x,y) in ((7,4),(9,7)): sh.putpixel((x,y),hx('a8eee6'))
sh.save(f'{TX}/voidstone_shard.png')
rampify('/home/user/audit/industry-mod/res/assets/aof_industry/textures/item/parts_pouch.png',VOID,'void_pouch')
vp=Image.open(f'{TX}/void_pouch.png')
for (x,y) in ((7,9),(8,9),(8,10)): vp.putpixel((x,y),hx('a8eee6'))
vp.save(f'{TX}/void_pouch.png')
# ---- Void Link: a Voidstone frame round a recessed starry void, with a dyed pairing gem in each top corner ----
VL=["7666 6666 6666 6665","6544 4444 4444 4432"]+["64.. .... .... ..32"]*12+["5433 3333 3333 3321"]
S=Sheet('void_link'); S.put(0,0,VL,VOID)
for x0,seg in ((0,'4322'),(4,'2222'),(8,'2222'),(12,'2210')): S.put(x0,15,[seg],VOID)
for x0,seg in ((0,'4322'),(4,'2222'),(8,'2222'),(12,'2210')): S.put(x0,15,[seg],VOID)
S.put(2,2,["0000 0000 0000","0111 1111 1110","0122 2222 2210","0123 3333 3210","0123 4444 3210","0123 4554 3210",
           "0123 4554 3210","0123 4444 3210","0123 3333 3210","0122 2222 2210","0111 1111 1110","0000 0000 0000"],VOID)
for (x,y,c) in ((4,5,'a8eee6'),(11,4,'dff6f2'),(10,10,'a8eee6'),(5,11,'7c7fb8'),(8,7,'efe4ff'),(7,8,'a8b4e6')): S.im.putpixel((x,y),hx(c))
S.save()
def void_link(gem):
    T={'f':'v2:void_link','g':'minecraft:block/'+gem,'particle':'v2:void_link'}
    E=[{'from':[1,1,1],'to':[15,15,15],'faces':{f:F('#f',(1,1,15,15)) for f in ('north','south','east','west','up','down')}}]
    for x in (0,14):
        for y in (0,14):
            for z in (0,14):
                E.append({'from':[x,y,z],'to':[x+2,y+2,z+2],'faces':{f:F('#f',(0,0,2,2)) for f in ('north','south','east','west','up','down')}})
    for x,z in ((0.5,0.5),(13.5,13.5)):
        E.append({'from':[x,16,z],'to':[x+2,16.6,z+2],'faces':{f:F('#g',(0,0,2,2)) for f in ('north','south','east','west','up','down')}})
    json.dump({'textures':T,'elements':E},open(f'{O}/models/block/void_link_{gem}.json','w'))
void_link('lime_concrete'); void_link('magenta_concrete')
json.dump({'textures':{'a':'v2:voidstone_ore','b':'minecraft:block/end_stone'},'elements':[{'from':[0,0,0],'to':[16,16,16],'faces':{f:{'texture':'#a','uv':[0,0,16,16]} for f in ('north','south','east','west','up','down')}}]},open(f'{O}/models/block/voidstone_ore.json','w'))
json.dump({'textures':{'a':'minecraft:block/end_stone'},'elements':[{'from':[0,0,0],'to':[16,16,16],'faces':{f:{'texture':'#a','uv':[0,0,16,16]} for f in ('north','south','east','west','up','down')}}]},open(f'{O}/models/block/endc.json','w'))
print('void5 ok')

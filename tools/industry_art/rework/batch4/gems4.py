"""Batch 4b: Heart Crystal, Resonant Heart, the four gems, Core Link (and its every-dimension upgrade), blank and Kindling
sigils. Gems start from vanilla shapes, recoloured; the rest are hand-drawn tone grids. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/core4.py').read().replace("print('core4 ok')",""))
HC=['1c2a4e','27407a','325aa0','4a7cc4','6e9ede','9cc0f0','c8e0fa','f4fbff']                 # Heart Crystal: pale echo blue
GR2={'rough':['2a1a46','3a2560','5e3f98','7451b8','8a63cf','a07ee0','c4a8f4','f4eeff'],
     'cut':['102a46','173a5e','2a6496','3a7db4','4c95cf','6aafe4','a8d6fa','f2fbff'],
     'polished':['4e3410','6e4a16','a97c28','c49634','ddb045','ecc65c','f8e08e','fffbea'],
     'radiant':['6c7ca4','8e9ec4','a5b5d6','bccce8','d4e0f4','e8f0fc','f4f8ff','ffffff']}
rampify(V+'item/raw_copper.png',GR2['rough'],'gem_rough')
rampify(V+'item/diamond.png',GR2['cut'],'gem_cut')
rampify('/home/user/audit/industry-mod/res/assets/aof_industry/textures/item/polished_gem.png',GR2['polished'],'gem_polished')
rd=rampify('/home/user/audit/industry-mod/res/assets/aof_industry/textures/item/radiant_gem.png',GR2['radiant'],'gem_radiant')

rd.save(f'{TX}/gem_radiant.png')
rg=Image.open(f'{TX}/gem_rough.png')                                                             # Rough: two crystal glints break the lump
for (x,y,c) in ((6,5,7),(7,5,6),(6,6,6),(10,8,7),(10,9,6)): rg.putpixel((x,y),hx(GR2['rough'][c]))
rg.save(f'{TX}/gem_rough.png')
S=Sheet('resonant_heart'); S.put(0,1,[
 "...0000..0000...","..067760067650..",".06777650676540.",".07776655665430.",".06765556554320.",
 ".05655455543320.","..054544443220..","...0443433210...","....04332210....",".....032210.....",
 "......0210......",".......00......."],HC); S.save()
S=Sheet('hcrys'); rows=["66554432","65544321","65543321","55443221","56433221","54433211","54432211","44332110"]
S.put(0,0,rows+rows,HC); S.put(8,0,["7766","7665","6654","5543"],HC); S.put(1,3,["7"],HC); S.put(2,11,["7"],HC); S.save()
ORB=['140c24','2a1a4a','3d2670','4b2f86','6a45b4','9b78e0','c3a6f5','efe4ff']
VOID=['0e0c18','1a1730','27234a','3a3668','54528f','7c7fb8','a8b4e6','dff6f2']
orb=["................",".....000000.....","...0067766500...","..067776654430..","..077665544320..",
     ".06776554433210.",".06765544332210.",".06655443322110.",".05554433221110.","..054433221100..",
     "...0043221100...",".....000000....."]
stand=[".....356653.....","....24566542....","...1233333321...","....11111111...."]
for nm,R in (('core_link',ORB),('core_link_void',VOID)):
    S=Sheet(nm); S.put(0,0,orb,R); S.put(0,12,stand,BR); S.put(4,3,["7"],R)
    if nm=='core_link_void':
        for (x,y) in ((6,6),(10,4),(9,8),(5,9)): S.im.putpixel((x,y),hx('a8eee6'))
    else: S.put(7,6,["6"],R)
    S.save()
plate=["................","....00000000....","...0666666650...","..066555555430..",".06552222224430.",
       ".06523333333430.",".06523333333430.",".06523333333430.",".06523333333430.",".06523333333430.",
       ".06523333333430.",".05523333333430.",".05444444444430.","..054333333320..","...0433333220...","....00000000...."]
FL=['3e160c','5a2212','963e20','c86834','dc8a46','eeb070','f8d08a','fff2c8']
RIV=lambda S:[S.put(x,y,['7','3'],RSt) for (x,y) in ((4,2),(11,2),(2,7),(13,7))]
S=Sheet('blank_sigil'); S.put(0,0,plate,RSt); RIV(S); S.save()
S=Sheet('kindling_sigil'); S.put(0,0,plate,RSt); RIV(S); S.put(4,5,["...5....","...65...","..5675..",".567765.",".467764.",".356653.","..3443.."],FL); S.save()
# Heart Crystal block: the old cluster shape, re-textured; plus a small rune-stone foot so it sits in its pocket
hm=json.load(open('/home/user/audit/industry-mod/res/assets/aof_industry/models/block/echo_bloom.json'))
hm['textures']={'e':'v2:hcrys','particle':'v2:hcrys'}
json.dump(hm,open(f'{O}/models/block/heart_crystal.json','w'))
print('gems4 ok')

"""Batch 4c: Rune Table with its four Rune Pedestals, and the Quarry (controller and the four pillar tiers: Steel, Moonsilver,
Cinderite, Voidstone). Same rune stone, brass and glyph panels as the approved Core. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/core4.py').read().replace("print('core4 ok')",""))
TIERS={'steel':IRON,'moonsilver':['2c3260','363d70','404880','525e98','6475ad','7f93cc','a9bde8','dfe8ff'],'cinderite':['0e0607','160a0c','2e1416','45201f','8a3a22','c85a2c','f0803a','ffc890'],'voidstone':METAL['voidstone']}
for t,R in TIERS.items():
    S=Sheet('tband_'+t)
    S.put(0,0,["7777 7777 7777 7776","5575 5555 5555 7554","3313 3333 3333 1332"],R)
    S.put(0,3,["76","65","65","54","54","54","43","43","43","32","32","32","21"],R)
    S.put(2,3,["7777 7777 7777 76","6666 6666 6666 65","5555 5555 5555 54","4444 4444 4444 43","3333 3333 3333 32"],R)
    S.save()
# Rune Table top: Runesteel rim, rune stone field, a glyph circle where the centre item lies (dim; lit during a ritual)
for nm,G in (('rtable_top',DIM),('rtable_top_lit',LIT)):
    S=Sheet(nm)
    S.put(0,0,["7666 6666 6666 6665","6544 4444 4444 4432"],RSt)
    for y in range(2,14): S.put(0,y,["65"],RSt); S.put(14,y,["32"],RSt)
    S.put(0,14,["5433 3333 3333 3321","4222 2222 2222 2210"],RSt)
    S.put(2,2,["4343 3434 3343","3433 4343 4334","4334 3343 3433","3443 4334 3343","4334 3433 4334","3343 4343 3433",
               "4433 3434 3343","3343 4334 3434","4334 3343 4334","3433 4434 3343","4343 3343 4334","3334 4333 3433"],RS)
    S.put(4,4,["..5665..",".5....5.","5..66..5","6.6776.6","6.6776.6","5..66..5",".5....5.","..5665.."],G)
    S.save()
# Quarry Controller front: a brass rune dial with marks and a needle round a violet centre
for nm,G in (('qctrl',DIM),('qctrl_lit',LIT)):
    S=Sheet(nm)
    S.put(0,0,["6666 6666 6666 6665","6555 5555 5555 5543"],RS)
    for y in range(2,14): S.put(0,y,["65"],RS); S.put(14,y,["32"],RS)
    S.put(0,14,["5433 3333 3333 3321","4222 2222 2222 2211"],RS)
    S.put(2,2,["2222 2222 2222","2333 3333 3332","2333 3333 3332","2333 3333 3332","2333 3333 3332","2333 3333 3332",
               "2333 3333 3332","2333 3333 3332","2333 3333 3332","2333 3333 3332","2333 3333 3332","2222 2222 2222"],RS)
    S.put(3,3,["...6776...","..5....5..",".5......5.","6........6","7........7","7........7","6........6",".5......5.","..4....4..","...4334..."],BR)
    S.put(7,3,["7"],BR); S.put(3,7,["7"],BR); S.put(12,7,["7"],BR); S.put(7,12,["5"],BR)
    S.put(6,6,[".55.","5775","5775",".55."],G)
    S.put(9,5,["7"],BR); S.put(10,4,["6"],BR)                                                                   # needle
    S.save()
T2=dict(T,tt='v2:rtable_top',ttl='v2:rtable_top_lit',qc='v2:qctrl',qcl='v2:qctrl_lit',g='v2:gem_rough')
for t in TIERS: T2['m_'+t]='v2:tband_'+t
def bxm(E,lo,hi,key):                                   # a metal part using one of the tier band sheets
    e=bx(E,lo,hi,'b')
    for f,v in e['faces'].items():
        v['texture']='#'+key
        if f not in ('up','down') and hi[1]-lo[1]<=1.01: v['uv']=[0,1,v['uv'][2]-v['uv'][0],2]
    return e
def rune_table(lit):
    E=[]
    bx(E,(1,0,1),(15,2,15),'rs'); bx(E,(2,2,2),(14,2.6,14),'b')
    d=bx(E,(3,2.6,3),(13,10,13),'rs')
    for f in ('north','south','east','west'): d['faces'][f]=F('#'+('cl' if lit else 'c'),(0,0,11,7.5))
    for x,z in ((2,2),(12,2),(2,12),(12,12)): bx(E,(x,2.6,z),(x+2,10,z+2),'rs'); bx(E,(x-0.25,5.5,z-0.25),(x+2.25,6.4,z+2.25),'b')
    bx(E,(1.5,10,1.5),(14.5,10.6,14.5),'b')
    t=bx(E,(0.5,10.6,0.5),(15.5,13,15.5),'rs'); t['faces']['up']=F('#'+('ttl' if lit else 'tt'),(0,0,16,16))
    for x,z in ((0.2,0.2),(14.3,0.2),(0.2,14.3),(14.3,14.3)): bx(E,(x,10.4,z),(x+1.5,13.2,z+1.5),'b')     # brass corner caps
    json.dump({"textures":T2,"elements":E},open(f'{O}/models/block/rtable{"_lit" if lit else ""}.json','w'))
def pedestal():
    E=[]; bx(E,(3,0,3),(13,2,13),'rs'); bx(E,(3.5,2,3.5),(12.5,2.5,12.5),'b')
    d=bx(E,(5,2.5,5),(11,11,11),'rs')
    for f in ('north','south','east','west'): d['faces'][f]=F('#c',(8,8,14,16))
    bx(E,(4.6,7,4.6),(11.4,7.8,11.4),'b'); c=bx(E,(4,11,4),(12,12.5,12),'rs'); c['faces']['up']=F('#tt',(0,0,16,16))
    for x0,z0,x1,z1 in ((4,4,12,4.5),(4,11.5,12,12),(4,4.5,4.5,11.5),(11.5,4.5,12,11.5)): bx(E,(x0,12.5,z0),(x1,12.9,z1),'b')
    json.dump({"textures":T2,"elements":E},open(f'{O}/models/block/rpedestal.json','w'))
def pillar(t,lit):
    E=[]; k='m_'+t
    bx(E,(2,0,2),(14,2.5,14),'rs'); bx(E,(3,2.5,3),(13,3.2,13),'rs')
    d=bx(E,(4.5,3.2,4.5),(11.5,13,11.5),'rs')
    for f in ('north','south','east','west'): d['faces'][f]=F('#'+('cl' if lit else 'c'),(8,8,16,16))
    for y in (5,10.5): bxm(E,(4,y,4),(12,y+1,12),k)
    c=bx(E,(3.5,13,3.5),(12.5,14.5,12.5),'rs'); c['faces']['up']=F('#tt',(0,0,16,16))
    for x,z in ((4,4),(11,4),(4,11),(11,11)): bxm(E,(x,14.5,z),(x+1,17,z+1),k)
    json.dump({"textures":T2,"elements":E},open(f'{O}/models/block/qpillar_{t}{"_lit" if lit else ""}.json','w'))
def controller(lit):
    E=[]; bx(E,(0,0,0),(16,2,16),'rs')
    c=bx(E,(1,2,1),(15,14,15),'rs')
    for f in ('north','south','east','west'): c['faces'][f]=F('#'+('qcl' if lit else 'qc'),(0,0,16,16))
    for x,z in ((0.5,0.5),(13.5,0.5),(0.5,13.5),(13.5,13.5)): bx(E,(x,2,z),(x+2,14,z+2),'b')
    c=bx(E,(0,14,0),(16,16,16),'rs'); c['faces']['up']=F('#'+('ttl' if lit else 'tt'),(0,0,16,16))
    json.dump({"textures":T2,"elements":E},open(f'{O}/models/block/qctrl{"_lit" if lit else ""}.json','w'))
for lit in (False,True): rune_table(lit); controller(lit)
pedestal()
for t in TIERS:
    for lit in (False,True): pillar(t,lit)
crystal('qp_crys',0.45)
print('rq4 ok')

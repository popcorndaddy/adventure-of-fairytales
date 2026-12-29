"""Sawmill and Pump, new turning machines in the Emberforge / Press family. Shaft on the back. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/ef.py').read().split("# --- iron parts sheet ---")[0])
_p=Sheet.put
Sheet.put=lambda self,x,y,rows,ramp:_p(self,x,y,[r.replace(' ','') for r in rows],ramp)
# saw blade, hand drawn: iron disc, a bright worn ring, a brass hub, teeth round the rim
S=Sheet('saw_blade')
S.put(3,3,['..6.66.6..', '.66555566.', '6654444566', '.54433445.', '6543..3456', '6543..3446', '.54433445.', '6654444566', '.65555556.', '..6.66.6..'],IRON)
S.put(7,7,["65","42"],EMB)                                   # brass hub with the arbor bolt
blade=S.save()
SB=Sheet('saw_bench')
SB.put(0,0,["6666 6666 6666 6665","5555 5555 5555 5554","5444 4444 4444 4443","3222 2222 2222 2221"],EMB)  # brass edge band 16x4 on the table
sb=SB.save()
T={'i':'v2:ef_iron','g':'v2:ef_bearing','a':'v2:pr_a','br':'v2:pr_brass','sb':'minecraft:block/stone_bricks','pa':'minecraft:block/polished_andesite',
   'pl':'minecraft:block/spruce_planks','w':'minecraft:block/stripped_spruce_log','bl':blade,'band':sb,'d':'v2:ef_drum','t':'v2:ef_top','fp':'v2:fluid_pipe',"particle":'minecraft:block/spruce_planks'}
def base(E):
    E.append(box([0,0,0],[16,2,16],{f:F('#sb') for f in ALL}))
def bearing(E):
    r=F('#g',(6,0,7,6)); E.append(box([5,5,16],[11,11,16.5],{'south':F('#g',(0,0,6,6)),'up':r,'down':r,'east':r,'west':r}))
# ---- Sawmill ----
E=[]; base(E)
for x,z in ((1,1),(13,1),(1,13),(13,13)): E.append(box([x,2,z],[x+2,10,z+2],{f:F('#a',(8,0,10,8)) for f in ('north','south','east','west')}))
E.append(box([4,2,12],[12,10,16],{'south':F('#a',(0,0,8,8)),'east':F('#a',(8,0,11,8)),'west':F('#a',(8,0,11,8)),'north':F('#a',(0,0,8,8))}))  # gear housing under the table
E.append(box([0,10,0],[16,12,16],{'up':F('#pl'),**{f:F('#band',(0,0,16,2)) for f in ('north','south','east','west')},'down':F('#pl')}))
E.append(box([7,12,1],[9,12.1,15],{'up':F('#i',(0,2,2,7)),**{f:F('#i',(0,2,1,3)) for f in ('north','south','east','west')}}))       # iron slot plate
E.append(box([7.9,7,3],[8.1,17,13],{'east':F('#bl',(3,3,13,13)),'west':F('#bl',(3,3,13,13))}))                                         # the blade (spun by the renderer)
E.append(box([2,12,6],[3,13.5,10],{'north':F('#a',(11,0,13,2)),'south':F('#a',(11,0,13,2)),'east':F('#a',(11,0,13,2)),'west':F('#a',(11,0,13,2)),'up':F('#a',(11,0,12,4))}))  # fence guide
bearing(E)
json.dump({"textures":T,"elements":E},open(f'{O}/models/block/sawmill.json','w'))
# ---- Pump ----
E=[]; base(E)
E.append(box([1,2,1],[15,4,15],{**{f:F('#pa',(1,12,15,14)) for f in ('north','south','east','west')},'up':F('#pa',(1,1,15,15))}))
SBr=F('#br',(0,6,15,7)); STp=F('#br',(0,7,15,7.5))
for lo,hi in (([0.5,3,0.5],[15.5,4,1]),([0.5,3,15],[15.5,4,15.5]),([0.5,3,1],[1,4,15]),([15,3,1],[15.5,4,15])):
    E.append(box(lo,hi,{f:SBr for f in ('north','south','east','west')}|{'up':STp,'down':STp}))
D=lambda w,u0=0:F('#d',(u0,0,u0+w,6))
E.append(box([3,4,4],[13,10,12],{'north':D(10,3),'south':D(10,3),'east':D(8,4),'west':D(8,4)}))
E.append(box([4,4,3],[12,10,13],{'north':D(8,4),'south':D(8,4),'east':D(2,0),'west':D(2,14)}))
E.append(box([3.5,10,3.5],[12.5,11,12.5],{'up':F('#t',(1,1,15,15)),**{f:F('#i',(0,0,9,1)) for f in ('north','south','east','west')}}))
E.append(box([7,11,7],[9,15,9],{f:F('#a',(11,0,13,4)) for f in ('north','south','east','west')}))                       # plunger rod
E.append(box([5,15,7],[11,16,9],{'up':F('#i',(0,0,6,2)),**{f:F('#i',(0,0,6,1)) for f in ('north','south')},**{f:F('#i',(0,0,2,1)) for f in ('east','west')}}))  # crosshead
for x in (5,10): E.append(box([x,11,7.5],[x+1,15,8.5],{f:F('#a',(11,0,12,4)) for f in ('north','south','east','west')}))  # guide rods
# outlet on the front and inlet on the left, both with the Fluid Pipe's flanges
tube=lambda lo,hi,u:box(lo,hi,{f:F('#fp',(0,0,u,6)) for f in ('north','south','east','west','up','down')})
E.append(tube([5,5,1],[11,11,3],2)); E.append(box([4,4,0],[12,12,1],{'north':F('#fp',(0,6,8,14)),**{f:F('#fp',(8,6,9,14)) for f in ('east','west','up','down')}}))
E.append(tube([1,5,5],[3,11,11],2)); E.append(box([0,4,4],[1,12,12],{'west':F('#fp',(0,6,8,14)),**{f:F('#fp',(8,6,9,14)) for f in ('north','south','up','down')}}))
E.append(box([4,4,12],[12,12,16],{'south':F('#a',(0,0,8,8)),'east':F('#a',(8,0,11,8)),'west':F('#a',(8,0,11,8)),'up':F('#a',(0,8,8,11))}))  # drive housing behind the barrel
bearing(E)
json.dump({"textures":T,"elements":E},open(f'{O}/models/block/pump.json','w'))
print('sawmill and pump ok')

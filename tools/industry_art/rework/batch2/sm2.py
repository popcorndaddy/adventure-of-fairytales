"""Ember Smelter v2: a real smelting kiln. Firebox with an iron furnace mouth below, a stepped brick kiln above with a glow
slot, an iron ore hopper on top, a chimney, a Heat Pipe port, and the tier metal on posts and a band. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/sm.py').read().replace("print('smelter ok')",""))   # sheets: mouths, trims; and ef/pr palettes
S=Sheet('sm2_parts')
S.put(0,0,["5666 6665","4555 5554","4544 4454","4433 3354","3222 2243","2111 1132"],IRON)   # hopper side 8x6 (tapers in the model)
S.put(0,6,["5666 665","6211 114","6100 004","6100 004","6100 004","6100 004","4333 332"],IRON) # hopper mouth 7x7: lit rim, shadowed throat
S.put(8,0,["4554","4774","3663","2332"],GLOW)                                                 # glow slot 4x4 (lit)
S.put(8,4,["1221","2332","1221","1111"],SOOT)                                                 # glow slot unlit
S.put(12,0,["565","4.3","432"],IRON); S.im.putpixel((13,1),hx(SOOT[0]))                    # heat pipe port 3x3
S.put(12,3,["54","43"],IRON)
parts=S.save()
def model(t,lit):
    T={'k':'v2:ef_brick','sb':'minecraft:block/stone_bricks','tr':'v2:sm_trim_'+t,'m':'v2:sm_mouth'+('_on' if lit else ''),
       's':'v2:ef_iron','p':parts,"particle":'v2:ef_brick'}
    K=lambda u0,v0,w,h:F('#k',(u0,v0,u0+w,v0+h))
    E=[box([0,0,0],[16,2,16],{f:F('#sb') for f in ALL})]
    E.append(box([1,2,1],[15,9,15],{f:K(1,7,14,7) for f in ('north','south','east','west')}))            # firebox
    E.append(box([3,2,0.5],[13,9,1],{'north':F('#m',(0,3,10,10)),'up':F('#s',(0,0,10,0.5)),'east':F('#s',(10,2,10.5,9)),'west':F('#s',(10,2,10.5,9))}))  # furnace mouth
    for x,z in ((0,0),(14,0),(14,14),(0,14)):
        E.append(box([x,2,z],[x+2,9,z+2],{f:F('#tr',(0,0,2,7)) for f in ('north','south','east','west')}))
    E.append(box([0.5,9,0.5],[15.5,10,15.5],{**{f:F('#tr',(0,12,15,13)) for f in ('north','south','east','west')},'up':K(0,0,15,15),'down':K(0,0,15,15)}))  # tier band
    E.append(box([2,10,2],[14,13,14],{f:K(2,3,12,3) for f in ('north','south','east','west')}|{'up':K(2,2,12,12)}))       # kiln, first step
    E.append(box([3.5,13,3.5],[12.5,14.5,12.5],{f:K(3,1,9,1.5) for f in ('north','south','east','west')}|{'up':K(3,3,9,9)}))  # kiln, second step
    sl=F('#p',(8,0,12,4) if lit else (8,4,12,8))
    E.append(box([6,10.5,1.5],[10,12.5,2],{'north':sl,'up':F('#s',(0,0,4,0.5)),'east':F('#s',(0,0,0.5,2)),'west':F('#s',(0,0,0.5,2))}))  # glow slot
    # ore hopper: an iron funnel, wider at the top
    E.append(box([5.5,14.5,5.5],[10.5,15.5,10.5],{f:F('#p',(1,3,6,4)) for f in ('north','south','east','west')}))
    E.append(box([4.5,15.5,4.5],[11.5,17,11.5],{f:F('#p',(0,0,7,1.5)) for f in ('north','south','east','west')}|{'up':F('#p',(0,6,7,13))}))
    # chimney at the back corner, with a cap
    E.append(box([11,14.5,11],[14,21,14],{f:F('#s',(0,11,3,16)) for f in ('north','south','east','west')}))
    E.append(box([10.5,21,10.5],[14.5,22,14.5],{f:F('#s',(3,11,7,12)) for f in ('north','south','east','west')}|{'up':F('#s',(3,12,7,15))}))
    # Heat Pipe port on the right side
    E.append(box([15,4,6.5],[16,7,9.5],{'east':F('#p',(12,0,15,3)),**{f:F('#p',(12,3,14,4)) for f in ('north','south','up','down')}}))
    json.dump({"textures":T,"elements":E},open(f'{O}/models/block/smelter2_{t}{"_on" if lit else ""}.json','w'))
for t in TIERS: model(t,False); model(t,True)
print('smelter v2 ok')

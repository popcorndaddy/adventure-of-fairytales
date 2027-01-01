"""Ember Smelter redraw in the Emberforge family, five tiers by trim metal (copper, iron, emberbrass, moonsilver, cinderite). Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/ef.py').read().split("# --- iron parts sheet ---")[0])
_p=Sheet.put
Sheet.put=lambda self,x,y,rows,ramp:_p(self,x,y,[r.replace(' ','') for r in rows],ramp)
TIERS={'copper':['6e3524','8e4a33','a95c42','c26b4c','d67b5b','e89878','f6c0a6','fff0e6'],
       'iron':IRON,'emberbrass':EMB,
       'moonsilver':['2c3260','363d70','404880','525e98','6475ad','8e9ecd','b7c4e5','f7faff'],
       'cinderite':['0e0607','160a0c','1e0e10','2e1416','45201f','5e2a26','f0803a','ffc890']}
# shared front: iron frame, fire door with a grate, vents above
for lit in (False,True):
    S=Sheet('sm_front'+('_on' if lit else ''))
    S.put(0,0,["6666 6665","6555 5554","65.. ..43","65.. ..43","65.. ..43","65.. ..43","5433 3332","4322 2221"],IRON)  # door frame 8x8
    S.put(2,2,["7372","5251","4241","3130"] if lit else ["1010","1010","0101","0101"],GLOW if lit else SOOT)          # fire behind a grate
    for y in range(2,6): S.im.putpixel((3,y),hx(IRON[4])); S.im.putpixel((5,y),hx(IRON[4]))                            # grate bars
    S.put(8,0,["6666 65","4.4. 43".replace('.','1'),"3333 32"],IRON)                                                # vent plate 6x3
    S.put(8,3,["5","4","4","3","3","2","2","1"],IRON)                                                                # door edge
    S.save()
# furnace mouth from vanilla's lit and unlit furnace fronts: the stone frame turned to iron by tone, the fire kept
V='/home/user/refs/mca/assets/minecraft/textures/block/'
lum=lambda c:0.3*c[0]+0.59*c[1]+0.11*c[2]
for lit in (False,True):
    src=Image.open(V+('furnace_front_on.png' if lit else 'furnace_front.png')).convert('RGBA').crop((0,0,16,16)).crop((3,5,13,15))
    grey=lambda c: abs(c[0]-c[2])<22
    gs=sorted(set(c[:3] for c in src.getdata() if grey(c)),key=lum)
    S=Sheet('sm_mouth'+('_on' if lit else ''))
    for y in range(10):
        for x in range(10):
            c=src.getpixel((x,y))
            S.im.putpixel((x,y),(hx(IRON[1+round(gs.index(c[:3])*6/max(1,len(gs)-1))])) if grey(c) else c)
    S.save()
for t,ramp in TIERS.items():
    S=Sheet('sm_trim_'+t)
    S.put(0,0,["65","64","54","54","54","73","43","43","43","32"],ramp)     # corner post 2x10, a soft rivet
    S.put(0,12,["7766 6676 6667 6676","4433 3743 3334 3743"],ramp)          # band 16x2: bright lit edge, rivets
    S.put(2,2,["7","4"],ramp)                                               # rivet
    S.save()
def model(t,lit):
    T={'k':'v2:ef_brick','sb':'minecraft:block/stone_bricks','tp':'v2:ef_top','s':'v2:ef_iron','tr':'v2:sm_trim_'+t,
       'fr':'v2:sm_front'+('_on' if lit else ''),"particle":'v2:ef_brick'}
    E=[box([0,0,0],[16,2,16],{f:F('#sb') for f in ALL}),
       box([1,2,1],[15,12,15],{f:F('#k',(1,4,15,14)) for f in ('north','south','east','west')}),
       box([0,12,0],[16,13,16],{**{f:F('#tr',(0,12,16,13)) for f in ('north','south','east','west')},'up':F('#tp'),'down':F('#tp')}),
       box([1,13,1],[15,14,15],{'up':F('#tp',(1,1,15,15)),**{f:F('#s',(0,0,14,1)) for f in ('north','south','east','west')}})]
    for x,z in ((0,0),(14,0),(14,14),(0,14)):
        E.append(box([x,2,z],[x+2,12,z+2],{f:F('#tr',(0,0,2,10)) for f in ('north','south','east','west')}))
    T['m']='v2:sm_mouth'+('_on' if lit else '')
    E.append(box([3,2.5,0.5],[13,12,1],{'north':F('#m',(0,0,10,10)),'up':F('#s',(0,0,10,0.5)),'east':F('#s',(10,2,11,7)),'west':F('#s',(10,2,11,7))}))
    E.append(box([3,14,3],[8,14.5,8],{'up':F('#a',(8,8,16,16)),**{f:F('#s',(0,0,5,0.5)) for f in ('north','south','east','west')}}))   # fuel hatch
    E.append(box([5,14.5,4.5],[6,15.25,6.5],{f:F('#s',(12,2,13,4)) for f in ('north','south','east','west','up')}))                    # hatch handle
    T['a']='v2:pr_a'
    E.append(box([9,14,10],[13,18,14],{f:F('#s',(0,11,3,16)) for f in ('north','south','east','west')}|{'up':F('#s',(3,12,7,15))}))   # sooty chimney
    E.append(box([8.5,18,9.5],[13.5,19,14.5],{f:F('#s',(3,11,8,12)) for f in ('north','south','east','west')}|{'up':F('#s',(3,12,8,15))}))
    json.dump({"textures":T,"elements":E},open(f'{O}/models/block/smelter_{t}{"_on" if lit else ""}.json','w'))
for t in TIERS:
    model(t,False); model(t,True)
print('smelter ok')

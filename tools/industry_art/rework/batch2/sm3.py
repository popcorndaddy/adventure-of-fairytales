"""Ember Smelter v3: a round brick crucible kiln. Molten metal pours from a brass spout into a mould on the front ledge;
the fire door is on the left; the chimney is built into the back wall from the base; tier metal hoops. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/sm2.py').read().replace("for t in TIERS: model(t,False); model(t,True)","").replace("print('smelter v2 ok')",""))
S=Sheet('sm3_parts')
S.put(0,0,["6666 6665","5444 4443","5400 0043","4322 2221"],IRON)        # mould 8x4 top (cold: dark cavity)
S.put(0,4,["6666 6665","5476 7643","5467 7543","4322 2221"],IRON)        # mould top, molten
for y,r in enumerate(["7","6","5"]): pass
S.put(8,0,["6766","4554","3443","2332"],GLOW)                            # molten pour, 4 rows
S.put(12,0,["665","543","432"],EMB); S.put(12,3,["7","5"],GLOW)          # spout side 3x3, spout lip glow
S.put(8,4,["5665","6..3","6..2","4321"],IRON); S.put(9,5,["73","52"],GLOW)  # fire door with a peep hole (lit)
S.put(8,8,["5665","6..3","6..2","4321"],IRON); S.put(9,9,["10","10"],SOOT)  # fire door, unlit
parts3=S.save()
b=Image.open(f'{O}/tex/ef_brick.png').convert('RGBA'); px=b.load()
for y in range(16):
    for x in range(16):
        r,g,bb,a=px[x,y]; k=0.55-0.012*y; px[x,y]=(int(r*k),int(g*k*0.9),int(bb*k*0.85),a)   # soot thickest at the top
b.save(f'{O}/tex/sm3_soot_brick.png')
def model3(t,lit):
    T={'k':'v2:ef_brick','sb':'minecraft:block/stone_bricks','tr':'v2:sm_trim_'+t,'s':'v2:ef_iron','q':parts3,'cb':'v2:sm3_soot_brick','p':'v2:sm2_parts',"particle":'v2:ef_brick'}
    K=lambda u0,v0,w,h:F('#k',(u0,v0,u0+w,v0+h))
    def rnd(lo,hi,y0,y1,band=False,top=True):   # a rounded layer: two crossed boxes with chamfered corners
        a,b=lo,hi; c=lo+(hi-lo)/5; d=hi-(hi-lo)/5; h=y1-y0
        tex=(lambda w:F('#tr',(0,12,w,12+min(h,1)))) if band else (lambda w:K(0,16-h,w,h))
        up={'up':K(0,0,16,16)} if top else {}
        return [box([a,y0,c],[b,y1,d],{**{f:tex(d-c) for f in ('east','west')},**{f:tex(b-a) for f in ('north','south')},**up}),
                box([c,y0,a],[d,y1,b],{**{f:tex(d-c) for f in ('north','south')},**{f:tex(b-a) for f in ('east','west')},**up})]
    E=[box([0,0,0],[16,2,16],{f:F('#sb') for f in ALL})]
    E+=rnd(1,15,2,9)                           # firebox
    E+=rnd(0.75,15.25,8,9,band=True)             # tier band
    E+=rnd(2.5,13.5,9,13)                      # kiln
    E+=rnd(2,14,11,11.75,band=True,top=False)  # tier hoop on the kiln
    E+=rnd(4,12,13,15)                         # kiln shoulder
    # ore hopper (from v2) on the crown
    E.append(box([5.5,15,5.5],[10.5,16,10.5],{f:F('#p',(1,3,6,4)) for f in ('north','south','east','west')}))
    E.append(box([4.5,16,4.5],[11.5,17.5,11.5],{f:F('#p',(0,0,7,1.5)) for f in ('north','south','east','west')}|{'up':F('#p',(0,6,7,13))}))
    # chimney built into the back wall, rising from the base past the crown, with a cap
    E.append(box([6,2,13.5],[10,21,16],{**{f:F('#cb',(6,0,10,16)) for f in ('south','north')},**{f:F('#cb',(0,0,2.5,16)) for f in ('east','west')}}))
    E.append(box([5.5,21,13],[10.5,22,16],{f:F('#s',(3,11,7,12)) for f in ('north','south','east','west')}|{'up':F('#s',(3,12,7,15))}))
    # brass spout from the kiln front, molten pour, mould on a stone ledge
    E.append(box([7,10.5,0],[9,11.75,3],{f:F('#q',(12,0,15,1.25)) for f in ('east','west','up')}|{'north':F('#q',(12,3,14,4) if lit else (12,0,14,1)),'down':F('#q',(12,0,14,2.5))}))
    if lit: E.append(box([7.5,3.75,0.05],[8.5,10.5,0.65],{f:F('#q',(8,0,9,4)) for f in ('north','south','east','west')}))
    E.append(box([3,2,0],[13,3,2.25],{f:F('#sb',(0,0,10,1)) for f in ('north','east','west')}|{'up':F('#sb',(3,0,13,2.5))}))   # stone ledge
    E.append(box([5,3,0.0],[11,3.75,2.0],{'up':F('#q',(0,4,8,8) if lit else (0,0,8,4)),**{f:F('#s',(0,0,6,0.75)) for f in ('north','south','east','west')}}))  # ingot mould
    # fire door on the left side, Heat Pipe port on the right
    E.append(box([0.5,3,6],[1,7,10],{'west':F('#q',(8,4,12,8) if lit else (8,8,12,12)),**{f:F('#s',(0,0,4,0.5)) for f in ('north','south','up','down')}}))
    E.append(box([15,4,6.5],[16,7,9.5],{'east':F('#p',(12,0,15,3)),**{f:F('#p',(12,3,14,4)) for f in ('north','south','up','down')}}))
    json.dump({"textures":T,"elements":E},open(f'{O}/models/block/smelter3_{t}{"_on" if lit else ""}.json','w'))
for t in TIERS: model3(t,False); model3(t,True)
print('smelter v3 ok')

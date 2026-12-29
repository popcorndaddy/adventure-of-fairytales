"""Batch 1 detail pass (v2): hand-drawn tone grids, explicit UVs, deeper models. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
from PIL import Image
O='/home/user/b1/v2'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
IRON=['1d1a1f','2a292f','383a41','4a4d55','60636c','7b7f88','a0a4aa','c9cbc6']
WOOD=['3d2a16','553a1f','614b2e','705934','7d5d37','866238','9a7244','b08a58']
CU  =['5e2a1c','7a3a28','904931','a75a40','b26247','c87456','e3826c','f2b49a']
WAT =['1c2f78','233c94','2d4cae','3a62c8','5180dc','78a2ea','b4d0f6','eef6ff']
GL  =['808080','7baeb7','8bc1cd','a8d0d9','d0eae9','eef8f8','ffffff','ffffff']
class Sheet:
    def __init__(s,name): s.n=name; s.im=Image.new('RGBA',(16,16),(0,0,0,0))
    def put(s,x0,y0,rows,ramp):
        for y,r in enumerate(rows):
            assert len(r)==len(rows[0]),(s.n,rows)
            for x,c in enumerate(r):
                if c!='.': s.im.putpixel((x0+x,y0+y),hx(ramp[int(c)]))
    def save(s): s.im.save(f'{O}/tex/{s.n}.png'); return 'v2:'+s.n
def F(tex,uv,rot=0): return {"texture":tex,"uv":list(uv),**({"rotation":rot} if rot else {})}
def box(fr,to,faces,rot=None):
    e={"from":fr,"to":to,"faces":faces}
    if rot: e["rotation"]=rot
    return e
def save(n,els,tex): json.dump({"textures":tex,"elements":els},open(f'{O}/models/block/{n}.json','w'),indent=0)

# ---------- shafts (along x): 4x4 rod, two collars 2 thick, 6x6 ----------
def shaft(name,ramp,side,end,cramp):
    S=Sheet(name)
    S.put(0,0,side,ramp)                 # rod side, 16 x 4: lit top row, grain or forge marks along the length
    S.put(0,4,end,ramp)                  # rod end, 4 x 4
    S.put(4,4,["566664","6....3","6....3","5....2","5....2","432221"],cramp)  # collar front ring (centre hidden by rod)
    S.put(10,4,["65","54","74","42","43","32"],cramp)                         # collar band, rivet with glint and shadow
    t=S.save()
    rod=box([0,6,6],[16,10,10],{f:F('#t',(0,0,16,4)) for f in ('north','south','up','down')}|{f:F('#t',(0,4,4,8)) for f in ('east','west')})
    els=[rod]
    for x in (2,12):
        els.append(box([x,5,5],[x+2,11,11],{f:F('#t',(10,4,12,10)) for f in ('north','south')}|
            {f:F('#t',(10,4,12,10)) for f in ('up','down')}|{f:F('#t',(4,4,10,10)) for f in ('east','west')}))
    save(name,els,{"t":t,"particle":t})
shaft('wood_shaft',WOOD,
      ["6667766676677666","5544445553445554","4433344432334443","2221222322212222"],
      ["2332","3653","3543","2332"],IRON)
shaft('iron_shaft',IRON,
      ["5666656666566665","4545544554455454","3433343343334333","1212212212121221"],
      ["2342","3653","4532","2321"],CU)

# ---------- gearbox: iron frame beams, recessed spruce boards, a bearing boss on every face ----------
S=Sheet('gearbox_frame')
S.put(0,0,["5575557555755575","3313331333133313"],IRON)      # beam lying flat: lit top edge, rivets every 4
S.put(0,2,["75","42"],IRON)                                   # beam end cap
S.put(0,4,["577775","765543","750032","750021","543321","432110"],IRON)   # boss front with the axle hole
S.put(6,4,["4","3","3","3","2","1"],IRON)                     # boss rim
fr=S.save()
B=Sheet('gearbox_boards')
pl=Image.open('/home/user/refs/mca/assets/minecraft/textures/block/spruce_planks.png').convert('RGBA').rotate(90)
B.im.paste(pl,(0,0))
for x,y in [(3,3),(7,3),(11,3),(3,12),(7,12),(11,12)]:      # nail heads at each board's ends
    B.im.putpixel((x,y),hx(IRON[6])); B.im.putpixel((x,y+1),hx(IRON[1]))
bd=B.save()
def beam(fr_,to_):
    faces={}
    for f in ('north','south','east','west','up','down'):
        ax={'north':(0,1),'south':(0,1),'east':(2,1),'west':(2,1),'up':(0,2),'down':(0,2)}[f]
        w=to_[ax[0]]-fr_[ax[0]]; h=to_[ax[1]]-fr_[ax[1]]
        if w>2.01: faces[f]=F('#f',(0,0,w,2))
        elif h>2.01: faces[f]=F('#f',(0,0,h,2),90)
        else: faces[f]=F('#f',(0,2,2,4))
    return box(fr_,to_,faces)
els=[box([1,1,1],[15,15,15],{f:F('#b',(1,1,15,15)) for f in ('north','south','east','west','up','down')})]
for a in (0,14):
    for b in (0,14):
        els.append(beam([a,0,b],[a+2,16,b+2]))
        els.append(beam([2,a,b],[14,a+2,b+2]))
        els.append(beam([a,b,2],[a+2,b+2,14]))
rim=lambda: F('#f',(6,4,7,10))
front=lambda: F('#f',(0,4,6,10))
els+=[box([5,5,0.5],[11,11,1],{'north':front(),'up':rim(),'down':rim(),'east':rim(),'west':rim()}),
      box([5,5,15],[11,11,15.5],{'south':front(),'up':rim(),'down':rim(),'east':rim(),'west':rim()}),
      box([0.5,5,5],[1,11,11],{'west':front(),'up':rim(),'down':rim(),'north':rim(),'south':rim()}),
      box([15,5,5],[15.5,11,11],{'east':front(),'up':rim(),'down':rim(),'north':rim(),'south':rim()}),
      box([5,15,5],[11,15.5,11],{'up':front(),'north':rim(),'south':rim(),'east':rim(),'west':rim()}),
      box([5,0.5,5],[11,1,11],{'down':front(),'north':rim(),'south':rim(),'east':rim(),'west':rim()})]
save('gearbox',els,{"f":fr,"b":bd,"particle":bd})

# ---------- flywheel: octagon rim, four spokes, copper hub with iron bolts, iron shaft through ----------
S=Sheet('flywheel')
S.put(0,0,["5666656666566665","4545544554455454","3433343343334333","1212212212121221"],IRON)  # shaft side
S.put(0,4,["2342","3653","4532","2321"],IRON)                           # shaft end
S.put(0,8,["444444","675576","322223"],IRON)                            # rim disc face: riveted band, 6 x 3
S.put(0,11,["656656","434434","212212"],IRON)                                    # rim tread, 6 x 2
S.put(6,12,["64","53"],IRON)                                            # spoke
S.put(8,8,["56777765","67444453","64....32","74....32","74....31","64....21","53222211","43211110"],CU)  # hub end, 8 x 8 (centre hidden by the shaft)
for x,y in [(9,9),(14,9),(9,14),(14,14)]: S.im.putpixel((x,y),hx(IRON[7])); S.im.putpixel((x+1,y+1) if x<14 else (x,y+1),hx(IRON[1]))   # iron bolt heads
S.put(6,4,["65","54","74","43","43","74","43","32"],CU)                         # hub band, 2 x 6 per side
t=S.save()
SH={f:F('#t',(0,0,16,4)) for f in ('north','south','up','down')}|{f:F('#t',(0,4,4,8)) for f in ('east','west')}
el=[box([0,6,6],[16,10,10],SH)]
el.append(box([5.5,4,4],[10.5,12,12],{f:F('#t',(8,8,16,16)) for f in ('east','west')}|
    {f:F('#t',(6,4,8,12)) for f in ('north','south')}|{f:F('#t',(6,4,8,12)) for f in ('up','down')}))
disc0=F('#t',(0,8,6,11)); disc90=F('#t',(0,8,6,11),90); tread=F('#t',(0,11,6,14),90); endf=F('#t',(0,8,3,11))
def yseg(lo,hi,rot=None):   # top or bottom of the wheel
    return box(lo,hi,{'east':disc0,'west':disc0,'up':tread,'down':tread},rot)
def zseg(lo,hi,rot=None):   # front or back of the wheel
    return box(lo,hi,{'east':disc90,'west':disc90,'north':tread,'south':tread},rot)
R={"origin":[8,8,8],"axis":"x"}
for rot in (None,{**R,"angle":45}):
    el+=[yseg([6.5,13,5],[9.5,16,11],rot),yseg([6.5,0,5],[9.5,3,11],rot),zseg([6.5,5,0],[9.5,11,3],rot),zseg([6.5,5,13],[9.5,11,16],rot)]
sp=F('#t',(6,12,8,14))
el+=[box(lo,hi,{f:sp for f in ('north','south','east','west','up','down')}) for lo,hi in
     [([7.5,12,7],[8.5,13,9]),([7.5,3,7],[8.5,4,9]),([7.5,7,12],[8.5,9,13]),([7.5,7,3],[8.5,9,4])]]
save('flywheel',el,{"t":t,"particle":t})

# ---------- fluid pipe: copper tube, iron flanges with bolts, raised copper rings round a glass window ----------
S=Sheet('fluid_pipe')
S.put(0,0,["4454444544444544","6666766666676666","5555555655555555","4444344444434444","3333333333233333","1121111211111211"],CU)  # tube side 16 x 6
S.put(0,6,["56666664","67444473","64100013","54000012","54000012","43100012","47222271","32111110"],IRON)   # flange face: opening and four bolts
S.put(8,6,["6","5","4","4","4","3","3","2"],IRON)                                     # flange rim 1 x 8
S.put(9,6,["7","6","5","5","4","4","3"],CU)                                           # copper ring band 1 x 7
S.put(10,6,["3433","4643","5555","4444","3333","2222"],GL)                             # glass, upper part: air with glints
S.put(10,8,["6766","4454","3343","2232"],WAT)                                          # water below the surface line
S.put(10,12,["5655","4545","5454","4544"],WAT)                                         # water seen from above, through the glass
t=S.save()
def tube(x0,x1): return box([x0,5,5],[x1,11,11],{f:F('#t',(0,0,x1-x0,6)) for f in ('north','south','up','down')})
fl=lambda x0:box([x0,4,4],[x0+1,12,12],{'east':F('#t',(0,6,8,14)),'west':F('#t',(0,6,8,14)),
        **{f:F('#t',(8,6,9,14)) for f in ('north','south')},**{f:F('#t',(8,6,9,14)) for f in ('up','down')}})
ring=lambda x0:box([x0,4.5,4.5],[x0+1,11.5,11.5],{**{f:F('#t',(9,6,10,13)) for f in ('north','south','east','west')},
        **{f:F('#t',(9,6,10,13)) for f in ('up','down')}})
win={f:F('#t',(10,6,14,12)) for f in ('north','south')}|{'up':F('#t',(10,12,14,16)),'down':F('#t',(10,10,14,12))}
els=[tube(1,6),tube(10,15),box([6,5,5],[10,11,11],win),ring(5),ring(10),fl(0),fl(15)]
save('fluid_pipe',els,{"t":t,"particle":t})
print('v2 models and sheets ok')

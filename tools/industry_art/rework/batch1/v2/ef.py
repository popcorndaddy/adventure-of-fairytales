"""Emberforge redraw to the Block detail standard (same approved shape, every part drawn for its size). Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
from PIL import Image
O='/home/user/b1/v2'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
IRON=['1d1a1f','2a292f','383a41','4a4d55','60636c','7b7f88','a0a4aa','c9cbc6']
EMB =['3e160c','5a2212','76301a','963e20','b45028','c86834','dc8a46','eeb070']
GLOW=['3a0c04','6e1a06','a8300a','d8500e','f57a1a','ffa630','ffd060','fff0a0']
DIAL=['5a5040','7a6e58','a89c80','cfc3a4','e6dcc0','f4ecd6','fbf6e8','ffffff']
SOOT=['141214','1e1b1d','2a2628','37322f','45403a','544d44','655c50','7a6e5e']
class Sheet:
    def __init__(s,n): s.n=n; s.im=Image.new('RGBA',(16,16),(0,0,0,0))
    def put(s,x0,y0,rows,ramp):
        for y,r in enumerate(rows):
            assert len(r)==len(rows[0]),(s.n,rows)
            for x,c in enumerate(r):
                if c!='.': s.im.putpixel((x0+x,y0+y),hx(ramp[int(c)]))
    def save(s): s.im.save(f'{O}/tex/{s.n}.png'); return 'v2:'+s.n
ALL=('north','south','east','west','up','down')
def F(t,uv=None,rot=0):
    f={"texture":t}
    if uv: f["uv"]=list(uv)
    if rot: f["rotation"]=rot
    return f
def box(fr,to,faces): return {"from":fr,"to":to,"faces":faces}

# --- iron parts sheet ---
S=Sheet('ef_iron')
S.put(0,0,["5555565555555655","3333323333333233"],IRON)          # beam / plate edge strip, soft rivets
S.put(0,2,["6555555554","5444444443","5433333332","5433333332","4322222221"],IRON)  # front plate 10 x 5 (door sits in the middle)
S.put(10,2,["65","54","54","43","43"],IRON)                      # corner post side 2 x 5
S.put(12,2,["5555","4444"],IRON)                                 # post top / sill
S.put(0,7,["566665","6....3","6....2","432221"],IRON)            # fire door frame 6 x 4
S.put(1,8,["6727","4613"],GLOW)                                  # embers behind the grate
for x,y in ((3,8),(3,9)): S.im.putpixel((x,y),hx(IRON[3]))       # grate bar
S.put(6,7,["5444444443"[:8]],IRON)                               # sill top 8 x 1
S.put(6,8,["4333333332"[:8]],IRON)                               # sill front
S.put(0,11,["443","324","433","323","212"],SOOT)                 # chimney pipe 3 x 5, soot darkening upward
S.put(3,11,["55565","43334","32223"],IRON)                       # chimney cap 5 x 3 (side, top)
S.put(8,11,["6","5","4"],EMB)                                    # valve stem
S.put(9,11,["4664","6..3","6..2","4322"],EMB)                    # valve wheel top 4 x 4
S.put(13,11,["565","4.3","432"],EMB)                             # heat pipe port 3 x 3 (dark opening)
S.im.putpixel((14,12),hx(SOOT[0]))
S.put(13,14,["54","43"],EMB)                                     # port flange edge
iron=S.save()

# --- bearing for the flywheel (approved Press bearing) ---
S=Sheet('ef_bearing'); S.put(0,0,["566665","654443","640032","640021","543321","432110"],IRON); S.put(6,0,["4","3","3","3","2","1"],IRON)
bear=S.save()

# --- top plate (top view) ---
S=Sheet('ef_top')
S.put(0,0,["................",
           ".66666666666665.",
           ".65555555555554.",
           ".65444444444443.",
           ".65444444444443.",
           ".65444444444443.",
           ".65444444444443.",
           ".65444444444443.",
           ".65444444444443.",
           ".65444444444443.",
           ".65444444444443.",
           ".65444444444443.",
           ".65444444444443.",
           ".54333333333332.",
           ".43222222222221.",
           "................"],IRON)
for x,y in ((2,2),(13,2),(2,13),(13,13)): S.im.putpixel((x,y),hx(IRON[6]))
top=S.save()

# --- drum: emberbrass plates, seams, riveted bands, dome top view ---
S=Sheet('ef_drum')
S.put(0,0,["6666636666666636",
           "5555525655555525",
           "5545525655455525",
           "4444424544444424",
           "4434424544344424",
           "3333313433333313"],EMB)                                # drum wall 16 x 6, plate seams with a lit lip
S.put(0,6,["4454445444544454","2232223222322232"],IRON)           # iron hoop face / edge, soft rivets
S.put(0,8,["5655","4544"],EMB)                                    # dome tier sides
drum=S.save()
S=Sheet('ef_dome')
S.put(0,0,["................",
           "...2344444432...",
           "..234555555432..",
           ".23455555555432.",
           ".34556666665543.",
           ".34566555566543.",
           ".34565444456542.",
           ".34565433456532.",
           ".34565433456432.",
           ".34565444445432.",
           ".34566555544432.",
           ".23455666654321.",
           ".23445555554321.",
           "..233444443321..",
           "...2233333221...",
           "................"],EMB)
dome=S.save()

# --- sooty firebox bricks: vanilla bricks, darkened toward the fire door and the top ---
b=Image.open('/home/user/refs/mca/assets/minecraft/textures/block/bricks.png').convert('RGBA')
px=b.load()
for y in range(16):
    for x in range(16):
        r,g,bb,a=px[x,y]; k=0.62+0.025*y            # darker at the top where heat and smoke collect
        px[x,y]=(int(r*k),int(g*k*0.92),int(bb*k*0.88),a)
b.save(f'{O}/tex/ef_brick.png'); brick='v2:ef_brick'

# --- gauge ---
S=Sheet('ef_gauge')
S.put(0,0,["56665","6...3","6...3","6...2","43321"],EMB)
S.put(1,1,["343","424","232"],DIAL)
S.im.putpixel((2,1),hx('c0281c')); S.im.putpixel((2,2),hx('7a1810'))
S.put(5,0,["6","5","4","4","3"],EMB)
gauge=S.save()

T={'i':iron,'b':bear,'t':top,'d':drum,'o':dome,'k':brick,'g':gauge,'sb':'minecraft:block/stone_bricks','ss':'minecraft:block/smooth_stone',"particle":brick}
I=lambda uv,r=0:F('#i',uv,r)
E=[]
# base
E.append(box([0,0,0],[16,2,16],{f:F('#sb') for f in ALL}))
E.append(box([0,2,0],[16,3,16],{**{f:F('#ss',(0,0,16,1)) for f in ('north','south','east','west')},'up':F('#ss')}))
# firebox walls and iron posts
E.append(box([2,3,2],[14,8,14],{f:F('#k') for f in ('south','east','west','north')}))
for x,z in ((1,1),(13,1),(1,13),(13,13)):
    E.append(box([x,3,z],[x+2,8,z+2],{**{f:I((10,2,12,7)) for f in ('north','south','east','west')}}))
E.append(box([3,3,1],[13,8,2],{'north':I((0,2,10,7)),'up':I((0,0,10,1))}))                 # front plate
E.append(box([5,3.5,0.5],[11,7.5,1],{'north':I((0,7,6,11)),'up':I((0,7,6,8)),'east':I((0,7,1,11)),'west':I((0,7,1,11))}))  # fire door
E.append(box([4,3,0],[12,3.5,1],{'north':I((6,8,14,8.5)),'up':I((6,7,14,8)),'east':I((6,8,7,8.5)),'west':I((6,8,7,8.5))}))  # sill
E.append(box([1,8,1],[15,9,15],{**{f:I((0,0,14,1)) for f in ('north','south','east','west')},'up':F('#t',(1,1,15,15)),'down':I((0,1,14,2))}))  # top plate
# drum (cross section), bands and dome
D=lambda w,u0=0:F('#d',(u0,0,u0+w,6))
E.append(box([2,9,4],[14,15,12],{'north':D(12,2),'south':D(12,2),'east':D(8,4),'west':D(8,4),'up':F('#o')}))
E.append(box([4,9,2],[12,15,4],{'north':D(8,4),'east':D(2,0),'west':D(2,14),'up':F('#o')}))
E.append(box([4,9,12],[12,15,14],{'south':D(8,4),'east':D(2,14),'west':D(2,0),'up':F('#o')}))
Bn=lambda w:F('#d',(0,6,w,7))
for y in (10,13):
    E.append(box([1.5,y,3.5],[14.5,y+1,12.5],{'north':Bn(13),'south':Bn(13),'east':Bn(9),'west':Bn(9),'up':F('#o'),'down':F('#d',(0,7,13,8))}))
    E.append(box([3.5,y,1.5],[12.5,y+1,3.5],{'north':Bn(9),'east':Bn(2),'west':Bn(2),'up':F('#o'),'down':F('#d',(0,7,9,8))}))
    E.append(box([3.5,y,12.5],[12.5,y+1,14.5],{'south':Bn(9),'east':Bn(2),'west':Bn(2),'up':F('#o'),'down':F('#d',(0,7,9,8))}))
Dm=lambda w:F('#d',(0,8,w,9))
E+= [box([4,15,6],[12,16,10],{'north':Dm(8),'south':Dm(8),'east':Dm(4),'west':Dm(4),'up':F('#o')}),
     box([6,15,4],[10,16,6],{'north':Dm(4),'east':Dm(2),'west':Dm(2),'up':F('#o')}),
     box([6,15,10],[10,16,12],{'south':Dm(4),'east':Dm(2),'west':Dm(2),'up':F('#o')}),
     box([6,16,7],[10,17,9],{'north':Dm(4),'south':Dm(4),'east':Dm(2),'west':Dm(2),'up':F('#o')}),
     box([7,16,6],[9,17,7],{'north':Dm(2),'east':Dm(1),'west':Dm(1),'up':F('#o')}),
     box([7,16,9],[9,17,10],{'south':Dm(2),'east':Dm(1),'west':Dm(1),'up':F('#o')})]
# gauge on the front of the drum
E.append(box([5.5,10,0.5],[10.5,15,1.5],{'north':F('#g',(0,0,5,5)),'up':F('#g',(5,0,6,5),90),'east':F('#g',(5,0,6,5)),'west':F('#g',(5,0,6,5))}))
E.append(box([7.5,15,1],[8.5,16,2],{f:F('#g',(5,0,6,1)) for f in ALL}))
# chimney with soot, and its cap
C=I((0,11,3,16))
E+= [box([10,15,11],[13,20,12],{'north':C,'south':C,'east':I((0,11,1,16)),'west':I((0,11,1,16))}),
     box([11,15,10],[12,20,11],{'north':I((0,11,1,16)),'east':I((0,11,1,16)),'west':I((0,11,1,16))}),
     box([11,15,12],[12,20,13],{'south':I((0,11,1,16)),'east':I((0,11,1,16)),'west':I((0,11,1,16))}),
     box([9,20,10],[14,21,13],{**{f:I((3,11,8,12)) for f in ('north','south')},**{f:I((3,11,6,12)) for f in ('east','west')},'up':I((3,12,8,15)),'down':I((3,13,8,14))}),
     box([10,20,9],[13,21,10],{'north':I((3,11,6,12)),'east':I((3,11,4,12)),'west':I((3,11,4,12)),'up':I((3,12,6,13))}),
     box([10,20,13],[13,21,14],{'south':I((3,11,6,12)),'east':I((3,11,4,12)),'west':I((3,11,4,12)),'up':I((3,12,6,13))})]
# steam valve
E+= [box([4,16,4],[5,18,5],{f:I((8,11,9,13)) for f in ('north','south','east','west')}),
     box([3.5,18,3.5],[5.5,18.5,5.5],{'up':I((9,11,13,15)),**{f:I((9,11,13,11.5)) for f in ('north','south','east','west')}})]
# heat pipe ports on both sides
P={'east':I((13,11,16,14)),'west':I((13,11,16,14)),**{f:I((13,14,15,15)) for f in ('north','south','up','down')}}
E+= [box([14.5,11,7],[15,13,9],{f:I((13,14,15,15)) for f in ('north','south','up','down')}),
     box([15,10.5,6.5],[16,13.5,9.5],P),
     box([1,11,7],[1.5,13,9],{f:I((13,14,15,15)) for f in ('north','south','up','down')}),
     box([0,10.5,6.5],[1,13.5,9.5],P)]
# bearing on the back for the Flywheel
r=F('#b',(6,0,7,6))
E.append(box([5,5,14.5],[11,11,16],{'south':F('#b',(0,0,6,6)),'up':r,'down':r,'east':r,'west':r}))
json.dump({"textures":T,"elements":E},open(f'{O}/models/block/emberforge.json','w'))
print('emberforge ok')

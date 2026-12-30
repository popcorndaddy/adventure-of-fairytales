"""Batch 4a: the Rune Core redrawn to the Block detail standard (shapes kept from the approved Armillary: stepped plinth,
carved drum with buttresses, brass crown and prongs; corner pylons; three glyph rings; floating crystal). Preview only."""
import json, math, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/pin.py').read().replace("print('pin ok')",""))
RS=['111218','18191f','202229','292c35','333743','404554','535a6b','6c7488']       # rune stone: cool dark slate
BR=['3a260a','553a10','755318','987322','b78f2e','cfab40','e2c460','f3dd8a']       # Core brass
RSt=METAL['runesteel']
LIT=['2a1a4a','3d2670','4b2f86','6a45b4','7a52c8','9b78e0','c3a6f5','efe4ff']
DIM=['15111f','1d1730','251d3e','2e2450','372a5c','433369','503d78','5e4888']
rampify(V+'block/polished_deepslate.png',RS,'rstone'); rampify(V+'block/deepslate_tiles.png',RS,'rtile')
# flagstone top: deepslate tiles in rune stone, a Runesteel band round the edge (lit top-left, shade bottom-right)
ft=Image.open(f'{TX}/rtile.png').convert('RGBA')
for i in range(16):
    ft.putpixel((i,0),hx(RSt[6])); ft.putpixel((0,i),hx(RSt[5])); ft.putpixel((i,15),hx(RSt[1])); ft.putpixel((15,i),hx(RSt[2]))
    if 0<i<15: ft.putpixel((i,1),hx(RSt[4])); ft.putpixel((1,i),hx(RSt[4])); ft.putpixel((i,14),hx(RS[1])); ft.putpixel((14,i),hx(RS[1]))
for (x,y) in ((1,1),(14,1),(1,14),(14,14)): ft.putpixel((x,y),hx(RSt[7]))                  # rivet glints at the band's corners
ft.save(f'{TX}/flag_top.png')
fs=Image.open(f'{TX}/rstone.png').convert('RGBA')
for i in range(16):
    fs.putpixel((i,0),hx(RSt[6])); fs.putpixel((i,1),hx(RSt[3])); fs.putpixel((i,2),hx(RS[0]))
fs.putpixel((0,0),hx(RSt[7])); fs.putpixel((15,1),hx(RSt[2]))
fs.save(f'{TX}/flag_side.png')
# carved panels: the drum (11 x 8) and the pylon post (8 x 9); a recessed field with a glyph channel, dim asleep, lit awake
for nm,G in (('carved',DIM),('carved_lit',LIT)):
    S=Sheet(nm)
    S.put(0,0,["66666666665","65555555543","65222222432","65233232432","65232323432","65223332432","65232233432","54333333321"],RS)
    S.put(3,2,["..6..","56765",".575.","5.6.5",".464."],G)
    S.put(8,8,["66666665","65555443","65322432","65232432","65323432","65322432","65233432","54333321"],RS)
    S.put(11,9,["6.",'76','56','67','65','4.'],G)
    S.save()
# brass and Runesteel bands with rivets (16 x 3), plus a plain 2 x 16 prong strip
for nm,R in (('cbrass',BR),('crsteel',RSt)):
    S=Sheet(nm)
    S.put(0,0,["7777 7777 7777 7776","5575 5555 5555 7554","3313 3333 3333 1332"],R)
    S.put(0,3,["76","65","65","54","54","54","43","43","43","32","32","32","21"],R)
    S.put(2,3,["7777 7777 7777 76","6666 6666 6666 65","5555 5555 5555 54","4444 4444 4444 43","3333 3333 3333 32"],R)
    S.save()
# crystal facets: lit left, deep right, a bright streak
S=Sheet('ccrys'); rows=["66554432","65544321","65543321","55443221","56433221","54433211","54432211","44332110"]
S.put(0,0,rows+rows,LIT); S.put(1,2,["7"],LIT); S.put(2,9,["7"],LIT); S.save()
GR={'ro':['3a2560','4a2f7a','5e3f98','7451b8','8a63cf','a07ee0','c4a8f4','f4eeff'],'cu':['173a5e','1f4f7a','2a6496','3a7db4','4c95cf','6aafe4','a8d6fa','ffffff'],
    'po':['6e4a16','8a621e','a97c28','c49634','ddb045','ecc65c','f8e08e','fffbea'],'rd':['8e9ec4','a5b5d6','bcccE8'.lower(),'ccdaf0','dde8f8','e8f0fc','f4f8ff','ffffff']}
for g,R in GR.items():
    S=Sheet('gem_'+g); S.put(0,0,rows+rows,R); S.put(1,2,["7"],R); S.put(2,9,["7"],R); S.save()
T={'fs':'v2:flag_side','rs':'v2:rstone','ft':'v2:flag_top','c':'v2:carved','cl':'v2:carved_lit','b':'v2:cbrass','r':'v2:crsteel','x':'v2:ccrys','particle':'v2:rstone'}
def bx(E,lo,hi,mat,rot=None):
    w=hi[0]-lo[0]; h=hi[1]-lo[1]; d=hi[2]-lo[2]
    def fc(f):
        fw,fh={'north':(w,h),'south':(w,h),'east':(d,h),'west':(d,h),'up':(w,d),'down':(w,d)}[f]
        if mat=='rs': x0=(lo[0] if f in('north','south','up','down') else lo[2])%max(1,16-fw); return F('#rs',(x0,16-lo[1]-fh if f not in('up','down') else lo[2]%max(1,16-fh),x0+fw,(16-lo[1] if f not in('up','down') else lo[2]%max(1,16-fh)+fh)))
        if mat in('b','r'):
            if f in('up','down') and fw>3 and fh>3: return F('#'+mat,(2,3,2+min(fw,14),3+min(fh,5)))
            if fh<=3.01 and fw>fh: return F('#'+mat,(0,0,min(fw,16),fh))
            return F('#'+mat,(0,3,min(2,fw),3+min(fh,13)))
        if mat=='x': return F('#x',(0,0,min(8,fw),min(16,fh)))
        return F('#'+mat,(0,0,16,16))
    e={'from':list(lo),'to':list(hi),'faces':{f:fc(f) for f in ('north','south','east','west','up','down')}}
    if rot: e['rotation']=rot
    E.append(e); return e
def centre(lit):
    E=[]; cv='cl' if lit else 'c'
    bx(E,(0.5,0,0.5),(15.5,2.5,15.5),'rs')
    bx(E,(1.5,2.5,1.5),(14.5,3.5,14.5),'b')
    d=bx(E,(2.5,3.5,2.5),(13.5,11,13.5),'rs')
    for f in ('north','south','east','west'): d['faces'][f]=F('#'+cv,(0,0,11,7.5))
    for x,z in ((1.5,1.5),(12.5,1.5),(1.5,12.5),(12.5,12.5)):
        bx(E,(x,3.5,z),(x+2,11,z+2),'rs'); bx(E,(x-0.3,6,z-0.3),(x+2.3,7,z+2.3),'b'); bx(E,(x-0.2,10.5,z-0.2),(x+2.2,11.25,z+2.2),'rs')
    bx(E,(1.5,11,1.5),(14.5,13,14.5),'rs'); bx(E,(2.5,13,2.5),(13.5,14,13.5),'b'); bx(E,(4.5,14,4.5),(11.5,14.6,11.5),'r')
    for k in range(8):
        a=math.radians(k*45+22.5); x,z=8+5.2*math.cos(a),8+5.2*math.sin(a); x2,z2=8+4.3*math.cos(a),8+4.3*math.sin(a)
        bx(E,(x-.55,14,z-.55),(x+.55,16.5,z+.55),'b'); bx(E,(x2-.5,16.5,z2-.5),(x2+.5,17.8,z2+.5),'b')
    json.dump({"textures":T,"elements":E},open(f'{O}/models/block/core4_centre{"_lit" if lit else ""}.json','w'))
def pylon(lit):
    E=[]; cv='cl' if lit else 'c'
    bx(E,(2,0,2),(14,3,14),'rs'); bx(E,(2.5,3,2.5),(13.5,3.6,13.5),'r')
    d=bx(E,(4,3.6,4),(12,12,12),'rs')
    for f in ('north','south','east','west'): d['faces'][f]=F('#'+cv,(8,8,16,16))
    for y in (4.2,10.2): bx(E,(3.6,y,3.6),(12.4,y+1.2,12.4),'b')
    bx(E,(3,12,3),(13,13.5,13),'rs'); bx(E,(5,13.5,5),(11,14,11),'b')
    for x,z,dx,dz in ((3.5,3.5,1,1),(11.5,3.5,-1,1),(3.5,11.5,1,-1),(11.5,11.5,-1,-1)):
        bx(E,(x,13.5,z),(x+1,17,z+1),'b'); bx(E,(x+dx*.6,17,z+dz*.6),(x+1+dx*.6,18.5,z+1+dz*.6),'b')
    json.dump({"textures":T,"elements":E},open(f'{O}/models/block/core4_pylon{"_lit" if lit else ""}.json','w'))
def flag():
    E=[]; e=bx(E,(0,0,0),(16,16,16),'rs'); e['faces']['up']=F('#ft',(0,0,16,16))
    for f in ('north','south','east','west','down'): e['faces'][f]=F('#ft',(0,0,16,16))
    json.dump({"textures":T,"elements":E},open(f'{O}/models/block/core4_flag.json','w'))
def crystal(nm,s,y=8,tex='v2:ccrys'):
    E=[]
    for (w,y0,y1) in ((2.0,-9,-7),(4.0,-7,-4.5),(5.6,-4.5,2.5),(4.0,2.5,5.5),(2.0,5.5,8.5)):
        bx(E,(8-w*s/2,y+y0*s,8-w*s/2),(8+w*s/2,y+y1*s,8+w*s/2),'x',rot={"origin":[8,8,8],"axis":"y","angle":45})
    json.dump({"textures":dict(T,x=tex),"elements":E},open(f'{O}/models/block/{nm}.json','w'))
def ring(n,R,Wd,lit):
    E=[]; L=2*R*math.sin(math.radians(11.25))+0.4; Ht=1.4
    for k in range(16):
        th=k*22.5; cx,cz=8+R*math.cos(math.radians(th)),8+R*math.sin(math.radians(th)); dd=((th+180)%180)-90
        if abs(dd)<=45: a,b,ang=L/2,Wd/2,-dd
        else: a,b,ang=Wd/2,L/2,-(dd-90 if dd>0 else dd+90)
        e=bx(E,(cx-a,8-Ht/2,cz-b),(cx+a,8+Ht/2,cz+b),'r' if k%2 else 'rs',rot={"origin":[round(cx,3),8,round(cz,3)],"axis":"y","angle":ang} if ang else None)
        if k%2==0:
            for f in ('up','north','south','east','west'): e['faces'][f]=F('#'+('cl' if lit else 'c'),(3,2,8,6) if f=='up' else (3,3,8,4.4))
    json.dump({"textures":T,"elements":E},open(f'{O}/models/block/core4_ring{n}{"_lit" if lit else ""}.json','w'))
for lit in (False,True): centre(lit); pylon(lit)
flag(); crystal('core4_crystal',1.25); crystal('core4_crystal_small',0.62)
for g in ('ro','cu','po','rd'): crystal('core4_gem_'+g,0.62,tex='v2:gem_'+g)
for n,(R,Wd) in enumerate(((12,2.0),(18,2.4),(24,3.0))): ring(n,R,Wd,False); ring(n,R,Wd,True)
print('core4 ok')

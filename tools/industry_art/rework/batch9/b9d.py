"""Batch 9 fun-piece fixes (owner, 31 Dec 15:31): Tool Rack two blocks wide with each tool hung the way a person would
hang it; a taller, rounder Mailbox; a slim curved Kettle spout; round Snow Globes with full little scenes; a Teacup with
a clear handle and a better shape. Preview only."""
import json, sys, math
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/b9b.py').read().split("# ---------------- models ----------------")[0].replace("print('textures ok')",""))
VT='/home/user/refs/mca/assets/minecraft/textures/'
ALL=('north','south','east','west','up','down')
def B(lo,hi,tex,uv=None,faces=ALL,rot=None):
    e={'from':list(lo),'to':list(hi),'faces':{f:({'texture':'#'+tex,'uv':list(uv)} if uv else {'texture':'#'+tex}) for f in faces}}
    if rot: e['rotation']=rot
    return e
def A(lo,hi,tex,faces=ALL,rot=None):              # faces cut to their own size so nothing stretches
    L=[hi[i]-lo[i] for i in range(3)]; fac={}
    for f in faces:
        w,h={'north':(L[0],L[1]),'south':(L[0],L[1]),'east':(L[2],L[1]),'west':(L[2],L[1]),'up':(L[0],L[2]),'down':(L[0],L[2])}[f]
        fac[f]={'texture':'#'+tex,'uv':[0,0,min(16,w),min(16,h)]}
    e={'from':list(lo),'to':list(hi),'faces':fac}
    if rot: e['rotation']=rot
    return e
def save(n,E,tex): json.dump({'textures':tex,'elements':E},open(f'{O}/models/block/{n}.json','w'))

# ---------------- Teacup: three-quarter view, tea showing, a clear loop handle, on its saucer ----------------
CUP=["................","................","................",
     "....kmnoonmk....",
     "...kntuvvutnk...",
     "...lnopppponlkkj",
     "...oppoonnmmlk.k",
     "...oppoonnmmlk.k",
     "....pponnmmlkkkj",
     ".....onnmml.....",
     "......mmll......",
     "..jlmnnoonnmlj..",
     ".jkllmmmmmmllkj.",
     "..ijjjjjjjjjji..",
     "................","................"]
EMPTY=[r.replace('t','k').replace('u','l').replace('v','m') for r in CUP]
sprite('teacup',EMPTY,{'i':POR}); sprite('teacup_unfired',EMPTY,{'i':CLAY})
for k,r in TEAS.items(): sprite(f'tea_{k}',CUP,{'i':POR,'q':r})

TX=dict(T)
TX.update({'oak':'minecraft:block/dark_oak_log','dplank':'minecraft:block/dark_oak_planks','stone':'minecraft:block/smooth_stone',
           'sword':'minecraft:item/iron_sword','pick':'minecraft:item/iron_pickaxe','axe':'minecraft:item/diamond_axe','shovel':'minecraft:item/golden_shovel',
           'sst':'minecraft:block/sandstone','sstt':'minecraft:block/sandstone_top','bush':'minecraft:block/dead_bush','chorus':'minecraft:block/chorus_plant',
           'cflower':'minecraft:block/chorus_flower','purpur':'minecraft:block/purpur_block','crimn':'minecraft:block/crimson_nylium','shroom':'minecraft:block/shroomlight',
           'cobble':'minecraft:block/cobblestone','sleaves':'v2:globe_leaves'})
cs=Image.open(VT+'block/cactus_side.png').convert('RGBA'); c2=Image.new('RGBA',(16,16)); c2.paste(cs.crop((1,0,16,16)),(0,0)); c2.paste(cs.crop((1,0,2,16)),(15,0))
c2.save(f'{O}/tex/globe_cactus.png'); TX['cact']='v2:globe_cactus'
TX['lava']=vframe('block/lava_still.png','globe_lava'); TX['portal']=vframe('block/nether_portal.png','globe_portal')
TX['snowfl']=flat('globe_snow',['f4f8ff']*8,0)
NP=Image.new('RGBA',(16,16),(0,0,0,0))
for y in range(16):
    for x in range(16): NP.putpixel((x,y),hx(EMB[6 if y==0 else 5]))
NP.save(f'{O}/tex/globe_plate.png'); TX['nameplate']='v2:globe_plate'
G=Image.new('RGBA',(16,16),(214,232,244,46))
for y in range(16): G.putpixel((0,y),(236,246,255,120)); G.putpixel((15,y),(200,220,236,100))
for x,y in ((3,3),(11,5),(13,11),(2,12)): G.putpixel((x,y),(255,255,255,200))
for y in range(2,6): G.putpixel((2,y),(255,255,255,110))
G.save(f'{O}/tex/globe_glass.png')

# ---------------- Tool Rack: two blocks wide ----------------
E=[]
E.append(A((0.5,2,15),(31.5,14,16),'spruce'))                                                   # plank back board
for y0 in (1,13.5): E.append(A((0,y0,14.5),(32,y0+1.5,16),'oak'))                             # dark oak frame rails
for x0 in (0,30.5): E.append(A((x0,2.5,14.5),(x0+1.5,13.5,16),'oak'))
E.append(A((-0.5,15,11),(32.5,16,16),'dplank'))                                                 # top shelf
for x0 in (1,29.5): E.append(A((x0,13,12),(x0+1.5,15,14.5),'iron'))                            # iron shelf brackets
E.append(A((2.75,16,11.75),(5.25,18.5,14.25),'kcop')); E.append(A((3.5,18.5,12.5),(4.5,19,13.5),'kcop'))   # copper oil can on the shelf
E.append(A((2.6,18.2,12.75),(3.1,20.2,13.25),'kcop',rot={'origin':[3,18.5,13],'axis':'z','angle':45}))
E.append(A((24,16,12.5),(28,17,14),'stone'))                                                    # a whetstone
E.append(A((14,16,12),(18,16.75,14.5),'shelfrag'))                                              # a folded rag
SLOTS=[('sword',4.75,180,-45,7.25,2.0),('pick',12.5,0,-45,10.0,3.0),('axe',20.5,0,-45,10.0,2.25),('shovel',27.75,0,-45,10.0,1.5)]
z=12.6
for i,(tex,cx,uvr,ang,peg_y,peg_dx) in enumerate(SLOTS):
    s=11 if tex!='sword' else 12.5
    y0=3.4 if tex=='sword' else 2.4
    E.append({'from':[cx-s/2,y0,z-0.15*i],'to':[cx+s/2,y0+s,z-0.15*i],'rotation':{'origin':[cx,y0+s/2,z],'axis':'z','angle':ang},
              'faces':{'north':{'texture':'#'+tex,'uv':[0,0,16,16],'rotation':uvr},'south':{'texture':'#'+tex,'uv':[16,0,0,16],'rotation':uvr}}})
    for dx in (-peg_dx,peg_dx): E.append(A((cx+dx-0.5,peg_y+0.8,12.9),(cx+dx+0.5,peg_y+1,14.5),'iron'))   # the two pegs it rests on
# shovel in the last bay of the right block
cx=26;
for e in list(E):
    pass
TR=E
TR=[e for e in TR]
# split for the game: left block 0-16, right block 16-32 (the preview shows both together)
save('tool_rack',TR,dict(TX,shelfrag='v2:mail_flag'))

# ---------------- Mailbox: taller box with a rounded top on a post ----------------
def mailbox(up):
    E=[A((7,0,7),(9,8.25,9),'slog'),A((5,8.25,4),(11,9,12),'iron'),
       A((4,9,2),(12,14.5,14),'spruce'),A((4.75,14.5,2),(11.25,15.5,14),'spruce'),A((6,15.5,2),(10,16.25,14),'spruce'),
       A((4.25,9.25,1.5),(11.75,14.25,2),'emb'),A((5,14.25,1.5),(11,15.25,2),'emb'),A((6.25,15.25,1.5),(9.75,16,2),'emb'),   # rounded front door
       A((7,12.5,1),(9,13.25,1.5),'hand')]                                                                                    # latch
    for z0 in (4.5,11): E+=[A((3.75,9,z0),(4,14.5,z0+0.75),'iron'),A((12,9,z0),(12.25,14.5,z0+0.75),'iron')]               # iron straps
    if up: E+=[A((12.25,11,8.6),(12.75,17,9.4),'iron'),A((12.3,14.5,9.4),(12.7,17,12.4),'flag')]
    else:  E+=[A((12.25,11.5,8.6),(12.75,12.3,14),'iron'),A((12.3,11,11.4),(12.7,13.5,14),'flag')]
    return E
save('mailbox',mailbox(False),TX); save('mailbox_flag_up',mailbox(True),TX)

# ---------------- Kettle: slim curved spout ----------------
def kettle(dy):
    E=[A((4,0,4),(12,5,12),'kcop'),A((3.75,0.25,3.75),(12.25,1.25,12.25),'kcop'),A((5,5,5),(11,6.5,11),'kcop'),
       A((6,6.5,6),(10,7.25,10),'kcop'),A((7.5,7.25,7.5),(8.5,8,8.5),'iron'),
       A((1.75,1.1,7.2),(4.5,2.9,8.8),'kcop',rot={'origin':[4,2,8],'axis':'z','angle':-45}),                      # spout, wide where it leaves the body
       A((-0.5,1.45,7.5),(1.75,2.55,8.5),'kcop',rot={'origin':[4,2,8],'axis':'z','angle':-45}),                   # tapering to a narrow end
       A((7.5,6.5,4.25),(8.5,9.5,5.25),'iron'),A((7.5,6.5,10.75),(8.5,9.5,11.75),'iron'),A((7.5,9.5,4.25),(8.5,10.25,11.75),'iron')]
    for e in E:
        e['from'][1]+=dy; e['to'][1]+=dy
        if 'rotation' in e: e['rotation']['origin'][1]+=dy
    return E
save('kettle',kettle(0),TX); save('kettle_on_campfire',kettle(-9),TX)

# ---------------- Snow Globes: a round glass ball on a turned base, a full little scene inside ----------------
def octo(lo,hi,tex,faces=ALL,inset=0.02):
    """A box and the same box turned 45 degrees: an eight-sided disc (the turned one set in a hair so no faces match)."""
    cx=(lo[0]+hi[0])/2; cz=(lo[2]+hi[2])/2; w=(hi[0]-lo[0])/2
    a=A(lo,hi,tex,faces); r=w*0.92
    b=A((cx-r,lo[1]+inset,cz-r),(cx+r,hi[1]-inset,cz+r),tex,[f for f in faces if f not in ('up','down')],rot={'origin':[cx,lo[1],cz],'axis':'y','angle':45})
    return [a,b]
def globe(n,ground,scene):
    E=[]
    E+=octo((3,0,3),(13,1.5,13),'dark'); E+=octo((3.5,1.5,3.5),(12.5,2.75,12.5),'dark')
    E+=octo((3.75,2.75,3.75),(12.25,3.25,12.25),'nameplate')                                     # brass ring
    E+=octo((4.5,3.25,4.5),(11.5,4.25,11.5),ground)                                         # the ground inside
    E+=scene
    for x,y,z in ((5.5,6,6),(9.5,8,5.5),(7,10.5,9.5),(10,6.5,9),(6,9,10),(8.5,12,7),(5,11,8),(10.5,10,7.5)):
        E.append(A((x,y,z),(x+0.5,y+0.5,z+0.5),'snowfl'))                                  # snow in the water
    c=9; r=5.6
    for y in range(3,15):
        hw=math.sqrt(max(0.0,r*r-(y+0.5-c)**2))
        if hw<0.8: continue
        top=math.sqrt(max(0.0,r*r-(y+1.5-c)**2))<0.8
        E+=octo((8-hw,y,8-hw),(8+hw,y+1,8+hw),'glass',faces=['north','south','east','west']+(['up'] if top else []))
    save('snow_globe_'+n,E,TX)
def tree(x,z,h):
    return [A((x-0.4,4.25,z-0.4),(x+0.4,4.25+h*0.35,z+0.4),'slog')]+\
           [A((x-w,y,z-w),(x+w,y+0.9,z+w),'sleaves') for w,y in ((1.6,4.25+h*0.3),(1.15,4.25+h*0.55),(0.7,4.25+h*0.8))]+\
           [A((x-0.3,4.25+h,z-0.3),(x+0.3,4.25+h+0.5,z+0.3),'snow')]
globe('taiga','snow',tree(6.5,7,5.5)+tree(9.6,9.2,4.2)+
      [A((8.5,4.25,5),(10.5,6,6.75),'spruce'),A((8.25,6,4.75),(10.75,6.5,7),'dark'),A((8.75,6.5,4.75),(10.25,7,7),'snow'),   # a little cabin with a snowy roof
       A((9.25,4.25,4.9),(9.75,5.25,5),'dark',faces=('north',)),A((5.5,4.25,9.5),(6.5,4.75,10.5),'cobble')])
globe('desert','sand',[A((5.5,4.25,6),(6.5,8.5,7),'cact'),A((6.5,6,6.25),(7.5,6.6,6.75),'cact'),A((7,6.6,6.25),(7.5,7.6,6.75),'cact'),
      A((9.6,4.25,9.4),(10.4,6.75,10.2),'cact'),
      A((7.5,4.25,8),(10.5,5,11),'sst'),A((8,5,8.5),(10,5.75,10.5),'sst'),A((8.5,5.75,9),(9.5,6.5,10),'sstt'),             # a small sandstone pyramid
      {'from':[5.25,4.25,9.75],'to':[7.25,6.25,9.75],'rotation':{'origin':[6.25,4.25,9.75],'axis':'y','angle':45},
       'faces':{'north':{'texture':'#bush','uv':[0,0,16,16]},'south':{'texture':'#bush','uv':[16,0,0,16]}}}])
globe('nether','nrack',[A((5.5,4.25,8.5),(6.3,6.75,9.3),'cstem'),A((4.75,6.75,7.75),(7.05,7.75,10.05),'wart'),A((5.15,7.75,8.15),(6.65,8.25,9.65),'wart'),
      A((5.65,7.25,10.1),(6.15,7.75,10.6),'shroom'),
      A((8.5,4.25,5.5),(9,8.5,6),'obs'),A((10.5,4.25,5.5),(11,8.5,6),'obs'),A((9,8,5.5),(10.5,8.5,6),'obs'),
      {'from':[9,4.25,5.75],'to':[10.5,8,5.75],'faces':{'north':{'texture':'#portal','uv':[0,0,8,16]},'south':{'texture':'#portal','uv':[0,0,8,16]}}},
      A((8,4.2,8.5),(10.5,4.3,10.5),'lava',faces=('up',))])
globe('end','estone',[A((5.5,4.25,5.5),(6.5,9,6.5),'obs'),A((5.6,9,5.6),(6.4,9.8,6.4),'crys'),
      A((9.5,4.25,6),(10.5,8,7),'obs'),A((9.6,8,6.1),(10.4,8.8,6.9),'crys'),
      A((7.5,4.25,9.5),(8.5,7,10.5),'obs'),A((7.6,7,9.6),(8.4,7.8,10.4),'crys'),
      A((9.75,4.25,9.5),(10.25,6,10),'chorus'),A((9.5,6,9.25),(10.5,6.75,10.25),'cflower'),A((5.75,4.25,9.25),(6.25,5.5,9.75),'chorus')])
print('fixes ok')

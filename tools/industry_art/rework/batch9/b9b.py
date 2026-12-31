"""Batch 9, part 2: the fun pieces. Wall Clock, Tool Rack, Rain Barrel, Mailbox, Kettle (on a campfire and on a full
block), Snow Globes, Sky Lanterns, and the items: Music Box, Music Cylinders, Teacups, Letter. Vanilla textures are used
wherever vanilla has the material (planks, barrel, campfire, leaves, sand, glass...). Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
from PIL import Image
O='/home/user/b1/v2'; VT='/home/user/refs/mca/assets/minecraft/textures/'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
WOOD=['24160b','3a2412','52341a','6b4522','855729','9c6a33','b5803f','c99a55']     # spruce
EMB=['5a1e0c','7a2a10','983a14','b8581e','d87a2c','ec9e40','ffb03a','ffe6a8']      # Emberbrass, from its ingot
IRON=['1d1a1f','2a292f','383a41','4a4d55','60636c','7b7f88','a0a4aa','c9cbc6']
COP=['4a2218','6a3022','904931','a75a40','c26b4c','d67b5b','e3826c','f0a48c']      # vanilla copper block, deepened
DIAL=['5a5040','7a6e58','a89c80','cfc3a4','e6dcc0','f4ecd6','fbf6e8','ffffff']
POR=['6a6a7a','8a8a9a','a8a8b8','c6c6d2','dadae4','eaeaf2','f5f5fa','ffffff']      # porcelain
CLAY=['5a5e6e','6e7284','82889c','9aa0b2','a8aebe','b8bdcb','c8ccd8','d6dae4']     # vanilla clay ball tones
WAX=['3a0808','5a0e0e','7e1414','a01c1c','c02a26','d8463a','ec6a58','f8a090']
PAPER=['6e6250','8e8068','b0a284','cfc3a4','e2d8bc','eee6d0','f8f2e2','fffcf2']
def ramp_from(base):                    # a hue-shifted 8-tone ramp from a dye colour: warm dark shadows, pale warm light
    b=hx(base); d=(42,20,24); l=(255,246,220); out=[]
    for t in (0.55,0.38,0.22,0.08):
        out.append('%02x%02x%02x'%tuple(int(b[i]*(1-t)+d[i]*t) for i in range(3)))
    for t in (0.12,0.3,0.5,0.72):
        out.append('%02x%02x%02x'%tuple(int(b[i]*(1-t)+l[i]*t) for i in range(3)))
    return out

def sprite(name,rows,keys,size=16):
    im=Image.new('RGBA',(size,size),(0,0,0,0))
    assert len(rows)==size,(name,len(rows))
    for y,r in enumerate(rows):
        assert len(r)==size,(name,y,r,len(r))
        for x,c in enumerate(r):
            if c=='.': continue
            for start,ramp in keys.items():
                o=ord(c)-ord(start)
                if 0<=o<len(ramp) and (c.isdigit()==start.isdigit()) and (c.isupper()==start.isupper()): im.putpixel((x,y),hx(ramp[o])); break
            else: raise ValueError((name,c))
    im.save(f'{O}/tex/{name}.png'); return 'v2:'+name
def vframe(src,name,ramp=None,alpha=None):
    im=Image.open(VT+src).convert('RGBA').crop((0,0,16,16))
    if ramp:
        cols=sorted(set(p for p in im.getdata() if p[3]>0),key=lambda c:sum(c[:3])); n=len(cols)
        lut={c:hx(ramp[min(len(ramp)-1,int(i*len(ramp)/n))]) for i,c in enumerate(cols)}
        im2=Image.new('RGBA',(16,16),(0,0,0,0))
        for y in range(16):
            for x in range(16):
                p=im.getpixel((x,y))
                if p[3]>0: im2.putpixel((x,y),lut[p][:3]+((alpha or p[3]),))
        im=im2
    im.save(f'{O}/tex/{name}.png'); return 'v2:'+name
def flat(name,ramp,i):
    im=Image.new('RGBA',(16,16),hx(ramp[i])); im.save(f'{O}/tex/{name}.png'); return 'v2:'+name

T={'dark':'minecraft:block/dark_oak_planks','spruce':'minecraft:block/spruce_planks','bside':'minecraft:block/barrel_side',
   'btop':'minecraft:block/barrel_top','slog':'minecraft:block/spruce_log','slogt':'minecraft:block/spruce_log_top',
   'snow':'minecraft:block/snow','sand':'minecraft:block/sand','cact':'minecraft:block/cactus_side','nrack':'minecraft:block/netherrack',
   'cstem':'minecraft:block/crimson_stem','wart':'minecraft:block/nether_wart_block','estone':'minecraft:block/end_stone',
   'obs':'minecraft:block/obsidian','clog':'minecraft:block/campfire_log','clogl':'minecraft:block/campfire_log_lit',
   'ssl':'minecraft:block/stripped_spruce_log'}
T['emb']='v2:mc_emberbrass_plating'; T['iron']='v2:mc_steel_plating'
T['water']=vframe('block/water_still.png','rain_water',['2a56a8','3466b8','3e76c6','4a86d2','5896dc','6aa6e4','80b8ec','a4d0f4'])
T['inner']=vframe('block/barrel_side.png','barrel_inner',WOOD[:6])
T['fire']=vframe('block/campfire_fire.png','campfire_fire0')
T['leaves']=vframe('block/spruce_leaves.png','globe_leaves',['10240e','183418','204420','2a5428','36642e','447438','568646','6c9a58'])
T['crys']='v2:ccrys'
T['hand']=flat('clock_hand',IRON,1); T['flame']=flat('lantern_flame',['ffd060']*8,0); T['flag']=vframe('block/red_wool.png','mail_flag')

# ---------------- Wall Clock: two faces (real time with hands, game time with vanilla's sun and moon disc) ----------------
DIALR=["................","................","......3333......","....33666633....","...3667007663...","...3677777763...",
       "..367777777763..","..307777777703..","..307777777703..","..367777777653..","...3677776553...","...3667007553...",
       "....33555533....","......3333......","................","................"]
T['dial']=sprite('clock_dial',DIALR,{'0':DIAL})
cl=Image.open(VT+'item/clock_00.png').convert('RGBA'); g=Image.open(f'{O}/tex/clock_dial.png').convert('RGBA')
for y in range(4,12):                                     # vanilla clock's sun-and-moon disc set into our cream dial, under a ring of ticks
    for x in range(4,12):
        p=cl.getpixel((x,y))
        if p[3]>0 and (x-7.5)**2+(y-7.5)**2<14: g.putpixel((x,y),p)
g.save(f'{O}/tex/clock_game.png'); T['dialg']='v2:clock_game'

# ---------------- items ----------------
MUSICBOX=["................",
          "..bccccccccccb..",
          "..cefffffffeec..",
          "..ceffDDDDfeec..",
          "..cefffffffeec..",
          "..bddddddddddb..",
          "..dGFGFGFGFGFd..",
          "..dDEDEDEDEDEd..",
          "..beeeeeeeeeeb..",
          "..FgggggggggfFE.",
          "..EffffffffffEFG",
          "..dfffDaaDfffdE.",
          "..deeeeeeeeeed..",
          "..DddddddddddD..",
          "...bbbbbbbbbb...",
          "................"]
T['musicbox']=sprite('music_box',MUSICBOX,{'a':WOOD,'A':EMB})
CYL=["................","................","................","................",
     "...BCCCCCCCCB...",
     "..BEFEFFEFEFEB..",
     "..CGHGGHGHGGHC..",
     ".ACFFttttttFFCA.",
     "..CEErrrrrrEEC..",
     "..BDEDEDDEDEDB..",
     "...ABBBBBBBBA...",
     "................","................","................","................","................"]
for nm,base in (('cog','b02e26'),('starlit','3c44aa'),('rivet','5e7c16'),('ember','f9801d')):
    sprite(f'cylinder_{nm}',CYL,{'A':EMB,'q':ramp_from(base)})
CUP=["................","................",
     "....jkkkkkkj....",
     "..jlwwwwwwwwlj..",
     "..kwxxwwwwwwwk..",
     "..lnvvvvvvvvnl..",
     "..ponnnnnnnmlkj.",
     "..onnnnnnnnmlj.j",
     "..onnnnnnnmmlj.j",
     "...nnnnnnnmlkjj.",
     "....mmmmmmllk...",
     ".jkllllllllllkj.",
     ".ikkkkkkkkkkkki.",
     "..ijjjjjjjjjji..",
     "................","................"]
EMPTY=[r.replace('x','m').replace('w','k').replace('v','j') for r in CUP]
T['cup']=sprite('teacup',EMPTY,{'i':POR})
T['cup_raw']=sprite('teacup_unfired',EMPTY,{'i':CLAY})
TEAS={'leaf':['1c2e0e','2a4214','3a5a1c','4c7224','5e8a2e','74a03a','8eb84c','a8cc66'],
      'berry':['3a0814','560e1e','74162a','921e34','b02a40','c84452','dc6a72','ee9a9c'],
      'crimson':['2a0606','4a0c0a','6a140e','8a1e14','a82c1a','c44424','dc6634','ee8e4e'],
      'chorus':['220e2e','341646','4a2060','5e2c78','74388e','8c4ca6','a868c0','c48edc']}
for k,r in TEAS.items(): sprite(f'tea_{k}',CUP,{'i':POR,'q':r})
LETTER=["................","................","................","................",
        ".jkkkkkkkkkkkkj.",
        ".kmnllllllllnmk.",
        ".kllmnllllnmllk.",
        ".kllllmnnmllllk.",
        ".klllllBClllllk.",
        ".klllllCDlllllk.",
        ".kllllllllllllk.",
        ".jiiiiiiiiiiiij.",
        "................","................","................","................"]
T['letter']=sprite('letter',LETTER,{'i':PAPER,'A':WAX})

# hammered copper for the Kettle, drawn by hand
KET=["5555555555555555","5565555555655555","5553555555535555","5555556555555565","5555555355555553","5655555555565555",
     "5535555555553555","5555555565555555","5555555553555565","5565555555555553","5553555556555555","5555555555355555",
     "5555565555555655","5555553555555535","4444444444444444","3333333333333333"]
T['kcop']=sprite('kettle_copper',KET,{'0':COP})
# sky lantern paper: bamboo ribs and seams drawn by hand, coloured by dye
LANT=["3333333333333333"]+["4555455545554555"]*4+["5666566656665666"]*2+["5666567656665666"]+["5666566656665666"]*2+\
     ["6777677767776777"]*5+["5666566656665666"]
for col,base in (('white','f0f0f0'),('red','b02e26'),('orange','f9801d'),('yellow','fed83d'),('lime','80c71f'),('light_blue','3ab3da'),('purple','8932b8'),('pink','f38baa')):
    sprite(f'sky_lantern_{col}',LANT,{'0':ramp_from(base)})
GLASSG=Image.new('RGBA',(16,16),(0,0,0,0))
for y in range(16):
    for x in range(16): GLASSG.putpixel((x,y),(214,232,244,60))
for x,y in ((3,3),(11,5),(6,9),(13,11),(2,12),(9,2),(5,6),(12,14)): GLASSG.putpixel((x,y),(255,255,255,235))
for y in range(1,6): GLASSG.putpixel((2,y),(255,255,255,150))
GLASSG.save(f'{O}/tex/globe_glass.png'); T['glass']='v2:globe_glass'
print('textures ok')

# ---------------- models ----------------
ALL=('north','south','east','west','up','down')
def B(lo,hi,tex,uv=None,faces=ALL,rot=None):
    e={'from':list(lo),'to':list(hi),'faces':{f:({'texture':'#'+tex,'uv':list(uv)} if uv else {'texture':'#'+tex}) for f in faces}}
    if rot: e['rotation']=rot
    return e
def save(n,E,tex=None):
    json.dump({'textures':tex or T,'elements':E},open(f'{O}/models/block/{n}.json','w'))

def clock(face):
    E=[B((3,0.5,15),(13,15.5,16),'dark'),B((2,2.5,15.2),(3,13.5,16),'dark'),B((13,2.5,15.2),(14,13.5,16),'dark')]   # plaque
    E+=[B((5,4,13.6),(11,16,15),'emb'),B((3,6,13.5),(13,14,14.95),'emb'),B((4,5,13.55),(12,15,14.9),'emb')]            # round brass bezel
    E.append({'from':[3.5,5.5,13.4],'to':[12.5,14.5,13.4],'faces':{'north':{'texture':'#'+face,'uv':[3,2,13,13]}}})
    if face=='dial':
        E.append(B((7.6,9.6,13.1),(8.4,12.6,13.3),'hand'))                                                          # hour hand
        E.append(B((7.7,9.7,12.9),(8.3,14,13.05),'hand',rot={'origin':[8,10,13],'axis':'z','angle':-45}))            # minute hand
        E.append(B((7.5,9.5,12.7),(8.5,10.5,13.45),'emb'))                                                           # centre pin
    E.append(B((7.7,0.5,14.4),(8.3,4.5,14.8),'emb'))                                                                 # pendulum rod
    E.append(B((6.75,0,14.1),(9.25,1.75,15),'emb'))                                                                  # pendulum bob
    return E
save('wall_clock',clock('dial')); save('wall_clock_game',clock('dialg'))

E=[B((0,9.5,14),(16,13.5,16),'spruce'),B((1,8.5,13.6),(2.5,14.5,15.95),'iron'),B((13.5,8.5,13.6),(15,14.5,15.95),'iron')]  # board and iron brackets
TOOLS={'t1':'minecraft:item/iron_pickaxe','t2':'minecraft:item/iron_axe','t3':'minecraft:item/golden_shovel','t4':'minecraft:item/diamond_hoe'}
for i,x in enumerate((4,7,10,13)):
    E.append(B((x-0.5,11,12.4),(x+0.5,12,14),'iron'))                                                               # peg
    z=12.9-0.2*i; E.append({'from':[x-3.4,4.4,z],'to':[x+3.4,11.4,z],'faces':{'north':{'texture':f'#t{i+1}','uv':[0,0,16,16]},'south':{'texture':f'#t{i+1}','uv':[16,0,0,16]}}})
save('tool_rack',E,dict(T,**TOOLS))

E=[B((1,0,1),(15,1.5,15),'btop'),
   B((1,1.5,1),(15,15,2.5),'bside'),B((1,1.5,13.5),(15,15,15),'bside'),B((1,1.5,2.5),(2.5,15,13.5),'bside'),B((13.5,1.5,2.5),(15,15,13.5),'bside')]
for e in E[1:]:
    for f in ('up',): e['faces'][f]={'texture':'#btop','uv':[0,0,16,2]}
E[1]['faces']['south']={'texture':'#inner'}; E[2]['faces']['north']={'texture':'#inner'}; E[3]['faces']['east']={'texture':'#inner'}; E[4]['faces']['west']={'texture':'#inner'}
E.append({'from':[2.5,13,2.5],'to':[13.5,13,13.5],'faces':{'up':{'texture':'#water','uv':[2.5,2.5,13.5,13.5]}}})        # rain water
E+=[B((6.5,3.1,0),(9.5,5.5,0.9),'kcop'),B((7.25,1.75,-0.75),(8.75,4,0.5),'kcop'),B((7.5,5.5,0.25),(8.5,6.5,0.75),'iron'),B((6.25,6.5,0),(9.75,7,1),'iron')]   # copper tap with its handle
for x0,x1 in ((0.75,1),(15,15.25)):
    for y0 in (3,11.5): E.append(B((x0,y0,0.75),(x1,y0+1,15.25),'iron'))                                               # iron hoops, east and west
for z0,z1 in ((0.75,1),(15,15.25)):
    for y0 in (3,11.5): E.append(B((1,y0,z0),(15,y0+1,z1),'iron'))
save('rain_barrel',E)

def mailbox(up):
    E=[B((7,0,7),(9,9,9),'slog'),B((3,9,2),(13,14,14),'spruce'),B((4,14,2),(12,15.25,14),'spruce'),B((5.5,15.25,2),(10.5,16,14),'spruce'),
       B((4,10,1.5),(12,13.5,2),'emb'),B((5.5,12,1.25),(10.5,12.75,1.5),'hand'),
       B((2.75,8.75,4),(13.25,14.25,5),'iron'),B((2.75,8.75,11),(13.25,14.25,12),'iron'),
       B((6,8.25,6),(10,8.95,10),'iron')]                                                                                   # bracket on the post
    if up: E+=[B((13.25,10,8.5),(13.75,15.5,9.25),'iron'),B((13.3,13,9.25),(13.7,15.5,12),'flag')]
    else:  E+=[B((13.25,10.5,8.5),(13.75,11.25,13.5),'iron'),B((13.3,10,11),(13.7,12.5,13.4),'flag')]
    return E
save('mailbox',mailbox(False)); save('mailbox_flag_up',mailbox(True))

def kettle(dy):
    E=[B((4,0,4),(12,5,12),'kcop'),B((3.75,0.25,3.75),(12.25,1.25,12.25),'kcop'),B((5,5,5),(11,6.5,11),'kcop'),
       B((6,6.5,6),(10,7.25,10),'kcop'),B((7.5,7.25,7.5),(8.5,8,8.5),'iron'),
       B((3,1.5,7.25),(4,3.5,8.75),'kcop'),
       B((0.25,2.5,7.4),(4.25,3.75,8.6),'kcop',rot={'origin':[4,2.5,8],'axis':'z','angle':-45}),B((0.75,5.6,7.6),(1.75,6.1,8.4),'kcop'),
       B((7.5,6.5,4.25),(8.5,9.5,5.25),'iron'),B((7.5,6.5,10.75),(8.5,9.5,11.75),'iron'),B((7.5,9.5,4.25),(8.5,10.25,11.75),'iron')]
    for e in E:
        e['from'][1]+=dy; e['to'][1]+=dy
        if 'rotation' in e: e['rotation']['origin'][1]+=dy
    return E
save('kettle',kettle(0)); save('kettle_on_campfire',kettle(-9))
C=[B((1,0,0),(5,4,16),'clog'),B((11,0,0),(15,4,16),'clog'),B((0,3,11),(16,7,15),'clogl'),B((0,3,1),(16,7,5),'clogl'),B((5,0,0),(11,1,16),'clog')]
C+=[{'from':[0.8,1,8],'to':[15.2,17,8],'rotation':{'origin':[8,8,8],'axis':'y','angle':45},'faces':{'north':{'texture':'#fire','uv':[0,0,16,16]},'south':{'texture':'#fire','uv':[0,0,16,16]}}},
    {'from':[8,1,0.8],'to':[8,17,15.2],'rotation':{'origin':[8,8,8],'axis':'y','angle':45},'faces':{'east':{'texture':'#fire','uv':[0,0,16,16]},'west':{'texture':'#fire','uv':[0,0,16,16]}}}]
save('preview_campfire',C)

def globe(n,ground,feature):
    E=[B((3,0,3),(13,2.5,13),'dark'),B((2.75,2.5,2.75),(13.25,3.25,13.25),'emb'),B((4.5,3,4.5),(11.5,4,11.5),ground)]
    E+=feature
    E+=[B((4,3.25,4),(12,10,12),'glass'),B((5,10,5),(11,11,11),'glass'),B((6.5,11,6.5),(9.5,11.5,9.5),'glass')]
    save('snow_globe_'+n,E)
globe('taiga','snow',[B((7.5,4,7.5),(8.5,5.5,8.5),'slog'),B((6,5.5,6),(10,7,10),'leaves'),B((6.5,7,6.5),(9.5,8.5,9.5),'leaves'),B((7.25,8.5,7.25),(8.75,9.5,8.75),'leaves')])
globe('desert','sand',[B((7.5,4,7.5),(8.5,8.5,8.5),'cact'),B((8.5,6,7.75),(9.75,6.75,8.25),'cact'),B((9,6.75,7.75),(9.75,7.75,8.25),'cact')])
globe('nether','nrack',[B((7.6,4,7.6),(8.4,6.25,8.4),'cstem'),B((6.25,6.25,6.25),(9.75,7.5,9.75),'wart'),B((6.75,7.5,6.75),(9.25,8,9.25),'wart')])
globe('end','estone',[B((7,4,7),(9,8.5,9),'obs'),B((7.4,8.5,7.4),(8.6,9.6,8.6),'crys')])

def lantern(n,col,w,h):
    c=8; lo=(16-h)/2+1; hl=round(h*0.4,2)
    E=[B((c-w/2+0.75,lo,c-w/2+0.75),(c+w/2-0.75,lo+hl,c+w/2-0.75),'p',uv=(1,8,15,16),faces=('north','south','east','west')),
       B((c-w/2,lo+hl,c-w/2),(c+w/2,lo+h,c+w/2),'p',uv=(0,0,16,12)),
       B((c-w/2+0.5,lo+0.25,c-w/2+0.5),(c+w/2-0.5,lo+1,c+w/2-0.5),'ssl',faces=('north','south','east','west','down')),
       B((c-w/2+1.75,lo+h,c-w/2+1.75),(c+w/2-1.75,lo+h+0.75,c+w/2-1.75),'p',uv=(0,0,6,6)),
       B((c-0.75,lo+0.75,c-0.75),(c+0.75,lo+2,c+0.75),'flame')]
    E[1]['faces']['down']={'texture':'#p','uv':[0,12,16,16]}
    save(f'sky_lantern_{n}',E,dict(T,p=f'v2:sky_lantern_{col}'))
for col in ('white','red','orange','yellow','lime','light_blue','purple','pink'):
    lantern(f'{col}_s',col,6,7); lantern(f'{col}_m',col,8,10); lantern(f'{col}_l',col,10,13)
print('models ok')

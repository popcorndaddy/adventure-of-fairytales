"""Batch 8b: the three abandoned workshops, built block by block the way a player would build them (then left to ruin):
every block placeable, nothing floating, a step up at each entrance, chimneys tied into the roof, lanterns for light.
Writes one preview model per workshop (vanilla textures plus our machines). Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
from PIL import Image
O='/home/user/b1/v2'; VB='minecraft:block/'
# pre-tint the grey vanilla textures that need a biome colour
src='/home/user/refs/mca/assets/minecraft/textures/block/'
def tint(n,c,out):
    im=Image.open(src+n+'.png').convert('RGBA'); px=im.load()
    for y in range(im.height):
        for x in range(im.width):
            r,g,b,a=px[x,y]
            if a: px[x,y]=(r*c[0]//255,g*c[1]//255,b*c[2]//255,a)
    im.crop((0,0,16,16)).save(f'{O}/tex/{out}.png')
tint('vine',(90,140,50),'vine_t')
class B:
    def __init__(s): s.cubes={}; s.els=[]
    def cube(s,x,y,z,tex):
        s.cubes[(x,y,z)]=tex if isinstance(tex,dict) else {'side':tex,'top':tex,'bottom':tex}
    def rm(s,x,y,z): s.cubes.pop((x,y,z),None)
    def box(s,lo,hi,faces): s.els.append({'from':list(lo),'to':list(hi),'faces':faces})
    def at(s,x,y,z,lo,hi,faces):
        from_=lo; to=hi
        for f,v in faces.items():
            if 'uv' not in v:
                (x0,y0,z0),(x1,y1,z1)=lo,hi
                v['uv']={'north':[16-x1,16-y1,16-x0,16-y0],'south':[x0,16-y1,x1,16-y0],'east':[16-z1,16-y1,16-z0,16-y0],'west':[z0,16-y1,z1,16-y0],
                         'up':[x0,z0,x1,z1],'down':[x0,16-z1,x1,16-z0]}[f]
        s.box((x*16+lo[0],y*16+lo[1],z*16+lo[2]),(x*16+hi[0],y*16+hi[1],z*16+hi[2]),faces)
    def model(s,path,x,y,z):
        d=json.load(open(path)); T=d.get('textures',{})
        def res(r):
            for _ in range(8):
                if not r.startswith('#'): return r
                r=T.get(r[1:],'')
            return r
        for e in d['elements']:
            e=json.loads(json.dumps(e)); e['from']=[e['from'][0]+x*16,e['from'][1]+y*16,e['from'][2]+z*16]; e['to']=[e['to'][0]+x*16,e['to'][1]+y*16,e['to'][2]+z*16]
            if 'rotation' in e: o=e['rotation']['origin']; e['rotation']['origin']=[o[0]+x*16,o[1]+y*16,o[2]+z*16]
            for f in e['faces'].values(): f['texture']=res(f['texture'])
            s.els.append(e)
    def stair(s,x,y,z,tex,high):          # high: the side the tall half sits on ('n','s','e','w')
        t=lambda:{f:{'texture':tex} for f in ('north','south','east','west','up','down')}
        s.at(x,y,z,(0,0,0),(16,8,16),t())
        lo,hi={'n':((0,8,0),(16,16,8)),'s':((0,8,8),(16,16,16)),'e':((8,8,0),(16,16,16)),'w':((0,8,0),(8,16,16))}[high]
        s.at(x,y,z,lo,hi,t())
    def slab(s,x,y,z,tex,top=False): s.at(x,y,z,(0,8 if top else 0,0),(16,16 if top else 8,16),{f:{'texture':tex} for f in ('north','south','east','west','up','down')})
    def pane(s,x,y,z,axis,tex=VB+'glass'):
        if axis=='x': s.at(x,y,z,(0,0,7),(16,16,9),{'north':{'texture':tex},'south':{'texture':tex},'up':{'texture':VB+'glass_pane_top','uv':[7,0,9,16]}})
        else: s.at(x,y,z,(7,0,0),(9,16,16),{'east':{'texture':tex},'west':{'texture':tex}})
    def cross(s,x,y,z,tex):
        s.els.append({'from':[x*16+0.8,y*16,z*16+8],'to':[x*16+15.2,y*16+16,z*16+8],'rotation':{'origin':[x*16+8,y*16+8,z*16+8],'axis':'y','angle':45},'faces':{'north':{'texture':tex,'uv':[0,0,16,16]},'south':{'texture':tex,'uv':[0,0,16,16]}}})
        s.els.append({'from':[x*16+8,y*16,z*16+0.8],'to':[x*16+8,y*16+16,z*16+15.2],'rotation':{'origin':[x*16+8,y*16+8,z*16+8],'axis':'y','angle':45},'faces':{'east':{'texture':tex,'uv':[0,0,16,16]},'west':{'texture':tex,'uv':[0,0,16,16]}}})
    def carpet(s,x,y,z,tex): s.at(x,y,z,(0,0,0),(16,1,16),{'up':{'texture':tex},'north':{'texture':tex,'uv':[0,15,16,16]},'east':{'texture':tex,'uv':[0,15,16,16]},'south':{'texture':tex,'uv':[0,15,16,16]},'west':{'texture':tex,'uv':[0,15,16,16]}})
    def vine(s,x,y,z,side):
        lo,hi,f={'n':((0,0,0.8),(16,16,0.8),'north'),'s':((0,0,15.2),(16,16,15.2),'south'),'w':((0.8,0,0),(0.8,16,16),'west'),'e':((15.2,0,0),(15.2,16,16),'east')}[side]
        s.at(x,y,z,lo,hi,{f:{'texture':'v2:vine_t'}})
    def lantern(s,x,y,z,tex=VB+'lantern',hang=True):
        y0=1 if hang else 0
        s.at(x,y,z,(5,y0,5),(11,y0+7,11),{f:{'texture':tex,'uv':[0,2,6,9]} for f in ('north','south','east','west')}|{'up':{'texture':tex,'uv':[0,9,6,15]},'down':{'texture':tex,'uv':[0,9,6,15]}})
        s.at(x,y,z,(6,y0+7,6),(10,y0+9,10),{f:{'texture':tex,'uv':[1,0,5,2]} for f in ('north','south','east','west')}|{'up':{'texture':tex,'uv':[1,10,5,14]}})
        if hang: s.at(x,y,z,(7.5,y0+9,7.5),(8.5,16,8.5),{f:{'texture':VB+'chain','uv':[0,0,1,6]} for f in ('north','south','east','west')})
    def chest(s,x,y,z):
        t='minecraft:entity/chest/normal'; k=4
        F=lambda a,b,c,d:{'texture':t,'uv':[a/k,b/k,c/k,d/k]}
        s.at(x,y,z,(1,0,1),(15,10,15),{'north':F(14,33,28,43),'south':F(42,33,56,43),'east':F(0,33,14,43),'west':F(28,33,42,43)})
        s.at(x,y,z,(1,10,1),(15,14,15),{'north':F(14,14,28,19),'south':F(42,14,56,19),'east':F(0,14,14,19),'west':F(28,14,42,19),'up':F(28,0,42,14)})
        s.at(x,y,z,(7,7,0),(9,11,1),{'north':F(1,1,3,5),'up':F(1,0,3,1),'east':F(0,1,1,5),'west':F(3,1,4,5)})
    def lectern(s,x,y,z):
        s.at(x,y,z,(0,0,0),(16,2,16),{'up':{'texture':VB+'lectern_base'},**{f:{'texture':VB+'lectern_sides','uv':[0,14,16,16]} for f in ('north','south','east','west')}})
        s.at(x,y,z,(4,2,4),(12,13,12),{'north':{'texture':VB+'lectern_front'},'south':{'texture':VB+'lectern_front'},'east':{'texture':VB+'lectern_sides','uv':[2,3,10,14]},'west':{'texture':VB+'lectern_sides','uv':[2,3,10,14]}})
        s.els.append({'from':[x*16,y*16+12,z*16+1],'to':[x*16+16,y*16+16,z*16+15],'rotation':{'origin':[x*16+8,y*16+12,z*16+8],'axis':'x','angle':-22.5},
                      'faces':{'up':{'texture':VB+'lectern_top','uv':[0,1,16,15]},'north':{'texture':VB+'lectern_sides','uv':[0,0,16,4]},'east':{'texture':VB+'lectern_sides','uv':[0,0,14,4]},'west':{'texture':VB+'lectern_sides','uv':[0,0,14,4]}}})
        s.els.append({'from':[x*16+3,y*16+16,z*16+4],'to':[x*16+13,y*16+17,z*16+12],'rotation':{'origin':[x*16+8,y*16+12,z*16+8],'axis':'x','angle':-22.5},
                      'faces':{'up':{'texture':'v2:workshop_notes','uv':[2,3,14,13]},'north':{'texture':'v2:workshop_notes','uv':[2,3,14,4]}}})
    def save(s,name):
        E=list(s.els)
        for (x,y,z),t in s.cubes.items():
            faces={}
            for f,(dx,dy,dz) in {'north':(0,0,-1),'south':(0,0,1),'east':(1,0,0),'west':(-1,0,0),'up':(0,1,0),'down':(0,-1,0)}.items():
                if (x+dx,y+dy,z+dz) in s.cubes: continue
                faces[f]={'texture':t['top'] if f=='up' else t['bottom'] if f=='down' else t['side'],'uv':[0,0,16,16]}
            if faces: E.append({'from':[x*16,y*16,z*16],'to':[x*16+16,y*16+16,z*16+16],'faces':faces})
        json.dump({'textures':{},'elements':E},open(f'{O}/models/block/{name}.json','w')); return E

def mat(n,top=None,bottom=None): return {'side':VB+n,'top':VB+(top or n),'bottom':VB+(bottom or top or n)}
LOG=mat('spruce_log','spruce_log_top'); PL=VB+'spruce_planks'

# ================= Overworld: the Abandoned Workshop =================
w=B()
for x in range(9):
    for z in range(7): w.cube(x,0,z,VB+('mossy_cobblestone' if (x*7+z*3)%5==0 else 'cobblestone'))
for y in (1,2,3):
    for x in range(9):
        for z in range(7):
            if x in (0,8) or z in (0,6):
                w.cube(x,y,z,LOG if (x in (0,8) and z in (0,6)) else PL)
for y in (1,2): w.rm(4,y,0)                                                   # the doorway (its door long gone)
for x,z in ((2,0),(6,0),(0,3),(8,3)): w.rm(x,2,z)                              # window openings
w.pane(2,2,0,'x'); w.pane(0,2,3,'z'); w.pane(8,2,3,'z')                        # glass panes; the window at (6,2,0) is broken out
for x in range(9): w.cube(x,4,0,LOG); w.cube(x,4,6,LOG)                         # top plates the rafters sit on
# gable roof, ridge along x, overhanging one block at each end; the south-east corner has fallen in
fallen={(7,4,6),(8,4,6),(7,5,5),(8,5,5),(6,4,6)}
for x in range(-1,10):
    for (z,y,h) in ((-1,4,'s'),(0,5,'s'),(1,6,'s'),(2,7,'s'),(4,7,'n'),(5,6,'n'),(6,5,'n'),(7,4,'n')):
        if (x,y-1,z) in fallen or (x,y,z) in fallen: continue
        w.stair(x,y,z,PL if False else VB+'spruce_planks',h)
    if (x,8,3) not in fallen: w.slab(x,8,3,VB+'spruce_planks')
for x in (0,8):                                                                # gable ends filled in planks
    for y,zs in ((5,range(1,6)),(6,range(2,5)),(7,range(2,5)),(8,[3])):
        for z in zs: w.cube(x,y,z,PL)
for x in range(1,8): w.cube(x,7,3,LOG)                                          # ridge beam
# the cold Emberforge against the back wall with its brick chimney running up through the roof
w.model(f'{O}/models/block/emberforge.json',2,1,5)
for y in range(2,10): w.cube(2,y,5 if y<6 else 5,mat('bricks'))
for y in range(6,10): w.rm(2,y,5)
for y in range(6,10): w.cube(2,y,5,mat('bricks'))
w.rm(2,6,5); w.cube(2,6,5,mat('bricks'))
w.model(f'{O}/models/block/press.json',4,1,5)                                   # the broken Press beside it
w.cube(6,1,5,{'side':VB+'crafting_table_front','top':VB+'crafting_table_top','bottom':VB+'spruce_planks'})
w.chest(7,1,5)
w.lectern(6,1,1)
w.cube(1,1,1,mat('barrel_side','barrel_top','barrel_bottom')); w.cube(1,2,1,mat('barrel_side','barrel_top_open','barrel_bottom'))
w.cross(7,3,5,VB+'cobweb'); w.cross(1,3,4,VB+'cobweb')
w.lantern(4,3,3)                                                                # hanging from the ridge beam above
w.lantern(4,3,-1)                                                              # a lantern under the eaves by the door
w.stair(4,0,-1,VB+'cobblestone','s')                                            # the step up to the door
for z in range(1,6): w.vine(-1 if False else 0,2,z,'w') if z!=3 else None
for z in (1,2,4,5): w.vine(0,1,z,'w')
for (x,z) in ((-1,2),(-1,3),(-1,4),(3,-1),(5,-1),(9,1),(9,2)): w.carpet(x,0,z,VB+'moss_block') if x in(-1,9) else None
for (x,z) in ((1,2),(5,3),(3,2)): w.carpet(x,1,z,VB+'moss_block')
w.save('workshop_overworld')

# ================= Nether: the Collapsed Foundry =================
n=B()
BB=mat('polished_blackstone_bricks'); CBB=mat('cracked_polished_blackstone_bricks'); BAS=mat('basalt_side','basalt_top')
for x in range(9):
    for z in range(9): n.cube(x,0,z,mat('polished_blackstone'))
for y in range(1,6):
    for x in range(9):
        for z in range(9):
            if x in (0,8) or z in (0,8):
                corner=x in (0,8) and z in (0,8)
                if y>3 and not corner and (x+z+y)%3==0: continue                # the upper walls have crumbled
                n.cube(x,y,z,BAS if corner else (CBB if (x*5+z*3+y)%4==0 else BB))
for y in (1,2,3): n.rm(4,y,0)                                                   # tall doorway for carts
for y in (4,5): n.rm(3,y,0); n.rm(5,y,0); n.rm(4,y,0)
for x in range(9): n.cube(x,4,0,BB) if x in (2,6) else None
n.cube(4,4,0,BB)                                                                # lintel over the doorway
# the roof has fallen in: a few beams left, the rest lies on the floor as rubble
for x in range(0,9): n.cube(x,5,4,BAS) if x not in (3,4) else None          # roof beams, resting on the side walls; the middle has fallen
for (x,z) in ((2,2),(3,6),(6,3),(5,6)): n.cube(x,1,z,CBB)
n.slab(3,1,2,VB+'polished_blackstone_bricks'); n.slab(6,1,6,VB+'polished_blackstone_bricks')
n.model(f'{O}/models/block/smelter3_cinderite.json',4,1,7)                    # the cracked Cinderite smelter at the back
for y in range(2,9): n.cube(4,y,8,mat('nether_bricks'))                         # its chimney, built into the back wall and up past it
n.cube(4,9,8,mat('nether_bricks')); n.slab(4,10,8,VB+'nether_brick') if False else None
n.cube(7,1,7,mat('magma')); n.cube(1,1,7,mat('magma'))                          # magma in the old quench pits
n.chest(6,1,7); n.lectern(2,1,6)
for x in (1,6): n.lantern(x,4,4,VB+'soul_lantern')                            # soul lanterns hanging from the beams
n.stair(4,0,-1,VB+'polished_blackstone','s')
for (x,y,z) in list(n.cubes):                                                   # nothing left hanging where the wall below it crumbled
    if y==5 and (x,4,z) not in n.cubes and z!=4: n.rm(x,5,z)
n.save('workshop_nether')

# ================= End: the Void Observatory =================
e=B()
PUR=mat('purpur_block'); PIL=mat('purpur_pillar','purpur_pillar_top'); ESB=mat('end_stone_bricks')
for x in range(-1,10):
    for z in range(-1,10):
        if (x-4)**2+(z-4)**2<=30: e.cube(x,0,z,ESB)
for x in range(9):
    for z in range(9):
        if (x-4)**2+(z-4)**2<=17: e.cube(x,1,z,PUR)
for (x,z) in ((1,1),(7,1),(1,7),(7,7),(4,0),(0,4),(8,4),(4,8)):
    for y in range(2,6): e.cube(x,y,z,PIL)
    e.cube(x,6,z,PUR)
for (x,z) in ((1,1),(7,1),(1,7),(7,7)):                                         # arches between the pillars, two still standing
    pass
for x in range(2,7): e.cube(x,6,1,PUR); e.cube(x,6,7,PUR)
for z in range(2,7): e.cube(1,6,z,PUR); e.cube(7,6,z,PUR)
for x in range(2,7): e.rm(x,6,7) if x>4 else None                               # part of the ring has fallen
for k in (2,3,5,6): e.cube(4,6,k,PUR); e.cube(k,6,4,PUR)                        # four beams from the ring to the middle
for x in range(3,6):
    for z in range(3,6): e.cube(x,6,z,PUR) if (x,z)!=(4,4) else None            # the crown that held the lens, carried by the beams
e.cube(4,8,4,mat('end_rod')) if False else None
e.at(4,6,4,(1,15,1),(15,16,15),{f:{'texture':VB+'iron_bars'} for f in ('north','south','east','west','up')})   # the empty lens ring
for (x,z) in ((2,2),(6,2),(2,6),(6,6)):                                         # end rods for light (the End's lanterns)
    e.at(x,2,z,(7,0,7),(9,15,9),{f:{'texture':VB+'end_rod','uv':[0,0,2,15]} for f in ('north','south','east','west')}|{'up':{'texture':VB+'end_rod','uv':[2,0,4,2]}})
e.model(f'{O}/models/block/smelter3_voidstone.json',4,2,6)                     # a Void-bound smelter left behind
e.chest(6,2,4); e.lectern(2,2,4)
e.cube(3,2,2,mat('obsidian')); e.cross(5,2,2,VB+'cobweb') if False else None
for (x,z) in ((4,-1),):
    e.stair(x,1,z,VB+'purpur_block','s')                                        # the step up onto the floor
e.save('workshop_end')
print('b8b ok')

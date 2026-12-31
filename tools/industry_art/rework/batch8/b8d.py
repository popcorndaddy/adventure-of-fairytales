"""Batch 8 redo, the three workshops rebuilt bigger and lived-in (owner: "a little plain and lacking decorations and
variations and sizes. they dont need to be grand but they can be better"). Built the way a player builds: every block
placeable and resting on something, a step up at each entrance, chimneys tied into the roof, lanterns hung from beams.
Preview only."""
import json, sys, math
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/b8b.py').read().split("# ================= Overworld")[0])
tint('grass_block_top',(124,189,92),'grass_t'); tint('water_still',(63,118,228),'water_t'); tint('fern',(110,170,80),'fern_t')
tint('short_grass' if False else 'fern',(110,170,80),'fern_t')
from PIL import Image as _I
_I.open(src+'lava_still.png').convert('RGBA').crop((0,0,16,16)).save(f'{O}/tex/lava_t.png')
def M(n,top=None,bottom=None): return mat(n,top,bottom)
GR={'side':VB+'dirt','top':'v2:grass_t','bottom':VB+'dirt'}
def logx(b,x,y,z,n='spruce_log',top=None):       # a log lying along x (bark on the long faces, rings on the ends)
    t=top or n+'_top'
    b.at(x,y,z,(0,0,0),(16,16,16),{'north':{'texture':VB+n,'rotation':90},'south':{'texture':VB+n,'rotation':90},'up':{'texture':VB+n,'rotation':90},'down':{'texture':VB+n,'rotation':90},
                                    'east':{'texture':VB+t},'west':{'texture':VB+t}})
def logz(b,x,y,z,n='spruce_log',top=None):
    t=top or n+'_top'
    b.at(x,y,z,(0,0,0),(16,16,16),{'east':{'texture':VB+n,'rotation':90},'west':{'texture':VB+n,'rotation':90},'up':{'texture':VB+n},'down':{'texture':VB+n},
                                    'north':{'texture':VB+t},'south':{'texture':VB+t}})
def trap(b,x,y,z,side,tex=VB+'spruce_trapdoor'):     # an open trapdoor standing against the 'side' face of its block (a shutter or a box front)
    lo,hi={'n':((0,0,0),(16,16,3)),'s':((0,0,13),(16,16,16)),'w':((0,0,0),(3,16,16)),'e':((13,0,0),(16,16,16))}[side]
    b.at(x,y,z,lo,hi,{f:{'texture':tex} for f in ('north','south','east','west','up','down')})
def fence(b,x,y,z,arms=(),tex=VB+'spruce_planks'):
    b.at(x,y,z,(6,0,6),(10,16,10),{f:{'texture':tex} for f in ('north','south','east','west','up')})
    for a in arms:
        for y0 in (6,12):
            lo,hi={'n':((7,y0,0),(9,y0+3,6)),'s':((7,y0,10),(9,y0+3,16)),'w':((0,y0,7),(6,y0+3,9)),'e':((10,y0,7),(16,y0+3,9))}[a]
            b.at(x,y,z,lo,hi,{f:{'texture':tex} for f in ('north','south','east','west','up','down')})
def door_open(b,x,y,z):                            # a spruce door swung open against the west side of its doorway
    b.at(x,y,z,(0,0,0),(3,16,16),{'east':{'texture':VB+'spruce_door_bottom'},'west':{'texture':VB+'spruce_door_bottom'},'north':{'texture':VB+'spruce_door_bottom','uv':[0,0,3,16]},'up':{'texture':VB+'spruce_door_bottom','uv':[0,0,3,16]}})
    b.at(x,y+1,z,(0,0,0),(3,16,16),{'east':{'texture':VB+'spruce_door_top'},'west':{'texture':VB+'spruce_door_top'},'north':{'texture':VB+'spruce_door_top','uv':[0,0,3,16]},'up':{'texture':VB+'spruce_door_top','uv':[0,0,3,3]}})
def anvil(b,x,y,z):
    t=VB+'anvil'
    b.at(x,y,z,(2,0,2),(14,4,14),{f:{'texture':t} for f in ('north','south','east','west','up')})
    b.at(x,y,z,(4,4,3),(12,5,13),{f:{'texture':t} for f in ('north','south','east','west','up')})
    b.at(x,y,z,(6,5,4),(10,10,12),{f:{'texture':t} for f in ('north','south','east','west')})
    b.at(x,y,z,(3,10,0),(13,16,16),{f:{'texture':t} for f in ('north','south','east','west')}|{'up':{'texture':VB+'chipped_anvil_top'}})
def grindstone(b,x,y,z):
    b.at(x,y,z,(4,4,2),(12,16,14),{'north':{'texture':VB+'grindstone_round','uv':[0,0,8,12]},'south':{'texture':VB+'grindstone_round','uv':[0,0,8,12]},'up':{'texture':VB+'grindstone_round','uv':[0,0,8,12]},'east':{'texture':VB+'grindstone_side','uv':[2,0,14,12]},'west':{'texture':VB+'grindstone_side','uv':[2,0,14,12]}})
    for x0 in (2,12):
        b.at(x,y,z,(x0,0,6),(x0+2,13,10),{f:{'texture':VB+'grindstone_pivot','uv':[0,0,2,13]} for f in ('north','south','east','west','up')})
def cauldron(b,x,y,z,fill=None):
    b.at(x,y,z,(0,3,0),(16,16,16),{f:{'texture':VB+'cauldron_side'} for f in ('north','south','east','west')}|{'up':{'texture':VB+'cauldron_top'}})
    if fill: b.at(x,y,z,(2,14,2),(14,14.5,14),{'up':{'texture':fill}})
    for cx,cz in ((0,0),(12,0),(0,12),(12,12)): b.at(x,y,z,(cx,0,cz),(cx+4,3,cz+4),{f:{'texture':VB+'cauldron_side','uv':[0,13,4,16]} for f in ('north','south','east','west')})
def plant(b,x,y,z,tex): b.cross(x,y,z,tex)
def pot(b,x,y,z,flower):
    b.at(x,y,z,(5,0,5),(11,6,11),{f:{'texture':VB+'flower_pot','uv':[5,10,11,16]} for f in ('north','south','east','west')}|{'up':{'texture':VB+'dirt','uv':[6,6,10,10]}})
    b.els.append({'from':[x*16+4,y*16+5,z*16+8],'to':[x*16+12,y*16+13,z*16+8],'rotation':{'origin':[x*16+8,y*16+8,z*16+8],'axis':'y','angle':45},'faces':{'north':{'texture':flower,'uv':[4,4,12,12]},'south':{'texture':flower,'uv':[4,4,12,12]}}})

# ======================= Overworld: the Abandoned Workshop =======================
w=B()
for x in range(-3,17):                                                           # the ground it stands on, with a worn path
    for z in range(-5,11):
        path=(x==5 and z<0) or (z==-2 and 5<=x<=12)
        w.cube(x,0,z,M('coarse_dirt') if path else (M('rooted_dirt') if (x*3+z*7)%11==0 else GR))
for x in range(0,11):
    for z in range(0,8):
        w.cube(x,0,z,M('stone_bricks') if x in (0,10) or z in (0,7) else M('mossy_cobblestone' if (x*5+z*3)%4==0 else 'cobblestone'))
for x in range(0,11):                                                            # a stone course under the timber walls
    for z in range(0,8):
        if x in (0,10) or z in (0,7): w.cube(x,1,z,M('mossy_stone_bricks' if (x+z)%5==0 else 'stone_bricks'))
POSTS={(0,0),(4,0),(6,0),(10,0),(0,7),(5,7),(10,7),(0,4),(10,4)}
for y in (2,3):
    for x in range(0,11):
        for z in range(0,8):
            if x in (0,10) or z in (0,7):
                w.cube(x,y,z,LOG if (x,z) in POSTS else PL)
for x in range(0,11): logx(w,x,4,0,'stripped_spruce_log'); logx(w,x,4,7,'stripped_spruce_log')     # top plates
for z in range(1,7): logz(w,0,4,z,'stripped_spruce_log'); logz(w,10,4,z,'stripped_spruce_log')
for x in range(1,10): logx(w,x,4,4,'stripped_spruce_log')                       # a tie beam the lanterns hang from
for y in (1,2): w.rm(5,y,0)                                                      # doorway, door swung open
door_open(w,5,1,0)
for (x,z) in ((2,0),(3,0),(7,0),(8,0)): w.rm(x,2,z); w.pane(x,2,z,'x') if (x,z)!=(8,0) else None   # front windows (one pane broken)
for (x,z) in ((10,2),(10,6),(0,2)): w.rm(x,2,z); w.pane(x,2,z,'z')
for x,s in ((1,'w'),(4,'e'),(6,'w'),(9,'e')): trap(w,x,2,-1,{'w':'e','e':'w'}[s])  # shutters beside the front windows
w.rm(9,2,-1) if False else None
for x in (2,3,7,8):                                                              # window boxes with flowers
    w.at(x,1,-1,(0,0,10),(16,10,16),{f:{'texture':PL} for f in ('north','east','west','up')}|{'up':{'texture':VB+'coarse_dirt'}})
    w.els.append({'from':[x*16+3,1*16+10,-16+13],'to':[x*16+13,1*16+18,-16+13],'faces':{'north':{'texture':VB+('poppy' if x%2 else 'dandelion'),'uv':[3,6,13,14]},'south':{'texture':VB+('poppy' if x%2 else 'dandelion'),'uv':[3,6,13,14]}}})
# roof in dark oak, ridge along x, eaves overhanging; the back corner over the forge side has held, the east end has fallen in
hole={(8,6),(9,6),(8,5),(9,5),(9,7)}
for x in range(-1,12):
    for (z,y,h) in ((-1,4,'s'),(0,5,'s'),(1,6,'s'),(2,7,'s'),(5,7,'n'),(6,6,'n'),(7,5,'n'),(8,4,'n')):
        if (x,z) in hole: continue
        w.stair(x,y,z,VB+'dark_oak_planks',h)
    for z in (3,4): w.slab(x,8,z,VB+'dark_oak_planks')
for x in (0,10):
    for y,zs in ((5,range(1,7)),(6,range(2,6)),(7,range(3,5))):
        for z in zs: w.cube(x,y,z,PL)
w.pane(0,6,3,'z'); w.pane(10,6,4,'z'); w.rm(0,6,3); w.rm(10,6,4)                 # little gable windows
for x in (7,8): w.carpet(x,7,2,VB+'moss_block') if False else None
w.carpet(7,8,4,VB+'moss_block'); w.carpet(6,8,3,VB+'moss_block')
# the stone chimney outside the back wall, tied into it, running past the ridge
for y in range(1,11): w.cube(2,y,8,M('stone_bricks' if y%3 else 'mossy_stone_bricks'))
for y in range(1,10): w.cube(3,y,8,M('stone_bricks'))
w.slab(2,11,8,VB+'stone_bricks') if False else None
# inside
w.model(f'{O}/models/block/emberforge.json',2,1,6); w.model(f'{O}/models/block/press.json',4,1,6)
w.cube(8,1,6,{'side':VB+'crafting_table_front','top':VB+'crafting_table_top','bottom':VB+'spruce_planks'}); w.chest(9,1,6)
w.lectern(8,1,1); fence(w,5,1,3); w.at(5,2,3,(1,0,1),(15,1,15),{f:{'texture':PL} for f in ('north','south','east','west','up')}); pot(w,5,2,3,VB+'azure_bluet')   # a fence-post table with a pot on it
w.cube(1,1,1,M('barrel_side','barrel_top','barrel_bottom')); w.cube(1,2,1,M('barrel_side','barrel_top_open','barrel_bottom')); w.cube(1,1,2,M('barrel_side','barrel_top','barrel_bottom'))
for x in (6,7):
    for z in (2,3): w.carpet(x,1,z,VB+'brown_wool')
trap(w,1,3,5,'w'); trap(w,1,3,6,'w')                                            # shelves on the west wall
w.cross(9,3,6,VB+'cobweb'); w.cross(1,3,6,VB+'cobweb')
w.lantern(3,3,4); w.lantern(7,3,4)                                              # hung from the tie beam
# outside: a fenced yard with the anvil and grindstone, a lean-to woodshed, a water cauldron
for z in range(-4,3):
    fence(w,15,1,z,('n','s') if -4<z<2 else (('s',) if z==-4 else ('n',)))
for x in range(11,15): fence(w,x,1,-4,('e','w'))
fence(w,11,1,-4,('e',)); w.lantern(15,2,-4,hang=False); w.lantern(4,2,-2,hang=False); fence(w,4,1,-2)
anvil(w,12,1,-1); grindstone(w,13,1,1)
cauldron(w,14,1,-3,'v2:water_t'); w.cube(11,1,1,M('hay_block_side','hay_block_top')); w.cube(14,1,2,M('barrel_side','barrel_top','barrel_bottom'))
for (x,z) in ((11,6),(13,6),(11,3),(13,3)): fence(w,x if x==13 else 13,1,z) if x==13 else None
for z in (3,7):
    for y in (1,2,3): fence(w,13,y,z)
for x in (11,12,13):
    for z in range(3,8): w.slab(x,4,z,VB+'spruce_planks')                       # lean-to roof, resting on the wall and the posts
for x in (11,12):
    for z in (4,5,6):
        for y in (1,2): logz(w,x,y,z)                                           # stacked firewood
w.cube(13,1,5,M('stripped_spruce_log','stripped_spruce_log_top'))              # chopping block
for (x,z,p) in ((-1,1,'fern_t'),(-1,5,'fern_t'),(11,-1,'fern_t'),(1,-2,'fern_t'),(16,4,'fern_t')): plant(w,x,1,z,'v2:'+p)
for z in (1,2,5,6): w.vine(0,2,z,'w'); w.vine(0,3,z,'w')
for x in (1,6,7,9): w.vine(x,2,8,'s') if x not in (2,3) else None
w.save('workshop_overworld2')

# ======================= Nether: the Collapsed Foundry =======================
n=B()
for x in range(-3,15):
    for z in range(-5,12): n.cube(x,0,z,M('netherrack') if (x*7+z*5)%6 else M('crimson_nylium_side','crimson_nylium','netherrack'))
BB=M('polished_blackstone_bricks'); CBB=M('cracked_polished_blackstone_bricks'); BAS=M('basalt_side','basalt_top'); GB=M('gilded_blackstone')
for x in range(0,11):
    for z in range(0,9): n.cube(x,0,z,M('polished_blackstone'))
PIL={(0,0),(5,0),(10,0),(0,8),(5,8),(10,8),(0,4),(10,4)}
for y in range(1,6):
    for x in range(0,11):
        for z in range(0,9):
            if x in (0,10) or z in (0,8):
                if (x,z) in PIL: n.cube(x,y,z,BAS); continue
                if y>=4 and (x*3+z*5+y)%4==0: continue                         # crumbled wall tops
                n.cube(x,y,z,GB if y==1 and (x+z)%4==0 else (CBB if (x*5+z*3+y)%4==0 else BB))
for (x,y,z) in list(n.cubes):
    if y==5 and (x,4,z) not in n.cubes: n.rm(x,5,z)
for x in (4,5,6):
    for y in (1,2,3): n.rm(x,y,0)                                                # wide doorway
n.stair(4,4,0,VB+'polished_blackstone_bricks','n') if False else None
for x in (4,6): n.stair(x,3,0,VB+'polished_blackstone_bricks','n')             # arch corners (upside-down)
n.cube(5,4,0,BB); n.cube(4,4,0,BB); n.cube(6,4,0,BB)
for x in (4,5,6): n.stair(x,0,-1,VB+'polished_blackstone','s')                 # the step up
for (x,z) in ((2,0),(8,0),(0,2),(0,6),(10,2),(10,6)):
    n.rm(x,3,z); n.at(x,3,z,(0,0,7) if z in (0,8) else (7,0,0),(16,16,9) if z in (0,8) else (9,16,16),{f:{'texture':VB+'iron_bars'} for f in ('north','south','east','west')})
for x in range(0,11): n.cube(x,5,4,BAS) if x not in (4,5,6,7) else None         # the roof beams left standing
n.cube(5,5,4,BAS); n.cube(4,5,4,BAS) if False else None
for z in range(0,9): n.cube(5,5,z,BAS) if z in (0,1,2,8,7) else None
# the casting pit: lava sunk in the floor, a nether-brick railing round it, a ladle hung over it on chains
for x in (4,5,6):
    for z in (3,4): n.rm(x,0,z); n.at(x,0,z,(0,0,0),(16,14,16),{'up':{'texture':'v2:lava_t'}})
for (x,z,arms) in ((3,2,('e','s')),(4,2,('e','w')),(5,2,('e','w')),(6,2,('e','w')),(7,2,('w','s')),(3,3,('n','s')),(7,3,('n','s')),(3,4,('n','s')),(7,4,('n','s')),(3,5,('n','e')),(4,5,('e','w')),(6,5,('e','w')),(7,5,('n','w'))):
    fence(n,x,1,z,arms,VB+'nether_bricks')
cauldron(n,5,3,4,'v2:lava_t')
n.at(5,4,4,(7.5,0,7.5),(8.5,16,8.5),{f:{'texture':VB+'chain','uv':[0,0,1,16]} for f in ('north','south','east','west')})
# the cracked crucible at the back, its nether-brick chimney built into the back wall
n.model(f'{O}/models/block/smelter3_cinderite.json',5,1,7)
for y in range(1,10): n.cube(5,y,9,M('nether_bricks'))
for y in range(1,9): n.cube(4,y,9,M('nether_bricks')) if y<4 else None
# storage alcove, desk and lights
n.chest(1,1,7); n.chest(2,1,7); n.cube(1,1,6,M('barrel_side','barrel_top','barrel_bottom')); n.cube(1,2,7,M('barrel_side','barrel_top_open','barrel_bottom')) if False else None
n.lectern(8,1,2); n.stair(9,1,1,VB+'polished_blackstone','e')
n.cube(9,1,7,M('magma')); n.cube(8,1,7,M('magma'))
for x in (2,8): n.lantern(x,4,4,VB+'soul_lantern')
n.lantern(1,4,4,VB+'soul_lantern') if False else None
# the collapsed corner tower and its rubble
for y in range(1,9):
    for (x,z) in ((10,0),(11,0),(10,-1),(11,-1)):
        if y<=6 or (x,z)==(11,-1): n.cube(x,y,z,BAS if (x,z) in ((11,-1),) else BB)
for (x,z,y) in ((12,1,1),(12,2,1),(11,3,1),(13,0,1)): n.cube(x,y,z,CBB)
n.slab(12,2,1,VB+'polished_blackstone_bricks'); n.slab(13,1,-1,VB+'polished_blackstone_bricks'); n.slab(11,1,2,VB+'polished_blackstone_bricks')
for (x,z) in ((-1,3),(-2,6),(12,6),(3,-3)): n.cross(x,1,z,VB+'crimson_roots')
n.save('workshop_nether2')

# ======================= End: the Void Observatory =======================
e=B()
PUR=M('purpur_block'); PP=M('purpur_pillar','purpur_pillar_top'); ESB=M('end_stone_bricks'); ES=M('end_stone')
for x in range(-6,15):
    for z in range(-6,15):
        d=(x-4)**2+(z-4)**2
        if d<=78: e.cube(x,0,z,ES if d>40 or (x*3+z)%7 else M('end_stone_bricks'))
        if d<=50 and (x*5+z*11)%23==0: e.cube(x,0,z,{'side':'v2:voidstone_ore','top':'v2:voidstone_ore','bottom':'v2:voidstone_ore'})
for x in range(-1,10):
    for z in range(-1,10):
        if (x-4)**2+(z-4)**2<=26: e.cube(x,1,z,ESB if (x-4)**2+(z-4)**2>17 else PUR)   # raised floor: purpur ringed with end stone bricks
for x in (3,4,5): e.stair(x,1,-2,VB+'end_stone_bricks','s')                      # the steps up
RING=[(4,-1),(8,0),(9,4),(8,8),(4,9),(0,8),(-1,4),(0,0)]
for (x,z) in RING:
    for y in range(2,7): e.cube(x,y,z,PP)
    e.cube(x,7,z,PUR)
    e.at(x,4,z,(7,0,-1) if z<4 else (7,0,16),(9,14,0) if z<4 else (9,14,17),{f:{'texture':VB+'end_rod','uv':[0,0,2,14]} for f in ('north','south','east','west','up')}) if (x,z) in ((4,-1),(4,9)) else None
for i,(x,z) in enumerate(RING):                                                  # the ring beam on top; part of it has fallen
    x2,z2=RING[(i+1)%8]
    steps=max(abs(x2-x),abs(z2-z))
    for k in range(1,steps):
        px=round(x+(x2-x)*k/steps); pz=round(z+(z2-z)*k/steps)
        if i in (4,5): continue
        e.cube(px,7,pz,PUR)
for (x,z) in ((4,0),(4,8),(0,4),(8,4)): e.slab(x,6,z,VB+'purpur_block',top=True) if False else None
# the telescope that stood in the middle: its stand still there, the lens gone
for y in (2,3): e.cube(4,y,4,PP)
e.model(f'{O}/models/block/telescope_broken.json',4,4,4) if False else None
_t=json.load(open(f'{O}/models/block/telescope2_broken.json'))
for el in _t['elements']:                                                       # the telescope, standing on the pillar, its lens long gone
    el=json.loads(json.dumps(el)); el['from']=[el['from'][0]+64,el['from'][1]+64,el['from'][2]+64]; el['to']=[el['to'][0]+64,el['to'][1]+64,el['to'][2]+64]
    if 'rotation' in el: o=el['rotation']['origin']; el['rotation']['origin']=[o[0]+64,o[1]+64,o[2]+64]
    e.els.append(el)
e.at(4,6,4,(1,1,7.2),(15,15,8.8),{'north':{'texture':'v2:void_lens2','uv':[2,1,14,13]},'south':{'texture':'v2:void_lens2','uv':[2,1,14,13]}}) if False else None
# desk, storage, the Void-bound smelter, crying obsidian where the lens burned through
e.model(f'{O}/models/block/smelter3_voidstone.json',7,2,6); e.chest(6,2,7); e.lectern(1,2,5); e.stair(2,2,6,VB+'purpur_block','w')
e.cube(6,1,2,M('crying_obsidian')); e.cube(7,1,3,M('crying_obsidian')) if False else None
for (x,z) in ((2,2),(6,2),(2,6)):
    e.at(x,2,z,(7,0,7),(9,15,9),{f:{'texture':VB+'end_rod','uv':[0,0,2,15]} for f in ('north','south','east','west')}|{'up':{'texture':VB+'end_rod','uv':[2,0,4,2]}})
# chorus growing on the island's edge
for (x,z,h) in ((-4,2,3),(12,6,4),(9,-3,2)):
    for y in range(1,1+h): e.cube(x,y,z,M('chorus_plant'))
    e.cube(x,1+h,z,M('chorus_flower'))
e.save('workshop_end2')
print('b8d ok')

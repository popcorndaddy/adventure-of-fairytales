"""Batch 10 pieces (owner, 31 Dec "Draw them"): Gear Fragments, Lost Blueprint, Old Cylinder, Herbal Tea; the six metal
patterns for other mods' metals; snow globes for the pack's other worlds. Built from approved art and vanilla textures.
Modded metal colours are close matches until they are checked against the jars on the PC. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/b9e.py').read())
from PIL import Image
O='/home/user/b1/v2'; VT='/home/user/refs/mca/assets/minecraft/textures/'

# ---------------- Gear Fragment: a broken third of the approved Emberbrass gear, worn, with verdigris ----------------
g=Image.open(f'{O}/tex/emberbrass_gear2.png').convert('RGBA'); w,h=g.size; k=w//16
frag=Image.new('RGBA',g.size,(0,0,0,0))
BREAK=[(0,9),(1,9),(2,8),(3,8),(4,9),(5,8),(6,7),(7,7),(8,6),(9,6),(10,5),(11,5),(12,4),(13,4),(14,3),(15,3)]   # jagged break line, hand placed
for y in range(h):
    for x in range(w):
        bx,by=x//k,y//k; edge=dict(BREAK)[bx]
        if by>=edge:
            p=g.getpixel((x,y))
            if p[3]>0:
                r,gg,b,a=p; frag.putpixel((x,y),(int(r*0.82),int(gg*0.78),int(b*0.74),a))       # dulled with age
for bx,by in BREAK:                                                                             # the fresh break: bright metal
    for dy in range(k):
        for dx in range(k):
            x,y=bx*k+dx,by*k+dy
            if frag.getpixel((x,y))[3]>0: frag.putpixel((x,y),(255,214,140,255))
for bx,by in ((3,12),(4,12),(10,9),(11,10),(6,13)):                                             # verdigris spots
    for dy in range(k):
        for dx in range(k):
            x,y=bx*k+dx,by*k+dy
            if frag.getpixel((x,y))[3]>0: frag.putpixel((x,y),(92,150,120,255) if (dx+dy)%2==0 else (70,120,96,255))
frag.save(f'{O}/tex/gear_fragment.png')

# ---------------- Lost Blueprint: vanilla's map, turned to blueprint blue, with a press shape drawn on it ----------------
m=Image.open(VT+'item/map.png').convert('RGBA')
BLUE=['0e2a5c','163a7a','1e4a94','2a5cae','3a70c4','5288d4','74a4e2','a8c8f0']
cols=sorted(set(p for p in m.getdata() if p[3]>0),key=lambda c:sum(c[:3])); n=len(cols)
lut={c:hx(BLUE[min(7,int(i*8/n))]) for i,c in enumerate(cols)}
bp=Image.new('RGBA',(16,16),(0,0,0,0))
for y in range(16):
    for x in range(16):
        p=m.getpixel((x,y))
        if p[3]>0: bp.putpixel((x,y),lut[p])
for x,y in ((5,4),(6,4),(7,4),(8,4),(9,4),(10,4),(5,5),(10,5),(5,6),(7,6),(8,6),(10,6),(5,7),(7,7),(8,7),(10,7),
            (5,8),(10,8),(5,9),(6,9),(7,9),(8,9),(9,9),(10,9),(7,10),(8,10),(4,12),(5,12),(6,12),(9,12),(10,12),(11,12)):
    bp.putpixel((x,y),(232,242,255,255))                                                       # white drawing of a press shape and notes
bp.save(f'{O}/tex/lost_blueprint.png')

# ---------------- Old Cylinder: tarnished brass, a grey note, a crack ----------------
TARN=['2e1e10','42301a','5a4426','6e5630','86683a','9c7c48','b29460','c8ac7c']
oc=Image.new('RGBA',(16,16),(0,0,0,0)); P=lambda x,y,r,t: oc.putpixel((x,y),hx(r[t]))
for y,t in {5:6,6:7,7:5,8:4,9:3,10:2}.items():
    for x in range(3,13): P(x,y,TARN,t)
for x in range(4,12): P(x,4,TARN,2); P(x,11,TARN,0)
for x,y in ((4,6),(11,6),(10,8)): P(x,y,TARN,7)
for x,y in ((4,7),(11,7),(10,9)): P(x,y,TARN,3)
GREY=['2a2a30','3c3c44','505058','66666e']
for y in (5,6,7,8): P(8,y,GREY,1)
P(9,5,GREY,1); P(6,8,GREY,2); P(7,8,GREY,1); P(6,9,GREY,0); P(7,9,GREY,0)
for x,y in ((5,6),(5,7),(6,7)): P(x,y,TARN,0)                                                  # a crack
for y,t in ((5,3),(6,4),(7,3),(8,2),(9,2),(10,1)): P(2,y,TARN,t)
for y,t in ((6,2),(7,1),(8,1),(9,1)): P(1,y,TARN,t)
for y,t in ((5,4),(6,6),(7,4),(8,5),(9,3),(10,2)): P(13,y,TARN,t)
for y in (5,7,9): P(14,y,TARN,3)
oc.save(f'{O}/tex/old_cylinder.png')

# ---------------- Herbal Tea ----------------
sprite('tea_herbal',CUP,{'i':POR,'q':['3a3410','524a18','6c6222','887c2e','a2963c','b8ae52','ccc46e','dcd890']})

# ---------------- other mods' metals: the six approved patterns in each metal's colours ----------------
src=open('/home/user/b1/b9a.py').read()
exec(src[src.index('def grid('):src.index('# ---------------- the six')])                    # grid() and recolour()
exec(src[src.index('def canvas(fill)'):src.index('T={}')])                                    # the six hand-drawn patterns
def ramp_of(path,extra_dark=2):
    im=Image.open(path).convert('RGBA'); c=sorted(set(p[:3] for p in im.getdata() if p[3]>0),key=lambda c:sum(c)); n=len(c)
    pick=[c[min(n-1,int(i*(n-1)/5))] for i in range(6)]
    d1=tuple(int(v*0.62) for v in pick[0]); d0=tuple(int(v*0.42) for v in pick[0])
    return ['%02x%02x%02x'%t for t in (d0,d1)+tuple(pick)]
def ramp_hex(base):
    b=hx(base); d=(30,24,36); l=(255,250,236); out=[]
    for t in (0.6,0.42,0.24,0.08): out.append('%02x%02x%02x'%tuple(int(b[i]*(1-t)+d[i]*t) for i in range(3)))
    for t in (0.14,0.32,0.52,0.74): out.append('%02x%02x%02x'%tuple(int(b[i]*(1-t)+l[i]*t) for i in range(3)))
    return out
CR='/tmp/refz/assets/create/textures/block/'
MOD={'brass (Create)':ramp_of(CR+'brass_block.png'),'zinc (Create)':ramp_of(CR+'zinc_block.png'),
     'cobalt (Tinkers\')':ramp_hex('2c62c8'),'manyullyn (Tinkers\')':ramp_hex('8a4ab8'),
     'ironwood (Twilight)':ramp_hex('7a7446'),'knightmetal (Twilight)':ramp_hex('b8c89a'),
     'zanite (Aether)':ramp_hex('7a52d8'),'gravitite (Aether)':ramp_hex('d27ae0'),
     'silver (Ice and Fire)':ramp_hex('c4ccd6'),'dragonsteel (Ice and Fire)':ramp_hex('8a2a22')}
PATS={'plating':PLATING,'riveted':RIVET,'check':CHECK,'tiles':TILES,'pillar':PILLAR}
def F(t,uv=(0,0,16,16)): return {'texture':t,'uv':list(uv)}
for name,ramp in MOD.items():
    key=name.split(' ')[0]
    for p,rows_ in PATS.items(): grid(rows_,ramp,f'mm_{key}_{p}')
    VT='/home/user/refs/mca/assets/minecraft/textures/block/'; recolour('cut_copper.png',ramp[1:],f'mm_{key}_cut'); VT='/home/user/refs/mca/assets/minecraft/textures/'
    grid(PTOP,ramp,f'mm_{key}_ptop')
    for p in ('plating','riveted','cut','check','tiles'):
        json.dump({'textures':{'a':f'v2:mm_{key}_{p}'},'elements':[{'from':[0,0,0],'to':[16,16,16],'faces':{f:F('#a') for f in ALL}}]},open(f'{O}/models/block/mm_{key}_{p}.json','w'))
    json.dump({'textures':{'s':f'v2:mm_{key}_pillar','t':f'v2:mm_{key}_ptop'},'elements':[{'from':[0,0,0],'to':[16,16,16],
               'faces':{f:F('#t' if f in ('up','down') else '#s') for f in ALL}}]},open(f'{O}/models/block/mm_{key}_pillar.json','w'))

# ---------------- snow globes of the pack's other worlds ----------------
def recol(src_,ramp,name):
    VT0=globals()['VT']; im=Image.open(VT0+src_).convert('RGBA').crop((0,0,16,16)); im.save('/tmp/_r.png')
    cols=sorted(set(p for p in im.getdata() if p[3]>0),key=lambda c:sum(c[:3])); n=len(cols)
    lut={c:hx(ramp[min(len(ramp)-1,int(i*len(ramp)/n))]) for i,c in enumerate(cols)}
    out=Image.new('RGBA',(16,16),(0,0,0,0))
    for y in range(16):
        for x in range(16):
            p=im.getpixel((x,y))
            if p[3]>0: out.putpixel((x,y),lut[p][:3]+(p[3],))
    out.save(f'{O}/tex/{name}.png'); return 'v2:'+name
TX.update({'tfleaf':recol('block/oak_leaves.png',['0e1e10','142a16','1c381c','244622','2e5428','3a6432','4a7640','5e8a50'],'g_tf_leaves'),
           'tfground':recol('block/grass_block_top.png',['1a2a14','223619','2a421e','324e24','3c5a2c','486834','567840','688a50'],'g_tf_grass'),
           'ag':recol('block/grass_block_top.png',['3e6e6a','4a7e78','568e86','62a094','70b0a2','80c0b0','94d0c0','acdece'],'g_aether_grass'),
           'holy':recol('block/stone.png',['8a8e98','9a9ea8','aaaeb6','b8bcc4','c6cad0','d2d6dc','dee2e6','eaedf0'],'g_holystone'),
           'cloud':'minecraft:block/white_wool','gold':recol('block/oak_leaves.png',['6a4a0a','8a640e','a87e14','c69a1e','dcb030','eec848','f8dc6a','fff0a0'],'g_golden_leaves'),
           'scarlet':recol('block/iron_block.png',['5a0a10','7a1018','9a1820','b82430','d23440','e44a52','f06a6e','fa9a9a'],'g_scarlet'),
           'azure':recol('block/iron_block.png',['0a2a5a','10387a','184a9a','2460b8','3478d2','4a90e4','6aa8f0','9ac8fa'],'g_azure'),
           'mag':recol('block/deepslate_tiles.png',['1a1418','241c22','2e242c','382c36','423440','4e3e4a','5a4856','685464'],'g_magnetic'),
           'comb':'minecraft:block/honeycomb_block','honey':'minecraft:block/honey_block_top','sculk':'minecraft:block/sculk',
           'sensor':'minecraft:block/sculk_sensor_top','dtile':'minecraft:block/deepslate_tiles','glow':flat('g_firefly',['f8f070']*8,0),
           'mush':'minecraft:block/red_mushroom_block','stem':'minecraft:block/dark_oak_log','amber':flat('g_amber',['f0a030']*8,0)})
def tftree(x,z,h):
    return [A((x-0.5,4.25,z-0.5),(x+0.5,4.25+h*0.55,z+0.5),'stem')]+[A((x-w,y,z-w),(x+w,y+1,z+w),'tfleaf') for w,y in ((2,4.25+h*0.5),(1.4,4.25+h*0.75))]
WORLDS={
 'twilight':('tfground',tftree(6.2,7.2,6)+[A((9,4.25,9),(10,5.5,10),'stem'),A((8.25,5.5,8.25),(10.75,6.25,10.75),'mush'),
             A((9.5,7.5,6),(9.9,7.9,6.4),'glow'),A((6.8,10.5,10),(7.2,10.9,10.4),'glow'),A((10.5,9,8.5),(10.9,9.4,8.9),'glow')]),
 'aether':('cloud',[A((5.5,5.25,5.5),(10.5,6.75,10.5),'holy'),A((6,4.5,6),(10,5.25,10),'holy'),A((7,3.9,7),(9,4.5,9),'holy'),
             A((5.5,6.75,5.5),(10.5,7.25,10.5),'ag'),A((7.6,7.25,7.6),(8.4,9.5,8.4),'stem'),A((6.4,9.5,6.4),(9.6,10.75,9.6),'gold'),
             A((7,10.75,7),(9,11.5,9),'gold')]),
 'alexs_caves':('mag',[A((5.5,4.25,5.5),(6.75,9.5,6.75),'scarlet'),A((9.25,4.25,6),(10.5,8,7.25),'azure'),A((7.25,4.25,9.25),(8.5,7.25,10.5),'scarlet'),
             A((10,4.25,9.5),(10.75,6.25,10.25),'azure'),A((5.8,9.5,5.8),(6.45,10.25,6.45),'azure'),A((9.55,8,6.3),(10.2,8.75,6.95),'scarlet')]),
 'bumblezone':('comb',[A((5,4.25,5.5),(8,6.25,8.5),'comb'),A((5.5,6.25,6),(7.5,7.25,8),'comb'),A((8.5,4.2,8.5),(11,4.3,11),'honey',faces=('up',)),
             A((9.5,4.25,5.5),(10.5,7.5,6.5),'comb'),A((9.25,7.5,5.25),(10.75,8.25,6.75),'honey'),A((6.5,9,9.5),(7.5,9.75,10.5),'amber')]),
 'otherside':('sculk',[A((5.5,4.25,5.5),(7,9,7),'dtile'),A((9.5,4.25,6),(10.75,7.5,7.25),'dtile'),A((7.5,4.25,9.25),(9,5.25,10.75),'sensor'),
             A((7.9,5.25,9.65),(8.1,6.5,9.85),'sensor'),A((8.5,5.25,10.15),(8.7,6.25,10.35),'sensor'),A((9.75,7.5,6.25),(10.5,7.75,7),'sculk')])}
for n,(ground,scene) in WORLDS.items(): globe3(n,ground,scene)
print('b10 ok')

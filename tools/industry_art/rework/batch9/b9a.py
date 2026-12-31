"""Batch 9, part 1: building blocks. Metal Cutter family (plating, riveted, cut, checker plate, tiles, pillar) drawn once
by hand and given each metal's own 8-tone ramp; grates, catwalks, railings and catwalk stairs; Resonant Slate from
vanilla deepslate recoloured, with hand-placed resonance veins; framed glass and lamps in our metals; the Metal Cutter
from vanilla's stonecutter. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
from PIL import Image
O='/home/user/b1/v2'; VT='/home/user/refs/mca/assets/minecraft/textures/block/'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
M={'iron':     ['56565c','6e6e74','8a8a8e','a4a4a6','b9b9b9','cfcfcf','e2e2e2','f6f6f6'],      # from vanilla's iron block, deepened for edges
   'copper':   ['4a2218','6a3022','904931','a75a40','c26b4c','d67b5b','e3826c','f0a48c'],      # from vanilla's copper block
   'gold':     ['7a4e12','a06a1a','cc8e27','f9bd23','ffd83e','ffec4f','fffd90','feffbd'],      # from vanilla's gold block
   'emberbrass':['5a1e0c','7a2a10','983a14','b8581e','d87a2c','ec9e40','ffb03a','ffe6a8'],      # from our Emberbrass ingot
   'moonsilver':['2c3260','3d4577','525b90','6b76a8','8893bf','a6b1d4','c4cde6','dfe8ff'],
   'steel':    ['1c2029','262c38','343c4a','465060','5a6676','74818f','98a5b2','cfd9e0'],
   'runesteel':['121418','1c1e26','282a36','353847','444a5c','5a6178','7c86a0','a8b0c8']}
RUNE=['3a2a64','5b478e','8064b6','a890dc','d6c8f2']
SLATE=['141420','1c1d2b','262738','303249','3b3e59','4a4e6c','5f6585','7b83a0']
RES=['262a55','34407a','4a5ba8','6b7fd6','8fb4ec','9fe6f2']
GLOW=['3a0c04','6e1a06','a8300a','d8500e','f57a1a','ffa630','ffd060','fff0a0']
DIMG=['1e120c','2c1a10','3a2414','4a2e18','5a3a20','6a4628','7c5634','8e6844']

def grid(rows,ramp,name,over=None):
    im=Image.new('RGBA',(16,16),(0,0,0,0))
    assert len(rows)==16,(name,len(rows))
    for y,r in enumerate(rows):
        assert len(r)==16,(name,y,r)
        for x,c in enumerate(r):
            if c!='.': im.putpixel((x,y),hx(ramp[int(c)]))
    if over: over(im)
    im.save(f'{O}/tex/{name}.png'); return 'v2:'+name
def recolour(src,ramp,name,over=None,alpha=None):
    """Take a vanilla texture and give it a new ramp, tone for tone (by brightness rank), as the owner asks."""
    im=Image.open(VT+src).convert('RGBA'); px=[p for p in im.getdata() if p[3]>0]
    cols=sorted(set(px),key=lambda c:0.3*c[0]+0.59*c[1]+0.11*c[2]); n=len(cols)
    lut={c:hx(ramp[min(len(ramp)-1,int(i*len(ramp)/n))]) for i,c in enumerate(cols)}
    out=Image.new('RGBA',im.size,(0,0,0,0))
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            p=im.getpixel((x,y))
            if p[3]>0: out.putpixel((x,y),lut[p][:3]+(p[3] if alpha is None else alpha,))
    if over: over(out)
    out.save(f'{O}/tex/{name}.png'); return 'v2:'+name

# ---------------- the six Metal Cutter patterns, drawn by hand once ----------------
def canvas(fill): return [[fill]*16 for _ in range(16)]
def bevel(g,hi='7',hi2='6',lo='2',lo2='1',corner='0'):
    for i in range(16): g[0][i]=hi; g[i][0]=hi; g[15][i]=lo2; g[i][15]=lo2
    for i in range(1,15): g[1][i]=hi2; g[i][1]=hi2; g[14][i]=lo; g[i][14]=lo
    g[0][15]=hi2; g[15][0]=lo; g[15][15]=corner; g[1][14]=lo; g[14][1]=hi2
def stamp(g,x,y,rows):
    for dy,r in enumerate(rows):
        for dx,c in enumerate(r):
            if c!='.': g[y+dy][x+dx]=c
def rows(g): return [''.join(r) for r in g]
SCREW=["75","53",".1"]                        # a flat screw head: lit top-left, shadow cast down-right
DOME=[".6.","675","542",".21"]               # a raised rivet: dome lit top-left, shadow below
# Plating: two brushed plates with a seam, corner screws, a scratch and a dent
g=canvas('5'); bevel(g)
BR=["555555555555","555666555555","555555555445","544455555555","555555566655","555555555555",
    "555555555555","555555555555","555555555555","555444555555","555555556665","555555555555"]
for y,r in enumerate(BR):
    for x,c in enumerate(r): g[2+y][2+x]=c
for x in range(2,14): g[8][x]='3'; g[9][x]='6'                     # seam between the two plates
for x,y in ((3,3),(11,3),(3,11),(11,11)): stamp(g,x,y,SCREW)
for x,y in ((8,4),(9,5),(10,6)): g[y][x]='7'                       # a bright scratch
g[12][7]='3'; g[12][8]='4'; g[13][7]='6'                           # a small dent
PLATING=rows(g)
# Riveted: four plates on lapped seams, rivets that stand proud with their own shadow
g=canvas('4'); bevel(g)
NO=["4454544544454545","5444454445445444","4544444544544454","4445454444445445"]
for y in range(2,14):
    for x in range(2,14): g[y][x]=NO[y%4][x]
for i in range(2,14): g[i][7]='2'; g[i][8]='6'; g[7][i]='2'; g[8][i]='6'
g[7][7]='1'; g[8][8]='7'
for x in (2,10):
    for y in (2,10): stamp(g,x,y,DOME)
for x,y in ((5,2),(2,5),(12,5),(5,12)): stamp(g,x,y,["67","42"])  # smaller rivets between
RIVET=rows(g)
# Checker plate: raised lozenges in alternating rows, each lit on top and shadowed below
g=canvas('4'); bevel(g)
for y in range(2,14):
    for x in range(2,14):
        if (x*7+y*3)%11==0: g[y][x]='3'
        elif (x*5+y*9)%13==0: g[y][x]='5'
UP=[(2,0,'7'),(1,1,'6'),(0,2,'6'),(3,0,'2'),(2,1,'2'),(1,2,'2'),(0,3,'3')]
DN=[(0,0,'7'),(1,1,'6'),(2,2,'6'),(0,1,'2'),(1,2,'2'),(2,3,'2'),(3,2,'3')]
for j,y in enumerate((2,6,10)):
    for i,x in enumerate((2,6,10)):
        for dx,dy,c in (UP if (i+j)%2==0 else DN):
            if 2<=x+dx<=13 and 2<=y+dy<=13: g[y+dy][x+dx]=c
CHECK=rows(g)
TA=["7776","7543","7432","6321"]; TB=["6665","6432","6321","5210"]
LAY=["ABAA","BAAB","AABA","ABAB"]
TILES=[''.join((TA if LAY[ty][tx]=='A' else TB)[r] for tx in range(4)) for ty in range(4) for r in range(4)]
TILES[6]=TILES[6][:9]+'6'+TILES[6][10:]                                   # one scratched tile
# Pillar: fluted shaft between two riveted collars
g=canvas('4')
for y in range(16):
    for x in range(16): g[y][x]='642'[x%3] if x<15 else '2'
    g[y][0]='7'
for y in (0,13): 
    for x in range(16): g[y][x]='7'; g[y+1][x]='5'; g[y+2][x]='2'
    for x in (2,7,12): stamp(g,x,y,["76","53"])
for x,y in ((3,6),(6,9),(9,5),(12,10)): g[y][x]='7'                 # light catching the flute edges
g[8][4]='3'; g[8][5]='3'; g[9][4]='5'                               # a knock in the metal
PILLAR=rows(g)
g=canvas('4'); bevel(g)
for i in range(3,13): g[3][i]='2'; g[i][3]='2'; g[12][i]='6'; g[i][12]='6'
for y in range(4,12):
    for x in range(4,12): g[y][x]='5' if (x+y)%5 else '4'
stamp(g,6,6,["7665","6554","5443","4332"])                         # centre boss
for x,y in ((4,4),(10,4),(4,10),(10,10)): stamp(g,x,y,["75","53"])
PTOP=rows(g)
T={}
for m,ramp in M.items():
    T[m+'_plating']=grid(PLATING,ramp,f'mc_{m}_plating')
    T[m+'_riveted']=grid(RIVET,ramp,f'mc_{m}_riveted')
    T[m+'_check']=grid(CHECK,ramp,f'mc_{m}_check')
    T[m+'_tiles']=grid(TILES,ramp,f'mc_{m}_tiles')
    T[m+'_pillar']=grid(PILLAR,ramp,f'mc_{m}_pillar'); T[m+'_ptop']=grid(PTOP,ramp,f'mc_{m}_pillar_top')
    T[m+'_cut']=recolour('cut_copper.png',ramp[1:],f'mc_{m}_cut')
def rune_marks(im):                                                       # Runesteel's own mark: violet rune lines in the plate
    for x,y,c in ((6,5,2),(7,5,3),(8,5,2),(7,6,3),(7,7,4),(6,8,2),(8,8,2),(7,9,3),(7,10,2)): im.putpixel((x,y),hx(RUNE[c]))
grid(PLATING,M['runesteel'],'mc_runesteel_plating',rune_marks)

# ---------------- grates, catwalk, railing ----------------
GRATE=["7777777777777776","6..5..5..5..5..3","5..4..4..4..4..2","6556556556556553","6..5..5..5..5..3","5..4..4..4..4..2",
       "6556556556556553","6..5..5..5..5..3","5..4..4..4..4..2","6556556556556553","6..5..5..5..5..3","5..4..4..4..4..2",
       "6556556556556553","6..5..5..5..5..3","5..4..4..4..4..2","5333333333333321"]
for m in ('iron','copper','gold','emberbrass','moonsilver','steel'): T[m+'_grate']=grid(GRATE,M[m],f'mc_{m}_grate')
BEAM=["6666666666666665","5444444444444443","4333333333333332","3222222222222221"]+["................"]*12   # 16 x 4 beam faces
T['beam']=grid(BEAM,M['iron'],'mc_iron_beam')
POST=["76","65","65","64","65","65","64","65","65","64","65","65","64","65","65","53"]
POST=[p+'.'*14 for p in POST]; T['post']=grid(POST,M['iron'],'mc_iron_post')

# ---------------- Resonant Slate: vanilla deepslate set, recoloured, with resonance veins ----------------
def veins(pts):
    def f(im):
        for x,y,c in pts: im.putpixel((x,y),hx(RES[c]))
    return f
VEIN=[(3,4,2),(4,5,3),(5,5,4),(6,6,3),(11,9,2),(12,10,3),(12,11,5),(13,12,3),(7,13,2)]
S={}
S['raw']=recolour('deepslate.png',SLATE,'rslate',veins(VEIN))
S['raw_top']=recolour('deepslate_top.png',SLATE,'rslate_top',veins([(5,6,3),(6,7,4),(10,10,3),(11,10,2)]))
S['cobbled']=recolour('cobbled_deepslate.png',SLATE,'rslate_cobbled')
S['polished']=recolour('polished_deepslate.png',SLATE,'rslate_polished')
S['bricks']=recolour('deepslate_bricks.png',SLATE,'rslate_bricks')
S['tiles']=recolour('deepslate_tiles.png',SLATE,'rslate_tiles')
def chis(im):                                                             # a tuning-fork mark, our signature, in resonance blue
    for x,y,c in ((6,3,3),(9,3,3),(6,4,4),(9,4,4),(6,5,4),(9,5,4),(6,6,4),(9,6,4),(6,7,3),(7,7,4),(8,7,4),(9,7,3),(7,8,5),(8,8,5),(7,9,3),(8,9,3),(7,10,2),(8,10,2),(7,11,2),(8,11,2)):
        im.putpixel((x,y),hx(RES[c]))
S['chiseled']=recolour('chiseled_deepslate.png',SLATE,'rslate_chiseled',chis)

# ---------------- framed glass and lamps ----------------
FRAME=["7777777777777776","7666666666666653","76............53","76............53","76............53","76............53",
       "76............53","76............53","76............53","76............53","76............53","76............53",
       "76............53","76............53","6544444444444432","4322222222222221"]
glass=Image.open(VT+'glass.png').convert('RGBA')
def glass_in(im):
    for y in range(2,14):
        for x in range(2,14):
            p=glass.getpixel((x,y))
            if p[3]>0 and (x,y) not in ((2,2),(13,13)): im.putpixel((x,y),(228,236,240,110))
    for p in ((3,1),(12,1)): im.putpixel(p,hx('ffffff'))
for m in ('iron','copper','gold','emberbrass','moonsilver','steel'):
    T[m+'_glass']=grid(FRAME,M[m],f'mc_{m}_framed_glass',glass_in)
lamp_off=Image.open(VT+'redstone_lamp.png').convert('RGBA'); lamp_on=Image.open(VT+'redstone_lamp_on.png').convert('RGBA')
def lamp_in(src,ramp):
    cols=sorted(set(p for p in src.getdata()),key=lambda c:sum(c[:3])); n=len(cols)
    lut={c:hx(ramp[min(7,int(i*8/n))]) for i,c in enumerate(cols)}
    def f(im):
        for y in range(2,14):
            for x in range(2,14): im.putpixel((x,y),lut[src.getpixel((x,y))])
    return f
for m in ('iron','copper','emberbrass','moonsilver'):
    T[m+'_lamp']=grid(FRAME,M[m],f'mc_{m}_lamp',lamp_in(lamp_off,DIMG))
    T[m+'_lamp_on']=grid(FRAME,M[m],f'mc_{m}_lamp_on',lamp_in(lamp_on,GLOW))

TRIM=["7777777777777776","5333333333333332"]+["................"]*14
T['trim']=grid(TRIM,M['emberbrass'],'metal_cutter_trim')
print('textures ok')

# ---------------- models ----------------
def F(t,uv=(0,0,16,16),rot=0):
    f={'texture':t,'uv':list(uv)}
    if rot: f['rotation']=rot
    return f
ALL=('north','south','east','west','up','down')
def cube(side,top=None,bottom=None):
    return [{'from':[0,0,0],'to':[16,16,16],'faces':{f:F('#'+(top if f=='up' and top else bottom if f=='down' and bottom else side)) for f in ALL}}]
def save(n,E,tex):
    json.dump({'textures':tex,'elements':E},open(f'{O}/models/block/{n}.json','w'))
for k,v in T.items():
    if k.endswith(('_plating','_riveted','_check','_tiles','_cut','_grate','_glass','_lamp','_lamp_on')):
        save('mc_'+k,cube('a'),{'a':v})
    if k.endswith('_pillar'):
        m=k[:-7]; save('mc_'+k,cube('s','t','t'),{'s':v,'t':T[m+'_ptop']})
for k,v in S.items():
    if k!='raw_top': save('rslate_'+k,cube('a'),{'a':v})
save('rslate_raw',cube('s','t','t'),{'s':S['raw'],'t':S['raw_top']})

beam=lambda lo,hi,rot=0: {'from':list(lo),'to':list(hi),'faces':{f:F('#b',(0,0,16 if f in('up','down') else hi[0]-lo[0] if hi[0]-lo[0]>2 else 16,2 if f in ('north','south','east','west') else 3),rot) for f in ALL}}
def bm(lo,hi):                              # a square beam, faces cut from the beam strip for their own length
    L=[hi[i]-lo[i] for i in range(3)]
    fac={}
    for f in ALL:
        w={'north':L[0],'south':L[0],'east':L[2],'west':L[2],'up':L[0],'down':L[0]}[f]
        h={'north':L[1],'south':L[1],'east':L[1],'west':L[1],'up':L[2],'down':L[2]}[f]
        if w>=h: fac[f]=F('#b',(0,0,min(16,w),min(4,max(1,h))))
        else: fac[f]=F('#b',(0,0,min(16,h),min(4,max(1,w))),90)
    return {'from':list(lo),'to':list(hi),'faces':fac}
def catwalk(m):
    E=[{'from':[1.5,0.75,1.5],'to':[14.5,1.5,14.5],'faces':{'up':F('#g',(1.5,1.5,14.5,14.5)),'down':F('#g',(1.5,1.5,14.5,14.5))}}]
    for lo,hi in (((0,0,0),(16,2,1.5)),((0,0,14.5),(16,2,16)),((0,0,1.5),(1.5,2,14.5)),((14.5,0,1.5),(16,2,14.5)),((7.25,0,1.5),(8.75,1,14.5))):
        E.append(bm(lo,hi))
    save(f'catwalk_{m}',E,{'g':T[m+'_grate'],'b':T['beam']})
def railing(m):
    E=[]
    for x in (0,7,14): E.append(bm((x,0,0),(x+2,13.5,2)))
    E.append(bm((0.5,11.5,0.25),(15.5,13,1.75))); E.append(bm((2,6,0.5),(14,7.5,1.5)))
    for x in (3.5,5,10,11.5): E.append(bm((x,1,0.75),(x+0.75,6,1.25)))              # balusters on the lower half
    save(f'railing_{m}',E,{'b':T['beam']})
def stairs(m):
    E=[]
    for i in range(4):
        y=i*4+3; z0=12-i*4
        E.append({'from':[1.5,y,z0],'to':[14.5,y+1,z0+4],'faces':{'up':F('#g',(1.5,z0,14.5,z0+4)),'down':F('#g',(1.5,z0,14.5,z0+4)),
                  'north':F('#b',(0,0,13,1)),'south':F('#b',(0,0,13,1))}})
    for x in (0,14.5):
        E.append({'from':[x,7,-3.3],'to':[x+1.5,9,19.3],'rotation':{'origin':[8,8,8],'axis':'x','angle':45},
                  'faces':{f:F('#b',(0,0,16,2)) for f in ALL}})                       # the two stringers
    save(f'catwalk_stairs_{m}',E,{'g':T[m+'_grate'],'b':T['beam']})
for m in ('iron','copper'): catwalk(m); railing(m); stairs(m)

# Metal Cutter: a two-block bench (owner, 31 Dec). A steel table with a saw blade rising through a slot in the right half,
# a bench vise on the left half, a crank wheel that raises the blade, Emberbrass trims, braced legs and a shelf of offcuts.
def BX(lo,hi,tex,uv=None,faces=ALL,rot=None):
    e={'from':list(lo),'to':list(hi),'faces':{f:F('#'+tex,uv or (0,0,16,16)) for f in faces}}
    if rot: e['rotation']=rot
    return e
def auto(lo,hi,tex):          # faces cut to their own size from the texture, so nothing stretches
    L=[hi[i]-lo[i] for i in range(3)]; fac={}
    for f in ALL:
        w,h={'north':(L[0],L[1]),'south':(L[0],L[1]),'east':(L[2],L[1]),'west':(L[2],L[1]),'up':(L[0],L[2]),'down':(L[0],L[2])}[f]
        fac[f]=F('#'+tex,(0,0,min(16,w),min(16,h)))
    return {'from':list(lo),'to':list(hi),'faces':fac}
BENCH=[]
BENCH.append(auto((0,12,1),(16,14,15),'top')); BENCH.append(auto((16,12,1),(32,14,15),'top'))                  # table top, two halves
BENCH[0]['faces']['up']=F('#top'); BENCH[1]['faces']['up']=F('#topslot')
for x0,x1 in ((0,16),(16,32)):
    BENCH.append(auto((x0,11,0.5),(x1,12.5,1),'trim')); BENCH.append(auto((x0,11,15),(x1,12.5,15.5),'trim'))   # brass edge bands, front and back
BENCH.append(auto((-0.5,11,1),(0,12.5,15),'trim')); BENCH.append(auto((32,11,1),(32.5,12.5,15),'trim'))
for x,z in ((1,2),(1,12),(29,2),(29,12)): BENCH.append(auto((x,0,z),(x+2,12,z+2),'leg'))                    # four legs
for x0,x1 in ((3,16),(16,29)):
    for z0 in (2.5,12.5): BENCH.append(auto((x0,9,z0),(x1,10.5,z0+1),'leg'))                                  # rails under the top
    BENCH.append(auto((x0,3,3),(x1,4,13),'shelf'))                                                             # lower shelf
for x,z in ((1.25,4),(29.25,4)): BENCH.append(auto((x,3,z),(x+1.5,4,z+8),'leg'))                             # shelf bearers
BENCH.append(auto((5,4,5),(9,5,10),'ingot')); BENCH.append(auto((6,5,6),(10,6,9),'ingot'))                     # offcut plates on the shelf
BENCH.append(auto((20,4,4.5),(26,4.75,11),'plate'))
# the blade, standing up through the slot, with its guard and the crank that raises it
BENCH.append({'from':[24.5,10,2],'to':[24.5,22,14],'faces':{'east':F('#blade',(1,1,15,15)),'west':F('#blade',(1,1,15,15))}})
BENCH.append(auto((22.5,14,7),(26.5,15,9),'leg'))                                                               # arbor housing on the top
BENCH.append(auto((26,6,0),(30,10,0.75),'wheel')); BENCH.append(auto((27.5,7.5,-0.75),(28.5,8.5,0),'trim'))    # crank wheel on the front apron
BENCH.append(auto((28.75,8.75,-1.5),(29.5,9.5,-0.75),'leg'))
BENCH.append(auto((17,6,0.75),(29,10,1.5),'apron')); BENCH.append(auto((3,6,0.75),(15,10,1.5),'apron'))         # front aprons
# the bench vise on the left half
BENCH.append(auto((4,14,4),(10,16,12),'leg'))                                                                   # body
BENCH.append(auto((3,14,4),(4,18,12),'jaw')); BENCH.append(auto((10,14,4),(11,18,12),'jaw'))                    # two jaws
BENCH.append(auto((11,15.5,7.5),(15,16.5,8.5),'trim'))                                                          # screw
BENCH.append(auto((14.5,14.5,5),(15.25,17.5,11),'trim'))                                                        # T-handle
BENCH.append(auto((4.5,14.25,7),(9.5,15.5,9),'plate'))                                                          # a plate held in it
BT={'top':T['steel_plating'],'topslot':'v2:mcb_slot','trim':'v2:mc_emberbrass_plating','leg':T['steel_pillar'],
    'shelf':'minecraft:block/spruce_planks','ingot':T['iron_plating'],'plate':T['copper_plating'],'blade':'v2:mcb_blade',
    'wheel':T['steel_riveted'],'apron':T['steel_riveted'],'jaw':T['steel_check']}
def slot(im):                                             # the top of the right half: plating with the blade slot cut through
    src=Image.open(f'{O}/tex/mc_steel_plating.png').convert('RGBA'); im.paste(src)
    for y in range(3,13): im.putpixel((8,y),hx(M['steel'][0])); im.putpixel((7,y),hx(M['steel'][2])); im.putpixel((9,y),hx(M['steel'][6]))
grid(["................"]*16,M['steel'],'mcb_slot',slot)
VT0=VT; VT=O+'/tex/'; recolour('tf2_blade.png',['3c4450','5a6676','7c8896','a0abb6','c2ccd4','dfe6ec','f4f8fb','ffffff'],'mcb_blade'); VT=VT0
save('metal_cutter',BENCH,BT)
save('metal_cutter_left',[e for e in BENCH if e['to'][0]<=16.01],BT)
R=[json.loads(json.dumps(e)) for e in BENCH if e['from'][0]>=15.99]
for e in R: e['from'][0]-=16; e['to'][0]-=16
save('metal_cutter_right',R,BT)
print('models ok')

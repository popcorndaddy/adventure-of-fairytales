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
PLATING=["7777777777777776","7666666666666653","7655555555555432","7655554455555432","7655555555555432","7654455555555432",
         "7655555556555432","7655555555544432","7655555555555432","7655544555555432","7655555555555432","7656555555455432",
         "7655555555555432","7644444444444432","6533333333333321","5322222222222210"]
RIVET=["7766666577666665","6555555465555554","6575575465755754","6553553465535534","6555555465555554","6575575465755754",
       "6553553465535534","4333332243333322","7766666577666665","6555555465555554","6575575465755754","6553553465565534",
       "6555555465555554","6575575465755754","6553553465535534","4333332243333321"]
UPR=[(1,0,6),(0,1,6),(2,0,2),(1,1,2)]          # a ridge running up-right: lit pixels, then their shadow
DNR=[(0,0,6),(1,1,6),(0,1,2),(1,2,2)]          # a ridge running down-right
CHECK=["7777777777777776"]+["7444444444444443"]*14+["6222222222222221"]
CHECK=[list(r) for r in CHECK]
for (ox,oy),st in (((2,2),UPR),((6,2),DNR),((10,2),UPR),((2,6),DNR),((6,6),UPR),((10,6),DNR),((2,10),UPR),((6,10),DNR),((10,10),UPR)):
    for dx,dy,c in st: CHECK[oy+dy][ox+dx]=str(c)
CHECK[8][13]='5'; CHECK=[''.join(r) for r in CHECK]
TA=["7776","7543","7432","6321"]; TB=["6665","6432","6321","5210"]
LAY=["ABAA","BAAB","AABA","ABAB"]
TILES=[''.join((TA if LAY[ty][tx]=='A' else TB)[r] for tx in range(4)) for ty in range(4) for r in range(4)]
TILES[6]=TILES[6][:9]+'6'+TILES[6][10:]                                   # one scratched tile
PILLAR=["7777777777777776","6555555555555543","4333333333333321"]+["7645645645645432"]*4+["7645645665645432"]+\
       ["7645645645645432"]*2+["7645545645645432","7645645645645432","7645645645645432","7666666666666654","6555555555555543","4333333333333321"]
PILLAR=PILLAR[:16]
PTOP=["7777777777777776","7666666666666653","7622222222222252","7627777777776252","7627555555543252","7627555555543252",
      "7627555555543252","7627555665543252","7627555665543252","7627555555543252","7627545555543252","7627555555543252",
      "7626333333333252","7622222222222252","7544444444444432","5322222222222210"]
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

# ---------------- Metal Cutter: vanilla stonecutter, recoloured to iron with emberbrass trims and a steel blade ----------------
T['mc_side']=grid(["................"]*7+["7777777777777776","6555555555555554","6575555555555754","6551111111111554","6552222222222554",
                   "6551111111111554","6555555555555554","6575555555555754","4333333333333321"],M['iron'],'metal_cutter_side')
T['mc_top']=recolour('stonecutter_top.png',M['iron'],'metal_cutter_top')
T['mc_bottom']=recolour('stonecutter_bottom.png',M['iron'],'metal_cutter_bottom')
saw=Image.open(VT+'stonecutter_saw.png').convert('RGBA').crop((0,0,16,16)); saw.save('/tmp/saw0.png')
VT2=VT; VT='/tmp/'; T['mc_saw']=recolour('saw0.png',M['steel'],'metal_cutter_saw'); VT=VT2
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
    for x in (0,7,14): E.append(bm((x,0,0),(x+2,16,2)))
    E.append(bm((0.5,14,0.25),(15.5,15.5,1.75))); E.append(bm((2,7,0.5),(14,8.5,1.5)))
    for x in (3.5,5,10,11.5): E.append(bm((x,1,0.75),(x+0.75,7,1.25)))              # balusters on the lower half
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

E=[{'from':[0,0,0],'to':[16,9,16],'faces':{'up':F('#t'),'down':F('#d'),**{f:F('#s',(0,7,16,16)) for f in ('north','south','east','west')}}},
   {'from':[-0.25,7.5,-0.25],'to':[16.25,9.25,16.25],'faces':{**{f:F('#r',(0,0,16,2)) for f in ('north','south','east','west')},'up':F('#t')}},
   {'from':[1,9,8],'to':[15,16,8],'faces':{'north':F('#w',(1,9,15,16)),'south':F('#w',(1,9,15,16))}}]
save('metal_cutter',E,{'t':T['mc_top'],'d':T['mc_bottom'],'s':T['mc_side'],'w':T['mc_saw'],'r':T['trim']})
print('models ok')

"""Batch 8a: the three rare press shapes, what they make (Clockwork, Cinderite Chain, Void Lens), the Workshop Notes page,
and the Artificer villager. Shapes start from the mod's own Gear Shape plate; the chain from vanilla's chain; the villager
from vanilla's toolsmith. Preview only."""
import sys, json
sys.path.insert(0,'/home/user/b1')
from PIL import Image
O='/home/user/b1/v2'; IT='/home/user/audit/industry-mod/res/assets/aof_industry/textures/item/'; VI='/home/user/refs/mca/assets/minecraft/textures/item/'
EN='/home/user/refs/ent/villager/'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
EMB =['3e160c','5a2212','76301a','963e20','b45028','c86834','dc8a46','eeb070']
CIN =['0e0607','160a0c','2e1416','45201f','8a3a22','c85a2c','f0803a','ffc890']
VOID=['0e0c18','1a1630','2a2450','3d3670','5a50a0','7a72c8','a8a0ea','a8eee6']
IRON=['1d1a1f','2a292f','383a41','4a4d55','60636c','7b7f88','a0a4aa','c9cbc6']
MOON=['2c3260','3d4577','525b90','6b76a8','8893bf','a6b1d4','c4cde6','dfe8ff']
PAPER=['5a4428','7a6038','a08250','c4a874','dcc898','ece0bc','f6efd8','fffaee']
def grid(im,x0,y0,rows,key):
    if isinstance(key,list): key={str(i):c for i,c in enumerate(key)}
    for y,r in enumerate(rows):
        assert len(r)==len(rows[0]),rows
        for x,c in enumerate(r):
            if c in key: im.putpixel((x0+x,y0+y),key[c] if isinstance(key[c],tuple) else hx(key[c]))

# ---- rare shapes: the Gear Shape's plate with the gear filled in, a new hand-cut hole, and a metal trim on the rim ----
gs=Image.open(IT+'gear_shape.png').convert('RGBA')
P={v:gs.getpixel(p) for v,p in (('plate',(3,2)),('A',(7,3)),('B',(8,4)),('L',(6,6)),('d',(11,2)))}
def shape(name,rows,ramp):
    im=gs.copy()
    for y in range(3,13):
        for x in range(3,13): im.putpixel((x,y),P['plate'])
    grid(im,3,3,rows,{'A':P['A'],'B':P['B'],'L':P['L'],'d':P['d']})
    for x in range(3,9): im.putpixel((x,1),hx(ramp[6]))                      # the top lip takes the metal of its workshop
    for y in range(3,8): im.putpixel((1,y),hx(ramp[6]))
    im.putpixel((2,1),hx(ramp[7])); im.putpixel((1,2),hx(ramp[5])); im.putpixel((14,2),hx(ramp[4])); im.putpixel((2,14),hx(ramp[3]))
    im.save(f'{O}/tex/{name}.png')
shape('clockwork_shape',["....AA....",                                    # a wound spring: a spiral cut
                         "..AABBAA..",
                         ".ABLLLLBA.",
                         ".AL.AAA.L.",
                         "AB.AB.BA.A",
                         "AB.A.AB.LB",
                         ".AL.LL.ALB",
                         ".AB....BL.",
                         "..LBBBBL..",
                         "....LL...."],EMB)
shape('chain_shape',["..........",                                       # two linked chain links
                     ".AAAA.....",
                     "ABBBBA....",
                     "AL..AAAAA.",
                     "AL.ABBBBBA",
                     ".LLAL..LBA",
                     "...AL...BA",
                     "...ABL.LB.",
                     "....LLLL..",
                     ".........."],CIN)
shape('lens_shape',["..........",                                        # a lens seen from the side: a fat almond
                    "...AAAA...",
                    ".AABBBBAA.",
                    "ABBBBBBBBA",
                    "ABBBBBBBBA",
                    "LBBBBBBBBL",
                    ".LLBBBBLL.",
                    "...LLLL...",
                    "..........",
                    ".........."],VOID)

# ---- Clockwork: the mod's Emberbrass gear with a Moonsilver spring wound in its middle ----
cw=Image.open(IT+'emberbrass_gear.png').convert('RGBA')
grid(cw,5,5,[".776.","7...6","7.75.5",][:0] or ["6776","7..5","6.75","5544"],MOON)   # a Moonsilver spring wound in the hub
cw.putpixel((6,6),hx(IRON[1])); cw.putpixel((7,6),hx(MOON[4])); cw.putpixel((6,7),hx(IRON[2]))
grid(cw,9,4,["67"],MOON); grid(cw,10,3,["7"],MOON)                          # the spring's tail running out between two teeth
cw.save(f'{O}/tex/clockwork.png')

# ---- Cinderite Chain: vanilla chain recoloured into Cinderite by brightness ----
ch=Image.open(VI+'chain.png').convert('RGBA')
lv=sorted({sum(ch.getpixel((x,y))[:3]) for x in range(16) for y in range(16) if ch.getpixel((x,y))[3]})
for y in range(16):
    for x in range(16):
        c=ch.getpixel((x,y))
        if c[3]: ch.putpixel((x,y),hx(CIN[1+round(lv.index(sum(c[:3]))/max(1,len(lv)-1)*6)]))
ch.save(f'{O}/tex/cinderite_chain.png')

# ---- Void Lens: a round lens in a Voidstone rim, hand drawn ----
vl=Image.new('RGBA',(16,16),(0,0,0,0))
grid(vl,2,4,["...333333...","..34555543..",".3456ee6543.","345667766543","345677766543",".3456666543.","..34444443..","...222222..."],
     {'2':VOID[1],'3':VOID[2],'4':VOID[3],'5':VOID[4],'6':VOID[6],'7':VOID[7],'e':'f4fffd'})      # a lens seen at a slant in its Voidstone rim
for x,y in ((3,6),(12,6),(3,9),(12,9)): vl.putpixel((x,y),hx(VOID[5]))                                # rim rivets
vl.save(f'{O}/tex/void_lens.png')

# ---- Workshop Notes: vanilla paper turned into a creased page with a gear stamp ----
pp=Image.open(VI+'paper.png').convert('RGBA')
for y in range(16):
    for x in range(16):
        c=pp.getpixel((x,y))
        if c[3]: pp.putpixel((x,y),hx(PAPER[min(7,max(1,round(sum(c[:3])/765*7)))]))
grid(pp,4,4,[".2.2.","22222","2.1.2","22222",".2.2."],{'1':PAPER[3],'2':EMB[3]})   # the stamp
for x in range(10,13): pp.putpixel((x,5),hx(PAPER[2])); pp.putpixel((x,7),hx(PAPER[2]))
for x in range(4,12): pp.putpixel((x,10),hx(PAPER[2]))
for x in range(4,10): pp.putpixel((x,12),hx(PAPER[2]))
pp.save(f'{O}/tex/workshop_notes.png')

# ---- Artificer villager: vanilla toolsmith's apron, a brass wrench in place of the hammer, a gear badge, a brass loupe ----
tool=Image.open(EN+'profession/toolsmith.png').convert('RGBA'); weap=Image.open(EN+'profession/weaponsmith.png').convert('RGBA')
art=tool.copy()
LEA=['2a1a10','3a2416','4e321e','624026','7a5030','946238']
for y in range(49,61):                                                  # take the toolsmith's hammer off the back of the robe
    for x in range(22,26): art.putpixel((x,y),(0,0,0,0))
for y in range(49,61):
    for x in (20,21,26,27):
        if y>51: art.putpixel((x,y),(0,0,0,0))
grid(art,22,49,["7..7","6..6",".66.","..5.","..5.","..4.","..4.","..3.","..3."],{'7':EMB[7],'6':EMB[6],'5':EMB[5],'4':EMB[4],'3':EMB[3]})   # a brass wrench hung in its place
grid(art,8,51,[".66.","6745","6543",".43."],{'7':EMB[7],'6':EMB[6],'5':EMB[5],'4':EMB[4],'3':EMB[2]})   # brass gear badge on the apron
for x in range(0,32):                                                   # a leather band round the head
    if not (8<=x<16) or True: art.putpixel((x,10) if x<8 or x>=24 else (x,10),hx(LEA[2]))
for x in range(0,32): art.putpixel((x,11),hx(LEA[1]))
grid(art,9,11,["565","6c4","443"],{'5':EMB[6],'6':EMB[7],'4':EMB[4],'3':EMB[3],'c':'bfe8f0'})        # brass loupe over one eye
art.save(f'{O}/tex/artificer.png')
skin=Image.open(EN+'villager.png').convert('RGBA')
for layer in (Image.open(EN+'type/plains.png').convert('RGBA'),art,Image.open(EN+'profession_level/stone.png').convert('RGBA')): skin.alpha_composite(layer)
skin.save(f'{O}/tex/artificer_skin.png')
van=Image.open(EN+'villager.png').convert('RGBA')
for layer in (Image.open(EN+'type/plains.png').convert('RGBA'),tool,Image.open(EN+'profession_level/stone.png').convert('RGBA')): van.alpha_composite(layer)
van.save(f'{O}/tex/toolsmith_skin.png')

# ---- villager model (block-model elements, 1 unit = 1 texture pixel, faces north) ----
def cube(u,v,w,h,d,lo,tex,inf=0,rot=None):
    k=4.0; x0,y0,z0=lo
    F=lambda a,b,c,e:{'texture':tex,'uv':[a/k,b/k,c/k,e/k]}
    e={'from':[x0-inf,y0-inf,z0-inf],'to':[x0+w+inf,y0+h+inf,z0+d+inf],
       'faces':{'north':F(u+d,v+d,u+d+w,v+d+h),'south':F(u+2*d+w,v+d,u+2*d+2*w,v+d+h),'west':F(u+d+w,v+d,u+2*d+w,v+d+h),
                'east':F(u,v+d,u+d,v+d+h),'up':F(u+d+w,v+d,u+d,v),'down':F(u+d+2*w,v,u+d+w,v+d)}}
    if rot: e['rotation']=rot
    return e
def villager(n,tex):
    E=[cube(0,0,8,10,8,(4,24,4),'#s'),cube(32,0,8,10,8,(4,24,4),'#s',0.5),cube(24,0,2,4,2,(7,23,2),'#s'),
       cube(16,20,8,12,6,(4,12,5),'#s'),cube(0,38,8,20,6,(4,2,5),'#s',0.5),
       cube(0,22,4,12,4,(4,0,6),'#s'),cube(0,22,4,12,4,(8,0,6),'#s')]
    ar={'origin':[8,21,8],'axis':'x','angle':-45 if False else 22.5*-2}
    E+= [cube(44,22,4,8,4,(0,15,4),'#s',rot=ar),cube(44,22,4,8,4,(12,15,4),'#s',rot=ar),cube(40,38,8,4,4,(4,15,4),'#s',rot=ar)]
    json.dump({'textures':{'s':tex},'elements':E},open(f'{O}/models/block/{n}.json','w'))
villager('artificer_villager','v2:artificer_skin'); villager('toolsmith_villager','v2:toolsmith_skin')
print('b8a ok')

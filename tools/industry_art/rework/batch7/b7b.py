"""Batch 7 redraw (owner, 30 Dec: "The only good one is the first one"). Tree Feller, Rancher, Sprinkler and Weather Ward
redone from scratch after studying Create, Farmer's Delight, Supplementaries and Ars Nouveau: chunky full bodies like the
approved Harvester, one bold working part each, no thin fussy pieces. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/b7.py').read().replace("print('b7 ok')",""))
from PIL import Image
VT='/home/user/refs/mca/assets/minecraft/textures/'
COP=['3a1a10','5a2a18','7a3a20','9a4c28','b86034','cf7a44','e49a60','f4c08a']    # copper (Create's spout and pump trims)
MILK=['b8ae9a','cfc6b2','ddd6c4','e8e2d4','f0ebe0','f6f2ea','fbf9f4','ffffff']

# ---- Tree Feller blade: a big 14 px saw disc, drawn by hand: hooked teeth round the rim, a worn bright ring, brass arbor ----
S=Sheet('tf2_blade')
S.put(1,1,["....776.6.....",
           "..6.55556.7...",
           "..6544444557..",
           ".754433334456.",
           ".54433333344..",
           "6544336633445.",
           "754336..63345.",
           ".54336..63446.",
           ".5433366334457",
           "..5433333344..",
           ".655433334456.",
           "...65444445...",
           "...7.65556.6..",
           ".....6.677...."],IRON)
S.put(7,7,["65","43"],EMB)                          # brass arbor nut in the middle
tb=S.save()
# ---- Tree Feller front: a heavy plate with the blade slot and a log mark ----
S=Sheet('tf2_front')
S.put(0,0,["76666666666665","65444444444443","64333332333332","643333.1333332","643333.1333332","643333.1333332",
           "643333.1333332","643333.1333332","643333.1333332","643333.1333332","64333320333332","53222222222221"],IRON)
for (x,y) in ((6,3),(6,4),(6,5),(6,6),(6,7),(6,8),(6,9)): S.im.putpixel((x,y),hx(SOOT[0]))
for x,y in ((2,2),(11,2),(2,9),(11,9)): S.im.putpixel((x,y),hx(IRON[6]))

tff=S.save()
S=Sheet('tf2_side')
S.put(0,0,["766666666665","654444444443","643333333332","64EEEEEEEE32".replace('E','3'),"643333333332","643333333332",
           "643333333332","643333333332","643333333332","643333333332","643333333332","532222222221"],IRON)
S.put(3,3,["666665","6....3","6....3","6....3","533332"],EMB)          # brass badge frame
S.put(4,4,["5555","4334","4224"],WOOD); S.put(5,5,["32"],WOOD)        # a cut log end on the badge
S.put(12,0,["7665","6553","6..3","5332"],EMB)                           # outlet port flange 4 x 4
for p in ((13,2),(14,2)): S.im.putpixel(p,hx(SOOT[0]))
for y in (9,10): S.put(2,y,["10101010"],SOOT)                          # vents low on the side
tfs2=S.save()

# ---- Rancher: spruce casing, hay feeder, milk churn, shears on the front ----
S=Sheet('rn2_parts')
S.put(0,0,["76666665","65555554","65444443","65433343","65433343","65444443","54333332","43222221"],COP)   # churn side 8 x 8
S.put(2,2,["7765","6654","5543"],MILK)                                                                     # milk in the window
S.put(8,0,["76666665","65555554","65433443","65322343","65322343","65433443","54444443","43333332"],COP)   # churn lid 8 x 8
S.put(11,3,["76","54"],COP)
S.put(0,8,["7777777777777776","5555 6555 5555 5653","3333333333333321"],IRON)                             # iron band 16 x 3 with rivets
S.put(0,11,["765","654","543","543","432"],IRON)                                                           # corner post 3 x 5
rn2=S.save()

# ---- Sprinkler: a squat tank body with a water window band ----
S=Sheet('sk2_parts')
S.put(0,0,["7666666666665","6544444444443","6433333333332"],IRON)                                          # upper band 13 x 3
S.put(0,3,["6EEEEEEEEEEE2".replace('E','.')],IRON); S.put(1,3,["76665544332"],WAT)                         # window row
S.put(0,4,["6...........2"],IRON); S.put(1,4,["65554433221"],WAT)
S.put(0,5,["6...........2"],IRON); S.put(1,5,["54443322110"],WAT)
S.put(0,6,["6444444444442","5333333333331","4222222222221"],IRON)                                         # lower band
for x in (4,8): S.put(x,3,["4","4","4"],IRON)                                                              # window mullions
S.put(0,9,["76666665","65444443","64333332","64322332","64322332","64333332","53222221"],IRON)  # top plate 8 x 7
S.put(8,9,["7665","6554","5443","4332"],EMB)                                                               # brass head top
S.put(12,9,["76","54","53","42"],EMB)                                                                      # arm and riser strip
S.put(14,9,["76","54","21","10"],EMB)                                                                      # nozzle (dark bore)
sk2=S.save()

# ---- Weather Ward: Moonsilver canopy plates ----
S=Sheet('ww2_dome')
S.put(0,0,["77777777777776","76666666666654","76555555555543","76544444444343","76543333334343","76543222234343",
           "76543211234343","76543211234343","76543222234343","76543333334343","76544444444343","76555555555543",
           "75444444444432","64333333333321"],MOON)
S.put(14,0,["76","65","54","43","32"],MOON)          # lip strip 2 x 5
ww2=S.save()

T2=dict(T,tb=tb,tff=tff,tfs=tfs2,rn2=rn2,sk2=sk2,dome=ww2,hay='minecraft:block/hay_block_top',hays='minecraft:block/hay_block_side')
def bx(lo,hi,faces): return box(list(lo),list(hi),faces)

# Tree Feller: a heavy iron housing with a big saw blade standing up through a slot in its top, like a table saw
E=[]; base(E)
E.append(bx([1,2,1],[15,12,16],{'north':F('#tfs',(0,0,12,12)),'south':F('#tfs',(0,0,12,12)),'east':F('#tfs',(0,0,12,12)),
                                 'west':F('#tfs',(0,0,12,12)),'up':F('#tff',(0,0,14,12),90)}))
E.append(bx([0.75,10.5,0.75],[15.25,11.5,16.25],{f:F('#rn2',(0,8,16,9)) for f in ('north','south','east','west')}))   # iron band
E.append({'from':[7.75,5,1],'to':[8.25,19,15],'faces':{'east':F('#tb',(1,1,15,15)),'west':F('#tb',(1,1,15,15))}})      # the blade
E.append(bx([6.5,12,2],[7.5,13,14],same((0,0,12,1),'#sk2'))); E.append(bx([8.5,12,2],[9.5,13,14],same((0,0,12,1),'#sk2')))  # slot lips
E.append(bx([6.5,11,7],[9.5,14,10],{f:F('#sk2',(8,9,11,12)) for f in ALL}))                                         # brass arbor bearing
for z in (0.5,): E.append(bx([4,5,z],[12,9,z+0.5],{'north':F('#tfs',(3,3,9,8)),**{f:F('#tfs',(3,3,4,4)) for f in ('east','west','up','down')}}))  # log badge on the front
bearing(E); save('tree_feller2',E,T2)

# Rancher
E=[]; base(E)
E.append(bx([1,2,1],[15,12,15],{'north':F('#pl',(1,4,15,14)),'south':F('#pl',(1,4,15,14)),'east':F('#pl',(1,4,15,14)),
                                 'west':F('#pl',(1,4,15,14)),'up':F('#pl',(1,1,15,15))}))
for x,z in ((0.5,0.5),(13.5,0.5),(0.5,13.5),(13.5,13.5)):
    E.append(bx([x,2,z],[x+2,12.5,z+2],{f:F('#rn2',(0,11,2,16)) for f in ALL}))                                     # iron corner posts
for y in (2.5,10.5): E.append(bx([0.75,y,0.75],[15.25,y+1.5,15.25],{f:F('#rn2',(0,8,14.5,9.5)) for f in ('north','south','east','west')}))
E.append(bx([1.5,12,2],[8,15,9],{'north':F('#pl',(0,0,6.5,3)),'south':F('#pl',(0,0,6.5,3)),'east':F('#pl',(0,0,7,3)),'west':F('#pl',(0,0,7,3)),'up':F('#hay',(1,1,7.5,8))}))  # hay feeder
E[-1]['to'][1]=14.5                                                                                                     # hay sits a little below the rim
for lo,hi in (((1.25,14,1.75),(8.25,15.25,2.25)),((1.25,14,8.75),(8.25,15.25,9.25)),((1.25,14,2.25),(1.75,15.25,8.75)),((7.75,14,2.25),(8.25,15.25,8.75))):
    E.append(bx(lo,hi,{f:F('#rn2',(0,8,7,9)) if f=='up' else F('#rn2',(0,9,7,10)) for f in ALL}))   # four iron rim strips round the hay
E.append(bx([9.5,12,3],[14.5,17,8],{'north':F('#rn2',(0,0,8,8)),'south':F('#rn2',(0,0,8,8)),'east':F('#rn2',(0,0,8,8)),'west':F('#rn2',(0,0,8,8)),'up':F('#rn2',(8,0,16,8))}))  # milk churn
E.append(bx([11,17,4.5],[13,18,6.5],same((11,3,13,5),'#rn2')))                                                     # churn knob
E.append(bx([3.5,2.5,0.5],[12.5,11.5,1],{'north':F('#sk2',(0,9,8,16)),'up':F('#rn2',(0,8,8,9)),'down':F('#rn2',(0,8,8,9)),'east':F('#rn2',(0,8,1,9)),'west':F('#rn2',(0,8,1,9))}))  # front plate
E.append({'from':[2.5,1.5,0.2],'to':[13.5,12.5,0.4],'faces':{'north':F('#sh',(0,0,16,16)),'south':F('#sh',(16,0,0,16))}})  # the shears (vanilla item), held on the plate

bearing(E); save('rancher2',E,T2)

# Sprinkler
E=[]; E.append(bx([1,0,1],[15,1,15],{f:F('#pa') for f in ALL}))
E.append(bx([2.5,1,2.5],[13.5,10,13.5],{f:F('#sk2',(0,0,13,9)) for f in ('north','south','east','west')}|{'up':F('#sk2',(0,9,8,16))}))
for x,z in ((2,2),(12.5,2),(2,12.5),(12.5,12.5)): E.append(bx([x,1,z],[x+1.5,10.5,z+1.5],{f:F('#rn2',(0,11,2,16)) for f in ALL}))   # corner posts
for x0,x1,fx in ((1,2.5,0.5),(13.5,15,15)):                                                                          # flanged inlets on both sides
    E.append(bx([x0,3,5.5],[x1,8,10.5],same((8,6,9,10),'#fp')))
    E.append(bx([min(fx,fx+0.5),2.5,5],[max(fx,fx+0.5),8.5,11],{f:F('#fp',(0,6,8,14)) for f in ALL}))
E.append(bx([6.5,10,6.5],[9.5,12,9.5],{f:F('#sk2',(12,9,14,11)) for f in ALL}))                                     # riser
E.append(bx([5,12,5],[11,14,11],{'up':F('#sk2',(8,9,12,13)),**{f:F('#sk2',(8,9,12,10.5)) for f in ('north','south','east','west')},'down':F('#sk2',(8,9,12,13))}))  # head
for lo,hi,nz in (((1,12.5,7.25),(5,13.75,8.75),(1,13.75,7.25)),((11,12.5,7.25),(15,13.75,8.75),(13.5,13.75,7.25)),
                 ((7.25,12.5,1),(8.75,13.75,5),(7.25,13.75,1)),((7.25,12.5,11),(8.75,13.75,15),(7.25,13.75,13.5))):
    E.append(bx(lo,hi,{f:F('#sk2',(12,9,14,10)) for f in ALL}))                                                     # arms
    for f in ('north','south','east','west'): pass
    E[-1]['faces'][{1:'west',15:'east'}.get(lo[0] if lo[0]==1 else hi[0], 'north' if lo[2]==1 else 'south')]=F('#sk2',(14,10,15.5,11.25))  # dark bore at the end
save('sprinkler2',E,T2)

# Weather Ward: a rune pillar under a Moonsilver canopy, the crystal sheltered beneath it
def ward2(lit):
    t=dict(T2,po='v2:ww_post_lit' if lit else 'v2:ww_post',x='v2:ccrys' if lit else 'v2:ww_crys_dim')
    E=[]
    E.append(bx([0,0,0],[16,3,16],{'up':F('#ft'),**{f:F('#fs',(0,0,16,3)) for f in ('north','south','east','west')},'down':F('#ft')}))
    E.append(bx([3,3,3],[13,4,13],{'up':F('#m',(7,3,16,12)),**{f:F('#m',(0,0,10,1)) for f in ('north','south','east','west')}}))
    E.append(bx([4,4,4],[12,10,12],{f:F('#po',(0,0,8,8)) for f in ('north','south','east','west')}))
    E.append(bx([3.5,10,3.5],[12.5,11.5,12.5],{'up':F('#m',(7,3,16,12)),'down':F('#m',(7,3,16,12)),**{f:F('#m',(0,0,9,1.5)) for f in ('north','south','east','west')}}))
    for x,z in ((1.5,1.5),(13,1.5),(1.5,13),(13,13)):
        E.append(bx([x,3,z],[x+1.5,13,z+1.5],{f:F('#m',(0.5,5,2,10)) for f in ALL}))                              # four Moonsilver columns
    E.append(bx([1,13,1],[15,14,15],{'up':F('#dome',(0,0,14,14)),'down':F('#dome',(0,0,14,14)),**{f:F('#m',(0,0,14,1)) for f in ('north','south','east','west')}}))  # canopy
    E.append(bx([3,14,3],[13,15,13],{'up':F('#dome',(2,2,12,12)),**{f:F('#m',(0,1,10,2)) for f in ('north','south','east','west')}}))
    E.append(bx([5,15,5],[11,16,11],{'up':F('#dome',(4,4,10,10)),**{f:F('#m',(0,1,6,2)) for f in ('north','south','east','west')}}))
    for x,z in ((7,5),(7,10),(5,7),(10,7)): E.append(bx([x,16,z],[x+1 if x in(5,10) else x+2,17.5,z+1 if z in(5,10) else z+2],same((0,3,1,5),'#m')))   # prongs holding the crystal
    for (w,y0,y1) in ((1.4,16.5,17.4),(2.8,17.4,18.4),(4.2,18.4,20.6),(2.8,20.6,21.6),(1.4,21.6,22.4)):
        E.append({'from':[8-w/2,y0,8-w/2],'to':[8+w/2,y1,8+w/2],'rotation':{"origin":[8,8,8],"axis":"y","angle":45},
                  'faces':{f:F('#x',(0,0,min(8,w*2),min(16,(y1-y0)*3))) for f in ALL}})
    save('weather_ward2'+('_lit' if lit else ''),E,t)
ward2(False); ward2(True)
print('b7b ok')

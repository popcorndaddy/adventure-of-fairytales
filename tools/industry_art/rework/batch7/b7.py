"""Batch 7, Working the world: Harvester, Tree Feller, Rancher, Sprinkler and Weather Ward, in the approved
Emberforge / Press / Sawmill family (stone-brick base, iron panels, copper-brass trims, shaft bearing on the back).
Every face is drawn by hand for its size. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/ef.py').read().split("# --- iron parts sheet ---")[0])
_p=Sheet.put
Sheet.put=lambda self,x,y,rows,ramp:_p(self,x,y,[r.replace(' ','') for r in rows],ramp)
BR  =['3a260a','553a10','755318','987322','b78f2e','cfab40','e2c460','f3dd8a']   # wheat gold
WOOD=['24160b','3a2412','52341a','6b4522','855729','9c6a33','b5803f','c99a55']   # spruce
EGG =['7a6648','a08a60','c4ae80','e0cfa2','f2e6c6','fbf5e4','ffffff','ffffff']
WAT =['142c6e','1e3a8c','2a52b0','3a6cd0','4f86e0','6aa0ec','8cbdf4','c8e4fc']
MOON=['2c3260','3d4577','525b90','6b76a8','8893bf','a6b1d4','c4cde6','dfe8ff']
RS  =['111218','18191f','202229','292c35','333743','404554','535a6b','6c7488']
DIM =['15111f','1d1730','251d3e','2e2450','372a5c','433369','503d78','5e4888']
LIT =['2a1a4a','3d2670','4b2f86','6a45b4','7a52c8','9b78e0','c3a6f5','efe4ff']

# ---------------- Harvester sheet ----------------
S=Sheet('hv_parts')
S.put(0,0,["766666666665","654444444443","643333333332","643333333332","643333333332","643333333332","643333333332",
           "643333333332","532222222221"],IRON)                                   # front plate 12 x 9
S.put(3,2,["666665","6....3","6....3","6....3","533332"],EMB)                   # wheat badge frame 6 x 5
S.put(4,3,["..75",".76.","64.."],BR)                                            # a wheat ear on the badge
for x,y in ((1,2),(10,2),(1,6),(10,6)): S.im.putpixel((x,y),hx(IRON[6]))       # rivets
for x,y in ((1,3),(10,3),(1,7),(10,7)): S.im.putpixel((x,y),hx(IRON[2]))
S.put(12,0,["6665","6..3","6..3","5332"],EMB); S.put(13,1,["65","43"],IRON)    # reel hub disc 4 x 4 (brass ring, iron hub)
S.put(12,4,["6","5","4","3"],IRON)                                              # tine end
S.put(0,9,["455545554554","232223222322"],IRON)                                 # tine bar 12 x 1 (two faces)
S.put(0,11,["766666665","654444443","640000032","643333332","640000032","643333332","640000032","643333332","532222221"][:5],IRON)
hv1=S.save()
S=Sheet('hv_parts2')
S.put(0,0,["766666665","654444443","641000132","643333332","641000132","643333332","641000132","643333332","532222221"],IRON)  # side 9 x 9 with vents
for y in (2,4,6): S.put(2,y,["10001"],SOOT)
S.put(0,9,["766666666665","654444444443","643333333332","643333333332","643333333332","532222222221"][:6],IRON)       # top 12 x 9 (first rows)
hv2=S.save()
S=Sheet('hv_top')
S.put(0,0,["766666666665","654444444443","643333333332","643333333332","643333333332","643333333332","643333333332",
           "643333333332","532222222221"],IRON)                                   # top plate 12 x 9
S.put(2,2,["66666665","6......3","6......3","6......3","53333332"],EMB)          # brass rim of the grain chute
S.put(3,3,["000000","101101","112211"],SOOT)                                    # the chute opening, dark at the back
hvt=S.save()

# ---------------- Tree Feller sheet ----------------
S=Sheet('tf_parts')
S.put(0,0,["7666666665","6544444443","6454444332","6443333332","6443333332","6433333322","6433333332","5322222221"],IRON)  # front 10 x 8
S.put(2,2,["544443","433332","433332","322221"],IRON)                           # recessed hatch
for x,y in ((2,2),(2,5)): S.im.putpixel((x,y),hx(EMB[6]))                      # hinges
S.put(7,3,["5","3"],EMB)                                                        # handle
S.put(0,8,["7666666665","6544444443","6463333632","6433333332","6433333332","6463333632","6433333332","5322222221"],IRON)  # top 10 x 8, rivets
S.put(10,8,["7665","6554","5443","4332"],IRON)                                  # axe cheek 4 x 4
S.put(14,8,["56","66","67","66","66","66","45"],IRON)                           # axe bit: side column, edge column
S.put(10,12,["65","54"],IRON)                                                   # beard steps
tf=S.save()
S=Sheet('tf_side'); S.put(0,0,["76666665","65444443","64000032","64333332","64000032","64333332","64333332","53222221"],IRON)  # side 8 x 8
for y in (2,4): S.put(2,y,["1111"],SOOT)
tfs=S.save()

# ---------------- Rancher sheet ----------------
S=Sheet('rn_parts')
S.put(0,0,["766665","433332"],WOOD)                                             # egg tray front 6 x 2
S.put(0,2,["655554","5....3","433332"][:2],WOOD); S.put(1,3,["2222"],WOOD)      # tray top 6 x 2 (straw-dark bed)
S.put(6,0,["54","32"],EGG); S.put(8,0,["65","43"],EGG)                          # egg shells (two shades)
S.put(0,4,["6665","5443","7665","4332"],IRON)                                  # pail side 4 x 4 with its band
S.put(8,4,['6665','6..3','6..3','5332'],IRON); S.put(9,5,['ff','fe'.replace('e','f')],['ffffff']*8) if False else None
for (x,y,c) in ((9,5,'fbf8f0'),(10,5,'f1ece0'),(9,6,'ece6d6'),(10,6,'ddd5c2')): S.im.putpixel((x,y),hx(c))   # pail top with milk
S.put(6,4,["7","6","6","5","5","5","4","4","3"],IRON)                           # corner strap 1 x 9
S.put(0,13,["7777 7777 7777 7776","5565 5555 5555 6553","3333 3333 3333 3321"],IRON)      # iron band 16 x 3, rivets
rn=S.save()

# ---------------- Sprinkler sheet ----------------
S=Sheet('sk_parts')
S.put(0,0,["76666665","65444443"]+["64333332"]*8+["53222221"],IRON)             # housing side 8 x 11
S.put(2,2,["6665","6..3","6..3","6..3","6..3","6..3","6..3","5332"],EMB)        # sight glass frame
S.put(3,3,["76","54","43","53","42","31"],WAT)                                  # water in the glass
for x,y in ((1,3),(6,3),(1,8),(6,8)): S.im.putpixel((x,y),hx(IRON[6]))
S.put(8,0,["76666665","65444443","64333332","64366332","64366332","64333332","64333332","53222221"],IRON)  # top 8 x 8
S.put(10,2,["6665","6113","6113","5332"],EMB)                                   # brass collar round the riser
S.put(8,8,["75","64","64","53","64","64","53"],EMB)                             # riser 2 x 7 with ring bands
S.put(10,8,["6665","4332"],EMB)                                                 # head side 4 x 2
S.put(10,10,["7665","6553","6443","5332"],EMB)                                  # head top 4 x 4
S.put(14,8,["76","43"],EMB)                                                     # arm strip (two faces)
S.put(14,10,["6","4"],IRON)                                                     # nozzle
sk=S.save()

# ---------------- Weather Ward sheet ----------------
S=Sheet('ww_moon')
S.put(0,0,["7777 7777 7777 7776","5575 5555 5555 7554","3313 3333 3333 1332"],MOON)    # Moonsilver band with rivets
S.put(0,3,["76","65","65","54","54","43","32"],MOON)                                   # prong strip
S.put(2,3,["7665","6554","5443","4332"],MOON)
S.put(7,3,["777777776","766666654","765555443","765322443","765211443","765322443","765555443","754444432","644333321"],MOON)  # cap top 9 x 9
ww=S.save()
for nm,G in (('ww_post',DIM),('ww_post_lit',LIT)):                               # carved post, 8 x 8, a rain-and-shield glyph
    S=Sheet(nm)
    S.put(0,0,["66666665","65555443","65322432","65232432","65323432","65322432","65233432","54333321"],RS)
    S.put(2,1,["..6..","6.6.6","56765",".575.","..5.."],G)
    S.save()
rows=["66554432","65544321","65543321","55443221","56433221","54433211","54432211","44332110"]
S=Sheet('ww_crys_dim'); S.put(0,0,rows+rows,DIM); S.save()

# ---------------- models ----------------
T={'i':'v2:ef_iron','g':'v2:ef_bearing','a':'v2:pr_a','sb':'minecraft:block/stone_bricks','pa':'minecraft:block/polished_andesite',
   'pl':'minecraft:block/spruce_planks','w':'minecraft:block/stripped_spruce_log','wt':'minecraft:block/stripped_spruce_log_top',
   'fp':'v2:fluid_pipe','h1':hv1,'h2':hv2,'ht':hvt,'tf':tf,'ts':tfs,'rn':rn,'sk':sk,'m':ww,'sh':'minecraft:item/shears',
   'po':'v2:ww_post','fs':'v2:flag_side','ft':'v2:flag_top','x':'v2:ccrys',"particle":'v2:ef_iron'}
def base(E): E.append(box([0,0,0],[16,2,16],{f:F('#sb') for f in ALL}))
def bearing(E):
    r=F('#g',(6,0,7,6)); E.append(box([5,5,16],[11,11,16.5],{'south':F('#g',(0,0,6,6)),'up':r,'down':r,'east':r,'west':r}))
def save(n,E,t=T): json.dump({"textures":t,"elements":E},open(f'{O}/models/block/{n}.json','w'))
def same(uv,tex): return {f:F(tex,uv) for f in ALL}

# Harvester: iron housing with a wheat badge and a grain chute; a brass-hubbed reel of sickle tines across the front
E=[]; base(E)
E.append(box([2,2,7],[14,11,16],{'north':F('#h1',(0,0,12,9)),'south':F('#h1',(0,0,12,9)),'east':F('#h2',(0,0,9,9)),
                                  'west':F('#h2',(0,0,9,9)),'up':F('#ht',(0,0,12,9))}))
for x in (1,14):
    E.append(box([x,5,2],[x+1,9,6],{'east':F('#h1',(12,0,16,4)),'west':F('#h1',(12,0,16,4)),'north':F('#h1',(12,4,13,8)),
                                    'south':F('#h1',(12,4,13,8)),'up':F('#h1',(12,4,13,8)),'down':F('#h1',(12,4,13,8))}))   # hub discs
    E.append(box([x,6.5,6],[x+1,7.5,7],same((0,9,1,10),'#h1')))                                                    # arms to the housing
E.append(box([2,6.5,3.5],[14,7.5,4.5],{f:F('#h1',(0,10,12,11)) for f in ALL}))                                    # axle
for (y,z,dy,dz) in ((9.5,4,1,0),(7,6.5,0,1),(4.5,4,-1,0),(7,1.5,0,-1)):
    E.append(box([2,y-0.5,z-0.5],[14,y+0.5,z+0.5],{f:F('#h1',(0,9,12,10)) if f in('north','up') else F('#h1',(0,10,12,11)) for f in ALL}))
    for x in (3.5,7.5,11.5):                                                                                          # sickle teeth
        E.append(box([x,y-0.5+dy,z-0.5+dz],[x+1,y+0.5+dy,z+0.5+dz],same((12,5,13,6),'#h1')))
        ry,rz=dz,-dy                                                                                                  # the hook bends forward
        E.append(box([x,y-0.5+dy*1.6+ry*0.8,z-0.5+dz*1.6+rz*0.8],[x+1,y+0.5+dy*1.6+ry*0.8-0.4*abs(dz),z+0.5+dz*1.6+rz*0.8-0.4*abs(dy)],same((12,4,13,5),'#h1')))
bearing(E); save('harvester',E)

# Tree Feller: iron housing, a stripped-spruce mast and boom, and a heavy axe head that swings down at the front
E=[]; base(E)
E.append(box([3,2,8],[13,10,16],{'north':F('#tf',(0,0,10,8)),'south':F('#tf',(0,0,10,8)),'east':F('#ts',(0,0,8,8)),
                                  'west':F('#ts',(0,0,8,8)),'up':F('#tf',(0,8,10,16))}))
E.append(box([6,10,10],[10,15,14],{'north':F('#w',(0,0,4,5)),'south':F('#w',(4,0,8,5)),'east':F('#w',(8,0,12,5)),
                                    'west':F('#w',(12,0,16,5)),'up':F('#wt',(6,6,10,10))}))                         # mast
E.append(box([5.5,12,9.5],[10.5,13,14.5],{f:F('#i',(0,0,5,1)) if f not in('up','down') else F('#i',(0,2,5,7)) for f in ALL}))  # iron collar
E.append(box([7,13,3.5],[9,15,10],{'east':F('#w',(0,4,9,6)),'west':F('#w',(0,4,9,6)),'up':F('#w',(0,6,2,15)),'down':F('#w',(2,6,4,15)),
                                  'north':F('#wt',(7,7,9,9)),'south':F('#wt',(7,7,9,9))}))                            # boom
E.append(box([7.5,10,4],[8.5,13,5],{f:F('#w',(4,0,5,3)) for f in ALL}))                                          # haft
E.append(box([6.5,7,4],[9.5,10,6],{f:F('#tf',(10,8,13,11)) for f in ALL}))                                          # eye with an iron band
for z0,y0,y1,u in ((3,6,11,12),(2,5,12,11),(1,4,13,10)):                                                            # the fan of the head, flaring forward
    E.append(box([7,y0,z0],[9,y1,z0+1],{f:F('#tf',(u,8,u+1,12)) if f in('east','west') else F('#tf',(10,8,12,10)) for f in ALL}))
E.append(box([7.5,4,0],[8.5,13,1],{'east':F('#tf',(14,8,15,15)),'west':F('#tf',(14,8,15,15)),'north':F('#tf',(15,8,16,15)),
                                   'south':F('#tf',(14,8,15,15)),'up':F('#tf',(15,8,16,9)),'down':F('#tf',(15,14,16,15))}))  # the bright edge
E.append(box([7.5,6,-0.5],[8.5,11,0],{f:F('#tf',(15,8,16,13)) for f in ALL}))                                         # the edge bellies out
bearing(E); save('tree_feller',E)

# Rancher: a banded spruce cabinet, an egg tray, a milk pail on a hook, and shears on a turning arm
E=[]; base(E)
E.append(box([2,2,4],[14,11,16],{f:F('#pl',(2,5,14,14) if f in('north','south') else (0,5,12,14)) for f in ('north','south','east','west')}|{'up':F('#pl',(2,4,14,16))}))
for y in (3,9): E.append(box([1.75,y,3.75],[14.25,y+1,16.25],{f:F('#rn',(0,13,12.5,14)) if f in('up','down') else F('#rn',(0,14,12.5,15)) if f in('north','south') else F('#rn',(0,14,12.5,15)) for f in ALL}))
for x,z in ((1.5,3.5),(13.5,3.5),(1.5,15.5),(13.5,15.5)): E.append(box([x,2,z],[x+1,11.5,z+1],same((6,4,7,13),'#rn')))
E.append(box([4.5,4,2.5],[10,6,4],{'north':F('#rn',(0,0,6,2)),'up':F('#rn',(0,2,6,4)),'east':F('#rn',(0,0,1.5,2)),'west':F('#rn',(0,0,1.5,2))}))
for x,t in ((5.5,(6,0,8,2)),(7.75,(8,0,10,2))): E.append(box([x,6,2.75],[x+1.75,8,3.75],same(t,'#rn')))                      # eggs
E.append(box([10.5,2.5,0],[14.5,6.5,4],{'north':F('#rn',(0,4,4,8)),'south':F('#rn',(0,4,4,8)),'east':F('#rn',(0,4,4,8)),
                                'west':F('#rn',(0,4,4,8)),'up':F('#rn',(8,4,12,8)),'down':F('#rn',(8,4,12,8))}))       # pail
E.append(box([10.5,6.5,1.75],[11,8,2.25],same((6,4,7,5),'#rn'))); E.append(box([14,6.5,1.75],[14.5,8,2.25],same((6,4,7,5),'#rn')))
E.append(box([10.5,8,1.75],[14.5,8.5,2.25],same((6,4,7,5),'#rn'))); E.append(box([12.25,8.5,1.75],[12.75,9.5,4],same((6,4,7,5),'#rn')))  # handle, hook
E.append(box([6.5,11,8.5],[9.5,12.5,11.5],{f:F('#i',(13,11,16,14)) for f in ALL}))                                  # turning hub
E.append(box([7.5,12,2],[8.5,13,10],same((0,0,8,1),'#i')))                                                           # arm
E.append({'from':[7.9,8.5,0],'to':[8.1,13.5,5],'faces':{'east':F('#sh',(0,0,16,16)),'west':F('#sh',(0,0,16,16))}})      # shears (vanilla item)
bearing(E); save('rancher',E)

# Sprinkler: an iron valve housing with a sight glass (pipe ports on both sides, a tank can sit under it), a brass riser
# and a spinning four-arm head. Driven by the water itself, so no shaft.
E=[]; E.append(box([2,0,2],[14,1,14],{f:F('#pa') for f in ALL}))
E.append(box([4,1,4],[12,12,12],{f:F('#sk',(0,0,8,11)) for f in ('north','south','east','west')}|{'up':F('#sk',(8,0,16,8))}))
for x0,x1,xf in ((3,4,2.5),(12,13,13)):                                                                               # pipe sockets
    E.append(box([x0,6,6],[x1,10,10],same((8,6,9,10),'#fp')))
    E.append(box([min(xf,xf+0.5),5.5,5.5],[max(xf,xf+0.5),10.5,10.5],{f:F('#fp',(0,6,5,11)) for f in ALL}))
E.append(box([7,12,7],[9,13.5,9],{f:F('#sk',(8,8,10,9.5)) for f in ALL}))
E.append(box([6,13.5,6],[10,14.5,10],{'up':F('#sk',(10,10,14,14)),**{f:F('#sk',(10,8,14,9)) for f in ('north','south','east','west')}}))
for (lo,hi),nz in ((([1.5,13.75,7.5],[6,14.25,8.5]),[1.5,14.25,7.5]),(([10,13.75,7.5],[14.5,14.25,8.5]),[13.5,14.25,7.5]),
                 (([7.5,13.75,1.5],[8.5,14.25,6]),[7.5,14.25,1.5]),(([7.5,13.75,10],[8.5,14.25,14.5]),[7.5,14.25,13.5])):
    E.append(box(lo,hi,{f:F('#sk',(14,8,16,9)) if f=='up' else F('#sk',(14,9,16,10)) for f in ALL}))
    E.append(box(nz,[nz[0]+1,15.25,nz[2]+1],same((14,10,15,11),'#sk')))                                           # nozzles
save('sprinkler',E)

# Weather Ward: a rune flagstone plinth, a carved post, a Moonsilver crown with four prongs and a floating crystal.
def ward(lit):
    t=dict(T,po='v2:ww_post_lit' if lit else 'v2:ww_post',x='v2:ccrys' if lit else 'v2:ww_crys_dim')
    E=[]
    E.append(box([1,0,1],[15,3,15],{'up':F('#ft'),**{f:F('#fs',(1,0,15,3)) for f in ('north','south','east','west')},'down':F('#ft')}))
    E.append(box([4,3,4],[12,11,12],{f:F('#po',(0,0,8,8)) for f in ('north','south','east','west')}))
    E.append(box([3.5,11,3.5],[12.5,12.5,12.5],{'up':F('#m',(7,3,16,12)),'down':F('#m',(7,3,16,12)),**{f:F('#m',(0,0,9,1.5)) for f in ('north','south','east','west')}}))
    for x,z in ((3.5,3.5),(11.5,3.5),(3.5,11.5),(11.5,11.5)): E.append(box([x,12.5,z],[x+1,15,z+1],same((0,3,1,6),'#m')))
    for (w,y0,y1) in ((1.0,13.6,14.4),(2.0,14.4,15.6),(2.8,15.6,18.6),(2.0,18.6,19.8),(1.0,19.8,21.0)):
        E.append({'from':[8-w/2,y0,8-w/2],'to':[8+w/2,y1,8+w/2],'rotation':{"origin":[8,8,8],"axis":"y","angle":45},
                  'faces':{f:F('#x',(0,0,min(8,w*2),min(16,(y1-y0)*2))) for f in ALL}})
    save('weather_ward'+('_lit' if lit else ''),E,t)
ward(False); ward(True)
print('b7 ok')

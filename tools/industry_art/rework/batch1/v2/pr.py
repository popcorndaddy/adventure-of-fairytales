"""Mechanical Press redraw to the Block detail standard (approved shape; shaft on the back or the top). Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/ef.py').read().split("# --- iron parts sheet ---")[0])   # palettes, Sheet, F, box
_p=Sheet.put
Sheet.put=lambda self,x,y,rows,ramp:_p(self,x,y,[r.replace(' ','') for r in rows],ramp)
# --- sheet A: back housing, head ---
S=Sheet('pr_a')
S.put(0,0,["66666665",
           "65555554",
           "65444443",
           "65444443",
           "65444443",
           "65444443",
           "54333332",
           "43222221"],IRON)                                  # housing back 8x8 (bearing sits in the middle)
for x,y in ((1,1),(6,1),(1,6),(6,6)): S.im.putpixel((x,y),hx(IRON[6])); S.im.putpixel((x,y+1) if y<6 else (x+1,y),hx(IRON[2]))
S.put(8,0,["654","544","443","443","443","443","332","221"],IRON)    # housing side 3x8
S.put(11,0,["65","54","44","43","43"],IRON)                   # rod side 2x5, lit edge
S.put(13,0,["65","42"],IRON)                                  # rod end
S.put(0,8,["66666665","55555554","44444443"],IRON)            # housing top 8x3
S.put(0,11,["66666666","44444443"],IRON)                      # hammer side 8x2
S.put(8,8,["56666665",
           "65555554",
           "65444454",
           "65434454",
           "65443454",
           "65444554",
           "54444443",
           "43333332"],IRON)                                  # hammer face 8x8: worn striking face, bevelled
a=S.save()
# --- sheet B: overhead arm ---
S=Sheet('pr_arm')
S.put(0,0,["6656 6656 6665","5555 5555 5554","4444 4444 4443","3222 3222 2321"],IRON)  # arm side 12x4
S.put(0,4,["666665","555554","444443","322221"],IRON)        # arm front 6x4
S.put(6,4,["666665",
           "655554",
           "564465",
           "540045",
           "540045",
           "564465",
           "655554",
           "654454",
           "654454",
           "654454",
           "543343",
           "432221"],IRON)                                    # arm top 6x12: bearing ring round the crank/shaft hole, cross-strap
arm=S.save()
# --- sheet C: anvil bed (scratched work face) and iron brackets ---
S=Sheet('pr_bed')
S.put(0,0,["666666666665",
           "655555565554",
           "654455444554",
           "654444445454",
           "655444444554",
           "654444544454",
           "654544444454",
           "543333333443",
           "432222222221"],IRON)                               # bed top 12x9
S.put(0,9,["5444 4444 4443"],IRON); S.put(0,10,["3322 2222 2221"],IRON)
S.put(12,0,["64","53","42"],IRON)                            # bracket
bed=S.save()
S=Sheet('pr_brass')
S.put(0,0,["6666 665","6555 554","6545 544","5444 443","4332 221"],EMB)   # brass band front 7x5, soft rivet
S.put(7,0,["6","5","4","4","2"],EMB); S.put(0,5,["6666 665"],EMB)
S.put(8,0,["665","543","432"],EMB)                                       # rod collar
S.put(0,6,['5556 5555 5556 5555','3334 3333 3334 3333'],EMB)   # trim strip 16 long, soft rivets
br=S.save()
T={'br':br,'a':a,'r':arm,'b':bed,'sb':'minecraft:block/stone_bricks','pa':'minecraft:block/polished_andesite',
   'w':'minecraft:block/stripped_spruce_log','g':'v2:ef_bearing',"particle":'minecraft:block/stone_bricks'}
E=[]
E.append(box([0,0,0],[16,2,16],{f:F('#sb') for f in ALL}))
E.append(box([1,2,1],[15,4,15],{**{f:F('#pa',(1,12,15,14)) for f in ('north','south','east','west')},'up':F('#pa',(1,1,15,15))}))
E.append(box([2,4,2],[14,5,13],{'up':F('#b',(0,0,12,9)),**{f:F('#b',(0,9,12,10)) for f in ('north','south')},**{f:F('#b',(0,10,11,11)) for f in ('east','west')}}))
E.append(box([4,4,13],[12,12,16],{'south':F('#a',(0,0,8,8)),'north':F('#a',(0,0,8,8)),'east':F('#a',(8,0,11,8)),'west':F('#a',(8,0,11,8)),'up':F('#a',(0,8,8,11))}))
for x in (3,12):
    E.append(box([x,4,13.5],[x+1,11,15.5],{f:F('#w',(4,2,5,9)) for f in ('north','south','east','west')}|{'up':F('#w',(4,2,5,3))}))
E.append(box([6,9,11.5],[10,12,13],{'north':F('#b',(12,0,14,3)),'east':F('#b',(12,0,13,3)),'west':F('#b',(12,0,13,3)),'down':F('#b',(12,0,14,1))}))
E.append(box([5,12,4],[11,16,16],{'north':F('#r',(0,4,6,8)),'south':F('#r',(0,4,6,8)),'east':F('#r',(0,0,12,4)),'west':F('#r',(0,0,12,4)),
     'up':F('#r',(6,4,12,16)),'down':F('#r',(6,4,12,16))}))
B7=F('#br',(0,0,7,5)); B1=F('#br',(7,0,8,5)); BT=F('#br',(0,5,7,6))
for z in (4.5,13.5):
    E.append(box([4.75,11.75,z],[11.25,16.25,z+1],{'north':B7,'south':B7,'east':B1,'west':B1,'up':BT,'down':BT}))
E.append(box([6.5,13.5,6.5],[9.5,14.5,9.5],{f:F('#br',(8,0,11,1)) for f in ('north','south','east','west')}))
SB=F('#br',(0,6,15,7)); ST=F('#br',(0,7,15,7.5)); SE=F('#br',(0,6,0.5,7))
for lo,hi in (([0.5,3,0.5],[15.5,4,1]),([0.5,3,15],[15.5,4,15.5]),([0.5,3,1],[1,4,15]),([15,3,1],[15.5,4,15])):
    E.append(box(lo,hi,{f:SB for f in ('north','south','east','west')}|{'up':ST,'down':ST}))
# moving head (drawn by the block renderer in game; shown resting)
E.append(box([4,10,4],[12,11.5,12],{**{f:F('#a',(0,11,8,12.5)) for f in ('north','south','east','west')},'down':F('#a',(8,8,16,16)),'up':F('#a',(8,8,16,16))}))
E.append(box([7,11.5,7],[9,12,9],{f:F('#a',(11,0,13,0.5)) for f in ('north','south','east','west')}))
# back bearing (approved) and the iron strap
r=F('#g',(6,0,7,6))
E.append(box([5,5,16],[11,11,16.5],{'south':F('#g',(0,0,6,6)),'up':r,'down':r,'east':r,'west':r}))
E.append(box([4.5,12,13.5],[11.5,13,16],{'south':F('#a',(0,8,7,9)),'up':F('#a',(0,8,7,10.5)),'east':F('#a',(0,8,2.5,9)),'west':F('#a',(0,8,2.5,9))}))
json.dump({"textures":T,"elements":E},open(f'{O}/models/block/press.json','w'))
# top bearing, shown only when a shaft comes down from above
json.dump({"textures":{'g':'v2:ef_bearing'},"elements":[box([5,16,5],[11,16.5,11],{'up':F('#g',(0,0,6,6)),**{f:F('#g',(6,0,7,6)) for f in ('north','south','east','west')}})]},
          open(f'{O}/models/block/press_top_bearing.json','w'))
print('press ok')

"""Bin Controller v2: a ledger desk. The ledger records where every item lives (spots are remembered for good). A low
cabinet with three small drawers, a sloped desk holding an open brass-bound ledger, an inkpot and quill, a rack behind with
hooks where a backpack is hung to empty, and pipe ports on the sides. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/bins2.py').read())
PAGE=['6b5a44','8c7a5c','b3a07c','cdbb94','ded0ac','ebe0c0','f4ecd4','fbf6e8']
INK=['141018','241c28','3a2c40','4e3c52','5e4a62','6e5a70','806a80','947c92']
LEATH=['2a1010','3e1814','56201a','6e2a1e','883624','a04430','b8583c','d07450']
S=Sheet('ledger')
# open ledger, 14 x 10: leather cover edge, two pages with ruled ink lines and a fold, a red ribbon
S.put(0,0,["3333 3333 3333 33",
           "3677 7776 7777 63",
           "3655 5556 5555 63",
           "3666 6665 6666 63",
           "3655 5556 5555 63",
           "3666 6665 6666 63",
           "3655 5556 5555 63",
           "3666 6665 6666 63",
           "3777 7775 7777 73",
           "2222 2222 2222 22"],PAGE)
for y in (2,4,6):
    for x in list(range(2,6))+list(range(8,12)): S.im.putpixel((x,y),hx(INK[6 if (x+y)%3 else 5]))
for x,y in ((0,0),(13,0),(0,9),(13,9)): S.im.putpixel((x,y),hx(EMB[6]))                 # brass corner caps
for y in range(1,10): S.im.putpixel((10,y),hx('a0282a' if y<9 else '701818'))            # ribbon
S.put(0,10,["5666 6666 6666 65","3444 4444 4444 43"],LEATH)                              # cover edge strip
S.put(0,12,["6666 6665","4333 3332"],PAGE)                                                # page edges (stacked paper)
S.put(14,0,["23","12","12","12"],INK)                                                     # inkpot side
S.put(14,4,["77","67","56","45","34","23","12"],PAGE)                                     # quill feather
ledger=S.save()
def ledger_desk(w,trim=None):
    T={'p':f'minecraft:block/{w}_planks','lg':f'minecraft:block/stripped_{w}_log','bk':f'minecraft:block/{w}_log','bt':f'minecraft:block/{w}_log_top',
       'ds':'v2:drawer_s_'+w,'h':'v2:drawer_pull','l':'v2:bin_label','g':ledger,'fp':'v2:fluid_pipe','i':'v2:ef_iron','t':'v2:bin_trim_'+(trim or w),
       'br':'v2:pr_brass',"particle":f'minecraft:block/{w}_planks'}
    E=[]
    # low cabinet, 10 high
    E.append(box([0.5,1.5,0.5],[15.5,9,15.5],{f:F('#p',(0.5,7,15.5,14.5)) for f in ('north','south','east','west')}))
    for x,z in ((0,0),(14,0),(0,14),(14,14)):
        E.append(box([x,0,z],[x+2,10,z+2],{f:F('#bk',(0,6,2,16)) for f in ('north','south','east','west')}|{'up':F('#bt',(0,0,2,2)),'down':F('#bt',(0,0,2,2))}))
    E.append(box([0,0,0],[16,1.5,16],{f:F('#bk',(0,14.5,16,16)) for f in ('north','south','east','west')}))
    E.append(box([0,9,0],[16,10,16],{f:F('#lg',(0,0,16,1)) for f in ('north','south','east','west','down')}|{'up':F('#p')}))
    for i,x0 in enumerate((2,6.25,10.5)):            # three small drawers along the front
        x1=x0+3.5
        E.append(box([x0,2.5,-0.5],[x1,8,0.5],{'north':F('#ds',(0,7,6,13)),'up':F('#ds',(0,0,3.5,1)),'east':F('#ds',(0,0,1,5.5)),'west':F('#ds',(0,0,1,5.5))}))
        cx=(x0+x1)/2; E.append(box([cx-1,6.4,-1],[cx+1,6.9,-0.5],{'north':F('#h',(0,0,4,1)),'up':F('#h',(0,0,4,0.5)),'down':F('#h',(0,1,4,1.5))}))
        E.append(box([cx-0.9,3,-0.65],[cx+0.9,3.7,-0.5],{'north':F('#l',(0,0,5,3))}))
    # sloped desk top on two wooden cheeks, holding the open ledger
    R={"origin":[8,11.5,8],"axis":"x","angle":-22.5}
    E.append(box([1,10,10.5],[15,14.25,13],{f:F('#p',(1,2,15,6.25)) for f in ('north','south')}|{f:F('#p',(0,2,2.5,6.25)) for f in ('east','west')}|{'up':F('#p',(1,1,15,3.5))}))  # back apron under the high edge
    E.append(box([1,10,2.5],[15,11,10.5],{f:F('#p',(1,2,15,3)) for f in ('north','south','east','west')}))                                                    # front apron
    E.append(box([1,11.5,1.5],[15,12.5,14.5],{'up':F('#p',(1,1,15,14)),**{f:F('#lg',(0,0,14,1)) for f in ('north','south')},**{f:F('#lg',(0,0,13,1)) for f in ('east','west')}}) | {"rotation":R})
    E.append(box([1.5,12.5,1],[15,12.5,2],{'up':F('#lg',(0,0,13.5,1))}) | {"rotation":R})                                  # book stop lip
    E.append(box([1.75,12.5,1.5],[14.25,13.6,14],{'up':F('#g',(0,0,14,10)),**{f:F('#g',(0,10,14,12)) for f in ('north','south')},**{f:F('#g',(0,12,8,14)) for f in ('east','west')}}) | {"rotation":R})
    # inkpot and quill on the flat back of the desk
    E.append(box([10.5,10,13.25],[12,11.5,14.75],{f:F('#g',(14,0,15.5,1.5)) for f in ('north','south','east','west')}|{'up':F('#g',(14,0,15.5,1.5))}))
    E.append(box([11,11,13.75],[11.5,15,14.25],{f:F('#g',(14,4,14.5,11)) for f in ('north','south','east','west')}) | {"rotation":{"origin":[11.25,11,14],"axis":"z","angle":-22.5}})
    # backpack rack: two uprights and an iron rail with hooks at the back
    for x in (1,13):
        E.append(box([x,10,14],[x+2,16,16],{f:F('#bk',(0,0,2,6)) for f in ('north','south','east','west')}|{'up':F('#bt',(0,0,2,2))}))
    E.append(box([3,14.5,14.5],[13,15.5,15.5],{f:F('#i',(0,0,10,1)) for f in ('north','south','up','down')}))
    for x in (5.5,10): E.append(box([x,12.5,13.5],[x+0.5,14.5,14.5],{f:F('#br',(8,0,9,2)) for f in ('north','south','east','west','down')}))
    # pipe ports
    for x0,x1,face in ((15.5,16.25,'east'),(-0.25,0.5,'west')):
        E.append(box([x0,2.5,4.5],[x1,8.5,10.5],{face:F('#fp',(1,7,7,13)),**{f:F('#fp',(8,6,9,12)) for f in ('north','south','up','down')}}))
    nm=f'ledger_{w}'; json.dump({"textures":T,"elements":E},open(f'{O}/models/block/{nm}.json','w')); return nm

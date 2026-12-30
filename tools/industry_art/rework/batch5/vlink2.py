"""Void Link v2 (owner: a small part that sits on a pipe or a block face, not a full block): a Voidstone collar, a lens
of starry void and a dyed pairing gem. Shown on a Fluid Pipe and on a barrel's face. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/void5.py').read().replace("print('void5 ok')",""))
S=Sheet('void_link2')
S.put(0,0,["7666 6665","6544 4432","64.. ..32","64.. ..32","64.. ..32","64.. ..32","5433 3321","4322 2210"],VOID)        # collar face 8x8
S.put(2,2,["1012","0121","1210","2101"],VOID); S.im.putpixel((4,3),hx('a8eee6'))      # lens
S.put(8,0,["66666665","44444443","33333332"],VOID)                                                                         # collar edge strip
S.put(8,3,["765","543","322"],VOID)                                                                                        # cap edges
S.save()
def link(gem,face='up'):
    T={'v':'v2:void_link2','g':'minecraft:block/'+gem,'particle':'v2:void_link2'}
    E=[{'from':[4,0,4],'to':[12,1.5,12],'faces':{'up':F('#v',(0,0,8,8)),'down':F('#v',(0,0,8,8)),**{f:F('#v',(8,0,16,1.5)) for f in ('north','south','east','west')}}},
       {'from':[5,1.5,5],'to':[11,3,11],'faces':{'up':F('#v',(1,1,7,7)),**{f:F('#v',(8,1,14,2.5)) for f in ('north','south','east','west')}}},
       {'from':[6,3,6],'to':[10,3.4,10],'faces':{'up':F('#v',(2,2,6,6)),**{f:F('#v',(8,3,11,3.4)) for f in ('north','south','east','west')}}},
       {'from':[10.2,1.5,10.2],'to':[11.4,2.9,11.4],'faces':{f:F('#g',(0,0,1,1)) for f in ('north','south','east','west','up')}}]
    json.dump({'textures':T,'elements':E},open(f'{O}/models/block/vlink2_{gem}.json','w'))
link('lime_concrete'); link('magenta_concrete')
I=Sheet('void_link_item'); I.put(2,2,["....6665....","..76555543..",".7651111243.","651000100243","650010001032","651000010032",
 "650100000132","541000100032",".5410001032.",".4432222321.","..43322221..","....2221...."],VOID)
I.im.putpixel((7,6),hx('a8eee6')); I.im.putpixel((9,9),hx('7c7fb8')); I.im.putpixel((11,3),hx('7fcf4a')); I.im.putpixel((12,4),hx('5a9a30')); I.save()
print('vlink2 ok')

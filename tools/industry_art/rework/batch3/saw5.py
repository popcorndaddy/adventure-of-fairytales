"""Sawdust and Particle Board (owner's idea, 30 Dec): Sawdust item, a pressed-flake Particle Board block, and the two
recipes (4 Sawdust -> 2 Particle Board, 4 Particle Board -> 1 plank). Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/pin2.py').read().replace("print('pin2 ok')",""))
S=Sheet('particle_board'); S.put(0,0,["5554 3666 6534 4455","4433 5555 4322 6665","6662 4443 3655 5543","5541 3334 6654 4432",
 "3366 6652 2445 5553","4455 5541 3664 4466","2344 4433 5553 3655","6653 3366 6442 2544","5542 4555 4336 6653","3346 6644 2555 4432",
 "4435 5532 3466 6542","6662 3344 5543 3366","5551 4666 6432 4455","3344 3555 4321 5566","4466 6543 3555 5443","5553 2344 4666 6532"],PB); S.save()
S=Sheet('sawdust'); S.put(2,6,["....5566....","...567765...","..45676654..",".3456655443.","345565544332","234454433221",".1223322110."],PB)
S.put(3,4,["5"],PB); S.put(12,5,["6"],PB); S.put(1,11,["4"],PB); S.put(14,12,["3"],PB); S.save()
json.dump({'textures':{'a':'v2:particle_board'},'elements':[{'from':[0,0,0],'to':[16,16,16],'faces':{f:{'texture':'#a','uv':[0,0,16,16]} for f in ('north','south','east','west','up','down')}}]},open(f'{O}/models/block/particle_board.json','w'))
print('saw5 ok')

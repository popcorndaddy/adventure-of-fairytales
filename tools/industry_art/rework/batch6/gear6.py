"""Batch 6, gear made at the anvil: Builder's Wand, Grapple (iron, and Voidstone that pulls mobs and items), Tool Belt (worn,
6-slot wheel for any item), Parts Pouch. Preview only."""
import sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/void5.py').read().replace("print('void5 ok')",""))
WOOD=wood_ramp('spruce'); ROPE=['3b2a17','5a4024','7a5a34','987444','b08e58','c6a86e','dcc28a','efdcae']
LEA=['3a1e10','52301a','6a3f22','84512c','9c6438','b47a48','c9925c','dcae7c']
# Builder's Wand: vanilla stick in spruce, a brass collar, and a small brass-framed block as its head
MOON=['2c3260','363d70','404880','525e98','6475ad','8e9ecd','b7c4e5','f7faff']
S=Sheet('builders_wand')
S.put(1,7,["......32","....4321","...432..","..432...",".432....","432.....","32......","2......."][:0] or [],WOOD)
for k in range(9): S.put(1+k,14-k,["43"],WOOD)
S.put(1,14,["3"],WOOD)
S.put(9,5,["67","65","54"][:0] or ["76","54"],EMB); S.put(8,6,["6"],EMB); S.put(10,4,["5"],EMB)
S.put(10,0,["..76..",".7765.","776654",".6543.","..43..","...2.."],MOON)
S.save()
# Grapple: a three-pronged hook and a coil of rope; the Voidstone one in Voidstone with a teal glint
HOOK=["...55...","..5..5..","...56...","...65...","...65...","7..65..6","6..65..5","65.65.54",".666544."]
COIL=["..4554..",".55..54.","56.33.43","5.4..3.3","4.3..2.3","43.22.3.",".43..32.","..3322.."]
for nm,R in (('grapple',IRON),('void_grapple',VOID)):
    S=Sheet(nm); S.put(0,0,COIL,ROPE)
    for k,(x,y) in enumerate(((8,4),(9,5),(10,6))): S.put(x,y,["5" if k%2 else "4"],ROPE)
    S.put(8,7,HOOK,R)
    if nm=='void_grapple': S.im.putpixel((8,12),hx('a8eee6')); S.im.putpixel((15,12),hx('a8eee6'))
    S.save()
# Tool Belt: a leather belt with a brass buckle and two pouches
S=Sheet('tool_belt')
S.put(0,2,["....6666 6665....","..665444444566..",".654........456.","654..........456","54............45","54............45",
           "654..........456",".6554......4556.","..665555555566..","...4444444444..."],LEA)
S.put(6,9,["7666","6..4","4332"],EMB)
S.put(2,11,["5665","4554","3443",".22."],LEA); S.put(10,11,["5665","4554","3443",".22."],LEA)
S.put(3,12,["6"],EMB); S.put(11,12,["6"],EMB)
S.save()
import shutil; shutil.copy('/home/user/audit/industry-mod/res/assets/aof_industry/textures/item/parts_pouch.png',f'{TX}/parts_pouch.png')
print('gear6 ok')

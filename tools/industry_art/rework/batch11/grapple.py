"""Grapple Gun (empty and loaded) and Grapple Rope, drawn by hand at 16x16, laid out like the owner's reference: the
claw at the top-left, the barrel running down to the grip at the bottom right. Our own pixels and palette."""
from PIL import Image
O='/home/user/b1/v2/tex'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
IRON=['18171c','26252c','36363e','4a4b54','62646e','80838c','a8acb2','e2e6ea']
VOID=['0e0a16','1a1228','281c3c','382852','4a386a','604c86','8470aa','c4b4e4']
EMB=['5a1e0c','7a2a10','983a14','b8581e','d87a2c','ec9e40','ffb03a','ffe6a8']
WOOD=['24160b','3a2412','52341a','6b4522','855729','9c6a33','b5803f','c99a55']
RED=['3a0a0a','5e1210','86201a','a83224','c84a34','e06a50']
WHT=['8a8a90','b8b8be','e6e6ea']
def gun(metal,loaded,name):
    im=Image.new('RGBA',(16,16),(0,0,0,0)); P=lambda x,y,r,t: im.putpixel((x,y),hx(r[t]))
    # barrel: a 4-wide diagonal from the muzzle down to the breech, lit along its top edge, ribbed every third step
    for x in range(5,14):
        for d,t in ((-2,6),(-1,5),(0,3),(1,1)):
            y=x+d
            if 0<=y<16 and not (x==13 and d==1):
                rib=(x%3==0)
                P(x,y,metal,max(0,t-2) if rib and d<1 else t)
    for x,y in ((6,4),(9,7),(12,10)): P(x,y,metal,7)                       # glints on the top edge
    for x,y,t in ((5,3,6),(6,4,5),(5,4,4),(4,4,3),(4,5,2),(5,6,1),(4,3,5),(3,4,3)): P(x,y,EMB,t)            # brass muzzle ring
    for x,y,t in ((10,8,6),(11,9,5),(10,9,4),(10,10,3),(9,10,2),(10,11,1)): P(x,y,EMB,t)    # brass band
    P(14,12,metal,4); P(14,13,metal,2); P(13,14,metal,1)                     # breech cap
    # grip under the rear of the barrel, and the trigger
    for x,y,t in ((11,13,5),(12,13,4),(12,14,3),(10,14,5),(11,14,4),(10,15,3),(11,15,2),(9,15,4)): P(x,y,WOOD,t)
    P(9,13,EMB,6); P(8,13,EMB,4); P(9,12,EMB,3)                              # trigger and guard
    if loaded:
        for x,y,t in ((2,3,5),(3,3,4),(3,2,5),(2,2,6)): P(x,y,metal,t)                           # the claw's shank
        for x,y,t in ((1,0,5),(2,0,6),(3,0,7),(4,0,7),(5,0,7),(6,0,6),(7,1,5),(7,2,3)): P(x,y,metal,t)   # top tooth, hooked down
        for x,y,t in ((0,1,5),(0,2,6),(0,3,6),(0,4,5),(0,5,5),(0,6,4),(1,7,3),(2,7,2)): P(x,y,metal,t)   # left tooth, hooked in
        for x,y,t in ((1,1,7),(4,1,4),(5,2,3),(1,4,4),(2,5,3)): P(x,y,metal,t)                    # front spike, two inner teeth
        for x,y,r,t in ((3,4,RED,3),(4,3,RED,4),(2,4,WHT,1),(4,2,WHT,2)): P(x,y,r,t)              # rope lashed behind the claw
    else:
        for x,y,t in ((3,3,0),(2,3,2),(3,2,3),(2,2,1),(4,2,4),(2,4,3)): P(x,y,metal,t)           # the open, empty muzzle
    im.save(f'{O}/{name}.png'); return im
gun(IRON,False,'grapple_gun'); gun(IRON,True,'grapple_gun_loaded')
gun(VOID,False,'void_grapple_gun'); gun(VOID,True,'void_grapple_gun_loaded')
# Grapple Rope: a neat coil of red-and-white braided rope, the loose end trailing out
TAN=['4a2e14','6a4220','8a5a2e','a87442','c49058','d8ac74']
ROPE=["................",
      "................",
      "....bcdedcdeb...",
      "..bcedcRdcedcb..",
      ".bdcRcbbbcRcedb.",
      ".ceRb......bRdc.",
      "bdcR.bcdecb.Rced",
      "cedb.dRbbRd.bdce",
      "dcRb.eRbbRc.bRcd",
      "bcdR.bcedcb.Rcdb",
      ".cedRb....bRedc.",
      ".bdceRcbbcRdecbe",
      "..bcedcdecdecb.d",
      "....bbcdcdbb..cb",
      "...............b",
      "................"]
im=Image.new('RGBA',(16,16),(0,0,0,0))
C={'b':TAN[0],'c':TAN[2],'d':TAN[3],'e':TAN[5],'R':RED[2]}
for y,r in enumerate(ROPE):
    assert len(r)==16,(y,r)
    for x,c in enumerate(r):
        if c!='.': im.putpixel((x,y),hx(C[c]))
im.save(f'{O}/grapple_rope.png')
W=Image.new('RGB',(900,240),(139,139,139))
for i,n in enumerate(['grapple_gun','grapple_gun_loaded','void_grapple_gun','void_grapple_gun_loaded','grapple_rope']):
    a=Image.open(f'{O}/{n}.png'); b=a.resize((160,160),Image.NEAREST); W.paste(b,(10+i*175,10),b); W.paste(a,(10+i*175+70,190),a)
W.save('/tmp/gr.png'); print('ok')

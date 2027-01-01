"""Tool Belt, after the owner's reference: an arched leather belt seen from the front, steel studs, a brass buckle at the
front and brass tips on the ends. Our own pixels and palette."""
from PIL import Image
O='/home/user/b1/v2/tex'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
LEA=['1e0e08','2e160c','421f10','5a2c16','74391c','8c4824','a45c30','bc7442']
EMB=['5a1e0c','7a2a10','983a14','b8581e','d87a2c','ec9e40','ffb03a','ffe6a8']
STL=['2a2f38','3c434e','545c68','6e7784','8a939e','a8b0b8','c6ccd2','e6eaee']
G=["................",
   "................",
   "....bccccccb....",
   "..bcddddddddcb..",
   ".bdeeeeeeeeeedb.",
   ".cdcb......bcdc.",
   "bdcb........bcdb",
   "cdcbbbbbbbbbbcdc",
   "cedf6efGHfe6fdec",
   "bde5feeEFeef5edb",
   "bcdcccccccccccdb",
   ".bdcb......bcdb.",
   ".cd6b......b6dc.",
   ".bdcb......bcdb.",
   "..bD........Db..",
   "................"]
im=Image.new('RGBA',(16,16),(0,0,0,0))
for y,r in enumerate(G):
    assert len(r)==16,(y,r,len(r))
    for x,c in enumerate(r):
        if c=='.': continue
        if c.isdigit(): im.putpixel((x,y),hx(STL[int(c)]))
        elif c.isupper(): im.putpixel((x,y),hx(EMB[ord(c)-65]))
        else: im.putpixel((x,y),hx(LEA[ord(c)-97]))
im.save(f'{O}/tool_belt.png')
W=Image.new('RGB',(400,200),(139,139,139)); b=im.resize((160,160),Image.NEAREST); W.paste(b,(10,10),b); W.paste(im,(190,150),im)
ref=Image.open('/mnt/user-data/uploads/6b00b1ec-image.jpg').convert('RGB').resize((160,160)); W.paste(ref,(230,10)); W.save('/tmp/bt.png'); print('ok')

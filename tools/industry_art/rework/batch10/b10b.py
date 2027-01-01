"""Gear Fragment and Lost Blueprint redrawn by hand at 16x16 (first tries read as a blob and a gem)."""
from PIL import Image
O='/home/user/b1/v2'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
EMB=['5a1e0c','7a2a10','983a14','b8581e','d87a2c','ec9e40','ffb03a','ffe6a8']
VER=['2e5a48','3e7460','5a9478','7ab496']
def draw(name,rows,keys):
    im=Image.new('RGBA',(16,16),(0,0,0,0))
    for y,r in enumerate(rows):
        assert len(r)==16,(name,y,r)
        for x,c in enumerate(r):
            if c=='.': continue
            for st,rp in keys.items():
                o=ord(c)-ord(st)
                if 0<=o<len(rp) and c.isupper()==st.isupper(): im.putpixel((x,y),hx(rp[o])); break
            else: raise ValueError(c)
    im.save(f'{O}/tex/{name}.png')
FRAG=["................","................","................",
      ".....GH..HG.....",
      "....FGGFFGGF....",
      "..EFGGGGGGGGFE..",
      "FDEFFvFFFFFFFEDF",
      "CDEEDCCDDCCwEEDC",
      "BCvC...DC...CDCB",
      "BCC....DC....CCB",
      ".GH....HG....HG.",
      "................","................","................","................","................"]
draw('gear_fragment',FRAG,{'A':EMB,'u':VER})
BLUE=['0e2a5c','163a7a','1e4a94','2a5cae','3a70c4','5288d4','74a4e2','a8c8f0']
im=Image.new('RGBA',(16,16),(0,0,0,0)); P=lambda x,y,c: im.putpixel((x,y),hx(c))
for y in range(2,14):
    for x in range(1,15): P(x,y,BLUE[3] if (x%3==1 or y%3==1) else BLUE[2])      # blue sheet with a faint grid
for x in range(1,15): P(x,2,BLUE[5]); P(x,13,BLUE[0])
for y in range(2,14): P(1,y,BLUE[4]); P(14,y,BLUE[1])
for x,y,c in ((12,2,'.'),(13,2,'.'),(14,2,'.'),(13,3,'.'),(14,3,'.'),(14,4,'.'),
              (12,3,BLUE[6]),(12,4,BLUE[7]),(13,4,BLUE[6]),(11,2,BLUE[6]),(12,5,BLUE[1]),(13,5,BLUE[1]),(14,5,BLUE[1])):
    if c=='.': im.putpixel((x,y),(0,0,0,0))
    else: P(x,y,c)                                                                 # the top corner curls over
W=['ffffff','dce8f6']
for x,y in ((6,5),(7,5),(8,5),(9,5),(5,6),(10,6),(5,7),(10,7),(5,8),(10,8),(5,9),(10,9),(6,10),(7,10),(8,10),(9,10),
            (7,4),(8,4),(4,7),(4,8),(11,7),(11,8),(7,11),(8,11)): P(x,y,W[0])        # a gear drawn in white
for x,y in ((7,7),(8,7),(7,8),(8,8)): P(x,y,W[1])                                   # its hub
for x in range(3,13): P(x,12,W[1]) if x not in (3,12) else P(x,12,W[0])            # a dimension line under it
draw  # done
im.save(f'{O}/tex/lost_blueprint.png'); print('ok')

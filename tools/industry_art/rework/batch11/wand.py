"""Builder's Wand, simple, like the owner's reference: vanilla's stick as the shaft, a leaf-shaped faceted Moonsilver
crystal on top, a small brass collar where they meet."""
from PIL import Image
O='/home/user/b1/v2/tex'; V='/home/user/refs/mca/assets/minecraft/textures/item/'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
MOON=['20264e','2c3462','3d4577','525b90','6b76a8','8893bf','b4c0e2','eef4ff']
EMB=['5a1e0c','7a2a10','983a14','b8581e','d87a2c','ec9e40','ffb03a','ffe6a8']
st=Image.open(V+'stick.png').convert('RGBA')
im=Image.new('RGBA',(16,16),(0,0,0,0))
for y in range(16):
    for x in range(16):
        p=st.getpixel((x,y))
        if p[3] and x+y>=14: im.putpixel((x,y),p)                 # keep the lower part of the stick as the shaft
bx,by=8.0,8.0; prof=[0.9,1.6,2.2,2.5,2.5,2.1,1.5,0.8]          # leaf half-widths along its length (hand set)
cells={}
for y in range(16):
    for x in range(16):
        u=((x+0.5-bx)-(y+0.5-by))/2; v=((x+0.5-bx)+(y+0.5-by))/2
        if 0<=u<=7.4:
            w=prof[min(7,int(u))]
            if abs(v)<=w: cells[(x,y)]=(u,v,w)
for (x,y),(u,v,w) in cells.items():
    edge=any((x+dx,y+dy) not in cells for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))
    if edge: t=1 if v>0 else 2                                       # a soft outline in the crystal's own dark blue
    elif abs(v)<0.6 and 1.5<u<6: t=7                                 # the bright ridge
    elif abs(v)<1.3: t=6 if v<0 else 5                               # the inner facet
    else: t=4 if v<0 else 3                                          # the outer facet
    im.putpixel((x,y),hx(MOON[t]))
for x,y,t in ((7,8,6),(8,9,4),(6,9,3),(7,9,5),(7,10,2)): im.putpixel((x,y),hx(EMB[t]))   # brass collar
im.save(f'{O}/builders_wand.png')
W=Image.new('RGB',(400,200),(139,139,139)); b=im.resize((160,160),Image.NEAREST); W.paste(b,(10,10),b); W.paste(im,(200,150),im)
ref=Image.open('/mnt/user-data/uploads/20ad06e8-image.jpg').convert('RGB').resize((160,160)); W.paste(ref,(230,10)); W.save('/tmp/wd.png'); print('ok')

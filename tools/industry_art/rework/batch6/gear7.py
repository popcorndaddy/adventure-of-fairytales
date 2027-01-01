"""Batch 6 v2 after the owner's notes ("made with 12 pixels"): every item starts from a full vanilla item and is reworked:
Grapple from the loaded crossbow (brass fittings, a three-pronged hook in place of the arrowhead), Voidstone Grapple the same
in Voidstone, Builder's Wand from the brush (copper band in brass, a Moonsilver crystal head), Tool Belt from the lead (leather,
brass buckle, a pouch), Parts Pouch from the bundle (dark leather, brass tie, a gear peeking out). Preview only."""
import sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/gear6.py').read().replace("print('gear6 ok')",""))
VI='/home/user/refs/mca/assets/minecraft/textures/item/'
lum=lambda c:sum(c[:3])
def recolor(im,pick,ramp,lo=None,hi=None):
    """Recolour the pixels pick() selects onto ramp by brightness rank (lo..hi of the ramp)."""
    px=sorted({im.getpixel((x,y))[:3] for y in range(16) for x in range(16) if im.getpixel((x,y))[3] and pick(im.getpixel((x,y)))},key=lum)
    lo=0 if lo is None else lo; hi=7 if hi is None else hi; n=len(px)
    m={c:hx(ramp[lo+round(i*(hi-lo)/max(1,n-1))]) for i,c in enumerate(px)}
    for y in range(16):
        for x in range(16):
            c=im.getpixel((x,y))
            if c[3] and c[:3] in m: im.putpixel((x,y),m[c[:3]])
grey=lambda c:abs(c[0]-c[1])<12 and abs(c[1]-c[2])<12
DARKWOOD=['1e130a','2c1c10','3b2616','4e331d','634126','7a512f','93653c','ad7c4e']
def grapple(nm,metal,glint,string=None):
    im=Image.open(VI+'crossbow_arrow.png').convert('RGBA')
    for y in range(0,6):
        for x in range(0,6):
            c=im.getpixel((x,y))
            if c[3] and (y<=4 and x<=4): im.putpixel((x,y),(0,0,0,0))
    recolor(im,lambda c:not grey(c),DARKWOOD,0,7)
    if string: recolor(im,grey,string,3,7)
    S=Sheet(nm); S.im=im
    S.put(0,0,["7..6..",".76.5.",".675..","6.765.","5..654","....43"],metal)
    if glint:
        for p in ((0,0),(3,0),(0,3)): S.im.putpixel(p,hx(glint))
    S.save()
grapple('grapple',IRON,None); grapple('void_grapple',VOID,'a8eee6',VOID)
# Builder's Wand from the brush
im=Image.open(VI+'brush.png').convert('RGBA')
head={(x,y) for y in range(16) for x in range(16) if im.getpixel((x,y))[3] and y<=8 and x>=5}
for p in head: im.putpixel(p,(0,0,0,0))
recolor(im,lambda c:c[0]>c[2]+60 and c[0]>150,EMB,3,7)
S=Sheet('builders_wand'); S.im=im
MOONR=['1e2248','2c3260','404880','525e98','6475ad','8e9ecd','b7c4e5','f7faff']
cells={}
for y in range(9):
    for x in range(9):
        t=x+y-8; sa=x-y; w=1.6-abs(sa)/5.2
        if abs(t)<=w and abs(sa)<=7: cells[(x,y)]=t
for (x,y),t in cells.items():
    out=any((x+dx,y+dy) not in cells for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))
    c=1 if out and t>0 else 2 if out else (7 if t==0 and (x-y)%3==0 else 6 if t<0 else 5 if t==0 else 3)
    S.im.putpixel((6+x,y-1) if y>0 else (6+x,0),hx(MOONR[c]))
S.put(5,6,["6...","56..","455.",".43."],EMB)
S.save()
# Tool Belt: a carpenter's belt from the front, a pickaxe and a wrench standing in its two pouches
LEA2=['2a140a','3a1e10','52301a','6a3f22','84512c','9c6438','b47a48','c9925c']
S=Sheet('tool_belt')
S.put(1,0,["47776","5.3.5"],IRON); S.put(3,2,["5","4","4","3"],WOOD)
S.put(11,0,["6.6","566"],IRON); S.put(12,2,["5","5","4","4"],IRON)
S.put(0,6,[".666 6666 6666 666.","5555 5555 5555 5554","4545 4545 4545 4543","4444 4444 4444 4443",".333 3333 3333 333."],LEA)
S.put(6,6,["7666","6.54","6.54","6.54","5443"],EMB)
for x0 in (1,10): S.put(x0,10,["56665","67776","45554","44444","34443",".222."],LEA2)
S.put(3,11,["6"],EMB); S.put(12,11,["6"],EMB)
S.save()
# Parts Pouch from the bundle
im=Image.open(VI+'bundle_filled.png').convert('RGBA')
tie=lambda c:c[:3] in ((0xb7,0x99,0x63),(0xdf,0xc3,0x8d))
recolor(im,lambda c:not tie(c),['2a140a','3a1e10','52301a','6a3f22','84512c','9c6438','b47a48','c9925c'],0,7); recolor(im,tie,EMB,5,7)
S=Sheet('parts_pouch'); S.im=im
S.put(9,0,[".6.5.","67654",".7.4.","65543",".5.3."],IRON)
S.save()
print('gear7 ok')

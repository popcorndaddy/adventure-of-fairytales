"""Grapple Gun and Grapple Rope at 16x16, after the owner's reference: a short iron barrel with a brass muzzle ring, a wooden
pistol grip and a brass reel crank. Loaded, the four-toothed claw sits in the muzzle (its two hooked arms start from the
vanilla iron pickaxe head, plus a centre spike and an inner tooth) and red-and-white rope is wound on the barrel. Empty, the
muzzle shows dark. The rope is a hank built from vanilla string and lead colours."""
import sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/gear8.py').read().replace("print('gear8 ok')",""))
BRL=['3a260a','553a10','755318','987322','b78f2e','cfab40','e2c460','f3dd8a']
EXTRA={'#':'6e1414','@':'a82424','!':'d84840','$':'eeebe0','%':'bdb9ac'}
_K=KEY
def KEY(ch):
    if 'A'<=ch<='H': return BRL[ord(ch)-65]
    if 'q'<=ch<='x': return ['24160b','3a2412','52341a','6b4522','855729','9c6a33','b5803f','c99a55'][ord(ch)-ord('q')]
    return EXTRA.get(ch) or _K(ch)
BODY=["................","................","................","................","....DE..........","...DJIF.........",
      "...CIJGK........","....CEKONK......","......KONLK.....",".......KNMLK.H..","........KONLKG..",".......xKONLKF..",
      "......xwvKLLK...",".....xwvq.......","....xwuq........","....qqq........."]
def gun(nm,loaded,void=False):
    rows=[list(r) for r in BODY]
    if loaded:
        for (x,y) in ((4,5),(5,5),(4,6),(5,6)): rows[y][x]={(4,5):'O',(5,5):'N',(4,6):'N',(5,6):'L'}[(x,y)]
        for y,x0,seg in ((8,7,"@$#"),(9,8,"!$@"),(10,9,"@$#"),(11,10,"!$@")):   # red-and-white rope wound on the barrel
            for k,c in enumerate(seg): rows[y][x0+k]=c
    rows=[''.join(r) for r in rows]
    if void: rows=[''.join(chr(ord(c)+32) if 'I'<=c<='P' else c for c in r) for r in rows]
    im=Image.new('RGBA',(16,16),(0,0,0,0))
    if loaded:   # the claw: the vanilla iron pickaxe head (mirrored), its two hooked arms, plus a centre spike and an inner tooth
        pk=Image.open(VI+'iron_pickaxe.png').convert('RGBA').transpose(Image.FLIP_LEFT_RIGHT)
        for y in range(16):
            for x in range(16):
                c=pk.getpixel((x,y))
                if c[3] and grey(c) and y<=11 and not (x>=4 and y>=4): im.putpixel((x,y),c if sum(c[:3])>90 else hx(IRON[1]))
        if void: recolor(im,grey,VOID,0,7)
        M='i' if void else 'I'
        sp=[(1,1,'P'),(2,2,'O'),(3,3,'N'),(2,1,'L'),(1,2,'L'),(6,6,'M')]
        for (x,y,c) in sp: im.putpixel((x,y),hx(KEY(chr(ord(c)+(32 if void else 0)))))
    im=draw(nm,rows,im)
    if void:
        for p in ((1,1),(9,3),(1,9)):
            if im.getpixel(p)[3]: im.putpixel(p,hx('a8eee6'))
        im.save(f'{TX}/{nm}.png')
    return im
for v in (False,True):
    b='void_grapple_gun' if v else 'grapple_gun'
    gun(b,False,v); gun(b+'_loaded',True,v)
# Grapple Rope: a hank of red-and-white rope (the colours on the loaded gun), wound in three turns and tied
draw('grapple_rope',["................","................",".....#####......","...##@$$@!##....","..#$@!##!$@$#...",".#@$#.....#$@#..",
 ".#$@#......#@$#.",".#@$#......#$@#.",".#$!@#....#@$!#.","..#$@$####$@$#..","...##!$@@$!##...",".....######.....",
 "...........#@#..","............#$#.",".............#..","................"])
print('grap16 ok')

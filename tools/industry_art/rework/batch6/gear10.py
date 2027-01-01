"""Grapple Gun and Grapple Rope as two items (owner, 30 Dec): the gun shows empty, and loaded when rope is in your inventory
(red rope on the barrel, like the crossbow's loaded look); the rope is a coil from the vanilla lead in rope colours."""
import sys
sys.path.insert(0,'/home/user/b1')
src=open('/home/user/b1/gear9.py').read().replace("print('gear9 ok')","")
exec(src)
def gun2(nm,M,loaded):
    im=Image.open(VI+'iron_pickaxe.png').convert('RGBA').transpose(Image.FLIP_LEFT_RIGHT)
    if M=='i': recolor(im,grey,VOID,0,7)
    for y in range(5,11):
        for x in range(16):
            if x>=4 and im.getpixel((x,y))[3] and not grey(im.getpixel((x,y))): im.putpixel((x,y),(0,0,0,0))
    rows=['.'*16 for _ in range(16)]
    for y in range(5,11):
        r=list(rows[y]); band=loaded and y in (7,9)
        for k,c in enumerate(('J','O','N','L','J')):
            x=y-1+k
            if 4<=x<16: r[x]=('#' if c=='J' else '!' if c=='O' else '@') if band else chr(ord(c)+(32 if M=='i' else 0))
        rows[y]=''.join(r)
    r=list(rows[11]); r[8]='K' if M=='I' else 'k'; rows[11]=''.join(r)
    im=draw(nm,rows,im)
    if M=='i':
        for p in ((3,3),(1,6),(8,3)): im.putpixel(p,hx('a8eee6'))
        im.save(f'{TX}/{nm}.png')
for M,base in (('I','grapple_gun'),('i','void_grapple_gun')):
    gun2(base,M,False); gun2(base+'_loaded',M,True)
im=Image.open(VI+'lead.png').convert('RGBA'); recolor(im,lambda c:True,ROPE,0,7)
for (x,y) in ((5,2),(8,7),(13,10),(6,13)): im.putpixel((x,y),hx('a82a24'))
im.save(f'{TX}/grapple_rope.png')
print('gear10 ok')

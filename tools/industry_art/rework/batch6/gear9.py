"""Batch 6 v3 from the owner's references: a simple wand (diagonal stick, leaf-shaped crystal), a grapple gun (hook, barrel,
red rope wraps, wooden grip), a vanilla-style tool belt seen from the front with studs; the Parts Pouch back to its first art."""
import sys, shutil
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/gear8.py').read().replace("print('gear8 ok')",""))
_K=KEY
RED={'#':'6e1616','@':'a82a24','!':'d8504a'}
def KEY(ch): return RED.get(ch) or _K(ch)
draw('builders_wand',[
 "...........1111.","..........146651",".........1467651","........14676541","........1576541.",".......1476531..",
 ".......165421...",".......1321.....","......vtq.......",".....vtq........","....vtq.........","...vtq..........",
 "..vtq...........",".vtq............",".qq.............","................"])
def gun(nm,M):
    """Grapple gun from the vanilla iron pickaxe (mirrored): its head is the claw, the handle becomes a metal barrel with red
    rope wraps, and the last of the handle stays as the wooden grip."""
    im=Image.open(VI+'iron_pickaxe.png').convert('RGBA').transpose(Image.FLIP_LEFT_RIGHT)
    if M=='i': recolor(im,grey,VOID,0,7)
    for y in range(5,11):
        for x in range(16):
            if x>=4 and im.getpixel((x,y))[3] and not grey(im.getpixel((x,y))): im.putpixel((x,y),(0,0,0,0))
    rows=['.'*16 for _ in range(16)]
    for y in range(5,11):
        r=list(rows[y]); band=y in (7,9)
        for k,c in enumerate(('J','O','N','L','J')):
            x=y-1+k
            if 4<=x<16: r[x]=('#' if c=='J' else '!' if c=='O' else '@') if band else chr(ord(c)+(32 if M=='i' else 0))
        rows[y]=''.join(r)
    r=list(rows[11]); r[8]='K' if M=='I' else 'k'; rows[11]=''.join(r)
    return draw(nm,rows,im)
gun('grapple','I'); im=gun('void_grapple','i')
for p in ((3,3),(1,6),(8,3)): im.putpixel(p,hx('a8eee6'))
im.save(f'{TX}/void_grapple.png')
draw('tool_belt',['................', '................', '....RSSSSSSR....', '...RTTTTTTTTR...', '..ST........TS..', '.SU..........US.', 'SVU..........UVS', 'TWVVVVVVVVVVVVWT', 'TWOWWWPWWPWWWOWT', 'SVMVVVMVVMVVVMVS', 'SV.UUUUUUUUUU.VS', 'RU............UR', 'QR............RQ', '................', '................', '................'])
shutil.copy('/home/user/audit/industry-mod/res/assets/aof_industry/textures/item/parts_pouch.png',f'{TX}/parts_pouch.png')
print('gear9 ok')

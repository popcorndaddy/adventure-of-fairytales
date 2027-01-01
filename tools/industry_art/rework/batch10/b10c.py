"""Gear Fragment v3: the approved Emberbrass gear, snapped along a jagged line so a bit over half remains (hub, spokes,
four teeth), the break left bright, the rest a little tarnished, with two spots of verdigris."""
from PIL import Image
O='/home/user/b1/v2'
g=Image.open(f'{O}/tex/emberbrass_gear2.png').convert('RGBA')
JAG={0:21,1:20,2:21,3:21,4:20,5:19,6:20,7:19,8:18,9:19,10:18,11:17,12:18,13:17,14:16,15:17}   # keep x+y below this, row by row (hand placed)
out=Image.new('RGBA',(16,16),(0,0,0,0))
for y in range(16):
    for x in range(16):
        p=g.getpixel((x,y))
        if p[3]==0 or x+y>JAG[y]: continue
        r,gg,b,a=p; p=(int(r*0.9),int(gg*0.86),int(b*0.82),a)
        if x+y==JAG[y]: p=(255,222,150,255)
        elif x+y==JAG[y]-1: p=(214,150,80,255)                                    # fresh bright break
        out.putpixel((x,y),p)
for x,y,c in ((3,10,(70,124,98,255)),(4,10,(92,150,120,255)),(10,3,(92,150,120,255))):
    if out.getpixel((x,y))[3]: out.putpixel((x,y),c)
out.save(f'{O}/tex/gear_fragment.png'); print('ok')

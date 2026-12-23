"""Chapter 15's Scrying Orb, hand-placed (owner, 23 Dec: the tablet was "too futuristic ... MAGIC MOD ... NOT SIFI"): a crystal ball
of violet glass with a slow swirl inside, a white glint top-left, held in a brass claw stand. Attuned to every dimension on the Rune
Table, teal starlight glints inside it. Outlines are the glass's own darkest violet (owner's rule).
    python3 scrying_orb.py <assets/aof_industry>      (writes textures/item/scrying_orb.png and scrying_orb_dimensional.png)"""
import math, os, sys
from PIL import Image
PAL={'b':'2A1B4A','c':'4A3480','d':'6A4AA8','f':'9A72E0','g':'C8A8FF','h':'F4ECFF','a':'5A3A12','k':'8A5A1E','m':'B8832C','n':'E8B84A','e':'5FE0C8','E':'D2FFF6','s':'3A2A64'}
def grid(dim):
    g=[['.']*16 for _ in range(16)]
    cx,cy,R=7.5,6.5,5.6
    ins=lambda x,y: (x-cx)**2+(y-cy)**2<=R*R
    for y in range(16):
        for x in range(16):
            if not ins(x,y): continue
            edge=not(ins(x-1,y) and ins(x+1,y) and ins(x,y-1) and ins(x,y+1))
            if edge: g[y][x]='b'; continue
            dx,dy=(x-cx)/R,(y-cy)/R
            ang=math.atan2(dy,dx); r=math.hypot(dx,dy)
            swirl=math.sin(ang*2+r*7)>0.35
            light=-(dx+dy)
            g[y][x]=('f' if light>0.3 else 'd') if swirl else ('d' if light>0.2 else 'c' if light>-0.4 else 's')
    for (x,y) in ((5,3),(4,4),(5,4)): g[y][x]='h'
    g[3][6]='g'; g[5][4]='g'
    # the brass stand: a ring and three claws holding the orb
    for x in range(5,11): g[13][x]='m'
    g[13][4]='a'; g[13][11]='a'; g[14][5]='a'; g[14][10]='a'
    for x in range(6,10): g[14][x]='k'
    g[12][4]='n'; g[12][11]='k'; g[12][7]='n'; g[12][8]='m'
    g[11][3]='a'; g[11][12]='a'
    if dim:
        for (x,y) in ((9,5),(6,8),(10,8),(8,3),(5,9)): g[y][x]='e'
        g[7][8]='E'
    return [''.join(r) for r in g]
def img(g):
    im=Image.new('RGBA',(16,16))
    for y,row in enumerate(g):
        for x,ch in enumerate(row):
            if ch!='.': im.putpixel((x,y),tuple(int(PAL[ch][i:i+2],16) for i in (0,2,4))+(255,))
    return im
if __name__ == '__main__':
    out = sys.argv[1] + '/textures/item'; os.makedirs(out, exist_ok=True)
    img(grid(False)).save(f'{out}/scrying_orb.png'); img(grid(True)).save(f'{out}/scrying_orb_dimensional.png')

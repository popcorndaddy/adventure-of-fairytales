import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pix import draw, strip
OUT=os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../dev/quality/bees_materials/'); os.makedirs(OUT,exist_ok=True)
# Crown Sigil as a rune circle (Colten's pick, 13 Dec): gold ring with four purple marks,
# dark purple field, a small crown rune that glows (2 frames).
S={'0':'#3a2104','1':'#8a5a12','2':'#c58f2a','3':'#ecc96e','4':'#fff0a8','p':'#24103c','q':'#4c2478','v':'#8a5cc8','w':'#e2ccff'}
rng={1:(5,10),2:(3,12),3:(2,13),4:(2,13),5:(1,14),6:(1,14),7:(1,14),8:(1,14),9:(1,14),10:(1,14),11:(2,13),12:(2,13),13:(3,12),14:(5,10)}
inside=lambda x,y: y in rng and rng[y][0]<=x<=rng[y][1]
# Ring and field (the first center rune read as a cactus and is replaced below)
# --- 2 px ring, dark purple field, small separated rune with a glow
g=[['.']*16 for _ in range(16)]
for y in range(16):
    for x in range(16):
        if not inside(x,y): continue
        g[y][x]='0' if not all(inside(x+dx,y+dy) for dx,dy in ((1,0),(-1,0),(0,1),(0,-1))) else 'p'
for y in range(16):
    for x in range(16):
        if g[y][x]=='p' and any(g[y+dy][x+dx]=='0' for dx,dy in ((1,0),(-1,0),(0,1),(0,-1))):
            d=(x-7.5)+(y-7.5); g[y][x]='3' if d<-3 else ('2' if d<4 else '1')
for x,y in [(7,2),(8,2),(7,13),(8,13),(2,7),(2,8),(13,7),(13,8)]: g[y][x]='v'
rune=[(5,5),(5,6),(7,4),(8,4),(7,5),(8,5),(7,6),(8,6),(10,5),(10,6)]+[(x,7) for x in range(5,11)]+[(7,8),(8,8),(7,9),(8,9),(6,10),(7,10),(8,10),(9,10)]
for x,y in rune: g[y][x]='4'
for x,y in rune:
    if g[y][x+1]!='4' and g[y+1][x]!='4': g[y][x]='3'
for x,y in rune:
    for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)):
        if g[y+dy][x+dx]=='p': g[y+dy][x+dx]='q'
rows=["".join(r) for r in g]
b=[r.replace('q','v') for r in rows]
# --- round 4: same ring, center is a clear crown (8 wide, three points, deep valleys)
g=[list(r) for r in rows]
for x,y in rune:
    g[y][x]='p'
    for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)):
        if g[y+dy][x+dx]=='q': g[y+dy][x+dx]='p'
crown={(4,4):'4',(7,4):'4',(8,4):'4',(11,4):'3',
       (4,5):'4',(5,5):'3',(7,5):'4',(8,5):'3',(10,5):'3',(11,5):'2',
       }
for x in range(4,12): crown[(x,6)]='3'; crown[(x,7)]='3'
crown[(4,6)]='4'; crown[(4,7)]='4'; crown[(11,6)]='2'; crown[(11,7)]='2'
for x in range(4,12): crown[(x,8)]='4' if x<7 else '2'
for x in range(4,12): crown[(x,9)]='1'
crown={(x,y+1):c for (x,y),c in crown.items()}
for (x,y),c in crown.items(): g[y][x]=c
for (x,y) in crown:
    for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)):
        if g[y+dy][x+dx]=='p': g[y+dy][x+dx]='q'
rows4=["".join(r) for r in g]
b=[r.replace('q','v') for r in rows4]
strip([draw(rows4,S),draw(b,S)]).save(OUT+'crown_sigil.png')

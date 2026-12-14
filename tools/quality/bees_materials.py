import sys; sys.path.insert(0,'' + __import__('os').path.dirname(__file__) + '')
from pix import draw, strip
OUT=__import__('os').path.join(__import__('os').path.dirname(__file__),'../../dev/quality/bees_materials/')
import os; os.makedirs(OUT,exist_ok=True)
S={}
# ---------------- Bloom Pollen: soft golden mound with a pink petal resting on top
S['bloom_pollen']=(dict(zip('012345pqr',['#6e3f10','#9a5e16','#c4861c','#e3ad2a','#f6d04a','#fff09a','#a8406e','#e2789f','#ffc0d8'])),[
"................",
"................",
"................",
"..........qq....",
".........prq....",
".......1pq......",
"......1354......",
".....135431.....",
"....13544531....",
"...1354435431...",
"..134553434431..",
"..133454354321..",
"...0234332210...",
".....001100.....",
"................",
"................"])
# ---------------- Sovereign Pollen: two packed pollen pellets (a bee's pollen load), royal gold with a twinkle
def stamp(rows, sub, ox, oy):
    for y,r in enumerate(sub):
        for x,c in enumerate(r):
            if c!='.': rows[oy+y][ox+x]=c
spal=dict(zip('012345sSv',['#3a1c44','#5e2c3a','#b06a1c','#dc9a26','#f4c444','#fff0a8','#fff2b4','#ffffff','#6a3e9e']))
g=[list('.'*16) for _ in range(16)]
stamp(g,[".1111.","145531","155431","144321","12v220",".0000."],9,4)
stamp(g,["..1111..",".145531.","13555431","14554321","13443321","1233v220",".02vv20.","..0000.."],3,6)
stamp(g,[".s.","sSs",".s."],12,1)
S['sovereign_pollen']=(spal,[''.join(r) for r in g])
# ---------------- Warding Pollen: violet heap inside a ring of pale floating specks
S['warding_pollen']=(dict(zip('012345w',['#2c1a4e','#4c3184','#6e4cb4','#9474d8','#bea4f0','#ece0ff','#cfe6ff'])),[
"................",
"................",
"......w..w......",
"...w........w...",
".......11.......",
"......1341......",
".w...135431...w.",
"....13544531....",
"w..1345435421..w",
"...1354543321...",
".w.0234332210.w.",
"....00122100....",
"...w........w...",
"......w..w......",
"................",
"................"])
for k,(pal,g) in S.items(): draw(g,pal).save(OUT+k+'.png')
# ---------------- Charged Pollen: low blue heap; static lifts single grains above it; sparks jump (animated)
cpal=dict(zip('012345yz',['#0e2552','#1d4e9a','#2f7fd2','#5cb8f0','#a8e6ff','#f0fcff','#fff27a','#ffffff']))
heap=[
".......11.......",
".....113411.....",
"....13454331....",
"...1345543421...",
"..134554345321..",
"..123445433210..",
"...0123343210...",
"....00111100...."]
def cframe(grains):
    rows=[list('.'*16) for _ in range(16)]
    for y,r in enumerate(heap):
        for x,c in enumerate(r):
            if c!='.': rows[7+y][x]=c
    for (x,y,c) in grains: rows[y][x]=c
    return draw([''.join(r) for r in rows],cpal)
frames=[cframe([(5,3,'4'),(11,3,'4'),(8,4,'4'),(6,5,'3'),(11,5,'3')]),
        cframe([(5,2,'4'),(11,2,'z'),(8,3,'4'),(6,4,'3'),(11,4,'3'),(10,3,'y'),(12,1,'y')]),
        cframe([(5,3,'z'),(11,3,'4'),(8,2,'4'),(6,5,'3'),(11,5,'3'),(4,2,'y'),(4,4,'y')]),
        cframe([(5,4,'4'),(11,3,'4'),(8,4,'z'),(6,5,'3'),(11,6,'3'),(8,5,'y'),(9,6,'y')])]
strip(frames).save(OUT+'charged_pollen.png')
# ---------------- Royal Resin: a lump of golden amber with a facet glint and a trapped speck
S2={}
S2['royal_resin']=(dict(zip('012345k',['#5a2608','#8c4410','#b8681a','#e09a2c','#f8c860','#fff2c8','#3a1606'])),[
"................",
"................",
"................",
"................",
"......1111......",
"....11455311....",
"...1455543321...",
"..134554332221..",
"..1345432k3321..",
"..133432233431..",
"..123322334321..",
"...0122233210...",
"....00111100....",
"................",
"................",
"................"])
# ---------------- Storm Resin: a faceted blue-teal chunk with a lightning crack frozen inside
S2['storm_resin']=(dict(zip('012345b',['#0c2c46','#1a5878','#2a88a6','#4cbcd4','#98e6f0','#ecfcff','#fff6a8'])),[
"................",
"................",
"................",
".......111......",
".....1144411....",
"....145555441...",
"...14555554421..",
"..1344444b4321..",
"..133333b33221..",
"..1333bbb33221..",
"..13333b332211..",
"..12333b322210..",
"...0122221100...",
"....000000......",
"................",
"................"])
# ---------------- Ward Resin: a smooth violet bead with a pale ward ring set in its face
S2['ward_resin']=(dict(zip('012345r',['#2a1650','#4a2c88','#6c48b8','#9270dc','#c0a8f2','#f2eaff','#dff4ff'])),[
"................",
"................",
"................",
"......1111......",
"....11344311....",
"...1345544321...",
"...14554r4321...",
"..13454r3r3321..",
"..1344r333r221..",
"..13343r3r3221..",
"...12333r32210..",
"...0122222110...",
"....00111100....",
"................",
"................",
"................"])
for k,(pal,g) in S2.items(): draw(g,pal).save(OUT+k+'.png')
# ---------------- Nursery Wax: a broken piece of pale brood comb, most cells capped with wax
S3={}
npal=dict(zip('012345hc',['#6a4818','#9a7230','#c49a4a','#e6c47a','#f6e0a6','#fff8dc','#b48a3e','#d8b062']))
mask=[
"................",
"................",
"................",
".....111111.....",
"...1111111111...",
"..111111111111..",
"..1111111111111.",
".11111111111111.",
".11111111111111.",
".1111111111111..",
"..111111111111..",
"..11111111111...",
"....1111111.....",
"................",
"................",
"................"]
open_cells={(1,1),(3,2)}
g=[list('.'*16) for _ in range(16)]
for y in range(16):
    for x in range(16):
        if mask[y][x]=='.': continue
        band=y//3; off=2 if band%2 else 0
        cx=(x+off)//4
        wall = (y%3==0) or ((x+off)%4==0)
        if wall: c='h'
        else:
            first = ((x+off)%4==1 and y%3==1)
            c = ('3' if (cx,band) in open_cells else ('5' if first else '4'))
        g[y][x]=c
# outline: edge pixels of the mask, lit top-left
for y in range(16):
    for x in range(16):
        if mask[y][x]=='.': continue
        n=lambda xx,yy: 0<=xx<16 and 0<=yy<16 and mask[yy][xx]!='.'
        if not (n(x-1,y) and n(x+1,y) and n(x,y-1) and n(x,y+1)):
            g[y][x] = '1' if (not n(x,y-1) or not n(x-1,y)) else '0'
S3['nursery_wax']=(npal,[''.join(r) for r in g])
S3['wardweave']=(dict(zip('012345t',['#24143e','#3e2670','#5c3ca0','#7e5cc8','#a888e4','#cfbcf6','#d8f0ff'])),[
"................",
"................",
"................",
"................",
".....111111111..",
"....15555555541.",
"...144444444431.",
"..1t4t4t4t4t431.",
"..1343334333421.",
"..1222222222221.",
"..1334333433321.",
"..1222222222210.",
"..1333433343210.",
"...00000000000..",
"................",
"................"])
for k,(pal,g) in S3.items(): draw(g,pal).save(OUT+k+'.png')

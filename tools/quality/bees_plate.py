import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pix import draw, strip
OUT=os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../dev/quality/bees_materials/'); os.makedirs(OUT,exist_ok=True)
# Stormforged Plate, two options. Palette shared with the original platings.
P={'0':'#15161d','1':'#2b2e3b','2':'#3c4152','3':'#565c70','4':'#7e8498','5':'#aeb4c4','7':'#d9dde6','6':'#5fe3f5','8':'#2a8fa8','c':'#e6feff','r':'#9aa0b2'}
def chk(g):
    assert len(g)==16 and all(len(r)==16 for r in g); return g
def put(g,pts):
    g=[list(r) for r in g]
    for x,y,c in pts: g[y][x]=c
    return ["".join(r) for r in g]
# Option A: same framed panel as the platings, polished: bevel, corner rivets, brushed sheen, clean bolt
A=[
"................",
"................",
"..000000000000..",
"..057777777750..",
"..07r333333r40..",
"..073333333240..",
"..073333332240..",
"..073333322240..",
"..073333222240..",
"..073332222140..",
"..07r322222r40..",
"..054444444430..",
"..000000000000..",
"................",
"................",
"................"]
# --- round 4: a true zigzag bolt
b4=[(10,4),(9,5),(8,6),(7,7),(8,7),(9,7),(10,7),(9,8),(8,9),(7,10)]
g4=[(11,4),(10,5),(9,6),(10,8),(9,9),(8,10)]
A4=put(A,[(x,y,'6') for x,y in b4]+[(x,y,'8') for x,y in g4])
A4b=put(A4,[(10,4,'c'),(9,5,'c'),(7,7,'c'),(9,8,'c')])
A4c=put(A4,[(x,y,'c') for x,y in b4]+[(x,y,'6') for x,y in g4])
strip([draw(chk(A4),P),draw(chk(A4b),P),draw(chk(A4c),P),draw(chk(A4b),P)]).save(OUT+'stormforged_plate_option1.png')
# Option B: a thick forged slab in the netherite-ingot silhouette, steel with a cyan bolt cut along its top
B=[
"................",
"................",
"..........00....",
".......000550...",
"....000557755...",
".0005577777540..",
"05557744444430.",
"0544444444443320",
"0244444443333320",
"0233344333322220",
"023333322222200.",
".0233332220000..",
"..02322000......",
"...0000.........",
"................",
"................"]
B[6]="0555774444444330"
bb=[(9,5,'6'),(10,5,'6'),(8,6,'6'),(9,6,'6'),(6,7,'6'),(7,7,'6'),(8,7,'6'),(5,8,'6'),(6,8,'6')]
bs=[(11,5,'8'),(10,6,'8'),(9,7,'8'),(7,8,'8'),(5,9,'8')]
b0=put(B,bb+bs); b1=put(b0,[(9,5,'c'),(6,7,'c')]); b2=put(b0,[(x,y,'c') for x,y,_ in bb])
strip([draw(chk(b0),P),draw(chk(b1),P),draw(chk(b2),P),draw(chk(b1),P)]).save(OUT+'stormforged_plate_option2.png')

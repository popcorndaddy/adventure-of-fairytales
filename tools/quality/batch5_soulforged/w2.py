from sf import *
def blank(): return [list('.'*32) for _ in range(32)]
def put(g,rows,ox=0,oy=0):
    for y,r in enumerate(rows):
        for x,ch in enumerate(r):
            if ch!=' ' and ch!='_': 
                if ch=='.' : continue
                g[oy+y][ox+x]=ch
def fin(g): return [''.join(r) for r in g]
# ---- Soul Scythe
def scythe():
    g=blank()
    # snath: 45 degree, 2 px wide, top (25,9) down to (5,29)
    for y in range(9,30):
        x=25-(y-9)
        for dx,ch in ((-1,'o'),(0,'6'),(1,'4'),(2,'2'),(3,'o')):
            if g[y][x+dx]=='.' or ch!='o': g[y][x+dx]=ch
    put(g,[
"................oooooo..........",
"............oooo677665oo........",
".........ooo567776hh5543o.......",
".......oo56776hhhh54444433o.....",
"......o5677hhh5444444444433o....",
".....o567hh544dddeeeeeddd443o...",
"....o567h544ddeeoooooooeedd43o..",
"...o56h544deoo........ooo8d4o...",
"...o6h44deoo..........oo85o.....",
"..o5h44eoo..............o.......",
"..o6h4eo........................",
"..o5g4eo........................",
"..o4dco.........................",
"..odeo..........................",
"...oo...........................",
],0,1)
    def outl(pts):
        for (x,y,ch) in pts: g[y][x]=ch
        for (x,y,ch) in pts:
            for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)):
                if g[y+dy][x+dx]=='.': g[y+dy][x+dx]='o'
    outl([(15,17,'b'),(14,16,'c'),(13,15,'d')])
    # bone wraps and collar
    for y,(a,b) in {10:('c','b'),11:('d','b'),20:('c','a'),21:('d','b'),24:('c','a'),25:('d','b')}.items():
        x=25-(y-9); g[y][x]=a; g[y][x+1]=b; g[y][x+2]='a'
    put(g,[
".ooo.",
"ocdco",
"obhbo",
"oagao",
".ooo.",
],2,27)
    return fin(g)
PIECES['scythe']=scythe()
if __name__=='__main__':
    V='/home/user/ref/mcassets/assets/minecraft/textures/item/'
    sheet(['scythe'],[V+'netherite_hoe.png',V+'netherite_sword.png'])
def staff():
    g=blank()
    put(g,[
"........................g.......",
".......................ghg......",
"...................oo.ghjhg.oo..",
"..................o76oghiihgo54o",
"..................o6o..hih..o4o.",
"..................o65o..g..o43o.",
"...................o65ooooo543o.",
"....................o5odeedo3o..",
"....................oodeeeedoo..",
"....................odo1do1coo..",
"....................odhodhcbo...",
"....................oodcocbo....",
".....................obcbcbo....",
".....................oo5o4oo....",
"......................o53o......",
"......................ooo.......",
])
    for y in range(15,30):
        x=22-(y-15)
        for dx,ch in ((-1,'o'),(0,'6'),(1,'4'),(2,'2'),(3,'o')):
            if g[y][x+dx]=='.' or ch!='o': g[y][x+dx]=ch
    for y,(a,b) in {18:('c','b'),19:('d','b'),26:('c','a'),27:('d','b')}.items():
        x=22-(y-15); g[y][x]=a; g[y][x+1]=b; g[y][x+2]='a'
    put(g,[
".ooo.",
"obcbo",
"oacao",
".ooo.",
],4,28)
    return fin(g)
PIECES['staff']=staff()
if __name__=='__main__':
    S='/tmp/refs/'
    sheet(['scythe','staff'],[S+'iss_blood_staff_gui.png'])
import conv
def bow():
    rows=conv.grid('bow')
    out=[]
    for y,r in enumerate(rows):
        r=list(r)
        for x,ch in enumerate(r):
            # the string: the 1-px diagonal of bone tones to the right of the limbs
            if ch in 'bcd' and 29<=x+y<=32 and x>=8 and y>=6: r[x]='g' if (x+y)%2 else 'h'
        out.append(''.join(r))
    return out
PIECES['bow']=bow()
SHIELD=[
"bccccccccccb",
"c2333333332a",
"c3d344443d2a",
"c3343334432a",
"c3343334432a",
"c3343334432a",
"c33bccccb32a",
"c3bdeeeedb2a",
"c3dihddihd2a",
"c3cddoodcb2a",
"c3bodododo2a",
"c33obbbbo32a",
"c3343g34432a",
"c3343334432a",
"c3343334432a",
"c3343334432a",
"c3343334432a",
"c3343334432a",
"c3d344443d2a",
"c2333333332a",
"c2333333332a",
"baaaaaaaaaab",
]
g=blank(); put(g,SHIELD,10,5); PIECES['shield_face']=fin(g)
ING=["................","................","..........33....",".......333675...","....3336777765..",".33367777777765.","3877777777778883","3677777778885561","3677778885554451","3668885554444441","355855444444411.",".357444444111...","..36444111......","...3111.........","................","................"]
ING=[r.replace('1','o') for r in ING]
for x,y,c in ((5,6,'h'),(6,6,'i'),(7,5,'j'),(8,5,'i'),(9,5,'h')):
    r=list(ING[y]); r[x]=c; ING[y]=''.join(r)
PIECES['ingot16']=ING
if __name__=='__main__':
    sheet(['bow','shield_face'],['/home/user/aof/mysticalbees-mod/res/assets/mysticalbees/textures/item/stormforged_bow.png','/home/user/ref/mcassets/assets/minecraft/textures/item/bow.png'])

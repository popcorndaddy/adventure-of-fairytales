from sf import *
def blank(): return [list('.'*32) for _ in range(32)]
def put(g,rows,ox=0,oy=0):
    for y,r in enumerate(rows):
        for x,ch in enumerate(r):
            if ch!=' ' and ch!='_': 
                if ch=='.' : continue
                g[oy+y][ox+x]=ch
def fin(g): return [''.join(r) for r in g]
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

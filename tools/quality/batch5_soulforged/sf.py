from PIL import Image
PAL={'o':(28,12,40),
 '1':(32,18,46),'2':(46,28,66),'3':(62,40,88),'4':(80,54,112),'5':(100,70,136),'6':(124,92,162),'7':(152,120,190),'8':(186,160,218),
 'a':(108,92,78),'b':(146,130,106),'c':(186,172,142),'d':(218,208,180),'e':(244,238,220),
 'g':(3,150,154),'h':(42,201,207),'i':(116,241,245),'j':(214,254,255)}
DARK={**{str(i):str(max(1,i-1)) for i in range(1,9)},'e':'d','d':'c','c':'b','b':'a','a':'a'}
def mirror(rows, darken=True):
    out=[]
    for r in rows:
        assert len(r)==16,(r,len(r))
        right=''.join(DARK.get(ch,ch) if darken else ch for ch in reversed(r))
        out.append(r+right)
    return out
def pad(rows,top=0,h=32):
    rows=['.'*len(rows[0])]*top+rows
    return rows+['.'*len(rows[0])]*(h-len(rows))
def img(rows):
    w=len(rows[0]); im=Image.new('RGBA',(w,len(rows)),(0,0,0,0)); px=im.load()
    for y,r in enumerate(rows):
        assert len(r)==w,(y,r)
        for x,ch in enumerate(r):
            if ch!='.': px[x,y]=PAL[ch]+(255,)
    return im
HELMET=mirror([
"..ooo.....oooooo",
".odddo...o887766",
"oddccbo.o8776655",
"odcoobbo87766554",
"ocbo.oaa76655443",
"ocbo..o766554433",
"obao.o7665544333",
"obao.o665544332h",
".oaaoocddccccchj",
"..ooo.oabbbaaaag",
".....o54ooo44332",
".....o54o1ijho32",
".....o543ohi1o32",
".....o5433ogoo22",
".....o544332222o",
".....o54433222oo",
".....oo4bcccccbb",
"......o3dodododo",
"......o3cocococo",
"......oo3abababa",
".......oo3322222",
".........ooooooo",
])
PIECES={'helmet':pad(HELMET,4)}
def sheet(names, refs=(), sc=10, path='/tmp/sheet.png'):
    ims=[Image.open(f).convert('RGBA') for f in refs]+[img(PIECES[n]) for n in names]
    cell=34*sc; out=Image.new('RGBA',(cell*len(ims),cell+36*3),(139,139,139,255))
    for i,im in enumerate(ims):
        w,h=im.size; im=im.crop((0,0,w,w)); big=im.resize((32*sc,32*sc),Image.NEAREST)
        out.paste(big,(i*cell+sc,sc),big)
        sm=im.resize((32,32),Image.NEAREST) if w==16 else im
        sm2=sm.resize((64,64),Image.NEAREST)
        out.paste(sm,(i*cell+sc,cell+10),sm); out.paste(sm2,(i*cell+sc+50,cell+10),sm2)
    out.save(path)
if __name__=='__main__':
    import sys
    S='/home/user/aof/mysticalbees-mod/res/assets/mysticalbees/textures/item/'
    V='/home/user/ref/mcassets/assets/minecraft/textures/item/'
    sheet(['helmet'],[V+'netherite_helmet.png',S+'stormforged_helmet.png'])

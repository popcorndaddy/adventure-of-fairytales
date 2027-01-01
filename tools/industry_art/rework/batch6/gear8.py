"""Batch 6 v3: full hand-drawn grids with letter keys per material (wood q-x, brass A-H, iron I-P, crystal 0-7,
leather a-h, dark leather p? see KEY)."""
import sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/gear7.py').read().replace("print('gear7 ok')",""))
MOONR=['1e2248','2c3260','404880','525e98','6475ad','8e9ecd','b7c4e5','f7faff']
LEA2=['2a140a','3a1e10','52301a','6a3f22','84512c','9c6438','b47a48','c9925c']
def KEY(ch):
    for base,R in (('0',MOONR),('A',EMB),('I',IRON),('a',LEA),('q',WOOD),('Q',LEA2),('i',VOID)):
        o=ord(ch)-ord(base)
        if 0<=o<8: return R[o]
def draw(name,rows,base=None):
    im=base or Image.new('RGBA',(16,16),(0,0,0,0))
    for y,r in enumerate(rows):
        r=r.replace(' ','')
        assert len(r)==16,(name,y,r)
        for x,c in enumerate(r):
            if c!='.': im.putpixel((x,y),hx(KEY(c)))
    im.save(f'{TX}/{name}.png'); return im
draw('builders_wand',[
 "............1...","...........171..","..........17741.",".........1777441",".........1666331",".........1665321",
 ".........G15321D",".........FG121EC","..........FGGEC.",".........GE.....","........FD......",".......vs.......",
 "......vs........",".....vs.........","....GE..........","...FC..........."])
draw('tool_belt',[
 "..MNNM.....NOOOO","..L.vs.L...MNNNL","..K.vs.....uvs..","....vs.....uvs..","....vs......vs..","....vs......vs..",
 ".WWWWWHGGFWWWWW.","VVVVVVG..EVVVVVU","UVUVUVG.DEUVUVUT","UUUUUUG..EUUUUUT",".TTTTTFEEDTTTTT.",
 "effffe.....effff","fgggge.....fgggg","dGEeed.....dGEee","dddddc.....ddddd","cdddcb.....cdddc"])
HOOK=[".....NOON.......","....N....N.gfe..","....M....M....e.",".....MNNM.....d.","......OM......d.","......OM....dd..",
 "......OM...d..d.","......OM....dd..",".N....OM....N...","NM....OM....NM..","NM....OM....NM..",".NM...OM...NM...",
 "..NM..OM..NM....","...MMNOMNML.....","....LMONML......",".....LMML......."]
draw('grapple',HOOK)
im=draw('void_grapple',[''.join(chr(ord(c)+32) if 'I'<=c<='P' else c for c in r) for r in HOOK])
for p in ((6,0),(1,9),(13,9)): im.putpixel(p,hx('a8eee6'))
im.save(f'{TX}/void_grapple.png')
im=Image.open(VI+'bundle_filled.png').convert('RGBA')
tie=lambda c:c[:3] in ((0xb7,0x99,0x63),(0xdf,0xc3,0x8d))
recolor(im,lambda c:not tie(c),LEA2,0,6); recolor(im,tie,EMB,4,7)
draw('parts_pouch',["........NOOM....","........ONNM....",".......NN.LLK...",".........MLL....","........K.K.....",]+['.'*16]*11,im)
print('gear8 ok')

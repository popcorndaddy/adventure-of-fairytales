from PIL import Image
SH=[
".OOOOOOOOOOOOOO.",
".OGGGGGGGGGGGGO.",
".OGffffffffffGO.",
".OGffffffffffGO.",
".OGffffffffffGO.",
".OGffffffffffGO.",
".OGffffffffffGO.",
".OGffffffffffGO.",
".OGffffffffffGO.",
".OGffffffffffGO.",
".OGffffffffffGO.",
"..OGffffffffGO..",
"...OGffffffGO...",
"....OGffffGO....",
".....OGGGGO.....",
"......OOOO......"]
SYM={
'knight':["....Hs....", "....Hs....", "....Hs....", "....Hs....", "....Hs....", "....Hs....", ".gggggggg.", "....bb....", "....bb....", "...gggg..."],
'ranger':["......HHH.", ".......#H.", "......#.#.", ".....#....", "....#.....", "...#......", "..##......", "..ss......", ".s.s......"],
'mage':["..........", "....##....", "....##....", "...####...", ".########.", "...####...", "....##....", "....##....", ".........."],
'farmer':["....H.H...", "..H.##....", "...##.H...", "..H.##....", "...##.H...", "..H.##....", "...#s.....", "....s.s...", "....ss....", "....s....."],
'miner':["..####....", "...HHH#...", "......H#..", "......bH#.", ".....b..H#", "....b...H#", "...b....H#", "..b......#", ".b........", ".........."],
'rogue':["..........", "....####..", "...##.....", "..##......", "..##...#..", "..##..###.", "..##...#..", "...##.....", "....####.."],
'human':["..........","....##....","...####...","..######..",".########.","..######..","...####...","....##....",".........."]}
COL={'human':0xC9BFA8,'knight':0xD8B56A,'ranger':0x8FC07A,'mage':0xA983E6,'farmer':0xD7A14A,'miner':0xD07A4E,'rogue':0x6FA3C9}
def rgb(h): return ((h>>16)&255,(h>>8)&255,h&255)
def mix(a,b,t): return tuple(int(a[i]*(1-t)+b[i]*t) for i in range(3))
def make(name):
    c=rgb(COL[name]); img=Image.new('RGBA',(16,16))
    O=(40,26,14); G=(226,184,74); Gd=(160,118,40)
    field=mix(c,(10,10,16),0.55); fieldL=mix(c,(10,10,16),0.40)
    light=mix(c,(255,250,235),0.75); shade=mix(c,(255,250,235),0.25)
    for y,r in enumerate(SH):
        for x,ch in enumerate(r):
            if ch=='O': img.putpixel((x,y),O+(255,))
            elif ch=='G': img.putpixel((x,y),(G if x<8 and y<10 else Gd)+(255,))
            elif ch=='f': img.putpixel((x,y),(fieldL if y==2 else field)+(255,))
    s=SYM[name]
    oy=3; ox=3
    for y,r in enumerate(s):
        for x,ch in enumerate(r):
            v={'#':light,'s':shade,'H':(255,252,240),'g':(232,190,78),'b':(122,82,44)}.get(ch)
            if v: img.putpixel((ox+x,oy+y),v+(255,))
    px=img.load(); pts={(ox+x,oy+y) for y,r in enumerate(s) for x,ch in enumerate(r) if ch in '#sHgb'}
    dark=mix(c,(0,0,0),0.82)
    for (X,Y) in pts:
        for dx,dy in ((1,0),(-1,0),(0,1),(0,-1),(1,1)):
            X2,Y2=X+dx,Y+dy
            if (X2,Y2) not in pts and 0<=Y2<16 and 0<=X2<16 and SH[Y2][X2]=='f': px[X2,Y2]=dark+(255,)
    return img
import sys
names=['human','knight','ranger','mage','farmer','miner','rogue']
sheet=Image.new('RGBA',(len(names)*144,144),(28,30,38,255))
for i,n in enumerate(names):
    im=make(n); im.save(f'{n}.png')
    sheet.paste(im.resize((128,128),Image.NEAREST),(i*144+8,8),im.resize((128,128),Image.NEAREST))
sheet.save('sheet.png')

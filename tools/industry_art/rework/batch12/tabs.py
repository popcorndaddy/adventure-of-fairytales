"""Batch 12: tab icons for the 15-tab Artificer's Journal. Existing approved icons are kept; new ones come from vanilla
(wheat, lantern, brush, made to fit 13x14) or our approved art (Voidstone Shard), plus a hand-drawn Tool Belt."""
import sys; sys.path.insert(0,'/home/user/adventure-of-fairytales/tools/book_style')
from PIL import Image, ImageDraw
import tab_icons as T
V='/home/user/refs/mca/assets/minecraft/textures/'
def L(p): return Image.open(p).convert('RGBA')
BELT=("""
....OOOOO....
..OOLLLLLOO..
.OLLDOOODLLO.
.OLDO...ODLO.
OLDO.....ODLO
OLO.......OLO
OLDO.....ODLO
OLLDOOOOODLLO
OHKKLEEELKKHO
ODKKLEBELKKDO
.OODDEEEDDOO.
...OOOOOOO...
""",{"O":(70,36,18),"D":(122,64,30),"L":(166,90,44),"H":(204,128,68),"E":(236,170,60),"B":(132,70,28),"K":(64,52,48)})
new={'world':L(V+'item/wheat.png').crop((1,0,16,16)).resize((13,14),Image.NEAREST),
     'gear':T.draw(BELT),'void':L('/home/user/b1/v2/tex/voidstone_shard.png').crop((2,2,14,15)),
     'decor':L(V+'item/lantern.png').crop((5,1,11,14)),'discoveries':L(V+'item/brush.png').crop((1,1,15,15)).resize((13,13),Image.NEAREST)}
order=[('Getting Started',T.draw(T.HAMMER)),('Fire',T.draw(T.FLAME)),('Turning',T.draw(T.COG)),('Metals and Ore',T.draw(T.ORE)),
 ('Pipes and Storage',T.draw(T.CHEST)),('Working the World',new['world']),('Gear',new['gear']),('Automation',T.draw(T.GRID)),
 ('Resonance',T.draw(T.CRYSTAL)),('Runes',T.draw(T.RUNESTONE)),('The Rune Core',T.draw(T.CORE)),('The Quarry',T.draw(T.PICK)),
 ('The Void',new['void']),('Decor',new['decor']),('Discoveries',new['discoveries'])]
sheet=L('/home/user/audit/industry-mod/res/assets/aof_industry/textures/gui/books/artificers_journal.png')
tab=sheet.crop((256,0,280,18))
def strip(scale):
    W=Image.new('RGBA',(15*26*scale+20,(18+14)*scale+10),(110,92,72,255)); d=ImageDraw.Draw(W)
    for i,(n,ic) in enumerate(order):
        t=tab.copy(); t.alpha_composite(ic,((24-ic.size[0])//2+1,(18-ic.size[1])//2))
        W.alpha_composite(t.resize((24*scale,18*scale),Image.NEAREST),(10+i*26*scale,5))
        if scale>=4: d.text((10+i*26*scale,5+19*scale),f'{i+1}. {n}',fill=(255,240,210))
    return W
a=strip(2); b=strip(5)
out=Image.new('RGBA',(b.size[0],a.size[1]+b.size[1]+10),(110,92,72,255)); out.alpha_composite(a,(0,0)); out.alpha_composite(b,(0,a.size[1]+10))
out.save('/mnt/project-files/aof-previews/industry/rework/batch12_journal_tabs.png'); print(out.size)

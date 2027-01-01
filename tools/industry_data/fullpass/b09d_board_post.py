"""Batch 9, part 4: Mailbox and Letters, the Pin Board, stickers and Sticky Notes."""
from lib import *
from PIL import Image
import importlib; b9=importlib.import_module('b09b_pieces')
# the eight sticker shapes, 11 across: # is the shape, o a hole in it
SH={'dot':["...#####...","..#######..",".#########.","###########","###########","###########","###########","###########",".#########.","..#######..","...#####..."],
'star':[".....#.....",".....#.....","....###....","....###....","###########",".#########.","..#######..","..#######..",".####.####.",".##.....##.","#.........#"],
'heart':["..##...##..",".####.####.","###########","###########","###########",".#########.",".#########.","..#######..","...#####...","....###....",".....#....."],
'arrow':[".....#.....","....###....","...#####...","..#######..",".#########.","###########","...#####...","...#####...","...#####...","...#####...","...#####..."],
'crown':["#....#....#","#....#....#","##..###..##","##..###..##","###.###.###","###########","###########",".#########.",".#########.","###########","###########"],
'skull':["..#######..",".#########.","###########","###########","##ooo#ooo##","##ooo#ooo##","#####o#####",".###ooo###.","..#######..","..#o#o#o#..","..#.#.#.#.."],
'tick':["..........#",".........##","........###",".......###.","#.....###..","##...###...","###.###....",".#####.....","..###......","...#.......","..........."],
'cross':["##.......##","###.....###",".###...###.","..###.###..","...#####...","....###....","...#####...","..###.###..",".###...###.","###.....###","##.......##"]}
def sticker(n,rows):
    """Two layers: the cream die-cut edge (and what shows through the holes), and the shape in greys for the dye to colour."""
    on={(x+2,y+2):c for y,r in enumerate(rows) for x,c in enumerate(r) if c!='.'}; back=Image.new('RGBA',(16,16),(0,0,0,0)); top=Image.new('RGBA',(16,16),(0,0,0,0))
    near=lambda x,y:any((x+a,y+b) in on for a in (-1,0,1) for b in (-1,0,1))
    for y in range(16):
        for x in range(16):
            if not near(x,y): continue
            low=not near(x,y+1) or not near(x+1,y); back.putpixel((x,y),(201,195,180,255) if low else (244,240,228,255))
            if on.get((x,y))=='o': back.putpixel((x,y),(74,68,64,255))
            if on.get((x,y))=='#':
                l=(x-1,y) not in on or (x,y-1) not in on; d=(x+1,y) not in on or (x,y+1) not in on; t=255 if l and not d else 168 if d and not l else 214+((x*7+y*13)%3)*5
                top.putpixel((x,y),(t,t,min(255,t+4),255))
    for k,im in (('back',back),('top',top)): im.save(A/f'textures/item/sticker_{n}_{k}.png')
def main():
    (A/'textures/item').mkdir(exist_ok=True)
    item('letter','v2:letter'); name('letter','Letter','item'); shapeless('letter',['minecraft:paper','minecraft:ink_sac','#forge:dyes/red'],n=2)
    K={'mc_steel_plating':'steel_plating','mc_emberbrass_plating':'emberbrass_plating'}
    b9.piece('mailbox','mailbox',names=K); b9.piece('mailbox_flag_up','mailbox_flag_up',names=K)
    state('mailbox',{'variants':{f'facing={s},flag={f}':rot(ID+'block/mailbox'+('_flag_up' if f=='true' else ''),y) for s,y in YR.items() for f in ('true','false')}}); blockitem('mailbox'); drops('mailbox'); axe('mailbox'); name('mailbox','Mailbox')
    shaped('mailbox',['PIP','P.P','.F.'],{'P':'minecraft:spruce_planks','I':'#forge:ingots/iron','F':'minecraft:spruce_fence'})
    M='block.aof_industry.mailbox.'
    langs({M+'yours':'Your post will come here',M+'blank':'Write the letter first',M+'sent':'Posted to %s',M+'whose':"This is %s's Mailbox",M+'none':'No post yet','message.aof_industry.post.box':"There's post in your Mailbox",'message.aof_industry.post.hand':'You have a letter from %s',
      'item.aof_industry.letter.to':'Letter to %s','item.aof_industry.letter.from':'From %s','item.aof_industry.letter.blank':'Use it to write on it','item.aof_industry.letter.read':'To %s,\n\n%s\n\nFrom %s',
      'screen.aof_industry.letter.to':'To','screen.aof_industry.letter.name':"A player's name",'screen.aof_industry.letter.write':'Write your letter here','screen.aof_industry.letter.seal':'Seal','screen.aof_industry.note.write':'Write your note here',
      'jei.aof_industry.info.letter':'Use it to write to another player, then put it in any Mailbox. It goes to their Mailbox; if they don\'t have one, it\'s brought to them.','jei.aof_industry.info.mailbox':'Post comes to the last Mailbox you put up, and its flag goes up when there\'s some. Put a written Letter in any Mailbox to send it. Right-click yours with an empty hand to take your post.'})
    # ---- Pin Board: your left as you face it is the model's east
    B=ID+'block/'; F='minecraft:block/stripped_spruce_log'
    dump(A/'models/block/pin_board.json',{'parent':'minecraft:block/block','textures':{'pb':B+'particle_board','particle':B+'particle_board'},'elements':[{'from':[0,0,15],'to':[16,16,16],'faces':{'north':{'uv':[0,0,16,16],'texture':'#pb'},'up':{'uv':[0,0,16,1],'texture':'#pb'},'down':{'uv':[0,15,16,16],'texture':'#pb'},'east':{'uv':[0,0,1,16],'texture':'#pb'},'west':{'uv':[15,0,16,16],'texture':'#pb'}}}]})
    def strip(n,a,b,up):
        x0,y0,x1,y1=a[0],a[1],b[0],b[1]; w,h=x1-x0,y1-y0; fs={'north':{'uv':[0,0,h if up else w,w if up else h] if not up else [0,0,w,h],'texture':'#f',**({'rotation':0} if False else {})}}
        fs.update({'up':{'uv':[0,0,w,1],'texture':'#f'},'down':{'uv':[0,0,w,1],'texture':'#f'},'east':{'uv':[0,0,1,h],'texture':'#f'},'west':{'uv':[0,0,1,h],'texture':'#f'}})
        if not up: fs['north']={'uv':[0,0,h,w],'rotation':90,'texture':'#f'}                      # the grain runs along the strip
        dump(A/f'models/block/pin_board_{n}.json',{'parent':'minecraft:block/block','textures':{'f':F,'particle':F},'elements':[{'from':[x0,y0,14],'to':[x1,y1,15],'faces':fs}]}); return B+'pin_board_'+n
    S={'up':strip('up',(0,14.5),(16,16),False),'down':strip('down',(0,0),(16,1.5),False),'left':strip('left',(14.5,1.5),(16,14.5),True),'right':strip('right',(0,1.5),(1.5,14.5),True),
       'left_up':strip('left_up',(14.5,14.5),(16,16),True),'left_down':strip('left_down',(14.5,0),(16,1.5),True),'right_up':strip('right_up',(0,14.5),(1.5,16),True),'right_down':strip('right_down',(0,0),(1.5,1.5),True)}
    P=[]
    for s,y in YR.items():
        P.append({'when':{'facing':s},'apply':rot(B+'pin_board',y)})
        for k in ('up','down','left','right'): P.append({'when':{'facing':s,k:'false'},'apply':rot(S[k],y)})
        for a in ('left','right'):
            for b in ('up','down'): P.append({'when':{'facing':s,a:'false',b:'true'},'apply':rot(S[f'{a}_{b}'],y)})
    state('pin_board',{'multipart':P}); item('pin_board','v2:pinboard_item'); drops('pin_board'); axe('pin_board'); name('pin_board','Pin Board'); shaped('pin_board',['PPP','PNP'],{'P':'particle_board','N':'#forge:nuggets/iron'},n=2)
    br='minecraft:block/gold_block'; fs=lambda:{f:{'uv':[4,4,5,5],'texture':'#b'} for f in ('north','east','west','up','down')}
    dump(A/'models/block/board_pin.json',{'textures':{'b':ID+'block/rune_brass','particle':ID+'block/rune_brass'},'elements':[{'from':[7.75,7.75,15.3],'to':[8.25,8.25,16],'faces':fs()},{'from':[7.6,7.6,15.1],'to':[8.4,8.4,15.3],'faces':fs()}]})
    # ---- stickers
    for n,r in SH.items(): sticker(n,r); dump(A/f'models/item/sticker_{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':ID+f'item/sticker_{n}_back','layer1':ID+f'item/sticker_{n}_top'}})
    dump(A/'models/item/sticker.json',{'parent':ID+'item/sticker_dot','overrides':[{'predicate':{'aof_industry:shape':i/8},'model':ID+'item/sticker_'+n} for i,n in enumerate(SH) if i]})
    b=Image.new('RGBA',(16,16),(0,0,0,0))
    for y in range(16):
        for x in range(16):
            c=(x in(0,15))+(y in(0,15)); k=min(x,15-x)+min(y,15-y)
            if k<2: continue
            b.putpixel((x,y),(201,195,180,255) if y==15 or x==15 or (k==2 and x+y>15) else (250,247,238,255) if y==0 or x==0 else (244,240,228,255))
    b.save(A/'textures/item/picture_sticker_back.png'); flat('picture_sticker_back')
    gen=json.loads((Path('/home/claude/testbench/mcassets/assets/minecraft')/'models/item/generated.json').read_text())['display']
    dump(A/'models/item/picture_sticker.json',{'parent':'builtin/entity','gui_light':'front','textures':{'particle':ID+'item/picture_sticker_back'},'display':gen})
    item('sticker_base','v2:sticker_base'); n=Image.open(texsrc('v2:sticky_note_item')).convert('RGBA'); L=[max(p[:3]) for p in n.getdata() if p[3]]; hi=max(L)
    for y in range(16):
        for x in range(16):
            r,g,bl,a=n.getpixel((x,y))
            if a: t=int(40+215*(.3*r+.59*g+.11*bl)/(.3*hi+.59*hi+.11*hi*.75)); t=min(255,t); n.putpixel((x,y),(t,t,t,a))
    n.save(A/'textures/item/sticky_note_dyed.png'); flat('sticky_note_dyed'); tex('v2:sticky_note_item','sticky_note','item')            # as drawn, and a grey one for dyes to colour
    dump(A/'models/item/sticky_note.json',{'parent':'minecraft:item/generated','textures':{'layer0':ID+'item/sticky_note'},'overrides':[{'predicate':{'aof_industry:dyed':1},'model':ID+'item/sticky_note_dyed'}]})
    for i,N in (('sticker_base','Sticker Base'),('sticker','Sticker'),('picture_sticker','Picture Sticker'),('sticky_note','Sticky Note')): name(i,N,'item')
    shapeless('sticker_base',['minecraft:paper','#forge:slimeballs'],n=8); shapeless('sticky_note',['sticker_base','minecraft:paper']); dump(D/'recipes/sticker_making.json',{'type':ID+'sticker_making','category':'misc'})
    langs({**{'sticker.aof_industry.'+k:v for k,v in {'dot':'Dot','star':'Star','heart':'Heart','arrow':'Arrow','crown':'Crown','skull':'Skull','tick':'Tick','cross':'Cross'}.items()},'item.aof_industry.sticker.named':'%s %s Sticker','item.aof_industry.sticker.tip':'Sneak and use it in the air to change the shape','item.aof_industry.picture_sticker.named':'%s Sticker',
      'item.aof_industry.sticky_note.blank':'Use it to write on it','block.aof_industry.pin_board.full':'This board is full',
      'jei.aof_industry.info.pin_board':'Hangs on a wall; boards side by side join into one. Right-click with anything to pin it where you point, up to 16 to a board. A pinned map shows the map, and clocks and compasses work. Sneak and right-click with an empty hand to take something off.',
      'jei.aof_industry.info.sticker_base':'With a dye, it makes a shape sticker in that colour. With any other item, it makes a picture sticker of it, and the item stays in the grid. With paper, it makes a Sticky Note.',
      'jei.aof_industry.info.sticky_note':'Use it to write on it, then put it on a Pin Board. Looking at it there shows what it says. Dye it in a crafting grid to change its colour.'})
if __name__=='__main__': main()

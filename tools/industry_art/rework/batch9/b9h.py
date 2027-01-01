"""Batch 9, the rest of each set, drawn the way the approved ones were: the other eight Sky Lantern papers, eight more Snow Globes of
vanilla's places, the other Music Cylinders' notes and the other teas. Run with the batch 9 scripts beside it (AOF_ART, /home/user/b1)."""
import os, sys, json
ART=os.environ.get('AOF_ART','/home/user/b1'); sys.path.insert(0,ART)
src=open(ART+'/b9e.py').read(); exec(src)
b=open(ART+'/b9b.py').read(); ns={}; exec(b[b.index('def hx'):b.index('def vframe')].replace("{O}",O),dict(Image=Image,O=O),ns)
g=dict(Image=Image,O=O); exec(b[b.index('def hx'):b.index('def vframe')],g); ramp_from,sprite=g['ramp_from'],g['sprite']
exec(b[b.index('LANT=['):b.index('for col,base')])
for col,base in (('magenta','c74ebd'),('gray','474f52'),('light_gray','9d9d97'),('cyan','169c9c'),('blue','3c44aa'),('brown','835432'),('green','5e7c16'),('black','2a2a31')): sprite('sky_lantern_'+col,LANT,{'0':ramp_from(base)})
# ---- Music Cylinders
c=open(ART+'/b9g.py').read(); k=dict(O=O,Image=Image); exec(c[c.index('def hx'):c.index('def sprite')]+c[c.index('def ramp_from'):c.index('for nm,base')],k)
for nm,base in (('spindle','f38baa'),('lantern','fed83d'),('brass','f9801d'),('sprocket','169c9c'),('cinder','a02818'),('kettle','5e7c16')): k['cylinder'](nm,base)
for nm,base in (('cog','b02e26'),('starlit','3c44aa'),('ember','5a1a40'),('tinker','8932b8'),('drift','3ab3da')): k['cylinder'](nm,base)     # the approved ones, as they were
k['cylinder']('rivet','474f52')                                                  # rivet's green went to kettle: a grey rivet
# ---- teas
CUP=None; exec(b[b.index('CUP=["'):b.index('EMPTY=')]); POR=['6a6a7a','8a8a9a','a8a8b8','c6c6d2','dadae4','eaeaf2','f5f5fa','ffffff']
src9=open(ART+'/b9d.py').read(); exec(src9[src9.index('CUP=['):src9.index(']',src9.index('CUP=['))+1]) if 'CUP=[' in src9 else None
TEA={'blossom':'e07a9c','glowberry':'e8982c','kelp':'3c7a4a','cactus':'6a9a3a','fern':'4a8a34','mushroom':'8e6a4c','azalea':'c45ac0','honey':'eea020','spore':'8a9c94','grain':'c89a4a','warped':'1c9a8c','torchflower':'e8622a','golden':'f4c430'}
for n,base in TEA.items(): sprite('tea_'+n,CUP,{'i':POR,'q':ramp_from(base)})
# ---- globes
M='minecraft:block/'
TX.update(log=M+'oak_log',oakp=M+'oak_planks',grassg='v2:grass_t',dirt=M+'dirt',hay=M+'hay_block_side',haytop=M+'hay_block_top',roof=M+'dark_oak_planks',wool=M+'white_wool',jlog=M+'jungle_log',mossy=M+'mossy_cobblestone',mossg=M+'moss_block',
  clog2=M+'cherry_log',cleaf=M+'cherry_leaves',petal=M+'pink_wool',rsand=M+'red_sand',tc=M+'terracotta',tco=M+'orange_terracotta',tcy=M+'yellow_terracotta',tcw=M+'white_terracotta',tcr=M+'red_terracotta',rail=M+'spruce_planks',mud=M+'mud',
  wat='v2:rain_water',slime=M+'slime_block',mlog=M+'mangrove_log',myc=M+'mycelium_top',rcap=M+'red_mushroom_block',bcap=M+'brown_mushroom_block',stem=M+'mushroom_stem',prism=M+'prismarine_bricks',dprism=M+'dark_prismarine',sealan=M+'sea_lantern',
  tube=M+'tube_coral_block',brain=M+'brain_coral_block',fire2=M+'fire_coral_block',gravel=M+'gravel',sculk=M+'sculk',ds=M+'deepslate_bricks',dst=M+'deepslate_tiles',soul=M+'soul_sand',shriek=M+'sculk_catalyst_side',glow=M+'glowstone')
def leafy(x,z,y0,h,log,leaf,w=1.9):
    """A small round-headed tree."""
    return [A((x-.4,y0,z-.4),(x+.4,y0+h,z+.4),log),A((x-w,y0+h-.6,z-w),(x+w,y0+h+.6,z+w),leaf),A((x-w*.7,y0+h+.6,z-w*.7),(x+w*.7,y0+h+1.5,z+w*.7),leaf),A((x-w*.35,y0+h+1.5,z-w*.35),(x+w*.35,y0+h+2,z+w*.35),leaf)]
G=4.25
NEW={
 'plains':('grassg',leafy(5.9,9.6,G,3.2,'log','sleaves',1.5)+[A((7.5,G,5.2),(10.7,6.2,7.8),'oakp'),A((7.2,6.2,4.9),(11,6.8,8.1),'roof'),A((7.7,6.8,5.4),(10.5,7.4,7.6),'roof'),A((8.3,7.4,5.9),(9.9,7.9,7.1),'roof'),A((8.8,G,5.1),(9.4,5.5,5.2),'dark',faces=('north',)),
   A((9.2,G,9.3),(10.4,5.2,10.5),'hay'),A((5.2,G,6),(6.4,4.95,6.7),'wool'),A((4.8,4.6,6.1),(5.2,5.05,6.6),'dark')]),
 'jungle':('mossg',leafy(5.8,6.2,G,5.2,'jlog','sleaves',1.6)+[A((7.6,G,7.6),(11.2,5.2,11),'mossy'),A((8.2,5.2,8.2),(10.6,6.1,10.4),'mossy'),A((8.8,6.1,8.8),(10,7,9.8),'mossy'),A((9.1,G,7.5),(9.7,5,7.6),'dark',faces=('north',)),
   A((9.4,G,5.2),(9.8,6.4,5.6),'jlog'),A((8.9,6.4,4.7),(10.3,7,6.1),'sleaves'),A((5.2,G,9.6),(6.2,5,10.6),'mossg' if False else 'sleaves')]),
 'cherry_grove':('grassg',leafy(6.2,8.8,G,4.2,'clog2','cleaf',2.1)+leafy(10.3,6.3,G,2.6,'clog2','cleaf',1.25)+[A((7.6,4.2,5),(9.2,4.35,6.2),'petal',faces=('up',)),A((8.8,4.2,9.2),(10.6,4.35,10.4),'petal',faces=('up',)),A((5,G,5.6),(5.9,4.9,6.5),'wool')]),
 'badlands':('rsand',[A((5,G,7.6),(8.2,5.4,10.8),'tc'),A((5,5.4,7.6),(8.2,6.2,10.8),'tco'),A((5.2,6.2,7.8),(8,7,10.6),'tcy'),A((5.2,7,7.8),(8,7.8,10.6),'tcw'),A((5.4,7.8,8),(7.8,8.8,10.4),'tcr'),A((5.6,8.8,8.2),(7.6,9.6,10.2),'tco'),
   A((9.6,G,8.8),(11,5.4,10.2),'tc'),A((9.6,5.4,8.8),(11,6.2,10.2),'tcy'),A((9.7,6.2,8.9),(10.9,7,10.1),'tcr'),A((8.9,G,5.2),(9.6,6.8,5.9),'cact'),A((6.2,G,5.4),(6.8,5.2,6),'cact')]),
 'swamp':('mud',[A((6.5,4.2,4.8),(11,4.4,7),'wat',faces=('up','north','south','east','west')),A((8.4,G,8),(11,5.6,10.4),'rail'),A((8.4,5.6,8),(11,7.2,10.4),'rail'),A((8.1,7.2,7.7),(11.3,7.8,10.7),'roof'),A((8.8,7.8,8.4),(10.6,8.3,10),'roof'),A((9.4,5.7,7.9),(10,6.7,8),'dark',faces=('north',)),
   A((7.4,4.4,5.2),(8.2,4.55,6),'sleaves',faces=('up','north','south','east','west')),A((9.4,4.4,5.4),(10.1,5.1,6.1),'slime')]+leafy(5.9,8.6,G,3.8,'mlog','sleaves',1.7)),
 'mushroom_fields':('myc',[A((5.5,G,7.6),(6.3,8,8.4),'stem'),A((4.2,7.6,6.3),(7.6,8.9,9.7),'rcap'),A((4.9,8.9,7),(6.9,9.6,9),'rcap'),A((9.6,G,8.9),(10.3,6.8,9.6),'stem'),A((8.1,6.8,7.4),(11.8,7.5,11.1),'bcap'),
   A((8.5,4.7,5.2),(10,5.7,6.1),'rcap'),A((8.6,G,5.3),(8.9,4.7,6),'rcap'),A((9.6,G,5.3),(9.9,4.7,6),'rcap'),A((7.8,5.1,5.3),(8.5,5.9,6),'rcap')]),
 'ocean':('gravel',[A((5,G,7.4),(6.2,8.4,8.6),'prism'),A((9.8,G,7.4),(11,8.4,8.6),'prism'),A((4.8,8.4,7.2),(11.2,9.2,8.8),'dprism'),A((7.2,9.2,7.4),(8.8,10,8.6),'prism'),A((7.5,G,7.5),(8.5,5.4,8.5),'sealan'),
   A((5.2,G,5),(6,5.6,5.8),'tube'),A((6.4,G,5.4),(7,5,6),'brain'),A((9.4,G,5.2),(10.2,5.9,6),'fire2'),A((8.6,G,10),(9.3,5.3,10.7),'brain'),A((6.4,G,10),(7,6.1,10.6),'tube')]),
 'deep_dark':('sculk',[A((5,G,8.6),(6.2,9.4,9.8),'ds'),A((9.8,G,8.6),(11,9.4,9.8),'ds'),A((5,9.4,8.6),(11,10.6,9.8),'dst'),A((6.2,G,9),(9.8,9.4,9.2),'dst',faces=('north','south')),A((7.2,G,5.4),(8.6,5.2,6.8),'shriek'),A((5.4,G,5.8),(6,5.6,6.4),'soul'),A((10,G,6),(10.6,5.3,6.6),'soul'),
   A((5.5,5.6,5.9),(5.9,6.1,6.3),'crys'),A((10.1,5.3,6.1),(10.5,5.8,6.5),'crys')])}
for n,(gr,sc) in NEW.items(): globe3(n,gr,sc)
print('b9h ok')

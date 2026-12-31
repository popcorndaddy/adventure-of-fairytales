"""Preview of the batch 9 fun-piece fixes only (owner asked for corrected items only)."""
import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from zview import shift
from PIL import Image, ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
def blk(names,sc=9,yaw=40,size=(200,210),centre=(8,8,8),moves=None,pitch=28):
    s=Scene(ROOT,scale=sc,size=size,centre=centre,yaw=yaw,pitch=pitch)
    for i,n in enumerate(names): s.model(f'{V2}/block/{n}.json',V2,move=(moves[i] if moves else None))
    return ao_image(s)
W=Image.new('RGB',(1640,1180),(139,139,139)); d=ImageDraw.Draw(W)
def lab(x,y,t): d.text((x,y),t,fill=(0,0,0))
y=6; lab(10,y,'Tool Rack, two blocks wide: the sword hangs by its crossguard, the pickaxe and shovel by their heads, the axe by its head, each on two pegs. Any mod\'s tools go here.')
W.paste(blk(['tool_rack'],sc=13,size=(520,300),centre=(16,10,14),yaw=0,pitch=8),(10,y+18))
W.paste(blk(['tool_rack'],sc=10,size=(600,300),centre=(16,10,14),yaw=28,pitch=24),(540,y+18))
y=340; lab(10,y,'Mailbox, taller with a rounded top')
W.paste(blk(['mailbox'],sc=11,size=(240,270),centre=(8,9,8)),(10,y+16)); W.paste(blk(['mailbox_flag_up'],sc=11,size=(240,270),centre=(8,9,8),yaw=-50),(255,y+16))
lab(530,y,'Kettle, with a slim spout that tapers from the body to a narrow end')
W.paste(blk(['kettle'],sc=14,size=(270,250),centre=(8,5,8),yaw=55),(530,y+16)); W.paste(blk(['kettle'],sc=14,size=(270,250),centre=(8,5,8),yaw=-10),(805,y+16))
W.paste(blk(['kettle'],sc=14,size=(270,250),centre=(8,5,8),yaw=150),(1080,y+16))
y=640; lab(10,y,'Snow Globes: a round glass ball on a turned base with a brass ring, a full little scene inside, and snow in the water')
for i,(n,t) in enumerate([('taiga','Snowy taiga: two spruces and a cabin'),('desert','Desert: cacti, a pyramid, a dead bush'),('nether','Nether: a crimson fungus, a portal, lava'),('end','End: three pillars with crystals, chorus')]):
    W.paste(blk([f'snow_globe_{n}'],sc=17,size=(390,330),centre=(8,7.5,8)),(10+i*405,y+16)); lab(20+i*405,y+340,t)
y=1010; lab(10,y,'Teacup, redrawn with its handle and saucer (6x and true size)')
for i,n in enumerate(['teacup_unfired','teacup','tea_leaf','tea_berry','tea_crimson','tea_chorus']):
    im=Image.open(f'/home/user/b1/v2/tex/{n}.png').convert('RGBA'); big=im.resize((128,128),Image.NEAREST)
    W.paste(big,(10+i*170,y+18),big); W.paste(im,(144+i*170,y+130),im)
W=W.crop((0,0,1640,y+160)); W.save('/mnt/project-files/aof-previews/industry/rework/batch9_fun_fixes.png'); print(W.size)

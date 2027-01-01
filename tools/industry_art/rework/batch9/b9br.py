import sys; sys.path.insert(0,'/home/user/b1')
from base import *
from zview import shift
from PIL import Image, ImageDraw
import os
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
R='/tmp/refz/assets'; ROOT['farmersdelight']=f'{R}/farmersdelight/textures'
import json
json.dump({'elements':[{'from':[0,0,0],'to':[16,16,16],'faces':{'north':{'texture':'farmersdelight:block/stove_front_on','uv':[0,0,16,16]},'south':{'texture':'farmersdelight:block/stove_side'},'east':{'texture':'farmersdelight:block/stove_side'},'west':{'texture':'farmersdelight:block/stove_side'},'up':{'texture':'farmersdelight:block/stove_top'},'down':{'texture':'farmersdelight:block/stove_bottom'}}}]},open(f'{V2}/block/preview_stove.json','w'))
def blk(names,sc=9,yaw=40,size=(200,210),centre=(8,8,8),moves=None):
    s=Scene(ROOT,scale=sc,size=size,centre=centre,yaw=yaw,pitch=28)
    for i,n in enumerate(names):
        root=V2 if not n.startswith('/') else f'{R}/farmersdelight/models'
        s.model(n if n.startswith('/') else f'{V2}/block/{n}.json',root,move=(moves[i] if moves else None))
    return ao_image(s)
W=Image.new('RGB',(1640,1330),(139,139,139)); d=ImageDraw.Draw(W)
def lab(x,y,t): d.text((x,y),t,fill=(0,0,0))
y=6
lab(10,y,'Wall Clock: real time (hands) and game time (vanilla clock face); the pendulum swings'); lab(560,y,'Tool Rack: shows four tools from any mod'); lab(1100,y,'Rain Barrel: fills in rain, a pipe can draw from the tap')
W.paste(blk(['wall_clock'],yaw=20),(10,y+14)); W.paste(blk(['wall_clock_game'],yaw=-20),(215,y+14))
W.paste(blk(['tool_rack'],yaw=20),(560,y+14)); W.paste(blk(['tool_rack'],yaw=-35),(765,y+14))
W.paste(blk(['rain_barrel']),(1100,y+14)); W.paste(blk(['rain_barrel'],yaw=-140),(1305,y+14))
y+=235
lab(10,y,'Mailbox: the flag goes up when a letter arrives'); lab(560,y,'Kettle: on a campfire it sits down on the logs; on a Stove or Heat Pipe it sits on top')
W.paste(blk(['mailbox']),(10,y+14)); W.paste(blk(['mailbox_flag_up'],yaw=-50),(215,y+14))
W.paste(blk(['preview_campfire','kettle_on_campfire'],sc=7,size=(220,250),centre=(8,10,8),moves=[None,shift(0,16,0)]),(560,y+14))
W.paste(blk(['preview_stove','kettle'],sc=7,size=(220,250),centre=(8,14,8),moves=[None,shift(0,16,0)]),(790,y+14))
W.paste(blk(['kettle'],sc=12,size=(230,230),centre=(8,5,8)),(1030,y+14)); W.paste(blk(['kettle'],sc=12,size=(230,230),centre=(8,5,8),yaw=-140),(1265,y+14))
y+=275
lab(10,y,'Snow Globes (4 of the 16): snowy taiga, desert, Nether, End. Right-click to shake'); 
for i,n in enumerate(['taiga','desert','nether','end']): W.paste(blk([f'snow_globe_{n}'],sc=11,size=(200,200),centre=(8,6,8)),(10+i*205,y+14))
lab(850,y,'Sky Lanterns: 16 colours (8 shown), 3 sizes')
for i,c in enumerate(['white','red','orange','yellow']):
    W.paste(blk([f'sky_lantern_{c}_{"sml"[i%3]}'],sc=8,size=(190,200)),(850+i*195,y+14))
y+=225
for i,c in enumerate(['lime','light_blue','purple','pink']):
    W.paste(blk([f'sky_lantern_{c}_s',f'sky_lantern_{c}_m',f'sky_lantern_{c}_l'],sc=4,size=(190,140),centre=(24,8,8),moves=[None,shift(16,0,0),shift(32,0,0)]),(850+i*195,y))
lab(10,y,'Items, at 6x and true size:')
items=[('music_box','Music Box'),('cylinder_cog','cog'),('cylinder_starlit','starlit'),('cylinder_rivet','rivet'),('cylinder_ember','ember'),
       ('teacup_unfired','Unfired Teacup'),('teacup','Teacup'),('tea_leaf','Leaf Tea'),('tea_berry','Berry Tea'),('tea_crimson','Crimson Tea'),('tea_chorus','Chorus Tea'),('letter','Letter')]
for i,(n,t) in enumerate(items):
    im=Image.open(f'/home/user/b1/v2/tex/{n}.png').convert('RGBA'); big=im.resize((96,96),Image.NEAREST)
    x=10+(i%6)*135; yy=y+16+(i//6)*150
    W.paste(big,(x,yy),big); W.paste(im,(x+100,yy+80),im); lab(x,yy+100,t)
y+=330
lab(10,y,'Music Cylinders: each song has its own label colour. The Telescope was approved in batch 8.')
W=W.crop((0,0,1640,y+20)); W.save('/mnt/project-files/aof-previews/industry/rework/batch9_fun_pieces.png'); print(W.size)

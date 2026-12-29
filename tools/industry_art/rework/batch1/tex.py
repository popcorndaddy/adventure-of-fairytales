from PIL import Image
import numpy as np
V='/home/user/refs/mca/assets/minecraft/textures/block/'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
def grid(rows,pal):
    h=len(rows); w=len(rows[0]); im=Image.new('RGBA',(w,h),(0,0,0,0))
    for y,r in enumerate(rows):
        for x,c in enumerate(r):
            if c!='.': im.putpixel((x,y),hx(pal[c]))
    return im
IRON={'0':'1c1d22','1':'2a2c32','2':'3b3e45','3':'50535b','4':'686b73','5':'8c8f97','6':'b4b7be'}
WOOD={'a':'3d2a16','b':'553a1f','c':'664d28','d':'6e5531','e':'805e36','f':'997140','g':'ad8550'}
PAL={**IRON,**WOOD}
# Gearbox face: iron frame, vertical spruce boards, iron-ringed axle hole
gear=[
"5444444444444443",
"4622222222222261",
"42fgggfgggfggg21",
"42eededdeddedd21",
"42ddaeddaedda d21".replace(' ',''),
]
gear=[
"5444444444444443",
"4622222222222261",
"42gffeagffeagf21",
"42eedeaeedeaed21",
"42dedda4444ada21",
"42ddea455553aa21",
"42edd45200023e21",
"42ded45100013d21",
"42dea45100013e21",
"42ede45100013d21",
"42dda43333331a21",
"42eda43222222d21",
"42deda.edda.ed21".replace('.','c'),
"42cdcacdccacdc21",
"4611111111111161",
"3111111111111110",
]
g=grid(gear,PAL); g.save('tex/gearbox.png')
# Shaft sides: a 4-wide strip of vanilla stripped spruce log, run along the length
log=Image.open(V+'stripped_spruce_log.png').convert('RGBA').crop((6,0,10,16))
side=Image.new('RGBA',(16,16)); side.paste(log.rotate(90,expand=True),(0,0))  # grain along x
side.save('tex/wood_shaft.png')
top=Image.open(V+'spruce_log_top.png').convert('RGBA'); top.save('tex/wood_shaft_end.png')
# Iron shaft: dark iron rod, lit top row, dark bottom, from the anvil's tones
rod=["4444444444444444","3333333333333333","2232223222322232","1111111111111111"]
ir=Image.new('RGBA',(16,16)); 
for i in range(4): ir.paste(grid(rod,IRON),(0,i*4))
ir.save('tex/iron_shaft.png')
# Collar band (1 px thick ring, 6 px wide): iron for wood shafts, copper for iron shafts
col=["5444443","4333332","4322212","4321112","3221111","2111110"]
grid(col,IRON).resize((16,16),Image.NEAREST).save('tex/collar_iron.png')
CU={'0':'5a2c1e','1':'7c3d29','2':'9a5038','3':'b26247','4':'c87456','5':'e3826c','6':'f0a48c'}
grid(col,CU).resize((16,16),Image.NEAREST).save('tex/collar_copper.png')
print('ok')

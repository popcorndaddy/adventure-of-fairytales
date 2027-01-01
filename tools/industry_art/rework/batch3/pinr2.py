import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/pin2.py').read())
from base import *
from PIL import ImageDraw
ROOT['v2']='/home/user/b1/v2/tex'; V2='/home/user/b1/v2/models'
W=Image.new('RGB',(1500,520),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,8),'Fixes: smaller pins (the compass pin sits on its top edge); item icons now match the placed items.',fill=(0,0,0))
s=Scene(ROOT,scale=22,size=(780,420),centre=(16,8,15),yaw=-12,pitch=6); s.model(f'{V2}/block/'+pinboard()+'.json',V2); W.paste(ao_image(s),(0,40))
d.text((820,40),'Pin Board, Sticker Base, Sticky Note (8x), and at true size in a slot',fill=(0,0,0))
for k,n in enumerate(('pinboard_item','sticker_base','sticky_note_item')):
    im=Image.open(f'{TX}/{n}.png').convert('RGBA'); x=820+k*225; y=70
    d.rectangle((x-6,y-6,x+134,y+134),fill=(198,198,198)); W.paste(im.resize((128,128),Image.NEAREST),(x,y),im.resize((128,128),Image.NEAREST))
    sx,sy=x+40,y+170; d.rectangle((sx-1,sy-1,sx+34,sy+34),fill=(55,55,55)); d.rectangle((sx,sy,sx+34,sy+34),fill=(139,139,139))
    sm=im.resize((32,32),Image.NEAREST); W.paste(sm,(sx+1,sy+1),sm)
W.save('/mnt/project-files/aof-previews/industry/rework/batch3_pinboard_fixes_v2.png'); print('ok')

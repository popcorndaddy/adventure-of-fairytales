"""Bin upgrades from vanilla's smithing template, recoloured per metal, with our own mark in place of the netherite one:
Capacity (an up arrow), Stack (stacked bars), Void (a dark rift). Preview only."""
import sys; sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/bins.py').read().replace("print('bins ok')",""))
VI='/home/user/refs/mca/assets/minecraft/textures/item/'
src=Image.open(VI+'netherite_upgrade_smithing_template.png').convert('RGBA')
cs=sorted(set(c for c in src.getdata() if c[3]),key=lambda c:sum(c[:3]))
MOTIF={(x,y) for y in range(4,11) for x in range(5,11)}
MARK={'capacity':["..77..",".7667.","766667","..66..","..55..","..55..","..44.."],
      'stack':   ["......","776677","444444","776677","444444","776677","444444"],
      'void':    ["..32..",".3113.","31.013".replace('.','0'),"310013","31.013".replace('.','0'),".3113.","..32.."]}
def upgrade(metal,mark):
    r=METAL[metal]; out=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            c=src.getpixel((x,y))
            if not c[3]: continue
            i=cs.index(c); t=1+min(i,4)            # plate tones onto the metal ramp
            if (x,y) in MOTIF: t=3
            out.putpixel((x,y),hx(r[t]))
    mr=r if mark!='void' else METAL['voidstone']
    for yy,row in enumerate(MARK[mark]):
        for xx,ch in enumerate(row):
            if ch!='.': out.putpixel((5+xx,4+yy),hx(mr[int(ch)]))
    if mark=='void': out.putpixel((8,7),hx("a8eee6")); out.putpixel((7,7),hx("54528f"))
    out.save(f'{O}/tex/upg_{mark}_{metal}.png'); return out
ims=[]
for mk in ('capacity','stack'):
    for m in ('iron','emberbrass','moonsilver','runesteel','voidstone'): ims.append((f'{mk} {m}',upgrade(m,mk)))
ims.append(('void upgrade',upgrade('iron','void')))
from PIL import ImageDraw
W=Image.new('RGB',(1500,400),(139,139,139)); d=ImageDraw.Draw(W)
d.text((10,6),'Bin upgrades from the vanilla smithing template: Capacity (arrow) and Stack (bars) in iron, emberbrass, moonsilver, runesteel, voidstone; Void upgrade',fill=(0,0,0))
for i,(l,im) in enumerate(ims):
    x=10+(i%6)*245; y=30+(i//6)*180
    b=im.resize((112,112),Image.NEAREST); W.paste(b,(x,y),b); W.paste(im,(x+125,y),im); d.text((x,y+120),l,fill=(0,0,0))
v=Image.open(VI+'netherite_upgrade_smithing_template.png').convert('RGBA'); b=v.resize((112,112),Image.NEAREST); W.paste(b,(10+5*245,210),b); d.text((10+5*245,330),'vanilla template',fill=(0,0,0))
W.save('/home/user/b1/upg_test.png')

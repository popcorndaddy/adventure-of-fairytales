import re, os, math, glob
from PIL import Image, ImageDraw, ImageFont, ImageFilter
SRC=open('/home/claude/aof_buddies/src/com/aof/buddies/classes/PlayerClass.java').read()
def strs(s): return re.findall(r'"((?:[^"\\]|\\.)*)"', s)
CL=[]
_starts=[m for m in re.finditer(r'\n    ([A-Z]+)\("', SRC)]
for _i,m in enumerate(_starts):
    _end=_starts[_i+1].start() if _i+1<len(_starts) else SRC.index(';\n',m.start())
    body=SRC[m.end()-1:_end].strip().rstrip(',').rstrip(')')
    col=int(re.search(r'0x([0-9A-F]{6})',body).group(1),16)
    st=strs(body)
    lists=re.findall(r'List\.of\((.*?)\)',body,re.S)
    ups=strs(lists[0]); downs=strs(lists[1]) if len(lists)>1 else []
    cd=int(re.search(r',\s*(\d+)\s*$',body.strip()).group(1))
    # order: id,title,role,motto,blurb,badge,plays, ...ups, ...downs, ability, abilityText
    CL.append(dict(id=st[0],title=st[1],role=st[2],motto=st[3],blurb=st[4],plays=st[6].split('|'),ups=ups,downs=downs,ability=st[-2],text=st[-1],cd=cd,color=col))
W,H=640,360; S=2
FONT='/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'; FONTB='/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
_fc={}
def font(scale,bold=False):
    k=(scale,bold)
    if k not in _fc: _fc[k]=ImageFont.truetype(FONTB if bold else FONT, max(6,int(round(8.6*scale*S))))
    return _fc[k]
def rgb(h): return ((h>>16)&255,(h>>8)&255,h&255)
def argb(h): return ((h>>16)&255,(h>>8)&255,h&255,(h>>24)&255)
def tw(text,scale=1,bold=False): return font(scale,bold).getlength(text)/S
class G:
    def __init__(s,base): s.im=base.convert('RGBA'); s.d=ImageDraw.Draw(s.im,'RGBA')
    def fill(s,x0,y0,x1,y1,c):
        c=argb(c) if isinstance(c,int) else c
        if x1<=x0 or y1<=y0: return
        s.d.rectangle([x0*S,y0*S,x1*S-1,y1*S-1],fill=c)
    def grad(s,x0,y0,x1,y1,c0,c1):
        a=argb(c0); b=argb(c1); h=max(1,y1-y0)
        for i in range(h):
            k=i/h; c=tuple(int(a[j]*(1-k)+b[j]*k) for j in range(4))
            s.fill(x0,y0+i,x1,y0+i+1,c)
    def frame(s,x,y,w,h,c):
        s.fill(x,y,x+w,y+1,c); s.fill(x,y+h-1,x+w,y+h,c); s.fill(x,y,x+1,y+h,c); s.fill(x+w-1,y,x+w,y+h,c)
    def text(s,t,x,y,c,scale=1,shadow=True,bold=False):
        c=argb(c|0) if isinstance(c,int) else c
        if c[3]==0: c=c[:3]+(255,)
        f=font(scale,bold)
        if shadow: s.d.text((x*S+scale*S,y*S+scale*S),t,font=f,fill=(c[0]//4,c[1]//4,c[2]//4,c[3]),fontmode='1')
        s.d.text((x*S,y*S),t,font=f,fill=c,fontmode='1')
    def paste(s,img,x,y,w,h,alpha=1.0):
        im=img.convert('RGBA').resize((int(w*S),int(h*S)),Image.NEAREST)
        if alpha<1:
            a=im.split()[3].point(lambda v:int(v*alpha)); im.putalpha(a)
        s.im.alpha_composite(im,(int(x*S),int(y*S)))
def wrap(text,width,scale):
    words=text.split(); lines=[]; cur=''
    for w_ in words:
        t=(cur+' '+w_).strip()
        if tw(t,scale)<=width: cur=t
        else: lines.append(cur); cur=w_
    if cur: lines.append(cur)
    return lines
GOLD=0xFFD8B56A; GOLD_DIM=0xFF6B5A3C; INK=0xFFF1E3BF; TEXT=0xFFCFC6B4; MUTED=0xFFA39C8C; FAINT=0xFF7F7969
TEX='/home/claude/aof_buddies/res/assets/aof_buddies/textures'
GLOW=Image.open(f'{TEX}/gui/class_glow.png').convert('RGBA'); PED=Image.open(f'{TEX}/gui/class_pedestal.png').convert('RGBA')
def tint(img,col,a):
    r,g,b=rgb(col); px=img.copy(); d=px.load()
    for y in range(px.height):
        for x in range(px.width):
            p=d[x,y]; d[x,y]=(p[0]*r//255,p[1]*g//255,p[2]*b//255,int(p[3]*a))
    return px
def emblem(i): return Image.open(f'{TEX}/item/emblem_{i}.png').convert('RGBA')
def steve():
    # stand-in figure in Steve's colours (front view, 16 x 32 skin pixels)
    im=Image.new('RGBA',(16,32)); d=ImageDraw.Draw(im)
    skin=(196,138,104); hair=(64,40,24); shirt=(0,168,168); pants=(52,58,140); shoe=(80,80,80)
    d.rectangle([4,0,11,7],fill=skin); d.rectangle([4,0,11,1],fill=hair); d.rectangle([4,2,4,3],fill=hair); d.rectangle([11,2,11,3],fill=hair)
    d.point([(5,4),(10,4)],fill=(255,255,255)); d.point([(6,4),(9,4)],fill=(80,60,160)); d.rectangle([6,6,9,6],fill=(120,70,50))
    d.rectangle([4,8,11,19],fill=shirt); d.rectangle([0,8,3,19],fill=shirt); d.rectangle([12,8,15,19],fill=shirt)
    d.rectangle([0,14,3,19],fill=skin); d.rectangle([12,14,15,19],fill=skin)
    d.rectangle([4,20,11,31],fill=pants); d.rectangle([4,30,11,31],fill=shoe); d.line([(7.5,20),(7.5,31)],fill=(40,44,110))
    return im
STEVE=steve()
BGS={}
def background(cid):
    f=sorted(glob.glob(f'/tmp/vid/clips/{"farmer"}/*.jpg'))[10]
    im=Image.open(f).resize((W*S,H*S),Image.BILINEAR).filter(ImageFilter.GaussianBlur(3))
    dark=Image.new('RGBA',im.size,(16,16,16,200)); im=im.convert('RGBA'); im.alpha_composite(dark); return im
def render(ci, clipframe, prog):
    c=CL[ci]; g=G(background(c['id']))
    m=max(8,W//32); top=46; bottom=H-10; listX=m; listW=max(112,min(160,W*24//100)); gap=3
    tileH=min(30,(bottom-top-gap*6)//7); panelW=max(176,min(240,W*36//100)); panelX=W-m-panelW; cX=(listX+listW+panelX)//2
    g.grad(0,0,W,H//3,0xC0050608,0x00050608); g.grad(0,H*2//3,W,H,0x00050608,0xD0050608)
    # header
    t='A D V E N T U R E S   O F   F A I R Y T A L E'; g.text(t,W/2-tw(t,0.6)/2,6,0xFFA8916A,0.6)
    t='C H O O S E   Y O U R   P A T H'; g.text(t,W/2-tw(t,1.5,True)/2,14,INK,1.5,bold=True)
    g.fill(W//2-70,36,W//2-6,37,GOLD_DIM); g.fill(W//2+6,36,W//2+70,37,GOLD_DIM); g.fill(W//2-2,34,W//2+2,39,GOLD)
    # list
    for i,k in enumerate(CL):
        x,y,w,h=listX,top+i*(tileH+gap),listW,tileH; on=i==ci; col=0xFF000000|k['color']
        if on:
            g.fill(x,y,x+w,y+h,0x800E1018); g.grad(x,y,x+w,y+h,(0x30<<24)|k['color'],0x00000000); g.frame(x,y,w,h,col); g.fill(x,y+2,x+2,y+h-2,col)
        else:
            g.fill(x,y,x+w,y+h,0xC00E1018); g.frame(x,y,w,h,0xFF2A2A2E)
        s=min(20,h-6); ix=x+5; iy=y+(h-s)//2
        g.fill(ix,iy,ix+s,iy+s,((0x48 if on else 0x1E)<<24)|k['color']); g.frame(ix,iy,s,s,((0xFF if on else 0x70)<<24)|k['color'])
        g.paste(emblem(k['id']),ix+(s-16)/2,iy+(s-16)/2,16,16)
        tx=ix+s+6; g.text(k['title'],tx,y+h/2-8,INK if on else 0xFFE0D6BE); g.text(k['role'],tx,y+h/2+2,MUTED,0.75,False)
    # stage
    floor=bottom-26; size=max(40,int((floor-top)*0.36)); hw=int(size*2.6); hh=int(size*2.8)
    g.paste(tint(GLOW,c['color'],0.6),cX-hw/2,floor-hh+size/4,hw,hh)
    g.paste(tint(PED,0xD8B56A,0.9),cX-size,floor-size/5,size*2,size*2/5)
    es=int(size*1.7); g.paste(emblem(c['id']),cX-es/2,floor-size*1.15-es/2,es,es,0.5)
    for i in range(18):
        k=((prog*6+i*0.73)%(4+i%5))/(4+i%5); sx=math.sin(i*12.9898)*size*0.9
        x=int(cX+sx); y=int(floor-k*size*2.4); a=int(200*math.sin(k*math.pi)); r=2 if i%3==0 else 1
        cc=tuple(min(255,int(v*1.25)) for v in rgb(c['color']))
        g.fill(x-r,y-r,x+r,y+r,cc+(max(0,a),))
    fh=size*1.8; g.paste(STEVE,cX-fh/4,floor-fh,fh/2,fh)
    t='Drag to turn  ·  Every path starts empty-handed'; g.text(t,cX-tw(t,0.65)/2,bottom-8,FAINT,0.65,False)
    # panel
    x,y,w,h=panelX,top,panelW,bottom-top; col=0xFF000000|c['color']
    g.fill(x,y,x+w,y+h,0xE60E1018); g.frame(x,y,w,h,0xFF3A3122); g.frame(x+1,y+1,w-2,h-2,0x14D8B56A)
    for (cx_,cy_) in [(x,y),(x+w-6,y),(x,y+h-6),(x+w-6,y+h-6)]: g.frame(cx_,cy_,6,6,GOLD)
    px=x+10; pw=w-20; cy=y+10
    g.fill(px,cy,px+24,cy+24,(0x30<<24)|c['color']); g.frame(px,cy,24,24,col); g.paste(emblem(c['id']),px+4,cy+4,16,16)
    g.text(c['title'].upper(),px+30,cy+1,INK,1.4,bold=True); g.text(c['motto'],px+30,cy+15,0xFFB7AB92,0.72,False)
    cy+=32
    for l in wrap(c['blurb'],pw,0.75): g.text(l,px,cy,TEXT,0.75,False); cy+=7.5
    cy+=6
    def heading(t,cy):
        g.text(t,px,cy,GOLD,0.6,False); g.fill(px+tw(t,0.6)+4,cy+3,px+pw,cy+4,0x40D8B56A); return cy+10
    cy=heading('BEST FOR',cy); tx=px
    for tag in c['plays']:
        tww=int(tw(tag,0.75))+10
        g.fill(tx,cy,tx+tww,cy+11,(0x26<<24)|c['color']); g.frame(tx,cy,tww,11,(0xA0<<24)|c['color']); g.text(tag,tx+5,cy+2,INK,0.75,False); tx+=tww+4
    cy+=16
    def perk(up,t,cy):
        g.fill(px,cy,px+8,cy+8,0xFF22412A if up else 0xFF4A2522); g.text('+' if up else '-',px+2,cy-1,0xFF8FE09F if up else 0xFFFF9B8E,1,False)
        for l in wrap(t,pw-12,0.75): g.text(l,px+12,cy+1,0xFFD9E6CF if up else 0xFFEBD2CC,0.75,False); cy+=7.5
        return cy+3
    if c['ups']:
        cy=heading('STRENGTHS',cy)
        for u in c['ups']: cy=perk(True,u,cy)
        cy+=2
    if c['downs']:
        cy=heading('WEAKNESSES',cy)
        for d_ in c['downs']: cy=perk(False,d_,cy)
        cy+=2
    by=y+h-32
    cy=heading('SIGNATURE ABILITY',cy)
    g.text(c['ability'],px,cy,col)
    cd=c['cd']; ts=(f"{cd//60} min" if cd%60==0 else f"{cd//60}m {cd%60}s") if cd>=60 else f"{cd}s"
    meta=f"{ts} cooldown  ·  [Y]"; g.text(meta,px+pw-tw(meta,0.6),cy+2,MUTED,0.6,False)
    cy+=11
    for l in wrap(c['text'],pw,0.72): g.text(l,px,cy,TEXT,0.72,False); cy+=7.2
    cy+=5
    ph=min(pw*9//16,int(by-6-cy))
    if ph>=44:
        bx0,by0,bw,bh=px,int(cy),pw,ph
        g.fill(bx0,by0,bx0+bw,by0+bh,0xFF07080C)
        if clipframe is not None:
            fr=clipframe; r=bw/bh; fw,fh2=fr.size
            if fw/fh2>r: nw=int(fh2*r); fr=fr.crop(((fw-nw)//2,0,(fw-nw)//2+nw,fh2))
            g.paste(fr,bx0+1,by0+1,bw-2,bh-2)
        else:
            t='(drawn animation until a clip is recorded)'; g.text(t,bx0+bw/2-tw(t,0.6)/2,by0+bh/2-3,FAINT,0.6,False)
        bar=by0+bh-6; g.fill(bx0+1,bar-5,bx0+bw-1,by0+bh-1,0x80000000)
        g.text('▶',bx0+4,bar-4,0xC0FFFFFF,0.8,False); g.fill(bx0+14,bar,bx0+bw-6,bar+2,0x40FFFFFF); g.fill(bx0+14,bar,bx0+14+int((bw-20)*prog),bar+2,col)
        g.frame(bx0,by0,bw,bh,0xFF3A3122); g.text('PREVIEW',bx0+bw-4-tw('PREVIEW',0.55),by0+3,0x90FFFFFF,0.55,False)
    # button
    bh2=18; g.grad(px,by,px+pw,by+bh2,col,0xFF000000|tuple_to(c['color'],0.6)); g.frame(px,by,pw,bh2,0xFF000000|bright(c['color']))
    lab=f"Walk the {c['title']}'s Path"; g.text(lab,px+pw/2-tw(lab)/2,by+4,0xFF15110A,1,False)
    note='You can change paths later with a Tome of Rebirth.'; g.text(note,px+pw/2-tw(note,0.6)/2,by+bh2+3,FAINT,0.6,False)
    return g.im.convert('RGB')
def tuple_to(h,k): r,gg,b=rgb(h); return (int(r*k)<<16)|(int(gg*k)<<8)|int(b*k)
def bright(h): r,gg,b=rgb(h); return (min(255,int(r*1.25))<<16)|(min(255,int(gg*1.25))<<8)|min(255,int(b*1.25))
if __name__=='__main__':
    import sys
    order=[c['id'] for c in CL]; print(order)
    os.makedirs('/tmp/mock/frames',exist_ok=True); n=0
    for ci,c in enumerate(CL):
        fs=sorted(glob.glob(f'/tmp/vid/clips/{c["id"]}/*.jpg')) if c['id'] in ('human','ranger','farmer','miner','rogue') else []
        steps=30
        for k in range(steps):
            fr=Image.open(fs[int(k/steps*len(fs))]) if fs else None
            render(ci,fr,k/steps).save(f'/tmp/mock/frames/{n:04d}.png'); n+=1
        if c['id']=='miner': render(ci,Image.open(fs[len(fs)//2]),0.5).save('/tmp/mock/still_miner.png')

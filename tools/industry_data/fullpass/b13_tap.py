"""The Rain Barrel's tap (owner, 1 Jan 2027: the old one looked flat; it should look like a true faucet that works).
A flanged copper pipe, a valve with a lever handle, and a spout that turns down and ends in a lip. Every face is painted
for its own size at 32x. The handle is its own model, as it turns; the stream is two more, short and long."""
from lib import *
import random
from PIL import Image
COP=['3f1b14','5a281c','7a3a28','96492f','b05c40','c8714d','de8a62','f0ab82','ffd2ac']; STEEL=['16181f','252a34','363d4a','4b5563','66717f','8794a1','b0bcc6','dbe4ea']
hx=lambda h:tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
im=Image.new('RGBA',(64,64)); R=random.Random(7); cur=[0,0,0]
def spot(w,h):
    if cur[0]+w>64: cur[0]=0; cur[1]+=cur[2]; cur[2]=0
    x,y=cur[0],cur[1]; cur[0]+=w; cur[2]=max(cur[2],h); assert cur[1]+h<=64; return x,y
def paint(w,h,pal,how,lift=0):
    """how: 'h' a round bar lying across, 'v' one standing up, 'p' a plate with bevels, 'end' the mouth of the spout."""
    x0,y0=spot(w,h); n=len(pal)
    prof={2:[6,3],3:[5,7,3],4:[5,7,5,2],5:[4,6,7,5,2],6:[4,6,7,5,3,2],7:[3,5,7,6,5,3,2],8:[3,5,7,7,5,4,3,2]}
    for y in range(h):
        for x in range(w):
            if how=='h': t=prof[h][y] if h in prof else 5-4*y//max(1,h-1)
            elif how=='v': t=prof[w][x] if w in prof else 5
            elif how=='end': t=0 if 0<x<w-1 and 0<y<h-1 else 5
            else: t=7 if y==0 and w>1 else 6 if x==0 else 2 if y==h-1 else 3 if x==w-1 else 5
            if how in 'hv' and R.random()<.12: t-=1                                   # wear
            im.putpixel((x0+x,y0+y),hx(pal[max(0,min(n-1,round((t+lift)*(n-1)/8)))]))
    if how=='p' and w>=6 and h>=6:                                                    # a bolt in each corner
        for bx,by in((1,1),(w-3,1),(1,h-3),(w-3,h-3)): im.putpixel((x0+bx,y0+by),hx(pal[-1])); im.putpixel((x0+bx+1,y0+by+1),hx(pal[1]))
    return [x0/4,y0/4,(x0+w)/4,(y0+h)/4]
def box(a,b,pal,how,skip=()):
    """how: one of paint()'s, or {face: how}."""
    d=[b[i]-a[i] for i in range(3)]; px=lambda v:max(1,round(v*2)); f={}
    for n,(w,h) in dict(north=(d[0],d[1]),south=(d[0],d[1]),east=(d[2],d[1]),west=(d[2],d[1]),up=(d[0],d[2]),down=(d[0],d[2])).items():
        if n in skip: continue
        k=how.get(n,how['*']) if isinstance(how,dict) else how
        f[n]={'texture':'#tap','uv':paint(px(w),px(h),pal,k,{'up':1,'down':-2}.get(n,0))}
    return {'from':a,'to':b,'faces':f}
tap=[box([6,5.5,.4],[10,8.5,1],COP,'p',('south',)),box([6.5,5,.5],[9.5,9,1],COP,'p',('south',)),                      # the flange on the staves
     box([7,6,-3.5],[9,8,.4],COP,{'*':'h','up':'v','down':'v'},('south','north')),                                       # the pipe
     box([6.5,5.5,-3],[9.5,8.5,-1],COP,{'*':'p'}),                                                                       # the valve's body
     box([7,8.5,-3],[9,9,-1],STEEL,'p',('down',)),box([7.5,9,-2.5],[8.5,10,-1.5],STEEL,'v',('down',)),                       # its nut and stem
     box([7,4.5,-5.5],[9,7.5,-3.5],COP,{'*':'v','up':'p'},('down',)),box([7,7.5,-5],[9,8,-3.5],COP,{'*':'p'},('down',)),     # the bend
     box([6.5,3.5,-6],[9.5,4.5,-3],COP,{'*':'h','up':'p','down':'end'})]                                                 # the lip
handle=[box([7.25,9.9,-2.75],[8.75,11.1,-1.25],COP,'p'),box([5.5,10.1,-2.45],[10.5,10.9,-1.55],STEEL,{'*':'h'}),
        box([5,9.85,-2.7],[6,11.15,-1.3],STEEL,'p'),box([10,9.85,-2.7],[11,11.15,-1.3],STEEL,'p')]
im.save(A/'textures/block/rain_barrel_tap.png')
m=load(A/'models/block/rain_barrel.json')
m['elements']=[e for e in m['elements'] if not any(f['texture'] in('#kcop','#tap') for f in e['faces'].values()) and not(e['to'][1]<=7 and e['from'][1]>=5.5 and e['to'][2]<=1)]
m['textures'].pop('kcop',None); m['textures']['tap']=ID+'block/rain_barrel_tap'; wood=m['elements']
dump(A/'models/block/rain_barrel.json',{**m,'elements':wood+tap}); dump(A/'models/block/rain_barrel_whole.json',{**m,'elements':wood+tap+handle})
dump(A/'models/block/rain_barrel_handle.json',{'parent':'minecraft:block/block','textures':{'tap':ID+'block/rain_barrel_tap','particle':ID+'block/rain_barrel_tap'},'elements':handle})
dump(A/'models/item/rain_barrel.json',{'parent':ID+'block/rain_barrel_whole'})
# the stream: streaks that fall two pixels a frame
W=['2a56a8','3466b8','4a86d2','6aa6e4','a4d0f4','dff2ff']; s=Image.new('RGBA',(16,16*8)); R.seed(3); col=[[R.choice([1,2,2,3,3,4]) for _ in range(16)] for _ in range(16)]
for x in range(16):
    for y in range(1,16):
        if R.random()<.6: col[x][y]=col[x][y-1]                                       # long streaks
for f in range(8):
    for y in range(16):
        for x in range(16): t=col[x][(y-2*f)%16]+(1 if x%4==1 else 0); s.putpixel((x,16*f+y),hx(W[min(5,t)])[:3]+(200 if t<4 else 235,))
s.save(A/'textures/block/rain_barrel_stream.png'); dump(A/'textures/block/rain_barrel_stream.png.mcmeta',{'animation':{'frametime':1}})
def stream(n,low):
    es=[]; y=3.6
    while y>low:                                                                     # a model's texture is 16 tall, so a long fall is pieces
        to=max(low,y-8); es.append({'from':[7.25,to,-5.25],'to':[8.75,y,-3.75],'shade':False,'faces':{d:{'texture':'#w','uv':[2,0,5,(y-to)*1.0]} for d in('north','south','east','west')}}); y=to
    dump(A/f'models/block/rain_barrel_stream_{n}.json',{'render_type':'minecraft:translucent','ambientocclusion':False,'textures':{'w':ID+'block/rain_barrel_stream','particle':ID+'block/rain_barrel_stream'},'elements':es})
stream('short',0); stream('long',-9)
b=load(A/'blockstates/rain_barrel.json'); YR={'north':0,'east':90,'south':180,'west':270}
b['multipart']=[p for p in b['multipart'] if 'pour' not in p['when']]+[{'when':{'facing':f,'pour':n},'apply':{'model':ID+f'block/rain_barrel_stream_{n}',**({'y':y} if y else {})}} for f,y in YR.items() for n in('short','long')]
dump(A/'blockstates/rain_barrel.json',b)
L=load(A/'lang/en_us.json'); L['jei.aof_industry.info.rain_barrel']="Fills with rain while it's open to the sky. Holds 4 buckets.\n\nRight-click with an empty hand to turn the tap on or off. It fills a cauldron, tank or anything else that holds water, in front of the barrel or one block below that. Fill buckets and bottles by right-clicking with them, or drain it with a Fluid Pipe."
dump(A/'lang/en_us.json',L)

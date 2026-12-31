"""Snow Globes v3 (owner, 31 Dec 15:48, with three reference builds): the dome is a true round ball, built the way those
builds are, from glass pixels on a sphere, with only the outside faces kept (no faces inside the glass), on a wide round
wooden base with a brass band. Preview only."""
import json, math, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/b9d.py').read().replace("print('fixes ok')",""))

def disc_rows(y0,y1,r,tex,cx=8,cz=8):
    """A round disc made of one box per row, like a player builds a circle."""
    E=[]
    for z in range(16):
        zc=z+0.5-cz
        if abs(zc)>r: continue
        hw=math.floor(math.sqrt(r*r-zc*zc)+0.5)
        if hw<=0: continue
        E.append(A((cx-hw,y0,z),(cx+hw,y1,z+1),tex))
    return E
def sphere_shell(c,r,ycut,tex):
    occ=lambda x,y,z: 0<=x<16 and 0<=z<16 and y>=ycut and y<17 and (x+0.5-8)**2+(y+0.5-c)**2+(z+0.5-8)**2<=r*r
    E=[]
    dirs={'east':(1,0,0),'west':(-1,0,0),'up':(0,1,0),'down':(0,-1,0),'south':(0,0,1),'north':(0,0,-1)}
    for f,(dx,dy,dz) in dirs.items():
        if f=='down': continue                      # the ball sits on the base
        ax=0 if dx else 1 if dy else 2               # the axis the face looks along
        others=[a for a in (0,1,2) if a!=ax]
        for s in range(-1,18):
            mask={}
            for u in range(-1,18):
                for v in range(-1,18):
                    p=[0,0,0]; p[ax]=s; p[others[0]]=u; p[others[1]]=v
                    q=[p[0]+dx,p[1]+dy,p[2]+dz]
                    if occ(*p) and not occ(*q): mask[(u,v)]=1
            # greedy merge into rectangles
            done=set()
            for (u,v) in sorted(mask):
                if (u,v) in done: continue
                w=1
                while (u+w,v) in mask and (u+w,v) not in done: w+=1
                h=1
                while all((u+i,v+h) in mask and (u+i,v+h) not in done for i in range(w)): h+=1
                for i in range(w):
                    for j in range(h): done.add((u+i,v+j))
                lo=[0,0,0]; hi=[0,0,0]
                plane=s+1 if (dx+dy+dz)>0 else s
                lo[ax]=hi[ax]=plane
                lo[others[0]]=u; hi[others[0]]=u+w; lo[others[1]]=v; hi[others[1]]=v+h
                E.append({'from':lo,'to':hi,'faces':{f:{'texture':'#'+tex,'uv':[0,0,16,16]}}})
    return E
GL=Image.new('RGBA',(16,16),(208,228,242,52))                        # faint glass with a thin bright frame, like vanilla glass
for i in range(16):
    for p in ((i,0),(0,i)): GL.putpixel(p,(240,250,255,120))
    for p in ((i,15),(15,i)): GL.putpixel(p,(190,212,230,90))
for p in ((3,3),(4,4),(11,9)): GL.putpixel(p,(255,255,255,200))
GL.save(f'{O}/tex/globe_glass3.png'); TX['glass3']='v2:globe_glass3'
def globe3(n,ground,scene):
    E=[]
    E+=disc_rows(0,1,7.2,'dark'); E+=disc_rows(1,2.75,6.6,'dark'); E+=disc_rows(2.75,3.25,6.2,'nameplate')   # wide round base, brass band
    E+=disc_rows(3.25,4.25,4.6,ground)
    E+=scene
    for x,y,z in ((5.5,6,6),(9.5,8,5.5),(7,10.5,9.5),(10,6.5,9),(6,9,10),(8.5,12,7),(5,11,8),(10.5,10,7.5),(7.5,13,6.5),(4.5,8,7.5)):
        E.append(A((x,y,z),(x+0.5,y+0.5,z+0.5),'snowfl'))
    E+=sphere_shell(9.2,6.5,4,'glass3')
    save('snow_globe_'+n,E,TX)
SCENES={}
SCENES['taiga']=tree(6.5,7,5.5)+tree(9.6,9.2,4.2)+[A((8.5,4.25,5),(10.5,6,6.75),'spruce'),A((8.25,6,4.75),(10.75,6.5,7),'dark'),
    A((8.75,6.5,4.75),(10.25,7,7),'snow'),A((9.25,4.25,4.9),(9.75,5.25,5),'dark',faces=('north',)),A((5.5,4.25,9.5),(6.5,4.75,10.5),'cobble')]
SCENES['desert']=[A((5.5,4.25,6),(6.5,8.5,7),'cact'),A((6.5,6,6.25),(7.5,6.6,6.75),'cact'),A((7,6.6,6.25),(7.5,7.6,6.75),'cact'),
    A((9.6,4.25,9.4),(10.4,6.75,10.2),'cact'),A((7.5,4.25,8),(10.5,5,11),'sst'),A((8,5,8.5),(10,5.75,10.5),'sst'),A((8.5,5.75,9),(9.5,6.5,10),'sstt'),
    {'from':[5.25,4.25,9.75],'to':[7.25,6.25,9.75],'rotation':{'origin':[6.25,4.25,9.75],'axis':'y','angle':45},
     'faces':{'north':{'texture':'#bush','uv':[0,0,16,16]},'south':{'texture':'#bush','uv':[16,0,0,16]}}}]
SCENES['nether']=[A((5.5,4.25,8.5),(6.3,6.75,9.3),'cstem'),A((4.75,6.75,7.75),(7.05,7.75,10.05),'wart'),A((5.15,7.75,8.15),(6.65,8.25,9.65),'wart'),
    A((5.65,7.25,10.1),(6.15,7.75,10.6),'shroom'),A((8.5,4.25,5.5),(9,8.5,6),'obs'),A((10.5,4.25,5.5),(11,8.5,6),'obs'),A((9,8,5.5),(10.5,8.5,6),'obs'),
    {'from':[9,4.25,5.75],'to':[10.5,8,5.75],'faces':{'north':{'texture':'#portal','uv':[0,0,8,16]},'south':{'texture':'#portal','uv':[0,0,8,16]}}},
    A((8,4.2,8.5),(10.5,4.3,10.5),'lava',faces=('up',))]
SCENES['end']=[A((5.5,4.25,5.5),(6.5,9,6.5),'obs'),A((5.6,9,5.6),(6.4,9.8,6.4),'crys'),A((9.5,4.25,6),(10.5,8,7),'obs'),A((9.6,8,6.1),(10.4,8.8,6.9),'crys'),
    A((7.5,4.25,9.5),(8.5,7,10.5),'obs'),A((7.6,7,9.6),(8.4,7.8,10.4),'crys'),A((9.75,4.25,9.5),(10.25,6,10),'chorus'),A((9.5,6,9.25),(10.5,6.75,10.25),'cflower'),
    A((5.75,4.25,9.25),(6.25,5.5,9.75),'chorus')]
for n,g in (('taiga','snow'),('desert','sand'),('nether','nrack'),('end','estone')): globe3(n,g,SCENES[n])
print('globes ok', len(json.load(open(f'{O}/models/block/snow_globe_taiga.json'))['elements']),'elements')

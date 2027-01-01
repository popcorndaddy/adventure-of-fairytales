"""The modded metals' patterns in each metal's true colour, taken from its own block in the pack's jars (JARS = a folder of them), and Old
Gearwork from the approved Gear Fragment's gear. Runs b10a with the colours put right."""
import glob, io, os, re, sys, zipfile
from PIL import Image
B=os.environ.get('AOF_ART','/home/user/b1'); J=os.environ.get('JARS','/mnt/user-data/uploads/Adventures of Fairytale (1)/mods')
SRC={'brass':('create-1','assets/create/textures/block/brass_block.png'),'zinc':('create-1','assets/create/textures/block/zinc_block.png'),'cobalt':('TConstruct','assets/tconstruct/textures/block/storage/cobalt.png'),'manyullyn':('TConstruct','assets/tconstruct/textures/block/storage/manyullyn.png'),
     'ironwood':('twilightforest','assets/twilightforest/textures/block/ironwood_block.png'),'knightmetal':('twilightforest','assets/twilightforest/textures/block/knightmetal_block.png'),'zanite':('aether-1','assets/aether/textures/block/construction/zanite_block.png'),
     'gravitite':('aether-1','assets/aether/textures/block/construction/enchanted_gravitite.png'),'silver':('iceandfire-2','assets/iceandfire/textures/block/silver_block.png'),'dragonsteel':('iceandfire-2','assets/iceandfire/textures/block/dragonsteel_fire_block.png')}
def base(jar,path):
    f=next(x for x in os.listdir(J) if x.startswith(jar)); im=Image.open(io.BytesIO(zipfile.ZipFile(os.path.join(J,f)).read(path))).convert('RGBA'); im=im.crop((0,0,im.width,im.width))
    px=sorted((p[:3] for p in im.getdata() if p[3]>200),key=lambda c:.3*c[0]+.59*c[1]+.11*c[2]); m=px[len(px)*2//5:len(px)*3//5]; return '%02x%02x%02x'%tuple(sum(c[i] for c in m)//len(m) for i in range(3))
s=open(B+'/b10a.py').read(); C={k:base(*v) for k,v in SRC.items()}; print(C)
for k,h in C.items(): s=re.sub(r"('%s \([^)]*\)':)(ramp_hex\('\w+'\)|[^,}]+)"%re.escape(k),lambda m:m.group(1)+f"ramp_hex('{h}')",s.replace("\\'",""))
exec(s)
# ---- Old Gearwork: worn gears let into a tarnished plate
plate=Image.open(O+'/tex/mc_emberbrass_plating.png').convert('RGBA'); gear=Image.open(O+'/tex/emberbrass_gear2.png').convert('RGBA'); S=plate.width; k=S//16
def worn(p,f,g=0): r,gg,b,a=p; return (int(r*f*.9),int(gg*f*.95)+g,int(b*f)+g,a)
def old(name,gears):
    im=Image.new('RGBA',(S,S)); [im.putpixel((x,y),worn(plate.getpixel((x,y)),.42)) for x in range(S) for y in range(S)]
    for gx,gy,size,t in gears:
        g=gear.resize((size,size),Image.NEAREST) if size!=gear.width else gear
        for y in range(size):
            for x in range(size):
                p=g.getpixel((x,y)); X,Y=gx+x,gy+y
                if p[3] and 0<=X+1<S and 0<=Y+1<S and not(x+1<size and y+1<size and g.getpixel((x+1,y+1))[3]): q=im.getpixel((X+1,Y+1)); im.putpixel((X+1,Y+1),tuple(int(c*.5) for c in q[:3])+(255,))
        for y in range(size):
            for x in range(size):
                p=g.getpixel((x,y)); X,Y=gx+x,gy+y
                if p[3] and 0<=X<S and 0<=Y<S: im.putpixel((X,Y),worn(p,t,10 if (x*5+y*3)%11==0 else 0))
    im.save(f'{O}/tex/{name}.png')
old('old_gearwork',[(0,0,S,.8)]); old('old_gearwork_meshed',[(-S//4,-S//4,S,.72),(S//3,S//3,S,.84)])
print('b10d ok')

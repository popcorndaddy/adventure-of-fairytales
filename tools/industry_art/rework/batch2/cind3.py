"""Cinderite ore v3 (v1 clusters, trimmed, with short vein tails from gilded blackstone) and two fuel-shaped Blazing Charges."""
import json
from PIL import Image
exec(open('/home/user/b2/cind2.py').read().split("def ore(base):")[0])   # palettes, gilded mask
A='/home/user/audit/industry-mod/res/assets/aof_industry/textures/'
ov=op(A+'block/emberstone_ore_overlay.png').transpose(Image.FLIP_LEFT_RIGHT)
solid={(x,y) for y in range(16) for x in range(16) if ov.getpixel((x,y))[3]>200}
# split the clusters and keep the four largest, so it isn't crowded
comps=[]; seen=set()
for p in solid:
    if p in seen: continue
    st=[p]; c=[]; seen.add(p)
    while st:
        q=st.pop(); c.append(q)
        for d in ((1,0),(-1,0),(0,1),(0,-1)):
            r=(q[0]+d[0],q[1]+d[1])
            if r in solid and r not in seen: seen.add(r); st.append(r)
    comps.append(c)
comps.sort(key=len,reverse=True); keep=[c for c in comps[:4]]
kp={p for c in keep for p in c}
near=lambda p:any(abs(p[0]-q[0])+abs(p[1]-q[1])<=2 for q in kp)
tails={p for p in mask if near(p) and p not in kp}
def ore(base):
    o=base.copy()
    for c in keep:
        cx=sum(p[0] for p in c)/len(c); cy=sum(p[1] for p in c)/len(c)
        md=max(abs(p[0]-cx)+abs(p[1]-cy) for p in c) or 1
        for p in c:
            t=1-(abs(p[0]-cx)+abs(p[1]-cy))/md            # brightest inside the cluster
            o.putpixel(p,EM[2+round(t*4)]+(255,))
    for p in tails: o.putpixel(p,EM[min(5,max(2,round((mask[p]-ls[0])/(ls[-1]-ls[0]+1e-6)*4)+2))]+(255,))
    for p in kp|tails:
        for d in ((1,0),(-1,0),(0,1),(0,-1)):
            q=(p[0]+d[0],p[1]+d[1])
            if 0<=q[0]<16 and 0<=q[1]<16 and q not in kp|tails:
                r,g,b,a=o.getpixel(q); o.putpixel(q,(int(r*.72),int(g*.66),int(b*.66),a))
    return o
for base,n in (('blackstone','cinderite_ore'),('blackstone_top','cinderite_ore_top'),('basalt_side','basalt_cinderite_ore'),('basalt_top','basalt_cinderite_ore_top')):
    ore(op(V+'block/'+base+'.png')).save(f'tex/{n}.png')
# --- Blazing Charge, fuel shapes ---
CR=R['cinderite']; BR=R['emberbrass']
def reshade(src,crack_cut,frames=2):
    im0=op(src); cs=sorted(set(c[:3] for c in im0.getdata() if c[3]),key=lum)
    cut=lum(cs[int(len(cs)*crack_cut)]); dk=[c for c in cs if lum(c)<cut]; gl=[c for c in cs if lum(c)>=cut]
    out=[]
    for hot in (EM[4:],EM[3:7]):
        im=Image.new('RGBA',(16,16))
        for y in range(16):
            for x in range(16):
                c=im0.getpixel((x,y))
                if not c[3]: continue
                if lum(c[:3])>=cut: t=hot[round(gl.index(c[:3])*(len(hot)-1)/max(1,len(gl)-1))]
                else: t=CR[1+round(dk.index(c[:3])*4/max(1,len(dk)-1))]
                im.putpixel((x,y),t+(255,))
        out.append(im)
    return out
def band(im,col):   # an emberbrass strap down one column band of the shape
    ys=[y for y in range(16) if im.getpixel((col,y))[3]]
    for y in ys:
        e=y in (ys[0],ys[-1])
        im.putpixel((col,y),BR[4 if e else 6]+(255,)); im.putpixel((col+1,y),BR[1 if e else 3]+(255,))
    m=ys[len(ys)//2]; im.putpixel((col,m),BR[7]+(255,)); im.putpixel((col+1,m),BR[2]+(255,))
# A: a pressed briquette, from vanilla's brick item, cracked white-hot, two brass straps
A_=reshade(V+'item/brick.png',0.72)
for im in A_:
    xs=[x for x in range(16) if any(im.getpixel((x,y))[3] for y in range(16))]
    band(im,xs[0]+3); band(im,xs[-1]-4)
# B: a cinder lump, from vanilla's coal, glowing through cracks, one brass wire wrap
B_=reshade(V+'item/coal.png',0.7)
for im in B_:
    xs=[x for x in range(16) if any(im.getpixel((x,y))[3] for y in range(16))]; band(im,(xs[0]+xs[-1])//2)
for n,fr in (('blazing_charge_a',A_),('blazing_charge_b',B_)):
    st=Image.new('RGBA',(16,32)); st.paste(fr[0],(0,0)); st.paste(fr[1],(0,16)); st.save(f'tex/{n}.png')
    json.dump({"animation":{"frametime":12,"interpolate":True}},open(f'tex/{n}.png.mcmeta','w'))
print('v3 ok')

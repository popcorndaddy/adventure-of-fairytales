"""Batch 3: Storage Bins (1, 2, 4 compartments) in any wood, with upgrade trims; items shown in each bin. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/ef.py').read().split("# --- iron parts sheet ---")[0])
_p=Sheet.put
Sheet.put=lambda self,x,y,rows,ramp:_p(self,x,y,[r.replace(' ','') for r in rows],ramp)
METAL={'iron':IRON,'emberbrass':EMB,
 'moonsilver':['2c3260','363d70','404880','525e98','6475ad','8e9ecd','b7c4e5','f7faff'],
 'runesteel':['151a19','1b2120','252d2c','303a38','3e4a48','52615e','6a7c78','9cb2ab'],
 'voidstone':['0e0c18','1a1730','27234a','3a3668','54528f','7c7fb8','a8b4e6','a8eee6']}
V='/home/user/refs/mca/assets/minecraft/textures/'
def wood_ramp(w):
    im=Image.open(V+f'block/{w}_planks.png').convert('RGB'); cs=sorted(set(im.getdata()),key=lambda c:sum(c))
    while len(cs)<8: cs=cs+[cs[-1]]
    pick=[cs[round(i*(len(cs)-1)/7)] for i in range(8)]
    return ['%02x%02x%02x'%c for c in pick]
def trim_sheet(name,ramp,rivet=True):
    S=Sheet(name)
    S.put(0,0,["7666 6666 6666 6665"],ramp); S.put(0,1,["5444 4444 4444 4443"],ramp)       # horizontal strip, lit top / shade
    S.put(0,2,["6","6","5","5","5","5","5","5","5","5","4","4","4","4","3","3"][:14],ramp)   # vertical strip
    if rivet: S.put(2,2,["7","2"],ramp)
    S.put(4,2,["6766 7","4544 3","3222 1"],ramp)                                            # lip front 5x3
    S.save()
for m,r in METAL.items(): trim_sheet('bin_trim_'+m,r)
for w in ('oak','spruce','dark_oak'):
    r=wood_ramp(w); trim_sheet('bin_trim_'+w,r,False)
    S=Sheet('bin_back_'+w); dk=r[:4]                                                        # shadowed inside of a bin
    for y in range(16):
        for x in range(16): S.im.putpixel((x,y),hx(dk[min(3,1+ (1 if y>2 else 0) + (1 if (x+y)%5==0 else 0))]))
    for x in range(16): S.im.putpixel((x,0),hx(dk[0])); S.im.putpixel((x,1),hx(dk[0]))       # shadow under the top rail
    S.save()
S=Sheet('bin_label'); S.put(0,0,["7766 6","6555 4","4433 2"],EMB); S.save()
LAYOUT={1:[(1,1,15,15)],2:[(1,8.5,15,15),(1,1,15,7.5)],4:[(1,8.5,7.5,15),(8.5,8.5,15,15),(1,1,7.5,7.5),(8.5,1,15,7.5)]}
def model(n,w,trim,items):
    t='bin_trim_'+(trim or w)
    T={'p':f'minecraft:block/{w}_planks','b':'v2:bin_back_'+w,'t':'v2:'+t,'w':'v2:bin_trim_'+w,'l':'v2:bin_label',"particle":f'minecraft:block/{w}_planks'}
    E=[box([0,0,1],[16,16,16],{**{f:F('#p') for f in ('south','east','west','up','down')},'north':F('#b')})]
    H=lambda x0,x1,y0,y1:box([x0,y0,0],[x1,y1,1],{'north':F('#t',(0,0,x1-x0,1)),'up':F('#t',(0,0,x1-x0,1)),'down':F('#t',(0,1,x1-x0,2)),'east':F('#t',(0,0,1,1)),'west':F('#t',(0,0,1,1))})
    Vv=lambda x0,x1,y0,y1:box([x0,y0,0],[x1,y1,1],{'north':F('#t',(0,2,1,2+(y1-y0))),'east':F('#t',(0,2,1,2+(y1-y0))),'west':F('#t',(0,2,1,2+(y1-y0)))})
    E+=[H(0,16,15,16),H(0,16,0,1),Vv(0,1,1,15),Vv(15,16,1,15)]
    if n==2: E.append(H(1,15,7.5,8.5))
    if n==4: E+=[H(1,15,7.5,8.5),Vv(7.5,8.5,1,7.5),Vv(7.5,8.5,8.5,15)]
    for i,(x0,y0,x1,y1) in enumerate(LAYOUT[n]):
        lw=x1-x0
        E.append(box([x0,y0,0.4],[x1,y0+1.2,1],{'north':F('#w',(4,2,4+min(5,lw),5)),'up':F('#w',(0,0,lw,0.6)),'east':F('#w',(4,2,5,4)),'west':F('#w',(4,2,5,4))}))  # bin lip
        cx=(x0+x1)/2; lab=min(3,lw/3)
        E.append(box([cx-lab/2,y0+0.15,0.15],[cx+lab/2,y0+1.05,0.4],{'north':F('#l',(0,0,5,3)),'up':F('#l',(0,0,5,1))}))       # brass count label
        if items and items[i]:
            s=min(x1-x0,y1-y0)*0.62; cy=(y0+1.2+y1)/2
            E.append(box([cx-s/2,cy-s/2,0.7],[cx+s/2,cy+s/2,0.7],{'north':F('#i%d'%i,(0,0,16,16))}))
            T['i%d'%i]=items[i]
    json.dump({"textures":T,"elements":E},open(f'{O}/models/block/bin_{n}_{w}_{trim or "plain"}.json','w'))
    return f'bin_{n}_{w}_{trim or "plain"}'
print('bins ok')

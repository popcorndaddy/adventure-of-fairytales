"""Storage Bins v2: a framed cabinet (log corner posts, recessed side panels, plinth and top rail) with raised drawer fronts,
pull handles, brass labels and the item on each drawer; upgrades trim the front rails and corner brackets. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/bins.py').read().replace("print('bins ok')",""))
# raised drawer fronts, hand-written tone grids (1 dark .. 7 light) for each drawer size, then recoloured per wood
DR={14:["6666 6666 6666 65",
        "6777 7777 7777 64",
        "6744 4444 4444 53",
        "6745 5455 5545 53",
        "6744 4444 4444 53",
        "6745 4554 5455 53",
        "6744 4444 4444 53",
        "6745 5545 4555 53",
        "6744 4444 4444 53",
        "6745 4555 5454 53",
        "6744 4444 4444 53",
        "6744 4444 4444 53",
        "6533 3333 3333 32",
        "5322 2222 2222 21"],
    7:["6666 6666 6666 65",
       "6744 4444 4444 53",
       "6745 5455 4554 53",
       "6744 4444 4444 53",
       "6745 4554 5545 53",
       "6533 3333 3333 32",
       "5322 2222 2222 21"],
    6:["6666 65","6744 53","6745 53","6754 53","6533 32","5322 21"]}
HANDLE=["7665","4322"]
for w in ('oak','spruce','dark_oak'):
    r=wood_ramp(w)
    S=Sheet('drawer_'+w)
    S.put(0,0,DR[14],r); S.put(0,14,["".join("2" for _ in range(14))],r)
    S.save()
    S=Sheet('drawer_s_'+w); S.put(0,0,DR[7],r); S.put(0,7,DR[6],r); S.save()
S=Sheet('drawer_pull'); S.put(0,0,HANDLE,IRON); S.put(0,2,["65","32"],IRON); S.put(4,0,["7665","4322"],EMB); S.save()
def model2(n,w,trim,items,out=None):
    T={'p':f'minecraft:block/{w}_planks','lg':f'minecraft:block/stripped_{w}_log','lt':f'minecraft:block/stripped_{w}_log_top','bk':f'minecraft:block/{w}_log','bt':f'minecraft:block/{w}_log_top',
       'd':'v2:drawer_'+w,'ds':'v2:drawer_s_'+w,'h':'v2:drawer_pull','l':'v2:bin_label','t':'v2:bin_trim_'+(trim or w),"particle":f'minecraft:block/{w}_planks'}
    LG=lambda h:F('#lg',(0,0,2,h))
    E=[box([0.5,1.5,0.5],[15.5,14.5,15.5],{f:F('#p',(0.5,1.5,15.5,14.5)) for f in ('south','east','west')}|{'north':F('#p')})]   # recessed body
    for x,z in ((0,0),(14,0),(0,14),(14,14)):
        E.append(box([x,0,z],[x+2,16,z+2],{f:F('#bk',(0,0,2,16)) for f in ('north','south','east','west')}|{'up':F('#bt',(0,0,2,2)),'down':F('#bt',(0,0,2,2))}))
    E.append(box([0,0,0],[16,1.5,16],{f:F('#bk',(0,14.5,16,16)) for f in ('north','south','east','west')}|{'down':F('#p')}))      # plinth
    E.append(box([0,14.5,0],[16,16,16],{f:F('#lg',(0,0,16,1.5)) for f in ('north','south','east','west')}|{'up':F('#p')}))        # top rail
    # front rails between drawers
    rail=lambda lo,hi:box(lo,hi,{f:F('#lg',(0,0,hi[0]-lo[0] if hi[0]-lo[0]>1 else 1,hi[1]-lo[1])) for f in ('north','up','down','east','west')})
    if n in (2,4): E.append(rail([2,7.5,0],[14,8.5,1]))
    if n==4: E+= [rail([7.5,1.5,0],[8.5,7.5,1]),rail([7.5,8.5,0],[8.5,14.5,1])]
    L={1:[(2,1.5,14,14.5)],2:[(2,8.5,14,14.5),(2,1.5,14,7.5)],4:[(2,8.5,7.5,14.5),(8.5,8.5,14,14.5),(2,1.5,7.5,7.5),(8.5,1.5,14,7.5)]}[n]
    for i,(x0,y0,x1,y1) in enumerate(L):
        wd,ht=x1-x0,y1-y0
        dz=-2 if out==i else 0
        uv=(0,0,14,14) if n==1 else ((0,0,14,7) if n==2 else (0,7,6,13))
        tx='#d' if n==1 else '#ds'
        E.append(box([x0+0.25,y0+0.25,dz],[x1-0.25,y1-0.25,0.75],{'north':F(tx,uv),'up':F(tx,(0,0,wd,0.75)),'down':F(tx,(0,13 if n==1 else 6,wd,13.75 if n==1 else 6.75)),'east':F(tx,(13 if n==1 else 13,0,13.75,ht)),'west':F(tx,(0,0,0.75,ht))}))
        cx=(x0+x1)/2; hw=3 if wd>8 else 2
        hy=y1-1.6
        E.append(box([cx-hw/2,hy,-0.6+dz],[cx+hw/2,hy+0.6,dz],{'north':F('#h',(0,0,4,1)),'up':F('#h',(0,0,4,0.6)),'down':F('#h',(0,1,4,1.6)),'east':F('#h',(0,2,1,3)),'west':F('#h',(0,2,1,3))}))   # pull bar
        for sx in (cx-hw/2,cx+hw/2-0.5): E.append(box([sx,hy,-0.6+dz],[sx+0.5,hy+0.6,dz],{f:F('#h',(0,2,1,3)) for f in ('north','east','west','up','down')}))
        lab=min(3,wd/2.5)
        E.append(box([cx-lab/2,y0+0.6,-0.15+dz],[cx+lab/2,y0+1.4,dz],{'north':F('#l',(0,0,5,3)),'up':F('#l',(0,0,5,1))}))             # brass count label
        if items and items[i]:
            s=min(wd,ht)*0.5; cy=y0+1.4+(hy-(y0+1.4))/2
            E.append(box([cx-s/2,cy-s/2,-0.05+dz],[cx+s/2,cy+s/2,-0.05+dz],{'north':F('#i%d'%i,(0,0,16,16))})); T['i%d'%i]=items[i]
    if trim:   # metal corner brackets on the front and metal caps on the rails
        T['t']='v2:bin_trim_'+trim
        HS=lambda x0,y0,w_:box([x0,y0,-0.25],[x0+w_,y0+0.75,0],{'north':F('#t',(0,0,w_,1)),'up':F('#t',(0,0,w_,0.25)),'down':F('#t',(0,1,w_,1.25)),'east':F('#t',(0,0,0.25,1)),'west':F('#t',(0,0,0.25,1))})
        VS=lambda x0,y0,h_:box([x0,y0,-0.25],[x0+0.75,y0+h_,0],{'north':F('#t',(0,2,1,2+h_)),'east':F('#t',(0,2,0.25,2+h_)),'west':F('#t',(0,2,0.25,2+h_))})
        for (x,y,sx,sy) in ((0,0,1,1),(16,0,-1,1),(0,16,1,-1),(16,16,-1,-1)):
            E.append(HS(x if sx>0 else x-4, y if sy>0 else y-0.75, 4)); E.append(VS(x if sx>0 else x-0.75, y if sy>0 else y-4, 4))
        if n in (2,4): E.append(box([2,7.6,-0.2],[14,8.4,0],{'north':F('#t',(0,0,12,1)),'up':F('#t',(0,0,12,0.2))}))
        if n==4: E+=[box([7.6,1.5,-0.2],[8.4,14.5,0],{'north':F('#t',(0,2,1,15)),'east':F('#t',(0,2,0.2,15)),'west':F('#t',(0,2,0.2,15))})]
    nm=f'bin2_{n}_{w}_{trim or "plain"}'+('_out' if out is not None else '')
    json.dump({"textures":T,"elements":E},open(f'{O}/models/block/{nm}.json','w')); return nm

"""Bin Controller: a pigeonhole sorting cabinet in the bins' family. 3x3 labelled pigeonholes with a brass intake in the
middle, an iron tray on top where a backpack is placed, pipe ports on the sides. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/bins2.py').read())
S=Sheet('ctrl_parts')
S.put(0,0,["6777 765","7322 224","7200 014","7200 014","5211 113","4333 332"],EMB)     # brass intake 6x6: rim and dark mouth
S.put(8,0,["6666 6666","5454 5454","6666 6666","5454 5454","6666 6666","5454 5454","6666 6666","4343 4343"],IRON)  # iron grate tray 8x8
S.put(0,6,["3","2","2"],IRON)
ctrl=S.save()
def controller(w,trim=None):
    T={'p':f'minecraft:block/{w}_planks','lg':f'minecraft:block/stripped_{w}_log','bk':f'minecraft:block/{w}_log','bt':f'minecraft:block/{w}_log_top',
       'b':'v2:bin_back_'+w,'l':'v2:bin_label','c':ctrl,'fp':'v2:fluid_pipe','t':'v2:bin_trim_'+(trim or w),"particle":f'minecraft:block/{w}_planks'}
    E=[box([0.5,1.5,2],[15.5,14.5,15.5],{f:F('#p',(0.5,1.5,15.5,14.5)) for f in ('south','east','west')}|{'north':F('#b')})]
    E.append(box([0.5,1.5,0.5],[2,14.5,2],{f:F('#p',(0,1.5,1.5,14.5)) for f in ('east','west','north')}))
    E.append(box([14,1.5,0.5],[15.5,14.5,2],{f:F('#p',(0,1.5,1.5,14.5)) for f in ('east','west','north')}))
    for x,z in ((0,0),(14,0),(0,14),(14,14)):
        E.append(box([x,0,z],[x+2,16,z+2],{f:F('#bk',(0,0,2,16)) for f in ('north','south','east','west')}|{'up':F('#bt',(0,0,2,2)),'down':F('#bt',(0,0,2,2))}))
    E.append(box([0,0,0],[16,1.5,16],{f:F('#bk',(0,14.5,16,16)) for f in ('north','south','east','west')}|{'down':F('#p')}))
    E.append(box([0,14.5,0],[16,16,16],{f:F('#lg',(0,0,16,1.5)) for f in ('north','south','east','west')}|{'up':F('#p')}))
    # pigeonhole grid: two rails each way
    R=lambda lo,hi:box(lo,hi,{f:F('#lg',(0,0,max(1,hi[0]-lo[0]),max(1,hi[1]-lo[1]))) for f in ('north','up','down','east','west')})
    for y in (5.5,9.5): E.append(R([2,y,0],[14,y+1,2]))
    for x in (5.5,9.5): E.append(R([x,1.5,0],[x+1,14.5,2]))
    cells=[(2,1.5,5.5,5.5),(6.5,1.5,9.5,5.5),(10.5,1.5,14,5.5),(2,6.5,5.5,9.5),(6.5,6.5,9.5,9.5),(10.5,6.5,14,9.5),(2,10.5,5.5,14.5),(6.5,10.5,9.5,14.5),(10.5,10.5,14,14.5)]
    for i,(x0,y0,x1,y1) in enumerate(cells):
        cx=(x0+x1)/2
        if i==4:   # the brass intake: right-click here to put things away
            E.append(box([x0+0.25,y0+0.25,0.9],[x1-0.25,y1-0.25,2],{'north':F('#c',(0,0,6,6)),'up':F('#c',(0,0,6,1)),'east':F('#c',(0,0,1,6)),'west':F('#c',(0,0,1,6))}))
        else:
            E.append(box([cx-1,y0+0.15,0.2],[cx+1,y0+0.85,0.6],{'north':F('#l',(0,0,5,3)),'up':F('#l',(0,0,5,1))}))
    # iron tray on top where a placed backpack sits, with a low lip
    E.append(box([2,16,2],[14,16.4,14],{'up':F('#c',(8,0,16,8)),**{f:F('#c',(0,6,1,9)) for f in ('north','south','east','west')}}))
    # pipe ports on both sides (bolted flanges)
    for x0,x1,face in ((15.5,16.25,'east'),(-0.25,0.5,'west')):
        E.append(box([x0,5,5],[x1,11,11],{face:F('#fp',(0,6,8,14)),**{f:F('#fp',(8,6,9,14)) for f in ('north','south','up','down')}}))
    if trim:
        HS=lambda x0,y0,w_:box([x0,y0,-0.25],[x0+w_,y0+0.75,0],{'north':F('#t',(0,0,w_,1)),'up':F('#t',(0,0,w_,0.25)),'down':F('#t',(0,1,w_,1.25))})
        VS=lambda x0,y0,h_:box([x0,y0,-0.25],[x0+0.75,y0+h_,0],{'north':F('#t',(0,2,1,2+h_)),'east':F('#t',(0,2,0.25,2+h_)),'west':F('#t',(0,2,0.25,2+h_))})
        for (x,y,sx,sy) in ((0,0,1,1),(16,0,-1,1),(0,16,1,-1),(16,16,-1,-1)):
            E.append(HS(x if sx>0 else x-4, y if sy>0 else y-0.75, 4)); E.append(VS(x if sx>0 else x-0.75, y if sy>0 else y-4, 4))
    nm=f'ctrl_{w}'; json.dump({"textures":T,"elements":E},open(f'{O}/models/block/{nm}.json','w')); return nm

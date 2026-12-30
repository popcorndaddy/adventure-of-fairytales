"""Compacting Bin: the cabinet bin with three drawers (block, ingot, nugget) and an iron screw press on top that squeezes
items up a size. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/bins2.py').read())
def compacting(w,items):
    T={'p':f'minecraft:block/{w}_planks','lg':f'minecraft:block/stripped_{w}_log','bk':f'minecraft:block/{w}_log','bt':f'minecraft:block/{w}_log_top',
       'ds':'v2:drawer_s_'+w,'h':'v2:drawer_pull','l':'v2:bin_label','i':'v2:ef_iron','a':'v2:pr_a','br':'v2:pr_brass',"particle":f'minecraft:block/{w}_planks'}
    E=[box([0.5,1.5,0.5],[15.5,10.5,15.5],{f:F('#p',(0.5,5.5,15.5,14.5)) for f in ('north','south','east','west')})]
    for x,z in ((0,0),(14,0),(0,14),(14,14)):
        E.append(box([x,0,z],[x+2,16,z+2],{f:F('#bk',(0,0,2,16)) for f in ('north','south','east','west')}|{'up':F('#bt',(0,0,2,2)),'down':F('#bt',(0,0,2,2))}))
    E.append(box([0,0,0],[16,1.5,16],{f:F('#bk',(0,14.5,16,16)) for f in ('north','south','east','west')}))
    E.append(box([0,10.5,0],[16,11.5,16],{f:F('#lg',(0,0,16,1)) for f in ('north','south','east','west','down')}|{'up':F('#p')}))
    for z0,z1 in ((0,1.5),(14.5,16),(6.5,9.5)):
        E.append(box([2,15,z0],[14,16,z1],{f:F('#lg',(0,0,12,1)) for f in ('north','south','up','down')}|{f:F('#lg',(0,0,z1-z0,1)) for f in ('east','west')}))
    rows=[(7.5,10.5),(4.5,7.5),(1.5,4.5)]
    for i,(y0,y1) in enumerate(rows):
        if i: E.append(box([2,y1-0.25,0],[14,y1+0.25,1],{f:F('#lg',(0,0,12,0.5)) for f in ('north','up','down')}))
        E.append(box([2.25,y0+0.2,0],[13.75,y1-0.2,0.75],{'north':F('#ds',(0,0,14,3.4)),'up':F('#ds',(0,0,11.5,0.75)),'east':F('#ds',(0,0,0.75,3)),'west':F('#ds',(0,0,0.75,3))}))
        E.append(box([3.5,y1-1.3,-0.5],[6,y1-0.8,0],{'north':F('#h',(0,0,4,1)),'up':F('#h',(0,0,4,0.5)),'down':F('#h',(0,1,4,1.5))}))
        E.append(box([10,y0+0.6,-0.15],[12.5,y0+1.3,0],{'north':F('#l',(0,0,5,3))}))
        s=(y1-y0)*0.7; cy=(y0+y1)/2
        E.append(box([8-s/2,cy-s/2,-0.05],[8+s/2,cy+s/2,-0.05],{'north':F(f'#t{i}',(0,0,16,16))})); T[f't{i}']=items[i]
    # screw press in the top of the frame: a brass crosshead under the top beam, a threaded screw, a brass wheel, the plate
    E.append(box([3,13.5,6],[13,14.75,10],{f:F('#br',(0,0,7,1.25)) for f in ('north','south')}|{f:F('#br',(0,0,3,1.25)) for f in ('east','west')}|{'up':F('#br',(0,0,7,3)),'down':F('#br',(0,0,7,3))}))
    E.append(box([7.25,12.25,7.25],[8.75,15,8.75],{f:F('#a',(11,0,12.5,3)) for f in ('north','south','east','west')}))
    for y in (12.6,13.1): E.append(box([7,y,7],[9,y+0.3,9],{f:F('#a',(11,0,13,0.3)) for f in ('north','south','east','west','up')}))
    E.append(box([4.5,11.5,4.5],[11.5,12.25,11.5],{f:F('#a',(0,11,7,11.75)) for f in ('north','south','east','west')}|{'up':F('#a',(8,8,16,16))}))
    for x in (2,13): E.append(box([x,11.5,7],[x+1,15,9],{f:F('#i',(10,2,11,5.5)) for f in ('north','south','east','west')}))
    json.dump({"textures":T,"elements":E},open(f'{O}/models/block/compacting_{w}.json','w')); return f'compacting_{w}'

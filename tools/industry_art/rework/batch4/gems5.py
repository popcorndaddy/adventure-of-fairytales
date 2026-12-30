"""Batch 4b v2 after the owner's notes: a full, spiky Heart Crystal (solid spikes, no see-through faces); one gem shape
that grows Rough -> Radiant in each grade's colour; the Core Link as a round crystal ball with a swirl inside, no stand."""
import json, sys
sys.path.insert(0,'/home/user/b1')
exec(open('/home/user/b1/gems4.py').read().replace("print('gems4 ok')",""))
# ---- one gem shape at four sizes (hand-drawn): table, crown facets, girdle, pavilion to a point ----
G8=["..0000..",".076670.","07676540","06654430",".043320.","..0320..","...00..."]
G10=["..000000..",".07677670.","0676766540","0766655430","0454433220",".04432210.","..032210..","...0210...","....00...."]
G12=["...000000...","..07677670..",".0676776650.","077666554430","054543433220",".0443433220.","..04332210..","...032210...","....0210....",".....00....."]
G14=["...00000000...","..0767777670..",".067677776560.","07766666554430","05454443433220",".045434332320.","..0434323210..","...03332210...","....032210....",".....0210.....","......00......"]
for g,grid in (('rough',G8),('cut',G10),('polished',G12),('radiant',G14)):
    S=Sheet('gem_'+g); w=len(grid[0]); h=len(grid); S.put((16-w)//2,(16-h)//2+1,grid,GR2[g]); S.save()
# ---- Core Link: a round crystal ball (14 px), lit top-left, rim light low right, a swirl and sparkles inside ----
BALL=["....000000....","..0045665400..",".004677765400.",".046777654320.","03567765433210","03466543332110","03455433322110",
      "03445334322110","02344333221110","02333322211110",".012322211110.",".001222112200.","..0011112200..","....000000...."]
for nm,R,spk in (('core_link',ORB,'efe4ff'),('core_link_void',VOID,'a8eee6')):
    S=Sheet(nm); S.put(1,1,BALL,R)
    for (x,y,c) in ((7,7,5),(8,7,5),(9,8,5),(9,9,5),(8,10,4),(7,10,4),(6,9,4),(6,8,5),(7,8,6),(8,9,3)): S.im.putpixel((x,y),hx(R[c]))   # swirl
    for (x,y) in ((10,6),(5,11),(11,10)): S.im.putpixel((x,y),hx(spk))                                                              # sparkles
    S.put(4,4,["7"],R); S.put(5,4,["7"],R); S.put(4,5,["7"],R)                                                                      # glint
    S.save()
# ---- Heart Crystal: solid spikes of full facet texture, leaning out from a centre spike ----
S=Sheet('hcrys2'); S.put(0,0,["7765 7765 7765 7765","7665 7665 7665 7665","7654 7654 7654 7654","6654 6654 6754 6654","6754 6654 6654 6754",
  "6543 6543 6543 6543","6543 6643 6543 6543","5643 5643 5643 5643","5543 5543 5543 5643","5432 5432 5432 5432","5432 5432 5532 5432",
  "4532 4532 4532 4532","4432 4432 4432 4432","4321 4321 4321 4321","4321 4321 4321 4321","3321 3321 3321 3321"],HC); S.save()
def spike(E,x,z,w,h,ax=None,ang=0):
    fr=[0,0.5,0.7,0.84,0.94,1.0]; ws=[w,w-1,w-2,w-3,w-3.5]
    segs=[(fr[i],fr[i+1],max(0.6,ws[i] if ws[i]>0 else 0.6)) for i in range(5)]
    segs=[sg for k,sg in enumerate(segs) if k==0 or sg[2]<segs[k-1][2] or k==4]
    for (a,b,ww) in segs:
        y0,y1=a*h,b*h; v0,v1=16-b*16,16-a*16
        fc={f:F('#h',(0,v0,min(16,ww*2),v1)) for f in ('north','south','east','west')}
        fc['up']=F('#h',(0,0,ww,ww)); fc['down']=F('#h',(0,12,ww,16))
        e={'from':[x-ww/2,y0,z-ww/2],'to':[x+ww/2,y1,z+ww/2],'faces':fc}
        if ax: e['rotation']={"origin":[x,0,z],"axis":ax,"angle":ang}
        E.append(e)
E=[]
spike(E,8,8,5,14)
spike(E,4.5,4.5,3,9,'z',22.5); spike(E,12,5,3,10,'x',-22.5); spike(E,5,11.5,3,8,'x',22.5); spike(E,11.5,11.5,4,11,'z',-22.5)
spike(E,8,3,2,6,'x',-22.5); spike(E,3,8.5,2,5,'z',22.5); spike(E,13,8.5,2,6,'z',-22.5); spike(E,9,13,2,5,'x',22.5)
for e in E: e['forge_data']={"block_light":12,"sky_light":15}
json.dump({'textures':{'h':'v2:hcrys2','particle':'v2:hcrys2'},'elements':E},open(f'{O}/models/block/heart_crystal2.json','w'))
print('gems5 ok')

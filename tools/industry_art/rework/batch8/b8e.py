"""End workshop: the iron bars swapped for a telescope (owner: "Make the telescope"). One block: an iron tripod, a brass tube
tilted up toward the sky with ring bands and an eyepiece, and the lens missing from its end. Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
from PIL import Image
O='/home/user/b1/v2'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
BR=['3a260a','553a10','755318','987322','b78f2e','cfab40','e2c460','f3dd8a']
IRON=['1d1a1f','2a292f','383a41','4a4d55','60636c','7b7f88','a0a4aa','c9cbc6']
VOID=['0e0c18','1a1630','2a2450','3d3670','5a50a0','7a72c8','a8a0ea','d0ccf6']
S=Image.new('RGBA',(16,16),(0,0,0,0))
def put(x0,y0,rows,R):
    for y,r in enumerate(rows):
        assert len(r)==len(rows[0])
        for x,c in enumerate(r):
            if c!='.': S.putpixel((x0+x,y0+y),hx(R[int(c)]))
put(0,0,["6765555555556765","5654444444445654","4543333333334543","3432222222223432"],BR)   # tube side 16 x 4: lit top, shaded under, two ring bands
put(0,4,["7776","6654","6543","5432"],BR)                                                      # tube end rim 4 x 4
put(1,5,["10","01"],VOID)                                                                      # the empty, dark lens mouth
put(4,4,["7776","6554","5443","4332"],BR)                                                      # eyepiece end
put(5,5,["21","10"],IRON)
put(8,4,["76","65","54","54","43","43","43","32","32","32","21"],IRON)                         # tripod leg strip 2 x 11
put(10,4,["776","654","543"],BR)                                                               # hub top
S.save(f'{O}/tex/telescope.png')
T='v2:telescope'
F=lambda uv,rot=0:dict({'texture':T,'uv':list(uv)},**({'rotation':rot} if rot else {}))
E=[]
for ax,ang in (('z',22.5),('z',-22.5),('x',-22.5)):                                          # three legs splayed from the hub
    E.append({'from':[7.5,0,7.5],'to':[8.5,11,8.5],'rotation':{'origin':[8,11,8],'axis':ax,'angle':ang},'faces':{f:F((8,4,9,15)) for f in ('north','south','east','west')}})
E.append({'from':[6.5,10,6.5],'to':[9.5,12,9.5],'faces':{f:F((10,4,13,6)) for f in ('north','south','east','west')}|{'up':F((10,4,13,7))}})
tilt={'origin':[8,13,8],'axis':'x','angle':22.5}
E.append({'from':[6.5,11.5,1],'to':[9.5,14.5,14],'rotation':tilt,'faces':{'east':F((0,0,13,3)),'west':F((0,0,13,3)),'up':F((0,0,13,3),90),'down':F((0,1,13,4),90),'north':F((0,4,3,7))}})   # the tube
for z0 in (2,10.5):
    E.append({'from':[6,11,z0],'to':[10,15,z0+1.5],'rotation':tilt,'faces':{f:F((0,4,4,8)) if f in('north','south') else F((12,0,16,4)) for f in ('north','south','east','west','up','down')}})   # ring bands
E.append({'from':[7,12,14],'to':[9,14,16],'rotation':tilt,'faces':{'south':F((4,4,6,6)),'east':F((4,4,6,6)),'west':F((4,4,6,6)),'up':F((4,4,6,6))}})          # eyepiece
json.dump({'textures':{'particle':T},'elements':E},open(f'{O}/models/block/telescope_broken.json','w'))
print('b8e ok')

"""Telescope v2 (owner: "The telescope really could look better"). Built from vanilla's spyglass: its copper, gold bands,
leather grip and teal lens. A sectioned refractor (wide objective, leather-gripped middle, narrow rear, eyepiece), a small
finder scope on top, held in a brass fork on a spruce tripod with brass feet. Broken (End workshop) and whole versions.
Preview only."""
import json, sys
sys.path.insert(0,'/home/user/b1')
from PIL import Image
O='/home/user/b1/v2'
def hx(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
CU =['331712','532b0b','a05111','bd6a28','de923a','eab24c','f4e063','fff6c0']      # from the spyglass
LEA=['1e0e0a','331712','552925','773832','7e3f39','a85f58']
LEN=['123c3e','1e6566','339090','68bdbd','b8eeee','ffffff']
def sheet(name,broken):
    S=Image.new('RGBA',(16,16),(0,0,0,0))
    def put(x0,y0,rows,R):
        for y,r in enumerate(rows):
            assert len(r)==len(rows[0]),rows
            for x,c in enumerate(r):
                if c!='.': S.putpixel((x0+x,y0+y),hx(R[int(c)]))
    put(0,0,["765556","654445","432223","321112"],CU)                             # objective side 6 x 4
    for y in range(4): S.putpixel((0,y),hx(CU[[7,6,4,3][y]])); S.putpixel((5,y),hx(CU[[7,6,4,2][y]]))
    S.putpixel((3,1),hx(CU[7]))
    put(0,4,["7655556","6544445","4322223","3211112"],CU)                             # middle side 7 x 4
    put(3,4,["55","44","33","22"],LEA)                                                # leather grip
    put(0,8,["7655","5433","3211"],CU)                                                # rear side 4 x 3
    put(0,11,["765","432"],CU)                                                        # eyepiece side 3 x 2
    put(7,0,["7776","7..5","7..4","6543"],CU)                                         # objective mouth 4 x 4, gold rim
    if broken: put(8,1,["00","00"],LEA); S.putpixel((8,1),hx(LEN[4]))               # lens gone: a dark hole, one glass shard caught in the rim
    else: put(8,1,["43","21"],LEN); S.putpixel((8,1),hx(LEN[5]))
    put(11,0,["776","654","432"],CU); S.putpixel((12,1),hx(LEA[0]))                    # rear cap
    put(11,3,["76","54"],CU); S.putpixel((12,4),hx(LEN[3]))                             # eyepiece cap, glass in it
    put(14,0,["76","65","54","43","32"],CU)                                           # brass strip for the fork, hub and feet
    S.save(f'{O}/tex/{name}.png')
sheet('telescope2_broken',True); sheet('telescope2',False)
def model(name,tex):
    F=lambda uv,rot=0:dict({'texture':tex,'uv':list(uv)},**({'rotation':rot} if rot else {}))
    W=lambda uv:{'texture':'minecraft:block/stripped_spruce_log','uv':list(uv)}
    E=[]
    for ax,ang,lo in (('z',22.5,[7.25,0,7.25]),('z',-22.5,[7.25,0,7.25]),('x',-22.5,[7.25,0,7.25])):
        E.append({'from':[7.4,0,5.4],'to':[8.6,10,6.6],'rotation':{'origin':[8,10,6],'axis':ax,'angle':ang},'faces':{f:W((2,0,3.2,10)) for f in ('north','south','east','west')}})
        E.append({'from':[7,0,5],'to':[9,1,7],'rotation':{'origin':[8,10,6],'axis':ax,'angle':ang},'faces':{f:F((14,3,16,4)) for f in ('north','south','east','west','down')}})   # brass foot
    E.append({'from':[6.5,9.5,4.5],'to':[9.5,11,7.5],'faces':{f:F((14,0,16,1.5)) for f in ('north','south','east','west')}|{'up':F((14,0,16,2))}})                         # hub
    for x0 in (5,10):
        E.append({'from':[x0,11,5],'to':[x0+1,14,7],'faces':{f:F((14,0,15,3)) for f in ('north','south','east','west','up')}})                                                # the fork
    E.append({'from':[4.75,12.25,5.75],'to':[11.25,12.75,6.25],'faces':{f:F((14,2,16,2.5)) for f in ('north','south','up','down')}})                                                  # pivot pin
    tilt={'origin':[8,12.5,6],'axis':'x','angle':22.5}
    def sec(x0,x1,y0,y1,z0,z1,side,end=None,back=None):
        f={'east':F(side),'west':F(side),'up':F(side,90),'down':F(side,90)}
        if end: f['north']=F(end)
        if back: f['south']=F(back)
        E.append({'from':[x0,y0,z0],'to':[x1,y1,z1],'rotation':tilt,'faces':f})
    sec(5.75,10.25,10.25,14.75,-3.5,-2.5,(14,0,16,1),(7,0,11,4))                      # the gold rim at the mouth
    sec(6,10,10.5,14.5,-2.5,3.5,(0,0,6,4))                                            # objective section
    sec(6.25,9.75,10.75,14.25,3.5,10.5,(0,4,7,8))                                     # middle section, leather grip
    sec(6.5,9.5,11,14,10.5,14.5,(0,8,4,11),None,(11,0,14,3))                          # rear section
    sec(7,9,11.5,13.5,14.5,17.5,(0,11,3,13),None,(11,3,13,5))                         # eyepiece
    sec(7.4,8.6,14.5,15.7,-1,4,(0,11,3,13),(11,3,13,5))                               # finder scope on top
    for z0 in (0,3): E.append({'from':[7.6,14.25,z0],'to':[8.4,14.6,z0+0.8],'rotation':tilt,'faces':{f:F((14,0,15,1)) for f in ('north','south','east','west')}})
    json.dump({'textures':{'particle':tex},'elements':E},open(f'{O}/models/block/{name}.json','w'))
model('telescope2_broken','v2:telescope2_broken'); model('telescope2','v2:telescope2')
print('b8f ok')

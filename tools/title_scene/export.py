"""Cuts the painting into the layers the title-screen mod draws. python3 export.py <out folder>"""
import sys,json
from comp import *
out=sys.argv[1]
def save(n,rgb,a=None,box=None,size=None):
    im=np.clip(rgb,0,255).astype(np.uint8)
    if a is not None: im=np.dstack([im,np.clip(a*255,0,255).astype(np.uint8)])
    if box: im=im[box[1]:box[3],box[0]:box[2]]
    if size: im=cv2.resize(im,size,interpolation=cv2.INTER_AREA)
    cv2.imwrite(f'{out}/{n}.png',im[...,[2,1,0]+([3] if im.shape[2]==4 else [])],[cv2.IMWRITE_PNG_COMPRESSION,9])
PF=P.astype(np.float32); PNF=PN.astype(np.float32); LOW=.80      # the camp is stored at its dimmest firelight; the flicker is added
dim=PNF*(1-fireg*(1-LOW)*1.15)[...,None]
save('plate',dim); save('firelight',PNF*fireg[...,None]*1.15,size=(960,540))
save('sky',PNF,skyd,(420,0,1920,620)); save('land',PNF,landf,(1000,0,1920,760))
save('lake',PNF,lake*.92,(1096,738,1592,842)); save('logs',PNF,logs,(800,800,1070,930))
from acting import CR
save('crate',PNF,CR,(376,852,676,1010))
save('windows',PNF*cv2.dilate(wm,np.ones((3,3),np.uint8))[...,None].astype(np.float32),box=(1170,300,1650,640))
h=halo[...,0]; col=(haze*153)/np.maximum(h[...,None],.02); save('halo',np.minimum(col,120),h,size=(480,270))
g=lambda l:np.clip(l/(1+l*.22),0,1)**(1/2.2)*255; k=np.array([.84,.86,.90]); base=g(LG[0]*k); AA=LA[...,0]
save('logo',base+(g((LG[0]+LG[5])*k)-base),AA)
for i in range(3): save(f'logo_lantern{i+1}',(g((LG[0]+LG[1+i])*k)-base)*LA)
save('logo_fire',(g((LG[0]+LG[4])*k)-base)*LA)
y,x=np.mgrid[0:128,0:128]; r=np.clip(1-np.hypot(x-63.5,y-63.5)/63.5,0,1)**2.3; save('glow',np.full((128,128,3),255),r)
f=np.clip((fn*.5+.35),0,1); save('falls',np.repeat((f*255)[...,None],3,2))
stars_=[]
for x,y,r,n,p0 in stars: stars_.append([x,y,int(r),int(n),round(float(p0),3)]+[int(v) for v in EXC[y-1:y+2,x-1:x+2].max((0,1))])
gx=np.clip(np.arange(0,1921,20),0,1919); gy=np.clip(np.arange(0,1081,20),0,1079)
json.dump(dict(logo=[LX,LY,lw,lh],lanterns=[[round(LX+x,1),round(LY+y,1)] for x,y in LLAN],stars=stars_,
  sway=[[round(float(sway[b,a]),2) for a in gx] for b in gy],phase=[[round(float(bph[b,a]),2) for a in gx] for b in gy]),open(f'{out}/../../scene.json','w'),separators=(',',':'))

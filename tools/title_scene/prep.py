import cv2,numpy as np
from clean import poly
p=cv2.imread('plate.png'); s=cv2.imread('s.png')
# ---- plants back into the smeared patch behind the figure
def paste(src,box,dst,flip=False,gain=1.,feather=9,key=None):
    global p
    x0,y0,x1,y1=box; c=src[y0:y1,x0:x1].astype(np.float32); 
    if flip: c=c[:,::-1]
    h,w=c.shape[:2]; m=np.zeros((h,w),np.float32); m[feather:-feather,feather:-feather]=1; m=cv2.GaussianBlur(m,(0,0),feather/2)
    if key is not None:
        g=c.mean(2); k=np.clip((g-key[0])/(key[1]-key[0]),0,1); m*=cv2.GaussianBlur(k,(0,0),.6)
    X,Y=dst; d=p[Y:Y+h,X:X+w].astype(np.float32); p[Y:Y+h,X:X+w]=np.clip(c*gain*m[...,None]+d*(1-m[...,None]),0,255)
o=p.copy()
paste(o,(208,480,400,690),(405,640),False,.75,14,(16,46))
paste(o,(235,560,400,700),(560,700),True,.62,14,(18,50))
paste(o,(1130,815,1290,905),(668,838),False,.72,8,(38,80))
paste(o,(1130,815,1290,905),(395,775),True,.42,8,(38,80))
cv2.rectangle(p,(0,0),(0,0),(0,0,0))
# leftover scrap of the old cape on the crate
pp=p.copy(); sc=poly([(325,797),(385,785),(392,830),(385,832),(372,812),(330,814)])
from clean import fill
p=fill(p,sc,(200,650,500,950)); cv2.imwrite('plate2.png',p)
# ---- sky mask
gc=np.full((1080,1920),cv2.GC_PR_FGD,np.uint8)      # FGD = land, castle, trees
gc[poly([(720,0),(1700,0),(1700,60),(1650,180),(1560,240),(1430,260),(1400,235),(1370,235),(1330,330),(1230,390),(1150,480),(1000,540),(860,500),(640,420),(640,250),(720,220)])>0]=cv2.GC_BGD
gc[poly([(1240,440),(1300,470),(1330,390),(1360,360),(1385,300),(1400,370),(1460,390),(1480,460),(1530,500),(1560,540),(1740,560),(1740,640),(1240,640),(1230,560),(1000,600),(1000,640),(1240,640)])>0]=cv2.GC_FGD
gc[poly([(1500,280),(1700,215),(1790,260),(1770,380),(1760,460),(1600,470),(1510,390)])>0]=cv2.GC_BGD
gc[600:]=cv2.GC_FGD; gc[:,:230]=cv2.GC_FGD
gc[poly([(1830,240),(1920,220),(1920,700),(1840,700),(1800,420),(1790,340)])>0]=cv2.GC_FGD
gc[poly([(260,300),(420,280),(570,320),(590,460),(520,600),(260,600)])>0]=cv2.GC_FGD
b,f=np.zeros((1,65)),np.zeros((1,65)); q=cv2.GaussianBlur(p,(0,0),1)
cv2.grabCut(q,gc,None,b,f,5,cv2.GC_INIT_WITH_MASK)
land=((gc==1)|(gc==3)).astype(np.uint8); n,l,st,_=cv2.connectedComponentsWithStats(land)
for i in range(1,n):
    if st[i,4]<400: land[l==i]=0
n,l,st,_=cv2.connectedComponentsWithStats(1-land)
for i in range(1,n):
    if st[i,4]<60: land[l==i]=1
moon=np.zeros((1080,1920),np.uint8); cv2.circle(moon,(1806,117),96,1,-1)
cv2.imwrite('land.png',land*255)
v=p.copy(); v[land>0]=(v[land>0]*.5+np.array([0,90,0])).astype(np.uint8); cv2.imwrite('mchk.png',cv2.resize(v,(1280,720),interpolation=cv2.INTER_AREA))
cv2.imwrite('p2c.png',p[480:1000,180:1120])

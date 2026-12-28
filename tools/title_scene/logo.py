import cv2,numpy as np
from clean import lama
im=cv2.imread('cwb.png'); x0,y0,x1,y1=360,150,1340,530
c=im[y0:y1,x0:x1].copy(); H,W=c.shape[:2]
# sure background: outside a loose outline of the letters and vines
gc=np.full((H,W),cv2.GC_BGD,np.uint8)
loose=[(28,120),(120,110),(125,30),(840,30),(842,118),(940,112),(948,190),(940,345),(830,345),(800,290),(350,290),(345,335),(310,335),(300,285),(130,290),(120,340),(40,335),(25,240)]
cv2.fillPoly(gc,[np.array(loose,np.int32)],cv2.GC_PR_FGD)
hsv=cv2.cvtColor(c,cv2.COLOR_BGR2HSV).astype(int); h,s,v=cv2.split(hsv)
stone=(s<95)&(v>95)&(gc==3)&~((h>100)&(h<175)&(s>45))
dark=(v<38)&(gc==3)
yy,xx=np.mgrid[0:H,0:W]
core=np.zeros((H,W),bool); core[45:115,135:830]=1; core[135:265,90:885]=1
gc[(stone|dark)&core]=cv2.GC_FGD
bg,fg=np.zeros((1,65)),np.zeros((1,65))
cv2.grabCut(c,gc,None,bg,fg,6,cv2.GC_INIT_WITH_MASK)
m=((gc==1)|(gc==3)).astype(np.uint8)*255
# keep the big pieces, fill pinholes inside the letters' black shadow
n,l,st,_=cv2.connectedComponentsWithStats(m); 
for i in range(1,n):
    if st[i,4]<60: m[l==i]=0
inv=255-m; n,l,st,_=cv2.connectedComponentsWithStats(inv)
for i in range(1,n):
    if st[i,4]<40: m[l==i]=255
cv2.imwrite('logo_mask.png',m)
a=cv2.GaussianBlur(m.astype(np.float32)/255,(0,0),.7)
v2=np.full((H,W,3),(200,60,200),np.float32)
cv2.imwrite('logo_chk.png',c*a[...,None]+v2*(1-a[...,None])); cv2.imwrite('logo_src.png',c)

import cv2,numpy as np
c=cv2.imread('logo_src.png'); m=cv2.imread('logo_mask.png',0); H,W=m.shape
hsv=cv2.cvtColor(c,cv2.COLOR_BGR2HSV).astype(int); h,s,v=cv2.split(hsv); b,g,r=[x.astype(int) for x in cv2.split(c)]
yy,xx=np.mgrid[0:H,0:W]
flower=(h>140)&(h<172)&(s>95)&(v>120)
sky=((h>100)&(h<178)&(s>28)&(v>62)&~flower)|((h<14)&(s>40)&(s<130)&(v>150)&(yy>245))
sky=cv2.morphologyEx(sky.astype(np.uint8),cv2.MORPH_OPEN,np.ones((3,3),np.uint8))
n,l,st,_=cv2.connectedComponentsWithStats(sky); keep=np.zeros_like(sky)
for i in range(1,n):
    if st[i,4]>=30: keep[l==i]=1
keep=cv2.dilate(keep,np.ones((3,3),np.uint8))&((v>45)&~flower).astype(np.uint8)
keep[(xx<140)&(yy>215)]=0
m[keep>0]=0
# hanging vines and flowers the first pass dropped
box=((yy>225)&((xx>45)&(xx<125)|(xx>795)&(xx<915)))|((yy>115)&(yy<345)&((xx>28)&(xx<60)|(xx>880)&(xx<942)))
leaf=((g>b+14)&(g>r-6)&(v>35)|flower)&box
leaf=cv2.morphologyEx(leaf.astype(np.uint8),cv2.MORPH_CLOSE,np.ones((3,3),np.uint8))
n,l,st,_=cv2.connectedComponentsWithStats(leaf)
for i in range(1,n):
    if st[i,4]<12: leaf[l==i]=0
rim=cv2.dilate(leaf,np.ones((5,5),np.uint8))&(v<70).astype(np.uint8)
m[(leaf|rim)>0]=255
n,l,st,_=cv2.connectedComponentsWithStats(m)
for i in range(1,n):
    if st[i,4]<40: m[l==i]=0
m[(yy>312)&(xx>890)]=0
cv2.imwrite("logo_mask2.png",m)
a=cv2.GaussianBlur(m.astype(np.float32)/255,(0,0),.6)[...,None]
cv2.imwrite('logo_chk.png',(c*a+np.array((200,60,200.))*(1-a)).astype(np.uint8))

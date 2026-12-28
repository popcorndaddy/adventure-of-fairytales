import sys,cv2,numpy as np
from comp import frame,FPS
ts=[float(x) for x in sys.argv[3:]]; m=sys.argv[1]; box={'fig':(400,400,1060,980),'drag':(1040,0,1920,500)}[m]
o=[]; 
for t in ts:
    f=frame(int(t*FPS)); c=f[box[1]:box[3],box[0]:box[2]]; w=480; c=cv2.resize(c,(w,int(w*c.shape[0]/c.shape[1])),interpolation=cv2.INTER_AREA); cv2.putText(c,f'{t:.2f}s',(8,22),0,.6,(255,255,255),1,cv2.LINE_AA); o.append(c)
while len(o)%4: o.append(np.zeros_like(o[0]))
cv2.imwrite(sys.argv[2],np.vstack([np.hstack(o[i:i+4]) for i in range(0,len(o),4)])[...,::-1])
